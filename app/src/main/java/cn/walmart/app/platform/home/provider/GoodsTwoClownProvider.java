package cn.walmart.app.platform.home.provider;


import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.style.RelativeSizeSpan;
import android.util.ArrayMap;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.detail.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.event.CartNumberEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.LoginActivity;
import cn.walmart.app.login.fragment.LoginBaseActivity;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.PriceNewBean;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.home.widget.WidgetsGoodsCommonsHelper;
import cn.walmart.app.utils.AppCommonValueUtils;
import cn.walmart.app.utils.BitmapUtils;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.CenteredImageSpan;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Consumer;
import io.reactivex.plugins.RxJavaPlugins;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 商品组件--瀑布流
 */
public class GoodsTwoClownProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    CmsHomeAdapter cmsHomeAdapter;
    //是否是最后一个挂件
    private boolean isLastWidgets;
    //背景色
    String pageBgColor;
    private String TAG = this.getClass().getSimpleName();
    private List<GoodModuleDataBean.ListObj> mCatList = new ArrayList<>(); //  商品列表
    //  商品列表adapter
    private BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> mGoodsAdapter;
    private RecyclerView recommendGoodsRV;
    private StaggeredGridLayoutManager layoutManager;

    static final int PAGE_SIZE = 10;
    private int mPageNum = 1;
    //  是否可以加载下一页商品数据
    private boolean canLoadMore;
    private long moduleId;


    public GoodsTwoClownProvider(BaseFragment mFragment, CmsHomeAdapter cmsHomeAdapter) {
        this.mFragment = mFragment;
        this.cmsHomeAdapter = cmsHomeAdapter;
        EventBus.getDefault().register(this);
        RxJavaPlugins.setErrorHandler(new Consumer<Throwable>() {
            @Override
            public void accept(Throwable throwable) throws Exception {
                throwable.printStackTrace();//这里处理所有的Rxjava异常
            }
        });
    }

    //用来加载更多
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void load(){
        if (isLastWidgets && canLoadMore) {
            getGoods(mhelper, String.valueOf(moduleId));
        }
    }

    @Override
    public int viewType() {return CmsHomeAdapter.GOODS_TWO_CLOWN;}

    @Override
    public int layout() {return R.layout.provider_goods_two_clown;}
    //背景图
    String backgroundImg;
    private BaseViewHolderExt mhelper;

    @SuppressLint("NewApi")
    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        this.mhelper = helper;
        mPageNum = 1;
        canLoadMore = false;
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        pageBgColor = item.getModuleListBean().getPageBgColor();
        pageBgColor = "#F3F5F6";
        isLastWidgets = item.getIsLastWidgets();
        backgroundImg = templateVariableBean.getBackgroundImg();

        moduleId = module.getId();
        LogUtils.d(TAG,"moduleId=="+moduleId);
        if (CmsHomeAdapter.isHttp){//避免removeItem的时候，接口重复请求
            getGoods(helper,String.valueOf(moduleId));
        }
    }

    @SuppressLint("NewApi")
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCartNumberEvent(CartNumberEvent event) {
        LogUtils.d(TAG,"首页商品列表: onCartNumberEvent");
        if(mCatList != null  && !mCatList.isEmpty()){
            getGoodsCount(mCatList);
        }
    }

    private String sequenceId = "";
    //获取商品
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getGoods(BaseViewHolderExt helper,String moduleId) {
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, Object> params = new ArrayMap<>();
        params.put("moduleId", moduleId);
        params.put("positioner", positioner);
        params.put("currentPage", mPageNum);
        params.put("itemsPerPage", PAGE_SIZE);
        params.put("preview", "0");
        if(mPageNum == 1){
            params.put("sequenceId", "");
        }else {
            params.put("sequenceId", sequenceId);
        }
        try {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .getProductHome(params)
                    .map(new ResultCodeTransformFunction<>())
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        mFragment.hideLoading();
                        if(result == null || result.getListObj() == null || result.getListObj().isEmpty()){
                            canLoadMore = false;
                            if(mPageNum == 1 && mGoodsAdapter != null){
                                mGoodsAdapter.setNewData(null);
                            }
                            return;
                        }
                        sequenceId = result.getSequenceId();
                        canLoadMore = result.isHasMore();
                        //获取价格再一起显示
                        getPriceStockList(helper, result.getListObj());
                    }, throwable -> {
                        if(mPageNum == 1 && mGoodsAdapter != null){
                            mGoodsAdapter.setNewData(null);
                        }
                        mFragment.hideLoading();
                        Timber.e(throwable, throwable.getMessage());
                    });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    //获取价格
    @SuppressLint("CheckResult")
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        for (GoodModuleDataBean.ListObj obj : listObj) {
            goodsIdList.add(obj.getMpId());
        }
        String goodsId = String.join(",", goodsIdList);
        try {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .pricestockNew(goodsId, SysGlobal.getAreaCode(), "1", "7",
                            "3", "1","1",ShareInfo.getInstance().getPositioner())
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(new Consumer<PriceNewBean>() {
                        @Override
                        public void accept(PriceNewBean result) throws Exception {
                            if (result != null && result.getData() != null) {
                                for (GoodModuleDataBean.ListObj obj : listObj) {
                                    for (PriceNewBean.Data plist : result.getData()) {
                                        if (obj.getMpId().equals(plist.getMpId() + "")) {
                                            obj.setPricedData(plist);
                                        }
                                    }
                                }
                            } else {
                                LogUtils.d(TAG, "getPriceStockList error or null");
                            }
                            GoodsTwoClownProvider.this.setMultiItem(helper, listObj);
                            GoodsTwoClownProvider.this.getGoodsCount(listObj);

                        }

                    }, new Consumer<Throwable>() {
                        @Override
                        public void accept(Throwable throwable) throws Exception {
                            GoodsTwoClownProvider.this.setMultiItem(helper, listObj);
                            LogUtils.d(TAG, !StringUtil.isEmpty(throwable.getMessage())?throwable.getMessage():"get getPriceStockList fail");
                        }
                    });
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @SuppressLint("CheckResult")
    private void getGoodsCount(List<GoodModuleDataBean.ListObj> listObj){
        StringBuilder ids = new StringBuilder();
        for (int i = 0, len = listObj.size(); i < len; i++) {
            GoodModuleDataBean.ListObj entity = listObj.get(i);
            if (i != 0) {
                ids.append(",");
            }
            ids.append(entity.getMpId());
        }
        String storePositions = ShareInfo.getInstance().getPositioner();
        try {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .getCartDetail(1, 1, storePositions, ids.toString())
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        if(result == null || result.getData() == null){
                            LogUtils.d(TAG,"getGoodsCount empty");
                            return;
                        }
                        Map<String, Integer> cartCountMap = result.getData();
                        // 获取值的集合的迭代器
                        for (Map.Entry<String, Integer> entry : cartCountMap.entrySet()) {
                            LogUtils.d(TAG,"getGoodsCount "+entry.getKey()+":"+entry.getValue());
                        }

                        if (result.isSuccess() && !cartCountMap.isEmpty()) {
                            for (int i = 0; i < mCatList.size(); i++) {
                                GoodModuleDataBean.ListObj entity =  mCatList.get(i);
                                String key = entity.getMpId();
                                if (cartCountMap.containsKey(key)) {
                                    if(cartCountMap.get(key) != null){
                                        if (cartCountMap.get(key).intValue() != entity.getQuantityInCart()){
                                            entity.setQuantityInCart(cartCountMap.get(key).intValue());
                                            mGoodsAdapter.notifyItemChanged(i);
                                        }
                                    }
                                }
                            }
                        }
                    }, throwable -> {
                        ToastUtil.alertCenter(mFragment.requireContext(), throwable.getMessage());
                    });
        }catch (Exception e){
            e.printStackTrace();
        }

    }

    public void setMultiItem(BaseViewHolderExt helper, List<GoodModuleDataBean.ListObj> listObj) {
        if(listObj == null) return;
        helper.setGone(R.id.rvGoodsList, !listObj.isEmpty());
        if (!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.rvGoodsList, Color.parseColor(pageBgColor));
        }

        if(mGoodsAdapter == null){
            mGoodsAdapter = new BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt>(
                    R.layout.item_tabs_recommond_goods, listObj) {
                @SuppressLint("UseCompatLoadingForDrawables")
                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, GoodModuleDataBean.ListObj item) {
                    boolean hasGoodsNameTag = false;
                    int screenWidth = ScreenUtils.getScreenWidthNew();
                    int itemWidth = (screenWidth - DisplayUtil.dip2px(mContext,24)) / 2 ;
                    try {
                        ImageView imageView = helper.getView(R.id.iv_recommend_goods_picture);
                        Glide.with(mFragment).asBitmap().load(item.getPicUrl())
                                .placeholder(R.drawable.image_product_placeholder).into(new SimpleTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                int width = resource.getWidth();
                                int height = resource.getHeight();
                                CardView cardView = helper.getView(R.id.card);
                                if (cardView != null) {
                                    ViewGroup.LayoutParams params = cardView.getLayoutParams();
                                    params.width = itemWidth;
                                    params.height =(int)(((float)itemWidth) / width * height);
                                    cardView.setLayoutParams(params);
                                    resource = BitmapUtils.zoomImg(resource, params.width, params.height);
                                    Glide.with(imageView).load(resource).into(imageView);
                                }
                            }
                        });

                        //业态（极速达，次日达）
                        ImageView ivSendType = helper.getView(R.id.iv_send_type);
                        int resId = AppCommonValueUtils.getResID(item.getDeliveryType()) ;
                        if(resId != -1){
                            ivSendType.setImageResource(resId);
                            ivSendType.setVisibility(View.VISIBLE);
                        }else {
                            ivSendType.setVisibility(View.GONE);
                        }
                        //优惠券
                        if(item.getPricedData().getCouponTagList() != null && !item.getPricedData().getCouponTagList().isEmpty()){
                            PriceNewBean.Data.CouponTag couponTAGItem = item.getPricedData().getCouponTagList().get(0);
                            if(couponTAGItem.getType()== 3500 || couponTAGItem.getType()== 4600){//  4600和3500是优惠券
                                if(couponTAGItem.getIsInterestCard() == 1){  //  省钱卡优惠券
                                    helper.setGone(R.id.ll_coupon_save,true);
                                    helper.setGone(R.id.ll_coupon_common,false);
                                    helper.setText(R.id.tv_coupon_save_discout_info,couponTAGItem.getTagDesc());
                                }else {  //  普通优惠券
                                    helper.setGone(R.id.ll_coupon_common,true);
                                    helper.setGone(R.id.ll_coupon_save,false);
                                    helper.setText(R.id.tv_coupon_common_discout_info,couponTAGItem.getTagDesc());
                                }
                            } else {  // 其余促销券
                                helper.setGone(R.id.ll_coupon_common,true);
                                helper.setGone(R.id.ll_coupon_save,false);
                                helper.setGone(R.id.tv_coupon_common_pre_tag,false);
                                helper.setText(R.id.tv_coupon_common_discout_info,couponTAGItem.getTagDesc());
                            }
                        }else {
                            helper.setGone(R.id.ll_coupon_save,false);
                            helper.setGone(R.id.ll_coupon_common,false);
                        }

                        //  先清除缓存图片
                        helper.getView(R.id.left_top_icon).setVisibility(View.GONE);
                        helper.getView(R.id.right_top_icon).setVisibility(View.GONE);
//                        helper.getView(R.id.tv_recommend_goods_description).setVisibility(View.GONE);
//                        helper.getView(R.id.iv_icon_price).setVisibility(View.GONE);

                        // scipt 角标图片
                        List<GoodModuleDataBean.ListObj.ScriptBean> scriptBeans = item.getScripts();
                        if(scriptBeans != null && !scriptBeans.isEmpty()){
                            for (GoodModuleDataBean.ListObj.ScriptBean beans:scriptBeans) {
                                ImageView ivLeftTop = helper.getView(R.id.left_top_icon);
                                if(beans.getDisplayType() == 1){  //  左上
                                    if(!StringUtil.isEmpty(beans.getScriptIconUrl())){
                                        ivLeftTop.setVisibility(View.VISIBLE);
                                        Glide.with(mContext).load(beans.getScriptIconUrl()).into(ivLeftTop);
                                    }else {
                                        ivLeftTop.setVisibility(View.GONE);
                                    }
                                }else if(beans.getDisplayType() == 2){  //  右上
                                    ImageView ivRightTop = helper.getView(R.id.right_top_icon);
                                    if(!StringUtil.isEmpty(beans.getScriptIconUrl())){
                                        Glide.with(mContext).load(beans.getScriptIconUrl()).into(ivRightTop);
                                        ivRightTop.setVisibility(View.VISIBLE);
                                    }else {
                                        ivRightTop.setVisibility(View.GONE);
                                    }
                                }else if(beans.getDisplayType() == 3){   //  商品名称前
                                    if(!StringUtil.isEmpty(beans.getScriptIconUrl())){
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
                                                    public void onLoadCleared(@Nullable Drawable placeholder) {}
                                                });
                                    }
                                }else if(beans.getDisplayType() == 4){   //  价格区
                                    ImageView priceTag = helper.getView(R.id.iv_icon_price);
                                    if(!StringUtil.isEmpty(beans.getScriptIconUrl())){
                                        priceTag.setVisibility(View.VISIBLE);
                                        Glide.with(mContext).load(beans.getScriptIconUrl()).into(priceTag);
                                    }else {
                                        priceTag.setVisibility(View.GONE);
                                    }
                                }
                            }
                        }

                        //  如果商品名字前不带 tag标签
                        if(!hasGoodsNameTag){
                            TextView tv_recommend_goods_description = helper.getView(R.id.tv_recommend_goods_description);
                            tv_recommend_goods_description.setText(item.getMpName());
                        }
//                        helper.setGone(R.id.icon, false);
//                        helper.setGone(R.id.ping_fen,false);
                        ImageView ivAdd = helper.getView(R.id.add);
//                        item.getPricedData().setStockNum(0);
                        if (item.getPricedData().getStockNum() > 0) {
                            helper.setGone(R.id.tv_failure_state, false);
                            helper.setGone(R.id.view_bg_sold_out, false);
//                            helper.setGone(R.id.tv_failure_state_bg, false);
                            helper.getView(R.id.add).setEnabled(true);
                            Glide.with(mContext).load(R.mipmap.add_cart).into(ivAdd);
                        } else {
                            helper.setGone(R.id.tv_failure_state, true);
                            helper.setGone(R.id.view_bg_sold_out, true);
//                            helper.setGone(R.id.tv_failure_state_bg, true);
                            helper.getView(R.id.add).setEnabled(false);
                            Glide.with(mContext).load(R.mipmap.add_cart_gray).into(ivAdd);
                        }
                        //  计算出展示价格
                        double realPrice = getRealPirce(item.getPricedData().getSalePriceWithTax(),item.getPricedData().getMemberPrice(),
                                item.getPricedData().getHermesPrice());
                        TextView tvPrice2 = helper.getView(R.id.tv_price2);
                        if(!StringUtil.isEmpty(item.getPricedData().getStrikeThroughPrice())){
                            tvPrice2.setVisibility(View.VISIBLE);
                            helper.setTextFormatPriceStrickout2(R.id.tv_price2, item.getPricedData().getStrikeThroughPrice());
                        }else {
                            tvPrice2.setVisibility(View.GONE);
                        }

                        TextView tv_goods_count = helper.getView(R.id.tv_goods_count);
                        if(item.getQuantityInCart() > 0){
                            int count = item.getQuantityInCart();
                            if(count > 99){
                                tv_goods_count.setText("99+");
                                tv_goods_count.setVisibility(View.VISIBLE);
//                                helper.setText(R.id.tv_goods_count,"99+")
//                                        .setGone(R.id.tv_goods_count,true);
                            }else {
//                                helper.setText(R.id.tv_goods_count,item.getQuantityInCart())
//                                        .setGone(R.id.tv_goods_count,true);
                                tv_goods_count.setText(String.valueOf(item.getQuantityInCart()));
                                tv_goods_count.setVisibility(View.VISIBLE);
                            }
                        }else {
                            tv_goods_count.setVisibility(View.GONE);
//                            helper.setGone(R.id.tv_goods_count,false);
                        }
                        helper/*.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getPicUrl())*/
                                .setText(R.id.tv_recommend_goods_price, getPrice("¥" + PriceUtils.zHuan2(realPrice)))
                                .setGone(R.id.tv_goods_sub_title, !StringUtil.isEmpty(item.getSubtitle()))
                                .setText(R.id.tv_goods_sub_title, item.getSubtitle())  //  卖点信息
                                .setGone(R.id.tv_goods_unit, !StringUtil.isEmpty(item.getPricedData().getUnit()))
                                .setText(R.id.tv_goods_unit, "/"+item.getPricedData().getUnit()) //  销售单位

                                .setOnClickListener(R.id.rl_top_view, v -> {
                                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                    widgetsGoodsCommonsHelper.clickItem(item.getMpId());
                                }).setOnClickListener(R.id.add, v -> {
                                    if(AccountHelper.getInstance().isLogin()){
                                        WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                                        int[]rlAddLocation=new int[2];
                                        helper.getView(R.id.add).getLocationOnScreen(rlAddLocation);
                                        widgetsGoodsCommonsHelper.addCartInHomeTabs(item, rlAddLocation);
                                    }else {
                                        // 暂时使用 Activity 跳转（Fragment）
                                        final Activity activity = App.getInstance().getTopActivity();
                                        //防止连点两次登录
                                        if (activity instanceof LoginBaseActivity) {
                                            return ;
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
            };
        }else {
            if (mPageNum == 1) {
                mGoodsAdapter.setNewData(listObj);
                mCatList.clear();
            } else {
                int start = mGoodsAdapter.getData().size();
                mGoodsAdapter.addData(listObj);
                mGoodsAdapter.notifyItemRangeInserted(start,listObj.size());
            }
            mCatList.addAll(listObj);
        }

        if(canLoadMore){
            mPageNum++;
        }


        if(recommendGoodsRV == null){
            recommendGoodsRV = helper.getView(R.id.rvGoodsList);
            layoutManager = new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);
            recommendGoodsRV.setLayoutManager(layoutManager);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(
                        new StaggeredDividerItemDecoration(8,0x00000000)
                );
            }
            recommendGoodsRV.setAdapter(mGoodsAdapter);
        }
    }

    private SpannableString getPrice(String price) {
        SpannableString spanStr = new SpannableString(price);
        if(!StringUtil.isEmpty(price) && price.contains("¥")){
            spanStr.setSpan(new RelativeSizeSpan(0.67f), price.indexOf("¥") ,price.indexOf("¥")+1 , Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if(!StringUtil.isEmpty(price) && price.contains(".")){
            spanStr.setSpan(new RelativeSizeSpan(0.67f), price.indexOf(".") , price.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return spanStr;
    }

    /**
     *
     * salePriceWithTax 零售价含税
     * memberPrice 促销价
     * hermesPrice 会员价
     * 展示价格取值公式:min(salePriceWithTax,memberPrice,hermesPrice).
     * @return 最终价格
     */
    private double getRealPirce(double salePriceWithTax,String memberPrice,String hermesPrice){
        LogUtils.d(TAG,"salePriceWithTax memberPrice hermesPrice:"+salePriceWithTax+","+memberPrice+","+hermesPrice);
        double memberPriceValue = -1;
        double hermesPriceValue = -1;
        double realPrice;
        if (!StringUtil.isEmpty(memberPrice)){
            memberPriceValue = Double.parseDouble(memberPrice);
        }
        if (!StringUtil.isEmpty(hermesPrice)){
            hermesPriceValue = Double.parseDouble(hermesPrice);
        }
        if(memberPriceValue == -1 && hermesPriceValue == -1){
            realPrice = salePriceWithTax;
        }else if(memberPriceValue == -1){
            realPrice = Math.min(salePriceWithTax,hermesPriceValue);
        }else if(hermesPriceValue == -1){
            realPrice = Math.min(salePriceWithTax,memberPriceValue);
        }else {
            realPrice = Math.min(salePriceWithTax, Math.min(hermesPriceValue, memberPriceValue));
        }
        LogUtils.d(TAG,"realPrice=="+realPrice);
        return realPrice;
    }
}
