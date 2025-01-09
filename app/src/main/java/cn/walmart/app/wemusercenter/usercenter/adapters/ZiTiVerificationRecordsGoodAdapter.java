package cn.walmart.app.wemusercenter.usercenter.adapters;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.wemorder.allorder.bean.NewVerIficationBean;
import cn.walmart.app.wemorder.allorder.bean.VerificationRecordOrderBean;
import cn.walmart.app.wemhome.selectcity.utils.DisplayUtil;
import cn.walmart.app.wemutil.ImageLoaderUtil;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

import java.util.List;

/**
 * 创建时间：2021/8/19
 * 作者：张海清
 */
public class ZiTiVerificationRecordsGoodAdapter extends BaseQuickAdapter<NewVerIficationBean, BaseViewHolderExt> {


    private final Context context;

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



