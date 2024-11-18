package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.cardview.widget.CardView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;

/**
 * 加入好物清单弹窗
 */
public class GoodItemsListPopup extends PopupWindow {

    TextView cancel,confirm;
    BaseFragment mFragment;
    OnSuccessListener onSuccessListener;
    EditText et_name;
    TextView tv_create_list;
    CardView cd_edittext;
    LinearLayout ly_button;

    public void setOnSuccessListener(OnSuccessListener onSuccessListener) {
        this.onSuccessListener = onSuccessListener;
    }

    public GoodItemsListPopup(Context context, BaseFragment fragment){
        super(context);
        this.mFragment = fragment;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.popup_good_items_list, null);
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
                    defaultUI();
                    break;
                case R.id.tv_create_list:
                    createUI();
                    break;
            }
        }
    };

    private void initViews(View view) {

        cancel = view.findViewById(R.id.cancel);
        confirm = view.findViewById(R.id.confirm);
        cancel.setOnClickListener(onClickListener);
        confirm.setOnClickListener(onClickListener);
        et_name = view.findViewById(R.id.et_name);

        tv_create_list = view.findViewById(R.id.tv_create_list);
        tv_create_list.setOnClickListener(onClickListener);
        cd_edittext = view.findViewById(R.id.cd_edittext);
        ly_button = view.findViewById(R.id.ly_button);

    }

    private void defaultUI(){
        tv_create_list.setVisibility(View.VISIBLE);
        cd_edittext.setVisibility(View.GONE);
        ly_button.setVisibility(View.GONE);
    }

    private void createUI(){
        tv_create_list.setVisibility(View.GONE);
        cd_edittext.setVisibility(View.VISIBLE);
        ly_button.setVisibility(View.VISIBLE);
    }

    public interface OnSuccessListener {
        void onSuccess();
    }

}
