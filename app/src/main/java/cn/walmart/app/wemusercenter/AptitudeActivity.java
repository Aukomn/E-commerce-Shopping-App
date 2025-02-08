package cn.walmart.app.wemusercenter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemmodel.EntryTerm;
import cn.walmart.app.wemutil.ScreenUtils;

public class AptitudeActivity extends AppCompatActivity {
    private ProtocolAdapter protocolAdapter;
    private ListView listView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aptitude);
        setupView();
    }

    private void setupView() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            //5.0 全透明实现
            //getWindow.setStatusBarColor(Color.TRANSPARENT)
            Window window = getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            //4.4 全透明状态栏
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        EntryTerm detail = getIntent().getParcelableExtra("detail");
        if (null == detail) {
            finish();
            return;
        }
        List<ProtocolBean> protocolList = new ArrayList<>();
        String fileUrlStr = detail.getFileUrl();
        if (!TextUtils.isEmpty(fileUrlStr)) {
            try {
                int nSize;
                JSONArray jsonArray = new JSONArray(fileUrlStr);
                if (jsonArray != null && (nSize = jsonArray.length()) > 0) {
                    for (int i = 0; i < nSize; i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        if (jsonObject != null && jsonObject.has("url") && jsonObject.has("name")) {
                            String url = jsonObject.getString("url");
                            String name = jsonObject.getString("name");
                            if (!TextUtils.isEmpty(name)) {
                                protocolList.add(new ProtocolBean(name, url));
                            }
                        }
                    }
                }
            } catch (Exception e) {

            }
        }

        TextView titleTv = findViewById(R.id.title_tv);
        if (!TextUtils.isEmpty(detail.getTitle())) {
            titleTv.setText(detail.getTitle());
        }

        listView = findViewById(R.id.protocol_list_view);
        if (!TextUtils.isEmpty(detail.getContent())) {
            View headerView = LayoutInflater.from(this).inflate(R.layout.protocol_list_header, null, false);
            WebView detailWb = headerView.findViewById(R.id.detail_wb);

            WebSettings webSettings = detailWb.getSettings();
            webSettings.setJavaScriptEnabled(true);

            detailWb.setWebViewClient(new WebViewClient() {
                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    view.loadUrl("javascript:WebViewJavaScriptBridge.setHeight(document.body.getBoundingClientRect().height)");
                }
            });

            detailWb.addJavascriptInterface(new Object() {
                @JavascriptInterface
                public void setHeight(final float height) {
                    AptitudeActivity.this.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            ViewGroup.LayoutParams lp = detailWb.getLayoutParams();
                            lp.height = (int) (height * AptitudeActivity.this.getResources().getDisplayMetrics().density)+ ScreenUtils.dp2px(12);
                            detailWb.setLayoutParams(lp);
                        }
                    });
                }
            }, "WebViewJavaScriptBridge");

            detailWb.loadData(detail.getContent(),
                    "text/html; charset=utf-8", "UTF-8");
            listView.addHeaderView(headerView);
        }

        if(protocolList.size()<=0){
            protocolList.add(new ProtocolBean("", ""));
        }
        protocolAdapter = new ProtocolAdapter(protocolList, this);
        listView.setAdapter(protocolAdapter);
        findViewById(R.id.back_iv).setOnClickListener(v -> finish());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    public class ProtocolBean {
        String name;
        String url;

        public ProtocolBean(String name, String url) {
            this.name = name;
            this.url = url;
        }
    }

    public class ProtocolAdapter extends BaseAdapter {
        private final List<ProtocolBean> protocolList;
        private final Context context;

        public ProtocolAdapter(List<ProtocolBean> protocolList, Context context) {
            super();
            this.protocolList = protocolList;
            this.context = context;
        }

        @Override
        public int getCount() {
            if (protocolList != null) {
                return protocolList.size();
            }
            return 0;
        }

        @Override
        public Object getItem(int position) {
            return protocolList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            convertView = LayoutInflater.from(context).inflate(R.layout.protocol_item_view, null);
            TextView tv_content = convertView.findViewById(R.id.tv_content);
            ImageView iv_icon = convertView.findViewById(R.id.iv_icon);
            ProtocolBean protocolBean = protocolList.get(position);
            tv_content.setText(protocolBean.name);
            if(TextUtils.isEmpty(protocolBean.name)&&TextUtils.isEmpty(protocolBean.url)){
                iv_icon.setVisibility(View.INVISIBLE);
            }else{
                iv_icon.setVisibility(View.VISIBLE);
            }
            tv_content.getPaint().setFlags(Paint.UNDERLINE_TEXT_FLAG);
            tv_content.getPaint().setAntiAlias(true);

            convertView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ProtocolBean protocolBean = protocolList.get(position);
                    if (protocolBean != null && !TextUtils.isEmpty(protocolBean.url)) {
                        Intent intent = new Intent(AptitudeActivity.this, PDFWebViewActivity.class);
                        intent.putExtra("title", protocolBean.name);
                        intent.putExtra("url", protocolBean.url);
                        startActivity(intent);
                    }
                }
            });
            return convertView;
        }
    }

}
