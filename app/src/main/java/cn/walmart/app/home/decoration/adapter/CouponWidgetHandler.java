package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_COUPON;
import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_TABS;

import android.view.View;

import com.chad.library.adapter4.BaseQuickAdapter;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.home.decoration.base.DecorationBaseInterFace;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.viewmodel.DecorationViewModel;
import cn.walmart.app.wemmodel.buriedpoint.ParamExtCoupon;
import cn.walmart.app.wemorder.order.platform.bean.CouponInfo;
import cn.walmart.app.wemother.improveorder.ImproveOrderFragment;

public class CouponWidgetHandler {
    private BaseQuickAdapter<?, ?> serviceAdapter;
    private HyperBaseFragment mFragment;
    private DecorationViewModel mViewModel;
    public CouponWidgetHandler(HyperBaseFragment fragment, DecorationViewModel viewModel) {
        this.mFragment = fragment;
        this.mViewModel = viewModel;

    }
    public BaseQuickAdapter<?, ?> build(){
        serviceAdapter = new CouponWidgetAdapter(SERVICE_COUPON.getItemType());
        setListener((DecorationSingleAdapter)serviceAdapter);
        return serviceAdapter;
    }
    private void setListener(DecorationSingleAdapter adapter){
        adapter.setLister(new DecorationBaseInterFace() {
            @Override
            public void setClickListener(View view, Object item, int position) {
                CouponInfo.CouponItem data = (CouponInfo.CouponItem)item;
                if (data.getCouponStatus() == 1) {  //  去领取
                    mViewModel.getCouponById(String.valueOf(data.getId()));
                } else if (data.getCouponStatus() == 2) {  //  去使用
                    toCouponGoods(data.getId() + "", data.getType() + "",
                            data.getTitle(), data.getDescZh());
                }
            }

            @Override
            public void setBuriedPointListener(View view, Object item, int position) {

            }
        });
    }

    /**
     * 去使用优惠券
     */
    private void toCouponGoods(String promotionId, String promotionType, String tagName, String tagDesc) {
//        优惠券凑单
        List<ParamExtCoupon> paramExtCoupons = new ArrayList<>();
        ParamExtCoupon paramExtCoupon = new ParamExtCoupon();
        paramExtCoupon.setStatus("2");
        paramExtCoupon.setCoupon_id(promotionId);
        paramExtCoupon.setCoupon_name(tagName);
        paramExtCoupons.add(paramExtCoupon);
        String strParamExtCoupon = new Gson().toJson(paramExtCoupons);
        mFragment.start(ImproveOrderFragment.newInstancePromotion(promotionId, promotionType, tagName, strParamExtCoupon));
    }

}
