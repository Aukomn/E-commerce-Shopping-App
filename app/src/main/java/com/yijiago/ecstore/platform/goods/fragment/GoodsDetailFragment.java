package com.yijiago.ecstore.platform.goods.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;

import com.amap.api.maps2d.model.LatLng;
import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.google.android.material.tabs.TabLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.sobot.chat.widget.kpswitch.IFSPanelConflictLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.bean.AddressInfo;
import com.yijiago.ecstore.address.bean.AddressListBean;
import com.yijiago.ecstore.address.bean.AddressListItem;
import com.yijiago.ecstore.address.fragment.AddressEditFragment;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.base.network.CouponData;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.ShareInfoBean;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.event.MainTabSelectEvent;
import com.yijiago.ecstore.globalshop.GlobalShopFragment;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.group.bean.GoodsPosterBean;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.group.bean.ShareRequestItem;
import com.yijiago.ecstore.group.fragment.GroupHomeFragment;
import com.yijiago.ecstore.location.LocationManager;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.login.onekey.utils.DensityUtils;
import com.yijiago.ecstore.messagecenter.fragment.MessageCenterFragment;
import com.yijiago.ecstore.o2ohome.goods.bean.CommunityGroup;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.goods.bean.MerchantProductBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.order.groupbuy.fragment.GroupBuyCheckoutFragment;
import com.yijiago.ecstore.order.o2ohome.fragment.HomeCheckoutFragment;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.fragment.PlatformCheckoutFragment;
import com.yijiago.ecstore.order.platform.model.CartMode;
import com.yijiago.ecstore.order.platform.model.Trade;
import com.yijiago.ecstore.order.service.fragment.ServiceCheckoutFragment;
import com.yijiago.ecstore.pay.bean.DeductInfo;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.cart.bean.ItemList;
import com.yijiago.ecstore.platform.cart.bean.ItemNumList;
import com.yijiago.ecstore.platform.cart.bean.Shopcart;
import com.yijiago.ecstore.platform.cart.fragment.CartContainerFragment;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.adapter.CouponPop;
import com.yijiago.ecstore.platform.goods.bean.AddCartReq;
import com.yijiago.ecstore.platform.goods.bean.AttrBean;
import com.yijiago.ecstore.platform.goods.bean.AttrData;
import com.yijiago.ecstore.platform.goods.bean.AttributeBean;
import com.yijiago.ecstore.platform.goods.bean.AttributeProductListAttrData;
import com.yijiago.ecstore.platform.goods.bean.ConnectBean;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGePriceBean;
import com.yijiago.ecstore.platform.goods.bean.MultipleData;
import com.yijiago.ecstore.platform.goods.bean.PicBean;
import com.yijiago.ecstore.platform.goods.bean.ProductStatusBean;
import com.yijiago.ecstore.platform.goods.bean.SaleStatus;
import com.yijiago.ecstore.platform.goods.bean.SelectionInfo;
import com.yijiago.ecstore.platform.goods.bean.ShareData;
import com.yijiago.ecstore.platform.goods.bean.ShareMoneyBean;
import com.yijiago.ecstore.platform.goods.event.RefreshCartInfo;
import com.yijiago.ecstore.platform.goods.event.RemoveCartEvent;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.platform.goods.helper.IGoodsType;
import com.yijiago.ecstore.platform.goods.helper.goodstype.DaoJiaGoods;
import com.yijiago.ecstore.platform.goods.helper.goodstype.GlobalGoods;
import com.yijiago.ecstore.platform.goods.helper.goodstype.LianshenGoods;
import com.yijiago.ecstore.platform.goods.helper.goodstype.MiaoShaGoods;
import com.yijiago.ecstore.platform.goods.helper.goodstype.NormalGoods;
import com.yijiago.ecstore.platform.goods.helper.goodstype.ServiceGoods;
import com.yijiago.ecstore.platform.goods.view.BottomEmptyGuiGePop;
import com.yijiago.ecstore.platform.goods.view.BottomGuiGePop;
import com.yijiago.ecstore.platform.goods.view.CartListPop;
import com.yijiago.ecstore.platform.goods.view.CenterGuiGePop;
import com.yijiago.ecstore.platform.goods.view.ConnectPop;
import com.yijiago.ecstore.platform.goods.view.ICartView;
import com.yijiago.ecstore.platform.goods.view.IGoodItemView;
import com.yijiago.ecstore.platform.goods.view.OnPayViewClickListener;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.usercenter.fragment.CancellationAccountFragment;
import com.yijiago.ecstore.popup.AddressListPopup;
import com.yijiago.ecstore.popup.CouponNewPop;
import com.yijiago.ecstore.popup.GoodItemsListPopup;
import com.yijiago.ecstore.popup.GoodsDetailPromotionPopup;
import com.yijiago.ecstore.popup.ParameterPop;
import com.yijiago.ecstore.popup.QuickNavPopup;
import com.yijiago.ecstore.popup.SelfStationListPopup;
import com.yijiago.ecstore.popup.ShareNavDetailPopup;
import com.yijiago.ecstore.popup.ShareNavNewPopup;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.popup.WithdrawPopup;
import com.yijiago.ecstore.qrcode.fragment.BitmapUtil;
import com.yijiago.ecstore.service.shopdetails.fragment.NewServiceShopDetailFragment;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.internal.functions.Functions;
import io.reactivex.plugins.RxJavaPlugins;
import io.reactivex.schedulers.Schedulers;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import timber.log.Timber;

/**
 * @author : SongZhiFei
 * @version : 1.0
 * @date : 2021/7/4 1:11
 * @description : 商品详情页
 * <p>
 * 页面设计思路：
 * 1、页面主体为scrollView,
 * 2、页面的可滑动部分分割为各个功能单一的View，它们统一继承父类{@link IGoodItemView},实现类如下
 * 如:{@link com.yijiago.ecstore.platform.goods.view.GoodsBannerView} ：banner
 * {@link com.yijiago.ecstore.platform.goods.view.GoodsCommentContainerView} -> 评论相关，这个view动态加入view{@link com.yijiago.ecstore.platform.goods.view.GoodsCommentTitleView}和{@link com.yijiago.ecstore.platform.goods.view.GoodsCommentView}
 * {@link com.yijiago.ecstore.platform.goods.view.GoodsCouponView}： 优惠券
 * {@link com.yijiago.ecstore.platform.goods.view.GoodsDetailView}： 商品详情h5
 * {@link com.yijiago.ecstore.platform.goods.view.GoodsGlobalInfoView}： 仅全球购商品有的商品信息
 * {@link com.yijiago.ecstore.platform.goods.view.GoodsGuiGeView}： 选择规格的view
 * {@link com.yijiago.ecstore.platform.goods.view.GoodsIndicateView}： 指示器：已弃用
 * {@link com.yijiago.ecstore.platform.goods.view.GoodsServiceView}： 商品服务相关
 * {@link com.yijiago.ecstore.platform.goods.view.GoodsShopView}： 所属商铺信息
 * <p>
 * {@link com.yijiago.ecstore.platform.goods.view.TitleDaoJiaView}： 到家商品基本信息 （banner图下面的view）
 * {@link com.yijiago.ecstore.platform.goods.view.TitleGlobalView}： 全球购商品基本信息 （banner图下面的view）
 * {@link com.yijiago.ecstore.platform.goods.view.TitleLianShenView}： 联盛团商品基本信息 （banner图下面的view）
 * {@link com.yijiago.ecstore.platform.goods.view.TitleNormalView}： 普通商品基本信息 （banner图下面的view）
 * {@link com.yijiago.ecstore.platform.goods.view.TitleServerView}： 服务商品基本信息 （banner图下面的view）
 * {@link com.yijiago.ecstore.platform.goods.view.TitleMiaoShaView}： 秒杀商品基本信息 （banner图下面的view）已弃用，目前方案是在4中商品的title上直接加上秒杀的布局进行显示/隐藏
 * <p>
 * 3、在请求网络数据后,对商品类型进行判断，对{@value type}进行赋值：
 * {@value LIANSHEN_TYPE}:联盛团商品
 * {@value DAOJIA_TYPE}：到家商品
 * {@value NORMAL_TYPE}：普通商品
 * {@value GLOBAL_TYPE}：全球购商品
 * {@value SERVER_TYPE}：服务类商品
 * <p>
 * 4、（核心逻辑）通过{@value type}加载不同的{@value goodsType}：
 * goodsType为{@link IGoodsType}类型，
 * 目前直接子类为{@link com.yijiago.ecstore.platform.goods.helper.GoodsType},处理部分公用逻辑，如callback、持有的所有views等
 * 其他实现类的有6中（其中有一种已弃用），
 * 在各个{@link IGoodsType}中会动态添加 步骤2 中的各种view（通过实现 initHeaderList（）方法 ）
 * {@link IGoodsType}的实现类如下：
 * {@link DaoJiaGoods}:到家商品
 * {@link GlobalGoods}:全球购商品
 * {@link LianshenGoods}:联盛团商品
 * {@link NormalGoods}:普通商品
 * {@link ServiceGoods}:服务商品
 * {@link MiaoShaGoods}:秒杀商品  已弃用
 * <p>
 * 5、通过各种接口请求的数据赋值到各个需要指定数据的view中：每个view都有setData()方法，入参都为{@link GoodsDetailBean}
 * 流程如下：getPrice()
 * --> goodsType.setPrice()
 * --> {@link IGoodsType}实现类的setPrice()
 * --> 获取指定view中的{@link GoodsDetailBean}，将其中的某个属性修改之后，再重新setData()
 * <p>
 * <p>
 * 6、底部的迷你购物车也是通过{@link IGoodsType}的类型进行加载不同的view实现，（到家类型的商品和其他的不一样）
 * 迷你购物车的父类为{@link ICartView},实现类有两个，如下：
 * {@link com.yijiago.ecstore.platform.goods.view.ShopCartView} 到家类商品的迷你购物车
 * {@link com.yijiago.ecstore.platform.goods.view.ShopCartView2} 非到家类商品的迷你购物车
 * <p>
 * 7、基本大部分的点击事件都是通过接口回调到当前类进行处理
 * {@link IGoodItemView}的回调为：{@link GoodsDetailCallback}
 * {@link ICartView}的回调为：{@link OnPayViewClickListener}
 */
public class GoodsDetailFragment extends BaseFragment implements GoodsDetailCallback, OnPayViewClickListener {

    private static final String GOODS_ID = "GOODS_ID";
    public static final String DAOJIA_TYPE = "daojia_type";//到家商品
    public static final String NORMAL_TYPE = "normal_type";//普通商品
    public static final String GLOBAL_TYPE = "global_type";//全球购商品
    public static final String SERVER_TYPE = "server_type";//服务类商品
    public static final String LIANSHEN_TYPE = "lianshen_type";//联盛团商品
    public static final String TIME_TYPE = "time_type";//秒杀类商品 已弃用

    //商品状态
    private String type;
    //商品id
    private String goodsId;
    //
    private String currMpId;

    private String mShareCode;

    private ShareNavDetailPopup shareNavDetailPopup;

    /**
     * 商品状态模式：
     * DaoJiaGoods  到家
     * GlobalGoods  全球购
     * LianshenGoods  联盛团商品
     * MiaoShaGoods  秒杀类商品
     * NormalGoods  普通商品
     * ServiceGoods  服务类商品
     */
    IGoodsType goodsType;

    @BindView(R.id.fl_bottom)
    RelativeLayout fl_bottom;

    @BindView(R.id.ly_tab_bar)
    CommonTabLayout ly_tab_bar;
    @BindView(R.id.iv_connect)
    ImageView iv_connect;
    @BindView(R.id.iv_share)
    ImageView iv_share;
    @BindView(R.id.iv_back)
    ImageView iv_back;
    @BindView(R.id.iv_more)
    ImageView iv_more;
    @BindView(R.id.rl_title)
    RelativeLayout rl_title;
    @BindView(R.id.view_anchor)
    View view_anchor;
    @BindView(R.id.rl_black_title)
    RelativeLayout rl_black_title;
    @BindView(R.id.iv_black_back)
    ImageView iv_black_back;

    @BindView(R.id.iv_black_more)
    ImageView iv_black_more;
    @BindView(R.id.iv_black_share)
    ImageView iv_black_share;
    @BindView(R.id.iv_black_fav)
    ImageView iv_black_fav;
    @BindView(R.id.iv_black_connect)
    ImageView iv_black_connect;
//    @BindView(R.id.webview)
//    WebView webview;

    Map<String, String> guiGeMap = new HashMap<>();//各个规格对应的mapid

    @BindView(R.id.scroll_view)
    NestedScrollView scrollView;
    @BindView(R.id.ll_container)
    LinearLayout ll_container;
    @BindView(R.id.rl_share_price_top)
    RelativeLayout rl_share_price;
    @BindView(R.id.tv_share_price_top)
    TextView tv_share_price;
    //    GoodsDetailAdapter adapter;
    //规格弹窗
    private CenterGuiGePop centerGuiGePop;
    private BottomGuiGePop bottomGuiGePop;
    private BottomEmptyGuiGePop bottomEmptyGuiGePop;
    //购物车列表：当前商品所在店铺的购物车列表
    private List<CartListBean.ProductList> cartList = new ArrayList<>();
    //店铺id
    private long storeId;
    private CartListBean.MerchantList merchant;
    //购物车弹窗
    private CartListPop cartListPop;
    private String goodsName;
    //    private double totalPrice;
    private Map<String, Double> priceForMpId = new HashMap<>();
    private ShareData shareData = new ShareData();
    private int totalNum;//当前商品所在商铺在购物车中的商品总数
    private int cartTotalNum;//购物车中的商品总数
    private List<GuiGeBean> guiGeBeans = new ArrayList<>();//规格实体类
    private boolean singleGuiGe;//单一多规格，库存显示情况，单独显示
    private double price;
    private double originalPrice;
    private double commissionAmount;//分销商品分享赚
    private String pictureUrl;
    private int stockNum;//库存
    private CouponNewPop couponPop;//优惠券弹窗
    private ParameterPop parameterPop;//全球购参数弹窗
    private String packagePrice;//包装费
    private String daoJiaPackagePrice;//到家商品的包装费，会随着商品数量的变化而变化
    private String currGuiGe;//全球购 当前规格文字描述
    private GoodsDetailPromotionPopup promotionPopup;//活动弹窗
    private List<ConnectBean> connectBeans = new ArrayList<>();//联系商家弹窗需要的数据，包括电话号码、客服id
    private ShareNavPopup shareNavPopup;//分享弹窗
    private QuickNavPopup quickNavPopup;//右上角更多的pop弹窗
    private Bitmap shareBitmap;//分享的图片
    //private Bitmap shareCardBitmap;//分享的卡片
    private String shareCardUrl;//分享的卡片
    private String activityText;//联盛团的活动时间拼接的字符串，需要在获取联盛团分享图片时传给后台
    private String itemId;
    int topH;//头部title的高度
    private String playTime;//视频的时长
    private List<String> mpIdList = new ArrayList<>();//多规格时 所有mpId
    private Map<String, GuiGePriceBean> mpIdMap = new HashMap<>();//多规格时 所有mpId对应的价格和库存
    private Map<Long, Boolean> mpIdCanSaleMap = new HashMap<>();//多规格时 所有mpId对应的是否可售
    private int currType;//商品类型  0到家商家 1实物类商家 2跨境购商家 3服务类商家
    private int currGoodsNum;//当前商品在购物车中的总数
    private int groupType;//联盛团类型
    private String promotionId = "0";//联盛团的活动id，用以网络请求
    private String promotionName = "";//联盛团的活动名称，用以分享时存数据库
    private String promotionCode;
    private Boolean areaCanSale = true;//当前区域是否可售
    private boolean isCouponGoods;//券商品
    //预设海报
    private String activityPoster;
    //预设海报文字
    private String shareWords;
    private String code;

    private int minPurchaserTurn;//起订量开关：0-关，1-开
    private int multiple;//是否倍量：0-否，1-是
    private int minPurchaseQty;//起订量
    private MultipleData multipleData;
    public boolean isFav;//是否收藏
    private int jdStoreFlag;//是否是京东商品
    private boolean jdHasStockNum;//京东商品有库存
    private int addCartFlag = 1;//是否能够加购(0是不能加购，1是默认可加购)

    private GoodsDetailsViewModel viewModel;

    public static GoodsDetailFragment newInstance(String goodsId) {
        Bundle args = new Bundle();
        args.putString(GOODS_ID, goodsId);
        GoodsDetailFragment fragment = new GoodsDetailFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        goodsId = getArguments() != null ? getArguments().getString(GOODS_ID) : "";
        currMpId = goodsId;
        EventBus.getDefault().register(this);
        viewModel = new ViewModelProvider(this).get(GoodsDetailsViewModel.class);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (goodsType != null) {
            goodsType.setCloseVideo();
        }
        if (couponPop != null && couponPop.isShowing()) {
            couponPop.dismiss();
        }
        EventBus.getDefault().unregister(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        //每次更新购物车信息

    }


    @Override
    public void onLazyInitViewExt(@Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        ImmersionBar.with(this).fitsSystemWindows(false).statusBarDarkFont(true).statusBarColor(R.color.color_white).init();
        topH = DensityUtils.dip2px(getContext(), 44);
        ly_tab_bar.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                if (position == 0) {
                    //商品信息view的位置
                    int goodsPosition = goodsType.getGoodsPosition();
                    //获取商品信息的view
                    View goods = ll_container.getChildAt(goodsPosition);
                    scrollView.scrollTo(0, goods.getTop() - topH);
                } else if (position == 1) {
                    //评论view的position
                    int commentPosition = goodsType.getGoodsCommentPosition();
                    //商品h5 view的position
                    int detailPosition = goodsType.getGoodsDetailPosition();

                    View comment = ll_container.getChildAt(commentPosition);
                    View detail = ll_container.getChildAt(detailPosition);

                    //判断 "评论view" 是否在 "商品h5 view"上方，哪个view在上方则滑动到哪个view ---后期修改UI后好像都是评论在上方了
//                    if (detailPosition > commentPosition) {
                    scrollView.scrollTo(0, comment.getTop() - topH);
//                    } else {
//                        scrollView.scrollTo(0, detail.getTop() - topH);
//                    }

                } else if (position == 2) {
                    //评论view的position
                    int commentPosition = goodsType.getGoodsCommentPosition();
                    //商品h5 view的position
                    int detailPosition = goodsType.getGoodsDetailPosition();

                    View comment = ll_container.getChildAt(commentPosition);
                    View detail = ll_container.getChildAt(detailPosition);

                    //判断 "评论view" 是否在 "商品h5 view"上方，哪个view在上方则滑动到哪个view ---后期修改UI后好像都是评论在上方了
//                    if (detailPosition > commentPosition) {
                    scrollView.scrollTo(0, detail.getTop() - topH);
//                    } else {
//                        scrollView.scrollTo(0, comment.getTop() - topH);
//                    }

                }
            }
        });
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            //滑动监听
            //处理头部tabLayout的展示
            //goodsType中标记了锚点view的位置，通过view的位置来进行处理滑动监听
            scrollView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View view, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    Log.e("lg", "scrollY---" + scrollY);
                    try {
                        if (scrollY == 0) {
                            rl_title.setVisibility(View.GONE);
                            rl_black_title.setVisibility(View.VISIBLE);
                        } else {
                            rl_title.setVisibility(View.VISIBLE);
                            rl_black_title.setVisibility(View.GONE);
                        }
//                        int position = goodsType.getIndicatePosition();
                        int[] titleLocation = new int[2];
                        rl_title.getLocationInWindow(titleLocation);

                        //商品信息view的位置
                        int goodsPosition = goodsType.getGoodsPosition();
                        //评论view的position
                        int commentPosition = goodsType.getGoodsCommentPosition();
                        //商品h5 view的position
                        int detailPosition = goodsType.getGoodsDetailPosition();
                        //获取对应的view
                        View goods = ll_container.getChildAt(goodsPosition);
                        View comment = ll_container.getChildAt(commentPosition);
                        View detail = ll_container.getChildAt(detailPosition);

                        //获取指定view在屏幕上的位置
                        int[] goodsLocation = new int[2];
                        goods.getLocationInWindow(goodsLocation);

                        int[] commentLocation = new int[2];
                        comment.getLocationInWindow(commentLocation);

                        int[] detailLocation = new int[2];
                        detail.getLocationInWindow(detailLocation);

                        //商品信息view在屏幕上的位置（Y坐标）>=  title底边缘
                        if (goodsLocation[1] - topH >= titleLocation[1]) {
                            ly_tab_bar.setVisibility(View.GONE);
                        } else {
                            //商品信息view在屏幕上的位置（Y坐标）< title底边缘
                            ly_tab_bar.setVisibility(View.VISIBLE);
                            //评论view在h5view下方
//                            if (commentPosition > detailPosition) {
//                                if (detailLocation[1] - topH > titleLocation[1]) {
//                                    ly_tab_bar.setCurrentTab(0);
//                                } else {
//                                    if (commentLocation[1] - topH > titleLocation[1]) {
//                                        ly_tab_bar.setCurrentTab(1);
//                                    } else {
//                                        ly_tab_bar.setCurrentTab(2);
//                                    }
//                                }
//                            } else {//评论view在h5view上方
                            if (commentLocation[1] - topH > titleLocation[1]) {
                                //评论view在屏幕上的位置（Y坐标）>  title底边缘
                                ly_tab_bar.setCurrentTab(0);
                            } else {//评论view在屏幕上的位置（Y坐标）<= title底边缘
                                if (detailLocation[1] - topH > titleLocation[1]) {
                                    //h5 view在屏幕上的位置（Y坐标）>  title底边缘
                                    ly_tab_bar.setCurrentTab(1);
                                } else {
                                    ly_tab_bar.setCurrentTab(2);
                                }
                            }
//                            }
                        }

//                        if (position >= 0) {
//                            Log.e("szfdzf", "ll_container.size:" + ll_container.getChildCount());
//                            View child = ll_container.getChildAt(position);
//                            int top = DensityUtils.dip2px(getContext(), 26);
//
//                            int[] location = new int[2];
//
//                            if (child != null) {
//                                child.getLocationInWindow(location);
//
//                                Log.e("szfdzf", "onScrollChange  location[1]:" + location[1] + "  title[1]:" + title[1] + "  child.gettop:" + child.getTop() + "  scrollY:" + scrollY + "  position:" + position);
//                                if (location[1] > title[1]) {
//                                    ly_tab_bar.setVisibility(View.GONE);
//                                } else {
//                                    ly_tab_bar.setVisibility(View.VISIBLE);
//                                }
//                            }
//                        }

                    } catch (Exception e) {

                    }

                }
            });
        }
        getMerchant(goodsId);
        RxJavaPlugins.setErrorHandler(Functions.emptyConsumer());

        rl_share_price.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                share();
            }
        });

    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();
        tabEntityList.add(new TabEntity("商品"));
        tabEntityList.add(new TabEntity("评论"));
        tabEntityList.add(new TabEntity("详情"));
        return tabEntityList;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.goods_detail_fragment;
    }


    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.view_top)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();

        initNormalList(false);
        viewModel.getProductDetails(this, goodsId);
        viewModel.getCartCount(this);
        viewModel.getCommonList(this, goodsId);


        //每次更新购物车信息
//        getCartNum();
//        getPriceStockListDetail(goodsId);
//        //getPriceList();
//        getPriceListMore(mpIdList);
//        checkStoreTime(String.valueOf(storeId));
//        getCanSale(goodsId);
//        getBottomData();
        viewModel.goodsDetails.observe(getViewLifecycleOwner(), data -> {

            goodsType.setGoodsName(data);
            List<GuiGeBean> guiGeBeans = new ArrayList<>();
            GuiGeBean guiGeBean = new GuiGeBean();
            guiGeBean.mpId = Long.valueOf(data.getMpId());
            guiGeBean.attName = data.getChineseName();
            guiGeBeans.add(guiGeBean);
            goodsType.setPackInfo(guiGeBeans);

        });
        viewModel.commonList.observe(getViewLifecycleOwner(), data -> {
            goodsType.setComment(data, viewModel.totalCount.getValue());
        });
        viewModel.cartCount.observe(getViewLifecycleOwner(), data -> {
            if (goodsType != null) {
                goodsType.setCardNum(data, 0, 0);
            }
        });

        viewModel.addCartSuccess.observe(getViewLifecycleOwner(), data -> {
            showToast("已加入购物车");
            viewModel.getCartCount(GoodsDetailFragment.this);
        });

    }


    private void initList(MerchantProductBean bean, List<PromotionIcon> result) {
//        ly_tab_bar.setCurrentTab(1);
//        ly_tab_bar.setCurrentTab(0);
        MerchantProductBean.ProductOperateType type = bean.getProductOperateType();
        currType = type.getOperateType();//记录商品类型
        if (type.getOperateType() == 0) {
            getGuiGeMapDaoJiaId();
        } else {
            getGuiGeMapId();
        }
        if (result != null && !result.isEmpty()) {
            PromotionIcon icon = result.get(0);
            List<PromotionBean> promotions = icon.getPromotions();
            for (PromotionBean promotionIcon : promotions) {
                Log.e("szfdszf", "promotionType:" + promotionIcon.promotionType);
                if (promotionIcon.promotionType == 2900) {
                    //联盛团类型
                    groupType = promotionIcon.groupType;
                    promotionId = promotionIcon.promotionId;
                    promotionName = promotionIcon.promotionName;
                    promotionCode = bean.getCode();
                    initLianShenList(bean, type.getOperateType(), currType);
                    String time = DateUtil.getTime(promotionIcon.startTime, 18);
                    startTime = promotionIcon.startTime;
                    String time1 = DateUtil.getTime(promotionIcon.endTime, 19);
                    endTime = promotionIcon.endTime;
                    activityText = time + "-" + time1;

//                    List<CommunityGroup> list = bean.getCommunityGrouponList();
//                    if (list != null && !list.isEmpty()){
//                        CommunityGroup group = list.get(0);
//
//
//                    }
                    getSelection(promotionIcon.promotionId);
                    getLimitNum(promotionIcon.promotionId);
                    getProductStatus(promotionIcon.promotionId);
                    getSearchHeaderInfo(promotionIcon.promotionId);
                    getCheckCaptain(promotionIcon.promotionId, bean.getCode(), promotionIcon.captainCommission);
                    Log.e("szfdzf", "type:" + this.type);
                    return;
                }
                /* else if (promotionIcon.promotionType == 1012) {
                    //秒杀类型
                    initMiaoShaList();
                    Log.e("szfdzf", "type:" + this.type);
                    return;
                }*/
            }
        }
        if ("0".equals(promotionId) && type.getOperateType() != 0/* && commissionAmount > 0*/) {//非连胜团，且不是到家，且commissionAmount>0，那么就是分销商品
            getCheckCaptain(null, null, commissionAmount);
        }
//        MerchantProductBean.ProductOperateType type = bean.getProductOperateType();
        switch (type.getOperateType()) {
            case 0://到家
                initDaoJiaList(bean);
                getDistance();
                break;
            case 1://普通商家
                if (bean.getType() == 40) {
                    initServiceList(bean);
                } else {
//                    initNormalList(bean, bean.getType() == 40);
                }

                break;
            case 2://全球购商家
                initGlobalList(bean);
                break;
            case 3://服务类商家
                initServiceList(bean);
                break;
            default:
                initNormalList( false);
                break;
        }
        Log.e("szfdzf", "type:" + this.type);
    }


    /**
     * 获取头部信息
     */
    @SuppressLint("CheckResult")
    private void getSearchHeaderInfo(String promotionId) {
        RetrofitClient.getInstance().getNewApiService().getGroupSearchHeaderInfo(promotionId).compose(HttpSchedulers.applySchedulers()).subscribe(new HttpObserver<GroupGoodsListBean>(_mActivity) {
            @Override
            public void onSuccess(GroupGoodsListBean groupGoodsListBean) {
                if (groupGoodsListBean != null) {
                    if (groupGoodsListBean.startDeliveryOrPickUpTime > 0 && groupGoodsListBean.endDeliveryOrPickUpTime > 0) {
                        goodsType.setPromotionTime(groupGoodsListBean.startDeliveryOrPickUpTime, groupGoodsListBean.endDeliveryOrPickUpTime);
                    }
                            /*if (groupGoodsListBean != null) {
                                activityPoster = groupGoodsListBean.getActivityPoster();
                            }*/

                }

            }
        });
    }

    /**
     * 获取头部信息
     */
    @SuppressLint("CheckResult")
    private void getSelection(String promotionId) {
        RetrofitClient.getInstance().getNewApiService().getSelection(promotionId, code).compose(HttpSchedulers.applySchedulers()).subscribe(new HttpObserver<GoodsPosterBean>(_mActivity) {
            @Override
            public void onSuccess(GoodsPosterBean groupGoodsListBean) {
                if (groupGoodsListBean != null) {
                    activityPoster = groupGoodsListBean.getSelectionPoster();
                    shareWords = groupGoodsListBean.getShareWords();
                }
            }
        });
    }

    int limitNum;

    /**
     * 获取联盛团限购数量
     */
    @SuppressLint("CheckResult")
    private void getLimitNum(String promotionId) {
        Map<String, Object> options = new HashMap<>();
        List<SelectionInfo> selections = new ArrayList<>();
        selections.add(new SelectionInfo(code));
        options.put("hermesId", promotionId);
        options.put("selections", selections);
        RetrofitClient.getInstance().getNewApiService().getLimitNum(options).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            if (result != null && result.getData() != null && !result.getData().isEmpty()) {
                limitNum = result.getData().get(0).getLimitCount();
                goodsType.setLimitNum(limitNum);
            }
        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });
    }

    ProductStatusBean.Data productStatus;

    /**
     * 获取联盛团限购数量
     */
    @SuppressLint("CheckResult")
    private void getProductStatus(String promotionId) {
        Map<String, Object> options = new HashMap<>();
        List<SelectionInfo> selections = new ArrayList<>();
        selections.add(new SelectionInfo(code));
        options.put("hermesId", promotionId);
        options.put("selections", selections);
        RetrofitClient.getInstance().getNewApiService().getProductTime(options).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            if (result != null && result.getData() != null && !result.getData().isEmpty()) {
                productStatus = result.getData().get(0);
                goodsType.setProductStatus(productStatus);

                MultipleData multipleData = new MultipleData();
                minPurchaserTurn = productStatus.getMinPurchaserTurn();
                multipleData.setMinPurchaserTurn(minPurchaserTurn);
                multiple = productStatus.getMultiple();
                multipleData.setMultiple(multiple);
                minPurchaseQty = productStatus.getMinPurchaseQty();
                multipleData.setMinPurchaseQty(minPurchaseQty);
                this.multipleData = multipleData;
                goodsType.setMultipleData(multipleData);
            }
        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });
    }

    private void getDistance() {
//        storeId=2107120000008913&longitude=116.00146&latitude=29.70548&companyId=2100001
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", storeId);
        options.put("companyId", "2100001");
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }

        RetrofitClient.getInstance().getNewApiService().getDistance(options).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            goodsType.setOutDistance("false".equals(result));
        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });
    }

    //初始化服务类商品数据
    private void initServiceList(MerchantProductBean bean) {
//        type = SERVER_TYPE;
//        this.isCouponGoods = bean.getType() == 40;
//        goodsType = new ServiceGoods(ll_container, getContext(), this, this, this, isCouponGoods);
//        fl_bottom.addView(goodsType.getCartView());
//        initTab();
    }

    //初始化全球购商品数据
    private void initGlobalList(MerchantProductBean bean) {
//        type = GLOBAL_TYPE;
//        goodsType = new GlobalGoods(ll_container, getContext(), this, this, this);
//        fl_bottom.addView(goodsType.getCartView());
//        initTab();
    }

    //初始化普通商品数据
    private void initNormalList(boolean isCouponGoods) {
        type = NORMAL_TYPE;
        this.isCouponGoods = isCouponGoods;
        goodsType = new NormalGoods(ll_container, getContext(), this, this, this, isCouponGoods);
        fl_bottom.addView(goodsType.getCartView());
        initTab();
    }

    //初始化秒杀的数据
    private void initMiaoShaList() {
//        type = TIME_TYPE;
//        goodsType = new MiaoShaGoods(ll_container, getContext(), this, this, this);
//        fl_bottom.addView(goodsType.getCartView());
//        initTab();
    }

    //初始化联盛团的数据
    private void initLianShenList(MerchantProductBean bean, int operateType, int currType) {
//        type = LIANSHEN_TYPE;
//        this.isCouponGoods = bean.getType() == 40;
//        goodsType = new LianshenGoods(ll_container, getContext(), this, this, this, operateType, isCouponGoods, currType);
//        fl_bottom.addView(goodsType.getCartView());
//        goodsType.setPromotionType(groupType);
//        initTab();
    }

    private void initTab() {
        ly_tab_bar.setTabData(getTabEntities());
        ly_tab_bar.setCurrentTab(0);
    }

    //初始化到家的数据
    private void initDaoJiaList(MerchantProductBean result) {
//        type = DAOJIA_TYPE;
//        goodsType = new DaoJiaGoods(ll_container, getContext(), this, this, this);
//        fl_bottom.addView(goodsType.getCartView());
//        fl_bottom.setPadding(0, 0, 0, 20);
//        iv_black_more.setVisibility(View.GONE);
//        iv_more.setVisibility(View.GONE);
//        iv_black_connect.setVisibility(View.VISIBLE);
//        iv_black_share.setVisibility(View.VISIBLE);
//        iv_connect.setVisibility(View.VISIBLE);
//        initTab();
    }


    /**
     * 获取商品信息
     *
     * @param goodsId
     */
    public void getMerchant(String goodsId) {

        Map<String, Object> options = new HashMap<>();
        options.put("mpId", goodsId);
        options.put("companyId", "2100001");

        RetrofitClient.getInstance().getNewApiService().getMerchant(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
                    getActionInfo(goodsId, result);
                    goodsName = result.getChineseName();
                    shareData.title = goodsName;
                    shareData.content = result.getSubtitle();
                    shareData.sharePicUrl = result.getMainPictureUrl();
                    shareData.linkUrl = "/pages/goods/pages/index?mpid=" + goodsId;
//                    pictureUrl = result.getMainPictureUrl();
                    code = result.getCode();//
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取活动信息及商铺id
     *
     * @param goodsId
     * @param result
     */
    @SuppressLint("CheckResult")
    private void getActionInfo(String goodsId, MerchantProductBean result) {
        Map<String, Object> options = new HashMap<>();
        options.put("mpIds", goodsId);
        options.put("companyId", "2100001");
        options.put("platformId", "0");
        RetrofitClient.getInstance().getNewApiService()
                .getAction(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(action -> {
//                    hideLoading();
                    storeId = result.getStoreId();
                    playTime = result.getPlayTime();
                    initList(result, action.promotionInfo);
                    getRealTime();
                    getCanSale(goodsId);
                    getAddressListInfo();
                    getAreaSale(goodsId);
                    getMpSaleNum(goodsId);
                    checkStoreTime(String.valueOf(storeId));
                    getBanner(goodsId);

                    getCollectedState();
                    getShopInfo(result.getStoreId());
                    if (currType == 3) {
                        getServicePlan(goodsId);
                    }
                    getMerchantProduct(goodsId, result.getExtField3());
                    getGoodsService(goodsId, result.getStoreId());
                    getComment(goodsId);
//                    getPackInfo(goodsId);
//                    getGuiGeMapId();
//                    getCartNum();
                    getCoupon(result.getMerchantId(), result.getStoreId());
                    goodsType.setGoodsName(result);
                    if (action.promotionInfo != null && !action.promotionInfo.isEmpty()) {
                        PromotionIcon promotionIcon = action.promotionInfo.get(0);
                        List<PromotionBean> promotions = promotionIcon.getPromotions();
                        goodsType.setAction(promotions);
                        for (PromotionBean promotion : promotions) {
                            if (promotion.promotionType == 1014 /*|| promotion.promotionType ==9*/) {
                                goodsType.setPeiSongPromotion(promotion.description);
                            }
                        }
                    }
                    //自提团需要查自提点
                    if (groupType == 0 && type == LIANSHEN_TYPE) {
                        getSelfStationList();
                    }
                    MultipleData multipleData = new MultipleData();
                    minPurchaserTurn = result.getMinPurchaserTurn();
                    multipleData.setMinPurchaserTurn(minPurchaserTurn);
                    multiple = result.getMultiple();
                    multipleData.setMultiple(multiple);
                    minPurchaseQty = result.getMinPurchaseQty();
                    multipleData.setMinPurchaseQty(minPurchaseQty);
                    this.multipleData = multipleData;
                    goodsType.setMultipleData(multipleData);

                }, throwable -> {
//                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getSelfStationList() {
        Map<String, Object> map = new HashMap<>();
        map.put("pageNo", 1);
        map.put("pageSize", 1);
        map.put("promotionId", promotionId);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }
        RetrofitClient.getInstance().getNewApiService().getSearchSelfPosition(map).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(searchResult -> {
            hideLoading();
            if (searchResult.getSelfStationList() != null && searchResult.getSelfStationList().size() > 0) {
                goodsType.setSelfStation(searchResult.getTotalCount());
            }
        }, throwable -> {
            hideLoading();
            showToast(throwable.getMessage());
        });
    }


    private void getRealTime() {
        RetrofitClient.getInstance().getNewApiService().getRealTime(String.valueOf(System.currentTimeMillis()), "0").subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(realTime -> {
            Log.e("szfdzf", "realTime:" + realTime);
        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });

    }

    //    headUrl":"http://ids.yijiago.com/UploadFile/image/yijiago.png",
    //    "nickName":"开机速度很快就受到核辐射的话",
    //    "goodsUrl":"https://img.alicdn.com/imgextra/i3/2088045547/O1CN01qttJwv1qqZeJutCqk_!!2088045547.jpg_430x430q90.jpg",
    //    "originalPrice":333.22,
    //    "rushPrice":1225.96,
    //    "goodsSpu":"锐迈 K5 声波电动牙刷成人充电式情侣套装全自动软毛学生党男女礼物",
    //    "scene":"kk",
    //    "page":"pages/index/index"

    /**
     * 获取分享数据--shareCode
     * 分联盛团和非联盛团两种
     */
    private void getShareImg() {
        Log.e("ssss", "shareBitmap:" + shareBitmap);
        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        Map<String, Object> options = new HashMap<>();

        options.put("type", "52");
        options.put("platformId", "3");
        options.put("companyId", "2100001");
        options.put("guid", userId);
        //if (LIANSHEN_TYPE.equals(type)) {
        options.put("bizValue", mMobile);
        if (!TextUtils.isEmpty(getCaptainId())) {
            options.put("paramId", getCaptainId());
        }
        //}
        RetrofitClient.getInstance().getNewApiService().getShareDataNew(options).compose(HttpSchedulers.applySchedulers()).subscribe(new HttpObserver<ShareInfoBean>(_mActivity) {
            @Override
            public void onSuccess(ShareInfoBean shareInfoBean) {
                //getShareImgReal(shareInfoBean.shareCode);
                //getShareImgCardReal(shareInfoBean.shareCode);
                mShareCode = shareInfoBean != null ? shareInfoBean.shareCode : "";
                if (!StringUtil.isEmpty(activityPoster)) {
                    getActivityPoster(activityPoster);
                } else {
                    getGroupListShareImgNew(shareInfoBean.shareCode);
                }
                getGroupListShareImgNewCard(shareInfoBean.shareCode);
            }
        });

//        if (shareBitmap != null) return;

    }

    /**
     * 获取分享bitmap
     * 分联盛团和非联盛团两种
     * 后台返回的为base64结构的数据，需要解析为bitmap
     *
     * @param shareCode
     */
    /*private void getShareImgReal(String shareCode) {
        if (!LIANSHEN_TYPE.equals(type)) {
            getNormalShareImg(shareCode);
//            new Thread() {
//                @Override
//                public void run() {
//                    super.run();
//                    shareBitmap = BitmapUtil.getBitmap(pictureUrl);
//                }
//            }.start();
//            return;
        } else {
            Log.e("ssss", "activityText:" + activityText);
            if (TextUtils.isEmpty(activityText)) return;
            UserInfoBean.UserInfo userinfo = null;
            try {
                userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (userinfo == null) {
                return;
            }
            Map<String, Object> options = new HashMap<>();
            options.put("avatarUrl", userinfo.getHeadPicUrl());
            options.put("name", userinfo.getNickname());
            options.put("commodityImageUrl", pictureUrl);
            options.put("oldPrice", originalPrice);
            options.put("price", price);
            options.put("commodityDesc", goodsName);
            options.put("page", "pages/goods/pages/index");
            options.put("ut", AccountHelper.getInstance().getToken());
            String scene = "";
            if (!TextUtils.isEmpty(shareCode)) {
                scene = shareCode + "," + goodsId;
            } else {
                scene = goodsId;
            }
//            if (!TextUtils.isEmpty(promotionCode)){
//                scene += "&code="+promotionCode;
//            }
            options.put("scene", scene);//mpid=123456&code=xxxxxx
            options.put("activityText", activityText);


            RetrofitClient.getInstance().getNewApiService()
                    .getShareImg(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(share -> {

//                    shareBitmap = BitmapUtil.base64ToBitmap(share);
                        getPicUrl(share.getData());

                    }, throwable -> {
                        hideLoading();
                        Log.e("szfdzf", "share ：" + throwable.getMessage());
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
    }*/

    long startTime;
    long endTime;
    /*//联盛团分享图片
    private void getShareImgReal(String shareCode) {
        if (!LIANSHEN_TYPE.equals(type)) {
            getNormalShareImg(shareCode);
        } else {
            if (TextUtils.isEmpty(activityText)) return;
            UserInfoBean.UserInfo userinfo = null;
            try {
                userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (userinfo == null) {
                return;
            }
            String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
            Map<String, Object> options = new HashMap<>();
            String scene = "";
            if (!TextUtils.isEmpty(shareCode)) {
                scene = shareCode + "," + goodsId;
            } else {
                scene = goodsId;
            }
            options.put("scene", scene);//mpid=123456&code=xxxxxx
            options.put("name", userinfo.getNickname());
            options.put("activityTimeStart", startTime);
            options.put("activityTimeEnd", endTime);
            options.put("mobile", mMobile);
            options.put("path", "pages/goods/pages/index");
            options.put("savePrice", originalPrice - price);
            options.put("itemNum", 0);

            ArrayList<ShareRequestItem> items = new ArrayList<>();
            ShareRequestItem shareRequestItem = new ShareRequestItem();
            shareRequestItem.setTitle(goodsName);
            shareRequestItem.setImageUrl(pictureUrl);
            shareRequestItem.setPrice(price+"");
            shareRequestItem.setOldPrice(originalPrice+"");
            shareRequestItem.setTop(0);
            items.add(shareRequestItem);
            options.put("items", items);

            RetrofitClient.getInstance().getNewApiService()
                    .getOrderPosterShare(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(share -> {

//                    shareBitmap = BitmapUtil.base64ToBitmap(share);
                        getPicUrl(share.getData());

                    }, throwable -> {
                        hideLoading();
                        Log.e("szfdzf", "share ：" + throwable.getMessage());
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
    }*/

    @SuppressLint("CheckResult")
    private void getActivityPoster(String activityPoster) {
        //showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("posterUrl", activityPoster);
        options.put("path", "pages/goods/pages/index");
        if (!StringUtil.isEmpty(mShareCode)) {
            options.put("scene", mShareCode + "," + goodsId);
        } else {
            options.put("scene", goodsId);
        }
        options.put("circle", 1);
        RetrofitClient.getInstance().getNewApiService().putQrCodeIntoPoster(options).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(share -> {
            if (!"0".equals(share.getCode())) {
                ToastUtil.alert(_mActivity, share.getMessage());
                return;
            }
            getPicUrl(share.getData());
        }, throwable -> {
            hideLoading();
            Timber.e(throwable, throwable.getMessage());
        });
    }

    @SuppressLint("CheckResult")
    private void getGroupListShareImgNew(String shareCode) {
        if (DAOJIA_TYPE.equals(type)) {
            getNormalShareImg(shareCode);
        } else {
            /*UserInfoBean.UserInfo userinfo = null;
            try {
                userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (userinfo == null) {
                return;
            }
            showLoading();
            Map<String, Object> options = new HashMap<>();
            String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
            options.put("name", userinfo.getNickname());
            options.put("groupType", 1);//团类型 0自提团 1快递团
            options.put("mobile", mMobile);
            options.put("title", goodsName);
            options.put("activityName", goodsName);
            options.put("goodsUrl", String.format(Constant.web.URL_GROUP_ACTIVE_PAGE + "?hermesId=%s", promotionId));
            options.put("path", String.format("pages/goods/pages/index"));
            options.put("activityTimeStart", startTime);
            options.put("activityTimeEnd", endTime);
            ArrayList<ShareRequestItem> items = new ArrayList<>();
            ShareRequestItem shareRequestItem = new ShareRequestItem();
            shareRequestItem.setTitle(goodsName);
            shareRequestItem.setImageUrl(pictureUrl);
            shareRequestItem.setPrice(PriceUtils.zHuan2(price));
            shareRequestItem.setOldPrice(PriceUtils.zHuan2(originalPrice));
            shareRequestItem.setTop(0);
            items.add(shareRequestItem);
            options.put("items", items);
            if (!StringUtil.isEmpty(mShareCode)) {
                options.put("scene", mShareCode + "," + goodsId);
            } else {
                options.put("scene", goodsId);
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
                        getPicUrl(share.getData());
                    }, throwable -> {
                        hideLoading();
                        Timber.e(throwable, throwable.getMessage());
                    });*/
        }
    }

    @SuppressLint("CheckResult")
    private void getGroupListShareImgNewCard(String shareCode) {
        if (DAOJIA_TYPE.equals(type)) {
            getNormalShareImg(shareCode);
        } else {
            /*Map<String, Object> options = new HashMap<>();
            ArrayList<ShareRequestItem> items = new ArrayList<>();
            ShareRequestItem shareRequestItem = new ShareRequestItem();
            shareRequestItem.setTitle(goodsName);
            shareRequestItem.setImageUrl(pictureUrl);
            shareRequestItem.setPrice(PriceUtils.zHuan2(price));
            shareRequestItem.setOldPrice(PriceUtils.zHuan2(originalPrice));
            shareRequestItem.setTop(0);
            items.add(shareRequestItem);
            options.put("items", items);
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
                        getCardPicUrl(share.getData());
                    }, throwable -> {
                        hideLoading();
                        Timber.e(throwable, throwable.getMessage());
                    });*/
        }
    }

    /*//联盛团分享卡片
    private void getShareImgCardReal(String shareCode) {
        if (!LIANSHEN_TYPE.equals(type)) {
            getNormalShareImg(shareCode);
        } else {
            if (TextUtils.isEmpty(activityText)) return;
            UserInfoBean.UserInfo userinfo = null;
            try {
                userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (userinfo == null) {
                return;
            }
            Map<String, Object> options = new HashMap<>();
            String scene = "";
            if (!TextUtils.isEmpty(shareCode)) {
                scene = shareCode + "," + goodsId;
            } else {
                scene = goodsId;
            }
            options.put("scene", scene);//mpid=123456&code=xxxxxx
            options.put("name", userinfo.getNickname());
            options.put("userHead", userinfo.getHeadPicUrl());
            options.put("activityTimeStart", startTime);
            options.put("activityTimeEnd", endTime);
            options.put("path", "pages/goods/pages/index");
            options.put("savePrice", originalPrice - price);
            options.put("itemNum", 0);

            ArrayList<ShareRequestItem> items = new ArrayList<>();
            ShareRequestItem shareRequestItem = new ShareRequestItem();
            shareRequestItem.setTitle(goodsName);
            shareRequestItem.setImageUrl(pictureUrl);
            shareRequestItem.setPrice(price+"");
            shareRequestItem.setOldPrice(originalPrice+"");
            shareRequestItem.setTop(0);
            items.add(shareRequestItem);
            options.put("items", items);

            RetrofitClient.getInstance().getNewApiService()
                    .getOrderCardShare(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(share -> {

//                    shareBitmap = BitmapUtil.base64ToBitmap(share);
                        getCardPicUrl(share.getData());

                    }, throwable -> {
                        hideLoading();
                        Log.e("szfdzf", "share ：" + throwable.getMessage());
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
    }*/

    /**
     * 非联盛团商品获取分享bitmap
     * 后台返回为base64数据
     *
     * @param shareCode
     */
    private void getNormalShareImg(String shareCode) {
        Log.e("ssss", "getNormalShareImg:" + shareBitmap);
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (userinfo == null) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        options.put("headUrl", userinfo.getHeadPicUrl());
        options.put("nickName", userinfo.getNickname());
        options.put("goodsUrl", pictureUrl);
        options.put("originalPrice", originalPrice);
        options.put("rushPrice", price);
        options.put("goodsSpu", goodsName);
        options.put("page", "pages/goods/pages/index");
        options.put("ut", AccountHelper.getInstance().getToken());
        String scene = "";
        if (!TextUtils.isEmpty(shareCode)) {
            scene = shareCode + "," + goodsId;
        } else {
            scene = goodsId;
        }
        options.put("scene", scene);//
        Log.e("ssss", "getNormalShareImg---------:" + shareBitmap);

        RetrofitClient.getInstance().getNewApiService().getNormalShareImg(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(share -> {
                    Log.e("ssss--", "getNormalShareImg---------:" + share);
//                    shareBitmap = BitmapUtil.base64ToBitmap(share);
                    getPicUrl(share.getData());

                }, throwable -> {
                    Log.e("szfdzf", "share ：" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 将后台返回的base64格式的数据转为bitmap格式
     *
     * @param base64
     */
    public void getPicUrl(String base64) {
        String s = base64.replace("data:image/png;base64,", "");
        byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        shareBitmap = decodedByte;
//        share_image.setImageBitmap(decodedByte);
        if (shareNavPopup != null) {
            shareNavPopup.setPlaybillBitmap(shareBitmap);
        }
    }

    /**
     * 将后台返回的base64格式的数据转为bitmap格式
     */
    public void getCardPicUrl(String url) {
        shareCardUrl = url;
    }

    /**
     * 检查是否是团长
     */
    private void getCheckCaptain(String promotionId, String codes, double captainCommission) {

        RetrofitClient.getInstance().getNewApiService().checkCaptain().compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(checkCaptainBean -> {
            hideLoading();
//                    Log.v("adsdaa", "==" + checkCaptainBean.getData());
            CacheUtil.saveObject(getContext(), Constants.TUAN_ZHANG_ID, checkCaptainBean.getData().getId());
            if (!TextUtils.isEmpty(checkCaptainBean.getData().getId())) {
                //是团长
//                        getShareMoney(promotionId, codes);
                goodsType.setShareMoney(captainCommission);

                        /*if(captainCommission > 0){
                            rl_share_price.setVisibility(View.VISIBLE);
                            if(String.valueOf(captainCommission).length() > 5){
                                tv_share_price.setText(captainCommission+"");
                            }else {
                                tv_share_price.setText(captainCommission+"元");
                            }
                        }*/

            } else {
                //不是团长
            }
            getShareImg();
        }, throwable -> {
            hideLoading();

            Timber.e(throwable, throwable.getMessage());
        });
    }

//    /**
//     * 分享赚钱
//     *
//     * @param promotionId
//     * @param codes
//     */
//    private void getShareMoney(String promotionId, String codes) {
//        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
//        Map<String, Object> options = new HashMap<>();
//        List<String> codeList = new ArrayList<>();
//        codeList.add(codes);
//        options.put("hermesId", promotionId);
//        options.put("codes", codeList);
//        options.put("companyId", "2100001");
////        {"hermesId":"2107060000007359","codes":["tpnhsgdlyq","2106200000003682","dkhfsr","2106200000003820","2021061503"],"companyId":2100001}
//
//        RetrofitClient.getInstance().getNewApiService()
//                .getShareMoney(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(action -> {
//                    if (action != null && !action.isEmpty()) {
//                        ShareMoneyBean moneyBean = action.get(0);
//                        if (moneyBean != null) {
////                            int m = (int) moneyBean.amount;
//                            goodsType.setShareMoney(moneyBean.amount);// 假数据
//                        }
//                    }
//
//                }, throwable -> {
//                    Timber.e(throwable, throwable.getMessage());
//                });
//    }

    /**
     * 获取优惠券相关信息
     *
     * @param storeId
     */
    @SuppressLint("CheckResult")
    private void getCoupon(long merchantId, long storeId) {
        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        Map<String, Object> options = new HashMap<>();
        options.put("mpIds", goodsId);
        options.put("companyId", "2100001");
        options.put("platformId", "3");
        options.put("userId", userId);
        options.put("merchantIdList", merchantId);
        options.put("storeId", storeId);
        options.put("needDetail", true);
        options.put("sourcePage", 0);
        options.put("payOrderFlag", 0);

        RetrofitClient.getInstance().getNewApiService().getCoupon(options).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(action -> {
            if (action != null && action.size() > 0) {
                CouponData couponData = action.get(0);
                goodsType.setCoupon(couponData.availableCouponTheme);
            }
        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取商品是否下架
     *
     * @param goodsId
     */
    private void getCanSale(String goodsId) {
        if (TextUtils.isEmpty(goodsId)) return;
        Map<String, Object> options = new HashMap<>();
        options.put("mpIds", goodsId);
        options.put("companyId", "2100001");
        options.put("platformId", "3");
        RetrofitClient.getInstance().getNewApiService().canSale(options).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(action -> {

            goodsType.setSaleStatus(action);

            goodsType.setGroupStart(action);

        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 当前地区是否可售
     *
     * @param goodsId
     */
    private void getAreaSale(String goodsId) {
        Map<String, Object> options = new HashMap<>();
        options.put("mpIds", goodsId);
        options.put("companyId", "2100001");
        options.put("platformId", "3");
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        RetrofitClient.getInstance().getNewApiService().areaCanSale(options).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(action -> {
            if (action.containsKey(goodsId)) {
//                        goodsType.setAreaSale(action.get(goodsId));//当前区域不可售
                areaCanSale = action.get(goodsId);
            }
        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 检查营业时间
     *
     * @param shopId
     */
    public void checkStoreTime(String shopId) {
        if (TextUtils.isEmpty(shopId) || "0".equals(shopId)) return;
        if (currType != 0) return;
        ArrayList<String> storeList = new ArrayList<>();
        Map<String, Object> options = new HashMap<>();
        storeList.add(shopId);
        options.put("storeIds", storeList);

        RetrofitClient.getInstance().getNewApiService().checkStoreTime(options).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
//                    if (result.get(0).getStoreState()) {//在营业时间
//
//                    } else {
//
//                    }
            goodsType.setDaoJiaStoreStatus(result.get(0).getStoreState());

        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取价格
     *
     * @param goodsId
     */
    private void getPrice(String goodsId) {
        RetrofitClient.getInstance().getNewApiService().getPriceStockList2(goodsId, "2100001", SysGlobal.getAreaCode()).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            if (result.getPlist() != null && result.getPlist().size() > 0) {
                DetailPriceNewBean.PlistBean plist = result.getPlist().get(0);
                price = plist.getAvailablePrice();
                originalPrice = plist.getOriginalPrice();
                commissionAmount = plist.getCommissionAmount();
                packagePrice = plist.getPackagePrice();
//                        Log.e("szfdzf","packagePrice:"+packagePrice);
                stockNum = plist.getStockNum();
                goodsType.setStockNum(stockNum);
                goodsType.setPrice(plist.getAvailablePrice(), plist.getOriginalPrice(), packagePrice, plist.getMarketPrice());
                goodsType.setTypeOfOperation(plist.getTypeOfOperation());
                //goodsType.setEconomizeMoney(plist.getSelfCommissionAmount());
                double selfCommissionAmount = plist.getSelfCommissionAmount();
                if (plist.getPromotionIcon() != null) {
                    for (PromotionIcon icon : plist.getPromotionIcon()) {
                        if (icon.getPromotionType() == 2900) {
                            //goodsType.setEconomizeMoney(icon.getSelfCommission());
                            selfCommissionAmount = icon.getSelfCommission();
                        }
                    }
                }
                goodsType.setEconomizeMoney(selfCommissionAmount);

                //getShareImg();
            }

        }, throwable -> {

            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取价格
     *
     * @param goodsId
     */
    private void getPriceStockListDetail(String goodsId) {
        String areaCode = "";
        if (!StringUtil.isEmpty(addressAreaCode)) {
            areaCode = addressAreaCode;
        } else {
            areaCode = SysGlobal.getAreaCode();
        }
        RetrofitClient.getInstance().getNewApiService().getPriceStockListDetail(goodsId, "2100001", areaCode).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            if (result.getPlist() != null && result.getPlist().size() > 0) {
                DetailPriceNewBean.PlistBean plist = result.getPlist().get(0);
                price = plist.getAvailablePrice();
                originalPrice = plist.getOriginalPrice();
                commissionAmount = plist.getCommissionAmount();
                packagePrice = plist.getPackagePrice();
//                        Log.e("szfdzf","packagePrice:"+packagePrice);
                stockNum = plist.getStockNum();
                goodsType.setStockNum(stockNum);
                goodsType.setPrice(plist.getAvailablePrice(), plist.getOriginalPrice(), packagePrice, plist.getMarketPrice());
                goodsType.setTypeOfOperation(plist.getTypeOfOperation());
                //goodsType.setEconomizeMoney(plist.getSelfCommissionAmount());
                double selfCommissionAmount = plist.getSelfCommissionAmount();
                if (plist.getPromotionIcon() != null) {
                    for (PromotionIcon icon : plist.getPromotionIcon()) {
                        if (icon.getPromotionType() == 2900) {
                            //goodsType.setEconomizeMoney(icon.getSelfCommission());
                            selfCommissionAmount = icon.getSelfCommission();
                        }
                    }
                }
                goodsType.setEconomizeMoney(selfCommissionAmount);

                //getShareImg();
            }

        }, throwable -> {

            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取当月销售数量
     *
     * @param goodsId
     */
    public void getMpSaleNum(String goodsId) {


        RetrofitClient.getInstance().getNewApiService().getMpSaleNum(goodsId, "0").compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            if (result.getData() != null) {
                if (result.getData().dataList != null && result.getData().dataList.size() > 0) {
                    SaleStatus.SaleStatusBean statusBean = result.getData().dataList.get(0);
                    if (statusBean != null) {
                        goodsType.setSaleNum("月售 " + (/*statusBean.saleNum < 100 ? "小于100" : */statusBean.saleNum));
                    }
                }
            }

        }, throwable -> {

            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取banner数据
     *
     * @param goodsId
     */
    public void getBanner(String goodsId) {

        StringBuilder sb = new StringBuilder("{");
        sb.append("\"mpIds\"").append(":").append("[\"" + goodsId + "\"]").append(",");
        sb.append("\"companyId\"").append(":").append("2100001").append(",");
        sb.append("\"platformId\"").append(":").append("3").append(",");
        sb.append("\"type\"").append(":").append("0");
        sb.append("}");


        RequestBody requestBody = MultipartBody.create(MediaType.parse("text/plain"), sb.toString());

        RetrofitClient.getInstance().getNewApiService().getGoodsBanner(requestBody).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
//                    goodsType.setBanner(result);
            if (result.getData() != null) {
                for (PicBean datum : result.getData()) {
                    if (!TextUtils.isEmpty(datum.pictureUrl)) {
                        pictureUrl = datum.pictureUrl;
                        if (type == DAOJIA_TYPE) {
                            getShareImg();
                        }
                        break;
                    }
                }
            }
            getBannerForVideo(goodsId, result.getData());
        }, throwable -> {
            getBannerForVideo(goodsId, new ArrayList<>());
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取视频类型的banner
     *
     * @param goodsId
     * @param data
     */
    public void getBannerForVideo(String goodsId, List<PicBean> data) {

        StringBuilder sb = new StringBuilder("{");
        sb.append("\"mpIds\"").append(":").append("[\"" + goodsId + "\"]").append(",");
        sb.append("\"companyId\"").append(":").append("2100001").append(",");
        sb.append("\"platformId\"").append(":").append("3").append(",");
        sb.append("\"type\"").append(":").append("1");
        sb.append("}");


        RequestBody requestBody = MultipartBody.create(MediaType.parse("text/plain"), sb.toString());

        RetrofitClient.getInstance().getNewApiService().getGoodsBanner(requestBody).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            List<PicBean> picList = new ArrayList<>();
            if (result != null) {

                List<PicBean> picBeans = result.getData();
                if (picBeans != null && picBeans.size() > 0) {
                    picBeans.get(0).playTime = playTime;
                    picList.addAll(picBeans);
                }
            }
            picList.addAll(data);

            goodsType.setBanner(picList);
        }, throwable -> {

            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取收藏状态
     */
    private void getCollectedState() {
        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");

        RetrofitClient.getInstance().getNewApiService().queryShopFavorite(goodsId, "1", "3", "2100001", userId).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            hideLoading();
            isFav = result.getData().getIsFavorite() == 1;
            iv_black_fav.setImageResource(isFav ? R.mipmap.ic_is_fav_new_new : R.mipmap.ic_no_fav_new_new);
            //头部的收藏不显示
            //goodsType.setCollectedState(result.getData().getIsFavorite() == 1);
        }, throwable -> {
            hideLoading();
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取商铺信息
     *
     * @param storeId http://mb2c.lsyj.branch.oudianyun.com/search/rest/searchShopList?
     *                storeId=2106150000012505&
     *                platformId=3&
     *                longitude=116.00146&
     *                latitude=29.70548&
     *                pageNum=1&
     *                pageSize=10&
     *                modeType=1&
     *                showProduct=1&
     *                returnCustomFields=operateType,merchantFlag,operateType,typeOfOperation,merchantRate&
     *                ignoreDelivery=1&
     *                channelCode=-1&
     *                companyId=210
     */
    private void getShopInfo(long storeId) {
        Map<String, Object> map = new HashMap<>();
        map.put("companyId", "2100001");
        map.put("channelCode", "-1");
        map.put("pageSize", "10");
        map.put("pageNum", 1);
        map.put("modeType", 1);
        map.put("returnCustomFields", "operateType,merchantFlag,operateType,typeOfOperation,merchantRate");
        map.put("pageSize", 1);
        map.put("platformId", 3);
        map.put("areaCode", ShareInfo.getInstance().getAreaCode());
        map.put("ignoreDelivery", "1");
        map.put("showProduct", "1");
        map.put("storeId", storeId);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }

        RetrofitClient.getInstance().getNewApiService().getSearchShopList(map).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(searchResult -> {

            List<ShopBean> itemList = searchResult.getDataList();
//                    if (itemList != null && !itemList.isEmpty()) {
            if (currType == 1) {//普通商品不显示距离和商铺地址
                if (itemList != null & itemList.size() != 0) {
                    itemList.get(0).setAwayFrom("");
                    itemList.get(0).setAddress("");
                }
            }
            goodsType.setShopInfo(itemList);
//                    }

        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());

            showToast(throwable.getMessage());
        });
    }

    //获取服务商品套餐
    public void getServicePlan(String goodsId) {

        RetrofitClient.getInstance().getNewApiService().getMerchantProductPackageByMpId(goodsId).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            goodsType.setServicePlan(result.getData().getContentObject());
        }, throwable -> {

            Timber.e(throwable, throwable.getMessage());
        });
    }

    //获取商品详情 h5的content
    public void getMerchantProduct(String goodsId, String extField3) {

        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("source", "1");
        options.put("lang", "zh_CN");
        options.put("platformId", "3");
        options.put("describeType", "0");
        options.put("mpId", goodsId);

        RetrofitClient.getInstance().getNewApiService().getMerchantProduct(options).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            goodsType.setGoodsInfo(result.getData().content, extField3);
//                    result.getData().content = "<p><img class=\"wscnph\" src=\"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625987536637_52.36979391733719_397a2018-6519-432e-87cd-8ddf976ac8e2.png\" /><img class=\"wscnph\" src=\"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625987536614_31.134829053182177_3b5849c8-88a3-4a3c-a5d2-5d312509d797.jpg\" /><img class=\"wscnph\" src=\"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1625987536876_86.34380756357282_dfef8307-8f3c-4a33-966a-58ae854a6795.jpg\" /></p>";
//
//                    String data = "<style>img{ max-width:100%; height:auto }*{margin:0;padding:0}</style>" + result.getData().content;
//                    webview.loadData(data, "text/html", "UTF-8");
        }, throwable -> {

            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取服务详情
     */
    public void getGoodsService(String goodsId, long storeId) {

        Map<String, Object> options = new HashMap<>();
        options.put("storeId", storeId);
        options.put("modeType", "1");
        options.put("platformId", "3");
        options.put("companyId", "2100001");
        List<String> goodslist = new ArrayList<>();
        goodslist.add(goodsId);
        options.put("mpIds", goodslist);

        RetrofitClient.getInstance().getNewApiService().getGoodService(options).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            goodsType.setGoodsService(result.getData());
        }, throwable -> {

            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取评论
     *
     * @param goodsId
     */
    public void getComment(String goodsId) {
        final String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        ShareInfo instance = ShareInfo.getInstance();
        RetrofitClient.getInstance().getNewApiService().getGoodsComment(instance.getAreaCode(), "2100001", "1", "10", "0", "zh_CH", "0", "0", userId, "0", goodsId, "1").compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            goodsType.setComment(result.getData().getMpcList().getListObj(), result.getData().getRatingUserCount());
        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 规格包装数据 --- 已弃用
     *
     * @param goodsId
     */
    @Deprecated
    public void getPackInfo(String goodsId) {

        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("source", "1");
        options.put("lang", "zh_CN");
        options.put("platformId", "1");
        options.put("mpId", goodsId);

        RetrofitClient.getInstance().getNewApiService().getListMerchantProduct(options).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            if (result.getData() != null && !result.getData().isEmpty()) {
                guiGeBeans.clear();
                for (AttributeBean datum : result.getData()) {
                    if (datum != null && !datum.getList().isEmpty()) {
                        for (GuiGeBean guiGeBean : datum.getList()) {
                            guiGeBeans.add(guiGeBean);
                        }
                    }
                }
                goodsType.setPackInfo(guiGeBeans);
                getGuiGeMapId();
            }

        }, throwable -> {

            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取对应规格的id
     */
    private void getGuiGeMapId() {
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", 2100001);
        options.put("storeId", storeId);
        options.put("platformId", "1");
        options.put("mpId", goodsId);

        RetrofitClient.getInstance().getNewApiService().getGuiGeMapId(options).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            guiGeBeans.clear();
            mpIdList.clear();
            //组装规格弹窗里recycleview的数据guiGeBeans
            for (AttrData datum : result.getData()) {
                if (datum != null && datum.serialAttrList != null) {
                    mpIdList.add(String.valueOf(datum.mpid));
                    //datum.canSale = 0 为这种规格的商品不可售
                    mpIdCanSaleMap.put(datum.mpid, datum.canSale == 0);
                    if (datum.serialAttrList != null && datum.serialAttrList.size() == 1) {
                        singleGuiGe = true;
                    }
                    for (AttrBean attrBean : datum.serialAttrList) {
                        if (!isContaint(attrBean)) {
                            GuiGeBean guiGeBean = new GuiGeBean();
                            guiGeBean.attNameId = attrBean.attrid;
                            guiGeBean.attValueId = attrBean.valueId;
                            guiGeBean.attName = attrBean.attrName;
                            guiGeBean.attValue = attrBean.valueName;
                            if (singleGuiGe) {
                                guiGeBean.mpId = datum.mpid;
                            }
                            guiGeBeans.add(guiGeBean);
                        }
                    }
                }
            }
            //将数据进行排序
            Collections.sort(guiGeBeans);
            goodsType.setPackInfo(guiGeBeans);
            //将各个规格组合对应的mpId组装成map，方便后期取值，比如取对应mpId的价格或者库存等
            //guiGeMap：key->mpId  value:各组合属性通过,拼接
            for (AttrData datum : result.getData()) {
                if (datum != null) {
//                            Collections.sort(datum.serialAttrList);
                    List<String> key = new ArrayList<>();
                    for (AttrBean attrBean : datum.serialAttrList) {
                        key.add(attrBean.valueId);
//                                key += attrBean.valueId + ",";
                    }
                    Log.e("szfdzf", "key:" + key + "  datum.mpid:" + datum.mpid);
                    guiGeMap.put(TextUtils.join(",", key), String.valueOf(datum.mpid));
                }
            }
            Log.e("szfdzf", "guiGeMap:" + guiGeMap.toString());
            getCartNum();
            //getPriceList();
            getPriceListMore(mpIdList);

        }, throwable -> {
            getCartNum();
            Timber.e(throwable, throwable.getMessage());
        });
    }

    private boolean isOnlyAttributeProduct;

    /**
     * 获取对应规格的id
     */
    private void getGuiGeMapDaoJiaId() {
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", 2100001);
        options.put("storeId", storeId);
        options.put("platformId", "1");
        options.put("mpId", goodsId);

        RetrofitClient.getInstance().getNewApiService().getSerialAttributeProductByParam(options).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            guiGeBeans.clear();
            mpIdList.clear();
            List<GuiGeBean> guiGeAttributeBeans = new ArrayList<>();//商品属性规格实体类
            List<GuiGeBean> guiGeSaleAttriuteBeans = new ArrayList<>();//销售属性规格实体类
            //组装规格弹窗里recycleview的数据guiGeBeans（商品属性）
            for (AttributeProductListAttrData datum : result.getData().attributeProductList) {
                if (datum != null && datum.getItems() != null) {
                    //mpIdList.add(String.valueOf(datum.mpid));
                    for (AttributeProductListAttrData.Items attrBean : datum.getItems()) {
                        if (attrBean.getChecked()) {
                            isOnlyAttributeProduct = true;
                            GuiGeBean guiGeBean = new GuiGeBean();
                            guiGeBean.attNameId = 0;
                            guiGeBean.attValueId = "0";
                            guiGeBean.attName = datum.getAttName();
                            guiGeBean.attValue = attrBean.getValue();
                            guiGeAttributeBeans.add(guiGeBean);
                        }
                    }
                }
            }

            //组装规格弹窗里recycleview的数据guiGeBeans（销售属性）
            for (AttrData datum : result.getData().saleAttriuteProductList) {
                if (datum != null && datum.serialAttrList != null) {
                    isOnlyAttributeProduct = false;
                    mpIdList.add(String.valueOf(datum.mpid));
                    for (AttrBean attrBean : datum.serialAttrList) {
                        if (!isContaintSale(attrBean, guiGeSaleAttriuteBeans)) {
                            GuiGeBean guiGeBean = new GuiGeBean();
                            guiGeBean.attNameId = attrBean.attrid;
                            guiGeBean.attValueId = attrBean.valueId;
                            guiGeBean.attName = attrBean.attrName;
                            guiGeBean.attValue = attrBean.valueName;
                            guiGeSaleAttriuteBeans.add(guiGeBean);
                        }
                    }
                }
            }
            //将销售属性进行排序
            Collections.sort(guiGeSaleAttriuteBeans);
            guiGeBeans.addAll(guiGeAttributeBeans);
            guiGeBeans.addAll(guiGeSaleAttriuteBeans);
            goodsType.setPackInfo(guiGeBeans);
            //将各个规格组合对应的mpId组装成map，方便后期取值，比如取对应mpId的价格或者库存等
            //guiGeMap：key->mpId  value:各组合属性通过,拼接
            for (AttrData datum : result.getData().saleAttriuteProductList) {
                if (datum != null) {
//                            Collections.sort(datum.serialAttrList);
                    List<String> key = new ArrayList<>();
                    for (AttrBean attrBean : datum.serialAttrList) {
                        key.add(attrBean.valueId);
//                                key += attrBean.valueId + ",";
                    }
                    Log.e("szfdzf", "key:" + key + "  datum.mpid:" + datum.mpid);
                    guiGeMap.put(TextUtils.join(",", key), String.valueOf(datum.mpid));
                }
            }
            Log.e("szfdzf", "guiGeMap:" + guiGeMap.toString());
            getCartNum();
            //getPriceList();
            getPriceListMore(mpIdList);

        }, throwable -> {
            getCartNum();
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 通过id获取商品详情价格
     */
    @SuppressLint("CheckResult")
    private void getPriceList() {
        if (mpIdList.isEmpty()) return;
        String itemIdsString = TextUtils.join(",", mpIdList);
        RetrofitClient.getInstance().getNewApiService().getPriceStockList2(itemIdsString, "2100001", SysGlobal.getAreaCode()).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                mpIdMap.put(String.valueOf(price.getMpId()), new GuiGePriceBean(price.getAvailablePrice(), price.getOriginalPrice(), price.getStockNum()));
            }

        }, throwable -> {
            hideLoading();
            Log.e("szfdzf111", throwable.toString());
            Timber.e(throwable, throwable.getMessage());
        });
    }

    List<String> surplusMpIdList;//剩余商品ID（超过50个商品，分批查价格）

    /**
     * 通过id获取商品详情价格(兼容一下超过50的情况)
     */
    @SuppressLint("CheckResult")
    private void getPriceListMore(List<String> mpIdList) {
        if (mpIdList.isEmpty()) return;
        final boolean isMoreThan50;
        int size = mpIdList.size();
        List<String> currentMpIdList = new ArrayList<>();
        if (size > 50) {
            currentMpIdList = mpIdList.subList(0, 50);
            surplusMpIdList = mpIdList.subList(50, mpIdList.size());
            isMoreThan50 = true;
        } else {
            currentMpIdList = mpIdList;
            isMoreThan50 = false;
        }
        String itemIdsString = TextUtils.join(",", currentMpIdList);
        RetrofitClient.getInstance().getNewApiService().getPriceStockList2(itemIdsString, "2100001", SysGlobal.getAreaCode()).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            if (mpIdCanSaleMap != null && mpIdCanSaleMap.size() > 0) {
                for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                    for (long mpId : mpIdCanSaleMap.keySet()) {
                        if (mpId == price.getMpId() && mpIdCanSaleMap.get(mpId)) {
                            price.setStockNum(0);
                        }
                    }
                }
            }
            for (DetailPriceNewBean.PlistBean price : result.getPlist()) {
                if (singleGuiGe && !guiGeBeans.isEmpty()) {
                    for (GuiGeBean guiGeBean : guiGeBeans) {
                        if (price.getMpId() == guiGeBean.mpId) {
                            guiGeBean.noNum = price.getStockNum() == 0;
                        }
                    }
                }
                mpIdMap.put(String.valueOf(price.getMpId()), new GuiGePriceBean(price.getAvailablePrice(), price.getOriginalPrice(), price.getStockNum()));
            }
            if (isMoreThan50) {
                getPriceListMore(surplusMpIdList);
            }

        }, throwable -> {
            hideLoading();
            Log.e("szfdzf111", throwable.toString());
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * guiGeBeans中是否已经包含当前规格
     *
     * @param attrBean
     * @return
     */
    private boolean isContaintSale(AttrBean attrBean, List<GuiGeBean> guiGeSaleAttriuteBeans) {
        for (GuiGeBean guiGeBean : guiGeSaleAttriuteBeans) {
            if ((!TextUtils.isEmpty(attrBean.valueId) && attrBean.valueId.equals(guiGeBean.attValueId)) && guiGeBean.attNameId == attrBean.attrid) {
                return true;
            }
        }
        return false;
    }


    /**
     * guiGeBeans中是否已经包含当前规格
     *
     * @param attrBean
     * @return
     */
    private boolean isContaint(AttrBean attrBean) {
        for (GuiGeBean guiGeBean : guiGeBeans) {
            if ((!TextUtils.isEmpty(attrBean.valueId) && attrBean.valueId.equals(guiGeBean.attValueId)) && guiGeBean.attNameId == attrBean.attrid) {
                return true;
            }
        }
        return false;
    }

    /**
     * 加入购物车前判断是否登录
     */
    public void addCartIfLogin(String mapId) {
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
//            if (currType == 1 || currType == 2) {
//                showAddCartPop(false);
//            } else {
            addCart(mapId, 1);
//            }
        });
    }

    /**
     * 显示加入购物车的弹窗
     * bottomEmptyGuiGePop为单规格商品的弹窗
     *
     * @param isForPay
     */
    private void showAddCartPop(boolean isForPay) {
        if (bottomEmptyGuiGePop == null) {
            bottomEmptyGuiGePop = new BottomEmptyGuiGePop(getContext());
            bottomEmptyGuiGePop.setListener(new BottomEmptyGuiGePop.IAddOrSubGoods() {
                @Override
                public void popAddCart(List<GuiGeBean> selectBean, int num) {
                    if (guiGeMap.isEmpty()) {
                        addCartIfLogin(goodsId, num);
                    } else {
                        List<String> keys = new ArrayList<>();
                        for (GuiGeBean guiGeBean : selectBean) {
                            keys.add(guiGeBean.attValueId);
                        }
//                        Collections.sort(keys);
                        String key = "";
                        for (String guige : keys) {
                            key += guige + ",";
                        }
                        Log.e("szfdszf", "guiGeMap:" + key);
                        if (guiGeMap.containsKey(key)) {
                            addCartIfLogin(guiGeMap.get(key), num);
                        } else {
                            addCartIfLogin(goodsId, num);
                        }
                    }
                }

                @Override
                public void popRemoveCart(List<GuiGeBean> selectBean, String itemIds) {
                    removeCard(itemIds);
                }

                @Override
                public void updateCartNum(List<GuiGeBean> selectBean, CartListBean.ProductList cart, int num) {
                    updateGoodsCount(cart, num);
                }

                @Override
                public void guigeChange(String key) {
                    if (guiGeMap.containsKey(key)) {
                        currMpId = guiGeMap.get(key);
                    }
                }

                @Override
                public void forPay(int num) {
                    ArrayList<String> itemIds = new ArrayList<>();
                    itemIds.add(itemId);
                    // 结算 - 跳转 我的订单 ( 订单确认 )
                    String s = "[{\"mpId\":" + goodsId + ",\"num\":" + num + ",\"isMain\":0}]";
                    if (LIANSHEN_TYPE.equals(type)) {// 联盛团
                        if (currType == 3) {
                            servicePay(itemIds, s, Long.parseLong(promotionId));
//                            start(ServiceCheckoutFragment.newInstance(itemIds,s,Long.parseLong(promotionId)));
                        } else {
                            lianShenPay(itemIds, s, Long.parseLong(promotionId));
//                            start(GroupBuyCheckoutFragment.newInstance(itemIds, 7, s, Long.parseLong(promotionId)));
                        }
                        return;
                    }
                    normalAndGolbalPay(itemIds, s);
//                    switch (currType) {
//                        case 2: // 跨境购商家
//                            start(PlatformCheckoutFragment.newInstance(CartMode.MODE_FASTBUY, Trade.TYPE_OVERSEA, itemIds,7,s));
//                            break;
//                        case 1: // 实物类商家
//                            start(PlatformCheckoutFragment.newInstance(CartMode.MODE_FASTBUY, Trade.TYPE_NORMAL, itemIds,7,s));
//                            break;
//                    }
                }
            });
//            CartListBean.ProductList productList = null;
//            for (CartListBean.ProductList productList1 : cartList) {
//                if (goodsId.equals(String.valueOf(productList1.getMpId()))) {
//                    productList = productList1;
//                }
//            }
//            bottomEmptyGuiGePop.setData(goodsId,goodsName, new ArrayList<>(), cartList, guiGeMap, priceForMpId, price, originalPrice, pictureUrl, currGoodsNum,stockNum);
        }
        CartListBean.ProductList currPro = null;
        for (CartListBean.ProductList productList : cartList) {
            if (goodsId.equals(String.valueOf(productList.getMpId()))) {
                currPro = productList;
            }
        }
        bottomEmptyGuiGePop.setData(goodsId, goodsName, new ArrayList<>(), currPro, guiGeMap, priceForMpId, price, originalPrice, pictureUrl, currGoodsNum, stockNum);
        bottomEmptyGuiGePop.setStoreNum(stockNum);
        bottomEmptyGuiGePop.setGuiGeInfo(mpIdMap);
        bottomEmptyGuiGePop.isForPay(isForPay);
        bottomEmptyGuiGePop.setMultipleData(multipleData);
//        bottomEmptyGuiGePop.setCurrNum(currGoodsNum);
//        bottomGuiGePop.setTotalPrice(cartList,priceForMpId);
//        bottomEmptyGuiGePop.setPriceForMpId(cartList, priceForMpId);

        bottomEmptyGuiGePop.showPopupWindow();
    }

    /**
     * 普通商品、全球购商品立即购买
     * 需要判断是否可以立即购买 -> 跳转到指定结算页或者toast
     *
     * @param cartIdsList
     * @param mSkusVlaue
     */
    @SuppressLint("CheckResult")
    private void normalAndGolbalPay(ArrayList<String> cartIdsList, String mSkusVlaue) {
        showLoading();
        Map<String, Object> options = getOptions();
        options.put("itemIds", cartIdsList);
        //立即购买的标识
        options.put("businessType", 7);

        //详情页理解购买
        if (!TextUtils.isEmpty(mSkusVlaue)) {
            options.put("skus", mSkusVlaue);
        }

        //联盛团活动促销id
//        if (mCommunityGrouponId > 0) {
//            options.put("communityGrouponId", mCommunityGrouponId);
//        }

        //是否是团长身份
        String captainId = getCaptainId();
        if (!TextUtils.isEmpty(captainId)) {
            options.put("captainId", captainId);
        }
        if (!TextUtils.isEmpty(receiverId)) {
            options.put("receiverId", receiverId);
        }
        RetrofitClient.getInstance().getNewApiService().initOrderNew(options).compose(HttpSchedulers.applySchedulers()).subscribe(new HttpObserver<CheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(CheckoutBean checkoutBean) {
                hideLoading();
                switch (currType) {
                    case 2: // 跨境购商家
                        start(PlatformCheckoutFragment.newInstance(CartMode.MODE_FASTBUY, Trade.TYPE_OVERSEA, cartIdsList, 7, mSkusVlaue, isCouponGoods, receiverId));
                        break;
                    case 1: // 实物类商家
                        start(PlatformCheckoutFragment.newInstance(CartMode.MODE_FASTBUY, Trade.TYPE_NORMAL, cartIdsList, 7, mSkusVlaue, isCouponGoods, receiverId));
                        break;
                }
            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                hideLoading();
                ToastUtil.alertCenter(getContext(), message);
            }
        });
    }

    /**
     * 服务类商品 立即购买
     * 需要判断是否可以立即购买 -> 跳转到指定结算页或者toast
     *
     * @param cartIdsList
     * @param mSkusVlaue
     * @param id
     */
    @SuppressLint("CheckResult")
    private void servicePay(ArrayList<String> cartIdsList, String mSkusVlaue, long id) {
        showLoading();
        Map<String, Object> options = getOptions();
        options.put("itemIds", cartIdsList);
        options.put("businessType", 7);
        options.put("companyId", 2100001);

        //详情页立即购买
        if (!TextUtils.isEmpty(mSkusVlaue)) {
            options.put("skus", mSkusVlaue);
        }

        //联盛团活动促销id
        if (id > 0) {
            options.put("communityGrouponId", id);
        }

        //是否是团长身份
        String captainId = getCaptainId();
        if (!TextUtils.isEmpty(captainId)) {
            options.put("captainId", captainId);
        }
        RetrofitClient.getInstance().getNewApiService().initOrderNew(options).compose(HttpSchedulers.applySchedulers()).subscribe(new HttpObserver<CheckoutBean>(_mActivity) {

            @Override
            public void onSuccess(CheckoutBean checkoutBean) {
                hideLoading();
                start(ServiceCheckoutFragment.newInstance(cartIdsList, mSkusVlaue, id));

            }

            @Override
            public void onFailure(String code, String message) {
                super.onFailure(code, message);
                hideLoading();
                ToastUtil.alertCenter(getContext(), message);
            }
        });
    }

    /**
     * 购物车_结算
     */
    @SuppressLint("CheckResult")
    private void lianShenPay(ArrayList<String> cartIdsList, String skus, long id) {
        showLoading();
        Map<String, Object> options = getOptions();
        options.put("companyId", 2100001);
        options.put("itemIds", cartIdsList);
        //立即购买的标识
        options.put("businessType", 7);

        //详情页理解购买
        if (!TextUtils.isEmpty(skus)) {
            options.put("skus", skus);
        }

        //联盛团活动促销id
        options.put("communityGrouponId", id);

        //是否是团长身份
        String captainId = getCaptainId();
        if (!TextUtils.isEmpty(captainId)) {
            options.put("captainId", captainId);
        }
        RetrofitClient.getInstance().getNewApiService().initOrderNew(options).compose(HttpSchedulers.applySchedulers()).subscribe(new HttpObserver<CheckoutBean>(_mActivity) {
            @Override
            public void onSuccess(CheckoutBean checkoutBean) {
                hideLoading();
                start(GroupBuyCheckoutFragment.newInstance(cartIdsList, 7, skus, Long.parseLong(promotionId), currType, groupType + ""));
            }

            @Override
            public void onFailure(String code, String message) {
                hideLoading();
                super.onFailure(code, message);
                ToastUtil.alertCenter(getContext(), message);
            }
        });
    }

    /**
     * 子类接口请求公用参数
     */
    protected Map<String, Object> getOptions() {
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("platformId", "3");
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }
        return options;
    }

    /**
     * 获取团长id
     */
    protected String getCaptainId() {
        return CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
    }

    /**
     * 加入购物车前判断是否登录
     */
    public void addCartIfLogin(String mapId, int num) {
//        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
        addCart(mapId, num);
//        });
    }

    String addressAreaCode = "";
    String detailAddress = "";
    String receiverId = "";

    /**
     * 获取默认收货地址
     */
    @SuppressLint("CheckResult")
    private void getAddressListInfo() {
        RetrofitClient.getInstance().getNewApiService().getAllAddressForm3("2100001").compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            if (result != null && !result.getData().isEmpty()) {
                List<AddressListItem> addressVOList = result.getData();
                for (AddressListItem item : addressVOList) {
                    if (item.getIsDefault() == 1) {
                        goodsType.setShipTo(item.getDetailAddress());
                        addressAreaCode = item.getRegionCode();
                        detailAddress = item.getDetailAddress();
                        receiverId = item.getId();
                    }
                }
            }
            getBottomData();
            getPriceStockListDetail(goodsId);
        }, throwable -> {
            getBottomData();
            getPriceStockListDetail(goodsId);
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 获取页面数据
     */
    @SuppressLint("CheckResult")
    private void getBottomData() {
        if (storeId <= 0) return;
        if (TextUtils.isEmpty(String.valueOf(storeId))) return;
//        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", storeId);
        RetrofitClient.getInstance().getNewApiService().getStoreHome(option).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(restut -> {
            goodsType.setBottonData(restut.getData());
            jdStoreFlag = restut.getData().getJdStoreFlag();
            addCartFlag = restut.getData().getAddCartFlag();
            if (goodsType != null) {
                goodsType.setAddCartFlag(addCartFlag == 0);
            }
            if (jdStoreFlag == 1) {
                queryAreaStockState(1, false, "", null);
            }
            if (restut.getData() != null) {
                String s1 = restut.getData().getTelPhone1();
                if (!TextUtils.isEmpty(s1)) {
                    connectBeans.add(new ConnectBean(s1, ""));
                }
                String s2 = restut.getData().getTelPhone2();
                if (!TextUtils.isEmpty(s2)) {
                    connectBeans.add(new ConnectBean(s2, ""));
                }
                String s3 = restut.getData().getTelPhone3();
                if (!TextUtils.isEmpty(s3)) {
                    connectBeans.add(new ConnectBean(s3, ""));
                }
                String groupId = restut.getData().getCsTekGroupId();
                if (!TextUtils.isEmpty(groupId)) {
                    connectBeans.add(new ConnectBean("", groupId));
                }
            }
        }, throwable -> {
            hideLoading();
        });
    }

    private void queryAreaStockState(int mpNum, boolean addCart, String mapId, CartListBean.ProductList goodsVO) {
        String address = "";
        if (!StringUtil.isEmpty(detailAddress)) {
            address = detailAddress;
        } else {
            ShareInfo shareInfo = ShareInfo.getInstance();
            //用定位的地址，默认浔阳区
            address = shareInfo != null ? shareInfo.getDetailsAddress() : "";
        }
        Map<String, Object> option = new HashMap<>();
        option.put("mpId", goodsId);
        option.put("mpNum", mpNum);
        option.put("detailAddress", address);
        RetrofitClient.getInstance().getNewApiService().queryAreaStockState(option).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(dataBean -> {
            if (dataBean.getData()) {
                if (addCart) {
                    jdHasStockNum = true;
                    if (goodsVO != null) {
                        updateGoodsCount(goodsVO, mpNum);
                    } else {
                        addCart(mapId, mpNum);
                    }
                }
                if (!addCart) {
                    goodsType.setStockNum(false);
                }
            } else {
                if (addCart) {
                    showToast("库存不足");
                }
                if (!addCart) {
                    goodsType.setStockNum(true);
                }
            }

        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
            ToastUtil.alert(getContext(), throwable.getMessage());
        });
    }

    /**
     * 加入购物车
     */
    @SuppressLint("CheckResult")
    public void addCart(String mapId, int num) {
//        if (jdStoreFlag == 1 && !jdHasStockNum) {
//            queryAreaStockState(num, true, mapId, null);
//            return;
//        }
//        if (minPurchaseQty > 1 && minPurchaserTurn == 1) {
//            num = minPurchaseQty;
//        }
//        if (!areaCanSale) {
//            ToastUtil.alertCenter(getContext(), "当前区域不可售");
//            return;
//        }
        AddCartReq.GoodsReq req = new AddCartReq.GoodsReq(
                0, num, mapId
        );
        AddCartReq params = AddCartReq.getParams();
        params.detail = req;
        viewModel.addCart(GoodsDetailFragment.this, params);
//        DialogUtil.showYJGLoadingDialog(getContext());
//        showLoading();
//
//        Map<String, Object> options = new HashMap<>();
//        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
//        options.put("num", num);
//        options.put("lang", "zh_CN");
//        options.put("platformId", "3");
//        options.put("describeType", "0");
//        if (!StringUtil.isEmpty(productAttrString) && type == DAOJIA_TYPE) {
//            options.put("checkProductAttr", productAttrString);
//            productAttrString = "";
//        }
//        options.put("mpId", mapId);
//
//        RetrofitClient.getInstance().getNewApiService().addCart(options).compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
//            hideLoading();
////                    DialogUtil.dismissYJGLoadingDialog();
//            if (result.getCode() == 0) {
//                ToastUtil.alertCenter(getContext(), "加入购物车成功");
//                getCartNum();
//                getMpSaleNum(goodsId);
//            } else {
//                ToastUtil.alert(getContext(), result.getMessage());
//                getCartNum();
//                getMpSaleNum(goodsId);
//            }
//        }, throwable -> {
////                    DialogUtil.dismissYJGLoadingDialog();
//            hideLoading();
//            Timber.e(throwable, throwable.getMessage());
//        });
    }

    /**
     * 获取购物车数量
     * 在当前方法中需要梳理当前商品所属商铺在购物车中的商铺有哪些
     */
    private void getCartNum() {
        if (storeId <= 0) return;
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("v", "1.2");
        options.put("platformId", "3");
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        options.put("sessionId", sessionId);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }
//        options.put("storeId", String.valueOf(storeId));

        RetrofitClient.getInstance().getNewApiService().cartList(options).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            cartList.clear();
            totalNum = 0;
            currGoodsNum = 0;
            cartTotalNum = 0;
            try {
                cartTotalNum = result.getSummary().getTotalNum();
            } catch (Exception e) {
                e.printStackTrace();
            }
            double price = 0;
            double beforeAmount = 0;
            double packagingFee = 0;
            double peiSong = 0;
            goodsType.setDiscount(0);
            for (CartListBean.MerchantList merchantList : result.getMerchantList()) {
                if (merchantList.getProductGroups() != null) {
                    Log.e("szfzf", "merchantList:" + merchantList.getProductGroups().size());

                    for (CartListBean.ProductGroups productGroup : merchantList.getProductGroups()) {
                        Log.e("szfzf", "productGroup.getStoreId() :" + productGroup.getStoreId() + "  storeId:" + storeId);
                        if (productGroup.getStoreId() == storeId) {
                            Log.e("szfdzf", "productGroup.getStoreId() == storeId");
                            this.merchant = merchantList;
                            cartList.addAll(productGroup.getProductList());

                            if (DAOJIA_TYPE.equals(type)) {
                                try {
                                    goodsType.setDiscount(merchantList.getSummary().getDiscount());
                                    price = merchantList.getSummary().getAmount();
                                    beforeAmount = merchantList.getSummary().getBeforeAmount();
                                    packagingFee = merchantList.getSummary().getPackagingFee();
                                    peiSong = merchantList.getSummary().getTotalDeliveryFee();
                                    daoJiaPackagePrice = String.valueOf(merchantList.getSummary().getPackagingFee());
                                    if (cartListPop != null)
                                        cartListPop.setPackagePrice(daoJiaPackagePrice);
                                } catch (Exception e) {
                                    goodsType.setDiscount(0);
                                    e.printStackTrace();
                                }
                            }
                            if (guiGeMap.isEmpty()) {

                                for (CartListBean.ProductList productList : productGroup.getProductList()) {
//                                            cartTotalNum += productList.getNum();
                                    Log.e("szfdzf", "1111:" + productList.getNum() + " goodsId:" + goodsId + " productList.getMpId():" + productList.getMpId() + "  productList.getItemId():" + productList.getItemId());
                                    if (goodsId.equals(String.valueOf(productList.getMpId()))) {
                                        priceForMpId.put(goodsId, productList.getTotalPrice());
                                        if (!DAOJIA_TYPE.equals(type)) {
                                            price = priceForMpId.get(goodsId);
                                        }

                                        goodsType.setGuiGeInfo(guiGeMap, currGuiGe);
                                        currGoodsNum = productList.getNum();
                                        itemId = productList.getItemId();
                                    }
//                                            totalPrice = productList.getTotalPrice();
                                }
//                                        totalPrice = productGroup.getTotalPrice();
                                Log.e("ssss", "3333price:" + price);
//                                        goodsType.setTotalPrice(price);

                            } else {
                                Log.e("szfdzf", "2222:");
                                boolean first = true;
                                for (CartListBean.ProductList productList : productGroup.getProductList()) {
//                                            cartTotalNum += productList.getNum();
                                    if (guiGeMap.containsValue(String.valueOf(productList.getMpId()))) {
                                        priceForMpId.put(String.valueOf(productList.getMpId()), productList.getTotalPrice());
                                        if (first) {
                                            getCurrentGuiGe(String.valueOf(productList.getMpId()));
                                            if (!TextUtils.isEmpty(currGuiGe)) first = false;
                                        }
                                        currGoodsNum += productList.getNum();
                                    }
                                }
                                goodsType.setGuiGeInfo(guiGeMap, currGuiGe);
                                if (!DAOJIA_TYPE.equals(type)) {
                                    for (String s : priceForMpId.keySet()) {
                                        price += priceForMpId.get(s);
                                        Log.e("ssss", "priceForMpId.get(s):" + priceForMpId.get(s) + "  price:" + price);
                                    }
                                }
                                Log.e("ssss", "price:" + price);
//                                        goodsType.setTotalPrice(price);
                            }
                        } else {
//                                    for (CartListBean.ProductList productList : productGroup.getProductList()) {
//                                        cartTotalNum += productList.getNum();
//                                    }
                        }
                    }

                }
            }
            goodsType.setGuiGeInfo(guiGeMap, currGuiGe);
            Log.e("szfdzf<<<<<<", "price" + price);
            String cannotCheckoutReason = "";
            if (merchant != null && merchant.getSummary() != null) {
                cannotCheckoutReason = merchant.getSummary().getCannotCheckoutReason();
            }
            goodsType.setTotalPrice(price, beforeAmount, packagingFee, cannotCheckoutReason);
            goodsType.setCardPeiSong(peiSong);
            for (CartListBean.ProductList productList : cartList) {
                totalNum += productList.getNum();
            }
            Log.e("szfdzf", "setCardNum1111:" + currGoodsNum + "  totalNum:" + totalNum);
            goodsType.setCardNum(cartTotalNum, totalNum, currGoodsNum);
            if (centerGuiGePop != null) {
//                        centerGuiGePop.setTotalPrice(priceForMpId.get(currMpId), totalNum);
                centerGuiGePop.setPriceForMpId(cartList, priceForMpId);
            }
            if (bottomGuiGePop != null) {
                bottomGuiGePop.setPriceForMpId(cartList, priceForMpId);
            }
            if (totalNum == 0) {

                if (cartListPop != null) {
                    cartListPop.setData(cartList);
                    cartListPop.dismiss();
                }
            }

            if (totalNum > 0) {
                if (cartListPop != null && cartListPop.isShowing()) {
                    cartListPop.setData(cartList);
                }
            }

        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });

    }

    /**
     * 获取指定mpId对应的规格参数，用于个别UI的展示
     *
     * @param mpid
     */
    private void getCurrentGuiGe(String mpid) {
        currGuiGe = "";
        String key = "";
        Iterator<String> it = guiGeMap.keySet().iterator();
        while (it.hasNext()) {
            String k = it.next();
            String v = guiGeMap.get(k);
            if (v.equals(mpid)) {
                key = k;
            }
        }
        String[] items = key.split(",");
        for (String item : items) {
            for (GuiGeBean guiGeBean : guiGeBeans) {
                if (item.equals(String.valueOf(guiGeBean.attValueId))) {
                    currGuiGe += guiGeBean.attValue + " ";
                    break;
                }
            }
        }
    }

    /**
     * 删除商品
     *
     * @param itemIds
     */
    @SuppressLint("CheckResult")
    public void deleteGoodsItem(String itemIds) {
        Log.e("szfdzf---------", "deleteGoodsItem");

        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("activityPlatform", 1);
        options.put("businessType", 1);
        options.put("positioner", info.getPositioner());
        options.put("itemIdList", itemIds);

        RetrofitClient.getInstance().getNewApiService().removeItemBatch(options).compose(GoodsDetailFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).observeOn(AndroidSchedulers.mainThread()).subscribeOn(Schedulers.io()).subscribe(result -> {
            if (result.isSuccessful()) {
                ToastUtil.alertCenter(getContext(), "删除成功");
                // 刷新整个列表
//                        getShopcarInfo();
                getCartNum();
            }
        }, throwable -> {
            ToastUtil.alertCenter(getContext(), throwable.getMessage());
        });
    }


    /**
     * 结算 - 跳转 订单确认页
     */
    public void doSettlement() {
        int num = 1;
        if (SERVER_TYPE.equals(type) && minPurchaseQty > 1 && minPurchaserTurn == 1) {
            num = minPurchaseQty;
        }
        ArrayList<String> itemIds = new ArrayList<>();
        //服务类商品、联盛团的服务团
        if (SERVER_TYPE.equals(type) || (LIANSHEN_TYPE.equals(type) && groupType == 2)) {
            //不能加入购物车
//            [{\"mpId\":2107090000004127,\"num\":1,\"isMain\":0}]
            String s = "[{\"mpId\":" + goodsId + ",\"num\":" + num + ",\"isMain\":0}]";
            Log.e("szfdzf", s);
            servicePay(itemIds, s, Long.parseLong(promotionId));
//            start(ServiceCheckoutFragment.newInstance(itemIds, s));
            return;
        }


        if (merchant == null || cartList.isEmpty()) return;

        if (!StringUtil.isEmpty(merchant.getSummary().getCannotCheckoutReason())) {
            if ("单品不送".equals(merchant.getSummary().getCannotCheckoutReason())) {
                ToastUtil.alertCenter(getContext(), "该商品单点无法配送");
                return;
            } else if ("未选必选品".equals(merchant.getSummary().getCannotCheckoutReason())) {
                ToastUtil.alertCenter(getContext(), "需添加【必选品】中的商品 才可以下单~");
                return;
            }
        }

        //到家类商品
        if (DAOJIA_TYPE.equals(type)) {
            for (CartListBean.ProductList productList : cartList) {
                itemIds.add(productList.getItemId());
            }
        } else {
            //非到家类商品（包含 普通商品、全球购商品、联盛团的自提团、联盛团的快递团）
            for (CartListBean.ProductList productList : cartList) {
                if (guiGeMap.isEmpty()) {
                    if (goodsId.equals(String.valueOf(productList.getMpId()))) {
                        itemIds.add(productList.getItemId());
                    }
                } else {
                    if (guiGeMap.containsValue(String.valueOf(productList.getMpId()))) {
                        itemIds.add(productList.getItemId());
                    }
                }
            }
        }
        Log.e("szfdzf111", "list:" + itemIds.toString());
        if (itemIds.isEmpty()) {
            if (guiGeMap.isEmpty()) {
                addCartIfLoginAndPay(goodsId);
            } else {
                showGuiGePop(guiGeBeans);
            }
            return;
        }

        // 结算 - 跳转 我的订单 ( 订单确认 )
        switch (currType) {
            case 0: //TODO宋值 到家商家
                start(HomeCheckoutFragment.newInstance(itemIds, storeId));
                break;
            case 3: // 服务类商家
                start(ServiceCheckoutFragment.newInstance(itemIds));
                break;
            case 2: // 跨境购商家
                start(PlatformCheckoutFragment.newInstance(CartMode.MODE_CART, Trade.TYPE_OVERSEA, itemIds, isCouponGoods));
                break;
            case 1: // 实物类商家
//            case 4: // 全平台
                start(PlatformCheckoutFragment.newInstance(CartMode.MODE_CART, Trade.TYPE_NORMAL, itemIds, isCouponGoods));
                break;
            default:
                if (LIANSHEN_TYPE.equals(type)) {// 联盛团
//                    if (currType == 3){
//                        start(ServiceCheckoutFragment.newInstance(itemIds));
//                    }else {
//                        start(GroupBuyCheckoutFragment.newInstance(itemIds, merchant.getPromotionId()));
//                    }
//                    lianShenPay(itemIds,"",Long.parseLong(promotionId));
                    start(GroupBuyCheckoutFragment.newInstance(itemIds, Long.parseLong(promotionId), currType, groupType + ""));
                } else {
                    start(PlatformCheckoutFragment.newInstance(CartMode.MODE_CART, Trade.TYPE_NORMAL, itemIds, isCouponGoods));
                }

                break;
        }
    }


    /**
     * 选择规格
     *
     * @param bean
     */
    @Override
    public void choiceGuiGe(GoodsDetailBean bean) {
        if (!areaCanSale) {
            ToastUtil.alertCenter(getContext(), "当前区域不可售");
            return;
        }
        showGuiGePop(bean.result);
    }

    String productAttrString;

    /**
     * 显示规格弹窗
     * centerGuiGePop 到家类商品的多规格弹窗
     * bottomGuiGePop 非到家类商品的多规格弹窗
     *
     * @param result
     */
    private void showGuiGePop(List<GuiGeBean> result) {
        if (type == DAOJIA_TYPE) {
            if (centerGuiGePop == null) {
                centerGuiGePop = new CenterGuiGePop(getContext());
                centerGuiGePop.setOnlyAttributeProduct(isOnlyAttributeProduct);
                if (isOnlyAttributeProduct) {
                    centerGuiGePop.setOnlyAttributeMpId(goodsId);
                    centerGuiGePop.setStockNum(stockNum);
                }
                centerGuiGePop.setAttributeProductPrice(price);
                centerGuiGePop.setListener(new CenterGuiGePop.IAddOrSubGoods() {
                    @RequiresApi(api = Build.VERSION_CODES.O)
                    @Override
                    public void popAddCart(List<GuiGeBean> selectBean) {
                        if (guiGeMap.isEmpty() && !isOnlyAttributeProduct) {
                            addCartIfLogin(goodsId);
                        } else {
                            List<String> keys = new ArrayList<>();
                            List<String> saleValues = new ArrayList<>();
                            List<String> checkProductAttr = new ArrayList<>();
                            for (GuiGeBean guiGeBean : selectBean) {
                                keys.add(guiGeBean.attValueId);
                                if (!"0".equals(guiGeBean.attValueId)) {
                                    saleValues.add(guiGeBean.attValueId);
                                } else {
                                    checkProductAttr.add(guiGeBean.attValue);
                                }
                            }
                            if (checkProductAttr.size() > 0) {
                                Collections.sort(checkProductAttr);
                                productAttrString = String.join(",", checkProductAttr);
                            }
                            Log.e("szfdszf22", "checkProductAttr:" + checkProductAttr.toString());
//                            Collections.sort(keys);
                            String key = "";
                            for (String guige : saleValues) {
                                key += guige + ",";
                            }
                            Log.e("szfdszf", "guiGeMap:" + key);
                            String mpKey = getMpKey(saleValues);
                            if (!TextUtils.isEmpty(mpKey)/*guiGeMap.containsKey(key)*/) {
                                addCartIfLogin(guiGeMap.get(mpKey));
                            } else {
                                addCartIfLogin(goodsId);
                            }
                        }
                    }

                    @Override
                    public void popRemoveCart(List<GuiGeBean> selectBean, String itemIds) {
                        removeCard(itemIds);
                    }

                    @RequiresApi(api = Build.VERSION_CODES.O)
                    @Override
                    public void updateCartNum(List<GuiGeBean> selectBean, CartListBean.ProductList cart, int num) {
                        List<String> checkProductAttr = new ArrayList<>();
                        for (GuiGeBean guiGeBean : selectBean) {
                            if ("0".equals(guiGeBean.attValueId)) {
                                checkProductAttr.add(guiGeBean.attValue);
                            }
                        }
                        if (checkProductAttr.size() > 0) {
                            Collections.sort(checkProductAttr);
                            productAttrString = String.join(",", checkProductAttr);
                        }
                        Log.e("szfdszf22", "checkProductAttr333:" + checkProductAttr.toString());
                        updateGoodsCount(cart, num);
                    }

                    @Override
                    public void guigeChange(String key) {
                        if (guiGeMap.containsKey(key)) {
                            currMpId = guiGeMap.get(key);
                        }
                    }
                });
//            CartListBean.ProductList productList = null;
//            for (CartListBean.ProductList productList1 : cartList) {
//                if (goodsId.equals(String.valueOf(productList1.getMpId()))) {
//                    productList = productList1;
//                }
//            }
                centerGuiGePop.setData(goodsName, result, cartList, guiGeMap, priceForMpId, price, mpIdMap);
            }

//        centerGuiGePop.setTotalPrice(cartList,priceForMpId);
            centerGuiGePop.setPriceForMpId(cartList, priceForMpId);
            centerGuiGePop.setGuiGeInfo(mpIdMap);

            centerGuiGePop.showPopupWindow();
        } else {
            if (bottomGuiGePop == null) {
                bottomGuiGePop = new BottomGuiGePop(getContext());
                bottomGuiGePop.setListener(new BottomGuiGePop.IAddOrSubGoods() {
                    @Override
                    public void popAddCart(List<GuiGeBean> selectBean, int num) {
                        if (guiGeMap.isEmpty()) {
                            addCartIfLogin(goodsId, num);
                        } else {
                            List<String> keys = new ArrayList<>();
                            for (GuiGeBean guiGeBean : selectBean) {
                                keys.add(guiGeBean.attValueId);
                            }
//                            Collections.sort(keys);
//                            String key = "";
//                            for (Long guige : keys) {
//                                key += guige + ",";
//                            }
//                            Log.e("szfdszf", "guiGeMap:" + key);
                            String mpKey = getMpKey(keys);
                            if (!TextUtils.isEmpty(mpKey)) {
                                addCartIfLogin(guiGeMap.get(mpKey), num);
                            } else {
                                addCartIfLogin(goodsId, num);
                            }
                        }
                    }

                    @Override
                    public void popRemoveCart(List<GuiGeBean> selectBean, String itemIds) {
                        removeCard(itemIds);
                    }

                    @Override
                    public void updateCartNum(List<GuiGeBean> selectBean, CartListBean.ProductList cart, int num) {
                        updateGoodsCount(cart, num);
                    }

                    @Override
                    public void guigeChange(String key) {
                        if (guiGeMap.containsKey(key)) {
                            currMpId = guiGeMap.get(key);
                        }
                    }

                    @Override
                    public void forPay(int num, List<GuiGeBean> selectBean) {
                        List<String> keys = new ArrayList<>();
                        for (GuiGeBean guiGeBean : selectBean) {
                            keys.add(guiGeBean.attValueId);
                        }
//                        Collections.sort(keys);
//                        String key = "";
//                        for (String guige : keys) {
//                            key += guige + ",";
//                        }
//                        Log.e("szfdszf", "guiGeMap:" + key);
                        String mpKey = getMpKey(keys);
                        if (!TextUtils.isEmpty(mpKey)) {
                            ArrayList<String> itemIds = new ArrayList<>();
                            itemIds.add(guiGeMap.get(mpKey));
                            // 结算 - 跳转 我的订单 ( 订单确认 )
                            String s = "[{\"mpId\":" + guiGeMap.get(mpKey) + ",\"num\":" + num + ",\"isMain\":0}]";
                            if (LIANSHEN_TYPE.equals(type)) {// 联盛团
                                if (currType == 3) {
                                    servicePay(itemIds, s, Long.parseLong(promotionId));
//                                    start(ServiceCheckoutFragment.newInstance(itemIds,s,Long.parseLong(promotionId)));
                                } else {
                                    lianShenPay(itemIds, s, Long.parseLong(promotionId));
//                                    start(GroupBuyCheckoutFragment.newInstance(itemIds, 7, s, Long.parseLong(promotionId)));
                                }
                                return;
                            }
                            normalAndGolbalPay(itemIds, s);
//                            switch (currType) {
//                                case 2: // 跨境购商家
//                                    start(PlatformCheckoutFragment.newInstance(CartMode.MODE_FASTBUY, Trade.TYPE_OVERSEA, itemIds,7,s));
//                                    break;
//                                case 1: // 实物类商家
//                                    start(PlatformCheckoutFragment.newInstance(CartMode.MODE_FASTBUY, Trade.TYPE_NORMAL, itemIds,7,s));
//                                    break;
//                            }
                        }
                    }
                });
                bottomGuiGePop.setData(goodsName, result, cartList, guiGeMap, priceForMpId, price, originalPrice, pictureUrl, stockNum);
            }
//            CartListBean.ProductList productList = null;
//            for (CartListBean.ProductList productList1 : cartList) {
//                if (goodsId.equals(String.valueOf(productList1.getMpId()))) {
//                    productList = productList1;
//                }
//            }
            //bottomGuiGePop.setData(goodsName, result, cartList, guiGeMap, priceForMpId, price, originalPrice, pictureUrl, stockNum);
//            }
            bottomGuiGePop.setStoreNum(stockNum);
            bottomGuiGePop.setGuiGeInfo(mpIdMap);
//        bottomGuiGePop.setTotalPrice(cartList,priceForMpId);
            bottomGuiGePop.setPriceForMpId(cartList, priceForMpId);
            bottomGuiGePop.isForPay(false);

            bottomGuiGePop.showPopupWindow();
        }
    }

    /**
     * 通过选择的规格组合取到对应的mpId
     *
     * @param keys
     * @return
     */
    @NotNull
    private String getMpKey(List<String> keys) {
        Iterator<String> iterator = guiGeMap.keySet().iterator();
        String mpKey = "";
        while (iterator.hasNext()) {
            String mapKey = iterator.next();
            String[] split = mapKey.split(",");
            boolean isEqual = true;
            if (split.length == keys.size()) {
                for (String s : split) {
                    if (!keys.contains(s)) {
                        isEqual = false;
                        break;
                    }
                }
            }
            if (isEqual) {
                mpKey = mapKey;
            }
        }
        return mpKey;
    }

    /**
     * 增加商品数量2
     */
    @SuppressLint("CheckResult")
    private void updateGoodsCount(List<ItemNumList> itemNumLists) {
        if (jdStoreFlag == 1 && !jdHasStockNum) {
//            queryAreaStockState(count, true, "", goodsVO);
            return;
        }
        Log.e("szfdzf---------", "updateGoodsCount");
//        showLoading();
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
//        for (int i = 0; i < checkedList.size(); i++) {
//            ItemList item=new ItemList(checkedList.toArray()[i] + "");
//            itemList.add(item);
//        }

//        options.put("areaCode", info.getAreaCode());
//        options.put("platformId", "3");
//        options.put("itemId", goodsVO.getItemId());
//        options.put("mpId", goodsVO.getMpId());
        options.put("activityPlatform", 1);
//        options.put("checked", isChecked?1:0);
        options.put("businessType", 1);
//            options.put("positioner", ShareInfo.getInstance().getPositioner());
        options.put("positioner", ShareInfo.getInstance().getPositioner());
        options.put("itemIdList", itemNumLists);
        /*if(!StringUtil.isEmpty(productAttrString) && type == DAOJIA_TYPE){
            options.put("checkProductAttr", productAttrString);
            productAttrString = "";
        }*/
//        options.put("num", count);

        RetrofitClient.getInstance().getNewApiService().editItemNum(options).compose(GoodsDetailFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).observeOn(AndroidSchedulers.mainThread()).subscribeOn(Schedulers.io()).subscribe(o -> {
//                    hideLoading();
            DialogUtil.dismissYJGLoadingDialog();
            if (o.getCode() == 0) {
//                        ToastUtil.alertCenter(getContext(), "加入购物车成功");
                getCartNum();
            } else {
                ToastUtil.alertCenter(getContext(), o.getMessage());
                getCartNum();
            }

        }, throwable -> {
//                    hideLoading();
            DialogUtil.dismissYJGLoadingDialog();
            ToastUtil.alertCenter(getContext(), throwable.getMessage());
            // 修改失败重置数据
        });
    }


    /**
     * 增加商品数量
     */
    @SuppressLint("CheckResult")
    private void updateGoodsCount(CartListBean.ProductList goodsVO, int count) {
        if (jdStoreFlag == 1 && !jdHasStockNum) {
            queryAreaStockState(count, true, "", goodsVO);
            return;
        }
        Log.e("szfdzf---------", "updateGoodsCount");
//        showLoading();
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("itemId", goodsVO.getItemId());
        options.put("mpId", goodsVO.getMpId());
        /*if(!StringUtil.isEmpty(productAttrString) && type == DAOJIA_TYPE){
            options.put("checkProductAttr", productAttrString);
            productAttrString = "";
        }*/
        options.put("num", count);

        RetrofitClient.getInstance().getNewApiService().editItemNum(options).compose(GoodsDetailFragment.this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).observeOn(AndroidSchedulers.mainThread()).subscribeOn(Schedulers.io()).subscribe(o -> {
//                    hideLoading();
            DialogUtil.dismissYJGLoadingDialog();
            if (o.getCode() == 0) {
//                        ToastUtil.alertCenter(getContext(), "加入购物车成功");
                getCartNum();
            } else {
                ToastUtil.alertCenter(getContext(), o.getMessage());
                getCartNum();
            }

        }, throwable -> {
//                    hideLoading();
            DialogUtil.dismissYJGLoadingDialog();
            ToastUtil.alertCenter(getContext(), throwable.getMessage());
            // 修改失败重置数据
        });
    }


    /**
     * 购物车删除一个商品
     */
    private void removeCard(String itemId) {
        deleteGoodsItem(itemId);
    }

    /**
     * 加入购物车
     *
     * @param bean
     */
    @Override
    public void addCard(GoodsDetailBean bean) {
        if (!areaCanSale) {
            ToastUtil.alertCenter(getContext(), "当前区域不可售");
            return;
        }
        addCartIfLogin(goodsId);
    }

    /**
     * 收藏
     *
     * @param bean
     */
    @Override
    public void fav(GoodsDetailBean bean) {
        if (bean.isFav) {
            cancelFav();
        } else {
            addFav();
        }
    }

    public void fav() {
        if (isFav) {
            cancelFav();
        } else {
            addFav();
        }
    }

    /**
     * 加入收藏
     */
    private void addFav() {
        showLoading();
        RetrofitClient.getInstance().getNewApiService().addShopFavorite(goodsId, "1", "3", "2100001").compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            getCollectedState();
        }, throwable -> {
            hideLoading();
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 取消收藏
     */
    private void cancelFav() {
        showLoading();
        RetrofitClient.getInstance().getNewApiService().deleteShopFavorite(goodsId, "1", "3", "2100001").compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            getCollectedState();
        }, throwable -> {
            hideLoading();
            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     * 显示优惠券弹窗回调
     *
     * @param bean
     */
    @Override
    public void showCouponList(GoodsDetailBean bean) {
        showCouponList(bean.coupons, bean.promotionIcons);
    }

    /**
     * 显示优惠券弹窗回调
     *
     * @param bean
     */
    @Override
    public void showParameterPop(GoodsDetailBean bean) {
        showParameterPopList(bean);
    }

    AddressListPopup addressListPopup;

    /**
     * 显示地址列表
     */
    @Override
    public void goToAddressList() {
        if (addressListPopup == null) {
            addressListPopup = new AddressListPopup(getContext(), this);
        }
        addressListPopup.setOnSuccessListener(new AddressListPopup.OnItemListener() {
            @Override
            public void onItem(AddressListItem item) {
                addressAreaCode = item.getRegionCode();
                detailAddress = item.getDetailAddress();
                receiverId = item.getId();
                goodsType.setShipTo(item.getDetailAddress());
                if (jdStoreFlag == 1) {
                    queryAreaStockState(1, false, "", null);
                } else {
                    getPriceStockListDetail(goodsId);
                }
            }
        });
        addressListPopup.showPopupWindow();
    }

    /**
     * 自提点弹窗回调
     */
    @Override
    public void showSelfStationList() {
        SelfStationListPopup selfStationListPopup = new SelfStationListPopup(getContext(), this, promotionId);
        selfStationListPopup.showPopupWindow();
    }

    @Override
    public void shoPromotionPop(GoodsDetailBean bean) {
        if (promotionPopup == null) {
            promotionPopup = new GoodsDetailPromotionPopup(getContext(), goodsId, this, currType == 0);
        }
        promotionPopup.setStoreId(String.valueOf(storeId));
        promotionPopup.showPopupWindow();
    }

    @Override
    public void goToShop() {
        int operate = currType;
//        switch (type) {
//            case DAOJIA_TYPE:
//                operate = 0;
//                break;
//            case NORMAL_TYPE:
//                operate = 1;
//                break;
//            case GLOBAL_TYPE:
//                operate = 2;
//                break;
//            case SERVER_TYPE:
//                operate = 3;
//                break;
//            case LIANSHEN_TYPE:
//                operate = 5;
//                break;
//            default:
//                operate = 4;
//                break;
//        }
        goTypeShopDetails(operate, storeId);
    }

    @Override
    public void updateCart(GoodsDetailBean bean, int num) {
        CartListBean.ProductList productList = new CartListBean.ProductList();
        productList.setMpId(Long.parseLong(goodsId));
        productList.setItemId(String.valueOf(itemId));
        updateGoodsCount(productList, num);
//        addCart(goodsId, num);
    }

    @Override
    public void delCart(GoodsDetailBean bean) {
        deleteGoodsItem(String.valueOf(itemId));
    }

    @Override
    public void gotoAllComment() {
        start(GoodsEvaluateFragment.newInstance(goodsId, "", ""));
    }

    @Override
    public void share() {
        showShare();
    }

    @Override
    public void popupGoodItem() {
        showPopupGoodItem();
    }

    //倒计时结束后刷新页面
    @Override
    public void refreshPage() {
        getMerchant(goodsId);
    }

    @Override
    public void onPause() {
        super.onPause();
        if (goodsType != null) {
            goodsType.setCloseVideo();
        }
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        if (goodsType != null) {
            goodsType.setCloseVideo();
        }
    }

    //显示购物车列表
    @Override
    public void showCart() {
        Log.e("szfzf", "cartList.size:" + cartList.size());
        if (DAOJIA_TYPE.equals(type)) {
            if (cartList.isEmpty()) return;
            if (cartListPop == null) {
                cartListPop = new CartListPop(getContext(), this);
            }
            if (cartListPop.isShowing()) {
                cartListPop.dismiss();
            } else {
                cartListPop.setData(cartList);
                cartListPop.setPackagePrice(daoJiaPackagePrice);
                cartListPop.setView(goodsType.getCartView());
                cartListPop.showPopupWindow(fl_bottom);
            }
            //        ToastUtil.alert(getContext(),"显示购物车列表");
        } else {
            start(CartContainerFragment.newInstance());
//            EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_CART));
//            popTo(MainFragment.class, false);
        }
    }

    //店铺首页
    @Override
    public void returnHome() {
        int operate = 4;
        switch (type) {
            case DAOJIA_TYPE:
                operate = 0;
                break;
            case NORMAL_TYPE:
                operate = 1;
                break;
            case GLOBAL_TYPE:
                operate = 2;
                break;
            case SERVER_TYPE:
                operate = 3;
                break;
            case LIANSHEN_TYPE:
                operate = 5;
                break;
            default:
                operate = 4;
                break;
        }
        operate = currType;
        goTypeShopDetails(operate, storeId);
    }

    /**
     * 按类型跳转店铺详情
     *
     * @param operateType 类型 0到家商家 1实物类商家 2跨境购商家 3服务类商家 4全平台 5联盛团
     * @param storeId     店铺ID
     */
    private void goTypeShopDetails(int operateType, long storeId) {
        switch (operateType) {
            case 0: // 到家商家
                start(HomeShopDetailsFragment.getInstance(String.valueOf(storeId)));
                break;
            case 3: // 服务类商家
                start(NewServiceShopDetailFragment.getInstance(String.valueOf(storeId)));
                break;
            case 1: // 实物类商家
            case 2: // 跨境购商家
            case 4: // 全平台
                start(GlobalShopFragment.newInstance(String.valueOf(storeId)));
                break;
            case 5: // 联盛团
                //start(new GroupFragment());
                start(GlobalShopFragment.newInstance(String.valueOf(storeId)));
                break;
        }
    }

    //联系客服
    @Override
    public void connectServer() {
        ConnectPop connectPop = new ConnectPop(this);
        connectPop.setData(connectBeans);
        connectPop.showPopupWindow();
    }

    //立即购买
    @Override
    public void pay() {
        if (!areaCanSale) {
            ToastUtil.alertCenter(getContext(), "当前区域不可售");
            return;
        }
        if (cartListPop != null && cartListPop.isShowing()) {
            cartListPop.dismiss();
        }
        AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
            if (cartList.isEmpty() && (LIANSHEN_TYPE.equals(type) && groupType == 2)) {//联盛团的服务团
                doSettlement();
            } else if (/*cartList.isEmpty() &&*/ !SERVER_TYPE.equals(type)) {//非服务类商品
                if (DAOJIA_TYPE.equals(type)) {
                    doSettlement();
                } else {
                    if (isCouponGoods) {
                        doSettlement();
                    } else {
                        if (!guiGeMap.isEmpty()) {
                            showGuiGePopForPay(guiGeBeans);
                        } else {
                            showAddCartPop(true);
//                        addCartIfLoginAndPay(goodsId);
                        }

                    }


                }
            } else {
                doSettlement();
            }
        });

    }

    /**
     * 多规格弹窗
     * 选择后不是加入购物车而是直接购买（后面增加的逻辑）
     *
     * @param result
     */
    private void showGuiGePopForPay(List<GuiGeBean> result) {
        if (bottomGuiGePop == null) {
            bottomGuiGePop = new BottomGuiGePop(getContext());
            bottomGuiGePop.setListener(new BottomGuiGePop.IAddOrSubGoods() {
                @Override
                public void popAddCart(List<GuiGeBean> selectBean, int num) {
                    if (guiGeMap.isEmpty()) {
                        addCartIfLogin(goodsId, num);
                    } else {
                        List<String> keys = new ArrayList<>();
                        for (GuiGeBean guiGeBean : selectBean) {
                            keys.add(guiGeBean.attValueId);
                        }
//                        Collections.sort(keys);
//                        String key = "";
//                        for (Long guige : keys) {
//                            key += guige + ",";
//                        }
//                        Log.e("szfdszf", "guiGeMap:" + key);
                        String mpKey = getMpKey(keys);
                        if (!TextUtils.isEmpty(mpKey)) {
                            addCartIfLogin(guiGeMap.get(mpKey), num);
                        } else {
                            addCartIfLogin(goodsId, num);
                        }
                    }
                }

                @Override
                public void popRemoveCart(List<GuiGeBean> selectBean, String itemIds) {
                    removeCard(itemIds);
                }

                @Override
                public void updateCartNum(List<GuiGeBean> selectBean, CartListBean.ProductList cart, int num) {
                    updateGoodsCount(cart, num);
                }

                @Override
                public void guigeChange(String key) {
                    if (guiGeMap.containsKey(key)) {
                        currMpId = guiGeMap.get(key);
                    }
                }

                @Override
                public void forPay(int num, List<GuiGeBean> selectBean) {
                    List<String> keys = new ArrayList<>();
                    for (GuiGeBean guiGeBean : selectBean) {
                        keys.add(guiGeBean.attValueId);
                    }
//                    Collections.sort(keys);
//                    String key = "";
//                    for (Long guige : keys) {
//                        key += guige + ",";
//                    }
//                    Log.e("szfdszf", "guiGeMap:" + key);
                    String mpKey = getMpKey(keys);
                    if (!TextUtils.isEmpty(mpKey)) {
                        ArrayList<String> itemIds = new ArrayList<>();
                        itemIds.add(guiGeMap.get(mpKey));
                        // 结算 - 跳转 我的订单 ( 订单确认 )
                        String s = "[{\"mpId\":" + guiGeMap.get(mpKey) + ",\"num\":" + num + ",\"isMain\":0}]";
                        if (LIANSHEN_TYPE.equals(type)) {// 联盛团
                            if (currType == 3) {
                                servicePay(itemIds, s, Long.parseLong(promotionId));
//                                start(ServiceCheckoutFragment.newInstance(itemIds,s,Long.parseLong(promotionId)));
                            } else {
                                lianShenPay(itemIds, s, Long.parseLong(promotionId));
//                                start(GroupBuyCheckoutFragment.newInstance(itemIds, 7, s, Long.parseLong(promotionId)));
                            }
                            return;
                        }
                        normalAndGolbalPay(itemIds, s);
//                        switch (currType) {
//                            case 2: // 跨境购商家
//                                start(PlatformCheckoutFragment.newInstance(CartMode.MODE_FASTBUY, Trade.TYPE_OVERSEA, itemIds,7,s));
//                                break;
//                            case 1: // 实物类商家
//                                start(PlatformCheckoutFragment.newInstance(CartMode.MODE_FASTBUY, Trade.TYPE_NORMAL, itemIds,7,s));
//                                break;
//                        }
                    }
                }
            });
//            CartListBean.ProductList productList = null;
//            for (CartListBean.ProductList productList1 : cartList) {
//                if (goodsId.equals(String.valueOf(productList1.getMpId()))) {
//                    productList = productList1;
//                }
//            }
            bottomGuiGePop.setData(goodsName, result, cartList, guiGeMap, priceForMpId, price, originalPrice, pictureUrl, stockNum);
        }
        bottomGuiGePop.setStoreNum(stockNum);
        bottomGuiGePop.setGuiGeInfo(mpIdMap);
//        bottomGuiGePop.setTotalPrice(cartList,priceForMpId);
        bottomGuiGePop.setPriceForMpId(cartList, priceForMpId);
        bottomGuiGePop.isForPay(true);
        bottomGuiGePop.showPopupWindow();
    }

    /**
     * 加入购物车并跳转购买页
     *
     * @param goodsId
     */
    private void addCartIfLoginAndPay(String goodsId) {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("num", "1");
        options.put("lang", "zh_CN");
        options.put("platformId", "3");
        options.put("describeType", "0");
        options.put("mpId", goodsId);

        RetrofitClient.getInstance().getNewApiService().addCart(options).compose(bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            hideLoading();
            if (result.getCode() == 0) {
//                        ToastUtil.alert(getContext(), "添加成功");
                getCartNumAndPay();
                getMpSaleNum(goodsId);
//                        doSettlement();
            } else {
                ToastUtil.alert(getContext(), result.getMessage());
            }

        }, throwable -> {
            hideLoading();

            Timber.e(throwable, throwable.getMessage());
        });
    }

    /**
     *
     */
    private void getCartNumAndPay() {
        if (storeId <= 0) return;
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("v", "1.2");
        options.put("platformId", "3");
//        options.put("storeId", String.valueOf(storeId));
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        options.put("sessionId", sessionId);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        }

        RetrofitClient.getInstance().getNewApiService().cartList(options).map(new ResultCodeTransformFunction<>()).compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW)).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(result -> {
            cartList.clear();
            totalNum = 0;
            currGoodsNum = 0;
            cartTotalNum = 0;
            try {
                cartTotalNum = result.getSummary().getTotalNum();
            } catch (Exception e) {
                e.printStackTrace();
            }
            double price = 0;
            double beforeAmount = 0;
            double packagingFee = 0;
            for (CartListBean.MerchantList merchantList : result.getMerchantList()) {
                if (merchantList.getProductGroups() != null) {
                    Log.e("szfzf", "merchantList:" + merchantList.getProductGroups().size());

                    for (CartListBean.ProductGroups productGroup : merchantList.getProductGroups()) {
                        Log.e("szfzf", "productGroup.getStoreId() :" + productGroup.getStoreId() + "  storeId:" + storeId);
                        if (productGroup.getStoreId() == storeId) {
                            this.merchant = merchantList;
                            cartList.addAll(productGroup.getProductList());

                            if (DAOJIA_TYPE.equals(type)) {
                                try {
                                    price = merchantList.getSummary().getAmount();
                                    beforeAmount = merchantList.getSummary().getBeforeAmount();
                                    packagingFee = merchantList.getSummary().getPackagingFee();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                            if (guiGeMap.isEmpty()) {
                                for (CartListBean.ProductList productList : productGroup.getProductList()) {
//                                            cartTotalNum += productList.getNum();
                                    if (goodsId.equals(productList.getMpId())) {
                                        priceForMpId.put(goodsId, productList.getTotalPrice());
                                        if (!DAOJIA_TYPE.equals(type)) {
                                            price = priceForMpId.get(goodsId);
                                        }
                                        currGoodsNum = productList.getNum();
                                    }
                                }
                                Log.e("ssss", "1111price:" + price);
//                                        goodsType.setTotalPrice(price);
                            } else {
                                for (CartListBean.ProductList productList : productGroup.getProductList()) {
//                                            cartTotalNum += productList.getNum();
                                    if (guiGeMap.containsValue(productList.getMpId())) {
                                        priceForMpId.put(String.valueOf(productList.getMpId()), productList.getTotalPrice());
                                        currGoodsNum += productList.getNum();
                                    }
                                }
                                if (!DAOJIA_TYPE.equals(type)) {
                                    for (String s : priceForMpId.keySet()) {
                                        price += priceForMpId.get(s);
                                        Log.e("ssss", "priceForMpId.get(s):" + priceForMpId.get(s) + "  price:" + price);
                                    }
                                }
                                Log.e("ssss", "2222price:" + price);
//                                        goodsType.setTotalPrice(price);
                            }
                        } else {
//                                    for (CartListBean.ProductList productList : productGroup.getProductList()) {
//                                        cartTotalNum += productList.getNum();
//                                    }

                        }
                    }

                }
            }
//                    for (CartListBean.ProductList failureProduct : result.getFailureProducts()) {
//                        failureProduct.getNum();
//                    }
            Log.e("szfdzf<<<<<<", "------price:" + price);
            String cannotCheckoutReason = "";
            if (merchant != null && merchant.getSummary() != null) {
                cannotCheckoutReason = merchant.getSummary().getCannotCheckoutReason();
            }
            goodsType.setTotalPrice(price, beforeAmount, packagingFee, cannotCheckoutReason);
            for (CartListBean.ProductList productList : cartList) {
                totalNum += productList.getNum();
            }
            Log.e("szfdzf", "setCardNum0000:" + currGoodsNum);
            goodsType.setCardNum(cartTotalNum, totalNum, currGoodsNum);
            if (centerGuiGePop != null) {
//                        centerGuiGePop.setTotalPrice(priceForMpId.get(currMpId), totalNum);
                centerGuiGePop.setPriceForMpId(cartList, priceForMpId);
            }
            if (bottomGuiGePop != null) {
                bottomGuiGePop.setPriceForMpId(cartList, priceForMpId);
            }
            if (totalNum == 0) {

                if (cartListPop != null) {
                    cartListPop.setData(cartList);
                    cartListPop.dismiss();
                }
            }
            doSettlement();

        }, throwable -> {
            Timber.e(throwable, throwable.getMessage());
        });
    }

    //加入购物车
    @Override
    public void addCart() {
        addCartIfLogin(goodsId);
    }

    //选择规格
    @Override
    public void choiceGuiGe(List<GuiGeBean> result) {
        showGuiGePop(result);
    }

    /**
     * 选择规格或者直接支付
     *
     * @param result
     */
    @Override
    public void choiceGuiGeOrPay(List<GuiGeBean> result) {
        if (cartList.isEmpty()) {
            showGuiGePop(result);
        } else {
            doSettlement();
        }
    }

    /**
     * 显示优惠券弹窗
     *
     * @param couponsBeanList
     */
    private void showCouponList(List<CouponBean> couponsBeanList, List<PromotionBean> promotionIcons) {
        if (couponPop == null) {
            couponPop = new CouponNewPop(this, couponsBeanList, promotionIcons);
        }
        couponPop.showPopupWindow();
    }

    /**
     * 显示全球购参数
     *
     * @param bean
     */
    private void showParameterPopList(GoodsDetailBean bean) {
        if (parameterPop == null) {
            parameterPop = new ParameterPop(this, bean);
        }
        parameterPop.showPopupWindow();
    }

    /**
     * 刷新购物车
     *
     * @param event
     */
    @Subscribe
    public void refreshCart(RefreshCartInfo event) {
        getCartNum();
    }

    /**
     * 删除购物车
     *
     * @param event
     */
    @Subscribe
    public void removeCart(RemoveCartEvent event) {
        List<String> itemId = new ArrayList<>();
        for (CartListBean.ProductList productList : cartList) {
            itemId.add(productList.getItemId());
        }

        deleteGoodsItem(TextUtils.join(",", itemId));
    }

    @OnClick({R.id.iv_black_back, R.id.iv_black_share, R.id.iv_black_connect, R.id.iv_back, R.id.iv_share, R.id.iv_connect, R.id.iv_more, R.id.iv_black_more, R.id.iv_black_fav})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_black_back:
            case R.id.iv_back:
                pop();
                break;
            case R.id.iv_black_share:
            case R.id.iv_share:
                Log.e("szfdzf", "分享" + shareData);
                if (shareData != null) {
                    showShare();
                }

                break;
            case R.id.iv_black_connect:
            case R.id.iv_connect:
                connectServer();
                break;
            case R.id.iv_more:
            case R.id.iv_black_more:
                showMorePop();
                break;
            case R.id.iv_black_fav:
                fav();
                break;


        }

    }

    /**
     * 更多弹窗
     */
    private void showMorePop() {
        if (quickNavPopup == null) {
            quickNavPopup = new QuickNavPopup(getContext(), this);
            quickNavPopup.hideView(0);
            quickNavPopup.setGoodsType(7);
            quickNavPopup.setOnQuickNavListener(new QuickNavPopup.OnQuickNavListener() {
                @Override
                public void doGoHome() {
                    EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_HOME));
                    popTo(MainFragment.class, false);
                }

                @Override
                public void doGoMine() {
                    EventBus.getDefault().post(new MainTabSelectEvent(MainFragment.TAB_INDEX_MINE));
                    popTo(MainFragment.class, false);
                }

                @Override
                public void doGoMessageCenter() {
                    AccountHelper.getInstance().doLoginIfNeed(GoodsDetailFragment.this, (currentFragment) -> {
                        start(new MessageCenterFragment());
                        //getContext().startActivity(new Intent(getContext(), MessageCenterActivity.class));
                    });
                }

                @Override
                public void doGoMarketsCart() {

                }

                @Override
                public void doMarketsContract() {

                }
            });
        }
//        if (iv_more.getVisibility() == View.VISIBLE) {
//            quickNavPopup.showPopupWindow(iv_more);
//        }else {
//            quickNavPopup.showPopupWindow(iv_black_more);
//        }
        quickNavPopup.showPopupWindow(view_anchor);
    }

    private void showPopupGoodItem() {
        GoodItemsListPopup goodItemsListPopup = new GoodItemsListPopup(getContext(), GoodsDetailFragment.this);
        goodItemsListPopup.setOnSuccessListener(new GoodItemsListPopup.OnSuccessListener() {
            @Override
            public void onSuccess() {
            }
        });
        if (!goodItemsListPopup.isShowing()) {
            //显示窗口 设置layout在PopupWindow中显示的位置
            goodItemsListPopup.showAtLocation(rl_black_title, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
        }
    }

    /**
     * 分享弹窗
     */
    private void showShare() {
        if (false) {
            if (shareBitmap == null) return;
            if (shareData != null) {
                if (shareNavPopup == null) {
                    shareNavPopup = new ShareNavPopup(getContext());
                }
                shareNavPopup.setShareType(ShareNavPopup.TYPE_GOODS);
                shareNavPopup.setGoodId(goodsId);
                shareNavPopup.setShareId(promotionId);
                shareNavPopup.setPromotionName(promotionName);
                shareNavPopup.setPlaybillBitmap(shareBitmap);
                shareNavPopup.setSharedTitle(shareData.title);
                shareNavPopup.setSharedContent(shareData.content);
                if (DAOJIA_TYPE.equals(type)) {
                    shareNavPopup.setSharedImageURL(shareData.sharePicUrl);
                } else {
                    shareNavPopup.setSharedImageURL(shareCardUrl);
                }
                //shareNavPopup.setSharedCardImage(shareCardBitmap);
                shareNavPopup.setSharedURL(shareData.linkUrl + "&shareCode=" + mShareCode);
                shareNavPopup.setShareCode(mShareCode);
                if (!StringUtil.isEmpty(shareWords)) {
                    shareNavPopup.setShareText(shareWords);
                }
                shareNavPopup.showPopupWindow();
            }
        } else {
            if (shareNavDetailPopup == null) {
                shareNavDetailPopup = new ShareNavDetailPopup(getContext());
            }
            shareNavDetailPopup.setFragment(this);
            shareNavDetailPopup.setPromotionId(promotionId);
            shareNavDetailPopup.setActivityPoster(activityPoster);
            shareNavDetailPopup.setShareType(ShareNavDetailPopup.TYPE_GOODS);

            shareNavDetailPopup.setGoodId(goodsId);
            shareNavDetailPopup.setShareId(promotionId);
            shareNavDetailPopup.setPromotionName(promotionName);
            shareNavDetailPopup.setSharedTitle(shareData.title);
            shareNavDetailPopup.setSharedContent(shareData.content);
            shareNavDetailPopup.setSharedURL(shareData.linkUrl + "&shareCode=" + mShareCode);
            shareNavDetailPopup.setShareCode(mShareCode);
            shareNavDetailPopup.setGoodsName(goodsName);
            shareNavDetailPopup.setStartTime(startTime);
            shareNavDetailPopup.setEndTime(endTime);
            shareNavDetailPopup.setPictureUrl(pictureUrl);
            shareNavDetailPopup.setPrice(price);
            shareNavDetailPopup.setOriginalPrice(originalPrice);

            shareNavDetailPopup.showPopupWindow();
        }
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        addressListPopup = null;
        goToAddressList();
    }


//    GoodsDetailPromotionPopup
}
