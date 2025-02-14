package cn.walmart.app.wemcart.fragment;


import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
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
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.amap.api.maps2d.model.LatLng;
import com.blankj.utilcode.util.ConvertUtils;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.mcxtzhang.swipemenulib.SwipeMenuLayout;
import com.nostra13.universalimageloader.utils.L;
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
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.HttpObserver2;
import cn.walmart.app.base.network.HttpSchedulers;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.shimmerlayout.Skeleton;
import cn.walmart.app.shimmerlayout.SkeletonScreen;
import cn.walmart.app.wemcart.CartConstant;
import cn.walmart.app.wemcart.bean.NewCartBean;
import cn.walmart.app.wemcart.dialog.AutoDismissDialog;
import cn.walmart.app.wemcart.dialog.CouponDecDialog;
import cn.walmart.app.wemcart.dialog.DiscountDetailsDialog;
import cn.walmart.app.wemcart.dialog.SwitchYtaiDialog;
import cn.walmart.app.wemcart.model.ItemDeliveryBean;
import cn.walmart.app.wemcart.model.ItemList;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemmodel.ItemNumList;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExtCoupon;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.AddressChangeSuccessEvent;
import cn.walmart.app.wemmodel.event.CartNumberEvent;
import cn.walmart.app.wemmodel.event.MainTabSelectEvent;
import cn.walmart.app.wemorder.order.platform.bean2.CartErrorBean;
import cn.walmart.app.wemother.CmsFormatFragment;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemother.address.fragment.AddressEditFragment;
import cn.walmart.app.wemother.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.wemother.checkout.bean.WalmartCheckoutBean;
import cn.walmart.app.wemother.checkout.fragment.HomeCheckoutFragment;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.wemother.group.GroupFragment;
import cn.walmart.app.wemother.improveorder.ImproveOrderFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemusercenter.dialog.PromptNewPopup;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.ClickUtil;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.FastClickUtils;
import cn.walmart.app.wemutil.MoneyTextUtils;
import cn.walmart.app.wemutil.PriceTextUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.network.NetworkEvent;
import cn.walmart.app.wemwidget.SoftKeyBoardListener;
import cn.walmart.app.wemwidget.business.BuyWidgetCart;
import cn.walmart.app.wemwidget.popup.PromptCartWeightPopup;
import cn.walmart.app.wemwidget.recyclerview.NoRecyclerView;
import cn.walmart.app.wemwidget.view.CartEmptyView;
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
//    @BindView(R.id.rv_goods_list)
//    RecyclerView mGoodsListRV;

    //    @BindView(R.id.iv_all_choice_del)
//    ImageView ivAllChoiceDel;
//    @BindView(R.id.tv_all_choice_del)
//    TextView tvAllChoiceDel;
//    @BindView(R.id.tv_bot_all_del)
//    TextView tvBotAllDel;
//    @BindView(R.id.rl_bot_all_del)
//    RelativeLayout rlBotAllDel;
    @BindView(R.id.tv_cart_coupon_title)
    TextView tv_cart_coupon_title;
    @BindView(R.id.couon_dec)
    ImageView couon_dec;
    @BindView(R.id.ticket_type)
    TextView ticket_type;
    @BindView(R.id.tv_cart_locate)
    TextView tv_cart_locate;
    //    @BindView(R.id.iv_plus_icon)
//    ImageView iv_plus_icon;
//    @BindView(R.id.rl_plus_vip_view)
//    RelativeLayout rl_plus_vip_view;
//    @BindView(R.id.fl_close_vip)
//    RelativeLayout fl_close_vip;
//    @BindView(R.id.tv_open_plus_vip)
//    TextView tv_open_plus_vip;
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
    @BindView(R.id.rv_list_oneAll)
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
    //大于2项显示查看更多
    @BindView(R.id.show_more_invalid)
    TextView show_more_invalid;
    @BindView(R.id.ll_cartView)
    LinearLayout ll_cartView;

    //    private CartShopItemAdapter mShopItemAdapter;   // 购物车最外层适配器
    private boolean showBack;
    private final int outOfCompassFirstPosition = 0;  // 不在配送范围商品 - 首位位置
    private final int expireGrouponFirstPosition = 0;  // 联盛团过期商品 - 首位位置
    private final boolean outOfCompassIsFold = false; // 不在配送范围商品 - 是否折叠状态
    private final boolean expireGrouponIsFold = false; // 联盛团过期商品 - 是否折叠状态

    private final boolean isDelChecked = false; // 是否选中删除的全选
    private boolean isToLogin = false; // 兼容一下从登录页返回的情况
    private boolean isCouponGoods;//券商品
    String TAG = "购物车";
    private DiscountDetailsDialog discountDetailsDialog;
    private SoftKeyBoardListener mSoftKeyBoardListener;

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

    private SkeletonScreen skeletonScreen;
    private boolean isSkeletonScreenShowing = false;

    //骨架屏
    private void starShimmerLayout() {
        skeletonScreen = Skeleton.bind(ll_cartView)
                .load(R.layout.layout_cart_layout_skeleton)
                .angle(0)
                .shimmer(false)
                .duration(1200)
                .color(R.color.color_F3F5F6)
                .show();
        isSkeletonScreenShowing = true;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        LocationManager.getInstance().addLocationHandler(this);
        starShimmerLayout();
        mRefreshLy.setEnableRefresh(true);
        mRefreshLy.setEnableLoadMore(false);
        EventBus.getDefault().register(this);
        mRefreshLy.setOnRefreshListener(refreshLayout -> {
            getShopcarInfo();
        });
        mRefreshLy.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    hideSoftInput();

                }
                return false;
            }
        });
        mGobackLy.setVisibility(showBack ? View.VISIBLE : View.GONE);
//        firstItemAdapter = new FirstItemAdapter(mList);
        bindEmptyView();
        rvListOne.setNestedScrollingEnabled(false);
        rvListOne.setHasFixedSize(true);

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
                if (!ClickUtil.getInstance().canViewClick(view)){
                    return;
                }

                doChoiceAll(-1, cb_item_choice.isChecked());

            }
        });
        RxJavaPlugins.setErrorHandler(Functions.emptyConsumer());

        Drawable drawable = pay_detail.getCompoundDrawables()[2];
        if (drawable != null) {
            int maxDrawableSize = (int) (pay_detail.getTextSize() * 0.8); // 这里设置Drawable最大边的大小为文本大小的0.8倍，可根据需要调整
            int drawableWidth = drawable.getIntrinsicWidth();
            int drawableHeight = drawable.getIntrinsicHeight();
            float aspectRatio = (float) drawableWidth / drawableHeight;
            int newWidth, newHeight;
            if (drawableWidth > drawableHeight) {
                newWidth = maxDrawableSize;
                newHeight = (int) (maxDrawableSize / aspectRatio);
            } else {
                newHeight = maxDrawableSize;
                newWidth = (int) (maxDrawableSize * aspectRatio);
            }
            drawable.setBounds(0, 0, newWidth, newHeight);
            drawable.setColorFilter(pay_detail.getCurrentTextColor(), PorterDuff.Mode.SRC_IN);
            pay_detail.setCompoundDrawables(null, null, drawable, null);
        }

        mSoftKeyBoardListener = new SoftKeyBoardListener(requireActivity());
        mSoftKeyBoardListener.setListener(new SoftKeyBoardListener.OnSoftKeyBoardChangeListener() {
            @Override
            public void keyBoardShow(int height) {
                BuyWidgetCart focusedBuyWidget = mFocusedBuyWidget;
                if (focusedBuyWidget == null) {
                    return;
                }
                View itemView = focusedBuyWidget;
                while (!(itemView.getParent() instanceof RecyclerView)) {
                    itemView = (View) itemView.getParent();
                }
                // 顶部遮挡
                int[] outLocation = {0, 0};
                itemView.getLocationInWindow(outLocation);
                int itemViewY = outLocation[1];
                scroll.getLocationInWindow(outLocation);
                RecyclerView.ViewHolder holder = rvListOne.findViewHolderForAdapterPosition(0);
                if (holder == null) {
                    return;
                }
                View wholeItem = holder.itemView;
                View subHeaderItem = wholeItem.findViewById(R.id.rl_store_type);
                if (subHeaderItem == null) {
                    return;
                }
                int realTop = subHeaderItem.getHeight() + outLocation[1] + ConvertUtils.dp2px(8);
                if (realTop > itemViewY) {
                    scroll.smoothScrollBy(0, itemViewY - realTop);
                }
            }

            @Override
            public void keyBoardHide(int height) {
                BuyWidgetCart focusedBuyWidget = mFocusedBuyWidget;
                if (focusedBuyWidget != null) {
                    focusedBuyWidget.clearEditorFocus();
                    focusedBuyWidget.tryNotify();
                    mFocusedBuyWidget = null;
                }
            }
        });

    }

    /**
     * 进入页面上报
     */
    private void upStarEventPoint() {
        Path path = getPath();
        Log.d("===进入上报传参==", "==" + new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageViewPoint(true, path, null);

    }

    /**
     * 页面离开上报
     */
    private void upEndEventPoint() {
        Path path = getPath();
        Log.d("===离开上报传参==", "==" + new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageLeavePoint(path, null);
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ll_cart_locate)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f6f7fb)
                .init();
        tv_cart_locate.setText(ShareInfo.getInstance().getAddress(true));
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
        upStarEventPoint();

    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        upEndEventPoint();

    }

    CouponDecDialog dialog;

    private void showCouponDecDialog() {
        if (TextUtils.isEmpty(mCouonDec)) {
            return;
        }
        dialog = new CouponDecDialog(getContext(), mCouonDec);
        dialog.setCanceledOnTouchOutside(true);
        dialog.setCancelable(true);
        if (!dialog.isShowing()) {
            dialog.show();
        }
    }

    AutoDismissDialog autoDismissDialog;

    private void showAutoDismissDialog() {

        autoDismissDialog = new AutoDismissDialog(getContext());
        autoDismissDialog.setCanceledOnTouchOutside(false);
        autoDismissDialog.setCancelable(false);

        if (!autoDismissDialog.isShowing()) {
            autoDismissDialog.show();
        }
    }

    //优惠券描述
    String mCouonDec;

    @Nullable
    private BuyWidgetCart mFocusedBuyWidget;

    @OnClick({R.id.iv_goback, R.id.ll_cart_locate, R.id.go_pay, R.id.couon_dec, R.id.btn_invalid_delete, R.id.show_more_invalid, R.id.cb_edit, R.id.pay_detail})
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
            case R.id.couon_dec:
                //优惠券描述
                showCouponDecDialog();
                break;
            case R.id.cb_edit:
                List<ItemList> itemdeleteList = new ArrayList<>();

                for (int i = 0; i < checkedList.size(); i++) {
                    ItemList item = new ItemList(checkedList.toArray()[i] + "");
                    itemdeleteList.add(item);
                }
                if (itemdeleteList.isEmpty()) {
                    ToastUtil.alertCenter(getContext(), "请先选择商品");
                    return;
                }
                // 编辑 - 底部删除
                new PromptNewPopup(getContext())
                        .setTitle("删除已勾选的商品")
                        .setLeftText("取消")
                        .setRightText("删除")
                        .withRightClick(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                doDeleteAll(itemdeleteList);
                            }
                        })
                        .setOutSideDismiss(false)
                        .showPopupWindow();
                break;
            case R.id.ll_cart_locate:
                if (FastClickUtils.isCanClick()) {
                    ((SupportFragment) getParentFragment()).start(new ShopAddressSelectFragment());
                }
                break;
            case R.id.show_more_invalid:
                if (show_more_invalid.getText().toString().contains("查看更多")) {
                    show_more_invalid.setText("收起");
                    Drawable drawable = getResources().getDrawable(R.mipmap.jiantou_xiangshang_icon);
                    drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
                    show_more_invalid.setCompoundDrawables(null, null, drawable, null);
                    if (invalidProductItemAdapter != null) {
                        List<NewCartBean.InvalidItemBean> tempList = new ArrayList<>();
                        if (cartBean != null && cartBean.getInvalidItemList() != null && cartBean.getInvalidItemList().size() > 0) {
                            tempList = cartBean.getInvalidItemList();
//                            if (invalidProductItemAdapter.getData().size() > 2) {
//                                tempList.addAll(1, invalidProductItemAdapter.getData());
//                            } else {
//                                if (invalidProductItemAdapter.getData().size() > 0) {
//                                    tempList.addAll(invalidProductItemAdapter.getData());
//                                }
//                            }
                            invalidProductItemAdapter.replaceData(tempList);
                        }
                    }
                } else {
                    show_more_invalid.setText("查看更多");
                    if (invalidProductItemAdapter != null) {
                        List<NewCartBean.InvalidItemBean> tempList = new ArrayList<>();
                        if (cartBean != null && cartBean.getInvalidItemList() != null && cartBean.getInvalidItemList().size() > 0) {
                            if (cartBean.getInvalidItemList().size() > 2) {
                                tempList.add(cartBean.getInvalidItemList().get(0));
                                tempList.add(cartBean.getInvalidItemList().get(1));
                            } else {
                            }
                            invalidProductItemAdapter.replaceData(tempList);
                        }
                    }
                    Drawable drawable = getResources().getDrawable(R.mipmap.jiantou_xiangxia_icon);
                    drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
                    show_more_invalid.setCompoundDrawables(null, null, drawable, null);
                }
                break;
            case R.id.btn_invalid_delete:
                //清空失效商品

                new PromptNewPopup(getContext())
                        .setContent("确定清空所有失效商品")
                        .setLeftText("取消")
                        .setRightText("清空")
                        .withRightClick(new View.OnClickListener() {
                            @SuppressLint("CheckResult")
                            @Override
                            public void onClick(View v) {
                                if (mInvalidItemList != null) {
                                    List<Map<String, String>> itemList = mInvalidItemList.stream()
                                            .map(invalidItemBean -> {
                                                Map<String, String> map = new HashMap<>();
                                                map.put("itemId", invalidItemBean.getItemId());
                                                return map;
                                            })
                                            .collect(Collectors.toList());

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
                                                mInvalidItemList = null;
                                                DialogUtil.dismissYJGLoadingDialog();
                                                // 刷新购物车列表
                                                getShopcarInfo();
                                                EventBus.getDefault().post(new CartNumberEvent());
                                            }, throwable -> {
                                                DialogUtil.dismissYJGLoadingDialog();
                                                getShopcarInfo();
                                                ToastUtil.alertCenter(getContext(), throwable.getMessage());
                                                // 修改失败重置数据
                                            });
                                }
                            }
                        })
                        .setOutSideDismiss(false)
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
                ((SupportFragment) getParentFragment()).start(HomeCheckoutFragment.newInstance(bean, BuriedPointConstantPath.cart, "购物车"));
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
                    case "130193":
                        showAutoDismissDialog();
//                        confirmCancelCatDialog("您购买的商品在当前区域库存不足");
                        break;
                    case "130213":
                        showAutoDismissDialog();
//                        confirmCancelCatDialog("您购买的商品在当前区域库存不足");
                        break;
                    case "130309":
                        showAutoDismissDialog();
//                        confirmCancelCatDialog("您购买的商品在当前区域库存不足");
                        break;
                    case "130211":
                        // 130193、 130309 、 130213、 130211
                        //您购买的商品价格发生了变化，请重新确认
                        showAutoDismissDialog();
//                        confirmCancelCatDialog(message);
                        break;

                    case "130308":
                        List<CartErrorBean> bean = JSONArray.parseArray(data, CartErrorBean.class);
                        if (bean != null && bean.size() > 0) {

                            CartErrorBean cartErrorBean = bean.get(0);
                            if (cartErrorBean.getCanSubmit() != 1) {
                                //超重
                                if (bean.size() == 1 && cartErrorBean.getGroupList() != null) {
                                    //单业态订单商品总重：30.99kg，已超过20.99kg
                                    //请调整购物车
                                    if (cartErrorBean.getOverWeight() == 1) {
                                        List<CartErrorBean.GroupListBean> groupListBean = cartErrorBean.getGroupList();

                                        if (cartErrorBean.getMultiGroup() == 0) {
//                                            availableGrossWeight": 0, // 重量限制， 非全球购时有值，全球购为 null
                                            //   "subGrossWeight": 0, // 汇总的商品重量
                                            //"overGrossWeight": 0, // 超过的重量
                                            confirmOwenWeightDialog("超重提示", "订单商品总重：" +
                                                    MoneyTextUtils.toMoney2(groupListBean.get(0).getSubGrossWeight()) + "kg，已超过" + MoneyTextUtils.toMoney2(groupListBean.get(0).getOverGrossWeight()) + "kg\n" +
                                                    "请调整购物车"
                                            );
                                        } else {
                                            try {
//                                                StringBuffer stringBuffer = new StringBuffer();
                                                String name1 = "", content1 = "", name2 = "", content2 = "", name3 = "", content3 = "";
                                                for (int i = 0; i < groupListBean.size(); i++) {
                                                    if (groupListBean.get(i).getGroup().equals("极速达")) {
                                                        name1 = groupListBean.get(i).getGroup();
                                                        content1 = "单笔订单可配送总重：" + MoneyTextUtils.toMoney2(groupListBean.get(i).getAvailableGrossWeight()) + "kg，已超"
                                                                + MoneyTextUtils.toMoney2(groupListBean.get(i).getOverGrossWeight()) + "kg";
//                                                        stringBuffer.append(groupListBean.get(i).getGroup()
//                                                                + "单笔订单可配送总重：" + groupListBean.get(i).getSubGrossWeight() + "kg，已超" + groupListBean.get(0).getOverGrossWeight() + "kg\n");
                                                    } else if (groupListBean.get(i).getGroup().equals("准时达")) {
                                                        name2 = groupListBean.get(i).getGroup();
                                                        content2 = "单笔订单可配送总重：" + MoneyTextUtils.toMoney2(groupListBean.get(i).getAvailableGrossWeight()) + "kg，已超"
                                                                + MoneyTextUtils.toMoney2(groupListBean.get(i).getOverGrossWeight()) + "kg";
//                                                        stringBuffer.append(groupListBean.get(i).getGroup() + " 单笔订单可配送总重：" + groupListBean.get(i).getSubGrossWeight() + "kg，已超" + groupListBean.get(0).getOverGrossWeight() + "kg\n");
                                                    } else {
                                                        name3 = groupListBean.get(i).getGroup();
                                                        content3 = "单笔订单可配送冷藏/冷冻重量：" + MoneyTextUtils.toMoney2(groupListBean.get(i).getAvailableGrossWeight()) + "kg，已超"
                                                                + MoneyTextUtils.toMoney2(groupListBean.get(i).getOverGrossWeight()) + "kg";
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

        Log.i("结算单", "end");
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onAddressChangeSuccess(AddressChangeSuccessEvent event) {
        switch (event.getType()) {
            case AddressChangeSuccessEvent.TYPE_CHANGE_SUCCESS:
                //修改地址成功
                Log.v("===购物车==", "接收修改地址成功");
                getShopcarInfo();
                break;
        }
    }


    /**
     * 编辑 - 底部删除 (删除全部选中商品)
     */
    @SuppressLint("CheckResult")
    public void doDeleteAll(List<ItemList> itemList) {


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
                    EventBus.getDefault().post(new CartNumberEvent());
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                    // 修改失败重置数据
                });

    }

    boolean[] state;

    private boolean getAllCheckState(int size, int position, boolean isChecked) {
        try {
//            int totalNum = 0;
//            int checkNum = 0;

//            if (firstItemAdapter != null) {
//                totalNum = size;
            state[position] = isChecked;

//            }
            for (int s = 0; s < size; s++) {
                if (!state[s]) {
                    return false;
                }

            }
            return true;
//            L.e("YAN" + "totalNum" + totalNum + "checkNum=" + checkNum);
//
//            if (totalNum != 0) {
//                if (totalNum == checkNum) {
//                    L.e("YAN" + "totalNum" + totalNum + "checkNum=" + checkNum);
//                    return true;
//                }
//            }
//            if (cartBean != null) {
//                int totalNum = 0;
//                int checkNum = 0;
//                for (int i = 0; i < cartBean.getCartStoreList().size(); i++) {
//                    for (int k = 0; k < cartBean.getCartStoreList().get(i).getCartStoreHermesList().size(); k++) {
//                        totalNum += cartBean.getCartStoreList().get(i).getCartStoreHermesList().get(k).getItemList().size();
//                        for (int m = 0; m < cartBean.getCartStoreList().get(i).getCartStoreHermesList().get(k).getItemList().size(); m++) {
//                            if (cartBean.getCartStoreList().get(i).getCartStoreHermesList().get(k).getItemList().get(m).getChecked() == 1) {
//                                checkNum += 1;
//                            }
//                        }
//                    }
//
//                }
//                if (totalNum != 0) {
//                    if (totalNum == checkNum) {
//                        return true;
//                    }
//                }
//            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return cb_item_choice.isChecked();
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
//        DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();

        options.put("activityPlatform", 1);
        options.put("checked", check ? 1 : 0);
        options.put("businessType", 1);
        options.put("positioner", ShareInfo.getInstance().getPositioner());
        options.put("itemIdList", getItemList(isALL));
        RetrofitClient.getInstance()
                .getNewApiService()
                .editItemCheckUpdate(options)
                .compose(CartFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(o -> {
//                    DialogUtil.dismissYJGLoadingDialog();
                    // 刷新购物车列表
                    getShopcarInfo();
                }, throwable -> {
//                    DialogUtil.dismissYJGLoadingDialog();
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());

                });
    }


    private PromptNewPopup promptNewPopup;

    /**
     * 订单中存在库存不足，已下架或超出限购数量商品，请返回查看
     */
    protected void confirmCancelCatDialog(String message) {
        // 130029 表示没有选择任何商品
        if (message != null && !message.isEmpty()) {
            ToastUtil.alertCenter(getContext(), message);
        }
        /*promptNewPopup = new PromptNewPopup(getContext())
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
        promptNewPopup.showPopupWindow();*/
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


    protected void notLocationDialog() {

        if (null == ShareInfo.getInstance().getDeliveryAddressList() || ShareInfo.getInstance().getDeliveryAddressList().isEmpty()) {
            addAddressDialog();
        } else {
            addAndSelectAddressDialog();
        }

    }

    /**
     * 结算时无收货地址
     */
    protected void addAddressDialog() {
        notLocationDialog = new PromptNewPopup(getContext())
                .setTitle("您还没有添加收货地址")

                .setLeftText("取消")
                .setRightText("去添加")
                .withRightClick(v -> {
                    notLocationDialog.dismiss();
                    assert getParentFragment() != null;
                    ((SupportFragment) getParentFragment()).start(AddressEditFragment.newInstance(null));

                }).withLeftClick(v -> {
                    if (notLocationDialog != null) {
                        notLocationDialog.dismiss();
                    }
                })
                .setNewDismiss(false);
        notLocationDialog.showPopupWindow();
    }

    protected void addAndSelectAddressDialog() {
        notLocationDialog = new PromptNewPopup(getContext())
                .setTitle("为确保准确配送服务\n" +
                        "请选择收货地址或新增地址")
                .setLeftText("新增地址")
                .setRightText("选择地址")
                .withRightClick(v -> {
                    notLocationDialog.dismiss();
                    assert getParentFragment() != null;
                    if (FastClickUtils.isCanClick()) {
                        ((SupportFragment) getParentFragment()).start(new ShopAddressSelectFragment());
                    }
                }).withLeftClick(v -> {
                    if (notLocationDialog != null) {
                        notLocationDialog.dismiss();
                    }
                    assert getParentFragment() != null;
                    ((SupportFragment) getParentFragment()).start(AddressEditFragment.newInstance(null));
                })
                .withCloseClick(view -> {
                    if (notLocationDialog != null) {
                        notLocationDialog.dismiss();
                    }
                })
                .setNewDismiss(false);
        notLocationDialog.showPopupWindow();
    }

    private void getAdFirst() {
        getShopcarInfo();
    }

    FirstItemAdapter firstItemAdapter;
    private List<NewCartBean.CartStoreListBean> mList = new ArrayList<>();
    private NewCartBean cartBean = new NewCartBean();
    private List<NewCartBean.InvalidItemBean> mInvalidItemList;
    InvalidProductItemAdapter invalidProductItemAdapter;

    private boolean isTopCDShow = true;

    /**
     * 接口请求 - 购物车列表
     */
    @SuppressLint("CheckResult")
    private void getShopcarInfo() {
//        DialogUtil.showYJGLoadingDialog(getContext());
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        RetrofitClient.getInstance()
                .getNewApiService()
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
                    mCouonDec = "";
                    checkedList.clear();
                    unCheckedList.clear();
                    Log.e("===购物车===", "firstItemAdapter==null");
                    try {
                        cartBean = result;
                        mList = cartBean.getCartStoreList();
                        mInvalidItemList = result.getInvalidItemList();
                        List<NewCartBean.InvalidItemBean> tempList = new ArrayList<>();
                        if (result != null && result.getInvalidItemList() != null) {
                            if (result.getInvalidItemList().size() > 0) {
                                rl_invalid.setVisibility(View.VISIBLE);
                                llCartNoMore.setVisibility(View.VISIBLE);

                                tv_invalid.setText("失效商品(" + result.getInvalidItemList().size() + ")");

//                                invalidProductItemAdapter.setLoadMoreView(new YJGLoadMoreView());

                                if (result.getInvalidItemList().size() > 2) {

                                    tempList.add(result.getInvalidItemList().get(0));
                                    tempList.add(result.getInvalidItemList().get(1));

                                } else {
                                    tempList.addAll(result.getInvalidItemList());
                                }
                                invalidProductItemAdapter = new InvalidProductItemAdapter(tempList);
                                rvListInvalidProduct.setAdapter(invalidProductItemAdapter);

                                if (result.getInvalidItemList().size() > 2
                                        && show_more_invalid.getVisibility() == View.VISIBLE
                                        && show_more_invalid.getText() != null
                                        && show_more_invalid.getText().toString().contains("收起")) {
                                    if (invalidProductItemAdapter != null) {
                                        tempList = new ArrayList<>();
                                        if (cartBean != null && cartBean.getInvalidItemList() != null && cartBean.getInvalidItemList().size() > 0) {
                                            tempList = cartBean.getInvalidItemList();

                                            invalidProductItemAdapter.replaceData(tempList);
                                        }
                                    }
                                }
                            } else {
                                rl_invalid.setVisibility(View.GONE);
                                llCartNoMore.setVisibility(View.GONE);
                                show_more_invalid.setText("查看更多");
                                tv_invalid.setText("失效商品(0)");
                            }
                            show_more_invalid.setVisibility(result.getInvalidItemList().size() > 2 ? View.VISIBLE : View.GONE);
                        } else {
                            show_more_invalid.setVisibility(View.GONE);
                            tv_invalid.setText("失效商品(0)");
                            show_more_invalid.setText("查看更多");

                            rl_invalid.setVisibility(View.GONE);
                            llCartNoMore.setVisibility(View.GONE);

                        }

                        firstItemAdapter = new FirstItemAdapter(mList);
                        rvListOne.setAdapter(firstItemAdapter);
//                        firstItemAdapter.setLoadMoreView(new YJGLoadMoreView());
//                        firstItemAdapter.setEnableLoadMore(false);
                        firstItemAdapter.setUpFetchEnable(true);
                        firstItemAdapter.setOnLoadMoreListener(() -> {
                        });
//                        firstItemAdapter.loadMoreEnd();
                        firstItemAdapter.setEnableLoadMore(false);

                        View head_chooseaftersales = LayoutInflater.from(getContext()).inflate(R.layout.cat_top_gocoudan_view, null);
                        RelativeLayout ticket_rlNew = head_chooseaftersales.findViewById(R.id.ticket_rlNew);
                        TextView ticket_typeNew = head_chooseaftersales.findViewById(R.id.ticket_typeNew);
                        TextView tv_cart_coupon_titleNew = head_chooseaftersales.findViewById(R.id.tv_cart_coupon_titleNew);

                        int maxWidth = (int) (ScreenUtil.getDisplayWidth() * 0.66f);
                        tv_cart_coupon_title.setMaxWidth(maxWidth);
                        tv_cart_coupon_titleNew.setMaxWidth(maxWidth);

                        ImageView couon_decNew = head_chooseaftersales.findViewById(R.id.couon_decNew);
                        TextView buy_coupon_cartNew = head_chooseaftersales.findViewById(R.id.buy_coupon_cartNew);
                        couon_decNew.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                //优惠券描述
                                showCouponDecDialog();
                            }
                        });
                        firstItemAdapter.addHeaderView(head_chooseaftersales);
                        int[] positionHeight = new int[5];
                        rvListOne.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                            @Override
                            public void onGlobalLayout() {
                                rvListOne.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                move(scroll.getScrollY(), scroll.getScrollY(),positionHeight);

                            }
                        });
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            scroll.setOnScrollChangeListener((View.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                                if (mList.size() > 0) {
                                    move(scrollY,oldScrollY, positionHeight);
                                }
                            });
                        }


                        state = new boolean[mList.size()];
                        if (result.getHermesList() != null && result.getHermesList().size() > 0) {
                            NewCartBean.HermesBean hermesBean = result.getHermesList().get(0);

                            if (hermesBean != null) {
                                if (hermesBean.isSatisfy() && hermesBean.isSatisfyLimit()) {
                                    buy_coupon_cart.setText("去逛逛");
                                    buy_coupon_cartNew.setText("去逛逛");
                                } else {
                                    buy_coupon_cart.setText("去凑单");
                                    buy_coupon_cartNew.setText("去凑单");

                                }
                                ticket_rl.setVisibility(View.GONE);
                                ticket_rlNew.setVisibility(View.VISIBLE);
                                mCouonDec = !TextUtils.isEmpty(hermesBean.getDesc()) ? hermesBean.getDesc() : "";
                                ticket_type.setText(!TextUtils.isEmpty(hermesBean.getTagName()) ? hermesBean.getTagName() : "");
                                ticket_typeNew.setText(!TextUtils.isEmpty(hermesBean.getTagName()) ? hermesBean.getTagName() : "");
                                tv_cart_coupon_title.setText(!TextUtils.isEmpty(hermesBean.getTips()) ? hermesBean.getTips() : "");
                                tv_cart_coupon_titleNew.setText(!TextUtils.isEmpty(hermesBean.getTips()) ? hermesBean.getTips() : "");

                            } else {
                                ticket_rl.setVisibility(View.GONE);
                                ticket_rlNew.setVisibility(View.GONE);

                            }
                            List<ParamExtCoupon> paramExtCoupons = new ArrayList<>();
                            for (NewCartBean.HermesBean mHermesBean : result.getHermesList()) {
                                ParamExtCoupon paramExtCoupon = new ParamExtCoupon();
                                paramExtCoupon.setStatus("2");
                                paramExtCoupon.setCoupon_id(mHermesBean.getHermesId());
                                paramExtCoupon.setCoupon_name(mHermesBean.getHermesTitle());
                                paramExtCoupons.add(paramExtCoupon);
                            }
                            String paramExtCoupon = new Gson().toJson(paramExtCoupons);
                            buy_coupon_cart.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    ((SupportFragment) getParentFragment()).start(ImproveOrderFragment.newInstancePromotion(
                                            hermesBean.getHermesId(), hermesBean.getType() + "", hermesBean.getTagName(), paramExtCoupon, String.valueOf(hermesBean.getSubType())));

                                }
                            });
                            buy_coupon_cartNew.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    ((SupportFragment) getParentFragment()).start(ImproveOrderFragment.newInstancePromotion(
                                            hermesBean.getHermesId(), hermesBean.getType() + "", hermesBean.getTagName(), paramExtCoupon, String.valueOf(hermesBean.getSubType())));
                                }
                            });
                        } else {
                            ticket_rl.setVisibility(View.GONE);
                            ticket_rlNew.setVisibility(View.GONE);
                        }

                    } catch (NullPointerException |
                             ArrayIndexOutOfBoundsException e) {
                        ticket_rl.setVisibility(View.GONE);
                        e.printStackTrace();
                    }

                    if (mList == null || mList.size() == 0) {
                        DialogUtil.dismissYJGLoadingDialog();
                        mRefreshLy.finishRefresh();
                        totalPrice.setText(PriceTextUtil.changTVsize("0.00"));
                        goPay.setText("去结算(0)");
                        bottom_view.setVisibility(View.GONE);
                        mEditCB.setVisibility(View.INVISIBLE);

                        discount_money.setText("");
                        discount_money.setVisibility(View.GONE);
                        Log.e("购物车", "firstItemAdapter==null");
                        firstItemAdapter.replaceData(mList);
                    } else {
                        bottom_view.setVisibility(View.VISIBLE);
                        mEditCB.setVisibility(View.VISIBLE);
                        String priceValue = MoneyTextUtils.formatPriceValue(result.getCartSummary().getTotalAmount() + "", true);
                        totalPrice.setText(PriceTextUtil.changTVsize(priceValue));
                        if (result.getCartSummary().getTotalDiscountAmount() == 0) {
                            discount_money.setVisibility(View.GONE);
                        } else {
                            discount_money.setVisibility(View.VISIBLE);
                        }

                        discount_money.setText("已减¥" + PriceUtils.zHuan22(result.getCartSummary().getTotalDiscountAmount()));
                        goPay.setText("去结算(" + result.getCartSummary().getTotalNum() + ")");
//                        EventBus.getDefault().post(new CartNumberEvent());
                    }
                    hideSkeleton();
                    resetScrollHeight();
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    cartBean = new NewCartBean();
                    mRefreshLy.finishRefresh();
                    firstItemAdapter.replaceData(new ArrayList<>());
                    resetScrollHeight();
                    mCouonDec = "";
                    if (throwable instanceof TimeoutException) {
                        new Handler(Looper.getMainLooper()).post(new Runnable() {
                            @Override
                            public void run() {
                                ToastUtil.alertDefault(getContext(), "网络超时");
                            }
                        });
                    }
                    hideSkeleton();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void move(int scrollY, int oldScrollY,int[] positionHeight) {

        RecyclerView.ViewHolder holder = rvListOne.findViewHolderForAdapterPosition(0);
        if (holder != null) {
            View itemView = holder.itemView;

            RecyclerView.LayoutParams layoutParams = (RecyclerView.LayoutParams) itemView.getLayoutParams();

            if (positionHeight[0] == 0) {
                positionHeight[0] = itemView.getHeight() + layoutParams.topMargin;
                for (int i = 1; i < firstItemAdapter.getItemCount(); i++) {
                    RecyclerView.ViewHolder holder1 = rvListOne.findViewHolderForAdapterPosition(i);
                    if (holder1 != null) {
                        itemView = holder1.itemView;
                        layoutParams = (RecyclerView.LayoutParams) itemView.getLayoutParams();
                        positionHeight[i] = positionHeight[i - 1] + itemView.getHeight() + layoutParams.topMargin;
                    }
                }
            }

            int firstVisiblePosition = 0;
            for (;firstVisiblePosition<positionHeight.length;firstVisiblePosition++){
                if (scrollY > positionHeight[firstVisiblePosition]){
                    continue;
                }else {
                    break;
                }
            }

            if (firstVisiblePosition > 0) {
                RecyclerView.ViewHolder holder1=rvListOne.findViewHolderForAdapterPosition(firstVisiblePosition);

                if (holder1==null){
                    return;
                }
                itemView = holder1.itemView;


                View moveView = itemView.findViewById(R.id.rl_store_type);
                View tv_over_weight = itemView.findViewById(R.id.tv_over_weight);

                if (moveView != null) {
                    moveView.bringToFront();
                    if (firstVisiblePosition > 0) {

                        if (scrollY - positionHeight[firstVisiblePosition - 1] < layoutParams.topMargin) {
                            moveView.setTranslationY(scrollY - positionHeight[firstVisiblePosition - 1] - tv_over_weight.getHeight());
                        } else {
                            moveView.setTranslationY(scrollY - positionHeight[firstVisiblePosition - 1] - layoutParams.topMargin - tv_over_weight.getHeight()-ScreenUtil.dp2px(8));
                        }

                        if (oldScrollY>scrollY){
                            resetView(firstVisiblePosition+1);
                        }
                    } else {

                        if (scrollY < layoutParams.topMargin) {
                            Log.d("===滑动==", scrollY + "=11=" + layoutParams.topMargin);

                            moveView.setTranslationY(scrollY);
                        } else {
                            moveView.setTranslationY(scrollY - layoutParams.topMargin);

                            Log.d("===滑动==", scrollY + "=22=" + layoutParams.topMargin);
                        }
                    }
                }
            } else {
                resetView(1);
            }

        }
    }

    private void resetView(int position){
        try {
            View itemView = rvListOne.findViewHolderForAdapterPosition(position).itemView;
            View moveView = itemView.findViewById(R.id.rl_store_type);
            moveView.bringToFront();
            moveView.setTranslationY(0);
        } catch (Exception e) {
        }
    }

    private void hideSkeleton() {
        if (skeletonScreen != null && isSkeletonScreenShowing) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                skeletonScreen.hide();
                isSkeletonScreenShowing = false;

            }, 1);
        }
    }

    void resetScrollHeight() {
        if (mList == null || mList.size() <= 0) {
            if (rl_invalid.getVisibility() == View.GONE) {
                empty_rl.setVisibility(View.VISIBLE);
                empty_rl.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        mRefreshLy.getHeight()));
                bottom_view.setVisibility(View.GONE);
            } else {
                empty_rl.setVisibility(View.VISIBLE);
                if (mList != null && mList.size() > 0) {
//                    empty_rl.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    empty_rl.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                            mRefreshLy.getHeight()));
                } else {
                    empty_rl.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                }
                bottom_view.setVisibility(View.GONE);
            }
        } else {
            bottom_view.setVisibility(View.VISIBLE);
            empty_rl.setVisibility(View.GONE);

        }
        try {
            // 这个地方会有找不到id的情况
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
        } catch (Exception e) {

        }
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
//        emptyView.setEmptyActionBg(Color.parseColor("#FFFFFF"));
//        emptyView.setEmptyActionStroke(Color.parseColor("#ffc9cdcf"));
//        emptyView.setEmptyActionTextColor(Color.parseColor("#111314"));
//        emptyView.setEmptyActionBgSe(Color.parseColor("#FFFFFF"));
//        emptyView.setEmptyActionStrokeSe(Color.parseColor("#ffc9cdcf"));
//        emptyView.setEmptyActionTextColorSe(Color.parseColor("#111314"));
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
        empty_rl.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, mRefreshLy.getHeight()));
        empty_rl.addView(emptyView);
        mRefreshLy.requestLayout();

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
                        EventBus.getDefault().post(new CartNumberEvent());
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
     * 优惠明细
     */
    private void showDiscountDetailsDialog(
            NewCartBean.CartSummaryBean bean) {
        if (bean == null) {
            return;
        }
        if (bean.getSubSummaryList() == null || bean.getSubSummaryList().size() == 0) {
            ToastUtil.alertCenter(getContext(), "请勾选结算商品");
            return;
        }
        discountDetailsDialog = new DiscountDetailsDialog(getContext(), bean);
        discountDetailsDialog.setCanceledOnTouchOutside(true);
        discountDetailsDialog.setCancelable(true);

        if (!discountDetailsDialog.isShowing()) {
            discountDetailsDialog.show();
        }
    }

    @Override
    public void onDestroyView() {
        if (mSoftKeyBoardListener != null) {
            mSoftKeyBoardListener.destroy();
        }
        super.onDestroyView();
        //移除 handler
        LocationManager instance = LocationManager.getInstance();
        if (instance != null) {
            instance.removeHandler(this);
        }
        EventBus.getDefault().unregister(this);
    }

    @Override
    public void onLocationManagerAddressChange() {
        //这里应该不用加了，onSupportVisible里面有，每次进这个界面就会刷新
        //getShopcarInfo();
        if (tv_cart_locate != null) {
            tv_cart_locate.setText(ShareInfo.getInstance().getAddress(true));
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
            TextView tv_over_weight = baseViewHolder.getView(R.id.tv_over_weight);

            //运费
            if (cartStoreListBean.getFreight() == 0) {
                tv_freightStatus.setText("已包邮");
                tv_freightStatus.setVisibility(View.VISIBLE);
                tv_freightStatus.setClickable(false);
            } else {
                if (cartStoreListBean.getFreightStatus() == 0 || cartStoreListBean.getFreightStatus() == 2) {
                    //NEW-0-未命中减免规则，无需凑单；1-命中减免规则但未满金额，需要凑单 2-命中减免规则且达到金额，已减运费，无需凑单；3-还命中下一级减免规则，可继续凑单
                    tv_freightStatus.setText(!TextUtils.isEmpty(cartStoreListBean.getFreightDesc()) ? cartStoreListBean.getFreightDesc() + " " : "");
                    tv_freightStatus.setClickable(true);

                    tv_freightStatus.setVisibility(!TextUtils.isEmpty(cartStoreListBean.getFreightDesc()) ? View.VISIBLE : View.GONE);
                } else {
                    tv_freightStatus.setText(!TextUtils.isEmpty(cartStoreListBean.getFreightDesc()) ? cartStoreListBean.getFreightDesc() + " >" : "");
                    tv_freightStatus.setClickable(true);

                    tv_freightStatus.setVisibility(View.VISIBLE);
                }
            }
            if (StringUtil.isEmpty(cartStoreListBean.getOverWeight())) {
                tv_over_weight.setVisibility(View.GONE);
            } else {
                tv_over_weight.setVisibility(View.VISIBLE);
                tv_over_weight.setText("总重量" + PriceTextUtil.changTVsize(MoneyTextUtils.toMoney2(cartStoreListBean.getTotalWeight()), true) + "kg（超出配送重量" + PriceTextUtil.changTVsize(MoneyTextUtils.toMoney2(cartStoreListBean.getOverWeight()), true) + "kg）");
            }
            tv_freightStatus.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        if (cartStoreListBean.getFreightStatus() != 0 && cartStoreListBean.getFreightStatus() != 2 && cartStoreListBean.getFreightCategoryList() != null) {
                            //活动传100,优惠券200
                            ((SupportFragment) getParentFragment()).start(ImproveOrderFragment.newInstanceDeliverFee("" + cartStoreListBean.getStoreId(), cartStoreListBean.getFreightCategoryList(), cartStoreListBean.getFreightTemplateId()));

                        }
                    } catch (NullPointerException e) {
                        e.printStackTrace();
                    }
                }
            });
            // 为列表项添加进入动画
//            baseViewHolder.itemView.setTranslationY(100); // 设置初始偏移量
//            baseViewHolder.itemView.animate()
//                    .translationY(0) // 设置目标偏移量为0
//                    .setDuration(300) // 设置动画持续时间
//                    .start(); // 开始动画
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
            List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean> hermesListBean = new ArrayList<>();
            NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean hermesListBean1 = new NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean();

            if (cartStoreListBean.getCartStoreHermesList() != null && cartStoreListBean.getCartStoreHermesList().size() > 0) {
                for (int i = 0; i < cartStoreListBean.getCartStoreHermesList().size(); i++) {
                    if (cartStoreListBean.getCartStoreHermesList().get(i).getItemList() != null &&
                            cartStoreListBean.getCartStoreHermesList().get(i).getItemList().size() > 0) {

                        if (!TextUtils.isEmpty(cartStoreListBean.getCartStoreHermesList().get(i).getCartHermesId()) && cartStoreListBean.getCartStoreHermesList().get(i).getHermesList() != null && cartStoreListBean.getCartStoreHermesList().get(i).getHermesList().size() > 0) {
                            hermesListBean1 = cartStoreListBean.getCartStoreHermesList().get(i).getHermesList().get(0);
                            for (int j = 0; j < cartStoreListBean.getCartStoreHermesList().get(i).getItemList().size(); j++) {
                                hermesListBean.add(hermesListBean1);
                            }


                        } else {
                            hermesListBean1 = new NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean();

                            for (int j = 0; j < cartStoreListBean.getCartStoreHermesList().get(i).getItemList().size(); j++) {
                                hermesListBean.add(hermesListBean1);
                            }

                        }


                    }
                    itemListBeanList.addAll(cartStoreListBean.getCartStoreHermesList().get(i).getItemList());
                }
            }
//            Collections.sort(cartStoreListBean.getCartStoreHermesList().get(i), new Comparator<NewCartBean.CartStoreListBean.CartStoreHermesListBean>() {
//                @Override
//                public int compare(NewCartBean.CartStoreListBean.CartStoreHermesListBean o1, NewCartBean.CartStoreListBean.CartStoreHermesListBean o2) {
//                    boolean hidEmpty1 = o1.getCartHermesId().isEmpty();
//                    boolean hidEmpty2 = o2.getCartHermesId().isEmpty();
//
//
//                    if (hidEmpty1 && !hidEmpty2) {
//                        return 1;
//                    } else if (!hidEmpty1 && hidEmpty2) {
//                        return -1;
//                    } else {
//                        List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean> hList1 = o1.getHermesList();
//                        List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean> hList2 = o2.getHermesList();
//
//                        long minSId1 = findMinSId(hList1);
//                        long minSId2 = findMinSId(hList2);
//
//                        int compare = Long.compare(minSId1, minSId2);
//                        return compare;
//                    }
//                }
//            });
            SecondItemAdapter adapter = new SecondItemAdapter(itemListBeanList, hermesListBean);

            recyclerView.setAdapter(adapter);

//            adapter.setNewData(itemListBeanList);
            adapter.notifyDataSetChanged();

            CheckBox checkBox = baseViewHolder.getView(R.id.cb_item_choice_fir);
            int checkNum = 0;
            for (int i = 0; i < itemListBeanList.size(); i++) {
                if (itemListBeanList.get(i).getChecked() == 1) {
                    checkNum++;
                }
            }
            if (checkNum == 0) {
                tv_freightStatus.setVisibility(View.GONE);
            }
            if (null != getData()) {
                Log.i("YAN", "列表" + itemListBeanList.size());
                Log.i("YAN", "列表data" + getData().size());
                checkBox.setChecked(checkNum == itemListBeanList.size());
            }
//            int position = baseViewHolder.getBindingAdapterPosition();
            int position = baseViewHolder.getAdapterPosition() - 1;
            cb_item_choice.setChecked(getAllCheckState(getData().size(), position, checkNum == itemListBeanList.size()));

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

            Glide.with(getContext()).load(AppCommonValueUtils.smallWebpImageUrl(bean.getPicUrl())).placeholder(R.drawable.wem_image_product_placeholder).error(R.drawable.wem_image_product_placeholder).into(pic);
            if (!TextUtils.isEmpty(bean.getChineseName())) {
                goods_des.setText(bean.getChineseName());
            }
            //商品状态 1-正常 2-库存不足 3-库存紧张 4-商品已失效 5-不支持购买 6-不在销售区域
            switch (bean.getStatus()) {
                case CartConstant.CART_PRODUCT_NORMAL:
                    status.setText("正常");
                    break;
                case CartConstant.CART_PRODUCT_INSUFFICIENT_INVENTORY:
                    status.setText("商品已下架");
                    break;
                case CartConstant.CART_PRODUCT_INVENTORY_SHORTAGE:
                    status.setText("商品已下架");
                    break;
                case CartConstant.CART_PRODUCT_PRODUCT_HAS_EXPIRED:
                    status.setText("商品已下架");
                    break;
                case CartConstant.CART_PRODUCT_CANNOT_BE_PURCHASED:
                    status.setText("商品已下架");
                    break;
                case CartConstant.CART_PRODUCT_NOT_IN_SALES_AREA:
                    status.setText("商品已下架");
                    break;
            }
        }
    }


    /**
     * 购物车第二个适配器
     */
    class SecondItemAdapter extends BaseQuickAdapter<NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean, BaseViewHolder> {
        public List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean> hermesListBean;

        private final BuyWidgetCart.OnEditorFocusChangeListener mOnEditorFocusChangeListener = (buyWidgetCart, hasFocus) -> {
            if (hasFocus) {
                mFocusedBuyWidget = buyWidgetCart;
            } else {
                mFocusedBuyWidget = null;
            }
        };


        public SecondItemAdapter(@Nullable List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean> data, List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean> hermesListBean) {
            super(R.layout.item_goods_detail, data);
            this.hermesListBean = hermesListBean;
        }

        @Override
        protected void convert(@NonNull BaseViewHolder baseViewHolder, NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean itemListBean) {
            ImageView pic = baseViewHolder.getView(R.id.goods_img);
            TextView change_trans = baseViewHolder.getView(R.id.change_trans);
            TextView price = baseViewHolder.getView(R.id.price);
            TextView price_tip = baseViewHolder.getView(R.id.price_tip);
            ImageView tv_one_price = baseViewHolder.getView(R.id.tv_one_price);
            ImageView cuxiao_line_down = baseViewHolder.getView(R.id.cuxiao_line_down);
            ImageView cuxiao_line_up = baseViewHolder.getView(R.id.cuxiao_line_up);
            //比加入时降价
            TextView tv_price_reduction = baseViewHolder.getView(R.id.tv_price_reduction);
//        try {
//            tv_price_reduction.setText(!TextUtils.isEmpty(itemListBean.getReducedAmount()) ?
//                    "比加入时降价 ¥" + MoneyTextUtils.toMoney2(itemListBean.getReducedAmount()) : "");
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        tv_price_reduction.setVisibility(!TextUtils.isEmpty(itemListBean.getReducedAmount()) ? View.VISIBLE : View.GONE);
            //限购
            TextView max_price = baseViewHolder.getView(R.id.max_price);
            //满促凑单
            TextView tv_manjian = baseViewHolder.getView(R.id.tv_manjian);
            TextView go_coudan = baseViewHolder.getView(R.id.go_coudan);
            TextView tips = baseViewHolder.getView(R.id.tips);
            RelativeLayout rl_manjian = baseViewHolder.getView(R.id.rl_manjian);
            SwipeMenuLayout swipeMenuLayout = baseViewHolder.getView(R.id.root);
            swipeMenuLayout.setSwipeEnable(true);
            BuyWidgetCart buyWidget = baseViewHolder.getView(R.id.ly_buy_widget);

            if (hermesListBean != null && hermesListBean.size() > baseViewHolder.getAdapterPosition() && hermesListBean.get(baseViewHolder.getAdapterPosition()) != null && hermesListBean.get(baseViewHolder.getAdapterPosition()).getHermesId() != 0) {


                if (hermesListBean.size() > baseViewHolder.getAdapterPosition() + 1 && hermesListBean.get(baseViewHolder.getAdapterPosition() + 1) != null
                        && hermesListBean.get(baseViewHolder.getAdapterPosition() + 1).getHermesId() != 0 && hermesListBean.get(baseViewHolder.getAdapterPosition()) == hermesListBean.get(baseViewHolder.getAdapterPosition() + 1)) {
                    cuxiao_line_down.setVisibility(View.VISIBLE);
                }
                if (baseViewHolder.getAdapterPosition() != 0 && hermesListBean.get(baseViewHolder.getAdapterPosition()) == hermesListBean.get(baseViewHolder.getAdapterPosition() - 1)) {
                    rl_manjian.setVisibility(View.GONE);
                    cuxiao_line_up.setVisibility(View.VISIBLE);
                } else {
                    rl_manjian.setVisibility(View.VISIBLE);
                    cuxiao_line_up.setVisibility(View.VISIBLE);
                }
                tips.setText(!TextUtils.isEmpty(hermesListBean.get(baseViewHolder.getAdapterPosition()).getTips()) ? hermesListBean.get(baseViewHolder.getAdapterPosition()).getTips() : "");
                tv_manjian.setText(!TextUtils.isEmpty(hermesListBean.get(baseViewHolder.getAdapterPosition()).getTagName()) ? hermesListBean.get(baseViewHolder.getAdapterPosition()).getTagName() : "");
                //已满足
                go_coudan.setText(!hermesListBean.get(baseViewHolder.getAdapterPosition()).isSatisfy() || !hermesListBean.get(baseViewHolder.getAdapterPosition()).isSatisfyLimit() ? "去凑单" : "去逛逛");
//                } else {
//                    rl_manjian.setVisibility(View.GONE);
//                }
            } else {
                cuxiao_line_up.setVisibility(View.INVISIBLE);
                cuxiao_line_down.setVisibility(View.INVISIBLE);
                rl_manjian.setVisibility(View.GONE);
            }
            tv_one_price.setVisibility(itemListBean.getItemType() == 8 ? View.VISIBLE : View.GONE);
            max_price.setVisibility(TextUtils.isEmpty(itemListBean.getMax()) ? View.GONE : View.VISIBLE);
            max_price.setText(!TextUtils.isEmpty(itemListBean.getMax()) ? "限购" + itemListBean.getMax() + "件" : "");
            if (!TextUtils.isEmpty(itemListBean.getMax())) {
                try {

                    buyWidget.setMinPurchaseQty(Integer.parseInt(itemListBean.getMax()));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            buyWidget.setOnEditorFocusChangeListener(mOnEditorFocusChangeListener);
            go_coudan.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    if (hermesListBean == null) {
                        return;
                    }
                    //活动传100,优惠券200

                    String storeId = "";
                    for (NewCartBean.CartStoreListBean cartStoreListBean : mList) {
                        for (NewCartBean.CartStoreListBean.CartStoreHermesListBean cartStoreHermesListBean : cartStoreListBean.getCartStoreHermesList()) {
                            for (NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean listBean : cartStoreHermesListBean.getItemList()) {
                                if (Objects.equals(listBean.getItemId(), itemListBean.getItemId())) {
                                    storeId = String.valueOf(cartStoreListBean.getStoreId());
                                }
                            }
                        }
                    }
                    NewCartBean.CartStoreListBean.CartStoreHermesListBean.HermesListBean bean = hermesListBean.get(baseViewHolder.getAdapterPosition());
                    ((SupportFragment) getParentFragment()).start(ImproveOrderFragment.newInstancePromotionWithStoreId(
                            "" + bean.getHermesId(), bean.getType() + "", storeId, bean.getTagName(), String.valueOf(bean.getSubType())
                    ));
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
                if (max_price.getVisibility() == View.GONE) {
                    change_trans.setVisibility(View.INVISIBLE);
                } else {
                    change_trans.setVisibility(View.GONE);
                }

            }

            baseViewHolder.getView(R.id.rl).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    L.e("YAN", "setFocus");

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
                            .setOutSideDismiss(false)
                            .showPopupWindow();

                }
            });
            Glide.with(getContext()).load(AppCommonValueUtils.smallWebpImageUrl(itemListBean.getPicUrl()))
                    .placeholder(R.mipmap.ic_defualt_picture)
                    .error(R.mipmap.ic_defualt_picture)
                    .into(pic);
            baseViewHolder.setText(R.id.goods_des, itemListBean.getChineseName());
            if (!TextUtils.isEmpty(itemListBean.getEstimatePrice()) && itemListBean.getItemType() != 8) {
                baseViewHolder.setText(R.id.price, PriceTextUtil.changTVsize(MoneyTextUtils.toMoney2(itemListBean.getEstimatePrice())));
//                AppCommonValueUtils.setTextPriceNoUnit(mContext, baseViewHolder.getView(R.id.price), Double.parseDouble(itemListBean.getEstimatePrice()), 16, 12);

                price.setVisibility(View.VISIBLE);
                price_tip.setVisibility(View.VISIBLE);
                baseViewHolder.getView(R.id.pri_lin).setVisibility(View.VISIBLE);
            } else {
                price.setVisibility(View.GONE);
                baseViewHolder.getView(R.id.pri_lin).setVisibility(View.GONE);

                price_tip.setVisibility(View.GONE);
            }
            try {
                baseViewHolder.setText(R.id.price1, PriceTextUtil.changTVsize(MoneyTextUtils.toMoney2(Double.min(itemListBean.getPrice(), !TextUtils.isEmpty(itemListBean.getHermesPrice()) ? Double.parseDouble(itemListBean.getHermesPrice()) : itemListBean.getPrice()) + ""), true));
//                AppCommonValueUtils.setTextPriceNoUnit(mContext, baseViewHolder.getView(R.id.price1), Double.min(itemListBean.getPrice(), !TextUtils.isEmpty(itemListBean.getHermesPrice()) ? Double.parseDouble(itemListBean.getHermesPrice()) : itemListBean.getPrice()), 18, 12);
            } catch (Exception e) {
                baseViewHolder.setText(R.id.price1, PriceTextUtil.changTVsize(MoneyTextUtils.toMoney2(itemListBean.getPrice()), true));

                e.printStackTrace();
            }
            buyWidget.setCurrentNumber(itemListBean.getNum());
            CheckBox cb_all_cart_type_choice = baseViewHolder.getView(R.id.cb_item_choice);
            Log.i(TAG, "isChecked=getChecked" + itemListBean.getChecked());
            cb_all_cart_type_choice.setChecked(itemListBean.getChecked() == 1);
            Log.i(TAG, "isChecked=getChecked" + cb_all_cart_type_choice.isChecked());
            if (itemListBean.getChecked() == 1) {
                checkedList.add(itemListBean.getItemId());
                if (unCheckedList.contains(itemListBean.getItemId())) {
                    checkedList.remove(itemListBean.getItemId());
                }
            } else {
                checkedList.remove(itemListBean.getItemId());
                unCheckedList.add(itemListBean.getItemId());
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


//            buyWidget.setOnChangeValueListener(null);// 重置监听状态，重复提交，必须在所有状态修改之前操作
//设置库存最大值
            buyWidget.setOnWarnListener(new BuyWidgetCart.OnWarnListener() {
                @Override
                public void onWarningForInventory(int inventory) {
                    ToastUtil.alertCenter(getContext(), "库存不足");

                }

                @Override
                public void onWarningForBuyMax(int max) {
                    ToastUtil.alertCenter(getContext(), "已选商品超出购买上限");

                }

                @Override
                public void onWarningForBuyMin(int min) {
                    ToastUtil.alertCenter(getContext(), "至少购买1件呦！");
                }
            });
            buyWidget.setOnChangeValueListener((value, position) -> {
                if (itemListBean.getItemType() == 8 && itemListBean.getNum() <= value && value == 2) {
                    ToastUtil.alertCenter(getContext(), getString(R.string.cart_newcomer_people_price_more));
//                    return;
                }
                ItemNumList itemNumList = new ItemNumList(itemListBean.getItemId(), value);
                updateGoodNum(itemNumList, value);
            });
            cb_all_cart_type_choice.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!ClickUtil.getInstance().canViewClick(v)){
                        return;
                    }

                    boolean isChecked = cb_all_cart_type_choice.isChecked();
                    if (isChecked) {
                        checkedList.add(itemListBean.getItemId());
                        unCheckedList.remove(itemListBean.getItemId());
                    } else {
                        checkedList.remove(itemListBean.getItemId());
                        unCheckedList.add(itemListBean.getItemId());
                    }


                    updateCartAllGoods(isChecked);
                }
            });

        }

        SwitchYtaiDialog dialog;

        private void showSwitchYtai(NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean itemListBean, List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean.OptionalDeliveryTypeListBean> optionalDeliveryTypeList) {
            if (optionalDeliveryTypeList == null || optionalDeliveryTypeList.size() <= 0) {
                return;
            }
            dialog = new SwitchYtaiDialog(getContext(), optionalDeliveryTypeList);
            dialog.setCanceledOnTouchOutside(true);
            dialog.setCancelable(true);
            dialog.setUpdateCallBack(bean -> {
                //切换业态
                if (bean != null) {
                    changeDeliveryType(itemListBean, bean.getDeliveryType());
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
        @SuppressLint("CheckResult")
        public void deleteCart(NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean itemListBean) {
            List<ItemList> itemdeleteList = new ArrayList<>();

            ItemList item = new ItemList(itemListBean.getItemId());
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
                        EventBus.getDefault().post(new CartNumberEvent());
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
//            DialogUtil.showYJGLoadingDialog(getContext());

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
//                        DialogUtil.dismissYJGLoadingDialog();
                        // 刷新购物车列表
                        if (o.getCode() != 0) {
                            // 返回格式：{"errorMessage":"库存不足:永安莴笋永安莴笋1","code":"130180","message":"库存不足:永安莴笋永安莴笋1","data":null}
                            // 要求：弹层提示【库存不足】
                            if (130180 == o.getCode()) {
                                ToastUtil.alertCenter(requireContext(), "库存不足");
                            } else {
                                confirmCancelCatDialog(o.getMessage());
                            }
                        } else {
                            //通知首页刷新对应商品的购买数量
                            EventBus.getDefault().post(new CartNumberEvent());
                        }
                        getShopcarInfo();
                    }, throwable -> {
//                        DialogUtil.dismissYJGLoadingDialog();
                        ToastUtil.alertCenter(getContext(), throwable.getMessage());
                        // 修改失败重置数据
                        notifyDataSetChanged();
                    });
        }

        // 接口请求 - 购物车点击勾选框
        @SuppressLint("CheckResult")
        public void updateCartAllGoods(boolean isChecked) {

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

    }


    @Override
    public void onPause() {
        super.onPause();
        isToLogin = true;
    }

    @Override
    public Path getPath() {
        Path path = super.getPath();
        path.pageUrl = getClass().getName(); // 页面路径
        path.path = BuriedPointConstantPath.cart; // 页面主路径
        path.pageName = "购物车"; // 页面名称
        path.pageId = ""; // 页面ID
        return path;
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onNetWorkConnect(NetworkEvent event) {
        Log.e("network---", event.isOld()+"onNetWorkConnect: 网络发生变化了"+event.isNow() );
        if (!event.isOld() && event.isNow()){//old  为false ，now 为true  代表无网到有网 这时候更新接口
            getShopcarInfo();
        }
    }
}
