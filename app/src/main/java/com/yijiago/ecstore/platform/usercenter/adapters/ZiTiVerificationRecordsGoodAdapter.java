package com.yijiago.ecstore.platform.usercenter.adapters;

import android.content.Context;
import android.graphics.Paint;
import android.text.TextUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.myorder.bean.NewVerIficationBean;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.order.myorder.bean.VerificationRecordOrderBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.DisplayUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import com.yijiago.ecstore.utils.ImageLoaderUtil;

/**
 * 创建时间：2021/8/19
 * 作者：张海清
 */
public class ZiTiVerificationRecordsGoodAdapter extends BaseQuickAdapter<NewVerIficationBean, BaseViewHolderExt> {


    private Context context;

    public ZiTiVerificationRecordsGoodAdapter(Context context, @Nullable List<NewVerIficationBean> data) {
        super(R.layout.ziti_verification_records_goods_list, data);
        this.context = context;

    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, NewVerIficationBean item) {

        helper.setText(R.id.tv_time, "核销时间：" + item.getCreateTime());


        RecyclerView recyclerView = helper.getView(R.id.tv_goods_list);

        ZiTiVerificationRecordsGoodItemAdapter ziTiVerificationRecordsGoodItemAdapter = new ZiTiVerificationRecordsGoodItemAdapter(context, null);
        recyclerView.setAdapter(ziTiVerificationRecordsGoodItemAdapter);
        ziTiVerificationRecordsGoodItemAdapter.setNewData(item.getDataItems());


    }


    class ZiTiVerificationRecordsGoodItemAdapter extends BaseQuickAdapter<VerificationRecordOrderBean.Data.DataItem, BaseViewHolderExt> {
        int round;

        public ZiTiVerificationRecordsGoodItemAdapter(Context context, @Nullable List<VerificationRecordOrderBean.Data.DataItem> data) {
            super(R.layout.ziti_verification_records_goods_list_item, data);
            round = DisplayUtil.dip2px(context, 5);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, VerificationRecordOrderBean.Data.DataItem item) {
            helper.setText(R.id.tv_good_title, item.getProductName());

            if (TextUtils.isEmpty(item.getArtNo())) {
                helper.setVisible(R.id.tv_good_bianma, false);
            } else {
                helper.setVisible(R.id.tv_good_bianma, true)
                        .setText(R.id.tv_good_bianma,item.getArtNo());
            }

            helper.setText(R.id.tv_good_number, String.valueOf(item.getVerifyNum()));

            if (TextUtils.isEmpty(item.getStandard())) {
                helper.setVisible(R.id.tv_good_guige, false);
            } else {
                helper.setVisible(R.id.tv_good_guige, true)
                        .setText(R.id.tv_good_guige,item.getStandard());
            }


            //图片设置圆角
            ImageLoaderUtil.displayPartialRoundImage(helper.getView(R.id.iv_cover), item.getProductPicPath(), new ImageLoaderUtil.PartialRound(round, round, round, round));


        }

    }


}



