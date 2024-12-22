package cn.walmart.app.platform.home.provider;


import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.order.myorder.NoScrollGridLayoutManager;
import cn.walmart.app.order.myorder.NoScrollLayoutManager;
import cn.walmart.app.order.platform.bean.CouponInfo;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.CmsCouponBean;
import cn.walmart.app.platform.home.bean.CouponColorBean;
import cn.walmart.app.platform.home.bean.ImmediatelyColorBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.platform.improveorder.ImproveOrderFragment;
import cn.walmart.app.utils.BitmapUtils;
import cn.walmart.app.utils.ColorUtil;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.OtfUtil;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.StateButton;
import cn.walmart.app.widget.recyclerView.itemdecoration.GridItemDecoration;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalSpaceItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;


//首页挂件-优惠券
public class CouponProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    //券面颜色,背景
    CouponColorBean couponColor;
    //立即领取颜色,背景
    ImmediatelyColorBean immediatelyColor;
//    private int rowCouponNum; //  每行优惠券个数
    private String TAG = this.getClass().getSimpleName();
    private BaseViewHolderExt mHelper;
    private String mModuleId;
    private int mBgStyle;
    private CmsHomeAdapter mCmsHomeAdapter;
    private int position;

    public CouponProvider(BaseFragment mFragment ) {
        this.mFragment = mFragment;
    }
    public CouponProvider(BaseFragment mFragment,CmsHomeAdapter mCmsHomeAdapter) {
        this.mFragment = mFragment;
        this.mCmsHomeAdapter = mCmsHomeAdapter;
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_COUPON;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_coupon;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        this.mHelper = helper;
        this.position = position;
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        final TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        this.mModuleId = String.valueOf(module.getId());
        int rowCouponNum = 1;  //  默认显示一列
        if(module.getTemplateVariable() != null){
            rowCouponNum = module.getTemplateVariable().getRowCouponNum();
            // 1是颜色 2是图片
            mBgStyle = module.getTemplateVariable().getBgStyle();
        }
        //  设置控件背景颜色或图片
        try{
            if(mBgStyle == 1 &&!StringUtil.isEmpty(templateVariableBean.getBgColor())){
                if (templateVariableBean.getBgColor().contains("linear-gradient")) {
                    Drawable drw = ColorUtil.parseLinearGradient(templateVariableBean.getBgColor());
                    helper.getView(R.id.ly_item).setBackground(drw);
                }else {
                    helper.getView(R.id.ly_item).setBackgroundColor(Color.parseColor(templateVariableBean.getBgColor()));
                }

            }else if(mBgStyle == 2 &&!TextUtils.isEmpty(templateVariableBean.getBgImg())){
                Glide.with(mContext)
                        .asBitmap()
                        .load(templateVariableBean.getBgImg())
                        .into(new SimpleTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource,@Nullable Transition<? super Bitmap> transition) {
                                int width = resource.getWidth();
                                int height = resource.getHeight();
                                LogUtils.d(TAG,"resource size="+width+","+height);
                                int parentWidth = helper.getView(R.id.ly_item).getWidth();
                                int parentHeight = helper.getView(R.id.ly_item).getHeight();
                                LogUtils.d(TAG,"parent first size="+parentWidth+","+parentHeight);
                                resource = BitmapUtils.zoomImg(resource, parentWidth,parentHeight);
                                helper.getView(R.id.ly_item).setBackground(new BitmapDrawable(mContext.getResources(),resource));
                            }
                        });
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


        helper.setText(R.id.tv_section_name, templateVariableBean.getCustomName())
                .setOnClickListener(R.id.tv_section_more, v -> {
//                    WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
//                    widgetsSkipHelper.skipFragment(templateVariableBean.getLink());
                });
        if (CmsHomeAdapter.isHttp){//避免removeItem的时候，接口重复请求
            getCouponInfoById(String.valueOf(module.getId()),helper,rowCouponNum,item,position);
        }
    }

    @SuppressLint("CheckResult")
    public void getCouponInfoById(String moduleId,BaseViewHolderExt helper,int rowCouponNum,PlatformPageMultiItem multiItem,int position) {
        LogUtils.d(TAG,"CouponInfo getCouponInfoById start");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getHomePageCoupons(moduleId,ShareInfo.getInstance().getPositioner(),1,20,1)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    LogUtils.d(TAG,"CouponInfo getCouponInfoById success");
                    if (result.isSuccessful()) {
                        if (result.getData() != null && result.getData().getListObj() != null && result.getData().getListObj().size() > 0){
                            helper.setGone(R.id.ly_item,true);
                            setCouponAdapter(result.getData().getListObj(),helper,rowCouponNum);
                        }else {
                            LogUtils.d(TAG,"CouponInfo listObj is null");
                            helper.setGone(R.id.ly_item,false);
                            if (mCmsHomeAdapter != null){
                                mCmsHomeAdapter.removeItem(multiItem);
                            }
                        }
                    } else {
                        LogUtils.d(TAG,"getCouponInfoById fail "+result.getMsg());
                        helper.setGone(R.id.ly_item,false);
                        if (mCmsHomeAdapter != null){
                            mCmsHomeAdapter.removeItem(multiItem);
                        }
                    }
                }, throwable -> {
                    LogUtils.d(TAG,"CouponInfo getCouponInfoById failed");
                    Timber.e(throwable, throwable.getMessage());
                    LogUtils.d(TAG,"CouponInfo "+throwable.getMessage());
                    helper.setGone(R.id.ly_item,false);
                    if (mCmsHomeAdapter != null){
                        mCmsHomeAdapter.removeItem(multiItem);
                    }
                });
    }

    private void setCouponAdapter(List<CouponInfo.CouponItem> listObj,BaseViewHolderExt helper,int rowCouponNum){
        RecyclerView recyclerView = helper.getView(R.id.rv_recommendation_coupon);
        if (recyclerView.getItemDecorationCount()>0){
            for (int i = 0; i< recyclerView.getItemDecorationCount() - 1;i++){
                recyclerView.removeItemDecorationAt(i);
            }
        }
        if (rowCouponNum == 1) {
            final BaseQuickAdapter<CouponInfo.CouponItem, BaseViewHolderExt> oneAdapter = new BaseQuickAdapter<>(
                    R.layout.fragment_new_user_single_coupon_item,listObj){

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
                            .setText(R.id.tv_coupon_limit, String.format(mContext.getString(R.string.coupon_title),listObj.getUseLimit()))
                            .setText(R.id.tv_sub_title,listObj.getCustomSubTitle())
                            .setVisible(R.id.tv_sub_title,!StringUtil.isEmpty(listObj.getCustomSubTitle()))
                            .setText(R.id.tv_coupon_tag,listObj.getCustomTitle())
                            .setGone(R.id.tv_coupon_tag,!StringUtil.isEmpty(listObj.getCustomTitle()))
                            .setText(R.id.tv_start_end_date, DateUtil.timestampToDate(listObj.getStartTime())
                                    +"-"+DateUtil.timestampToDate(listObj.getEndTime()))
                            .setOnClickListener(R.id.tv_coupon_receive, v -> {
                                if(listObj.getCouponStatus() == 1){  //  去领取
                                    getCouponIfLogin1(String.valueOf(listObj.getId()),rowCouponNum,this);
                                }else if(listObj.getCouponStatus() == 2) {  //  去使用
                                    toCouponGoods(listObj.getId()+"",listObj.getType()+"",
                                            listObj.getTitle(),listObj.getDescZh());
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
                    R.layout.fragment_new_user_more_coupon_item,listObj){

                @Override
                protected void convert(@NonNull BaseViewHolderExt baseViewHolderExt, CouponInfo.CouponItem listObj) {
                    if (listObj.getCouponStatus() == 1) {  //  未领取
                        baseViewHolderExt.setText(R.id.tv_coupon_receive, "立即领取");
                    } else if (listObj.getCouponStatus() == 2) {
                        baseViewHolderExt.setText(R.id.tv_coupon_receive, "去使用");
                    }
                    TextView tvFaceValue = baseViewHolderExt.getView(R.id.tv_coupons_amount);
                    tvFaceValue.setTypeface(OtfUtil.getBogleBold());

                    baseViewHolderExt.setText(R.id.tv_coupons_amount,getPrice("¥" + PriceUtils.zHuan2String(listObj.getFaceValue())))
                            .setText(R.id.tv_coupon_limit, String.format(mContext.getString(R.string.coupon_title),listObj.getUseLimit()))
                            .setText(R.id.tv_sub_title,listObj.getCustomSubTitle())
                            .setVisible(R.id.tv_sub_title,!StringUtil.isEmpty(listObj.getCustomSubTitle()))
                            .setText(R.id.tv_coupon_tag,listObj.getCustomTitle())
//                        .setGone(R.id.tv_coupon_tag,!StringUtil.isEmpty(listObj.getCustomTitle()))
                            .setOnClickListener(R.id.tv_coupon_receive, v -> {
                                if(listObj.getCouponStatus() == 1){  //  去领取
                                    getCouponIfLogin1(String.valueOf(listObj.getId()),rowCouponNum,this);
                                }else if(listObj.getCouponStatus() == 2) {  //  去使用
                                    toCouponGoods(listObj.getId()+"",listObj.getType()+"",
                                            listObj.getTitle(),listObj.getDescZh());
                                }
                            });
                    baseViewHolderExt.getView(R.id.tv_coupon_tag).setVisibility(StringUtil.isEmpty(listObj.getCustomTitle())
                            ?View.INVISIBLE:View.VISIBLE);
                }
            };
            recyclerView.setLayoutManager(new NoScrollGridLayoutManager(mContext, 2));
//            recyclerView.addItemDecoration(new HorizontalSpaceItemDecoration(DisplayUtil.dip2px(mContext,7f)));
            recyclerView.addItemDecoration(new GridItemDecoration.Builder(mContext)
                    .size(DisplayUtil.dip2px(mContext,3.5f))
                    .color(R.color.color_transparent)
                    .build());
            recyclerView.setAdapter(twoAdapter);
        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanStr = new SpannableString(price);
        if(!StringUtil.isEmpty(price) && price.contains("¥")){
            spanStr.setSpan(new RelativeSizeSpan(0.56f), price.indexOf("¥") ,price.indexOf("¥")+1 , Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if(!StringUtil.isEmpty(price) && price.contains(".")){
            spanStr.setSpan(new RelativeSizeSpan(0.56f), price.indexOf("."), price.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return spanStr;
    }

    public void getCouponIfLogin1(String couponId,int rowCouponNum,BaseQuickAdapter<CouponInfo.CouponItem, BaseViewHolderExt> adapter){
        AccountHelper.getInstance().doLoginIfNeed(mFragment, new AccountHelper.OnLoginHandler() {
            @Override
            public void next(SupportFragment currentFragment) {
                CouponProvider.this.getCouponById(couponId,rowCouponNum,adapter);
            }
        });
    }

    /**
     * 去使用优惠券
     */
    private void toCouponGoods(String promotionId, String promotionType, String tagName, String tagDesc){
//        优惠券凑单
        mFragment.start(ImproveOrderFragment.newInstancePromotion(promotionId, promotionType));
    }

    /**
     * 领取优惠券
     * @param couponId
     * @param rowCouponNum
     */
    @SuppressLint("CheckResult")
    public void getCouponById(String couponId, int rowCouponNum,BaseQuickAdapter<CouponInfo.CouponItem, BaseViewHolderExt> adapter) {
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
                        for (CouponInfo.CouponItem item : adapter.getData()){
                            if (couponId.equals(String.valueOf(item.getId()))){
                                item.setCouponStatus(result.getData().getCouponStatus());
                                break;
                            }
                        }
                        adapter.notifyDataSetChanged();
                        //reFreshCouponList(rowCouponNum);
                    } else {
                        mFragment.showToast(!StringUtil.isEmpty(result.getMsg())?result.getMsg():"领取失败");
                    }
                }, throwable -> {
                });
    }

    // 重新拉取优惠券
    private void reFreshCouponList(int rowCouponNum){
        getCouponInfoById(mModuleId,mHelper,rowCouponNum,null,position);
        RecyclerView recyclerView = mHelper.getView(R.id.rv_recommendation_coupon);
    }
}