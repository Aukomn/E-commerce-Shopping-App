package com.yijiago.ecstore.coupon.adapters;

import android.graphics.Color;
import android.util.Log;
import android.widget.EditText;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.home.mode.ThreeColumnsTitle;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 适配器 - 优惠券子分类
 */
public class CouponChildAdapter extends BaseQuickAdapter<ThreeColumnsTitle, BaseViewHolderExt> {

    public static final int TYPE_ALL_COUPONS = 0X01;
    public static final int TYPE_MY_COUPONS = 0X02;
    public static final int TYPE_MY_COUPONS_HISTORY = 0X03;

    private int mType;
    List<ThreeColumnsTitle> allCate = new ArrayList<>();

    public CouponChildAdapter(int type, String couponType) {
        super(R.layout.my_coupon_cate_checkbox);
        this.mType = type;
        if (mType == TYPE_MY_COUPONS_HISTORY) {
            allCate.add(new ThreeColumnsTitle("线上券", "1", true));
            allCate.add(new ThreeColumnsTitle("通用券", "2", false));
            allCate.add(new ThreeColumnsTitle("线下券", "3", false));
        } else {
            if (type == TYPE_MY_COUPONS)
                allCate.add(new ThreeColumnsTitle("快过期", "1", false));
            allCate.add(new ThreeColumnsTitle("金额券", "2", false));
            allCate.add(new ThreeColumnsTitle("折扣券", "3", false));
            allCate.add(new ThreeColumnsTitle("余额券", "4", false));
            if ("1".equals(couponType)) {
                allCate.add(new ThreeColumnsTitle("运费券", "5", false));
            }
        }
        setNewData(allCate);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ThreeColumnsTitle cate) {
        helper.setText(R.id.tv_category_name, cate.getTitle())
                .setChecked(R.id.tv_category_name, cate.getCheck())
                .setTextColor(R.id.tv_category_name, cate.getCheck() ? Color.parseColor("#FF4050") : Color.parseColor("#333333"));
        helper.addOnClickListener(R.id.tv_category_name);
    }

    public void refreshThreeColumns(ThreeColumnsTitle cate) {
        for (int i = 0; i < allCate.size(); i++) {
            final ThreeColumnsTitle cateInfo = allCate.get(i);
            String title = cateInfo.getTitle();
            if (cate.getTitle().equals(title)) {
                cateInfo.setCheck(true);
            } else {
                cateInfo.setCheck(false);
            }
        }
        notifyDataSetChanged();
    }
}
