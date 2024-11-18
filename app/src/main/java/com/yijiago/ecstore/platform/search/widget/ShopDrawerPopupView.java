package com.yijiago.ecstore.platform.search.widget;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.lxj.xpopup.core.DrawerPopupView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.adapter.FilterAdapter;
import com.yijiago.ecstore.platform.search.bean.FilterBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.widget.recyclerView.itementity.SectionEntityImpl;
import com.zyl.customrangeseekbar.CustomRangeSeekBar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Description: 自定义抽屉弹窗
 * Create by dance, at 2018/12/20
 */
public class ShopDrawerPopupView extends DrawerPopupView implements View.OnClickListener{

    TextView reset;
    TextView confirm;
    TextView tv_daojia;
    TextView tv_ziti;
    CustomRangeSeekBar sb_price;
    TextView tv_xiaoliang;
    TextView tv_4star;

    OnConfirmListener onConfirmListener;

    private boolean isDaoJia;
    private boolean isZiTi;
    private boolean isXiaoLiang;
    private boolean is4Star;


    public ShopDrawerPopupView(@NonNull Context context) {
        super(context);
        reset = findViewById(R.id.reset);
        confirm = findViewById(R.id.confirm);
        tv_daojia = findViewById(R.id.tv_daojia);
        tv_ziti = findViewById(R.id.tv_ziti);
        sb_price = findViewById(R.id.sb_price);
        tv_xiaoliang = findViewById(R.id.tv_xiaoliang);
        tv_4star = findViewById(R.id.tv_4star);
        reset.setOnClickListener(this);
        confirm.setOnClickListener(this);
        tv_daojia.setOnClickListener(this);
        tv_ziti.setOnClickListener(this);
        tv_xiaoliang.setOnClickListener(this);
        tv_4star.setOnClickListener(this);

    }

    public void setOnConfirmListener(OnConfirmListener onConfirmListener) {
        this.onConfirmListener = onConfirmListener;
    }

    @Override
    protected int getImplLayoutId() {
        return R.layout.shop_drawer_popup;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()){
            case R.id.tv_daojia:
                isDaoJia = !isDaoJia;
                setSelect(tv_daojia,isDaoJia);
                break;
            case R.id.tv_ziti:
                isZiTi = !isZiTi;
                setSelect(tv_ziti,isZiTi);
                break;
            case R.id.tv_xiaoliang:
                isXiaoLiang = !isXiaoLiang;
                setSelect(tv_xiaoliang,isXiaoLiang);
                break;
            case R.id.tv_4star:
                is4Star = !is4Star;
                setSelect(tv_4star,is4Star);
                break;
            case R.id.reset:
                resetData();
                break;
            case R.id.confirm:
                String minValue = String.valueOf(sb_price.getSelectedAbsoluteMinValue()*1000);
                String maxValue = String.valueOf(sb_price.getSelectedAbsoluteMaxValue()*1000);
//                String price = (minValue *1000)+","+(maxValue *1000);
                if (onConfirmListener != null)onConfirmListener.confirm(isDaoJia,isZiTi,isXiaoLiang,is4Star,minValue,maxValue);
                dismiss();
            break;
        }

    }

    private void setSelect(TextView view,boolean isDaoJia) {
        if (isDaoJia) {
            view.setTextColor(Color.parseColor("#FF4050"));
            view.setBackgroundResource(R.drawable.bg_fff0f1_fill_r100);
        }else {
            view.setTextColor(Color.parseColor("#333333"));
            view.setBackgroundResource(R.drawable.bg_f5f5f5_fill_r100);
        }
    }


    private void resetData() {
        isDaoJia = false;
        isZiTi = false;
        isXiaoLiang = false;
        is4Star = false;
        sb_price.setSelectedAbsoluteMinValue(0f);
        sb_price.setSelectedAbsoluteMaxValue(1f);
        setSelect(tv_daojia,isDaoJia);
        setSelect(tv_ziti,isZiTi);
        setSelect(tv_xiaoliang,isXiaoLiang);
        setSelect(tv_4star,is4Star);
    }

    public interface OnConfirmListener{
        void confirm(boolean isDaoJia, boolean isZiTi, boolean isXiaoLiang, boolean is4Star, String min,String max);
    }
}