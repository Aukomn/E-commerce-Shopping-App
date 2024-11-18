package com.yijiago.ecstore.o2ohome.shopdetails.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.coupon.bean.CouponItemBean;
import com.yijiago.ecstore.coupon.bean.GetCouponListBean;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.CategoryAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.ShopDataAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.popup.QuickNavPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 作者：张海清
 * 到家首页券使用列表
 */
public class HomeShopDetailCouponsFragment extends HomeShopBaseFragment {
    public static final String TAG = HomeShopDetailsFragment.class.getSimpleName();
    @BindView(R.id.iv_back)
    ImageView ivBack;
    @BindView(R.id.ly_search)
    LinearLayout lySearch;
    @BindView(R.id.iv_service)
    ImageView ivService;
    @BindView(R.id.ll_person_service)
    LinearLayout llPersonService;
    @BindView(R.id.iv_more)
    ImageView ivMore;
    @BindView(R.id.ly_message)
    RelativeLayout lyMessage;
    @BindView(R.id.ly_search_bar)
    LinearLayout lySearchBar;
    @BindView(R.id.rc_left)
    RecyclerView rcLeft;
    @BindView(R.id.tv_youhui_msg)
    TextView tvYouhuiMsg;
    @BindView(R.id.tv_sort_all)
    TextView tvSortAll;
    @BindView(R.id.tv_sort_sold)
    TextView tvSortSold;
    @BindView(R.id.tv_sort_price)
    TextView tvSortPrice;
    @BindView(R.id.iv_sort_price)
    ImageView ivSortPrice;
    @BindView(R.id.ll_sort_holder)
    LinearLayout llSortHolder;
    @BindView(R.id.rc_right)
    RecyclerView rcRight;
    @BindView(R.id.ly_title_bar)
    LinearLayout lyTitleBar;
    private CouponItemBean couponsInfo;
    //0 表示综合 1表示销量 2表示价格升序 3表示价格降序
    private int mSortType;
    private int mLeftTagSelectPos;
    private ShopDataAdapter shopDataAdapter;
    private long mCurSortId;
    private String mPhoneNum;

    private int mCurPage = 1;
    private int mPageNum = 10;
    private int mTotalCount = 0;

    public static HomeShopDetailCouponsFragment getInstance(String mShopId, String phone, CouponItemBean couponsInfo) {
        HomeShopDetailCouponsFragment fragment = new HomeShopDetailCouponsFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", mShopId);
        bundle.putString("phone", phone);
        bundle.putParcelable("coupon", couponsInfo);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        // 同级 Fragment 设置后导致无法修正，放在每次显示该页面时重新设置
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mShopId = getArguments().getString("data");
        couponsInfo = getArguments().getParcelable("coupon");
        mPhoneNum = getArguments().getString("phone");
        tvYouhuiMsg.setText(couponsInfo.getThemeTitle());
        getShopInfo();
        getRootCategoryWithNologin();
    }

    /**
     * 获取页面数据
     */
    private void getShopInfo() {
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mShopId);
        RetrofitClient.getInstance().getNewApiService()
                .getStoreHome(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    setPeiSongInfo(restut.getData());
                    if ("1".equals(restut.getData().getStoreStatus())) {
                        getShopcarInfo();
                    }
                }, throwable -> {
                    hideLoading();
                });
    }


    /**
     * 查询左侧类目
     */
    private void getRootCategoryWithNologin() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("platformId", "3");
        options.put("modeType", "1");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getRootCategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    get2subCategory(result.getData().getId());
                }, throwable -> {
                    hideLoading();
                });
    }

    private void get2subCategory(long id) {
        Map<String, Object> options = new HashMap<>();
        options.put("parentId", id);
        options.put("platformId", "3");
        options.put("treeHigh", "2");
        RetrofitClient.getInstance()
                .getNewApiService()
                .get2CategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    setLeftCategoryData(result);
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 设置左侧类目数据
     *
     * @param result
     */
    private void setLeftCategoryData(ChildCategoryBean result) {
        mLeftTagSelectPos = 0;
        rcLeft.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        CategoryAdapter categoryAdapter = new CategoryAdapter( result.getData());
        categoryAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                if (mLeftTagSelectPos != i) {
                    mLeftTagSelectPos = i;
                    getRightData(result.getData().get(mLeftTagSelectPos).getId());
                    categoryAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
                    categoryAdapter.notifyDataSetChanged();
                }
            }
        });
        rcLeft.setAdapter(categoryAdapter);
        getRightData(result.getData().get(0).getId());
    }

    /**
     * 获取右侧数据
     *
     * @param id
     */
    private void getRightData(long id) {
        if (null != shopDataAdapter) shopDataAdapter.setNewData(null);
        setTitleViewState(0);
        mCurPage=1;
        if (null != shopDataAdapter) shopDataAdapter.setEnableLoadMore(true);
        getShopDataList(id);
    }

    /**
     * 搜索商品列表
     *
     * @param sortId
     */
    private void getShopDataList(long sortId) {
        mCurSortId = sortId;
        Map<String, Object> map = new HashMap<>();
        map.put("storeId", mShopId);
        map.put("companyId", "2100001");
        map.put("coverProvinceIds", "");
        map.put("filterType", "");
        map.put("priceRange", "");
        map.put("pageNo", mCurPage);
        map.put("pageSize", mPageNum);
        map.put("platformId", "3");
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("isAllChannel", 1);
        map.put("mCategoryIds", sortId + "");//
        map.put("promotionIds", couponsInfo.getCouponThemeId());

        //后台排序方式 "10","综合","12", "最新发布", "13","价格从低到高","14", "价格从高到低","15", "销量从高到低","16", "评分从高到低","17","评论数量从高到低","23","积分价格从低到高","24", "积分价格从高到低"
        //0 表示综合 1表示销量 2表示价格升序 3表示价格降序
        switch (mSortType) {
            case 0:
                map.put("sortType", "10");
                break;
            case 1:
                map.put("sortType", "16");
                break;
            case 2:
                map.put("sortType", "15");
                break;
            case 3:
                map.put("sortType", "14");
                break;
        }


        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    mTotalCount = searchResult.getTotalCount();
                    getShopPrice(searchResult.getProductList());
                }, throwable -> {
                    if (mCurPage != 1 && null != shopDataAdapter) shopDataAdapter.loadMoreFail();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    @Override
    protected void getShopPriceFail() {
        super.getShopPriceFail();
        if (mCurPage != 1 && null != shopDataAdapter) shopDataAdapter.loadMoreFail();
    }

    /**
     * 设置商品列表数据
     *
     * @param productList
     */
    @Override
    protected void setShopListData(List<GoodsSearchBean.ProductList> productList) {
        if (productList == null || productList.isEmpty()) {
            if (mCurPage != 1) shopDataAdapter.loadMoreComplete();
            return;
        }
        if (null == shopDataAdapter) {
            shopDataAdapter = new ShopDataAdapter(mShopId, productList, ((HomeShopBaseFragment) getParentFragment()).isOutDistance());
            rcRight.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
            rcRight.setAdapter(shopDataAdapter);
            shopDataAdapter.setEnableLoadMore(true);
            shopDataAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
                @Override
                public void onLoadMoreRequested() {
                    getShopDataList(mCurSortId);
                }
            }, rcRight);
            shopDataAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    GoodsSearchBean.ProductList item = (GoodsSearchBean.ProductList) baseQuickAdapter.getData().get(i);
                    switch (view.getId()) {
                        case R.id.iv_plus:
                        case R.id.tv_more_guige:
                            addCart(item);
                            break;
                        case R.id.iv_reduce:
                            if (null == cartListBean) {
                                return;
                            }
                            for (CartListBean.ProductList data : cartListBean) {
                                if (data.getMpId() == item.getMpId()) {
                                    updateGoodsCount(data.getItemId(), data.getMpId(), data.getNum() - 1);
                                }
                            }
                            break;
                    }
                }
            });
        } else {
            shopDataAdapter.setNewData(productList);
        }
        if (null != cartListBean) {
            setGoodBuyNum();
        }
        checkNoMoreData();
        mCurPage++;
    }

    private void checkNoMoreData() {
        if (mCurPage * mPageNum >= mTotalCount) {
            shopDataAdapter.setEnableLoadMore(false);
        } else {
            shopDataAdapter.setEnableLoadMore(true);
        }
    }

    @Override
    public void onGetCartData(List<CartListBean.ProductList> cartList) {
        super.onGetCartData(cartList);
        this.cartListBean = cartList;
        setGoodBuyNum();
    }

    private List<CartListBean.ProductList> cartListBean;

    /**
     * 设置商品加入购物车数量
     */
    private void setGoodBuyNum() {
        if (null == shopDataAdapter) return;
        if (null == cartListBean) {
            List<GoodsSearchBean.ProductList> data = shopDataAdapter.getData();
            for (GoodsSearchBean.ProductList item : data) {
                item.setCartNum(0);
            }
            return;
        } else {
            int size = cartListBean.size();
            List<GoodsSearchBean.ProductList> data = shopDataAdapter.getData();//列表数据
            for (GoodsSearchBean.ProductList item : data) {
                item.setCartNum(0);
            }
            for (int i = 0; i < size; i++) {
                CartListBean.ProductList cartItem = cartListBean.get(i);//购物车数据
                for (GoodsSearchBean.ProductList item : data) {
                    if (item.getMpId() == cartItem.getSeriesParentId()) {
                        item.setCartNum(item.getCartNum() + cartItem.getNum());
                    }
                }
            }
        }
        shopDataAdapter.notifyDataSetChanged();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.home_shop_details_coupons_fragment;
    }

    @OnClick({R.id.ll_person_service, R.id.iv_back, R.id.iv_more, R.id.tv_sort_all, R.id.tv_sort_sold, R.id.tv_sort_price, R.id.ly_search})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_back:
                pop();
                break;
            case R.id.iv_more:
                QuickNavPopup quickNavPopup = new QuickNavPopup(getContext(), HomeShopDetailCouponsFragment.this);
                quickNavPopup.hideView(0);
                quickNavPopup.showPopupWindow(ivMore);
                break;
            case R.id.tv_sort_all:
                if (mSortType == 0) {
                    return;
                }
                setTitleViewState(0);
                mCurPage=1;
                if (null != shopDataAdapter) shopDataAdapter.setEnableLoadMore(true);
                getShopDataList(mCurSortId);
                break;
            case R.id.tv_sort_sold:
                // 销量
                if (mSortType == 1) {
                    return;
                }
                setTitleViewState(1);
                mCurPage=1;
                if (null != shopDataAdapter) shopDataAdapter.setEnableLoadMore(true);
                getShopDataList(mCurSortId);
                break;
            case R.id.tv_sort_price:
                if (mSortType < 2) {
                    setTitleViewState(2);
                } else if (mSortType == 2) {
                    setTitleViewState(3);
                } else if (mSortType == 3) {
                    setTitleViewState(2);
                }
                mCurPage=1;
                if (null != shopDataAdapter) shopDataAdapter.setEnableLoadMore(true);
                getShopDataList(mCurSortId);
                break;
            case R.id.ly_search:
                // 搜索 - 跳转 预搜索页
                start(PlatformSearchFragment.newInstance(TAG, mShopId));
                break;
            case R.id.ll_person_service:
                doContractMerchant(mPhoneNum);
                break;
        }
    }

    /**
     * 设置view状态
     *
     * @param state
     */
    private void setTitleViewState(int state) {
        tvSortAll.setTextColor(Color.parseColor("#666666"));
        tvSortAll.getPaint().setFakeBoldText(false);
        tvSortPrice.setTextColor(Color.parseColor("#666666"));
        tvSortPrice.getPaint().setFakeBoldText(false);
        tvSortSold.setTextColor(Color.parseColor("#666666"));
        tvSortSold.getPaint().setFakeBoldText(false);
        ivSortPrice.setImageResource(R.mipmap.price_normal);
        switch (state) {
            case 0:
                tvSortAll.setTextColor(Color.parseColor("#333333"));
                tvSortAll.getPaint().setFakeBoldText(true);
                break;
            case 1:
                tvSortSold.getPaint().setFakeBoldText(true);
                tvSortSold.setTextColor(Color.parseColor("#333333"));
                break;
            case 2:
                tvSortPrice.getPaint().setFakeBoldText(true);
                ivSortPrice.setImageResource(R.mipmap.price_asc);
                tvSortPrice.setTextColor(Color.parseColor("#333333"));
                break;
            case 3:
                tvSortPrice.getPaint().setFakeBoldText(true);
                ivSortPrice.setImageResource(R.mipmap.price_desc);
                tvSortPrice.setTextColor(Color.parseColor("#333333"));
                break;
        }
        mSortType = state;
    }

}
