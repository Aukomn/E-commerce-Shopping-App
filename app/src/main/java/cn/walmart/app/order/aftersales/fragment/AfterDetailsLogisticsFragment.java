package cn.walmart.app.order.aftersales.fragment;

import android.Manifest;
import android.content.ClipData;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.amap.api.maps2d.AMap;
import com.amap.api.maps2d.LocationSource;
import com.amap.api.maps2d.MapView;
import com.amap.api.maps2d.model.BitmapDescriptor;
import com.amap.api.maps2d.model.BitmapDescriptorFactory;
import com.amap.api.maps2d.model.LatLng;
import com.amap.api.maps2d.model.Marker;
import com.amap.api.maps2d.model.MarkerOptions;
import com.amap.api.maps2d.model.MyLocationStyle;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.order.aftersales.bean.LogisticInfoBean;
import cn.walmart.app.order.aftersales.bean.OrderlogisticsBean;
import cn.walmart.app.order.o2ohome.adapter.AfterDetailsLogisticsAdapter;
import cn.walmart.app.popup.PromptPopup;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.GlideUtils;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.ResponseBody;

//head_afterdetailslogistics
public class AfterDetailsLogisticsFragment extends BaseFragment {
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview;

    @BindView(R.id.iv_goback)
    ImageView iv_goback;
    public static final String EXTRA_ORDER_CODE = "orderCode";
    AfterDetailsLogisticsAdapter afterDetailsLogisticsAdapter;
    List<OrderlogisticsBean.DataDTO.DetailVOListDTO> detailVOListDTOList;
    ImageView logistics_iv;
    TextView tv_name;
    TextView tv_id;
    @BindView(R.id.mapview)
    MapView mapview;
    AMap mapviewMap;
    LogisticInfoBean logisticInfoBean;
    TextView tv_rider, tv_time, tv_contact;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_F3F5F6)
                .init();
    }

    public static AfterDetailsLogisticsFragment newInstance(String orderCode) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        AfterDetailsLogisticsFragment fragment = new AfterDetailsLogisticsFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    OrderlogisticsBean orderlogisticsBea;
    MyLocationStyle myLocationStyle;
    ConstraintLayout ctl_rider;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_afterdetailslogistics;
    }

    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        StatusTopBar(true);
        detailVOListDTOList = new ArrayList<>();
        mapview.onCreate(savedInstanceState);
        mapviewMap = mapview.getMap();
        mapviewMap.setMapType(AMap.MAP_TYPE_NORMAL);
        myLocationStyle = new MyLocationStyle();
        myLocationStyle.interval(2000);
        myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_SHOW);
        mapviewMap.getUiSettings().setZoomControlsEnabled(false);
        BitmapDescriptor bitmapDescriptor1 = BitmapDescriptorFactory.fromBitmap(BitmapFactory.decodeResource(getResources(), R.drawable.mylocation_icon));
        myLocationStyle.myLocationIcon(bitmapDescriptor1);
        myLocationStyle.anchor(Float.parseFloat(ShareInfo.getInstance().getLatLng().latitude+""),Float.parseFloat(ShareInfo.getInstance().getLatLng().longitude+""));
        mapviewMap.setMyLocationStyle(myLocationStyle);
        mapviewMap.setMyLocationEnabled(true);
        afterDetailsLogisticsAdapter = new AfterDetailsLogisticsAdapter();
        recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerview.setAdapter(afterDetailsLogisticsAdapter);
        View head_afterdetailslogistics = LayoutInflater.from(requireActivity()).inflate(R.layout.head_afterdetailslogistics, null);
        afterDetailsLogisticsAdapter.addHeaderView(head_afterdetailslogistics);
        logistics_iv = head_afterdetailslogistics.findViewById(R.id.logistics_iv);
        tv_name = head_afterdetailslogistics.findViewById(R.id.tv_name);
        tv_id = head_afterdetailslogistics.findViewById(R.id.tv_id);
        tv_rider = head_afterdetailslogistics.findViewById(R.id.tv_rider);
        tv_time = head_afterdetailslogistics.findViewById(R.id.tv_time);
        tv_contact = head_afterdetailslogistics.findViewById(R.id.tv_contact);
        ctl_rider = head_afterdetailslogistics.findViewById(R.id.ctl_rider);
        getLogisticInfo();
        orderlogistics();
        initListener();
    }

    public void initListener() {
        tv_id.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copy(orderlogisticsBea.getData().getDeliveryExpressNbr());
            }
        });
        tv_contact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!TextUtils.isEmpty(logisticInfoBean.getData().getCourierPhone())){
                    doContractService(logisticInfoBean.getData().getCourierPhone());
                }
            }
        });
        iv_goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pop();
            }
        });

        mapviewMap.setInfoWindowAdapter(new AMap.InfoWindowAdapter() {
            @Override
            public View getInfoWindow(Marker marker) {
                View map_layout_view = LayoutInflater.from(requireActivity()).inflate(R.layout.map_layout_view, null);
                try {
                    TextView tv1 = map_layout_view.findViewById(R.id.tv1);
              //      tv1.setText(logisticInfoBean.getData().getDistince()+"米");
                    marker.showInfoWindow();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return map_layout_view;
            }

            @Override
            public View getInfoContents(Marker marker) {
                View map_layout_view = LayoutInflater.from(requireActivity()).inflate(R.layout.map_layout_view, null);

                return map_layout_view;
            }
        });
    }

    //全城配查询物流轨迹
    public void getLogisticInfo() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", getArguments().getString(EXTRA_ORDER_CODE));
        RetrofitClient.getInstance()
                .getNewApiService()
                .getLogisticInfo(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<ResponseBody>() {
                               @Override
                               public void onSubscribe(Disposable d) {
                               }

                               @Override
                               public void onNext(ResponseBody responseBody) {
                                   try {
                                       String result = responseBody.string();
                                   Log.v("--->getLogisticInfo",result);
                                       logisticInfoBean = new Gson().fromJson(result, LogisticInfoBean.class);
                                       if (logisticInfoBean.getCode().equals("0")) {

                                           tv_rider.setText("配送员 " + logisticInfoBean.getData().getCourierName());
                                         //  tv_time.setText(logisticInfoBean.getData().getLatestUpdateTime());
                                           if (logisticInfoBean.getData().getCourierPhone() != null) {
                                               ctl_rider.setVisibility(View.VISIBLE);
                                           }

                                           if(logisticInfoBean.getData()!=null){
                                               if(!TextUtils.isEmpty(logisticInfoBean.getData().getDeliveryCompanyName())){
                                                   tv_name.setText("快递公司:" +orderlogisticsBea.getData().getDeliveryCompanyName() );
                                               }
                                               if(!TextUtils.isEmpty(logisticInfoBean.getData().getDeliveryBusinessId())){
                                                   tv_id.setText("快递单号:" + orderlogisticsBea.getData().getDeliveryCompanyId() + " " + orderlogisticsBea.getData().getDeliveryExpressNbr() + "   复制");
                                               }
                                           }

                                           Glide.with(requireActivity()).load(logisticInfoBean.getData().getDeliveryLogoUrl()).apply(GlideUtils.circleCrop(8)).into(logistics_iv);
                                           LatLng latLng = new LatLng(Double.parseDouble(logisticInfoBean.getData().getLatitude()),Double.parseDouble( logisticInfoBean.getData().getLongitude()));
                                           MarkerOptions markerOption = new MarkerOptions();
                                           markerOption.title("深圳市").snippet("测试数据");
                                           markerOption.position(latLng);
                                           markerOption.draggable(true);
                                           markerOption.icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory.decodeResource(getResources(), R.drawable.icon_rider)));
                                           Marker marker = mapviewMap.addMarker(markerOption);
                                           marker.showInfoWindow();

                                       }
                                   } catch (Exception e) {
                                       e.printStackTrace();
                                   }
                               }

                               @Override
                               public void onError(Throwable e) {

                               }

                               @Override
                               public void onComplete() {

                               }
                           }

                );
    }

    public void render(Marker marker, View view) {

    }

    //极速达、半日达物流轨迹详情
    public void orderlogistics() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", getArguments().getString(EXTRA_ORDER_CODE));
        RetrofitClient.getInstance()
                .getNewApiService()
                .orderlogistics(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<ResponseBody>() {
                               @Override
                               public void onSubscribe(Disposable d) {

                               }

                               @Override
                               public void onNext(ResponseBody responseBody) {
                                   try {
                                       String result = responseBody.string();
                                       Log.v("--->orderlogistics", "result=" + result);
                                       orderlogisticsBea = new Gson().fromJson(result, OrderlogisticsBean.class);
                                       if (orderlogisticsBea.getCode().equals("0")) {
                                           if(!orderlogisticsBea.getData().getDetailVOList().isEmpty()&&orderlogisticsBea.getData().getDetailVOList().size()>0){
                                               detailVOListDTOList.addAll(orderlogisticsBea.getData().getDetailVOList());
                                               for(int index=0;index<detailVOListDTOList.size();index++){
                                                   detailVOListDTOList.get(index).setSelect("0");
                                               }
                                               int postion=0;
                                               for(int index=0;index<detailVOListDTOList.size();index++){
                                                   if(detailVOListDTOList.get(index).getRemark().equals(orderlogisticsBea.getData().getDeliveryRemark())){
                                                       postion=index;
                                                       detailVOListDTOList.get(index).setSelect("1");
                                                   }
                                               }
                                               for(int index=0;index<detailVOListDTOList.size();index++){
                                                   if(index>postion){
                                                       detailVOListDTOList.get(index).setSelect("1");
                                                   }
                                               }
                                               afterDetailsLogisticsAdapter.setNewData(detailVOListDTOList);
                                           }


                                       }

                                   } catch (Exception e) {
                                       e.printStackTrace();
                                   }
                               }

                               @Override
                               public void onError(Throwable e) {

                               }

                               @Override
                               public void onComplete() {

                               }
                           }

                );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mapview != null) {
            mapview.onDestroy();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        StatusTopBar(true);
        if (mapview != null) {
            mapview.onResume();
        }
    }

    private void copy(String text) {
        try {
            android.content.ClipboardManager cmb = (android.content.ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData mClipData = ClipData.newPlainText("Label", text);
            cmb.setPrimaryClip(mClipData);
            showToast(text + "已复制到剪切板");
        } catch (Exception e) {

        }
    }

    private void doContractService(String tel) {
        if (TextUtils.isEmpty(tel)) {
            showToast("未发现商家联系方式");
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
}
