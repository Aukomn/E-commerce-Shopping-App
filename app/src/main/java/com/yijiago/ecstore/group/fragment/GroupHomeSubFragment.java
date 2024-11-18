package com.yijiago.ecstore.group.fragment;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.azhon.appupdate.utils.LogUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.ShareInfoBean;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.group.adapter.GoodSearchAdapter;
import com.yijiago.ecstore.group.adapter.GroupHomeAdapter;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.bean.ShareRequestItem;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.popup.ShareNavNewPopup;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 活动页-联盛团首页 (正在开团 开团预告)
 * 页面接口：
 * 1、获取团商品列表：hermes-web/api/communityGroupon/listPage
 * 2、联盛团团期分享图片：/api/sharePosters/getGroupServiceShare
 * <p>
 * 页面布局结构：
 * 1、RecyclerView
 */
public class GroupHomeSubFragment extends BaseFragment {

    public static final String EXTRA_CART_STATUS = "status";

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout lyPullRefresh;

    @BindView(R.id.rv_container)
    RecyclerView rvContainer;

    @BindView(R.id.ly_empty_view)
    LinearLayout ly_empty_view;
    @BindView(R.id.tv_empty_description)
    TextView descriptionTv;

    private int status;
    private GroupHomeAdapter mGroupAdapter;
    /**
     * 当前的拼团列表
     */
    private List<GroupGoodsListBean> mGoodsListBeans;
    private SupportFragment mFragment;
    /**
     * 分享弹框
     */
    private ShareNavPopup mShareNavPopup;
    /**
     * 新分享弹框
     */
    private ShareNavNewPopup mShareNavNewPopup;

    private GoodSearchAdapter mGoodsAdapter;

    //预设海报
    private String activityPoster;

    public String grouponCategoryId = "";
    public boolean isEnableLoadMore = true;

    //页码
    public int page = 1;
    private int PAGE_SIZE = 6;

    //第一个团期的第一张图片
    private String firstPeriodImageUrl = "";


    /**
     * 状态 1.正在开团 0：预计开团
     */
    public static GroupHomeSubFragment newInstance(SupportFragment parentFragment, int status) {
        GroupHomeSubFragment fragment = new GroupHomeSubFragment();
        fragment.setParentFragment(parentFragment);
        Bundle bundle = new Bundle();
        bundle.putInt(EXTRA_CART_STATUS, status);
        fragment.setArguments(bundle);
        return fragment;
    }

    public void setParentFragment(SupportFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_group_home_sub;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        status = getArguments().getInt(EXTRA_CART_STATUS);
        if (status == 1) {
            descriptionTv.setText("暂时还没有正在开团的团期，\n敬请期待！");
        } else {
            descriptionTv.setText("暂时还没有预告的团期，\n敬请期待！");
        }
        mGoodsListBeans = new ArrayList<>();
        initRecyclerView();
        //if (status == 1) {
            getWidgetsInfo(status, grouponCategoryId);
        //}
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        lyPullRefresh.setEnableRefresh(false);
        rvContainer.setLayoutManager(new LinearLayoutManager(getContext()));
        rvContainer.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f6f7fb)
                .sizeResId(R.dimen.dp_12)
                .showLastDivider()
                .build());
        mGroupAdapter = new GroupHomeAdapter(this.getContext(), null, status);
        mGroupAdapter.setOnItemChildClickListener(getOnItemChildClickListener());
        mGroupAdapter.openLoadAnimation(BaseQuickAdapter.ALPHAIN);
        mGroupAdapter.setLoadMoreView(new YJGLoadMoreView());
        mGroupAdapter.setEnableLoadMore(false);
        mGroupAdapter.setOnLoadMoreListener(() -> {
            //getWidgetsInfo(status, grouponCategoryId);
        });
        rvContainer.setAdapter(mGroupAdapter);
        mGroupAdapter.setGoodsOnClickListener(new GroupHomeAdapter.GoodsOnClickListener() {
            @Override
            public void onClick(GroupGoodsListBean bean) {
                if (mFragment != null && bean.hermesId > 0) {
                    //为了解决当前的父类是GroupHomeFragment跳转问题 ，因此单独传入GroupFragment
                    mFragment.start(PeriodAllGoodsFragment.newInstance(bean.hermesId + "", status));
                }
            }
        });
    }

    String tempGrouponCategoryId = "";
    int total;
    @SuppressLint("CheckResult")
    public void getWidgetsInfo(int status, String grouponCategoryId) {
        tempGrouponCategoryId = grouponCategoryId;
        this.status = status;
        if (page == 1) {
            DialogUtil.showYJGLoadingDialog(getContext());
        }
        Map<String, Object> options = new HashMap<>();
        options.put("pageNum", page);
        options.put("pageSize", PAGE_SIZE);
        options.put("started", status);
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("grouponCategoryId", grouponCategoryId);
        RetrofitClient.getInstance().getNewApiService()
                .getListPageUpgrade(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(releasePageBean -> {
                    if(!tempGrouponCategoryId.equals(grouponCategoryId)){
                        return;
                    }

                    List<GroupGoodsListBean> groupGoodsList = releasePageBean.getData();
                    total = releasePageBean.getTotal();
                    DialogUtil.dismissYJGLoadingDialog();
                    if (groupGoodsList == null || groupGoodsList.size() == 0) {
                        mGroupAdapter.setNewData(null);
                        mGroupAdapter.notifyDataSetChanged();
                        ly_empty_view.setVisibility(View.VISIBLE);
                        rvContainer.setVisibility(View.GONE);
                    } else {
                        ly_empty_view.setVisibility(View.GONE);
                        rvContainer.setVisibility(View.VISIBLE);
                        if (mGoodsListBeans.size() > 0 && page == 1) {
                            mGoodsListBeans.clear();
                        }
                        mGoodsListBeans.addAll(groupGoodsList);
                        ly_empty_view.setVisibility(View.GONE);
                        if (page == 1) {
                            if(status == 1){
                                List<GroupGoodsListBean.ViewProductsEntity> viewProducts = new ArrayList<>();
                                viewProducts = groupGoodsList.get(0).getViewProducts();
                                if(viewProducts != null && !viewProducts.isEmpty()){
                                    firstPeriodImageUrl = viewProducts.get(0).productImg;
                                }
                            }
                        }
                        //getPriceList(groupGoodsList);
                        bindData(groupGoodsList);
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    rvContainer.setVisibility(View.GONE);
                    ly_empty_view.setVisibility(View.VISIBLE);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getPriceList(List<GroupGoodsListBean> groupGoodsList) {
        ArrayList<String> itemIds = new ArrayList<>();
        ArrayList<GroupGoodsListBean.ViewProductsEntity> viewProductsEntities = new ArrayList<>();
        for (GroupGoodsListBean groupGoodsListBean : groupGoodsList){
            if(groupGoodsListBean.getViewProducts() != null){
                viewProductsEntities.addAll(groupGoodsListBean.getViewProducts());
            }
        }
        String itemIdsString = "";
        for (GroupGoodsListBean.ViewProductsEntity viewProductsEntity : viewProductsEntities) {
            itemIds.add("" + viewProductsEntity.getMpId());
        }
        itemIdsString = TextUtils.join(",", itemIds);
        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList2(itemIdsString, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GroupGoodsListBean.ViewProductsEntity viewProductsEntity : viewProductsEntities) {
                        long mpId = viewProductsEntity.getMpId();
                        for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                            if (price.getMpId() == mpId) {
                                viewProductsEntity.setOriginalPrice(price.getOriginalPrice()+"");
                                viewProductsEntity.setPrice(price.getAvailablePrice()+"");
                                viewProductsEntity.setStockNum(price.getStockNum());
                            }
                        }
                    }
                    bindData(groupGoodsList);
                }, throwable -> {
                    hideLoading();
                    bindData(groupGoodsList);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindData(List<GroupGoodsListBean> groupGoodsList){
        if (page == 1) {
            rvContainer.removeAllViews();
            mGroupAdapter.setNewData(groupGoodsList);
            //mGroupAdapter.notifyDataSetChanged();
        } else {
            mGroupAdapter.loadMoreComplete();
            mGroupAdapter.addData(groupGoodsList);
            //mGroupAdapter.notifyDataSetChanged();
        }
        checkNoMoreData(total);
        page++;
    }

    private void checkNoMoreData(int total) {
        if (page * PAGE_SIZE >= total) {
            mGroupAdapter.loadMoreEnd();
            isEnableLoadMore = false;
        } else {
            mGroupAdapter.setEnableLoadMore(true);
            isEnableLoadMore = true;
        }
    }

    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            final GroupGoodsListBean item = mGroupAdapter.getItem(position);
            switch (view.getId()) {
                case R.id.ll_share:
                    //分享
                    //getGroupListShareImg(item);
                    //getSearchHeaderInfo(item);
                    if (mShareNavNewPopup == null) {
                        mShareNavNewPopup = new ShareNavNewPopup(getContext());
                    }
                    mShareNavNewPopup.setFragment(this);
                    mShareNavNewPopup.setGroupGoodsListBean(item);
                    mShareNavNewPopup.setShareType(ShareNavNewPopup.TYPE_TUAN_ACTIVE);
                    mShareNavNewPopup.showPopupWindow();

                    mShareNavNewPopup.setGoodsOnClickListener(new ShareNavNewPopup.GoodsOnClickListener() {
                        @Override
                        public void onClick() {
                            mShareNavNewPopup.dismiss();

                            long promotionIds = item.getHermesId();

                            String getPromotionIds = String.valueOf(promotionIds);

                            GroupHomeFragment groupHomeFragment = (GroupHomeFragment) getParentFragment();
                            GroupFragment groupFragment = (GroupFragment) groupHomeFragment.getParentFragment();
                            groupFragment.start(GroupShareCustomFragment.newInstance(getPromotionIds, status));
                        }
                    });
                    break;
            }
        };
    }

    /**
     * 活动id，多个,号分割
     */
    public String getCurrentPromotionIds() {
        if (mGoodsListBeans == null || mGoodsListBeans.size() <= 0) {
            return "";
        }
        StringBuilder builderIds = new StringBuilder();
        for (GroupGoodsListBean bean : mGoodsListBeans) {
            builderIds.append(bean.getHermesId()).append(",");
        }
        if (!TextUtils.isEmpty(builderIds)) {
            return builderIds.substring(0, builderIds.length() - 1);
        }
        return mGoodsListBeans.get(0).getHermesId() + "";
    }

    /**
     * 获取头部信息
     */
    @SuppressLint("CheckResult")
    private void getSearchHeaderInfo(GroupGoodsListBean item) {
        RetrofitClient.getInstance().getNewApiService()
                .getGroupSearchHeaderInfo(item.getHermesId() + "")//   2203140000000800
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<GroupGoodsListBean>(_mActivity) {
                    @Override
                    public void onSuccess(GroupGoodsListBean groupGoodsListBean) {
                        if (groupGoodsListBean != null) {
                            activityPoster = groupGoodsListBean.getActivityPoster();
                        }
                        if (!StringUtil.isEmpty(activityPoster)) {
                            getActivityPoster(item);
                        } else {
                            getGroupListShareImgNew(item);
                        }
                    }

                });
    }

    /**
     * 联盛团团期分享图片
     * {
     * "name": "明天",
     * "scene": "",
     * "page": "pages/lsTuan/pages/lstSearch/index",
     * "title": "逗彤的联盛自提团-类目测试",
     * "activityText": "逗彤的联盛自提团-类目测试",
     * "path": "pages/lsTuan/pages/lstSearch/index?hermesId=2108140000012347&shareCode=",
     * "goodsUrl": "pages/lsTuan/pages/lstSearch/index?hermesId=2108140000012347",
     * "imageUrl": "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1628920864331_68.22714204370388_25af3b94-88aa-4528-9eac-318af2c80528.jpg",
     * "commodityImageUrl": "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1628920864331_68.22714204370388_25af3b94-88aa-4528-9eac-318af2c80528.jpg",
     * "commodityDesc": "活动时间：2021年08月14日-08月31日",
     * "oldPrice": 0.01,
     * "price": 0.01,
     * "companyId": 2100001
     * }
     */
    /*@SuppressLint("CheckResult")
    private void getGroupListShareImg(GroupGoodsListBean item) {
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        showLoading();
        Map<String, Object> options = new HashMap<>();
        String tuanZhangName = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_NAME);
        if (!StringUtil.isEmpty(tuanZhangName)) {
            options.put("name", tuanZhangName);
        } else if (userinfo != null) {
            options.put("name", userinfo.getMobile());
        }
        options.put("page", Constant.web.URL_GROUP_ACTIVE_PAGE);
        if (item != null) {
            options.put("title", item.getTitle());
            options.put("activityText", item.getTitle());
            options.put("goodsUrl", String.format(Constant.web.URL_GROUP_ACTIVE_PAGE + "?hermesId=%s", item.getHermesId()));
            options.put("path", String.format(Constant.web.URL_GROUP_ACTIVE, item.getHermesId(), GroupHomeFragment.getShareCode()));
            options.put("commodityDesc", "活动时间:" + DateUtil.getTime(item.getStartTime(), 17) + "-" + DateUtil.getTime(item.getEndTime(), 17));
            if (item.getViewProducts() != null && !item.getViewProducts().isEmpty()) {
                options.put("imageUrl", item.getViewProducts().get(0).productImg);
                options.put("commodityImageUrl", item.getViewProducts().get(0).productImg);
                options.put("goodsUrl", item.getViewProducts().get(0).productImg);
                options.put("oldPrice", item.getViewProducts().get(0).originalPrice);
                options.put("price", item.getViewProducts().get(0).price);
            }
        }
        if (item != null && item.getHermesId() > 0) {
            options.put("scene", GroupHomeFragment.getShareCode() + "," + item.getHermesId());
        } else {
            options.put("scene", GroupHomeFragment.getShareCode());
        }
        RetrofitClient.getInstance().getNewApiService()
                .getGroupServiceShareImg(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    hideLoading();
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(_mActivity, share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    showShareNavPopup(item, decodedByte);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }*/
    @SuppressLint("CheckResult")
    private void getActivityPoster(GroupGoodsListBean item) {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("posterUrl", activityPoster);
        String shareCode = GroupHomeFragment.getShareCode();
        if(StringUtil.isEmpty(shareCode)){
            shareCode = GroupHomeNewFragment.getShareCode();
        }
        options.put("path", String.format(Constant.web.URL_GROUP_INDEX_PAGE, item.getHermesId(), shareCode));
        if (item != null && item.getHermesId() > 0) {
            options.put("scene", shareCode + "," + item.getHermesId());
        } else {
            options.put("scene", shareCode);
        }
        options.put("circle", 1);
        RetrofitClient.getInstance().getNewApiService()
                .putQrCodeIntoPoster(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(_mActivity, share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    getGroupListShareImgNewCard(item, decodedByte);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getGroupListShareImgNew(GroupGoodsListBean item) {
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        showLoading();
        String shareCode = GroupHomeFragment.getShareCode();
        if(StringUtil.isEmpty(shareCode)){
            shareCode = GroupHomeNewFragment.getShareCode();
        }
        Map<String, Object> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("name", userinfo.getNickname());
        options.put("groupType", 1);//团类型 0自提团 1快递团
        options.put("mobile", mMobile);
        if (item != null) {
            options.put("title", item.getTitle());
            options.put("activityName", item.getTitle());
            options.put("goodsUrl", String.format(Constant.web.URL_GROUP_ACTIVE_PAGE + "?hermesId=%s", item.getHermesId()));
            options.put("path", String.format(Constant.web.URL_GROUP_INDEX_PAGE, item.getHermesId(), shareCode));
            options.put("activityTimeStart", item.getStartTime());
            options.put("activityTimeEnd", item.getEndTime());
            ArrayList<ShareRequestItem> items = new ArrayList<>();
            if (item.getViewProducts() != null && !item.getViewProducts().isEmpty()) {
                List<GroupGoodsListBean.ViewProductsEntity> viewProducts = new ArrayList<>();
                if (item.getViewProducts().size() > 3) {
                    viewProducts = item.getViewProducts().subList(0, 3);
                } else {
                    viewProducts = item.getViewProducts();
                }
                for (GroupGoodsListBean.ViewProductsEntity viewProductsEntity : viewProducts) {
                    ShareRequestItem shareRequestItem = new ShareRequestItem();
                    shareRequestItem.setTitle(viewProductsEntity.productName);
                    shareRequestItem.setImageUrl(viewProductsEntity.productImg);
                    shareRequestItem.setPrice(PriceUtils.zHuan2String(viewProductsEntity.price));
                    shareRequestItem.setOldPrice(PriceUtils.zHuan2String(viewProductsEntity.originalPrice));
                    shareRequestItem.setTop(0);
                    items.add(shareRequestItem);
                }
            }
            options.put("items", items);
        }
        if (item != null && item.getHermesId() > 0) {
            options.put("scene", shareCode + "," + item.getHermesId());
        } else {
            options.put("scene", shareCode);
        }
        UserInfoBean userInfo = AccountHelper.getInstance().getUserInfo();
        final String avatar = userInfo.getData().getUserInfo().getHeadPicUrl();
        options.put("userHead", avatar);
        RetrofitClient.getInstance().getNewApiService()
                .getGroupPosterShare(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(_mActivity, share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    //showShareNavPopup(item, decodedByte);
                    getGroupListShareImgNewCard(item, decodedByte);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getGroupListShareImgNewCard(GroupGoodsListBean item, Bitmap sharePosterBitmap) {
        Map<String, Object> options = new HashMap<>();
        if (item != null) {
            ArrayList<ShareRequestItem> items = new ArrayList<>();
            if (item.getViewProducts() != null && !item.getViewProducts().isEmpty()) {
                List<GroupGoodsListBean.ViewProductsEntity> viewProducts = new ArrayList<>();
                if (item.getViewProducts().size() > 3) {
                    viewProducts = item.getViewProducts().subList(0, 3);
                } else {
                    viewProducts = item.getViewProducts();
                }
                for (GroupGoodsListBean.ViewProductsEntity viewProductsEntity : viewProducts) {
                    ShareRequestItem shareRequestItem = new ShareRequestItem();
                    shareRequestItem.setImageUrl(viewProductsEntity.productImg);
                    shareRequestItem.setTitle(viewProductsEntity.productName);
                    shareRequestItem.setOldPrice(PriceUtils.zHuan2String(viewProductsEntity.originalPrice));
                    shareRequestItem.setPrice(PriceUtils.zHuan2(Double.parseDouble(viewProductsEntity.price)));
                    shareRequestItem.setTop(0);
                    items.add(shareRequestItem);
                }
            }
            options.put("items", items);
        }
        RetrofitClient.getInstance().getNewApiService()
                .getGroupCardShare(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    hideLoading();
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(_mActivity, share.getMessage());
                        return;
                    }
                    String s = share.getData();
                    showShareNavPopup(item, sharePosterBitmap, s);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    /**
     * 显示分享弹框
     */
    private void showShareNavPopup(GroupGoodsListBean item, Bitmap sharePosterBitmap, String shareCardUrl) {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }


        mShareNavPopup.setShareType(ShareNavPopup.TYPE_TUAN_ACTIVE);
        long hermesId = 0;
        if (item != null) {
            hermesId = item.getHermesId();
            mShareNavPopup.setSharedTitle(item.getTitle());
            List<GroupGoodsListBean.ViewProductsEntity> products = item.getViewProducts();
            if (products != null && !products.isEmpty()) {
                String imagePath = products.get(0).getProductImg();
                /*if (!TextUtils.isEmpty(imagePath)) {
                    mShareNavPopup.setSharedImageURL(imagePath);
                }*/
                mShareNavPopup.setSharedImageURL(shareCardUrl);
                mShareNavPopup.setSharedContent(products.get(0).productName);
            }
            mShareNavPopup.setShareId(hermesId + "");
        }
        String shareCode = GroupHomeFragment.getShareCode();
        if(StringUtil.isEmpty(shareCode)){
            shareCode = GroupHomeNewFragment.getShareCode();
        }
        mShareNavPopup.setShareCode(shareCode);
        mShareNavPopup.setSharedURL(String.format(Constant.web.URL_GROUP_ACTIVE, hermesId, shareCode));
        //mShareNavPopup.setPlaybillBitmap(shareBitmap);
        mShareNavPopup.setPlaybillBitmap(sharePosterBitmap);
        mShareNavPopup.showPopupWindow();

        mShareNavPopup.setGoodsOnClickListener(new ShareNavPopup.GoodsOnClickListener() {
            @Override
            public void onClick() {
                mShareNavPopup.dismiss();

                long promotionIds = item.getHermesId();

                String getPromotionIds = String.valueOf(promotionIds);

                GroupHomeFragment groupHomeFragment = (GroupHomeFragment) getParentFragment();
                GroupFragment groupFragment = (GroupFragment) groupHomeFragment.getParentFragment();
                groupFragment.start(GroupShareCustomFragment.newInstance(getPromotionIds, status));
            }
        });
    }

    public String getFirstPeriodImageUrl(){
        return firstPeriodImageUrl;
    }

    @Override
    public void onDestroy() {
        if(mShareNavNewPopup != null && mShareNavNewPopup.isShowing()){
            mShareNavNewPopup.dismiss();
        }
        super.onDestroy();
    }
}
