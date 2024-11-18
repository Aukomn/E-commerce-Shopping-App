package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;
import com.makeramen.roundedimageview.RoundedImageView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.bean.ShareRequestItem;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;

import java.util.ArrayList;
import java.util.List;

import razerdp.basepopup.BasePopupWindow;

public class ShareDrawInvisiblePopup extends BasePopupWindow {
    BaseFragment mFragment;
    Context mContext;
    ///回调
    public CallBack mCallBack;
    public Bitmap sunCodeBitmap;
    public GroupGoodsListBean groupGoodsList;

    public ShareDrawInvisiblePopup(Context context, BaseFragment mFragment, Bitmap sunCodeBitmap, GroupGoodsListBean item) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.sunCodeBitmap = sunCodeBitmap;
        this.groupGoodsList = item;
        setOutSideDismiss(true);
        setBackgroundColor(0);
        setPopupGravity(Gravity.CENTER);
        initViews();
    }

    private void initViews() {
        View playbillLy = findViewById(R.id.ly_share_view);
        ImageView iv_sun_code = findViewById(R.id.iv_sun_code);
        iv_sun_code.setImageBitmap(sunCodeBitmap);
        ImageView iv_avatar = findViewById(R.id.iv_avatar);
        TextView tv_nick = findViewById(R.id.tv_nick);
        TextView tv_goods_name = findViewById(R.id.tv_goods_name);
        LinearLayout ly_price = findViewById(R.id.ly_price);
        TextView tv_recommend_goods_price = findViewById(R.id.tv_recommend_goods_price);
        TextView tv_price2 = findViewById(R.id.tv_price2);
        RoundedImageView iv_playbill_image_one = findViewById(R.id.iv_playbill_image_one);
        RoundedImageView iv_playbill_image_one_shop = findViewById(R.id.iv_playbill_image_one_shop);
        RoundedImageView iv_playbill_image_two_1 = findViewById(R.id.iv_playbill_image_two_1);
        RoundedImageView iv_playbill_image_two_2 = findViewById(R.id.iv_playbill_image_two_2);
        RoundedImageView iv_playbill_image_three_1 = findViewById(R.id.iv_playbill_image_three_1);
        RoundedImageView iv_playbill_image_three_2 = findViewById(R.id.iv_playbill_image_three_2);
        RoundedImageView iv_playbill_image_three_3 = findViewById(R.id.iv_playbill_image_three_3);

        TextView iv_two_1 = findViewById(R.id.iv_two_1);
        TextView iv_two_2 = findViewById(R.id.iv_two_2);
        TextView iv_three_1 = findViewById(R.id.iv_three_1);
        TextView iv_three_2 = findViewById(R.id.iv_three_2);
        TextView iv_three_3 = findViewById(R.id.iv_three_3);

        LinearLayout ll_image_two = findViewById(R.id.ll_image_two);
        LinearLayout ll_image_three = findViewById(R.id.ll_image_three);

        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
            tv_nick.setText(userinfo.getNickname());
            UserInfoBean userInfo = AccountHelper.getInstance().getUserInfo();
            String avatar = userInfo.getData().getUserInfo().getHeadPicUrl();
            //Glide.with(mContext).load(avatar).fitCenter().into(iv_avatar);
            Glide.with(getContext()).load(avatar).apply(RequestOptions.bitmapTransform(new CircleCrop())).into(iv_avatar);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if(groupGoodsList.getShopShare()){
            tv_goods_name.setVisibility(View.GONE);
        }else {
            tv_goods_name.setText(groupGoodsList.title);
        }

        if (groupGoodsList != null) {
            if (groupGoodsList.getViewProducts() != null && !groupGoodsList.getViewProducts().isEmpty()) {
                List<GroupGoodsListBean.ViewProductsEntity> viewProducts = new ArrayList<>();
                if (groupGoodsList.getViewProducts().size() > 3) {
                    viewProducts = groupGoodsList.getViewProducts().subList(0, 3);
                } else {
                    viewProducts = groupGoodsList.getViewProducts();
                }

                RoundedImageView[] imageViews = new RoundedImageView[viewProducts.size()];
                TextView[] textViews = new TextView[viewProducts.size()];

                if (viewProducts.size() == 1) {
                    if(!groupGoodsList.getShopShare()){
                        imageViews[0] = iv_playbill_image_one;
                        iv_playbill_image_one.setVisibility(View.VISIBLE);
                        ly_price.setVisibility(View.VISIBLE);
                        GroupGoodsListBean.ViewProductsEntity viewProductsEntity = viewProducts.get(0);
                        String price = viewProductsEntity.price;
                        String originalPrice = viewProductsEntity.originalPrice;
                        tv_recommend_goods_price.setText(getPrice("¥" + PriceUtils.zHuan2String(price)));
                        tv_price2.setPaintFlags(tv_price2.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                        tv_price2.setText(originalPrice);
                        tv_price2.setVisibility(Double.parseDouble(price) == Double.parseDouble(originalPrice) ? View.GONE : View.VISIBLE);
                    } else {
                        imageViews[0] = iv_playbill_image_one_shop;
                        iv_playbill_image_one_shop.setVisibility(View.VISIBLE);
                        /*int heightInPixels = ScreenUtil.dp2px(337);
                        ViewGroup.LayoutParams layoutParams = iv_playbill_image_one.getLayoutParams();
                        layoutParams.height = heightInPixels; // 设置新的高度
                        iv_playbill_image_one.setLayoutParams(layoutParams);*/
                    }
                } else if (viewProducts.size() == 2) {
                    tv_goods_name.setMinLines(2);
                    tv_goods_name.setMaxLines(2);
                    ll_image_two.setVisibility(View.VISIBLE);
                    imageViews[0] = iv_playbill_image_two_1;
                    imageViews[1] = iv_playbill_image_two_2;
                    textViews[0] = iv_two_1;
                    textViews[1] = iv_two_2;

                    // 设置新的高度（例如，300 像素）
                    int newHeight = ScreenUtil.dp2px(432); // 你可以根据需要动态计算这个值
                    ViewGroup.LayoutParams layoutParams = playbillLy.getLayoutParams();
                    layoutParams.height = newHeight; // 设置新的高度
                    playbillLy.setLayoutParams(layoutParams); // 应用新的布局参数
                    playbillLy.setBackgroundResource(R.mipmap.share_new_two_bg);
                } else if (viewProducts.size() == 3) {
                    tv_goods_name.setMinLines(2);
                    tv_goods_name.setMaxLines(2);
                    ll_image_three.setVisibility(View.VISIBLE);
                    imageViews[0] = iv_playbill_image_three_1;
                    imageViews[1] = iv_playbill_image_three_2;
                    imageViews[2] = iv_playbill_image_three_3;
                    textViews[0] = iv_three_1;
                    textViews[1] = iv_three_2;
                    textViews[2] = iv_three_3;

                    // 设置新的高度（例如，300 像素）
                    int newHeight = ScreenUtil.dp2px(479); // 你可以根据需要动态计算这个值
                    ViewGroup.LayoutParams layoutParams = playbillLy.getLayoutParams();
                    layoutParams.height = newHeight; // 设置新的高度
                    playbillLy.setLayoutParams(layoutParams); // 应用新的布局参数
                    playbillLy.setBackgroundResource(R.mipmap.share_new_three_bg);
                }

                List<String> imageUrls = new ArrayList();

                for (int i = 0; i < viewProducts.size(); i++) {
                    GroupGoodsListBean.ViewProductsEntity viewProductsEntity = viewProducts.get(i);
                    imageUrls.add(viewProductsEntity.productImg);
                    if (textViews.length > 1) {
                        textViews[i].setText(getPrice("¥" + PriceUtils.zHuan2String(viewProductsEntity.price)));
                    }
                }

                int totalImages = viewProducts.size();
                final int[] loadedImages = {0};
                for (int i = 0; i < totalImages; i++) {
                    int finalI = i;
                    Glide.with(getContext())
                            .load(imageUrls.get(i))
                            .into(new SimpleTarget<Drawable>() {
                                @Override
                                public void onResourceReady(Drawable resource, Transition<? super Drawable> transition) {
                                    // 图片加载完成，可以在这里处理resource
                                    imageViews[finalI].setImageDrawable(resource);
                                    // 注意：这里不需要使用getDrawingCache()，因为resource就是你要的图片
                                    loadedImages[0]++; // 图片加载完成，增加计数器
                                    // 检查所有图片是否都已加载完成
                                    if (loadedImages[0] == totalImages) {
                                        // 启用并构建绘制缓存
                                        playbillLy.setDrawingCacheEnabled(true);
                                        playbillLy.buildDrawingCache();
                                        // 从绘制缓存中获取 Bitmap
                                        Bitmap bitmap = Bitmap.createBitmap(playbillLy.getDrawingCache());
                                        // 现在你可以使用 bitmap 了
                                        mCallBack.callBack(bitmap);
                                    }
                                }
                            });
                }

            }
        }

    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if (!StringUtil.isEmpty(price) && price.contains(".")) {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(14)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(14)), price.indexOf("¥") + 1, price.length(), 0);
        }
        return spanColor;
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.share_draw_ui);
    }


    public interface CallBack {
        void callBack(Bitmap bitmap);
    }
}
