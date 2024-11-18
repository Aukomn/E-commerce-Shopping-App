package com.yijiago.ecstore.platform.search.widget;

import android.content.Context;
import android.graphics.Color;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.lxj.xpopup.core.DrawerPopupView;
import com.yijiago.ecstore.R;
import com.zyl.customrangeseekbar.CustomRangeSeekBar;

/**
 * Description: 自定义抽屉弹窗
 * Create by dance, at 2018/12/20
 */
public class YouXuanDrawerPopupView extends DrawerPopupView implements View.OnClickListener{

    TextView reset;
    TextView confirm;
    EditText et_min;
    EditText et_max;

    OnConfirmListener onConfirmListener;

    public YouXuanDrawerPopupView(@NonNull Context context) {
        super(context);
        reset = findViewById(R.id.reset);
        confirm = findViewById(R.id.confirm);
        et_min = findViewById(R.id.edit_min);
        et_max = findViewById(R.id.edit_max);
        reset.setOnClickListener(this);
        confirm.setOnClickListener(this);
    }

    public void setOnConfirmListener(OnConfirmListener onConfirmListener) {
        this.onConfirmListener = onConfirmListener;
    }

    @Override
    protected int getImplLayoutId() {
        return R.layout.youxuan_drawer_popup;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()){
            case R.id.reset:
                resetData();
                break;
            case R.id.confirm:
                String  minValue = et_min.getText().toString();
                String maxValue = et_max.getText().toString();
                if (onConfirmListener != null)onConfirmListener.confirm(minValue,maxValue);
                dismiss();
            break;
        }

    }


    private void resetData() {
        et_min.setText("");
        et_max.setText("");
    }

    public interface OnConfirmListener{
        void confirm(String min, String max);
    }
}