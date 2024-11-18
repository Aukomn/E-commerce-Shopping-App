package com.yijiago.ecstore.platform.search.adapter;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * ClassName: CouponViewAdapter
 * Description: 标签的适配器
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.platform.search.adapter
 * @date 2021/7/9 9:00 PM
 */
public class CouponViewAdapter extends BaseQuickAdapter<PromotionIcon, BaseViewHolderExt> {

    public CouponViewAdapter(@Nullable List<PromotionIcon> data) {
        super(R.layout.popup_goods_detail_promotion_tag_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt holder, PromotionIcon item) {
        CouponView couponView = holder.getView(R.id.cv_tag);
        couponView.setPromotionType(item.getPromotionType());
        couponView.setLeftText(item.getIconText());
        couponView.setRigthText(item.getDescription());
    }
}