package cn.walmart.app.platform.home.adapter;

import static cn.walmart.app.utils.AppCommonValueUtils.setTextPriceNoUnit;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.SpannableStringBuilder;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.LoginActivity;
import cn.walmart.app.login.fragment.LoginBaseActivity;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.bean.PriceNewBean;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.home.widget.WidgetsGoodsCommonsHelper;
import cn.walmart.app.utils.AppCommonValueUtils;
import cn.walmart.app.utils.BitmapUtils;
import cn.walmart.app.utils.OtfUtil;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.CenteredImageSpan;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

public class GoodsListTwoAdapter extends BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> {
    private final BaseFragment mFragment;
    private int itemRadius;
    private int picRadius;
    private String addButtonColor;
    private boolean textIsBold;//文本样式 是否加粗
    private int textSize;//文字大小

    public GoodsListTwoAdapter(BaseFragment mFragment) {
        super(R.layout.item_goods_list_two);
        this.mFragment = mFragment;
    }

    public void setItemStyle(int itemRadius, int picRadius, String addButtonColor, boolean textIsBold, int textSize) {
        this.itemRadius = itemRadius;
        this.picRadius = picRadius;
        this.addButtonColor = addButtonColor;
        this.textIsBold = textIsBold;
        this.textSize = textSize;
    }


    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, GoodModuleDataBean.ListObj item) {
        boolean hasGoodsNameTag = false;
        //  减去左右两边边距及itemDecepetion设置的间距
//                    int itemWidth = (screenWidth - DisplayUtil.dip2px(mContext,24)) / 2 ;
//                    LogUtils.d(TAG,"homepage CardView itemWidth=="+itemWidth);
        int screenWidth = ScreenUtils.getScreenWidthNew();
        int itemWidth = (screenWidth - DisplayUtil.dip2px(mContext, 24)) / 2;
        ImageView imageView = helper.getView(R.id.iv_recommend_goods_picture);
        RelativeLayout rlAdd =   helper.getView(R.id.rlAdd);
        try {
            Glide.with(mContext).asBitmap().load(item.getPicUrl())
                    .placeholder(R.drawable.image_product_placeholder).into(new SimpleTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            int width = resource.getWidth();
                            int height = resource.getHeight();
                            CardView cardView = helper.getView(R.id.card);
                            if (cardView != null) {
                                ViewGroup.LayoutParams params = cardView.getLayoutParams();
                                params.width = itemWidth;
                                params.height = (int) (((float) itemWidth) / width * height);
                                cardView.setLayoutParams(params);
                                resource = BitmapUtils.zoomImg(resource, params.width, params.height);
                                if (picRadius > 0){
                                    RequestOptions options = new RequestOptions().transform(new RoundedCorners(picRadius));
                                    Glide.with(imageView).applyDefaultRequestOptions(options).load(resource).into(imageView);
                                }else {
                                    Glide.with(imageView).load(resource).into(imageView);
                                }

                            }
                        }
                    });

            //促销id
            ImageView ivSendType = helper.getView(R.id.iv_send_type);
            int resId = AppCommonValueUtils.getResID(item.getDeliveryType());
            if (resId != -1) {
                ivSendType.setImageResource(resId);
                ivSendType.setVisibility(View.VISIBLE);
            } else {
                ivSendType.setVisibility(View.GONE);
            }
            //促销券
            if (item.getPricedData() != null && item.getPricedData().getCouponTagList() != null && !item.getPricedData().getCouponTagList().isEmpty()) {
                PriceNewBean.Data.CouponTag couponTAGItem = item.getPricedData().getCouponTagList().get(0);
                if (couponTAGItem.getType() == 3500 || couponTAGItem.getType() == 4600) {//  4600和3500是优惠券
                    if (couponTAGItem.getIsInterestCard() == 1) {  //  省钱卡优惠券
                        helper.setGone(R.id.ll_coupon_save, true);
                        helper.setGone(R.id.ll_coupon_common, false);
                        helper.setText(R.id.tv_coupon_save_discout_info, couponTAGItem.getTagDesc());
                    } else {  //  普通优惠券
                        helper.setGone(R.id.ll_coupon_common, true);
                        helper.setGone(R.id.ll_coupon_save, false);
                        helper.setText(R.id.tv_coupon_common_discout_info, couponTAGItem.getTagDesc());
                    }
                } else {  // 其余促销券
                    helper.setGone(R.id.ll_coupon_common, true);
                    helper.setGone(R.id.ll_coupon_save, false);
                    helper.setGone(R.id.tv_coupon_common_pre_tag, false);
                    helper.setText(R.id.tv_coupon_common_discout_info, couponTAGItem.getTagDesc());
                }
            } else {
                helper.setGone(R.id.ll_coupon_save, false);
                helper.setGone(R.id.ll_coupon_common, false);
            }
            //加车按钮
            if (null != item.getPricedData() && 0 > item.getPricedData().getStockNum()) {
                helper.getView(R.id.rlAdd).setEnabled(false);
                helper.getView(R.id.rlAdd).setAlpha(0.4f);
                imageView.setAlpha(0.6f);
                helper.getView(R.id.tv_failure_state).setVisibility(View.VISIBLE);
            }else {
                helper.getView(R.id.rlAdd).setEnabled(true);
                helper.getView(R.id.rlAdd).setAlpha(1f);
                imageView.setAlpha(1f);
                helper.getView(R.id.tv_failure_state).setVisibility(View.GONE);
            }
            ImageView ivAddCart = helper.getView(R.id.ivAddBack);
            if (addButtonColor!= null && !addButtonColor.isEmpty()){
                ivAddCart.setColorFilter(Color.parseColor(addButtonColor), PorterDuff.Mode.SRC_IN);
            }

            // scipt 角标图片
            List<GoodModuleDataBean.ListObj.ScriptBean> scriptBeans = item.getScripts();
            if (scriptBeans != null && !scriptBeans.isEmpty()) {
                for (GoodModuleDataBean.ListObj.ScriptBean beans : scriptBeans) {
                    ImageView ivLeftTop = helper.getView(R.id.left_top_icon);
                    if (beans.getDisplayType() == 1) {  //  左上
                        if (!StringUtil.isEmpty(beans.getScriptIconUrl())) {
                            ivLeftTop.setVisibility(View.VISIBLE);
                            Glide.with(mContext).load(beans.getScriptIconUrl()).into(ivLeftTop);
                        } else {
                            ivLeftTop.setVisibility(View.GONE);
                        }
                    } else if (beans.getDisplayType() == 2) {  //  右上
                        ImageView ivRightTop = helper.getView(R.id.right_top_icon);
                        if (!StringUtil.isEmpty(beans.getScriptIconUrl())) {
                            Glide.with(mContext).load(beans.getScriptIconUrl()).into(ivRightTop);
                            ivRightTop.setVisibility(View.VISIBLE);
                        } else {
                            ivRightTop.setVisibility(View.GONE);
                        }
                    } else if (beans.getDisplayType() == 3) {   //  商品名称前
                        if (!StringUtil.isEmpty(beans.getScriptIconUrl())) {
                            hasGoodsNameTag = true;

                            SpannableStringBuilder spannableString1 = new SpannableStringBuilder("");
                            TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
                            // 使用Glide加载网络图片，并在加载成功后创建ImageSpan
                            Glide.with(mContext)
                                    .asBitmap()
                                    .load(beans.getScriptIconUrl())
                                    .into(new CustomTarget<Bitmap>() {
                                        @Override
                                        public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                            BitmapDrawable drawable = new BitmapDrawable(mContext.getResources(), resource);
                                            drawable.setBounds(0, 0, ScreenUtil.dp2px(drawable.getMinimumWidth()), ScreenUtil.dp2px(15f));
                                            CenteredImageSpan centeredImageSpan = new CenteredImageSpan(drawable);
                                            spannableString1.append(" ");  // 添加一个空格占位，便于图片显示位置调整
                                            spannableString1.setSpan(centeredImageSpan, spannableString1.length() - 1, spannableString1.length(), 0);
                                            spannableString1.append(item.getMpName());
                                            tv_recommend_goods_description.setText(spannableString1);
                                        }

                                        @Override
                                        public void onLoadCleared(@Nullable Drawable placeholder) {
                                        }
                                    });
                        }
                    } else if (beans.getDisplayType() == 4) {   //  价格区
                        ImageView priceTag = helper.getView(R.id.iv_icon_price);
                        if (!StringUtil.isEmpty(beans.getScriptIconUrl())) {
                            priceTag.setVisibility(View.VISIBLE);
                            Glide.with(mContext).load(beans.getScriptIconUrl()).into(priceTag);
                        } else {
                            priceTag.setVisibility(View.GONE);
                        }
                    }
                }
            }

            //  如果商品名字前不带 tag标签
            if (!hasGoodsNameTag) {
                TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
                tv_recommend_goods_description.setText(item.getMpName());
            }
            //  计算出展示价格
            double realPrice = 0;
            if (item.getPricedData()!= null){
                realPrice = AppCommonValueUtils.getRealPirce(item.getPricedData().getSalePriceWithTax(), item.getPricedData().getMemberPrice(),
                        item.getPricedData().getHermesPrice());
            }else {
                if(null != item.getPrice()){
                    if(!"".equals(item.getPrice())){
                        realPrice = Double.parseDouble(item.getPrice());
                    }
                }
            }

            //加车数量
            TextView tv_goods_count = helper.getView(R.id.tv_goods_count);
            if (item.getQuantityInCart() > 0) {
                int count = item.getQuantityInCart();
                if (count > 99) {
                    tv_goods_count.setText("99+");
                    tv_goods_count.setVisibility(View.VISIBLE);
                } else if (count > 0){
                    tv_goods_count.setText(String.valueOf(count));
                    tv_goods_count.setVisibility(View.VISIBLE);
                }else {
                    tv_goods_count.setVisibility(View.GONE);
                }
            } else {
                tv_goods_count.setVisibility(View.GONE);
            }
            //价格
            TextView tvPrice = helper.getView(R.id.tv_recommend_goods_price);
            tvPrice.setTypeface(OtfUtil.getBogleBold());
            /*if (textIsBold){
                tvPrice.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
            }else {
                tvPrice.setTypeface(Typeface.DEFAULT);
            }*/

            /*if (textSize>0){
                tvPrice.setTextSize(ScreenUtil.px2dp(textSize));
            }*/
            setTextPriceNoUnit(mContext,tvPrice,realPrice,18,13);
            //划线价
            TextView tvPrice2 = helper.getView(R.id.tv_price2);
            if (item.getStrikeThroughPrice() != null && !item.getStrikeThroughPrice().isEmpty()){
                tvPrice2.setVisibility(View.VISIBLE);
                tvPrice2.setText(item.getStrikeThroughPrice());
            }else {
                tvPrice2.setVisibility(View.GONE);
            }
            tvPrice2.setPaintFlags(tvPrice2.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

            helper .setGone(R.id.tv_goods_sub_title, !StringUtil.isEmpty(item.getSubtitle()))
                    .setText(R.id.tv_goods_sub_title, item.getSubtitle())  //  卖点信息
                    .setGone(R.id.tv_goods_unit, !StringUtil.isEmpty(item.getPricedData().getUnit()))
                    .setText(R.id.tv_goods_unit, "/" + item.getPricedData().getUnit()) //  销售单位
                    .setOnClickListener(R.id.rl_top_view, v -> {
                        WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                        widgetsGoodsCommonsHelper.clickItem(item.getMpId());
                    }).setOnClickListener(R.id.rlAdd, v -> {
                        if (AccountHelper.getInstance().isLogin()) {
                            WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                            int[] rlAddLocation=new int[2];
                            rlAdd.getLocationOnScreen(rlAddLocation);
                            widgetsGoodsCommonsHelper.addCartNew(item.getMpId(),rlAddLocation);
                        } else {
                            // 暂时使用 Activity 跳转（Fragment）
                            final Activity activity = App.getInstance().getTopActivity();
                            //防止连点两次登录
                            if (activity instanceof LoginBaseActivity) {
                                return;
                            }
                            if (activity != null) {
                                activity.startActivity(new Intent(activity, LoginActivity.class));
                            }
                        }

                    });

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

}


