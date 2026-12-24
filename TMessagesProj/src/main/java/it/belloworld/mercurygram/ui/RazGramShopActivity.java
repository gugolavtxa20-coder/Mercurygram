package it.belloworld.mercurygram.ui;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.FireworksOverlay;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.RLottieImageView;

import java.util.ArrayList;

import it.belloworld.mercurygram.razgram.RazGramPrefs;

/**
 * Full Telegram-style local RazGram Shop (strictly client-side visual &
 * SharedPreferences inventory — never touches real Telegram payments or stars).
 */
public class RazGramShopActivity extends BaseFragment {

    private static final int TAB_ALL = 0;
    private static final int TAB_GIFTS = 1;
    private static final int TAB_PREMIUM = 2;

    private int activeTab = TAB_ALL;
    private FrameLayout rootContainer;
    private FireworksOverlay fireworksOverlay;
    private TextView balanceValueView;
    private LinearLayout tabsRow;
    private LinearLayout gridContainer;
    private ImageView flyingGiftView;
    private boolean destroyed = false;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle(LocaleController.getString(R.string.RazGramShopTitle));
        actionBar.setAllowOverlayTitle(true);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        final boolean dark = Theme.isCurrentThemeDark();
        rootContainer = new FrameLayout(context);
        rootContainer.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));

        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        rootContainer.addView(scrollView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(14), AndroidUtilities.dp(14), AndroidUtilities.dp(24));
        scrollView.addView(content, LayoutHelper.createScroll(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP));

        // 1) Local Balance Header Card
        content.addView(createBalanceCard(context, dark), LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));

        // 2) Filter Tabs (All / Gifts / Premium)
        tabsRow = new LinearLayout(context);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        content.addView(tabsRow, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 14));
        rebuildTabs(context, dark);

        // 3) 2-column Product Grid
        gridContainer = new LinearLayout(context);
        gridContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(gridContainer, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        rebuildGrid(context, dark, true);

        // 4) Flying gift animation view (reused for sender-only local gift stub)
        flyingGiftView = new ImageView(context);
        flyingGiftView.setVisibility(View.GONE);
        flyingGiftView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        rootContainer.addView(flyingGiftView, LayoutHelper.createFrame(64, 64, Gravity.CENTER));

        // 5) Native Telegram FireworksOverlay for purchase confetti & sparks
        fireworksOverlay = new FireworksOverlay(context);
        rootContainer.addView(fireworksOverlay, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        fragmentView = rootContainer;
        return fragmentView;
    }

    @Override
    public void onFragmentDestroy() {
        destroyed = true;
        if (fireworksOverlay != null) {
            fireworksOverlay.setVisibility(View.GONE);
        }
        super.onFragmentDestroy();
    }

    private View createBalanceCard(Context context, boolean dark) {
        int accent1 = RazGramPrefs.getAccentColor();
        int accent2 = RazGramPrefs.getAccentColorEnd();

        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                dark
                        ? new int[]{ColorUtils.blendARGB(0xFF2B251F, accent1, 0.30f), 0xFF1F1B17}
                        : new int[]{RazGramPrefs.COLOR_CREAM_BG, ColorUtils.blendARGB(RazGramPrefs.COLOR_SAND_LIGHT, accent2, 0.24f)}
        );
        bg.setCornerRadius(AndroidUtilities.dp(20));
        bg.setStroke(AndroidUtilities.dp(1), ColorUtils.setAlphaComponent(accent1, dark ? 115 : 90));

        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16), AndroidUtilities.dp(16));
        card.setBackground(bg);

        ImageView starIcon = new ImageView(context);
        starIcon.setImageResource(R.drawable.settings_stars);
        starIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        card.addView(starIcon, LayoutHelper.createLinear(42, 42, 0, 0, 12, 0));

        LinearLayout col = new LinearLayout(context);
        col.setOrientation(LinearLayout.VERTICAL);

        balanceValueView = new TextView(context);
        balanceValueView.setText("★ " + RazGramPrefs.getLocalStarsCount());
        balanceValueView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22);
        balanceValueView.setTypeface(AndroidUtilities.bold());
        balanceValueView.setTextColor(dark ? Color.WHITE : RazGramPrefs.COLOR_CHARCOAL_OUTLINE);
        col.addView(balanceValueView, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        TextView sub = new TextView(context);
        sub.setText(LocaleController.getString(R.string.RazGramShopSub));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        sub.setTextColor(dark ? 0xFFD9CFC0 : RazGramPrefs.COLOR_TAUPE_GREY);
        col.addView(sub, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        card.addView(col, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f));

        TextView topUpBtn = new TextView(context);
        topUpBtn.setText(LocaleController.getString(R.string.RazGramShopTopUp));
        topUpBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        topUpBtn.setTypeface(AndroidUtilities.bold());
        topUpBtn.setTextColor(Color.WHITE);
        topUpBtn.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(9), AndroidUtilities.dp(14), AndroidUtilities.dp(9));
        GradientDrawable btnBg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{accent1, accent2});
        btnBg.setCornerRadius(AndroidUtilities.dp(14));
        topUpBtn.setBackground(btnBg);
        topUpBtn.setOnClickListener(v -> showTopUpDialog());
        card.addView(topUpBtn, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, 8, 0, 0, 0));

        return card;
    }

    private void rebuildTabs(Context context, boolean dark) {
        tabsRow.removeAllViews();
        int[] ids = new int[]{TAB_ALL, TAB_GIFTS, TAB_PREMIUM};
        String[] labels = new String[]{
                LocaleController.getString(R.string.RazGramShopTabAll),
                LocaleController.getString(R.string.RazGramShopTabGifts),
                LocaleController.getString(R.string.RazGramShopTabPremium)
        };
        int accent1 = RazGramPrefs.getAccentColor();
        int accent2 = RazGramPrefs.getAccentColorEnd();

        for (int i = 0; i < ids.length; i++) {
            final int tabId = ids[i];
            boolean selected = activeTab == tabId;
            TextView pill = new TextView(context);
            pill.setText(labels[i]);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
            pill.setTypeface(AndroidUtilities.bold());
            pill.setGravity(Gravity.CENTER);
            pill.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(8), AndroidUtilities.dp(14), AndroidUtilities.dp(8));
            pill.setTextColor(selected ? Color.WHITE : (dark ? 0xFFE5DAC8 : RazGramPrefs.COLOR_CHARCOAL_OUTLINE));

            GradientDrawable bg;
            if (selected) {
                bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{accent1, accent2});
            } else {
                bg = new GradientDrawable();
                bg.setColor(dark ? 0xFF2B251F : Color.WHITE);
                bg.setStroke(AndroidUtilities.dp(1), ColorUtils.setAlphaComponent(accent1, dark ? 70 : 50));
            }
            bg.setCornerRadius(AndroidUtilities.dp(12));
            pill.setBackground(bg);

            pill.setOnClickListener(v -> {
                if (activeTab == tabId) return;
                activeTab = tabId;
                rebuildTabs(context, dark);
                rebuildGrid(context, dark, true);
            });

            LinearLayout.LayoutParams lp = LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f);
            if (i < ids.length - 1) lp.rightMargin = AndroidUtilities.dp(8);
            tabsRow.addView(pill, lp);
        }
    }

    private void rebuildGrid(Context context, boolean dark, boolean animate) {
        gridContainer.removeAllViews();
        ArrayList<RazGramPrefs.ShopItem> all = RazGramPrefs.getShopCatalog();
        ArrayList<RazGramPrefs.ShopItem> filtered = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            RazGramPrefs.ShopItem it = all.get(i);
            if (activeTab == TAB_ALL
                    || (activeTab == TAB_GIFTS && "gift".equals(it.category))
                    || (activeTab == TAB_PREMIUM && "premium".equals(it.category))) {
                filtered.add(it);
            }
        }

        int accent1 = RazGramPrefs.getAccentColor();
        int accent2 = RazGramPrefs.getAccentColorEnd();
        int index = 0;

        for (int i = 0; i < filtered.size(); i += 2) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setWeightSum(2f);

            for (int col = 0; col < 2; col++) {
                if (i + col < filtered.size()) {
                    RazGramPrefs.ShopItem item = filtered.get(i + col);
                    View card = createItemCard(context, item, dark, accent1, accent2);
                    if (animate) {
                        card.setAlpha(0f);
                        card.setTranslationY(AndroidUtilities.dp(18));
                        card.setScaleX(0.94f);
                        card.setScaleY(0.94f);
                        card.animate()
                                .alpha(1f)
                                .translationY(0f)
                                .scaleX(1f)
                                .scaleY(1f)
                                .setStartDelay(index * 45L)
                                .setDuration(260)
                                .setInterpolator(new DecelerateInterpolator(2.0f))
                                .start();
                    }
                    LinearLayout.LayoutParams lp = LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f);
                    if (col == 0) lp.rightMargin = AndroidUtilities.dp(6);
                    else lp.leftMargin = AndroidUtilities.dp(6);
                    row.addView(card, lp);
                    index++;
                } else {
                    View spacer = new View(context);
                    LinearLayout.LayoutParams lp = LayoutHelper.createLinear(0, 0, 1f);
                    lp.leftMargin = AndroidUtilities.dp(6);
                    row.addView(spacer, lp);
                }
            }
            gridContainer.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 12));
        }
    }

    private View createItemCard(Context context, RazGramPrefs.ShopItem item, boolean dark, int accent1, int accent2) {
        boolean owned = RazGramPrefs.isShopItemOwned(item.id);
        String title = LocaleController.getString(item.titleRes);

        GradientDrawable cardBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                dark ? new int[]{0xFF2B251F, 0xFF221D18} : new int[]{Color.WHITE, RazGramPrefs.COLOR_CREAM_BG}
        );
        cardBg.setCornerRadius(AndroidUtilities.dp(18));
        cardBg.setStroke(AndroidUtilities.dp(owned ? 1.5f : 1f),
                ColorUtils.setAlphaComponent(owned ? 0xFF2ECC71 : accent1, owned ? 180 : (dark ? 70 : 55)));

        FrameLayout frame = new FrameLayout(context);
        frame.setBackground(cardBg);
        frame.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(14), AndroidUtilities.dp(12), AndroidUtilities.dp(12));

        if (owned) {
            TextView ownedBadge = new TextView(context);
            ownedBadge.setText(LocaleController.getString(R.string.RazGramShopOwned));
            ownedBadge.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10);
            ownedBadge.setTypeface(Typeface.DEFAULT_BOLD);
            ownedBadge.setTextColor(Color.WHITE);
            ownedBadge.setPadding(AndroidUtilities.dp(7), AndroidUtilities.dp(2), AndroidUtilities.dp(7), AndroidUtilities.dp(2));
            GradientDrawable obBg = new GradientDrawable();
            obBg.setColor(0xFF27AE60);
            obBg.setCornerRadius(AndroidUtilities.dp(8));
            ownedBadge.setBackground(obBg);
            frame.addView(ownedBadge, LayoutHelper.createFrame(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.RIGHT));
        }

        LinearLayout col = new LinearLayout(context);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);

        // Native gift preview: pixel plane uses crisp ImageView, others use RLottieImageView!
        if ("plane".equals(item.id) || "corella".equals(item.id)) {
            ImageView iv = new ImageView(context);
            iv.setImageResource(item.iconRes);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            col.addView(iv, LayoutHelper.createLinear(62, 62, 0, 10, 0, 8));
        } else {
            RLottieImageView lottie = new RLottieImageView(context);
            lottie.setAutoRepeat(true);
            lottie.setAnimation(item.lottieRes, 62, 62);
            lottie.playAnimation();
            col.addView(lottie, LayoutHelper.createLinear(62, 62, 0, 10, 0, 8));
        }

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        titleView.setTypeface(AndroidUtilities.bold());
        titleView.setGravity(Gravity.CENTER);
        titleView.setMaxLines(2);
        titleView.setTextColor(dark ? Color.WHITE : RazGramPrefs.COLOR_CHARCOAL_OUTLINE);
        col.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 8));

        // Buy button
        TextView buyBtn = new TextView(context);
        buyBtn.setText(LocaleController.formatString(R.string.RazGramShopBuyFor, item.price));
        buyBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        buyBtn.setTypeface(AndroidUtilities.bold());
        buyBtn.setGravity(Gravity.CENTER);
        buyBtn.setTextColor(Color.WHITE);
        buyBtn.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(8), AndroidUtilities.dp(10), AndroidUtilities.dp(8));
        GradientDrawable buyBg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{accent1, accent2});
        buyBg.setCornerRadius(AndroidUtilities.dp(12));
        buyBtn.setBackground(buyBg);
        buyBtn.setOnClickListener(v -> onBuyClicked(v, item, title, dark));
        col.addView(buyBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 6));

        // Send as local gift button (sender-only stub, never hits server)
        TextView giftBtn = new TextView(context);
        giftBtn.setText(LocaleController.getString(R.string.RazGramShopGiftBtn));
        giftBtn.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
        giftBtn.setTypeface(AndroidUtilities.bold());
        giftBtn.setGravity(Gravity.CENTER);
        giftBtn.setTextColor(RazGramPrefs.getAccentTextColor());
        giftBtn.setPadding(AndroidUtilities.dp(8), AndroidUtilities.dp(6), AndroidUtilities.dp(8), AndroidUtilities.dp(6));
        GradientDrawable giftBg = new GradientDrawable();
        giftBg.setColor(ColorUtils.setAlphaComponent(accent1, dark ? 40 : 24));
        giftBg.setCornerRadius(AndroidUtilities.dp(10));
        giftBtn.setBackground(giftBg);
        giftBtn.setOnClickListener(v -> onSendLocalGiftStub(item, title));
        col.addView(giftBtn, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        frame.addView(col, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return frame;
    }

    private void onBuyClicked(View button, RazGramPrefs.ShopItem item, String title, boolean dark) {
        if (destroyed) return;
        // Tactile bounce animation
        button.animate().scaleX(0.92f).scaleY(0.92f).setDuration(80).withEndAction(() ->
                button.animate().scaleX(1f).scaleY(1f).setDuration(140).setInterpolator(new OvershootInterpolator(2.0f)).start()
        ).start();

        if (!RazGramPrefs.buyShopItem(item, title)) {
            Toast.makeText(getParentActivity(), LocaleController.getString(R.string.RazGramShopNotEnough), Toast.LENGTH_SHORT).show();
            return;
        }
        updateBalanceLabel();
        getNotificationCenter().postNotificationName(NotificationCenter.starBalanceUpdated);
        getNotificationCenter().postNotificationName(NotificationCenter.updateInterfaces, 0);

        if (fireworksOverlay != null) {
            fireworksOverlay.start(true);
        }
        Toast.makeText(getParentActivity(), LocaleController.formatString(R.string.RazGramShopBoughtToast, title), Toast.LENGTH_SHORT).show();
        showUnboxDialog(item, title);
        rebuildGrid(getParentActivity(), dark, false);
    }

    private void onSendLocalGiftStub(RazGramPrefs.ShopItem item, String title) {
        if (destroyed || getParentActivity() == null) return;
        if (flyingGiftView != null) {
            flyingGiftView.setImageResource(item.iconRes);
            flyingGiftView.setVisibility(View.VISIBLE);
            flyingGiftView.setAlpha(1f);
            flyingGiftView.setTranslationY(AndroidUtilities.dp(80));
            flyingGiftView.setScaleX(0.6f);
            flyingGiftView.setScaleY(0.6f);

            AnimatorSet set = new AnimatorSet();
            set.playTogether(
                    ObjectAnimator.ofFloat(flyingGiftView, View.TRANSLATION_Y, AndroidUtilities.dp(80), -AndroidUtilities.dp(220)),
                    ObjectAnimator.ofFloat(flyingGiftView, View.SCALE_X, 0.6f, 1.35f, 0.9f),
                    ObjectAnimator.ofFloat(flyingGiftView, View.SCALE_Y, 0.6f, 1.35f, 0.9f),
                    ObjectAnimator.ofFloat(flyingGiftView, View.ALPHA, 1f, 1f, 0f)
            );
            set.setDuration(680);
            set.setInterpolator(new DecelerateInterpolator(1.6f));
            set.start();
        }
        if (fireworksOverlay != null) {
            fireworksOverlay.start(false);
        }

        Context ctx = getParentActivity();
        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(12), AndroidUtilities.dp(24), AndroidUtilities.dp(8));

        ImageView iv = new ImageView(ctx);
        iv.setImageResource(item.iconRes);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        body.addView(iv, LayoutHelper.createLinear(76, 76, 0, 0, 0, 12));

        TextView msg = new TextView(ctx);
        msg.setText(LocaleController.formatString(R.string.RazGramShopGiftSentDesc, title));
        msg.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        msg.setGravity(Gravity.CENTER);
        msg.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        body.addView(msg, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        showDialog(new AlertDialog.Builder(ctx)
                .setTitle(LocaleController.getString(R.string.RazGramShopGiftSentTitle))
                .setView(body)
                .setPositiveButton(LocaleController.getString(R.string.OK), null)
                .create());
    }

    private void showUnboxDialog(RazGramPrefs.ShopItem item, String title) {
        Context ctx = getParentActivity();
        if (ctx == null || destroyed) return;
        LinearLayout body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(10), AndroidUtilities.dp(24), AndroidUtilities.dp(6));

        RLottieImageView lottie = new RLottieImageView(ctx);
        lottie.setAutoRepeat(true);
        lottie.setAnimation(item.lottieRes, 110, 110);
        lottie.playAnimation();
        body.addView(lottie, LayoutHelper.createLinear(110, 110, 0, 0, 0, 8));

        TextView tv = new TextView(ctx);
        tv.setText(title + "  •  ★ " + item.price);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        tv.setTypeface(AndroidUtilities.bold());
        tv.setTextColor(RazGramPrefs.getAccentTextColor());
        tv.setGravity(Gravity.CENTER);
        body.addView(tv, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        showDialog(new AlertDialog.Builder(ctx)
                .setTitle(LocaleController.getString(R.string.RazGramShopOwned))
                .setView(body)
                .setPositiveButton(LocaleController.getString(R.string.OK), null)
                .create());
    }

    private void showTopUpDialog() {
        Context ctx = getParentActivity();
        if (ctx == null) return;
        EditText edit = new EditText(ctx);
        edit.setInputType(InputType.TYPE_CLASS_NUMBER);
        edit.setText("5000");
        edit.setSelection(edit.getText().length());
        FrameLayout wrap = new FrameLayout(ctx);
        wrap.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(8), AndroidUtilities.dp(24), 0);
        wrap.addView(edit, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        showDialog(new AlertDialog.Builder(ctx)
                .setTitle(LocaleController.getString(R.string.RazGramShopTopUpTitle))
                .setView(wrap)
                .setNegativeButton(LocaleController.getString(R.string.Cancel), null)
                .setPositiveButton(LocaleController.getString(R.string.OK), (d, w) -> {
                    try {
                        long add = Long.parseLong(edit.getText().toString().trim());
                        if (add > 0) {
                            RazGramPrefs.setLocalStarsCount(RazGramPrefs.getLocalStarsCount() + add);
                            RazGramPrefs.setLocalStarsEnabled(true);
                            updateBalanceLabel();
                            getNotificationCenter().postNotificationName(NotificationCenter.starBalanceUpdated);
                            if (fireworksOverlay != null) fireworksOverlay.start(true);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                })
                .create());
    }

    private void updateBalanceLabel() {
        if (balanceValueView != null) {
            balanceValueView.setText("★ " + RazGramPrefs.getLocalStarsCount());
        }
    }
}
