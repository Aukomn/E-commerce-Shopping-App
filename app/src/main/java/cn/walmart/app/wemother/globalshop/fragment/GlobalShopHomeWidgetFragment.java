package cn.walmart.app.wemother.globalshop.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.makeramen.roundedimageview.RoundedImageView;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.CouponBean;
import cn.walmart.app.base.network.HttpObserver;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemmodel.ShareInfoBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemutil.constant.SysGlobal;
import cn.walmart.app.wemother.coupon.bean.CouponItemBean;
import cn.walmart.app.wemmodel.event.RefreshCollectionGoodsInfo;
import cn.walmart.app.wemmodel.event.RefreshCollectionInfo;
import cn.walmart.app.wemother.globalshop.dialog.NewGlobalShopDetailDialog;
import cn.walmart.app.wemother.group.fragment.GroupHomeFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.shop.shopdetails.adapter.PlatformCouponsAdapter;
import cn.walmart.app.wemother.shop.shopdetails.bean.HomeShopCouponsTagsBean;
import cn.walmart.app.wemother.shop.shopdetails.fragment.HomeShopBaseFragment;

import cn.walmart.app.wemmodel.event.RefreshCartInfo;
import cn.walmart.app.wemhome.adapter.CmsHomeAdapter;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemother.search.fragment.PlatformSearchFragment;
import cn.walmart.app.wemwidget.popup.PeriodCouponPop;
import cn.walmart.app.wemwidget.popup.ShareNavPopup;
import cn.walmart.app.wemother.shop.shopdetails.bean.ShopDetailBean;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.Constants;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.GetBitmapUtil;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ShareWXHelper;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemcart.fragment.CartFragment;
import cn.walmart.app.wemwidget.YJGEmptyView;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.Arrays;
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

public class GlobalShopHomeWidgetFragment extends HomeShopBaseFragment {
    CmsHomeAdapter mCmsHomeAdapter;
    //记录最后一个挂件
    String lastCmsType;
    int lastCmsTypeNum;

    /*private String mShopId;*/

    @BindView(R.id.rv_container)
    RecyclerView mContainerRV;

    @BindView(R.id.iv_cart)
    ImageView iv_cart;
    @BindView(R.id.tv_cart_count)
    TextView tvCartCount;
    @BindView(R.id.iv_return_top)
    ImageView ivReturnTop;
    @BindView(R.id.ic_cart)
    RelativeLayout ic_cart;

    @BindView(R.id.rl_mini_cart)
    RelativeLayout rl_mini_cart;

    /**
     * 头部信息
     */
    @BindView(R.id.iv_shop_logo)
    RoundedImageView ivShopLogo;
    /**
     * 店铺名
     */
    @BindView(R.id.tv_shop_name)
    TextView tvShopName;
    /**
     * 关注数
     */
    @BindView(R.id.tv_follow_num)
    TextView tvFollowNum;
    /**
     * 收藏
     */
    @BindView(R.id.iv_collection)
    ImageView ivCollection;
    @BindView(R.id.tv_collection_text)
    TextView tvCollectionText;

    @BindView(R.id.ll_coupon)
    LinearLayout ll_coupon;
    @BindView(R.id.rv_coupons)
    RecyclerView rv_coupons;

    @BindView(R.id.rv_label)
    RecyclerView rv_label;

    @BindView(R.id.tv_detail_title)
    TextView tv_detail_title;
    @BindView(R.id.tv_detail)
    TextView tv_detail;
    @BindView(R.id.more_detail)
    ImageView more_detail;
    @BindView(R.id.ll_shop_guide)
    LinearLayout ll_shop_guide;
    @BindView(R.id.ly_home_header)
    LinearLayout ly_home_header;
    @BindView(R.id.ly_home_search)
    LinearLayout ly_home_search;

    @BindView(R.id.tv_yun_name)
    TextView tv_yun_name;

    LabelItemAdapter labelItemAdapter;

    /**
     * 判断是否已经收藏
     */
    private int mIsCollectShop;

    private BaseFragment mParentFragment;

    /*//是否是新样式
    private boolean isNewUi;*/

    public GlobalShopHomeWidgetFragment setParentFragment(BaseFragment fragment) {
        this.mParentFragment = fragment;
        return this;
    }

    public GlobalShopHomeWidgetFragment setIsNewUi(boolean isNewUi) {
        this.isNewUi = isNewUi;
        return this;
    }

    public static GlobalShopHomeWidgetFragment getInstance(String shopId) {
        GlobalShopHomeWidgetFragment fragment = new GlobalShopHomeWidgetFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", shopId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @OnClick({R.id.iv_cart,R.id.iv_return_top,R.id.iv_shop_logo,R.id.ll_head_info, R.id.iv_collection,
            R.id.tv_collection_text, R.id.ll_share, R.id.ll_coupon, R.id.rl_more_detail, R.id.ly_search_bar})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_cart:
                mParentFragment.start(CartFragment.newInstance(true));
                break;
            case R.id.iv_return_top:
                rollBackTop();
                break;
            case R.id.iv_shop_logo:
            case R.id.ll_head_info:
                //头部店铺详情信息
                showShopDetailDialog();
                break;
            case R.id.iv_collection:
            case R.id.tv_collection_text:
                // 头部收藏
                changeCollectionState();
                break;
            case R.id.ll_share:
                AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                    if (StringUtil.isEmpty(GroupHomeFragment.getShareCode())) {
                        getShareInfo();
                    } else {
                        getPlaybillBitmap();
                    }
                });
                break;
            case R.id.ll_coupon:
                //showCouponList(couponsBeans);
                break;
            case R.id.rl_more_detail:
                defaultNoExpand();
                break;
            case R.id.ly_search_bar:
                ((SupportFragment) getParentFragment()).start(PlatformSearchFragment.newInstance("HomeShopAllCateFragment", mShopId, true ,true));
                break;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.global_home_shop_widgets;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        getCartCount();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        //EventBus.getDefault().register(this);
        mShopId = getArguments().getString("data");

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        mContainerRV.setLayoutManager(linearLayoutManager);
        mContainerRV.addOnScrollListener(getOnScrollChangeListener());
        mContainerRV.setItemViewCacheSize(20);
        mCmsHomeAdapter = new CmsHomeAdapter(mParentFragment);
        mContainerRV.setAdapter(mCmsHomeAdapter);

//        getWidgetsInfo();

        iv_cart.setVisibility(View.VISIBLE);
        getStoreInfo();
        getCollectedState(false,false);
        getGoodsListInfo();
        getCoupon();

        labelItemAdapter = new LabelItemAdapter(null);
        rv_label.setAdapter(labelItemAdapter);

        if(isNewUi){
            ly_home_header.setVisibility(View.GONE);
            ly_home_search.setVisibility(View.VISIBLE);
            ic_cart.setVisibility(View.GONE);

            queryStorePromotionTags();
            getShopInfo();
        }else {
            rl_mini_cart.setVisibility(View.GONE);
        }
    }

    public void queryStorePromotionTags() {
        hasPromotionTags = false;
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mShopId);
        options.put("companyId", "3000");
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryStorePromotionTags(options)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    setStorePromotionTags(result.getData());
                }, throwable -> {
                });
    }

    /**
     * 获取页面数据
     */
    public void getShopInfo() {
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mShopId);
        RetrofitClient.getInstance().getNewApiService()
                .getStoreHome(option)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    setPeiSongInfo(restut.getData());
                }, throwable -> {
                });
    }

    /**
     * 设置店铺活动标签
     *
     * @param data
     */
    private void setStorePromotionTags(ArrayList<HomeShopCouponsTagsBean.DataBean> data) {
        if (null != data && data.size() > 0) {
            for(HomeShopCouponsTagsBean.DataBean dataBean : data){
                if(dataBean.getPromType() == 9){
                    setPeiSongForPromotionTags(dataBean.getDescription());
                }
            }
        }
    }

    /**
     * 获取商品列表信息
     */
    private void getGoodsListInfo() {
        Map<String, Object> map = new HashMap<>();
        map.put("storeId", mShopId);
        map.put("pageNo", 1);
        map.put("pageSize", 1);
        map.put("platformId", SysGlobal.PLATFORM_3);
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("isAllChannel", 1);
        RetrofitClient.getInstance().getNewApiService()
                .getSearchList(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    if (searchResult != null) {
                        if(!searchResult.getProductList().isEmpty()){
                            storeUrl = searchResult.getProductList().get(0).getPicUrl();
                        }
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    /**
     * 获取分享信息
     */
    @SuppressLint("CheckResult")
    private void getShareInfo() {
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        RetrofitClient.getInstance().getNewApiService()
                .getShareData("52", sessionId, "3", tuanZhangId)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<ShareInfoBean>(_mActivity) {
                    @Override
                    public void onSuccess(ShareInfoBean shareInfoBean) {
                        GroupHomeFragment.setShareCode(shareInfoBean);
                        getPlaybillBitmap();
                    }
                });
    }

    private void getPlaybillBitmap() {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("path", "pages/shopHome/pages/putongStore/index/index");
        options.put("scene", GroupHomeFragment.getShareCode() + "," + mShopId);
        options.put("storeName", storeName);
        options.put("storeLogo", storeLogo);
        options.put("storeUrl", storeUrl);
        RetrofitClient.getInstance().getNewApiService()
                .getStorePosterShare(options)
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
                    showShare();
                    //showPlaybillPopup();
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 分享弹窗
     */
    private ShareNavPopup mShareNavPopup;//分享弹窗
    private void showShare() {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }

        mShareNavPopup.setShareType(ShareNavPopup.TYPE_SHOP);
        mShareNavPopup.setSharedImageURL(storeUrl);
        mShareNavPopup.setSharedTitle(storeName);
        String shareCode = GroupHomeFragment.getShareCode();
        mShareNavPopup.setShareCode(shareCode);
        mShareNavPopup.setSharedURL(String.format(Constant.web.URL_GLOBAL_HOME_ACTIVE, mShopId, shareCode));
        mShareNavPopup.setPlaybillBitmap(playbillBitmap);
        mShareNavPopup.showPopupWindow();
    }

    String storeUrl;
    String storeLogo;
    String storeName;
    //海报图片bitmap
    Bitmap playbillBitmap;
    //分享图片/分享店铺（需要自己设置对应的图片内容）
    private void showPlaybillPopup() {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_share_playbill)
                .config(new QuickPopupConfig()
                        .withClick(R.id.ly_wechat_friend, v -> {

                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, playbillBitmap);
                            }
                        }, true)
                        .withClick(R.id.ly_wechat_moments, v -> {
                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                            }

                        }, true)
                        .withClick(R.id.iv_close, null, true)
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

            Dexter.withActivity(getActivity())
                    .withPermissions(
                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            Manifest.permission.READ_EXTERNAL_STORAGE)
                    .withListener(new BaseMultiplePermissionsListener() {
                        @Override
                        public void onPermissionsChecked(MultiplePermissionsReport report) {
                            super.onPermissionsChecked(report);
                            if (report.areAllPermissionsGranted()) {
                                final View playbillLy = quickPopup.findViewById(R.id.iv_playbill_image);

                                playbillLy.setDrawingCacheEnabled(true);
                                playbillLy.buildDrawingCache();

                                Bitmap bitmap = Bitmap.createBitmap(playbillLy.getDrawingCache());
                                playbillLy.setDrawingCacheEnabled(false);

                                GetBitmapUtil.saveImageToGallery(bitmap);

                                ToastUtil.alert(getContext(), "保存到相册成功");

                                quickPopup.dismiss();
                            }
                        }
                    })
                    .check();

        });
    }

    private void getWidgetsInfo() {

        RetrofitClient.getInstance().getNewApiService()
                .getHomeDetailsReleasePage("zh_CN","1", "0", "11", mShopId,"3")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {

                    final List<PlatformPageMultiItem> multiItems = transformDataForProvider(ReleasePageBeans);
                    mCmsHomeAdapter.setEmptyView(new YJGEmptyView(getContext()));
                    mCmsHomeAdapter.setNewData(multiItems);
                    mCmsHomeAdapter.loadMoreEnd();
                    if(multiItems == null || multiItems.size() == 0){
                        defaultNoExpand();
                        more_detail.setVisibility(View.GONE);
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 数据结构转换，非常重要，全部数据模型，并在 adapter 中区分对应数据
     *
     * @return
     */
    private List<PlatformPageMultiItem> transformDataForProvider(ReleasePageBean releasePageBean) {
        String bgColor = releasePageBean.getBgColor();
        final List<PlatformPageMultiItem> multiItems = new ArrayList<>();

        return multiItems;
    }

    private RecyclerView.OnScrollListener getOnScrollChangeListener() {
        return new RecyclerView.OnScrollListener() {

            final int bannerHeight = ScreenUtil.dp2px(240);
            final int screenHeight = ScreenUtil.getDisplayHeight();
            int totalDy = 0;

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                totalDy = Math.max(0, totalDy + dy);

                if (ivReturnTop != null && !isNewUi) {
                    ivReturnTop.setVisibility(totalDy > screenHeight ? View.VISIBLE : View.INVISIBLE);
                    //ic_cart.setVisibility(totalDy > screenHeight ? View.VISIBLE : View.INVISIBLE);
                }

                View lastChildView = recyclerView.getLayoutManager().getChildAt(recyclerView.getLayoutManager().getChildCount() -1);
                int lastChildBottom = lastChildView.getBottom();
                int recyclerBottom = recyclerView.getBottom() - recyclerView.getPaddingBottom();
                int lastPosition = recyclerView.getLayoutManager().getPosition(lastChildView);

                if (lastChildBottom == recyclerBottom && lastPosition == recyclerView.getLayoutManager().getItemCount() - 1) {
                    //滑动到底部,通知去加载
                    mCmsHomeAdapter.load(lastCmsTypeNum);
                }

            }
        };
    }

    /**
     * 刷新数据
     */
    public void refreshWidgetsData() {
        getWidgetsInfo();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }





    /**
     * 获取购物车数量
     */
    @SuppressLint("CheckResult")
    private void getCartCount() {
        //判断是否登录
        if (!AccountHelper.getInstance().isLogin()) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("platformId", "3");
        options.put("companyId", "3000");
        RetrofitClient.getInstance().getNewApiService()
                .getCartCount(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && result.getData() > 0 && !isNewUi) {
                        tvCartCount.setVisibility(View.VISIBLE);
                        if (result.getData() > 99) {
                            tvCartCount.setText("99+");
                        } else {
                            tvCartCount.setText(result.getData() + "");
                        }
                    } else {
                        tvCartCount.setVisibility(View.GONE);
                    }
                }, throwable -> {
                    Timber.i(throwable, throwable.getMessage());
                });
    }

    /**
     * 刷新购物车
     *
     * @param event
     */
    @Subscribe
    public void refreshCart(RefreshCartInfo event) {
        getShopcarInfo();
        getCartCount();
    }

    /**
     * 刷新收藏
     *
     * @param event
     */
    @Subscribe
    public void refreshCollection(RefreshCollectionInfo event) {
        getCollectedState(true,false);
    }

    /**
     * 返回顶部
     */
    public void rollBackTop() {
        if (mContainerRV != null) {
            mContainerRV.smoothScrollToPosition(0);
        }
    }

    /**
     * 获取头部店铺信息
     * 2106150000000155
     */
    private void getStoreInfo() {
        if (TextUtils.isEmpty(mShopId)) {
            return;
        }
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mShopId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getStoreHome(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    bindStoreInfo(restut);
                    if(restut != null && restut.getData() != null){
                        tv_yun_name.setText(restut.getData().getOrgName());
                    }
                }, throwable -> {
                    hideLoading();
                });
    }

    List<String> labels = new ArrayList<>();
    class LabelItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {
        public LabelItemAdapter(@Nullable List<String> data) {
            super(R.layout.global_header_label, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {

            helper.setText(R.id.tv_label, item);
        }
    }

    /**
     * 绑定店铺信息
     */
    private ShopDetailBean.DataBean mCurShopDataBean;

    public void bindStoreInfo(ShopDetailBean bean) {
        if (bean == null || bean.getData() == null) {
            return;
        }
        mCurShopDataBean = bean.getData();
        Glide.with(getContext()).load(bean.getData().getLogoUrl()).into(ivShopLogo);
        storeLogo = bean.getData().getLogoUrl();
        tvShopName.setText(bean.getData().getOrgName());
        storeName = bean.getData().getOrgName();
        tvFollowNum.setText("收藏人数 "+bean.getData().getFavoriteNum());

        String[] tags = bean.getData().getTags();
        String shopGuideTitle = bean.getData().getShopGuideTitle();
        String shopGuideContent = bean.getData().getShopGuideContent();

        if(tags == null || tags.length == 0){
            rv_label.setVisibility(View.GONE);
        }else {
            tvFollowNum.setVisibility(View.GONE);
            List<String> labels = new ArrayList<>();
            labels = Arrays.asList(tags);
            labelItemAdapter.setNewData(labels);
        }
        if(!StringUtil.isEmpty(shopGuideTitle)){
            tv_detail_title.setText(shopGuideTitle);
        }
        if(!StringUtil.isEmpty(shopGuideContent)){
            tv_detail.setText(shopGuideContent);
        }
        if(!StringUtil.isEmpty(shopGuideTitle) || !StringUtil.isEmpty(shopGuideContent)){
            ll_shop_guide.setVisibility(View.VISIBLE);
        }
    }

    private NewGlobalShopDetailDialog detailDialog;

    private void showShopDetailDialog() {
        if (detailDialog == null) {
            detailDialog = new NewGlobalShopDetailDialog((BaseFragment) getParentFragment(), getContext(), mShopId);
        }
        detailDialog.setData(mCurShopDataBean);
        detailDialog.setGlobalShopCallBack(new NewGlobalShopDetailDialog.GlobalShopCallBack() {
            @Override
            public void onCallBack() {
                //查看资质
            }
        });
        if (!detailDialog.isShowing()) {
            detailDialog.show();
        }
    }

    /**
     * 查询是否收藏该店铺
     */
    private void getCollectedState(boolean change,boolean event) {
        if (TextUtils.isEmpty(mShopId)) {
            return;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryShopFavorite(mShopId, "3", "3", "3000", "")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mIsCollectShop = result.getData().getIsFavorite();
                    if (result.getData().getIsFavorite() == 0) {//未收藏
                        tvCollectionText.setText("收藏");
                        tvCollectionText.setTextColor(getResources().getColor(R.color.color_666666));
                        ivCollection.setImageResource(R.mipmap.no_collection_icon);
                        if(change)updateFavoriteNum(false);
                    } else {
                        tvCollectionText.setText("已收藏");
                        tvCollectionText.setTextColor(getResources().getColor(R.color.card_red_color));
                        ivCollection.setImageResource(R.mipmap.ic_already_collection);
                        if(change)updateFavoriteNum(true);
                    }
                    if(event)EventBus.getDefault().post(new RefreshCollectionGoodsInfo());
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 更新关注数
     */
    private void updateFavoriteNum(boolean isType) {
        try {
            if (!isDestroyed && tvFollowNum != null) {
                if (mCurShopDataBean != null) {
                    int favoriteNum = mCurShopDataBean.getFavoriteNum();
                    if (isType) {
                        favoriteNum = favoriteNum + 1;
                    } else {
                        if (favoriteNum > 0) {
                            favoriteNum = favoriteNum - 1;
                        }
                    }
                    mCurShopDataBean.setFavoriteNum(favoriteNum);
                    tvFollowNum.setText("收藏人数 "+favoriteNum);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 修改收藏状态
     */
    private void changeCollectionState() {
        if (mIsCollectShop == 0) {//未收藏
            if (TextUtils.isEmpty(mShopId)) {
                return;
            }
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .addShopFavorite(mShopId, "3", "3", "3000")
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState(true,true);
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        } else {
            //删除收藏状态
            if (TextUtils.isEmpty(mShopId)) {
                return;
            }
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .deleteShopFavorite(mShopId, "3", "3", "3000")
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState(true,true);
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
    }

    List<CouponBean> couponsBeans = new ArrayList<>();
    ArrayList<CouponItemBean> couponItemData = new ArrayList<>();
    private void getCoupon() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getStoreCouponThemeList(mShopId, "3000")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    couponsBeans = result.listObj;
                    if(couponsBeans.isEmpty()){
                        ll_coupon.setVisibility(View.GONE);
                    }else {
                        ll_coupon.setVisibility(View.VISIBLE);
                        if (couponsBeans.size() > 3) {
                            couponsBeans = couponsBeans.subList(0, 3);
                        }
                        //rv_coupons.setAdapter(new GlobalCouponsItemAdapter(couponsBeans));

                        for(CouponBean bean : couponsBeans){
                            CouponItemBean couponItemBean = new CouponItemBean();
                            couponItemBean.setUseRule(bean.useRule);
                            couponItemBean.setCouponDeductionType(bean.couponDeductionType);
                            couponItemBean.setCouponDiscountType(bean.couponDiscountType);
                            couponItemBean.setCouponValue(bean.getRuleAmount());
                            couponItemBean.setHasRandom(bean.hasRandom);
                            couponItemBean.setCouponThemeId(bean.couponThemeId);
                            couponItemData.add(couponItemBean);
                        }

                        PlatformCouponsAdapter mPlatformCouponsAdapter = new PlatformCouponsAdapter(couponItemData);
                        mPlatformCouponsAdapter.setHiddenAmount(true);
                        rv_coupons.setAdapter(mPlatformCouponsAdapter);
                        mPlatformCouponsAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                            @Override
                            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                                switch (view.getId()) {
                                    case R.id.ly_right_bg:
                                        AccountHelper.getInstance().doLoginIfNeed(GlobalShopHomeWidgetFragment.this, (currentFragment) -> {
                                            CouponItemBean item = mPlatformCouponsAdapter.getData().get(i);
                                            getCoupon(item);
                                        });
                                        break;
                                }
                            }
                        });

                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    /**
     * 领取优惠券
     *
     * @param item
     * @param item
     */
    private void getCoupon(CouponItemBean item) {
        Map<String, Object> options = new HashMap<>();
        options.put("eventId", item.getEventId());
        options.put("couponThemeId", item.getCouponThemeId());

        RetrofitClient.getInstance()
                .getNewApiService()
                .receiveCoupon(options)
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    ToastUtil.alertCenter(getContext(), result.getMessage());
                }, throwable -> {
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    /**
     * 显示优惠券弹窗
     *
     * @param couponsBeanList
     */
    private PeriodCouponPop couponPop;//优惠券弹窗
    private void showCouponList(List<CouponBean> couponsBeanList) {
        if (couponPop == null) {
            couponPop = new PeriodCouponPop(this, couponsBeanList);
        }
        couponPop.showPopupWindow();
    }

    boolean isShowExpand = true;
    private void defaultNoExpand() {
        if (isShowExpand) {
            tv_detail.setMaxLines(100);
            more_detail.setImageResource(R.mipmap.ic_shop_up);
        } else {
            tv_detail.setMaxLines(1);
            more_detail.setImageResource(R.mipmap.ic_shop_down);
        }
        isShowExpand = !isShowExpand;
    }

}
