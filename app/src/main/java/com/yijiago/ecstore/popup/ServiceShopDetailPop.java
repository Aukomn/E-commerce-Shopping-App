package com.yijiago.ecstore.popup;

import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.willy.ratingbar.ScaleRatingBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.bean.ShopSearchBean;
import com.yijiago.ecstore.service.shopdetails.bean.ServiceShopInfoBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.service.shopdetails.fragment.ServiceShopQualificationsFragment;
import com.yijiago.ecstore.utils.ImageLoaderUtil;

import java.util.ArrayList;

import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;

/**
 * 服务店铺详情
 */
public class ServiceShopDetailPop extends BasePopupWindow {
    private Fragment fragment;
    private ServiceShopInfoBean shopInfoBean;
    private ShopDetailBean shopDetailBean;
    private ShopSearchBean mShopGoodsData;

    public ServiceShopDetailPop(Fragment fragment, ServiceShopInfoBean result, ShopDetailBean shopDetailBean, ShopSearchBean mShopGoodsData) {
        super(fragment);
        this.fragment = fragment;
        this.shopInfoBean = result;
        this.shopDetailBean = shopDetailBean;
        this.mShopGoodsData = mShopGoodsData;
        setPopupGravity(Gravity.BOTTOM);
        initView();
    }

    private void initView() {
        ImageLoaderUtil.displayImage((ImageView) findViewById(R.id.iv_logo), shopDetailBean.getData().getLogoUrl());
        ((TextView) findViewById(R.id.tv_name)).setText(shopDetailBean.getData().getDepartmentName());
        ((ScaleRatingBar) findViewById(R.id.ly_rating)).setRating(Float.parseFloat(shopDetailBean.getData().getMerchantRate()));
        ((TextView) findViewById(R.id.tv_rate_count)).setText(shopDetailBean.getData().getMerchantRate());
        //缺少下面两个字段  在mShopGoodsData这个类里面，需要真是数据验证
        ((TextView) findViewById(R.id.tv_service_desc)).setText(shopDetailBean.getData().getDesc());
        ((TextView) findViewById(R.id.tv_shop_desc)).setText(shopDetailBean.getData().getDesc());
        findViewById(R.id.tv_see_shop_zizhi).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArrayList<String> pics = new ArrayList<>();
                try {
                    if(shopInfoBean.getData().getListObj() != null && !shopInfoBean.getData().getListObj().isEmpty()){
                        for(ServiceShopInfoBean.DataBean.Item item : shopInfoBean.getData().getListObj()){
                            pics.add(item.getFileUrl());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                ((SupportFragment) fragment).start(ServiceShopQualificationsFragment.getInstance(pics));
                dismiss();
            }
        });
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.pop_service_shop_detail);
    }
}
