package cn.walmart.app.platform.home.provider;

import static cn.walmart.app.utils.AppCommonValueUtils.getRealPirce;
import static cn.walmart.app.utils.AppCommonValueUtils.setTextPriceNoUnit;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ImageSpan;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ObjectUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import cn.walmart.app.LinkDataUtil;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.GoodsListItemBean;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.category.CategoryProductsPriceEntity;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.order.myorder.NoScrollLayoutManager;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.LinkBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.PriceNewBean;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.StoreModuleDataBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.platform.home.widget.WidgetsGoodsCommonsHelper;
import cn.walmart.app.utils.AppCommonValueUtils;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.OtfUtil;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.HorizontalGridLayoutDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 新人尝鲜价  没有分页
 */
public class CustomerNewTryBuyProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private final BaseFragment mFragment;
    //背景色
    String pageBgColor;
    private String TAG = "CustomerNewTryBuyProvider";
    private CmsHomeAdapter mCmsHomeAdapter;
    private CustomerNewListAdapter mAdapter;
    private CustomerNewTryBuyViewAdapter mAdapterOne;
    private RecyclerView mRecyclerView;
    private int mPageNum = 1;
    private int itemRadius;
    private int picRadius;
    private String addButtonColor;
    private boolean textIsBold;//文本样式 是否加粗
    private int textSize;//文字大小
    private boolean showHermesLabel;//是否展示营销标签 控制 ：满促、优惠券 标签
    private boolean showCorner;//商品角标；（仅控制： 右上角、左上角位置标签）
    private boolean showLinePrice;//是否显示划线价

    public CustomerNewTryBuyProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    public CustomerNewTryBuyProvider(BaseFragment mFragment, CmsHomeAdapter mCmsHomeAdapter) {
        this.mFragment = mFragment;
        this.mCmsHomeAdapter = mCmsHomeAdapter;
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
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        pageBgColor = item.getModuleListBean().getPageBgColor();
        //获取样式
        ReleasePageBean.ModuleListBean moduleListBean = item.getModuleListBean();
        TemplateVariableBean templateVariableBean = moduleListBean.getTemplateVariable();
        showCorner = templateVariableBean.isShowCorner();
        showHermesLabel = templateVariableBean.isShowHermesLabel();
        showLinePrice = templateVariableBean.isShowLinePrice();
        //设置商品列表
        int rowNum = templateVariableBean.getRowNum();//行数
        /*mRecyclerView = helper.getView(R.id.rvList);
        if (rowNum == 1){
            mRecyclerView.setLayoutManager(new NoScrollLayoutManager(mContext,RecyclerView.HORIZONTAL,false));
            if (mRecyclerView.getItemDecorationCount() == 0){
                mRecyclerView.addItemDecoration(new HorizontalGridLayoutDecoration(ScreenUtil.dp2px(12f), ScreenUtil.dp2px(4f)));
            }
        }else {
            mRecyclerView.setLayoutManager(new NoScrollLayoutManager(mContext));
            if (mRecyclerView.getItemDecorationCount() > 0){
                mRecyclerView.removeItemDecorationAt(0);
            }
        }*/
        mPageNum = 1;
        if (templateVariableBean.getTextStyle() == 1) {
            textIsBold = false;
        } else {
            textIsBold = true;
        }
        itemRadius = templateVariableBean.getGoodsBorderRadius();
        picRadius = templateVariableBean.getImgBorderRadius();
        addButtonColor = templateVariableBean.getBuyButtonColor();
        textSize = templateVariableBean.getTextSize();
        /*if (CmsHomeAdapter.isHttp) {//避免removeItem的时候，接口重复请求
            getGoods(helper, item, rowNum);
        }
        if (mPageNum == 1) {
            setProviderTitle(helper, item.getModuleListBean().getTemplateVariable());
        }*/
        bindGoodsList(helper,item);
    }
    private List<Long> moduleIds = new ArrayList<>();
    private void bindGoodsList(BaseViewHolderExt helper, PlatformPageMultiItem item){
        //Log.e(TAG, moduleIds.toString()+"--bindGoodsList: --"+item.getModuleListBean().getId());
        //if (!moduleIds.contains(item.getModuleListBean().getId())){
            Log.e(TAG, "--bindGoodsList: --"+item.getModuleListBean().getId());
            moduleIds.add(item.getModuleListBean().getId());
            TemplateVariableBean templateVariableBean = item.getModuleListBean().getTemplateVariable();
            setProviderTitle(helper,templateVariableBean);
            getGoods(helper,item,templateVariableBean.getRowNum());
        //}
    }
    public void setMultiItem(BaseViewHolderExt helper, int row,List<GoodModuleDataBean.ListObj> listObj) {
        RecyclerView mRecyclerView = helper.getView(R.id.rvList);
        mRecyclerView.setLayoutManager(new NoScrollLayoutManager(mContext));
        List<List<GoodModuleDataBean.ListObj>> goodListList = new ArrayList<>();
        if (row > 1){
            int clown = ((listObj.size() - 1) / row) + 1;
            int start = -1;
            for (int r = 1; r <= row; r++) {
                ArrayList<GoodModuleDataBean.ListObj> childList = new ArrayList();
                for (int index = 0; index < listObj.size(); index++) {
                    if (index > start && index < r * clown) {
                        start = index;
                        childList.add(listObj.get(index));
                    }
                }
                goodListList.add(childList);
            }
        }else {
            goodListList.add(listObj);
        }
        CustomerNewListAdapter mAdapter = new CustomerNewListAdapter(goodListList);
        mRecyclerView.setAdapter(mAdapter);
        /*getGoodsPrice(mRecyclerView,mAdapter,listObj);*/
    }

    /**
     * 设置标题
     */
    private void setProviderTitle(BaseViewHolderExt helper, TemplateVariableBean templateVariableBean) {
        if (helper == null || templateVariableBean == null) return;
        boolean isShowTitle = templateVariableBean.getShowTitle();//是否显示标题
        ConstraintLayout clTitle = helper.getView(R.id.clTitle);
        if (isShowTitle) {
            //标题
            ImageView ivTitle = helper.getView(R.id.ivTitle);
            TextView tvTitle = helper.getView(R.id.tvTitle);
            int titleStyle = templateVariableBean.getTitleStyle();//标题样式
            if (titleStyle == 2) {
                String titleImg = templateVariableBean.getTitleImg();//标题图片
                Glide.with(mFragment).load(titleImg).into(ivTitle);
                tvTitle.setVisibility(View.GONE);
                ivTitle.setVisibility(View.VISIBLE);
            } else {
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
            if (isShowLink) {
                LinkBean linkBean = templateVariableBean.getLink();//跳转链接
                String linkColor = templateVariableBean.getLinkColor();//链接颜色
                tvMore.setTextColor(Color.parseColor(linkColor));
                tvMore.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        LinkDataUtil.setLinkClick(mFragment, linkBean);
                    }
                });
                tvMore.setVisibility(View.VISIBLE);
            } else {
                tvMore.setVisibility(View.GONE);
            }
            clTitle.setVisibility(View.VISIBLE);
        } else {
            clTitle.setVisibility(View.GONE);
        }
    }
    /*private void setMultiItem(BaseViewHolderExt helper, int row,List<GoodModuleDataBean.ListObj> list){
        List<List<GoodModuleDataBean.ListObj>> goodListList = new ArrayList<>();
        if (row == 1) {
            mAdapterOne = new CustomerNewTryBuyViewAdapter(list);
            //goodListList.add(list);
            mRecyclerView.setAdapter(mAdapterOne);
        } else {
            int clown = ((list.size() - 1) / row) + 1;
            int start = -1;
            for (int r = 1; r <= row; r++) {
                ArrayList<GoodModuleDataBean.ListObj> childList = new ArrayList();
                for (int index = 0; index < list.size(); index++) {
                    if (index > start && index < r * clown) {
                        start = index;
                        childList.add(list.get(index));
                    }
                }
                goodListList.add(childList);
            }
            if (mAdapter == null){
                mAdapter = new CustomerNewListAdapter(null);
            }
            mRecyclerView.setAdapter(mAdapter);
            mAdapter.setNewData(goodListList);
        }
    }*/


    /**
     * 获取商品列表
     */
    @SuppressLint("CheckResult")
    private void getGoods(BaseViewHolderExt helper, PlatformPageMultiItem multiItem, int row) {
        String positioner = ShareInfo.getInstance().getPositioner();
        if (TextUtils.isEmpty(positioner)) {
            return;
        }
        RetrofitClient.getInstance().getNewApiService()
                .getProductNewCustomer(multiItem.getModuleListBean().getId(), positioner, mPageNum, 100)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    if (result == null || result.getListObj() == null || result.getListObj().size() == 0) {
                        if (mPageNum == 1) {
                            helper.getView(R.id.clTitle).setVisibility(View.GONE);
                            if (mCmsHomeAdapter != null) {
                                mCmsHomeAdapter.removeItem(multiItem);
                            }
                        }
                    } else {
                        //获取价格再一起显示
                        getGoodsPrice(helper,result.getListObj(), multiItem.getModuleListBean().getTemplateVariable().getRowNum(),multiItem.getModuleListBean().getId());
                    }
                }, throwable -> {
                    if (mPageNum == 1) {
                        if (mCmsHomeAdapter != null) {
                            mCmsHomeAdapter.removeItem(multiItem);
                        }
                    }
                    Log.v("daasssaa", "==" + throwable.getMessage());
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取实时价格
     *
     * @param list
     */
    @SuppressLint("CheckResult")
    private void getGoodsPrice(BaseViewHolderExt helper,List<GoodModuleDataBean.ListObj> list, int row,long moduleId) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < list.size(); i++) {
            if (i == list.size() - 1) {
                sb.append(list.get(i).getMpId());
            } else {
                sb.append(list.get(i).getMpId()).append(",");
            }
        }
        if (!sb.toString().isEmpty()) {
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .getProductPrice(sb.toString(), ShareInfo.getInstance().getAreaCode(),
                            ShareInfo.getInstance().getPositioner())
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(result -> {
                        if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                            List<CategoryProductsPriceEntity> productsPrice = result.getData();
                            for (GoodModuleDataBean.ListObj obj : list) {//商品列表匹配价格
                                String id = obj.getMpId();
                                for (CategoryProductsPriceEntity entity : productsPrice) {
                                    String id2 = String.valueOf(entity.getMpId());
                                    if (id2.equals(id)) {
                                        obj.setHermesType(String.valueOf(entity.hermesType));
                                        double price = getRealPirce(entity.salePriceWithTax, String.valueOf(entity.memberPrice), String.valueOf(entity.hermesPrice));
                                        obj.setPrice(String.valueOf(price));
                                        obj.setOptionTagList(entity.optionTagList);
                                        obj.setCouponTagList(entity.couponTagList);
                                        obj.setScripts(entity.getScripts());
                                        obj.setStockNum("" + entity.stockNum);
                                        obj.setUnit(entity.unit);
                                        //商品item的相关样式
                                        obj.setItemRadius(itemRadius);
                                        obj.setPicRadius(picRadius);
                                        obj.setAddButtonColor(addButtonColor);
                                        obj.setTextIsBold(textIsBold);
                                        obj.setTextSize(textSize);
                                        obj.setShowHermesLabel(showHermesLabel);
                                        obj.setShowCorner(showCorner);
                                        obj.setShowLinePrice(showLinePrice);
                                        if (entity.strikeThroughPrice != null) {
                                            obj.setStrikeThroughPrice(String.valueOf(entity.strikeThroughPrice));
                                        }
                                        break;
                                    }
                                }

                            }
                            CustomerNewTryBuyProvider.this.setMultiItem(helper,row,list);
                        }
                    }, throwable -> {
                        CustomerNewTryBuyProvider.this.setMultiItem(helper,row,list);
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
        if (moduleIds.contains(moduleId)){
            moduleIds.remove(moduleId);
        }
    }

    /**
     * 新人尝鲜价
     */
    public class CustomerNewListAdapter extends BaseQuickAdapter<List<GoodModuleDataBean.ListObj>, BaseViewHolder> {

        public CustomerNewListAdapter(List<List<GoodModuleDataBean.ListObj>> data) {
            super(R.layout.item_main_nav_list,data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolder holder, List<GoodModuleDataBean.ListObj> data) {
            RecyclerView childList = holder.getView(R.id.rvMainNav);
            if (data != null && data.size() > 0) {
                childList.setLayoutManager(new NoScrollLayoutManager(mContext, RecyclerView.HORIZONTAL, false));
                CustomerNewTryBuyViewAdapter mAdapter = new CustomerNewTryBuyViewAdapter(data);
                //计算item的间距
                int screenW = ScreenUtil.getDisplayWidth();
                int space = ScreenUtil.dp2px(4f);
                int subWidth = ScreenUtil.dp2px(104f) * data.size() + ScreenUtil.dp2px(24f) + (space * (data.size() - 1));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(subWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
                holder.itemView.setLayoutParams(lp);
                childList.addItemDecoration(new HorizontalGridLayoutDecoration(ScreenUtil.dp2px(12f), space));
                childList.setAdapter(mAdapter);
                mAdapter.setNewData(data);
            }
        }
    }

    public class CustomerNewTryBuyViewAdapter extends BaseQuickAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> {
        public CustomerNewTryBuyViewAdapter(@Nullable List<GoodModuleDataBean.ListObj> data) {
            super(R.layout.home_new_customer_adapter_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, GoodModuleDataBean.ListObj item) {
            ImageView imageView = holder.getView(R.id.iv_home_new_customer_shopping);
            if (null != item.getPicUrl() && !"null".equals(item.getPicUrl())) {
                if (item.getPicRadius() > 0) {
                    RequestOptions options = new RequestOptions().transform(new RoundedCorners(item.getPicRadius()));
                    Glide.with(mContext).applyDefaultRequestOptions(options).load(item.getPicUrl()).placeholder(R.drawable.image_product_placeholder).into(imageView);
                } else {
                    Glide.with(mContext).load(item.getPicUrl()).placeholder(R.drawable.image_product_placeholder).into(imageView);
                }
            }
            ImageView ivAddCart = holder.getView(R.id.ivAddBack);
            if (TextUtils.isEmpty(item.getAddButtonColor())) {
                ivAddCart.setColorFilter(Color.parseColor(item.getAddButtonColor()), PorterDuff.Mode.SRC_IN);
            }
            TextView tv_goods_count = holder.getView(R.id.tv_goods_count);
            if (item.getQuantityInCart() > 0) {
                int count = item.getQuantityInCart();
                if (count > 99) {
                    tv_goods_count.setText("99+");
                    tv_goods_count.setVisibility(View.VISIBLE);
                } else if (count > 0) {
                    tv_goods_count.setText(String.valueOf(count));
                    tv_goods_count.setVisibility(View.VISIBLE);
                } else {
                    tv_goods_count.setVisibility(View.GONE);
                }
            } else {
                tv_goods_count.setVisibility(View.GONE);
            }
            if (TextUtils.isEmpty(item.getStockNum()) || Double.parseDouble(item.getStockNum()) <= 0) {
                holder.getView(R.id.rlAdd).setEnabled(false);
                holder.getView(R.id.rlAdd).setAlpha(0.4f);
                holder.getView(R.id.iv_home_new_customer_shopping).setAlpha(0.6f);
                holder.getView(R.id.tv_new_customer_failure_state).setVisibility(View.VISIBLE);
            } else {
                holder.getView(R.id.rlAdd).setEnabled(true);
                holder.getView(R.id.rlAdd).setAlpha(1f);
                holder.getView(R.id.iv_home_new_customer_shopping).setAlpha(1f);
                holder.getView(R.id.tv_new_customer_failure_state).setVisibility(View.GONE);
            }


            String mpName = "";
            if (!TextUtils.isEmpty(item.getMpName())) {
                mpName = item.getMpName();
            }
            //角标
            String nameHeadTag = "";
            ImageView ivLeftTop = holder.getView(R.id.ivIconLT);
            ImageView ivRightTop = holder.getView(R.id.ivIconRT);
            ImageView priceTag = holder.getView(R.id.iv_icon_price);
            List<GoodModuleDataBean.ListObj.ScriptBean> scriptBeans = item.getScripts();
            if (scriptBeans != null && !scriptBeans.isEmpty()) {
                for (GoodModuleDataBean.ListObj.ScriptBean beans : scriptBeans) {
                    switch (beans.getDisplayType()) {
                        case 1://左上
                            setImageUri(ivLeftTop, beans.getScriptIconUrl(),item.isShowCorner());
                            break;
                        case 2://右上
                            setImageUri(ivRightTop, beans.getScriptIconUrl(),item.isShowCorner());
                            break;
                        case 4://价格前
                            setImageUri(priceTag, beans.getScriptIconUrl(),true);
                            break;
                        case 3://名称前
                            if (!StringUtil.isEmpty(beans.getScriptIconUrl())) {
                                nameHeadTag = beans.getScriptIconUrl();
                            }
                            break;
                    }
                }
            } else {
                ivLeftTop.setVisibility(View.GONE);
                ivRightTop.setVisibility(View.GONE);
                priceTag.setVisibility(View.GONE);
            }
            TextView tvName = holder.getView(R.id.tvGoodsName);
            if ("1400".equals(item.getHermesType())) {//是否有新人价标签
                String spaceStr = "";
                if (TextUtils.isEmpty(nameHeadTag)) {
                    spaceStr = "  ";
                } else {
                    spaceStr = "   ";
                }
                SpannableString sb = new SpannableString(spaceStr + mpName);
                Drawable drawable = Objects.requireNonNull(ContextCompat.getDrawable(mContext,
                        R.mipmap.icon_home_new_customer_notice));
                drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
                //imageSpan使用drawable
                ImageSpan imageSpan = new ImageSpan(drawable);
                sb.setSpan(imageSpan, 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                if (!TextUtils.isEmpty(nameHeadTag)) {
                    Glide.with(mContext)
                            .asBitmap()
                            .load(nameHeadTag)
                            .into(new CustomTarget<Bitmap>() {
                                @Override
                                public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                    BitmapDrawable drawable = new BitmapDrawable(mContext.getResources(), resource);
                                    int flagWidth = tvName.getResources().getDimensionPixelSize(R.dimen.dp_28);
                                    int flagHeight = tvName.getResources().getDimensionPixelSize(R.dimen.dp_16);
                                    drawable.setBounds(0, 0, flagWidth, flagHeight);
                                    //imageSpan使用drawable
                                    ImageSpan imageSpan2 = new ImageSpan(drawable, ImageSpan.ALIGN_BASELINE);
                                    sb.setSpan(imageSpan2, 1, 2, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                                    tvName.setText(sb);
                                }

                                @Override
                                public void onLoadCleared(@Nullable Drawable placeholder) {
                                }
                            });
                } else {
                    tvName.setText(sb);
                }
            } else {
                if (TextUtils.isEmpty(nameHeadTag)) {
                    tvName.setText(mpName);
                } else {
                    // 使用Glide加载网络图片，并在加载成功后创建ImageSpan
                    Glide.with(mContext)
                            .asBitmap()
                            .load(nameHeadTag)
                            .into(new CustomTarget<Bitmap>() {
                                @Override
                                public void onResourceReady(Bitmap resource, Transition<? super Bitmap> transition) {
                                    BitmapDrawable drawable = new BitmapDrawable(mContext.getResources(), resource);
                                    //drawable.setBounds(0, 0, ScreenUtil.dp2px(drawable.getMinimumWidth()), ScreenUtil.dp2px(15f));
                                    int flagWidth = tvName.getResources().getDimensionPixelSize(R.dimen.dp_28);
                                    int flagHeight = tvName.getResources().getDimensionPixelSize(R.dimen.dp_16);
                                    drawable.setBounds(0, 0, flagWidth, flagHeight);
                                    SpannableString sb = new SpannableString("  " + item.getMpName());
                                    //imageSpan使用drawable
                                    ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_BASELINE);
                                    sb.setSpan(imageSpan, 0, 1, Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                                    tvName.setText(sb);
                                }

                                @Override
                                public void onLoadCleared(@Nullable Drawable placeholder) {
                                }
                            });
                }
            }
            //标签
            if (item.isShowHermesLabel()) {
                setDeliveryAndCouponLayout(holder,item);

                /*String moneyCardDesc = "";//省钱卡标签 leve 1
                String commonCouponDesc1 = "";//优惠券标签 leve 2
                String commonCouponDesc2 = "";//优惠券标签 leve 2
                String saleCouponDesc1 = "";//促销标签 leve 3
                String saleCouponDesc2 = "";//促销标签 leve 3
                //（省钱卡，券）、（省钱卡，促销标签）、（券，促销标签）、（券，券）、（促销标签，促销标签）
                //促销标签
                if (item.optionTagList != null && item.optionTagList.size() > 0) {
                    String tag = item.optionTagList.get(0).tagDesc;
                    if (!TextUtils.isEmpty(tag)) {
                        saleCouponDesc1 = tag;
                    }
                }
                //券
                if (null != item.getCouponTagList() && !item.getCouponTagList().isEmpty()) {
                    ArrayList<CategoryProductsPriceEntity.CouponTag> moneyCardList = new ArrayList<>();
                    ArrayList<CategoryProductsPriceEntity.CouponTag> couponList = new ArrayList<>();
                    for (int i = 0; i < item.getCouponTagList().size(); i++) {
                        CategoryProductsPriceEntity.CouponTag couponTAGItem = item.getCouponTagList().get(i);
                        if (couponTAGItem.isInterestCard == 1) {//省钱卡
                            moneyCardList.add(couponTAGItem);
                        } else {
                            couponList.add(couponTAGItem);
                        }
                    }
                    if (!moneyCardList.isEmpty()) {
                        moneyCardDesc = moneyCardList.get(0).tagDesc;
                    }
                    if (!couponList.isEmpty()) {
                        commonCouponDesc1 = couponList.get(0).tagDesc;
                    }
                    if (TextUtils.isEmpty(saleCouponDesc1) && couponList.size() > 1) {
                        commonCouponDesc2 = couponList.get(1).tagDesc;
                    }
                    if (TextUtils.isEmpty(moneyCardDesc) && TextUtils.isEmpty(commonCouponDesc1) && item.optionTagList != null && item.optionTagList.size() > 1) {
                        saleCouponDesc2 = item.optionTagList.get(1).tagDesc;
                    }
                }
                //（省钱卡，券）、（省钱卡，促销标签）、（券，促销标签）、（券，券）、（促销标签，促销标签）
                if (TextUtils.isEmpty(moneyCardDesc)) {
                    holder.setGone(R.id.ll_coupon_save, false);
                } else {
                    holder.setGone(R.id.ll_coupon_save, true);
                    holder.setText(R.id.tv_coupon_save_discout_info, moneyCardDesc);
                }
                TextView tvTagHead1 = holder.getView(R.id.tv_coupon_common_pre_tag);
                TextView tvTag1 = holder.getView(R.id.tv_goods_coupon_save_discout_info);
                TextView tvTagHead2 = holder.getView(R.id.tvSaleCouponHead);
                TextView tvTag2 = holder.getView(R.id.tvSaleCouponName);
                if (TextUtils.isEmpty(commonCouponDesc1)) {
                    if (TextUtils.isEmpty(saleCouponDesc1)) {
                        holder.setGone(R.id.ll_coupon_common, false);
                        holder.setGone(R.id.llCouponSale, false);
                    } else {
                        tvTagHead1.setVisibility(View.GONE);
                        tvTag1.setText(saleCouponDesc1);
                        holder.setGone(R.id.ll_coupon_common, true);
                        if (TextUtils.isEmpty(saleCouponDesc2)) {
                            holder.setGone(R.id.llCouponSale, false);
                        } else {
                            tvTagHead2.setVisibility(View.GONE);
                            tvTag2.setText(saleCouponDesc1);
                            holder.setGone(R.id.llCouponSale, true);
                        }
                    }
                } else {
                    tvTagHead1.setVisibility(View.VISIBLE);
                    tvTag1.setText(commonCouponDesc1);
                    holder.setGone(R.id.ll_coupon_common, true);
                    if (TextUtils.isEmpty(commonCouponDesc2)) {
                        if (TextUtils.isEmpty(saleCouponDesc1)) {
                            holder.setGone(R.id.llCouponSale, false);
                        } else {
                            tvTagHead2.setVisibility(View.GONE);
                            tvTag2.setText(saleCouponDesc1);
                            holder.setGone(R.id.llCouponSale, true);
                        }
                    } else {
                        tvTagHead2.setVisibility(View.VISIBLE);
                        tvTag2.setText(commonCouponDesc2);
                        holder.setGone(R.id.llCouponSale, true);
                    }
                }*/
            }
            //新人尝鲜价没有，极速达业态标签
            /*ImageView tv_send_type_new = holder.getView(R.id.tv_send_type_new);
            if (0 != item.getDeliveryType()) {
                holder.setGone(R.id.llOptionTag, true);
                AppCommonValueUtils.setDeliveryLabel(tv_send_type_new, item.getDeliveryType());
            }else {
                holder.setGone(R.id.llOptionTag, false);
            }*/
            TextView tvPrice = holder.getView(R.id.tv_new_customer_go_shopping_real_price);
            tvPrice.setTypeface(OtfUtil.getBogleBold());
            if (item.getTextSize() > 0) {
                //tvPrice.setTextSize(ScreenUtil.px2dp(item.getTextSize()));
            }
            double realPrice = 0;
            if (null != item.getPrice() && !"".equals(item.getPrice())) {
                realPrice = Double.parseDouble(item.getPrice());
            }
            setTextPriceNoUnit(mContext, tvPrice, realPrice, 18, 13);

            holder.setOnClickListener(R.id.ll_new_customer_item, v -> {
                WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                widgetsGoodsCommonsHelper.clickItem(item.getMpId());
            }).setOnClickListener(R.id.rlAdd, v -> {
                if (!AccountHelper.getInstance().isLogin()) {
                    // 登录/注册
                    AccountHelper.getInstance().doLoginIfNeed(mFragment, null);
                } else {
                    WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                    int[] location = new int[2];
                    holder.getView(R.id.rlAdd).getLocationOnScreen(location);
                    //增加加购动效需点击位置
                    widgetsGoodsCommonsHelper.addCartNew(item.getMpId(), location, item.getHermesType());
                }
            });
            TextView tvPrice2 = holder.getView(R.id.tv_new_customer_go_shopping_target_price);
            if (item.isShowLinePrice() && item.getStrikeThroughPrice() != null && !item.getStrikeThroughPrice().isEmpty()) {
                tvPrice2.setVisibility(View.VISIBLE);
                holder.setTextStrickout(R.id.tv_new_customer_go_shopping_target_price, "￥" + item.getStrikeThroughPrice());
            } else {
                tvPrice2.setVisibility(View.GONE);
            }
        }

        private void setImageUri(ImageView iv, String uri,boolean isShow) {
            if (isShow) {
                if (!StringUtil.isEmpty(uri)) {
                    iv.setVisibility(View.VISIBLE);
                    Glide.with(mContext).load(uri).into(iv);
                } else {
                    iv.setVisibility(View.GONE);
                }
            } else {
                iv.setVisibility(View.GONE);
            }
        }
    }

    private float setCouponView(GoodsListItemBean.GoodsCouponItemBean bean, LinearLayout llCoupon, TextView tvCouponHead, TextView tvCouponName) {
        float w = tvCouponName.getPaint().measureText(bean.getDesc());
        if (bean.getType() == 1) {
            w += ScreenUtils.dp2px(51);
            tvCouponHead.setText("");
            llCoupon.setBackgroundResource(R.drawable.bg_goods_coupon_info);
            tvCouponHead.setBackgroundResource(R.drawable.ic_saving_card);
            tvCouponName.setPadding(0, 0, ScreenUtils.dp2px(4), 0);
            tvCouponName.setTextColor(Color.parseColor("#0a3c66"));
            tvCouponHead.setVisibility(View.VISIBLE);
        } else if (bean.getType() == 2) {
            w += ScreenUtils.dp2px(23);
            llCoupon.setBackgroundResource(R.drawable.bg_goods_discout_info);
            tvCouponHead.setBackgroundResource(R.drawable.bg_coupon_pre_tag);
            tvCouponName.setPadding(ScreenUtils.dp2px(2), 0, ScreenUtils.dp2px(4), 0);
            tvCouponName.setTextColor(Color.parseColor("#ed220b"));
            tvCouponHead.setText("券");
            tvCouponHead.setVisibility(View.VISIBLE);
        } else {
            w += ScreenUtils.dp2px(8);
            llCoupon.setBackgroundResource(R.drawable.bg_goods_discout_info);
            tvCouponName.setPadding(ScreenUtils.dp2px(2), 0, ScreenUtils.dp2px(4), 0);
            tvCouponName.setTextColor(Color.parseColor("#ed220b"));
            tvCouponHead.setVisibility(View.GONE);
        }
        tvCouponName.setText(bean.getDesc());
        llCoupon.setVisibility(View.VISIBLE);
        return w;
    }


    private void setDeliveryAndCouponLayout(BaseViewHolder holder, GoodModuleDataBean.ListObj item) {
        int itemWidth = ScreenUtils.dp2px(104);
        ArrayList<GoodsListItemBean.GoodsCouponItemBean> couponList = fixCouponData(item);
        float w1 = 0;
        if (couponList.size() > 0) {
            GoodsListItemBean.GoodsCouponItemBean coupon = couponList.get(0);
            w1 = setCouponView(coupon, holder.getView(R.id.llCoupon1), holder.getView(R.id.tvCouponHead1), holder.getView(R.id.tvCouponName1));
        }
        float w2 = 0;
        if (couponList.size() > 1) {
            GoodsListItemBean.GoodsCouponItemBean coupon = couponList.get(1);
            w2 = setCouponView(coupon, holder.getView(R.id.llCoupon2), holder.getView(R.id.tvCouponHead2), holder.getView(R.id.tvCouponName2));
        }
        if ( w1 + w2 > itemWidth) {
            holder.getView(R.id.llCoupon2).setVisibility(View.GONE);
        }
        if ( w1 > itemWidth) {
            holder.getView(R.id.llCoupon1).setVisibility(View.GONE);
        }

    }

    private ArrayList<GoodsListItemBean.GoodsCouponItemBean> fixCouponData(GoodModuleDataBean.ListObj data) {
        ArrayList<GoodsListItemBean.GoodsCouponItemBean> couponList = new ArrayList<>();
        int count = 2;//最多显示2张券
        if (data.couponTagList != null) {
            if (data.optionTagList != null && data.optionTagList.size() > 0) {
                count--;
            }
            for (CategoryProductsPriceEntity.CouponTag coupon : data.couponTagList) {
                if (count > 0) {
                    GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean().new GoodsCouponItemBean();
                    if (coupon.isInterestCard == 1) {
                        option.setType(1);
                    } else {
                        option.setType(2);
                    }
                    option.setId(coupon.id);
                    option.setDesc(coupon.tagDesc);
                    option.setName(coupon.tagName);
                    couponList.add(option);
                    count--;
                } else {
                    break;
                }
            }
        }
        if (data.optionTagList != null) {
            count = 2 - couponList.size();
            for (CategoryProductsPriceEntity.OptionTag optionTag : data.optionTagList) {
                if (count > 0) {
                    GoodsListItemBean.GoodsCouponItemBean option = new GoodsListItemBean().new GoodsCouponItemBean();
                    option.setType(3);
                    option.setId(optionTag.id);
                    option.setDesc(optionTag.tagDesc);
                    option.setName(optionTag.tagName);
                    couponList.add(option);
                    count++;
                } else {
                    break;
                }
            }
        }
        return couponList;
    }

    private GoodModuleDataBean.ListObj choiceSaleAction(List<GoodModuleDataBean.ListObj> targetList, GoodModuleDataBean.ListObj obj, List<PriceNewBean.Data> list, int targetNum) {
        for (int i = 0; i < list.size(); i++) {
            PriceNewBean.Data entity = list.get(i);
            if (entity != null) {
                if ((entity.getMpId() + "").equals(obj.getMpId())) {
                    obj.setStockNum(entity.getStockNum() + "");
                    obj.setPrice(entity.getSalePriceWithTax() + "");
                    obj.setMarketPrice(entity.getMarketPrice() + "");
                    obj.setContentType(entity.getUnit() + "");
                    obj.setHermesType(entity.getHermesType());
                    targetList.set(targetNum, obj);
                    Log.d(TAG, "stockNum:" + obj.getStockNum() + ":price:" + obj.getPrice());
                }
            }
        }
        return obj;
    }
}
