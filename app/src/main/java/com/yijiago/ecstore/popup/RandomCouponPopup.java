package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.coupon.fragment.MyCouponFragment;
import com.yijiago.ecstore.platform.search.bean.BusinessTime;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.view.MaxHeightRecyclerView;

import java.util.ArrayList;
import java.util.List;

import razerdp.basepopup.BasePopupWindow;


/**
 * 随机优惠券展示
 */
public class RandomCouponPopup extends BasePopupWindow {

    StateButton go;
    MaxHeightRecyclerView rv_list;
    RelativeLayout rl_bg;
    LinearLayout ly_coupon;
    BaseFragment mFragment;
    List<String> couponList = new ArrayList<>();

    public RandomCouponPopup(Context context, BaseFragment fragment, List<String> couponList){
        super(context);
        this.mFragment = fragment;
        this.couponList = couponList;
        initViews();
    }

    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.go:
                    mFragment.start(new MyCouponFragment());
                    dismiss();
                    break;
                case R.id.rl_bg:
                    dismiss();
                    break;
            }
        }
    };

    private void initViews() {

        go = findViewById(R.id.go);
        go.setOnClickListener(onClickListener);
        rl_bg = findViewById(R.id.rl_bg);
        rl_bg.setOnClickListener(onClickListener);
        ly_coupon = findViewById(R.id.ly_coupon);
        ly_coupon.setOnClickListener(onClickListener);
        rv_list = findViewById(R.id.rv_list);
        CouponItemAdapter adapter = new CouponItemAdapter(couponList);
        rv_list.setAdapter(adapter);

    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_random_coupon);
    }

    class CouponItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {
        public CouponItemAdapter(@Nullable List<String> data) {
            super(R.layout.popup_random_coupon_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.setText(R.id.coupon_name,item);
        }
    }

}
