package cn.walmart.app.platform.search.adapter;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.o2ohome.shopdetails.bean.PromotionIcon;
import cn.walmart.app.platform.search.widget.CouponView;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * ClassName: CouponViewAdapter
 * Description: 标签的适配器
 *
 * @author zhuming
 * @package_name cn.walmart.app.platform.search.adapter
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