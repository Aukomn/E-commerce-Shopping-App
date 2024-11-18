package com.yijiago.ecstore.platform.home.widget;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.adapter.SortAdapter;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.widget.ShopDrawerPopupView;
import com.zyl.customrangeseekbar.CustomRangeSeekBar;

import java.util.List;

import razerdp.basepopup.BasePopupWindow;

public class ProviderScreenPop extends BasePopupWindow implements View.OnClickListener {

    LinearLayout reset;
    LinearLayout confirm;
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

    public ProviderScreenPop(Context context) {
        super(context);
    }

    public ProviderScreenPop(Context context, int width, int height) {
        super(context, width, height);
    }

    public ProviderScreenPop(Fragment fragment) {
        super(fragment);
    }

    public ProviderScreenPop(Fragment fragment, int width, int height) {
        super(fragment, width, height);
    }

    public ProviderScreenPop(Dialog dialog) {
        super(dialog);
    }

    public ProviderScreenPop(Dialog dialog, int width, int height) {
        super(dialog, width, height);
    }


    @Override
    public View onCreateContentView() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.provider_widgets_screen_popup, null);

        reset = view.findViewById(R.id.reset);
        confirm = view.findViewById(R.id.confirm);
        tv_daojia = view.findViewById(R.id.tv_daojia);
        tv_ziti = view.findViewById(R.id.tv_ziti);
        sb_price = view.findViewById(R.id.sb_price);
        tv_xiaoliang = view.findViewById(R.id.tv_xiaoliang);
        tv_4star = view.findViewById(R.id.tv_4star);
        reset.setOnClickListener(this);
        confirm.setOnClickListener(this);
        tv_daojia.setOnClickListener(this);
        tv_ziti.setOnClickListener(this);
        tv_xiaoliang.setOnClickListener(this);
        tv_4star.setOnClickListener(this);

        return view;
    }

    public void setOnConfirmListener(OnConfirmListener onConfirmListener) {
        this.onConfirmListener = onConfirmListener;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()){
            case R.id.tv_daojia:
                isDaoJia = !isDaoJia;
                if(isDaoJia){
                    isZiTi = false;
                    setSelect(tv_ziti,false);
                }
                setSelect(tv_daojia,isDaoJia);
                break;
            case R.id.tv_ziti:
                isZiTi = !isZiTi;
                if(isZiTi){
                    isDaoJia = false;
                    setSelect(tv_daojia,false);
                }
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
                String minValue = String.valueOf((int)sb_price.getSelectedAbsoluteMinValue());
                String maxValue = String.valueOf((int)sb_price.getSelectedAbsoluteMaxValue());
                if (onConfirmListener != null)onConfirmListener.confirm(isDaoJia,isZiTi,isXiaoLiang,is4Star,minValue,maxValue);
                dismiss();
                break;
        }
    }

    private void setSelect(TextView view,boolean isSelect) {
        if (isSelect) {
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
