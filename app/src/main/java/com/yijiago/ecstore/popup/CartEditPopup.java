package com.yijiago.ecstore.popup;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.listener.OnSimpleTextWatcher;

import java.util.HashMap;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;


/**
 * 购物车编辑数量
 */
public class CartEditPopup extends PopupWindow {

    TextView cancel,confirm;
    SeaEditText et_cart_num;
    BaseFragment mFragment;
    OnSuccessListener onSuccessListener;
    int num;
    ImageView iv_subtract, iv_add;

    public void setOnSuccessListener(OnSuccessListener onSuccessListener) {
        this.onSuccessListener = onSuccessListener;
    }

    public CartEditPopup(Context context, BaseFragment fragment, int num){
        super(context);
        this.mFragment = fragment;
        this.num = num;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.popup_cart_edit, null);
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
                    confirmCartNum();
                    break;
                case R.id.iv_subtract:
                    setEdittext(false);
                    break;
                case R.id.iv_add:
                    setEdittext(true);
                    break;
            }
        }
    };

    public void setEdittext(boolean add){
        int etInputNum = 0;
        try {
            etInputNum = Integer.parseInt(et_cart_num.getText().toString());
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        if(add){
            et_cart_num.setText((etInputNum + 1)+"");
        } else {
            if(etInputNum > 1){
                et_cart_num.setText((etInputNum - 1)+"");
            }
        }
        et_cart_num.setSelection(et_cart_num.getText().length());
    }

    private void initViews(View view) {

        cancel = view.findViewById(R.id.cancel);
        confirm = view.findViewById(R.id.confirm);
        et_cart_num = view.findViewById(R.id.et_cart_num);
        iv_subtract = view.findViewById(R.id.iv_subtract);
        iv_add = view.findViewById(R.id.iv_add);
        iv_subtract.setOnClickListener(onClickListener);
        iv_add.setOnClickListener(onClickListener);
        cancel.setOnClickListener(onClickListener);
        confirm.setOnClickListener(onClickListener);

        et_cart_num.setCardHintTextColor();
        et_cart_num.setText(num+"");

        showSoftInputFromWindow(mFragment.getActivity(), et_cart_num);

        et_cart_num.addTextChangedListener(new OnSimpleTextWatcher() {
            private boolean isTextChangedByCode = false;  // 用于判断文本变化是否由代码触发
            @Override
            public void afterTextChanged(Editable s) {
                // 首先检查标志位，以避免因代码触发的文本变化导致的无限循环
                if (!isTextChangedByCode) {
                    String text = s.toString();
                    if ("0".equals(text)) {
                        isTextChangedByCode = true;  // 设置标志位，表示接下来的文本变化是由代码触发的
                        et_cart_num.setText("1");
                        et_cart_num.setSelection(et_cart_num.getText().length());  // 保持光标在文本末尾
                        // 触发一次新的 afterTextChanged 事件，但由于 isTextChangedByCode 为 true，它不会再次改变文本
                    } else {
                        isTextChangedByCode = false;  // 重置标志位，为下一次可能的文本变化准备
                    }
                } else {
                    isTextChangedByCode = false;  // 重置标志位，因为这次文本变化是由代码触发的，现在处理完毕
                }
            }
        });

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

    private void confirmCartNum() {
        int etInputNum = 0;
        try {
            etInputNum = Integer.parseInt(et_cart_num.getText().toString());
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        onSuccessListener.onSuccess(etInputNum);
        dismiss();
    }

    public interface OnSuccessListener {
        void onSuccess(int num);
    }

}
