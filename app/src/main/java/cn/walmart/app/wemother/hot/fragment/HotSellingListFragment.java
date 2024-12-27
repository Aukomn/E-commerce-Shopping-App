package cn.walmart.app.wemother.hot.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemother.hot.adapter.HotSellingAdapter;
import cn.walmart.app.wemutil.constant.SysGlobal;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.o2ohome.goods.bean.DetailPriceNewBean;
import cn.walmart.app.o2ohome.shopdetails.bean.PromotionIcon;
import cn.walmart.app.platform.goods.bean.LimitNumBean;
import cn.walmart.app.platform.goods.bean.SelectionInfo;
import cn.walmart.app.platform.goods.bean.ShareMoneyBean;
import cn.walmart.app.wemother.search.bean.GoodsSearchBean;
import cn.walmart.app.wemwidget.YJGEmptyView;
import cn.walmart.app.wemwidget.YJGLoadMoreView;
import cn.walmart.app.wemwidget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class HotSellingListFragment extends BaseFragment {

    @BindView(R.id.rv_container)
    RecyclerView mContainerRV;

    @BindView(R.id.tv_actual_time)
    TextView tv_actual_time;

    @BindView(R.id.tv_hot)
    TextView tv_hot;

    @BindView(R.id.tv_synthesize)
    TextView tv_synthesize;

    HotSellingAdapter hotSellingAdapter;
    private int page = 1;
    private final int PAGE_SIZE = 10;
    private int mTotalCount = 0;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .init();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.hot_selling_list_fragment;
    }

    @OnClick({R.id.tv_actual_time, R.id.tv_hot, R.id.tv_synthesize, R.id.iv_goback})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_actual_time:
                tabUIDefault();
                break;
            case R.id.tv_hot:
                tabUIHot();
                break;
            case R.id.tv_synthesize:
                tabUISynthesize();
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        hotSellingAdapter = new HotSellingAdapter(getContext(), this);
        if (mContainerRV.getItemDecorationCount() == 0) {
            mContainerRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .sizeResId(R.dimen.dp_12)
                    .colorResId(R.color.color_transparent)
                    .build());
        }
        hotSellingAdapter.setLoadMoreView(new YJGLoadMoreView());
        hotSellingAdapter.setOnLoadMoreListener(() -> {
            getGoodsListInfo(true);
        });
        mContainerRV.setAdapter(hotSellingAdapter);

        hotSellingAdapter.setClickCallBackListener(new HotSellingAdapter.ClickCallBackListener() {
            @Override
            public void onItemClick(GoodsSearchBean.ProductList bean) {
                if (bean != null) {
//                    ((SupportFragment)getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(bean.getMpId())));
                    ((SupportFragment)getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(bean.getMpId())));
//                    GoodsDetailFragment.startFragment(HotSellingListFragment.this,String.valueOf(bean.getMpId()));
                }
            }

        });

        tabUIDefault();
    }

    private void tabUIDefault() {
        tv_actual_time.setBackgroundResource(R.drawable.bg_ff2942_r16);
        tv_actual_time.setTextColor(Color.parseColor("#ffffffff"));
        tv_hot.setBackgroundColor(Color.TRANSPARENT);
        tv_hot.setTextColor(Color.parseColor("#cc222222"));
        tv_synthesize.setBackgroundColor(Color.TRANSPARENT);
        tv_synthesize.setTextColor(Color.parseColor("#cc222222"));
        hotSellingAdapter.setNewData(null);
        getGoodsListInfo(false);
    }

    private void tabUIHot() {
        tv_actual_time.setBackgroundColor(Color.TRANSPARENT);
        tv_actual_time.setTextColor(Color.parseColor("#cc222222"));
        tv_hot.setBackgroundResource(R.drawable.bg_ff2942_r16);
        tv_hot.setTextColor(Color.parseColor("#ffffffff"));
        tv_synthesize.setBackgroundColor(Color.TRANSPARENT);
        tv_synthesize.setTextColor(Color.parseColor("#cc222222"));
        hotSellingAdapter.setNewData(null);
        getGoodsListInfo(false);
    }

    private void tabUISynthesize() {
        tv_actual_time.setBackgroundColor(Color.TRANSPARENT);
        tv_actual_time.setTextColor(Color.parseColor("#cc222222"));
        tv_hot.setBackgroundColor(Color.TRANSPARENT);
        tv_hot.setTextColor(Color.parseColor("#cc222222"));
        tv_synthesize.setBackgroundResource(R.drawable.bg_ff2942_r16);
        tv_synthesize.setTextColor(Color.parseColor("#ffffffff"));
        hotSellingAdapter.setNewData(null);
        getGoodsListInfo(false);
    }

    @SuppressLint("CheckResult")
    private void getGoodsListInfo(boolean isLoadMore) {
        if (isLoadMore) {
            page++;
        } else {
            page = 1;
        }
        ShareInfo instance = ShareInfo.getInstance();
        Map<String, Object> map = new HashMap<>();
        map.put("pageNo", page);
        map.put("pageSize", PAGE_SIZE);
        map.put("platformId", 3);
        map.put("areaCode", instance.getAreaCode());
        map.put("promotionIds", "2303240000002387");
        map.put("isAllChannel", "1");
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate,storeStatus,merchantType");
        RetrofitClient.getInstance().getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    hideLoading();
                    if (searchResult != null || !searchResult.getProductList().isEmpty()) {

                        mTotalCount = searchResult.getTotalCount();
                        getPriceList(searchResult.getProductList());
                    }
                    //总数据量
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getPriceList(List<GoodsSearchBean.ProductList> itemList) {
        ArrayList<String> itemIds = new ArrayList<>();
        String itemIdsString = "";
        for (GoodsSearchBean.ProductList product : itemList) {
            itemIds.add("" + product.getMpId());
        }
        itemIdsString = TextUtils.join(",", itemIds);
        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList2(itemIdsString, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GoodsSearchBean.ProductList product : itemList) {
                        long mpId = product.getMpId();
                        for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                            if (price.getMpId() == mpId) {
                                product.setMarketPrice(price.getMarketPrice());
                                product.setOriginalPrice(price.getOriginalPrice());
                                product.setPrice(price.getAvailablePrice());
                                product.setStockNum(price.getStockNum());
                                if (price.getPromotionIcon() != null) {
                                    for (PromotionIcon icon : price.getPromotionIcon()) {
                                        if (icon.getPromotionType() == 2900) {
                                            product.setLianSheng(true);
                                        }
                                    }
                                    product.setPromotionIcon(price.getPromotionIcon());
                                }
                                if (price.getTypeOfOperation() != null) {
                                    product.setNewTypeOfOperation(price.getTypeOfOperation());
                                }
                            }
                        }
                    }
                    getShareMoney(itemList);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void getShareMoney(List<GoodsSearchBean.ProductList> itemList) {
        Map<String, Object> options = new HashMap<>();
        List<String> codeList = new ArrayList<>();
        for (GoodsSearchBean.ProductList product : itemList) {
            codeList.add(product.getCode());
        }
        options.put("hermesId", "2303240000002387");
        options.put("codes", codeList);
        RetrofitClient.getInstance().getNewApiService()
                .getShareMoney(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    for (GoodsSearchBean.ProductList product : itemList) {
                        String code = product.getCode();
                        for (ShareMoneyBean price : result) {
                            if (!TextUtils.isEmpty(code) && code.equals(price.getCode())) {
                                product.setAmount(price.getAmount());
                            }
                        }
                    }
                    //bindData(itemList);
                    getLimitNum(itemList);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getLimitNum(List<GoodsSearchBean.ProductList> itemList) {
        Map<String, Object> options = new HashMap<>();
        List<SelectionInfo> selections = new ArrayList<>();
        for (GoodsSearchBean.ProductList product : itemList) {
            selections.add(new SelectionInfo(product.getCode()));
        }
        options.put("hermesId", "2303240000002387");
        options.put("selections", selections);
        RetrofitClient.getInstance().getNewApiService()
                .getLimitNum(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result != null && result.getData() != null && !result.getData().isEmpty()) {
                        for (GoodsSearchBean.ProductList product : itemList) {
                            String code = product.getCode();
                            for (LimitNumBean.Data data : result.getData()) {
                                if (!TextUtils.isEmpty(code) && code.equals(data.getLimitCode())) {
                                    product.setGroupLimitNum(data.getLimitCount());
                                }
                            }
                        }
                    }
                    bindData(itemList);
                }, throwable -> {
                    hideLoading();
                    bindData(itemList);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void bindData(List<GoodsSearchBean.ProductList> itemList) {
        if (itemList == null || itemList.isEmpty()) {
            if (page == 1) {
                hotSellingAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
            } else {
            }
        } else {
            if (page == 1) {
                hotSellingAdapter.setNewData(itemList);
            } else {
                hotSellingAdapter.loadMoreComplete();
                hotSellingAdapter.addData(itemList);
            }
            if (page * PAGE_SIZE >= mTotalCount) {
                hotSellingAdapter.loadMoreEnd();
            } else {
                hotSellingAdapter.setEnableLoadMore(true);
            }
        }
    }
}
