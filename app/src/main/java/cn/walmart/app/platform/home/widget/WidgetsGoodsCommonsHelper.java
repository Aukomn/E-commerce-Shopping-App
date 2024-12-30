package cn.walmart.app.platform.home.widget;

import android.annotation.SuppressLint;
import android.text.TextUtils;

import com.amap.api.maps2d.model.LatLng;
import com.blankj.utilcode.util.ObjectUtils;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.arrivalshop.fragment.ArrivalShopCmsFragment;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.category.CategoryProductsPriceEntity;
import cn.walmart.app.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.event.CartNumberEvent;
import cn.walmart.app.globalshop.GlobalShopFragment;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.o2ohome.shopdetails.fragment.NewHomeShopAllCateFragment;
import cn.walmart.app.order.service.fragment.ServiceCheckoutFragment;
import cn.walmart.app.platform.cart.model.CartListBean;
import cn.walmart.app.platform.goods.bean.AddCartReq;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.goods.event.RefreshCartInfo;
import cn.walmart.app.platform.home.bean.MinPurchaseQtyBean;
import cn.walmart.app.platform.search.bean.GoodsSearchBean;
import cn.walmart.app.platform.usercenter.UserCenterFragment;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

//商品挂件公共方法
public class WidgetsGoodsCommonsHelper {

    private BaseFragment mFragment;

    public WidgetsGoodsCommonsHelper(BaseFragment fragment) {
        mFragment = fragment;
    }

    //点击加购按钮要先判断登录IfLogin
    public void clickAddButtonIfLogin(GoodModuleDataBean.ListObj item, boolean storeIsRest, long promotionId) {
        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {
            clickAddButton(item, storeIsRest, promotionId);
        });
    }


    //点击加购按钮要先判断登录IfLogin
    public void clickAddSearchButtonIfLogin(GoodsSearchBean.ProductList item, long promotionId) {
        AccountHelper.getInstance().doLoginIfNeed(mFragment, (currentFragment) -> {

            clickAddSreachButton(item, promotionId);
        });
    }


    //点击加购按钮
    public void clickAddSreachButton(GoodsSearchBean.ProductList item, long promotionId) {

        MinPurchaseQtyBean minPurchaseQtyBean = new MinPurchaseQtyBean();
        minPurchaseQtyBean.setMinPurchaserTurn(item.getMinPurchaserTurn());
        minPurchaseQtyBean.setMultiple(item.getMultiple());
        minPurchaseQtyBean.setMinPurchaseQty(item.getMinPurchaseQty());

        if (item.getPlist().getTypeOfOperation().getOperateType() == 1 || item.getPlist().getTypeOfOperation().getOperateType() == 2) {
            if (item.getTypeOfProduct() == 0 && !"30".equals(item.getExtField5())) {
                if (item.getAddCartFlag() == 0) {//不可加购
                    // 进入商品详情页
//                    mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
                    ((SupportFragment) mFragment.getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
//                    GoodsDetailFragment.startFragment(mFragment, String.valueOf(item.getMpId()));
                } else {
                    // 单规格商品直接加入购物车
                    addCart(String.valueOf(item.getMpId()), minPurchaseQtyBean);
                }
            } else {
                // 多规格则进入商品详情页
//                mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
                GoodsDetailFragment.startFragment(mFragment, String.valueOf(item.getMpId()));
            }
        } else if (item.getPlist().getTypeOfOperation().getOperateType() == 3) {
            //跳转到服务类订单确认页
            ArrayList<String> itemIds = new ArrayList<>();
            int num = 1;
            if (minPurchaseQtyBean != null && minPurchaseQtyBean.getMinPurchaseQty() > 1 && minPurchaseQtyBean.getMinPurchaserTurn() == 1) {
                num = minPurchaseQtyBean.getMinPurchaseQty();
            }
            String s = "[{\"mpId\":" + item.getMpId() + ",\"num\":" + num + ",\"isMain\":0}]";
            mFragment.start(ServiceCheckoutFragment.newInstance(itemIds, s, promotionId));
        } else if (item.getPlist().getTypeOfOperation().getOperateType() == 0) {
            if (item.getTypeOfProduct() == 0 && !"30".equals(item.getExtField5())) {
                // 单规格商品直接加入购物车
                addCart(String.valueOf(item.getMpId()), minPurchaseQtyBean);
                ISupportFragment preFragment = mFragment.getPreFragment();
                //挂件在店铺页时-不跳转
                if (mFragment instanceof HomeShopDetailsFragment) {
                    return;
                }
                //挂件在店铺营销页时-不跳转
                if (preFragment instanceof HomeShopDetailsFragment) {
                    return;
                }
                //挂件在进店页时-不跳转
                if (mFragment instanceof ArrivalShopCmsFragment) {
                    return;
                }
                //挂件在进店营销页时-不跳转
                if (preFragment instanceof ArrivalShopCmsFragment) {
                    return;
                }
                if (item.getInStoreFlag() == 0) {
                    mFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(item.getStoreId()), String.valueOf(item.getMpId())));
                } else if (item.getInStoreFlag() == 1) {
                    mFragment.start(NewHomeShopAllCateFragment.getInstance(String.valueOf(item.getStoreId()), String.valueOf(item.getMpId()), item.getMerchantId()));
                }
            } else {
                ISupportFragment preFragment = mFragment.getPreFragment();
                //挂件在店铺营销页时
                if (preFragment instanceof HomeShopDetailsFragment) {
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(item.getMpId());
                    productList.setTypeOfProduct(item.getTypeOfProduct());
                    productList.setExtField5(item.getExtField5());
                    productList.setName(item.getMpName());
                    ((HomeShopDetailsFragment) preFragment).setGuiProductList(productList);
                    return;
                }

                //挂件在进店营销页时
                if (preFragment instanceof ArrivalShopCmsFragment) {
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(item.getMpId());
                    productList.setTypeOfProduct(item.getTypeOfProduct());
                    productList.setExtField5(item.getExtField5());
                    productList.setName(item.getMpName());
                    ((ArrivalShopCmsFragment) preFragment).setGuiProductList(productList);
                    return;
                }

                //挂件在进店页时多维度
                if (mFragment instanceof ArrivalShopCmsFragment) {
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(item.getMpId());
                    productList.setTypeOfProduct(item.getTypeOfProduct());
                    productList.setExtField5(item.getExtField5());
                    productList.setName(item.getMpName());
                    ((ArrivalShopCmsFragment) mFragment).setGuiProductList(productList);
                    return;
                }

                if (mFragment instanceof HomeShopDetailsFragment) {
                    //mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
                    //挂件在店铺页时，弹出多维度弹窗
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(item.getMpId());
                    productList.setTypeOfProduct(item.getTypeOfProduct());
                    productList.setExtField5(item.getExtField5());
                    productList.setName(item.getMpName());
                    ((HomeShopDetailsFragment) mFragment).setGuiProductList(productList);
                } else {
                    // 多规格则进入到家店铺页并弹出多维度弹窗(挂件不在店铺页时)
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(item.getMpId());
                    productList.setTypeOfProduct(item.getTypeOfProduct());
                    productList.setExtField5(item.getExtField5());
                    productList.setName(item.getMpName());
                    if (item.getInStoreFlag() == 0) {
                        mFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(item.getStoreId()), String.valueOf(item.getMpId()), productList));
                    } else if (item.getInStoreFlag() == 1) {
                        mFragment.start(NewHomeShopAllCateFragment.getInstance(String.valueOf(item.getStoreId()), String.valueOf(item.getMpId()), item.getMerchantId(), productList));
                    }
                }
            }
        }

    }


    //点击加购按钮
    public void clickAddButton(GoodModuleDataBean.ListObj item, boolean storeIsRest, long promotionId) {

        MinPurchaseQtyBean minPurchaseQtyBean = item.getMinPurchaseQtyBean();

        if (storeIsRest || !item.getIsOpen()) {
            ToastUtil.alertCenter(mFragment.getContext(), "本店休息中，欢迎营业时间再来选购!");
            return;
        }
        if (item.getProductOperateType().getOperateType() == 1 || item.getProductOperateType().getOperateType() == 2) {
            if (item.getTypeOfProduct() == 0 && !"30".equals(item.getExtField5())) {
                if (item.getAddCartFlag() == 0) {//不可加购
                    // 进入商品详情页
//                    mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
                    GoodsDetailFragment.startFragment(mFragment, String.valueOf(item.getMpId()));
                } else {
                    // 单规格商品直接加入购物车
                    addCart(String.valueOf(item.getMpId()), minPurchaseQtyBean);
                }
            } else {
                // 多规格则进入商品详情页
//                mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
                GoodsDetailFragment.startFragment(mFragment, String.valueOf(item.getMpId()));
            }
        } else if (item.getProductOperateType().getOperateType() == 3) {
            //跳转到服务类订单确认页
            ArrayList<String> itemIds = new ArrayList<>();
            int num = 1;
            if (minPurchaseQtyBean != null && minPurchaseQtyBean.getMinPurchaseQty() > 1 && minPurchaseQtyBean.getMinPurchaserTurn() == 1) {
                num = minPurchaseQtyBean.getMinPurchaseQty();
            }
            String s = "[{\"mpId\":" + item.getMpId() + ",\"num\":" + num + ",\"isMain\":0}]";
            mFragment.start(ServiceCheckoutFragment.newInstance(itemIds, s, promotionId));
        } else if (item.getProductOperateType().getOperateType() == 0) {
            if (item.getTypeOfProduct() == 0 && !"30".equals(item.getExtField5())) {
                // 单规格商品直接加入购物车
                addCart(String.valueOf(item.getMpId()), minPurchaseQtyBean);
                ISupportFragment preFragment = mFragment.getPreFragment();
                //挂件在店铺页时-不跳转
                if (mFragment instanceof HomeShopDetailsFragment) {
                    return;
                }
                //挂件在店铺营销页时-不跳转
                if (preFragment instanceof HomeShopDetailsFragment) {
                    return;
                }
                //挂件在进店页时-不跳转
                if (mFragment instanceof ArrivalShopCmsFragment) {
                    return;
                }
                //挂件在进店营销页时-不跳转
                if (preFragment instanceof ArrivalShopCmsFragment) {
                    return;
                }
                if (item.getInStoreFlag() == 0) {
                    mFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(item.getStoreId()), String.valueOf(item.getMpId())));
                } else if (item.getInStoreFlag() == 1) {
                    mFragment.start(NewHomeShopAllCateFragment.getInstance(String.valueOf(item.getStoreId()), String.valueOf(item.getMpId()), item.getMerchantId()));
                }
            } else {
                ISupportFragment preFragment = mFragment.getPreFragment();
                //挂件在店铺营销页时
                if (preFragment instanceof HomeShopDetailsFragment) {
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(Long.parseLong(item.getMpId()));
                    productList.setTypeOfProduct(item.getTypeOfProduct());
                    productList.setExtField5(item.getExtField5());
                    productList.setName(item.getMpName());
                    ((HomeShopDetailsFragment) preFragment).setGuiProductList(productList);
                    return;
                }

                //挂件在进店营销页时
                if (preFragment instanceof ArrivalShopCmsFragment) {
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(Long.parseLong(item.getMpId()));
                    productList.setTypeOfProduct(item.getTypeOfProduct());
                    productList.setExtField5(item.getExtField5());
                    productList.setName(item.getMpName());
                    ((ArrivalShopCmsFragment) preFragment).setGuiProductList(productList);
                    return;
                }

                //挂件在进店页时多维度
                if (mFragment instanceof ArrivalShopCmsFragment) {
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(Long.parseLong(item.getMpId()));
                    productList.setTypeOfProduct(item.getTypeOfProduct());
                    productList.setExtField5(item.getExtField5());
                    productList.setName(item.getMpName());
                    ((ArrivalShopCmsFragment) mFragment).setGuiProductList(productList);
                    return;
                }

                if (mFragment instanceof HomeShopDetailsFragment) {
                    //mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
                    //挂件在店铺页时，弹出多维度弹窗
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(Long.parseLong(item.getMpId()));
                    productList.setTypeOfProduct(item.getTypeOfProduct());
                    productList.setExtField5(item.getExtField5());
                    productList.setName(item.getMpName());
                    ((HomeShopDetailsFragment) mFragment).setGuiProductList(productList);
                } else {
                    // 多规格则进入到家店铺页并弹出多维度弹窗(挂件不在店铺页时)
                    GoodsSearchBean.ProductList productList = new GoodsSearchBean.ProductList();
                    productList.setMpId(Long.parseLong(item.getMpId()));
                    productList.setTypeOfProduct(item.getTypeOfProduct());
                    productList.setExtField5(item.getExtField5());
                    productList.setName(item.getMpName());
                    if (item.getInStoreFlag() == 0) {
                        mFragment.start(HomeShopDetailsFragment.getInstance(String.valueOf(item.getStoreId()), String.valueOf(item.getMpId()), productList));
                    } else if (item.getInStoreFlag() == 1) {
                        mFragment.start(NewHomeShopAllCateFragment.getInstance(String.valueOf(item.getStoreId()), String.valueOf(item.getMpId()), item.getMerchantId(), productList));
                    }
                }
            }
        }

    }

    @SuppressLint("CheckResult")
    public void addCart(String mpId, MinPurchaseQtyBean minPurchaseQtyBean) {
        mFragment.showLoading();
        int num = 1;
        if (minPurchaseQtyBean != null && minPurchaseQtyBean.getMinPurchaseQty() > 1 && minPurchaseQtyBean.getMinPurchaserTurn() == 1) {
            getShopcarInfo(mpId, minPurchaseQtyBean);
            num = minPurchaseQtyBean.getMinPurchaseQty();
            return;
        }
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("num", num);
        options.put("lang", "zh_CN");
        options.put("platformId", "3");
        options.put("describeType", "0");
        options.put("mpId", mpId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .addCart(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    mFragment.hideLoading();
                    if (result.getCode() == 0) {
                        mFragment.showToast("加入购物车成功");
                        EventBus.getDefault().post(new CartNumberEvent());


                        //如果是店铺页挂件，刷新购物车信息
                        if (mFragment instanceof HomeShopDetailsFragment) {
                            ((HomeShopDetailsFragment) mFragment).refreshCarInfo();
                            return;
                        }
                        ISupportFragment preFragment = mFragment.getPreFragment();
                        //挂件在店铺营销页时
                        if (preFragment instanceof HomeShopDetailsFragment) {
                            EventBus.getDefault().post(new RefreshCartInfo());
                            return;
                        }
                        //如果是进店页挂件，刷新购物车信息
                        if (mFragment instanceof ArrivalShopCmsFragment) {
                            EventBus.getDefault().post(new RefreshCartInfo());
                            return;
                        }
                        //挂件在进店营销页时
                        if (preFragment instanceof ArrivalShopCmsFragment) {
                            EventBus.getDefault().post(new RefreshCartInfo());
                            return;
                        }
                        //挂件在BBC首页时
                        if (mFragment instanceof GlobalShopFragment) {
                            EventBus.getDefault().post(new RefreshCartInfo());
                            return;
                        }
                        EventBus.getDefault().post(new RefreshCartInfo());
                    } else {
                        mFragment.showToast(result.getMessage());
                    }

                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    public void addCart2(String mpId, MinPurchaseQtyBean minPurchaseQtyBean, int cartNum) {
        mFragment.showLoading();
        int num = 1;
        if (minPurchaseQtyBean != null && minPurchaseQtyBean.getMinPurchaseQty() > 1 && minPurchaseQtyBean.getMinPurchaserTurn() == 1) {
            if (cartNum < minPurchaseQtyBean.getMinPurchaseQty()) {
                //num = minPurchaseQtyBean.getMinPurchaseQty();
                //补全
                num = minPurchaseQtyBean.getMinPurchaseQty() - cartNum;
            } else {
                if (minPurchaseQtyBean.getMultiple() == 1) {
                    if (cartNum % minPurchaseQtyBean.getMinPurchaseQty() != 0) {
                        num = minPurchaseQtyBean.getMinPurchaseQty() - cartNum % minPurchaseQtyBean.getMinPurchaseQty();
                    } else {
                        num = minPurchaseQtyBean.getMinPurchaseQty();
                    }
                } else {
                    num = 1;
                }
            }
        }
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("num", num);
        options.put("lang", "zh_CN");
        options.put("platformId", "3");
        options.put("describeType", "0");
        options.put("mpId", mpId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .addCart(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {

                    mFragment.hideLoading();
                    if (result.getCode() == 0) {
                        mFragment.showToast("加入购物车成功");
                        EventBus.getDefault().post(new CartNumberEvent());


                        //如果是店铺页挂件，刷新购物车信息
                        if (mFragment instanceof HomeShopDetailsFragment) {
                            ((HomeShopDetailsFragment) mFragment).refreshCarInfo();
                            return;
                        }
                        ISupportFragment preFragment = mFragment.getPreFragment();
                        //挂件在店铺营销页时
                        if (preFragment instanceof HomeShopDetailsFragment) {
                            EventBus.getDefault().post(new RefreshCartInfo());
                            return;
                        }
                        //如果是进店页挂件，刷新购物车信息
                        if (mFragment instanceof ArrivalShopCmsFragment) {
                            EventBus.getDefault().post(new RefreshCartInfo());
                            return;
                        }
                        //挂件在进店营销页时
                        if (preFragment instanceof ArrivalShopCmsFragment) {
                            EventBus.getDefault().post(new RefreshCartInfo());
                            return;
                        }
                        //挂件在BBC首页时
                        if (mFragment instanceof GlobalShopFragment) {
                            EventBus.getDefault().post(new RefreshCartInfo());
                            return;
                        }
                        EventBus.getDefault().post(new RefreshCartInfo());
                    } else {
                        mFragment.showToast(result.getMessage());
                    }

                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private List<CartListBean.ProductList> cartList = new ArrayList<>();

    protected void getShopcarInfo(String mpId, MinPurchaseQtyBean minPurchaseQtyBean) {
        Map<String, Object> options = new HashMap<>();
        options.put("areaCode", "130302");
        options.put("v", "1.2");
        options.put("platformId", "3");
        options.put("companyId", "3000");
        options.put("receiverId", "");
        LatLng latLng = ShareInfo.getInstance().getLatLng();// 当前位置
        if (latLng != null) {
            options.put("longitude", latLng.longitude);
            options.put("latitude", latLng.latitude);
        } else {
            options.put("longitude", "0");
            options.put("latitude", "0");
        }
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        if (!TextUtils.isEmpty(sessionId)) {
            options.put("sessionId", sessionId);
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .cartList(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    int cartNum = 0;
                    int size = result.getMerchantList().get(0).getProductGroups().size();
                    for (int i = 0; i < size; i++) {
                        cartList.addAll(result.getMerchantList().get(0).getProductGroups().get(i).getProductList());
                    }
                    for (CartListBean.ProductList data : cartList) {
                        if (data.getMpId() == Long.parseLong(mpId)) {
                            cartNum = data.getNum();
                        }
                    }
                    addCart2(mpId, minPurchaseQtyBean, cartNum);
                }, throwable -> {
                    addCart2(mpId, minPurchaseQtyBean, 0);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //点击商品图片
    public void clickItem(String mpId) {
        // 类型 0到家商家 1实物类商家 2跨境购商家 3服务类商家
        mFragment.start(GoodsDetailFragment.newInstance(mpId));
    }

    public void clickItemAction(GoodModuleDataBean.ListObj item) {
        // 类型 0到家商家 1实物类商家 2跨境购商家 3服务类商家
        ((SupportFragment) mFragment.getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
    }
    /**
     * 有加车动效的方法
     * @param mpId 商品id
     * @param rlAddLocation 传入加车控件的位置 如没有可传null
     */
    @SuppressLint("CheckResult")
    public void addCartNew(String mpId, int[] rlAddLocation) {
        //加车之前先获取实时价格，获取itemType:新人价8,普通0
        getAddGoodsPrice(mpId,rlAddLocation);
    }
    /**
     * 有加车动效的方法,不需要判断是否是新人价
     */
    @SuppressLint("CheckResult")
    public void addCartNew(String mpId, int[] rlAddLocation,String hermesType) {
        //获取itemType:新人价8,普通0
        if( "1400".equals(hermesType)){
            addCartNow(mpId,8,rlAddLocation);
        }else {
            addCartNow(mpId,0,rlAddLocation);
        }
    }

    /**
     * 获取商品实时价格，判断是否是新人价
     * @param mpId
     * @param rlAddLocation
     */
    @SuppressLint("CheckResult")
    private void getAddGoodsPrice(String mpId,int[] rlAddLocation){
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProductPrice(mpId, ShareInfo.getInstance().getAreaCode(),
                        ShareInfo.getInstance().getPositioner())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                        CategoryProductsPriceEntity productsPrice = result.getData().get(0);
                        if( productsPrice.hermesType != null && "1400".equals(String.valueOf(productsPrice.hermesType))){
                            addCartNow(mpId,8,rlAddLocation);
                        }else {
                            addCartNow(mpId,0,rlAddLocation);
                        }

                    }else {
                        mFragment.showToast(result.getMessage());
                    }
                },
                throwable -> {
                    mFragment.showToast("获取商品价格失败");
                } );
    }

    /**
     * 加车
     */
    private void addCartNow(String mpId,int itemType,int[] rlAddLocation){
        AddCartReq params = AddCartReq.getParams();
        AddCartReq.GoodsReq req = new AddCartReq.GoodsReq(
                itemType, 1, mpId
        );
        params.detail = req;
        params.positioner = ShareInfo.getInstance().getPositioner();
        //mFragment.showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .addCart2(params)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    //mFragment.hideLoading();
                    if (result.isSuccess()) {
                        if ("HomeContainerFragment".equals(mFragment.getClass().getSimpleName())){
                             mFragment.showToast("成功加入购物车");
                        }
                        CartNumberEvent event = new CartNumberEvent();
                        event.setStartLocation(rlAddLocation);
                        EventBus.getDefault().post(event);
                        if (mFragment instanceof UserCenterFragment) {
                            ((UserCenterFragment) mFragment).refreshCarInfo();
                            return;
                        }
                    } else {
                        mFragment.showToast(result.getMessage());
                    }
                }, throwable -> {
                    mFragment.showToast("加入购物车失败"+throwable.getMessage());
                });
    }

    /**
     * 首页商品分栏加车
     *
     * @param item
     * @param rlAddLocation
     */
    public void addCartInHomeTabs(GoodModuleDataBean.ListObj item, int[] rlAddLocation) {
        AddCartReq params = AddCartReq.getParams();
        int itemType = 0;
        //  hermesType=1400,加车时itemType=8
        if (item != null && item.getPricedData() != null && !StringUtil.isEmpty(item.getPricedData().getHermesType())
                && TextUtils.equals(item.getPricedData().getHermesType(), "1400")) {
            itemType = 8;
        }
        AddCartReq.GoodsReq req = new AddCartReq.GoodsReq(itemType, 1, item.getMpId());
        params.detail = req;
        params.positioner = ShareInfo.getInstance().getPositioner();
        //mFragment.showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .addCart2(params)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    if (result.isSuccess()) {
                        mFragment.showToast("加入购物车成功");
                        CartNumberEvent event = new CartNumberEvent();
                        event.setStartLocation(rlAddLocation);
                        EventBus.getDefault().post(event);
                    } else {
                        mFragment.showToast(result.getMessage());
                    }
                }, throwable -> {
                    mFragment.showToast("加入购物车失败");
                    ToastUtil.alertCenter(mFragment.getContext(), throwable.getMessage());
                });
    }

}
