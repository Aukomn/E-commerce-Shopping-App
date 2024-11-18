package com.yijiago.ecstore.order.map;

import android.Manifest;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.AMap;
import com.amap.api.maps2d.AMapException;
import com.amap.api.maps2d.CameraUpdateFactory;
import com.amap.api.maps2d.MapView;
import com.amap.api.maps2d.model.BitmapDescriptorFactory;
import com.amap.api.maps2d.model.LatLng;
import com.amap.api.maps2d.model.LatLngBounds;
import com.amap.api.maps2d.model.Marker;
import com.amap.api.maps2d.model.MarkerOptions;
import com.amap.api.maps2d.model.PolylineOptions;
import com.amap.api.services.route.BusRouteResult;
import com.amap.api.services.route.DriveRouteResult;
import com.amap.api.services.route.RideRouteResult;
import com.amap.api.services.route.RouteSearch;
import com.amap.api.services.route.WalkRouteResult;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * 配送详情
 */
public class DistributionFragment extends BaseFragment implements RouteSearch.OnRouteSearchListener {

    private final List<DeliverySelectListtBean> list = new ArrayList<>();
    @BindView(R.id.map_view)
    MapView mapView;
    @BindView(R.id.rv_logistics_track)
    RecyclerView rv_logistics_track;
    @BindView(R.id.transporter_info)
    CardView transporter_info;
    @BindView(R.id.tv_name)
    TextView tv_name;
    @BindView(R.id.tv_phone)
    TextView tv_phone;
    @BindView(R.id.iv_qs_delivery)
    ImageView iv_qs_delivery;
    AMap aMap;
    LogisticsStateAdapter mAdapter;
    private String orderId;
    //骑手电话
    private String qsPhone;
    //骑手姓名
    private String qsName;
    //商家电话
    private String sjPhone;

    //是否是平台专送
    boolean platformDelivery;


    public static DistributionFragment newInstance(String orderId) {
        DistributionFragment fragment = new DistributionFragment();
        fragment.orderId = orderId;
        return fragment;
    }

    public static LatLngBounds createBounds(Double latA, Double lngA, Double latB, Double lngB) throws AMapException {
        LatLng northeastLatLng;
        LatLng southwestLatLng;

        Double topLat, topLng;
        Double bottomLat, bottomLng;
        if (latA >= latB) {
            topLat = latA;
            bottomLat = latB;
        } else {
            topLat = latB;
            bottomLat = latA;
        }
        if (lngA >= lngB) {
            topLng = lngA;
            bottomLng = lngB;
        } else {
            topLng = lngB;
            bottomLng = lngA;
        }
        northeastLatLng = new LatLng(topLat, topLng);
        southwestLatLng = new LatLng(bottomLat, bottomLng);
        return new LatLngBounds(southwestLatLng, northeastLatLng);
    }

    @OnClick({R.id.ll_call_qs, R.id.iv_goback,R.id.ll_call_sj})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.ll_call_qs:
                doContractService(qsPhone);
                break;
            case R.id.ll_call_sj:
                doContractService(sjPhone);
                break;
            case R.id.iv_goback:
                pop();
                break;

        }
    }

    private void doContractService(String tel) {
        if (TextUtils.isEmpty(tel)) {
            showToast("未发现骑手联系方式");
            return;
        }

        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打 " + tel);
        promptPopup.setConfirmText("拨打");
        promptPopup.withConfirmClick(v -> {
            final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                    .with(getView(), "权限被拒绝，请授权后使用")
                    .withOpenSettingsButton(R.string.str_opening)
                    .build();

            Dexter.withActivity(getActivity())
                    .withPermission(Manifest.permission.CALL_PHONE)
                    .withListener(new CompositePermissionListener(new BasePermissionListener() {
                        @Override
                        public void onPermissionGranted(PermissionGrantedResponse response) {
                            super.onPermissionGranted(response);

                            AppUtil.makeSafePhoneCall(getContext(), tel);
                        }
                    }, snackbarOnDeniedPermissionListener))
                    .check();
        }, true);
        promptPopup.showPopupWindow();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_order_map;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mapView.onCreate(savedInstanceState);
        aMap = mapView.getMap();
        aMap.setMapType(AMap.MAP_TYPE_NORMAL);

        mAdapter = new LogisticsStateAdapter(list);
        getTransportType();
        rv_logistics_track.setAdapter(mAdapter);

        //设置覆盖物

    }

    private void getTransportType() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderId", orderId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .transportType(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(StringUtil.isEmpty(result.getDeliveryCompanyId())){
                        platformDelivery = false;
                    }else {
                        platformDelivery = true;
                    }
                    getData(orderId,result.getDeliveryCompanyId());
                }, throwable -> {
                    hideLoading();

                    showToast(throwable.getMessage());
                });
    }

    @Override
    public void onBusRouteSearched(BusRouteResult busRouteResult, int i) {

    }

    @Override
    public void onDriveRouteSearched(DriveRouteResult driveRouteResult, int i) {

    }

    @Override
    public void onWalkRouteSearched(WalkRouteResult walkRouteResult, int i) {

    }

    @Override
    public void onRideRouteSearched(RideRouteResult rideRouteResult, int i) {


    }

    private void getData(String orderId,String deliveryCompanyId) {

        HashMap<String, Object> map = new HashMap<>();
        map.put("orderId", orderId);
        map.put("deliveryCompanyId", deliveryCompanyId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .deliverySelect(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    bindData(result.getData(),deliveryCompanyId);
                }, throwable -> {
                    hideLoading();

                    showToast(throwable.getMessage());
                });
    }

    private void getDataList(String orderId,String deliveryCompanyId) {

        HashMap<String, Object> map = new HashMap<>();
        map.put("orderId", orderId);
        map.put("deliveryCompanyId", deliveryCompanyId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .deliverySelectList(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.isSuccessful()) {
                        list.clear();
                        list.addAll(result.getData());
//                        Collections.reverse(list);
                        mAdapter.setNewData(list);
                        mAdapter.notifyDataSetChanged();
                    } else {
                        ToastUtil.alert(getContext(), result.getMsg());
                    }

                }, throwable -> {
                    hideLoading();

                    showToast(throwable.getMessage());
                });
    }

    private void bindData(DeliverySelectBean bean,String deliveryCompanyId) throws AMapException {

        getDataList(orderId,deliveryCompanyId);

        if(bean == null){
            return;
        }

        qsPhone = bean.getTransporterPhone();
        qsName = bean.getTransporterName();
        sjPhone = bean.getContactMobileNo();
        if(!StringUtil.isEmpty(qsPhone)){
            transporter_info.setVisibility(View.VISIBLE);
            tv_name.setText(bean.getTransporterName());
            tv_phone.setText(bean.getTransporterPhone());
        }

        if(!platformDelivery){
            iv_qs_delivery.setVisibility(View.VISIBLE);
            if(!StringUtil.isEmpty(qsPhone)){
                if (bean.getStatusCode() == 3020 || bean.getStatusCode() == 3010) {
                    Glide.with(getContext()).load(R.mipmap.qs_picking_up).into(iv_qs_delivery);
                }
                if (bean.getStatusCode() == 3030) {
                    Glide.with(getContext()).load(R.mipmap.qs_in_delivery).into(iv_qs_delivery);
                }
            }else {
                Glide.with(getContext()).load(R.mipmap.qs_in_delivery).into(iv_qs_delivery);
            }
            if(bean.getStatusCode() > 3030 || bean.getStatusCode() <3010){
                iv_qs_delivery.setVisibility(View.GONE);
            }

        }

        //商家
        if (!TextUtils.isEmpty(bean.getStoreLat())) {
            Marker marker = aMap.addMarker(new MarkerOptions()
                    .position(new LatLng(Double.parseDouble(bean.getStoreLat()), Double.parseDouble(bean.getStoreLng())))
                    .icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory
                            .decodeResource(getResources(), R.mipmap.icon_shop_hourse)))
                    .draggable(true));

            if (bean.getStatusCode() <= 3000 && platformDelivery) {
                marker.setTitle("商家已接单");
                marker.showInfoWindow();
            }
        }

        //我的
        if (!TextUtils.isEmpty(bean.getCustomerLat())) {
            Marker marker1 = aMap.addMarker(new MarkerOptions()
                    .position(new LatLng(Double.parseDouble(bean.getCustomerLat()), Double.parseDouble(bean.getCustomerLng())))
                    .icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory
                            .decodeResource(getResources(), R.mipmap.icon_my_home)))
                    .draggable(true));

            if (bean.getStatusCode() == 3040 && platformDelivery) {
            if (bean.getStatusMsg()!=null&&!bean.getStatusMsg().isEmpty()){
                marker1.setTitle(bean.getStatusMsg());
                marker1.showInfoWindow();
            }
            }

        }

        //骑手
        if (!TextUtils.isEmpty(bean.getTransporterLat())) {
            Marker marker2 = aMap.addMarker(new MarkerOptions()
                    .position(new LatLng(Double.parseDouble(bean.getTransporterLat()), Double.parseDouble(bean.getTransporterLng())))
                    .icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory
                            .decodeResource(getResources(), R.mipmap.icon_qishou)))
                    .draggable(true));
            if(bean.getStatusCode() > 3000 && bean.getStatusCode() < 3030){
                marker2.setIcon(BitmapDescriptorFactory.fromBitmap(BitmapFactory
                        .decodeResource(getResources(), R.mipmap.icon_qishou_nobag)));
            }
            if (bean.getStatusCode() > 3000 && bean.getStatusCode() < 3040 && platformDelivery) {
                if (bean.getStatusMsg()!=null&&!bean.getStatusMsg().isEmpty()){
                    marker2.setTitle(bean.getStatusMsg());
                    marker2.showInfoWindow();
                }
            }
        }
        if (!TextUtils.isEmpty(bean.getStoreLat()) && !TextUtils.isEmpty(bean.getCustomerLat())) {
            InfoWindowAdapter adapter = new InfoWindowAdapter() {
                View infoWindow = null;

                @Override
                public View getInfoWindow(Marker marker) {
                    if (infoWindow == null) {
                        infoWindow = LayoutInflater.from(getContext()).inflate(
                                R.layout.custom_info_window, null);
                    }
                    render(marker, infoWindow);
                    return infoWindow;
                }

                @Override
                public View getInfoContents(Marker marker) {
                    return null;
                }

                public void render(Marker marker, View view) {
                    TextView tv_title = view.findViewById(R.id.tv_window_title);
                    TextView tv_sp = view.findViewById(R.id.tv_window_sp);
                    String title = marker.getTitle();
                    String sp = marker.getSnippet();

                    tv_title.setText(title);
                    tv_sp.setText(sp);
                    tv_sp.setVisibility(View.GONE);

                }

            };
            aMap.setInfoWindowAdapter(adapter);
            LatLngBounds latLngBounds = createBounds(Double.parseDouble(bean.getStoreLat()), Double.parseDouble(bean.getStoreLng()), Double.parseDouble(bean.getCustomerLat()), Double.parseDouble(bean.getCustomerLng()));
            aMap.animateCamera(CameraUpdateFactory.newLatLngBounds(latLngBounds, 10), 1000L, null);
            List<LatLng> latLngs = new ArrayList<>();
            latLngs.add(new LatLng(Double.parseDouble(bean.getStoreLat()),Double.parseDouble(bean.getStoreLng())));
            latLngs.add(new LatLng(Double.parseDouble(bean.getCustomerLat()),Double.parseDouble(bean.getCustomerLng())));
            if(!platformDelivery) {
                aMap.addPolyline(new PolylineOptions()
                        .addAll(latLngs)
                        .width(10)
                        .zIndex(1)
                        .color(Color.argb(255, 0, 255, 0)));
            }
        }


        final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());

    }


//    public void searchRouteResult(int routeType, int mode) {
////        if (mStartPoint == null) {
////            ToastUtil.alert(mContext, "起点未设置");
////            return;
////        }
////        if (mEndPoint == null) {
////            ToastUtil.show(mContext, "终点未设置");
////        }
////        showProgressDialog();
//        final RouteSearch.FromAndTo fromAndTo = new RouteSearch.FromAndTo(
//                mStartPoint, mEndPoint);
//        if (routeType == ROUTE_TYPE_BUS) {// 公交路径规划
//            RouteSearch.BusRouteQuery query = new RouteSearch.BusRouteQuery(fromAndTo, mode,
//                    mCurrentCityName, 0);// 第一个参数表示路径规划的起点和终点，第二个参数表示公交查询模式，第三个参数表示公交查询城市区号，第四个参数表示是否计算夜班车，0表示不计算
//            mRouteSearch.calculateBusRouteAsyn(query);// 异步路径规划公交模式查询
//        } else if (routeType == ROUTE_TYPE_DRIVE) {// 驾车路径规划
//            RouteSearch.DriveRouteQuery query = new RouteSearch.DriveRouteQuery(fromAndTo, mode, null,
//                    null, "");// 第一个参数表示路径规划的起点和终点，第二个参数表示驾车模式，第三个参数表示途经点，第四个参数表示避让区域，第五个参数表示避让道路
//            mRouteSearch.calculateDriveRouteAsyn(query);// 异步路径规划驾车模式查询
//        } else if (routeType == ROUTE_TYPE_WALK) {// 步行路径规划
//            RouteSearch.WalkRouteQuery query = new RouteSearch.WalkRouteQuery(fromAndTo, mode);
//            mRouteSearch.calculateWalkRouteAsyn(query);// 异步路径规划步行模式查询
//        }
//    }

    public interface InfoWindowAdapter extends AMap.InfoWindowAdapter {
        View getInfoWindow(Marker marker);

        View getInfoContents(Marker marker);
    }

    class LogisticsStateAdapter extends BaseQuickAdapter<DeliverySelectListtBean, BaseViewHolderExt> {

        public LogisticsStateAdapter(@Nullable List<DeliverySelectListtBean> data) {
            super(R.layout.home_logistics_track_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, DeliverySelectListtBean item) {
            final Date date = DateUtil.parseTime(item.getCreateTime(), DateUtil.DateFormatYMdHms);

            final int layoutPosition = helper.getLayoutPosition();
            final boolean isFirsItem = layoutPosition == 0;
            final boolean isLastItem = layoutPosition == getItemCount() - 1;
            final int textColorResId = isFirsItem ? R.color.color_ff101b : R.color.color_999999;
            final int textColor = getContext().getResources().getColor(textColorResId);
            final int stateResId = isFirsItem ? R.mipmap.logistics_point_s2 : R.mipmap.logistics_point_n2;
            if (isFirsItem){
                if (item.getAddress()!=null&&!item.getAddress().isEmpty()){
                    helper.setText(R.id.tv_state_desc,"【收货地址】"+item.getAddress())
                            .setVisible(R.id.tv_state_desc,true)
                            .setImageResource(R.id.iv_state, R.mipmap.order_received_icon);
                }else if(item.getMerchantDesc()!=null&&!item.getMerchantDesc().isEmpty()){
                    helper.setText(R.id.tv_state_desc,item.getMerchantDesc())
                            .setVisible(R.id.tv_state_desc,true)
                            .setImageResource(R.id.iv_state, R.mipmap.logistics_point_s2);;
                }
                if (item.getName()!=null&&!item.getName().isEmpty()){
                    helper.setText(R.id.tv_name_desc,item.getName())
                            .setVisible(R.id.user_info,true);
                }
                if (item.getMobile()!=null&&!item.getMobile().isEmpty()){
                    helper.setText(R.id.tv_phone_desc,item.getMobile())
                            .setVisible(R.id.user_info,true);
                }
            }else {
                if(item.getMerchantDesc()!=null&&!item.getMerchantDesc().isEmpty()) {
                    helper.setText(R.id.tv_state_desc, item.getMerchantDesc())
                            .setVisible(R.id.tv_state_desc,true);
                }
                helper.setImageResource(R.id.iv_state, R.mipmap.logistics_point_n2);
            }

            if(!StringUtil.isEmpty(item.getShowTransport())){
                TextView tv_state_desc = helper.getView(R.id.tv_state_desc);
                TextViewURLSpan myURLSpan = new TextViewURLSpan();
                String firstStr = "骑手[ "+qsName+",";
                String secondStr = qsPhone;
                String thirdStr = " ]";
                SpannableStringBuilder style = new SpannableStringBuilder(firstStr+secondStr+thirdStr);
                style.setSpan(myURLSpan, firstStr.length(), firstStr.length()+secondStr.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                tv_state_desc.setVisibility(View.VISIBLE);
                tv_state_desc.setText(style);
                tv_state_desc.setMovementMethod(LinkMovementMethod.getInstance());
            }

            helper.setText(R.id.tv_time, item.getCreateTime())
                    .setText(R.id.tv_state, item.getDeliveryType())
                    .setTextColor(R.id.tv_state, textColor)
                    .setVisible(R.id.ly_bottom_line, !isLastItem);

        }
    }

    class TextViewURLSpan extends ClickableSpan {
        @Override
        public void updateDrawState(TextPaint ds) {
            ds.setColor(getResources().getColor(R.color.color_2190ff));
            ds.setUnderlineText(false); //去掉下划线
        }

        @Override
        public void onClick(View widget) {//点击事件
            doContractService(qsPhone);
        }
    }
}