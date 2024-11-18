package com.yijiago.ecstore.platform.goods.view;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.databinding.DialogCouponsBinding;
import com.yijiago.ecstore.platform.goods.adapter.CouponAdapter;

public class CouponDialog extends Dialog {
    private DialogCouponsBinding binding;

    private CouponBean data;

    public CouponDialog setData(CouponBean data) {
        this.data = data;
        return this;
    }

    public CouponDialog(@NonNull Context context) {
        super(context, R.style.sobot_custom_dialog);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DialogCouponsBinding.inflate(LayoutInflater.from(getContext()));
        setContentView(binding.getRoot());
        setCancelable(false);
        Window window = getWindow();
        if (window != null) {
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        CouponAdapter mAdapter = new CouponAdapter();
        binding.recyclerView.setAdapter(mAdapter);
//        mAdapter.setData(data);
        binding.couponDialogClose.setOnClickListener(view -> dismiss());
    }


    public static CouponDialog newInstance(Context context) {
        return new CouponDialog(context);
    }


}
