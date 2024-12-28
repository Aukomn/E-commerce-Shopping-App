package cn.walmart.app.wemother.shop.shopdetails.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.youth.banner.Banner;
import com.youth.banner.indicator.CircleIndicator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemother.CmsFormatFragment;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.wemother.shop.shopdetails.adapter.AllHotWorkRecommendAdapter;
import cn.walmart.app.wemother.shop.shopdetails.adapter.CategoryAdapter;
import cn.walmart.app.wemother.shop.shopdetails.adapter.HomeShopPosterAdapter;
import cn.walmart.app.wemother.shop.shopdetails.adapter.HotWorkRecommendAdapter;
import cn.walmart.app.wemother.shop.shopdetails.adapter.ShopAllCateDataAdapter;
import cn.walmart.app.wemother.shop.shopdetails.bean.ChildCategoryBean;
import cn.walmart.app.wemother.shop.shopdetails.bean.HomeShopCouponsTagsBean;
import cn.walmart.app.wemother.shop.shopdetails.bean.PosterListBean;
import cn.walmart.app.wemother.search.model.CartListBean;
import cn.walmart.app.wemother.search.bean.GoodsSearchBean;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.Constants;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemwidget.recyclerview.CenterLinearLayoutManager;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 店铺商品子页面
 */
public class NewHomeShopDetailChildShopFragment extends HomeShopBaseFragment {
    @BindView(R.id.rc_left)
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
    @BindView(R.id.refresh)
    SmartRefreshLayout refreshLayout;
    @BindView(R.id.tv_kind_name)
    TextView tvCurCateName;
    @BindView(R.id.top_cate)
    FrameLayout top_cate;
    @BindView(R.id.ly_sort)
    LinearLayout ly_sort;
    private int mLeftTagSelectPos;
    private ShopAllCateDataAdapter shopDataAdapter;

    private final int mPageNum = 10;
    private String shopOpenState;

    //商品列表三级类目
    private HotWorkRecommendAdapter mHotWorkRecommendAdapter;

    private HomeShopCouponsTagsBean mCuXiaoData;

    private HomeShopDetailsFragment mParentFragment;

    private AllHotWorkRecommendAdapter mAllHotWrokRecomendAdater;

    private CenterLinearLayoutManager mCenterLayoutManager;

    //类目id
    private String navCategoryIds;

    //商品id
    private String mpId;
    //搜索keyWord
    private String keyWord;

    /**
     * 记录所有分类数据
     */
    private ChildCategoryBean mAllCategoryBean = new ChildCategoryBean();
    private int mCurParentCatePos;
    private int mCurChildCatePos;
    private LinearLayoutManager mShopListLayoutManager;
    private int mCurCateTotalCount;
    private boolean mAutoLoadingMoreData;

    /**
     * 临时用于保存当前小类的位置，用于二级类目跳转
     */
    //private int tempCurChildCatePos = 0;

    public static NewHomeShopDetailChildShopFragment getInstance(String shopId) {
        NewHomeShopDetailChildShopFragment fragment = new NewHomeShopDetailChildShopFragment();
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
        if (mShopId != null) {
            shopOpenState = CacheUtil.getObject(App.getInstance(), Constants.SHOP_STATE + mShopId);
        }
        //tvSortAll.getPaint().setFakeBoldText(true);
        refreshLayout.setEnableLoadMore(false);
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                if (mLeftTagSelectPos > 0) {
                    mLeftTagSelectPos--;
                    ChildCategoryBean.DataBean dataBean = mLeftCategoryAdapter.getItem(mLeftTagSelectPos);
                    rightAllShopListScrollToPos(dataBean);
                    mLeftCategoryAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
                    setShopTopTitle();
                } else {
                    queryStorePromotionTags();
                }
            }
        });
        queryStorePromotionTags();
    }

    /**
     * 查询店铺营销标签
     */
    public void queryStorePromotionTags() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("companyId", "3000");
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryStorePromotionGroup(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    mCuXiaoData = result;
                    mAllCategoryBean = new ChildCategoryBean();
                    mAllCategoryBean.setData(new ArrayList<>());
                    mCurParentCatePos = 0;
                    mLeftTagSelectPos = 0;
                    mCurChildCatePos = -1;
                    if (null != shopDataAdapter) shopDataAdapter.setNewData(null);
                    if(mpId != null){
                        mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("推荐",true,"推荐", mpId));
                    }
                    if(keyWord != null){
                        mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("搜索",true,"搜索", keyWord));
                    }
                    addCuXiaoCategory();
                    getRootCategoryWithNologin();
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 添加促销类目
     * todo：注意，这里的大分类 promotionIds 可能不准，如果有小分类的时候不可以直接使用，但是小分类的是没问题的，可以直接使用
     */
    private void addCuXiaoCategory() {
        boolean showCuXiao = mCuXiaoData != null && mCuXiaoData.getData() != null && mCuXiaoData.getData().size() > 0;
        if (!showCuXiao) return;
        //特价
        ArrayList<ChildCategoryBean.DataBean> mTeJiaTags = new ArrayList<>();
        //直降
        ArrayList<ChildCategoryBean.DataBean> mZhiJiangTags = new ArrayList<>();
        //折扣
        ArrayList<ChildCategoryBean.DataBean> mZheKouTags = new ArrayList<>();
        //满减
        ArrayList<ChildCategoryBean.DataBean> mManJianTags = new ArrayList<>();
        ArrayList<HomeShopCouponsTagsBean.DataBean> cuXiaoDataData = mCuXiaoData.getData();
        for (HomeShopCouponsTagsBean.DataBean bean : cuXiaoDataData) {
            if (bean.getPromType() == 1 && bean.getPromotionType() == 1) {
                mTeJiaTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), true, bean.getRuleDesc(), bean.getPromotionIds()));
            }
            if (bean.getPromType() == 1 && bean.getPromotionType() == 8) {
                mZhiJiangTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), true, bean.getRuleDesc(), bean.getPromotionIds()));
            }
            if (bean.getPromType() == 1 && bean.getPromotionType() == 7) {
                mZheKouTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), true, bean.getRuleDesc(), bean.getPromotionIds()));
            }
            if (bean.getPromType() == 3 && bean.getPromotionType() == 1004) {
                ArrayList<HomeShopCouponsTagsBean.DataBean> promotionInfoSecExtList = bean.getPromotionInfoSecExtList();
                if(promotionInfoSecExtList != null && !promotionInfoSecExtList.isEmpty()){
                    for (HomeShopCouponsTagsBean.DataBean manJianBean : promotionInfoSecExtList) {
                        mManJianTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(manJianBean.getDescription()) ? manJianBean.getIconText() : manJianBean.getDescription(), true, manJianBean.getRuleDesc(), manJianBean.getPromotionIds()));
                    }
                }else {
                    //这种情况是，满减里面promotionInfoSecExtList为null，即满减没有二级分类，id用的是promotionId（不是promotionIds）
                    mManJianTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), true, bean.getRuleDesc(), bean.getPromotionId()+""));
                }
            }
            if (bean.getPromType() == 2 && bean.getPromotionType() == 1002) {
                ArrayList<HomeShopCouponsTagsBean.DataBean> promotionInfoSecExtList = bean.getPromotionInfoSecExtList();
                if(promotionInfoSecExtList != null && !promotionInfoSecExtList.isEmpty()){
                    for (HomeShopCouponsTagsBean.DataBean manJianBean : promotionInfoSecExtList) {
                        mManJianTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(manJianBean.getDescription()) ? manJianBean.getIconText() : manJianBean.getDescription(), true, manJianBean.getRuleDesc(), manJianBean.getPromotionIds()));
                    }
                }else {
                    //这种情况是，满减里面promotionInfoSecExtList为null，即满减没有二级分类，id用的是promotionId（不是promotionIds）
                    mManJianTags.add(new ChildCategoryBean.DataBean(TextUtils.isEmpty(bean.getDescription()) ? bean.getIconText() : bean.getDescription(), true, bean.getRuleDesc(), bean.getPromotionId()+""));
                }
            }
        }
        if (!mTeJiaTags.isEmpty()) {
            if (mTeJiaTags.size() == 1) {
                ChildCategoryBean.DataBean dataBean = mTeJiaTags.get(0);
                dataBean.setName("特价");
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), dataBean);
            } else {
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("特价", true, mTeJiaTags.get(0).getPromotionIds(), mTeJiaTags));
            }
        }
        if (!mZhiJiangTags.isEmpty()) {
            if (mZhiJiangTags.size() == 1) {
                ChildCategoryBean.DataBean dataBean = mZhiJiangTags.get(0);
                dataBean.setName("直降");
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), dataBean);
            } else {
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("直降", true, mZhiJiangTags.get(0).getPromotionIds(), mZhiJiangTags));
            }
        }
        if (!mZheKouTags.isEmpty()) {
            if (mZheKouTags.size() == 1) {
                ChildCategoryBean.DataBean dataBean = mZheKouTags.get(0);
                dataBean.setName("折扣");
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), dataBean);
            } else {
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("折扣", true, mZheKouTags.get(0).getPromotionIds(), mZheKouTags));
            }
        }
        if (!mManJianTags.isEmpty()) {
            if (mManJianTags.size() == 1) {
                ChildCategoryBean.DataBean dataBean = mManJianTags.get(0);
                dataBean.setName("满减");
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), dataBean);
            } else {
                mAllCategoryBean.getData().add(mAllCategoryBean.getData().size(), new ChildCategoryBean.DataBean("满减", true, mManJianTags.get(0).getPromotionIds(), mManJianTags));
            }
        }
        mCuXiaoData = null;
    }

    /**
     * 查询左侧类目，这个实际上是获取跟类目id
     */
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
                    if (null != mAllCategoryBean.getData() && !mAllCategoryBean.getData().isEmpty()){
                        tvCurCateName.setText(mAllCategoryBean.getData().get(mLeftTagSelectPos).getName());
                        if("推荐".equals(mAllCategoryBean.getData().get(mLeftTagSelectPos).getName())){
                            top_cate.setVisibility(View.GONE);
                        }else {
                            top_cate.setVisibility(View.VISIBLE);
                        }
                        if("搜索".equals(mAllCategoryBean.getData().get(mLeftTagSelectPos).getName())){
                            tvCurCateName.setText("搜索 "+keyWord+" 的内容");
                            tvSortAll.setVisibility(View.GONE);
                            ly_sort.setVisibility(View.GONE);
                        }else {
                            tvSortAll.setVisibility(View.VISIBLE);
                            ly_sort.setVisibility(View.VISIBLE);
                        }
                    }
                    if (null == result.getData()) {
                        setLeftCategoryData();
                    } else {
                        get2subCategory(result.getData().getId());
                    }
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 临时保存总的类型
     */
    private ArrayList<ChildCategoryBean.DataBean> mChildCategoryBean;

    /**
     * 获取2级类目(应该是下级类目，比如3级4级。。。)
     *
     * @param id
     */
    private void get2subCategory(long id) {
        int cuXiaoNum = mAllCategoryBean.getData().size();
        Map<String, Object> options = new HashMap<>();
        options.put("parentId", id);
        options.put("platformId", "3");
        options.put("treeHigh", "1");
        options.put("companyId", "3000");
        RetrofitClient.getInstance()
                .getNewApiService()
                .get2CategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    mChildCategoryBean = result.getData();
                    for(int i=0;i<result.getData().size();i++){
                        if((result.getData().get(i).getId()+"").equals(navCategoryIds)){
                            //类目选中的1级分类
                            mCurParentCatePos = i + cuXiaoNum;
                        }
                    }
                    if (cuXiaoNum >= 3) {//促销就超过3个了，直接显示左侧
                        if (null != mChildCategoryBean) {
                            for (ChildCategoryBean.DataBean item : mChildCategoryBean) {
                                mAllCategoryBean.getData().add(item);
                            }
                        }
                        setLeftCategoryData();
                    } else {
                        if (null != mChildCategoryBean && mChildCategoryBean.size() > 0) {
                            ChildCategoryBean.DataBean item = mChildCategoryBean.remove(0);
                            mAllCategoryBean.getData().add(item);
                            get3subCategory(item.getId(), true);
                        } else {
                            setLeftCategoryData();
                        }
                    }
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 获取2级类目
     *
     * @param id
     */
    private void get3subCategory(long id, boolean checkNum) {
        Map<String, Object> options = new HashMap<>();
        options.put("parentId", id);
        options.put("platformId", "3");
        options.put("treeHigh", "1");
        options.put("companyId", "3000");
        RetrofitClient.getInstance()
                .getNewApiService()
                .get2CategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (mAllCategoryBean.getData().size() < 3) {//没有加载完3个呢
                        mAllCategoryBean.getData().get(mAllCategoryBean.getData().size() - 1).setChildCategoryData(result.getData());
                        if (mChildCategoryBean.size() > 0) {
                            ChildCategoryBean.DataBean item = mChildCategoryBean.remove(0);
                            mAllCategoryBean.getData().add(item);
                            get3subCategory(item.getId(), true);
                        } else {//总共不到3个，则直接显示
                            mChildCategoryBean = null;
                            setLeftCategoryData();
                        }
                    } else {
                        if (checkNum) {
                            mAllCategoryBean.getData().get(mAllCategoryBean.getData().size() - 1).setChildCategoryData(result.getData());
                            for (ChildCategoryBean.DataBean item : mChildCategoryBean) {
                                mAllCategoryBean.getData().add(item);
                            }
                            setLeftCategoryData();
                        } else {
                            ArrayList<ChildCategoryBean.DataBean> dataBeans = mAllCategoryBean.getData();
                            for (ChildCategoryBean.DataBean ite : dataBeans) {
                                if (ite.getId() == id) {
                                    ite.setChildCategoryData(result.getData());
                                    if (mChildCategoryBean.size() > 0) {
                                        ChildCategoryBean.DataBean item = mChildCategoryBean.remove(0);
                                        get3subCategory(item.getId(), false);
                                    } else {
                                        mChildCategoryBean = null;
                                        if (!mAutoLoadingMoreData) checkAutoLoadMoreData();
                                    }
                                    return;
                                }
                            }
                        }
                    }
                }, throwable -> {
                    hideLoading();
                });
    }


    /**
     * 设置三级类目数据
     *
     * @param data
     */
    private void set3CategoryData(boolean cuXiao, ArrayList<ChildCategoryBean.DataBean> data) {
        flAllKindHolder.setVisibility(View.GONE);
        if (null == data || data.size() == 0) {
            flKindHolder.setVisibility(View.GONE);
        } else {
            flKindHolder.setVisibility(View.VISIBLE);
            if (null == mHotWorkRecommendAdapter) {
                mHotWorkRecommendAdapter = new HotWorkRecommendAdapter(cuXiao, data);
                mCenterLayoutManager = new CenterLinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
                rcKind.setLayoutManager(mCenterLayoutManager);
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
                                setBottomShopDataToCur2CatePos(i);
//                                if (mAllCategoryBean.getData().get(mLeftTagSelectPos).getIsCuXiaoItem()) {
//                                    String ruleDesc = mAllCategoryBean.getData().get(mLeftTagSelectPos).getChildCategoryData().get(i).getRuleDesc();
//                                    tvYouhuiMsg.setVisibility(View.VISIBLE);
//                                    if (!StringUtil.isEmpty(ruleDesc)) {
//                                        tvYouhuiMsg.setText(ruleDesc);
//                                    } else {
//                                        tvYouhuiMsg.setText(mAllCategoryBean.getData().get(mLeftTagSelectPos).getChildCategoryData().get(i).getName());
//                                    }
//                                } else {
                                tvYouhuiMsg.setVisibility(View.GONE);
//                                }
                                break;
                        }
                    }
                });
            } else {
                mHotWorkRecommendAdapter.resetData(cuXiao, data);
            }
            mHotWorkRecommendAdapter.setSelectPos(0);
            if (mHotWorkRecommendAdapter.getData().size() > 2) {
                ivOpen.setVisibility(View.VISIBLE);
            } else {
                ivOpen.setVisibility(View.GONE);
            }
        }
    }

    /**
     * 用于保存当前正在加载的类目 可以是大类也可以是小类
     */
    private ChildCategoryBean.DataBean mCurCateDataBean;

    /**
     * 搜索商品列表
     */
    private void getShopDataList(ChildCategoryBean.DataBean dataBean) {
        mCurCateDataBean = dataBean;
        if (dataBean.getIsCuXiaoItem() && !StringUtil.isEmpty(dataBean.getPromotionIds()) && dataBean.getPromotionIds().equals(mpId)) {
            //说明是推荐商品
            getMerchant(mpId);
            return;
        }
        if (dataBean.getIsCuXiaoItem() && !StringUtil.isEmpty(dataBean.getPromotionIds()) && dataBean.getPromotionIds().equals(keyWord)) {
            //说明是搜索商品
            getSearchList(dataBean);
            return;
        }
        Map<String, Object> map = new HashMap<>();
        map.put("storeId", mShopId);
        map.put("companyId", "3000");
        map.put("coverProvinceIds", "");
        map.put("priceRange", "");
        map.put("pageNo", dataBean.getmCurPage());
        map.put("pageSize", 10);
        map.put("platformId", "3");
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("isAllChannel", 1);
        if (dataBean.getIsCuXiaoItem()) {
            map.put("promotionIds", StringUtil.isEmpty(dataBean.getPromotionIds()) ? "" : dataBean.getPromotionIds());//
        } else {
            map.put("mCategoryIds", dataBean.getId() + "");//
        }

        //后台排序方式 "10","综合","12", "最新发布", "13","价格从低到高","14", "价格从高到低","15", "销量从高到低","16", "评分从高到低","17","评论数量从高到低","23","积分价格从低到高","24", "积分价格从高到低"
        //0 表示综合 1表示销量 2表示价格升序 3表示价格降序
        switch (dataBean.getSortType()) {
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
                    mCurCateTotalCount = searchResult.getTotalCount();
                    getShopPrice(searchResult.getProductList());
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    // 搜索商品接口
    @SuppressLint("CheckResult")
    private void getSearchList(ChildCategoryBean.DataBean dataBean) {
        Map<String, Object> map = new HashMap<>();
        map.put("storeId", mShopId);
        map.put("companyId", "3000");
        map.put("coverProvinceIds", "");
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("priceRange", "");
        map.put("platformId", 3);
        map.put("isAllChannel", 1);
        map.put("pageNo", dataBean.getmCurPage());
        map.put("pageSize", 10);
        map.put("keyword", keyWord);
        map.put("sortType", "10");

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    mCurCateTotalCount = searchResult.getTotalCount() > 40 ? 40 : searchResult.getTotalCount();
                    getShopPrice(searchResult.getProductList());

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    /**
     * 获取商品信息
     *
     * @param goodsId
     */
    public void getMerchant(String goodsId) {
        Map<String, Object> options = new HashMap<>();
        options.put("mpId", goodsId);

        RetrofitClient.getInstance().getNewApiService()
                .getMerchant(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<GoodsSearchBean.ProductList> searchResult = new ArrayList<>();
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(result.getId());
                    productList.setTypeOfProduct(result.getTypeOfProduct());
                    productList.setExtField5(result.getExtField5());
                    productList.setName(result.getChineseName());
                    productList.setPicUrl(result.getMainPictureUrl());
                    searchResult.add(productList);
                    mCurCateTotalCount = 1;
                    getShopPrice(searchResult);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取价格失败
     */
    @Override
    protected void getShopPriceFail() {
        super.getShopPriceFail();
        hideLoading();
        if (null != refreshLayout) refreshLayout.finishRefresh(false);
    }

    private boolean mLoadOtherCategory = false;

    /**
     *
     */
    private void loadOtherCategory() {
        if (mLoadOtherCategory) return;
        if (null != mChildCategoryBean && mChildCategoryBean.size() > 0) {
            mLoadOtherCategory = true;
            ChildCategoryBean.DataBean item = mChildCategoryBean.remove(0);
            get3subCategory(item.getId(), false);
        }
    }

    /**
     * 设置商品列表
     *
     * @param productList
     */
    @Override
    protected void setShopListData(List<GoodsSearchBean.ProductList> productList) {
        hideLoading();
        refreshLayout.finishRefresh(true);
        for (GoodsSearchBean.ProductList item : productList) {
            ChildCategoryBean.DataBean dataBean = mAllCategoryBean.getData().get(mCurParentCatePos);
            item.setFatherCateId(dataBean.getIsCuXiaoItem() ? dataBean.getPromotionIds() : dataBean.getId()+"");
            if (mCurChildCatePos == -1) {
                item.setCateId("-1");
            } else {
                ChildCategoryBean.DataBean bean = mAllCategoryBean.getData().get(mCurParentCatePos).getChildCategoryData().get(mCurChildCatePos);
                item.setCateId(bean.getIsCuXiaoItem() ? bean.getPromotionIds() : bean.getId()+"");
            }
        }
        if (mCurCateTotalCount <= mCurCateDataBean.getmCurPage() * mPageNum) {//这个类目数据加载完了
            mCurCateDataBean.setLoadDataFinish(true);
//            if (null == mCurCateDataBean.getProductList()) {
//                mCurCateDataBean.setProductList(productList);
//            } else {
//                mCurCateDataBean.getProductList().addAll(productList);
//            }
        } else {
            mCurCateDataBean.setLoadDataFinish(false);
//            if (null == mCurCateDataBean.getProductList()) {
//                mCurCateDataBean.setProductList(productList);
//            } else {
//                mCurCateDataBean.getProductList().addAll(productList);
//            }
            mCurCateDataBean.addCurPage();
        }
        if (null != cartListBean) {
            setGoodBuyNum(productList);
        }
        if (null == shopDataAdapter) {
            ArrayList<MultiItemEntity> temp = new ArrayList<>();
            temp.addAll(productList);
            shopDataAdapter = new ShopAllCateDataAdapter(mShopId, temp);
            mShopListLayoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
            rcRight.setLayoutManager(mShopListLayoutManager);
            rcRight.setAdapter(shopDataAdapter);
            rcRight.setOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    if (null == refreshLayout || null == rcRight) return;
                    if (mLeftTagSelectPos == 0 && mShopListLayoutManager.findFirstCompletelyVisibleItemPosition() == 0) {
                        refreshLayout.setNestedScrollingEnabled(true);
                        rcRight.setNestedScrollingEnabled(true);
                    } else {
                        refreshLayout.setNestedScrollingEnabled(false);
                        rcRight.setNestedScrollingEnabled(false);
                    }
                    if (!mAutoLoadingMoreData) {
                        checkAutoLoadMoreData();
                    }
                    checkCurCategory();
                }
            });
            shopDataAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    if (shopDataAdapter.getItem(i).getItemType() == 0) {
//                        ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(((GoodsSearchBean.ProductList) shopDataAdapter.getItem(i)).getMpId() + ""));
                        GoodsDetailFragment.startFragment(NewHomeShopDetailChildShopFragment.this,((GoodsSearchBean.ProductList) shopDataAdapter.getItem(i)).getMpId() + "");
                    }
                }
            });
            shopDataAdapter.setEnableLoadMore(false);
            shopDataAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                @Override
                public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    MultiItemEntity itemEntity = (MultiItemEntity) baseQuickAdapter.getData().get(i);
                    switch (itemEntity.getItemType()) {
                        case 0:
                            GoodsSearchBean.ProductList item = (GoodsSearchBean.ProductList) baseQuickAdapter.getData().get(i);
                            switch (view.getId()) {
                                case R.id.iv_plus:
                                case R.id.tv_more_guige:
                                case R.id.ll_min_pay:
                                    if (mShopId != null) {
                                        shopOpenState = CacheUtil.getObject(App.getInstance(), Constants.SHOP_STATE + mShopId);
                                    }
                                    if ("2".equals(shopOpenState)) {
                                        ToastUtil.alertCenter(getActivity(), "本店休息中，欢迎营业时间再来选购!");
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
                                            if (null != mParentFragment){

                                                int count = data.getNum() - 1;
                                                int currentNum = data.getNum();

                                                if(item != null && item.getMinPurchaseQty() > 1 && item.getMinPurchaserTurn() == 1){
                                                    if(currentNum <= item.getMinPurchaseQty()){
                                                        count = 0;
                                                    }else {
                                                        if(item.getMultiple() == 1){
                                                            if(currentNum % item.getMinPurchaseQty() != 0){
                                                                count = currentNum - currentNum % item.getMinPurchaseQty();
                                                            }else {
                                                                count = currentNum - item.getMinPurchaseQty();
                                                            }
                                                        }else {
                                                            count = currentNum - 1;
                                                        }
                                                    }
                                                }

                                                mParentFragment.updateGoodsCount(data.getItemId(), data.getMpId(), count);
                                            }
                                            break;
                                        }
                                    }
                                    break;
                            }
                            break;
                        case 1:
                            ChildCategoryBean.DataBean bean = (ChildCategoryBean.DataBean) baseQuickAdapter.getData().get(i);
                            reloadDataBySortType(view, bean);
                            break;
                    }
                }
            });
            mAutoLoadingMoreData = false;
            checkAutoLoadMoreData();
        } else {
            mAutoLoadingMoreData = false;
            shopDataAdapter.addData(productList);
            checkAutoLoadMoreData();
        }
        rcRight.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (null != rcRight) rcRight.requestLayout();
            }
        }, 500);
    }

    /**
     * 重新加载数据
     *
     * @param view
     * @param bean
     */
    private void reloadDataBySortType(View view, ChildCategoryBean.DataBean bean) {
        switch (view.getId()) {
            case R.id.tv_sort_all:
                if (bean.getSortType() == 0) return;
                bean.setmSortType(0);
                break;
            case R.id.ll_sort_price:
                if (bean.getSortType() == 2) {
                    bean.setmSortType(3);
                } else {
                    bean.setmSortType(2);
                }
                break;
            case R.id.tv_sort_sold:
                if (bean.getSortType() == 1) return;
                bean.setmSortType(1);
                break;
        }
        shopDataAdapter.setNewData(null);
        reloadCurBottomAllData(bean);
    }

    /**
     * 右侧商品滚动到指定左侧选中大类位置
     *
     * @param dataBean
     */
    private void reloadCurBottomAllData(ChildCategoryBean.DataBean dataBean) {
        ArrayList<ChildCategoryBean.DataBean> categoryBeanData = mAllCategoryBean.getData();
        int num = categoryBeanData.size();
        int index = 0;
        for (int i = 0; i < num; i++) {
            if (dataBean == categoryBeanData.get(i)) {
                index = i;
                break;
            }
        }
        for (int i = index; i < num; i++) {
            ChildCategoryBean.DataBean item = categoryBeanData.get(i);
            item.reset();
            if (null != item.getChildCategoryData()) {
                ArrayList<ChildCategoryBean.DataBean> childCategoryData = item.getChildCategoryData();
                for (ChildCategoryBean.DataBean bean : childCategoryData) {
                    bean.reset();
                }
            }
        }
        if (null != dataBean.getChildCategoryData()) {
            ArrayList<ChildCategoryBean.DataBean> categoryData = dataBean.getChildCategoryData();
            for (ChildCategoryBean.DataBean ite : categoryData) {
                ite.setmSortType(dataBean.getSortType());
            }
        }
        mLeftTagSelectPos = index;
        mCurParentCatePos = index;
        mLeftCategoryAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
        //加载数据
        getShopDataList(getCurRightDataId(dataBean));
        setShopTopTitle();
    }

    /**
     * 检查左侧分类位置和顶部二级分类位置
     */
    private void checkCurCategory() {
        if (mShopListLayoutManager.findFirstVisibleItemPosition() < 0) return;
        MultiItemEntity entity = shopDataAdapter.getData().get(mShopListLayoutManager.findFirstVisibleItemPosition());
        if (entity.getItemType() != 0) {
            return;
        }
        GoodsSearchBean.ProductList productList = (GoodsSearchBean.ProductList) entity;
        String fatherCateId = productList.getFatherCateId();
        String cateId = productList.getCateId();
        ArrayList<ChildCategoryBean.DataBean> data = mAllCategoryBean.getData();
        int size = data.size();
        for (int i = 0; i < size; i++) {
            ChildCategoryBean.DataBean bean = data.get(i);
            String id = bean.getIsCuXiaoItem() ? bean.getPromotionIds() : bean.getId()+"";
            if (!StringUtil.isEmpty(id) && id.equals(fatherCateId) && mLeftTagSelectPos != i) {
                mLeftTagSelectPos = i;
                mLeftCategoryAdapter.setLeftTagSelectPos(mLeftTagSelectPos);
                setShopTopTitle();
                return;
            }
        }
        ArrayList<ChildCategoryBean.DataBean> childCategoryData = data.get(mLeftTagSelectPos).getChildCategoryData();
        if (null != childCategoryData) {
            int childSize = childCategoryData.size();
            for (int i = 0; i < childSize; i++) {
                ChildCategoryBean.DataBean bean = childCategoryData.get(i);
                String id = bean.getIsCuXiaoItem() ? bean.getPromotionIds() : bean.getId()+"";
                if (!StringUtil.isEmpty(id) && id.equals(cateId)) {
                    if (null != mHotWorkRecommendAdapter) {
                        mHotWorkRecommendAdapter.setSelectPos(i);
                        mCenterLayoutManager.smoothScrollToPosition(rcKind, new RecyclerView.State(), i);
                    }
                    return;
                }
            }
        }
    }

    /**
     * 设置顶部信息显示
     */
    private void setShopTopTitle() {
        if (null == tvCurCateName || null == mLeftCategoryAdapter || null == mAllCategoryBean)
            return;
        tvCurCateName.setText(mLeftCategoryAdapter.getData().get(mLeftTagSelectPos).getName());
        if("推荐".equals(mLeftCategoryAdapter.getData().get(mLeftTagSelectPos).getName())){
            top_cate.setVisibility(View.GONE);
        }else {
            top_cate.setVisibility(View.VISIBLE);
        }
        if("搜索".equals(mAllCategoryBean.getData().get(mLeftTagSelectPos).getName())){
            tvCurCateName.setText("搜索 "+keyWord+" 的内容");
            tvSortAll.setVisibility(View.GONE);
            ly_sort.setVisibility(View.GONE);
        }else {
            tvSortAll.setVisibility(View.VISIBLE);
            ly_sort.setVisibility(View.VISIBLE);
        }
        ChildCategoryBean.DataBean bean = mAllCategoryBean.getData().get(mLeftTagSelectPos);
        setSortView(bean.getSortType());
        set3CategoryData(bean.getIsCuXiaoItem(), bean.getChildCategoryData());
    }

    /**
     * 自动加载下个类目或者下一页数据
     */
    private void checkAutoLoadMoreData() {
        if (null == shopDataAdapter || null == mShopListLayoutManager || mShopListLayoutManager.findFirstVisibleItemPosition() < 0)
            return;
        if (shopDataAdapter.getData().size() - mShopListLayoutManager.findFirstVisibleItemPosition() < 20) {
            mAutoLoadingMoreData = true;
            if (mCurCateDataBean.isLoadDataFinish()) {
                if (-1 == mCurChildCatePos) {//表示没有子类，这是个大类
                    if ((null != mChildCategoryBean && mCurParentCatePos == 2) || mCurParentCatePos == mAllCategoryBean.getData().size() - 1) {//全部加载完
                        mAutoLoadingMoreData = false;
                        loadOtherCategory();
                        return;
                    }
                    mCurParentCatePos++;
                    ChildCategoryBean.DataBean dataBean = mAllCategoryBean.getData().get(mCurParentCatePos);
                    shopDataAdapter.addData(dataBean);
                    getShopDataList(getCurRightDataId(dataBean));
                } else {//表示这个是个子类
                    ChildCategoryBean.DataBean dataBean = mAllCategoryBean.getData().get(mCurParentCatePos);
                    if (mCurChildCatePos == dataBean.getChildCategoryData().size() - 1) {//表示当前为最后一个小类，大类下所有小类均加载完了，因为是后加加，所以是减2
                        dataBean.setLoadDataFinish(true);
                        if ((null != mChildCategoryBean && mCurParentCatePos == 2) || mCurParentCatePos == mAllCategoryBean.getData().size() - 1) {//全部加载完
                            mAutoLoadingMoreData = false;
                            loadOtherCategory();
                            return;
                        }
                        mCurParentCatePos++;
                        ChildCategoryBean.DataBean nextData = mAllCategoryBean.getData().get(mCurParentCatePos);
                        shopDataAdapter.addData(nextData);
                        getShopDataList(getCurRightDataId(nextData));
                    } else {
                        mCurChildCatePos++;
                        getShopDataList(dataBean.getChildCategoryData().get(mCurChildCatePos));
                    }
                }
            } else {//加载下一页
                getShopDataList(mCurCateDataBean);
            }
        } else {
            loadOtherCategory();
        }
    }

    /**
     * 设置商品加入购物车数量
     */
    private void setGoodBuyNum(List<GoodsSearchBean.ProductList> data) {
        if (null == cartListBean) {
            for (GoodsSearchBean.ProductList item : data) {
                item.setCartNum(0);
            }
        } else {
            int size = cartListBean.size();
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
    }

    private CategoryAdapter mLeftCategoryAdapter;

    /**
     * 设置左侧类目数据
     */
    private void setLeftCategoryData() {
        if (null == mAllCategoryBean.getData() || mAllCategoryBean.getData().size() == 0) return;
        rcLeft.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        mLeftCategoryAdapter = new CategoryAdapter(mAllCategoryBean.getData());
        mLeftCategoryAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                mLeftTagSelectPos = i;
                rcRight.dispatchTouchEvent(MotionEvent.obtain(SystemClock.uptimeMillis(), SystemClock.uptimeMillis(), MotionEvent.ACTION_CANCEL, 0, 0, 0));
                ChildCategoryBean.DataBean dataBean = (ChildCategoryBean.DataBean) baseQuickAdapter.getItem(i);
                rightAllShopListScrollToPos(dataBean);
                mLeftCategoryAdapter.setLeftTagSelectPos(i);
                setShopTopTitle();
            }
        });
        rcLeft.setAdapter(mLeftCategoryAdapter);
        ChildCategoryBean.DataBean dataBean = mAllCategoryBean.getData().get(mCurParentCatePos);
        //mCurParentCatePos不为0，说明进来的时候，不是选中一级分类的第一项，这时候他的二级分类还没加载好，需要单独处理
        if(mCurParentCatePos != 0){
            getAppointRightDataId(dataBean);
        }else {
            getShopDataList(getCurRightDataId(dataBean));
        }
        getPosterData();
    }

    private void getAppointRightDataId(ChildCategoryBean.DataBean dataBean) {
        get3subCategory(dataBean,dataBean.getId());
    }

    /**
     * 获取2级类目
     *
     * @param id
     */
    private void get3subCategory(ChildCategoryBean.DataBean dataBean,long id) {
        Map<String, Object> options = new HashMap<>();
        options.put("parentId", id);
        options.put("platformId", "3");
        options.put("treeHigh", "1");
        options.put("companyId", "3000");
        RetrofitClient.getInstance()
                .getNewApiService()
                .get2CategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    dataBean.setChildCategoryData(result.getData());
                    if(result.getData() != null && result.getData().size() > 0){
                        getShopDataList(result.getData().get(0));
                        mCurChildCatePos = 0;
                    }
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 右侧商品滚动到指定左侧选中大类位置
     *
     * @param dataBean
     */
    private void rightAllShopListScrollToPos(ChildCategoryBean.DataBean dataBean) {
        List<MultiItemEntity> data = shopDataAdapter.getData();
        if (null == data || null == dataBean) return;
        int size = data.size();
        int pos = -1;
        String id = dataBean.getIsCuXiaoItem() ? dataBean.getPromotionIds() : dataBean.getId()+"";
        for (int i = 0; i < size; i++) {
            if (data.get(i).getItemType() == 0 && !StringUtil.isEmpty(id) && id.equals(((GoodsSearchBean.ProductList) data.get(i)).getFatherCateId())) {
                pos = i;
                break;
            }
        }
        if (-1 != pos) {//说明右侧商品在列表中，跳转到指定位置即可
            mShopListLayoutManager.scrollToPositionWithOffset(pos, 0);
        } else {//说明右侧没有指定商品需要加载，需要把本地数据中未加载完的数据清空了
            ArrayList<ChildCategoryBean.DataBean> categoryBeanData = mAllCategoryBean.getData();
            for (ChildCategoryBean.DataBean item : categoryBeanData) {
//                if (!item.isLoadDataFinish()) {
                item.reset();
                if (null != item.getChildCategoryData()) {
                    ArrayList<ChildCategoryBean.DataBean> childCategoryData = item.getChildCategoryData();
                    for (ChildCategoryBean.DataBean bean : childCategoryData) {
                        bean.reset();
                    }
                }
//                }
            }
            //加载数据
            mCurParentCatePos = mLeftTagSelectPos;
            shopDataAdapter.setNewData(null);
            getShopDataList(getCurRightDataId(mAllCategoryBean.getData().get(mCurParentCatePos)));
        }
    }

    private ChildCategoryBean.DataBean getCurRightDataId(ChildCategoryBean.DataBean dataBean) {
        if (null != dataBean.getChildCategoryData() && dataBean.getChildCategoryData().size() > 0) {
            mCurChildCatePos = 0;
            return dataBean.getChildCategoryData().get(0);
        } else {
            mCurChildCatePos = -1;
            return dataBean;
        }
    }

    /**
     * 获取海报信息
     */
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


    /**
     * 设置海报数据
     *
     * @param posters
     */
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


    /**
     * 设置排序view
     *
     * @param pos
     */
    private void setSortView(int pos) {
        if (null == tvSortAll) return;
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
    }

    @OnClick({R.id.tv_sort_all, R.id.tv_sort_sold, R.id.ll_sort_price, R.id.iv_open, R.id.fl_all_kind_holder, R.id.iv_close})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_open:
                if (null != mHotWorkRecommendAdapter)
                    showAllKindView(mHotWorkRecommendAdapter.getData());
                break;
            case R.id.iv_close:
                flAllKindHolder.setVisibility(View.GONE);
                break;
            case R.id.fl_all_kind_holder:
                break;
            case R.id.tv_sort_all:
            case R.id.tv_sort_sold:
            case R.id.ll_sort_price:
                ChildCategoryBean.DataBean dataBean = mAllCategoryBean.getData().get(mLeftTagSelectPos);
                reloadDataBySortType(view, dataBean);
                break;
        }
    }

    /**
     * 展开显示所有二级分类
     *
     * @param data
     */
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
                            setBottomShopDataToCur2CatePos(position);
//                            if (mAllCategoryBean.getData().get(mLeftTagSelectPos).getIsCuXiaoItem()) {
//                                if (!StringUtil.isEmpty(bean.getRuleDesc())) {
//                                    tvYouhuiMsg.setText(bean.getRuleDesc());
//                                } else {
//                                    tvYouhuiMsg.setText(bean.getName());
//                                }
//                            }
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

    /**
     * 底部商品滚动到指定二级分类条目这里
     *
     * @param pos
     */
    private void setBottomShopDataToCur2CatePos(int pos) {
        ArrayList<ChildCategoryBean.DataBean> childCategoryData = mAllCategoryBean.getData().get(mLeftTagSelectPos).getChildCategoryData();
        if (null == childCategoryData) return;
        ChildCategoryBean.DataBean bean = childCategoryData.get(pos);
        String cateId = bean.getIsCuXiaoItem() ? bean.getPromotionIds() : bean.getId()+"";
        List<MultiItemEntity> data = shopDataAdapter.getData();
        int shopSize = data.size();
        for (int i = 0; i < shopSize; i++) {
            MultiItemEntity itemEntity = data.get(i);
            if (itemEntity.getItemType() == 0) {
                if (!StringUtil.isEmpty(cateId) && cateId.equals(((GoodsSearchBean.ProductList) itemEntity).getCateId())) {//数据已经在页面上了，直接显示
                    mShopListLayoutManager.scrollToPositionWithOffset(i, 0);
                    return;
                }
            }
        }

        ArrayList<ChildCategoryBean.DataBean> categoryBeanData = mAllCategoryBean.getData();
        for (ChildCategoryBean.DataBean item : categoryBeanData) {
//                if (!item.isLoadDataFinish()) {
            item.reset();
            if (null != item.getChildCategoryData()) {
                ArrayList<ChildCategoryBean.DataBean> childData = item.getChildCategoryData();
                for (ChildCategoryBean.DataBean dataBean : childData) {
                    dataBean.reset();
                }
            }
//                }
        }
        //加载数据
        mCurParentCatePos = mLeftTagSelectPos;
        shopDataAdapter.setNewData(null);
        mCurChildCatePos = pos;
        getShopDataList(mAllCategoryBean.getData().get(mCurParentCatePos).getChildCategoryData().get(pos));

    }

    private List<CartListBean.ProductList> cartListBean;

    /**
     * 根据购物车重新设置商品列表加入购物车数量
     *
     * @param cartList
     */
    public void onRestGoodData(List<CartListBean.ProductList> cartList) {
        this.cartListBean = cartList;
        if (null != shopDataAdapter && null != shopDataAdapter.getData()) {
            List<MultiItemEntity> data = shopDataAdapter.getData();
            ArrayList<Integer> list = new ArrayList<>();
            for (MultiItemEntity item : data) {
                if (item.getItemType() == 0) {
                    GoodsSearchBean.ProductList product = (GoodsSearchBean.ProductList) item;
                    list.add(product.getCartNum());
                    product.setCartNum(0);
                } else {
                    list.add(-1);
                }
            }
            ArrayList<Integer> notifyPos = new ArrayList<>();
            if (null == this.cartListBean) {
                int size = list.size();
                for (int i = 0; i < size; i++) {
                    if (list.get(i) > 0) {
                        notifyPos.add(i);
                    }
                }
            } else {
                int num = data.size();
                int size = cartListBean.size();
                for (int m = 0; m < num; m++) {
                    MultiItemEntity entity = data.get(m);
                    if (entity.getItemType() == 0) {
                        GoodsSearchBean.ProductList item = (GoodsSearchBean.ProductList) entity;
                        for (int i = 0; i < size; i++) {
                            CartListBean.ProductList cartItem = cartListBean.get(i);//购物车数据
                            if (item.getMpId() == cartItem.getSeriesParentId()) {
                                item.setCartNum(item.getCartNum() + cartItem.getNum());
                            }
                        }
                        if (item.getCartNum() != list.get(m)) {
                            notifyPos.add(m);
                        }
                    }
                }
            }
            for (Integer pos : notifyPos) {
                shopDataAdapter.notifyItemChanged(pos);
            }
        }
    }

    public void setNavCategoryIds(String navCategoryIds) {
        this.navCategoryIds = navCategoryIds;
        //如果shopDataAdapter != null,需要重新加载类目
        if(shopDataAdapter != null){
            queryStorePromotionTags();
        }
    }

    public void setMpId(String mpId) {
        this.mpId = mpId;
    }

    public void setKeyWord(String keyWord) {
        this.keyWord = keyWord;
    }

    public String getFirstGoods() {
        if(shopDataAdapter != null && !shopDataAdapter.getData().isEmpty()){
            GoodsSearchBean.ProductList productList = (GoodsSearchBean.ProductList) shopDataAdapter.getData().get(0);
            String picUrl = productList.getPicUrl();
            return picUrl;
        }
        return "";
    }
}
