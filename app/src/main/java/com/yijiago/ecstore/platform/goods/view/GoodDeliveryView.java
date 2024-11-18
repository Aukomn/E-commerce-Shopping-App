package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.databinding.ViewGoodDeliveryBinding;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;

public class GoodDeliveryView extends IGoodItemView {

    private GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_DELIVER);

    private ViewGoodDeliveryBinding binding = ViewGoodDeliveryBinding.inflate(LayoutInflater.from(getContext()));

    public GoodDeliveryView(Context context) {
        super(context);
        init(context);
    }

    public GoodDeliveryView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodDeliveryView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        addView(binding.getRoot());

    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean data) {
        binding.tvSafeguard.setText(data.getSafeguard());
        // 收件地址
        String address = ShareInfo.getInstance().getAddress();
        if (!TextUtils.isEmpty(address)) {
            binding.tvAddress.setText(address);
        } else {
            //当前定位地址
            String currentAddress = ShareInfo.getInstance().getDetailsAddress();
            binding.tvAddress.setText(currentAddress);
        }
        binding.tvDec.setVisibility(View.GONE);
        setDeliveryLabel(data.deliveryTypes);

    }

    private void setDeliveryLabel(String deliveryType) {
        //1:极速达 2:半日达 3:次日达 4:全球购  (用英文逗号隔开)
        if (TextUtils.isEmpty(deliveryType)) {
            binding.ivDeliveryLabel.setVisibility(View.GONE);
            return;
        }
        if (deliveryType.contains("1")) {
            binding.ivDeliveryLabel.setImageResource(R.mipmap.ic_very_fast_access);
            return;
        }
        if (deliveryType.contains("2")) {
            binding.ivDeliveryLabel.setImageResource(R.mipmap.ic_half_day_delivery);
            return;
        }
        if (deliveryType.contains("3")) {
            binding.ivDeliveryLabel.setImageResource(R.mipmap.ic_half_day_delivery);
            return;
        }
        if (deliveryType.contains("4")) {
            binding.ivDeliveryLabel.setImageResource(R.mipmap.ic_global_shopping);
        }
    }
}
