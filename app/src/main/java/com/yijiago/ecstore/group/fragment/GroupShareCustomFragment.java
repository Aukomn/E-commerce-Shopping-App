package com.yijiago.ecstore.group.fragment;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.amap.api.maps2d.model.LatLng;
import com.azhon.appupdate.utils.LogUtil;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.sobot.chat.utils.LogUtils;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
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
import com.yijiago.ecstore.group.adapter.GoodShareSearchAdapter;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.bean.ShareRequestItem;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.bean.SaleStatus;
import com.yijiago.ecstore.platform.search.bean.CommunityGrouponBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.GroupCustomShareBean;
import com.yijiago.ecstore.platform.usercenter.bean.GroupOrderBean;
import com.yijiago.ecstore.popup.ShareDrawInvisiblePopup;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ShareWXHelper;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.refresh.DefaultRefreshFooter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import razerdp.widget.QuickPopup;
import timber.log.Timber;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class GroupShareCustomFragment extends BaseFragment {
    private final static String EXTRA_PROMOTION_ID = "captainName";

    private final static String EXTRA_STATUS = "status";
    @BindView(R.id.rv_container)
    RecyclerView recyclerView;
    @BindView(R.id.share_context)
    EditText shareContext;
    @BindView(R.id.share_context_copy)
    TextView shareContextCopy;
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;
    @BindView(R.id.share_context_linear)
    LinearLayout shareContextLinear;

    GoodShareSearchAdapter mGoodsAdapter;
    private int page = 1;

    /**
     * 每页总数
     */
    private static final int PAGE_SIZE = 6;
    private String sortType = "";
    private String mPromotionIds;
    //状态 1.正在开团 0：预计开团
    private int mStatus;
    int mTotalCount;

    public static GroupShareCustomFragment newInstance(String promotionIds, int status) {
        GroupShareCustomFragment fragment = new GroupShareCustomFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_PROMOTION_ID, promotionIds);
        bundle.putInt(EXTRA_STATUS, status);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();


    }

    @OnClick({R.id.ly_wechat_friend, R.id.ly_wechat_moments, R.id.ly_generator_playbill, R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.ly_wechat_friend:
                if (!isCheckGoods()) return;
                getGroupListShareImgNewCard();
                break;
            case R.id.ly_wechat_moments:
                if (!isCheckGoods()) return;
                //if (playbillBitmap == null) {
                grouponRecord(2,mShareId,shareName,itemId,itemName,4,2);
                    getGroupListShareImgNew(true);
                /*}else {
                    ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                }*/
                break;
            case R.id.ly_generator_playbill:
                if (!isCheckGoods()) return;
                //if (playbillBitmap == null) {
                    getGroupListShareImgNew(false);
                /*}else {
                    showPlaybillPopup();
                }*/
                break;
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    public boolean isCheckGoods() {
        boolean isCheck = false;
        List<GoodsSearchBean.ProductList> data = mGoodsAdapter.getData();
        for (GoodsSearchBean.ProductList bean : data) {
            if (bean.isSlect()) {
                isCheck = true;
                break;
            }
        }
        if (!isCheck) {
            showToast("请选择要分享的商品");
        }
        return isCheck;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);


        if (getArguments() != null) {
            mPromotionIds = getArguments().getString(EXTRA_PROMOTION_ID);
            mStatus = getArguments().getInt(EXTRA_STATUS);
        }
        List<GroupCustomShareBean.DataDTO.ProductListDTO> data = new ArrayList<>();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        mGoodsAdapter = new GoodShareSearchAdapter(getContext(), null, this);
        mGoodsAdapter.setLoadMoreView(new YJGLoadMoreView());
        mGoodsAdapter.setEnableLoadMore(false);

        recyclerView.setAdapter(mGoodsAdapter);

        //刷新的refreshLayout
        refreshLayout.setEnableRefresh(true);
        refreshLayout.setEnableLoadMore(false);
        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                getGoodsListInfo(false, false);
            }
        });


        mGoodsAdapter.setOnLoadMoreListener(() -> {
            getGoodsListInfo(false, true);
        });


        //复制文案

        shareContextCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                copyUrl(shareContext.getText().toString());
            }
        });


        mGoodsAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {

                switch (view.getId()) {
                    case R.id.iv_select:
                        multipleChoose(i);
                        break;
                }
            }
        });
        getCommunityGroupon();
        getGoodsListInfo(true, false);
        getSearchHeaderInfo();

    }


    public void multipleChoose(int position) {


        LogUtil.d("liansheng", position + "===========position=====");
        if (position == -1) {  //全选
            List<GoodsSearchBean.ProductList> data = mGoodsAdapter.getData();  //替换成自己的数据源
            for (GoodsSearchBean.ProductList bean : data) {
                bean.setSlect(true);
            }


        } else if (position == -2) { //取消全选
            List<GoodsSearchBean.ProductList> data = mGoodsAdapter.getData();
            for (GoodsSearchBean.ProductList bean : data) {
                bean.setSlect(false);
            }

        } else {
            GoodsSearchBean.ProductList item = mGoodsAdapter.getData().get(position);
            if (item.isSlect()) {
                item.setSlect(false);  //内置一个选择状态字段
                item.setAllSlect(false);
            } else {
                item.setSlect(true);
            }
            mGoodsAdapter.getData().set(position, item);
        }

        mGoodsAdapter.notifyDataSetChanged();  //更新数据源,在这里更新之后,activity里面的数据也会同步更新

    }

    private void checkNoMoreData(int total) {
        if (page * PAGE_SIZE >= total) {
            mGoodsAdapter.setEnableLoadMore(false);
        } else {
            mGoodsAdapter.setEnableLoadMore(true);
        }
    }


//    private void copyUrl(String url) {
//        if (TextUtils.isEmpty(url)) {
//            return;
//        }
//        if (Build.VERSION.SDK_INT >= 11) {
//            LogUtils.i("API是大于11");
//            android.content.ClipboardManager cmb = (android.content.ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
//            ClipData mClipData = ClipData.newPlainText("Label", url);
//            cmb.setPrimaryClip(mClipData);
//            cmb.getText();
//        } else {
//            LogUtils.i("API是小于11");
//            android.text.ClipboardManager cmb = (android.text.ClipboardManager) getContext().getSystemService(Context.CLIPBOARD_SERVICE);
//            cmb.setText(url);
//            cmb.getText();
//        }
//
//
//        ToastUtil.alertCenter(getContext(), "已复制到剪切板");
//    }


    @SuppressLint("CheckResult")
    private void getGoodsListInfo(boolean loading, boolean isLoadMore) {
        if (loading) {
            showLoading();
        }


        ShareInfo instance = ShareInfo.getInstance();
        Map<String, Object> map = new HashMap<>();
        if (!TextUtils.isEmpty(sortType)) {
            map.put("sortType", sortType);
        }
        map.put("pageNo", page);
        map.put("pageSize", PAGE_SIZE);
        map.put("platformId", 3);
        map.put("areaCode", instance.getAreaCode());
        map.put("promotionIds", mPromotionIds);
        map.put("isAllChannel", "1");
//        String getStatus=Integer.valueOf(mStatus);
//        if (!TextUtils.isEmpty(mStatus)) {
//            map.put("navCategoryIds", mStatus);
//        }
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate,storeStatus,merchantType");
        RetrofitClient.getInstance().getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    hideLoading();
                    checkFinishComplete(isLoadMore);


                    if (searchResult == null || searchResult.getProductList().isEmpty()) {
                        if (page == 1) {
                            mGoodsAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
                        }
                        return;
                    }
                    getPriceList(searchResult.getProductList());

                    //总数据量
                    mTotalCount = searchResult.getTotalCount();

                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());

                    if (isLoadMore) {
                        mGoodsAdapter.loadMoreFail();
                    }
                });
    }


    /**
     * 检查加载完成
     */
    private void checkFinishComplete(boolean isLoadMore) {
        if (refreshLayout != null) {
            refreshLayout.finishRefresh();
        }

        if (isLoadMore) {
            mGoodsAdapter.loadMoreEnd();
        }


    }

    /**
     * 通过id获取价格相关
     */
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

                    if (page == 1) {
                        refreshLayout.finishRefresh(true);
                        mGoodsAdapter.setNewData(itemList);
                    } else {
                        mGoodsAdapter.loadMoreComplete();
                        mGoodsAdapter.addData(itemList);
                    }
                    checkNoMoreData(mTotalCount);
                    page++;

                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());

                });
    }


    @SuppressLint("CheckResult")
    private void getCommunityGroupon() {
        showLoading();
        ShareInfo instance = ShareInfo.getInstance();
        RetrofitClient.getInstance().getNewApiService()
                .getCommunityGroupon(mPromotionIds)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    Gson gson = new Gson();
                    if (!TextUtils.isEmpty(result.getData())) {
                        CommunityGrouponBean.DataDTO grouponBean = gson.fromJson(result.getData(), CommunityGrouponBean.DataDTO.class);
                        if (!TextUtils.isEmpty(grouponBean.getShareWords())){
                            shareContextLinear.setVisibility(View.VISIBLE);
                            shareContext.setText(grouponBean.getShareWords());
                        }else {
                            shareContextLinear.setVisibility(View.GONE);
                        }
                    } else {
                        shareContextLinear.setVisibility(View.GONE);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });


    }

    /**
     * 绑定头部信息
     */
    private GroupGoodsListBean mCurHeaderInfoBean;

    /**
     * 获取头部信息
     */
    @SuppressLint("CheckResult")
    private void getSearchHeaderInfo() {
        RetrofitClient.getInstance().getNewApiService()
                .getGroupSearchHeaderInfo(mPromotionIds)//   2203140000000800
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<GroupGoodsListBean>(_mActivity) {
                    @Override
                    public void onSuccess(GroupGoodsListBean groupGoodsListBean) {
                        getShareInfo(groupGoodsListBean.getHermesId() + "");
                        mCurHeaderInfoBean = groupGoodsListBean;

                        setSharedTitle(mCurHeaderInfoBean.getTitle());
                        mShareId = mCurHeaderInfoBean.getHermesId() + "";
                    }

                });
    }

    Bitmap sunCodeBitmap;
    //获取太阳码
    private void getWxSuncodeUnlimit(GroupGoodsListBean item,boolean isMoments) {
        Map<String, Object> options = new HashMap<>();
        if (item != null && item.getHermesId() > 0) {
            options.put("scene", mShareCode + "," + item.getHermesId());
        } else {
            options.put("scene", mShareCode);
        }
        options.put("page", String.format(Constant.web.URL_GROUP_ACTIVE_PAGE));
        RetrofitClient.getInstance().getNewApiService()
                .getWxSuncodeUnlimit(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    if (!"0".equals(share.getCode())) {
                        ToastUtil.alert(getContext(), share.getMessage());
                        return;
                    }
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    sunCodeBitmap = decodedByte;
                    /*if (isMoments) {
                        //这一步，应该先生成图片，再分享到朋友圈，相当于执行两步操作
                        if (playbillBitmap != null) {
                            ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                        }
                    } else {
                        showPlaybillPopup();
                    }*/
                    DrawShareImgNew(item,isMoments);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    private void DrawShareImgNew(GroupGoodsListBean item,boolean isMoments) {
        List<GoodsSearchBean.ProductList> data = mGoodsAdapter.getData();
        List<GoodsSearchBean.ProductList> viewProductsSelect = new ArrayList<>();
        for (GoodsSearchBean.ProductList bean : data) {
            if (bean.isSlect()) {
                viewProductsSelect.add(bean);
            }
        }

        // 寻找并移动top为true的项到首位
        GroupGoodsListBean.ViewProductsEntity topItem = null;
        if (viewProductsSelect != null && !viewProductsSelect.isEmpty()) {
            List<GroupGoodsListBean.ViewProductsEntity> GroupGoodsViewProducts = new ArrayList<>();
            for (GoodsSearchBean.ProductList viewProductsEntity : viewProductsSelect){
                GroupGoodsListBean.ViewProductsEntity groupGoodsViewProduct = new GroupGoodsListBean.ViewProductsEntity();
                groupGoodsViewProduct.price = PriceUtils.zHuan2(viewProductsEntity.getPrice());
                groupGoodsViewProduct.originalPrice = PriceUtils.zHuan2(viewProductsEntity.getOriginalPrice());
                groupGoodsViewProduct.productImg = viewProductsEntity.getPicUrl();
                if(viewProductsEntity.isAllSlect()){
                    topItem = groupGoodsViewProduct;
                } else {
                    GroupGoodsViewProducts.add(groupGoodsViewProduct);
                }
            }
            if (topItem != null) {
                GroupGoodsViewProducts.add(0, topItem); // 添加到列表首位
            }
            item.setViewProducts(GroupGoodsViewProducts);
        }
        ShareDrawInvisiblePopup shareDrawPopup = new ShareDrawInvisiblePopup(getContext(), this, sunCodeBitmap, item);
        shareDrawPopup.mCallBack = new ShareDrawInvisiblePopup.CallBack() {
            @Override
            public void callBack(Bitmap bitmap) {
                shareDrawPopup.dismiss();
                playbillBitmap = bitmap;

                if (isMoments) {
                    //这一步，应该先生成图片，再分享到朋友圈，相当于执行两步操作
                    if (playbillBitmap != null) {
                        ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                    }
                } else {
                    showPlaybillPopup();
                }
            }
        };
        shareDrawPopup.showPopupWindow();
    }

    boolean isDraw = true;//自己画图

    @SuppressLint("CheckResult")
    private void getGroupListShareImgNew(boolean isMoments) {
        if(isDraw){
            getWxSuncodeUnlimit(mCurHeaderInfoBean, isMoments);
            return;
        }
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        showLoading();
        Map<String, Object> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("name", userinfo.getNickname());
        options.put("groupType", 1);//团类型 0自提团 1快递团
        options.put("mobile", mMobile);
        if (mCurHeaderInfoBean != null) {
            options.put("title", mCurHeaderInfoBean.getTitle());
            options.put("activityName", mCurHeaderInfoBean.getTitle());
            options.put("goodsUrl", String.format(Constant.web.URL_GROUP_ACTIVE_PAGE + "?hermesId=%s", mCurHeaderInfoBean.getHermesId()));
            options.put("path", String.format(Constant.web.URL_GROUP_ACTIVE_PAGE));
            options.put("activityTimeStart", mCurHeaderInfoBean.getStartTime());
            options.put("activityTimeEnd", mCurHeaderInfoBean.getEndTime());
            ArrayList<ShareRequestItem> items = new ArrayList<>();
            List<GoodsSearchBean.ProductList> data = mGoodsAdapter.getData();
            List<GoodsSearchBean.ProductList> viewProductsSelect = new ArrayList<>();
            for (GoodsSearchBean.ProductList bean : data) {
                if (bean.isSlect()) {
                    viewProductsSelect.add(bean);
                }
            }
            itemName.clear();
            itemId.clear();
            if (!viewProductsSelect.isEmpty()) {
                for (GoodsSearchBean.ProductList viewProductsEntity : viewProductsSelect) {
                    itemName.add(viewProductsEntity.getName());
                    itemId.add(viewProductsEntity.getMpId()+"");
                    ShareRequestItem shareRequestItem = new ShareRequestItem();
                    shareRequestItem.setTitle(viewProductsEntity.getName());
                    shareRequestItem.setImageUrl(viewProductsEntity.getPicUrl());
                    shareRequestItem.setPrice(PriceUtils.zHuan2(viewProductsEntity.getPrice()));
                    shareRequestItem.setOldPrice(PriceUtils.zHuan2(viewProductsEntity.getOriginalPrice()));
                    shareRequestItem.setTop(viewProductsEntity.isAllSlect() ? 1 : 0);
                    items.add(shareRequestItem);
                }
            }
            options.put("items", items);
        }
        if (mCurHeaderInfoBean != null && mCurHeaderInfoBean.getHermesId() > 0) {
            options.put("scene", mShareCode + "," + mCurHeaderInfoBean.getHermesId());
        } else {
            options.put("scene", mShareCode);
        }
        UserInfoBean userInfo = AccountHelper.getInstance().getUserInfo();
        final String avatar = userInfo.getData().getUserInfo().getHeadPicUrl();
        options.put("userHead", avatar);
        RetrofitClient.getInstance().getNewApiService()
                .getGroupPosterShare(options)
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
                    playbillBitmap = decodedByte;
                    if (isMoments) {
                        //这一步，应该先生成图片，再分享到朋友圈，相当于执行两步操作
                        if (playbillBitmap != null) {
                            ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                        }
                    } else {
                        showPlaybillPopup();
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //海报图片bitmap
    Bitmap playbillBitmap;

    //分享图片/分享店铺（需要自己设置对应的图片内容）
    private void showPlaybillPopup() {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_share_playbill)
                .config(new QuickPopupConfig()
                        .withClick(R.id.ly_wechat_friend, v -> {
                            grouponRecord(1,mShareId,shareName,itemId,itemName,5,2);
                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, playbillBitmap);
                            }
                        }, true)
                        .withClick(R.id.ly_wechat_moments, v -> {
                            grouponRecord(2,mShareId,shareName,itemId,itemName,5,2);
                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                            }

                        }, true)
                        .withClick(R.id.tv_cancel, null, true)
                        .withDismissAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(false))
                        .withShowAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(true))
                        .dismissOnOutSideTouch(true)
                )
                .show();

        //设置海报图片内容
        ImageView billPic = quickPopup.findViewById(R.id.iv_playbill_image);
        if (playbillBitmap != null) {
            billPic.setImageBitmap(playbillBitmap);
        }
        //赋值海报bitmap
        //playbillBitmap = “xxx”;

        // 保存图片
        quickPopup.findViewById(R.id.ly_save_playbill).setOnClickListener(v -> {
            grouponRecord(1,mShareId,shareName,itemId,itemName,6,2);
            final View playbillLy = quickPopup.findViewById(R.id.iv_playbill_image);

            playbillLy.setDrawingCacheEnabled(true);
            playbillLy.buildDrawingCache();

            Bitmap bitmap = Bitmap.createBitmap(playbillLy.getDrawingCache());
            playbillLy.setDrawingCacheEnabled(false);

            GetBitmapUtil.saveImageToGallery(bitmap);

            ToastUtil.alert(getContext(), "保存到相册成功");

            quickPopup.dismiss();
        });
    }

    //分享的小程序消息title
    String mSharedTitle;
    //分享的小程序消息内容
    String mSharedContent;
    //分享的小程序网页链接
    String mSharedURL;
    //分享的小程序背景图片
    Bitmap mSharedBitmap;
    //分享code
    String mShareCode;
    //分享id
    String mShareId;

    String shareName;

    List<String> itemName = new ArrayList<>();
    List<String> itemId = new ArrayList<>();

    @SuppressLint("CheckResult")
    private void getGroupListShareImgNewCard() {
        showLoading();
        setSharedTitle(mCurHeaderInfoBean.getTitle());
        String hermesId = mCurHeaderInfoBean.getHermesId() + "";
        mShareId = hermesId;
        mSharedURL = String.format(Constant.web.URL_GROUP_ACTIVE, hermesId, mShareCode);
        Map<String, Object> options = new HashMap<>();
        ArrayList<ShareRequestItem> items = new ArrayList<>();
        List<GoodsSearchBean.ProductList> data = mGoodsAdapter.getData();
        List<GoodsSearchBean.ProductList> viewProductsSelect = new ArrayList<>();
        for (GoodsSearchBean.ProductList bean : data) {
            if (bean.isSlect()) {
                viewProductsSelect.add(bean);
            }
        }
        itemName.clear();
        itemId.clear();
        if (!viewProductsSelect.isEmpty()) {
            mSharedContent = viewProductsSelect.get(0).getMpName();
            for (GoodsSearchBean.ProductList viewProductsEntity : viewProductsSelect) {
                itemName.add(viewProductsEntity.getName());
                itemId.add(viewProductsEntity.getMpId()+"");
                ShareRequestItem shareRequestItem = new ShareRequestItem();
                shareRequestItem.setImageUrl(viewProductsEntity.getPicUrl());
                shareRequestItem.setPrice(PriceUtils.zHuan2(viewProductsEntity.getPrice()));
                shareRequestItem.setTop(viewProductsEntity.isAllSlect() ? 1 : 0);
                shareRequestItem.setTitle(viewProductsEntity.getMpName());
                shareRequestItem.setOldPrice(PriceUtils.zHuan2(viewProductsEntity.getOriginalPrice()));
                items.add(shareRequestItem);
            }
        }
        options.put("items", items);
        options.put("hermesId", mShareId);
        options.put("groupType", 4);
        grouponRecord(1,mShareId,mCurHeaderInfoBean.getTitle(),itemId,itemName,4,2);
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
                    setSharedImageURL(share.getData());
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void setSharedTitle(String sharedTitle) {
        shareName = sharedTitle;
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (userinfo != null && userinfo.getNickname() != null) {
            mSharedTitle = userinfo.getNickname() + "向您推荐" + sharedTitle;
        } else if (userinfo != null && userinfo.getMobile() != null && userinfo.getMobile().length() == 11) {
            String phoneNumber = userinfo.getMobile().replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            mSharedTitle = phoneNumber + "向您推荐" + sharedTitle;
        } else {
            mSharedTitle = sharedTitle;
        }
    }

    /**
     * 获取分享信息
     */
    @SuppressLint("CheckResult")
    private void getShareInfo(String hermesId) {
        if (TextUtils.isEmpty(hermesId)) {
            return;
        }
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        RetrofitClient.getInstance().getNewApiService()
                .getShareData("52", hermesId, "3", tuanZhangId)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<ShareInfoBean>(_mActivity) {
                    @Override
                    public void onSuccess(ShareInfoBean shareInfoBean) {
                        mShareCode = shareInfoBean != null ? shareInfoBean.getShareCode() : "";
                    }
                });
    }

    private static final int THUMB_SIZE = 300;
    //卡片图片类型
    String urlType;

    public void setSharedImageURL(String sharedImageURL) {
        if (!StringUtil.isEmpty(sharedImageURL) && sharedImageURL.contains(".")) {
            urlType = sharedImageURL.substring(sharedImageURL.lastIndexOf("."));
        }
        Glide.with(getContext()).asBitmap().load(sharedImageURL).into(new SimpleTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                mSharedBitmap = resource;
                //联盛团分享 //联盛团活动分享 //秒杀分享
                if (!TextUtils.isEmpty(mSharedURL)) {
                    ShareWXHelper.getInstance().shareMimiProgram(getContext(), ShareNavPopup.TYPE_TUAN_ACTIVE, mShareId, mShareCode, mSharedBitmap, mSharedTitle, mSharedContent, mSharedURL, urlType);
                }
            }
        });
    }


    @Override
    protected int getLayoutId() {
        return R.layout.group_custom_share;
    }


    private void grouponRecord(int channelId, String grouponId, String grouponName, List<String> itemId
            ,List<String> itemName, int method, int specification) {
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        int isTuanZhang;
        if (!StringUtil.isEmpty(tuanZhangId)) {
            isTuanZhang = 1;
        } else {
            isTuanZhang = 0;
        }
        String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        long time = System.currentTimeMillis();
        String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        Map<String, Object> option = new HashMap<>();
        option.put("channelId", channelId);
        option.put("grouponId", grouponId);
        option.put("grouponName", grouponName);
        option.put("isCommander", isTuanZhang);
        option.put("itemIds", itemId);
        option.put("itemNames", itemName);
        option.put("method", method);
        option.put("phone", mobile);
        option.put("source", 2);
        option.put("specification", specification);
        option.put("time", time);
        option.put("userId", userId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .grouponRecord(option)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

}
