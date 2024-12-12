package cn.walmart.app.platform.usercenter.fragment;

import android.annotation.SuppressLint;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.detail.GoodsDetailFragment;
import cn.walmart.app.o2ohome.goods.bean.DetailPriceBean;
import cn.walmart.app.platform.goods.bean.SaleStatus;
import cn.walmart.app.platform.usercenter.bean.CollectionGoodBean;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.SpanUtils;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/14 10:22
 * @description : 我的收藏 商品收藏 - 数据列表  queryMpCanSale(可售状态 待定)
 */
public class MyCollectionGoodsFragment extends BaseFragment {

    @BindView(R.id.rv_goods_list)
    RecyclerView rv_goods_list;
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout ly_pull_refresh;

    private GoodsItemAdapter goodsItemAdapter;
    private int mCurPage = 1;
    private int mPageNum = 15;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.my_collection_goods_fragment;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        goodsItemAdapter = new GoodsItemAdapter(null);
//        goodsItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_COLLECTION_GOOD));
        goodsItemAdapter.setOnItemChildClickListener(getOnItemChildClickListener());
        goodsItemAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
            //进入商品详情页
            if (goodsItemAdapter.getItem(i) != null) {
//                ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(goodsItemAdapter.getItem(i).getMpId())));
//                GoodsDetailFragment.startFragment(this, String.valueOf(goodsItemAdapter.getItem(i).getMpId()));
                ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(goodsItemAdapter.getItem(i).getMpId())));
            }
        });
        goodsItemAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                getCollectionGoods();
            }
        }, rv_goods_list);
        if (rv_goods_list.getItemDecorationCount() == 0) {
            // recyclerview 回收导致重复添加 ItemDecoration
            rv_goods_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                    .showFirstDivider()
                    .showLastDivider()
                    .sizeResId(R.dimen.dp_8)
                    .colorResId(R.color.color_f8f8f8)
                    .build());
        }
        rv_goods_list.setAdapter(goodsItemAdapter);
        ly_pull_refresh.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                mCurPage = 1;
                goodsItemAdapter.setEnableLoadMore(true);
                getCollectionGoods();
            }
        });
        mCurPage = 1;
        getCollectionGoods();

    }

    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            final CollectionGoodBean.ListObj item = goodsItemAdapter.getItem(position);
            switch (view.getId()) {
                case R.id.delete_collection:
                    new PromptNewPopup(getContext())
                            .setImg()
                            .setContent("确认删除该商品吗？")
                            .setLeftText("取消")
                            .setRightText("确定")
                            .withRightClick(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    deleteCollection(item, position);
                                }
                            })
                            .showPopupWindow();
                    break;
            }
        };
    }

    /**
     * 获取商品收藏列表
     */
    @SuppressLint("CheckResult")
    private void getCollectionGoods() {
        if (mCurPage == 1)
            showLoading();
        //entityType  类别 1商品,2服务, 3店铺(商家),4图片,5文章,6个人(主播)
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryFavoriteDetailPage("1", mCurPage, mPageNum)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    List<CollectionGoodBean.ListObj> goodsList = result.getData().getListObj();
                    if (goodsList != null && goodsList.size() > 0) {
                        getPrice(goodsList, result.getData().getTotal());
                    } else {
                        ly_pull_refresh.finishRefresh(true);
                    }
                }, throwable -> {
                    if (mCurPage == 1) {
                        ly_pull_refresh.finishRefresh(false);
                    } else {
                        goodsItemAdapter.loadMoreFail();
                    }
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 取消收藏
     */
    @SuppressLint("CheckResult")
    public void deleteCollection(CollectionGoodBean.ListObj item, int position) {
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .favoriteDelete("1", item.getMpId(), 0)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    if (result.isSuccessful()) {
                        ToastUtil.alert(getContext(), "取消收藏成功");
                        goodsItemAdapter.remove(position);
                    }
                }, throwable -> {
                    hideLoading();
                    ToastUtil.alert(getContext(), "取消收藏失败");
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取价格  可同时获取多个商品的信息
     */
    @SuppressLint("CheckResult")
    private void getPrice(List<CollectionGoodBean.ListObj> listObj, int total) {
        showLoading();
        ArrayList<String> goodsIdList = new ArrayList<>();
        //List<CollectionGoodBean.ListObj> listObj = listObjList;
        for (CollectionGoodBean.ListObj obj : listObj) {
            goodsIdList.add(String.valueOf(obj.getMpId()));
        }
        String goodsId = TextUtils.join(",", goodsIdList);

        RetrofitClient.getInstance()
                .getNewApiService()
                .getPriceStockList(goodsId, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.getPlist() != null && result.getPlist().size() > 0) {
                        //根据获取到商品信息列表把信息设置到对应adapter列表
                        for (CollectionGoodBean.ListObj obj : listObj) {
                            for (DetailPriceBean.Plist plist : result.getPlist()) {
                                if (obj.getMpId() == plist.getMpId()) {
                                    obj.setPrice(String.valueOf(plist.getPrice()));
                                    obj.setMarketPrice(String.valueOf(plist.getMarketPrice()));
                                    obj.setStockNum(plist.getStockNum());
                                    obj.setOriginalPrice(plist.getOriginalPrice());
                                    obj.setLackOfStock(plist.getLackOfStock());
                                    obj.setTypeOfOperation(plist.getTypeOfOperation());
                                }
                            }
                        }
                        if (mCurPage == 1) {
                            ly_pull_refresh.finishRefresh(true);
                            goodsItemAdapter.setNewData(listObj);
                        } else {
                            goodsItemAdapter.loadMoreComplete();
                            goodsItemAdapter.addData(listObj);
                        }
                        checkNoMoreData(total);
                        mCurPage++;

                        //获取售罄状态
                        getCanSale(goodsId);
                    }

                }, throwable -> {
                    if (mCurPage == 1) {
                        ly_pull_refresh.finishRefresh(true);
                    } else {
                        goodsItemAdapter.loadMoreFail();
                    }
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void checkNoMoreData(int total) {
        if (mCurPage * mPageNum >= total) {
            goodsItemAdapter.setEnableLoadMore(false);
        } else {
            goodsItemAdapter.setEnableLoadMore(true);
        }
    }

    /**
     * 获取商品是否下架
     */
    @SuppressLint("CheckResult")
    private void getCanSale(String goodsId) {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("mpIds", goodsId);
        options.put("companyId", "3000");
        options.put("platformId", "3");
        RetrofitClient.getInstance()
                .getNewApiService()
                .canSale(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(action -> {
                    hideLoading();
                    if (action.dataList != null && action.dataList.size() > 0) {
                        //根据获取到商品可售状态把信息设置到对应adapter列表
                        for (CollectionGoodBean.ListObj obj : goodsItemAdapter.getData()) {
                            for (SaleStatus.SaleStatusBean saleStatusBean : action.dataList) {
                                if (Long.toString(obj.getMpId()).equals(saleStatusBean.mpId)) {
                                    obj.setCanSale(saleStatusBean.canSale);
                                }
                            }
                        }
                        goodsItemAdapter.notifyDataSetChanged();
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    class GoodsItemAdapter extends BaseQuickAdapter<CollectionGoodBean.ListObj, BaseViewHolderExt> {

        public GoodsItemAdapter(@Nullable List<CollectionGoodBean.ListObj> data) {
            super(R.layout.my_collection_goods_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CollectionGoodBean.ListObj item) {
            helper.loadImage(R.id.iv_good_picture, getContext(), item.getPicUrl())
                    .addOnClickListener(R.id.delete_collection);

            if (item.getTypeOfOperation() != null && !TextUtils.isEmpty(item.getTypeOfOperation().getIconText())) {
//                设置对应商品名称标签
                SpanUtils.setGoodsName1(getContext(), (TextView) helper.getView(R.id.tv_good_title), item.getTypeOfOperation().getIconText(),item.getTypeOfOperation().getBgColor(),item.getTypeOfOperation().getFontColor(), item.getChineseName());
            } else {
                helper.setText(R.id.tv_good_title, item.getChineseName());
            }

            //价格
            if (!TextUtils.isEmpty(item.getPrice())) {
                //String price = "¥ " + item.getPrice();
                String price = String.valueOf(PriceUtils.formatPrice(item.getPrice()));
                SpannableString spanColor = new SpannableString(price);
                spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(15)), 1, price.indexOf("."), 0);
                helper.setText(R.id.tv_price, spanColor);
            } else {
                helper.setText(R.id.tv_price, "");
            }

            //原价
            try {
                if (item.getMarketPrice() != null && Double.parseDouble(item.getMarketPrice()) != 0) {
                    TextView originPrice = helper.getView(R.id.tv_origin_price);
                    originPrice.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
                    originPrice.setText(item.getMarketPrice());
                    helper.setVisible(R.id.tv_origin_price, !item.getMarketPrice().equals(item.getPrice()));
                } else {
                    helper.setVisible(R.id.tv_origin_price, false);
                }
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }

            //商品是否充足
            TextView tv_goods_state = helper.getView(R.id.tv_goods_state);

            //是否下架
            if (item.getManagementState() == 1) {
//                if(item.getLackOfStock() == 1){
                if (item.getStockNum() > 0) {
                    tv_goods_state.setVisibility(View.GONE);
                } else {
                    tv_goods_state.setVisibility(View.VISIBLE);
                    tv_goods_state.setText("商品已售罄");
                }
            } else {
                tv_goods_state.setVisibility(View.VISIBLE);
                tv_goods_state.setText("商品已下架");
            }
        }
    }

}
