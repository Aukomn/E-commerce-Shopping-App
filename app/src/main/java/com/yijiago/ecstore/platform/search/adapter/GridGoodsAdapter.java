package com.yijiago.ecstore.platform.search.adapter;

import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.media.MediaMetadataRetriever;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.kk.taurus.playerbase.assist.InterEvent;
import com.kk.taurus.playerbase.assist.OnVideoViewEventHandler;
import com.kk.taurus.playerbase.entity.DataSource;
import com.kk.taurus.playerbase.event.OnPlayerEventListener;
import com.kk.taurus.playerbase.receiver.ReceiverGroup;
import com.kk.taurus.playerbase.widget.BaseVideoView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.helper.IGoodsCallback;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.SpanUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.video.DataInter;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class GridGoodsAdapter extends BaseQuickAdapter<GoodsSearchBean.ProductList, BaseViewHolderExt> {

    private final int itemWidth;
    private IGoodsCallback iGoodsCallback;
    private boolean isVisibleShopName;
    //是否是团长
    boolean isTuanZhang;
    public GridGoodsAdapter(@Nullable @org.jetbrains.annotations.Nullable List<GoodsSearchBean.ProductList> data, int itemWidth) {
        this(data, itemWidth, false);
    }

    public GridGoodsAdapter(@Nullable @org.jetbrains.annotations.Nullable List<GoodsSearchBean.ProductList> data, int itemWidth, boolean isVisibleShopName) {
        super(R.layout.grid_goods_item, data);
        this.itemWidth = itemWidth;
        this.isVisibleShopName = isVisibleShopName;
    }

    public GridGoodsAdapter setGoodsCallback(IGoodsCallback iGoodsCallback) {
        this.iGoodsCallback = iGoodsCallback;
        return this;
    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, GoodsSearchBean.ProductList bean) {
        RelativeLayout itemView = holder.getView(R.id.rl_item);

        if (itemWidth > 0) {
            ViewGroup.LayoutParams layoutParams = itemView.getLayoutParams();
            layoutParams.width = itemWidth;
            itemView.setLayoutParams(layoutParams);

            CardView cardView = holder.getView(R.id.card);
            ViewGroup.LayoutParams params = cardView.getLayoutParams();
            params.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            params.height = itemWidth;
            cardView.setLayoutParams(params);
        }

        ImageView ivCover = holder.getView(R.id.iv_cover);
        BaseVideoView mVideoLy = holder.getView(R.id.ly_player);
        String videoUrl = bean.getVideoUrl();
//        videoUrl = "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1626764621057_72.50205961769782_04ee45cb-dcea-4476-a8fe-c2452ef5ee64.mp4";
        if (!TextUtils.isEmpty(videoUrl)) {
            ivCover.setVisibility(View.GONE);
            mVideoLy.setVisibility(View.VISIBLE);

            final ReceiverGroup receiverGroup = new ReceiverGroup();
            mVideoLy.setReceiverGroup(receiverGroup);
            mVideoLy.setEventHandler(new OnVideoViewEventHandler() {
                @Override
                public void onAssistHandle(BaseVideoView assist, int eventCode, Bundle bundle) {
                    super.onAssistHandle(assist, eventCode, bundle);
                    switch (eventCode) {
                        case InterEvent.CODE_REQUEST_PAUSE:
                            mVideoLy.pause();
                            break;
                        case DataInter.Event.EVENT_CODE_REQUEST_OFF_VOLUME:
                            mVideoLy.setVolume(0f, 0f);
                            break;
                        case DataInter.Event.EVENT_CODE_REQUEST_ON_VOLUME:
                            mVideoLy.setVolume(1f, 1f);
                            break;
                        case DataInter.Event.EVENT_CODE_REQUEST_TOGGLE_SCREEN:
                            //                            mVideoLy.pause();

                            //                            fullScreenPlayer(mVideoLy, uri);
                            break;
                        case DataInter.Event.EVENT_CODE_ERROR_SHOW:
                            mVideoLy.stop();
                            break;
                    }
                }
            });
            mVideoLy.setOnPlayerEventListener((eventCode, bundle) -> {
                switch (eventCode) {
                    case OnPlayerEventListener.PLAYER_EVENT_ON_PLAY_COMPLETE:
                        mVideoLy.rePlay(0);
                        break;
                }
            });
            Observable.just(videoUrl)
                    .map(url -> {
                        HashMap<String, String> headers = new HashMap<>();
                        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
                        mmr.setDataSource(url, headers);
                        String duration = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);

                        return Long.parseLong(duration);
                    })
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(aLong -> {
                    });
            mVideoLy.setDataSource(new DataSource(videoUrl));
            mVideoLy.start();
        } else {
            ivCover.setVisibility(View.VISIBLE);
            mVideoLy.setVisibility(View.GONE);
       // holder.loadGoodsImageWithDefault(R.id.iv_cover, holder.itemView.getContext(), bean.getUrl800x800());

            try {
              //  ImageView imageView = helper.getView(R.id.iv_recommend_goods_picture);
                Glide.with(holder.itemView.getContext()).asBitmap().load(bean.getUrl800x800()).into(new SimpleTarget<Bitmap>() {
                    @Override
                    public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                        int width = resource.getWidth();
                        int height = resource.getHeight();
                        CardView cardView = holder.getView(R.id.card);
                        if (cardView != null) {
                            ViewGroup.LayoutParams params = cardView.getLayoutParams();
                            params.width = itemWidth;
                            //params.height = itemWidth * height / width;
                            //设置为宽高一样
                            params.height = (int) (itemWidth * 0.95);
                            cardView.setLayoutParams(params);
                            resource = zoomImg(resource, params.width, params.height);
                            ivCover.setImageBitmap(resource);
                        }
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }

            }


        TextView tvTitle = holder.getView(R.id.tv_title);
        TextView tvLabel = holder.getView(R.id.tv_lable);
        //商品名称
        //方法一
//        if (bean.getTypeOfOperation() != null) {
//            tvLabel.setVisibility(View.VISIBLE);
//
//            CornerBorderDrawable.setDrawable(tvLabel,
//                    SizeUtil.pxFormDip(3, mContext),
//                    Color.parseColor(bean.getTypeOfOperation().getBgColor()));
//            tvLabel.setTextColor(Color.parseColor(bean.getTypeOfOperation().getFontColor()));
//            tvLabel.setText(bean.getTypeOfOperation().getIconText());
//            tvLabel.post(new Runnable() {
//                @Override
//                public void run() {
//                    int margin = tvLabel.getMeasuredWidth() + ScreenUtil.dp2px(6);
//                    tvTitle.setText(SpannableStringUtil.getSpannableString(margin, bean.getName()));
//                }
//            });
//        } else {
//            tvLabel.setVisibility(View.GONE);
//            tvTitle.setText(bean.getName());
//        }
        boolean showDistance = false;
        //方法二  目前后台标签背景都是同一个色值，测试提bug，就先不取接口的色值
        if (bean.getNewTypeOfOperation() != null && !TextUtils.isEmpty(bean.getNewTypeOfOperation().getIconText())) {
            //设置对应商品名称标签
            Log.e("ccc---", "bgColor:" + bean.getNewTypeOfOperation().getBgColor() + "  tvcolor:" + bean.getNewTypeOfOperation().getFontColor() + "  label:" + bean.getNewTypeOfOperation().getIconText() + "  name:" + bean.getName());
            SpanUtils.setGoodsName1(mContext, tvTitle, bean.getNewTypeOfOperation().getIconText(), bean.getNewTypeOfOperation().getBgColor(), bean.getNewTypeOfOperation().getFontColor(), bean.getName());
            tvLabel.setVisibility(View.GONE);
            if (bean.getNewTypeOfOperation().getOperateType() != null) {
                holder.setGone(R.id.iv_add, bean.getNewTypeOfOperation().getOperateType() != 3);
                showDistance = bean.getNewTypeOfOperation().getOperateType() == 3 /*|| bean.getNewTypeOfOperation().getOperateType() == 0*/;
            }

        } else {
            tvLabel.setVisibility(View.GONE);
            if (!TextUtils.isEmpty(bean.getName())) {
                tvTitle.setText(bean.getName());
            } else {
                tvTitle.setText("");
            }
        }

        holder.setGone(R.id.tv_goods_sub_title, !StringUtil.isEmpty(bean.getSubtitle()))
                .setText(R.id.tv_goods_sub_title, bean.getSubtitle());

        //价格
        if (bean.getPrice() != 0) {
            String price = "¥ " + bean.getPrice();
            SpannableString spanColor = new SpannableString(price);
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(20)), 2, price.indexOf("."), 0);
            holder.setText(R.id.tv_price, spanColor);
        } else {
            holder.setText(R.id.tv_price, "");
        }

        //原价
        TextView originPrice = holder.getView(R.id.tv_origin_price);
        if (bean.getOriginalPrice() > 0 && bean.getOriginalPrice() > bean.getPrice()) {
            holder.setVisible(R.id.tv_origin_price, true);
            //holder.setText(R.id.tv_origin_price, "￥" + bean.getOriginalPrice());
            holder.setTextFormatPriceStrickout(R.id.tv_origin_price, bean.getOriginalPrice());
        } else {
            holder.setVisible(R.id.tv_origin_price, false);
        }

        //休息状态
        holder.setGone(R.id.view_reset, !"1".equals(bean.getStoreStatus()));
        holder.setGone(R.id.tv_reset, !"1".equals(bean.getStoreStatus()));

        //店铺名称
        if (!TextUtils.isEmpty(bean.getStoreName())) {
            holder.setText(R.id.tv_shop_name, bean.getStoreName());
            holder.setText(R.id.tv_daojia_shop_name, bean.getStoreName());
        } else {
            holder.setText(R.id.tv_shop_name, "");
            holder.setText(R.id.tv_daojia_shop_name, "");
        }
        holder.setVisible(R.id.tv_shop_name, !TextUtils.isEmpty(bean.getStoreName()));
        holder.setVisible(R.id.tv_daojia_shop_name, !TextUtils.isEmpty(bean.getStoreName()));

        holder.setText(R.id.tv_qisong, "起送 ¥" + bean.getMinPrice());

        //商品是否充足
        holder.setVisible(R.id.ll_over, bean.getStockNum() <= 0);
        if (bean.getStockNum() <= 0) {
            holder.setGone(R.id.iv_add, true);
        }


        //距离
        if (showDistance) {
            String dis = getDistance(holder, bean);
            holder.setText(R.id.tv_top_distance, dis);
            holder.setVisible(R.id.tv_top_distance, !TextUtils.isEmpty(dis));

        } else {
            if (bean.getNewTypeOfOperation() != null && bean.getNewTypeOfOperation().getOperateType() != null) {
                if (bean.getNewTypeOfOperation().getOperateType() == 0) {
                    String dis = getDistance(holder, bean);
                    holder.setText(R.id.tv_distance, dis);
                    holder.setVisible(R.id.tv_distance, !TextUtils.isEmpty(dis));
                }
            }
            holder.setVisible(R.id.tv_top_distance, false);
        }

        //联盛团
//        holder.setVisible(R.id.iv_type, bean.isLianSheng());


        TextView iv_recommend_goods_picture_button = holder.getView(R.id.iv_recommend_goods_picture_button);
        FrameLayout iv_recommend_goods_fragment = holder.getView(R.id.iv_recommend_goods_fragment);
        TextView shareTitle = holder.getView(R.id.tv_share_title);
        TextView sharePrice = holder.getView(R.id.tv_share_price);
        RelativeLayout share_price_linear = holder.getView(R.id.tv_share_linear);
        ImageView iv_recommend_goods_fragment_image=holder.getView(R.id.iv_recommend_goods_fragment_image);

        /*if (bean.isLianSheng()) {
            iv_recommend_goods_picture_button.setBackgroundResource(R.mipmap.liansheng_gorup_border_botton_new);
            iv_recommend_goods_fragment_image.setBackgroundResource(R.drawable.bg_ff4050_kill_group_bg);
            iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
            iv_recommend_goods_fragment_image.setVisibility(View.VISIBLE);
            share_price_linear.setVisibility(View.VISIBLE);
            //shareTitle.setText("团购价 ¥");
            sharePrice.setText(PriceUtils.zHuan2(bean.getPrice()));

        } else if (bean.isMiaoSha()) {

            iv_recommend_goods_picture_button.setBackgroundResource(R.mipmap.seconds_kill_border_botton);
            iv_recommend_goods_fragment_image.setBackgroundResource(R.drawable.bg_ff4050_kill_group_bg);
            iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
            iv_recommend_goods_fragment_image.setVisibility(View.VISIBLE);
            share_price_linear.setVisibility(View.VISIBLE);
            share_price_linear.setVisibility(View.VISIBLE);
            shareTitle.setText("秒杀价 ¥");

            sharePrice.setText(StringUtil.getPrice(bean.getPrice()));

        } else {
            iv_recommend_goods_fragment_image.setBackgroundResource(R.color.transparent);
            iv_recommend_goods_fragment_image.setVisibility(View.GONE);
            iv_recommend_goods_picture_button.setVisibility(View.GONE);
            share_price_linear.setVisibility(View.GONE);
        }*/

        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        if (!StringUtil.isEmpty(tuanZhangId)) {
            isTuanZhang = true;
        } else {
            isTuanZhang = false;
        }

        /*LinearLayout ly_share_view=holder.getView(R.id.ly_share_view);
        if (isTuanZhang && bean.isLianSheng()){
            ly_share_view.setVisibility(View.VISIBLE);
        }else {
            ly_share_view.setVisibility(View.GONE);
        }*/

        /*LinearLayout ll_top_bg=holder.getView(R.id.ll_top_bg);
        if(bean.getCommissionAmount() > 0 && bean.getSelfCommissionAmount() > 0){
            ll_top_bg.setBackgroundResource(R.mipmap.two_columns_top_bg);
            ll_top_bg.setVisibility(View.VISIBLE);
            holder.setText(R.id.tv_share_price_new, "分享赚"+bean.getCommissionAmount()+"元")
                    .setText(R.id.tv_self_purchase_price_new, "自购省"+bean.getSelfCommissionAmount()+"元")
                    .setGone(R.id.tv_share_price_new, true)
                    .setGone(R.id.tv_self_purchase_price_new, true);
        } else if (bean.getCommissionAmount() > 0 && bean.getSelfCommissionAmount() == 0){
            ll_top_bg.setBackgroundResource(R.mipmap.two_columns_top_bg_1);
            ll_top_bg.setVisibility(View.VISIBLE);
            holder.setText(R.id.tv_share_price_new, "分享赚"+bean.getCommissionAmount()+"元")
                    .setGone(R.id.tv_share_price_new, true)
                    .setGone(R.id.tv_self_purchase_price_new, false);
        } else if (bean.getCommissionAmount() == 0 && bean.getSelfCommissionAmount() > 0){
            ll_top_bg.setBackgroundResource(R.mipmap.two_columns_top_bg_2);
            ll_top_bg.setVisibility(View.VISIBLE);
            holder.setText(R.id.tv_self_purchase_price_new, "自购省"+bean.getSelfCommissionAmount()+"元")
                    .setGone(R.id.tv_self_purchase_price_new, true)
                    .setGone(R.id.tv_share_price_new, false);
        } else {
            ll_top_bg.setVisibility(View.GONE);
        }*/

        LinearLayout ly_share_view_big_left=holder.getView(R.id.ly_share_view_big_left);
        if(bean.getCommissionAmount() > 0 && isTuanZhang){
            ly_share_view_big_left.setVisibility(View.VISIBLE);
            holder.setText(R.id.tv_big_left, ""+bean.getCommissionAmount());
        } else {
            ly_share_view_big_left.setVisibility(View.GONE);
        }

        /*holder.setGone(R.id.tv_share_new, isTuanZhang && !bean.isLianSheng() && bean.getCommissionAmount() != 0)
                .setText(R.id.tv_share_new, "分享赚" + PriceUtils.zHuan2(bean.getCommissionAmount())+"元");*/

       // holder.setGone(R.id.ly_share_view, isTuanZhang && bean.isLianSheng());
        Log.e("szfdzf", "getSharePrice:" + bean.getSharePrice());
        /*holder.setText(R.id.tv_left, "分享赚" + PriceUtils.zHuan2(bean.getAmount())+"元");*/


        //                    else if(){
//
//                        iv_recommend_goods_picture_button.setBackgroundResource(R.mipmap.seconds_kill_border_botton);
//                        iv_recommend_goods_fragment.setBackgroundResource(R.drawable.bg_ff4050_kill_group_bg);
//                        iv_recommend_goods_picture_button.setVisibility(View.VISIBLE);
//                        share_price_linear.setVisibility(View.VISIBLE);
//                        shareTitle.setText("秒杀价 ¥");
//                        sharePrice.setText(StringUtil.getPrice(item.getPlist().getAvailablePrice()));
//
//
//                    }


        //秒杀
//        holder.setVisible(R.id.ll_miaosha, bean.isMiaoSha());
        if (bean.isMiaoSha()) {
            Log.e("szfdzf", "miaosha");
            TimerWidget view = holder.getView(R.id.ly_active_timer);
            long currentTimeMillis = System.currentTimeMillis();
            if (currentTimeMillis >= bean.getEndTime()) {
                holder.setGone(R.id.ll_miaosha, false);
                holder.setGone(R.id.iv_miaosha, false);
            } else {
                Log.e("szfdzf", "miaosha111");
                holder.setGone(R.id.ll_miaosha, true);
                holder.setGone(R.id.iv_miaosha, true);
                long start = Math.max(currentTimeMillis, bean.getStartTime());
                long gap = bean.getEndTime() - start;
                Log.e("szfdzf", "miaosha gap:" + gap);
                view.stop();
                view.start(gap);
                view.dynamicShow(new TimerWidget.DynamicConfig.Builder()
//                        .setShowDay(bean.countdownTime > 24 * 60 * 60 * 1000)
                        .setShowDay(false)
                        .setShowHour(true)
                        .setShowSecond(true)
                        .setShowMinute(true)
                        .build());
//            view.setOnCountdownEndListener(cv -> {
//                Timber.i("活动结束了");
//                if (callback != null)callback.refreshPage();
//            });
            }
        } else {
            holder.setGone(R.id.ll_miaosha, false);
            holder.setGone(R.id.iv_miaosha, false);
        }


        //距离
//        holder.setText(R.id.tv_distance,"距离"+bean.getDistance());
//        holder.setVisible(R.id.tv_distance,!TextUtils.isEmpty(bean.getDistance()));

        if (isVisibleShopName) {
            holder.setVisible(R.id.view_line, false);
            holder.setGone(R.id.ll_shop_name, false);
            holder.setGone(R.id.ll_daojia_shop, false);
        } else {
            holder.setVisible(R.id.view_line, true);

            if (bean.getNewTypeOfOperation() != null && bean.getNewTypeOfOperation().getOperateType() != null) {
                if (bean.getNewTypeOfOperation().getOperateType() == 0) {
                    holder.setGone(R.id.ll_shop_name, false);
                    holder.setGone(R.id.ll_daojia_shop, true);
                    holder.loadImage(R.id.iv_daojia_shop_cover, holder.itemView.getContext(), bean.getLogoUrl());
                    holder.setGone(R.id.iv_daojia_shop_cover, !TextUtils.isEmpty(bean.getLogoUrl()));
                } else {
                    holder.setGone(R.id.ll_shop_name, true);
                    holder.setGone(R.id.ll_daojia_shop, false);
                    holder.loadImage(R.id.iv_shop_cover, holder.itemView.getContext(), bean.getLogoUrl());
                    holder.setGone(R.id.iv_shop_cover, !TextUtils.isEmpty(bean.getLogoUrl()));
                }
            }

        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (iGoodsCallback != null) {
                    if (bean.getNewTypeOfOperation() != null) {
                        if (bean.getNewTypeOfOperation().getOperateType() != null) {
                            if (bean.getNewTypeOfOperation().getOperateType() == 0) {
                                iGoodsCallback.goToShopDetail(bean);
                            } else {
                                iGoodsCallback.goToGoodsDetail(bean);
                            }
                        }
                    }
                }
            }
        });

        holder.getView(R.id.iv_add).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (iGoodsCallback != null) iGoodsCallback.addAndGoToGoodsDetail(bean);
            }
        });

        holder.getView(R.id.ll_shop_name).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (iGoodsCallback != null) iGoodsCallback.goToShopDetail(bean);
            }
        });
        holder.getView(R.id.ll_daojia_shop).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (iGoodsCallback != null) iGoodsCallback.goToShopDetail(bean);
            }
        });


        //标签
        RecyclerView recyclerView = holder.getView(R.id.rv_cv);
        if (bean.getPromotionIcon() != null && !bean.getPromotionIcon().isEmpty()) {
            List<PromotionIcon> tempList = new ArrayList<>();
            //表格视图 只取一个
            for (PromotionIcon icon : bean.getPromotionIcon()) {
                if (!"联盛团".equals(icon.getIconText()) && !"秒杀".equals(icon.getIconText())) {
                    tempList.add(icon);
                }
            }
            if (tempList.size() > 0) {
                recyclerView.setVisibility(View.VISIBLE);
                CouponViewAdapter adapter = new CouponViewAdapter(tempList);
                recyclerView.setLayoutManager(new FlexboxLayoutManager(mContext, FlexDirection.ROW, FlexWrap.WRAP));
                recyclerView.setAdapter(adapter);
            } else {
                recyclerView.setVisibility(View.GONE);
            }
        } else {
            recyclerView.setVisibility(View.GONE);
        }
    }

    @NotNull
    private String getDistance(@NotNull BaseViewHolderExt holder, GoodsSearchBean.ProductList bean) {
        double distance = 0;
        String dis = "距离 " + bean.getDistance() + "km";
        try {
            if (!TextUtils.isEmpty(bean.getDistance())) {
                distance = Double.parseDouble(bean.getDistance());
                holder.setVisible(R.id.tv_top_distance, true);
            } else {
                holder.setVisible(R.id.tv_top_distance, false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (distance <= 1000) {
            dis = "距离 " + distance + "m";
        } else {
            dis = "距离 " + (distance / 1000) + "km";
        }
        return dis;
    }

    @NotNull
    private String getDistance2(@NotNull BaseViewHolderExt holder, GoodsSearchBean.ProductList bean) {
        double distance = 0;
        String dis = "距离 " + bean.getDistance() + "km";
        try {
            if (!TextUtils.isEmpty(bean.getDistance())) {
                distance = Double.parseDouble(bean.getDistance());
                holder.setVisible(R.id.tv_top_distance, true);
            } else {
                holder.setVisible(R.id.tv_top_distance, false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (distance >= 1) {
            dis = distance + "km";
        } else {
            dis = (distance * 1000) + "m";
        }
        return dis;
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
}
