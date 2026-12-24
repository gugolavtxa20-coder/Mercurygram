package it.belloworld.mercurygram.razgram;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ReplacementSpan;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RazGram Community badges:
 * - Hardcoded developers (visible to all RazGram users): @bardz, @sliserkopi -> "RazGram Dev"
 * - Bio recognition (cross-client without backend server): "RazGram Premium" -> "RG Pro", "RazGram" -> "RG"
 * - Channel membership check via MTProto channels.getParticipant on @RazGram1 with local cache
 * - Optional username convention (*_razgram / *razgram*) -> "RG User"
 * - Local PRO badge for own account when enabled in RazGram Settings
 *
 * NOTE: Взаимные кастомные подарки/премиум между двумя RazGram-юзерами требуют
 * общего бота/сервера — пока локально/через bio; позже отдельный этап.
 */
public final class RazGramCommunity {

    public static final int BADGE_NONE = 0;
    public static final int BADGE_DEV = 1;
    public static final int BADGE_COMMUNITY = 2;
    public static final int BADGE_PRO_BIO = 3;
    public static final int BADGE_USER_BIO = 4;
    public static final int BADGE_USER_NAME = 5;
    public static final int BADGE_LOCAL_PRO = 6;

    private static final String CHANNEL_USERNAME = "RazGram1";
    private static final long CHECK_INTERVAL_MS = 15L * 60L * 1000L; // 15 minutes cache TTL
    private static final long RESOLVE_RETRY_COOLDOWN_MS = 5L * 60L * 1000L;
    private static final int MAX_IN_FLIGHT = 8;
    private static final String PREF_PREFIX = "rg_member_";
    private static final String PREF_TIME_PREFIX = "rg_member_ts_";

    private static final Set<String> DEV_USERNAMES = new HashSet<>(Arrays.asList(
            "bardz",
            "sliserkopi"
    ));

    private static final ConcurrentHashMap<Long, Boolean> memberCache = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Long, Long> lastCheckTime = new ConcurrentHashMap<>();
    private static final Set<Long> inFlightChecks = java.util.Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static volatile long cachedChannelId = 0;
    private static volatile long cachedChannelAccessHash = 0;
    private static volatile boolean resolvingChannel = false;
    private static volatile long lastResolveFailTime = 0;

    private RazGramCommunity() {
    }

    public static boolean isDeveloper(TLRPC.User user) {
        if (user == null) {
            return false;
        }
        String username = extractPrimaryUsername(user);
        if (username != null && DEV_USERNAMES.contains(username)) {
            return true;
        }
        if (user.usernames != null) {
            for (int i = 0; i < user.usernames.size(); i++) {
                TLRPC.TL_username u = user.usernames.get(i);
                if (u != null && u.active && u.username != null
                        && DEV_USERNAMES.contains(u.username.toLowerCase(Locale.US))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static @Nullable String extractPrimaryUsername(TLRPC.User user) {
        if (user == null) return null;
        if (!TextUtils.isEmpty(user.username)) {
            return user.username.toLowerCase(Locale.US);
        }
        return null;
    }

    public static int resolveBadgeType(int currentAccount, TLRPC.User user, boolean allowLocalSelfPro) {
        if (user == null || !RazGramPrefs.isCommunityBadges()) {
            if (allowLocalSelfPro && user != null && UserObject.isUserSelf(user) && RazGramPrefs.isLocalPremiumBadge()) {
                return BADGE_LOCAL_PRO;
            }
            return BADGE_NONE;
        }

        // 1) Developers always get the highest-priority badge
        if (isDeveloper(user)) {
            return BADGE_DEV;
        }

        // 1b) Own local RazGram Premium overrides channel/username badges so it is always visible
        if (allowLocalSelfPro && UserObject.isUserSelf(user) && RazGramPrefs.isLocalPremiumBadge()) {
            return BADGE_LOCAL_PRO;
        }

        // 2) Bio detection (works across RazGram users without a central server)
        try {
            TLRPC.UserFull full = MessagesController.getInstance(currentAccount).getUserFull(user.id);
            if (full != null && !TextUtils.isEmpty(full.about)) {
                String aboutLower = full.about.toLowerCase(Locale.US);
                if (aboutLower.contains("razgram premium") || aboutLower.contains("razgram pro")) {
                    return BADGE_PRO_BIO;
                }
                if (aboutLower.contains("razgram")) {
                    return BADGE_USER_BIO;
                }
            }
        } catch (Throwable ignored) {
        }

        // 3) Cached @RazGram1 channel membership (triggers background check if stale)
        Boolean cached = getCachedMembership(user.id);
        if (Boolean.TRUE.equals(cached)) {
            return BADGE_COMMUNITY;
        }
        if (cached == null && !user.bot && !UserObject.isReplyUser(user) && !UserObject.isAnonymous(user)) {
            scheduleChannelMemberCheck(currentAccount, user);
        }

        // 4) Optional username convention (*_razgram / *razgram*)
        if (RazGramPrefs.isCommunityUsernameBadge()) {
            String un = extractPrimaryUsername(user);
            if (un != null && (un.endsWith("_razgram") || un.contains("razgram"))) {
                return BADGE_USER_NAME;
            }
        }

        // 5) Local client-side PRO badge on self account
        if (allowLocalSelfPro && UserObject.isUserSelf(user) && RazGramPrefs.isLocalPremiumBadge()) {
            return BADGE_LOCAL_PRO;
        }

        return BADGE_NONE;
    }

    public static CharSequence appendBadgeIfNeeded(CharSequence name, int currentAccount, TLRPC.User user, boolean allowLocalSelfPro) {
        if (name == null || user == null) {
            return name;
        }
        try {
            int type = resolveBadgeType(currentAccount, user, allowLocalSelfPro);
            if (type == BADGE_NONE) {
                return name;
            }
            String label = getBadgeLabel(type);
            if (label == null) {
                return name;
            }
            SpannableStringBuilder ssb = new SpannableStringBuilder(name);
            if (allowLocalSelfPro && UserObject.isUserSelf(user)
                    && RazGramPrefs.isLocalGiftsEnabled() && RazGramPrefs.getLocalSavedGiftsCount() > 0) {
                ssb.append(" ✦");
            }
            int start = ssb.length();
            ssb.append('\u200B'); // anchor character replaced by precisely spaced pill span
            ssb.setSpan(new RazGramBadgeSpan(type, label), start, ssb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return ssb;
        } catch (Throwable ignored) {
            return name;
        }
    }

    public static @Nullable String getBadgeLabel(int type) {
        switch (type) {
            case BADGE_DEV:
                return "RazGram Dev";
            case BADGE_COMMUNITY:
                return "RazGram";
            case BADGE_PRO_BIO:
                return "RG PRO";
            case BADGE_USER_BIO:
                return "RazGram";
            case BADGE_USER_NAME:
                return "RG User";
            case BADGE_LOCAL_PRO:
                return "RazGram PRO";
            default:
                return null;
        }
    }

    private static @Nullable Boolean getCachedMembership(long userId) {
        long now = System.currentTimeMillis();
        Long ts = lastCheckTime.get(userId);
        if (ts != null && now - ts < CHECK_INTERVAL_MS) {
            return memberCache.get(userId);
        }
        try {
            SharedPreferences prefs = MessagesController.getGlobalMainSettings();
            long savedTs = prefs.getLong(PREF_TIME_PREFIX + userId, 0);
            if (savedTs > 0 && now - savedTs < CHECK_INTERVAL_MS) {
                boolean isMember = prefs.getBoolean(PREF_PREFIX + userId, false);
                memberCache.put(userId, isMember);
                lastCheckTime.put(userId, savedTs);
                return isMember;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void saveMembership(long userId, boolean isMember) {
        long now = System.currentTimeMillis();
        memberCache.put(userId, isMember);
        lastCheckTime.put(userId, now);
        try {
            MessagesController.getGlobalMainSettings().edit()
                    .putBoolean(PREF_PREFIX + userId, isMember)
                    .putLong(PREF_TIME_PREFIX + userId, now)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static void scheduleChannelMemberCheck(int currentAccount, TLRPC.User user) {
        if (user == null || user.id <= 0 || inFlightChecks.size() >= MAX_IN_FLIGHT) {
            return;
        }
        try {
            if (!UserConfig.getInstance(currentAccount).isClientActivated()) {
                return;
            }
        } catch (Throwable ignored) {
            return;
        }
        final long uid = user.id;
        if (!inFlightChecks.add(uid)) {
            return;
        }
        try {
            if (cachedChannelId == 0 || cachedChannelAccessHash == 0) {
                long now = System.currentTimeMillis();
                if (now - lastResolveFailTime < RESOLVE_RETRY_COOLDOWN_MS) {
                    inFlightChecks.remove(uid);
                    return;
                }
                resolveChannelAndCheck(currentAccount, uid);
                return;
            }
            sendGetParticipant(currentAccount, uid);
        } catch (Throwable ignored) {
            inFlightChecks.remove(uid);
        }
    }

    private static void resolveChannelAndCheck(int currentAccount, long userId) {
        if (resolvingChannel) {
            inFlightChecks.remove(userId);
            return;
        }
        resolvingChannel = true;
        try {
            TLRPC.TL_contacts_resolveUsername req = new TLRPC.TL_contacts_resolveUsername();
            req.username = CHANNEL_USERNAME;
            ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                resolvingChannel = false;
                try {
                    if (error == null && response instanceof TLRPC.TL_contacts_resolvedPeer) {
                        TLRPC.TL_contacts_resolvedPeer peer = (TLRPC.TL_contacts_resolvedPeer) response;
                        if (peer.chats != null && !peer.chats.isEmpty()) {
                            TLRPC.Chat ch = peer.chats.get(0);
                            if (ch != null && ch.id != 0 && ch.access_hash != 0) {
                                cachedChannelId = ch.id;
                                cachedChannelAccessHash = ch.access_hash;
                                sendGetParticipant(currentAccount, userId);
                                return;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                lastResolveFailTime = System.currentTimeMillis();
                inFlightChecks.remove(userId);
            }));
        } catch (Throwable ignored) {
            resolvingChannel = false;
            lastResolveFailTime = System.currentTimeMillis();
            inFlightChecks.remove(userId);
        }
    }

    private static void sendGetParticipant(int currentAccount, long userId) {
        try {
            if (cachedChannelId == 0 || cachedChannelAccessHash == 0 || userId <= 0) {
                inFlightChecks.remove(userId);
                return;
            }
            TLRPC.InputPeer inputPeer = MessagesController.getInstance(currentAccount).getInputPeer(userId);
            if (inputPeer == null || inputPeer instanceof TLRPC.TL_inputPeerEmpty) {
                inFlightChecks.remove(userId);
                return;
            }
            TLRPC.TL_inputChannel inputChannel = new TLRPC.TL_inputChannel();
            inputChannel.channel_id = cachedChannelId;
            inputChannel.access_hash = cachedChannelAccessHash;

            TLRPC.TL_channels_getParticipant req = new TLRPC.TL_channels_getParticipant();
            req.channel = inputChannel;
            req.participant = inputPeer;

            ConnectionsManager.getInstance(currentAccount).sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
                inFlightChecks.remove(userId);
                try {
                    if (error == null && response instanceof TLRPC.TL_channels_channelParticipant) {
                        saveMembership(userId, true);
                    } else {
                        // Cache negative result silently to avoid spamming MTProto
                        saveMembership(userId, false);
                    }
                } catch (Throwable ignored) {
                }
            }));
        } catch (Throwable ignored) {
            inFlightChecks.remove(userId);
        }
    }

    /**
     * Compact warm-palette pill badge rendered next to usernames.
     */
    public static class RazGramBadgeSpan extends ReplacementSpan {
        private final int type;
        private final String label;
        private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private LinearGradient cachedShader;
        private float cachedLeft = Float.NaN;
        private float cachedTop = Float.NaN;
        private float cachedRight = Float.NaN;
        private float cachedBottom = Float.NaN;

        public RazGramBadgeSpan(int type, String label) {
            this.type = type;
            this.label = label;
            textPaint.setTypeface(AndroidUtilities.bold());
            textPaint.setFakeBoldText(false);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setColor(type == BADGE_USER_BIO || type == BADGE_COMMUNITY || type == BADGE_USER_NAME
                    ? RazGramPrefs.COLOR_CHARCOAL_OUTLINE
                    : Color.WHITE);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(AndroidUtilities.dpf2(0.75f));
            borderPaint.setColor(type == BADGE_USER_BIO || type == BADGE_COMMUNITY || type == BADGE_USER_NAME
                    ? 0x262E2924
                    : 0x38FFFFFF);
        }

        private float getPillTextSize(Paint paint) {
            return Math.max(AndroidUtilities.dpf2(9.0f), Math.min(AndroidUtilities.dpf2(11.0f), paint.getTextSize() * 0.58f));
        }

        private float getMarginStart() {
            return AndroidUtilities.dpf2(5f);
        }

        private float getMarginEnd() {
            return AndroidUtilities.dpf2(2f);
        }

        private float getPadH() {
            return AndroidUtilities.dpf2(5.5f);
        }

        private float getPillHeight(float textSize) {
            return textSize + AndroidUtilities.dpf2(5f);
        }

        @Override
        public int getSize(@NonNull Paint paint, CharSequence text, int start, int end, @Nullable Paint.FontMetricsInt fm) {
            float ts = getPillTextSize(paint);
            textPaint.setTextSize(ts);
            float tw = textPaint.measureText(label);
            float pillW = tw + getPadH() * 2f;
            return (int) Math.ceil(getMarginStart() + pillW + getMarginEnd());
        }

        @Override
        public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end,
                         float x, int top, int y, int bottom, @NonNull Paint paint) {
            float ts = getPillTextSize(paint);
            textPaint.setTextSize(ts);
            float tw = textPaint.measureText(label);
            float padH = getPadH();
            float pillW = tw + padH * 2f;
            float h = getPillHeight(ts);
            float left = x + getMarginStart();

            Paint.FontMetrics pFm = paint.getFontMetrics();
            // Optical center aligned to the uppercase/cap midline of the surrounding name text
            float cy = y + (pFm.ascent + pFm.descent) * 0.5f;
            rect.set(left, cy - h * 0.5f, left + pillW, cy + h * 0.5f);

            if (cachedShader == null || rect.left != cachedLeft || rect.top != cachedTop
                    || rect.right != cachedRight || rect.bottom != cachedBottom) {
                int c1;
                int c2;
                switch (type) {
                    case BADGE_DEV:
                        c1 = RazGramPrefs.COLOR_CHEEK_ORANGE;
                        c2 = 0xFFD93B14;
                        break;
                    case BADGE_PRO_BIO:
                    case BADGE_LOCAL_PRO:
                        c1 = RazGramPrefs.COLOR_CHEEK_ORANGE;
                        c2 = RazGramPrefs.COLOR_SUNNY_GOLD;
                        break;
                    case BADGE_COMMUNITY:
                    case BADGE_USER_BIO:
                    case BADGE_USER_NAME:
                    default:
                        c1 = RazGramPrefs.COLOR_SAND_LIGHT;
                        c2 = RazGramPrefs.COLOR_SAND_WARM;
                        break;
                }
                cachedLeft = rect.left;
                cachedTop = rect.top;
                cachedRight = rect.right;
                cachedBottom = rect.bottom;
                cachedShader = new LinearGradient(rect.left, rect.top, rect.right, rect.bottom, c1, c2, Shader.TileMode.CLAMP);
                bgPaint.setShader(cachedShader);
            }
            float radius = h * 0.5f;
            canvas.drawRoundRect(rect, radius, radius, bgPaint);
            canvas.drawRoundRect(rect, radius, radius, borderPaint);

            Paint.FontMetrics tFm = textPaint.getFontMetrics();
            float textY = cy - (tFm.ascent + tFm.descent) * 0.5f;
            canvas.drawText(label, rect.centerX(), textY, textPaint);
        }
    }
}
