package cn.walmart.app.wemorder.order.aftersales.fragment;

import static cn.walmart.app.wemutil.PermissionsUtils.PERMISSION_CALL_PHONE;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.Manifest;
import android.content.ClipData;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Html;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.AMap;
import com.amap.api.maps2d.CameraUpdateFactory;
import com.amap.api.maps2d.MapView;
import com.amap.api.maps2d.model.BitmapDescriptorFactory;
import com.amap.api.maps2d.model.LatLng;
import com.amap.api.maps2d.model.Marker;
import com.amap.api.maps2d.model.MarkerOptions;
import com.amap.api.maps2d.model.MyLocationStyle;
import com.bumptech.glide.Glide;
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
import cn.walmart.app.wemorder.allorder.fragment.PlatformOrderDetailFragment;
import cn.walmart.app.wemorder.order.aftersales.bean.OrderlogisticsBean;
import cn.walmart.app.wemorder.orderbean.DeliveryPSListtBean;
import cn.walmart.app.wemorder.orderbean.LogisticInfoDataBean;
import cn.walmart.app.wemorder.orderbean.TransportDataBean;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.GlideUtils;
import cn.walmart.app.wemutil.PermissionsUtils;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemwidget.adapter.BaseRVAdapter;
import cn.walmart.app.wemwidget.adapter.holder.BaseViewHolder;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import pub.devrel.easypermissions.EasyPermissions;

//head_afterdetailslogistics
public class AfterDetailsLogisticsFragment extends BaseFragment implements EasyPermissions.PermissionCallbacks {
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview;

    @BindView(R.id.iv_goback)
    ImageView iv_goback;
    public static final String EXTRA_ORDER_CODE = "orderCode";
    public static final String EXTRA_ORDER_extField1 = "extField1";
    public  String EXTRA_ORDER_orderCode = "orderCode";

    List<OrderlogisticsBean.DataDTO.DetailVOListDTO> detailVOListDTOList;

    @BindView(R.id.mapview)
    MapView mapview;
    @BindView(R.id.tv_title)
    TextView tv_title;
    AMap mapviewMap;
    private String extField1;
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_F3F5F6)
                .init();
        StatusTopBar(true);

    }

    public static AfterDetailsLogisticsFragment newInstance(String orderCode,String extField1) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putString(EXTRA_ORDER_extField1, extField1);

        AfterDetailsLogisticsFragment fragment = new AfterDetailsLogisticsFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    OrderlogisticsBean orderlogisticsBea;
    MyLocationStyle myLocationStyle;
    ConstraintLayout ctl_rider;
    private TransportDataBean resultData;
    private String qsPhone;
    private  BaseRVAdapter baseRVAdapter;
    private final List<DeliveryPSListtBean.DataDTO.LogisticsStatusLogsDTO> logisticsStatusLogsDTOS=new ArrayList<>();
    @BindView(R.id._tv_kuaidiGS)
    TextView _tv_kuaidiGS;
    @BindView(R.id.tv_order_code)
    TextView tv_order_code;
    @BindView(R.id.tv_order_code_copy)
    TextView tv_order_code_copy;
    @BindView(R.id.ll_kuaidiGS)
    LinearLayout ll_kuaidiGS;
    @BindView(R.id.iv_logoKDGS)
    ImageView iv_logoKDGS;
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_afterdetailslogistics;
    }

    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        detailVOListDTOList = new ArrayList<>();
        mapview.onCreate(savedInstanceState);
        extField1=getArguments().getString(EXTRA_ORDER_extField1);
        EXTRA_ORDER_orderCode= getArguments().getString(EXTRA_ORDER_CODE);
        mapviewMap = mapview.getMap();
        mapviewMap.setMapType(AMap.MAP_TYPE_NORMAL);
        myLocationStyle = new MyLocationStyle();
        myLocationStyle.interval(2000);
        myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_SHOW);
        mapviewMap.getUiSettings().setZoomControlsEnabled(false);
//        BitmapDescriptor bitmapDescriptor1 = BitmapDescriptorFactory.fromBitmap(BitmapFactory.decodeResource(getResources(), R.drawable.mylocation_icon));
//        myLocationStyle.myLocationIcon(bitmapDescriptor1);
//        myLocationStyle.anchor(Float.parseFloat(ShareInfo.getInstance().getLatLng().latitude+""),Float.parseFloat(ShareInfo.getInstance().getLatLng().longitude+""));
//        mapviewMap.setMyLocationStyle(myLocationStyle);
//        mapviewMap.setMyLocationEnabled(true);
        recyclerview.setLayoutManager(new LinearLayoutManager(getContext(),LinearLayoutManager.VERTICAL,false));

        initListener();
        Log.d("===extField1==","=="+extField1);
        //配送方式 1-极速达 2-半日达 3-次日达 4-全球购
        if(!TextUtils.isEmpty(extField1)){
            if(extField1.equals("3")){
                tv_title.setVisibility(View.VISIBLE);
                mapview.setVisibility(View.GONE);
                baseRVAdapter=new BaseRVAdapter(getActivity(),logisticsStatusLogsDTOS) {
                    @Override
                    public int getLayoutId(int viewType) {
                        return R.layout.home_logistics_track_list_item;
                    }

                    @Override
                    public void onBind(BaseViewHolder holder, int position) {
                        RelativeLayout user_info=holder.getView(R.id.user_info);
                        TextView tv_phone_desc=holder.getTextView(R.id.tv_phone_desc);
                        TextView tv_name_phone_desc=holder.getTextView(R.id.tv_name_phone_desc);
                        if(position==0){
                            holder.getView(R.id.view_lineLeft).setVisibility(View.INVISIBLE);

                        }else {
                            user_info.setVisibility(View.GONE);
                            holder.getView(R.id.view_lineLeft).setVisibility(View.VISIBLE);
                        }
                        if(!TextUtils.isEmpty(logisticsStatusLogsDTOS.get(position).courierTel)){
                            if(!TextUtils.isEmpty(logisticsStatusLogsDTOS.get(position).courierTel)){
                                user_info.setVisibility(View.VISIBLE);
                                tv_name_phone_desc.setText("配送员："+logisticsStatusLogsDTOS.get(position).opeName);
                                if(!TextUtils.isEmpty(logisticsStatusLogsDTOS.get(position).courierTel)){
                                    tv_phone_desc.setText(logisticsStatusLogsDTOS.get(position).courierTel);
                                }
                            }else {
                                user_info.setVisibility(View.GONE);
                            }
                        }else {
                            user_info.setVisibility(View.GONE);
                        }
                        if(position==logisticsStatusLogsDTOS.size()-1){
                            holder.getView(R.id.ly_bottom_line).setVisibility(View.INVISIBLE);
                        }else {
                            holder.getView(R.id.ly_bottom_line).setVisibility(View.VISIBLE);
                        }
                        user_info.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                if(!TextUtils.isEmpty(logisticsStatusLogsDTOS.get(position).courierTel)){
                                    ShowCallDialog(logisticsStatusLogsDTOS.get(position).courierTel);
                                }
                            }
                        });
                        TextView tv_stateText=holder.getTextView(R.id.tv_stateText);
                        TextView tv_state_desc=holder.getTextView(R.id.tv_state_desc);

                        TextView tv_date_time=holder.getTextView(R.id.tv_date_time);
                        if(!TextUtils.isEmpty(logisticsStatusLogsDTOS.get(position).opeRemark)){
                            tv_state_desc.setText(logisticsStatusLogsDTOS.get(position).opeRemark);
                            tv_state_desc.setVisibility(View.VISIBLE);
                        }else {
                            tv_state_desc.setVisibility(View.GONE);
                        }
                        if(position==0){
                            tv_stateText.setTextColor(Color.parseColor("#111314"));
                        }else {
                            tv_stateText.setTextColor(Color.parseColor("#888E91"));

                        }
                        tv_stateText.setText(logisticsStatusLogsDTOS.get(position).statusName);
                        tv_date_time.setText(logisticsStatusLogsDTOS.get(position).opeTime);

                    }

                };

                getNewDataList();
            }else {
                tv_title.setVisibility(View.GONE);
                ll_kuaidiGS.setVisibility(View.VISIBLE);
                baseRVAdapter=new BaseRVAdapter(getActivity(),detailVOListDTOS) {
                    @Override
                    public int getLayoutId(int viewType) {
                        return R.layout.home_logistics_track_list_item;
                    }

                    @Override
                    public void onBind(BaseViewHolder holder, int position) {
                        RelativeLayout user_info=holder.getView(R.id.user_info);
                        TextView tv_name_phone_desc=holder.getTextView(R.id.tv_name_phone_desc);
                        TextView tv_phone_desc=holder.getTextView(R.id.tv_phone_desc);
                        if(position==0){
                            holder.getView(R.id.view_lineLeft).setVisibility(View.INVISIBLE);
                            if(detailVOListDTOS!=null&&!TextUtils.isEmpty(resultData.data.courierName)){
                                if(!TextUtils.isEmpty(resultData.data.courierName)){
                                    user_info.setVisibility(View.VISIBLE);
                                    tv_name_phone_desc.setText("配送员："+resultData.data.courierName);
                                    tv_phone_desc.setText(qsPhone);

                                }else {
                                    user_info.setVisibility(View.GONE);
                                }
                            }else {
                                user_info.setVisibility(View.GONE);
                            }
                        }else {
                            user_info.setVisibility(View.GONE);
                            holder.getView(R.id.view_lineLeft).setVisibility(View.VISIBLE);
                        }

                        if(position==detailVOListDTOS.size()-1){
                            holder.getView(R.id.ly_bottom_line).setVisibility(View.INVISIBLE);
                        }else {
                            holder.getView(R.id.ly_bottom_line).setVisibility(View.VISIBLE);
                        }

                        user_info.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                ShowCallDialog(qsPhone);
                            }
                        });
                        TextView tv_stateText=holder.getTextView(R.id.tv_stateText);
                        TextView tv_state_desc=holder.getTextView(R.id.tv_state_desc);
                        tv_state_desc.setVisibility(View.GONE);
                        TextView tv_date_time=holder.getTextView(R.id.tv_date_time);
                        if(position==0){
                            tv_stateText.setTextColor(Color.parseColor("#111314"));
                        }else {
                            tv_stateText.setTextColor(Color.parseColor("#888E91"));

                        }
                        tv_stateText.setText(detailVOListDTOS.get(position).remark);
                        tv_date_time.setText(detailVOListDTOS.get(position).logisticsTime);

                    }

                };
                getetLogisticInfoType();
            }
        }
        recyclerview.setAdapter(baseRVAdapter);


    }
    private void getetLogisticInfoType() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", EXTRA_ORDER_orderCode);

        RetrofitClient.getInstance()
                .getNewApiService()
                .transportGetType(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    Log.d("====骑手信息==",result.code+"=="+result.data.toString());
                    if (result != null && result.code.equals("0")) {
                        resultData=result;
                        qsPhone=result.data.courierPhone;
                        Log.d("====骑手信息=2222=","=="+qsPhone);
                        if (!TextUtils.isEmpty(result.data.extField7)) {

                            Marker marker1 = mapviewMap.addMarker(new MarkerOptions()
                                    .anchor(0.5f, 0.5f)
                                    .position(new LatLng(Double.parseDouble(result.data.extField8), Double.parseDouble(result.data.extField7)))
                                    .icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory
                                            .decodeResource(getResources(), R.mipmap.zhongdian_icond)))
                                    .draggable(true));
                            marker1.showInfoWindow();
                            mapviewMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(Double.parseDouble(result.data.extField8),
                                    Double.parseDouble(result.data.extField7)), 15));
                        }
                        if(result.data.longitude>0){
                            Marker marker1 = mapviewMap.addMarker(new MarkerOptions()
                                    .anchor(0.5f, 0.5f)
                                    .position(new LatLng(result.data.latitude, result.data.longitude))
                                    .icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory
                                            .decodeResource(getResources(), R.mipmap.qishou_iconse_ss)))
                                    .draggable(true));
                            if(result.data.distince>=1000){
                                double juli=result.data.distince/1000;
                                marker1.setTitle("距离您"+ PriceUtils.zHuan2String(juli+"")+"km");
                            }else {
                                marker1.setTitle("距离您"+ result.data.distince+"米");
                            }
                            marker1.showInfoWindow();
                            mapviewMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(result.data.latitude,
                                    result.data.longitude), 15));
                        }
                        mapview.setVisibility(View.VISIBLE);

                        ordergetLogisticInfo();
                    }
                }, throwable -> {
                    hideLoading();
                });
    }
    private final List<LogisticInfoDataBean.DataDTO.DetailVOListDTO> detailVOListDTOS=new ArrayList<>();
    private void ordergetLogisticInfo() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode",EXTRA_ORDER_orderCode);
        showLoading();
        Log.d("==极速达===","333==");
        RetrofitClient.getInstance()
                .getNewApiService()
                .ordergetLogisticInfo(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    Log.d("==极速达===","444=="+result.data.toString());
                    if (result != null && result.code.equals("0")) {
                        Glide.with(getActivity())
                                .load(result.data.deliveryLogoUrl)
                                .apply(GlideUtils.circleCrop(8))
                                .into(iv_logoKDGS);
                        _tv_kuaidiGS.setText("快递公司："+result.data.deliveryCompanyName);
                        tv_order_code.setText("快递单号："+result.data.deliveryExpressNbr);
                        tv_order_code_copy.setText(" 复制");
                        tv_order_code_copy.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                copy(result.data.deliveryExpressNbr);
                            }
                        });
                        Log.d("====物流信息==","=="+result.data.deliveryType);

                        if(result.data.deliveryType==230){
                            mapview.setVisibility(View.GONE);
                            tv_title.setVisibility(View.VISIBLE);
                        }else {
                            mapview.setVisibility(View.VISIBLE);
                        }
                        detailVOListDTOS.clear();
                        detailVOListDTOS.addAll(result.data.detailVOList);
                        baseRVAdapter.notifyDataSetChanged();

                    }
                }, throwable -> {
                    Log.d("==极速达===","555=="+throwable.getMessage());

                    hideLoading();
                });

    }
    public void initListener() {


        iv_goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pop();
            }
        });

//        mapviewMap.setInfoWindowAdapter(new AMap.InfoWindowAdapter() {
//            @Override
//            public View getInfoWindow(Marker marker) {
//                View map_layout_view = LayoutInflater.from(requireActivity()).inflate(R.layout.map_layout_view, null);
//                try {
//                    TextView tv1 = map_layout_view.findViewById(R.id.tv1);
//              //      tv1.setText(logisticInfoBean.getData().getDistince()+"米");
//                    marker.showInfoWindow();
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
//                return map_layout_view;
//            }
//
//            @Override
//            public View getInfoContents(Marker marker) {
//                View map_layout_view = LayoutInflater.from(requireActivity()).inflate(R.layout.map_layout_view, null);
//
//                return map_layout_view;
//            }
//        });
    }

    //全城配查询物流轨迹
    private void getNewDataList() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", EXTRA_ORDER_orderCode);
        map.put("type", "2");
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .deliveryNewSelectList(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    Log.d("====物流信息==","=="+result.data.toString());

                    if (result != null && result.code.equals("0")) {

                        Glide.with(getActivity())
                                .load(result.data.deliveryLogoUrl)
                                .apply(GlideUtils.circleCrop(8))
                                .into(iv_logoKDGS);
                        _tv_kuaidiGS.setText("快递公司："+result.data.deliveryCompanyName);
                        Log.d("====物流信息==","=="+result.data.orderInfoDelivery.toString());

                        tv_order_code.setText("快递单号："+result.data.orderInfoDelivery.deliveryId);
                        tv_order_code_copy.setText(" 复制");
                        tv_order_code_copy.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                copy(result.data.orderInfoDelivery.deliveryId);
                            }
                        });
                        logisticsStatusLogsDTOS.clear();
                        logisticsStatusLogsDTOS.addAll(result.data.logisticsStatusLogs);
                        if(logisticsStatusLogsDTOS.size()>0){
                            ll_kuaidiGS.setVisibility(View.VISIBLE);
                        }else {
                            ll_kuaidiGS.setVisibility(View.GONE);

                        }
                        baseRVAdapter.notifyDataSetChanged();
                    } else {
                        showToast(result.message);
                    }

                }, throwable -> {
                    hideLoading();
                    Log.d("====物流信息=getMessage=", throwable.getMessage());

//                    showToast(throwable.getMessage());
                });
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
            showToast("复制成功");
        } catch (Exception e) {

        }
    }
    private PopupWindow popupWindowCall;
    private String phoneCall;

    private void ShowCallDialog(String phone){
        if(popupWindowCall!=null){
            if(popupWindowCall.isShowing()){
                return;
            }
        }
        View inflateCard = View.inflate(getActivity(), R.layout.show_bottom_calllayout, null);
        popupWindowCall = new PopupWindow(inflateCard, WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        popupWindowCall.setFocusable(true);
        popupWindowCall.setOutsideTouchable(true);
        popupWindowCall.setAnimationStyle(R.style.anim_menu_bottombar);
        WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
        lp.alpha = 0.8f;
        getActivity().getWindow().setAttributes(lp);
        TextView tv_callPhone=inflateCard.findViewById(R.id.tv_callPhone);
        TextView tv_lianxititle=inflateCard.findViewById(R.id.tv_lianxititle);
        TextView tv_titlevalue=inflateCard.findViewById(R.id.tv_titlevalue);
        tv_lianxititle.setText("联系骑手");
        tv_titlevalue.setVisibility(View.GONE);
        tv_lianxititle.setVisibility(View.GONE);
        tv_callPhone.setText("呼叫 "+phone);
        phoneCall=phone;

        popupWindowCall.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                WindowManager.LayoutParams lp = getActivity().getWindow().getAttributes();
                lp.alpha = 1f;
                getActivity().getWindow().setAttributes(lp);
            }
        });
        inflateCard.findViewById(R.id.tv_callPhone).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(checkStoragePermission(getContext())){
                    AppUtil.makeSafePhoneCall(getContext(), phoneCall);
                }else {
                    PermissionsUtils.getInstance(AfterDetailsLogisticsFragment.this, new PermissionsUtils.OnPermissionListener() {
                        @Override
                        public void isResult(boolean isSuccess) {
                            Log.d("===isSuccess=","=="+isSuccess);

                            if(isSuccess){
                                AppUtil.makeSafePhoneCall(getContext(), phoneCall);
                            }else {
                                if(popupWindowCall!=null){
                                    popupWindowCall.dismiss();
                                }
                            }
                        }
                    }).showPermissionDialog(PERMISSION_CALL_PHONE);
                }
            }
        });
        inflateCard.findViewById(R.id.tv_cancleBtn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindowCall.dismiss();
            }
        });
        popupWindowCall.showAtLocation(getActivity().findViewById(R.id.all_linyout),
                Gravity.BOTTOM, 0, 0);
    }
    @Override
    public void onPermissionsGranted(int requestCode, List<String> perms) {
        Log.d("===perms=1=",checkStoragePermission(getContext())+"=qq="+perms.toString());
        if(perms.toString().contains("android.permission.CALL_PHONE")){
            AppUtil.makeSafePhoneCall(getContext(), phoneCall);
        }
    }

    @Override
    public void onPermissionsDenied(int requestCode, List<String> perms) {
        if(popupWindowCall!=null&&popupWindowCall.isShowing()){
            popupWindowCall.dismiss();
        }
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
                        AppUtil.makeSafePhoneCall(getContext(), phoneCall);
                    }
                }, snackbarOnDeniedPermissionListener))
                .check();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        EasyPermissions.onRequestPermissionsResult(requestCode,permissions,grantResults,this);
    }
}
