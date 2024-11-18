package com.yijiago.ecstore.o2ohome.shopdetails.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.AllHotWorkRecommendAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.CategoryAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.HomeShopPosterAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.HotWorkRecommendAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.ShopDataAdapter;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.ChildCategoryBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.HomeShopCouponsTagsBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PosterListBean;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.youth.banner.Banner;
import com.youth.banner.indicator.CircleIndicator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 店铺商品子页面
 */
public class HomeShopDetailChildShopFragment/* extends HomeShopBaseFragment*/ {
    /*@BindView(R.id.rc_left)
    RecyclerView rcLeft;
    @BindView(R.id.rc_right)
    RecyclerView rcRight;
    @BindView(R.id.ly_banner)
    Banner lyBanner;
    @BindView(R.id.fl_poster_holder)
    FrameLayout flPosterHolder;
    @BindView(R.id.rc_kind)
    RecyclerView rcKind;
    @BindView(R.id.tv_sort_all)
    TextView tvSortAll;
    @BindView(R.id.tv_sort_sold)
    TextView tvSortSold;
    @BindView(R.id.tv_sort_price)
    TextView tvSortPrice;
    @BindView(R.id.ll_sort_holder)
    LinearLayout llSortHolder;
    @BindView(R.id.tv_youhui_msg)
    TextView tvYouhuiMsg;
    @BindView(R.id.iv_sort_price)
    ImageView ivSortPrice;
    @BindView(R.id.iv_open)
    ImageView ivOpen;
    @BindView(R.id.fl_kind_holder)
    FrameLayout flKindHolder;
    @BindView(R.id.fl_all_kind_holder)
    FrameLayout flAllKindHolder;
    @BindView(R.id.rc_all_kind)
    RecyclerView rcAllKind;
    private int mLeftTagSelectPos;
    private ShopDataAdapter shopDataAdapter;

    //0 表示综合 1表示销量 2表示价格升序 3表示价格降序
    private int mSortType = 0;
    *//**
     * 当面类目id
     *//*
    private long mCurSortId = 0;

    private int mCurPage = 1;
    private int mPageNum = 10;
    private String shopOpenState;

    //商品列表三级类目
    private HotWorkRecommendAdapter mHotWorkRecommendAdapter;

    private HomeShopCouponsTagsBean mCuXiaoData;

    private HomeShopDetailsFragment mParentFragment;

    private AllHotWorkRecommendAdapter mAllHotWrokRecomendAdater;

    public static HomeShopDetailChildShopFragment getInstance(String shopId) {
        HomeShopDetailChildShopFragment fragment = new HomeShopDetailChildShopFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        fragment.setArguments(bundle);
        return fragment;
    }

    public void setParentFragment(HomeShopDetailsFragment fragment) {
        this.mParentFragment = fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_home_shop_detail_child_shop;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mShopId = getArguments().getString("data");
        if (mShopId != null){
            shopOpenState = CacheUtil.getObject(App.getInstance(), Constants.SHOP_STATE + mShopId);
        }
        //tvSortAll.getPaint().setFakeBoldText(true);
        queryStorePromotionTags();
    }

    *//**
     * 查询店铺营销标签
     *//*
    public void queryStorePromotionTags() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryStorePromotionTags(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    mCuXiaoData = result;
                    getRootCategoryWithNologin();
                }, throwable -> {
                    hideLoading();
                });
    }

    *//**
     * 查询左侧类目，这个实际上是获取跟类目id
     *//*
    public void getRootCategoryWithNologin() {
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
                    if (null == result.getData()) {
                        boolean showCuXiao = mCuXiaoData != null && mCuXiaoData.getData() != null && mCuXiaoData.getData().size() > 0;
                        if (showCuXiao) {
                            setLeftCategoryData(null);
                            mLeftCategoryAdapter.setLeftTagSelectPos(0);
                            mLeftCategoryAdapter.notifyDataSetChanged();
                            set3CategoryData(true, mCuXiaoTags);
                            mCurPage = 1;
                            if (null != shopDataAdapter) shopDataAdapter.setEnableLoadMore(true);
                            if (mCuXiaoTags.size() > 0) {
                                getShopDataList(showCuXiao, mCuXiaoTags.get(0).getPromotionIds());
                                tvYouhuiMsg.setVisibility(View.VISIBLE);
                                //tvYouhuiMsg.setVisibility(View.GONE);
                                if(!StringUtil.isEmpty(mCuXiaoTags.get(0).getRuleDesc())){
                                    tvYouhuiMsg.setText(mCuXiaoTags.get(0).getRuleDesc());
                                }else {
                                    tvYouhuiMsg.setText(mCuXiaoTags.get(0).getName());
                                }
                            }
                        }

                    } else {
                        get2subCategory(result.getData().getId(), true);
                    }
                }, throwable -> {
                    hideLoading();
                });
    }

    *//**
     * 获取2级类目(应该是下级类目，比如3级4级。。。)
     *
     * @param id
     * @param cate2
     *//*
    private void get2subCategory(long id, boolean cate2) {
        Map<String, Object> options = new HashMap<>();
        options.put("parentId", id);
        options.put("platformId", "3");
        options.put("treeHigh", "1");
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .get2CategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (cate2) {
                        setLeftCategoryData(result);
                    } else {
                        if (result.getData().size() > 0) {
                            set3CategoryData(false, result.getData());
                        }
                        mCurPage = 1;
                        if (null != shopDataAdapter) shopDataAdapter.setEnableLoadMore(true);
                        getShopDataList(false, id);
                    }
                }, throwable -> {
                    hideLoading();
                });
    }

    *//**
     * 设置三级类目数据
     *
     * @param data
     *//*
    private void set3CategoryData(boolean cuXiao, ArrayList<ChildCategoryBean.DataBean> data) {
        flAllKindHolder.setVisibility(View.GONE);
        if (null == data || data.size() == 0) {
            flKindHolder.setVisibility(View.GONE);
        } else {
            flKindHolder.setVisibility(View.VISIBLE);
            if (null == mHotWorkRecommendAdapter) {
                mHotWorkRecommendAdapter = new HotWorkRecommendAdapter(cuXiao, data);
                rcKind.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
                rcKind.setAdapter(mHotWorkRecommendAdapter);
                mHotWorkRecommendAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                    @Override
                    public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                        switch (view.getId()) {
                            case R.id.tv_name:
                                if (mHotWorkRecommendAdapter.getKeyWorkPos() == i) {
                                    return;
                                }
                                mHotWorkRecommendAdapter.setKeyWorkPos(i);
                                mHotWorkRecommendAdapter.notifyDataSetChanged();
                                mCurPage = 1;
                                if (null != shopDataAdapter)
                                    shopDataAdapter.setNewData(null);
                                if (showCuXiao) {
                                    ChildCategoryBean.DataBean bean = ((ChildCategoryBean.DataBean) baseQuickAdapter.getItem(mHotWorkRecommendAdapter.getKeyWorkPos()));
                                    getShopDataList(true, bean.getPromotionIds());
                                    if(!StringUtil.isEmpty(bean.getRuleDesc())){
                                        tvYouhuiMsg.setText(bean.getRuleDesc());
                                    }else {
                                        tvYouhuiMsg.setText(bean.getName());
                                    }
                                } else {
                                    getShopDataList(false, ((ChildCategoryBean.DataBean) baseQuickAdapter.getItem(mHotWorkRecommendAdapter.getKeyWorkPos())).getId());
                                }
                                break;
                        }
                    }
                });
            } else {
                mHotWorkRecommendAdapter.resetData(cuXiao, data);
            }
            if (mHotWorkRecommendAdapter.getData().size() > 2) {
                ivOpen.setVisibility(View.VISIBLE);
            } else {
                ivOpen.setVisibility(View.GONE);
            }
        }
    }

    *//**
     * 是否显示促销
     *//*
    private boolean showCuXiao;
    private int mTotalCount = 0;

    *//**
     * 搜索商品列表
     *
     * @param sortId
     *//*
    private void getShopDataList(boolean showCuXiao, long sortId) {
        mCurSortId = sortId;
        this.showCuXiao = showCuXiao;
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
        if (showCuXiao) {
            map.put("promotionIds", 0 == sortId ? "" : sortId + "");//
        } else {
            map.put("mCategoryIds", sortId + "");//
        }

        //后台排序方式 "10","综合","12", "最新发布", "13","价格从低到高","14", "价格从高到低","15", "销量从高到低","16", "评分从高到低","17","评论数量从高到低","23","积分价格从低到高","24", "积分价格从高到低"
        //0 表示综合 1表示销量 2表示价格升序 3表示价格降序
        switch (mSortType) {
            case 0:
                map.put("sortType", "10");
                break;
            case 1:
                map.put("sortType", "15");
                break;
            case 2:
                map.put("sortType", "13");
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
                    if (null == searchResult.getProductList() || searchResult.getProductList().size() == 0) {
                        setShopListData(searchResult.getProductList());
                    } else {
                        getShopPrice(searchResult.getProductList());
                    }
                }, throwable -> {
                    if (mCurPage != 1 && null != shopDataAdapter) shopDataAdapter.loadMoreFail();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    *//**
     * 获取价格失败
     *//*
    @Override
    protected void getShopPriceFail() {
        super.getShopPriceFail();
        if (mCurPage != 1 && null != shopDataAdapter) shopDataAdapter.loadMoreFail();
    }

    *//**
     * 设置商品列表
     *
     * @param productList
     *//*
    @Override
    protected void setShopListData(List<GoodsSearchBean.ProductList> productList) {
        if (productList == null) {
            if (mCurPage != 1) shopDataAdapter.loadMoreComplete();
            return;
        }
        if (null == shopDataAdapter) {
            shopDataAdapter = new ShopDataAdapter(mShopId, productList, ((HomeShopBaseFragment) getParentFragment()).isOutDistance());
            rcRight.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
            rcRight.setAdapter(shopDataAdapter);
            shopDataAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(shopDataAdapter.getItem(i).getMpId() + ""));
                }
            });
            shopDataAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
                @Override
                public void onLoadMoreRequested() {
                    getShopDataList(showCuXiao, mCurSortId);
                }
            }, rcRight);
            shopDataAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    GoodsSearchBean.ProductList item = (GoodsSearchBean.ProductList) baseQuickAdapter.getData().get(i);
                    switch (view.getId()) {
                        case R.id.iv_plus:
                        case R.id.tv_more_guige:
                            if ("2".equals(shopOpenState)) {
                                ToastUtil.alertCenter(getActivity(),"本店休息中，欢迎营业时间再来选购!");
                            } else {
                                if (null != mParentFragment) mParentFragment.addCart(item);
                            }
                            break;
                        case R.id.iv_reduce:
                            if (null == cartListBean) {
                                return;
                            }
                            for (CartListBean.ProductList data : cartListBean) {
                                if (data.getMpId() == item.getMpId()) {
                                    if (null != mParentFragment)
                                        mParentFragment.updateGoodsCount(data.getItemId(), data.getMpId(), data.getNum() - 1);
                                    break;
                                }
                            }
                            break;
                    }
                }
            });
        } else {
            if (mCurPage == 1) {
                shopDataAdapter.setNewData(productList);
            } else {
                shopDataAdapter.loadMoreComplete();
                shopDataAdapter.addData(productList);
            }
        }
        if (null != cartListBean) {
            setGoodBuyNum();
        }
        checkNoMoreData();
        mCurPage++;
    }

    *//**
     * 分页加载没有更多数据
     *//*
    private void checkNoMoreData() {
        if (mCurPage * mPageNum >= mTotalCount) {
            shopDataAdapter.setEnableLoadMore(false);
        } else {
            shopDataAdapter.setEnableLoadMore(true);
        }
    }

    *//**
     * 设置商品加入购物车数量
     *//*
    private void setGoodBuyNum() {
        if (null == shopDataAdapter) return;
        if (null == cartListBean) {
            List<GoodsSearchBean.ProductList> data = shopDataAdapter.getData();
            for (GoodsSearchBean.ProductList item : data) {
                item.setCartNum(0);
            }
            shopDataAdapter.notifyDataSetChanged();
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

    private CategoryAdapter mLeftCategoryAdapter;
    private ArrayList<ChildCategoryBean.DataBean> mCuXiaoTags = new ArrayList<>();
    //特价
    private ArrayList<ChildCategoryBean.DataBean> mTeJiaTags = new ArrayList<>();
    //直降
    private ArrayList<ChildCategoryBean.DataBean> mZhiJiangTags = new ArrayList<>();
    //折扣
    private ArrayList<ChildCategoryBean.DataBean> mZheKouTags = new ArrayList<>();
    //满减
    private ArrayList<ChildCategoryBean.DataBean> mManJianTags = new ArrayList<>();

    *//**
     * 设置左侧类目数据
     *
     * @param result
     *//*
    private void setLeftCategoryData(ChildCategoryBean result) {
        mCuXiaoTags.clear();
        mTeJiaTags.clear();
        mZhiJiangTags.clear();
        mZheKouTags.clear();
        mManJianTags.clear();
        rcLeft.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        final boolean showCuXiao = mCuXiaoData != null && mCuXiaoData.getData() != null && mCuXiaoData.getData().size() > 0;
        if(result == null){
            mLeftTagSelectPos = 0;
        }
        boolean onlyCuXiaoData = false;//表示只要促销数据
        if (null == result) {
            onlyCuXiaoData = true;
            result = new ChildCategoryBean(new ArrayList<>());
        }
        ;

        int position = 0;
        if (showCuXiao) {
            //result.getData().add(0, new ChildCategoryBean.DataBean());
            ArrayList<HomeShopCouponsTagsBean.DataBean> cuXiaoDataData = mCuXiaoData.getData();
            *//*for (HomeShopCouponsTagsBean.DataBean bean : cuXiaoDataData) {
                mCuXiaoTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), bean.getPromotionId()));
            }*//*
            for (HomeShopCouponsTagsBean.DataBean bean : cuXiaoDataData) {
                if(bean.getPromType() == 1 && bean.getPromotionType() == 1){
                    mTeJiaTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(),bean.getRuleDesc(), bean.getPromotionId()));
                }
                if(bean.getPromType() == 1 && bean.getPromotionType() == 8){
                    mZhiJiangTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), bean.getRuleDesc(),bean.getPromotionId()));
                }
                if(bean.getPromType() == 1 && bean.getPromotionType() == 7){
                    mZheKouTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(),bean.getRuleDesc(), bean.getPromotionId()));
                }
                if(bean.getPromType() == 3 && bean.getPromotionType() == 1004){
                    mManJianTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(),bean.getRuleDesc(), bean.getPromotionId()));
                }
                if(bean.getPromType() == 2 && bean.getPromotionType() == 1002){
                    mManJianTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(),bean.getRuleDesc(), bean.getPromotionId()));
                }
                mCuXiaoTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(),bean.getRuleDesc(), bean.getPromotionId()));
            }
            if(mTeJiaTags != null && !mTeJiaTags.isEmpty()){
                result.getData().add(position, new ChildCategoryBean.DataBean("特价",true,mTeJiaTags));
                position ++;
            }
            if(mZhiJiangTags != null && !mZhiJiangTags.isEmpty()){
                result.getData().add(position, new ChildCategoryBean.DataBean("直降",true,mZhiJiangTags));
                position ++;
            }
            if(mZheKouTags != null && !mZheKouTags.isEmpty()){
                result.getData().add(position, new ChildCategoryBean.DataBean("折扣",true,mZheKouTags));
                position ++;
            }
            if(mManJianTags != null && !mManJianTags.isEmpty()){
                result.getData().add(position, new ChildCategoryBean.DataBean("满减",true,mManJianTags));
                position ++;
            }
            *//*if(mTeJiaTags != null && !mTeJiaTags.isEmpty()){
                result.getData().add(0, new ChildCategoryBean.DataBean());
            }*//*
            //result.getData().add(0, new ChildCategoryBean.DataBean());
        }
        mLeftTagSelectPos = position;
        mLeftCategoryAdapter = new CategoryAdapter( result.getData());
        ChildCategoryBean finalResult = result;
        mLeftCategoryAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                ChildCategoryBean.DataBean dataBean = (ChildCategoryBean.DataBean) baseQuickAdapter.getItem(i);
                Log.v("sdasdasda888","==="+dataBean.getIsCuXiaoItem());
                if (mLeftTagSelectPos != i) {
                    mLeftTagSelectPos = i;
                    if (dataBean.getIsCuXiaoItem()) {
                        //tvSortAll.setText(dataBean.getName());
                        tvSortAll.setText("综合");
                        set3CategoryData(true, dataBean.getChildCategoryData());
                        mCurPage = 1;
                        if (null != shopDataAdapter) shopDataAdapter.setNewData(null);
                        if (dataBean.getChildCategoryData().size() > 0) {
                            getShopDataList(showCuXiao, dataBean.getChildCategoryData().get(0).getPromotionIds());
                            tvYouhuiMsg.setVisibility(View.VISIBLE);
                            //tvYouhuiMsg.setVisibility(View.GONE);
                            if(!StringUtil.isEmpty(dataBean.getChildCategoryData().get(0).getRuleDesc())){
                                tvYouhuiMsg.setText(dataBean.getChildCategoryData().get(0).getRuleDesc());
                            }else {
                                tvYouhuiMsg.setText(dataBean.getChildCategoryData().get(0).getName());
                            }
                        }
                    } else {
                        tvSortAll.setText("综合");
                        tvYouhuiMsg.setVisibility(View.GONE);
                        getRightData(finalResult.getData().get(mLeftTagSelectPos).getId());
                    }
                    mLeftCategoryAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
                    mLeftCategoryAdapter.notifyDataSetChanged();
                }
            }
        });
        rcLeft.setAdapter(mLeftCategoryAdapter);
        if (!onlyCuXiaoData)
            getRightData(result.getData().get(mLeftTagSelectPos).getId());
    }


    *//**
     * 获取右侧数据
     *
     * @param id
     *//*
    private void getRightData(long id) {
        flPosterHolder.setVisibility(View.GONE);
        flKindHolder.setVisibility(View.GONE);
        tvYouhuiMsg.setVisibility(View.GONE);
        if (null != shopDataAdapter) shopDataAdapter.setNewData(null);
        setSortView(0);
        if (null != mHotWorkRecommendAdapter) mHotWorkRecommendAdapter.setKeyWorkPos(-1);
        get2subCategory(id, false);
        getPosterData();
    }

    *//**
     * 获取海报信息
     *//*
    private void getPosterData() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("pageNum", 1);
        options.put("pageSize", 99);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPosterList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    setPosterData(result.getData().getPosters());
                }, throwable -> {
                    hideLoading();
                });
    }


    *//**
     * 设置海报数据
     *
     * @param posters
     *//*
    private void setPosterData(List<PosterListBean.DataBean.PostersBean> posters) {
        if (null != posters && posters.size() > 0) {
            flPosterHolder.setVisibility(View.VISIBLE);
            HomeShopPosterAdapter mBannerAdapter = new HomeShopPosterAdapter(this, posters, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    PosterListBean.DataBean.PostersBean data = (PosterListBean.DataBean.PostersBean) v.getTag();
                    ((SupportFragment) getParentFragment()).start(CmsFormatFragment.newInstance("" + data.getId()));
                    //((SupportFragment) getParentFragment()).start(HomeShopProjectActivitiesFragment.newInstance(data.getName(), data.getId()));
                }
            });
            lyBanner.setIndicator(new CircleIndicator(getContext()));
            lyBanner.setAdapter(mBannerAdapter);
        } else {
            flPosterHolder.setVisibility(View.GONE);
        }
    }


    *//**
     * 设置排序view
     *
     * @param pos
     *//*
    private void setSortView(int pos) {
        tvSortAll.setTextColor(Color.parseColor("#666666"));
        tvSortAll.getPaint().setFakeBoldText(false);
        tvSortPrice.setTextColor(Color.parseColor("#666666"));
        tvSortPrice.getPaint().setFakeBoldText(false);
        tvSortSold.setTextColor(Color.parseColor("#666666"));
        tvSortSold.getPaint().setFakeBoldText(false);
        ivSortPrice.setImageResource(R.mipmap.price_normal);
        switch (pos) {
            case 0:
                tvSortAll.setTextColor(Color.parseColor("#FF4050"));
                //tvSortAll.getPaint().setFakeBoldText(true);
                break;
            case 1:
                //tvSortSold.getPaint().setFakeBoldText(true);
                tvSortSold.setTextColor(Color.parseColor("#FF4050"));
                break;
            case 2:
                //tvSortPrice.getPaint().setFakeBoldText(true);
                ivSortPrice.setImageResource(R.mipmap.price_asc);
                tvSortPrice.setTextColor(Color.parseColor("#FF4050"));
                break;
            case 3:
                //tvSortPrice.getPaint().setFakeBoldText(true);
                ivSortPrice.setImageResource(R.mipmap.price_desc);
                tvSortPrice.setTextColor(Color.parseColor("#FF4050"));
                break;
        }
        mSortType = pos;
    }

    @OnClick({R.id.tv_sort_all, R.id.tv_sort_sold, R.id.ll_sort_price, R.id.iv_open, R.id.fl_all_kind_holder, R.id.iv_close})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.tv_sort_all:
                if (mSortType == 0) {
                    return;
                }
                setSortView(0);
                mCurPage = 1;
                if (null != shopDataAdapter) shopDataAdapter.setEnableLoadMore(true);
                getShopDataList(showCuXiao, mCurSortId);
                break;
            case R.id.tv_sort_sold:
                // 销量
                if (mSortType == 1) {
                    return;
                }
                setSortView(1);
                mCurPage = 1;
                if (null != shopDataAdapter) shopDataAdapter.setEnableLoadMore(true);
                getShopDataList(showCuXiao, mCurSortId);
                break;
            case R.id.ll_sort_price:
                if (mSortType < 2) {
                    setSortView(2);
                } else if (mSortType == 2) {
                    setSortView(3);
                } else if (mSortType == 3) {
                    setSortView(2);
                }
                mCurPage = 1;
                if (null != shopDataAdapter) shopDataAdapter.setEnableLoadMore(true);
                getShopDataList(showCuXiao, mCurSortId);
                break;
            case R.id.iv_open:
                if (null != mHotWorkRecommendAdapter)
                    showAllKindView(mHotWorkRecommendAdapter.getData());
                break;
            case R.id.iv_close:
                flAllKindHolder.setVisibility(View.GONE);
                break;
            case R.id.fl_all_kind_holder:
                break;
        }
    }

    *//**
     * 展开显示所有二级分类
     *
     * @param data
     *//*
    private void showAllKindView(List<ChildCategoryBean.DataBean> data) {
        flAllKindHolder.setVisibility(View.VISIBLE);
        if (null == mAllHotWrokRecomendAdater) {
            rcAllKind.setLayoutManager(new GridLayoutManager(getContext(), 2));
            mAllHotWrokRecomendAdater = new AllHotWorkRecommendAdapter(false, data);
            mAllHotWrokRecomendAdater.setKeyWorkPos(mHotWorkRecommendAdapter.getKeyWorkPos());
            mAllHotWrokRecomendAdater.notifyDataSetChanged();
            rcAllKind.setAdapter(mAllHotWrokRecomendAdater);
            mAllHotWrokRecomendAdater.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int position) {
                    switch (view.getId()) {
                        case R.id.tv_name:
                            if (mAllHotWrokRecomendAdater.getKeyWorkPos() == position) {
                                flAllKindHolder.setVisibility(View.GONE);
                                return;
                            }
                            mAllHotWrokRecomendAdater.setKeyWorkPos(position);
                            mAllHotWrokRecomendAdater.notifyDataSetChanged();
                            mHotWorkRecommendAdapter.setKeyWorkPos(position);
                            mHotWorkRecommendAdapter.notifyDataSetChanged();
                            mCurPage = 1;
                            if (null != shopDataAdapter) shopDataAdapter.setNewData(null);
                            if (showCuXiao) {
                                ChildCategoryBean.DataBean bean = ((ChildCategoryBean.DataBean) baseQuickAdapter.getItem(mAllHotWrokRecomendAdater.getKeyWorkPos()));
                                getShopDataList(true, bean.getPromotionIds());
                                if(!StringUtil.isEmpty(bean.getRuleDesc())){
                                    tvYouhuiMsg.setText(bean.getRuleDesc());
                                }else {
                                    tvYouhuiMsg.setText(bean.getName());
                                }
                            } else {
                                getShopDataList(false, ((ChildCategoryBean.DataBean) baseQuickAdapter.getItem(mAllHotWrokRecomendAdater.getKeyWorkPos())).getId());
                            }
                            flAllKindHolder.setVisibility(View.GONE);
                            break;
                    }
                }
            });
        } else {
            mAllHotWrokRecomendAdater.resetData(false, data);
            mAllHotWrokRecomendAdater.setKeyWorkPos(mHotWorkRecommendAdapter.getKeyWorkPos());
            mAllHotWrokRecomendAdater.notifyDataSetChanged();
        }
    }

    private List<CartListBean.ProductList> cartListBean;

    *//**
     * 根据购物车重新设置商品列表加入购物车数量
     * @param cartList
     *//*
    public void onRestGoodData(List<CartListBean.ProductList> cartList) {
        this.cartListBean = cartList;
        setGoodBuyNum();
    }*/
}
