package cn.walmart.app.wemhome.provider;


import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemcart.bean.NewCartBean;
import cn.walmart.app.wemhome.adapter.CmsHomeAdapter;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemhome.selectcity.utils.DisplayUtil;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExtCoupon;
import cn.walmart.app.wemorder.allorder.NoScrollGridLayoutManager;
import cn.walmart.app.wemorder.order.platform.bean.CouponInfo;
import cn.walmart.app.wemother.improveorder.ImproveOrderFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemutil.BitmapUtils;
import cn.walmart.app.wemutil.ColorUtil;
import cn.walmart.app.wemutil.DateUtil;
import cn.walmart.app.wemutil.LogUtils;
import cn.walmart.app.wemutil.OtfUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.NoScrollLayoutManager;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.GridItemDecoration;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;


//首页挂件-优惠券
public class CouponProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private final BaseFragment mFragment;
    private final String TAG = this.getClass().getSimpleName();
    private BaseViewHolderExt mHelper;
    private String mModuleId;
    private CmsHomeAdapter mCmsHomeAdapter;
    private int position;

    public CouponProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    public CouponProvider(BaseFragment mFragment, CmsHomeAdapter mCmsHomeAdapter) {
        this.mFragment = mFragment;
        this.mCmsHomeAdapter = mCmsHomeAdapter;
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_COUPON;
    }

    @Override
    public int layout() {
        return R.layout.wem_provider_widgets_coupon;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        this.mHelper = helper;
        this.position = position;
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        final TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        this.mModuleId = String.valueOf(module.getId());
        int rowCouponNum = 1;  //  默认显示一列
        if (templateVariableBean != null) {
            rowCouponNum = module.getTemplateVariable().getRowCouponNum();
            // 1是颜色 2是图片
            int mBgStyle = module.getTemplateVariable().getBgStyle();
            //  设置控件背景颜色或图片
            try {
                RelativeLayout llView = helper.getView(R.id.ly_item);
                RecyclerView vBg = helper.getView(R.id.rv_recommendation_coupon);
                if (mBgStyle == 1 && !StringUtil.isEmpty(templateVariableBean.getBgColor())) {
                    if (templateVariableBean.getBgColor().contains("linear-gradient")) {
                        Drawable drw = ColorUtil.parseLinearGradient(templateVariableBean.getBgColor());
                        vBg.setBackground(drw);
                    } else {
                        vBg.setBackgroundColor(Color.parseColor(templateVariableBean.getBgColor()));
                    }
                } else if (mBgStyle == 2 && !TextUtils.isEmpty(templateVariableBean.getBgImg())) {
                    Glide.with(mContext)
                            .asBitmap()
                            .load(templateVariableBean.getBgImg())
                            .into(new SimpleTarget<Bitmap>() {
                                @Override
                                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                    int width = resource.getWidth();
                                    int height = resource.getHeight();
                                    LogUtils.d(TAG, "resource size=" + width + "," + height);
                                    int parentWidth = helper.getView(R.id.ly_item).getWidth();
                                    int parentHeight = helper.getView(R.id.ly_item).getHeight();
                                    LogUtils.d(TAG, "parent first size=" + parentWidth + "," + parentHeight);
                                    resource = BitmapUtils.zoomImg(resource, parentWidth, parentHeight);
                                    helper.getView(R.id.ly_item).setBackground(new BitmapDrawable(mContext.getResources(), resource));
                                }
                            });
                }

                int bgMarginTop = Integer.parseInt((TextUtils.isEmpty(templateVariableBean.getMarginTop())) ? "0" : templateVariableBean.getMarginTop());
                int bgMarginBottom = Integer.parseInt((TextUtils.isEmpty(templateVariableBean.getMarginBottom())) ? "0" : templateVariableBean.getMarginBottom());
                int bgMarginHor = Integer.parseInt((TextUtils.isEmpty(templateVariableBean.getPageMargin())) ? "0" : templateVariableBean.getPageMargin());//左右边距
                llView.setPadding(0, ScreenUtil.dp2px(bgMarginTop), 0, ScreenUtil.dp2px(bgMarginBottom));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        helper.setText(R.id.tv_section_name, templateVariableBean.getCustomName())
                .setOnClickListener(R.id.tv_section_more, v -> {
//                    WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
//                    widgetsSkipHelper.skipFragment(templateVariableBean.getLink());
                });
        if (CmsHomeAdapter.isHttp) {//避免removeItem的时候，接口重复请求
            getCouponInfoById(String.valueOf(module.getId()), helper, rowCouponNum, item, position);
        }
    }

    @SuppressLint("CheckResult")
    public void getCouponInfoById(String moduleId, BaseViewHolderExt helper, int rowCouponNum, PlatformPageMultiItem multiItem, int position) {
        LogUtils.d(TAG, "CouponInfo getCouponInfoById start");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getHomePageCoupons(moduleId, ShareInfo.getInstance().getPositioner(), 1, 20, 1)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    LogUtils.d(TAG, "CouponInfo getCouponInfoById success");
                    if (result.isSuccessful()) {
                        if (result.getData() != null && result.getData().getListObj() != null && result.getData().getListObj().size() > 0) {
                            helper.setGone(R.id.ly_item, true);
                            setCouponAdapter(result.getData().getListObj(), helper, rowCouponNum);
                        } else {
                            LogUtils.d(TAG, "CouponInfo listObj is null");
                            //helper.setGone(R.id.ly_item,false);
                            helper.getView(R.id.clTitle).setVisibility(View.GONE);
                            /*if (mCmsHomeAdapter != null){
                                mCmsHomeAdapter.removeItem(multiItem);
                            }*/
                        }
                    } else {
                        LogUtils.d(TAG, "getCouponInfoById fail " + result.getMsg());
                        helper.getView(R.id.clTitle).setVisibility(View.GONE);
                        /*if (mCmsHomeAdapter != null){
                            mCmsHomeAdapter.removeItem(multiItem);
                        }*/
                    }
                }, throwable -> {
                    LogUtils.d(TAG, "CouponInfo getCouponInfoById failed");
                    Timber.e(throwable, throwable.getMessage());
                    LogUtils.d(TAG, "CouponInfo " + throwable.getMessage());
                    helper.getView(R.id.clTitle).setVisibility(View.GONE);
                    /*if (mCmsHomeAdapter != null){
                        mCmsHomeAdapter.removeItem(multiItem);
                    }*/
                });
    }

    private void setCouponAdapter(List<CouponInfo.CouponItem> listObj, BaseViewHolderExt helper, int rowCouponNum) {
        RecyclerView recyclerView = helper.getView(R.id.rv_recommendation_coupon);
        if (recyclerView.getItemDecorationCount() > 0) {
            for (int i = 0; i < recyclerView.getItemDecorationCount() - 1; i++) {
                recyclerView.removeItemDecorationAt(i);
            }
        }
        if (rowCouponNum == 1) {
            final BaseQuickAdapter<CouponInfo.CouponItem, BaseViewHolderExt> oneAdapter = new BaseQuickAdapter<>(
                    R.layout.fragment_new_user_single_coupon_item, listObj) {

                @Override
                protected void convert(@NonNull BaseViewHolderExt baseViewHolderExt, CouponInfo.CouponItem listObj) {
                    if (listObj.getCouponStatus() == 1) {  //  未领取
                        baseViewHolderExt.setText(R.id.tv_coupon_receive, "立即领取");
                    } else if (listObj.getCouponStatus() == 2) {
                        baseViewHolderExt.setText(R.id.tv_coupon_receive, "去使用");
                    }
                    TextView tvFaceValue = baseViewHolderExt.getView(R.id.tv_coupons_amount);
                    tvFaceValue.setTypeface(OtfUtil.getBogleBold());
                    baseViewHolderExt.setText(R.id.tv_coupons_amount, getPrice("¥" + PriceUtils.zHuan2String(listObj.getFaceValue())))
                            //.setText(R.id.tv_coupon_limit, String.format(mContext.getString(R.string.coupon_title),listObj.getUseLimit()))
                            .setText(R.id.tv_coupon_limit, String.format(mContext.getString(R.string.coupon_title), listObj.getUseLimit()))
                            .setText(R.id.tv_sub_title, listObj.getCustomSubTitle())
                            .setVisible(R.id.tv_sub_title, !StringUtil.isEmpty(listObj.getCustomSubTitle()))
                            .setText(R.id.tv_coupon_tag, listObj.getCustomTitle())
                            .setGone(R.id.tv_coupon_tag, !StringUtil.isEmpty(listObj.getCustomTitle()))
                            .setText(R.id.tv_start_end_date, DateUtil.timestampToDate(listObj.getStartTime())
                                    + "-" + DateUtil.timestampToDate(listObj.getEndTime()))
                            .setOnClickListener(R.id.tv_coupon_receive, v -> {
                                if (listObj.getCouponStatus() == 1) {  //  去领取
                                    getCouponIfLogin1(String.valueOf(listObj.getId()), rowCouponNum, this);
                                } else if (listObj.getCouponStatus() == 2) {  //  去使用
                                    toCouponGoods(listObj.getId() + "", listObj.getType() + "",
                                            listObj.getTitle(), listObj.getDescZh());
                                }
                            });
//                baseViewHolderExt.getView(R.id.tv_coupon_tag).setVisibility(StringUtil.isEmpty(listObj.getCustomTitle())
//                        ?View.INVISIBLE:View.VISIBLE);
                }
            };
            if (recyclerView.getItemDecorationCount() == 0) {
                recyclerView.addItemDecoration(new HorizontalDividerItemDecoration.Builder(mContext)
                        .sizeResId(R.dimen.dp_8)
                        .colorResId(R.color.color_transparent)
                        .build());
            }
            recyclerView.setLayoutManager(new NoScrollLayoutManager(mContext, LinearLayoutManager.VERTICAL,
                    false));
            recyclerView.setAdapter(oneAdapter);
        } else {
            final BaseQuickAdapter<CouponInfo.CouponItem, BaseViewHolderExt> twoAdapter = new BaseQuickAdapter<>(
                    R.layout.fragment_new_user_more_coupon_item, listObj) {

                @Override
                protected void convert(@NonNull BaseViewHolderExt baseViewHolderExt, CouponInfo.CouponItem listObj) {
                    if (listObj.getCouponStatus() == 1) {  //  未领取
                        baseViewHolderExt.setText(R.id.tv_coupon_receive, "立即领取");
                    } else if (listObj.getCouponStatus() == 2) {
                        baseViewHolderExt.setText(R.id.tv_coupon_receive, "去使用");
                    }
                    TextView tvFaceValue = baseViewHolderExt.getView(R.id.tv_coupons_amount);
                    tvFaceValue.setTypeface(OtfUtil.getBogleBold());

                    baseViewHolderExt.setText(R.id.tv_coupons_amount, getPrice("¥" + PriceUtils.zHuan2String(listObj.getFaceValue())))
                            .setText(R.id.tv_coupon_limit, String.format(mContext.getString(R.string.coupon_title), listObj.getUseLimit()))
                            .setText(R.id.tv_sub_title, listObj.getCustomSubTitle())
                            .setVisible(R.id.tv_sub_title, !StringUtil.isEmpty(listObj.getCustomSubTitle()))
                            .setText(R.id.tv_coupon_tag, listObj.getCustomTitle())
//                        .setGone(R.id.tv_coupon_tag,!StringUtil.isEmpty(listObj.getCustomTitle()))
                            .setOnClickListener(R.id.tv_coupon_receive, v -> {
                                if (listObj.getCouponStatus() == 1) {  //  去领取
                                    getCouponIfLogin1(String.valueOf(listObj.getId()), rowCouponNum, this);
                                } else if (listObj.getCouponStatus() == 2) {  //  去使用
                                    toCouponGoods(listObj.getId() + "", listObj.getType() + "",
                                            listObj.getTitle(), listObj.getDescZh());
                                }
                            });
                    baseViewHolderExt.getView(R.id.tv_coupon_tag).setVisibility(StringUtil.isEmpty(listObj.getCustomTitle())
                            ? View.INVISIBLE : View.VISIBLE);
                }
            };
            recyclerView.setLayoutManager(new NoScrollGridLayoutManager(mContext, 2));
//            recyclerView.addItemDecoration(new HorizontalSpaceItemDecoration(DisplayUtil.dip2px(mContext,7f)));
            recyclerView.addItemDecoration(new GridItemDecoration.Builder(mContext)
                    .size(DisplayUtil.dip2px(mContext, 3.5f))
                    .color(R.color.color_transparent)
                    .build());
            recyclerView.setAdapter(twoAdapter);
        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanStr = new SpannableString(price);
        if (!StringUtil.isEmpty(price) && price.contains("¥")) {
            spanStr.setSpan(new RelativeSizeSpan(0.56f), price.indexOf("¥"), price.indexOf("¥") + 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (!StringUtil.isEmpty(price) && price.contains(".")) {
            spanStr.setSpan(new RelativeSizeSpan(0.56f), price.indexOf("."), price.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return spanStr;
    }

    public void getCouponIfLogin1(String couponId, int rowCouponNum, BaseQuickAdapter<CouponInfo.CouponItem, BaseViewHolderExt> adapter) {
        AccountHelper.getInstance().doLoginIfNeed(mFragment, new AccountHelper.OnLoginHandler() {
            @Override
            public void next(SupportFragment currentFragment) {
                CouponProvider.this.getCouponById(couponId, rowCouponNum, adapter);
            }
        });
    }

    /**
     * 去使用优惠券
     */
    private void toCouponGoods(String promotionId, String promotionType, String tagName, String tagDesc) {
//        优惠券凑单
        List<ParamExtCoupon> paramExtCoupons = new ArrayList<>();
        ParamExtCoupon paramExtCoupon = new ParamExtCoupon();
        paramExtCoupon.setStatus("2");
        paramExtCoupon.setCoupon_id(promotionId);
        paramExtCoupon.setCoupon_name(tagName);
        paramExtCoupons.add(paramExtCoupon);
        String strParamExtCoupon = new Gson().toJson(paramExtCoupons);
        mFragment.start(ImproveOrderFragment.newInstancePromotion(promotionId, promotionType, tagName, strParamExtCoupon));
    }

    /**
     * 领取优惠券
     *
     * @param couponId
     * @param rowCouponNum
     */
    @SuppressLint("CheckResult")
    public void getCouponById(String couponId, int rowCouponNum, BaseQuickAdapter<CouponInfo.CouponItem, BaseViewHolderExt> adapter) {
        Map<String, Object> options = new HashMap<>();
        options.put("id", couponId);
        options.put("activityPlatform", 1);
        RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCouponById(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccessful()) {
                        mFragment.showToast("领取成功");
                        for (CouponInfo.CouponItem item : adapter.getData()) {
                            if (couponId.equals(String.valueOf(item.getId()))) {
                                item.setCouponStatus(result.getData().getCouponStatus());
                                break;
                            }
                        }
                        adapter.notifyDataSetChanged();
                        //reFreshCouponList(rowCouponNum);
                    } else {
                        mFragment.showToast(!StringUtil.isEmpty(result.getMsg()) ? result.getMsg() : "领取失败");
                    }
                }, throwable -> {
                });
    }

    // 重新拉取优惠券
    private void reFreshCouponList(int rowCouponNum) {
        getCouponInfoById(mModuleId, mHelper, rowCouponNum, null, position);
        RecyclerView recyclerView = mHelper.getView(R.id.rv_recommendation_coupon);
    }
}