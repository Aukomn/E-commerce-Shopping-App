package cn.walmart.app.base.launcher;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;

import org.json.JSONException;

import cn.walmart.app.databinding.ActivityProtocolDetailBinding;
import cn.walmart.app.wemmodel.EntryTerm;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;

/**
 * @author j0d0pdy
 */
public class ProtocolDetailActivity extends AppCompatActivity {
    private ActivityProtocolDetailBinding mViewBinding;
    private int protocolId;
    private EntryTerm detail;
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mViewBinding = ActivityProtocolDetailBinding.inflate(LayoutInflater.from(this));
        setContentView(mViewBinding.getRoot());
        protocolId=getIntent().getIntExtra("protocolId",0);
        setView();
        upStarEventPoint();
    } /**
     * 进入页面上报
     */
    private void upStarEventPoint(){
        org.json.JSONObject jsonObject=new org.json.JSONObject();

        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        if(protocolId==1001){
            path.path= BuriedPointConstantPath.privacyPolicy; // 页面主路径
        }else if(protocolId==1002){
            path.path= BuriedPointConstantPath.servicePolicy; // 页面主路径
        }
        path.pageName=""+detail.getTitle(); // 页面名称
        path.pageId=""; // 页面ID
        path.referPageUrl=""; // 前向页面路径
        path.referPath=""; // 前向页面主路径
        path.referPageName=""; // 前向页面名称
        path.referPageId=""; // 前向页面ID
        Log.d("===进入上报传参==",jsonObject.toString()+"=="+new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPoint("browse_wxapp_page","browse_wxapp_page",jsonObject.toString(),path);
    }
    @Override
    public void onStop() {
        super.onStop();
        upEndEventPoint();
    }
    /**
     * 页面离开上报
     */
    private long starTime=System.currentTimeMillis();
    private void upEndEventPoint(){
        org.json.JSONObject jsonObject=new org.json.JSONObject();
        try {
            long endTime=System.currentTimeMillis();
            long staytime=endTime-starTime;
            jsonObject.put("stayTime",staytime);
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        if(protocolId==1001){
            path.path= BuriedPointConstantPath.privacyPolicy; // 页面主路径
        }else if(protocolId==1002){
            path.path= BuriedPointConstantPath.servicePolicy; // 页面主路径
        }
        path.pageName=""+detail.getTitle(); // 页面名称
        path.pageId=""; // 页面ID
        path.referPageUrl=""; // 前向页面路径
        path.referPath=""; // 前向页面主路径
        path.referPageName=""; // 前向页面名称
        path.referPageId=""; // 前向页面ID
        Log.d("===离开上报传参==",jsonObject.toString()+"=="+new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPoint("leave_wxapp_page","leave_wxapp_page",jsonObject.toString(),path);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mViewBinding = null;
    }

    private void setView() {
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
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);//黑色

         detail = getIntent().getParcelableExtra("detail");

        mViewBinding.titleTv.setText(detail.getTitle());
        mViewBinding.detailWb.loadData(detail.getContent(), "text/html; charset=utf-8", "UTF-8");
        mViewBinding.backIv.setOnClickListener(v -> finish());
    }
}
