package cn.walmart.app.order.o2ohome.fragment;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSONObject;
import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;

//结算选择地址
public class CheckoutAddressFragment extends BaseFragment {

    public static final String EXTRA_ADDRESS_BEAN = "address_bean";

    /*public static CheckoutAddressFragment newInstance(WalmartCheckoutBean.ReceiveAddress receiveAddress) {
        Bundle bundle = new Bundle();
        Log.i("从购物车加载","checkoutBean==="+ JSONObject.toJSONString(receiveAddress));
        bundle.putParcelable(EXTRA_ADDRESS_BEAN, receiveAddress);
        CheckoutAddressFragment fragment = new CheckoutAddressFragment();
        fragment.setArguments(bundle);
        return fragment;
    }*/

    @Override
    protected int getLayoutId() {
        return R.layout.checkout_address_fragment;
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

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);


    }


}
