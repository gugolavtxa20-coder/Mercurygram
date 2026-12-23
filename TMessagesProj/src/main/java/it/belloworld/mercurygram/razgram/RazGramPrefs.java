package it.belloworld.mercurygram.razgram;

import android.content.SharedPreferences;
import android.graphics.Color;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserObject;
import org.telegram.tgnet.TLRPC;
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
    private static final String KEY_LOCAL_NAME_COLOR = "rg_local_name_color";
    private static final String KEY_LOCAL_NAME_EMOJI = "rg_local_name_emoji";
    private static final String KEY_LOCAL_PROFILE_COLOR = "rg_local_profile_color";
    private static final String KEY_LOCAL_PROFILE_EMOJI = "rg_local_profile_emoji";

    public static final class LocalGift {
        public final String type;
        public final String title;
        public final String date;
        public final int count;

        public LocalGift(String type, String title, String date, int count) {
            this.type = type;
            this.title = title;
            this.date = date;
            this.count = Math.max(1, count);
        }

        public int iconRes() {
            if ("corella".equals(type)) return R.drawable.razgram_avatar;
            if ("star".equals(type)) return R.drawable.settings_stars;
            if ("premium".equals(type) || "pro_gold".equals(type)) return R.drawable.settings_premium;
            if ("crown".equals(type) || "rocket".equals(type) || "gift".equals(type) || "crest".equals(type)) return R.drawable.menu_gift;
            return R.drawable.razgram_logo;
        }
    }

    public static final class ShopItem {
        public final String id;
        public final String category; // "gift" or "premium"
        public final int titleRes;
        public final int price;
        public final int iconRes;
        public final int lottieRes;

        public ShopItem(String id, String category, int titleRes, int price, int iconRes, int lottieRes) {
            this.id = id;
            this.category = category;
            this.titleRes = titleRes;
            this.price = price;
            this.iconRes = iconRes;
            this.lottieRes = lottieRes;
        }
    }

    public static ArrayList<ShopItem> getShopCatalog() {
        ArrayList<ShopItem> items = new ArrayList<>();
        items.add(new ShopItem("premium", "premium", R.string.RazGramShopItemPremium, 500, R.drawable.settings_premium, R.raw.star_premium_2));
        items.add(new ShopItem("pro_gold", "premium", R.string.RazGramShopItemProGold, 1500, R.drawable.settings_premium, R.raw.premium_gift));
        items.add(new ShopItem("plane", "gift", R.string.RazGramShopItemPlane, 100, R.drawable.razgram_logo, R.raw.gift));
        items.add(new ShopItem("corella", "gift", R.string.RazGramShopItemCorella, 250, R.drawable.razgram_avatar, R.raw.gift));
        items.add(new ShopItem("star", "gift", R.string.RazGramShopItemStar, 350, R.drawable.settings_stars, R.raw.emoji_stars));
        items.add(new ShopItem("gift", "gift", R.string.RazGramShopItemGift, 500, R.drawable.menu_gift, R.raw.gift));
        items.add(new ShopItem("crest", "gift", R.string.RazGramShopItemCrest, 1200, R.drawable.razgram_avatar, R.raw.stars_send));
        items.add(new ShopItem("crown", "gift", R.string.RazGramShopItemCrown, 5000, R.drawable.menu_gift, R.raw.gift_upgrade));
        return items;
    }

    public static boolean isShopItemOwned(String id) {
        if ("premium".equals(id)) {
            return isLocalPremiumBadge();
        }
        for (LocalGift g : getLocalGifts()) {
            if (g.type.equals(id)) return true;
        }
        return false;
    }

    public static boolean buyShopItem(ShopItem item, String localizedTitle) {
        if (item == null) return false;
        long balance = getLocalStarsCount();
        if (balance < item.price) {
            return false;
        }
        setLocalStarsCount(balance - item.price);
        setLocalStarsEnabled(true);
        if ("premium".equals(item.id) || "pro_gold".equals(item.id)) {
            setLocalPremiumBadge(true);
            setLocalProfileAccent(true);
            setLocalAvatarGlow(true);
        }
        addLocalGift(item.id, localizedTitle);
        setLocalGiftsEnabled(true);
        return true;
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

    // --- Local Gifts (persisted as JSON in SharedPreferences) ---
    public static boolean isLocalGiftsEnabled() {
        return prefs().getBoolean(KEY_LOCAL_GIFTS_ENABLED, true);
    }

    public static void setLocalGiftsEnabled(boolean value) {
        prefs().edit().putBoolean(KEY_LOCAL_GIFTS_ENABLED, value).apply();
    }

    public static ArrayList<LocalGift> getLocalGifts() {
        ArrayList<LocalGift> list = new ArrayList<>();
        String json = prefs().getString(KEY_LOCAL_GIFTS_JSON, "");
        if (json == null || json.isEmpty()) {
            return list;
        }
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                list.add(new LocalGift(
                        o.optString("type", "plane"),
                        o.optString("title", "RazGram"),
                        o.optString("date", ""),
                        o.optInt("count", 1)
                ));
            }
        } catch (Throwable ignored) {
        }
        return list;
    }

    public static void addLocalGift(String type, String title) {
        ArrayList<LocalGift> list = getLocalGifts();
        boolean merged = false;
        String today = new SimpleDateFormat("dd.MM.yyyy", Locale.US).format(new Date());
        for (int i = 0; i < list.size(); i++) {
            LocalGift g = list.get(i);
            if (g.type.equals(type)) {
                list.set(i, new LocalGift(g.type, title, today, g.count + 1));
                merged = true;
                break;
            }
        }
        if (!merged) {
            list.add(new LocalGift(type, title, today, 1));
        }
        saveLocalGifts(list);
    }

    public static void clearLocalGifts() {
        prefs().edit().remove(KEY_LOCAL_GIFTS_JSON).apply();
    }

    private static void saveLocalGifts(ArrayList<LocalGift> list) {
        try {
            JSONArray arr = new JSONArray();
            for (int i = 0; i < list.size(); i++) {
                LocalGift g = list.get(i);
                JSONObject o = new JSONObject();
                o.put("type", g.type);
                o.put("title", g.title);
                o.put("date", g.date);
                o.put("count", g.count);
                arr.put(o);
            }
            prefs().edit().putString(KEY_LOCAL_GIFTS_JSON, arr.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    public static int getTotalLocalGiftCount() {
        int total = 0;
        for (LocalGift g : getLocalGifts()) {
            total += g.count;
        }
        return total;
    }

    // --- Saved Local Profile / Name Style (restored on every launch) ---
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

    public static void applySavedProfileStyle(TLRPC.User me) {
        if (me == null || !UserObject.isUserSelf(me) || !isLocalPremiumBadge()) {
            return;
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
