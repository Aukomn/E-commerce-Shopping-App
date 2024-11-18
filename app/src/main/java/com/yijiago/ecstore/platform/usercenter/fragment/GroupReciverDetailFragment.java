package com.yijiago.ecstore.platform.usercenter.fragment;

import android.graphics.Paint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.event.CartNumberEvent;
import com.yijiago.ecstore.event.GroupListEvent;
import com.yijiago.ecstore.platform.home.selectcity.utils.DisplayUtil;
import com.yijiago.ecstore.platform.usercenter.bean.GroupReciverBean;
import com.yijiago.ecstore.platform.usercenter.bean.GroupReciverDetailBean;
import com.yijiago.ecstore.utils.ImageLoaderUtil;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;
import java.util.Map;

import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * 收货单详情页
 */
public class GroupReciverDetailFragment extends BaseFragment {
    private String mParams;

    public static GroupReciverDetailFragment getInstance(String packageCode) {
        GroupReciverDetailFragment fragment = new GroupReciverDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", packageCode);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_FE5A75)
                .init();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_user_center_ziti_reciver_detail;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mParams = getArguments().getString("data");
        getData();
    }

    @OnClick({R.id.fl_certain, R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.fl_certain:
                certainGetGood();
                break;
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    /**
     * 确认收货
     */
    private void certainGetGood() {
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("packageCode", mParams);
        RetrofitClient.getInstance().getNewApiService()
                .selfStationReceive(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    showToast("确认收货成功");
                    findViewById(R.id.fl_certain).setVisibility(View.GONE);
                    EventBus.getDefault().post(new GroupListEvent());
                    getData();
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 获取订单信息
     */
    private void getData() {
        Map<String, Object> option = new HashMap<>();
        option.put("packageCode", mParams);
        RetrofitClient.getInstance().getNewApiService()
                .getSelfReceiveDetail(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    setPageData(restut);

                }, throwable -> {
                    hideLoading();
                });
    }

    private void setPageData(GroupReciverDetailBean restut) {
        ((TextView) findViewById(R.id.tv_order_num)).setText(restut.getData().getPackageCode());
        ((TextView) findViewById(R.id.tv_time)).setText(restut.getData().getCreateTime());

        LinearLayout goodList = findViewById(R.id.ll_good_list_holder);
        goodList.removeAllViews();
        int round = DisplayUtil.dip2px(getContext(), 5);
        int size = restut.getData().getItemList().size();
        for (int i = 0; i < size; i++) {
            GroupReciverDetailBean.DataBean.ItemListBean itemListBean = restut.getData().getItemList().get(i);
            View item = LayoutInflater.from(getContext()).inflate(R.layout.item_group_good, goodList, false);
            ((ImageView) item.findViewById(R.id.iv_select)).setImageResource(R.mipmap.icon_ziti_selected);
            ImageLoaderUtil.displayPartialRoundImage((ImageView) item.findViewById(R.id.iv_cover), itemListBean.getProductPicPath(), new ImageLoaderUtil.PartialRound(round, round, round, round));
            ((TextView) item.findViewById(R.id.tv_good_title)).setText(itemListBean.getProductCname());
            ((TextView) item.findViewById(R.id.tv_good_guige)).setVisibility(View.GONE);//不显示规格
            ((TextView) item.findViewById(R.id.tv_real_price)).setVisibility(View.GONE);//不显示价格
            item.findViewById(R.id.tv_price_pre).setVisibility(View.GONE);
//            if (itemListBean.getProductPriceSale() >= itemListBean.getProductItemAmount()) {
//                ((TextView) item.findViewById(R.id.tv_price)).setText("￥" + itemListBean.getProductItemAmount());
//                ((TextView) item.findViewById(R.id.tv_price)).getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
//            } else {
            ((TextView) item.findViewById(R.id.tv_price)).setVisibility(View.GONE);//不显示原价
//            }
            switch (restut.getData().getPackageStatus()) {
                case 3000:
                    ((TextView) item.findViewById(R.id.tv_good_num)).setText("发货:  " + itemListBean.getProductItemNum());
                    break;
                case 3030:
                    ((TextView) item.findViewById(R.id.tv_good_num)).setText("发货:  " + itemListBean.getProductItemOutNum());
                    ((TextView) item.findViewById(R.id.tv_reciver_num)).setVisibility(View.VISIBLE);
                    ((TextView) item.findViewById(R.id.tv_reciver_num)).setText("实收:  " + itemListBean.getProductItemOutNum());
                    break;
            }
            goodList.addView(item);
        }

        switch (restut.getData().getPackageStatus()) {
            case 3000://待收货
                findViewById(R.id.fl_certain).setVisibility(View.VISIBLE);
                break;
            case 3030:
                ((TextView) findViewById(R.id.tv_order_state)).setText("已完成");
                findViewById(R.id.ll_reciver_time_holder).setVisibility(View.VISIBLE);
                ((TextView) findViewById(R.id.tv_reciver_time)).setText(restut.getData().getDeliveryTime());
                break;
        }
    }
}
