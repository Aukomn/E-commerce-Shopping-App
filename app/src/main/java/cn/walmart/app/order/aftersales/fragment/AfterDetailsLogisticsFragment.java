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
    TextView tv_rider,tv_time,tv_contact;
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
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_afterdetailslogistics;
    }

    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        StatusTopBar(true);
        detailVOListDTOList=new ArrayList<>();
        mapview.onCreate(savedInstanceState);
        mapviewMap = mapview.getMap();
        mapviewMap.setMapType(AMap.MAP_TYPE_NORMAL);
        myLocationStyle = new MyLocationStyle();//初始化定位蓝点样式类myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATION_ROTATE);//连续定位、且将视角移动到地图中心点，定位点依照设备方向旋转，并且会跟随设备移动。（1秒1次定位）如果不设置myLocationType，默认也会执行此种模式。
        myLocationStyle.interval(2000); //设置连续定位模式下的定位间隔，只在连续定位模式下生效，单次定位模式下不会生效。单位为毫秒。
        myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_SHOW);
        mapviewMap.getUiSettings().setZoomControlsEnabled(false);
        BitmapDescriptor bitmapDescriptor1 = BitmapDescriptorFactory.fromBitmap(BitmapFactory.decodeResource(getResources(), R.drawable.mylocation_icon));

        myLocationStyle.myLocationIcon(bitmapDescriptor1);
        mapviewMap.setMyLocationStyle(myLocationStyle);//设置定位蓝点的Style
       // myLocationStyle.showMyLocation(false);
//aMap.getUiSettings().setMyLocationButtonEnabled(true);设置默认定位按钮是否显示，非必需设置。
        mapviewMap.setMyLocationEnabled(true);// 设置为true表示启动显示定位蓝点，false表示隐藏定位蓝点并不进行定位，默认是false。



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
        tv_contact= head_afterdetailslogistics.findViewById(R.id.tv_contact);
        getLogisticInfo();
        orderlogistics();
        initListener();
    }
    public void initListener(){
        tv_id.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copy(orderlogisticsBea.getData().getDeliveryExpressNbr());
            }
        });
        tv_contact.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                doContractService(logisticInfoBean.getData().getCourierPhone());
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
                View map_layout_view=  LayoutInflater.from(requireActivity()).inflate(R.layout.map_layout_view,null);
               TextView tv1=map_layout_view.findViewById(R.id.tv1);
                tv1.setText("00米");
                return map_layout_view;
            }

            @Override
            public View getInfoContents(Marker marker) {
              View map_layout_view=  LayoutInflater.from(requireActivity()).inflate(R.layout.map_layout_view,null);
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
                                       Log.v("--->getLogisticInfo1", result);
                                         logisticInfoBean = new Gson().fromJson(result, LogisticInfoBean.class);
                                       if (logisticInfoBean.getCode().equals("0")) {
                                           tv_rider.setText("配送员 "+logisticInfoBean.getData().getCourierName());
                                           tv_time.setText(logisticInfoBean.getData().getLatestUpdateTime());
                                           Glide.with(requireActivity()).load(logisticInfoBean.getData().getDeliveryLogoUrl()).into(logistics_iv);
                                           LatLng latLng = new LatLng(logisticInfoBean.getData().getLatitude(),logisticInfoBean.getData().getLongitude());
                                           MarkerOptions markerOption = new MarkerOptions();
                                           markerOption.title("距离你"+logisticInfoBean.getData().getDistince()) ;
                                           markerOption.position(latLng);
                                           markerOption.draggable(true);//设置Marker可拖动
                                           markerOption.icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory.decodeResource(getResources(),R.drawable.icon_rider)));
                                           // 将Marker设置为贴地显示，可以双指下拉地图查看效果
                                           mapviewMap.addMarker(markerOption);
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
                                       Log.v("--->getLogisticInfo2", result);
                                         orderlogisticsBea = new Gson().fromJson(result, OrderlogisticsBean.class);
                                       if (orderlogisticsBea.getCode().equals("0")) {
                                           afterDetailsLogisticsAdapter.setNewData(orderlogisticsBea.getData().getDetailVOList());
                                           tv_name.setText("快递公司:"+orderlogisticsBea.getData().getDeliveryCompanyName());
                                           tv_id.setText("快递单号:"+orderlogisticsBea.getData().getDeliveryCompanyId() + " " + orderlogisticsBea.getData().getDeliveryExpressNbr()+"   复制");
                                       }
                                       Log.v("--->orderlogistics", "result=" + result);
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
        if(mapview!=null){
            mapview.onDestroy();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        StatusTopBar(true);
        if(mapview!=null){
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
