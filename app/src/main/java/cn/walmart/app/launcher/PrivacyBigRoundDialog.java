package cn.walmart.app.launcher;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.databinding.FragmentDialogPrivacyPolicyBinding;
import cn.walmart.app.launcher.bean.EntryTerm;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.ToastUtil;

/**
 * 用户隐私协议
 *
 * @author j0d0pdy
 */
public class PrivacyBigRoundDialog extends DialogFragment {
    public static final String KEY_PRIVACY_POLICY = "privatePolicy";
    public static final String KEY_PRIVACY_POLICY_BIG_ROUND = "privatePolicyBigRound";

    private static final String KEY_TITLE = "title";
    private static final String KEY_CONTENT = "privacy_content";
    private FragmentDialogPrivacyPolicyBinding mBinding;

    private OnConfirmListener mOnConfirmListener;

    private String mTitle;
    private Map<Integer, EntryTerm> mContent;

    private long mLastBackTime = 0;

    private boolean agreePolicyBtn = false;
    private boolean agreeSdkBtn = false;

    public static PrivacyBigRoundDialog instance(String title, List<EntryTerm> content) {
        if (null == content) {
            content = new ArrayList<>();
        }
        Bundle arguments = new Bundle();
        arguments.putString(KEY_TITLE, title);
        arguments.putParcelableArrayList(KEY_CONTENT, new ArrayList<>(content));

        final PrivacyBigRoundDialog dialog = new PrivacyBigRoundDialog();
        dialog.setArguments(arguments);
        return dialog;
    }

    public void setOnConfirmListener(OnConfirmListener listener) {
        mOnConfirmListener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mTitle = Objects.requireNonNull(getArguments()).getString(KEY_TITLE);
        mContent = convert();
    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = Objects.requireNonNull(getDialog()).getWindow();
        assert window != null;
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        Objects.requireNonNull(dialog.getWindow())
                .setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setOnKeyListener((dialog1, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                final long current = System.currentTimeMillis();
                if (current - mLastBackTime > 2000) {
                    mLastBackTime = current;
                    ToastUtil.alertCenter(getContext(), getString(R.string.back_again_to_exit));

                } else {
                    Objects.requireNonNull(getActivity()).finish();
                }
                return true;
            }

            return false;
        });
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragmentDialogPrivacyPolicyBinding.inflate(inflater);

        mBinding.titleTv.setText(mTitle);


//        WebSettings webSettings = mBinding.content.getSettings();
//        webSettings.setJavaScriptEnabled(true);
//
//        webSettings.setUseWideViewPort(true);
//        webSettings.setLoadWithOverviewMode(true);
//
//        webSettings.setSupportZoom(false);
//        webSettings.setBuiltInZoomControls(false);
//        String script = getScript();
        mBinding.content.setVisibility(View.GONE);
        mBinding.tvContent.setVisibility(View.VISIBLE);
        String content = getFullContent();
        int count = 0;
        while (content.indexOf("<li>") != -1) {
            count++;
            content = content.replaceFirst("<li>", "    " + count + ".    ");
        }
        String noHtmlTags = content.replace("&nbsp;", " ")
                .replace("&middot;", "·")
                .replace("&ldquo;", "“")
                .replace("&rdquo;", "”")
                .replaceAll("<[^>]*>", "");
        mBinding.tvContent.setText(noHtmlTags);
//        mBinding.tvContent.setText(Html.fromHtml(content));
        mBinding.content.setVisibility(View.GONE);
//        mBinding.content.loadData(mContent.get(1001).getContent(), "text/html; charset=utf-8", "UTF-8");

        bindDesc(mBinding.policyTv,
                mContent.get(1008), getString(R.string.protocol_privacy_policy_big_round1),
                mContent.get(1009), getString(R.string.protocol_privacy_policy_big_round2));


        bindDesc1(mBinding.sdkTv,
                mContent.get(1010), getString(R.string.protocol_privacy_policy_big_round3));


        mBinding.agreePolicyBtn.setOnClickListener(v -> {
            if (agreePolicyBtn) {
                mBinding.agreePolicyBtn.setImageResource(R.mipmap.bg_check_square_normal);
            } else {
                mBinding.agreePolicyBtn.setImageResource(R.mipmap.bg_check_square_blue);
            }
            agreePolicyBtn = !agreePolicyBtn;

        });
        mBinding.agreeSdkBtn.setOnClickListener(v -> {
            if (agreeSdkBtn) {
                mBinding.agreeSdkBtn.setImageResource(R.mipmap.bg_check_square_normal);
            } else {
                mBinding.agreeSdkBtn.setImageResource(R.mipmap.bg_check_square_blue);
            }
            agreeSdkBtn = !agreeSdkBtn;

        });

        mBinding.refuse.setOnClickListener(v -> {
            mOnConfirmListener.onConfirm(false);
        });
        mBinding.agree.setOnClickListener(v -> {
            if (!agreePolicyBtn || !agreeSdkBtn) {
                ToastUtil.alertCenter(getContext(), getString(R.string.pls_read_and_agree_customer_policy));
                return;
            }
           // CacheUtil.savePrefs(App.getInstance(), KEY_PRIVACY_POLICY_BIG_ROUND, new Gson().toJson(mContent));
//            dismiss();
            mOnConfirmListener.onConfirm(true);
        });

        return mBinding.getRoot();
    }


    private String getScript() {
        return "<script>\n" +
                " \n" +
                "    var docEl = document.documentElement,\n" +
                " \n" +
                "        resizeEvt = 'orientationchange' in window ? 'orientationchange' : 'resize',\n" +
                " \n" +
                "        recalc = function () {\n" +
                " \n" +
                "            var limitWidth = 375;\n" +
                " \n" +
                "            var clientWidth = docEl.clientWidth || limitWidth;\n" +
                " \n" +
                "            clientWidth > limitWidth ? clientWidth = limitWidth : clientWidth = clientWidth;\n" +
                " \n" +
                "            if (clientWidth) {\n" +
                " \n" +
                "                const fz = docEl.style.fontSize = 20 * (clientWidth / limitWidth);\n" +
                " \n" +
                "                docEl.style.fontSize = 20 * (clientWidth / limitWidth) + 'px';\n" +
                " \n" +
                "                window.remscale = clientWidth / limitWidth;\n" +
                " \n" +
                "                var realfz = ~~(+window.getComputedStyle(document.getElementsByTagName(\"html\")[0]).fontSize.replace('px', '') * 10000) / 10000\n" +
                " \n" +
                "                if (fz !== realfz) {\n" +
                " \n" +
                "                    document.getElementsByTagName(\"html\")[0].style.cssText = 'font-size: ' + fz * (fz / realfz) + \"px\";\n" +
                " \n" +
                "                }\n" +
                " \n" +
                "            }\n" +
                " \n" +
                "        };\n" +
                " \n" +
                "    if (document.addEventListener) {\n" +
                " \n" +
                "        window.addEventListener(resizeEvt, recalc, false);\n" +
                " \n" +
                "        document.addEventListener('DOMContentLoaded', recalc, false);\n" +
                " \n" +
                "    }\n" +
                " \n" +
                "</script>";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding = null;
    }

    private Map<Integer, EntryTerm> convert() {
        List<EntryTerm> list = Objects.requireNonNull(getArguments()).getParcelableArrayList(KEY_CONTENT);
        if (null == list || list.size() == 0) {
            ToastUtil.alertCenter(getContext(), "获取用户协议失败");
        }
        Map<Integer, EntryTerm> result = new LinkedHashMap<>();

        for (EntryTerm term : list) {
            result.put(term.getEntryType(), term);
        }
        return result;
    }

    private String getFullContent() {
        final StringBuilder content = new StringBuilder();

        for (Map.Entry<Integer, EntryTerm> set : mContent.entrySet()) {
            EntryTerm entryTerm = set.getValue();
            if (entryTerm == null) {
                continue;
            }
            String subContent = entryTerm.getContent();
            if (!TextUtils.isEmpty(set.getValue().getContent())) {
                content.append(subContent + "\n\r");
            }
        }

        return content.toString();
    }

    private void bindDesc(TextView textView, EntryTerm o1, String defaultTitle1, EntryTerm o2, String defaultTitle2) {
        if (o1 != null) {
            setDesc(textView,
                    TextUtils.isEmpty(o1.getTitle())
                            ? defaultTitle1
                            : getString(R.string.protocol_of, o1.getTitle()),
                    () -> viewDetail(o1),

                    TextUtils.isEmpty(o2.getTitle())
                            ? defaultTitle2
                            : getString(R.string.protocol_of, o2.getTitle()),
                    () -> viewDetail(o2));
        }
    }

    private void bindDesc1(TextView textView, EntryTerm o1, String defaultTitle1) {
        if (o1 != null) {
            setDesc1(textView, TextUtils.isEmpty(o1.getTitle()) ? defaultTitle1 : getString(R.string.protocol_of, o1.getTitle()), () -> viewDetail(o1));
        }
    }

    private void setDesc(TextView textView, String linkText1, Runnable action1, String linkText2, Runnable action2) {
        String content = getString(R.string.read_and_agree_format, linkText1, linkText2);
        SpannableString spannableString = new SpannableString(content);

        int start1 = content.indexOf(linkText1);
        int end1 = start1 + linkText1.length();
        spannableString.setSpan(new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                action1.run();
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(Color.parseColor("#0787F3")); // 设置文本颜色
                ds.setUnderlineText(false); // 去掉下划线
            }
        }, start1, end1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        int start2 = content.indexOf(linkText2);
        int end2 = start2 + linkText2.length();
        spannableString.setSpan(new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                action2.run();
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(Color.parseColor("#0787F3")); // 设置文本颜色
                ds.setUnderlineText(false); // 去掉下划线
            }
        }, start2, end2, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        // 设置TextView的文本
        textView.setText(spannableString);
        // 使TextView可点击
        textView.setMovementMethod(LinkMovementMethod.getInstance());
        // 防止点击时出现背景色
        textView.setHighlightColor(Color.TRANSPARENT);
    }

    private void setDesc1(TextView textView, String linkText1, Runnable action1) {
        String content = getString(R.string.read_and_agree_format2, linkText1);
        SpannableString spannableString = new SpannableString(content);

        int start1 = content.indexOf(linkText1);
        int end1 = start1 + linkText1.length();
        spannableString.setSpan(new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                action1.run();
            }

            @Override
            public void updateDrawState(@NonNull TextPaint ds) {
                super.updateDrawState(ds);
                ds.setColor(Color.parseColor("#0787F3")); // 设置文本颜色
                ds.setUnderlineText(false); // 去掉下划线
            }
        }, start1, end1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);


        // 设置TextView的文本
        textView.setText(spannableString);
        // 使TextView可点击
        textView.setMovementMethod(LinkMovementMethod.getInstance());
        // 防止点击时出现背景色
        textView.setHighlightColor(Color.TRANSPARENT);
    }

    private void viewDetail(EntryTerm term) {
        Intent viewIntent = new Intent(getActivity(), ProtocolDetailActivity.class);
        viewIntent.putExtra("detail", term);
        startActivity(viewIntent);
    }

    public interface OnConfirmListener {
        void onConfirm(boolean agree);
    }
}
