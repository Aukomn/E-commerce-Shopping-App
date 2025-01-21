package cn.walmart.app.wemother;

import android.annotation.SuppressLint;

import com.blankj.utilcode.util.ObjectUtils;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.event.CartNumberEvent;
import cn.walmart.app.wemmodel.AddCartReq;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.wemusercenter.UserCenterFragment;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

//商品挂件公共方法
public class WidgetsGoodsCommonsHelper {

    private final BaseFragment mFragment;

    public WidgetsGoodsCommonsHelper(BaseFragment fragment) {
        mFragment = fragment;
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
    public void addCartNew(String mpId, int[] rlAddLocation,String hermesType,boolean isShowToast) {
        //获取itemType:新人价8,普通0
        if( "1400".equals(hermesType)){
            addCartNow(mpId,8,rlAddLocation,isShowToast);
        }else {
            addCartNow(mpId,0,rlAddLocation,isShowToast);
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
                            addCartNow(mpId,8,rlAddLocation,true);
                        }else {
                            addCartNow(mpId,0,rlAddLocation,true);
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
    private void addCartNow(String mpId,int itemType,int[] rlAddLocation,boolean isShowToast){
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
                        if (isShowToast && "HomeContainerFragment".equals(mFragment.getClass().getSimpleName())){
                            mFragment.showToast("成功加入购物车");
                        }
                        CartNumberEvent event = new CartNumberEvent();
                        event.setStartLocation(rlAddLocation);
                        EventBus.getDefault().post(event);
                        if (mFragment instanceof UserCenterFragment) {
                            ((UserCenterFragment) mFragment).refreshCarInfo();
                        }
                    } else {
                        mFragment.showToast(result.getMessage());
                    }
                }, throwable -> {
                    mFragment.showToast("加入购物车失败"+throwable.getMessage());
                });
    }

}
