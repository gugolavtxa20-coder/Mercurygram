package it.belloworld.mercurygram.razgram;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.util.Base64;

import org.json.JSONArray;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.SerializedData;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.Theme;

import java.util.ArrayList;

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

    public static final long LOCAL_SAVED_ID_BASE = -1_000_000_000L;
    public static final String LOCAL_TX_PREFIX = "rg_local_";

    public static boolean isLocalSavedGift(TL_stars.SavedStarGift gift) {
        return gift != null && gift.saved_id <= LOCAL_SAVED_ID_BASE;
    }

    public static boolean isLocalTransaction(TL_stars.StarsTransaction tx) {
        return tx != null && tx.id != null && tx.id.startsWith(LOCAL_TX_PREFIX);
    }

    public static boolean isLocalPremiumActive(TLRPC.User user) {
        return user != null && UserObject.isUserSelf(user) && isLocalPremiumBadge();
    }

    private RazGramPrefs() {
    }

    private static SharedPreferences prefs() {
        return MessagesController.getGlobalMainSettings();
    }

    public static boolean isAccentEnabled() {
        return prefs().getBoolean(KEY_ACCENT_ENABLED, true);
    }

    public static void setAccentEnabled(boolean value) {
        prefs().edit().putBoolean(KEY_ACCENT_ENABLED, value).apply();
    }

    public static int getAccentPreset() {
        return prefs().getInt(KEY_ACCENT_PRESET, PRESET_ORANGE);
    }

    public static void setAccentPreset(int preset) {
        prefs().edit().putInt(KEY_ACCENT_PRESET, preset).apply();
    }

    public static boolean isPixelAvatarStyle() {
        return prefs().getBoolean(KEY_PIXEL_AVATAR, true);
    }

    public static void setPixelAvatarStyle(boolean value) {
        prefs().edit().putBoolean(KEY_PIXEL_AVATAR, value).apply();
    }

    public static boolean isLocalPremiumBadge() {
        return prefs().getBoolean(KEY_LOCAL_PREMIUM_BADGE, true);
    }

    public static void setLocalPremiumBadge(boolean value) {
        prefs().edit().putBoolean(KEY_LOCAL_PREMIUM_BADGE, value).apply();
    }

    public static boolean isLocalProfileAccent() {
        return prefs().getBoolean(KEY_LOCAL_PROFILE_ACCENT, true);
    }

    public static void setLocalProfileAccent(boolean value) {
        prefs().edit().putBoolean(KEY_LOCAL_PROFILE_ACCENT, value).apply();
    }

    public static boolean isGiftsEnhancedView() {
        return prefs().getBoolean(KEY_GIFTS_ENHANCED, true);
    }

    public static void setGiftsEnhancedView(boolean value) {
        prefs().edit().putBoolean(KEY_GIFTS_ENHANCED, value).apply();
    }

    public static boolean isGiftsParticlesEffect() {
        return prefs().getBoolean(KEY_GIFTS_PARTICLES, true);
    }

    public static void setGiftsParticlesEffect(boolean value) {
        prefs().edit().putBoolean(KEY_GIFTS_PARTICLES, value).apply();
    }

    public static boolean isLocalAvatarGlow() {
        return prefs().getBoolean(KEY_LOCAL_AVATAR_GLOW, true);
    }

    public static void setLocalAvatarGlow(boolean value) {
        prefs().edit().putBoolean(KEY_LOCAL_AVATAR_GLOW, value).apply();
    }

    public static boolean isCustomChatBg() {
        return prefs().getBoolean(KEY_CUSTOM_CHAT_BG, false);
    }

    public static void setCustomChatBg(boolean value) {
        prefs().edit().putBoolean(KEY_CUSTOM_CHAT_BG, value).apply();
    }

    public static boolean isCommunityBadges() {
        return prefs().getBoolean(KEY_COMMUNITY_BADGES, true);
    }

    public static void setCommunityBadges(boolean value) {
        prefs().edit().putBoolean(KEY_COMMUNITY_BADGES, value).apply();
    }

    public static boolean isCommunityUsernameBadge() {
        return prefs().getBoolean(KEY_COMMUNITY_USERNAME_BADGE, true);
    }

    public static void setCommunityUsernameBadge(boolean value) {
        prefs().edit().putBoolean(KEY_COMMUNITY_USERNAME_BADGE, value).apply();
    }

    public static boolean isAvatarBirdEnabled() {
        return prefs().getBoolean(KEY_AVATAR_BIRD, true);
    }

    public static void setAvatarBirdEnabled(boolean value) {
        prefs().edit().putBoolean(KEY_AVATAR_BIRD, value).apply();
    }

    public static int getCustomAccentColor() {
        return prefs().getInt(KEY_CUSTOM_ACCENT_COLOR, COLOR_CHEEK_ORANGE);
    }

    public static void setCustomAccentColor(int color) {
        prefs().edit()
                .putInt(KEY_CUSTOM_ACCENT_COLOR, color)
                .putInt(KEY_ACCENT_PRESET, PRESET_CUSTOM)
                .putBoolean(KEY_ACCENT_ENABLED, true)
                .apply();
    }

    // --- Local Stars (visible only on this device) ---
    public static boolean isLocalStarsEnabled() {
        return prefs().getBoolean(KEY_LOCAL_STARS_ENABLED, false);
    }

    public static void setLocalStarsEnabled(boolean value) {
        prefs().edit().putBoolean(KEY_LOCAL_STARS_ENABLED, value).apply();
    }

    public static long getLocalStarsCount() {
        return Math.max(0L, prefs().getLong(KEY_LOCAL_STARS_COUNT, 1000L));
    }

    public static void setLocalStarsCount(long count) {
        prefs().edit().putLong(KEY_LOCAL_STARS_COUNT, Math.max(0L, count)).apply();
    }

    // --- Local Native SavedStarGifts (serialized as real TL_stars.SavedStarGift) ---
    public static boolean isLocalGiftsEnabled() {
        return prefs().getBoolean(KEY_LOCAL_GIFTS_ENABLED, true);
    }

    public static void setLocalGiftsEnabled(boolean value) {
        prefs().edit().putBoolean(KEY_LOCAL_GIFTS_ENABLED, value).apply();
    }

    public static ArrayList<TL_stars.SavedStarGift> getLocalSavedGifts() {
        ArrayList<TL_stars.SavedStarGift> list = new ArrayList<>();
        String json = prefs().getString(KEY_LOCAL_SAVED_GIFTS_TL, "");
        if (json == null || json.isEmpty()) {
            return list;
        }
        try {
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
                        list.add(g);
                    }
                } finally {
                    data.cleanup();
                }
            }
        } catch (Throwable ignored) {
        }
        return list;
    }

    public static int getLocalSavedGiftsCount() {
        return getLocalSavedGifts().size();
    }

    public static void addLocalSavedGift(TL_stars.SavedStarGift gift) {
        if (gift == null) return;
        gift.pinned_to_top = false;
        ArrayList<TL_stars.SavedStarGift> list = getLocalSavedGifts();
        list.add(0, gift);
        saveLocalSavedGifts(list);
    }

    public static void updateLocalSavedGift(TL_stars.SavedStarGift updated) {
        if (updated == null) return;
        updated.pinned_to_top = false;
        ArrayList<TL_stars.SavedStarGift> list = getLocalSavedGifts();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).saved_id == updated.saved_id) {
                list.set(i, updated);
                saveLocalSavedGifts(list);
                return;
            }
        }
    }

    public static void removeLocalSavedGift(long savedId) {
        ArrayList<TL_stars.SavedStarGift> list = getLocalSavedGifts();
        boolean changed = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).saved_id == savedId) {
                list.remove(i);
                changed = true;
            }
        }
        if (changed) {
            saveLocalSavedGifts(list);
        }
    }

    public static void clearLocalGifts() {
        prefs().edit()
                .remove(KEY_LOCAL_GIFTS_JSON)
                .remove(KEY_LOCAL_SAVED_GIFTS_TL)
                .apply();
    }

    private static void saveLocalSavedGifts(ArrayList<TL_stars.SavedStarGift> list) {
        try {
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
            prefs().edit().putString(KEY_LOCAL_SAVED_GIFTS_TL, arr.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    // --- Local Native Stars Transactions (serialized as real TL_stars.StarsTransaction) ---
    public static ArrayList<TL_stars.StarsTransaction> getLocalTransactions(int type) {
        ArrayList<TL_stars.StarsTransaction> list = new ArrayList<>();
        String json = prefs().getString(KEY_LOCAL_TRANSACTIONS_TL, "");
        if (json == null || json.isEmpty()) {
            return list;
        }
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                String b64 = arr.optString(i, null);
                if (b64 == null || b64.isEmpty()) continue;
                byte[] bytes = Base64.decode(b64, Base64.NO_WRAP);
                SerializedData data = new SerializedData(bytes);
                try {
                    int ctor = data.readInt32(false);
                    TL_stars.StarsTransaction tx = TL_stars.StarsTransaction.TLdeserialize(data, ctor, false);
                    if (tx == null || tx.amount == null) continue;
                    // type: 0 = ALL, 1 = INCOMING, 2 = OUTGOING
                    if (type == 1 && tx.amount.amount <= 0) continue;
                    if (type == 2 && tx.amount.amount >= 0) continue;
                    list.add(tx);
                } finally {
                    data.cleanup();
                }
            }
        } catch (Throwable ignored) {
        }
        return list;
    }

    public static void addLocalTransaction(TL_stars.StarsTransaction tx) {
        if (tx == null) return;
        ArrayList<TL_stars.StarsTransaction> list = getLocalTransactions(0);
        list.add(0, tx);
        // Keep history bounded to avoid bloating SharedPreferences
        while (list.size() > 100) {
            list.remove(list.size() - 1);
        }
        saveLocalTransactions(list);
    }

    public static void clearLocalTransactions() {
        prefs().edit().remove(KEY_LOCAL_TRANSACTIONS_TL).apply();
    }

    private static void saveLocalTransactions(ArrayList<TL_stars.StarsTransaction> list) {
        try {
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
            prefs().edit().putString(KEY_LOCAL_TRANSACTIONS_TL, arr.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    // --- Saved Local Profile / Name Style & Emoji Status (restored on every launch & putUser) ---
    public static void saveLocalNameStyle(int colorId, long emojiId) {
        prefs().edit()
                .putInt(KEY_LOCAL_NAME_COLOR, colorId)
                .putLong(KEY_LOCAL_NAME_EMOJI, emojiId)
                .apply();
    }

    public static void saveLocalProfileStyle(int colorId, long emojiId) {
        prefs().edit()
                .putInt(KEY_LOCAL_PROFILE_COLOR, colorId)
                .putLong(KEY_LOCAL_PROFILE_EMOJI, emojiId)
                .apply();
    }

    public static void saveLocalEmojiStatus(long documentId, int until) {
        prefs().edit()
                .putLong(KEY_LOCAL_EMOJI_STATUS_ID, documentId)
                .putInt(KEY_LOCAL_EMOJI_STATUS_UNTIL, until)
                .apply();
    }

    public static long getLocalEmojiStatusDocumentId() {
        return prefs().getLong(KEY_LOCAL_EMOJI_STATUS_ID, 0L);
    }

    public static int getLocalEmojiStatusUntil() {
        return prefs().getInt(KEY_LOCAL_EMOJI_STATUS_UNTIL, 0);
    }

    public static void applySavedProfileStyle(TLRPC.User me) {
        if (me == null || !UserObject.isUserSelf(me) || !isLocalPremiumBadge()) {
            return;
        }
        if (!me.premium) {
            long statusDocId = getLocalEmojiStatusDocumentId();
            int statusUntil = getLocalEmojiStatusUntil();
            if (statusDocId != 0L) {
                TLRPC.TL_emojiStatus status = new TLRPC.TL_emojiStatus();
                status.document_id = statusDocId;
                if (statusUntil > 0) {
                    status.flags |= 1;
                    status.until = statusUntil;
                }
                me.emoji_status = status;
                me.flags2 |= 1024;
            }
        }
        int nameColor = prefs().getInt(KEY_LOCAL_NAME_COLOR, -1);
        long nameEmoji = prefs().getLong(KEY_LOCAL_NAME_EMOJI, 0L);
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
        int profileColor = prefs().getInt(KEY_LOCAL_PROFILE_COLOR, -1);
        long profileEmoji = prefs().getLong(KEY_LOCAL_PROFILE_EMOJI, 0L);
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
