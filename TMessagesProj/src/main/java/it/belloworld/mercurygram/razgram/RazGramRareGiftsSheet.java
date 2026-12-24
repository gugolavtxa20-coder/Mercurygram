package it.belloworld.mercurygram.razgram;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BottomSheet;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Gifts.GiftSheet;
import org.telegram.ui.Stars.StarsController;

import java.util.ArrayList;

/**
 * Modern Fragment.com + Telegram dark BottomSheet for adding rare/Fragment NFT gifts
 * and managing already-saved local RazGram gifts (no plain AlertDialogs).
 */
public final class RazGramRareGiftsSheet {

    private static final int BG_DARK = 0xFF0E141B;
    private static final int CARD_BG = 0xFF16202B;
    private static final int CARD_STROKE = 0x1AFFFFFF;
    private static final int ACCENT = 0xFF29A9EB;
    private static final int ACCENT_LIGHT = 0xFF5AC8FA;
    private static final int TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int TEXT_SECONDARY = 0x99FFFFFF;

    private static final class RarePreset {
        final String name;
        final String slug;
        final int num;
        final String emoji;
        final String category;
        final int glowColor;
        final int rarityRes;
        final double gramCost;

        RarePreset(String name, String slug, int num, String emoji, String category, int glowColor, int rarityRes, double gramCost) {
            this.name = name;
            this.slug = slug;
            this.num = num;
            this.emoji = emoji;
            this.category = category;
            this.glowColor = glowColor;
            this.rarityRes = rarityRes;
            this.gramCost = gramCost;
        }
    }

    private static final RarePreset[] PRESETS = new RarePreset[]{
            new RarePreset("Plush Pepe", "PlushPepe-1", 1, "🐸", "Plush Pepe", 0xFF39C96E, R.string.RazGramRareRarityMythic, 1200.0),
            new RarePreset("Durov's Cap", "DurovsCap-1", 1, "🧢", "Durov's Cap", 0xFF29A9EB, R.string.RazGramRareRarityMythic, 850.0),
            new RarePreset("Heart Locket", "HeartLocket-1", 1, "💖", "Heart Locket", 0xFFFF5C8A, R.string.RazGramRareRarityMythic, 640.0),
            new RarePreset("Precious Peach", "PreciousPeach-1", 1, "🍑", "Rare", 0xFFFF8F4C, R.string.RazGramRareRarityLegendary, 320.0),
            new RarePreset("Signet Ring", "SignetRing-1", 1, "💍", "Rare", 0xFFF2C94C, R.string.RazGramRareRarityLegendary, 290.0),
            new RarePreset("Vintage Cigar", "VintageCigar-1", 1, "🍂", "Rare", 0xFFB87948, R.string.RazGramRareRarityLegendary, 180.0),
            new RarePreset("Scared Cat", "ScaredCat-1", 1, "🐱", "Rare", 0xFFA276FF, R.string.RazGramRareRarityEpic, 120.0),
            new RarePreset("Kissed Frog", "KissedFrog-1", 1, "💚", "Plush Pepe", 0xFF34D399, R.string.RazGramRareRarityEpic, 95.0),
            new RarePreset("Astral Shard", "AstralShard-1", 1, "💎", "Rare", 0xFF5AC8FA, R.string.RazGramRareRarityLegendary, 210.0),
            new RarePreset("Sharp Tongue", "SharpTongue-1", 1, "🔥", "Rare", 0xFFEF4444, R.string.RazGramRareRarityEpic, 80.0),
            new RarePreset("Mini Oscar", "MiniOscar-1", 1, "🏆", "Durov's Cap", 0xFFFBBF24, R.string.RazGramRareRarityLegendary, 240.0),
            new RarePreset("Swiss Watch", "SwissWatch-1", 1, "⌚", "Heart Locket", 0xFF60A5FA, R.string.RazGramRareRarityEpic, 150.0)
    };

    private RazGramRareGiftsSheet() {
    }

    public static void show(Context context, int currentAccount, Theme.ResourcesProvider resourcesProvider, boolean openMineTab, Runnable onChanged) {
        if (context == null) return;
        try {
            final BottomSheet sheet = new BottomSheet(context, true, resourcesProvider);
            sheet.fixNavigationBarKey(Theme.key_dialogBackground);
            sheet.setBackgroundColor(BG_DARK);

            final LinearLayout root = new LinearLayout(context);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackground(roundRect(BG_DARK, 22, 0, 0));
            root.setPadding(dp(16), dp(12), dp(16), dp(16));

            // Drag handle
            View handle = new View(context);
            handle.setBackground(roundRect(0x33FFFFFF, 3, 0, 0));
            root.addView(handle, LayoutHelper.createLinear(36, 4, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 12));

            // Header
            LinearLayout headerRow = new LinearLayout(context);
            headerRow.setOrientation(LinearLayout.HORIZONTAL);
            headerRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView titleView = new TextView(context);
            titleView.setText(LocaleController.getString(R.string.RazGramRareGiftsTitle));
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19);
            titleView.setTypeface(AndroidUtilities.bold());
            titleView.setTextColor(TEXT_PRIMARY);
            headerRow.addView(titleView, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

            TextView balanceChip = new TextView(context);
            balanceChip.setText("◆ " + RazGramPrefs.formatGramAmount(RazGramPrefs.getLocalGramCount()));
            balanceChip.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
            balanceChip.setTypeface(AndroidUtilities.bold());
            balanceChip.setTextColor(ACCENT_LIGHT);
            balanceChip.setPadding(dp(10), dp(5), dp(10), dp(5));
            balanceChip.setBackground(roundRect(0x2229A9EB, 12, 0x4429A9EB, 1));
            headerRow.addView(balanceChip, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));
            root.addView(headerRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

            // Capsule input row
            LinearLayout inputBar = new LinearLayout(context);
            inputBar.setOrientation(LinearLayout.HORIZONTAL);
            inputBar.setGravity(Gravity.CENTER_VERTICAL);
            inputBar.setPadding(dp(14), dp(4), dp(6), dp(4));
            inputBar.setBackground(roundRect(CARD_BG, 22, CARD_STROKE, 1));

            TextView linkIcon = new TextView(context);
            linkIcon.setText("🔗");
            linkIcon.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            inputBar.addView(linkIcon, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 0, 0, 8, 0));

            final EditText slugEdit = new EditText(context);
            slugEdit.setHint(LocaleController.getString(R.string.RazGramRareGiftsByLinkHint));
            slugEdit.setHintTextColor(0x66FFFFFF);
            slugEdit.setTextColor(TEXT_PRIMARY);
            slugEdit.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            slugEdit.setSingleLine(true);
            slugEdit.setBackground(null);
            inputBar.addView(slugEdit, LayoutHelper.createLinear(0, 40, 1f));

            TextView addPill = new TextView(context);
            addPill.setText(LocaleController.getString(R.string.RazGramRareAddBtn));
            addPill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            addPill.setTypeface(AndroidUtilities.bold());
            addPill.setTextColor(Color.WHITE);
            addPill.setGravity(Gravity.CENTER);
            addPill.setPadding(dp(14), dp(8), dp(14), dp(8));
            addPill.setBackground(rippleRoundRect(ACCENT, 18, 0x44FFFFFF));
            inputBar.addView(addPill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 6, 0, 0, 0));
            root.addView(inputBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

            // Segmented tabs: Catalog | My Gifts
            final LinearLayout tabBar = new LinearLayout(context);
            tabBar.setOrientation(LinearLayout.HORIZONTAL);
            tabBar.setPadding(dp(3), dp(3), dp(3), dp(3));
            tabBar.setBackground(roundRect(CARD_BG, 16, CARD_STROKE, 1));

            final TextView tabCatalog = createSegmentTab(context, LocaleController.getString(R.string.RazGramRareTabCatalog));
            final TextView tabMine = createSegmentTab(context, LocaleController.getString(R.string.RazGramRareTabMine) + " (" + RazGramPrefs.getLocalSavedGiftsCount() + ")");
            tabBar.addView(tabCatalog, LayoutHelper.createLinear(0, 34, 1f));
            tabBar.addView(tabMine, LayoutHelper.createLinear(0, 34, 1f));
            root.addView(tabBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

            // Filter chips
            final HorizontalScrollView chipsScroll = new HorizontalScrollView(context);
            chipsScroll.setHorizontalScrollBarEnabled(false);
            final LinearLayout chipsRow = new LinearLayout(context);
            chipsRow.setOrientation(LinearLayout.HORIZONTAL);
            chipsScroll.addView(chipsRow);
            root.addView(chipsScroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

            // Scrollable content area
            final ScrollView contentScroll = new ScrollView(context);
            contentScroll.setVerticalScrollBarEnabled(false);
            final FrameLayout contentContainer = new FrameLayout(context);
            contentScroll.addView(contentContainer, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            int maxHeight = Math.max(dp(340), (int) (AndroidUtilities.displaySize.y * 0.56f));
            root.addView(contentScroll, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, maxHeight));

            final String[] selectedCategory = new String[]{"ALL"};
            final boolean[] showingMine = new boolean[]{openMineTab};
            final String[] filterLabels = new String[]{
                    LocaleController.getString(R.string.RazGramRareFilterAll),
                    "Plush Pepe",
                    "Durov's Cap",
                    "Heart Locket",
                    LocaleController.getString(R.string.RazGramRareFilterRare)
            };
            final String[] filterKeys = new String[]{"ALL", "Plush Pepe", "Durov's Cap", "Heart Locket", "Rare"};
            final TextView[] chipViews = new TextView[filterKeys.length];

            final Runnable[] renderRef = new Runnable[1];

            final Runnable updateTabsUi = () -> {
                boolean mine = showingMine[0];
                tabCatalog.setBackground(mine ? null : roundRect(ACCENT, 13, 0, 0));
                tabCatalog.setTextColor(mine ? TEXT_SECONDARY : Color.WHITE);
                tabMine.setBackground(mine ? roundRect(ACCENT, 13, 0, 0) : null);
                tabMine.setTextColor(mine ? Color.WHITE : TEXT_SECONDARY);
                tabMine.setText(LocaleController.getString(R.string.RazGramRareTabMine) + " (" + RazGramPrefs.getLocalSavedGiftsCount() + ")");
                chipsScroll.setVisibility(mine ? View.GONE : View.VISIBLE);
                balanceChip.setText("◆ " + RazGramPrefs.formatGramAmount(RazGramPrefs.getLocalGramCount()));
            };

            final Runnable updateChipsUi = () -> {
                for (int i = 0; i < chipViews.length; i++) {
                    if (chipViews[i] == null) continue;
                    boolean active = filterKeys[i].equals(selectedCategory[0]);
                    chipViews[i].setBackground(roundRect(active ? ACCENT : CARD_BG, 16, active ? 0 : CARD_STROKE, active ? 0 : 1));
                    chipViews[i].setTextColor(active ? Color.WHITE : TEXT_SECONDARY);
                }
            };

            for (int i = 0; i < filterKeys.length; i++) {
                final String key = filterKeys[i];
                TextView chip = new TextView(context);
                chip.setText(filterLabels[i]);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
                chip.setTypeface(AndroidUtilities.bold());
                chip.setPadding(dp(14), dp(7), dp(14), dp(7));
                chip.setOnClickListener(v -> {
                    selectedCategory[0] = key;
                    updateChipsUi.run();
                    if (renderRef[0] != null) renderRef[0].run();
                });
                chipViews[i] = chip;
                chipsRow.addView(chip, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, i == 0 ? 0 : 6, 0, 0, 0));
            }

            renderRef[0] = () -> {
                contentContainer.removeAllViews();
                updateTabsUi.run();
                updateChipsUi.run();

                if (!showingMine[0]) {
                    GridLayout grid = new GridLayout(context);
                    grid.setColumnCount(2);
                    int screenW = Math.min(AndroidUtilities.displaySize.x, dp(520));
                    int cardWidth = Math.max(dp(120), (screenW - dp(32) - dp(10)) / 2);
                    int added = 0;
                    for (RarePreset preset : PRESETS) {
                        if (!"ALL".equals(selectedCategory[0]) && !selectedCategory[0].equals(preset.category)) {
                            continue;
                        }
                        View card = buildCatalogCard(context, currentAccount, resourcesProvider, preset, () -> {
                            fetchAndOpenConfirm(context, currentAccount, resourcesProvider, preset.slug, preset.name, preset.gramCost, () -> {
                                if (renderRef[0] != null) renderRef[0].run();
                                if (onChanged != null) onChanged.run();
                            });
                        });
                        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                        lp.width = cardWidth;
                        lp.setMargins(added % 2 == 0 ? 0 : dp(5), 0, added % 2 == 0 ? dp(5) : 0, dp(10));
                        grid.addView(card, lp);
                        added++;
                    }
                    contentContainer.addView(grid, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
                } else {
                    LinearLayout mineWrap = new LinearLayout(context);
                    mineWrap.setOrientation(LinearLayout.VERTICAL);

                    ArrayList<TL_stars.SavedStarGift> savedList = RazGramPrefs.getLocalSavedGifts();
                    if (savedList.isEmpty()) {
                        TextView empty = new TextView(context);
                        empty.setText(LocaleController.getString(R.string.RazGramRareEmptyMine));
                        empty.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                        empty.setTextColor(TEXT_SECONDARY);
                        empty.setGravity(Gravity.CENTER);
                        empty.setPadding(dp(16), dp(36), dp(16), dp(28));
                        mineWrap.addView(empty, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
                    } else {
                        GridLayout grid = new GridLayout(context);
                        grid.setColumnCount(2);
                        int screenW = Math.min(AndroidUtilities.displaySize.x, dp(520));
                        int cardWidth = Math.max(dp(120), (screenW - dp(32) - dp(10)) / 2);
                        for (int i = 0; i < savedList.size(); i++) {
                            final TL_stars.SavedStarGift sg = savedList.get(i);
                            if (sg == null || sg.gift == null) continue;
                            View card = buildOwnedCard(context, currentAccount, sg, () -> {
                                RazGramPrefs.removeLocalSavedGift(sg.saved_id);
                                StarsController.getInstance(currentAccount).invalidateProfileGifts(UserConfig.getInstance(currentAccount).getClientUserId());
                                if (renderRef[0] != null) renderRef[0].run();
                                if (onChanged != null) onChanged.run();
                            });
                            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
                            lp.width = cardWidth;
                            lp.setMargins(i % 2 == 0 ? 0 : dp(5), 0, i % 2 == 0 ? dp(5) : 0, dp(10));
                            grid.addView(card, lp);
                        }
                        mineWrap.addView(grid, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
                    }

                    // Action pills
                    TextView nativeBtn = new TextView(context);
                    nativeBtn.setText(LocaleController.getString(R.string.RazGramRareOpenNative));
                    nativeBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                    nativeBtn.setTypeface(AndroidUtilities.bold());
                    nativeBtn.setTextColor(Color.WHITE);
                    nativeBtn.setGravity(Gravity.CENTER);
                    nativeBtn.setPadding(dp(16), dp(12), dp(16), dp(12));
                    nativeBtn.setBackground(rippleRoundRect(ACCENT, 18, 0x44FFFFFF));
                    nativeBtn.setOnClickListener(v -> {
                        sheet.dismiss();
                        new GiftSheet(context, currentAccount, UserConfig.getInstance(currentAccount).getClientUserId(), null, null).show();
                    });
                    mineWrap.addView(nativeBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 10, 0, 8));

                    if (!savedList.isEmpty()) {
                        TextView clearBtn = new TextView(context);
                        clearBtn.setText(LocaleController.getString(R.string.RazGramRareClearAll));
                        clearBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
                        clearBtn.setTypeface(AndroidUtilities.bold());
                        clearBtn.setTextColor(0xFFFF6B6B);
                        clearBtn.setGravity(Gravity.CENTER);
                        clearBtn.setPadding(dp(16), dp(11), dp(16), dp(11));
                        clearBtn.setBackground(rippleRoundRect(0x22FF4D4D, 18, 0x44FF4D4D));
                        clearBtn.setOnClickListener(v -> {
                            RazGramPrefs.clearLocalGifts();
                            RazGramPrefs.clearLocalTransactions();
                            long selfId = UserConfig.getInstance(currentAccount).getClientUserId();
                            StarsController.getInstance(currentAccount).invalidateProfileGifts(selfId);
                            StarsController.getInstance(currentAccount).invalidateTransactions(true);
                            NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.starBalanceUpdated);
                            if (renderRef[0] != null) renderRef[0].run();
                            if (onChanged != null) onChanged.run();
                        });
                        mineWrap.addView(clearBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 4));
                    }

                    contentContainer.addView(mineWrap, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
                }
            };

            tabCatalog.setOnClickListener(v -> {
                showingMine[0] = false;
                if (renderRef[0] != null) renderRef[0].run();
            });
            tabMine.setOnClickListener(v -> {
                showingMine[0] = true;
                if (renderRef[0] != null) renderRef[0].run();
            });

            addPill.setOnClickListener(v -> {
                String slug = RazGramPrefs.extractNftSlug(slugEdit.getText().toString());
                if (slug.isEmpty()) {
                    Toast.makeText(context, LocaleController.getString(R.string.RazGramRareGiftsByLinkHint), Toast.LENGTH_SHORT).show();
                    return;
                }
                fetchAndOpenConfirm(context, currentAccount, resourcesProvider, slug, slug, 0.0, () -> {
                    slugEdit.setText("");
                    if (renderRef[0] != null) renderRef[0].run();
                    if (onChanged != null) onChanged.run();
                });
            });

            renderRef[0].run();
            sheet.setCustomView(root);
            sheet.show();
        } catch (Throwable ignored) {
        }
    }

    private static View buildCatalogCard(Context context, int currentAccount, Theme.ResourcesProvider resourcesProvider, RarePreset preset, Runnable onAdd) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(12), dp(14), dp(12), dp(12));
        card.setBackground(roundRect(CARD_BG, 20, CARD_STROKE, 1));

        // Top row: rarity badge + #num badge
        LinearLayout badges = new LinearLayout(context);
        badges.setOrientation(LinearLayout.HORIZONTAL);
        badges.setGravity(Gravity.CENTER_VERTICAL);

        TextView rarity = new TextView(context);
        rarity.setText(LocaleController.getString(preset.rarityRes));
        rarity.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        rarity.setTypeface(AndroidUtilities.bold());
        rarity.setTextColor(preset.glowColor);
        rarity.setPadding(dp(6), dp(2), dp(6), dp(2));
        rarity.setBackground(roundRect((preset.glowColor & 0x00FFFFFF) | 0x26000000, 8, 0, 0));
        badges.addView(rarity, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        View spacer = new View(context);
        badges.addView(spacer, LayoutHelper.createLinear(0, 1, 1f));

        TextView numBadge = new TextView(context);
        numBadge.setText("#" + preset.num);
        numBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        numBadge.setTypeface(AndroidUtilities.bold());
        numBadge.setTextColor(TEXT_SECONDARY);
        numBadge.setPadding(dp(6), dp(2), dp(6), dp(2));
        numBadge.setBackground(roundRect(0x18FFFFFF, 8, 0, 0));
        badges.addView(numBadge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        card.addView(badges, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        // Soft radial glow preview circle
        FrameLayout preview = new FrameLayout(context);
        GradientDrawable glow = new GradientDrawable();
        glow.setShape(GradientDrawable.OVAL);
        glow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glow.setColors(new int[]{(preset.glowColor & 0x00FFFFFF) | 0x66000000, (preset.glowColor & 0x00FFFFFF) | 0x11000000, 0x00000000});
        glow.setGradientRadius(dp(42));
        preview.setBackground(glow);

        TextView icon = new TextView(context);
        icon.setText(preset.emoji);
        icon.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 34);
        icon.setGravity(Gravity.CENTER);
        preview.addView(icon, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.CENTER));
        card.addView(preview, LayoutHelper.createLinear(76, 76, Gravity.CENTER_HORIZONTAL, 0, 2, 0, 6));

        TextView name = new TextView(context);
        name.setText(preset.name);
        name.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        name.setTypeface(AndroidUtilities.bold());
        name.setTextColor(TEXT_PRIMARY);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setGravity(Gravity.CENTER);
        card.addView(name, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 2));

        TextView slugLabel = new TextView(context);
        slugLabel.setText("t.me/nft/" + preset.slug);
        slugLabel.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        slugLabel.setTextColor(0x66FFFFFF);
        slugLabel.setSingleLine(true);
        slugLabel.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        slugLabel.setGravity(Gravity.CENTER);
        card.addView(slugLabel, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 10));

        TextView btn = new TextView(context);
        btn.setText(LocaleController.getString(R.string.RazGramRareToProfile));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        btn.setTypeface(AndroidUtilities.bold());
        btn.setTextColor(Color.WHITE);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(10), dp(9), dp(10), dp(9));
        btn.setBackground(rippleRoundRect(ACCENT, 14, 0x44FFFFFF));
        btn.setOnClickListener(v -> onAdd.run());
        card.addView(btn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        card.setOnClickListener(v -> onAdd.run());
        return card;
    }

    private static View buildOwnedCard(Context context, int currentAccount, TL_stars.SavedStarGift sg, Runnable onRemove) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.setBackground(roundRect(CARD_BG, 20, CARD_STROKE, 1));

        int num = sg.gift != null && sg.gift.num > 0 ? sg.gift.num : sg.gift_num;
        String title = sg.gift != null && !TextUtils.isEmpty(sg.gift.title) ? sg.gift.title : "NFT Gift";

        TextView numBadge = new TextView(context);
        numBadge.setText(num > 0 ? "#" + num : "NFT");
        numBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
        numBadge.setTypeface(AndroidUtilities.bold());
        numBadge.setTextColor(ACCENT_LIGHT);
        numBadge.setPadding(dp(7), dp(2), dp(7), dp(2));
        numBadge.setBackground(roundRect(0x2629A9EB, 8, 0, 0));
        card.addView(numBadge, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.END, 0, 0, 0, 4));

        FrameLayout preview = new FrameLayout(context);
        GradientDrawable glow = new GradientDrawable();
        glow.setShape(GradientDrawable.OVAL);
        glow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glow.setColors(new int[]{0x5529A9EB, 0x1129A9EB, 0x00000000});
        glow.setGradientRadius(dp(36));
        preview.setBackground(glow);
        TextView icon = new TextView(context);
        icon.setText("🎁");
        icon.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 30);
        icon.setGravity(Gravity.CENTER);
        preview.addView(icon, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT, Gravity.CENTER));
        card.addView(preview, LayoutHelper.createLinear(64, 64, Gravity.CENTER_HORIZONTAL, 0, 0, 0, 6));

        TextView name = new TextView(context);
        name.setText(title);
        name.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        name.setTypeface(AndroidUtilities.bold());
        name.setTextColor(TEXT_PRIMARY);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setGravity(Gravity.CENTER);
        card.addView(name, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        TextView removeBtn = new TextView(context);
        removeBtn.setText(LocaleController.getString(R.string.RazGramRareRemove));
        removeBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        removeBtn.setTypeface(AndroidUtilities.bold());
        removeBtn.setTextColor(0xFFFF6B6B);
        removeBtn.setGravity(Gravity.CENTER);
        removeBtn.setPadding(dp(8), dp(7), dp(8), dp(7));
        removeBtn.setBackground(rippleRoundRect(0x22FF4D4D, 12, 0x44FF4D4D));
        removeBtn.setOnClickListener(v -> onRemove.run());
        card.addView(removeBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return card;
    }

    private static void fetchAndOpenConfirm(Context context, int currentAccount, Theme.ResourcesProvider resourcesProvider,
                                            String rawSlug, String fallbackTitle, double fallbackGramCost, Runnable onAdded) {
        final String slug = RazGramPrefs.extractNftSlug(rawSlug);
        if (context == null || slug.isEmpty()) return;
        final AlertDialog progress = new AlertDialog(context, AlertDialog.ALERT_TYPE_SPINNER);
        progress.setMessage(LocaleController.getString(R.string.RazGramRareGiftsLoading));
        progress.setCancelable(true);
        try {
            progress.show();
        } catch (Throwable ignored) {
        }
        TL_stars.getUniqueStarGift req = new TL_stars.getUniqueStarGift();
        req.slug = slug;
        ConnectionsManager.getInstance(currentAccount).sendRequest(req, (res, err) -> AndroidUtilities.runOnUIThread(() -> {
            try {
                progress.dismiss();
            } catch (Throwable ignored) {
            }
            if (res instanceof TL_stars.TL_payments_uniqueStarGift) {
                TL_stars.TL_payments_uniqueStarGift resp = (TL_stars.TL_payments_uniqueStarGift) res;
                if (resp.gift != null) {
                    showConfirmSheet(context, currentAccount, resourcesProvider, resp.gift, fallbackGramCost, onAdded);
                    return;
                }
            }
            Toast.makeText(context, LocaleController.getString(R.string.RazGramRareGiftsNotFound), Toast.LENGTH_SHORT).show();
        }));
    }

    private static void showConfirmSheet(Context context, int currentAccount, Theme.ResourcesProvider resourcesProvider,
                                         TL_stars.StarGift gift, double fallbackGramCost, Runnable onAdded) {
        if (context == null || gift == null) return;
        try {
            final BottomSheet sheet = new BottomSheet(context, true, resourcesProvider);
            sheet.fixNavigationBarKey(Theme.key_dialogBackground);
            sheet.setBackgroundColor(BG_DARK);

            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(20), dp(16), dp(20), dp(18));
            box.setBackground(roundRect(BG_DARK, 22, 0, 0));

            final String title = (!TextUtils.isEmpty(gift.title) ? gift.title : "NFT Gift") + (gift.num > 0 ? " #" + gift.num : "");
            final long selfId = UserConfig.getInstance(currentAccount).getClientUserId();
            final long starCost = Math.max(0L, gift.getResellStars() > 0 ? gift.getResellStars() : gift.stars);
            final double gramCost = fallbackGramCost > 0 ? fallbackGramCost : (starCost > 0 ? Math.max(0.1, Math.round(starCost / 10.0) / 10.0) : 0.0);

            TextView titleView = new TextView(context);
            titleView.setText(title);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 19);
            titleView.setTypeface(AndroidUtilities.bold());
            titleView.setTextColor(TEXT_PRIMARY);
            titleView.setGravity(Gravity.CENTER);
            box.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 4));

            TextView sub = new TextView(context);
            sub.setText(LocaleController.getString(R.string.RazGramGiftEditNumTitle));
            sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            sub.setTextColor(TEXT_SECONDARY);
            sub.setGravity(Gravity.CENTER);
            box.addView(sub, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

            final EditText numEdit = new EditText(context);
            numEdit.setInputType(InputType.TYPE_CLASS_NUMBER);
            numEdit.setText(String.valueOf(gift.num > 0 ? gift.num : 1));
            numEdit.setSelection(numEdit.getText().length());
            numEdit.setTextColor(TEXT_PRIMARY);
            numEdit.setHintTextColor(0x66FFFFFF);
            numEdit.setGravity(Gravity.CENTER);
            numEdit.setPadding(dp(16), dp(12), dp(16), dp(12));
            numEdit.setBackground(roundRect(CARD_BG, 16, CARD_STROKE, 1));
            box.addView(numEdit, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));

            TextView primaryBtn = new TextView(context);
            primaryBtn.setText(starCost > 0
                    ? LocaleController.getString(R.string.RazGramRareGiftsPayStars) + " (★ " + starCost + ")"
                    : LocaleController.getString(R.string.RazGramRareToProfile));
            primaryBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
            primaryBtn.setTypeface(AndroidUtilities.bold());
            primaryBtn.setTextColor(Color.WHITE);
            primaryBtn.setGravity(Gravity.CENTER);
            primaryBtn.setPadding(dp(16), dp(13), dp(16), dp(13));
            primaryBtn.setBackground(rippleRoundRect(ACCENT, 18, 0x44FFFFFF));
            primaryBtn.setOnClickListener(v -> {
                int customNum = gift.num > 0 ? gift.num : 1;
                try {
                    int parsed = Integer.parseInt(numEdit.getText().toString().trim());
                    if (parsed > 0) customNum = parsed;
                } catch (NumberFormatException ignored) {
                }
                if (starCost > 0 && RazGramPrefs.getLocalStarsCount() >= starCost) {
                    RazGramPrefs.setLocalStarsCount(RazGramPrefs.getLocalStarsCount() - starCost);
                }
                if (RazGramPrefs.addLocalRareGift(gift, selfId, customNum) != null) {
                    StarsController.getInstance(currentAccount).invalidateProfileGifts(selfId);
                    NotificationCenter.getInstance(currentAccount).postNotificationName(NotificationCenter.starBalanceUpdated);
                    Toast.makeText(context, LocaleController.formatString(R.string.RazGramRareGiftsAdded, title), Toast.LENGTH_SHORT).show();
                    if (onAdded != null) onAdded.run();
                }
                sheet.dismiss();
            });
            box.addView(primaryBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

            if (gramCost > 0) {
                TextView gramBtn = new TextView(context);
                gramBtn.setText(LocaleController.getString(R.string.RazGramRareGiftsPayGram) + " (◆ " + RazGramPrefs.formatGramAmount(gramCost) + ")");
                gramBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
                gramBtn.setTypeface(AndroidUtilities.bold());
                gramBtn.setTextColor(ACCENT_LIGHT);
                gramBtn.setGravity(Gravity.CENTER);
                gramBtn.setPadding(dp(16), dp(12), dp(16), dp(12));
                gramBtn.setBackground(rippleRoundRect(0x2229A9EB, 18, 0x4429A9EB));
                gramBtn.setOnClickListener(v -> {
                    int customNum = gift.num > 0 ? gift.num : 1;
                    try {
                        int parsed = Integer.parseInt(numEdit.getText().toString().trim());
                        if (parsed > 0) customNum = parsed;
                    } catch (NumberFormatException ignored) {
                    }
                    RazGramPrefs.spendLocalGram(gramCost);
                    if (RazGramPrefs.addLocalRareGift(gift, selfId, customNum) != null) {
                        StarsController.getInstance(currentAccount).invalidateProfileGifts(selfId);
                        Toast.makeText(context, LocaleController.formatString(R.string.RazGramRareGiftsAdded, title), Toast.LENGTH_SHORT).show();
                        if (onAdded != null) onAdded.run();
                    }
                    sheet.dismiss();
                });
                box.addView(gramBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
            }

            sheet.setCustomView(box);
            sheet.show();
        } catch (Throwable ignored) {
        }
    }

    private static TextView createSegmentTab(Context context, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        tv.setTypeface(AndroidUtilities.bold());
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        return tv;
    }

    private static GradientDrawable roundRect(int fill, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fill);
        gd.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0 && strokeColor != 0) {
            gd.setStroke(dp(strokeDp), strokeColor);
        }
        return gd;
    }

    private static Drawable rippleRoundRect(int fill, int radiusDp, int rippleColor) {
        GradientDrawable bg = roundRect(fill, radiusDp, 0, 0);
        GradientDrawable mask = roundRect(Color.WHITE, radiusDp, 0, 0);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), bg, mask);
    }
}
