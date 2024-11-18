package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;

/**
 * 创建清单
 */
public class CreateGoodsListPopup extends PopupWindow {

    TextView cancel,confirm;
    BaseFragment mFragment;
    OnSuccessListener onSuccessListener;
    EditText et_sure;

    public void setOnSuccessListener(OnSuccessListener onSuccessListener) {
        this.onSuccessListener = onSuccessListener;
    }

    public CreateGoodsListPopup(Context context, BaseFragment fragment){
        super(context);
        this.mFragment = fragment;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.popup_create_list, null);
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
                    if(et_sure != null && "确认注销该账号".equals(et_sure.getText().toString())){
                        activateGoldCard();
                    } else {
                        mFragment.showToast("请输入【确认注销该账号】");
                    }
                    break;
            }
        }
    };

    private void initViews(View view) {

        cancel = view.findViewById(R.id.cancel);
        confirm = view.findViewById(R.id.confirm);
        cancel.setOnClickListener(onClickListener);
        confirm.setOnClickListener(onClickListener);
        et_sure = view.findViewById(R.id.et_sure);

    }

    private void activateGoldCard() {
        onSuccessListener.onSuccess();
        dismiss();
    }

    public interface OnSuccessListener {
        void onSuccess();
    }

}
