package com.yijiago.ecstore.popup;

import android.Manifest;
import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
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
import androidx.fragment.app.Fragment;

import com.azhon.appupdate.utils.LogUtil;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.sobot.chat.utils.LogUtils;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.group.adapter.GroupHomeAdapter;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.fragment.GroupShareCustomFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.usercenter.fragment.CardRechargeFragment;
import com.yijiago.ecstore.platform.usercenter.fragment.CommentCenterFragment;
import com.yijiago.ecstore.service.shopdetails.fragment.ServiceShopQualificationsFragment;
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
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import razerdp.widget.QuickPopup;
import timber.log.Timber;

//微信分享弹窗
public class ShareNavPopup extends BasePopupWindow {
    private BaseFragment mFragment;
    public static final int TYPE_ACTIVE = 0; // 活动分享
    public static final int TYPE_GOODS = 1; // 商品分享
    public static final int TYPE_SHOP = 2; // 店铺分享
    public static final int TYPE_TUAN = 3; // 联盛团分享
    public static final int TYPE_TUAN_ACTIVE = 4; // 联盛团互动分享
    public static final int TYPE_SECOND_KILL = 5; // 秒杀分享
    public static final int TYPE_ORDER = 6; // 商品分享
    public static final int TYPE_SHOP_MARKETING = 7; // 店铺营销页分享

    private static final int THUMB_SIZE = 300;

    @IntDef({TYPE_ACTIVE, TYPE_GOODS, TYPE_SHOP, TYPE_TUAN, TYPE_TUAN_ACTIVE, TYPE_SECOND_KILL, TYPE_ORDER, TYPE_SHOP_MARKETING})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ShareType {
    }

    View.OnClickListener clickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.ly_wechat_friend:
//                    if(!StringUtil.isEmpty(mShareText)){
//                        copyUrl(mShareText);
//                    }
                    if (mShareType == TYPE_GOODS) {
                        //商品分享
                        grouponRecord(1,mShareId,promotionName,mGoodsId,shareName,1,1);
                        if (!TextUtils.isEmpty(mGoodsId)) {
                            ShareWXHelper.getInstance().shareMimiProgramGood(getContext(), mGoodsId, mSharedBitmap, mSharedTitle, mSharedContent, mSharedURL, mShareCode, urlType);
                        }
                    } else if (mShareType == TYPE_TUAN || mShareType == TYPE_TUAN_ACTIVE || mShareType == TYPE_SECOND_KILL || mShareType == TYPE_ORDER) {
                        //联盛团分享 //联盛团活动分享 //秒杀分享
                        grouponRecord(1,mShareId,shareName,null,null,1,2);
                        if (!TextUtils.isEmpty(mSharedURL)) {
                            ShareWXHelper.getInstance().shareMimiProgram(getContext(), mShareType, mShareId, mShareCode, mSharedBitmap, mSharedTitle, mSharedContent, mSharedURL, urlType);
                        }
                    } else {
                        //其他分享
                        if (!TextUtils.isEmpty(mSharedURL)) {
                            ShareWXHelper.getInstance().shareMimiProgramShopAndActive(getContext(), mSharedBitmap, mSharedTitle, mSharedContent, mSharedURL);
                        }
                    }
                    dismiss();
                    break;
                case R.id.ly_wechat_moments:
//                    if(!StringUtil.isEmpty(mShareText)){
//                        copyUrl(mShareText);
//                    }
                    //这一步，应该先生成图片，再分享到朋友圈，相当于执行两步操作
                    if(!StringUtil.isEmpty(mGoodsId)){
                        grouponRecord(2,mShareId,promotionName,mGoodsId,shareName,2,1);
                    }else {
                        grouponRecord(2,mShareId,shareName,null,null,2,2);
                    }
                    if (playbillBitmap != null) {
                        ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                    } else {
                        getWxSuncodeUnlimit(true);
                    }
                    dismiss();
                    break;
                case R.id.ly_generator_playbill:
//                    if(!StringUtil.isEmpty(mShareText)){
//                        copyUrl(mShareText);
//                    }
                    if(!StringUtil.isEmpty(pageId)){
                        getWxSuncodeUnlimit(false);
                    }else {
                        showPlaybillPopup();
                    }
                    break;
                case R.id.ly_generator_castom:
                    //自定义分享
                    if (goodsOnClickListener != null) {
                        goodsOnClickListener.onClick();

                    }

                    break;

                case R.id.tv_cancel:
                    dismiss();
                    break;
            }
        }
    };

    Bitmap sunCodeBitmap;
    //获取太阳码
    private void getWxSuncodeUnlimit(boolean isMoments) {
        Map<String, Object> options = new HashMap<>();
        if (!StringUtil.isEmpty(pageId)) {
            options.put("scene", mShareCode + "," + pageId);
        } else {
            options.put("scene", mShareCode);
        }
        options.put("page", "pages/artHome/pages/index/index");
        RetrofitClient.getInstance().getNewApiService()
                .getWxSuncodeUnlimit(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(mFragment.getContext(), share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    sunCodeBitmap = decodedByte;
                    DrawShareImgNew(isMoments);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    GroupGoodsListBean groupGoodsList;
    private void DrawShareImgNew(boolean isMoments) {
        groupGoodsList = new GroupGoodsListBean();
        List<GroupGoodsListBean.ViewProductsEntity> GroupGoodsViewProducts = new ArrayList<>();
        GroupGoodsListBean.ViewProductsEntity groupGoodsViewProduct = new GroupGoodsListBean.ViewProductsEntity();
        groupGoodsViewProduct.productImg = sharePosters;
        groupGoodsViewProduct.price = "22";
        groupGoodsViewProduct.originalPrice = "33";
        GroupGoodsViewProducts.add(groupGoodsViewProduct);
        groupGoodsList.setTitle(shareName);
        groupGoodsList.setShopShare(true);
        groupGoodsList.setViewProducts(GroupGoodsViewProducts);
        ShareDrawInvisiblePopup shareDrawPopup = new ShareDrawInvisiblePopup(getContext(), mFragment, sunCodeBitmap, groupGoodsList);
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
    //分享pageId
    String pageId;
    //分享店铺海报
    String sharePosters;

    private String promotionName = "";//联盛团的活动名称，用以分享时存数据库

    public void setShareType(@ShareType int shareType) {
        this.mShareType = shareType;

    }

    public void setShareText(String mShareText) {
        this.mShareText = mShareText;
    }

    public void setGoodId(String goodsId) {
        mGoodsId = goodsId;
    }

    public void setPromotionName(String promotionName) {
        this.promotionName = promotionName;
    }

    public void setSharedTitle(String sharedTitle) {
        shareName = sharedTitle;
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

        if (/*mShareType == TYPE_TUAN || */mShareType == TYPE_TUAN_ACTIVE) {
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
    public void setPageId(String pageId) {
        this.pageId = pageId;
    }
    public void setSharePosters(String sharePosters) {
        this.sharePosters = sharePosters;
    }
    public void setFragment(BaseFragment fragment) {
        mFragment = fragment;
    }

    public void setShareId(String mShareId) {
        this.mShareId = mShareId;
    }

    public void setSharedImageURL(String sharedImageURL) {
        if(!StringUtil.isEmpty(sharedImageURL) && sharedImageURL.contains(".")){
            urlType = sharedImageURL.substring(sharedImageURL.lastIndexOf("."));
        }
        Glide.with(getContext()).asBitmap().load(sharedImageURL).into(new SimpleTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                mSharedBitmap = resource;
            }
        });
    }

    public ShareNavPopup(Context context) {
        super(context);
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);

        initViews();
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

    public void setSharedCardImage(Bitmap mSharedBitmap) {
        this.mSharedBitmap = mSharedBitmap;
    }

    //分享图片/分享店铺（需要自己设置对应的图片内容）
    private void showPlaybillPopup() {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_share_playbill)
                .config(new QuickPopupConfig()
                        .withClick(R.id.ly_wechat_friend, v -> {
                            if(!StringUtil.isEmpty(mGoodsId)){
                                grouponRecord(1,mShareId,promotionName,mGoodsId,shareName,2,1);
                            }else {
                                grouponRecord(1,mShareId,shareName,null,null,2,2);
                            }
                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, playbillBitmap);
                            }
                        }, true)
                        .withClick(R.id.ly_wechat_moments, v -> {
                            if(!StringUtil.isEmpty(mGoodsId)){
                                grouponRecord(2,mShareId,promotionName,mGoodsId,shareName,2,1);
                            }else {
                                grouponRecord(2,mShareId,shareName,null,null,2,2);
                            }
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
                                if(!StringUtil.isEmpty(mGoodsId)){
                                    grouponRecord(2,mShareId,promotionName,mGoodsId,shareName,3,1);
                                }else {
                                    grouponRecord(1,mShareId,shareName,null,null,3,2);
                                }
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


    private GoodsOnClickListener goodsOnClickListener;

    public void setGoodsOnClickListener(GoodsOnClickListener listener) {
        this.goodsOnClickListener = listener;
    }

    public interface GoodsOnClickListener {
        void onClick();
    }

//    private void copyUrl(String url) {
//        if (TextUtils.isEmpty(url)) {
//            return;
//        }
//        if (Build.VERSION.SDK_INT >= 11) {
//            LogUtils.i("API是大于11");
//            android.content.ClipboardManager cmb = (android.content.ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
//            ClipData mClipData = ClipData.newPlainText("Label", url);
//            cmb.setPrimaryClip(mClipData);
//            cmb.getText();
//        } else {
//            LogUtils.i("API是小于11");
//            android.text.ClipboardManager cmb = (android.text.ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
//            cmb.setText(url);
//            cmb.getText();
//        }
//
//
//        ToastUtil.alertCenter(getContext(), "分享文案已复制到剪切板");
//    }
//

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
        if(!"0".equals(grouponId)){
            option.put("grouponId", grouponId);
        }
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
