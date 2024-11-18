package com.yijiago.ecstore.popup;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.widget.SeaEditText;

import java.util.HashMap;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;


/**
 * 物流轨迹信息
 */
public class PhysicalCardActivationPopup extends PopupWindow {

    TextView cancel,confirm;
    SeaEditText et_card_no;
    BaseFragment mFragment;
    OnSuccessListener onSuccessListener;

    public void setOnSuccessListener(OnSuccessListener onSuccessListener) {
        this.onSuccessListener = onSuccessListener;
    }

    public PhysicalCardActivationPopup(Context context, BaseFragment fragment){
        super(context);
        this.mFragment = fragment;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.popup_card_activation, null);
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
                    activateGoldCard();
                    break;
            }
        }
    };

    private void initViews(View view) {

        cancel = view.findViewById(R.id.cancel);
        confirm = view.findViewById(R.id.confirm);
        et_card_no = view.findViewById(R.id.et_card_no);
        cancel.setOnClickListener(onClickListener);
        confirm.setOnClickListener(onClickListener);

        et_card_no.setCardHintTextColor();

        showSoftInputFromWindow(mFragment.getActivity(), et_card_no);

    }

    /**
     * EditText获取焦点并显示软键盘
     */
    public void showSoftInputFromWindow(Activity activity, EditText editText) {
        editText.setFocusable(true);
        editText.setFocusableInTouchMode(true);
        editText.requestFocus();

        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.toggleSoftInput(InputMethodManager.SHOW_IMPLICIT, InputMethodManager.HIDE_NOT_ALWAYS);
    }

    private void activateGoldCard() {
        Map<String, String> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("mobile", mMobile);
        options.put("activationCode", et_card_no.getText().toString());
        options.put("activityCode", "202207010001");

        RetrofitClient.getInstance()
                .getNewApiService()
                .activateGoldCard(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result.getCode() == 0){
                        mFragment.showToast("激活成功");
                        onSuccessListener.onSuccess();
                        dismiss();
                    } else {
                        mFragment.showToast(result.getMessage());
                    }
                }, throwable -> {
                });
    }

    public interface OnSuccessListener {
        void onSuccess();
    }

}
