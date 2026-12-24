package it.belloworld.mercurygram.razgram;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.LayoutHelper;

/**
 * Modern dark Ghost Mode settings screen (strictly separate from Fonts).
 * Reuses Mercurygram's existing MgMessageHistory for Anti-Delete / Anti-Edit.
 */
public class RazGramGhostSettingsActivity extends BaseFragment {

    private static final int BG_DARK = 0xFF0E141B;
    private static final int CARD_BG = 0xFF16202B;
    private static final int CARD_STROKE = 0x1AFFFFFF;
    private static final int ACCENT = 0xFF29A9EB;
    private static final int ACCENT_LIGHT = 0xFF5AC8FA;
    private static final int TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int TEXT_SECONDARY = 0x99FFFFFF;

    private Switch masterSwitch;
    private Switch noReadSwitch;
    private Switch hideOnlineSwitch;
    private Switch hideTypingSwitch;
    private Switch anonStoriesSwitch;
    private Switch readOnReplySwitch;
    private Switch antiDeleteSwitch;
    private Switch antiEditSwitch;

    @Override
    public View createView(Context context) {
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setTitle(LocaleController.getString(R.string.RazGramGhostTitle));
        actionBar.setBackgroundColor(BG_DARK);
        actionBar.setItemsColor(TEXT_PRIMARY, false);
        actionBar.setTitleColor(TEXT_PRIMARY);
        actionBar.setAllowOverlayTitle(true);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(BG_DARK);

        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(14), dp(16), dp(28));

        // Master hero card
        LinearLayout heroCard = makeCard(context);
        masterSwitch = addToggleRow(context, heroCard,
                LocaleController.getString(R.string.RazGramGhostMaster),
                LocaleController.getString(R.string.RazGramGhostMasterSub),
                RazGramPrefs.isGhostEnabled(),
                checked -> {
                    RazGramPrefs.setGhostEnabled(checked);
                    updateSubSwitchesAlpha(checked);
                },
                false);
        content.addView(heroCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));

        // Section: Stealth
        content.addView(makeSectionHeader(context, LocaleController.getString(R.string.RazGramGhostSectionNetwork)),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4, 0, 4, 8));

        LinearLayout stealthCard = makeCard(context);
        noReadSwitch = addToggleRow(context, stealthCard,
                LocaleController.getString(R.string.RazGramGhostNoRead),
                LocaleController.getString(R.string.RazGramGhostNoReadSub),
                RazGramPrefs.getGhostNoReadPref(),
                RazGramPrefs::setGhostNoRead,
                true);
        hideOnlineSwitch = addToggleRow(context, stealthCard,
                LocaleController.getString(R.string.RazGramGhostHideOnline),
                LocaleController.getString(R.string.RazGramGhostHideOnlineSub),
                RazGramPrefs.getGhostHideOnlinePref(),
                RazGramPrefs::setGhostHideOnline,
                true);
        hideTypingSwitch = addToggleRow(context, stealthCard,
                LocaleController.getString(R.string.RazGramGhostHideTyping),
                LocaleController.getString(R.string.RazGramGhostHideTypingSub),
                RazGramPrefs.getGhostHideTypingPref(),
                RazGramPrefs::setGhostHideTyping,
                true);
        anonStoriesSwitch = addToggleRow(context, stealthCard,
                LocaleController.getString(R.string.RazGramGhostAnonStories),
                LocaleController.getString(R.string.RazGramGhostAnonStoriesSub),
                RazGramPrefs.getGhostAnonStoriesPref(),
                RazGramPrefs::setGhostAnonStories,
                true);
        readOnReplySwitch = addToggleRow(context, stealthCard,
                LocaleController.getString(R.string.RazGramGhostReadOnReply),
                LocaleController.getString(R.string.RazGramGhostReadOnReplySub),
                RazGramPrefs.isGhostReadOnReply(),
                RazGramPrefs::setGhostReadOnReply,
                false);
        content.addView(stealthCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 16));

        // Section: Message Protection (reuses Mercurygram MgMessageHistory)
        content.addView(makeSectionHeader(context, LocaleController.getString(R.string.RazGramGhostSectionHistory)),
                LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 4, 0, 4, 8));

        LinearLayout historyCard = makeCard(context);
        boolean histEnabled = getUserConfig().mg.savedMessagesHistory;
        antiDeleteSwitch = addToggleRow(context, historyCard,
                LocaleController.getString(R.string.RazGramGhostAntiDelete),
                LocaleController.getString(R.string.RazGramGhostAntiDeleteSub),
                histEnabled,
                checked -> {
                    getUserConfig().mg.savedMessagesHistory = checked;
                    getUserConfig().saveConfig(false);
                    if (antiEditSwitch != null) antiEditSwitch.setChecked(checked);
                },
                true);
        antiEditSwitch = addToggleRow(context, historyCard,
                LocaleController.getString(R.string.RazGramGhostAntiEdit),
                LocaleController.getString(R.string.RazGramGhostAntiEditSub),
                histEnabled,
                checked -> {
                    getUserConfig().mg.savedMessagesHistory = checked;
                    getUserConfig().saveConfig(false);
                    if (antiDeleteSwitch != null) antiDeleteSwitch.setChecked(checked);
                },
                false);
        content.addView(historyCard, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        updateSubSwitchesAlpha(RazGramPrefs.isGhostEnabled());

        scroll.addView(content, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        root.addView(scroll, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        fragmentView = root;
        return fragmentView;
    }

    private void updateSubSwitchesAlpha(boolean enabled) {
        float alpha = enabled ? 1f : 0.45f;
        if (noReadSwitch != null && noReadSwitch.getParent() instanceof View) ((View) noReadSwitch.getParent()).setAlpha(alpha);
        if (hideOnlineSwitch != null && hideOnlineSwitch.getParent() instanceof View) ((View) hideOnlineSwitch.getParent()).setAlpha(alpha);
        if (hideTypingSwitch != null && hideTypingSwitch.getParent() instanceof View) ((View) hideTypingSwitch.getParent()).setAlpha(alpha);
        if (anonStoriesSwitch != null && anonStoriesSwitch.getParent() instanceof View) ((View) anonStoriesSwitch.getParent()).setAlpha(alpha);
    }

    private static TextView makeSectionHeader(Context context, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        tv.setTypeface(AndroidUtilities.bold());
        tv.setTextColor(ACCENT_LIGHT);
        return tv;
    }

    private static LinearLayout makeCard(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(CARD_BG);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), CARD_STROKE);
        card.setBackground(bg);
        return card;
    }

    private interface BoolCallback {
        void onChanged(boolean value);
    }

    private static Switch addToggleRow(Context context, LinearLayout parent, String title, String subtitle,
                                             boolean initial, BoolCallback callback, boolean showDivider) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(14), dp(14));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22FFFFFF), null, roundMask()));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(context);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        t.setTypeface(AndroidUtilities.bold());
        t.setTextColor(TEXT_PRIMARY);
        texts.addView(t, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 2));

        TextView s = new TextView(context);
        s.setText(subtitle);
        s.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        s.setTextColor(TEXT_SECONDARY);
        texts.addView(s, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        row.addView(texts, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, 0, 0, 12, 0));

        Switch sw = new Switch(context);
        sw.setChecked(initial);
        sw.setThumbTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{Color.WHITE, 0xFFCFD8E3}));
        sw.setTrackTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{ACCENT, 0x33FFFFFF}));
        sw.setOnCheckedChangeListener((btn, isChecked) -> {
            if (callback != null) callback.onChanged(isChecked);
        });
        row.addView(sw, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT));

        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        parent.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        if (showDivider) {
            View div = new View(context);
            div.setBackgroundColor(0x14FFFFFF);
            parent.addView(div, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 1, 16, 0, 16, 0));
        }
        return sw;
    }

    private static GradientDrawable roundMask() {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(18));
        return mask;
    }
}
