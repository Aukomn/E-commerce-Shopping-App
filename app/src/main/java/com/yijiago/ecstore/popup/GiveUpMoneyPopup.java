package com.yijiago.ecstore.popup;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.utils.PriceUtils;

/**
 * 放弃佣金
 */
public class GiveUpMoneyPopup extends PopupWindow {

    TextView cancel,confirm,tv_unsettled_money,tv_undrawn_money;
    CheckBox cb_item_choice;
    BaseFragment mFragment;
    OnSuccessListener onSuccessListener;

    double balanceAmount;
    double freezenAmount;

    public void setOnSuccessListener(OnSuccessListener onSuccessListener) {
        this.onSuccessListener = onSuccessListener;
    }

    public GiveUpMoneyPopup(Context context, BaseFragment fragment, double balanceAmount, double freezenAmount){
        super(context);
        this.mFragment = fragment;
        this.balanceAmount = balanceAmount;
        this.freezenAmount = freezenAmount;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.popup_give_up_money, null);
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
                    if(!cb_item_choice.isChecked()){
                        mFragment.showToast("请确认并勾选");
                        return;
                    }
                    activateGoldCard();
                    break;
            }
        }
    };

    private void initViews(View view) {

        cancel = view.findViewById(R.id.cancel);
        confirm = view.findViewById(R.id.confirm);
        cancel.setOnClickListener(onClickListener);
        confirm.setOnClickListener(onClickListener);
        cb_item_choice = view.findViewById(R.id.cb_item_choice);

        tv_unsettled_money = view.findViewById(R.id.tv_unsettled_money);
        tv_undrawn_money = view.findViewById(R.id.tv_undrawn_money);
        tv_unsettled_money.setText("当前暂未结算的佣金："+ PriceUtils.zHuan2(freezenAmount));
        tv_undrawn_money.setText("当前暂未提现的佣金："+PriceUtils.zHuan2(balanceAmount));

    }

    private void activateGoldCard() {
        onSuccessListener.onSuccess();
        dismiss();
    }

    public interface OnSuccessListener {
        void onSuccess();
    }

}
