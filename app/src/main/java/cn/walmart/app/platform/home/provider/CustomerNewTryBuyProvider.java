package cn.walmart.app.platform.home.provider;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.widget.TextViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.LinkDataUtil;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.detail.widget.StaggeredDividerItemDecoration;
import cn.walmart.app.event.CartNumberEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.adapter.GoodsListTwoAdapter;
import cn.walmart.app.platform.home.bean.LinkBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.PriceNewBean;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.home.widget.WidgetsGoodsCommonsHelper;
import cn.walmart.app.utils.AppCommonValueUtils;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.CenteredImageSpan;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class CustomerNewTryBuyProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;

    private BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> customerNewTryBuyViewAdapter;
    private int mPageNum = 1;
    //可以加载更多。。
    boolean canLoadMore;
    //是否是最后一个挂件
    private boolean isLastWidgets;
    //商品id
    private long goodsId;
    //背景色
    String pageBgColor;
    private String TAG = "CustomerNewTryBuyProvider";
    private CmsHomeAdapter mCmsHomeAdapter;
    private List<GoodModuleDataBean.ListObj>  mCatList = new ArrayList<>(); //  商品列表
    public CustomerNewTryBuyProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }
    public CustomerNewTryBuyProvider(BaseFragment mFragment,CmsHomeAdapter mCmsHomeAdapter) {
        this.mFragment = mFragment;
        this.mCmsHomeAdapter = mCmsHomeAdapter;
    }

    public void load(){
        if(canLoadMore && isLastWidgets) {
            mPageNum++;
            getGoods(null,null);
        }
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.CUSTOMER_NEW_TRY_BUY;
    }

    @Override
    public int layout() {
        return R.layout.provider_widget_customer_new_try_list;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        if (EventBus.getDefault().isRegistered(this)){
            EventBus.getDefault().register(this);
        }
        pageBgColor = item.getModuleListBean().getPageBgColor();
        isLastWidgets = item.getIsLastWidgets();
        //获取样式
        ReleasePageBean.ModuleListBean moduleListBean = item.getModuleListBean();
        TemplateVariableBean templateVariableBean = moduleListBean.getTemplateVariable();
        //设置商品列表
        int rowNum = templateVariableBean.getRowNum();//行数
        final RecyclerView recommendGoodsRV = helper.getView(R.id.rvList);
        boolean textIsBold ;
        if(templateVariableBean.getTextStyle() == 1){
            textIsBold = false;
        }else {
            textIsBold = true;
        }
        if (rowNum > 1){
            int rowDisplayNum = templateVariableBean.getRowDisplayNum();//一行几个
            StaggeredGridLayoutManager staggeredGridLayoutManager = new StaggeredGridLayoutManager(rowDisplayNum, StaggeredGridLayoutManager.VERTICAL);
            recommendGoodsRV.setLayoutManager(staggeredGridLayoutManager);
            if (recommendGoodsRV.getItemDecorationCount() == 0) {
                recommendGoodsRV.addItemDecoration(
                        new StaggeredDividerItemDecoration(8,0x00000000)
                );

            }
            recommendGoodsRV.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                    super.onScrollStateChanged(recyclerView, newState);
                    if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                        // 当列表正在滚动（用户正在拖动）时，暂停图片加载
                        Glide.with(mContext).pauseRequests();
                    } else if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                        // 当列表停止滚动时，恢复图片加载
                        Glide.with(mContext).resumeRequests();
                    }
                }
            });
            customerNewTryBuyViewAdapter = new GoodsListTwoAdapter(mFragment);
            ((GoodsListTwoAdapter)customerNewTryBuyViewAdapter).setItemStyle(templateVariableBean.getGoodsBorderRadius(),
                    templateVariableBean.getImgBorderRadius(),templateVariableBean.getBuyButtonColor(),textIsBold,templateVariableBean.getTextSize()
            );
        }else {
            LinearLayoutManager lm = new LinearLayoutManager(mContext,RecyclerView.HORIZONTAL,false);
            recommendGoodsRV.setLayoutManager(lm);
            customerNewTryBuyViewAdapter = new CustomerNewTryBuyProvider.CustomerNewTryBuyViewAdapter(null);
            ((CustomerNewTryBuyViewAdapter)customerNewTryBuyViewAdapter).setItemStyle(templateVariableBean.getGoodsBorderRadius(),
                    templateVariableBean.getImgBorderRadius(),templateVariableBean.getBuyButtonColor(),textIsBold,templateVariableBean.getTextSize()
            );
            recommendGoodsRV.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
        }
        recommendGoodsRV.setAdapter(customerNewTryBuyViewAdapter);

        mPageNum = 1;
        goodsId = moduleListBean.getId();
        getGoods(helper,item);
    }

    /**
     * 设置标题
     */
    private void setProviderTitle(BaseViewHolderExt helper,TemplateVariableBean templateVariableBean){
        if (helper == null || templateVariableBean == null) return;
        boolean isShowTitle = templateVariableBean.getShowTitle();//是否显示标题
        ConstraintLayout clTitle = helper.getView(R.id.clTitle);
        if (isShowTitle){
            //标题
            ImageView ivTitle = helper.getView(R.id.ivTitle);
            TextView tvTitle = helper.getView(R.id.tvTitle);
            int titleStyle = templateVariableBean.getTitleStyle();//标题样式
            if (titleStyle == 2){
                String titleImg = templateVariableBean.getTitleImg();//标题图片
                Glide.with(mFragment).load(titleImg).into(ivTitle);
                tvTitle.setVisibility(View.GONE);
                ivTitle.setVisibility(View.VISIBLE);
            }else {
                String titleText = templateVariableBean.getTitleText();//标题
                String titleColor = templateVariableBean.getTitleColor();//标题颜色
                tvTitle.setTextColor(Color.parseColor(titleColor));
                tvTitle.setText(titleText);
                tvTitle.setVisibility(View.VISIBLE);
                ivTitle.setVisibility(View.GONE);
            }
            helper.getView(R.id.ivQuestion).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {//没有问号

                }
            });
            //跳转链接
            boolean isShowLink = templateVariableBean.isShowLink();//是否显示标题
            TextView tvMore = helper.getView(R.id.tvMore);
            if (isShowLink){
                LinkBean linkBean = templateVariableBean.getLink();//跳转链接
                String linkColor = templateVariableBean.getLinkColor();//链接颜色
                tvMore.setTextColor(Color.parseColor(linkColor));
                tvMore.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        LinkDataUtil.setLinkClick(mFragment,linkBean);
                    }
                });
                tvMore.setVisibility(View.VISIBLE);
            }else {
                tvMore.setVisibility(View.GONE);
            }
            clTitle.setVisibility(View.VISIBLE);
        }else {
            clTitle.setVisibility(View.GONE);
        }
    }


    public class CustomerNewTryBuyViewAdapter extends BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> {

        private int itemRadius;
        private int picRadius;
        private String addButtonColor;
        private boolean textIsBold;//文本样式 是否加粗
        private int textSize;//文字大小
        public CustomerNewTryBuyViewAdapter(@Nullable List<GoodModuleDataBean.ListObj> data) {
            super(R.layout.home_new_customer_adapter_item, data);
        }
        private void setItemStyle(int itemRadius,int picRadius,String addButtonColor,boolean textIsBold,int textSize){
            this.itemRadius = itemRadius;
            this.picRadius = picRadius;
            this.addButtonColor = addButtonColor;
            this.textIsBold = textIsBold;
            this.textSize = textSize;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, GoodModuleDataBean.ListObj item) {

            int screenWidth = ScreenUtils.getScreenWidthNew();
            //  减去左右两边边距及itemDecepetion设置的间距
            int itemWidth = (screenWidth - DisplayUtil.dip2px(mContext,24)) / 2 ;
            ImageView imageView = holder.getView(R.id.iv_home_new_customer_shopping);
            if(null != item.getPicUrl() && !"null".equals(item.getPicUrl())){
                if (picRadius > 0){
                    RequestOptions options = new RequestOptions().transform(new RoundedCorners(picRadius));
                    Glide.with(mFragment).applyDefaultRequestOptions(options).load(item.getPicUrl()).into(imageView);
                }else {
                    Glide.with(mFragment).load(item.getPicUrl()).into(imageView);
                }
            }
            ImageView ivAddCart = holder.getView(R.id.ivAddBack);
            if (addButtonColor!= null && !addButtonColor.isEmpty()){
                ivAddCart.setColorFilter(Color.parseColor(addButtonColor), PorterDuff.Mode.SRC_IN);
            }
            TextView tv_goods_count = holder.getView(R.id.tv_goods_count);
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
            if(null != item.getPricedData() && 0 > item.getPricedData().getStockNum()){
                holder.getView(R.id.rlAdd).setEnabled(false);
                holder.getView(R.id.rlAdd).setAlpha(0.4f);
                holder.getView(R.id.iv_home_new_customer_shopping).setAlpha(0.6f);
                holder.getView(R.id.tv_new_customer_failure_state).setVisibility(View.VISIBLE);
            }else {
                holder.getView(R.id.rlAdd).setEnabled(true);
                holder.getView(R.id.rlAdd).setAlpha(1f);
                holder.getView(R.id.iv_home_new_customer_shopping).setAlpha(1f);
                holder.getView(R.id.tv_new_customer_failure_state).setVisibility(View.GONE);
            }

            ImageView tv_send_type_new = holder.getView(R.id.tv_send_type_new);
            if(0 != item.getDeliveryType()){
                    /*setDeliveryLabel(ivSendType,item.deliveryTags.get(0));*/
                    /*setDeliveryLabel(tv_send_type_new,item.getDeliveryType());*/
                AppCommonValueUtils.setDeliveryLabel(tv_send_type_new,item.getDeliveryType());
            }
            double realPrice = 0;
            if(null != item.getPrice()){
                if(!"".equals(item.getPrice())){
                    realPrice = Double.parseDouble(item.getPrice());
                }
            }
            String mpName = "";
            if(null != item.getMpName()){
                if(!"".equals(item.getMpName())){
                    mpName = item.getMpName();
                }
            }
            String unit = "";
            if(null != item.getContentType()){
                if(!"".equals(item.getContentType()) && !"null".equals(item.getContentType())){
                    unit = "/"+ item.getContentType();
                }
            }
            if ("1400".equals(item.getHermesType())){//是否有新人价标签
                holder.setVisible(R.id.iv_new_customer_notice_flag, true);
                holder.setGone(R.id.tv_home_new_customer_address, !StringUtil.isEmpty(mpName));
                //holder.setText(R.id.tv_home_new_customer_address, "           "+mpName);
                SpannableStringBuilder spannableString1 = new SpannableStringBuilder("");
                spannableString1.append(" ");  // 添加一个空格占位，便于图片显示位置调整
                CenteredImageSpan centeredImageSpan = new CenteredImageSpan(mContext.getResources().getDrawable(R.mipmap.icon_home_new_customer_notice));
                spannableString1.setSpan(centeredImageSpan, spannableString1.length() - 1, spannableString1.length(), 0);
                spannableString1.append(item.getMpName());
                holder.setText(R.id.tv_home_new_customer_address, spannableString1);
            }else {
                holder.setGone(R.id.iv_new_customer_notice_flag, false);
                holder.setText(R.id.tv_home_new_customer_address, mpName);
            }
            TextView tvPrice = holder.getView(R.id.tv_new_customer_go_shopping_real_price);
            if (textIsBold){
                tvPrice.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
            }else {
                tvPrice.setTypeface(Typeface.DEFAULT);
            }
            if (textSize>0){
                tvPrice.setTextSize(ScreenUtil.px2dp(textSize));
            }
            tvPrice.setText(getPrice("" + PriceUtils.zHuan2(realPrice)));

            holder.setOnClickListener(R.id.ll_new_customer_item, v -> {
                WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                widgetsGoodsCommonsHelper.clickItem(categoryProductEntityToListObj(item));
            }).setOnClickListener(R.id.rlAdd, v -> {
                if (!AccountHelper.getInstance().isLogin()) {
                    // 登录/注册
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, null);
                }else{
                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                    int[] location = new int[2];
                    holder.getView(R.id.rlAdd).getLocationOnScreen(location);
                    //增加加购动效需点击位置
                    widgetsGoodsCommonsHelper.addCartNew(categoryProductEntityToListObj(item), location);
                }
            });
            TextView tvPrice2 = holder.getView(R.id.tv_new_customer_go_shopping_target_price);
            if (item.getStrikeThroughPrice() != null && !item.getStrikeThroughPrice().isEmpty()){
                tvPrice2.setVisibility(View.VISIBLE);
                tvPrice2.setText(item.getStrikeThroughPrice());
            }else {
                tvPrice2.setVisibility(View.GONE);
            }
            tvPrice2.setPaintFlags(tvPrice2.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }
    }
    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        if (price.indexOf(".") == -1) {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), 0, price.length(), 0);
        } else {
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), 0, price.indexOf("."), 0);
        }
        return spanColor;
    }
    public Bitmap zoomImg(Bitmap bm, int newWidth, int newHeight) {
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

    /**
     * 获取商品列表
     */
    @SuppressLint("CheckResult")
    private void getGoods(BaseViewHolderExt helper,PlatformPageMultiItem multiItem) {
        String cityCode = ShareInfo.getInstance().getCityCode();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        String areaCode = ShareInfo.getInstance().getAreaCode();
        String positioner = ShareInfo.getInstance().getPositioner();
        if (TextUtils.isEmpty(positioner) || latLng == null || TextUtils.isEmpty(areaCode) || TextUtils.isEmpty(cityCode)) {
            return;
        }
        RetrofitClient.getInstance().getNewApiService()
                .getProductNewCustomer(goodsId, positioner, mPageNum,100)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    if(result == null || result.getListObj() == null || result.getListObj().size() == 0){
                        if(mPageNum == 1){
                            if (customerNewTryBuyViewAdapter != null){
                                customerNewTryBuyViewAdapter.setNewData(null);
                            }
                            if (mCmsHomeAdapter != null){
                                mCmsHomeAdapter.removeItem(multiItem);
                            }
                        }
                    }else {
                        if (mPageNum == 1){
                            //设置标题
                            setProviderTitle(helper,multiItem.getModuleListBean().getTemplateVariable());
                        }
                        //获取价格再一起显示
                        getPriceStockList(result.getListObj());
                    }
                }, throwable -> {
                    if(mPageNum == 1){
                        if (customerNewTryBuyViewAdapter != null){
                            customerNewTryBuyViewAdapter.setNewData(null);
                        }
                        if (mCmsHomeAdapter != null){
                            mCmsHomeAdapter.removeItem(multiItem);
                        }
                    }
                    Log.v("daasssaa", "==" + throwable.getMessage());
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getGoodsCount(){
        List<GoodModuleDataBean.ListObj> listObj = customerNewTryBuyViewAdapter.getData();
        StringBuilder ids = new StringBuilder();
        for (int i = 0, len = listObj.size(); i < len; i++) {
            GoodModuleDataBean.ListObj entity = listObj.get(i);
            if (i != 0) {
                ids.append(",");
            }
            ids.append(entity.getMpId());
        }
        String storePositions = ShareInfo.getInstance().getPositioner();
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
                    if (result.isSuccess() && !cartCountMap.isEmpty()) {
                        for (GoodModuleDataBean.ListObj entity : listObj) {
                            String key = entity.getMpId() + "";
                            if (cartCountMap.containsKey(key)) {
                                if(cartCountMap.get(key) != null){
                                    entity.setQuantityInCart(cartCountMap.get(key).intValue());
                                }
                            }
                        }
                        //customerNewTryBuyViewAdapter.setNewData(mCatList);
                        customerNewTryBuyViewAdapter.notifyDataSetChanged();
                    }
                }, throwable -> {
                    ToastUtil.alertCenter(mFragment.requireContext(), throwable.getMessage());
                });
    }

    /**
     * 获取对应商品的实时价格
     * @param listObj
     */
    @SuppressLint("CheckResult")
    public void getPriceStockList(List<GoodModuleDataBean.ListObj> listObj) {
        List<GoodModuleDataBean.ListObj> targetList = new ArrayList<>();
        ArrayList<String> goodsIdList = new ArrayList<>();
        for (GoodModuleDataBean.ListObj obj : listObj) {
            goodsIdList.add(obj.getMpId()+"");
        }
        String goodsId = String.join(",", goodsIdList);
        RetrofitClient.getInstance()
                .getNewApiService()
                .pricestock(goodsId, SysGlobal.getAreaCode(), "2", "7", "3", "1")
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result != null && result.getData() != null){
                        int i = 0;
                        for (GoodModuleDataBean.ListObj obj : listObj) {
                            targetList.add(i, choiceSaleAction(listObj,obj,result.getData(),i));
                            i++;
                        }
                    }

                    if (mPageNum == 1){
                        mCatList.clear();
                        customerNewTryBuyViewAdapter.setNewData(targetList);
                    }else {
                        customerNewTryBuyViewAdapter.addData(targetList);
                    }
                    mCatList.addAll(targetList);
                    customerNewTryBuyViewAdapter.notifyDataSetChanged();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }
    private GoodModuleDataBean.ListObj choiceSaleAction(List<GoodModuleDataBean.ListObj> targetList, GoodModuleDataBean.ListObj obj, List<PriceNewBean.Data> list, int targetNum){
        for(int i = 0 ; i < list.size(); i++){
            PriceNewBean.Data entity = list.get(i);
            if(entity != null){
                if((entity.getMpId()+"").equals(obj.getMpId())){
                    obj.setStockNum(entity.getStockNum()+"");
                    obj.setPrice(entity.getSalePriceWithTax()+"");
                    obj.setMarketPrice(entity.getMarketPrice()+"");
                    obj.setContentType(entity.getUnit()+"");
                    obj.setHermesType(entity.getHermesType());
                    targetList.set(targetNum,obj);
                    Log.d(TAG,"stockNum:"+obj.getStockNum()+":price:"+obj.getPrice());
                }
            }
        }
        return obj;
    }
    private GoodModuleDataBean.ListObj categoryProductEntityToListObj(GoodModuleDataBean.ListObj entityParam){
        GoodModuleDataBean.ListObj listObj = new GoodModuleDataBean.ListObj();
        if(entityParam != null){
                if(entityParam.getBrandId() != null){
                    listObj.setBrandId(entityParam.getBrandId());
                }
            listObj.setBrandName(!"null".equals(entityParam.getBrandName()) && (null != entityParam.getBrandName()) ?entityParam.getBrandName():"");
            listObj.setCalculationUnit(!"null".equals(entityParam.getContentType()) && (null != entityParam.getContentType())?entityParam.getContentType():"");
            if(0 != entityParam.getCategoryId()){
                listObj.setCategoryId(entityParam.getCategoryId());
            }
            listObj.setCategoryName(!"null".equals(entityParam.getCategoryName()) && (null != entityParam.getCategoryName()) ?entityParam.getCategoryName():"");
            if(null != entityParam.getScripts()){
                if(null != entityParam.getScripts().get(0)){
                    if("null".equals(entityParam.getScripts().get(0).getScriptName())){
                        listObj.setChannel(entityParam.getScripts().get(0).getScriptName().toString());
                    }
                }
            }
            listObj.setCode(!"null".equals(entityParam.getCode())
                    && null != entityParam.getCode()
                    ? entityParam.getCode():"");
            if(0 != entityParam.getCompanyId()){
                listObj.setCompanyId(entityParam.getCompanyId());
            }

            listObj.setContentType(!"null".equals(entityParam.getCode())
                    && null != entityParam.getCode()
                    ?entityParam.getCode()+"":"");
            listObj.setCustomDesc(!"null".equals(entityParam.getCategoryName())
                    && null != entityParam.getCategoryName()
                    ?entityParam.getCategoryName():"");
            listObj.setCustomName(!"null".equals(entityParam.getMerchantName())
                    && null != entityParam.getMerchantName()
                    ?entityParam.getMerchantName():"");
            listObj.setCustomPic(!"null".equals(entityParam.getStoreName())
                    && null != entityParam.getStoreName()
                    ?entityParam.getStoreName():"");
            listObj.setDataType(!"null".equals(entityParam.getDataType())
                    && null != entityParam.getDataType()
                    ?entityParam.getDataType():"");
                listObj.setExist(entityParam.getExist());

            listObj.setFrontCategorySet(entityParam.getFrontCategorySet());
            listObj.setH5DetailUrl(!"null".equals(entityParam.getPicUrl())
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl().toString():"");
            listObj.setIconTexts(!"null".equals(entityParam.getThirdCode())
                    && null != entityParam.getThirdCode()
                    ?entityParam.getThirdCode().toString():"");
            listObj.setIconUrls(!"null".equals(entityParam.getPicUrl())
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl().toString():"");
            listObj.setLackOfStock(!"null".equals(entityParam.getPicUrl())
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl().toString():"");
            listObj.setLinkUrl(!"null".equals(entityParam.getPicUrl())
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl().toString():"");

                listObj.setLiveStatus(entityParam.getLiveStatus()+"");


                listObj.setMarketPrice(entityParam.getMarketPrice() + "");



            listObj.setMerchantId(entityParam.getMerchantId());

            listObj.setMerchantName(!"null".equals(entityParam.getMerchantName())
                    && null != entityParam.getMerchantName()
                    ?entityParam.getMerchantName().toString():"");

            listObj.setMpId(entityParam.getMpId()+"");
            listObj.setModuleId(entityParam.getMmpId()+"");
            listObj.setMpCode(entityParam.getMpId()+"");

            listObj.setMpName(!"null".equals(entityParam.getMpName())
                    && null != entityParam.getMpName()
                    ?entityParam.getMpName():"");
            listObj.setStoreName(!"null".equals(entityParam.getStoreName())
                    && null != entityParam.getStoreName()
                    ?entityParam.getStoreName():"");
            listObj.setMpType(entityParam.getMpType());
            listObj.setMpsId(entityParam.getMpId()+"");
            listObj.setPcDetailUrl(!"null".equals(entityParam.getPicUrl())
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl():"");
            listObj.setPicUrl(!"null".equals(entityParam.getPicUrl())
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl():"");
            listObj.setPlayTime(!"null".equals(entityParam.getPicUrl()+"")
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl()+"":"");
            listObj.setPositiveRate(entityParam.getPositiveRate());
            listObj.setPrice(entityParam.getPrice()+"");

            listObj.setProductId(entityParam.getBrandId()+"");
            listObj.setProductOperateType(!"null".equals(entityParam.getCode())
                    && null != entityParam.getCode()
                    ?entityParam.getCode()+"":"");
            listObj.setMpsId(entityParam.getMpId() + "");
            listObj.setPromEndDate(entityParam.getPromEndDate()+"");
            listObj.setPromStartDate(entityParam.getPromStartDate());

            listObj.setPromType(!"null".equals(entityParam.getPicUrl())
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl()+"":"");

            listObj.setPromotionId(!"null".equals(entityParam.getPicUrl())
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl()+"":"");
            listObj.setPromotionInfoExtVO(!"null".equals(entityParam.getPicUrl())
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl():"");

            listObj.setPromotionPrice(entityParam.getPrice()+"");
            listObj.setPromotionType(!"null".equals(entityParam.getThirdCode())
                    && null != entityParam.getThirdCode()
                    ?entityParam.getThirdCode()+"":"");
                listObj.setRate(entityParam.getRate());
                listObj.setRatingCount(entityParam.getRatingCount());
            if(0 != entityParam.getCategoryId()){
                listObj.setRootCategoryId(entityParam.getCategoryId()+"");
            }

            listObj.setRootCategoryName(!"null".equals(entityParam.getCategoryName())
                    && null != entityParam.getCategoryName()
                    ?entityParam.getCategoryName():"");
            listObj.setRootCategoryPictureUrl(!"null".equals(entityParam.getPicUrl())
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl():"");
            listObj.setRootCategorySort(!"null".equals(entityParam.getCategoryName())
                    && null != entityParam.getCategoryName()
                    ?entityParam.getCategoryName():"");

                listObj.setSortValue(entityParam.getSortValue()+"");


            listObj.setStandard(!"null".equals(entityParam.getStandard())
                    && null != entityParam.getStandard()
                    ?entityParam.getStandard():"");

                listObj.setStatus(entityParam.getStatus());



                listObj.setStockNum(entityParam.getStockNum());


            if(0 != entityParam.getStoreId()){
                listObj.setStoreId(entityParam.getStoreId());
            }

            listObj.setStoreName(!"null".equals(entityParam.getStoreName())
                    && null != entityParam.getStoreName()
                    ?entityParam.getStoreName():"");
            listObj.setLogoUrl(!"null".equals(entityParam.getPicUrl())
                    && null != entityParam.getPicUrl()
                    ?entityParam.getPicUrl():"");
            listObj.setMerchantRate(!"null".equals(entityParam.getMerchantName())
                    && null != entityParam.getMerchantName()
                    ?entityParam.getMerchantName()+"":"");
            listObj.setThirdCode(!"null".equals(entityParam.getThirdCode())
                    && null != entityParam.getThirdCode()
                    ?entityParam.getThirdCode()+"":"");
            if(null != entityParam.getPicUrl()){
                if("null".equals(entityParam.getPicUrl())){
                    listObj.setVideoUrl(entityParam.getPicUrl());
                }
            }

                listObj.setVolume4sale(entityParam.getVolume4sale()+"");


                listObj.setTypeOfProduct(entityParam.getMpType());// 规格类型  0单规格  >0多规格



                listObj.setMpsId(entityParam.getMpId()+"");


            listObj.setExtField5(!"null".equals(entityParam.getMerchantName())
                    && null != entityParam.getMerchantName()
                    ?entityParam.getMerchantName():"");
            //是联盛团商品
                listObj.setIsLianSheng(entityParam.getIsLianSheng());
            //团长佣金

                listObj.setCaptainCommission(entityParam.getCaptainCommission());


            //起送价

                listObj.setMinPrice(entityParam.getMinPrice());

            //店铺营业状态
            if(null != entityParam.getCode()){
                if(!"null".equals(entityParam.getCode())){
                    listObj.setCode(entityParam.getCode());
                }
            }
            //为0就是普通模式，为1是进店模式
                listObj.setInStoreFlag(entityParam.getInStoreFlag());
            //2:准时达
            if(0 != entityParam.getDeliveryType()){
                listObj.setDeliveryType(entityParam.getDeliveryType());
            }
            //  已加车个数
            listObj.setQuantityInCart(entityParam.getQuantityInCart());
            //首页橱窗栏目
            listObj.setIndex(!"null".equals(entityParam.getIndex())
                    && null != entityParam.getIndex()
                    ?entityParam.getIndex():"");
                listObj.setMinPrice(entityParam.getMinPrice());

        }
        return listObj;
    }
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCartNumberEvent(CartNumberEvent event) {
        LogUtils.d(TAG,"首页商品列表: onCartNumberEvent2");
        if(customerNewTryBuyViewAdapter!= null && customerNewTryBuyViewAdapter.getData()!= null && !customerNewTryBuyViewAdapter.getData().isEmpty()){
            getGoodsCount();
        }
    }
    private void setDeliveryLabel(TextView textView, int deliveryTags) {
        if (0 == deliveryTags) {
            textView.setVisibility(View.GONE);
            return;
        }
        // 1:极速达
        //2:准时达
        //3:全城配
        //4:全球购
        textView.setVisibility(View.VISIBLE);

        switch (deliveryTags) {
            case 1:
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagFastDelivery);
                textView.setText(R.string.fast_delivery);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f0071dc_r3));
                break;
            case 2:
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagHalfDayDelivery);
                textView.setText(R.string.half_day_delivery);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f54b92a_r3));
                break;
            case 3:
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagCityWideDelivery);
                textView.setText(R.string.city_wide_delivery);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f8e360d_r3));
                break;
            case 4:
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagWalCertificated);
                textView.setText(R.string.wal_certificated);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7ff16e0d_r3));
                break;
            default:
                TextViewCompat.setTextAppearance(textView, R.style.ProductItemSalesTagGlobalPurchasing);
                textView.setText(R.string.global_purchasing);
                textView.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_line_7f6a00b4_r3));
                break;
        }
    }
}
