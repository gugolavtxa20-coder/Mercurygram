package it.belloworld.mercurygram.razgram;

import android.content.SharedPreferences;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;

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
            case PRESET_ORANGE:
            default:
                return LocaleController.getString(R.string.RazGramAccentPresetOrange);
        }
    }
}
