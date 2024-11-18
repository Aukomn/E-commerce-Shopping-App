package com.yijiago.ecstore.order.layout;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.utils.PriceUtils;

/**
 * ClassName: ReceiverAddressLayout
 * Description: 收货地址
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class ReceiverAddressLayout extends RelativeLayout implements View.OnClickListener {
    private TextView tvName;
    private TextView tvMobile;
    private TextView tvAddress;
    private ImageView ivAddressArrow;
    private RelativeLayout rlAddressInfo;
    private LinearLayout llAddAddress;

    /**
     * 当前收货地址信息
     */
    private CheckoutBean.Receiver mCurrentReceiver;

    public ReceiverAddressLayout(Context context) {
        super(context);
        initView(context);
    }

    public ReceiverAddressLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public ReceiverAddressLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_receiver_address, this);
        tvName = findViewById(R.id.tv_name);
        tvMobile = findViewById(R.id.tv_mobile);
        tvAddress = findViewById(R.id.tv_address);
        ivAddressArrow = findViewById(R.id.iv_address_arrow);
        rlAddressInfo = findViewById(R.id.rl_address_info);
        llAddAddress = findViewById(R.id.ll_add_address);

        rlAddressInfo.setOnClickListener(this);
        ivAddressArrow.setOnClickListener(this);
        llAddAddress.setOnClickListener(this);
    }

    /**
     * 设置收货地址信息
     */
    public void setReceiveAddressData(CheckoutBean checkoutBean) {
        if (checkoutBean == null) {
            this.setVisibility(GONE);
            return;
        }
        CheckoutBean.Receiver receiver = checkoutBean.getReceiver();
        mCurrentReceiver = receiver;
        if (receiver != null) {
            if (!TextUtils.isEmpty(receiver.getDetailAddress())) {
                llAddAddress.setVisibility(View.GONE);
                rlAddressInfo.setVisibility(View.VISIBLE);
                ivAddressArrow.setVisibility(View.VISIBLE);
                tvName.setText(receiver.getName());
                tvMobile.setText(receiver.getMobile());
                tvAddress.setText(receiver.getDetailAddress());
            } else {
                llAddAddress.setVisibility(View.VISIBLE);
                rlAddressInfo.setVisibility(View.GONE);
                ivAddressArrow.setVisibility(View.GONE);
            }
        } else {
            llAddAddress.setVisibility(View.VISIBLE);
            rlAddressInfo.setVisibility(View.GONE);
            ivAddressArrow.setVisibility(View.GONE);
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.rl_address_info:
            case R.id.iv_address_arrow:
                //修改地址信息
                if (callBack != null) {
                    callBack.onUpdateAddressClick(mCurrentReceiver);
                }
                break;

            case R.id.ll_add_address:
                //添加地址信息
                if (callBack != null) {
                    callBack.onAddAddressClick();
                }
                break;
            default:
                break;
        }
    }

    /**
     * 获取收货地址信息
     */
    public String getReceiverAddress() {
        if (tvAddress != null) {
            return tvAddress.getText().toString().trim();
        }
        return "";
    }

    public AddressCallBack callBack;

    public void setCallBackListener(AddressCallBack callBack) {
        this.callBack = callBack;
    }

    public interface AddressCallBack {
        void onAddAddressClick();

        void onUpdateAddressClick(CheckoutBean.Receiver receiver);
    }
}
