package it.belloworld.mercurygram.razgram;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.util.Base64;

import org.json.JSONArray;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.SerializedData;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.Theme;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/**
 * Local client-side preferences and cockatiel palette for RazGram.
 * Stored in global main SharedPreferences without altering core Telegram keys.
 */
public final class RazGramPrefs {

    // Palette extracted from the RazGram pixel-art cockatiel plane icon
    public static final int COLOR_CREAM_BG = 0xFFFFF7DF;
    public static final int COLOR_SAND_LIGHT = 0xFFF5E2B3;
    public static final int COLOR_SAND_WARM = 0xFFE8C67A;
    public static final int COLOR_COCKATIEL_YELLOW = 0xFFF6D838;
    public static final int COLOR_SUNNY_GOLD = 0xFFE6B81E;
    public static final int COLOR_CHEEK_ORANGE = 0xFFF05A28;
    public static final int COLOR_AMBER_ORANGE = 0xFFC84B18;
    public static final int COLOR_TAUPE_GREY = 0xFF6E685C;
    public static final int COLOR_CHARCOAL_OUTLINE = 0xFF2E2924;
    public static final int COLOR_CLASSIC_BLUE = 0xFF229AF0;

    public static final int PRESET_ORANGE = 0;
    public static final int PRESET_YELLOW = 1;
    public static final int PRESET_SAND = 2;
    public static final int PRESET_BLUE = 3;
    public static final int PRESET_CUSTOM = 4;

    // Official RazGram resources (website on GitHub Pages + channel/chat/creators)
    public static final String URL_SITE = "https://gugolavtxa20-coder.github.io/Mercurygram/";
    public static final String URL_FEATURES = "https://gugolavtxa20-coder.github.io/Mercurygram/features.html";
    public static final String URL_FAQ = "https://gugolavtxa20-coder.github.io/Mercurygram/faq.html";
    public static final String URL_PRIVACY = "https://gugolavtxa20-coder.github.io/Mercurygram/privacy.html";
    public static final String URL_CHANNEL = "https://t.me/RazGram1";
    public static final String URL_CHAT = "https://t.me/RazGram2";
    public static final String URL_CREATOR_BARDZ = "https://t.me/bardz";
    public static final String URL_CREATOR_SLISERKOPI = "https://t.me/sliserkopi";

    private static final String KEY_ACCENT_ENABLED = "rg_accent_enabled";
    private static final String KEY_ACCENT_PRESET = "rg_accent_preset";
    private static final String KEY_PIXEL_AVATAR = "rg_pixel_avatar_style";
    private static final String KEY_LOCAL_PREMIUM_BADGE = "rg_local_premium_badge";
    private static final String KEY_LOCAL_PROFILE_ACCENT = "rg_local_profile_accent";
    private static final String KEY_LOCAL_AVATAR_GLOW = "rg_local_avatar_glow";
    private static final String KEY_CUSTOM_CHAT_BG = "rg_custom_chat_bg";
    private static final String KEY_GIFTS_ENHANCED = "rg_gifts_enhanced_view";
    private static final String KEY_GIFTS_PARTICLES = "rg_gifts_particles_effect";
    private static final String KEY_COMMUNITY_BADGES = "rg_community_badges";
    private static final String KEY_COMMUNITY_USERNAME_BADGE = "rg_community_username_badge";
    private static final String KEY_AVATAR_BIRD = "rg_avatar_bird_enabled";
    private static final String KEY_CUSTOM_ACCENT_COLOR = "rg_custom_accent_color";
    private static final String KEY_LOCAL_STARS_ENABLED = "rg_local_stars_enabled";
    private static final String KEY_LOCAL_STARS_COUNT = "rg_local_stars_count";
    private static final String KEY_LOCAL_GIFTS_ENABLED = "rg_local_gifts_enabled";
    private static final String KEY_LOCAL_GIFTS_JSON = "rg_local_gifts_json";
    private static final String KEY_LOCAL_SAVED_GIFTS_TL = "rg_local_saved_gifts_tl";
    private static final String KEY_LOCAL_TRANSACTIONS_TL = "rg_local_transactions_tl";
    private static final String KEY_LOCAL_NAME_COLOR = "rg_local_name_color";
    private static final String KEY_LOCAL_NAME_EMOJI = "rg_local_name_emoji";
    private static final String KEY_LOCAL_PROFILE_COLOR = "rg_local_profile_color";
    private static final String KEY_LOCAL_PROFILE_EMOJI = "rg_local_profile_emoji";
    private static final String KEY_LOCAL_EMOJI_STATUS_ID = "rg_local_emoji_status_id";
    private static final String KEY_LOCAL_EMOJI_STATUS_UNTIL = "rg_local_emoji_status_until";
    private static final String KEY_LOCAL_EMOJI_STATUS_TL = "rg_local_emoji_status_tl";
    private static final String KEY_LOCAL_PREMIUM_MONTHS = "rg_local_premium_months";
    private static final String KEY_LOCAL_PREMIUM_UNTIL = "rg_local_premium_until";
    private static final String KEY_LOCAL_NAME_COLLECTIBLE_TL = "rg_local_name_collectible_tl";
    private static final String KEY_LOCAL_BIZ_HOURS_TL = "rg_biz_hours_tl";
    private static final String KEY_LOCAL_BIZ_LOC_TL = "rg_biz_loc_tl";
    private static final String KEY_LOCAL_BIZ_GREET_TL = "rg_biz_greet_tl";
    private static final String KEY_LOCAL_BIZ_AWAY_TL = "rg_biz_away_tl";
    private static final String KEY_LOCAL_BIZ_INTRO_TL = "rg_biz_intro_tl";
    private static final String KEY_LOCAL_GRAM_ENABLED = "rg_local_gram_enabled";
    private static final String KEY_LOCAL_GRAM_COUNT = "rg_local_gram_count";

    public static final long LOCAL_SAVED_ID_BASE = -1_000_000_000L;
    public static final String LOCAL_TX_PREFIX = "rg_local_";

    // Volatile in-memory caches to keep UI/DialogCell draws O(1) with zero disk/JSON work per frame
    private static volatile SharedPreferences cachedPrefs;
    private static volatile Boolean cachedAccentEnabled;
    private static volatile Integer cachedAccentPreset;
    private static volatile Boolean cachedPixelAvatar;
    private static volatile Boolean cachedLocalPremiumBadge;
    private static volatile Boolean cachedLocalProfileAccent;
    private static volatile Boolean cachedLocalAvatarGlow;
    private static volatile Boolean cachedCustomChatBg;
    private static volatile Boolean cachedGiftsEnhanced;
    private static volatile Boolean cachedGiftsParticles;
    private static volatile Boolean cachedCommunityBadges;
    private static volatile Boolean cachedCommunityUsernameBadge;
    private static volatile Boolean cachedAvatarBird;
    private static volatile Integer cachedCustomAccentColor;
    private static volatile Boolean cachedLocalStarsEnabled;
    private static volatile Long cachedLocalStarsCount;
    private static volatile Boolean cachedLocalGramEnabled;
    private static volatile Double cachedLocalGramCount;
    private static volatile Boolean cachedLocalGiftsEnabled;
    private static volatile ArrayList<TL_stars.SavedStarGift> cachedLocalGifts;
    private static volatile ArrayList<TL_stars.StarsTransaction> cachedLocalTransactions;
    private static volatile boolean cachedEmojiStatusLoaded = false;
    private static volatile TLRPC.EmojiStatus cachedEmojiStatus;
    private static volatile boolean preloadStarted = false;

    public static void preloadAsync() {
        if (preloadStarted) {
            return;
        }
        preloadStarted = true;
        try {
            Utilities.globalQueue.postRunnable(() -> {
                try {
                    isAccentEnabled();
                    getAccentPreset();
                    isPixelAvatarStyle();
                    isLocalPremiumBadge();
                    isLocalProfileAccent();
                    isLocalAvatarGlow();
                    isCustomChatBg();
                    isGiftsEnhancedView();
                    isGiftsParticlesEffect();
                    isCommunityBadges();
                    isCommunityUsernameBadge();
                    isAvatarBirdEnabled();
                    isLocalStarsEnabled();
                    getLocalStarsCount();
                    isLocalGramEnabled();
                    getLocalGramCount();
                    isLocalGiftsEnabled();
                    getLocalSavedGifts();
                    getLocalEmojiStatus();
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ignored) {
        }
    }

    public static boolean isLocalSavedGift(TL_stars.SavedStarGift gift) {
        return gift != null && gift.saved_id <= LOCAL_SAVED_ID_BASE;
    }

    public static boolean isLocalTransaction(TL_stars.StarsTransaction tx) {
        return tx != null && tx.id != null && tx.id.startsWith(LOCAL_TX_PREFIX);
    }

    public static boolean isLocalPremiumActive(TLRPC.User user) {
        try {
            return user != null && UserObject.isUserSelf(user) && isLocalPremiumBadge();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private RazGramPrefs() {
    }

    private static SharedPreferences prefs() {
        SharedPreferences p = cachedPrefs;
        if (p != null) {
            return p;
        }
        try {
            p = MessagesController.getGlobalMainSettings();
            if (p != null) {
                cachedPrefs = p;
            }
            return p;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean getBool(String key, boolean def) {
        try {
            SharedPreferences p = prefs();
            return p != null ? p.getBoolean(key, def) : def;
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static void putBool(String key, boolean val) {
        try {
            SharedPreferences p = prefs();
            if (p != null) p.edit().putBoolean(key, val).apply();
        } catch (Throwable ignored) {
        }
    }

    private static int getInt(String key, int def) {
        try {
            SharedPreferences p = prefs();
            return p != null ? p.getInt(key, def) : def;
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static long getLong(String key, long def) {
        try {
            SharedPreferences p = prefs();
            return p != null ? p.getLong(key, def) : def;
        } catch (Throwable ignored) {
            return def;
        }
    }

    public static boolean isAccentEnabled() {
        Boolean c = cachedAccentEnabled;
        if (c == null) {
            c = getBool(KEY_ACCENT_ENABLED, true);
            cachedAccentEnabled = c;
        }
        return c;
    }

    public static void setAccentEnabled(boolean value) {
        cachedAccentEnabled = value;
        putBool(KEY_ACCENT_ENABLED, value);
    }

    public static int getAccentPreset() {
        Integer c = cachedAccentPreset;
        if (c == null) {
            c = getInt(KEY_ACCENT_PRESET, PRESET_ORANGE);
            cachedAccentPreset = c;
        }
        return c;
    }

    public static void setAccentPreset(int preset) {
        cachedAccentPreset = preset;
        try {
            SharedPreferences p = prefs();
            if (p != null) p.edit().putInt(KEY_ACCENT_PRESET, preset).apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isPixelAvatarStyle() {
        Boolean c = cachedPixelAvatar;
        if (c == null) {
            c = getBool(KEY_PIXEL_AVATAR, true);
            cachedPixelAvatar = c;
        }
        return c;
    }

    public static void setPixelAvatarStyle(boolean value) {
        cachedPixelAvatar = value;
        putBool(KEY_PIXEL_AVATAR, value);
    }

    public static boolean isLocalPremiumBadge() {
        Boolean c = cachedLocalPremiumBadge;
        if (c == null) {
            c = getBool(KEY_LOCAL_PREMIUM_BADGE, true);
            cachedLocalPremiumBadge = c;
        }
        return c;
    }

    public static void setLocalPremiumBadge(boolean value) {
        cachedLocalPremiumBadge = value;
        putBool(KEY_LOCAL_PREMIUM_BADGE, value);
    }

    public static boolean isLocalProfileAccent() {
        Boolean c = cachedLocalProfileAccent;
        if (c == null) {
            c = getBool(KEY_LOCAL_PROFILE_ACCENT, true);
            cachedLocalProfileAccent = c;
        }
        return c;
    }

    public static void setLocalProfileAccent(boolean value) {
        cachedLocalProfileAccent = value;
        putBool(KEY_LOCAL_PROFILE_ACCENT, value);
    }

    public static boolean isGiftsEnhancedView() {
        Boolean c = cachedGiftsEnhanced;
        if (c == null) {
            c = getBool(KEY_GIFTS_ENHANCED, true);
            cachedGiftsEnhanced = c;
        }
        return c;
    }

    public static void setGiftsEnhancedView(boolean value) {
        cachedGiftsEnhanced = value;
        putBool(KEY_GIFTS_ENHANCED, value);
    }

    public static boolean isGiftsParticlesEffect() {
        Boolean c = cachedGiftsParticles;
        if (c == null) {
            c = getBool(KEY_GIFTS_PARTICLES, true);
            cachedGiftsParticles = c;
        }
        return c;
    }

    public static void setGiftsParticlesEffect(boolean value) {
        cachedGiftsParticles = value;
        putBool(KEY_GIFTS_PARTICLES, value);
    }

    public static boolean isLocalAvatarGlow() {
        Boolean c = cachedLocalAvatarGlow;
        if (c == null) {
            c = getBool(KEY_LOCAL_AVATAR_GLOW, true);
            cachedLocalAvatarGlow = c;
        }
        return c;
    }

    public static void setLocalAvatarGlow(boolean value) {
        cachedLocalAvatarGlow = value;
        putBool(KEY_LOCAL_AVATAR_GLOW, value);
    }

    public static boolean isCustomChatBg() {
        Boolean c = cachedCustomChatBg;
        if (c == null) {
            c = getBool(KEY_CUSTOM_CHAT_BG, false);
            cachedCustomChatBg = c;
        }
        return c;
    }

    public static void setCustomChatBg(boolean value) {
        cachedCustomChatBg = value;
        putBool(KEY_CUSTOM_CHAT_BG, value);
    }

    public static boolean isCommunityBadges() {
        Boolean c = cachedCommunityBadges;
        if (c == null) {
            c = getBool(KEY_COMMUNITY_BADGES, true);
            cachedCommunityBadges = c;
        }
        return c;
    }

    public static void setCommunityBadges(boolean value) {
        cachedCommunityBadges = value;
        putBool(KEY_COMMUNITY_BADGES, value);
    }

    public static boolean isCommunityUsernameBadge() {
        Boolean c = cachedCommunityUsernameBadge;
        if (c == null) {
            c = getBool(KEY_COMMUNITY_USERNAME_BADGE, true);
            cachedCommunityUsernameBadge = c;
        }
        return c;
    }

    public static void setCommunityUsernameBadge(boolean value) {
        cachedCommunityUsernameBadge = value;
        putBool(KEY_COMMUNITY_USERNAME_BADGE, value);
    }

    public static boolean isAvatarBirdEnabled() {
        Boolean c = cachedAvatarBird;
        if (c == null) {
            c = getBool(KEY_AVATAR_BIRD, true);
            cachedAvatarBird = c;
        }
        return c;
    }

    public static void setAvatarBirdEnabled(boolean value) {
        cachedAvatarBird = value;
        putBool(KEY_AVATAR_BIRD, value);
    }

    public static int getCustomAccentColor() {
        Integer c = cachedCustomAccentColor;
        if (c == null) {
            c = getInt(KEY_CUSTOM_ACCENT_COLOR, COLOR_CHEEK_ORANGE);
            cachedCustomAccentColor = c;
        }
        return c;
    }

    public static void setCustomAccentColor(int color) {
        cachedCustomAccentColor = color;
        cachedAccentPreset = PRESET_CUSTOM;
        cachedAccentEnabled = true;
        try {
            SharedPreferences p = prefs();
            if (p != null) {
                p.edit()
                        .putInt(KEY_CUSTOM_ACCENT_COLOR, color)
                        .putInt(KEY_ACCENT_PRESET, PRESET_CUSTOM)
                        .putBoolean(KEY_ACCENT_ENABLED, true)
                        .apply();
            }
        } catch (Throwable ignored) {
        }
    }

    // --- Local Stars (visible only on this device) ---
    public static boolean isLocalStarsEnabled() {
        Boolean c = cachedLocalStarsEnabled;
        if (c == null) {
            c = getBool(KEY_LOCAL_STARS_ENABLED, false);
            cachedLocalStarsEnabled = c;
        }
        return c;
    }

    public static void setLocalStarsEnabled(boolean value) {
        cachedLocalStarsEnabled = value;
        putBool(KEY_LOCAL_STARS_ENABLED, value);
    }

    public static long getLocalStarsCount() {
        Long c = cachedLocalStarsCount;
        if (c == null) {
            c = Math.max(0L, getLong(KEY_LOCAL_STARS_COUNT, 1000L));
            cachedLocalStarsCount = c;
        }
        return c;
    }

    public static void setLocalStarsCount(long count) {
        long safe = Math.max(0L, count);
        cachedLocalStarsCount = safe;
        try {
            SharedPreferences p = prefs();
            if (p != null) p.edit().putLong(KEY_LOCAL_STARS_COUNT, safe).apply();
        } catch (Throwable ignored) {
        }
    }

    // --- Local Visual Gram Currency (no real blockchain / wallet transactions) ---
    public static boolean isLocalGramEnabled() {
        Boolean c = cachedLocalGramEnabled;
        if (c == null) {
            c = getBool(KEY_LOCAL_GRAM_ENABLED, true);
            cachedLocalGramEnabled = c;
        }
        return c;
    }

    public static void setLocalGramEnabled(boolean value) {
        cachedLocalGramEnabled = value;
        putBool(KEY_LOCAL_GRAM_ENABLED, value);
    }

    public static double getLocalGramCount() {
        Double c = cachedLocalGramCount;
        if (c == null) {
            double val = 1000.0;
            try {
                SharedPreferences p = prefs();
                if (p != null) {
                    String s = p.getString(KEY_LOCAL_GRAM_COUNT, "1000");
                    if (s != null && !s.isEmpty()) {
                        val = Math.max(0.0, Double.parseDouble(s.replace(',', '.')));
                    }
                }
            } catch (Throwable ignored) {
            }
            c = val;
            cachedLocalGramCount = c;
        }
        return c;
    }

    public static void setLocalGramCount(double count) {
        double safe = Double.isNaN(count) || Double.isInfinite(count) ? 0.0 : Math.max(0.0, count);
        cachedLocalGramCount = safe;
        try {
            SharedPreferences p = prefs();
            if (p != null) p.edit().putString(KEY_LOCAL_GRAM_COUNT, String.valueOf(safe)).apply();
        } catch (Throwable ignored) {
        }
    }

    public static boolean spendLocalGram(double amount) {
        if (amount <= 0) return true;
        double cur = getLocalGramCount();
        if (cur < amount) return false;
        setLocalGramCount(Math.max(0.0, cur - amount));
        return true;
    }

    public static String formatGramAmount(double amount) {
        if (Math.abs(amount - Math.rint(amount)) < 0.001) {
            return String.format(Locale.US, "%,.0f", amount);
        }
        return String.format(Locale.US, "%,.2f", amount);
    }

    public static String extractNftSlug(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        int idx = s.toLowerCase(Locale.US).indexOf("/nft/");
        if (idx >= 0) {
            s = s.substring(idx + 5);
        } else if (s.toLowerCase(Locale.US).startsWith("nft/")) {
            s = s.substring(4);
        }
        if (s.startsWith("@")) {
            s = s.substring(1);
        }
        int q = s.indexOf('?');
        if (q >= 0) s = s.substring(0, q);
        int h = s.indexOf('#');
        if (h >= 0) s = s.substring(0, h);
        return s.trim();
    }

    public static synchronized boolean updateLocalGiftNumber(long savedId, int newNum) {
        if (newNum < 1) return false;
        ArrayList<TL_stars.SavedStarGift> list = getLocalSavedGifts();
        for (int i = 0; i < list.size(); i++) {
            TL_stars.SavedStarGift sg = list.get(i);
            if (sg != null && sg.saved_id == savedId && sg.gift != null) {
                sg.gift.num = newNum;
                sg.gift_num = newNum;
                cachedLocalGifts = new ArrayList<>(list);
                saveLocalSavedGifts(list);
                return true;
            }
        }
        return false;
    }

    public static synchronized TL_stars.TL_savedStarGift duplicateLocalGift(TL_stars.SavedStarGift source, long selfId, int customNum) {
        if (source == null || source.gift == null) return null;
        TL_stars.StarGift copy = sanitizeLocalStarGift(source.gift, selfId, true);
        if (copy == null) return null;
        int nextNum = customNum > 0 ? customNum : Math.max(1, source.gift.num + 1);
        copy.num = nextNum;
        TL_stars.TL_savedStarGift saved = new TL_stars.TL_savedStarGift();
        saved.saved_id = LOCAL_SAVED_ID_BASE - System.currentTimeMillis() - (long) (Math.random() * 10000);
        saved.flags |= 2048; // FLAG_11 saved_id
        saved.gift = copy;
        saved.gift_num = nextNum;
        saved.date = (int) (System.currentTimeMillis() / 1000L);
        saved.convert_stars = copy.convert_stars;
        if (copy.convert_stars > 0) saved.flags |= 16;
        saved.unsaved = false;
        saved.pinned_to_top = false;
        if (selfId != 0L) {
            TLRPC.TL_peerUser p = new TLRPC.TL_peerUser();
            p.user_id = selfId;
            saved.from_id = p;
            saved.flags |= 2;
        }
        setLocalGiftsEnabled(true);
        addLocalSavedGift(saved);
        return saved;
    }

    public static synchronized TL_stars.TL_savedStarGift addLocalRareGift(TL_stars.StarGift gift, long selfId, int customNum) {
        if (gift == null) return null;
        TL_stars.StarGift copy = sanitizeLocalStarGift(gift, selfId, true);
        if (copy == null) return null;
        if (customNum > 0) {
            copy.num = customNum;
        } else if (copy.num <= 0) {
            copy.num = 1;
        }
        TL_stars.TL_savedStarGift saved = new TL_stars.TL_savedStarGift();
        saved.saved_id = LOCAL_SAVED_ID_BASE - System.currentTimeMillis() - (long) (Math.random() * 10000);
        saved.flags |= 2048;
        saved.gift = copy;
        saved.gift_num = copy.num;
        saved.date = (int) (System.currentTimeMillis() / 1000L);
        saved.convert_stars = copy.convert_stars;
        if (copy.convert_stars > 0) saved.flags |= 16;
        saved.unsaved = false;
        saved.pinned_to_top = false;
        if (selfId != 0L) {
            TLRPC.TL_peerUser p = new TLRPC.TL_peerUser();
            p.user_id = selfId;
            saved.from_id = p;
            saved.flags |= 2;
        }
        setLocalGiftsEnabled(true);
        addLocalSavedGift(saved);
        return saved;
    }

    // --- Local Native SavedStarGifts (serialized as real TL_stars.SavedStarGift) ---
    public static boolean isLocalGiftsEnabled() {
        Boolean c = cachedLocalGiftsEnabled;
        if (c == null) {
            c = getBool(KEY_LOCAL_GIFTS_ENABLED, true);
            cachedLocalGiftsEnabled = c;
        }
        return c;
    }

    public static void setLocalGiftsEnabled(boolean value) {
        cachedLocalGiftsEnabled = value;
        putBool(KEY_LOCAL_GIFTS_ENABLED, value);
    }

    public static synchronized ArrayList<TL_stars.SavedStarGift> getLocalSavedGifts() {
        if (cachedLocalGifts != null) {
            return new ArrayList<>(cachedLocalGifts);
        }
        ArrayList<TL_stars.SavedStarGift> list = new ArrayList<>();
        try {
            SharedPreferences p = prefs();
            String json = p != null ? p.getString(KEY_LOCAL_SAVED_GIFTS_TL, "") : "";
            if (json != null && !json.isEmpty()) {
                JSONArray arr = new JSONArray(json);
                for (int i = 0; i < arr.length(); i++) {
                    String b64 = arr.optString(i, null);
                    if (b64 == null || b64.isEmpty()) continue;
                    byte[] bytes = Base64.decode(b64, Base64.NO_WRAP);
                    SerializedData data = new SerializedData(bytes);
                    try {
                        int ctor = data.readInt32(false);
                        TL_stars.SavedStarGift g = TL_stars.SavedStarGift.TLdeserialize(data, ctor, false);
                        if (g != null && g.gift != null) {
                            g.pinned_to_top = false; // never orbit around avatar
                            long selfId = 0L;
                            try {
                                selfId = UserConfig.getInstance(UserConfig.selectedAccount).getClientUserId();
                            } catch (Throwable ignored) {
                            }
                            g.gift = sanitizeLocalStarGift(g.gift, selfId, false);
                            list.add(g);
                        }
                    } finally {
                        data.cleanup();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        cachedLocalGifts = list;
        return new ArrayList<>(list);
    }

    public static int getLocalSavedGiftsCount() {
        ArrayList<TL_stars.SavedStarGift> c = cachedLocalGifts;
        if (c != null) {
            return c.size();
        }
        return getLocalSavedGifts().size();
    }

    public static synchronized void addLocalSavedGift(TL_stars.SavedStarGift gift) {
        if (gift == null) return;
        gift.pinned_to_top = false;
        ArrayList<TL_stars.SavedStarGift> list = getLocalSavedGifts();
        list.add(0, gift);
        cachedLocalGifts = new ArrayList<>(list);
        saveLocalSavedGifts(list);
    }

    public static synchronized void updateLocalSavedGift(TL_stars.SavedStarGift updated) {
        if (updated == null) return;
        updated.pinned_to_top = false;
        ArrayList<TL_stars.SavedStarGift> list = getLocalSavedGifts();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).saved_id == updated.saved_id) {
                list.set(i, updated);
                cachedLocalGifts = new ArrayList<>(list);
                saveLocalSavedGifts(list);
                return;
            }
        }
    }

    public static synchronized void removeLocalSavedGift(long savedId) {
        ArrayList<TL_stars.SavedStarGift> list = getLocalSavedGifts();
        boolean changed = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).saved_id == savedId) {
                list.remove(i);
                changed = true;
            }
        }
        if (changed) {
            cachedLocalGifts = new ArrayList<>(list);
            saveLocalSavedGifts(list);
        }
    }

    public static synchronized void clearLocalGifts() {
        cachedLocalGifts = new ArrayList<>();
        try {
            SharedPreferences p = prefs();
            if (p != null) {
                p.edit()
                        .remove(KEY_LOCAL_GIFTS_JSON)
                        .remove(KEY_LOCAL_SAVED_GIFTS_TL)
                        .apply();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void saveLocalSavedGifts(ArrayList<TL_stars.SavedStarGift> list) {
        try {
            SharedPreferences p = prefs();
            if (p == null) return;
            JSONArray arr = new JSONArray();
            for (int i = 0; i < list.size(); i++) {
                TL_stars.SavedStarGift g = list.get(i);
                if (g == null) continue;
                SerializedData data = new SerializedData();
                try {
                    g.serializeToStream(data);
                    byte[] bytes = data.toByteArray();
                    arr.put(Base64.encodeToString(bytes, Base64.NO_WRAP));
                } finally {
                    data.cleanup();
                }
            }
            p.edit().putString(KEY_LOCAL_SAVED_GIFTS_TL, arr.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    // --- Local Native Stars Transactions (serialized as real TL_stars.StarsTransaction) ---
    public static synchronized ArrayList<TL_stars.StarsTransaction> getLocalTransactions(int type) {
        if (cachedLocalTransactions == null) {
            ArrayList<TL_stars.StarsTransaction> loaded = new ArrayList<>();
            try {
                SharedPreferences p = prefs();
                String json = p != null ? p.getString(KEY_LOCAL_TRANSACTIONS_TL, "") : "";
                if (json != null && !json.isEmpty()) {
                    JSONArray arr = new JSONArray(json);
                    for (int i = 0; i < arr.length(); i++) {
                        String b64 = arr.optString(i, null);
                        if (b64 == null || b64.isEmpty()) continue;
                        byte[] bytes = Base64.decode(b64, Base64.NO_WRAP);
                        SerializedData data = new SerializedData(bytes);
                        try {
                            int ctor = data.readInt32(false);
                            TL_stars.StarsTransaction tx = TL_stars.StarsTransaction.TLdeserialize(data, ctor, false);
                            if (tx != null && tx.amount != null) {
                                loaded.add(tx);
                            }
                        } finally {
                            data.cleanup();
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            cachedLocalTransactions = loaded;
        }
        ArrayList<TL_stars.StarsTransaction> out = new ArrayList<>();
        for (int i = 0; i < cachedLocalTransactions.size(); i++) {
            TL_stars.StarsTransaction tx = cachedLocalTransactions.get(i);
            if (tx == null || tx.amount == null) continue;
            if (type == 1 && tx.amount.amount <= 0) continue;
            if (type == 2 && tx.amount.amount >= 0) continue;
            out.add(tx);
        }
        return out;
    }

    public static synchronized void addLocalTransaction(TL_stars.StarsTransaction tx) {
        if (tx == null) return;
        ArrayList<TL_stars.StarsTransaction> list = getLocalTransactions(0);
        list.add(0, tx);
        while (list.size() > 100) {
            list.remove(list.size() - 1);
        }
        cachedLocalTransactions = new ArrayList<>(list);
        saveLocalTransactions(list);
    }

    public static synchronized void clearLocalTransactions() {
        cachedLocalTransactions = new ArrayList<>();
        try {
            SharedPreferences p = prefs();
            if (p != null) p.edit().remove(KEY_LOCAL_TRANSACTIONS_TL).apply();
        } catch (Throwable ignored) {
        }
    }

    private static void saveLocalTransactions(ArrayList<TL_stars.StarsTransaction> list) {
        try {
            SharedPreferences p = prefs();
            if (p == null) return;
            JSONArray arr = new JSONArray();
            for (int i = 0; i < list.size(); i++) {
                TL_stars.StarsTransaction tx = list.get(i);
                if (tx == null) continue;
                SerializedData data = new SerializedData();
                try {
                    tx.serializeToStream(data);
                    byte[] bytes = data.toByteArray();
                    arr.put(Base64.encodeToString(bytes, Base64.NO_WRAP));
                } finally {
                    data.cleanup();
                }
            }
            p.edit().putString(KEY_LOCAL_TRANSACTIONS_TL, arr.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    // --- Saved Local Profile / Name Style & Full Emoji Status (regular + collectible NFT with backdrop!) ---
    public static void saveLocalNameStyle(int colorId, long emojiId) {
        try {
            SharedPreferences p = prefs();
            if (p != null) {
                p.edit()
                        .putInt(KEY_LOCAL_NAME_COLOR, colorId)
                        .putLong(KEY_LOCAL_NAME_EMOJI, emojiId)
                        .apply();
            }
        } catch (Throwable ignored) {
        }
    }

    public static void saveLocalProfileStyle(int colorId, long emojiId) {
        try {
            SharedPreferences p = prefs();
            if (p != null) {
                p.edit()
                        .putInt(KEY_LOCAL_PROFILE_COLOR, colorId)
                        .putLong(KEY_LOCAL_PROFILE_EMOJI, emojiId)
                        .apply();
            }
        } catch (Throwable ignored) {
        }
    }

    public static void saveLocalEmojiStatus(long documentId, int until) {
        if (documentId == 0L) {
            saveLocalEmojiStatus(null);
            return;
        }
        TLRPC.TL_emojiStatus status = new TLRPC.TL_emojiStatus();
        status.document_id = documentId;
        if (until > 0) {
            status.flags |= 1;
            status.until = until;
        }
        saveLocalEmojiStatus(status);
    }

    public static void saveLocalEmojiStatus(TLRPC.EmojiStatus status) {
        if (status instanceof TLRPC.TL_emojiStatusEmpty) {
            status = null;
        }
        cachedEmojiStatus = status;
        cachedEmojiStatusLoaded = true;
        try {
            SharedPreferences p = prefs();
            if (p == null) return;
            SharedPreferences.Editor ed = p.edit();
            if (status == null) {
                ed.remove(KEY_LOCAL_EMOJI_STATUS_TL);
                ed.remove(KEY_LOCAL_EMOJI_STATUS_ID);
                ed.remove(KEY_LOCAL_EMOJI_STATUS_UNTIL);
            } else {
                // Ensure strings on TL_emojiStatusCollectible are never null before serializeToStream
                if (status instanceof TLRPC.TL_emojiStatusCollectible) {
                    TLRPC.TL_emojiStatusCollectible c = (TLRPC.TL_emojiStatusCollectible) status;
                    if (c.title == null) c.title = "";
                    if (c.slug == null) c.slug = "";
                }
                SerializedData data = new SerializedData();
                try {
                    status.serializeToStream(data);
                    byte[] bytes = data.toByteArray();
                    ed.putString(KEY_LOCAL_EMOJI_STATUS_TL, Base64.encodeToString(bytes, Base64.NO_WRAP));
                } finally {
                    data.cleanup();
                }
                if (status instanceof TLRPC.TL_emojiStatus) {
                    TLRPC.TL_emojiStatus es = (TLRPC.TL_emojiStatus) status;
                    ed.putLong(KEY_LOCAL_EMOJI_STATUS_ID, es.document_id);
                    ed.putInt(KEY_LOCAL_EMOJI_STATUS_UNTIL, es.until);
                } else if (status instanceof TLRPC.TL_emojiStatusCollectible) {
                    TLRPC.TL_emojiStatusCollectible cs = (TLRPC.TL_emojiStatusCollectible) status;
                    ed.putLong(KEY_LOCAL_EMOJI_STATUS_ID, cs.document_id);
                    ed.putInt(KEY_LOCAL_EMOJI_STATUS_UNTIL, cs.until);
                }
            }
            ed.apply();
        } catch (Throwable ignored) {
        }
    }

    public static TLRPC.EmojiStatus getLocalEmojiStatus() {
        if (cachedEmojiStatusLoaded) {
            return cachedEmojiStatus;
        }
        TLRPC.EmojiStatus result = null;
        try {
            SharedPreferences p = prefs();
            if (p != null) {
                String b64 = p.getString(KEY_LOCAL_EMOJI_STATUS_TL, "");
                if (b64 != null && !b64.isEmpty()) {
                    byte[] bytes = Base64.decode(b64, Base64.NO_WRAP);
                    SerializedData data = new SerializedData(bytes);
                    try {
                        int ctor = data.readInt32(false);
                        TLRPC.EmojiStatus decoded = TLRPC.EmojiStatus.TLdeserialize(data, ctor, false);
                        if (decoded != null && !(decoded instanceof TLRPC.TL_emojiStatusEmpty)) {
                            result = decoded;
                        }
                    } finally {
                        data.cleanup();
                    }
                } else {
                    long docId = p.getLong(KEY_LOCAL_EMOJI_STATUS_ID, 0L);
                    int until = p.getInt(KEY_LOCAL_EMOJI_STATUS_UNTIL, 0);
                    if (docId != 0L) {
                        TLRPC.TL_emojiStatus status = new TLRPC.TL_emojiStatus();
                        status.document_id = docId;
                        if (until > 0) {
                            status.flags |= 1;
                            status.until = until;
                        }
                        result = status;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        cachedEmojiStatus = result;
        cachedEmojiStatusLoaded = true;
        return result;
    }

    public static long getLocalEmojiStatusDocumentId() {
        TLRPC.EmojiStatus status = getLocalEmojiStatus();
        if (status instanceof TLRPC.TL_emojiStatusCollectible) {
            return ((TLRPC.TL_emojiStatusCollectible) status).document_id;
        } else if (status instanceof TLRPC.TL_emojiStatus) {
            return ((TLRPC.TL_emojiStatus) status).document_id;
        }
        return 0L;
    }

    public static int getLocalEmojiStatusUntil() {
        TLRPC.EmojiStatus status = getLocalEmojiStatus();
        if (status instanceof TLRPC.TL_emojiStatusCollectible) {
            return ((TLRPC.TL_emojiStatusCollectible) status).until;
        } else if (status instanceof TLRPC.TL_emojiStatus) {
            return ((TLRPC.TL_emojiStatus) status).until;
        }
        return 0;
    }

    public static TL_stars.StarGift sanitizeLocalStarGift(TL_stars.StarGift source, long selfId, boolean cloneFirst) {
        if (source == null) {
            return null;
        }
        TL_stars.StarGift target = source;
        if (cloneFirst) {
            try {
                SerializedData data = new SerializedData();
                try {
                    source.serializeToStream(data);
                    byte[] bytes = data.toByteArray();
                    SerializedData read = new SerializedData(bytes);
                    try {
                        int ctor = read.readInt32(false);
                        TL_stars.StarGift cloned = TL_stars.StarGift.TLdeserialize(read, ctor, false);
                        if (cloned != null) {
                            target = cloned;
                        }
                    } finally {
                        read.cleanup();
                    }
                } finally {
                    data.cleanup();
                }
            } catch (Throwable ignored) {
            }
        }
        // Clear all resale / marketplace flags so profile grid & StarGiftSheet treat it as owned
        target.resell_amount = null;
        target.availability_resale = 0;
        target.onchain_sale = false;
        target.fixed_sale = false;
        target.my_sale = false;
        target.resale_ton_only = false;
        target.flags &= ~(TLObject.FLAG_4 | TLObject.FLAG_7 | TLObject.FLAG_17 | TLObject.FLAG_19 | TLObject.FLAG_21);
        target.owner_name = null;
        target.owner_address = null;
        target.flags &= ~(2 | 4);
        if (selfId != 0L) {
            TLRPC.TL_peerUser owner = new TLRPC.TL_peerUser();
            owner.user_id = selfId;
            target.owner_id = owner;
            target.flags |= 1;
        }
        return target;
    }

    // --- Local Premium Duration / Expiry (managed directly on official PremiumPreviewFragment) ---
    public static int getLocalPremiumMonths() {
        return Math.max(1, getInt(KEY_LOCAL_PREMIUM_MONTHS, 12));
    }

    public static long getLocalPremiumUntil() {
        long saved = getLong(KEY_LOCAL_PREMIUM_UNTIL, 0L);
        if (saved <= 0L) {
            long nowSec = System.currentTimeMillis() / 1000L;
            return nowSec + getLocalPremiumMonths() * 30L * 86400L;
        }
        return saved;
    }

    public static long activateLocalPremium(int months) {
        int safeMonths = months > 0 ? months : 12;
        long nowSec = System.currentTimeMillis() / 1000L;
        long currentUntil = getLong(KEY_LOCAL_PREMIUM_UNTIL, 0L);
        long base = (isLocalPremiumBadge() && currentUntil > nowSec) ? currentUntil : nowSec;
        long newUntil = base + safeMonths * 30L * 86400L;
        setLocalPremiumBadge(true);
        try {
            SharedPreferences p = prefs();
            if (p != null) {
                p.edit()
                        .putBoolean(KEY_LOCAL_PREMIUM_BADGE, true)
                        .putInt(KEY_LOCAL_PREMIUM_MONTHS, safeMonths)
                        .putLong(KEY_LOCAL_PREMIUM_UNTIL, newUntil)
                        .apply();
            }
        } catch (Throwable ignored) {
        }
        return newUntil;
    }

    public static String formatLocalPremiumUntil() {
        try {
            long ms = getLocalPremiumUntil() * 1000L;
            return new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date(ms));
        } catch (Throwable ignored) {
            return "";
        }
    }

    // --- Local Name Collectible PeerColor persistence ---
    public static void saveLocalNameCollectible(TLRPC.PeerColor color) {
        try {
            SharedPreferences p = prefs();
            if (p == null) return;
            if (color == null || !(color instanceof TLRPC.TL_peerColorCollectible)) {
                p.edit().remove(KEY_LOCAL_NAME_COLLECTIBLE_TL).apply();
                return;
            }
            SerializedData data = new SerializedData();
            try {
                color.serializeToStream(data);
                p.edit().putString(KEY_LOCAL_NAME_COLLECTIBLE_TL, Base64.encodeToString(data.toByteArray(), Base64.NO_WRAP)).apply();
            } finally {
                data.cleanup();
            }
        } catch (Throwable ignored) {
        }
    }

    public static TLRPC.PeerColor getLocalNameCollectible() {
        try {
            SharedPreferences p = prefs();
            String b64 = p != null ? p.getString(KEY_LOCAL_NAME_COLLECTIBLE_TL, "") : "";
            if (b64 != null && !b64.isEmpty()) {
                byte[] bytes = Base64.decode(b64, Base64.NO_WRAP);
                SerializedData data = new SerializedData(bytes);
                try {
                    int ctor = data.readInt32(false);
                    return TLRPC.PeerColor.TLdeserialize(data, ctor, false);
                } finally {
                    data.cleanup();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // --- Local Telegram Business persistence (serialized real TL_account objects) ---
    private static void saveTLPref(String key, TLObject obj) {
        try {
            SharedPreferences p = prefs();
            if (p == null) return;
            if (obj == null) {
                p.edit().remove(key).apply();
                return;
            }
            SerializedData data = new SerializedData();
            try {
                obj.serializeToStream(data);
                p.edit().putString(key, Base64.encodeToString(data.toByteArray(), Base64.NO_WRAP)).apply();
            } finally {
                data.cleanup();
            }
        } catch (Throwable ignored) {
        }
    }

    private static SerializedData openTLPref(String key) {
        try {
            SharedPreferences p = prefs();
            String b64 = p != null ? p.getString(key, "") : "";
            if (b64 != null && !b64.isEmpty()) {
                byte[] bytes = Base64.decode(b64, Base64.NO_WRAP);
                return new SerializedData(bytes);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static void saveLocalBusinessWorkHours(TL_account.TL_businessWorkHours obj) {
        saveTLPref(KEY_LOCAL_BIZ_HOURS_TL, obj);
    }

    public static void saveLocalBusinessLocation(TLRPC.TL_businessLocation obj) {
        saveTLPref(KEY_LOCAL_BIZ_LOC_TL, obj);
    }

    public static void saveLocalBusinessGreeting(TL_account.TL_businessGreetingMessage obj) {
        saveTLPref(KEY_LOCAL_BIZ_GREET_TL, obj);
    }

    public static void saveLocalBusinessAway(TL_account.TL_businessAwayMessage obj) {
        saveTLPref(KEY_LOCAL_BIZ_AWAY_TL, obj);
    }

    public static void saveLocalBusinessIntro(TL_account.TL_businessIntro obj) {
        saveTLPref(KEY_LOCAL_BIZ_INTRO_TL, obj);
    }

    public static void applySavedBusinessSettings(TLRPC.UserFull userFull) {
        try {
            if (userFull == null || !isLocalPremiumBadge()) {
                return;
            }
            SerializedData d;
            if (userFull.business_work_hours == null && (d = openTLPref(KEY_LOCAL_BIZ_HOURS_TL)) != null) {
                try {
                    int ctor = d.readInt32(false);
                    TL_account.TL_businessWorkHours wh = TL_account.TL_businessWorkHours.TLdeserialize(d, ctor, false);
                    if (wh != null) { userFull.business_work_hours = wh; userFull.flags2 |= 1; }
                } finally { d.cleanup(); }
            }
            if (userFull.business_location == null && (d = openTLPref(KEY_LOCAL_BIZ_LOC_TL)) != null) {
                try {
                    int ctor = d.readInt32(false);
                    TLRPC.TL_businessLocation loc = TLRPC.TL_businessLocation.TLdeserialize(d, ctor, false);
                    if (loc != null) { userFull.business_location = loc; userFull.flags2 |= 2; }
                } finally { d.cleanup(); }
            }
            if (userFull.business_greeting_message == null && (d = openTLPref(KEY_LOCAL_BIZ_GREET_TL)) != null) {
                try {
                    int ctor = d.readInt32(false);
                    TL_account.TL_businessGreetingMessage gm = TL_account.TL_businessGreetingMessage.TLdeserialize(d, ctor, false);
                    if (gm != null) { userFull.business_greeting_message = gm; userFull.flags2 |= 4; }
                } finally { d.cleanup(); }
            }
            if (userFull.business_away_message == null && (d = openTLPref(KEY_LOCAL_BIZ_AWAY_TL)) != null) {
                try {
                    int ctor = d.readInt32(false);
                    TL_account.TL_businessAwayMessage am = TL_account.TL_businessAwayMessage.TLdeserialize(d, ctor, false);
                    if (am != null) { userFull.business_away_message = am; userFull.flags2 |= 8; }
                } finally { d.cleanup(); }
            }
            if (userFull.business_intro == null && (d = openTLPref(KEY_LOCAL_BIZ_INTRO_TL)) != null) {
                try {
                    int ctor = d.readInt32(false);
                    TL_account.TL_businessIntro bi = TL_account.TL_businessIntro.TLdeserialize(d, ctor, false);
                    if (bi != null) { userFull.business_intro = bi; userFull.flags2 |= 16; }
                } finally { d.cleanup(); }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void applySavedProfileStyle(TLRPC.User me) {
        try {
            if (me == null || !UserObject.isUserSelf(me) || !isLocalPremiumBadge()) {
                return;
            }
            if (!me.premium) {
                TLRPC.EmojiStatus savedStatus = getLocalEmojiStatus();
                if (savedStatus != null) {
                    me.emoji_status = savedStatus;
                    me.flags2 |= 1024;
                }
            }
            TLRPC.PeerColor savedNameCollectible = getLocalNameCollectible();
            if (savedNameCollectible != null) {
                me.color = savedNameCollectible;
                me.flags2 |= 256;
            } else {
                int nameColor = getInt(KEY_LOCAL_NAME_COLOR, -1);
                long nameEmoji = getLong(KEY_LOCAL_NAME_EMOJI, 0L);
                if (nameColor >= 0 || nameEmoji != 0L) {
                    if (!(me.color instanceof TLRPC.TL_peerColor)) {
                        me.color = new TLRPC.TL_peerColor();
                    }
                    if (nameColor >= 0) {
                        me.color.flags |= 1;
                        me.color.color = nameColor;
                        me.flags2 |= 256;
                    }
                    if (nameEmoji != 0L) {
                        me.color.flags |= 2;
                        me.color.background_emoji_id = nameEmoji;
                        me.flags2 |= 256;
                    }
                }
            }
            int profileColor = getInt(KEY_LOCAL_PROFILE_COLOR, -1);
            long profileEmoji = getLong(KEY_LOCAL_PROFILE_EMOJI, 0L);
            if (profileColor >= 0 || profileEmoji != 0L) {
                if (!(me.profile_color instanceof TLRPC.TL_peerColor)) {
                    me.profile_color = new TLRPC.TL_peerColor();
                }
                if (profileColor >= 0) {
                    me.profile_color.flags |= 1;
                    me.profile_color.color = profileColor;
                    me.flags2 |= 512;
                }
                if (profileEmoji != 0L) {
                    me.profile_color.flags |= 2;
                    me.profile_color.background_emoji_id = profileEmoji;
                    me.flags2 |= 512;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static int getAccentColor() {
        if (!isAccentEnabled()) {
            return Theme.getColor(Theme.key_featuredStickers_addButton);
        }
        switch (getAccentPreset()) {
            case PRESET_YELLOW:
                return COLOR_SUNNY_GOLD;
            case PRESET_SAND:
                return 0xFFB98B56;
            case PRESET_BLUE:
                return COLOR_CLASSIC_BLUE;
            case PRESET_CUSTOM:
                return getCustomAccentColor();
            case PRESET_ORANGE:
            default:
                return COLOR_CHEEK_ORANGE;
        }
    }

    public static int getAccentColorEnd() {
        if (!isAccentEnabled()) {
            return Theme.getColor(Theme.key_featuredStickers_addButton2);
        }
        switch (getAccentPreset()) {
            case PRESET_YELLOW:
                return COLOR_CHEEK_ORANGE;
            case PRESET_SAND:
                return 0xFF8E673E;
            case PRESET_BLUE:
                return 0xFF1A7AD4;
            case PRESET_CUSTOM: {
                int c = getCustomAccentColor();
                return Color.rgb(
                        Math.min(255, (Color.red(c) * 3 + 255) / 4),
                        Math.min(255, (Color.green(c) * 3 + 220) / 4),
                        Math.min(255, (Color.blue(c) * 3 + 120) / 4)
                );
            }
            case PRESET_ORANGE:
            default:
                return COLOR_COCKATIEL_YELLOW;
        }
    }

    public static int getAccentTextColor() {
        if (!isAccentEnabled()) {
            return Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader);
        }
        boolean dark = Theme.isCurrentThemeDark();
        switch (getAccentPreset()) {
            case PRESET_YELLOW:
                return dark ? COLOR_COCKATIEL_YELLOW : 0xFFB07F08;
            case PRESET_SAND:
                return dark ? COLOR_SAND_WARM : 0xFF8E673E;
            case PRESET_BLUE:
                return dark ? 0xFF5FB4F5 : 0xFF1C7FD6;
            case PRESET_CUSTOM:
                return getCustomAccentColor();
            case PRESET_ORANGE:
            default:
                return dark ? 0xFFFF8F5C : COLOR_AMBER_ORANGE;
        }
    }

    public static String getAccentPresetLabel(int preset) {
        switch (preset) {
            case PRESET_YELLOW:
                return LocaleController.getString(R.string.RazGramAccentPresetYellow);
            case PRESET_SAND:
                return LocaleController.getString(R.string.RazGramAccentPresetSand);
            case PRESET_BLUE:
                return LocaleController.getString(R.string.RazGramAccentPresetBlue);
            case PRESET_CUSTOM:
                return LocaleController.getString(R.string.RazGramAccentPresetCustom);
            case PRESET_ORANGE:
            default:
                return LocaleController.getString(R.string.RazGramAccentPresetOrange);
        }
    }
}
