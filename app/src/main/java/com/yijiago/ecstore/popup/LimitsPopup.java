package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;

/**
 * 权限确认
 */
public class LimitsPopup extends PopupWindow {

    TextView cancel,confirm;
    BaseFragment mFragment;
    OnSuccessListener onSuccessListener;

    int flag;

    ImageView iv_top;

    public void setOnSuccessListener(OnSuccessListener onSuccessListener) {
        this.onSuccessListener = onSuccessListener;
    }

    public LimitsPopup(Context context, BaseFragment fragment, int flag){
        super(context);
        this.mFragment = fragment;
        this.flag = flag;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.popup_limits, null);
        initViews(view);

        //设置SelectPicPopupWindow的View
        this.setContentView(view);

        //设置SelectPicPopupWindow弹出窗体的宽
        this.setWidth(LinearLayout.LayoutParams.MATCH_PARENT);
        //设置SelectPicPopupWindow弹出窗体的高
        this.setHeight(LinearLayout.LayoutParams.MATCH_PARENT);
        //设置SelectPicPopupWindow弹出窗体可点击
        this.setFocusable(true);
        //设置SelectPicPopupWindow弹出窗体动画效果
        this.setAnimationStyle(R.style.take_photo_anim);
        //实例化一个ColorDrawable颜色为半透明
        ColorDrawable dw = new ColorDrawable(0xb0000000);
        //设置SelectPicPopupWindow弹出窗体的背景
        this.setBackgroundDrawable(dw);
    }

    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.cancel:
                    dismiss();
                    break;
                case R.id.confirm:
                    setOnSuccess();
                    break;
            }
        }
    };

    private void initViews(View view) {

        cancel = view.findViewById(R.id.cancel);
        confirm = view.findViewById(R.id.confirm);
        cancel.setOnClickListener(onClickListener);
        confirm.setOnClickListener(onClickListener);
        iv_top = view.findViewById(R.id.iv_top);
        if(flag == 2){
            iv_top.setImageResource(R.mipmap.limits_2_bg);
        } else if (flag == 3){
            iv_top.setImageResource(R.mipmap.limits_3_bg);
        }
        if(flag != 1){
            cancel.setText("拒绝");
            confirm.setText("去设置");
        }

    }

    private void setOnSuccess() {
        onSuccessListener.onSuccess();
        dismiss();
    }

    public interface OnSuccessListener {
        void onSuccess();
    }

}
