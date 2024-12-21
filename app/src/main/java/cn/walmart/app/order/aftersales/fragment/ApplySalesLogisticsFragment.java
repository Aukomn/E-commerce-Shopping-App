package cn.walmart.app.order.aftersales.fragment;


import android.Manifest;
import android.content.ClipData;
import android.content.Context;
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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.AMap;
import com.amap.api.maps2d.AMapException;
import com.amap.api.maps2d.CameraUpdateFactory;
import com.amap.api.maps2d.MapView;
import com.amap.api.maps2d.model.LatLng;
import com.amap.api.maps2d.model.LatLngBounds;
import com.amap.api.maps2d.model.Marker;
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

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.baseadapter.BaseRVAdapter;
import cn.walmart.app.baseadapter.BaseViewHolder;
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
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.ResponseBody;

/**
 * 配送详情
 */
public class ApplySalesLogisticsFragment extends BaseFragment {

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
                    showToast("复制成功");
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





}