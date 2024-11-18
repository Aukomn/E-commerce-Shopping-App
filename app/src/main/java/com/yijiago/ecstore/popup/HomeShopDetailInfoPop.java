package com.yijiago.ecstore.popup;

import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.trello.rxlifecycle3.android.FragmentEvent;
import com.willy.ratingbar.ScaleRatingBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.usercenter.UserCenterFragment;
import com.yijiago.ecstore.service.shopdetails.bean.ServiceShopInfoBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.service.shopdetails.fragment.ServiceShopQualificationsFragment;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.ShareWXHelper;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

/**
 * 服务店铺详情
 */
public class HomeShopDetailInfoPop extends BasePopupWindow {
    private Fragment fragment;
    private ShopBean shopBean;
    private TextView tvOpenTime;
    private String mShopId;
    private ServiceShopInfoBean shopMoreInfo;
    private ShopDetailBean mShopDetailBean;
    private TextView tvDistance;
    private TextView tvNumSale;

    public HomeShopDetailInfoPop(HomeShopDetailsFragment fragment, ShopDetailBean mShopDetailBean, ShopBean shopBean, ServiceShopInfoBean result, String mShopId) {
        super(fragment);
        this.fragment = fragment;
        this.shopBean = shopBean;
        this.shopMoreInfo = result;
        this.mShopDetailBean = mShopDetailBean;
        this.mShopId = mShopId;
        setPopupGravity(Gravity.BOTTOM);
        getStoreSoCount();
        initView();
    }

    private void initView() {
        ImageLoaderUtil.displayRoundImage((ImageView) findViewById(R.id.iv_logo), shopBean.getLogo(), 12);
        ((TextView) findViewById(R.id.tv_name)).setText(shopBean.getMerchantShopName());

        tvDistance = findViewById(R.id.tv_distance);
        tvNumSale = findViewById(R.id.tv_num_sale);


        tvDistance.setText("距您" + shopBean.getAwayFrom());

        if (TextUtils.isEmpty(mShopDetailBean.getData().getMerchantRate())) {
            ((ScaleRatingBar) findViewById(R.id.ly_rating)).setRating(0.0f);
            ((TextView) findViewById(R.id.tv_rate_count)).setText(0.0 + "");
        } else {
            ((ScaleRatingBar) findViewById(R.id.ly_rating)).setRating(Float.parseFloat(mShopDetailBean.getData().getMerchantRate()));
            ((TextView) findViewById(R.id.tv_rate_count)).setText(mShopDetailBean.getData().getMerchantRate());
        }
        TextView tvOpenTime = ((TextView) findViewById(R.id.tv_open_time));
        setShopOpenTime(mShopDetailBean, tvOpenTime);
        ((TextView) findViewById(R.id.tv_shop_desc)).setText(mShopDetailBean.getData().getShortDesc());

        findViewById(R.id.tv_see_shop_zizhi).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArrayList<String> pics = new ArrayList<>();
                try {
                    if (shopMoreInfo.getData().getListObj() != null && !shopMoreInfo.getData().getListObj().isEmpty()) {
                        for (ServiceShopInfoBean.DataBean.Item item : shopMoreInfo.getData().getListObj()) {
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
        if (mShopDetailBean.getData().getBusinessState() != 1) {//支付预定
            findViewById(R.id.ll_reserver_holder).setVisibility(View.GONE);
        }
        if (mShopDetailBean.getData().getSupportInvoice() != 1) {//支持开发票
            findViewById(R.id.ll_draw_bill_holder).setVisibility(View.GONE);
        }
        if (mShopDetailBean.getData().getTriggerAfterMinutes() != 1) {//支持极速退款
            findViewById(R.id.ll_refund_holder).setVisibility(View.GONE);
        }

    }


    /**
     * 获取店铺销量
     */
    private void getStoreSoCount() {
        List<String> option = new ArrayList<>();
        option.add(mShopId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getStoreSoCount(option)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (result != null && !result.isEmpty()) {
                        int monthCount = result.get(0).getMonthCount();
                        tvNumSale.setText("月销 " + (/*monthCount < 100 ? "小于100" : */monthCount));
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    /**
     * 设置店铺营业时间
     *
     * @param restut
     */
    private void setShopOpenTime(ShopDetailBean restut, TextView tvBusinessHours) {
        List<ShopDetailBean.DataBean.StoreCalendarVOListBean> storeCalendarVOList = restut.getData().getStoreCalendarVOList();
        if (null != storeCalendarVOList && storeCalendarVOList.size() > 0) {
            if (storeCalendarVOList.size() == 1) {
                ShopDetailBean.DataBean.StoreCalendarVOListBean storeCalendarVOListBean = storeCalendarVOList.get(0);
                StringBuilder time = new StringBuilder();

                time.append("每日 ");

                for (int i = 0; i < storeCalendarVOListBean.getEffectiveTimeList().size(); i++) {
                    time.append(storeCalendarVOListBean.getEffectiveTimeList().get(i).getBeginTime().substring(0,storeCalendarVOListBean.getEffectiveTimeList().get(i).getBeginTime().lastIndexOf(":"))).append(" - ").append(storeCalendarVOListBean.getEffectiveTimeList().get(i).getEndTime().substring(0,storeCalendarVOListBean.getEffectiveTimeList().get(i).getEndTime().lastIndexOf(":")));
                    if (i <storeCalendarVOListBean.getEffectiveTimeList().size()-1) {
                        time.append("\n");
                        time.append("\u3000\u3000 ");
                    }
                }
                tvBusinessHours.setText(time.toString());
            } else {
                StringBuilder time1 = new StringBuilder();
                if (storeCalendarVOList.get(0).getType() == 3 || storeCalendarVOList.get(0).getEffectiveTimeList().get(0) == null) {
                    time1.append("周一 ").append("歇业");
                } else {
                    time1.append("周一 ");

                    for (int i = 0; i < storeCalendarVOList.get(0).getEffectiveTimeList().size(); i++) {

//                        .append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getBeginTime()).append("-").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getEndTime())
                        time1.append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getBeginTime().substring(0,storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getBeginTime().lastIndexOf(":"))).append(" — ").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getEndTime().substring(0,storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getEndTime().lastIndexOf(":")));
                        if (i <storeCalendarVOList.get(0).getEffectiveTimeList().size()-1) {
                            time1.append("\n");
                            time1.append("\u3000\u3000 ");
                        }
                    }
                }
                time1.append("\n");
                if (storeCalendarVOList.get(1).getType() == 3 || storeCalendarVOList.get(1).getEffectiveTimeList().get(0) == null) {
                    time1.append("周二 ").append("歇业");
                } else {
                    time1.append("周二 ");
                    for (int i = 0; i < storeCalendarVOList.get(1).getEffectiveTimeList().size(); i++) {

//                        .append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getBeginTime()).append("-").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getEndTime())
                        time1.append(storeCalendarVOList.get(1).getEffectiveTimeList().get(i).getBeginTime().substring(0,storeCalendarVOList.get(1).getEffectiveTimeList().get(i).getBeginTime().lastIndexOf(":"))).append(" — ").append(storeCalendarVOList.get(1).getEffectiveTimeList().get(i).getEndTime().substring(0,storeCalendarVOList.get(1).getEffectiveTimeList().get(i).getEndTime().lastIndexOf(":")));
                        if (i <storeCalendarVOList.get(1).getEffectiveTimeList().size()-1) {
                            time1.append("\n");
                            time1.append("\u3000\u3000 ");
                        }
                    }


//                    time1.append("周二 ").append(storeCalendarVOList.get(1).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(1).getEffectiveTimeList().get(0).getEndTime());
                }
                time1.append("\n");
                if (storeCalendarVOList.get(2).getType() == 3 || storeCalendarVOList.get(2).getEffectiveTimeList().get(0) == null) {
                    time1.append("周三 ").append("歇业");
                } else {
                    time1.append("周三 ");
//                    .append(storeCalendarVOList.get(2).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(2).getEffectiveTimeList().get(0).getEndTime());

                    for (int i = 0; i < storeCalendarVOList.get(2).getEffectiveTimeList().size(); i++) {

//                        .append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getBeginTime()).append("-").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getEndTime())
                        time1.append(storeCalendarVOList.get(2).getEffectiveTimeList().get(i).getBeginTime().substring(0,storeCalendarVOList.get(2).getEffectiveTimeList().get(i).getBeginTime().lastIndexOf(":"))).append(" — ").append(storeCalendarVOList.get(2).getEffectiveTimeList().get(i).getEndTime().substring(0,storeCalendarVOList.get(2).getEffectiveTimeList().get(i).getEndTime().lastIndexOf(":")));
                        if (i <storeCalendarVOList.get(2).getEffectiveTimeList().size()-1) {
                            time1.append("\n");
                            time1.append("\u3000\u3000 ");
                        }
                    }

                }
                time1.append("\n");
                if (storeCalendarVOList.get(3).getType() == 3 || storeCalendarVOList.get(3).getEffectiveTimeList().get(0) == null) {
                    time1.append("周四 ").append("歇业");
                } else {
                    time1.append("周四 ");
//                            .append(storeCalendarVOList.get(3).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(3).getEffectiveTimeList().get(0).getEndTime());

                    for (int i = 0; i < storeCalendarVOList.get(3).getEffectiveTimeList().size(); i++) {

//                        .append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getBeginTime()).append("-").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getEndTime())
                        time1.append(storeCalendarVOList.get(3).getEffectiveTimeList().get(i).getBeginTime().substring(0,storeCalendarVOList.get(3).getEffectiveTimeList().get(i).getBeginTime().lastIndexOf(":"))).append(" — ").append(storeCalendarVOList.get(3).getEffectiveTimeList().get(i).getEndTime().substring(0,storeCalendarVOList.get(3).getEffectiveTimeList().get(i).getEndTime().lastIndexOf(":")));
                        if (i <storeCalendarVOList.get(3).getEffectiveTimeList().size()-1) {
                            time1.append("\n");
                            time1.append("\u3000\u3000 ");
                        }
                    }

                }
                time1.append("\n");
                if (storeCalendarVOList.get(4).getType() == 3 || storeCalendarVOList.get(4).getEffectiveTimeList().get(0) == null) {
                    time1.append("周五 ").append("歇业");
                } else {
                    time1.append("周五 ");
//                            .append(storeCalendarVOList.get(4).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(4).getEffectiveTimeList().get(0).getEndTime());


                    for (int i = 0; i < storeCalendarVOList.get(4).getEffectiveTimeList().size(); i++) {

//                        .append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getBeginTime()).append("-").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getEndTime())
                        time1.append(storeCalendarVOList.get(4).getEffectiveTimeList().get(i).getBeginTime().substring(0,storeCalendarVOList.get(4).getEffectiveTimeList().get(i).getBeginTime().lastIndexOf(":"))).append(" — ").append(storeCalendarVOList.get(4).getEffectiveTimeList().get(i).getEndTime().substring(0,storeCalendarVOList.get(4).getEffectiveTimeList().get(i).getEndTime().lastIndexOf(":")));
                        if (i <storeCalendarVOList.get(4).getEffectiveTimeList().size()-1) {
                            time1.append("\n");
                            time1.append("\u3000\u3000 ");
                        }
                    }

                }
                time1.append("\n");
                if (storeCalendarVOList.get(5).getType() == 3 || storeCalendarVOList.get(5).getEffectiveTimeList().get(0) == null) {
                    time1.append("周六 ").append("歇业");
                } else {
                    time1.append("周六 ");
//                            .append(storeCalendarVOList.get(5).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(5).getEffectiveTimeList().get(0).getEndTime());

                    for (int i = 0; i < storeCalendarVOList.get(5).getEffectiveTimeList().size(); i++) {

//                        .append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getBeginTime()).append("-").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getEndTime())
                        time1.append(storeCalendarVOList.get(5).getEffectiveTimeList().get(i).getBeginTime().substring(0,storeCalendarVOList.get(5).getEffectiveTimeList().get(i).getBeginTime().lastIndexOf(":"))).append(" — ").append(storeCalendarVOList.get(5).getEffectiveTimeList().get(i).getEndTime().substring(0,storeCalendarVOList.get(5).getEffectiveTimeList().get(i).getEndTime().lastIndexOf(":")));
                        if (i <storeCalendarVOList.get(5).getEffectiveTimeList().size()-1) {
                            time1.append("\n");
                            time1.append("\u3000\u3000 ");
                        }
                    }

                }
                time1.append("\n");
                if (storeCalendarVOList.get(6).getType() == 3 || storeCalendarVOList.get(6).getEffectiveTimeList().get(0) == null) {
                    time1.append("周日 ").append("歇业");
                } else {
                    time1.append("周日 ");
//                            .append(storeCalendarVOList.get(6).getEffectiveTimeList().get(0).getBeginTime()).append("-").append(storeCalendarVOList.get(6).getEffectiveTimeList().get(0).getEndTime());

                    for (int i = 0; i < storeCalendarVOList.get(6).getEffectiveTimeList().size(); i++) {

//                        .append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getBeginTime()).append("-").append(storeCalendarVOList.get(0).getEffectiveTimeList().get(i).getEndTime())
                        time1.append(storeCalendarVOList.get(6).getEffectiveTimeList().get(i).getBeginTime().substring(0,storeCalendarVOList.get(6).getEffectiveTimeList().get(i).getBeginTime().lastIndexOf(":"))).append(" — ").append(storeCalendarVOList.get(6).getEffectiveTimeList().get(i).getEndTime().substring(0,storeCalendarVOList.get(6).getEffectiveTimeList().get(i).getEndTime().lastIndexOf(":")));
                        if (i <storeCalendarVOList.get(6).getEffectiveTimeList().size()-1) {
                            time1.append("\n");
                            time1.append("\u3000\u3000 ");
                        }
                    }


                }
                tvBusinessHours.setText(time1.toString());
            }
        } else {
            tvBusinessHours.setText("未营业");
        }
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.pop_home_shop_info);
    }
}
