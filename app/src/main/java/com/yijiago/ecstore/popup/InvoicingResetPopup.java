package com.yijiago.ecstore.popup;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.platform.usercenter.bean.InvoicingListBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.StateButton;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;


/**
 * 发票重新发送
 */
public class InvoicingResetPopup extends PopupWindow {

    StateButton commit_btn;
    EditText et_mailbox, et_phone;
    TextView tv_mailbox, tv_message;
    LinearLayout ll_mailbox, ll_phone;
    private View bg_view;
    BaseFragment mFragment;
    private boolean isMailbox;
    InvoicingListBean.ListObj listItem;

    public InvoicingResetPopup(Context context, BaseFragment fragment, InvoicingListBean.ListObj item){
        super(context);
        this.mFragment = fragment;
        listItem = item;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.popup_invoicing_reset, null);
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
                case R.id.commit_btn:
                    commit();
                    break;
                case R.id.tv_mailbox: {
                    if (!tv_mailbox.isSelected()) {
                        tv_mailbox.setSelected(true);
                        tv_message.setSelected(false);
                        ll_mailbox.setVisibility(View.VISIBLE);
                        ll_phone.setVisibility(View.GONE);
                        isMailbox = true;
                    }
                }
                break;
                case R.id.tv_message: {
                    if (!tv_message.isSelected()) {
                        tv_message.setSelected(true);
                        tv_mailbox.setSelected(false);
                        ll_mailbox.setVisibility(View.GONE);
                        ll_phone.setVisibility(View.VISIBLE);
                        isMailbox = false;
                    }
                }
                break;
                case R.id.bg_view:
                    dismiss();
                    break;
            }
        }
    };

    private void initViews(View view) {

        commit_btn = view.findViewById(R.id.commit_btn);
        et_mailbox = view.findViewById(R.id.et_mailbox);
        et_phone = view.findViewById(R.id.et_phone);
        tv_mailbox = view.findViewById(R.id.tv_mailbox);
        tv_message = view.findViewById(R.id.tv_message);
        ll_mailbox = view.findViewById(R.id.ll_mailbox);
        ll_phone = view.findViewById(R.id.ll_phone);
        bg_view = view.findViewById(R.id.bg_view);
        tv_mailbox.setOnClickListener(onClickListener);
        tv_message.setOnClickListener(onClickListener);
        commit_btn.setOnClickListener(onClickListener);
        bg_view.setOnClickListener(onClickListener);

        if(listItem.getPushMode() == 0 || listItem.getPushMode() == 2){
            tv_mailbox.setSelected(true);
            tv_message.setSelected(false);
            ll_mailbox.setVisibility(View.VISIBLE);
            ll_phone.setVisibility(View.GONE);
            isMailbox = true;
        } else if (listItem.getPushMode() == 1){
            tv_message.setSelected(true);
            tv_mailbox.setSelected(false);
            ll_mailbox.setVisibility(View.GONE);
            ll_phone.setVisibility(View.VISIBLE);
            isMailbox = false;
        }

    }

    private void commit() {
        Map<String, Object> options = new HashMap<>();
        options.put("orderNo", listItem.getOrderNo());
        if(isMailbox){
            if (TextUtils.isEmpty(et_mailbox.getText().toString()) || !StringUtil.isEmail(et_mailbox.getText().toString())) {
                mFragment.showToast("请确认邮箱是否输入正确");
                return;
            }
            options.put("email", et_mailbox.getText().toString());
        }else {
            if (TextUtils.isEmpty(et_phone.getText().toString()) || !StringUtil.isMoile(et_phone.getText().toString())) {
                mFragment.showToast("请确认手机号是否输入正确");
                return;
            }
            options.put("buyerPhone", et_phone.getText().toString());
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .deliveryInvoice(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if(result.isSuccessful()){
                        mFragment.showToast(result.getData());
                        dismiss();
                    } else {
                        mFragment.showToast(result.getMessage());
                    }
                }, throwable -> {
                });
    }

}
