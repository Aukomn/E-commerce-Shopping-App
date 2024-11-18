package com.yijiago.ecstore.platform.usercenter.adapters;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.usercenter.UserCenterFragment;
import com.yijiago.ecstore.platform.usercenter.bean.GroupReciverBean;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * 创建时间：2021/7/12
 * 作者：张海清
 */
public class ZiTiItemAdapter extends BaseQuickAdapter<GroupReciverBean.ItemBean, BaseViewHolderExt> {

    public ZiTiItemAdapter(@Nullable List<GroupReciverBean.ItemBean> data) {
        super(R.layout.fragment_group_reciver_child_list_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, GroupReciverBean.ItemBean item) {
        helper.setText(R.id.tv_order_num, "收货单号:" + item.getPackageCode());
        int size = ScreenUtil.dp2px(5);
        int conut = item.getPictureList().size();
        if (conut == 1) {
            View view1 = helper.getView(R.id.fl_middle_holder_two);
            view1.setVisibility(View.VISIBLE);
            View view = helper.getView(R.id.fl_middle_holder_one);
            view.setVisibility(View.GONE);
            ImageLoaderUtil.displayPartialRoundImage(((ImageView) helper.getView(R.id.iv_image)), item.getPictureList().get(0), new ImageLoaderUtil.PartialRound(size, size, size, size));
            helper.setText(R.id.tv_name, item.getProductCname());
//            helper.setText(R.id.tv_style, "商品规格:" + item.getExtField3());
            helper.setText(R.id.tv_total_order_num_two, "共" + item.getTotalProductNum() + "件");

        } else {
            View view1 = helper.getView(R.id.fl_middle_holder_two);
            view1.setVisibility(View.GONE);
            View view = helper.getView(R.id.fl_middle_holder_one);
            view.setVisibility(View.VISIBLE);
            ImageLoaderUtil.displayPartialRoundImage(((ImageView) helper.getView(R.id.iv_order_pic_one)), item.getPictureList().get(0), new ImageLoaderUtil.PartialRound(size, size, size, size));
            ImageLoaderUtil.displayPartialRoundImage(((ImageView) helper.getView(R.id.iv_order_pic_two)), item.getPictureList().get(1), new ImageLoaderUtil.PartialRound(size, size, size, size));
            if (conut == 3) {
                helper.setVisible(R.id.iv_order_pic_three, true);
                ImageLoaderUtil.displayPartialRoundImage(((ImageView) helper.getView(R.id.iv_order_pic_three)), item.getPictureList().get(2), new ImageLoaderUtil.PartialRound(size, size, size, size));
            } else {
                helper.setVisible(R.id.iv_order_pic_three, false);
            }
            helper.setText(R.id.tv_total_order_num_one, "共" + item.getTotalProductNum() + "件");
        }
        helper.setText(R.id.tv_time_send, "发货时间：" + item.getOrderLogisticsTime());
        switch (item.getPackageStatus()) {
            case 3000://待收货
                helper.setVisible(R.id.tv_time_get, false);
                helper.setVisible(R.id.tv_all_to_get, true);
                helper.setText(R.id.tv_all_to_get, "全部收货");
                helper.setText(R.id.tv_order_state, "待收货");
                break;
            case 3030:
                helper.setVisible(R.id.tv_time_get, true);
                helper.setVisible(R.id.tv_all_to_get, false);
                helper.setText(R.id.tv_time_get, "收货时间：" + item.getDeliveryTime());
                helper.setText(R.id.tv_order_state, "已完成");
                break;
        }
        helper.addOnClickListener(R.id.tv_all_to_get);
        helper.addOnClickListener(R.id.ll_root);
    }
}
