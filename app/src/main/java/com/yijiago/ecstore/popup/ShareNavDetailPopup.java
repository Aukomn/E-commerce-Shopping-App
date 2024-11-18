package com.yijiago.ecstore.popup;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.bean.ShareInfoBean;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.bean.ShareRequestItem;
import com.yijiago.ecstore.group.fragment.GroupHomeFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ShareWXHelper;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import razerdp.widget.QuickPopup;
import timber.log.Timber;

//微信分享弹窗
public class ShareNavDetailPopup extends BasePopupWindow {
    private BaseFragment mFragment;
    public static final int TYPE_ACTIVE = 0; // 活动分享
    public static final int TYPE_GOODS = 1; // 商品分享
    public static final int TYPE_SHOP = 2; // 店铺分享
    public static final int TYPE_TUAN = 3; // 联盛团分享
    public static final int TYPE_TUAN_ACTIVE = 4; // 联盛团互动分享
    public static final int TYPE_SECOND_KILL = 5; // 秒杀分享
    public static final int TYPE_ORDER = 6; // 商品分享

    private boolean navRequest = true;
    String promotionId;
    List<GoodsSearchBean.ProductList> viewProducts;
    //预设海报
    private String activityPoster;
    private String promotionName;
    private String goodsName;
    private long startTime;
    private long endTime;
    private String pictureUrl;
    private double price;
    private double originalPrice;

    @IntDef({TYPE_ACTIVE, TYPE_GOODS, TYPE_SHOP, TYPE_TUAN, TYPE_TUAN_ACTIVE, TYPE_SECOND_KILL, TYPE_ORDER})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ShareType {
    }

    View.OnClickListener clickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.ly_wechat_friend:
                    if (mShareType == TYPE_GOODS) {
                        //商品分享
                        getGroupListShareImgNewCard();
                    }
                    break;
                case R.id.ly_wechat_moments:
                    //这一步，应该先生成图片，再分享到朋友圈，相当于执行两步操作
                    getShareImg(true);
                    break;
                case R.id.ly_generator_playbill:
                    getShareImg(false);
                    break;
                case R.id.tv_cancel:
                    dismiss();
                    break;
            }
        }
    };


    @ShareType
    int mShareType;
    //商品id
    String mGoodsId;
    //分享的小程序消息title
    String mSharedTitle;
    //分享的小程序消息内容
    String mSharedContent;
    //分享的小程序网页链接
    String mSharedURL;
    //分享的小程序背景图片
    Bitmap mSharedBitmap;
    //分享code
    String mShareCode;
    //分享id
    String mShareId;
    //分享文案
    String mShareText;
    //卡片图片类型
    String urlType;

    String shareName;
    String shareGrouponId;

    public void setShareType(@ShareType int shareType) {
        this.mShareType = shareType;

    }

    public void setSharedTitle(String sharedTitle) {
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (userinfo != null && userinfo.getNickname() != null) {
            if (mShareType == TYPE_ORDER) {
                mSharedTitle = sharedTitle;
            } else {
                mSharedTitle = userinfo.getNickname() + "向您推荐" + sharedTitle;
            }
        } else if (userinfo != null && userinfo.getMobile() != null && userinfo.getMobile().length() == 11) {
            String phoneNumber = userinfo.getMobile().replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            mSharedTitle = phoneNumber + "向您推荐" + sharedTitle;
        } else {
            mSharedTitle = sharedTitle;
        }

        if (mShareType == TYPE_TUAN || mShareType == TYPE_TUAN_ACTIVE) {
            //联盛团分享 //联盛团活动分享
            findViewById(R.id.ly_generator_castom).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.ly_generator_castom).setVisibility(View.GONE);
        }
    }

    public void setSharedContent(String sharedContent) {
        mSharedContent = sharedContent;
    }

    public void setSharedURL(String sharedURL) {
        mSharedURL = sharedURL;
    }

    public void setShareCode(String mShareCode) {
        this.mShareCode = mShareCode;
    }

    public void setShareId(String mShareId) {
        this.mShareId = mShareId;
    }

    public void setGoodId(String goodsId) {
        mGoodsId = goodsId;
    }

    public void setSharedImageURL(String sharedImageURL) {
        if(!StringUtil.isEmpty(sharedImageURL) && sharedImageURL.contains(".")){
            urlType = sharedImageURL.substring(sharedImageURL.lastIndexOf("."));
        }
        Glide.with(getContext()).asBitmap().load(sharedImageURL).into(new SimpleTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                mSharedBitmap = resource;
                if (!TextUtils.isEmpty(mGoodsId) && !TextUtils.isEmpty(mSharedURL)) {
                    ShareWXHelper.getInstance().shareMimiProgramGood(getContext(), mGoodsId, mSharedBitmap, mSharedTitle, mSharedContent, mSharedURL, mShareCode, urlType);
                }
            }
        });
    }

    public ShareNavDetailPopup(Context context) {
        super(context);
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);

        initViews();
    }

    public void setFragment(BaseFragment fragment) {
        mFragment = fragment;
    }

    public void setPromotionId(String promotionId) {
        this.promotionId = promotionId;
    }

    public void setActivityPoster(String activityPoster) {
        this.activityPoster = activityPoster;
    }

    public void setPromotionName(String promotionName) {
        this.promotionName = promotionName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public void setPictureUrl(String pictureUrl) {
        this.pictureUrl = pictureUrl;
    }
    public void setPrice(double price) {
        this.price = price;
    }
    public void setOriginalPrice(double originalPrice) {
        this.originalPrice = originalPrice;
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_share_nav);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
    }

    private void initViews() {
        findViewById(R.id.ly_wechat_friend).setOnClickListener(clickListener);
        findViewById(R.id.ly_wechat_moments).setOnClickListener(clickListener);
        findViewById(R.id.ly_generator_playbill).setOnClickListener(clickListener);
        findViewById(R.id.ly_generator_castom).setOnClickListener(clickListener);
        findViewById(R.id.tv_cancel).setOnClickListener(clickListener);
    }


    //海报图片bitmap
    Bitmap playbillBitmap;

    public void setPlaybillBitmap(Bitmap playbillBitmap) {
        this.playbillBitmap = playbillBitmap;
    }

    //分享图片/分享店铺（需要自己设置对应的图片内容）
    private void showPlaybillPopup() {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_share_playbill)
                .config(new QuickPopupConfig()
                        .withClick(R.id.ly_wechat_friend, v -> {
                            grouponRecord(1,shareGrouponId,shareName,null,null,2,2);
                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, playbillBitmap);
                            }
                        }, true)
                        .withClick(R.id.ly_wechat_moments, v -> {
                            grouponRecord(2,shareGrouponId,shareName,null,null,2,2);
                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                            }

                        }, true)
                        .withClick(R.id.tv_cancel, null, true)
                        .withDismissAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(false))
                        .withShowAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(true))
                        .dismissOnOutSideTouch(true)
                )
                .show();

        //设置海报图片内容
        ImageView billPic = quickPopup.findViewById(R.id.iv_playbill_image);
        if (playbillBitmap != null) {
            billPic.setImageBitmap(playbillBitmap);
        }
        //赋值海报bitmap
        //playbillBitmap = “xxx”;

        // 保存图片
        quickPopup.findViewById(R.id.ly_save_playbill).setOnClickListener(v -> {

            Dexter.withActivity(getContext())
                    .withPermissions(
                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            Manifest.permission.READ_EXTERNAL_STORAGE)
                    .withListener(new BaseMultiplePermissionsListener() {
                        @Override
                        public void onPermissionsChecked(MultiplePermissionsReport report) {
                            super.onPermissionsChecked(report);
                            if (report.areAllPermissionsGranted()) {
                                grouponRecord(1,shareGrouponId,shareName,null,null,3,2);

                                final View playbillLy = quickPopup.findViewById(R.id.iv_playbill_image);

                                playbillLy.setDrawingCacheEnabled(true);
                                playbillLy.buildDrawingCache();

                                Bitmap bitmap = Bitmap.createBitmap(playbillLy.getDrawingCache());
                                playbillLy.setDrawingCacheEnabled(false);

                                GetBitmapUtil.saveImageToGallery(bitmap);

                                ToastUtil.alert(getContext(), "保存到相册成功");

                                quickPopup.dismiss();
                            }
                        }
                    })
                    .check();

        });
    }

    private void getShareImg(boolean isMoments) {
        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        Map<String, Object> options = new HashMap<>();

        options.put("type", "52");
        options.put("platformId", "3");
        options.put("companyId", "2100001");
        options.put("guid", userId);
        options.put("bizValue", promotionId);
        if (!TextUtils.isEmpty(getCaptainId())) {
            options.put("paramId", getCaptainId());
        }
        RetrofitClient.getInstance().getNewApiService()
                .getShareDataNew(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<ShareInfoBean>(mFragment.getContext()) {
                    @Override
                    public void onSuccess(ShareInfoBean shareInfoBean) {
                        //getShareImgReal(shareInfoBean.shareCode);
                        //getShareImgCardReal(shareInfoBean.shareCode);
                        mShareCode = shareInfoBean != null ? shareInfoBean.shareCode : "";
                        if (!StringUtil.isEmpty(activityPoster)) {
                            getActivityPoster(activityPoster,isMoments);
                        } else {
                            getWxSuncodeUnlimit(isMoments);
                            //注释掉这里，用上面一行代码，自己画图。
                            //getGroupListShareImgNew(isMoments);
                        }
                    }
                });
    }

    protected String getCaptainId() {
        return CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
    }

    @SuppressLint("CheckResult")
    private void getActivityPoster(String activityPoster,boolean isMoments) {
        mFragment.showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("posterUrl", activityPoster);
        options.put("path", "pages/goods/pages/index");
        if (!StringUtil.isEmpty(mShareCode)) {
            options.put("scene", mShareCode + "," + mGoodsId);
        } else {
            options.put("scene", mGoodsId);
        }
        options.put("circle", 1);
        RetrofitClient.getInstance().getNewApiService()
                .putQrCodeIntoPoster(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    mFragment.hideLoading();
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(mFragment.getContext(), share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    playbillBitmap = decodedByte;
                    if (isMoments) {
                        //这一步，应该先生成图片，再分享到朋友圈，相当于执行两步操作
                        if (playbillBitmap != null) {
                            ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                        }
                    } else {
                        showPlaybillPopup();
                    }
                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    Bitmap sunCodeBitmap;
    //获取太阳码
    private void getWxSuncodeUnlimit(boolean isMoments) {
        Map<String, Object> options = new HashMap<>();
        if (!StringUtil.isEmpty(mShareCode)) {
            options.put("scene", mShareCode + "," + mGoodsId);
        } else {
            options.put("scene", mGoodsId);
        }
        options.put("page", "pages/goods/pages/index");
        RetrofitClient.getInstance().getNewApiService()
                .getWxSuncodeUnlimit(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    mFragment.hideLoading();
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(mFragment.getContext(), share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    sunCodeBitmap = decodedByte;
                    /*if (isMoments) {
                        //这一步，应该先生成图片，再分享到朋友圈，相当于执行两步操作
                        if (playbillBitmap != null) {
                            ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                        }
                    } else {
                        showPlaybillPopup();
                    }*/
                    DrawShareImgNew(isMoments);
                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    private void DrawShareImgNew(boolean isMoments) {
        GroupGoodsListBean item = new GroupGoodsListBean();
        item.title = goodsName;
        List<GroupGoodsListBean.ViewProductsEntity> viewProducts = new ArrayList<>();
        GroupGoodsListBean.ViewProductsEntity viewProductsEntity = new GroupGoodsListBean.ViewProductsEntity();
        viewProductsEntity.price = PriceUtils.zHuan2(price);
        viewProductsEntity.originalPrice = PriceUtils.zHuan2(originalPrice);
        viewProductsEntity.productImg = pictureUrl;
        viewProducts.add(viewProductsEntity);
        item.setViewProducts(viewProducts);
        ShareDrawInvisiblePopup shareDrawPopup = new ShareDrawInvisiblePopup(getContext(), mFragment, sunCodeBitmap, item);
        shareDrawPopup.mCallBack = new ShareDrawInvisiblePopup.CallBack() {
            @Override
            public void callBack(Bitmap bitmap) {
                shareDrawPopup.dismiss();
                playbillBitmap = bitmap;

                if (isMoments) {
                    //这一步，应该先生成图片，再分享到朋友圈，相当于执行两步操作
                    if (playbillBitmap != null) {
                        ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                    }
                } else {
                    showPlaybillPopup();
                }
            }
        };
        shareDrawPopup.showPopupWindow();
    }

    @SuppressLint("CheckResult")
    private void getGroupListShareImgNew(boolean isMoments) {
        mFragment.showLoading();
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (userinfo == null) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("name", userinfo.getNickname());
        options.put("groupType", 1);//团类型 0自提团 1快递团
        options.put("mobile", mMobile);
        options.put("title", goodsName);
        options.put("activityName", goodsName);
        options.put("goodsUrl", String.format(Constant.web.URL_GROUP_ACTIVE_PAGE + "?hermesId=%s", promotionId));
        options.put("path", String.format("pages/goods/pages/index"));
        options.put("activityTimeStart", startTime);
        options.put("activityTimeEnd", endTime);
        ArrayList<ShareRequestItem> items = new ArrayList<>();
        ShareRequestItem shareRequestItem = new ShareRequestItem();
        shareRequestItem.setTitle(goodsName);
        shareRequestItem.setImageUrl(pictureUrl);
        shareRequestItem.setPrice(PriceUtils.zHuan2(price));
        shareRequestItem.setOldPrice(PriceUtils.zHuan2(originalPrice));
        shareRequestItem.setTop(0);
        items.add(shareRequestItem);
        options.put("items", items);
        if (!StringUtil.isEmpty(mShareCode)) {
            options.put("scene", mShareCode + "," + mGoodsId);
        } else {
            options.put("scene", mGoodsId);
        }
        UserInfoBean userInfo = AccountHelper.getInstance().getUserInfo();
        final String avatar = userInfo.getData().getUserInfo().getHeadPicUrl();
        options.put("userHead", avatar);
        if(isMoments){
            grouponRecord(2,shareGrouponId,promotionName,null,null,2,2);
        }
        RetrofitClient.getInstance().getNewApiService()
                .getGroupPosterShare(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    mFragment.hideLoading();
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(mFragment.getContext(), share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    playbillBitmap = decodedByte;
                    if (isMoments) {
                        //这一步，应该先生成图片，再分享到朋友圈，相当于执行两步操作
                        if (playbillBitmap != null) {
                            ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                        }
                    } else {
                        showPlaybillPopup();
                    }
                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getGroupListShareImgNewCard() {
        mFragment.showLoading();
        Map<String, Object> options = new HashMap<>();
        ArrayList<ShareRequestItem> items = new ArrayList<>();
        ShareRequestItem shareRequestItem = new ShareRequestItem();
        shareRequestItem.setTitle(goodsName);
        shareRequestItem.setImageUrl(pictureUrl);
        shareRequestItem.setPrice(PriceUtils.zHuan2(price));
        shareRequestItem.setOldPrice(PriceUtils.zHuan2(originalPrice));
        shareRequestItem.setTop(0);
        items.add(shareRequestItem);
        options.put("items", items);
        options.put("hermesId", mShareId);
        options.put("groupType", 1);
        options.put("mpId", mGoodsId);
        grouponRecord(1,mShareId,promotionName,null,null,1,2);
        RetrofitClient.getInstance().getNewApiService()
                .getGroupCardShare(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    mFragment.hideLoading();
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(mFragment.getContext(), share.getMessage());
                        return;
                    }
                    String s = share.getData();
                    setSharedImageURL(s);
                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void grouponRecord(int channelId, String grouponId, String grouponName, String itemId
            ,String itemName, int method, int specification) {
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        int isTuanZhang;
        if (!StringUtil.isEmpty(tuanZhangId)) {
            isTuanZhang = 1;
        } else {
            isTuanZhang = 0;
        }
        String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        long time = System.currentTimeMillis();
        String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        Map<String, Object> option = new HashMap<>();
        option.put("channelId", channelId);
        option.put("grouponId", grouponId);
        option.put("grouponName", grouponName);
        option.put("isCommander", isTuanZhang);
        option.put("itemId", itemId);
        option.put("itemName", itemName);
        option.put("method", method);
        option.put("phone", mobile);
        option.put("source", 2);
        option.put("specification", specification);
        option.put("time", time);
        option.put("userId", userId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .grouponRecord(option)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

}
