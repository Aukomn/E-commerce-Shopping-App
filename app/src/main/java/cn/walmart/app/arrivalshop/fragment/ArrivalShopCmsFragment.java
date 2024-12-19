package cn.walmart.app.arrivalshop.fragment;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.google.android.material.appbar.AppBarLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.R;
import cn.walmart.app.address.bean.AddressListItem;
import cn.walmart.app.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.location.LocationAddressInfo;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.onekey.utils.DensityUtils;
import cn.walmart.app.o2ohome.shopdetails.bean.HomeShopCouponsTagsBean;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopBaseFragment;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.platform.cart.fragment.CartFragment;
import cn.walmart.app.platform.goods.event.RefreshCartInfo;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.search.bean.GoodsSearchBean;
import cn.walmart.app.platform.search.bean.ShopBean;
import cn.walmart.app.platform.search.fragment.PlatformSearchFragment;
import cn.walmart.app.popup.ArrivalShopNavPopup;
import cn.walmart.app.popup.ShopListPopup;
import cn.walmart.app.service.shopdetails.bean.ShopDetailBean;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.SizeUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.TimerHelper;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.YJGLoadMoreView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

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

import static cn.walmart.app.platform.home.bean.ReleasePageBean.TYPE_CHOICE;

/**
 * 进店模式cms首页
 */
public class ArrivalShopCmsFragment extends HomeShopBaseFragment implements LocationManager.LocationHandler {

    long belongMerchantId;
    long storeId;
    public GoodsSearchBean.ProductList productList;//多规格数据

    public static ArrivalShopCmsFragment getInstance(long belongMerchantId) {
        ArrivalShopCmsFragment fragment = new ArrivalShopCmsFragment();
        Bundle bundle = new Bundle();
        bundle.putLong("merchantId", belongMerchantId);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static ArrivalShopCmsFragment getInstance(long belongMerchantId, long storeId) {
        ArrivalShopCmsFragment fragment = new ArrivalShopCmsFragment();
        Bundle bundle = new Bundle();
        bundle.putLong("merchantId", belongMerchantId);
        bundle.putLong("storeId", storeId);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static ArrivalShopCmsFragment getInstance(long belongMerchantId, long storeId, GoodsSearchBean.ProductList productList) {
        ArrivalShopCmsFragment fragment = new ArrivalShopCmsFragment();
        Bundle bundle = new Bundle();
        bundle.putLong("merchantId", belongMerchantId);
        bundle.putLong("storeId", storeId);
        bundle.putParcelable("producteData", productList);
        fragment.setArguments(bundle);
        return fragment;
    }

    CmsHomeAdapter mCmsHomeAdapter;
    //记录最后一个挂件
    String lastCmsType;
    int lastCmsTypeNum;

    @BindView(R.id.rv_container)
    RecyclerView mContainerRV;

    @BindView(R.id.shop_name)
    TextView shop_name;

    @BindView(R.id.tv_location)
    TextView tv_location;

    @BindView(R.id.iv_shops_more)
    ImageView iv_shops_more;

    @BindView(R.id.iv_search)
    ImageView iv_search;

    @BindView(R.id.get_more)
    ImageView get_more;

    @BindView(R.id.ly_more)
    RelativeLayout ly_more;

    @BindView(R.id.iv_location_icon)
    ImageView iv_location_icon;

    @BindView(R.id.ly_title_function)
    RelativeLayout ly_title_function;

    @BindView(R.id.ly_search_bar)
    LinearLayout ly_search_bar;

    @BindView(R.id.ly_title_bar)
    RelativeLayout ly_title_bar;

    @BindView(R.id.ly_title2)
    LinearLayout ly_title2;

    @BindView(R.id.ly_title_choice)
    LinearLayout ly_title_choice;

    @BindView(R.id.ly_title_yun)
    LinearLayout ly_title_yun;

    @BindView(R.id.ly_title_function_choice)
    RelativeLayout ly_title_function_choice;

    @BindView(R.id.ly_search_bar_choice)
    LinearLayout ly_search_bar_choice;

    @BindView(R.id.tv_choice_title)
    TextView tv_choice_title;

    @BindView(R.id.tv_choice_search_hint)
    TextView tv_choice_search_hint;

    @BindView(R.id.iv_cart)
    ImageView iv_cart;

    @BindView(R.id.iv_return_top)
    ImageView ivReturnTop;

    @BindView(R.id.tv_cart_count)
    TextView tvCartCount;

    @BindView(R.id.iv_delivery_time)
    ImageView iv_delivery_time;

    @BindView(R.id.ly_shop_title)
    LinearLayout ly_shop_title;

    @BindView(R.id.tv_yun_title)
    TextView tv_yun_title;

    @BindView(R.id.ly_booking_reminder)
    LinearLayout ly_booking_reminder;

    @BindView(R.id.tv_support_time)
    TextView tv_support_time;

    //ShopWidgetsCartView shop_widgets_card;
    RelativeLayout rl_mini_cart;

    String shopId;
    private List<ShopBean> shopList;
    private ShopBean shopInfo;

    private ShopListPopup shopListPopup;
    private ArrivalShopNavPopup arrivalShopNavPopup;
    private ArrivalShopNavPopup arrivalShopNavPopup2;

    //选中的店铺
    private int checkItemNum;

    @BindView(R.id.appBar)
    AppBarLayout appBar;

    //是否显示精选好货
    private boolean showChoice;
    //精选好货id
    private String choiceId;
    //精选好货搜索提示文字
    private String searchTxt;

    //是否显示云超
    private boolean showYun;

    @OnClick({R.id.iv_back, R.id.get_more, R.id.ly_shop_title, R.id.iv_search, R.id.ly_title_function,
            R.id.iv_back_search, R.id.ly_search, R.id.iv_more, R.id.iv_search_choice, R.id.ly_search_choice,
            R.id.iv_return_top, R.id.iv_cart, R.id.iv_back_search_choice, R.id.ly_yun_search_bar})
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.ly_title_function:
                if (shopList != null && shopList.size() < 2) {
                    return;
                }
                if (shopListPopup == null) {
                    shopListPopup = new ShopListPopup(getContext(), this, shopList, checkItemNum);
                }
                shopListPopup.mCallBack = new ShopListPopup.CallBack() {
                    @Override
                    public void callBack(ShopBean shopInfo) {
                        refreshShopInfo(shopInfo);
                    }
                };
                shopListPopup.showPopupWindow(ly_title_function);
                break;
            case R.id.iv_back:
            case R.id.iv_back_search:
            case R.id.iv_back_search_choice:
                pop();
                break;
            case R.id.get_more:
                if (arrivalShopNavPopup == null) {
                    arrivalShopNavPopup = new ArrivalShopNavPopup(getContext(), this, shopId);
                }
                if (arrivalShopNavPopup.isShowing()) {
                    arrivalShopNavPopup.dismiss();
                } else {
                    arrivalShopNavPopup.showPopupWindow(get_more);
                }
                break;
            case R.id.iv_more:
                if (arrivalShopNavPopup2 == null) {
                    arrivalShopNavPopup2 = new ArrivalShopNavPopup(getContext(), this, shopId);
                }
                if (arrivalShopNavPopup2.isShowing()) {
                    arrivalShopNavPopup2.dismiss();
                } else {
                    arrivalShopNavPopup2.showPopupWindow(ly_more);
                }
                break;
            case R.id.ly_shop_title:
                start(new ShopAddressSelectFragment());
                break;
            case R.id.iv_search:
            case R.id.ly_search:
                start(PlatformSearchFragment.newInstance("ArrivalShopCmsFragment", shopId));
                break;
            case R.id.iv_search_choice:
                start(PlatformSearchFragment.newInstance("supermarketHome", TYPE_CHOICE, searchTxt, true));
                break;
            case R.id.ly_search_choice:
                if (showChoice) {
                    start(PlatformSearchFragment.newInstance("supermarketHome", TYPE_CHOICE, searchTxt, true));
                } else if (showYun) {
                    start(PlatformSearchFragment.newInstance("HomeShopAllCateFragment", mShopId, true, true));
                }
                break;
            case R.id.iv_cart:
                // 购物车
                start(CartFragment.newInstance(true));
                break;
            case R.id.iv_return_top:
                // 回到顶部
                rollBackTop();
                break;
            case R.id.ly_yun_search_bar:
                start(PlatformSearchFragment.newInstance("HomeShopAllCateFragment", mShopId, true, true));
                break;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.arrival_shop_widgets;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
        /*if (shop_widgets_card != null) {
            shop_widgets_card.getShopcarInfo();
        }*/
        if (!TextUtils.isEmpty(mShopId)) {
            getShopcarInfo();
        }
        if (iv_cart != null && iv_cart.getVisibility() == View.VISIBLE) {
            getCartCount();
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        //EventBus.getDefault().register(this);
        belongMerchantId = getArguments().getLong("merchantId");
        storeId = getArguments().getLong("storeId");
        productList = getArguments().getParcelable("producteData");
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            getShopList();
        }
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext());
        mContainerRV.setLayoutManager(linearLayoutManager);
        mContainerRV.addOnScrollListener(getOnScrollChangeListener());
        mContainerRV.setItemViewCacheSize(20);
        mCmsHomeAdapter = new CmsHomeAdapter(this);
        mCmsHomeAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_NO_SHOP));
        mContainerRV.setAdapter(mCmsHomeAdapter);

        //tv_location.setText(ShareInfo.getInstance().getAddress());
        getDistributionAddress();
        /*shop_widgets_card = findViewById(R.id.shop_widgets_card);
        shop_widgets_card.setFragment(this);*/
        rl_mini_cart = findViewById(R.id.rl_mini_cart);

        LocationManager.getInstance().addLocationHandler(this);
        /*LocationManager.getInstance().fetchAddress(() -> {
            return ArrivalShopCmsFragment.this;
        });*/

        appBar.addOnOffsetChangedListener((appBarLayout, verticalOffset) -> {
            if (Math.abs(verticalOffset) >= appBarLayout.getTotalScrollRange() - 2) {//折叠
                if (showChoice) {
                    ly_title_choice.setVisibility(View.GONE);
                    ly_title_yun.setVisibility(View.GONE);
                    ly_search_bar_choice.setVisibility(View.VISIBLE);
                } else if (showYun) {
                    ly_title_choice.setVisibility(View.GONE);
                    ly_title_yun.setVisibility(View.GONE);
                    ly_search_bar_choice.setVisibility(View.VISIBLE);
                } else {
                    ly_title2.setVisibility(View.GONE);
                    ly_search_bar.setVisibility(View.VISIBLE);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    getActivity().getWindow().getDecorView().setSystemUiVisibility(
                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                }
            } else {
                if (showChoice) {
                    ly_title_choice.setVisibility(View.VISIBLE);
                    ly_search_bar_choice.setVisibility(View.GONE);
                } else if (showYun) {
                    ly_title_yun.setVisibility(View.VISIBLE);
                    ly_search_bar_choice.setVisibility(View.GONE);
                } else {
                    ly_title2.setVisibility(View.VISIBLE);
                    ly_search_bar.setVisibility(View.GONE);
                }
                ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
            }
        });
    }

    //获取精选好货id
    private void getDefaultPageId() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getQrCodeConfig("6")
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (!StringUtil.isEmpty(result.getUrl())) {
                        showYun = true;
                        this.isNewUi = true;
                        shopId = result.getUrl();
                        mShopId = shopId;
                        initShopInfo();
                        rl_mini_cart.setVisibility(View.VISIBLE);
                        ly_title_yun.setVisibility(View.VISIBLE);
                        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) mContainerRV.getLayoutParams();
                        layoutParams.bottomMargin = DensityUtils.dip2px(getContext(), 0);
                        mContainerRV.setLayoutParams(layoutParams);
                        getShopWidgetsInfo(result.getUrl());
                        showShopSupperMarktPopover();
                    } else {
                        if (!StringUtil.isEmpty(result.getActivityCode())) {
                            showChoice = true;
                            choiceId = result.getActivityCode();
                            ly_title_choice.setVisibility(View.VISIBLE);
                            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) mContainerRV.getLayoutParams();
                            layoutParams.bottomMargin = DensityUtils.dip2px(getContext(), 0);
                            mContainerRV.setLayoutParams(layoutParams);
                            getWidgetsChoiceInfo();
                            showShopSupperMarktPopover();
                        } else {
                            showShopPopover();
                        }
                    }
                }, throwable -> {
                    ly_title_choice.setVisibility(View.GONE);
                    ly_title_yun.setVisibility(View.GONE);
                    showShopPopover();
                });
    }

    private void getDistributionAddress() {
        Map<String, Object> options = new HashMap<>();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }
        RetrofitClient.getInstance().getNewApiService()
                .getDistributionAddress(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    List<AddressListItem> addressList = result.getData();
                    if (addressList != null && !addressList.isEmpty()) {
                        AddressListItem addressItem = addressList.get(0);
                        String detail = "";
                        if (addressItem.getDetailAddress() != null) {
                            String[] arrs = addressItem.getDetailAddress().split(" ");
                            if (arrs.length >= 3) {
                                detail = arrs[1] + arrs[2];
                            } else if (arrs.length == 2) {
                                detail = arrs[0] + arrs[1];
                            } else if (arrs.length == 1) {
                                detail = arrs[0];
                            }
                        }
                        //附近有收货地址，需要改变位置
                        ShareInfo info = ShareInfo.getInstance();
                        LocationAddressInfo addressInfo = new LocationAddressInfo(false);
                        addressInfo.address = detail;
                        addressInfo.latLng = new LatLng(addressItem.getLatitude(), addressItem.getLongitude());
                        addressInfo.error = LocationManager.ERROR_NOT;
                        addressInfo.areaCode = addressItem.getRegionCode();
                        info.setLocationAddressInfo(addressInfo);

                        tv_location.setText(detail);
                    } else {
                        tv_location.setText(ShareInfo.getInstance().getAddress());
                    }

                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });

    }

    private void getShopList() {
        DialogUtil.showYJGLoadingDialog(getContext());
        this.isNewUi = false;
        Map<String, Object> map = new HashMap<>();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 0.0;
        double longitude = 0.0;
        if (latLng != null) {
            latitude = latLng.latitude;
            map.put("latitude", latitude);
            longitude = latLng.longitude;
            map.put("longitude", longitude);
        }
        map.put("belongMerchantId", belongMerchantId);
        map.put("sortType", "interation");
        //map.put("queryCustomFields[typeOfOperation]", 1);
        //map.put("queryCustomFields[operateType]", "0");
        map.put("channelCode", "-1");
        map.put("platformId", "3");
        map.put("pageNum", "1");
        map.put("pageSize", "20");
        map.put("modeType", "1");
        map.put("showProduct", "1");
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate,ignoreDelivery:0");

        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchShopList(map)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {
                    hideLoading();
                    List<ShopBean> itemList = searchResult.getDataList();
                    if (itemList != null && itemList.size() > 0) {
                        if (showChoice && mCmsHomeAdapter != null) {
                            mCmsHomeAdapter = new CmsHomeAdapter(this);
                            mCmsHomeAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_NO_SHOP));
                            mContainerRV.setAdapter(mCmsHomeAdapter);
                        }
                        showChoice = false;
                        showYun = false;
                        if (itemList.size() > 1) {
                            iv_shops_more.setVisibility(View.VISIBLE);
                            showMoreShopPopover();
                        } else {
                            iv_shops_more.setVisibility(View.GONE);
                        }
                        shopList = itemList;
                        if (storeId != 0) {
                            for (int i = 0; i < shopList.size(); i++)
                                if (storeId == shopList.get(i).getStoreId()) {
                                    checkItemNum = i;
                                }
                        }
                        shopInfo = itemList.get(checkItemNum);
                        shopId = itemList.get(checkItemNum).getStoreId() + "";
                        mShopId = shopId;
                        ly_title_function.setVisibility(View.VISIBLE);
                        rl_mini_cart.setVisibility(View.VISIBLE);
                        ly_title_choice.setVisibility(View.GONE);
                        ly_title_yun.setVisibility(View.GONE);
                        iv_cart.setVisibility(View.GONE);
                        tvCartCount.setVisibility(View.GONE);
                        initShopInfo();
                        getWidgetsInfo();
                    } else {
                        DialogUtil.dismissYJGLoadingDialog();
                        ly_title_function.setVisibility(View.GONE);
                        rl_mini_cart.setVisibility(View.GONE);
                        ly_title_choice.setVisibility(View.GONE);
                        ly_title_yun.setVisibility(View.GONE);
                        iv_cart.setVisibility(View.VISIBLE);
                        getCartCount();
                        mCmsHomeAdapter.setNewData(null);
                        getDefaultPageId();

                        iv_delivery_time.setVisibility(View.GONE);
                        /*RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams
                                (ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
                        layoutParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
                        ly_shop_title.setLayoutParams(layoutParams);*/
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void refreshShopInfo(ShopBean shopInfo) {
        this.shopInfo = shopInfo;
        shopId = shopInfo.getStoreId() + "";
        mShopId = shopId;
        initShopInfo();
        getWidgetsInfo();
    }

    private void initShopInfo() {
        if (shopInfo != null && !StringUtil.isEmpty(shopInfo.getMerchantShopName())) {
            shop_name.setText(shopInfo.getMerchantShopName());
        }
        if (!TextUtils.isEmpty(shopId)) {
            //getShopcarInfo();后面的getShopInfo会去请求购物车
            queryStorePromotionTags();
            getShopInfo();

            /*shop_widgets_card.setShopId(shopId);
            shop_widgets_card.getShopcarInfo();
            shop_widgets_card.queryStorePromotionTags();
            shop_widgets_card.getShopInfo();*/
        }
    }

    /**
     * 查询店铺营销标签
     */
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
     * 设置店铺活动标签
     *
     * @param data
     */
    private void setStorePromotionTags(ArrayList<HomeShopCouponsTagsBean.DataBean> data) {
        if (null != data && data.size() > 0) {
            for (HomeShopCouponsTagsBean.DataBean dataBean : data) {
                if (dataBean.getPromType() == 9) {
                    setPeiSongForPromotionTags(dataBean.getDescription());
                }
            }
        }
    }

    private int operateType;

    /**
     * 获取页面数据
     */
    public void getShopInfo() {
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mShopId);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        double latitude = 0.0;
        double longitude = 0.0;
        if (latLng != null) {
            latitude = latLng.latitude;
            option.put("latitude", latitude);
            longitude = latLng.longitude;
            option.put("longitude", longitude);
        }
        RetrofitClient.getInstance().getNewApiService()
                .getStoreHome(option)
                .compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    operateType = restut.getData().getOperateType();
                    setPeiSongInfo(restut.getData());
                    if (!showYun) {
                        double distanceHour = restut.getData().geDistanceHour();
                        setDeliveryTime(distanceHour);
                    }
                    if (restut != null && restut.getData() != null) {
                        tv_yun_title.setText(restut.getData().getOrgName());
                    }
                    setAcceptReservation(restut);
                }, throwable -> {
                });
    }

    private void setAcceptReservation(ShopDetailBean result) {
        ly_booking_reminder.setVisibility(View.GONE);
        List<ShopDetailBean.DataBean.StoreCalendarVOListBean> storeCalendarVOList = result.getData().getStoreCalendarVOList();
        List<ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean> effectiveTime = new ArrayList<>();
        if (null != storeCalendarVOList && storeCalendarVOList.size() > 0) {
            ShopDetailBean.DataBean.StoreCalendarVOListBean storeCalendarVOListBean = storeCalendarVOList.get(0);
            effectiveTime = storeCalendarVOListBean.getEffectiveTimeList();
        }
        //是否支持预定
        boolean isAcceptReservation = result.getData().getBusinessState() == 1;
        long nowTime = result.getData().getNowTime();
        boolean isBusinessHours = false;
        String beginTimeStr = "";
        if (isAcceptReservation && effectiveTime != null && !effectiveTime.isEmpty()) {
            for (ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean businessTime : effectiveTime) {
                String beginTime = businessTime.getBeginTime();
                //beginTimeStr = beginTime.substring(0,beginTime.lastIndexOf(":"));
                String endTime = businessTime.getEndTime();
                String beginHour = beginTime.substring(0, beginTime.indexOf(":"));
                String beginMin = beginTime.substring(beginTime.indexOf(":") + 1, beginTime.indexOf(":", beginTime.indexOf(":") + 1));
                String endHour = endTime.substring(0, endTime.indexOf(":"));
                String endMin = endTime.substring(endTime.indexOf(":") + 1, endTime.indexOf(":", endTime.indexOf(":") + 1));
                isBusinessHours = TimerHelper.getInstance().isCurrentInTimeScope(nowTime, Integer.parseInt(beginHour)
                        , Integer.parseInt(beginMin), Integer.parseInt(endHour), Integer.parseInt(endMin));
                if (isBusinessHours) {
                    break;
                }
            }
            if (!isBusinessHours) {
                boolean isBeforeBusinessHours = false;
                for (ShopDetailBean.DataBean.StoreCalendarVOListBean.EffectiveTimeListBean businessTime : effectiveTime) {
                    String beginTime = businessTime.getBeginTime();
                    String beginHour = beginTime.substring(0, beginTime.indexOf(":"));
                    String beginMin = beginTime.substring(beginTime.indexOf(":") + 1, beginTime.indexOf(":", beginTime.indexOf(":") + 1));
                    isBeforeBusinessHours = TimerHelper.getInstance().isNextBusinessTime(nowTime, Integer.parseInt(beginHour)
                            , Integer.parseInt(beginMin));
                    if (isBeforeBusinessHours) {
                        beginTimeStr = beginTime.substring(0, beginTime.lastIndexOf(":"));
                        break;
                    }
                }
                //说明今天的时间段，都不在当前时间后面，那只有等明天了
                if (!isBeforeBusinessHours) {
                    String beginTime = effectiveTime.get(0).getBeginTime();
                    beginTimeStr = "明天" + beginTime.substring(0, beginTime.lastIndexOf(":"));
                }
            }
            ly_booking_reminder.setVisibility((isAcceptReservation && !isBusinessHours) ? View.VISIBLE : View.GONE);

            SpannableStringBuilder builder = new SpannableStringBuilder("接受预定，" + beginTimeStr + "开始配送");
            builder.setSpan(new ForegroundColorSpan(ContextCompat.getColor(getContext(), R.color.color_2c68ff)), 5, beginTimeStr.length() + 5,
                    Spanned.SPAN_INCLUSIVE_EXCLUSIVE);

            tv_support_time.setText(builder);
        }
    }

    public void setDeliveryTime(double distanceHour) {
        iv_delivery_time.setVisibility(View.VISIBLE);
        /*RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams
                (ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
        layoutParams.addRule(RelativeLayout.RIGHT_OF, R.id.iv_back);
        ly_shop_title.setLayoutParams(layoutParams);*/
        if (distanceHour <= 1) {
            iv_delivery_time.setImageResource(R.mipmap.one_hour_reach);
        } else if (distanceHour > 1 && distanceHour <= 1.5) {
            iv_delivery_time.setImageResource(R.mipmap.one_point_five_hour_reach);
        } else if (distanceHour > 1.5 && distanceHour <= 2) {
            iv_delivery_time.setImageResource(R.mipmap.two_hour_reach);
        } else if (distanceHour > 2 && distanceHour <= 2.5) {
            iv_delivery_time.setImageResource(R.mipmap.two_point_five_hour_reach);
        } else if (distanceHour > 2.5 && distanceHour <= 3) {
            iv_delivery_time.setImageResource(R.mipmap.three_hour_reach);
        } else if (distanceHour > 3 && distanceHour <= 3.5) {
            iv_delivery_time.setImageResource(R.mipmap.three_point_five_hour_reach);
        } else if (distanceHour > 3.5) {
            iv_delivery_time.setImageResource(R.mipmap.four_hour_reach);
        }

    }

    private void getWidgetsInfo() {

        if (StringUtil.isEmpty(shopId)) {
            DialogUtil.dismissYJGLoadingDialog();
            return;
        }

        RetrofitClient.getInstance().getNewApiService()
                .getHomeDetailsReleasePage("zh_CN", "1", "0", "11", shopId, "3")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    final List<PlatformPageMultiItem> multiItems = transformDataForProvider(ReleasePageBeans);
                    mCmsHomeAdapter.setNewData(multiItems);
                    mCmsHomeAdapter.loadMoreEnd();

                    if (null != productList) {
                        setGuiProductList(productList);
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    mCmsHomeAdapter.setNewData(null);
                    //没有配置首页时，跳转到店铺详情页
                    //start(HomeShopDetailsFragment.getInstance(String.valueOf(shopId)));
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //显示精选好货
    private void getWidgetsChoiceInfo() {

        if (StringUtil.isEmpty(choiceId)) {
            DialogUtil.dismissYJGLoadingDialog();
            return;
        }
        RetrofitClient.getInstance().getNewApiService()
                .getTypeReleasePage("2", "zh_CN", "0", "3", choiceId, "3")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    final List<PlatformPageMultiItem> multiItems = transformDataForProvider(ReleasePageBeans);
                    mCmsHomeAdapter.setNewData(multiItems);
                    mCmsHomeAdapter.loadMoreEnd();

                    if (null != productList) {
                        setGuiProductList(productList);
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    mCmsHomeAdapter.setNewData(null);
                    //没有配置首页时，跳转到店铺详情页
                    //start(HomeShopDetailsFragment.getInstance(String.valueOf(shopId)));
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //显示云超
    private void getShopWidgetsInfo(String yunId) {

        RetrofitClient.getInstance().getNewApiService()
                .getHomeDetailsReleasePage("zh_CN", "1", "0", "11", yunId, "3")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    if (ReleasePageBeans != null && !StringUtil.isEmpty(ReleasePageBeans.getName())) {
                        //tv_yun_title.setText(ReleasePageBeans.getName());
                    }
                    iv_cart.setVisibility(View.GONE);
                    tvCartCount.setVisibility(View.GONE);
                    final List<PlatformPageMultiItem> multiItems = transformDataForProvider(ReleasePageBeans);
                    mCmsHomeAdapter.setNewData(multiItems);
                    mCmsHomeAdapter.loadMoreEnd();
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

        if (releasePageBean != null && releasePageBean.getModuleList().size() != 0) {
            lastCmsType = releasePageBean.getModuleList().get(releasePageBean.getModuleList().size() - 1).getTemplateCode();
            long id = releasePageBean.getModuleList().get(releasePageBean.getModuleList().size() - 1).getId();
            for (ReleasePageBean.ModuleListBean module : releasePageBean.getModuleList()) {
                if (!StringUtil.isEmpty(bgColor)) {
                    module.setPageBgColor(bgColor);
                }
                module.setShowChoice(showChoice);
                module.setShowYun(showYun);
                final String widgets_type = module.getTemplateCode();
                Log.v("accv2", "widgets_type==2" + widgets_type);
                if ("slider".equals(widgets_type)) { // banner
                    if (module.getTemplateVariable().getPictureList() != null
                            && module.getTemplateVariable().getPictureList().size() != 0
                            && !"".equals(module.getTemplateVariable().getPictureList().get(0).getSrc())) {
                        multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_BANNER, module));
                    }
                } else if ("channel".equals(widgets_type)) {// 功能导航
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_FUNC_BANNER, module));
                } else if ("bulletin".equals(widgets_type)) {// 跑马灯消息
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_BULLETIN, module));
                } else if ("title".equals(widgets_type)) {// 标题挂件
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_TITLE, module));
                } else if ("video".equals(widgets_type)) {// 视频挂件
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_VIDEO, module));
                } else if ("h5-multipic".equals(widgets_type)) {// 单列多图
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_MULTI_PIC, module));
                } else if ("cube".equals(widgets_type)) {// 魔方
                    final int type = module.getTemplateVariable().getLayout();
                    Log.v("acc22", "type==" + type);
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_CDATA_0 + type, module));
                } else if ("slide-show".equals(widgets_type)) {//单行多图
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_SLIDE_SHOW, module));
                } else if ("img-map".equals(widgets_type)) {//热图
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_HEAT_MAP, module));
                } else if ("goods-r1c3".equals(widgets_type)) {//一行三列商品
                    PlatformPageMultiItem platformPageMultiItem;
                    if (/*"goods-r1c3".equals(lastCmsType)*/id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C3, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_GOODS_R1C3;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C3_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("tabs".equals(widgets_type)) {//页签
                    PlatformPageMultiItem platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_TABS, module);
                    if (/*"tabs".equals(lastCmsType)*/id == module.getId()) {
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_TABS;
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("shop-r1cn".equals(widgets_type)) {//单行滚动店铺
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_ROLLING_SHOP, module));
                } else if ("shop-r1c2".equals(widgets_type)) {//矩形店铺
                    PlatformPageMultiItem platformPageMultiItem;
                    if (/*"shop-r1c2".equals(lastCmsType)*/id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.RECTANGLE_SHOP, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.RECTANGLE_SHOP;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.RECTANGLE_SHOP_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("shop-r1c1s".equals(widgets_type)) {//店铺列表
                    PlatformPageMultiItem platformPageMultiItem;
                    if (/*"shop-r1c1s".equals(lastCmsType)*/id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SHOP_LIST, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.SHOP_LIST;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SHOP_LIST_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("count-down".equals(widgets_type)) {//倒计时
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.COUNT_DOWN, module));
                } else if ("goods-r1cn".equals(widgets_type)) {//单行滚动商品
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_ROLLING_GOODS, module));
                } else if ("goods-r1c1b".equals(widgets_type)) {//单行大图
                    PlatformPageMultiItem platformPageMultiItem;
                    if (/*"goods-r1c1b".equals(lastCmsType)*/id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_LARGE, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.SINGLE_LARGE;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_LARGE_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("goods-r1c1s".equals(widgets_type)) {//单行小图
                    PlatformPageMultiItem platformPageMultiItem;
                    if (/*"goods-r1c1s".equals(lastCmsType)*/id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_SMALL, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.SINGLE_SMALL;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.SINGLE_SMALL_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("multi-coupons".equals(widgets_type)) {//优惠劵
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.ITEM_COUPON, module));
                } else if ("groupon".equals(widgets_type)) {//联盛团
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.LIAN_SHENG_GROUP, module));
                } else if ("goods".equals(widgets_type)) {//一行两列商品
                    PlatformPageMultiItem platformPageMultiItem;
                    if (/*"goods".equals(lastCmsType)*/id == module.getId()) {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C2, module);
                        platformPageMultiItem.setIsLastWidgets(true);
                        lastCmsTypeNum = CmsHomeAdapter.ITEM_GOODS_R1C2;
                    } else {
                        platformPageMultiItem = new PlatformPageMultiItem(CmsHomeAdapter.ITEM_GOODS_R1C2_FIX_NUM, module);
                        platformPageMultiItem.setIsLastWidgets(false);
                    }
                    multiItems.add(platformPageMultiItem);
                } else if ("seckill".equals(widgets_type)) {//秒杀
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SEC_KILL, module));
                } else if ("header".equals(widgets_type)) {//导航搜索
                    if (showChoice) {
                        tv_choice_title.setText(releasePageBean.getDisplayTitle());
                        searchTxt = module.getTemplateVariable().getSearchTxt();
                        tv_choice_search_hint.setText(searchTxt);
                    }
                } else if ("shop-single-carousel".equals(widgets_type)) {//店铺轮播
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.SHOP_BANNER, module));
                } else if ("spacing".equals(widgets_type)) {//辅助空白
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.BLANK_SPACE, module));
                } else if ("rich-text".equals(widgets_type)) {//富文本
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.RICH_TEXT, module));
                } /*else {
                    //默认
                    multiItems.add(new PlatformPageMultiItem(CmsHomeAdapter.DEFAULT_TYPE, module));
                }*/
            }
            if (lastCmsTypeNum == CmsHomeAdapter.ITEM_GOODS_R1C3 || lastCmsTypeNum == CmsHomeAdapter.ITEM_TABS
                    || lastCmsTypeNum == CmsHomeAdapter.RECTANGLE_SHOP || lastCmsTypeNum == CmsHomeAdapter.SHOP_LIST
                    || lastCmsTypeNum == CmsHomeAdapter.SINGLE_LARGE || lastCmsTypeNum == CmsHomeAdapter.SINGLE_SMALL
                    || lastCmsTypeNum == CmsHomeAdapter.ITEM_GOODS_R1C2) {

            } else {
                //当不是这些分页在最后一页，显示没有更多了。。
                /*mCmsHomeAdapter.setLoadMoreView(new YJGLoadMoreView());
                mCmsHomeAdapter.setOnLoadMoreListener(() -> {
                });*/
            }
        }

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

                View lastChildView = recyclerView.getLayoutManager().getChildAt(recyclerView.getLayoutManager().getChildCount() - 1);
                int lastChildBottom = lastChildView.getBottom();
                int recyclerBottom = recyclerView.getBottom() - recyclerView.getPaddingBottom();
                int lastPosition = recyclerView.getLayoutManager().getPosition(lastChildView);

                if (lastChildBottom == recyclerBottom && lastPosition == recyclerView.getLayoutManager().getItemCount() - 1) {
                    //滑动到底部,通知去加载
                    mCmsHomeAdapter.load(lastCmsTypeNum);
                }

                if (showChoice && ivReturnTop != null) {
                    ivReturnTop.setVisibility(totalDy > screenHeight ? View.VISIBLE : View.INVISIBLE);
                }

            }
        };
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
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        options.put("sessionId", sessionId);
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
     * 刷新数据
     */
    public void refreshWidgetsData() {
        getWidgetsInfo();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mCmsHomeAdapter != null) {
            mCmsHomeAdapter.stopVideo();
        }
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mCmsHomeAdapter != null) {
            mCmsHomeAdapter.stopVideo();
        }
    }

    public void stopVideo() {
        if (mCmsHomeAdapter != null) {
            mCmsHomeAdapter.stopVideo();
        }
    }

    //显示切换商圈气泡
    private void showShopPopover() {
        /*if (!isSupportVisible()) {
            return;
        }*/

        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_arrival_shop_bubble)
                .config(new QuickPopupConfig()
                        .outSideTouchable(true)
                        .withShowAnimation(SimpleAnimationUtils.getDefaultAlphaAnimation(true))
                        .withDismissAnimation(SimpleAnimationUtils.getDefaultAlphaAnimation(false))
                        .backgroundColor(getResources().getColor(R.color.color_transparent))
                        .withClick(R.id.ly_bubble, null, true)
                        .dismissOnOutSideTouch(true)
                        .gravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL)
                ).build();
        int ly_title_bar_y = tv_location.getBottom();
        int statusBarHeight = SizeUtil.getStatusBarHeight(getContext());
        quickPopup.showPopupWindow(0, ly_title_bar_y + statusBarHeight);

    }

    //显示切换商圈气泡
    private void showShopSupperMarktPopover() {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_arrival_shop_suppermart_bubble)
                .config(new QuickPopupConfig()
                        .outSideTouchable(true)
                        .withShowAnimation(SimpleAnimationUtils.getDefaultAlphaAnimation(true))
                        .withDismissAnimation(SimpleAnimationUtils.getDefaultAlphaAnimation(false))
                        .backgroundColor(getResources().getColor(R.color.color_transparent))
                        .withClick(R.id.ly_bubble, null, true)
                        .dismissOnOutSideTouch(true)
                        .gravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL)

                ).build();


        int ly_title_bar_y = tv_location.getBottom();
        int statusBarHeight = SizeUtil.getStatusBarHeight(getContext());
        quickPopup.showPopupWindow(0, ly_title_bar_y + statusBarHeight - 30);
        ImageView imageView = quickPopup.findViewById(R.id.supermarkt_close);
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                quickPopup.dismiss();
            }
        });
    }

    //显示更多商铺气泡
    private void showMoreShopPopover() {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_more_shop_bubble)
                .config(new QuickPopupConfig()
                        .outSideTouchable(true)
                        .withShowAnimation(SimpleAnimationUtils.getDefaultAlphaAnimation(true))
                        .withDismissAnimation(SimpleAnimationUtils.getDefaultAlphaAnimation(false))
                        .backgroundColor(getResources().getColor(R.color.color_transparent))
                        .withClick(R.id.ly_bubble, null, true)
                        .dismissOnOutSideTouch(true)
                        .gravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL)

                ).build();


        int ly_title_bar_y = tv_location.getBottom();
        int statusBarHeight = SizeUtil.getStatusBarHeight(getContext());
        quickPopup.showPopupWindow(0, ly_title_bar_y * 2 + statusBarHeight - 30);
        ImageView imageView = quickPopup.findViewById(R.id.supermarkt_close);
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                quickPopup.dismiss();
            }
        });
    }


    /**
     * 刷新进店页购物车
     *
     * @param event
     */
    @Subscribe
    public void refreshCart(RefreshCartInfo event) {
        /*if (shop_widgets_card != null) {
            shop_widgets_card.getShopcarInfo();
        }*/
        getShopcarInfo();
        if (iv_cart != null && iv_cart.getVisibility() == View.VISIBLE) {
            getCartCount();
        }
    }

    public String getShopId() {
        return shopId;
    }

    public int getOperateType() {
        return operateType;
    }


    public void setGuiProductList(GoodsSearchBean.ProductList productList) {
        //shop_widgets_card.addCartGuiGe(productList);
        getGuiGeMapDaoJiaId(productList);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //移除handler
        LocationManager.getInstance().removeHandler(this);
    }

    @Override
    public void onLocationManagerAddressChange() {
        getShopList();
        shopListPopup = null;
        if (tv_location != null) {
            tv_location.setText(ShareInfo.getInstance().getAddress());
        }
    }

    @Override
    public void onLocationManagerStart() {

    }

    @Override
    public void onLocationManagerFinish() {

    }
}
