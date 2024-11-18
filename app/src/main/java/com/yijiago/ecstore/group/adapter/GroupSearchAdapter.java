package com.yijiago.ecstore.group.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.Typeface;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.group.bean.GroupSearchListBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.home.selectcity.utils.ScreenUtils;
import com.yijiago.ecstore.platform.search.helper.LabelHelper;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: GroupHomeAdapter
 * Description: 联盛团适配器
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.group.adapter
 * @date 2021/7/24 10:23 PM
 */
public class GroupSearchAdapter extends BaseQuickAdapter<GroupSearchListBean, BaseViewHolderExt> {

    private Context mContext;

    /**
     * 1.正在开团 0：预计开团
     */
    private int mStatus;
    private String tuanZhangId;

    public GroupSearchAdapter(Context context, @Nullable List<GroupSearchListBean> data, int status) {
        super(R.layout.group_home_goods_item, data);
        this.mContext = context;
        this.mStatus = status;
        tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void convert(@NonNull BaseViewHolderExt holder, GroupSearchListBean item) {
        getPriceStockList(holder, item);
    }

    public void setMultiItem(BaseViewHolderExt holder, GroupSearchListBean item) {
        TagTextView tagTextView = holder.getView(R.id.title);
        tagTextView.setText(item.getTitle());
//        tagTextView.setContentAndTag(item.getTitle(), item.getGroupTypeStr(), LabelHelper.getRes(item.getGroupTypeStr()));
        RecyclerView recyclerView = holder.getView(R.id.rv_recommendation_goods_item);
        ImageView iv_show_case = holder.getView(R.id.iv_show_case);
        CardView cv_sing_large_bg = holder.getView(R.id.cv_sing_large_bg);
        if(StringUtil.isEmpty(item.getExtField3())){
            recyclerView.setVisibility(View.VISIBLE);
            iv_show_case.setVisibility(View.GONE);
            cv_sing_large_bg.setVisibility(View.GONE);
        }else {
            recyclerView.setVisibility(View.GONE);
            iv_show_case.setVisibility(View.VISIBLE);
            cv_sing_large_bg.setVisibility(View.VISIBLE);
            //holder.loadImage(R.id.iv_show_case, mContext, item.getExtField3());
            RoundedCorners roundedCorners = new RoundedCorners(8);//圆角为5
            RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
            int itemWidth = ScreenUtils.getScreenWidth();
            Glide.with(mContext).asBitmap().apply(options).load(item.getExtField3()).into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                    int width = resource.getWidth();
                    int height = resource.getHeight();
                    CardView cardView = holder.getView(R.id.cv_sing_large_bg);
                    if (cardView != null) {
                        ViewGroup.LayoutParams params = cardView.getLayoutParams();
                        params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                        params.height = itemWidth * height / width;
                        cardView.setLayoutParams(params);
                        resource = zoomImg(resource, itemWidth, params.height);
                        iv_show_case.setImageBitmap(resource);
                    }
                }
            });
        }
//        recyclerView.addItemDecoration(new VerticalDividerItemDecoration.Builder(mContext)
//                .colorResId(R.color.color_white)
//                .sizeResId(R.dimen.dp_8)
//                .showLastDivider()
//                .build());
        //1.正在开团 0：预计开团
        if (mStatus == 1) {
            holder.setVisible(R.id.ll_start_group_time, false);
            holder.setVisible(R.id.ll_surplus_time, true);
            TimerWidget mActiveTimerLy = holder.getView(R.id.ly_active_timer);
            final long countdownTime = item.getEndTimeLong() - System.currentTimeMillis();
            mActiveTimerLy.start(countdownTime);
            mActiveTimerLy.dynamicShow(new TimerWidget.DynamicConfig.Builder()
                    .setShowDay(countdownTime > 24 * 60 * 60 * 1000)
                    .setShowHour(true)
                    .setShowSecond(true)
                    .setShowMinute(true)
                    .build());
            mActiveTimerLy.setOnCountdownEndListener(cv -> {
                Timber.i("活动结束了");
            });
        } else {
            holder.setVisible(R.id.ll_start_group_time, true);
            holder.setVisible(R.id.ll_surplus_time, false);
            holder.setText(R.id.tv_start_time, DateUtil.getTime(item.getStartTimeLong(), 2) + "开团");
        }
        ImageView iv_title_icon = holder.getView(R.id.iv_title_icon);
        ImageView iv_tuan_type = holder.getView(R.id.iv_tuan_type);
        //0：自提团  1：快递团 2：服务团
        if (item.getGroupType() == 0) {
            iv_title_icon.setImageResource(R.mipmap.group_zi_ti_icon);
            iv_tuan_type.setImageResource(R.mipmap.group_zi_ti_icon2);
            String time = String.format("提货时间：%s-%s", DateUtil.getTime(item.getStartDeliveryOrPickUpTimeLong(), 19),
                    DateUtil.getTime(item.getEndDeliveryOrPickUpTimeLong(), 19));
            holder.setText(R.id.tv_delivery_pick_time, time);
            holder.setVisible(R.id.tv_delivery_pick_time, true);
        } else if (item.getGroupType() == 1) {
            iv_title_icon.setImageResource(R.mipmap.group_shang_icon);
            iv_tuan_type.setImageResource(R.mipmap.group_kuai_di_icon);
            String time = String.format("发货时间：%s-%s", DateUtil.getTime(item.getStartDeliveryOrPickUpTimeLong(), 10),
                    DateUtil.getTime(item.getEndDeliveryOrPickUpTimeLong(), 10));
            holder.setText(R.id.tv_delivery_pick_time, time);
            holder.setVisible(R.id.tv_delivery_pick_time, true);
        } else {
            iv_title_icon.setImageResource(R.mipmap.group_sheng_icon);
            iv_tuan_type.setImageResource(R.mipmap.group_sheng_huo_icon);
            holder.setGone(R.id.tv_delivery_pick_time, false);
        }
        holder.addOnClickListener(R.id.ll_share);
        holder.setGone(R.id.ll_share, false);

        recyclerView.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
        BaseQuickAdapter mAdapter = new BaseQuickAdapter<GroupSearchListBean.ViewProductsEntity, BaseViewHolderExt>(
                R.layout.fragment_new_home_lianshen_list_item_item, item.getMpInfoList()) {
            @Override
            protected void convert(@NonNull BaseViewHolderExt helper, GroupSearchListBean.ViewProductsEntity item) {
                helper.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getPicUrl());
                helper.setText(R.id.tv_recommend_goods_price, getPrice("¥" + PriceUtils.zHuan2String(item.getPrice())));
                helper.setText(R.id.tv_goods_price, getPriceSpan("¥"+ PriceUtils.zHuan2String(item.getPrice())));
                //helper.setTextFormatPriceStrickout(R.id.tv_recommend_goods_original_price, item.getOrgPrice());
                helper.setGone(R.id.tv_recommend_goods_original_price, false);
                if (!StringUtil.isEmpty(tuanZhangId)) {
                    //团长身份
                    helper.setText(R.id.tv_share_new, String.format("分享赚%s元", item.getCaptainCommission()));
                    helper.setVisible(R.id.tv_share_new, item.getCaptainCommission() > 0);
                } else {
                    //非团长身份
                    helper.setVisible(R.id.tv_share_new, false);
                }
                if (item.getStockNum() == 0) {
                    helper.setGone(R.id.ll_shop_sell_out, true);
                } else {
                    helper.setGone(R.id.ll_shop_sell_out, false);
                }
            }
        };
        recyclerView.setAdapter(mAdapter);

        //内层商品view的点击
        mAdapter.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (item != null && goodsOnClickListener != null) {
                    goodsOnClickListener.onClick(item);
                }
            }
        });

        //外层view的点击
        holder.getView(R.id.ly_item).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (item != null && goodsOnClickListener != null) {
                    goodsOnClickListener.onClick(item);
                }
            }
        });
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(price.contains(".")){
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }

    //获取价格
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(BaseViewHolderExt helper, GroupSearchListBean item) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        List<GroupSearchListBean.ViewProductsEntity> mpInfoList = item.getMpInfoList();
        for (GroupSearchListBean.ViewProductsEntity obj : mpInfoList) {
            goodsIdList.add(obj.getId() + "");
        }
        String goodsId = String.join(",", goodsIdList);

        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList(goodsId, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GroupSearchListBean.ViewProductsEntity obj : mpInfoList) {
                        for (DetailPriceBean.Plist plist : result.getPlist()) {
                            if (obj.getId() == plist.getMpId()) {
                                obj.setStockNum(plist.getStockNum());
                                if (plist.getPromotionIcon() != null) {
                                    for (PromotionIcon icon : plist.getPromotionIcon()) {
                                        if (icon.getPromotionType() == 2900) {
                                            obj.setCaptainCommission(icon.getCaptainCommission());
                                        }
                                    }
                                }
                            }
                        }
                    }
                    setMultiItem(helper, item);
                }, throwable -> {

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private GoodsOnClickListener goodsOnClickListener;

    public void setGoodsOnClickListener(GoodsOnClickListener listener) {
        this.goodsOnClickListener = listener;
    }

    public interface GoodsOnClickListener {
        void onClick(GroupSearchListBean bean);
    }

    //改变bitmap尺寸的方法
    public static Bitmap zoomImg(Bitmap bm, int newWidth, int newHeight) {
        // 获得图片的宽高
        int width = bm.getWidth();
        int height = bm.getHeight();
        // 计算缩放比例
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        // 取得想要缩放的matrix参数
        Matrix matrix = new Matrix();
        matrix.postScale(scaleWidth, scaleHeight);
        // 得到新的图片
        Bitmap newbm = Bitmap.createBitmap(bm, 0, 0, width, height, matrix, true);
        return newbm;
    }

    private SpannableString getPriceSpan(String price) {
        SpannableString spanColor = new SpannableString(price);
        if(!StringUtil.isEmpty(price)){
            StyleSpan boldSpan = new StyleSpan(Typeface.BOLD);//粗体
            spanColor.setSpan(boldSpan, 0, price.length(), Spanned.SPAN_INCLUSIVE_INCLUSIVE);
            double dPrice = Double.parseDouble(price.replace("¥",""));
            if(price.contains(".")){
                if(dPrice > 0 && dPrice < 100){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(12)), price.indexOf(".") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(12)), 0, 1, 0);
                } else if (dPrice >= 100 && dPrice < 1000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(16)), price.indexOf("¥") + 1, price.indexOf("."), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), price.indexOf(".") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), 0, 1, 0);
                } else if (dPrice >= 1000 && dPrice < 10000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(14)), price.indexOf("¥") + 1, price.indexOf("."), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), price.indexOf(".") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), 0, 1, 0);
                } else if (dPrice >= 10000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), price.indexOf("¥") + 1, price.indexOf("."), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(8)), price.indexOf(".") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(8)), 0, 1, 0);
                }
            }else {
                if(dPrice > 0 && dPrice < 100){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(12)), 0, 1, 0);
                } else if (dPrice >= 100 && dPrice < 1000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(16)), price.indexOf("¥") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), 0, 1, 0);
                } else if (dPrice >= 1000 && dPrice < 10000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(14)), price.indexOf("¥") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), 0, 1, 0);
                } else if (dPrice >= 10000){
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(10)), price.indexOf("¥") + 1, price.length(), 0);
                    spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(8)), 0, 1, 0);
                }
            }
        }
        return spanColor;
    }
}
