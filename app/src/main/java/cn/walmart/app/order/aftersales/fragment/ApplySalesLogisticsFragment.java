package cn.walmart.app.order.aftersales.fragment;


import android.Manifest;
import android.content.ClipData;
import android.content.Context;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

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
import com.google.gson.Gson;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.greenrobot.eventbus.EventBus;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.baseadapter.BaseRVAdapter;
import cn.walmart.app.baseadapter.BaseViewHolder;
import cn.walmart.app.event.OrderButtonEvent;
import cn.walmart.app.order.aftersales.bean.LogisticInfoBean;
import cn.walmart.app.order.map.DeliveryPSListtBean;
import cn.walmart.app.order.map.DeliverySelectBean;
import cn.walmart.app.order.map.DeliverySelectListtBean;
import cn.walmart.app.order.map.LogisticInfoDataBean;
import cn.walmart.app.order.map.TransportDataBean;
import cn.walmart.app.popup.PromptPopup;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.ResponseBody;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * 配送详情
 */
public class ApplySalesLogisticsFragment extends BaseFragment implements RouteSearch.OnRouteSearchListener {

    private final List<DeliverySelectListtBean> list = new ArrayList<>();
    @BindView(R.id.map_view)
    MapView mapView;
    @BindView(R.id.rv_logistics_track)
    RecyclerView rv_logistics_track;
    @BindView(R.id.rl_shop_info)
    RelativeLayout rl_shop_info;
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
    private List<DeliveryPSListtBean.DataDTO.LogisticsStatusLogsDTO> logisticsStatusLogsDTOS = new ArrayList<>();
    private TransportDataBean resultData;
    private String extField1;

    public static ApplySalesLogisticsFragment newInstance(String orderId, String extField1) {
        ApplySalesLogisticsFragment fragment = new ApplySalesLogisticsFragment();
        fragment.orderId = orderId;
        fragment.extField1 = extField1;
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

    @OnClick({R.id.ll_call_qs, R.id.iv_goback, R.id.ll_call_sj, R.id.tv_order_code_copy})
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
            case R.id.tv_order_code_copy:
                try {
                    android.content.ClipboardManager cmb = (android.content.ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                    ClipData mClipData = ClipData.newPlainText("Label", tv_order_code.getText().toString());
                    cmb.setPrimaryClip(mClipData);
                    showToast("已复制到剪切板");
                } catch (Exception e) {

                }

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
        return R.layout.fragment_applysaleslogistics;
    }

    private BaseRVAdapter baseRVAdapter;
    private List<LogisticInfoDataBean.DataDTO.DetailVOListDTO> detailVOListDTOS = new ArrayList<>();

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mapView.onCreate(savedInstanceState);
        aMap = mapView.getMap();
        aMap.setMapType(AMap.MAP_TYPE_NORMAL);

        mAdapter = new LogisticsStateAdapter(list);
//        getTransportType();
//        rv_logistics_track.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.VERTICAL,false));
//        rv_logistics_track.setAdapter(mAdapter);


//
        if (!TextUtils.isEmpty(extField1) && extField1.equals("3")) {//全程配
            baseRVAdapter = new BaseRVAdapter(getActivity(), logisticsStatusLogsDTOS) {
                @Override
                public int getLayoutId(int viewType) {
                    return R.layout.home_logistics_track_list_item;
                }

                @Override
                public void onBind(BaseViewHolder holder, int position) {
                    LinearLayout user_info = holder.getView(R.id.user_info);
                    TextView tv_phone_desc = holder.getTextView(R.id.tv_phone_desc);
                    TextView tv_name_phone_desc = holder.getTextView(R.id.tv_name_phone_desc);
                    if (position == 0) {
                        holder.getView(R.id.view_lineLeft).setVisibility(View.INVISIBLE);

                    } else {
                        user_info.setVisibility(View.GONE);
                        holder.getView(R.id.view_lineLeft).setVisibility(View.VISIBLE);
                    }
                    if (!TextUtils.isEmpty(logisticsStatusLogsDTOS.get(position).courierTel)) {
                        if (!TextUtils.isEmpty(logisticsStatusLogsDTOS.get(position).courierTel)) {
                            user_info.setVisibility(View.VISIBLE);
                            tv_name_phone_desc.setText("配送员：" + logisticsStatusLogsDTOS.get(position).opeName);
                            if (!TextUtils.isEmpty(logisticsStatusLogsDTOS.get(position).courierTel)) {
                                tv_phone_desc.setText("" + logisticsStatusLogsDTOS.get(position).courierTel);
                            }
                        } else {
                            user_info.setVisibility(View.GONE);
                        }
                    } else {
                        user_info.setVisibility(View.GONE);
                    }
                    if (position == logisticsStatusLogsDTOS.size() - 1) {
                        holder.getView(R.id.ly_bottom_line).setVisibility(View.INVISIBLE);
                    } else {
                        holder.getView(R.id.ly_bottom_line).setVisibility(View.VISIBLE);
                    }
                    user_info.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if (!TextUtils.isEmpty(logisticsStatusLogsDTOS.get(position).courierTel)) {
                                doContractService(logisticsStatusLogsDTOS.get(position).courierTel);
                            }
                        }
                    });
                    TextView tv_stateText = holder.getTextView(R.id.tv_stateText);
                    TextView tv_state_desc = holder.getTextView(R.id.tv_state_desc);

                    TextView tv_date_time = holder.getTextView(R.id.tv_date_time);
                    if (!TextUtils.isEmpty(logisticsStatusLogsDTOS.get(position).opeRemark)) {
                        tv_state_desc.setText("" + logisticsStatusLogsDTOS.get(position).opeRemark);
                        tv_state_desc.setVisibility(View.VISIBLE);
                    } else {
                        tv_state_desc.setVisibility(View.GONE);
                    }
                    tv_stateText.setText("" + logisticsStatusLogsDTOS.get(position).statusName);
                    tv_date_time.setText("" + logisticsStatusLogsDTOS.get(position).opeTime);

                }

            };
            getNewDataList();
        } else {
            ll_kuaidiGS.setVisibility(View.GONE);
            baseRVAdapter = new BaseRVAdapter(getActivity(), detailVOListDTOS) {
                @Override
                public int getLayoutId(int viewType) {
                    return R.layout.home_logistics_track_list_item;
                }

                @Override
                public void onBind(BaseViewHolder holder, int position) {
                    LinearLayout user_info = holder.getView(R.id.user_info);
                    TextView tv_name_phone_desc = holder.getTextView(R.id.tv_name_phone_desc);
                    if (position == 0) {
                        holder.getView(R.id.view_lineLeft).setVisibility(View.INVISIBLE);
                        if (detailVOListDTOS != null && !TextUtils.isEmpty(resultData.data.courierName)) {
                            if (!TextUtils.isEmpty(resultData.data.courierName)) {
                                user_info.setVisibility(View.VISIBLE);
                                tv_name_phone_desc.setText("" + resultData.data.courierName);
                            } else {
                                user_info.setVisibility(View.GONE);
                            }
                        } else {
                            user_info.setVisibility(View.GONE);
                        }
                    } else {
                        user_info.setVisibility(View.GONE);
                        holder.getView(R.id.view_lineLeft).setVisibility(View.VISIBLE);
                    }
                    if (position == detailVOListDTOS.size() - 1) {
                        holder.getView(R.id.ly_bottom_line).setVisibility(View.INVISIBLE);
                    } else {
                        holder.getView(R.id.ly_bottom_line).setVisibility(View.VISIBLE);
                    }
                    user_info.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            doContractService(qsPhone);
                        }
                    });
                    TextView tv_stateText = holder.getTextView(R.id.tv_stateText);
                    TextView tv_state_desc = holder.getTextView(R.id.tv_state_desc);
                    tv_state_desc.setVisibility(View.GONE);
                    TextView tv_date_time = holder.getTextView(R.id.tv_date_time);
                    tv_stateText.setText("" + detailVOListDTOS.get(position).remark);
                    tv_date_time.setText("" + detailVOListDTOS.get(position).logisticsTime);

                }

            };
            getetLogisticInfoType();
        }
        rv_logistics_track.setAdapter(baseRVAdapter);


    }

    private void ordergetLogisticInfo() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", orderId);
        Log.d("==极速达===", "===333===" + orderId);
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .orderlogistics(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
//                    Log.d("==极速达===","444=="+result.data.deliveryCompanyName);
//                    if (result != null && result.code.equals("0")) {
//                        detailVOListDTOS.clear();
//                        detailVOListDTOS.addAll(result.data.detailVOList);
//                        baseRVAdapter.notifyDataSetChanged();
//
//                    }
                }, throwable -> {

                    hideLoading();
                });

    }

    private void getetLogisticInfoType() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", orderId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .orderlogistics(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(new Observer<ResponseBody>() {
                               @Override
                               public void onSubscribe(Disposable d) {

                               }

                               @Override
                               public void onNext(ResponseBody responseBody) {
                                   try {
                                       String result = responseBody.string();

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

//                        result -> {
//                    hideLoading();
//                    Log.d("====骑手信息==",result.code+"=="+result.data.courierName);
//                    if (result != null && result.code.equals("0")) {
//                        resultData=result;
//                        qsPhone=result.data.courierPhone;
//                        Log.d("====骑手信息=2222=",result.code+"=="+result.data.courierName);
//                        ordergetLogisticInfo();
//                    }
//                }, throwable -> {
//                    hideLoading();
//                }

                );
    }

    private void getNewDataList() {
//        String data="{\"code\":\"0\",\"message\":\"成功\",\"data\":{\"deliveryProviderInfo\":null,\"orderInfoDelivery\":{\"storeId\":\"1059\",\"orderId\":\"8545653959179751424\",\"externalOrderSequence\":\"241115529252589189\",\"channelId\":\"110\",\"finalizeTime\":\"2024-11-15 15:10:34\",\"goodReceiverName\":\"李超\",\"province\":\"上海市\",\"city\":\"上海市\",\"district\":\"徐汇区\",\"streetName\":null,\"address\":\"上海市上海市徐汇区桂林路402号74幢(桂林公园地铁站6号口步行310米) 沃尔玛(上海田林店) 101\",\"zipcode\":null,\"goodReceiverMobile\":\"13133667279\",\"logisticsType\":6,\"deliveryPackageWeight\":0.39,\"deliveryPackageVolume\":60001.0,\"logisticsSendPrice\":0.0,\"goodsType\":null,\"isQuote\":0,\"questAccount\":0.0,\"deliveryJdPackageWeight\":null,\"deliverySupplierId\":\"8545661288151498753\",\"deliveryBusinessId\":\"01\",\"deliverySheetCompanyName\":\"京东物流\",\"getOrderTime\":null,\"deliveryFinishTime\":null,\"recName\":null,\"recMobile\":null,\"expressReceivedRate\":null,\"logisticsCost\":null,\"logisticsStatus\":\"430\",\"logisticsEndStatusRemark\":null,\"logisticeRemark\":null,\"sendTime\":null,\"logisticsUpdateTime\":null,\"logisticeSummaryTime\":null,\"createTime\":\"2024-11-15 15:10:35\",\"updateTime\":\"2024-11-15 15:24:21\",\"boxNumber\":1,\"reservedField1\":null,\"reservedField2\":null,\"senderName\":null,\"senderMobile\":null,\"isAfterSale\":0,\"isPacking\":null,\"isBilling\":1,\"externalSeq\":\"L5\",\"userId\":\"2411120000000189\",\"externalReturnId\":null,\"currentCourierName\":\"梁可明\",\"currentCourierTle\":\"13164262820\",\"warehouseCode\":\"1\",\"orderPrice\":null,\"orderQuantity\":null,\"deliveryStartTime\":\"2024-11-15 18:00:00\",\"deliveryEndTime\":\"2024-11-16 22:00:00\",\"changeLogisticsStatus\":null,\"deliveryId\":\"JDVC27263320304\",\"adapterDeliveryId\":null,\"secondaryLogisticsStatus\":null,\"secondaryDeliveryBusinessId\":null,\"operationType\":\"hyper\",\"pickUpLocal\":null,\"cancelPushChannel\":0,\"exchangeType\":null,\"requestType\":null,\"pickStoreId\":\"1059\",\"commonType\":null,\"parentDeliverySupplierId\":null,\"logisticsRemark\":null,\"distributionArea\":null,\"thirdDeliveryPackageVolume\":null,\"thirdDeliveryPackageWeight\":null,\"thirdDeliveryFee\":null,\"thirdDeliveryDistance\":null,\"receiverLng\":121.417004,\"receiverLat\":31.171048,\"planPickupTime\":null,\"distributionBlock\":null,\"secondDistributionBlock\":null,\"secondDistributionBlockDescribe\":null,\"isFragile\":null,\"deliveryDistance\":0.0,\"walkingDeliveryDistance\":null,\"subDeliveryId\":null,\"delayPublishTime\":null,\"sorting\":null,\"planDeliveryTime\":null,\"addTimeliness\":null,\"timelinessTaskNo\":null,\"subDeliveryCompanyName\":null,\"carNumber\":null,\"productCode\":null,\"externalOrderStatus\":null,\"isNeedInstall\":null,\"txDeliveredDetail\":null,\"receiveFinishType\":null,\"receiveFinishLocation\":null,\"receiveFinishImgs\":null,\"receiveFinishImgList\":null,\"hasFrozen\":null,\"usePackage\":null,\"deliveryOperateSource\":null,\"currentCourierTleType\":null,\"forceFinishUpload\":null,\"hubId\":\"10595\",\"desensitizedFlag\":false,\"orderChannelTag\":null,\"fulfillOrderNo\":null,\"fulfillRorderNo\":null,\"viaOfc\":null,\"operateTime\":null,\"waybillRouteId\":null},\"logisticsStatusLogs\":[{\"storeId\":\"1059\",\"deliverySupplierId\":\"8545661288151498753\",\"statusBefore\":270,\"status\":430,\"statusName\":\"妥投\",\"opeTitle\":\"妥投\",\"opeTime\":\"2024-11-15 22:04:00\",\"courier\":null,\"opeRemark\":\"妥投\",\"opeName\":\"徐帅\",\"courierTel\":null,\"waybillCode\":\"JDVC27263320304\",\"lat\":0,\"lng\":0,\"gpsTime\":null,\"createTime\":\"2024-11-15 15:24:21\",\"isUse\":1,\"deliveryBusinessId\":null,\"updateTime\":\"2024-11-15 15:24:21\",\"deliverySupplierIdList\":null,\"opeLat\":null,\"opeLng\":null,\"statusAndCreateTime\":\"4302024-11-15T15:24:21\"},{\"storeId\":\"1059\",\"deliverySupplierId\":\"8545661288151498753\",\"statusBefore\":260,\"status\":270,\"statusName\":\"拒收\",\"opeTitle\":\"拒收\",\"opeTime\":\"2024-11-15 22:03:00\",\"courier\":null,\"opeRemark\":\"拒收原因：[要求拒收]\",\"opeName\":\"徐帅\",\"courierTel\":null,\"waybillCode\":\"JDVC27263320304\",\"lat\":0,\"lng\":0,\"gpsTime\":null,\"createTime\":\"2024-11-15 15:22:47\",\"isUse\":1,\"deliveryBusinessId\":null,\"updateTime\":\"2024-11-15 15:22:47\",\"deliverySupplierIdList\":null,\"opeLat\":null,\"opeLng\":null,\"statusAndCreateTime\":\"2702024-11-15T15:22:47\"},{\"storeId\":\"1059\",\"deliverySupplierId\":\"8545661288151498753\",\"statusBefore\":250,\"status\":260,\"statusName\":\"分配\",\"opeTitle\":\"配送员收货\",\"opeTime\":\"2024-11-15 22:02:00\",\"courier\":\"梁可明\",\"opeRemark\":\"您的订单正在配送途中（快递员：梁可明，电话：13164262820#2159），请您耐心等待。 \",\"opeName\":\"徐帅\",\"courierTel\":\"13164262820\",\"waybillCode\":\"JDVC27263320304\",\"lat\":0,\"lng\":0,\"gpsTime\":null,\"createTime\":\"2024-11-15 15:22:42\",\"isUse\":1,\"deliveryBusinessId\":null,\"updateTime\":\"2024-11-15 15:22:42\",\"deliverySupplierIdList\":null,\"opeLat\":null,\"opeLng\":null,\"statusAndCreateTime\":\"2602024-11-15T15:22:42\"},{\"storeId\":\"1059\",\"deliverySupplierId\":\"8545661288151498753\",\"statusBefore\":230,\"status\":250,\"statusName\":\"分拣\",\"opeTitle\":\"分拣中心发货\",\"opeTime\":\"2024-11-15 22:01:00\",\"courier\":null,\"opeRemark\":\"您的订单由京东【中山分拨中心】送往【珠海白蕉营业部】\",\"opeName\":\"徐帅\",\"courierTel\":null,\"waybillCode\":\"JDVC27263320304\",\"lat\":0,\"lng\":0,\"gpsTime\":null,\"createTime\":\"2024-11-15 15:22:37\",\"isUse\":1,\"deliveryBusinessId\":null,\"updateTime\":\"2024-11-15 15:22:37\",\"deliverySupplierIdList\":null,\"opeLat\":null,\"opeLng\":null,\"statusAndCreateTime\":\"2502024-11-15T15:22:37\"},{\"storeId\":\"1059\",\"deliverySupplierId\":\"8545661288151498753\",\"statusBefore\":225,\"status\":230,\"statusName\":\"配送中\",\"opeTitle\":\"快递接货\",\"opeTime\":\"2024-11-15 22:00:00\",\"courier\":null,\"opeRemark\":\"配送员王有超已经揽收完成\",\"opeName\":\"徐帅\",\"courierTel\":null,\"waybillCode\":\"JDVC27263320304\",\"lat\":0,\"lng\":0,\"gpsTime\":null,\"createTime\":\"2024-11-15 15:22:24\",\"isUse\":1,\"deliveryBusinessId\":null,\"updateTime\":\"2024-11-15 15:22:24\",\"deliverySupplierIdList\":null,\"opeLat\":null,\"opeLng\":null,\"statusAndCreateTime\":\"2302024-11-15T15:22:24\"},{\"storeId\":\"1059\",\"deliverySupplierId\":\"8545661288151498753\",\"statusBefore\":210,\"status\":225,\"statusName\":\"待取货\",\"opeTitle\":\"待取货\",\"opeTime\":\"2024-11-15 15:10:36\",\"courier\":null,\"opeRemark\":null,\"opeName\":null,\"courierTel\":null,\"waybillCode\":\"JDVC27263320304\",\"lat\":0,\"lng\":0,\"gpsTime\":null,\"createTime\":\"2024-11-15 15:10:36\",\"isUse\":1,\"deliveryBusinessId\":null,\"updateTime\":\"2024-11-15 15:10:36\",\"deliverySupplierIdList\":null,\"opeLat\":null,\"opeLng\":null,\"statusAndCreateTime\":\"2252024-11-15T15:10:36\"},{\"storeId\":\"1059\",\"deliverySupplierId\":\"8545661288151498753\",\"statusBefore\":0,\"status\":210,\"statusName\":\"待抛单\",\"opeTitle\":\"待抛单\",\"opeTime\":\"2024-11-15 15:10:35\",\"courier\":null,\"opeRemark\":null,\"opeName\":null,\"courierTel\":null,\"waybillCode\":null,\"lat\":0,\"lng\":0,\"gpsTime\":null,\"createTime\":\"2024-11-15 15:10:35\",\"isUse\":1,\"deliveryBusinessId\":null,\"updateTime\":\"2024-11-15 15:10:35\",\"deliverySupplierIdList\":null,\"opeLat\":null,\"opeLng\":null,\"statusAndCreateTime\":\"2102024-11-15T15:10:35\"}],\"latestUpdateTime\":\"2024-11-08 19:30:11\",\"deliveryLogoUrl\":\"https://qa-hyper-app-1313306507.cos.ap-guangzhou.myqcloud.com/qa/ouser-web/1732718902421_64.78400220097471_0abf3fac-efe7-470c-849a-074b2fb524f5.jpg\",\"remark\":\"已送达\"},\"success\":true}";
//        DeliveryPSListtBean deliveryPSListtBean=new Gson().fromJson(data,DeliveryPSListtBean.class);
//        if(deliveryPSListtBean!=null&&deliveryPSListtBean.data!=null&&deliveryPSListtBean.data.deliveryLogoUrl!=null){
//
//        }
//        logisticsStatusLogsDTOS.clear();
//        logisticsStatusLogsDTOS.addAll(deliveryPSListtBean.data.logisticsStatusLogs);
//        baseRVAdapter.notifyDataSetChanged();
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", orderId);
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
                    Log.d("====物流信息==", "" + result);
                    if (result != null && result.code.equals("0")) {
                        Glide.with(getActivity())
                                .load(result.data.deliveryLogoUrl)
                                .apply(GlideUtils.circleCrop(8))
                                .into(iv_logoKDGS);
                        _tv_kuaidiGS.setText("快递公司：" + result.data.orderInfoDelivery.deliverySheetCompanyName);
                        tv_order_code.setText("" + result.data.orderInfoDelivery.deliveryId);

                        logisticsStatusLogsDTOS.clear();
                        logisticsStatusLogsDTOS.addAll(result.data.logisticsStatusLogs);
                        if (logisticsStatusLogsDTOS.size() > 0) {
                            ll_kuaidiGS.setVisibility(View.VISIBLE);
                        } else {
                            ll_kuaidiGS.setVisibility(View.GONE);

                        }
                        baseRVAdapter.notifyDataSetChanged();
                    } else {
                        ToastUtil.alert(getContext(), result.message);
                    }

                }, throwable -> {
                    hideLoading();
                    Log.d("====物流信息=getMessage=", "" + throwable.getMessage());

//                    showToast(throwable.getMessage());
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

    private void getData(String orderId, String deliveryCompanyId) {

//        HashMap<String, Object> map = new HashMap<>();
//        map.put("orderId", orderId);
//        map.put("deliveryCompanyId", deliveryCompanyId);
//
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .logisticsgetLogisticInfo(map)
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(new Observer<ResponseBody>() {
//                               @Override
//                               public void onSubscribe(Disposable d) {
//
//                               }
//
//                               @Override
//                               public void onNext(ResponseBody responseBody) {
//                                   try {
//                                       String result = responseBody.string();
//                                       LogisticInfoBean logisticInfoBean = new Gson().fromJson(result, LogisticInfoBean.class);
//                                       if(logisticInfoBean.getCode().equals("0")){
//
//                                       }
//                                   } catch (Exception e) {
//                                       e.printStackTrace();
//                                   }
//                               }
//
//                               @Override
//                               public void onError(Throwable e) {
//
//                               }
//
//                               @Override
//                               public void onComplete() {
//
//                               }
//                           }
////                        result -> {
////                    hideLoading();
////                    bindData(result.getData(),deliveryCompanyId);
////                }, throwable -> {
////                    hideLoading();
////
////                    showToast(throwable.getMessage());
////                }
//
//
//                );
    }

    private void getDataList(String orderId, String deliveryCompanyId) {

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
//                        list.clear();
//                        list.addAll(result.getData());
////                        Collections.reverse(list);
//                        mAdapter.setNewData(list);
//                        mAdapter.notifyDataSetChanged();
                    } else {
                        ToastUtil.alert(getContext(), result.getMsg());
                    }

                }, throwable -> {
                    hideLoading();

                    showToast(throwable.getMessage());
                });
    }

    private void bindData(DeliverySelectBean bean, String deliveryCompanyId) throws AMapException {

//        getDataList(orderId,deliveryCompanyId);
        mAdapter.setNewData(list);
        mAdapter.notifyDataSetChanged();
        if (bean == null) {
            return;
        }
        qsPhone = bean.getTransporterPhone();
        qsName = bean.getTransporterName();
        sjPhone = bean.getContactMobileNo();
        if (!StringUtil.isEmpty(qsPhone)) {
            rl_shop_info.setVisibility(View.VISIBLE);
            tv_name.setText(bean.getTransporterName());
            tv_phone.setText(bean.getTransporterPhone());
        }

        if (!platformDelivery) {
            iv_qs_delivery.setVisibility(View.VISIBLE);
            if (!StringUtil.isEmpty(qsPhone)) {
                if (bean.getStatusCode() == 3020 || bean.getStatusCode() == 3010) {
                    Glide.with(getContext()).load(R.mipmap.qs_picking_up).into(iv_qs_delivery);
                }
                if (bean.getStatusCode() == 3030) {
                    Glide.with(getContext()).load(R.mipmap.qs_in_delivery).into(iv_qs_delivery);
                }
            } else {
                Glide.with(getContext()).load(R.mipmap.qs_in_delivery).into(iv_qs_delivery);
            }
            if (bean.getStatusCode() > 3030 || bean.getStatusCode() < 3010) {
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
                if (bean.getStatusMsg() != null && !bean.getStatusMsg().isEmpty()) {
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
            if (bean.getStatusCode() > 3000 && bean.getStatusCode() < 3030) {
                marker2.setIcon(BitmapDescriptorFactory.fromBitmap(BitmapFactory
                        .decodeResource(getResources(), R.mipmap.icon_qishou_nobag)));
            }
            if (bean.getStatusCode() > 3000 && bean.getStatusCode() < 3040 && platformDelivery) {
                if (bean.getStatusMsg() != null && !bean.getStatusMsg().isEmpty()) {
                    marker2.setTitle(bean.getStatusMsg());
                    marker2.showInfoWindow();
                }
            }
        }
        if (!TextUtils.isEmpty(bean.getStoreLat()) && !TextUtils.isEmpty(bean.getCustomerLat())) {
            cn.walmart.app.order.map.DistributionFragment.InfoWindowAdapter adapter = new cn.walmart.app.order.map.DistributionFragment.InfoWindowAdapter() {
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
            latLngs.add(new LatLng(Double.parseDouble(bean.getStoreLat()), Double.parseDouble(bean.getStoreLng())));
            latLngs.add(new LatLng(Double.parseDouble(bean.getCustomerLat()), Double.parseDouble(bean.getCustomerLng())));
            if (!platformDelivery) {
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
            if (isFirsItem) {
                if (item.getAddress() != null && !item.getAddress().isEmpty()) {
                    helper.setText(R.id.tv_state_desc, "【收货地址】" + item.getAddress())
                            .setVisible(R.id.tv_state_desc, true)
                            .setImageResource(R.id.iv_state, R.mipmap.order_received_icon);
                } else if (item.getMerchantDesc() != null && !item.getMerchantDesc().isEmpty()) {
                    helper.setText(R.id.tv_state_desc, item.getMerchantDesc())
                            .setVisible(R.id.tv_state_desc, true)
                            .setImageResource(R.id.iv_state, R.mipmap.logistics_point_s2);
                    ;
                }
                if (item.getName() != null && !item.getName().isEmpty()) {
                    helper.setText(R.id.tv_name_desc, item.getName())
                            .setVisible(R.id.user_info, true);
                }
                if (item.getMobile() != null && !item.getMobile().isEmpty()) {
                    helper.setText(R.id.tv_phone_desc, item.getMobile())
                            .setVisible(R.id.user_info, true);
                }
            } else {
                if (item.getMerchantDesc() != null && !item.getMerchantDesc().isEmpty()) {
                    helper.setText(R.id.tv_state_desc, item.getMerchantDesc())
                            .setVisible(R.id.tv_state_desc, true);
                }
                helper.setImageResource(R.id.iv_state, R.mipmap.logistics_point_n2);
            }

            if (!StringUtil.isEmpty(item.getShowTransport())) {
                TextView tv_state_desc = helper.getView(R.id.tv_state_desc);
                TextViewURLSpan myURLSpan = new TextViewURLSpan();
                String firstStr = "骑手[ " + qsName + ",";
                String secondStr = qsPhone;
                String thirdStr = " ]";
                SpannableStringBuilder style = new SpannableStringBuilder(firstStr + secondStr + thirdStr);
                style.setSpan(myURLSpan, firstStr.length(), firstStr.length() + secondStr.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                tv_state_desc.setVisibility(View.VISIBLE);
                tv_state_desc.setText(style);
                tv_state_desc.setMovementMethod(LinkMovementMethod.getInstance());
            }

            helper.setText(R.id.tv_date_time, item.getCreateTime())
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
                    if (StringUtil.isEmpty(result.getDeliveryCompanyId())) {
                        platformDelivery = false;
                    } else {
                        platformDelivery = true;
                    }
                    getData(orderId, result.getDeliveryCompanyId());
                }, throwable -> {
                    hideLoading();

                    showToast(throwable.getMessage());
                });
    }
}