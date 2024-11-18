package com.yijiago.ecstore.login.fragment;


import android.content.Context;
import android.content.Intent;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.style.ClickableSpan;
import android.text.style.URLSpan;
import android.util.Log;
import android.view.View;

import com.sobot.chat.activity.WebViewActivity;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.launcher.LauncherFragment;
import com.yijiago.ecstore.order.o2ohome.fragment.UserAgreementInfoFragment;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class PrivacyAgreementText {

    /**
     * 格式化超链接文本内容并设置点击处理
     */
    public static CharSequence getClickableHtml(String html, Context context) {
        Spanned spannedHtml = Html.fromHtml(html);
        SpannableStringBuilder clickableHtmlBuilder = new SpannableStringBuilder(spannedHtml);
        URLSpan[] urls = clickableHtmlBuilder.getSpans(0, spannedHtml.length(), URLSpan.class);
        for (final URLSpan span : urls) {
            setLinkClickable(clickableHtmlBuilder, span, context, null, null);
        }
        return clickableHtmlBuilder;
    }

    public static CharSequence getClickableHtml(String html, Context context, BaseFragment baseFragment, LauncherFragment.LaunchOnClickListener launchOnClickListener) {
        Spanned spannedHtml = Html.fromHtml(html);
        SpannableStringBuilder clickableHtmlBuilder = new SpannableStringBuilder(spannedHtml);
        URLSpan[] urls = clickableHtmlBuilder.getSpans(0, spannedHtml.length(), URLSpan.class);
        for (final URLSpan span : urls) {
            setLinkClickable(clickableHtmlBuilder, span, context, baseFragment, launchOnClickListener);
        }
        return clickableHtmlBuilder;
    }

    /**
     * 设置点击超链接对应的处理内容
     */
    public static void setLinkClickable(final SpannableStringBuilder clickableHtmlBuilder, final URLSpan urlSpan, Context context, BaseFragment baseFragment, LauncherFragment.LaunchOnClickListener launchOnClickListener) {
        int start = clickableHtmlBuilder.getSpanStart(urlSpan);
        int end = clickableHtmlBuilder.getSpanEnd(urlSpan);
        int flags = clickableHtmlBuilder.getSpanFlags(urlSpan);

        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void updateDrawState(TextPaint ds) {
                super.updateDrawState(ds);
                ds.setUnderlineText(false);
            }

            @Override
            public void onClick(View view) {
                if (baseFragment != null && launchOnClickListener != null) {
                    if (urlSpan.getURL().endsWith("yonghuxieyi") || urlSpan.getURL().endsWith("readPrivacy.html")) {
                        baseFragment.start(UserAgreementInfoFragment.newInstance(SysGlobal.EntryType.TYPE_3));
                        launchOnClickListener.launchOnClick();
                    }
                    else if (urlSpan.getURL().endsWith("yinsixieyi") || urlSpan.getURL().endsWith("privaceProtocol.html")) {
                        baseFragment.start(UserAgreementInfoFragment.newInstance(SysGlobal.EntryType.TYPE_11));
                        launchOnClickListener.launchOnClick();
                    }
                    else if (urlSpan.getURL().endsWith("yonghuzhuxiao")) {
                        baseFragment.start(UserAgreementInfoFragment.newInstance(SysGlobal.EntryType.TYPE_13));
                        launchOnClickListener.launchOnClick();
                    } else {
                        launchOnClickListener.launchOnClick();
                        Intent intent = new Intent(context, WebViewActivity.class);
                        intent.putExtra("url", urlSpan.getURL());
                        context.startActivity(intent);
                    }
                } else {
                    Intent intent = new Intent(context, WebViewActivity.class);
                    intent.putExtra("url", urlSpan.getURL());
                    context.startActivity(intent);
                }
            }
        };
        clickableHtmlBuilder.removeSpan(urlSpan);//解决方法
        clickableHtmlBuilder.setSpan(clickableSpan, start, end, flags);
    }

    public static String geFileFromAssetsForAS(Context context, String fileName) {
        if (context == null || TextUtils.isEmpty(fileName)) {
            return null;
        }

        StringBuilder s = new StringBuilder("");
        try {
            InputStreamReader in = new InputStreamReader(context.getClass().getClassLoader().getResourceAsStream("assets/" + fileName));
            BufferedReader br = new BufferedReader(in);
            String line;
            while ((line = br.readLine()) != null) {
                s.append(line);
            }
            return s.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
