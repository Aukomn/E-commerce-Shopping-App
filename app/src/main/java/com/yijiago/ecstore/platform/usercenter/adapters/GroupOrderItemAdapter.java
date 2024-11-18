package com.yijiago.ecstore.platform.usercenter.adapters;

import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.service.fragment.ServiceOrderDetailFragment;
import com.yijiago.ecstore.platform.usercenter.bean.GroupOrderBean;
import com.yijiago.ecstore.platform.usercenter.fragment.NormalOrderDetailFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.OrderChildFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.ZiTiOrderDetailFragment;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

/**
 * 作者：张海清
 * 团长订单列表
 */
public class GroupOrderItemAdapter extends BaseQuickAdapter<GroupOrderBean.DataBean, BaseViewHolderExt> {

    /**
     * 哪个页面
     */
    private int mOrderType;
    /**
     * 哪个子页面
     */
    private int mOrderPos;

    public GroupOrderItemAdapter(int mOrderType, int orderPos, @Nullable List<GroupOrderBean.DataBean> data) {
        super(R.layout.fragment_user_center_ziti_list_item, data);
        this.mOrderType = mOrderType;
        this.mOrderPos = orderPos;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, GroupOrderBean.DataBean item) {
        switch (mOrderType) {
            case OrderChildFragment.TYPE_GROUP_SALE_ORDER://分销订单
                helper.setGone(R.id.iv_select, false);
                helper.setGone(R.id.ziti_line_one, false);
                helper.setGone(R.id.ziti_tihuo_time_linear, false);
                helper.setGone(R.id.ziti_line_two, false);
                helper.setGone(R.id.ziti_contact_linear, false);
                break;
            case OrderChildFragment.TYPE_COMMISSION_MANAGER://佣金管理
                helper.setGone(R.id.iv_select, false);
                helper.setGone(R.id.ziti_line_one, false);
                helper.setGone(R.id.ziti_tihuo_time_linear, false);
                helper.setGone(R.id.ziti_line_two, false);
                helper.setGone(R.id.ziti_contact_linear, false);

                break;
            case OrderChildFragment.TYPE_ZITI://自提管理
//                Log.e("liansheng", mOrderPos + "============mOrderPos===================");

                Log.e("liansheng", item.getOrderStatus() + "============mOrderPos===================");
                switch (mOrderPos) {
                    case 0:
                        helper.setGone(R.id.iv_select, true);
                        helper.setGone(R.id.ziti_line_one, true);
                        helper.setGone(R.id.ziti_tihuo_time_linear, true);
                        helper.setGone(R.id.ziti_line_two, true);
                        helper.setGone(R.id.ziti_contact_linear, true);


                        helper.addOnClickListener(R.id.iv_select);
                        if (item.isSlect()) {
                            ((ImageView) helper.getView(R.id.iv_select)).setImageResource(R.mipmap.icon_ziti_selected);
                        } else {
                            ((ImageView) helper.getView(R.id.iv_select)).setImageResource(R.mipmap.icon_ziti_unselected);
                        }
                        helper.addOnClickListener(R.id.ziti_sms_notification);
                        helper.addOnClickListener(R.id.ziti_contact_user);


                        break;

                    case 2:
                        if ("待自提".equals(item.getOrderStatusStr())) {
                            helper.setGone(R.id.iv_select, false);
                            helper.setGone(R.id.ziti_line_one, true);
                            helper.setGone(R.id.ziti_tihuo_time_linear, true);
                            helper.setGone(R.id.ziti_line_two, true);
                            helper.setGone(R.id.ziti_contact_linear, true);


                            helper.addOnClickListener(R.id.iv_select);
                            if (item.isSlect()) {
                                ((ImageView) helper.getView(R.id.iv_select)).setImageResource(R.mipmap.icon_ziti_selected);
                            } else {
                                ((ImageView) helper.getView(R.id.iv_select)).setImageResource(R.mipmap.icon_ziti_unselected);
                            }
                            helper.addOnClickListener(R.id.ziti_sms_notification);
                            helper.addOnClickListener(R.id.ziti_contact_user);

                        } else {

                            helper.setGone(R.id.iv_select, false);
                            helper.setGone(R.id.ziti_line_one, false);
                            helper.setGone(R.id.ziti_tihuo_time_linear, false);
                            helper.setGone(R.id.ziti_line_two, false);
                            helper.setGone(R.id.ziti_contact_linear, false);


                        }


                        break;
                    default:
                        helper.setGone(R.id.iv_select, false);
                        helper.setGone(R.id.ziti_line_one, false);
                        helper.setGone(R.id.ziti_tihuo_time_linear, false);
                        helper.setGone(R.id.ziti_line_two, false);
                        helper.setGone(R.id.ziti_contact_linear, false);
                        break;
                }
                break;
            default:
                helper.setGone(R.id.iv_select, false);
                helper.setGone(R.id.ziti_line_one, false);
                helper.setGone(R.id.ziti_tihuo_time_linear, false);
                helper.setGone(R.id.ziti_line_two, false);
                helper.setGone(R.id.ziti_contact_linear, false);
                break;
        }
        switch (item.getGroupType()) {
            case 0://自提团
                helper.setGone(R.id.tv_name, true);

                break;
            case 1://快递团
                helper.setGone(R.id.tv_name, false);

                break;
            case 2://服务团
                helper.setGone(R.id.tv_name, false);

                break;
        }
        helper.setGone(R.id.tv_order_kind, !StringUtil.isEmpty(item.getGroupTypeStr()));
        helper.setText(R.id.tv_order_kind, item.getGroupTypeStr());
        helper.setText(R.id.tv_order_num, "订单号:" + item.getOrderCode());
        helper.setText(R.id.tv_order_statue, item.getOrderStatusStr());
        ImageLoaderUtil.displayCircleImage(((ImageView) helper.getView(R.id.iv_head)), item.getHeadPicUrl());
        helper.setText(R.id.tv_nick, item.getUserName());
        helper.setText(R.id.tv_name, "提货人:" + item.getGoodReceiverName());
        helper.setText(R.id.tv_order_time, "下单时间:" + item.getOrderCreateTimeStr());

        if (!TextUtils.isEmpty(item.getStartDeliverGoodTime()) & !TextUtils.isEmpty(item.getEndDeliverGoodTime())) {
            helper.setText(R.id.ziti_tihuo_time_tv, DateUtil.formatTime(item.getStartDeliverGoodTime(), "yyyy-MM-dd HH:mm") + " 至 " + DateUtil.formatTime(item.getEndDeliverGoodTime(), "yyyy-MM-dd HH:mm"));
        } else {
            helper.setText(R.id.ziti_tihuo_time_tv, "");
        }
//        if (item.getOrderStatusStr().equals("已签收")||item.getOrderStatusStr().equals("已完成")) {
//            helper.setText(R.id.tv_verification_time,"核销时间：");
//        }


        int size = ScreenUtil.dp2px(5);
        ImageLoaderUtil.displayPartialRoundImage(((ImageView) helper.getView(R.id.iv_order_pic_one)), item.getItems().get(0).getProductPicPath(), new ImageLoaderUtil.PartialRound(size, size, size, size));
        if (item.getItems().size() == 1) {
            helper.setVisible(R.id.ll_good_guige_holder, true);
            helper.setVisible(R.id.iv_order_pic_two, false);
            helper.setVisible(R.id.iv_order_pic_three, false);
            helper.setText(R.id.tv_good_title, item.getItems().get(0).getProductCname());
//            if (TextUtils.isEmpty(item.getItems().get(0).getStandard())) {
            helper.setGone(R.id.tv_guige, false);
//            } else {
//                helper.setGone(R.id.tv_guige, true);
//                helper.setText(R.id.tv_guige, "规格:" + item.getItems().get(0).getStandard());
//            }
        } else {
            helper.setVisible(R.id.ll_good_guige_holder, false);
            helper.setVisible(R.id.iv_order_pic_two, true);
            ImageLoaderUtil.displayPartialRoundImage(((ImageView) helper.getView(R.id.iv_order_pic_two)), item.getItems().get(1).getProductPicPath(), new ImageLoaderUtil.PartialRound(size, size, size, size));
            if (item.getItems().size() == 3) {
                helper.setVisible(R.id.iv_order_pic_three, true);
                ImageLoaderUtil.displayPartialRoundImage(((ImageView) helper.getView(R.id.iv_order_pic_three)), item.getItems().get(2).getProductPicPath(), new ImageLoaderUtil.PartialRound(size, size, size, size));
            } else {
                helper.setVisible(R.id.iv_order_pic_three, false);
            }
        }
        helper.setText(R.id.tv_total_order_num, "共" + (int) item.getOrderProductNum() + "件");
        helper.setText(R.id.tv_money_num, PriceUtils.formatPrice(item.getOrderAmount(), false));
        helper.setText(R.id.tv_yongjin_num, PriceUtils.formatPrice(item.getCaptainAmount(), false));
        helper.addOnClickListener(R.id.card_root);
    }

    public ArrayList<GroupOrderBean.DataBean> getSelectData() {
        ArrayList<GroupOrderBean.DataBean> result = new ArrayList<>();
        List<GroupOrderBean.DataBean> data = getData();
        for (GroupOrderBean.DataBean iten : data) {
            if (iten.isSlect()) {
                result.add(iten);
            }
        }
        return result;
    }


//    public ArrayList<GroupOrderBean.DataBean> getAllData() {
//        ArrayList<GroupOrderBean.DataBean> allResult = new ArrayList<>();
//        List<GroupOrderBean.DataBean> data = getData();
//        for (GroupOrderBean.DataBean iten : data) {
//            allResult.add(iten);
//        }
//        return allResult;
//    }


}

