package com.yijiago.ecstore.utils;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.widget.MyWebView;

import java.net.URISyntaxException;


/**
 * 创建时间：2021/9/22
 * 作者：李超
 */
public class H5WebPaymentFragment extends BaseFragment  {
    private String url;

    public static H5WebPaymentFragment getInstance(String url) {
        H5WebPaymentFragment h5MapFragment = new H5WebPaymentFragment();
        Bundle bundle = new Bundle();
        bundle.putString("url", url);
        h5MapFragment.setArguments(bundle);
        return h5MapFragment;
    }

    private MyWebView webView;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_h5_payment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @SuppressLint("JavascriptInterface")
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        this.url = getArguments().getString("url");
        webView = findViewById(R.id.webview);
        webView.setWebViewClient(mWebViewClient);
        webView.addJavascriptInterface(this, "android");
        webView.loadUrl(url);
        findViewById(R.id.iv_goback).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pop();
            }
        });

    }

    protected WebViewClient mWebViewClient = new WebViewClient() {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return !shouldOpenURL(view, url);
        }


        @Override
        public void onPageFinished(WebView view, String url) {

        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
        }

        //当前url是否可以打开
        private boolean shouldOpenURL(WebView view, String url) {
            Log.v("dsassaa","===="+url);
            if ( url.contains("callback.action"))
            {
                pop();
                return false;
            }

            //打开云闪付，支付宝
            if ( url.startsWith("alipays://") ||
                    url.startsWith("upwrp://")) //其他自定义的scheme
            {
                try {
                    startActivity(new Intent("android.intent.action.VIEW", Uri.parse(url)));
                } catch (Exception e) {
                    return false;
                }
                return false;
            }

            //下载apk
            if (url.contains(".apk")) {
                try {
                    Uri uri = Uri.parse(url);
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {

                }
                return false;
            }

            if (!StringUtil.isEmpty(url)) {
                return url.startsWith("http://") || url.startsWith("https://");
            }
            return true;
        }
    };

    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
