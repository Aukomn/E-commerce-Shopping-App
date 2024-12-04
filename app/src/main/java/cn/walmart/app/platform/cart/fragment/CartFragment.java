package cn.walmart.app.platform.cart.fragment;


import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.amap.api.maps2d.model.LatLng;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.gyf.immersionbar.ImmersionBar;
import com.mcxtzhang.swipemenulib.SwipeMenuLayout;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.OnCheckedChanged;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.address.fragment.AddressEditFragment;
import cn.walmart.app.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.arrivalshop.fragment.ArrivalShopCmsFragment;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.HttpObserver;
import cn.walmart.app.base.network.HttpObserver2;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.Result2;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.cmsformat.CmsFormatFragment;
import cn.walmart.app.detail.GoodsDetailFragment;
import cn.walmart.app.event.AddressChangeSuccessEvent;
import cn.walmart.app.event.CartNumberEvent;
import cn.walmart.app.event.MainTabSelectEvent;
import cn.walmart.app.globalshop.GlobalShopFragment;
import cn.walmart.app.group.GroupFragment;
import cn.walmart.app.location.LocationManager;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.order.groupbuy.fragment.GroupBuyCheckoutFragment;
import cn.walmart.app.order.o2ohome.fragment.HomeCheckoutFragment;
import cn.walmart.app.order.platform.bean2.CartErrorBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.order.platform.fragment.PlatformCheckoutFragment;
import cn.walmart.app.order.platform.model.CartMode;
import cn.walmart.app.order.platform.model.Trade;
import cn.walmart.app.order.service.fragment.ServiceCheckoutFragment;
import cn.walmart.app.platform.MainFragment;
import cn.walmart.app.platform.cart.CartConstant;
import cn.walmart.app.platform.cart.bean.CartAdSourceItemBean;
import cn.walmart.app.platform.cart.bean.ItemDeliveryBean;
import cn.walmart.app.platform.cart.bean.ItemList;
import cn.walmart.app.platform.cart.bean.ItemNumList;
import cn.walmart.app.platform.cart.bean.NewCartBean;
import cn.walmart.app.platform.cart.bean.PlusVipBean;
import cn.walmart.app.platform.cart.model.CartListBean;
import cn.walmart.app.platform.dialog.DiscountDetailsDialog;
import cn.walmart.app.platform.dialog.SwitchYtaiDialog;
import cn.walmart.app.platform.improveorder.ImproveOrderFragment;
import cn.walmart.app.platform.search.fragment.classify.PromotionGoodsFragment;
import cn.walmart.app.platform.search.widget.CouponView;
import cn.walmart.app.platform.usercenter.fragment.BuyCouponListFragment;
import cn.walmart.app.popup.PromptCartWeightPopup;
import cn.walmart.app.popup.PromptNewPopup;
import cn.walmart.app.service.shopdetails.fragment.NewServiceShopDetailFragment;
import cn.walmart.app.utils.BigDecimalUtils;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.Constants;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.MoneyTextUtils;
import cn.walmart.app.utils.PriceTextUtil;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.SizeUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.utils.WidgetJumpHelper;
import cn.walmart.app.widget.business.BuyWidgetCart;
import cn.walmart.app.widget.drawable.CornerBorderDrawable;
import cn.walmart.app.widget.recyclerView.NoRecyclerView;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.timber.TimerWidget;
import cn.walmart.app.widget.view.CartEmptyView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.internal.functions.Functions;
import io.reactivex.plugins.RxJavaPlugins;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/23 23:44
 * @description : 主页 - 购物车 (容器子类 , 用于有父级容器添加使用 , 严禁直接跳转此类 , 跳转需要使用 CartContainerFragment)
 */
public class CartFragment extends BaseFragment implements LocationManager.LocationHandler {

    @BindView(R.id.iv_goback)
    View mGobackLy;
    @BindView(R.id.tv_title)
    TextView mTitleTV;
    @BindView(R.id.cb_edit)
    CheckBox mEditCB;
    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;
    @BindView(R.id.rv_goods_list)
    RecyclerView mGoodsListRV;

    @BindView(R.id.iv_all_choice_del)
    ImageView ivAllChoiceDel;
    @BindView(R.id.tv_all_choice_del)
    TextView tvAllChoiceDel;
    @BindView(R.id.tv_bot_all_del)
    TextView tvBotAllDel;
    @BindView(R.id.rl_bot_all_del)
    RelativeLayout rlBotAllDel;
    @BindView(R.id.tv_cart_coupon_title)
    TextView tv_cart_coupon_title;
    @BindView(R.id.ticket_type)
    TextView ticket_type;
    @BindView(R.id.tv_cart_locate)
    TextView tv_cart_locate;
    @BindView(R.id.iv_plus_icon)
    ImageView iv_plus_icon;
    @BindView(R.id.rl_plus_vip_view)
    RelativeLayout rl_plus_vip_view;
    @BindView(R.id.fl_close_vip)
    RelativeLayout fl_close_vip;
    @BindView(R.id.tv_open_plus_vip)
    TextView tv_open_plus_vip;
    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;
    @BindView(R.id.bottom_view)
    RelativeLayout bottom_view;
    @BindView(R.id.ticket_rl)
    RelativeLayout ticket_rl;
    @BindView(R.id.discount_money)
    TextView discount_money;
    //优惠明细
    @BindView(R.id.pay_detail)
    TextView pay_detail;
    @BindView(R.id.tv_invalid)
    TextView tv_invalid;
    @BindView(R.id.rl_invalid)
    RelativeLayout rl_invalid;
    @BindView(R.id.ll_cart_no_more)
    LinearLayout llCartNoMore;

    // 记录选中的商品
    Set<String> checkedList = new LinkedHashSet<>();
    // 记录非选中的商品
    Set<String> unCheckedList = new LinkedHashSet<>();
    @BindView(R.id.rv_list_one)
    NoRecyclerView rvListOne;
    @BindView(R.id.empty_rl)
    RelativeLayout empty_rl;
    //失效商品
    @BindView(R.id.rv_list_invalid_product)
    NoRecyclerView rvListInvalidProduct;
    @BindView(R.id.total_price)
    TextView totalPrice;
    @BindView(R.id.buy_coupon_cart)
    TextView buy_coupon_cart;
    @BindView(R.id.go_pay)
    TextView goPay;
    @BindView(R.id.scroll)
    NestedScrollView scroll;
    @BindView(R.id.ll_cart_locate)
    RelativeLayout ll_cart_locate;
    //清空
    @BindView(R.id.btn_invalid_delete)
    TextView btn_invalid_delete;

    private CartShopItemAdapter mShopItemAdapter;   // 购物车最外层适配器
    private boolean showBack;
    private int outOfCompassFirstPosition = 0;  // 不在配送范围商品 - 首位位置
    private int expireGrouponFirstPosition = 0;  // 联盛团过期商品 - 首位位置
    private boolean outOfCompassIsFold = false; // 不在配送范围商品 - 是否折叠状态
    private boolean expireGrouponIsFold = false; // 联盛团过期商品 - 是否折叠状态

    private boolean isDelChecked = false; // 是否选中删除的全选
    private boolean isToLogin = false; // 兼容一下从登录页返回的情况
    private boolean isCouponGoods;//券商品
    String TAG = "购物车";
    private DiscountDetailsDialog discountDetailsDialog;

    /**
     * 容器子类 , 用于有父级容器添加使用 , 严禁直接跳转此类 , 跳转需要使用 CartContainerFragment
     */
    public static CartFragment newInstance() {
        CartFragment fragment = new CartFragment();
        return fragment;
    }

    public static CartFragment newInstance(boolean showBack) {
        Bundle args = new Bundle();
        args.putBoolean("SHOWBACK", showBack);
        CartFragment fragment = new CartFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showBack = getArguments() != null && getArguments().getBoolean("SHOWBACK");
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_cart;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        LocationManager.getInstance().addLocationHandler(this);
        mRefreshLy.setEnableRefresh(true);
        EventBus.getDefault().register(this);
        mRefreshLy.setOnRefreshListener(refreshLayout -> {
            getShopcarInfo();
        });
        mGobackLy.setVisibility(showBack ? View.VISIBLE : View.GONE);
//        firstItemAdapter = new FirstItemAdapter(mList);
        bindEmptyView();
        rvListOne.setNestedScrollingEnabled(false);
        rvListOne.setHasFixedSize(true);
//      rvListOne.setNestedScrollView(scroll);
//        mShopItemAdapter = new CartShopItemAdapter(null);
//        mShopItemAdapter.setHeaderFooterEmpty(false, false);

//        mGoodsListRV.setLayoutManager(new LinearLayoutManager(getContext()));
//        mGoodsListRV.setAdapter(mShopItemAdapter);
//        View view = new View(getContext());
//        view.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, DensityUtils.dip2px(getContext(), 10)));
//        mShopItemAdapter.addFooterView(view);
        cb_item_choice.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean check) {

            }
        });
        cb_item_choice.setChecked(false);

        // 编辑 - 底部全选
        cb_item_choice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                doChoiceAll(-1, cb_item_choice.isChecked());
//                isDelChecked = !isDelChecked;
//                if (isDelChecked) {
//                    ivAllChoiceDel.setImageResource(R.mipmap.checked_icon);
//                } else {
//                    ivAllChoiceDel.setImageResource(R.mipmap.uncheck_icon);
//                }

            }
        });
        RxJavaPlugins.setErrorHandler(Functions.emptyConsumer());
//
//        String text = "9.9元购30元省钱包，无门槛抵现金使用";
//        SpannableString spannableString = new SpannableString(text);
//        int start99 = text.indexOf("9.9元");
//        int end99 = start99 + "9.9元".length();
//        spannableString.setSpan(new ForegroundColorSpan(Color.RED), start99, end99, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
//        int start30 = text.indexOf("30元");
//        int end30 = start30 + "30元".length();
//        spannableString.setSpan(new ForegroundColorSpan(Color.RED), start30, end30, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
//        tv_cart_coupon_title.setText(spannableString);

//        getDistributionAddress();
//        getAdSource();
    }

    private void isNoCart() {
        if (cartBean != null) {
            if (cartBean.getCartSummary() != null && cartBean.getCartSummary().getTotalNum() != 0) {
//                ll_cart_locate 定位
//                rv_list_one商品列表
//                bottom_view底部全选 价格
//                ll_cart_locate.setVisibility(View.VISIBLE);
//                bindEmptyView();
                bottom_view.setVisibility(View.VISIBLE);
                return;
            } else {
//                ll_cart_locate.setVisibility(View.GONE);
                bottom_view.setVisibility(View.GONE);
            }
        } else {
//                ll_cart_locate.setVisibility(View.GONE);

            bottom_view.setVisibility(View.GONE);
        }

    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ll_cart_locate)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f6f7fb)
                .init();
        tv_cart_locate.setText(ShareInfo.getInstance().getAddress());
        if (!AccountHelper.getInstance().isLogin() && !isToLogin) {
            AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
                //getShopcarInfo();
                getAdFirst();
            });
        } else {
            //getShopcarInfo();
            getAdFirst();
            isToLogin = false;
        }
    }

    @OnClick({R.id.iv_goback, R.id.tv_bot_all_del, R.id.ll_cart_locate, R.id.buy_coupon_cart, R.id.go_pay, R.id.btn_invalid_delete, R.id.cb_edit, R.id.pay_detail})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                Fragment parentFragment = getParentFragment();
                if (parentFragment instanceof SupportFragment) {
                    ((SupportFragment) getParentFragment()).pop();
                } else {
                    pop();
                }
                break;
            case R.id.cb_edit:
                // 编辑 - 底部删除
                new PromptNewPopup(getContext())
                        .setContent("确定删除该商品？")
                        .setLeftText("取消")
                        .setRightText("删除")
                        .withRightClick(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                doDeleteAll();
                            }
                        })
                        .showPopupWindow();
                break;
            case R.id.ll_cart_locate:
                ((SupportFragment) getParentFragment()).start(new ShopAddressSelectFragment());
                break;
            case R.id.btn_invalid_delete:
                //清空失效商品

                List<ItemList> itemList = new ArrayList<>();
                new PromptNewPopup(getContext())
                        .setContent("确定清空所有失效商品")
                        .setLeftText("取消")
                        .setRightText("清空")
                        .withRightClick(new View.OnClickListener() {
                            @SuppressLint("CheckResult")
                            @Override
                            public void onClick(View v) {
                                if (invalidProductItemAdapter != null && invalidProductItemAdapter.getData() != null) {
                                    for (int i = 0; i < invalidProductItemAdapter.getData().size(); i++) {
                                        ItemList item = new ItemList(invalidProductItemAdapter.getData().get(i).getItemId() + "");
                                        itemList.add(item);
                                    }

                                    Map<String, Object> options = new HashMap<>();
                                    options.put("activityPlatform", 1);
                                    options.put("businessType", 1);
                                    options.put("positioner", ShareInfo.getInstance().getPositioner());
                                    options.put("itemIdList", itemList);
                                    RetrofitClient.getInstance()
                                            .getNewApiService()
                                            .deleteItemUpdate(options)
                                            .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                                            .observeOn(AndroidSchedulers.mainThread())
                                            .subscribeOn(Schedulers.io())
                                            .subscribe(o -> {
                                                DialogUtil.dismissYJGLoadingDialog();
                                                // 刷新购物车列表
                                                getShopcarInfo();
                                            }, throwable -> {
                                                DialogUtil.dismissYJGLoadingDialog();
                                                getShopcarInfo();
                                                ToastUtil.alertCenter(getContext(), throwable.getMessage());
                                                // 修改失败重置数据
                                            });
                                }
                            }
                        })
                        .showPopupWindow();


                break;
            case R.id.go_pay:
                try {
                    //todo 跳转到结算
                    if (null == ShareInfo.getInstance().getAddressInfo()) {
                        notLocationDialog();
                    } else {
                        checkStore();
                    }
                } catch (NullPointerException |
                         IndexOutOfBoundsException e) {
                    e.printStackTrace();
                    Toast.makeText(_mActivity, "结算失败，数据缺少", Toast.LENGTH_SHORT).show();
                }

                break;
            case R.id.buy_coupon_cart:

                ((SupportFragment) getParentFragment()).start(new BuyCouponListFragment());
                break;
            case R.id.pay_detail:
                if (cartBean != null && cartBean.getCartSummary() != null) {
                    showDiscountDetailsDialog(cartBean.getCartSummary());
//                ((SupportFragment) getParentFragment()).start(new BuyCouponListFragment());
                }
                break;
        }
    }


    /**
     * 获取结算页数据 看是否超重
     */
    @SuppressLint("CheckResult")
    private void checkStore() {
        DialogUtil.showYJGLoadingDialog(getContext());
        String positioner = ShareInfo.getInstance().getPositioner();
        Map<String, String> options = new HashMap<>();
        options.put("positioner", positioner);
        options.put("businessType", "1");
        options.put("activityPlatform", "1");
        LatLng latLng = ShareInfo.getInstance().getLatLng();// 当前位置
        if (latLng != null) {
            options.put("longitude", "" + latLng.longitude);
            options.put("latitude", "" + latLng.latitude);
        } else {
            options.put("longitude", "0");
            options.put("latitude", "0");
        }
        String userAddressId = ShareInfo.getInstance().getAddressId();
        options.put("userAddressId", userAddressId);
        Log.i("结算单", "start");
        HttpObserver2<String> HttpObserver2 = new HttpObserver2<String>(_mActivity) {
            @Override
            public void onSuccess(String result) {
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("购物车", "onSuccess==");
                DialogUtil.dismissYJGLoadingDialog();
                WalmartCheckoutBean bean = JSONObject.parseObject(result, WalmartCheckoutBean.class);
                ((SupportFragment) getParentFragment()).start(HomeCheckoutFragment.newInstance(bean));
            }


            @Override
            public void onFailure(String code, String message, String data) {
                super.onFailure(code, message, data);
                DialogUtil.dismissYJGLoadingDialog();
                Log.v("购物车", "message==" + message);
                switch (code) {
                    case "130190":
                        notLocationDialog();
                        break;
                    case "130213":
                        //您购买的商品价格发生了变化，请重新确认
                        confirmCancelCatDialog(message);
                        break;
                    case "130308":
                        List<CartErrorBean> bean = JSONArray.parseArray(data, CartErrorBean.class);
                        if (bean != null && bean.size() > 0) {

                            if (bean.get(0).getCanSubmit() != 1) {
                                //超重
                                if (bean.size() == 1 && bean.get(0).getGroupList() != null) {
                                    //单业态订单商品总重：30.99kg，已超过20.99kg
                                    //请调整购物车
                                    if (bean.get(0).getOverWeight() == 1) {
                                        List<CartErrorBean.GroupListBean> groupListBean = bean.get(0).getGroupList();

                                        if (bean.get(0).getGroupList().size() == 1) {
//                                            availableGrossWeight": 0, // 重量限制， 非全球购时有值，全球购为 null
                                            //   "subGrossWeight": 0, // 汇总的商品重量
                                            //"overGrossWeight": 0, // 超过的重量
                                            confirmOwenWeightDialog("超重提示", "订单商品总重：" +
                                                    groupListBean.get(0).getSubGrossWeight() + "kg，已超过" + groupListBean.get(0).getOverGrossWeight() + "kg\n" +
                                                    "请调整购物车"
                                            );
                                        } else {
                                            try {
//                                                StringBuffer stringBuffer = new StringBuffer();
                                                String name1 = "", content1 = "", name2 = "", content2 = "", name3 = "", content3 = "";
                                                for (int i = 0; i < groupListBean.size(); i++) {
                                                    if (groupListBean.get(i).getGroup().equals("极速达")) {
                                                        name1 = groupListBean.get(i).getGroup();
                                                        content1 = "单笔订单可配送总重：" + groupListBean.get(i).getSubGrossWeight() + "kg，已超" + groupListBean.get(0).getOverGrossWeight() + "kg";
//                                                        stringBuffer.append(groupListBean.get(i).getGroup()
//                                                                + "单笔订单可配送总重：" + groupListBean.get(i).getSubGrossWeight() + "kg，已超" + groupListBean.get(0).getOverGrossWeight() + "kg\n");
                                                    } else if (groupListBean.get(i).getGroup().equals("准时达")) {
                                                        name2 = groupListBean.get(i).getGroup();
                                                        content2 = "单笔订单可配送总重：" + groupListBean.get(i).getSubGrossWeight() + "kg，已超" + groupListBean.get(0).getOverGrossWeight() + "kg";
//                                                        stringBuffer.append(groupListBean.get(i).getGroup() + " 单笔订单可配送总重：" + groupListBean.get(i).getSubGrossWeight() + "kg，已超" + groupListBean.get(0).getOverGrossWeight() + "kg\n");
                                                    } else {
                                                        name3 = groupListBean.get(i).getGroup();
                                                        content3 = "单笔订单可配送冷藏/冷冻重量：" + groupListBean.get(i).getSubGrossWeight() + "kg，已超" + groupListBean.get(0).getOverGrossWeight() + "kg";
//                                                        stringBuffer.append(groupListBean.get(i).getGroup() + " 单笔订单可配送冷藏/冷冻重量：" + groupListBean.get(i).getSubGrossWeight() + "kg，已超" + groupListBean.get(0).getOverGrossWeight() + "kg\n");
                                                    }
                                                }
                                                confirmOwenWeightDialogOder(name1, content1, name2, content2, name3, content3);
                                            } catch (NullPointerException |
                                                     IndexOutOfBoundsException e) {
                                                e.printStackTrace();
                                            }
                                        }
                                    }
                                }


                            }

                        } else {
                            confirmCancelCatDialog(message);

                        }
                        break;
                    default:
                        confirmCancelCatDialog(message);
                        break;
                }


            }
        };
        //设置网络请求错误不提示toast
        HttpObserver2.setToastErro(false);
        RetrofitClient.getInstance().getNewApiService()
                .initordernew(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(HttpObserver2);
//        HttpObserver<CheckoutBean> httpObserver =
        //设置网络请求错误不提示toast
//        RetrofitClient.getInstance().getNewApiService()
//                .initordernew(options)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//
//                .subscribe(result -> {
//                    Log.i("购物车", "result code="+result.getErrorcode());
//                    Log.i("购物车", "result code="+result.getMsg());
//                    Log.i("购物车", "result code="+result.getData());
//                    DialogUtil.dismissYJGLoadingDialog();
//                    if (result.getErrorcode() == 0) {
//                        WalmartCheckoutBean bean = JSONObject.parseObject(result.getData(), WalmartCheckoutBean.class);
////                        if (bean.getOrderWeight() == 1) {
////                            //超重
////                            confirmOwenWeightDialog((bean.getChannelCode().
////                                    equals("1003")) ? 1 : 0, "超重提示", "订单商品总重：30.99kg，已超过20.99kg\n" +
////                                    "请调整购物车");
////                            return;
////                        }
//
//                        ((SupportFragment) getParentFragment()).start(HomeCheckoutFragment.newInstance(bean));
//                    } else if (result.getErrorcode() == 130190) {
//                        //没有收货地址，提示用户新增收货地址]
//                        Toast.makeText(_mActivity, "没有收货地址，提示用户新增收货地址", Toast.LENGTH_SHORT).show();
//                        notLocationDialog();
//                    } else if (result.getErrorcode() == 130213) {
//
//                        //您购买的商品价格发生了变化，请重新确认
//                        confirmCancelCatDialog(result.getMsg());
//
//                    } else if (result.getErrorcode() == 130308) {
//                        List<CartErrorBean> bean = JSONArray.parseArray(result.getData(), CartErrorBean.class);
//                        if (bean != null && bean.size() > 0) {
//
//                            if (bean.get(0).getCanSubmit() != 1) {
//                                //超重
//                                if (bean.size() == 1 && bean.get(0).getGroupList() != null) {
//                                    //单业态订单商品总重：30.99kg，已超过20.99kg
//                                    //请调整购物车
//                                    if (bean.get(0).getOverWeight() == 1) {
//                                        List<CartErrorBean.GroupListBean> groupListBean = bean.get(0).getGroupList();
//
//                                        if (bean.get(0).getGroupList().size() == 1) {
////                                            availableGrossWeight": 0, // 重量限制， 非全球购时有值，全球购为 null
//                                            //   "subGrossWeight": 0, // 汇总的商品重量
//                                            //"overGrossWeight": 0, // 超过的重量
//                                            confirmOwenWeightDialog("超重提示", "订单商品总重：" +
//                                                    groupListBean.get(0).getSubGrossWeight() + "kg，已超过" + groupListBean.get(0).getOverGrossWeight() + "kg\n" +
//                                                    "请调整购物车"
//                                            );
//                                        } else {
//                                            try {
//                                                StringBuffer stringBuffer = new StringBuffer();
//                                                for (int i = 0; i < groupListBean.size(); i++) {
//                                                    if (groupListBean.get(i).getGroup().equals("极速达")) {
//                                                        stringBuffer.append(groupListBean.get(i).getGroup() + " 单笔订单可配送总重：" + groupListBean.get(i).getSubGrossWeight() + "kg，已超" + groupListBean.get(0).getOverGrossWeight() + "kg\n");
//                                                    } else if (groupListBean.get(i).getGroup().equals("准时达")) {
//                                                        stringBuffer.append(groupListBean.get(i).getGroup() + " 单笔订单可配送总重：" + groupListBean.get(i).getSubGrossWeight() + "kg，已超" + groupListBean.get(0).getOverGrossWeight() + "kg\n");
//                                                    } else {
//                                                        stringBuffer.append(groupListBean.get(i).getGroup() + " 单笔订单可配送冷藏/冷冻重量：" + groupListBean.get(i).getSubGrossWeight() + "kg，已超" + groupListBean.get(0).getOverGrossWeight() + "kg\n");
//                                                    }
//                                                }
//                                                confirmOwenWeightDialog("超重提示", stringBuffer.toString() + "请调整购物车");
//                                            } catch (NullPointerException |
//                                                     IndexOutOfBoundsException e) {
//                                                e.printStackTrace();
//                                            }
//                                        }
//                                    }
//                                }
//
//
//                            }
//                        }
//                    } else {
////                        confirmCancelCatDialog(result.getMsg());
//
//                    }
//                    Log.v(TAG, "checkoutBean==" + JSONObject.toJSONString(result.getData()));
//
////                    Log.e(TAG, result.toString());
//                }, throwable -> {
//                    DialogUtil.dismissYJGLoadingDialog();
////                    Log.v(TAG, "checkoutBean==" + JSONObject.toJSONString(result.getData()));
////                    ToastUtil.alert(_mActivity, throwable.getMessage());
//                    Timber.e(throwable, throwable.getMessage());
//                });
        Log.i("结算单", "end");
    }

    private void getDistributionAddress() {
        Map<String, Object> options = new HashMap<>();
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }
//        RetrofitClient.getInstance().getNewApiService()
//                .getDistributionAddress(options)
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    hideLoading();
//                    List<AddressListItem> addressList = result.getData();
//                    if (addressList != null && !addressList.isEmpty()) {
//                        AddressListItem addressItem = addressList.get(0);
//                        String detail = "";
//                        if (addressItem.getDetailAddress() != null) {
//                            String[] arrs = addressItem.getDetailAddress().split(" ");
//                            if (arrs != null && arrs.length >= 3) {
//                                detail = arrs[1] + arrs[2];
//                            }
//                        }
        //附近有收货地址，需要改变位置
        ShareInfo info = ShareInfo.getInstance();
//                        LocationAddressInfo addressInfo = new LocationAddressInfo();
//                        addressInfo.address = info.getAddress();
//                        addressInfo.latLng = new LatLng(addressItem.getLatitude(), addressItem.getLongitude());
//                        addressInfo.error = LocationManager.ERROR_NOT;
//                        addressInfo.areaCode = addressItem.getRegionCode();
//                        info.setLocationAddressInfo(ShareInfo.getInstance().getAddressInfo());


        Log.d("购物车页面，定位数据", info.getAddress());
//                    } else {
//                        tv_cart_locate.setText(ShareInfo.getInstance().getAddress());
//                        Log.d("购物车页面，定位数据", ShareInfo.getInstance().getAddress());
//                    }

//                }, throwable -> {
//                    hideLoading();
//
//                    Timber.e(throwable, throwable.getMessage());
//                });

    }

    List<CartAdSourceItemBean> cartAdSourceList = new ArrayList<>();
    boolean isShowPlusView = true;

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onAddressChangeSuccess(AddressChangeSuccessEvent event) {
        switch (event.getType()) {
            case AddressChangeSuccessEvent.TYPE_CHANGE_SUCCESS:
                //修改地址成功
                Log.v("购物车", "接收修改地址成功");
                getShopcarInfo();
                break;
        }
    }

    private void getAdSource() {
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .getCartAdSourceCart("SHOPPING_CART_PAGE", "cart_list_0,cart_list_1,cart_list_2,cart_list_5,ShiliOldStreetPlus", "3")
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    if (result == null || result.getData() == null) {
//                        getShopcarInfo();
//                        return;
//                    }
//                    List<CartAdSourceBean.Cart_list_1> cart_list_1 = result.getData().getCart_list_1();
//                    List<CartAdSourceBean.Cart_list_0> cart_list_0 = result.getData().getCart_list_0();
//                    List<CartAdSourceBean.Cart_list_2> cart_list_2 = result.getData().getCart_list_2();
//                    List<CartAdSourceBean.Cart_list_5> cart_list_5 = result.getData().getCart_list_5();
//
//                    if (cart_list_1 != null && cart_list_1.size() > 0) {
//                        CartAdSourceItemBean cartAdSourceItemBean = new CartAdSourceItemBean();
//                        cartAdSourceItemBean.setChannelType(1);
//                        cartAdSourceItemBean.setDescriptionContent(cart_list_1.get(0).getContent());
//                        if (cart_list_1.size() == 2) {
//                            cartAdSourceItemBean.setOperationContent(cart_list_1.get(1).getContent());
//                            cartAdSourceItemBean.setLinkUrl(cart_list_1.get(1).getLinkUrl());
//                        }
//                        cartAdSourceList.add(cartAdSourceItemBean);
//                    }
//
//                    if (cart_list_0 != null && cart_list_0.size() > 0) {
//                        CartAdSourceItemBean cartAdSourceItemBean = new CartAdSourceItemBean();
//                        cartAdSourceItemBean.setChannelType(0);
//                        cartAdSourceItemBean.setDescriptionContent(cart_list_0.get(0).getContent());
//                        if (cart_list_0.size() == 2) {
//                            cartAdSourceItemBean.setOperationContent(cart_list_0.get(1).getContent());
//                            cartAdSourceItemBean.setLinkUrl(cart_list_0.get(1).getLinkUrl());
//                        }
//                        cartAdSourceList.add(cartAdSourceItemBean);
//                    }
//
//                    if (cart_list_2 != null && cart_list_2.size() > 0) {
//                        CartAdSourceItemBean cartAdSourceItemBean = new CartAdSourceItemBean();
//                        cartAdSourceItemBean.setChannelType(2);
//                        cartAdSourceItemBean.setDescriptionContent(cart_list_2.get(0).getContent());
//                        if (cart_list_2.size() == 2) {
//                            cartAdSourceItemBean.setOperationContent(cart_list_2.get(1).getContent());
//                            cartAdSourceItemBean.setLinkUrl(cart_list_2.get(1).getLinkUrl());
//                        }
//                        cartAdSourceList.add(cartAdSourceItemBean);
//                    }
//
//                    if (cart_list_5 != null && cart_list_5.size() > 0) {
//                        CartAdSourceItemBean cartAdSourceItemBean = new CartAdSourceItemBean();
//                        cartAdSourceItemBean.setChannelType(5);
//                        cartAdSourceItemBean.setDescriptionContent(cart_list_5.get(0).getContent());
//                        if (cart_list_5.size() == 2) {
//                            cartAdSourceItemBean.setOperationContent(cart_list_5.get(1).getContent());
//                            cartAdSourceItemBean.setLinkUrl(cart_list_5.get(1).getLinkUrl());
//                        }
//                        cartAdSourceList.add(cartAdSourceItemBean);
//                    }
//        bindEmptyView();

//                    List<CartAdSourceBean.ShiliOldStreetPlus> ShiliOldStreetPlus = result.getData().getShiliOldStreetPlus();
//                    if (ShiliOldStreetPlus != null && ShiliOldStreetPlus.size() > 0) {
//                        if (isShowPlusView) {
//                            getMemberInfo();
//                        }
//                        String imageUrl = ShiliOldStreetPlus.get(0).getImageUrl();
//                        Glide.with(getContext()).load(imageUrl).into(iv_plus_icon);
//                        fl_close_vip.setOnClickListener(new View.OnClickListener() {
//                            @Override
//                            public void onClick(View view) {
//                                isShowPlusView = false;
//                                rl_plus_vip_view.setVisibility(View.GONE);
//                            }
//                        });
//                        tv_open_plus_vip.setOnClickListener(new View.OnClickListener() {
//                            @Override
//                            public void onClick(View view) {
//                                ((SupportFragment) getParentFragment()).start(new OpenSuperVipFragment());
//                            }
//                        });
//                    }
//                }, throwable -> {
//                    getShopcarInfo();
//                    Timber.e(throwable.getMessage());
//                });
    }

    private void getMemberInfo() {
        Map<String, Object> options = new HashMap<>();
        String mobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("mobile", mobile);
        options.put("upgradeType", 3);
        RetrofitClient.getInstance().getNewApiService()
                .getMemberInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    boolean isPlus = false;
                    if (result != null && result.getData() != null) {
                        List<PlusVipBean.Tags> tags = result.getData().getTags();
                        if (tags != null && tags.size() > 0) {
                            for (PlusVipBean.Tags tagItem : tags) {
                                List<PlusVipBean.CustTag> custTag = tagItem.getCustTag();
                                if (custTag != null && custTag.size() > 0) {
                                    for (PlusVipBean.CustTag custItem : custTag) {
                                        String key = custItem.getKey();
                                        if ("SVIP".equals(key)) {
                                            isPlus = true;
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (!isPlus) {
                        rl_plus_vip_view.setVisibility(View.VISIBLE);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });

    }

    @OnCheckedChanged({R.id.cb_edit})
    void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        switch (buttonView.getId()) {
            case R.id.cb_edit: // 右上角 - 编辑 | 完成
//                if (isChecked) {
//                    boolean isAll = true;
//                    List<CartListBean.MerchantList> mList = mShopItemAdapter.getData();
//                    for (CartListBean.MerchantList mBean : mList) {
//                        if (!mBean.isFailure()) {
//                            List<CartListBean.ProductGroups> pgList = mBean.getProductGroups();
//                            for (CartListBean.ProductGroups pgBean : pgList) {
//                                List<CartListBean.ProductList> productList = pgBean.getProductList();
//                                for (CartListBean.ProductList product : productList) {
//                                    if (!product.isChecked()) {
//                                        isAll = false;
//                                        break;
//                                    }
//                                }
//                            }
//                        }
//                    }
//                    if (isAll) {
//                        if (!isDelChecked) {
//                            isDelChecked = isAll;
//                        }
//                    } else {
//                        if (isDelChecked) {
//                            isDelChecked = isAll;
//                        }
//                    }
//                    if (isDelChecked) {
//                        ivAllChoiceDel.setImageResource(R.mipmap.checked_icon);
//                    } else {
//                        ivAllChoiceDel.setImageResource(R.mipmap.uncheck_icon);
//                    }
//                }
//
//                mEditCB.setText(isChecked ? "完成" : "编辑");
//                rlBotAllDel.setVisibility(isChecked ? View.VISIBLE : View.GONE);
//                mShopItemAdapter.notifyDataSetChanged();
                break;
        }
    }

    /**
     * 编辑 - 底部删除 (删除全部选中商品)
     */
    public void doDeleteAll() {
        List<ItemList> itemList = new ArrayList<>();

        for (int i = 0; i < checkedList.size(); i++) {
            ItemList item = new ItemList(checkedList.toArray()[i] + "");
            itemList.add(item);
        }

        Map<String, Object> options = new HashMap<>();
//            options.put("areaCode", ShareInfo.getInstance().getAreaCode());
//            options.put("platformId", "3");
        options.put("activityPlatform", 1);
        options.put("businessType", 1);
//            options.put("positioner", ShareInfo.getInstance().getPositioner());
        options.put("positioner", ShareInfo.getInstance().getPositioner());
        options.put("itemIdList", itemList);

//            options.put("checkedItemIds", checkedList);
//            options.put("unCheckedItemIds", unCheckedList);
        RetrofitClient.getInstance()
                .getNewApiService()
                .deleteItemUpdate(options)
                .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(o -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    // 刷新购物车列表
                    getShopcarInfo();
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                    // 修改失败重置数据
                });
//        List<CartListBean.MerchantList> mList = mShopItemAdapter.getData();
//        ArrayList<String> itemIds = new ArrayList<>();
//        String itemIdsString = "";
//        for (CartListBean.MerchantList mBean : mList) {
//            if (!mBean.isFailure()) {
//                List<CartListBean.ProductGroups> pgList = mBean.getProductGroups();
//                for (CartListBean.ProductGroups pgBean : pgList) {
//                    List<CartListBean.ProductList> productList = pgBean.getProductList();
//                    for (CartListBean.ProductList goodsVO : productList) {
//                        if (goodsVO.isChecked()) {
//                            itemIds.add(goodsVO.getItemId());
//                        }
//                    }
//                }
//            }
//        }
//        itemIdsString = TextUtils.join(",", itemIds);
        // 删除商品
//        deleteGoodsItem(true, itemIdsString);
    }

    private List<ItemList> getItemList(int index) {
        List<ItemList> itemList = new ArrayList<>();
        if (mList == null || mList.size() <= 0) {
            return itemList;
        }
        if (index < 0) {
            try {
                for (int h = 0; h < mList.size(); h++) {
                    List<NewCartBean.CartStoreListBean.CartStoreHermesListBean> hermesListBeans = mList.get(h).getCartStoreHermesList();
                    if (hermesListBeans == null || hermesListBeans.size() <= 0) {
                        return itemList;
                    }
                    for (int i = 0; i < hermesListBeans.size(); i++) {
                        if (null != hermesListBeans.get(i).getItemList()) {
                            for (int k = 0; k < hermesListBeans.get(i).getItemList().size(); k++) {

                                itemList.add(new ItemList(hermesListBeans.get(i).getItemList().get(k).getItemId()));

                            }
                        }
                    }
                }

            } catch (NullPointerException | IndexOutOfBoundsException e) {
                e.printStackTrace();
                return itemList;
            }
        } else {
            try {
                List<NewCartBean.CartStoreListBean.CartStoreHermesListBean> hermesListBeans = mList.get(index).getCartStoreHermesList();
                if (hermesListBeans == null || hermesListBeans.size() <= 0) {
                    return itemList;
                }
                for (int i = 0; i < hermesListBeans.size(); i++) {
                    if (null != hermesListBeans.get(i).getItemList()) {
                        for (int k = 0; k < hermesListBeans.get(i).getItemList().size(); k++) {

                            itemList.add(new ItemList(hermesListBeans.get(i).getItemList().get(k).getItemId()));

                        }
                    }
                }
            } catch (NullPointerException | IndexOutOfBoundsException e) {
                e.printStackTrace();
                return itemList;
            }
        }
        return itemList;
    }

    /**
     * 编辑 - 全选 | 反选
     * isALL-1底部全选, 其余子项全选
     */
    @SuppressLint("CheckResult")
    public void doChoiceAll(int isALL, boolean check) {
        Log.e("编辑 - 全选 | 反选", "isDelChecked" + isDelChecked);
        DialogUtil.showYJGLoadingDialog(getContext());


//        for (int i = 0; i < checkedList.size(); i++) {
//            ItemList item = new ItemList(checkedList.toArray()[i] + "");
//            itemList.add(item);
//        }
//        for (int i = 0; i < unCheckedList.size(); i++) {
//            ItemList item = new ItemList(unCheckedList.toArray()[i] + "");
//            unitemList.add(item);
//        }
        Map<String, Object> options = new HashMap<>();
//            options.put("areaCode", ShareInfo.getInstance().getAreaCode());
//            options.put("platformId", "3");
        options.put("activityPlatform", 1);
        options.put("checked", check ? 1 : 0);
        options.put("businessType", 1);
//            options.put("positioner", ShareInfo.getInstance().getPositioner());
        options.put("positioner", ShareInfo.getInstance().getPositioner());
        options.put("itemIdList", getItemList(isALL));

//            options.put("checkedItemIds", checkedList);
//            options.put("unCheckedItemIds", unCheckedList);
        RetrofitClient.getInstance()
                .getNewApiService()
                .editItemCheckUpdate(options)
                .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(o -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    // 刷新购物车列表
                    getShopcarInfo();
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());

                });
//        // 记录选中的商品
//        Set<String> checkedList = new LinkedHashSet<>();
//        // 记录非选中的商品
//        Set<String> unCheckedList = new LinkedHashSet<>();
//
//        List<CartListBean.MerchantList> mList = mShopItemAdapter.getData();
//        for (CartListBean.MerchantList mBean : mList) {
//            if (!mBean.isFailure()) {
//                List<CartListBean.ProductGroups> pgList = mBean.getProductGroups();
//                for (CartListBean.ProductGroups pgBean : pgList) {
//                    List<CartListBean.ProductList> productList = pgBean.getProductList();
//                    for (CartListBean.ProductList product : productList) {
//                        if (isDelChecked) {
//                            checkedList.add(product.getItemId());
//                        } else {
//                            unCheckedList.add(product.getItemId());
//                        }
//                    }
//                }
//            }
//        }
//
//        // 调用选中/未选接口
//        Map<String, Object> options = new HashMap<>();
//        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
//        options.put("platformId", "3");
//        options.put("checkedItemIds", checkedList);
//        options.put("unCheckedItemIds", unCheckedList);
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .editItemCheck(options)
//                .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribeOn(Schedulers.io())
//                .subscribe(o -> {
//                    DialogUtil.dismissYJGLoadingDialog();
//                    // 刷新购物车列表
//                    getShopcarInfo();
//                }, throwable -> {
//                    DialogUtil.dismissYJGLoadingDialog();
//                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
//                    // 修改失败重置数据
//                    mShopItemAdapter.notifyDataSetChanged();
//                });
    }

    /**
     * 验证库存是否足够
     */
    @SuppressLint("CheckResult")
    private void getSettlementWithCheckStore(CartListBean.MerchantList
                                                     mBean) {
        DialogUtil.showYJGLoadingDialog(getContext());

        List<CartListBean.ProductGroups> pgList = mBean.getProductGroups();
        ArrayList<String> itemIds = new ArrayList<>();
        for (CartListBean.ProductGroups pgBean : pgList) {
            List<CartListBean.ProductList> productList = pgBean.getProductList();
            for (CartListBean.ProductList goodsVO : productList) {
                if (goodsVO.isChecked()) {
                    itemIds.add(goodsVO.getItemId());
                }
            }
        }

        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("platformId", "3");
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }

        options.put("itemIds", itemIds);

        switch (mBean.getChannelType()) {
            case 0: // 到家商家
                options.put("storeId", mBean.getStoreId());
                options.put("deliveryType", "1");
                break;
            case 2: // 跨境购商家
                break;
            case 1: // 实物类商家
            case 4: // 全平台
                break;
            case 3: // 服务类商家
            case 5: // 联盛团
                options.put("communityGrouponId", mBean.getPromotionId());
                break;
        }

        // 是否是团长身份
        String captainId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        if (!TextUtils.isEmpty(captainId)) {
            options.put("captainId", captainId);
        }

        RetrofitClient.getInstance()
                .getNewApiService()
                .initOrderNew2(options)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<Result2>(_mActivity) {
                    @Override
                    public void onSuccess(Result2 data) {
                        DialogUtil.dismissYJGLoadingDialog();
                        if (data.isSuccessful()) {
                            doSettlement(mBean, itemIds);
                        } else {
                            confirmCancelCatDialog(data.getMessage());
                        }
                    }

                    @Override
                    public void onFailure(String code, String message) {
                        super.onFailure(code, "");
                        DialogUtil.dismissYJGLoadingDialog();
                        confirmCancelCatDialog(message);
                    }
                });
    }

    private PromptNewPopup promptNewPopup;

    /**
     * 订单中存在库存不足，已下架或超出限购数量商品，请返回查看
     */
    protected void confirmCancelCatDialog(String message) {
        promptNewPopup = new PromptNewPopup(getContext())
                .setImg()
                .setContent(message)
                .setRightText("我知道了")
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (promptNewPopup != null) {
                            promptNewPopup.dismiss();
                        }
                        getShopcarInfo();
                    }
                })
                .setNewDismiss(false);
        promptNewPopup.showPopupWindow();
    }

    PromptCartWeightPopup cartWeightPopup;

    protected void confirmOwenWeightDialog(String title, String message) {
        promptNewPopup = new PromptNewPopup(getContext())

                .setContent(message)
                .setRightText("调整商品")
                .setTitle(title)
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (promptNewPopup != null) {
                            promptNewPopup.dismiss();
                        }
//                        getShopcarInfo();
                    }
                })
                .setNewDismiss(false);
        promptNewPopup.showPopupWindow();
    }

    /**
     * 超重 type=1 极速达
     */
    protected void confirmOwenWeightDialogOder(String name1, String content1, String name2, String content2, String name3, String content3) {
        cartWeightPopup = new PromptCartWeightPopup(getContext())
//                .setImg()
                .setContent1(name1, content1)
                .setContent2(name2, content2)
                .setContent3(name3, content3)
                .setRightText("调整商品")
                .setTitle("超重提示")
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (cartWeightPopup != null) {
                            cartWeightPopup.dismiss();
                        }
//                        getShopcarInfo();
                    }
                })
                .setNewDismiss(false);
        cartWeightPopup.showPopupWindow();
    }

    PromptNewPopup notLocationDialog;

    /**
     * 结算时无收货地址
     */
    protected void notLocationDialog() {
        notLocationDialog = new PromptNewPopup(getContext())
                .setImg()
                .setContent("选择收获地址")

                .setLeftText("新增地址")
                .setRightText("选择地址")
                .withRightClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        notLocationDialog.dismiss();
                        ((SupportFragment) getParentFragment()).start(new ShopAddressSelectFragment());

//                        getShopcarInfo();
                    }
                }).withLeftClick(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (notLocationDialog != null) {
                            notLocationDialog.dismiss();
                        }
//                        startForResult(AddressEditFragment.newInstance(null), 1001);
                        ((SupportFragment) getParentFragment()).start(AddressEditFragment.newInstance(null));

//                        getShopcarInfo();
                    }
                })
                .setNewDismiss(false);
        notLocationDialog.showPopupWindow();
    }

    /**
     * 结算 - 跳转 订单确认页
     */
    public void doSettlement(CartListBean.MerchantList
                                     mBean, ArrayList<String> itemIds) {
        //判断getParentFragment()是否为空
        SupportFragment fragment = (SupportFragment) getParentFragment();
        if (fragment == null) {
            fragment = this;
        }
        // 结算 - 跳转 我的订单 ( 订单确认 )
        switch (mBean.getChannelType()) {
            case 0: // 到家商家
                fragment.start(HomeCheckoutFragment.newInstance(itemIds, mBean.getStoreId()));
                break;
            case 3: // 服务类商家
                fragment.start(ServiceCheckoutFragment.newInstance(itemIds));
                break;
            case 2: // 跨境购商家
                fragment.start(PlatformCheckoutFragment.newInstance(CartMode.MODE_CART, Trade.TYPE_OVERSEA, itemIds, isCouponGoods));
                break;
            case 1: // 实物类商家
            case 4: // 全平台
                if (mBean.getProductGroups() != null && mBean.getProductGroups().size() > 0) {
                    if (mBean.getProductGroups().get(0).getProductList() != null && mBean.getProductGroups().get(0).getProductList().size() > 0) {
                        isCouponGoods = mBean.getProductGroups().get(0).getProductList().get(0).getType() == 40;
                    }
                }
                fragment.start(PlatformCheckoutFragment.newInstance(CartMode.MODE_CART, mBean.getChannelType(), itemIds, isCouponGoods));
                break;
            case 5: // 联盛团
                List<CartListBean.ProductGroups> productGroups = mBean.getProductGroups();
                int operateType = 0;
                if (productGroups != null && !productGroups.isEmpty()) {
                    operateType = productGroups.get(0).getOperateType();
                }
                fragment.start(GroupBuyCheckoutFragment.newInstance(itemIds, mBean.getPromotionId(), operateType, mBean.getGroupType() + ""));
                break;
        }
        if (mBean.getChannelType() == -1 && mBean.getChannelFlag() == 1) {
            List<CartListBean.ProductGroups> productGroups = mBean.getProductGroups();
            int operateType = 0;
            if (productGroups != null && !productGroups.isEmpty()) {
                operateType = productGroups.get(0).getOperateType();
            }
            fragment.start(GroupBuyCheckoutFragment.newInstance(itemIds, mBean.getPromotionId(), operateType, mBean.getGroupType() + ""));
        }
    }

    private void getAdFirst() {
//        getAdSource();
        getShopcarInfo();
    }

    FirstItemAdapter firstItemAdapter;
    private List<NewCartBean.CartStoreListBean> mList = new ArrayList<>();
    private NewCartBean cartBean = new NewCartBean();
    InvalidProductItemAdapter invalidProductItemAdapter;

    /**
     * 接口请求 - 购物车列表
     */
    @SuppressLint("CheckResult")
    private void getShopcarInfo() {
        DialogUtil.showYJGLoadingDialog(getContext());
        String sessionId1 = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        LatLng latLng = ShareInfo.getInstance().getLatLng();

//        LatLng latLng = ShareInfo.getInstance().get();
        RetrofitClient.getInstance()
                .getNewApiService()
//                .cartWalmart("1", "1", "", "31", "310000",
//                        "310115", "2410170000000004-1-0", "114.012133", "22.544656", "2411130000024320")
                .cartWalmart("1", "1", "", ShareInfo.getInstance().getProvinceCode() == null ? "310000" : ShareInfo.getInstance().getProvinceCode(), ShareInfo.getInstance().getCityCode() != null ? ShareInfo.getInstance().getCityCode() : "310000",
                        ShareInfo.getInstance().getAreaCode(), ShareInfo.getInstance().getPositioner(), latLng != null ? "" + latLng.longitude : "114.012133", latLng != null ? "" + latLng.latitude : "22.544656", ShareInfo.getInstance().getAddressId())
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .timeout(5, TimeUnit.SECONDS)
                .subscribe(result -> {

                    mRefreshLy.finishRefresh();
                    DialogUtil.dismissYJGLoadingDialog();
//                    for (int i = 0; i <result.getCartStoreList().size() ; i++) {
//
//                    }
//                    bindCartInfo(result);
//                        mList.clear();
                    checkedList.clear();
                    unCheckedList.clear();
                    Log.e("购物车", "firstItemAdapter==null");
                    try {


                        if (result != null && result.getInvalidItemList() != null) {
                            if (result.getInvalidItemList().size() > 0) {
                                rl_invalid.setVisibility(View.VISIBLE);
                                llCartNoMore.setVisibility(View.VISIBLE);

                                tv_invalid.setText("失效商品(" + result.getInvalidItemList().size() + ")");
                                invalidProductItemAdapter = new InvalidProductItemAdapter(result.getInvalidItemList());
                                rvListInvalidProduct.setAdapter(invalidProductItemAdapter);
//                                invalidProductItemAdapter.setLoadMoreView(new YJGLoadMoreView());
                            } else {
                                rl_invalid.setVisibility(View.GONE);
                                llCartNoMore.setVisibility(View.GONE);
                                tv_invalid.setText("失效商品(0)");
                            }
                        } else {
                            tv_invalid.setText("失效商品(0)");
                            rl_invalid.setVisibility(View.GONE);
                            llCartNoMore.setVisibility(View.GONE);
                        }
                        cartBean = result;
                        mList = cartBean.getCartStoreList();
                        firstItemAdapter = new FirstItemAdapter(mList);
                        rvListOne.setAdapter(firstItemAdapter);

                        if (result.getHermesList() != null && result.getHermesList().size() > 0) {
                            NewCartBean.HermesBean hermesBean = result.getHermesList().get(0);

                            if (hermesBean != null) {
                                if (hermesBean.isSatisfy()) {
                                    buy_coupon_cart.setVisibility(View.GONE);
                                } else {
                                    buy_coupon_cart.setVisibility(View.VISIBLE);

                                }
                                ticket_rl.setVisibility(View.VISIBLE);
                                ticket_type.setText(!TextUtils.isEmpty(hermesBean.getTagName()) ? hermesBean.getTagName() : "");
                                tv_cart_coupon_title.setText(!TextUtils.isEmpty(hermesBean.getTagDesc()) ? hermesBean.getTagDesc() : "");
                            } else {
                                ticket_rl.setVisibility(View.GONE);
                            }
                            buy_coupon_cart.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    start(ImproveOrderFragment.newInstancePromotion(
                                            "" + hermesBean.getHermesId(), hermesBean.getType() + "", hermesBean.getTagName(), hermesBean.getTagDesc()));

                                }
                            });
                        } else {
                            ticket_rl.setVisibility(View.GONE);
                        }
                    } catch (NullPointerException |
                             ArrayIndexOutOfBoundsException e) {
                        ticket_rl.setVisibility(View.GONE);

                        e.printStackTrace();
                    }


                    if (mList == null || mList.size() == 0) {
                        DialogUtil.dismissYJGLoadingDialog();
                        mRefreshLy.finishRefresh();
                        totalPrice.setText(PriceTextUtil.changTVsize("0"));
                        goPay.setText("去结算(0)");
                        bottom_view.setVisibility(View.GONE);
                        EventBus.getDefault().post(new CartNumberEvent());
                        discount_money.setText("已减¥" + "0.00");
                        Log.e("购物车", "firstItemAdapter==null");
                        firstItemAdapter.replaceData(mList);
//                        bindEmptyView();
                    } else {
                        bottom_view.setVisibility(View.VISIBLE);
                        totalPrice.setText(PriceTextUtil.changTVsize(result.getCartSummary().getTotalAmount() + ""));
                        discount_money.setText("已减¥" + MoneyTextUtils.toMoney2(result.getCartSummary().getTotalDiscountAmount()));
                        Log.e("购物车", "firstItemAdapter==" + mList.size());
                        goPay.setText("去结算(" + result.getCartSummary().getTotalNum() + ")");
                        EventBus.getDefault().post(new CartNumberEvent());

//                        firstItemAdapter.setNewData(mList);

//                        ticket_rl.setVisibility(View.VISIBLE);

                    }
                    resetScrollHeight();
//                    cb_item_choice.setChecked(getAllCheckState());
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    cartBean = new NewCartBean();
                    mRefreshLy.finishRefresh();
                    firstItemAdapter.replaceData(new ArrayList<>());

                    resetScrollHeight();
//                    if (rl_invalid.getVisibility() == View.GONE) {
//                        rvListOne.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, scroll.getHeight()));
//                    } else {
//                        if (mList != null && !mList.isEmpty()) {
//                            rvListOne.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
//                        } else {
//                            rvListOne.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (ScreenUtil.getDisplayHeight() * 0.7)));
//                        }

//                    }
//                    bindEmptyView();
//                    mList.clear();
                    EventBus.getDefault().post(new CartNumberEvent());
//                    cb_item_choice.setChecked(getAllCheckState());
                    Timber.e(throwable, throwable.getMessage());
                });


    }

    void resetScrollHeight() {
        if (mList == null || mList.size() <= 0) {
            if (rl_invalid.getVisibility() == View.GONE) {
                empty_rl.setVisibility(View.VISIBLE);
                empty_rl.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                bottom_view.setVisibility(View.GONE);
            } else {
                empty_rl.setVisibility(View.VISIBLE);
                if (mList != null && mList.size() > 0) {
                    empty_rl.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                } else {
                    empty_rl.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (ScreenUtil.getDisplayHeight() * 0.7)));
                }
                bottom_view.setVisibility(View.GONE);
            }
        } else {
            bottom_view.setVisibility(View.VISIBLE);
            empty_rl.setVisibility(View.GONE);

        }
        findViewById(R.id.cart_root_rl).post(new Runnable() {
            @Override
            public void run() {
                empty_rl.requestLayout();
                rvListOne.requestLayout();
//                bottom_view.requestLayout();
                scroll.requestLayout();
                findViewById(R.id.cart_root_rl).requestLayout();

            }
        });
    }

    private boolean getAllCheckState() {
        try {

//            if (checkedList != null && checkedList.size() > 0) {
//                if (cartBean != null) {
//                    for (int i = 0; i < cartBean; i++) {
//
//                    }
//                    if (cartBean != null && cartBean.getCartSummary() != null
//                            && cartBean.getCartSummary().getTotalNum() == checkedList.size()) {
//                        return true;
//                    }
//                }
//            }
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        return false;
    }

//    /**
//     * 接口请求 - 查询店铺状态
//     */
//    @SuppressLint("CheckResult")
//    public void checkStoreTime(CartListBean cartListBean) {
//        showLoading();
//
//        List<CartListBean.MerchantList> merchantList = cartListBean.getMerchantList();
//
//        if (merchantList != null && merchantList.size() != 0) {
//        } else {
//            merchantList = new ArrayList<>();
//            cartListBean.setMerchantList(merchantList);
//        }
//
//        ArrayList<Long> storeList = new ArrayList<>();
//        for (CartListBean.MerchantList aCartBean : merchantList) {
//            storeList.add(aCartBean.getStoreId());
//        }
//
//        Map<String, Object> options = new HashMap<>();
//        options.put("storeIds", storeList);
//
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .checkStoreTime(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    hideLoading();
//
//                    if (result != null && result.size() > 0) {
//
//                        List<CartListBean.MerchantList> mList = cartListBean.getMerchantList();
//
//                        if (mList != null && mList.size() != 0) {
//                            for (CartListBean.MerchantList aCartBean : cartListBean.getMerchantList()) {
//                                if (aCartBean.getChannelType() == 0) {
//                                    long storeId = aCartBean.getStoreId();
//                                    for (ShopStateBean ssBean : result) {
//                                        if (storeId == ssBean.getStoreId()) {
//                                            aCartBean.setStoreState(ssBean.getStoreState());
//                                        }
//                                    }
//                                }
//                            }
//                        } else {
//                            mList = new ArrayList<>();
//                            cartListBean.setMerchantList(mList);
//                        }
//
//                        // 设置购物车列表数据
//                        bindCartInfo(cartListBean);
//
//                    } else {
//                        ToastUtil.alertCenter(getContext(), "查询店铺状态出现错误");
//                    }
//
//                }, throwable -> {
//                    hideLoading();
//                    Timber.e(throwable, throwable.getMessage());
//                });
//    }

    private int channelTypeTemp = -1;
    private long promotionId = 0;
//
//    @Override
//    public void startActivityForResult(Intent intent, int requestCode) {
//        super.startActivityForResult(intent, requestCode);
//    }

    /**
     * 设置购物车列表数据
     */
    private void bindCartInfo(CartListBean cartListBean) {
        if (cartListBean == null) {
            return;
        }
        channelTypeTemp = -1;
        promotionId = 0;
        //List<CartListBean.MerchantList> merchantList = cartListBean.getMerchantList();
        List<CartListBean.MerchantList> merchantList = new ArrayList<>();
        List<CartListBean.CartTypePackages> cartTypePackages = cartListBean.getCartTypePackages();
        if (cartTypePackages != null && cartTypePackages.size() != 0) {
            for (CartListBean.CartTypePackages aCartTypeBean : cartTypePackages) {
                List<CartListBean.MerchantList> merchantListItem = aCartTypeBean.getMerchantList();
                //在数据里设置好，谁需要显示头部，这样在adapter里面，就不怕刷新了
                for (CartListBean.MerchantList merchantItem : merchantListItem) {
                    if (merchantItem.getChannelType() != channelTypeTemp) {
                        channelTypeTemp = merchantItem.getChannelType();
                        merchantItem.setIsShowChannelType(true);
                        for (CartAdSourceItemBean cartAdSourceItemBean : cartAdSourceList) {
                            if (cartAdSourceItemBean.getChannelType() == merchantItem.getChannelType()) {
                                merchantItem.setCartAdSourceItemBean(cartAdSourceItemBean);
                            }
                        }
                    } else {
                        merchantItem.setIsShowChannelType(false);
                    }

                    if (merchantItem.getPromotionId() != 0) {
                        if (merchantItem.getPromotionId() != promotionId) {
                            promotionId = merchantItem.getPromotionId();
                            merchantItem.setIsShowPromotion(true);
                        } else {
                            merchantItem.setIsShowPromotion(false);
                        }
                    }
                }
                if (merchantListItem != null && merchantListItem.size() != 0) {
                    merchantList.addAll(merchantListItem);
                }
            }
        }

        if (merchantList != null && merchantList.size() != 0) {
        } else {
            merchantList = new ArrayList<>();
            cartListBean.setMerchantList(merchantList);
        }

        // 不在配送范围商品
        List<CartListBean.MerchantList> outOfCompassList = cartListBean.getOutOfCompassList();
        if (outOfCompassList != null && outOfCompassList.size() != 0) {
            for (int i = 0; i < outOfCompassList.size(); i++) {
                outOfCompassList.get(i).setOutOfCompass(true);
            }
            outOfCompassFirstPosition = merchantList.size();
            merchantList.addAll(outOfCompassList);
        }

        // 联盛团过期商品
        List<CartListBean.MerchantList> expireGrouponPurchaseList = cartListBean.getExpireGrouponPurchaseList();
        if (expireGrouponPurchaseList != null && expireGrouponPurchaseList.size() != 0) {
            for (int i = 0; i < expireGrouponPurchaseList.size(); i++) {
                expireGrouponPurchaseList.get(i).setIsExpireGroupon(true);
            }
            expireGrouponFirstPosition = merchantList.size();
            merchantList.addAll(expireGrouponPurchaseList);
        }

        // 失效商品
        List<CartListBean.ProductList> failureList = cartListBean.getFailureProducts();
        if (failureList != null && failureList.size() != 0) {
            CartListBean.MerchantList merchantbean = new CartListBean.MerchantList();
            List<CartListBean.ProductGroups> productGroupsList = new ArrayList<>();
            CartListBean.ProductGroups productGroupsBean = new CartListBean.ProductGroups();
            productGroupsBean.setProductList(failureList);
            productGroupsList.add(productGroupsBean);
            merchantbean.setProductGroups(productGroupsList);
            merchantbean.setFailure(true);
            merchantList.add(merchantbean);
        }

        checkedList.clear();
        unCheckedList.clear();

        // 记录所属关系
        for (CartListBean.MerchantList aCartBean : merchantList) {
            List<CartListBean.ProductGroups> pgList = aCartBean.getProductGroups();
            for (CartListBean.ProductGroups pgBean : pgList) {
                List<CartListBean.ProductList> productList = pgBean.getProductList();
                for (CartListBean.ProductList goodsVO : productList) {
                    goodsVO.setShop(aCartBean);

                    // 记录 已选和未选 集合数据 - 失效商品不允许操作
                    if (!aCartBean.isFailure()) {
                        if (goodsVO.isChecked()) {
                            checkedList.add(goodsVO.getItemId());
                        } else {
                            unCheckedList.add(goodsVO.getItemId());
                        }
                    }
                }
            }
        }

        mShopItemAdapter.setNewData(merchantList);

//        bindEmptyView();

        mEditCB.setVisibility(merchantList.size() == 0 ? View.GONE : View.VISIBLE);
    }

    /**
     * 设置空数据状态布局
     */
    private void bindEmptyView() {
//               int[] locat=new int[2];
//                scroll .getLocationOnScreen(locat);

        CartEmptyView emptyView = new CartEmptyView(getContext(), CartEmptyView.TYPE_SHOP_CART);
        emptyView.setEmptyDescription("心仪的都加进来");
        emptyView.setEmptyImage(R.mipmap.cert_null);
        emptyView.setEmptyActionEnable(true);
        emptyView.setEmptyActionText("去逛逛");
        emptyView.setEmptyActionBg(Color.parseColor("#FFFFFF"));
        emptyView.setEmptyActionStroke(Color.parseColor("#ffc9cdcf"));
        emptyView.setEmptyActionTextColor(Color.parseColor("#111314"));
        emptyView.setEmptyActionBgSe(Color.parseColor("#FFFFFF"));
        emptyView.setEmptyActionStrokeSe(Color.parseColor("#ffc9cdcf"));
        emptyView.setEmptyActionTextColorSe(Color.parseColor("#111314"));
        emptyView.setEmptyActionListener(view -> {
            // 切换至首页
            EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_HOME));
            final Fragment parentFragment = getParentFragment();
            if (parentFragment != null && parentFragment instanceof CmsFormatFragment) {
                ((CmsFormatFragment) parentFragment).popTo(MainFragment.class, false);
            }
            if (parentFragment != null && parentFragment instanceof GroupFragment) {
                ((GroupFragment) parentFragment).popTo(MainFragment.class, false);
            }
        });
        empty_rl.addView(emptyView);

    }

    // 删除商品
    @SuppressLint("CheckResult")
    public void deleteGoodsItem(boolean isAll, String itemIds) {
        DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemIds", itemIds);
        RetrofitClient.getInstance()
                .getNewApiService()

                .removeItemBatch(options)
                .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .timeout(5, TimeUnit.SECONDS)
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    if (result.isSuccessful()) {
                        ToastUtil.alertCenter(getContext(), "删除成功");
                    }
                    if (isAll) {
                        mEditCB.performClick();
                    }
                    // 刷新购物车列表
                    getShopcarInfo();
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                    // 刷新购物车列表
                    getShopcarInfo();
                });
    }

    // 购物车_清除失效商品
    @SuppressLint("CheckResult")
    public void cartClearFailure() {
        DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        RetrofitClient.getInstance()
                .getNewApiService()
                .cartClearFailure(options)
                .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    if (result.isSuccessful()) {
                        ToastUtil.alertCenter(getContext(), "失效商品已清空");
                        // 刷新购物车列表
                        getShopcarInfo();
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    /**
     * 按类型跳转店铺详情
     */
    private void goTypeShopDetails(CartListBean.ProductGroups item) {
        //operateType 类型 0到家商家 1实物类商家 2跨境购商家 3服务类商家 4全平台 5联盛团
        //storeId     店铺ID
        int operateType = item.getOperateType();
        long storeId = item.getStoreId();
        boolean isInStore = item.getInStoreFlag() == 1;
        SupportFragment fragment = (SupportFragment) getParentFragment();
        if (fragment == null) {
            fragment = this;
        }
        switch (operateType) {
            case 0: // 到家商家
                if (isInStore) {
                    if (item.getProductList() != null && !item.getProductList().isEmpty()) {
                        fragment.start(ArrivalShopCmsFragment.getInstance(item.getProductList().get(0).getMerchantId(), item.getStoreId()));
                    }
                } else {
                    fragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(storeId)));
                }
                break;
            case 3: // 服务类商家
                fragment.start(NewServiceShopDetailFragment.getInstance(String.valueOf(storeId)));
                break;
            case 1: // 实物类商家
            case 2: // 跨境购商家
            case 4: // 全平台
                fragment.start(GlobalShopFragment.newInstance(String.valueOf(storeId)));
                break;
            case 5: // 联盛团
                fragment.start(new GroupFragment());
                break;
        }
    }

    /**
     * 优惠明细
     */
    private void showDiscountDetailsDialog(
            NewCartBean.CartSummaryBean bean) {
        if (bean == null) {
            return;
        }
        discountDetailsDialog = new DiscountDetailsDialog(getContext(), bean);
        discountDetailsDialog.setCanceledOnTouchOutside(true);
        discountDetailsDialog.setCancelable(true);
//            dialog.setOrderId(optionalDeliveryTypeList);
//            dialog.setUpdateCallBack(new DiscountDetailsDialog.UpdateCallBack() {
//                @Override
//                public void onCallBack(NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean.OptionalDeliveryTypeListBean bean) {
//                    //切换业态
//                    if (bean != null) {
//                        changeDeliveryType(itemListBean, bean.getDeliveryType());
//                    }
//                }
//
//            });
        if (!discountDetailsDialog.isShowing()) {
            discountDetailsDialog.show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        //移除handler
        LocationManager.getInstance().removeHandler(this);
        EventBus.getDefault().unregister(this);
    }

    @Override
    public void onLocationManagerAddressChange() {
        //这里应该不用加了，onSupportVisible里面有，每次进这个界面就会刷新
        //getShopcarInfo();
        if (tv_cart_locate != null) {
            tv_cart_locate.setText(ShareInfo.getInstance().getAddress());
            Log.d("购物车页面", ShareInfo.getInstance().getAddress());
        }
    }

    @Override
    public void onLocationManagerStart() {

    }

    @Override
    public void onLocationManagerFinish() {

    }

    @OnClick()
    public void onViewClicked() {
    }

    /**
     * 购物车第一个适配器
     */
    class FirstItemAdapter extends BaseQuickAdapter<NewCartBean.CartStoreListBean, BaseViewHolder> {

        public FirstItemAdapter(@Nullable List<NewCartBean.CartStoreListBean> data) {
            super(R.layout.item_cart_speed, data);
            Log.i("YAN", "FirstItemAdapter data list==" + (data == null ? 0 : data.size()));
        }


        @Override
        protected void convert(@NonNull BaseViewHolder baseViewHolder, NewCartBean.CartStoreListBean cartStoreListBean) {
            RecyclerView recyclerView = baseViewHolder.getView(R.id.rv_list_one);
            recyclerView.setNestedScrollingEnabled(false);
            TextView tv_deliveryDesc = baseViewHolder.getView(R.id.tv_deliveryDesc);
            TextView tv_deliveryName = baseViewHolder.getView(R.id.tv_deliveryName);
            TextView tv_freightStatus = baseViewHolder.getView(R.id.tv_freightStatus);
            //运费
            if (cartStoreListBean.getFreight() == 0) {
                tv_freightStatus.setText("已包邮");
                tv_freightStatus.setVisibility(View.VISIBLE);
                tv_freightStatus.setClickable(false);
            } else {
                if (cartStoreListBean.getFreightStatus() == 0) {
                    //NEW-0-未命中减免规则，无需凑单；1-命中减免规则但未满金额，需要凑单 2-命中减免规则且达到金额，已减运费，无需凑单；3-还命中下一级减免规则，可继续凑单
                    tv_freightStatus.setText("");
                    tv_freightStatus.setClickable(false);
                    tv_freightStatus.setVisibility(View.GONE);
                } else {
                    tv_freightStatus.setText(!TextUtils.isEmpty(cartStoreListBean.getFreightDesc()) ? cartStoreListBean.getFreightDesc() : "" + "去凑单");
                    tv_freightStatus.setClickable(true);
                    tv_freightStatus.setVisibility(View.VISIBLE);
                }
            }
            tv_freightStatus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        if (cartStoreListBean.getFreightStatus() != 0 && cartStoreListBean.getFreightCategoryList() != null) {
                            //活动传100,优惠券200
                            start(ImproveOrderFragment.newInstanceDeliverFee("" + cartStoreListBean.getStoreId(), "运费凑单",
                                    cartStoreListBean.getFreightDesc(), cartStoreListBean.getFreightCategoryList()));
                        }
                    } catch (NullPointerException e) {
                        e.printStackTrace();
                    }
                }
            });


//            if (!TextUtils.isEmpty(cartStoreListBean.getDeliveryType())) {
            switch (cartStoreListBean.getDeliveryType()) {
                case 1:
                    tv_deliveryName.setTextColor(Color.parseColor("#0787F3"));
                    break;
                case 3:
                    tv_deliveryName.setTextColor(Color.parseColor("#8E360D"));
                    break;
                case 2:
                    tv_deliveryName.setTextColor(Color.parseColor("#54B92A"));
                    break;
            }
            tv_deliveryName.setText(cartStoreListBean.getDeliveryName());
//            }
            if (!TextUtils.isEmpty(cartStoreListBean.getDeliveryDesc())) {
                tv_deliveryDesc.setText(cartStoreListBean.getDeliveryDesc());
            }

            List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean> itemListBeanList = new ArrayList<>();

            if (cartStoreListBean.getCartStoreHermesList() != null && cartStoreListBean.getCartStoreHermesList().size() > 0) {
                for (int i = 0; i < cartStoreListBean.getCartStoreHermesList().size(); i++) {
                    if (cartStoreListBean.getCartStoreHermesList().get(i).getItemList() != null &&
                            cartStoreListBean.getCartStoreHermesList().get(i).getItemList().size() > 0) {
                        itemListBeanList.addAll(cartStoreListBean.getCartStoreHermesList().get(i).getItemList());
                    }
                }
            }
            NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean hermesListBean = new NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean();
            SecondItemAdapter adapter;
            if (cartStoreListBean != null && cartStoreListBean.getCartStoreHermesList() != null) {
                if (cartStoreListBean.getCartStoreHermesList().size() > 0) {
                    if (cartStoreListBean.getCartStoreHermesList().get(0).getHermesList() != null && cartStoreListBean.getCartStoreHermesList().get(0).getHermesList().size() > 0) {
                        hermesListBean = cartStoreListBean.getCartStoreHermesList().get(0).getHermesList().get(0);
                        adapter = new SecondItemAdapter(itemListBeanList, hermesListBean);
                    } else {
                        adapter = new SecondItemAdapter(itemListBeanList, hermesListBean);

                    }

                } else {
                    adapter = new SecondItemAdapter(itemListBeanList, hermesListBean);

                }

            } else {
                adapter = new SecondItemAdapter(itemListBeanList, hermesListBean);

            }
            recyclerView.setAdapter(adapter);
//            adapter.setNewData(itemListBeanList);
            adapter.notifyDataSetChanged();
            CheckBox checkBox = baseViewHolder.getView(R.id.cb_item_choice);
            int checkNum = 0;
            for (int i = 0; i < itemListBeanList.size(); i++) {
                if (itemListBeanList.get(i).getChecked() == 1) {
                    checkNum++;
                }
            }
            if (null != getData()) {
                Log.i("YAN", "列表" + itemListBeanList.size());
                Log.i("YAN", "列表data" + getData().size());
                checkBox.setChecked(checkNum == itemListBeanList.size());
            }
//            int position = baseViewHolder.getBindingAdapterPosition();
            int position = baseViewHolder.getAdapterPosition();

            checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    //店铺全选
                    doChoiceAll(position, isChecked);
                }
            });


        }
    }

    /**
     * 购物车失效商品
     */
    class InvalidProductItemAdapter extends BaseQuickAdapter<NewCartBean.InvalidItemBean, BaseViewHolder> {

        public InvalidProductItemAdapter(@Nullable List<NewCartBean.InvalidItemBean> data) {
            super(R.layout.item_cart_invalid_product, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolder baseViewHolder, NewCartBean.InvalidItemBean bean) {
            ImageView pic = baseViewHolder.getView(R.id.goods_img);
            TextView goods_des = baseViewHolder.getView(R.id.goods_des);
            TextView status = baseViewHolder.getView(R.id.tv_invalid_status);

            Glide.with(getContext()).load(bean.getPicUrl()).into(pic);
            if (!TextUtils.isEmpty(bean.getChineseName())) {
                goods_des.setText(bean.getChineseName());
            }
            //商品状态 1-正常 2-库存不足 3-库存紧张 4-商品已失效 5-不支持购买 6-不在销售区域
            switch (bean.getStatus()) {
                case CartConstant.CART_PRODUCT_NORMAL:
                    status.setText("正常");
                    break;
                case CartConstant.CART_PRODUCT_INSUFFICIENT_INVENTORY:
                    status.setText("库存不足");
                    break;
                case CartConstant.CART_PRODUCT_INVENTORY_SHORTAGE:
                    status.setText("库存紧张");
                    break;
                case CartConstant.CART_PRODUCT_PRODUCT_HAS_EXPIRED:
                    status.setText("商品已失效");
                    break;
                case CartConstant.CART_PRODUCT_CANNOT_BE_PURCHASED:
                    status.setText("不支持购买");
                    break;
                case CartConstant.CART_PRODUCT_NOT_IN_SALES_AREA:
                    status.setText("不在销售区域");
                    break;
            }


        }
    }

//    }
//    /**
//     * 购物车第一个适配器
//     */
//    class StoreHermesAdapter extends BaseQuickAdapter<NewCartBean.CartStoreListBean.CartStoreHermesListBean, BaseViewHolder> {
//
//        public StoreHermesAdapter(@Nullable List<NewCartBean.CartStoreListBean.CartStoreHermesListBean> data) {
//            super(R.layout.item_cart_speed, data);
//        }
//
//        @Override
//        protected void convert(@NonNull BaseViewHolder baseViewHolder, NewCartBean.CartStoreListBean.CartStoreHermesListBean cartStoreHermesListBean) {
//            RecyclerView recyclerView = baseViewHolder.getView(R.id.rv_list_one);
//
//
//            recyclerView.setAdapter(new SecondItemAdapter(cartStoreHermesListBean.getItemList()));
//            CheckBox checkBox = baseViewHolder.getView(R.id.cb_item_choice);
//            int checkNum = 0;
//            for (int i = 0; i < cartStoreHermesListBean.getItemList().size(); i++) {
//                if (cartStoreHermesListBean.getItemList().get(i).getChecked() == 1) {
//                    checkNum++;
//                }
//            }
//            checkBox.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View view) {
//                    isDelChecked = !checkBox.isChecked();
//                    doChoiceAll();
//                }
//            });
////            checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
////                @Override
////                public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
////
////                }
////            });
//            if (cartStoreHermesListBean.getItemList() != null) {
//                boolean checkstate = (checkNum == cartStoreHermesListBean.getItemList().size());
//                cb_item_choice.setChecked(checkstate);
//                checkBox.setChecked(checkstate);
//            }
//        }
//    }

    /**
     * 购物车第二个适配器
     */
    class SecondItemAdapter extends BaseQuickAdapter<NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean, BaseViewHolder> {
        public NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean hermesListBean;

        public SecondItemAdapter(@Nullable List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean> data, NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean hermesListBean) {
            super(R.layout.item_goods_detail, data);
            this.hermesListBean = hermesListBean;
        }

        @Override
        protected void convert(@NonNull BaseViewHolder baseViewHolder, NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean itemListBean) {
            ImageView pic = baseViewHolder.getView(R.id.goods_img);
            TextView change_trans = baseViewHolder.getView(R.id.change_trans);
            TextView price = baseViewHolder.getView(R.id.price);
            TextView price_tip = baseViewHolder.getView(R.id.price_tip);
            //限购
            TextView max_price = baseViewHolder.getView(R.id.max_price);
            //满促凑单
            TextView tv_manjian = baseViewHolder.getView(R.id.tv_manjian);
            TextView go_coudan = baseViewHolder.getView(R.id.go_coudan);
            TextView tips = baseViewHolder.getView(R.id.tips);
            RelativeLayout rl_manjian = baseViewHolder.getView(R.id.rl_manjian);
            SwipeMenuLayout swipeMenuLayout = (SwipeMenuLayout) baseViewHolder.getView(R.id.root);
            swipeMenuLayout.setSwipeEnable(true);
            if (hermesListBean != null && hermesListBean.getHermesId() != 0) {
                if (baseViewHolder.getAdapterPosition() == 0) {
                    rl_manjian.setVisibility(View.VISIBLE);
                    tips.setText(!TextUtils.isEmpty(hermesListBean.getTips()) ? hermesListBean.getTips() : "");
                    tv_manjian.setText(!TextUtils.isEmpty(hermesListBean.getTagName()) ? hermesListBean.getTagName() : "");
                    //已满足
                    go_coudan.setVisibility(!hermesListBean.isSatisfy() ? View.VISIBLE : View.GONE);
                } else {
                    rl_manjian.setVisibility(View.GONE);
                }
            } else {
                rl_manjian.setVisibility(View.GONE);
            }
            max_price.setVisibility(TextUtils.isEmpty(itemListBean.getMax()) ? View.GONE : View.VISIBLE);
            max_price.setText(!TextUtils.isEmpty(itemListBean.getMax()) ? "限购" + itemListBean.getMax() + "件" : "");
            go_coudan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (hermesListBean == null) {
                        return;
                    }
                    //活动传100,优惠券200
                    start(ImproveOrderFragment.newInstancePromotion("" + hermesListBean.getHermesId(), hermesListBean.getType() + "", hermesListBean.getTagName(), hermesListBean.getTagDesc()));
                }
            });

            if (itemListBean.getOptionalDeliveryTypeList() != null && itemListBean.getOptionalDeliveryTypeList()
                    .size() > 0) {
                try {
                    change_trans.setVisibility(View.VISIBLE);
                    change_trans.setText("换为" + itemListBean.getOptionalDeliveryTypeList().get(0).getDeliveryName());
                } catch (NullPointerException |
                         IndexOutOfBoundsException e) {
                    e.printStackTrace();
                }
            } else {
                change_trans.setVisibility(View.GONE);

            }

            baseViewHolder.getView(R.id.goods_img).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    //查看商品详情
//                    start(GoodsDetailFragment.newInstance("" + itemListBean.getStoreMpId()));
                    ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(itemListBean.getStoreMpId())));
//                    GoodsDetailFragment.startFragment(CartFragment.this, String.valueOf(itemListBean.getStoreMpId()));
                }
            });
            baseViewHolder.getView(R.id.change_trans).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (null == itemListBean.getOptionalDeliveryTypeList()) {
                        return;
                    }
                    if (change_trans.getVisibility() == View.VISIBLE) {
                        showSwitchYtai(itemListBean, itemListBean.getOptionalDeliveryTypeList());
                    }
                    //查看商品详情
//                    start(GoodsDetailFragment.newInstance("" + itemListBean.getStoreMpId()));
                }
            });
            RelativeLayout rl_delete = baseViewHolder.getView(R.id.rl_delete);
            rl_delete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    //删除单个商品
                    new PromptNewPopup(getContext())
                            .setContent("确定删除该商品？")
                            .setLeftText("取消")
                            .setRightText("删除")
                            .withRightClick(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    deleteCart(itemListBean);
                                    swipeMenuLayout.smoothClose();
                                }
                            }).withLeftClick(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    swipeMenuLayout.smoothClose();
                                }
                            })
                            .showPopupWindow();

                }
            });

            Glide.with(getContext()).load(itemListBean.getPicUrl()).into(pic);
            baseViewHolder.setText(R.id.goods_des, itemListBean.getChineseName());
            if (!TextUtils.isEmpty(itemListBean.getEstimatePrice())) {
                baseViewHolder.setText(R.id.price, PriceTextUtil.changTVsize(itemListBean.getEstimatePrice() + ""));
                price.setVisibility(View.VISIBLE);
                price_tip.setVisibility(View.VISIBLE);
            } else {
                price.setVisibility(View.GONE);
                price_tip.setVisibility(View.GONE);
            }
            baseViewHolder.setText(R.id.price1, PriceTextUtil.changTVsize(itemListBean.getPrice() + ""));
            BuyWidgetCart buyWidget = baseViewHolder.getView(R.id.ly_buy_widget);
            buyWidget.setCurrentNumber(itemListBean.getNum());
            CheckBox cb_all_cart_type_choice = baseViewHolder.getView(R.id.cb_item_choice);
            Log.i(TAG, "isChecked=getChecked" + itemListBean.getChecked());
            cb_all_cart_type_choice.setChecked(itemListBean.getChecked() == 1);
            Log.i(TAG, "isChecked=getChecked" + cb_all_cart_type_choice.isChecked());
            if (itemListBean.getChecked() == 1) {
                if (!checkedList.contains(itemListBean.getItemId())) {
                    checkedList.add(itemListBean.getItemId());

                }
                if (unCheckedList.contains(itemListBean.getItemId())) {
                    checkedList.remove(itemListBean.getItemId());
                }
            } else {
                if (checkedList.contains(itemListBean.getItemId())) {
                    checkedList.remove(itemListBean.getItemId());
                }
                if (!unCheckedList.contains(itemListBean.getItemId())) {
                    unCheckedList.add(itemListBean.getItemId());

                }
            }


            buyWidget.setMinPurchaseQty(1);
            buyWidget.setStep(1);
            buyWidget.setIsEdit(true);
            buyWidget.setBaseFragment(CartFragment.this);
//            if (itemListBean.num() > 1 && item.getMinPurchaserTurn() == 1) {
//                buyWidget.setMinPurchaseQty(item.getMinPurchaseQty());
//                if (item.getMultiple() == 1) {
//                    buyWidget.setStep(item.getMinPurchaseQty());
//                }
            buyWidget.setBuyMin(1);
//            }
            if (!TextUtils.isEmpty(itemListBean.getMax())) {
                try {
                    int max = Integer.parseInt(itemListBean.getMax());
                    buyWidget.setBuyMax(max);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }


            buyWidget.setOnChangeValueListener(null);// 重置监听状态，重复提交，必须在所有状态修改之前操作
//设置库存最大值

//buyWidget.setInventory((int) itemListBean.getStockNum());
//buyWidget.setBuyMax(item.getStore());
            buyWidget.setOnChangeValueListener((value, position) -> {
                buyWidget.setOnWarnListener(new BuyWidgetCart.OnWarnListener() {
                    @Override
                    public void onWarningForInventory(int inventory) {
                        ToastUtil.alertCenter(getContext(), "已选商品超出购买上限");

                    }

                    @Override
                    public void onWarningForBuyMax(int max) {

                    }

                    @Override
                    public void onWarningForBuyMin(int min) {
                        ToastUtil.alertCenter(getContext(), "至少购买1件呦！");
                    }
                });
                ItemNumList itemNumList = new ItemNumList(itemListBean.getItemId(), value);
                updateGoodNum(itemNumList, value);
            });
            cb_all_cart_type_choice.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean isChecked = cb_all_cart_type_choice.isChecked();
                    if (isChecked) {
                        if (!checkedList.contains(itemListBean.getItemId())) {
                            checkedList.add(itemListBean.getItemId());

                        }
                        if (unCheckedList.contains(itemListBean.getItemId())) {
                            unCheckedList.remove(itemListBean.getItemId());
                        }
                    } else {
                        if (checkedList.contains(itemListBean.getItemId())) {
                            checkedList.remove(itemListBean.getItemId());
                        }
                        if (!unCheckedList.contains(itemListBean.getItemId())) {
                            unCheckedList.add(itemListBean.getItemId());

                        }
                    }


                    updateCartAllGoods(isChecked);
                }
            });
//            baseViewHolder.setOnCheckedChangeListener(R.id.cb_item_choice, null)
////                    .setChecked(R.id.cb_item_choice, itemListBean.getChecked() == 1 ? true : false)
//                    .setOnCheckedChangeListener(R.id.cb_item_choice, (buttonView, isChecked) -> {
//                        Log.i(TAG, "isChecked=" + isChecked);
//                        if (isChecked) {
//                            if (!checkedList.contains(itemListBean.getItemId())) {
//                                checkedList.add(itemListBean.getItemId());
//
//                            }
//                            if (unCheckedList.contains(itemListBean.getItemId())) {
//                                checkedList.remove(itemListBean.getItemId());
//                            }
//                        } else {
//                            if (checkedList.contains(itemListBean.getItemId())) {
//                                checkedList.remove(itemListBean.getItemId());
//                            }
//                            if (!unCheckedList.contains(itemListBean.getItemId())) {
//                                unCheckedList.add(itemListBean.getItemId());
//
//                            }
//                        }
//
//
//
//                        updateCartAllGoods(isChecked);
//                    });
        }

        SwitchYtaiDialog dialog;

        private void showSwitchYtai(NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean itemListBean, List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean.OptionalDeliveryTypeListBean> optionalDeliveryTypeList) {
            if (optionalDeliveryTypeList == null || optionalDeliveryTypeList.size() <= 0) {
                return;
            }
            dialog = new SwitchYtaiDialog(getContext(), optionalDeliveryTypeList);
            dialog.setCanceledOnTouchOutside(true);
            dialog.setCancelable(true);
//            dialog.setOrderId(optionalDeliveryTypeList);
            dialog.setUpdateCallBack(new SwitchYtaiDialog.UpdateCallBack() {
                @Override
                public void onCallBack(NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean.OptionalDeliveryTypeListBean bean) {
                    //切换业态
                    if (bean != null) {
                        changeDeliveryType(itemListBean, bean.getDeliveryType());
                    }
                }

            });
            if (!dialog.isShowing()) {
                dialog.show();
            }
        }


        /**
         * 单项删除
         *
         * @param itemListBean
         */
        public void deleteCart(NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean itemListBean) {
            List<ItemList> itemdeleteList = new ArrayList<>();

            ItemList item = new ItemList(itemListBean.getItemId() + "");
            itemdeleteList.add(item);

            Map<String, Object> options = new HashMap<>();
//            options.put("areaCode", ShareInfo.getInstance().getAreaCode());
//            options.put("platformId", "3");
            options.put("activityPlatform", 1);
            options.put("businessType", 1);
//            options.put("positioner", ShareInfo.getInstance().getPositioner());
            options.put("positioner", ShareInfo.getInstance().getPositioner());
            options.put("itemIdList", itemdeleteList);

//            options.put("checkedItemIds", checkedList);
//            options.put("unCheckedItemIds", unCheckedList);
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .deleteItemUpdate(options)
                    .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(o -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        // 刷新购物车列表
                        getShopcarInfo();
                    }, throwable -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        ToastUtil.alertCenter(getContext(), throwable.getMessage());
                        // 修改失败重置数据
                        notifyDataSetChanged();
                    });
        }

        /**
         * 切换配送方式
         *
         * @param itemListBean
         */
        public void changeDeliveryType(NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean itemListBean,
                                       int deliveryType) {
            ItemDeliveryBean bean = new ItemDeliveryBean();
            try {
                bean.setStoreMpId(itemListBean.getStoreMpId());
                bean.setNum(itemListBean.getNum());
                bean.setDeliveryType(deliveryType);
            } catch (NullPointerException e) {
                e.printStackTrace();
            }
            Map<String, Object> options = new HashMap<>();
//            options.put("areaCode", ShareInfo.getInstance().getAreaCode());
//            options.put("platformId", "3");
            options.put("activityPlatform", 1);
            options.put("businessType", 1);
//            options.put("positioner", ShareInfo.getInstance().getPositioner());
            options.put("positioner", ShareInfo.getInstance().getPositioner());
            options.put("detail", JSONObject.toJSON(bean));
            options.put("itemId", itemListBean.getItemId());

//            options.put("checkedItemIds", checkedList);
//            options.put("unCheckedItemIds", unCheckedList);
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .changeDeliveryTypeUpdate(options)
                    .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(o -> {
                        if (!o.isSuccessful()) {
                            ToastUtil.alertCenter(getContext(), o.getMessage());
                        } else { // 刷新购物车列表
                            getShopcarInfo();
                        }
                        DialogUtil.dismissYJGLoadingDialog();

                    }, throwable -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        ToastUtil.alertCenter(getContext(), throwable.getMessage());
                        // 修改失败重置数据
                        notifyDataSetChanged();
                    });
        }

        // 修改商品数量
        @SuppressLint("CheckResult")
        private void updateGoodNum(ItemNumList productList, int num) {
            DialogUtil.showYJGLoadingDialog(getContext());

            Map<String, Object> options = new HashMap<>();
            ShareInfo info = ShareInfo.getInstance();
            options.put("activityPlatform", 1);
            options.put("businessType", 1);
//            options.put("positioner", ShareInfo.getInstance().getPositioner());
            options.put("positioner", ShareInfo.getInstance().getPositioner());
            options.put("detail", productList);

            RetrofitClient.getInstance()
                    .getNewApiService()
                    .editItemNumQ(options)
                    .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(o -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        // 刷新购物车列表
                        if (o.getCode() != 0) {
                            confirmCancelCatDialog(o.getMessage());
//                            ToastUtil.alertCenter(getContext(), o.getMessage());
                        }
                        getShopcarInfo();
                    }, throwable -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        ToastUtil.alertCenter(getContext(), throwable.getMessage());
                        // 修改失败重置数据
                        notifyDataSetChanged();
                    });
        }
//        private String buildItemIdJson(Set<String> itemIds) {
//            StringBuilder sb = new StringBuilder();
//            sb.append("[");
//
//            for (int i = 0; i < itemIds.size(); i++) {
//                sb.append("{\"itemid\":\"").append(itemIds.toArray()[i]).append("\"}");
//                if (i != itemIds.size() - 1) {
//                    sb.append(",");
//                }
//            }
//
//            sb.append("]");
//            return sb.toString();
//        }

        // 接口请求 - 购物车点击勾选框
        @SuppressLint("CheckResult")
        public void updateCartAllGoods(boolean isChecked) {
//            if (checkTypeList == null || checkTypeList.size() == 0) {
//                return;
//            }
//            DialogUtil.showYJGLoadingDialog(getContext());
//            List<CartListBean.ProductGroups> pgList = new ArrayList<>();
//            List<CartListBean.ProductList> productList = new ArrayList<>();
//            for (CartListBean.MerchantList merchantList : checkTypeList) {
//                pgList.addAll(merchantList.getProductGroups());
//            }
//            for (CartListBean.ProductGroups productGroups : pgList) {
//                productList.addAll(productGroups.getProductList());
//            }
//
//            // 更改 已选和未选 集合数据
//            //List<CartListBean.ProductList> productList = bean.getProductList();
//            for (CartListBean.ProductList productL : productList) {
//                if (isChecked) {
//                    checkedList.add(productL.getItemId());
//                    unCheckedList.remove(productL.getItemId());
//                } else {
//                    checkedList.remove(productL.getItemId());
//                    unCheckedList.add(productL.getItemId());
//                }
//            }
//            buildItemIdJson(checkedList);
            List<ItemList> itemList = new ArrayList<>();
            List<ItemList> unitemList = new ArrayList<>();

            for (int i = 0; i < checkedList.size(); i++) {
                ItemList item = new ItemList(checkedList.toArray()[i] + "");
                itemList.add(item);
            }
            for (int i = 0; i < unCheckedList.size(); i++) {
                ItemList item = new ItemList(unCheckedList.toArray()[i] + "");
                unitemList.add(item);
            }
            Map<String, Object> options = new HashMap<>();
//            options.put("areaCode", ShareInfo.getInstance().getAreaCode());
//            options.put("platformId", "3");
            options.put("activityPlatform", 1);
            options.put("checked", isChecked ? 1 : 0);
            options.put("businessType", 1);
//            options.put("positioner", ShareInfo.getInstance().getPositioner());
            options.put("positioner", ShareInfo.getInstance().getPositioner());
            options.put("itemIdList", isChecked ? JSONArray.toJSON(itemList) : JSONArray.toJSON(unitemList));

//            options.put("checkedItemIds", checkedList);
//            options.put("unCheckedItemIds", unCheckedList);
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .editItemCheckUpdate(options)
                    .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(o -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        // 刷新购物车列表
                        getShopcarInfo();
                    }, throwable -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        ToastUtil.alertCenter(getContext(), throwable.getMessage());
                        // 修改失败重置数据
                        notifyDataSetChanged();
                    });
        }

        public boolean isTypeAllChoice(NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean bean) {
            boolean isAllChoice = false;
            int channelType = bean.getItemType();
            List<CartListBean.MerchantList> allList = mShopItemAdapter.getData();
            List<CartListBean.MerchantList> checkTypeList = new ArrayList<>();
            for (CartListBean.MerchantList mBean : allList) {
                if (mBean.getChannelType() == channelType) {
                    checkTypeList.add(mBean);
                }
            }

            List<CartListBean.ProductGroups> pgList = new ArrayList<>();
            List<CartListBean.ProductList> productList = new ArrayList<>();
            for (CartListBean.MerchantList merchantList : checkTypeList) {
                pgList.addAll(merchantList.getProductGroups());
            }
            for (CartListBean.ProductGroups productGroups : pgList) {
                productList.addAll(productGroups.getProductList());
            }

            int effectiveSum = 0;
            if (productList != null && productList.size() != 0) {
                // 不为0且有数据时，默认选中，如有未选中商品则为false
                isAllChoice = true;
                for (CartListBean.ProductList goodsVO : productList) {
                    if (!goodsVO.isChecked()) {
                        isAllChoice = false;
                    }
                    effectiveSum++;
                }
            }
            return isAllChoice && (effectiveSum != 0);
        }
    }

    /**
     * 一级 - 类型 (同类型多个店铺)
     */
    class CartShopItemAdapter extends BaseQuickAdapter<CartListBean.MerchantList, BaseViewHolderExt> {

        public CartShopItemAdapter(@Nullable List<CartListBean.MerchantList> data) {
            super(R.layout.fragment_cart_classes_one, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CartListBean.MerchantList bean) {
            List<CartListBean.ProductGroups> pgList = bean.getProductGroups();
            ProductGroupsAdapter itemAdapter = new ProductGroupsAdapter(bean, pgList);
            itemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
                switch (view.getId()) {
                    case R.id.ll_store_details:
                        // 跳转_店铺详情
                        CartListBean.ProductGroups item = (CartListBean.ProductGroups) adapter.getItem(position);
                        goTypeShopDetails(item);
                        break;
                    case R.id.tv_cart_clear_failure:
                        // 购物车_清除失效商品
                        cartClearFailure();
                        break;
                }
            });
            NoRecyclerView rvOne = helper.getView(R.id.rv_list_one);
            rvOne.setLayoutManager(new LinearLayoutManager(getContext()));
            rvOne.setAdapter(itemAdapter);

            // 店铺名称 - 是否展示店铺名称区域 - 顶部间距
            View view_title_line = helper.getView(R.id.view_title_line);
            if (bean.getProductGroups() != null && bean.getProductGroups().size() > 0
                    && bean.getProductGroups().get(0).getShowStoreFlag() == 1) {
                //view_title_line.setVisibility(View.VISIBLE);
                if (!bean.isShowPromotion() && (bean.getPromotionId() != 0)) {
                    view_title_line.setVisibility(View.GONE);
                } else {
                    view_title_line.setVisibility(View.VISIBLE);
                }
            } else {
                view_title_line.setVisibility(View.GONE);
            }

            RelativeLayout rl_cart_classes_one_all = helper.getView(R.id.rl_cart_classes_one_all);
            LinearLayout ll_out_of_compass = helper.getView(R.id.ll_out_of_compass);
            RelativeLayout cart_type = helper.getView(R.id.cart_type);
            TextView tv_cart_type_name = helper.getView(R.id.tv_cart_type_name);
            TextView tv_description_content = helper.getView(R.id.tv_description_content);
            TextView tv_operation_content = helper.getView(R.id.tv_operation_content);
            TextView tv__cart_type_more = helper.getView(R.id.tv__cart_type_more);
            LinearLayout ll_content = helper.getView(R.id.ll_content);
            ImageView iv_shade = helper.getView(R.id.iv_shade);
            TextView tv_description_title = helper.getView(R.id.tv_description_title);
            CheckBox cb_all_cart_type_choice = helper.getView(R.id.cb_all_cart_type_choice);
            helper.setOnCheckedChangeListener(R.id.cb_all_cart_type_choice, null)
                    .setChecked(R.id.cb_all_cart_type_choice, isTypeAllChoice(bean))
                    .setOnCheckedChangeListener(R.id.cb_all_cart_type_choice, (buttonView, isChecked) -> {
                        // 单个商家类型全选
                        int channelType = bean.getChannelType();
                        List<CartListBean.MerchantList> allList = mShopItemAdapter.getData();
                        List<CartListBean.MerchantList> checkTypeList = new ArrayList<>();
                        for (CartListBean.MerchantList mBean : allList) {
                            if (mBean.getChannelType() == channelType) {
                                checkTypeList.add(mBean);
                            }
                        }
                        updateCartAllGoods(checkTypeList, isChecked);
                    });
            if (bean.isFailure()) {
                // 失效商品
                cart_type.setVisibility(View.GONE);
                rl_cart_classes_one_all.setVisibility(View.VISIBLE);
                ll_content.setVisibility(View.VISIBLE);
                ll_out_of_compass.setVisibility(View.GONE);
                iv_shade.setVisibility(View.GONE);
            } else {
                // 有效商品
                // 不在配送范围商品
                if (bean.isOutOfCompass()) {
                    cart_type.setVisibility(View.GONE);
                    // 收起 | 展开
                    if (outOfCompassFirstPosition == helper.getAdapterPosition()) {
                        rl_cart_classes_one_all.setVisibility(View.VISIBLE);
                        ll_out_of_compass.setVisibility(View.VISIBLE);
                        tv_description_title.setText("以下商品不在配送范围内");
                        LinearLayout ll_out_of_compass_type = helper.getView(R.id.ll_out_of_compass_type);
                        TextView tv_out_of_compass_type = helper.getView(R.id.tv_out_of_compass_type);
                        ImageView iv_out_of_compass_type = helper.getView(R.id.iv_out_of_compass_type);
                        // 展开收起按钮
                        ll_out_of_compass_type.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                if (outOfCompassIsFold = !outOfCompassIsFold) {
                                    tv_out_of_compass_type.setText("展开");
                                    iv_out_of_compass_type.setImageResource(R.mipmap.arrow_down_dark);
                                } else {
                                    tv_out_of_compass_type.setText("收起");
                                    iv_out_of_compass_type.setImageResource(R.mipmap.arrow_up_dark);
                                }
                                mShopItemAdapter.notifyDataSetChanged();
                            }
                        });
                    } else {
                        ll_out_of_compass.setVisibility(View.GONE);
                        if (outOfCompassIsFold) {
                            rl_cart_classes_one_all.setVisibility(View.GONE);
                        } else {
                            rl_cart_classes_one_all.setVisibility(View.VISIBLE);
                        }
                    }
                    // 折叠状态 - 是否展示 内容区域 和 蒙层
                    if (outOfCompassIsFold) {
                        ll_content.setVisibility(View.GONE);
                        iv_shade.setVisibility(View.GONE);
                    } else {
                        ll_content.setVisibility(View.VISIBLE);
                        iv_shade.setVisibility(View.VISIBLE);
                        iv_shade.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                            }
                        });
                    }
                } else if (bean.isExpireGroupon()) {
                    // 收起 | 展开
                    if (expireGrouponFirstPosition == helper.getAdapterPosition()) {
                        rl_cart_classes_one_all.setVisibility(View.VISIBLE);
                        ll_out_of_compass.setVisibility(View.VISIBLE);
                        tv_description_title.setText("以下商品不在可售时间段");
                        LinearLayout ll_out_of_compass_type = helper.getView(R.id.ll_out_of_compass_type);
                        TextView tv_out_of_compass_type = helper.getView(R.id.tv_out_of_compass_type);
                        ImageView iv_out_of_compass_type = helper.getView(R.id.iv_out_of_compass_type);
                        // 展开收起按钮
                        ll_out_of_compass_type.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                if (expireGrouponIsFold = !expireGrouponIsFold) {
                                    tv_out_of_compass_type.setText("展开");
                                    iv_out_of_compass_type.setImageResource(R.mipmap.arrow_down_dark);
                                } else {
                                    tv_out_of_compass_type.setText("收起");
                                    iv_out_of_compass_type.setImageResource(R.mipmap.arrow_up_dark);
                                }
                                mShopItemAdapter.notifyDataSetChanged();
                            }
                        });
                    } else {
                        ll_out_of_compass.setVisibility(View.GONE);
                        if (expireGrouponIsFold) {
                            rl_cart_classes_one_all.setVisibility(View.GONE);
                        } else {
                            rl_cart_classes_one_all.setVisibility(View.VISIBLE);
                        }
                    }
                    // 折叠状态 - 是否展示 内容区域 和 蒙层
                    if (expireGrouponIsFold) {
                        ll_content.setVisibility(View.GONE);
                        iv_shade.setVisibility(View.GONE);
                    } else {
                        ll_content.setVisibility(View.VISIBLE);
                        iv_shade.setVisibility(View.VISIBLE);
                        iv_shade.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                            }
                        });
                    }
                } else {
                    if (bean.isShowChannelType()) {
                        cart_type.setVisibility(View.VISIBLE);
                        tv_cart_type_name.setText(bean.getCartType());
                        tv_cart_type_name.setTextColor(Color.parseColor(bean.getCartTypeColor()));
                        cart_type.setBackgroundResource(bean.getCartTypeBg());
                        cb_all_cart_type_choice.setButtonDrawable(bean.getCartTypeCheck());
                        if (bean.getCartAdSourceItemBean() != null) {
                            String descriptionContent = bean.getCartAdSourceItemBean().getDescriptionContent();
                            String operationContent = bean.getCartAdSourceItemBean().getOperationContent();
                            if (!StringUtil.isEmpty(descriptionContent)) {
                                tv_description_content.setText(bean.getCartAdSourceItemBean().getDescriptionContent());
                            }
                            if (!StringUtil.isEmpty(operationContent)) {
                                tv_operation_content.setText(operationContent);
                                tv__cart_type_more.setVisibility(View.VISIBLE);
                                tv__cart_type_more.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        // 跳转_促销活动页
                                        WidgetJumpHelper widgetJumpHelper = new WidgetJumpHelper((BaseFragment) getParentFragment());
                                        widgetJumpHelper.linkJump(bean.getCartAdSourceItemBean().getLinkUrl());
                                    }
                                });
                            } else {
                                tv__cart_type_more.setVisibility(View.GONE);
                            }
                        } else {
                            tv__cart_type_more.setVisibility(View.GONE);
                        }
                    } else {
                        cart_type.setVisibility(View.GONE);
                    }
                    rl_cart_classes_one_all.setVisibility(View.VISIBLE);
                    ll_content.setVisibility(View.VISIBLE);
                    ll_out_of_compass.setVisibility(View.GONE);
                    iv_shade.setVisibility(View.GONE);
                }

                // 底部数据
                // 合计金额
                TextView tv_amount_money = helper.getView(R.id.tv_amount_money);
                TextView price_before = helper.getView(R.id.price_before);
                if (bean.getSummary() != null) {
                    BigDecimalUtils.format(tv_amount_money, bean.getSummary().getAmount() + "", 12);
                    if (bean.getSummary().getBeforeAmount() > bean.getSummary().getAmount()) {
                        price_before.setVisibility(View.VISIBLE);
                        price_before.setPaintFlags(price_before.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                        price_before.setText("¥" + bean.getSummary().getBeforeAmount());
                    } else {
                        price_before.setVisibility(View.GONE);
                    }

                    // 合计金额底部说明
                    TextView tv_discounts = helper.getView(R.id.tv_discounts);
                    StringBuffer buffer = new StringBuffer();
                    if (bean.getSummary().getDiscount() > 0) {
                        buffer.append("已优惠:￥" + bean.getSummary().getDiscount());
                    }
                    if (bean.getChannelType() == 0) {
                        // 只有到家类型才展示配送费
                        if (buffer.length() > 0) {
                            buffer.append(",");
                        }
                        if (bean.getSummary().getTotalDeliveryFee() > 0) {
                            buffer.append("配送费:￥" + bean.getSummary().getTotalDeliveryFee());
                        }
                        if (bean.getProductGroups() != null && bean.getProductGroups().size() > 0) {
                            if (!StringUtil.isEmpty(bean.getProductGroups().get(0).getFreeShippingDesc())) {
                                buffer.append(" " + bean.getProductGroups().get(0).getFreeShippingDesc());
                            }
                        }
                    }
                    if (bean.getSelectedPackagingFee() > 0) {
                        if (buffer.length() > 0) {
                            buffer.append(",");
                        }
                        buffer.append("包装费:￥" + bean.getSelectedPackagingFee());
                    }
                    if (!TextUtils.isEmpty(buffer.toString())) {
                        tv_discounts.setVisibility(View.VISIBLE);
                        tv_discounts.setText(buffer);
                    } else {
                        tv_discounts.setVisibility(View.GONE);
                    }
                }


                // 联盛团倒计时
                LinearLayout ll_promotion = helper.getView(R.id.ll_promotion);
                LinearLayout ll_time = helper.getView(R.id.ll_time);
//                if (bean.getChannelType() == 2 || bean.getChannelType() == 5) {
                if (bean.getChannelType() == 5 && bean.isShowPromotion()) {
                    LinearLayout ll_promotion_details = helper.getView(R.id.ll_promotion_details);
                    TextView tv_promotion_type = helper.getView(R.id.tv_promotion_type);
                    TextView tv_promotion_name = helper.getView(R.id.tv_promotion_name);
//                ImageView iv_promotion_more = helper.getView(R.id.iv_promotion_more);
                    ll_promotion.setVisibility(View.VISIBLE);

                    // 标识
                    if (!TextUtils.isEmpty(bean.getBgColor())
                            && !TextUtils.isEmpty(bean.getFontColor())
                            && !TextUtils.isEmpty(bean.getIconText())) {
                        tv_promotion_type.setVisibility(View.VISIBLE);
                        /*CornerBorderDrawable.setDrawable(tv_promotion_type,
                                SizeUtil.pxFormDip(3, getContext()),
                                Color.parseColor(bean.getBgColor()));
                        tv_promotion_type.setTextColor(Color.parseColor(bean.getFontColor()));
                        tv_promotion_type.setText(bean.getIconText());*/
                        if (bean.getGroupType() == 0) {
                            tv_promotion_type.setBackgroundResource(R.mipmap.cart_ziti_icon);
                        } else if (bean.getGroupType() == 1) {
                            tv_promotion_type.setBackgroundResource(R.mipmap.cart_kuaidi_icon);
                        } else if (bean.getGroupType() == 2) {
                            tv_promotion_type.setBackgroundResource(R.mipmap.cart_fuwu_icon);
                        }
                    } else {
                        tv_promotion_type.setVisibility(View.GONE);
                    }

//                    if (bean.getChannelType() == 2) {
//                        ll_time.setVisibility(View.GONE);
//                        tv_promotion_name.setText(bean.getMerchantName());
//                    } else {
                    ll_time.setVisibility(View.VISIBLE);
                    // 名称
                    tv_promotion_name.setText(bean.getPromotionName());
                    // 右侧 - 开始时间 | 结束时间
                    TextView tv_time_active_state = helper.getView(R.id.tv_time_active_state);
                    TimerWidget tw_time_active_timer = helper.getView(R.id.tw_time_active_timer);
                    if (bean.getProductGroups() != null && bean.getProductGroups().size() > 0) {
                        long time;
                        if (bean.getProductGroups().get(0).getPromotionStatus() == 4) {
                            tv_time_active_state.setText("距结束还剩");
                            time = bean.getProductGroups().get(0).getEndTime();
                        } else {
                            tv_time_active_state.setText("距开始还剩");
                            time = bean.getProductGroups().get(0).getStartTime();
                        }
                        tw_time_active_timer.startNew(time);
                        tw_time_active_timer.dynamicShow(new TimerWidget.DynamicConfig.Builder()
                                .setShowDay(time > 24 * 60 * 60 * 1000)
                                .setShowHour(true)
                                .setShowSecond(true)
                                .setShowMinute(true)
                                .build());
                        tw_time_active_timer.setOnCountdownEndListener(cv -> {
                            getShopcarInfo();
                        });
                    }
//                    }

                    ll_promotion_details.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            // 跳转_联盛团
                            if (showBack) {
                                start(new GroupFragment());
                            } else {
                                ((SupportFragment) getParentFragment()).start(new GroupFragment());
                            }
                        }
                    });
                } else {
                    ll_promotion.setVisibility(View.GONE);
                    ll_time.setVisibility(View.GONE);
                }

                // 去结算按钮 (各种状态)
                TextView tv_settlement = helper.getView(R.id.tv_settlement);
                tv_settlement.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                    }
                });
                if (bean.getChannelType() == 0
                        && bean.getProductGroups() != null
                        && bean.getProductGroups().size() > 0
                        && !bean.getProductGroups().get(0).isStoreState()) {
                    // 只有到家类型的店铺,才有休息中
                    tv_settlement.setBackgroundResource(R.drawable.shape_r20_gray_ccc_null);
                    tv_settlement.setText("门店休息中");
                } else if (bean.getDeliveryScopeFlag() == 0) {
                    tv_settlement.setBackgroundResource(R.drawable.shape_r20_gray_ccc_null);
                    tv_settlement.setText("超出配送范围");
                } else if (bean.getChannelType() == 5 && bean.getProductGroups() != null && bean.getProductGroups().size() > 0 && bean.getProductGroups().get(0).getPromotionStatus() != 4) {
                    tv_settlement.setBackgroundResource(R.drawable.shape_r20_gray_ccc_null);
                    tv_settlement.setText("活动未开始");
                } else if (bean.getProductGroups() != null && bean.getProductGroups().size() > 0
                        && (bean.getProductGroups().get(0).getMinPrice() - bean.getSummary().getBeforeAmount() - bean.getSelectedPackagingFee() > 0)) {
                    tv_settlement.setBackgroundResource(R.drawable.shape_r20_gray_ccc_null);
                    tv_settlement.setText(String.format("差¥%s起送", StringUtil.getPrice3(bean.getProductGroups().get(0).getMinPrice() - bean.getSummary().getBeforeAmount() - bean.getSelectedPackagingFee())));
                } else {
                    tv_settlement.setText("去结算");
                    if (!StringUtil.isEmpty(bean.getSummary().getCannotCheckoutReason())) {
                        if ("单品不送".equals(bean.getSummary().getCannotCheckoutReason())) {
                            tv_settlement.setText("单点不配送");
                        } else if ("未选必选品".equals(bean.getSummary().getCannotCheckoutReason())) {
                            tv_settlement.setText("未点必选品");
                        }
                    }
                    if (bean.getSummary().getTotalNum() > 0) {
                        tv_settlement.setBackgroundResource(R.drawable.shape_r20_red_ff4050_null);
                        tv_settlement.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                if (!StringUtil.isEmpty(bean.getSummary().getCannotCheckoutReason())) {
                                    if ("单品不送".equals(bean.getSummary().getCannotCheckoutReason())) {
                                        ToastUtil.alertCenter(getContext(), "该商品单点无法配送");
                                        return;
                                    } else if ("未选必选品".equals(bean.getSummary().getCannotCheckoutReason())) {
                                        ToastUtil.alertCenter(getContext(), "需添加【必选品】中的商品 才可以下单~");
                                        return;
                                    }
                                }
                                // 结算
                                if (bean.getSummary().getTotalNum() > 0) {
                                    // 验证库存
                                    getSettlementWithCheckStore(bean);
                                } else {
                                    ToastUtil.alertCenter(getContext(), "请选择商品");
                                }
                            }
                        });
                    } else {
                        tv_settlement.setBackgroundResource(R.drawable.shape_r20_gray_ccc_null);
                    }
                }
            }

            // 去结算区域是否显示
            LinearLayout ly_settlement_nav = helper.getView(R.id.ly_settlement_nav);
            if (bean.isOutOfCompass()) {
                ly_settlement_nav.setVisibility(View.VISIBLE);
            } else {
                if (bean.isFailure() || (mEditCB != null && mEditCB.isChecked())) {
                    ly_settlement_nav.setVisibility(View.GONE);
                } else {
                    ly_settlement_nav.setVisibility(View.VISIBLE);
                }
            }
        }

        // 接口请求 - 购物车点击勾选框
        @SuppressLint("CheckResult")
        public void updateCartAllGoods(List<CartListBean.MerchantList> checkTypeList, boolean isChecked) {
            if (checkTypeList == null || checkTypeList.size() == 0) {
                return;
            }
            DialogUtil.showYJGLoadingDialog(getContext());
            List<CartListBean.ProductGroups> pgList = new ArrayList<>();
            List<CartListBean.ProductList> productList = new ArrayList<>();
            for (CartListBean.MerchantList merchantList : checkTypeList) {
                pgList.addAll(merchantList.getProductGroups());
            }
            for (CartListBean.ProductGroups productGroups : pgList) {
                productList.addAll(productGroups.getProductList());
            }

            // 更改 已选和未选 集合数据
            //List<CartListBean.ProductList> productList = bean.getProductList();
            for (CartListBean.ProductList productL : productList) {
                if (isChecked) {
                    checkedList.add(productL.getItemId());
                    unCheckedList.remove(productL.getItemId());
                } else {
                    checkedList.remove(productL.getItemId());
                    unCheckedList.add(productL.getItemId());
                }
            }

            Map<String, Object> options = new HashMap<>();
            options.put("areaCode", ShareInfo.getInstance().getAreaCode());
            options.put("platformId", "3");
            options.put("checkedItemIds", checkedList);
            options.put("unCheckedItemIds", unCheckedList);
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .editItemCheck(options)
                    .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(o -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        // 刷新购物车列表
                        getShopcarInfo();
                    }, throwable -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        ToastUtil.alertCenter(getContext(), throwable.getMessage());
                        // 修改失败重置数据
                        notifyDataSetChanged();
                    });
        }

        public boolean isTypeAllChoice(CartListBean.MerchantList bean) {
            boolean isAllChoice = false;
            int channelType = bean.getChannelType();
            List<CartListBean.MerchantList> allList = mShopItemAdapter.getData();
            List<CartListBean.MerchantList> checkTypeList = new ArrayList<>();
            for (CartListBean.MerchantList mBean : allList) {
                if (mBean.getChannelType() == channelType) {
                    checkTypeList.add(mBean);
                }
            }

            List<CartListBean.ProductGroups> pgList = new ArrayList<>();
            List<CartListBean.ProductList> productList = new ArrayList<>();
            for (CartListBean.MerchantList merchantList : checkTypeList) {
                pgList.addAll(merchantList.getProductGroups());
            }
            for (CartListBean.ProductGroups productGroups : pgList) {
                productList.addAll(productGroups.getProductList());
            }

            int effectiveSum = 0;
            if (productList != null && productList.size() != 0) {
                // 不为0且有数据时，默认选中，如有未选中商品则为false
                isAllChoice = true;
                for (CartListBean.ProductList goodsVO : productList) {
                    if (!goodsVO.isChecked()) {
                        isAllChoice = false;
                    }
                    effectiveSum++;
                }
            }
            return isAllChoice && (effectiveSum != 0);
        }
    }

    /**
     * 二级 - 店铺 (同店铺多个商品)
     */
    class ProductGroupsAdapter extends BaseQuickAdapter<CartListBean.ProductGroups, BaseViewHolderExt> {

        private final CartListBean.MerchantList merchantbean;

        public ProductGroupsAdapter(@Nullable CartListBean.MerchantList bean, @Nullable List<CartListBean.ProductGroups> data) {
            super(R.layout.fragment_cart_classes, data);
            this.merchantbean = bean;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CartListBean.ProductGroups bean) {
            GoodsItemAdapter itemAdapter = new GoodsItemAdapter(merchantbean, bean);
            itemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
                switch (view.getId()) {
                    case R.id.ly_item:
                        // 跳转_商品详情
                        CartListBean.ProductList item = (CartListBean.ProductList) adapter.getItem(position);
                        if (showBack) {
//                            start(GoodsDetailFragment.newInstance(String.valueOf(item.getSeriesParentId())));
//                            GoodsDetailFragment.startFragment(CartFragment.this, String.valueOf(item.getSeriesParentId()));
                            ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(item.getSeriesParentId())));
                        } else {
//                            ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(item.getSeriesParentId())));
//                            GoodsDetailFragment.startFragment(CartFragment.this, String.valueOf(item.getSeriesParentId()));
                            ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(item.getSeriesParentId())));
                        }
                        break;
                }
            });

            // 店铺名称 - 是否展示店铺名称区域
            LinearLayout ll_shop_name = helper.getView(R.id.ll_shop_name);
            TextView tv_shop_name = helper.getView(R.id.tv_shop_name);
            View view_top_line = helper.getView(R.id.view_top_line);
            View view_shop_name_line = helper.getView(R.id.view_shop_name_line);
            if (bean.getShowStoreFlag() == 1) {
                if (helper.getAdapterPosition() == 0) {
                    view_top_line.setVisibility(View.GONE);
                } else {
                    view_top_line.setVisibility(View.VISIBLE);
                }
                view_shop_name_line.setVisibility(View.GONE);
                ll_shop_name.setVisibility(View.VISIBLE);
                if (merchantbean.isFailure()) {
                    tv_shop_name.setText("失效商品");
                } else {
                    tv_shop_name.setText(bean.getStoreName());
                }
            } else {
                view_top_line.setVisibility(View.GONE);
                view_shop_name_line.setVisibility(View.GONE);
                ll_shop_name.setVisibility(View.GONE);
            }

            // 配仓
            TextView tv_warehouse_name = helper.getView(R.id.tv_warehouse_name);
            if (!TextUtils.isEmpty(bean.getWarehouseName()) && !TextUtils.equals("默认仓", bean.getWarehouseName())) {
                tv_warehouse_name.setVisibility(View.VISIBLE);
                tv_warehouse_name.setText(bean.getWarehouseName());
            } else {
                tv_warehouse_name.setVisibility(View.GONE);
            }

            // 促销
            LinearLayout ll_promotion = helper.getView(R.id.ll_promotion);
            CouponView cv_promotion_type = helper.getView(R.id.cv_promotion_type);
//            TextView tv_promotion_name = helper.getView(R.id.tv_promotion_name);
            TextView tv_promotion_go = helper.getView(R.id.tv_promotion_go);
            if (!merchantbean.isFailure() && bean.getPromotion() != null) {
                ll_promotion.setVisibility(View.VISIBLE);
                CartListBean.PromotionBean promotion = bean.getPromotion();
                cv_promotion_type
                        .setPromotionType(promotion.getPromotionType())
                        .setLeftText(promotion.getPromIconText())
                        .setRigthText(promotion.getDisplayName());
                // 去凑单
                if (!TextUtils.isEmpty(promotion.getPromTips())) {
                    tv_promotion_go.setVisibility(View.VISIBLE);
                    tv_promotion_go.setText(promotion.getPromTips());
                    ll_promotion.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            // 跳转_促销活动页
                            if (showBack) {
                                start(PromotionGoodsFragment.newInstance("" + bean.getPromotion().getPromotionId(), "" + bean.getStoreId()));
                            } else {
                                ((SupportFragment) getParentFragment()).start(PromotionGoodsFragment.newInstance("" + bean.getPromotion().getPromotionId(), "" + bean.getStoreId()));
                            }
                        }
                    });
                } else {
                    tv_promotion_go.setVisibility(View.GONE);
                }
            } else {
                ll_promotion.setVisibility(View.GONE);
            }

            // 标识 - 根据类型获取背景色
            TextView tv_shop_type = helper.getView(R.id.tv_shop_type);
//            if (merchantbean.getChannelType() == 2 || merchantbean.getChannelType() == 5 || merchantbean.isFailure()) {
            if (merchantbean.getChannelType() == 5 || merchantbean.isFailure()) {
                tv_shop_type.setVisibility(View.GONE);
            } else {
                if (!TextUtils.isEmpty(merchantbean.getBgColor())
                        && !TextUtils.isEmpty(merchantbean.getFontColor())
                        && !TextUtils.isEmpty(merchantbean.getIconText())) {
                    tv_shop_type.setVisibility(View.VISIBLE);
                    if ("Plus会员店".equals(merchantbean.getIconText())) {
                        tv_shop_type.setBackgroundResource(R.drawable.bg_plus_type_bg);
                    } else {
                        CornerBorderDrawable.setDrawable(tv_shop_type,
                                SizeUtil.pxFormDip(3, getContext()),
                                Color.parseColor(merchantbean.getBgColor()));
                    }
                    tv_shop_type.setTextColor(Color.parseColor(merchantbean.getFontColor()));
                    if (merchantbean.getOperateType() == 2) {
                        tv_shop_type.setBackgroundResource(R.mipmap.cart_quanqiu_icon);
                    } else {
                        tv_shop_type.setText(merchantbean.getIconText());
                    }
                } else {
                    tv_shop_type.setVisibility(View.GONE);
                }
            }

            helper.setOnCheckedChangeListener(R.id.cb_all_choice, null)// 重置监听状态，重复提交，必须在所有状态修改之前操作
                    .setGone(R.id.cb_all_choice, !merchantbean.isFailure())
                    .setChecked(R.id.cb_all_choice, bean.isAllChoice())
                    .setGone(R.id.iv_more, !merchantbean.isFailure())
                    .setGone(R.id.tv_cart_clear_failure, merchantbean.isFailure())
                    .setOnCheckedChangeListener(R.id.cb_all_choice, (buttonView, isChecked) -> {
                        // 单个店铺全选
                        updateCartAllGoods(bean, isChecked);
                    })
                    .addOnClickListener(R.id.ll_store_details, R.id.tv_cart_clear_failure);
            CheckBox cb_all_choice = helper.getView(R.id.cb_all_choice);
            cb_all_choice.setButtonDrawable(merchantbean.getCartTypeCheck());

            // 商品列表
            NoRecyclerView mClassesListRV = helper.getView(R.id.rv_classes_list);
            mClassesListRV.setLayoutManager(new LinearLayoutManager(getContext()));
            mClassesListRV.setAdapter(itemAdapter);
        }

        // 接口请求 - 购物车点击勾选框
        @SuppressLint("CheckResult")
        public void updateCartAllGoods(CartListBean.ProductGroups bean, boolean isChecked) {
            if (bean == null) {
                return;
            }

            DialogUtil.showYJGLoadingDialog(getContext());

            // 更改 已选和未选 集合数据
            List<CartListBean.ProductList> productList = bean.getProductList();
            for (CartListBean.ProductList productL : productList) {
                if (isChecked) {
                    checkedList.add(productL.getItemId());
                    unCheckedList.remove(productL.getItemId());
                } else {
                    checkedList.remove(productL.getItemId());
                    unCheckedList.add(productL.getItemId());
                }
            }

            Map<String, Object> options = new HashMap<>();
            options.put("areaCode", ShareInfo.getInstance().getAreaCode());
            options.put("platformId", "3");
            options.put("checkedItemIds", checkedList);
            options.put("unCheckedItemIds", unCheckedList);
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .editItemCheck(options)
                    .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribeOn(Schedulers.io())
                    .subscribe(o -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        // 刷新购物车列表
                        getShopcarInfo();
                    }, throwable -> {
                        DialogUtil.dismissYJGLoadingDialog();
                        ToastUtil.alertCenter(getContext(), throwable.getMessage());
                        // 修改失败重置数据
                        notifyDataSetChanged();
                    });
        }

        /**
         * 三级 - 商品
         */
        class GoodsItemAdapter extends BaseQuickAdapter<CartListBean.ProductList, BaseViewHolderExt> {

            private final CartListBean.MerchantList merchantbean;
            private final CartListBean.ProductGroups productGroupsBean;

            public GoodsItemAdapter(@Nullable CartListBean.MerchantList bean, CartListBean.ProductGroups pgBean) {
                super(R.layout.fragment_cart_classes_item, pgBean.getProductList());
                this.merchantbean = bean;
                this.productGroupsBean = pgBean;
            }

            @Override
            protected void convert(@NonNull BaseViewHolderExt helper, CartListBean.ProductList item) {

                // 赠品，换购，选择规格，套餐，甲方确认这期不做

                helper.setGone(R.id.tv_failure_state, merchantbean.isFailure())
                        .setText(R.id.tv_failure_state, item.getDisabledReason())
                        .setVisible(R.id.cb_item_choice, !merchantbean.isFailure())
                        .setVisible(R.id.ly_buy_widget, !merchantbean.isFailure());

                // 规格
                TextView tv_standards = helper.getView(R.id.tv_standards);
                if (item.getPropertyTags() != null && item.getPropertyTags().size() != 0) {
                    tv_standards.setVisibility(View.VISIBLE);
                    ArrayList<String> itemIds = new ArrayList<>();
                    String itemIdsString = "";
                    for (CartListBean.PropertyTagsBean ptBean : item.getPropertyTags()) {
                        if (!TextUtils.isEmpty(ptBean.getValue())) {
                            itemIds.add(ptBean.getValue());
                        }
                    }
                    itemIdsString = TextUtils.join(",", itemIds);
                    if (!TextUtils.isEmpty(item.getCheckProductAttr())) {
                        tv_standards.setText(itemIdsString + "," + item.getCheckProductAttr());
                    } else {
                        tv_standards.setText(itemIdsString);

                    }

                } else {
                    if (!TextUtils.isEmpty(item.getCheckProductAttr())) {
                        tv_standards.setText(item.getCheckProductAttr());
                        tv_standards.setVisibility(View.VISIBLE);
                    } else {
                        tv_standards.setVisibility(View.GONE);
                    }
                }
                // 金额
                TextView tv_price = helper.getView(R.id.tv_price);
                BigDecimalUtils.format(tv_price, item.getPrice() + "", 12);

                helper.loadImage(R.id.iv_goods_picture, getContext(), item.getPicUrl())
                        .setText(R.id.tv_goods_title, item.getName())
                        //.setGone(R.id.tv_promotions_special, !TextUtils.isEmpty(promotionBatch))
                        //.setText(R.id.tv_promotions_special, promotionBatch)
                        //.setText(R.id.tv_promotions_offer, promotionOffer)
                        //.setGone(R.id.tv_promotions_offer, !TextUtils.isEmpty(promotionOffer))
                        //.setText(R.id.tv_promotions_integral, promotionIntegral)
                        //.setGone(R.id.tv_promotions_integral, !TextUtils.isEmpty(promotionIntegral))
                        //.setVisible(R.id.ly_active_sum, !item.isRemoved())
                        .setChecked(R.id.cb_item_choice, item.isChecked())
                        .addOnClickListener(R.id.ly_item);
                CheckBox cb_item_choice = helper.getView(R.id.cb_item_choice);
                cb_item_choice.setButtonDrawable(merchantbean.getCartTypeCheck());

                // 限购
                // .setText(R.id.tv_limit, String.format("限购%d件", item.getLimitCount()))
                // .setVisible(R.id.tv_limit, item.getLimitCount() > 0 && item.getLimitCount() <= 99 && !item.isRemoved())

                BuyWidgetCart buyWidget = helper.getView(R.id.ly_buy_widget);

                buyWidget.setMinPurchaseQty(1);
                buyWidget.setStep(1);
                buyWidget.setIsEdit(true);
                buyWidget.setBaseFragment(CartFragment.this);
                if (item.getMinPurchaseQty() > 1 && item.getMinPurchaserTurn() == 1) {
                    buyWidget.setMinPurchaseQty(item.getMinPurchaseQty());
                    if (item.getMultiple() == 1) {
                        buyWidget.setStep(item.getMinPurchaseQty());
                    }
                    buyWidget.setBuyMin(0);
                }

                buyWidget.setOnChangeValueListener(null);// 重置监听状态，重复提交，必须在所有状态修改之前操作
                //设置库存最大值
                //buyWidget.setInventory(item.getLimitCount() > 0 ? item.getLimitCount() : item.getStore());
                //buyWidget.setBuyMax(item.getStore());
                buyWidget.setCurrentNumber(item.getNum());
                buyWidget.setOnChangeValueListener((value, position) -> {
                    updateGoodNum(item, buyWidget.getNumber());
                });
                buyWidget.setOnWarnListener(new BuyWidgetCart.OnSimpleWareListener() {
                    @Override
                    public void onWarningForInventory(int inventory) {
                        super.onWarningForInventory(inventory);
                        ToastUtil.alertCenter(getContext(), "您当前所购买的商品，已超出活动档期内可购买数量");
                    }

                    @Override
                    public void onWarningForBuyMax(int max) {
                        super.onWarningForBuyMax(max);
                        ToastUtil.alertCenter(getContext(), "已超过最大库存数量");
                    }

                    @Override
                    public void onWarningForBuyMin(int min) {
                        super.onWarningForBuyMin(min);
                        removeClassesItemIfNeed(helper.getAdapterPosition(), item);
                    }
                });

                helper.setOnClickListener(R.id.rl_delete, v -> {
                    new PromptNewPopup(getContext())
                            .setContent("确定要删除此商品？")
                            .setLeftText("我再想想")
                            .setRightText("删除")
                            .withRightClick(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    String itemIds = item.getItemId();
                                    deleteGoodsItem(false, itemIds);
                                }
                            })
                            .showPopupWindow();
                });
                helper.setOnCheckedChangeListener(R.id.cb_item_choice, (buttonView, isChecked) -> {
                    if (isChecked) {
                        checkedList.add(item.getItemId());
                        unCheckedList.remove(item.getItemId());
                    } else {
                        checkedList.remove(item.getItemId());
                        unCheckedList.add(item.getItemId());
                    }
                    updateCartGoods();
                });
            }

            // 确定删除商品弹窗
            public void removeClassesItemIfNeed(int position, CartListBean.ProductList goodsVO) {
                new PromptNewPopup(getContext())
                        .setImg()
                        .setContent("确定要删除此商品？")
                        .setLeftText("取消")
                        .setRightText("确定")
                        .withRightClick(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String itemIds = goodsVO.getItemId();
                                deleteGoodsItem(false, itemIds);
                            }
                        })
                        .showPopupWindow();
            }

            // 修改商品数量
            @SuppressLint("CheckResult")
            private void updateGoodNum(CartListBean.ProductList productList, int num) {
                DialogUtil.showYJGLoadingDialog(getContext());

                Map<String, Object> options = new HashMap<>();
                ShareInfo info = ShareInfo.getInstance();
                options.put("areaCode", info.getAreaCode());
                options.put("platformId", "3");
                options.put("itemId", productList.getItemId());
                options.put("mpId", productList.getMpId());
                options.put("num", num);
                RetrofitClient.getInstance()
                        .getNewApiService()
                        .editItemNumQ(options)
                        .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribeOn(Schedulers.io())
                        .subscribe(o -> {
                            DialogUtil.dismissYJGLoadingDialog();
                            // 刷新购物车列表
                            if (o.getCode() != 0) {
                                ToastUtil.alertCenter(getContext(), o.getMessage());
                            }
                            getShopcarInfo();
                        }, throwable -> {
                            DialogUtil.dismissYJGLoadingDialog();
                            ToastUtil.alertCenter(getContext(), throwable.getMessage());
                            // 修改失败重置数据
                            notifyDataSetChanged();
                        });
            }

            // 点击勾选框
            @SuppressLint("CheckResult")
            private void updateCartGoods() {
                DialogUtil.showYJGLoadingDialog(getContext());

                Map<String, Object> options = new HashMap<>();
                ShareInfo info = ShareInfo.getInstance();
                options.put("areaCode", info.getAreaCode());
                options.put("platformId", "3");
                options.put("checkedItemIds", checkedList);
                options.put("unCheckedItemIds", unCheckedList);
                RetrofitClient.getInstance()
                        .getNewApiService()
                        .editItemCheck(options)
                        .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribeOn(Schedulers.io())
                        .subscribe(o -> {
                            DialogUtil.dismissYJGLoadingDialog();
                            if (!TextUtils.isEmpty(o.getErrorMessage())) {
                                ToastUtil.alertCenter(getContext(), o.getErrorMessage());
                            }
                            // 刷新购物车列表
                            getShopcarInfo();
                        }, throwable -> {
                            DialogUtil.dismissYJGLoadingDialog();
                            ToastUtil.alertCenter(getContext(), throwable.getMessage());
                            // 修改失败重置数据
                            notifyDataSetChanged();
                        });
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        isToLogin = true;
    }

}
