package it.belloworld.mercurygram.ui;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.browser.Browser;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.RadioColorCell;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import org.telegram.ui.Gifts.GiftSheet;
import org.telegram.ui.PeerColorActivity;
import org.telegram.ui.ProxyListActivity;
import org.telegram.ui.Stars.StarsController;
import org.telegram.ui.Stars.StarsIntroActivity;
import org.telegram.ui.ThemeActivity;

import org.unifiedpush.android.connector.UnifiedPush;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReference;

import it.belloworld.mercurygram.HiddenAccountHelper;
import it.belloworld.mercurygram.MgMessageHistory;
import it.belloworld.mercurygram.MgUpdateChecker;
import it.belloworld.mercurygram.push.MgEmbeddedFcmDistributor;
import it.belloworld.mercurygram.razgram.RazGramGhostSettingsActivity;
import it.belloworld.mercurygram.razgram.RazGramPrefs;
import it.belloworld.mercurygram.razgram.RazGramRareGiftsSheet;
import it.belloworld.mercurygram.transcribe.MgWhisperModel;
import it.belloworld.mercurygram.vault.MgVault;
import it.belloworld.mercurygram.vault.MgVaultDialogs;

/**
 * RazGram Settings redesigned in grouped AyuGram-style sections.
 * Preserves every existing Mercurygram feature (Folders, Vault, Tor,
 * Translation, Transcription, Hidden Accounts, UnifiedPush, Updates, Privacy).
 */
public class MercurygramSettingsActivity extends UniversalFragment {

    // Existing Mercurygram IDs (preserved verbatim)
    private static final int ID_HIDDEN_ACCOUNTS = 0;
    private static final int ID_MESSAGE_DETAILS_MENU = 1;
    private static final int ID_HIDE_CHAT_KEYBOARD = 2;
    private static final int ID_HIDE_ALL_TAB = 3;
    private static final int ID_DEFAULT_FOLDER = 15;
    private static final int ID_USE_SYSTEM_FONT = 4;
    private static final int ID_SAVED_MESSAGES_HISTORY = 5;
    private static final int ID_CLEAR_SAVED_HISTORY = 6;
    private static final int ID_HIDE_STORIES = 7;
    private static final int ID_HIDE_PREMIUM_PROMO = 8;
    private static final int ID_DELETE_FOR_ALL_DEFAULT = 9;
    private static final int ID_REAR_ROUND_VIDEOS = 11;
    private static final int ID_DISABLE_LIVE_PHOTOS = 12;
    private static final int ID_DISABLE_LINK_PREVIEWS = 13;
    private static final int ID_PREFER_SECRET_CHATS = 14;
    private static final int ID_DISABLE_AUTO_UPDATE = 20;
    private static final int ID_ACCEPT_PRERELEASES = 21;
    private static final int ID_CHECK_FOR_UPDATES_NOW = 22;
    private static final int ID_UNIFIED_PUSH = 30;
    private static final int ID_REDUCE_TRACKING_FINGERPRINT = 40;
    private static final int ID_TOR_SETTINGS = 41;
    private static final int ID_DISABLE_GLOBAL_SEARCH = 44;
    private static final int ID_DISABLE_AI_EDITOR = 45;
    private static final int ID_DISABLE_AI_SUMMARY = 46;
    private static final int ID_DISABLE_INSTANT_VIEW = 47;
    private static final int ID_TRANSLATION = 50;
    private static final int ID_TRANSCRIPTION = 51;
    private static final int ID_EMOJI_PACK = 60;
    private static final int ID_STRIP_TRACKING_PARAMS = 61;
    private static final int ID_DISABLE_CLOUD_DRAFTS = 62;
    private static final int ID_CONFIRM_INTERNAL_LINKS = 63;
    private static final int ID_SHOW_CHAR_COUNTER = 64;
    private static final int ID_DISABLE_PROXIMITY_SENSOR = 65;
    private static final int ID_ACCOUNT_ORDER = 66;
    private static final int ID_SECRET_CHAT_ACCESSIBILITY = 67;
    private static final int ID_VAULT = 68;
    private static final int ID_VAULT_LOCK = 69;
    private static final int ID_INAPP_CAMERA = 70;
    private static final int ID_HIDE_CAMERA_TILE = 71;

    // New RazGram IDs
    private static final int ID_RG_HERO = 100;
    private static final int ID_RG_ACCENT_ENABLED = 101;
    private static final int ID_RG_ACCENT_PRESET = 102;
    private static final int ID_RG_PIXEL_AVATAR = 103;
    private static final int ID_RG_OPEN_THEMES = 104;
    private static final int ID_RG_LOCAL_PREMIUM_BADGE = 105;
    private static final int ID_RG_LOCAL_PROFILE_ACCENT = 106;
    private static final int ID_RG_GIFTS_ENHANCED = 107;
    private static final int ID_RG_GIFTS_PARTICLES = 108;
    private static final int ID_RG_ABOUT_SOURCE = 109;
    private static final int ID_RG_ABOUT_VERSION = 110;
    private static final int ID_RG_ABOUT_PACKAGE = 111;
    private static final int ID_RG_ABOUT_CHANNEL = 112;
    private static final int ID_RG_ABOUT_CHAT = 113;
    private static final int ID_RG_ABOUT_WEBSITE = 114;
    private static final int ID_RG_ABOUT_ASK = 115;
    private static final int ID_RG_CUSTOM_CHAT_BG = 116;
    private static final int ID_RG_LOCAL_AVATAR_GLOW = 117;
    private static final int ID_RG_COMMUNITY_BADGES = 118;
    private static final int ID_RG_COMMUNITY_USERNAME_BADGE = 119;
    private static final int ID_RG_GIFTS_SHOWCASE = 120;
    private static final int ID_RG_AVATAR_BIRD = 121;
    private static final int ID_RG_PROFILE_STYLE = 122;
    private static final int ID_RG_LOCAL_STARS_ENABLED = 123;
    private static final int ID_RG_LOCAL_STARS_COUNT = 124;
    private static final int ID_RG_LOCAL_GIFTS_ENABLED = 125;
    private static final int ID_RG_LOCAL_GIFTS_MANAGE = 126;
    private static final int ID_RG_PROXY_TOGGLE = 127;
    private static final int ID_RG_PROXY_SETTINGS = 128;
    private static final int ID_RG_GRAM_CARD = 129;
    private static final int ID_RG_LOCAL_GRAM_ENABLED = 130;
    private static final int ID_RG_LOCAL_GRAM_COUNT = 131;
    private static final int ID_RG_RARE_GIFTS = 132;
    private static final int ID_RG_COLLECTIBLE_PHONE_ENABLED = 133;
    private static final int ID_RG_COLLECTIBLE_PHONE_EDIT = 134;
    private static final int ID_RG_COLLECTIBLE_USERNAMES_ENABLED = 135;
    private static final int ID_RG_COLLECTIBLE_USERNAMES_EDIT = 136;
    private static final int ID_RG_GHOST_MODE = 137;
    private static final int ID_RG_VERIFIED_BADGE = 138;
    private static final int ID_RG_CARD_BG_CLEAR = 139;
    private static final int ID_RG_FONT_PICK = 140;

    private static final String REPO_URL = "https://github.com/gugolavtxa20-coder/Mercurygram";

    @Override
    protected CharSequence getTitle() {
        return LocaleController.getString(R.string.RazGramTitle);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        // Hero card with pixel-art cockatiel plane, accent preview, and build tag
        items.add(UItem.asCustom(ID_RG_HERO, createHeroCard()));

        // === Section 1: Внешний вид и темы ===
        items.add(UItem.asHeader(LocaleController.getString(R.string.RazGramSectionAppearance)));
        items.add(UItem.asButtonCheck(ID_RG_ACCENT_ENABLED,
                        LocaleController.getString(R.string.RazGramAccentEnabled),
                        LocaleController.getString(R.string.RazGramAccentEnabledSub))
                .setChecked(RazGramPrefs.isAccentEnabled()));
        items.add(UItem.asButton(ID_RG_ACCENT_PRESET,
                R.drawable.msg_palette,
                LocaleController.getString(R.string.RazGramAccentPreset),
                RazGramPrefs.getAccentPresetLabel(RazGramPrefs.getAccentPreset())));
        items.add(UItem.asButtonCheck(ID_RG_PIXEL_AVATAR,
                        LocaleController.getString(R.string.RazGramPixelAvatarStyle),
                        LocaleController.getString(R.string.RazGramPixelAvatarStyleSub))
                .setChecked(RazGramPrefs.isPixelAvatarStyle()));
        items.add(UItem.asButtonCheck(ID_RG_AVATAR_BIRD,
                        LocaleController.getString(R.string.RazGramAvatarBird),
                        LocaleController.getString(R.string.RazGramAvatarBirdSub))
                .setChecked(RazGramPrefs.isAvatarBirdEnabled()));
        items.add(UItem.asButtonCheck(ID_RG_CUSTOM_CHAT_BG,
                        LocaleController.getString(R.string.RazGramCustomChatBg),
                        LocaleController.getString(R.string.RazGramCustomChatBgSub))
                .setChecked(RazGramPrefs.isCustomChatBg()));
        items.add(UItem.asButton(ID_RG_OPEN_THEMES,
                R.drawable.msg_theme,
                LocaleController.getString(R.string.RazGramThemePicker),
                ""));
        items.add(UItem.asButton(ID_EMOJI_PACK,
                R.drawable.msg_emoji_smiles,
                LocaleController.getString(R.string.MercurygramEmojiTitle),
                emojiPackShortLabel()));
        items.add(UItem.asShadow(MgSettingsScope.withAllAccountsNote(
                LocaleController.getString(R.string.RazGramEmojiPackSub))));

        // === Dedicated Section: Шрифты (отдельно от Призрака) ===
        items.add(UItem.asHeader(LocaleController.getString(R.string.RazGramSectionFonts)));
        items.add(UItem.asButton(ID_RG_FONT_PICK,
                R.drawable.msg_palette,
                LocaleController.getString(R.string.RazGramFontCurrent),
                currentFontLabel()));
        items.add(UItem.asButtonCheck(ID_USE_SYSTEM_FONT,
                        LocaleController.getString(R.string.MercurygramUseSystemFont),
                        LocaleController.getString(R.string.RazGramUseSystemFontSub))
                .setChecked(SharedConfig.useSystemFont));
        items.add(UItem.asShadow(LocaleController.getString(R.string.RazGramFontRestartHint)));

        // === Section: Режим призрака (отдельный экран) ===
        items.add(UItem.asHeader(LocaleController.getString(R.string.RazGramGhostTitle)));
        items.add(UItem.asButton(ID_RG_GHOST_MODE,
                R.drawable.msg_secret,
                LocaleController.getString(R.string.RazGramGhostTitle),
                RazGramPrefs.isGhostEnabled() ? LocaleController.getString(R.string.RazGramGhostMaster) : LocaleController.getString(R.string.RazGramGhostSub)));
        items.add(UItem.asShadow(null));

        // === Section 2: Чаты и папки ===
        items.add(UItem.asHeader(LocaleController.getString(R.string.RazGramSectionChatsFolders)));
        items.add(UItem.asButton(ID_DEFAULT_FOLDER,
                R.drawable.msg_folders,
                LocaleController.getString(R.string.MercurygramDefaultFolder),
                defaultFolderLabel()));
        items.add(UItem.asButtonCheck(ID_HIDE_ALL_TAB,
                        LocaleController.getString(R.string.HideAllTab),
                        LocaleController.getString(R.string.RazGramHideAllTabSub))
                .setChecked(getUserConfig().mg.hideAllTab));
        items.add(UItem.asButtonCheck(ID_HIDE_CHAT_KEYBOARD,
                        LocaleController.getString(R.string.HideChatKeyboard),
                        LocaleController.getString(R.string.RazGramHideChatKeyboardSub))
                .setChecked(getUserConfig().mg.hideChatKeyboard));
        items.add(UItem.asButtonCheck(ID_MESSAGE_DETAILS_MENU,
                        LocaleController.getString(R.string.MercurygramMessageDetailsMenu),
                        LocaleController.getString(R.string.RazGramMessageDetailsSub))
                .setChecked(getUserConfig().mg.messageDetailsMenu));
        items.add(UItem.asButtonCheck(ID_SHOW_CHAR_COUNTER,
                        LocaleController.getString(R.string.MercurygramShowCharCounter),
                        LocaleController.getString(R.string.RazGramShowCharCounterSub))
                .setChecked(getUserConfig().mg.showCharCounter));
        items.add(UItem.asButtonCheck(ID_DELETE_FOR_ALL_DEFAULT,
                        LocaleController.getString(R.string.MercurygramDeleteForAllByDefault),
                        LocaleController.getString(R.string.RazGramDeleteForAllSub))
                .setChecked(getUserConfig().mg.deleteForAllByDefault));
        items.add(UItem.asButtonCheck(ID_SAVED_MESSAGES_HISTORY,
                        LocaleController.getString(R.string.MercurygramSavedMessagesHistory),
                        LocaleController.getString(R.string.RazGramSavedHistorySub))
                .setChecked(getUserConfig().mg.savedMessagesHistory));
        if (getUserConfig().mg.savedMessagesHistory) {
            items.add(UItem.asButton(ID_CLEAR_SAVED_HISTORY,
                    LocaleController.getString(R.string.MercurygramClearSavedHistory), ""));
        }
        items.add(UItem.asButtonCheck(ID_HIDE_STORIES,
                        LocaleController.getString(R.string.MercurygramHideStories),
                        LocaleController.getString(R.string.RazGramHideStoriesSub))
                .setChecked(getUserConfig().mg.hideStories));
        items.add(UItem.asShadow(MgSettingsScope.multiAccount()
                ? LocaleController.getString(R.string.MercurygramScopeDefaultFooter)
                : null));

        // === Section 3: Локальный Premium / визуал ===
        items.add(UItem.asHeader(LocaleController.getString(R.string.RazGramSectionLocalPremium)));
        items.add(UItem.asButtonCheck(ID_RG_LOCAL_PREMIUM_BADGE,
                        LocaleController.getString(R.string.RazGramLocalPremiumBadge),
                        LocaleController.getString(R.string.RazGramLocalPremiumBadgeSub))
                .setChecked(RazGramPrefs.isLocalPremiumBadge()));
        items.add(UItem.asButtonCheck(ID_RG_VERIFIED_BADGE,
                        LocaleController.getString(R.string.RazGramVerifiedBadge),
                        LocaleController.getString(R.string.RazGramVerifiedBadgeSub))
                .setChecked(RazGramPrefs.isLocalVerifiedBadge()));
        items.add(UItem.asButton(ID_RG_PROFILE_STYLE,
                R.drawable.settings_premium,
                LocaleController.getString(R.string.RazGramProfileStyle),
                ""));
        items.add(UItem.asButtonCheck(ID_RG_LOCAL_STARS_ENABLED,
                        LocaleController.getString(R.string.RazGramLocalStarsEnabled),
                        LocaleController.getString(R.string.RazGramLocalStarsEnabledSub))
                .setChecked(RazGramPrefs.isLocalStarsEnabled()));
        if (RazGramPrefs.isLocalStarsEnabled()) {
            items.add(UItem.asButton(ID_RG_LOCAL_STARS_COUNT,
                    R.drawable.settings_stars,
                    LocaleController.getString(R.string.RazGramLocalStarsCount),
                    String.valueOf(RazGramPrefs.getLocalStarsCount())));
        }
        items.add(UItem.asButtonCheck(ID_RG_LOCAL_GRAM_ENABLED,
                        LocaleController.getString(R.string.RazGramLocalGramEnabled),
                        LocaleController.getString(R.string.RazGramLocalGramEnabledSub))
                .setChecked(RazGramPrefs.isLocalGramEnabled()));
        if (RazGramPrefs.isLocalGramEnabled()) {
            items.add(UItem.asCustom(ID_RG_GRAM_CARD, createGramWalletCard()));
            if (!RazGramPrefs.getGramCardBgPath().isEmpty()) {
                items.add(UItem.asButton(ID_RG_CARD_BG_CLEAR,
                        R.drawable.msg_delete,
                        LocaleController.getString(R.string.RazGramCardGalleryClear),
                        ""));
            }
        }
        items.add(UItem.asButtonCheck(ID_RG_COLLECTIBLE_PHONE_ENABLED,
                        LocaleController.getString(R.string.RazGramCollectiblePhone),
                        LocaleController.getString(R.string.RazGramCollectiblePhoneSub))
                .setChecked(RazGramPrefs.isCollectiblePhoneEnabled()));
        if (RazGramPrefs.isCollectiblePhoneEnabled()) {
            items.add(UItem.asButton(ID_RG_COLLECTIBLE_PHONE_EDIT,
                    R.drawable.menu_edit_price,
                    LocaleController.getString(R.string.RazGramCollectiblePhoneEdit),
                    RazGramPrefs.getCollectiblePhone()));
        }
        items.add(UItem.asButtonCheck(ID_RG_COLLECTIBLE_USERNAMES_ENABLED,
                        LocaleController.getString(R.string.RazGramCollectibleUsernames),
                        LocaleController.getString(R.string.RazGramCollectibleUsernamesSub))
                .setChecked(RazGramPrefs.isCollectibleUsernamesEnabled()));
        if (RazGramPrefs.isCollectibleUsernamesEnabled()) {
            String primaryU = RazGramPrefs.getPrimaryUsername();
            items.add(UItem.asButton(ID_RG_COLLECTIBLE_USERNAMES_EDIT,
                    R.drawable.msg_mention,
                    LocaleController.getString(R.string.RazGramCollectibleUsernamesEdit),
                    primaryU.isEmpty() ? RazGramPrefs.getCollectibleUsernamesRaw() : "@" + primaryU));
        }
        items.add(UItem.asButtonCheck(ID_RG_LOCAL_PROFILE_ACCENT,
                        LocaleController.getString(R.string.RazGramLocalProfileAccent),
                        LocaleController.getString(R.string.RazGramLocalProfileAccentSub))
                .setChecked(RazGramPrefs.isLocalProfileAccent()));
        items.add(UItem.asButtonCheck(ID_RG_LOCAL_AVATAR_GLOW,
                        LocaleController.getString(R.string.RazGramLocalAvatarGlow),
                        LocaleController.getString(R.string.RazGramLocalAvatarGlowSub))
                .setChecked(RazGramPrefs.isLocalAvatarGlow()));
        items.add(UItem.asButtonCheck(ID_RG_COMMUNITY_BADGES,
                        LocaleController.getString(R.string.RazGramCommunityBadges),
                        LocaleController.getString(R.string.RazGramCommunityBadgesSub))
                .setChecked(RazGramPrefs.isCommunityBadges()));
        items.add(UItem.asButtonCheck(ID_RG_COMMUNITY_USERNAME_BADGE,
                        LocaleController.getString(R.string.RazGramCommunityUsernameBadge),
                        LocaleController.getString(R.string.RazGramCommunityUsernameBadgeSub))
                .setChecked(RazGramPrefs.isCommunityUsernameBadge()));
        items.add(UItem.asButtonCheck(ID_HIDE_PREMIUM_PROMO,
                        LocaleController.getString(R.string.MercurygramHidePremiumPromo),
                        LocaleController.getString(R.string.RazGramHidePremiumPromoSub))
                .setChecked(getUserConfig().mg.hidePremiumPromo));
        items.add(UItem.asShadow(LocaleController.getString(R.string.RazGramLocalPremiumNote)));

        // === Section 4: Подарки и эффекты ===
        items.add(UItem.asHeader(LocaleController.getString(R.string.RazGramSectionGiftsEffects)));
        items.add(UItem.asButtonCheck(ID_RG_GIFTS_ENHANCED,
                        LocaleController.getString(R.string.RazGramGiftsEnhancedView),
                        LocaleController.getString(R.string.RazGramGiftsEnhancedViewSub))
                .setChecked(RazGramPrefs.isGiftsEnhancedView()));
        items.add(UItem.asButtonCheck(ID_RG_GIFTS_PARTICLES,
                        LocaleController.getString(R.string.RazGramGiftsParticlesEffect),
                        LocaleController.getString(R.string.RazGramGiftsParticlesEffectSub))
                .setChecked(RazGramPrefs.isGiftsParticlesEffect()));
        items.add(UItem.asButton(ID_RG_GIFTS_SHOWCASE,
                R.drawable.menu_gift,
                LocaleController.getString(R.string.RazGramShopTitle),
                "★ " + RazGramPrefs.getLocalStarsCount()));
        items.add(UItem.asButtonCheck(ID_RG_LOCAL_GIFTS_ENABLED,
                        LocaleController.getString(R.string.RazGramLocalGiftsEnabled),
                        LocaleController.getString(R.string.RazGramLocalGiftsEnabledSub))
                .setChecked(RazGramPrefs.isLocalGiftsEnabled()));
        items.add(UItem.asButton(ID_RG_LOCAL_GIFTS_MANAGE,
                R.drawable.menu_gift,
                LocaleController.getString(R.string.RazGramLocalGiftsManage),
                String.valueOf(RazGramPrefs.getLocalSavedGiftsCount())));
        items.add(UItem.asButton(ID_RG_RARE_GIFTS,
                R.drawable.menu_gift,
                LocaleController.getString(R.string.RazGramRareGiftsTitle),
                LocaleController.getString(R.string.RazGramRareGiftsSub)));
        items.add(UItem.asShadow(null));

        // === Section: Прокси и VPN ===
        items.add(UItem.asHeader(LocaleController.getString(R.string.RazGramSectionProxy)));
        items.add(UItem.asButtonCheck(ID_RG_PROXY_TOGGLE,
                        LocaleController.getString(R.string.RazGramProxyToggle),
                        LocaleController.getString(R.string.RazGramProxyToggleSub))
                .setChecked(SharedConfig.isProxyEnabled()));
        String proxyAddr = (SharedConfig.currentProxy != null
                && SharedConfig.currentProxy.settings != null
                && SharedConfig.currentProxy.settings.getAddress() != null)
                ? SharedConfig.currentProxy.settings.getAddress() : "";
        items.add(UItem.asButton(ID_RG_PROXY_SETTINGS,
                R.drawable.msg_settings,
                LocaleController.getString(R.string.RazGramProxyOpenSettings),
                proxyAddr));
        items.add(UItem.asShadow(LocaleController.getString(R.string.RazGramProxyAbout)));

        // === Preserved Mercurygram Section: Media & Camera ===
        items.add(UItem.asHeader(LocaleController.getString(R.string.RazGramSectionMedia)));
        items.add(UItem.asButtonCheck(ID_REAR_ROUND_VIDEOS,
                        LocaleController.getString(R.string.RearRoundVideos),
                        LocaleController.getString(R.string.RazGramRearRoundVideosSub))
                .setChecked(getUserConfig().mg.rearRoundCamera));
        items.add(UItem.asButtonCheck(ID_INAPP_CAMERA,
                        LocaleController.getString(R.string.MercurygramInAppCamera),
                        LocaleController.getString(R.string.RazGramInAppCameraSub))
                .setChecked(SharedConfig.inappCamera));
        if (!SharedConfig.inappCamera) {
            items.add(UItem.asButtonCheck(ID_HIDE_CAMERA_TILE,
                            LocaleController.getString(R.string.MercurygramHideCameraTile),
                            LocaleController.getString(R.string.RazGramHideCameraTileSub))
                    .setChecked(SharedConfig.mg_hideCameraTile));
        }
        items.add(UItem.asButtonCheck(ID_DISABLE_LIVE_PHOTOS,
                        LocaleController.getString(R.string.MercurygramDisableLivePhotos),
                        LocaleController.getString(R.string.RazGramDisableLivePhotosSub))
                .setChecked(getUserConfig().mg.disableLivePhotosByDefault));
        items.add(UItem.asButtonCheck(ID_DISABLE_PROXIMITY_SENSOR,
                        LocaleController.getString(R.string.MercurygramDisableProximitySensor),
                        LocaleController.getString(R.string.RazGramDisableProximitySub))
                .setChecked(SharedConfig.mg_disableProximitySensor));
        items.add(UItem.asShadow(null));

        // === Preserved Mercurygram Section: Privacy, Vault, Tor, AI, Translation ===
        items.add(UItem.asHeader(LocaleController.getString(R.string.RazGramSectionPrivacy)));
        boolean vaultUnlocked = MgVault.isUnlocked(currentAccount);
        items.add(UItem.asButton(ID_VAULT,
                R.drawable.msg2_secret,
                LocaleController.getString(R.string.MercurygramVault),
                LocaleController.getString(vaultUnlocked ? R.string.MercurygramVaultUnlocked
                        : MgVault.channelId(currentAccount) != 0 ? R.string.MercurygramVaultLocked
                        : R.string.MercurygramVaultNone)));
        if (vaultUnlocked) {
            items.add(UItem.asButton(ID_VAULT_LOCK, LocaleController.getString(R.string.MercurygramVaultLock)));
        }
        items.add(UItem.asShadow(LocaleController.getString(R.string.MercurygramVaultAbout)));

        if (!it.belloworld.mercurygram.tor.MgTorClient.isFdroidPreS()) {
            items.add(UItem.asButton(ID_TOR_SETTINGS,
                    R.drawable.msg_settings,
                    LocaleController.getString(R.string.MercurygramTor),
                    LocaleController.getString(SharedConfig.mg_useTor
                            ? R.string.NotificationsOn : R.string.NotificationsOff)));
            items.add(UItem.asShadow(MgSettingsScope.withAllAccountsNote(
                    LocaleController.getString(R.string.MercurygramTorAbout))));
        }

        items.add(UItem.asButtonCheck(ID_REDUCE_TRACKING_FINGERPRINT,
                        LocaleController.getString(R.string.MercurygramReduceTrackingFingerprint),
                        LocaleController.getString(R.string.MercurygramReduceTrackingFingerprintAbout))
                .setChecked(SharedConfig.reduceTrackingFingerprint));
        String exhaustedNames = collectExhaustedAccountNames();
        if (SharedConfig.reduceTrackingFingerprint && exhaustedNames != null) {
            items.add(UItem.asShadow(LocaleController.formatString(
                    "MercurygramReduceTrackingFingerprintExhaustedFooter",
                    R.string.MercurygramReduceTrackingFingerprintExhaustedFooter,
                    exhaustedNames)));
        }

        items.add(UItem.asButtonCheck(ID_DISABLE_GLOBAL_SEARCH,
                        LocaleController.getString(R.string.MercurygramDisableGlobalSearch),
                        LocaleController.getString(R.string.MercurygramDisableGlobalSearchAbout))
                .setChecked(getUserConfig().mg.disableGlobalSearch));
        items.add(UItem.asButtonCheck(ID_DISABLE_AI_EDITOR,
                        LocaleController.getString(R.string.MercurygramDisableAiEditor),
                        LocaleController.getString(R.string.MercurygramDisableAiEditorAbout))
                .setChecked(getUserConfig().mg.disableAiEditor));
        items.add(UItem.asButtonCheck(ID_DISABLE_AI_SUMMARY,
                        LocaleController.getString(R.string.MercurygramDisableAiSummary),
                        LocaleController.getString(R.string.MercurygramDisableAiSummaryAbout))
                .setChecked(getUserConfig().mg.disableAiSummary));
        items.add(UItem.asButtonCheck(ID_DISABLE_INSTANT_VIEW,
                        LocaleController.getString(R.string.MercurygramDisableInstantView),
                        LocaleController.getString(R.string.MercurygramDisableInstantViewAbout))
                .setChecked(getUserConfig().mg.disableInstantView));
        items.add(UItem.asButtonCheck(ID_DISABLE_LINK_PREVIEWS,
                        LocaleController.getString(R.string.MercurygramDisableLinkPreviews),
                        LocaleController.getString(R.string.MercurygramDisableLinkPreviewsAbout))
                .setChecked(getUserConfig().mg.disableLinkPreviews));
        items.add(UItem.asButtonCheck(ID_STRIP_TRACKING_PARAMS,
                        LocaleController.getString(R.string.MercurygramStripTrackingParams),
                        LocaleController.getString(R.string.MercurygramStripTrackingParamsAbout))
                .setChecked(getUserConfig().mg.stripTrackingParams));
        items.add(UItem.asButtonCheck(ID_DISABLE_CLOUD_DRAFTS,
                        LocaleController.getString(R.string.MercurygramDisableCloudDrafts),
                        LocaleController.getString(R.string.MercurygramDisableCloudDraftsAbout))
                .setChecked(getUserConfig().mg.disableCloudDrafts));
        items.add(UItem.asButtonCheck(ID_CONFIRM_INTERNAL_LINKS,
                        LocaleController.getString(R.string.MercurygramConfirmInternalLinks),
                        LocaleController.getString(R.string.MercurygramConfirmInternalLinksAbout))
                .setChecked(getUserConfig().mg.confirmInternalLinks));
        items.add(UItem.asButtonCheck(ID_PREFER_SECRET_CHATS,
                        LocaleController.getString(R.string.MercurygramPreferSecretChats),
                        LocaleController.getString(R.string.MercurygramPreferSecretChatsAbout))
                .setChecked(getUserConfig().mg.preferSecretChats));
        items.add(UItem.asButtonCheck(ID_SECRET_CHAT_ACCESSIBILITY,
                        LocaleController.getString(R.string.MercurygramSecretChatAccessibility),
                        LocaleController.getString(R.string.MercurygramSecretChatAccessibilityAbout))
                .setChecked(getUserConfig().mg.secretChatAccessibility));

        items.add(UItem.asButton(ID_TRANSLATION,
                LocaleController.getString(R.string.MercurygramTranslationSettings),
                translationModeShortLabel()));
        items.add(UItem.asButton(ID_TRANSCRIPTION,
                LocaleController.getString(R.string.MercurygramTranscriptionTitle),
                transcriptionShortLabel()));
        items.add(UItem.asShadow(null));

        // === Preserved Accounts, Push & Updates ===
        items.add(UItem.asHeader(LocaleController.getString(R.string.RazGramSectionSystem)));
        if (HiddenAccountHelper.shouldShowSettingsEntry(currentAccount)) {
            int hiddenCount = 0;
            for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
                if (HiddenAccountHelper.isAccountHidden(a)) {
                    hiddenCount++;
                }
            }
            String value = hiddenCount > 0 ? Integer.toString(hiddenCount) : LocaleController.getString(R.string.PasswordOff);
            items.add(UItem.asButton(ID_HIDDEN_ACCOUNTS, R.drawable.msg2_secret, LocaleController.getString(R.string.HiddenAccounts), value));
        }
        if (HiddenAccountHelper.getVisibleAccountsCount() > 1) {
            items.add(UItem.asButton(ID_ACCOUNT_ORDER, R.drawable.tabs_reorder, LocaleController.getString(R.string.MercurygramAccountOrder)));
        }

        CharSequence pushValue;
        if (SharedConfig.disableUnifiedPush) {
            pushValue = LocaleController.getString(R.string.NotificationsOff);
        } else {
            String distributor = UnifiedPush.getAckDistributor(ApplicationLoader.applicationContext);
            if (distributor == null) {
                distributor = UnifiedPush.getSavedDistributor(ApplicationLoader.applicationContext);
            }
            pushValue = distributor != null
                    ? MgEmbeddedFcmDistributor.label(distributor)
                    : LocaleController.getString(R.string.NotSet);
        }
        items.add(UItem.asButton(ID_UNIFIED_PUSH,
                R.drawable.msg_notifications,
                LocaleController.getString(R.string.MercurygramUnifiedPush),
                pushValue));

        if (MgUpdateChecker.canSelfInstall()) {
            items.add(UItem.asButtonCheck(ID_DISABLE_AUTO_UPDATE,
                            LocaleController.getString(R.string.MercurygramDisableAutoUpdate),
                            LocaleController.getString(R.string.MercurygramDisableAutoUpdateAbout))
                    .setChecked(SharedConfig.disableAutoUpdate));
            if (!MgUpdateChecker.isBetaChannel()) {
                items.add(UItem.asButtonCheck(ID_ACCEPT_PRERELEASES,
                                LocaleController.getString(R.string.MercurygramAcceptPreReleaseUpdates),
                                LocaleController.getString(R.string.MercurygramAcceptPreReleaseUpdatesAbout))
                        .setChecked(SharedConfig.acceptPreReleaseUpdates));
            }
            String checkSubtitle = SharedConfig.mgLastUpdateCheckTime > 0
                    ? LocaleController.formatString("MercurygramCheckForUpdatesLastChecked",
                            R.string.MercurygramCheckForUpdatesLastChecked,
                            LocaleController.formatDateTime(SharedConfig.mgLastUpdateCheckTime / 1000, true))
                    : LocaleController.getString(R.string.MercurygramCheckForUpdatesNever);
            items.add(UItem.asButton(ID_CHECK_FOR_UPDATES_NOW,
                    LocaleController.getString(R.string.MercurygramCheckForUpdatesNow), checkSubtitle));
        }
        items.add(UItem.asShadow(null));

        // === Section 5: О RazGram ===
        items.add(UItem.asHeader(LocaleController.getString(R.string.RazGramSectionAbout)));
        String buildTag = MgUpdateChecker.currentInstallVersion();
        items.add(UItem.asButton(ID_RG_ABOUT_VERSION,
                R.drawable.msg_info,
                LocaleController.getString(R.string.RazGramAboutVersion),
                buildTag));
        items.add(UItem.asButton(ID_RG_ABOUT_PACKAGE,
                R.drawable.msg_settings,
                LocaleController.getString(R.string.RazGramAboutPackage),
                ApplicationLoader.getApplicationId()));
        items.add(UItem.asButton(ID_RG_ABOUT_CHANNEL,
                R.drawable.msg_link,
                LocaleController.getString(R.string.RazGramChannel),
                "@RazGram1"));
        items.add(UItem.asButton(ID_RG_ABOUT_CHAT,
                R.drawable.msg_link,
                LocaleController.getString(R.string.RazGramChat),
                "@RazGram2"));
        items.add(UItem.asButton(ID_RG_ABOUT_WEBSITE,
                R.drawable.msg_info,
                LocaleController.getString(R.string.RazGramWebsite),
                "GitHub Pages"));
        items.add(UItem.asButton(ID_RG_ABOUT_ASK,
                R.drawable.msg_info,
                LocaleController.getString(R.string.RazGramAskQuestionTitle),
                "@bardz / @sliserkopi"));
        items.add(UItem.asButton(ID_RG_ABOUT_SOURCE,
                R.drawable.msg_link,
                LocaleController.getString(R.string.RazGramAboutSource),
                "GitHub"));
        items.add(UItem.asShadow(LocaleController.getString(R.string.RazGramAboutFooter)));
    }

    private View createHeroCard() {
        Context context = getParentActivity();
        if (context == null) {
            context = ApplicationLoader.applicationContext;
        }
        final boolean dark = Theme.isCurrentThemeDark();
        final int accent1 = RazGramPrefs.getAccentColor();
        final int accent2 = RazGramPrefs.getAccentColorEnd();
        final boolean showPremium = RazGramPrefs.isLocalPremiumBadge();
        final boolean showSparkles = RazGramPrefs.isGiftsParticlesEffect();
        final boolean showPlane = RazGramPrefs.isPixelAvatarStyle();

        FrameLayout wrapper = new FrameLayout(context);
        int padH = AndroidUtilities.dp(16);
        int padV = AndroidUtilities.dp(12);
        wrapper.setPadding(padH, padV, padH, AndroidUtilities.dp(6));

        GradientDrawable cardBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                dark
                        ? new int[]{ColorUtils.blendARGB(0xFF2B251F, accent1, 0.28f), 0xFF1F1B17}
                        : new int[]{RazGramPrefs.COLOR_CREAM_BG, ColorUtils.blendARGB(RazGramPrefs.COLOR_SAND_LIGHT, accent2, 0.22f)}
        );
        cardBg.setCornerRadius(AndroidUtilities.dp(20));
        cardBg.setStroke(AndroidUtilities.dp(1), ColorUtils.setAlphaComponent(accent1, dark ? 110 : 85));

        FrameLayout card = new FrameLayout(context);
        card.setBackground(cardBg);
        card.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16));

        if (showSparkles) {
            TextView sparkle = new TextView(context);
            sparkle.setText("✦  ✧");
            sparkle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            sparkle.setTextColor(ColorUtils.setAlphaComponent(accent1, dark ? 190 : 165));
            card.addView(sparkle, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.RIGHT));
        }

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        // Plane avatar badge
        GradientDrawable badgeBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{RazGramPrefs.COLOR_CREAM_BG, RazGramPrefs.COLOR_SAND_WARM}
        );
        badgeBg.setShape(GradientDrawable.OVAL);
        badgeBg.setStroke(AndroidUtilities.dp(2), ColorUtils.setAlphaComponent(accent1, 140));

        ImageView iconView = new ImageView(context);
        iconView.setImageResource(showPlane ? R.drawable.razgram_logo : R.mipmap.ic_launcher_round);
        iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int ip = AndroidUtilities.dp(showPlane ? 8 : 2);
        iconView.setPadding(ip, ip, ip, ip);
        iconView.setBackground(badgeBg);
        row.addView(iconView, LayoutHelper.createLinear(64, 64, 0, 0, 14, 0));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);

        LinearLayout titleRow = new LinearLayout(context);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleView = new TextView(context);
        titleView.setText(LocaleController.getString(R.string.RazGramTitle));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22);
        titleView.setTypeface(AndroidUtilities.bold());
        titleView.setTextColor(dark ? Color.WHITE : RazGramPrefs.COLOR_CHARCOAL_OUTLINE);
        titleRow.addView(titleView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        if (showPremium) {
            TextView badge = new TextView(context);
            badge.setText("★ PRO");
            badge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setTextColor(Color.WHITE);
            badge.setPadding(AndroidUtilities.dp(7), AndroidUtilities.dp(2), AndroidUtilities.dp(7), AndroidUtilities.dp(2));
            GradientDrawable pillBg = new GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{accent1, accent2}
            );
            pillBg.setCornerRadius(AndroidUtilities.dp(10));
            badge.setBackground(pillBg);
            titleRow.addView(badge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 8, 0, 0, 0));
        }

        textCol.addView(titleRow, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        TextView subView = new TextView(context);
        subView.setText(LocaleController.getString(R.string.RazGramHeroTagline));
        subView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        subView.setTextColor(dark ? 0xFFD9CFC0 : RazGramPrefs.COLOR_TAUPE_GREY);
        textCol.addView(subView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 6));

        TextView buildPill = new TextView(context);
        String buildTag = MgUpdateChecker.currentInstallVersion();
        String buildText = LocaleController.formatString(R.string.RazGramHeroBuildTag, buildTag);
        if (buildText == null || buildText.isEmpty() || buildText.startsWith("LOC_ERR")) {
            buildText = "Build " + buildTag;
        }
        buildPill.setText(buildText);
        buildPill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        buildPill.setTypeface(AndroidUtilities.bold());
        buildPill.setTextColor(RazGramPrefs.getAccentTextColor());
        buildPill.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(3), AndroidUtilities.dp(8), AndroidUtilities.dp(3));
        GradientDrawable buildBg = new GradientDrawable();
        buildBg.setColor(ColorUtils.setAlphaComponent(accent1, dark ? 48 : 30));
        buildBg.setCornerRadius(AndroidUtilities.dp(8));
        buildPill.setBackground(buildBg);
        textCol.addView(buildPill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        row.addView(textCol, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));
        card.addView(row, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        wrapper.addView(card, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return wrapper;
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_RG_ACCENT_ENABLED:
                RazGramPrefs.setAccentEnabled(!RazGramPrefs.isAccentEnabled());
                refreshList();
                break;
            case ID_RG_ACCENT_PRESET:
                showAccentPresetDialog();
                break;
            case ID_RG_PIXEL_AVATAR:
                RazGramPrefs.setPixelAvatarStyle(!RazGramPrefs.isPixelAvatarStyle());
                refreshList();
                break;
            case ID_RG_AVATAR_BIRD:
                RazGramPrefs.setAvatarBirdEnabled(!RazGramPrefs.isAvatarBirdEnabled());
                refreshList();
                break;
            case ID_RG_PROFILE_STYLE:
                presentFragment(new PeerColorActivity(0));
                break;
            case ID_RG_LOCAL_STARS_ENABLED:
                RazGramPrefs.setLocalStarsEnabled(!RazGramPrefs.isLocalStarsEnabled());
                getNotificationCenter().postNotificationName(NotificationCenter.starBalanceUpdated);
                refreshList();
                break;
            case ID_RG_LOCAL_STARS_COUNT:
                showLocalStarsCountDialog();
                break;
            case ID_RG_LOCAL_GRAM_ENABLED:
                RazGramPrefs.setLocalGramEnabled(!RazGramPrefs.isLocalGramEnabled());
                if (RazGramPrefs.isLocalGramEnabled()) {
                    RazGramPrefs.setGramCardActivated(true);
                }
                refreshList();
                break;
            case ID_RG_LOCAL_GRAM_COUNT:
                showLocalGramCountDialog();
                break;
            case ID_RG_GHOST_MODE:
                presentFragment(new RazGramGhostSettingsActivity());
                break;
            case ID_RG_VERIFIED_BADGE:
                RazGramPrefs.setLocalVerifiedBadge(!RazGramPrefs.isLocalVerifiedBadge());
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_ALL);
                refreshList();
                break;
            case ID_RG_CARD_BG_CLEAR:
                RazGramPrefs.setGramCardBgPath("");
                refreshList();
                break;
            case ID_RG_FONT_PICK:
                showFontPickerSheet();
                break;
            case ID_RG_COLLECTIBLE_PHONE_ENABLED:
                RazGramPrefs.setCollectiblePhoneEnabled(!RazGramPrefs.isCollectiblePhoneEnabled());
                refreshList();
                break;
            case ID_RG_COLLECTIBLE_PHONE_EDIT:
                showCollectiblePhoneSheet();
                break;
            case ID_RG_COLLECTIBLE_USERNAMES_ENABLED:
                RazGramPrefs.setCollectibleUsernamesEnabled(!RazGramPrefs.isCollectibleUsernamesEnabled());
                refreshList();
                break;
            case ID_RG_COLLECTIBLE_USERNAMES_EDIT:
                showCollectibleUsernamesSheet();
                break;
            case ID_RG_RARE_GIFTS:
                RazGramRareGiftsSheet.show(getParentActivity(), currentAccount, getResourceProvider(), false, this::refreshList);
                break;
            case ID_RG_LOCAL_GIFTS_ENABLED:
                RazGramPrefs.setLocalGiftsEnabled(!RazGramPrefs.isLocalGiftsEnabled());
                refreshList();
                break;
            case ID_RG_LOCAL_GIFTS_MANAGE:
                RazGramRareGiftsSheet.show(getParentActivity(), currentAccount, getResourceProvider(), true, this::refreshList);
                break;
            case ID_RG_PROXY_TOGGLE:
                handleQuickProxyToggle();
                break;
            case ID_RG_PROXY_SETTINGS:
                presentFragment(new ProxyListActivity());
                break;
            case ID_RG_CUSTOM_CHAT_BG:
                RazGramPrefs.setCustomChatBg(!RazGramPrefs.isCustomChatBg());
                refreshList();
                break;
            case ID_RG_LOCAL_AVATAR_GLOW:
                RazGramPrefs.setLocalAvatarGlow(!RazGramPrefs.isLocalAvatarGlow());
                refreshList();
                break;
            case ID_RG_COMMUNITY_BADGES:
                RazGramPrefs.setCommunityBadges(!RazGramPrefs.isCommunityBadges());
                refreshList();
                break;
            case ID_RG_COMMUNITY_USERNAME_BADGE:
                RazGramPrefs.setCommunityUsernameBadge(!RazGramPrefs.isCommunityUsernameBadge());
                refreshList();
                break;
            case ID_RG_GIFTS_SHOWCASE:
                presentFragment(new StarsIntroActivity());
                break;
            case ID_RG_OPEN_THEMES:
                presentFragment(new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC));
                break;
            case ID_RG_LOCAL_PREMIUM_BADGE:
                RazGramPrefs.setLocalPremiumBadge(!RazGramPrefs.isLocalPremiumBadge());
                if (RazGramPrefs.isLocalPremiumBadge()) {
                    RazGramPrefs.applySavedProfileStyle(getUserConfig().getCurrentUser());
                }
                getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces,
                        MessagesController.UPDATE_MASK_NAME | MessagesController.UPDATE_MASK_EMOJI_STATUS | MessagesController.UPDATE_MASK_ALL);
                refreshList();
                break;
            case ID_RG_LOCAL_PROFILE_ACCENT:
                RazGramPrefs.setLocalProfileAccent(!RazGramPrefs.isLocalProfileAccent());
                refreshList();
                break;
            case ID_RG_GIFTS_ENHANCED:
                RazGramPrefs.setGiftsEnhancedView(!RazGramPrefs.isGiftsEnhancedView());
                refreshList();
                break;
            case ID_RG_GIFTS_PARTICLES:
                RazGramPrefs.setGiftsParticlesEffect(!RazGramPrefs.isGiftsParticlesEffect());
                refreshList();
                break;
            case ID_RG_ABOUT_CHANNEL:
                if (getParentActivity() != null) {
                    Browser.openUrl(getParentActivity(), RazGramPrefs.URL_CHANNEL);
                }
                break;
            case ID_RG_ABOUT_CHAT:
                if (getParentActivity() != null) {
                    Browser.openUrl(getParentActivity(), RazGramPrefs.URL_CHAT);
                }
                break;
            case ID_RG_ABOUT_WEBSITE:
                if (getParentActivity() != null) {
                    Browser.openUrl(getParentActivity(), RazGramPrefs.URL_SITE);
                }
                break;
            case ID_RG_ABOUT_ASK:
                if (getParentActivity() != null) {
                    showDialog(new AlertDialog.Builder(getParentActivity())
                            .setTitle(LocaleController.getString(R.string.RazGramAskQuestionTitle))
                            .setMessage(LocaleController.getString(R.string.RazGramAskQuestionMessage))
                            .setPositiveButton(LocaleController.getString(R.string.RazGramAskBardz), (d, w) ->
                                    Browser.openUrl(getParentActivity(), RazGramPrefs.URL_CREATOR_BARDZ))
                            .setNeutralButton(LocaleController.getString(R.string.RazGramAskSliserkopi), (d, w) ->
                                    Browser.openUrl(getParentActivity(), RazGramPrefs.URL_CREATOR_SLISERKOPI))
                            .setNegativeButton(LocaleController.getString(R.string.RazGramOpenChat), (d, w) ->
                                    Browser.openUrl(getParentActivity(), RazGramPrefs.URL_CHAT))
                            .create());
                }
                break;
            case ID_RG_ABOUT_SOURCE:
                if (getParentActivity() != null) {
                    Browser.openUrl(getParentActivity(), REPO_URL);
                }
                break;
            case ID_RG_ABOUT_VERSION:
            case ID_RG_ABOUT_PACKAGE:
                Toast.makeText(getParentActivity(),
                        "RazGram " + MgUpdateChecker.currentInstallVersion() + " • " + ApplicationLoader.getApplicationId(),
                        Toast.LENGTH_SHORT).show();
                break;
            case ID_HIDDEN_ACCOUNTS:
                presentFragment(new HiddenAccountsActivity());
                break;
            case ID_ACCOUNT_ORDER:
                presentFragment(new MgAccountOrderActivity());
                break;
            case ID_VAULT:
                MgVaultDialogs.openOrSetUp(this);
                break;
            case ID_VAULT_LOCK:
                MgVault.lock(currentAccount);
                refreshList();
                break;
            case ID_MESSAGE_DETAILS_MENU:
                getUserConfig().mg.messageDetailsMenu = !getUserConfig().mg.messageDetailsMenu;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_HIDE_CHAT_KEYBOARD:
                getUserConfig().mg.hideChatKeyboard = !getUserConfig().mg.hideChatKeyboard;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_SHOW_CHAR_COUNTER:
                getUserConfig().mg.showCharCounter = !getUserConfig().mg.showCharCounter;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_HIDE_ALL_TAB:
                getUserConfig().mg.hideAllTab = !getUserConfig().mg.hideAllTab;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_DEFAULT_FOLDER:
                handleDefaultFolderClick();
                break;
            case ID_USE_SYSTEM_FONT:
                SharedConfig.toggleUseSystemFont();
                RazGramPrefs.setCustomFontMode(SharedConfig.useSystemFont ? RazGramPrefs.FONT_MODE_SYSTEM : RazGramPrefs.FONT_MODE_DEFAULT);
                refreshList();
                break;
            case ID_HIDE_STORIES:
                getUserConfig().mg.hideStories = !getUserConfig().mg.hideStories;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_HIDE_PREMIUM_PROMO:
                getUserConfig().mg.hidePremiumPromo = !getUserConfig().mg.hidePremiumPromo;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_DELETE_FOR_ALL_DEFAULT:
                getUserConfig().mg.deleteForAllByDefault = !getUserConfig().mg.deleteForAllByDefault;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_SAVED_MESSAGES_HISTORY:
                getUserConfig().mg.savedMessagesHistory = !getUserConfig().mg.savedMessagesHistory;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_CLEAR_SAVED_HISTORY:
                confirmClearSavedHistory();
                break;
            case ID_REAR_ROUND_VIDEOS:
                getUserConfig().mg.rearRoundCamera = !getUserConfig().mg.rearRoundCamera;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_DISABLE_LIVE_PHOTOS:
                getUserConfig().mg.disableLivePhotosByDefault = !getUserConfig().mg.disableLivePhotosByDefault;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_DISABLE_PROXIMITY_SENSOR:
                SharedConfig.toggleMgDisableProximitySensor();
                refreshList();
                break;
            case ID_INAPP_CAMERA:
                SharedConfig.toggleInappCamera();
                refreshList();
                break;
            case ID_HIDE_CAMERA_TILE:
                SharedConfig.toggleMgHideCameraTile();
                refreshList();
                break;
            case ID_DISABLE_AUTO_UPDATE:
                SharedConfig.toggleDisableAutoUpdate();
                refreshList();
                break;
            case ID_ACCEPT_PRERELEASES:
                handleAcceptPreReleasesClick();
                break;
            case ID_CHECK_FOR_UPDATES_NOW:
                MgUpdateChecker.checkForUpdates(true);
                showCheckingForUpdatesToast(getParentActivity());
                refreshList();
                break;
            case ID_UNIFIED_PUSH:
                presentFragment(new MgUnifiedPushSettingsActivity());
                break;
            case ID_REDUCE_TRACKING_FINGERPRINT:
                handleReduceTrackingFingerprintClick();
                break;
            case ID_TOR_SETTINGS:
                presentFragment(new MgTorSettingsActivity());
                break;
            case ID_DISABLE_GLOBAL_SEARCH:
                getUserConfig().mg.disableGlobalSearch = !getUserConfig().mg.disableGlobalSearch;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_DISABLE_AI_EDITOR:
                getUserConfig().mg.disableAiEditor = !getUserConfig().mg.disableAiEditor;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_DISABLE_AI_SUMMARY:
                getUserConfig().mg.disableAiSummary = !getUserConfig().mg.disableAiSummary;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_DISABLE_INSTANT_VIEW:
                getUserConfig().mg.disableInstantView = !getUserConfig().mg.disableInstantView;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_DISABLE_LINK_PREVIEWS:
                getUserConfig().mg.disableLinkPreviews = !getUserConfig().mg.disableLinkPreviews;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_STRIP_TRACKING_PARAMS:
                getUserConfig().mg.stripTrackingParams = !getUserConfig().mg.stripTrackingParams;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_DISABLE_CLOUD_DRAFTS:
                getUserConfig().mg.disableCloudDrafts = !getUserConfig().mg.disableCloudDrafts;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_CONFIRM_INTERNAL_LINKS:
                getUserConfig().mg.confirmInternalLinks = !getUserConfig().mg.confirmInternalLinks;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_PREFER_SECRET_CHATS:
                getUserConfig().mg.preferSecretChats = !getUserConfig().mg.preferSecretChats;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_SECRET_CHAT_ACCESSIBILITY:
                getUserConfig().mg.secretChatAccessibility = !getUserConfig().mg.secretChatAccessibility;
                getUserConfig().saveConfig(false);
                refreshList();
                break;
            case ID_TRANSCRIPTION:
                presentFragment(new MercurygramTranscriptionSettingsActivity());
                break;
            case ID_TRANSLATION:
                presentFragment(new MercurygramTranslationSettingsActivity());
                break;
            case ID_EMOJI_PACK:
                presentFragment(new MercurygramEmojiSettingsActivity());
                break;
        }
    }

    private void showGiftsShowcaseDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        boolean dark = Theme.isCurrentThemeDark();
        int accent1 = RazGramPrefs.getAccentColor();
        int accent2 = RazGramPrefs.getAccentColorEnd();
        boolean sparkles = RazGramPrefs.isGiftsParticlesEffect();

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(10), AndroidUtilities.dp(20), AndroidUtilities.dp(10));

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);

        String[] names = new String[]{"Corella Plane", "Golden Star", "Warm Crest"};
        String[] badges = new String[]{sparkles ? "✦ PRO" : "PRO", sparkles ? "✧ RARE" : "RARE", sparkles ? "✦ VIP" : "VIP"};
        for (int i = 0; i < names.length; i++) {
            LinearLayout card = new LinearLayout(context);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            card.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(10));
            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    dark
                            ? new int[]{ColorUtils.blendARGB(0xFF2B251F, accent1, 0.25f), 0xFF1F1B17}
                            : new int[]{RazGramPrefs.COLOR_CREAM_BG, RazGramPrefs.COLOR_SAND_LIGHT}
            );
            bg.setCornerRadius(AndroidUtilities.dp(14));
            bg.setStroke(AndroidUtilities.dp(1.5f), ColorUtils.setAlphaComponent(i == 1 ? accent2 : accent1, 140));
            card.setBackground(bg);

            ImageView iv = new ImageView(context);
            iv.setImageResource(i == 0 ? R.drawable.razgram_logo : (i == 1 ? R.drawable.razgram_avatar : R.drawable.menu_gift));
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            card.addView(iv, LayoutHelper.createLinear(44, 44));

            TextView tv = new TextView(context);
            tv.setText(names[i]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
            tv.setTypeface(AndroidUtilities.bold());
            tv.setGravity(Gravity.CENTER);
            tv.setTextColor(dark ? Color.WHITE : RazGramPrefs.COLOR_CHARCOAL_OUTLINE);
            card.addView(tv, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 6, 0, 2));

            TextView pill = new TextView(context);
            pill.setText(badges[i]);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 9);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setTextColor(Color.WHITE);
            pill.setPadding(AndroidUtilities.dp(6), AndroidUtilities.dp(2), AndroidUtilities.dp(6), AndroidUtilities.dp(2));
            GradientDrawable pbg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{accent1, accent2});
            pbg.setCornerRadius(AndroidUtilities.dp(8));
            pill.setBackground(pbg);
            card.addView(pill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

            LinearLayout.LayoutParams lp = LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f);
            if (i < names.length - 1) lp.rightMargin = AndroidUtilities.dp(8);
            row.addView(card, lp);
        }
        root.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        TextView desc = new TextView(context);
        desc.setText(LocaleController.getString(R.string.RazGramGiftsShowcaseDesc));
        desc.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        desc.setTextColor(dark ? 0xFFD9CFC0 : RazGramPrefs.COLOR_TAUPE_GREY);
        desc.setGravity(Gravity.CENTER);
        root.addView(desc, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 12, 0, 0));

        showDialog(new AlertDialog.Builder(context)
                .setTitle(LocaleController.getString(R.string.RazGramGiftsShowcaseTitle))
                .setView(root)
                .setPositiveButton(LocaleController.getString(R.string.OK), null)
                .create());
    }

    private void handleQuickProxyToggle() {
        if (SharedConfig.currentProxy == null) {
            presentFragment(new ProxyListActivity());
            return;
        }
        boolean enable = !SharedConfig.isProxyEnabled();
        MessagesController.getGlobalMainSettings().edit().putBoolean("proxy_enabled", enable).apply();
        ConnectionsManager.setProxySettings(enable, SharedConfig.currentProxy.settings);
        NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.proxySettingsChanged);
        refreshList();
    }

    private void showLocalStarsCountDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        EditText edit = new EditText(context);
        edit.setInputType(InputType.TYPE_CLASS_NUMBER);
        edit.setText(String.valueOf(RazGramPrefs.getLocalStarsCount()));
        edit.setSelection(edit.getText().length());
        FrameLayout wrap = new FrameLayout(context);
        wrap.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(8), AndroidUtilities.dp(24), 0);
        wrap.addView(edit, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        showDialog(new AlertDialog.Builder(context)
                .setTitle(LocaleController.getString(R.string.RazGramLocalStarsDialogTitle))
                .setView(wrap)
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .setPositiveButton(LocaleController.getString(R.string.OK), (d, w) -> {
                    try {
                        long v = Long.parseLong(edit.getText().toString().trim());
                        RazGramPrefs.setLocalStarsCount(v);
                        RazGramPrefs.setLocalStarsEnabled(true);
                        getNotificationCenter().postNotificationName(NotificationCenter.starBalanceUpdated);
                        refreshList();
                    } catch (NumberFormatException ignored) {
                    }
                })
                .create());
    }

    private static String currentFontLabel() {
        int mode = RazGramPrefs.getCustomFontMode();
        if (mode == RazGramPrefs.FONT_MODE_CUSTOM) return LocaleController.getString(R.string.RazGramFontCustom);
        if (mode == RazGramPrefs.FONT_MODE_SYSTEM || SharedConfig.useSystemFont) return LocaleController.getString(R.string.RazGramFontSystem);
        return LocaleController.getString(R.string.RazGramFontDefault);
    }

    private void showFontPickerSheet() {
        Context context = getParentActivity();
        if (context == null) return;
        org.telegram.ui.ActionBar.BottomSheet sheet = new org.telegram.ui.ActionBar.BottomSheet(context, true, getResourceProvider());
        sheet.fixNavigationBarKey(Theme.key_dialogBackground);
        sheet.setBackgroundColor(0xFF0E141B);

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(16), AndroidUtilities.dp(20), AndroidUtilities.dp(18));

        TextView title = new TextView(context);
        title.setText(LocaleController.getString(R.string.RazGramSectionFonts));
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19);
        title.setTypeface(AndroidUtilities.bold());
        title.setTextColor(Color.WHITE);
        box.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        String[] labels = new String[]{
                LocaleController.getString(R.string.RazGramFontDefault),
                LocaleController.getString(R.string.RazGramFontSystem),
                LocaleController.getString(R.string.RazGramFontPickTtf)
        };
        int curMode = RazGramPrefs.getCustomFontMode();
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView row = new TextView(context);
            boolean active = (idx == curMode) || (idx == 1 && SharedConfig.useSystemFont && curMode != RazGramPrefs.FONT_MODE_CUSTOM);
            row.setText((active ? "✓  " : "") + labels[i]);
            row.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
            row.setTypeface(active ? AndroidUtilities.bold() : Typeface.DEFAULT);
            row.setTextColor(active ? 0xFF5AC8FA : Color.WHITE);
            row.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(12), AndroidUtilities.dp(14), AndroidUtilities.dp(12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(active ? 0xFF1A2A3A : 0xFF16202B);
            bg.setCornerRadius(AndroidUtilities.dp(14));
            bg.setStroke(AndroidUtilities.dp(1), active ? 0x5529A9EB : 0x1AFFFFFF);
            row.setBackground(bg);
            row.setOnClickListener(v -> {
                if (idx == 0) {
                    RazGramPrefs.setCustomFontMode(RazGramPrefs.FONT_MODE_DEFAULT);
                    if (SharedConfig.useSystemFont) SharedConfig.toggleUseSystemFont();
                    Toast.makeText(context, LocaleController.getString(R.string.RazGramFontRestartHint), Toast.LENGTH_SHORT).show();
                    refreshList();
                    sheet.dismiss();
                } else if (idx == 1) {
                    RazGramPrefs.setCustomFontMode(RazGramPrefs.FONT_MODE_SYSTEM);
                    if (!SharedConfig.useSystemFont) SharedConfig.toggleUseSystemFont();
                    Toast.makeText(context, LocaleController.getString(R.string.RazGramFontRestartHint), Toast.LENGTH_SHORT).show();
                    refreshList();
                    sheet.dismiss();
                } else {
                    sheet.dismiss();
                    try {
                        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_GET_CONTENT);
                        intent.setType("*/*");
                        intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
                        if (getParentActivity() != null) {
                            org.telegram.ui.LaunchActivity.onRazGramFontPicked = this::refreshList;
                            getParentActivity().startActivityForResult(intent, org.telegram.ui.LaunchActivity.REQUEST_CODE_RAZGRAM_FONT_TTF);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
            box.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));
        }

        sheet.setCustomView(box);
        showDialog(sheet);
    }

    private void showCollectiblePhoneSheet() {
        Context context = getParentActivity();
        if (context == null) return;
        org.telegram.ui.ActionBar.BottomSheet sheet = new org.telegram.ui.ActionBar.BottomSheet(context, true, getResourceProvider());
        sheet.fixNavigationBarKey(Theme.key_dialogBackground);
        sheet.setBackgroundColor(0xFF0E141B);

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(16), AndroidUtilities.dp(20), AndroidUtilities.dp(18));

        TextView title = new TextView(context);
        title.setText(LocaleController.getString(R.string.RazGramCollectiblePhone));
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19);
        title.setTypeface(AndroidUtilities.bold());
        title.setTextColor(Color.WHITE);
        box.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        EditText phoneEdit = makeDarkInput(context, LocaleController.getString(R.string.RazGramCollectiblePhoneHint), RazGramPrefs.getCollectiblePhone(), InputType.TYPE_CLASS_PHONE);
        box.addView(phoneEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        String curDate = sdf.format(new java.util.Date(RazGramPrefs.getCollectiblePhoneDate() * 1000L));
        EditText dateEdit = makeDarkInput(context, LocaleController.getString(R.string.RazGramCollectibleDateHint), curDate, InputType.TYPE_CLASS_TEXT);
        box.addView(dateEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        EditText tonEdit = makeDarkInput(context, LocaleController.getString(R.string.RazGramCollectibleTonHint), String.valueOf(RazGramPrefs.getCollectiblePhoneTon()), InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        box.addView(tonEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        EditText usdEdit = makeDarkInput(context, LocaleController.getString(R.string.RazGramCollectibleUsdHint), String.valueOf(RazGramPrefs.getCollectiblePhoneUsd()), InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        box.addView(usdEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        TextView save = makeAccentPillButton(context, LocaleController.getString(R.string.OK));
        save.setOnClickListener(v -> {
            RazGramPrefs.setCollectiblePhone(phoneEdit.getText().toString());
            try {
                java.util.Date d = sdf.parse(dateEdit.getText().toString().trim());
                if (d != null) RazGramPrefs.setCollectiblePhoneDate((int) (d.getTime() / 1000L));
            } catch (Throwable ignored) {
            }
            try {
                RazGramPrefs.setCollectiblePhoneTon(Double.parseDouble(tonEdit.getText().toString().trim().replace(',', '.')));
            } catch (Throwable ignored) {
            }
            try {
                RazGramPrefs.setCollectiblePhoneUsd(Double.parseDouble(usdEdit.getText().toString().trim().replace(',', '.')));
            } catch (Throwable ignored) {
            }
            RazGramPrefs.setCollectiblePhoneEnabled(true);
            refreshList();
            sheet.dismiss();
        });
        box.addView(save, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        sheet.setCustomView(box);
        showDialog(sheet);
    }

    private void showCollectibleUsernamesSheet() {
        Context context = getParentActivity();
        if (context == null) return;
        org.telegram.ui.ActionBar.BottomSheet sheet = new org.telegram.ui.ActionBar.BottomSheet(context, true, getResourceProvider());
        sheet.fixNavigationBarKey(Theme.key_dialogBackground);
        sheet.setBackgroundColor(0xFF0E141B);

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(16), AndroidUtilities.dp(20), AndroidUtilities.dp(18));

        TextView title = new TextView(context);
        title.setText(LocaleController.getString(R.string.RazGramCollectibleUsernames));
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19);
        title.setTypeface(AndroidUtilities.bold());
        title.setTextColor(Color.WHITE);
        box.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        EditText primaryEdit = makeDarkInput(context, LocaleController.getString(R.string.RazGramCollectiblePrimaryHint), RazGramPrefs.getPrimaryUsername(), InputType.TYPE_CLASS_TEXT);
        box.addView(primaryEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        EditText extraEdit = makeDarkInput(context, LocaleController.getString(R.string.RazGramCollectibleExtraHint), RazGramPrefs.getCollectibleUsernamesRaw(), InputType.TYPE_CLASS_TEXT);
        box.addView(extraEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        String curDate = sdf.format(new java.util.Date(RazGramPrefs.getCollectibleUsernamesDate() * 1000L));
        EditText dateEdit = makeDarkInput(context, LocaleController.getString(R.string.RazGramCollectibleDateHint), curDate, InputType.TYPE_CLASS_TEXT);
        box.addView(dateEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        EditText tonEdit = makeDarkInput(context, LocaleController.getString(R.string.RazGramCollectibleTonHint), String.valueOf(RazGramPrefs.getCollectibleUsernamesTon()), InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        box.addView(tonEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        EditText usdEdit = makeDarkInput(context, LocaleController.getString(R.string.RazGramCollectibleUsdHint), String.valueOf(RazGramPrefs.getCollectibleUsernamesUsd()), InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        box.addView(usdEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        TextView save = makeAccentPillButton(context, LocaleController.getString(R.string.OK));
        save.setOnClickListener(v -> {
            RazGramPrefs.setPrimaryUsername(primaryEdit.getText().toString());
            RazGramPrefs.setCollectibleUsernamesRaw(extraEdit.getText().toString());
            try {
                java.util.Date d = sdf.parse(dateEdit.getText().toString().trim());
                if (d != null) RazGramPrefs.setCollectibleUsernamesDate((int) (d.getTime() / 1000L));
            } catch (Throwable ignored) {
            }
            try {
                RazGramPrefs.setCollectibleUsernamesTon(Double.parseDouble(tonEdit.getText().toString().trim().replace(',', '.')));
            } catch (Throwable ignored) {
            }
            try {
                RazGramPrefs.setCollectibleUsernamesUsd(Double.parseDouble(usdEdit.getText().toString().trim().replace(',', '.')));
            } catch (Throwable ignored) {
            }
            RazGramPrefs.setCollectibleUsernamesEnabled(true);
            refreshList();
            sheet.dismiss();
        });
        box.addView(save, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        sheet.setCustomView(box);
        showDialog(sheet);
    }

    private static EditText makeDarkInput(Context context, String hint, String value, int inputType) {
        EditText edit = new EditText(context);
        edit.setInputType(inputType);
        edit.setHint(hint);
        edit.setHintTextColor(0x66FFFFFF);
        edit.setTextColor(Color.WHITE);
        edit.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        edit.setSingleLine(true);
        edit.setText(value != null ? value : "");
        edit.setSelection(edit.getText().length());
        edit.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(11), AndroidUtilities.dp(14), AndroidUtilities.dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF16202B);
        bg.setCornerRadius(AndroidUtilities.dp(14));
        bg.setStroke(AndroidUtilities.dp(1), 0x1AFFFFFF);
        edit.setBackground(bg);
        return edit;
    }

    private static TextView makeAccentPillButton(Context context, String label) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        btn.setTypeface(AndroidUtilities.bold());
        btn.setTextColor(Color.WHITE);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(13), AndroidUtilities.dp(16), AndroidUtilities.dp(13));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF29A9EB);
        bg.setCornerRadius(AndroidUtilities.dp(18));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(AndroidUtilities.dp(18));
        btn.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x44FFFFFF), bg, mask));
        return btn;
    }

    private View createGramWalletCard() {
        Context context = getParentActivity();
        if (context == null) {
            context = ApplicationLoader.applicationContext;
        }
        FrameLayout wrapper = new FrameLayout(context);
        wrapper.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(6), AndroidUtilities.dp(16), AndroidUtilities.dp(6));

        int themeIdx = RazGramPrefs.getGramCardTheme();
        int[] colors;
        switch (themeIdx) {
            case RazGramPrefs.GRAM_THEME_BLACK:
                colors = new int[]{0xFF3A3F47, 0xFF1D2229, 0xFF101318};
                break;
            case RazGramPrefs.GRAM_THEME_RED:
                colors = new int[]{0xFFE53935, 0xFFB01C22, 0xFF7A1118};
                break;
            case RazGramPrefs.GRAM_THEME_GREEN:
                colors = new int[]{0xFF1EA97C, 0xFF127555, 0xFF0A4A36};
                break;
            case RazGramPrefs.GRAM_THEME_GOLD:
                colors = new int[]{0xFFD8A234, 0xFFA27219, 0xFF6C4709};
                break;
            case RazGramPrefs.GRAM_THEME_PURPLE:
                colors = new int[]{0xFF8B4AE2, 0xFF5D2DA3, 0xFF37156E};
                break;
            case RazGramPrefs.GRAM_THEME_BLUE:
            default:
                colors = new int[]{0xFF1F7AE0, 0xFF1554B0, 0xFF0E397A};
                break;
        }
        GradientDrawable cardBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        cardBg.setCornerRadius(AndroidUtilities.dp(20));
        cardBg.setStroke(AndroidUtilities.dp(1), 0x33FFFFFF);

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(AndroidUtilities.dp(18), AndroidUtilities.dp(16), AndroidUtilities.dp(18), AndroidUtilities.dp(16));
        card.setBackground(cardBg);

        LinearLayout topRow = new LinearLayout(context);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(context);
        title.setText("◆  " + LocaleController.getString(R.string.RazGramLocalGramCardTitle));
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        title.setTypeface(AndroidUtilities.bold());
        title.setTextColor(0xDDFFFFFF);
        topRow.addView(title, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        TextView styleBtn = new TextView(context);
        styleBtn.setText(LocaleController.getString(R.string.RazGramCardChangeStyle));
        styleBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        styleBtn.setTypeface(AndroidUtilities.bold());
        styleBtn.setTextColor(Color.WHITE);
        styleBtn.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(5), AndroidUtilities.dp(10), AndroidUtilities.dp(5));
        GradientDrawable styleBg = new GradientDrawable();
        styleBg.setColor(0x2BFFFFFF);
        styleBg.setCornerRadius(AndroidUtilities.dp(10));
        styleBtn.setBackground(styleBg);
        styleBtn.setOnClickListener(v -> {
            RazGramPrefs.setGramCardTheme((RazGramPrefs.getGramCardTheme() + 1) % RazGramPrefs.GRAM_THEME_COUNT);
            refreshList();
        });
        topRow.addView(styleBtn, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 6, 0));

        TextView editBtn = new TextView(context);
        editBtn.setText(LocaleController.getString(R.string.RazGramLocalGramEdit));
        editBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        editBtn.setTypeface(AndroidUtilities.bold());
        editBtn.setTextColor(Color.WHITE);
        editBtn.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(5), AndroidUtilities.dp(10), AndroidUtilities.dp(5));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(0x33FFFFFF);
        btnBg.setCornerRadius(AndroidUtilities.dp(10));
        editBtn.setBackground(btnBg);
        editBtn.setOnClickListener(v -> showLocalGramCountDialog());
        topRow.addView(editBtn, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        card.addView(topRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        TextView balanceView = new TextView(context);
        balanceView.setText(RazGramPrefs.formatGramAmount(RazGramPrefs.getLocalGramCount()) + " GRAM");
        balanceView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 28);
        balanceView.setTypeface(AndroidUtilities.bold());
        balanceView.setTextColor(Color.WHITE);
        card.addView(balanceView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 4));

        TextView sub = new TextView(context);
        sub.setText(RazGramPrefs.getGramCardThemeLabel(themeIdx) + " · " + LocaleController.getString(R.string.RazGramLocalGramCardSub));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        sub.setTextColor(0xB3FFFFFF);
        card.addView(sub, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        card.setOnClickListener(v -> showLocalGramCountDialog());
        wrapper.addView(card, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return wrapper;
    }

    private void showLocalGramCountDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        org.telegram.ui.ActionBar.BottomSheet sheet = new org.telegram.ui.ActionBar.BottomSheet(context, true, getResourceProvider());
        sheet.fixNavigationBarKey(Theme.key_dialogBackground);
        sheet.setBackgroundColor(0xFF0E141B);

        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(16), AndroidUtilities.dp(20), AndroidUtilities.dp(18));

        TextView title = new TextView(context);
        title.setText(LocaleController.getString(R.string.RazGramLocalGramDialogTitle));
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19);
        title.setTypeface(AndroidUtilities.bold());
        title.setTextColor(Color.WHITE);
        box.addView(title, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        EditText edit = makeDarkInput(context, "0.1", String.valueOf(RazGramPrefs.getLocalGramCount()),
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        box.addView(edit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        LinearLayout quickRow = new LinearLayout(context);
        quickRow.setOrientation(LinearLayout.HORIZONTAL);
        double[] deltas = new double[]{0.1, 1.0, 10.0, 100.0};
        String[] labels = new String[]{"+0.1", "+1", "+10", "+100"};
        for (int i = 0; i < deltas.length; i++) {
            final double delta = deltas[i];
            TextView chip = new TextView(context);
            chip.setText(labels[i]);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            chip.setTypeface(AndroidUtilities.bold());
            chip.setTextColor(0xFF5AC8FA);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8));
            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setColor(0xFF1A2A3A);
            chipBg.setCornerRadius(AndroidUtilities.dp(14));
            chipBg.setStroke(AndroidUtilities.dp(1), 0x3329A9EB);
            chip.setBackground(chipBg);
            chip.setOnClickListener(v -> {
                double cur = RazGramPrefs.getLocalGramCount();
                try {
                    String raw = edit.getText().toString().trim().replace(',', '.');
                    if (!raw.isEmpty()) cur = Math.max(0.0, Double.parseDouble(raw));
                } catch (NumberFormatException ignored) {
                }
                double next = Math.round((cur + delta) * 1000.0) / 1000.0;
                edit.setText(String.valueOf(next));
                edit.setSelection(edit.getText().length());
            });
            quickRow.addView(chip, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, i == 0 ? 0 : 6, 0, 0, 0));
        }
        box.addView(quickRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

        TextView save = makeAccentPillButton(context, LocaleController.getString(R.string.OK));
        save.setOnClickListener(v -> {
            try {
                String raw = edit.getText().toString().trim().replace(',', '.');
                double val = Double.parseDouble(raw);
                RazGramPrefs.setLocalGramCount(val);
                RazGramPrefs.setLocalGramEnabled(true);
                RazGramPrefs.setGramCardActivated(true);
                refreshList();
            } catch (NumberFormatException ignored) {
            }
            sheet.dismiss();
        });
        box.addView(save, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        sheet.setCustomView(box);
        showDialog(sheet);
    }

    private void showCustomAccentDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        EditText edit = new EditText(context);
        edit.setHint(LocaleController.getString(R.string.RazGramAccentCustomHint));
        edit.setText(String.format("#%06X", (0xFFFFFF & RazGramPrefs.getCustomAccentColor())));
        edit.setSelection(edit.getText().length());
        FrameLayout wrap = new FrameLayout(context);
        wrap.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(8), AndroidUtilities.dp(24), 0);
        wrap.addView(edit, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        showDialog(new AlertDialog.Builder(context)
                .setTitle(LocaleController.getString(R.string.RazGramAccentCustomTitle))
                .setView(wrap)
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .setPositiveButton(LocaleController.getString(R.string.OK), (d, w) -> {
                    try {
                        String raw = edit.getText().toString().trim();
                        if (!raw.startsWith("#")) raw = "#" + raw;
                        int parsed = Color.parseColor(raw);
                        RazGramPrefs.setCustomAccentColor(parsed);
                        refreshList();
                    } catch (Exception e) {
                        Toast.makeText(context, LocaleController.getString(R.string.RazGramAccentCustomInvalid), Toast.LENGTH_SHORT).show();
                    }
                })
                .create());
    }

    private void showAccentPresetDialog() {
        Context context = getParentActivity();
        if (context == null) return;
        int current = RazGramPrefs.getAccentPreset();
        int[] presets = new int[]{
                RazGramPrefs.PRESET_ORANGE,
                RazGramPrefs.PRESET_YELLOW,
                RazGramPrefs.PRESET_SAND,
                RazGramPrefs.PRESET_BLUE,
                RazGramPrefs.PRESET_CUSTOM
        };
        int[] colors = new int[]{
                RazGramPrefs.COLOR_CHEEK_ORANGE,
                RazGramPrefs.COLOR_SUNNY_GOLD,
                0xFFB98B56,
                RazGramPrefs.COLOR_CLASSIC_BLUE,
                RazGramPrefs.getCustomAccentColor()
        };
        AtomicReference<Dialog> dialogRef = new AtomicReference<>();
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < presets.length; i++) {
            final int p = presets[i];
            RadioColorCell cell = new RadioColorCell(context);
            cell.setPadding(AndroidUtilities.dp(4), 0, AndroidUtilities.dp(4), 0);
            cell.setCheckColor(colors[i], colors[i]);
            cell.setTextAndValue(RazGramPrefs.getAccentPresetLabel(p), p == current);
            cell.setBackground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_listSelector), Theme.RIPPLE_MASK_ALL));
            layout.addView(cell);
            cell.setOnClickListener(v -> {
                Dialog d = dialogRef.get();
                if (d != null) d.dismiss();
                if (p == RazGramPrefs.PRESET_CUSTOM) {
                    showCustomAccentDialog();
                    return;
                }
                RazGramPrefs.setAccentEnabled(true);
                RazGramPrefs.setAccentPreset(p);
                refreshList();
            });
        }
        Dialog dialog = new AlertDialog.Builder(context)
                .setTitle(LocaleController.getString(R.string.RazGramAccentPreset))
                .setView(layout)
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .create();
        dialogRef.set(dialog);
        showDialog(dialog);
    }

    private static String emojiPackShortLabel() {
        if (SharedConfig.mg_useSystemEmoji) {
            return LocaleController.getString(R.string.MercurygramEmojiRowSystem);
        }
        if (!SharedConfig.mg_useCustomEmojiPack) {
            return LocaleController.getString(R.string.MercurygramEmojiRowDisabled);
        }
        int installed = it.belloworld.mercurygram.emoji.MgEmojiPack.installedCount();
        return installed > 0
                ? LocaleController.formatString("MercurygramEmojiInstalled",
                        R.string.MercurygramEmojiInstalled, installed)
                : LocaleController.getString(R.string.MercurygramEmojiNotInstalled);
    }

    private static String transcriptionShortLabel() {
        if (!SharedConfig.mg_transcribeOffline) {
            return LocaleController.getString(R.string.MercurygramTranscriptionRowDisabled);
        }
        switch (MgWhisperModel.selected()) {
            case BASE:
                return LocaleController.getString(R.string.MercurygramTranscriptionModelBase);
            case SMALL:
                return LocaleController.getString(R.string.MercurygramTranscriptionModelSmall);
            case TINY:
            default:
                return LocaleController.getString(R.string.MercurygramTranscriptionModelTiny);
        }
    }

    private static String translationModeShortLabel() {
        String mode = SharedConfig.mg_translateMode;
        if (mode == null) mode = SharedConfig.MG_TRANSLATE_MODE_DEFAULT;
        switch (mode) {
            case SharedConfig.MG_TRANSLATE_MODE_CLOUD:
                return LocaleController.getString(R.string.MercurygramTranslationModeCloud);
            case SharedConfig.MG_TRANSLATE_MODE_ALTERNATIVE:
                return LocaleController.getString(R.string.MercurygramTranslationModeAlternative);
            case SharedConfig.MG_TRANSLATE_MODE_OFFLINE:
                return LocaleController.getString(R.string.MercurygramTranslationModeOffline);
            default:
                return LocaleController.getString(R.string.MercurygramTranslationModeDefault);
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
    }

    private void showCheckingForUpdatesToast(Context context) {
        Toast.makeText(context,
                LocaleController.getString(R.string.MercurygramCheckForUpdatesToast),
                Toast.LENGTH_SHORT).show();
    }

    private void handleAcceptPreReleasesClick() {
        if (SharedConfig.acceptPreReleaseUpdates) {
            MgUpdateChecker.setPreReleaseOptIn(false);
            if (MgUpdateChecker.checkForDowngradeToStable()) {
                showCheckingForUpdatesToast(getParentActivity());
            }
            refreshList();
            return;
        }
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(LocaleController.getString(R.string.MercurygramAcceptPreReleaseUpdatesWarningTitle))
                .setMessage(LocaleController.getString(R.string.MercurygramAcceptPreReleaseUpdatesWarningMessage))
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .setPositiveButton(LocaleController.getString(R.string.MercurygramAcceptPreReleaseUpdatesEnable),
                        (d, which) -> {
                            MgUpdateChecker.setPreReleaseOptIn(true);
                            MgUpdateChecker.checkForUpdates(true);
                            showCheckingForUpdatesToast(context);
                            refreshList();
                        })
                .create();
        showDialog(dialog);
        TextView positive = (TextView) dialog.getButton(DialogInterface.BUTTON_POSITIVE);
        if (positive != null) {
            positive.setTextColor(getThemedColor(Theme.key_text_RedBold));
        }
    }

    private String defaultFolderLabel() {
        final int defaultFolderId = getUserConfig().mg.defaultFolderId;
        if (defaultFolderId != 0) {
            final ArrayList<MessagesController.DialogFilter> filters = getMessagesController().getDialogFilters();
            for (int a = 0; a < filters.size(); a++) {
                final MessagesController.DialogFilter filter = filters.get(a);
                if (!filter.isDefault() && filter.id == defaultFolderId && !filter.locked) {
                    return filter.name;
                }
            }
        }
        return LocaleController.getString(R.string.FilterAllChats);
    }

    private void handleDefaultFolderClick() {
        Context context = getParentActivity();
        if (context == null) return;
        final ArrayList<MessagesController.DialogFilter> filters = getMessagesController().getDialogFilters();
        final int current = getUserConfig().mg.defaultFolderId;
        AtomicReference<Dialog> dialogRef = new AtomicReference<>();
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < filters.size(); i++) {
            final MessagesController.DialogFilter filter = filters.get(i);
            if (filter.locked) {
                continue;
            }
            final int chosenId = filter.id;
            String label = filter.isDefault()
                    ? LocaleController.getString(R.string.FilterAllChats)
                    : filter.name;
            RadioColorCell cell = new RadioColorCell(context);
            cell.setPadding(AndroidUtilities.dp(4), 0, AndroidUtilities.dp(4), 0);
            cell.setCheckColor(Theme.getColor(Theme.key_radioBackground),
                    Theme.getColor(Theme.key_dialogRadioBackgroundChecked));
            cell.setTextAndValue(label, chosenId == current);
            cell.setBackground(Theme.createSelectorDrawable(Theme.getColor(Theme.key_listSelector), Theme.RIPPLE_MASK_ALL));
            linearLayout.addView(cell);
            cell.setOnClickListener(v -> {
                getUserConfig().mg.defaultFolderId = chosenId;
                getUserConfig().saveConfig(false);
                refreshList();
                Dialog d = dialogRef.get();
                if (d != null) d.dismiss();
            });
        }
        Dialog dialog = new AlertDialog.Builder(context)
                .setTitle(LocaleController.getString(R.string.MercurygramDefaultFolder))
                .setView(linearLayout)
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .create();
        dialogRef.set(dialog);
        showDialog(dialog);
    }

    private void handleReduceTrackingFingerprintClick() {
        if (SharedConfig.reduceTrackingFingerprint) {
            SharedConfig.toggleReduceTrackingFingerprint();
            refreshList();
            return;
        }
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(LocaleController.getString(R.string.MercurygramReduceTrackingFingerprintWarningTitle))
                .setMessage(LocaleController.getString(R.string.MercurygramReduceTrackingFingerprintWarningMessage))
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .setPositiveButton(LocaleController.getString(R.string.MercurygramReduceTrackingFingerprintEnable),
                        (d, which) -> {
                            clearReducedTrackingExhaustedFlags();
                            SharedConfig.toggleReduceTrackingFingerprint();
                            refreshList();
                        })
                .create();
        showDialog(dialog);
    }

    private static String collectExhaustedAccountNames() {
        StringBuilder sb = null;
        for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
            UserConfig uc = UserConfig.getInstance(a);
            if (!uc.isClientActivated() || !uc.mg.mgReducedTrackingExhausted) continue;
            String name = uc.getCurrentUser() != null
                    ? org.telegram.messenger.UserObject.getFirstName(uc.getCurrentUser())
                    : "#" + (a + 1);
            if (sb == null) sb = new StringBuilder(name);
            else sb.append(", ").append(name);
        }
        return sb == null ? null : sb.toString();
    }

    private static void clearReducedTrackingExhaustedFlags() {
        for (int a = 0; a < UserConfig.MAX_ACCOUNT_COUNT; a++) {
            UserConfig uc = UserConfig.getInstance(a);
            if (!uc.mg.mgReducedTrackingExhausted) continue;
            uc.mg.mgReducedTrackingExhausted = false;
            uc.saveConfig(false);
        }
    }

    private void confirmClearSavedHistory() {
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        new AlertDialog.Builder(context)
                .setTitle(LocaleController.getString(R.string.MercurygramClearSavedHistory))
                .setMessage(LocaleController.getString(R.string.MercurygramClearSavedHistoryConfirm))
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .setPositiveButton(LocaleController.getString(R.string.Delete), (dialog, which) -> {
                    MgMessageHistory.getInstance().clearAll();
                    refreshList();
                })
                .show();
    }
}
