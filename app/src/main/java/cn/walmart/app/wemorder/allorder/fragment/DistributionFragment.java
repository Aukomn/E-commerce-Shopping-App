package cn.walmart.app.wemorder.allorder.fragment;

import static cn.walmart.app.wemutil.PermissionsUtils.PERMISSION_CALL_PHONE;

import android.Manifest;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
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
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.AMapException;
import com.amap.api.maps2d.model.LatLng;
import com.amap.api.maps2d.model.LatLngBounds;
import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.wemorder.orderbean.DeliveryPSListtBean;
import cn.walmart.app.wemorder.orderbean.LogisticInfoDataBean;
import cn.walmart.app.wemorder.orderbean.TransportDataBean;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.GlideUtils;
import cn.walmart.app.wemutil.PermissionsUtils;
import cn.walmart.app.wemwidget.adapter.BaseRVAdapter;
import cn.walmart.app.wemwidget.adapter.holder.BaseViewHolder;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import pub.devrel.easypermissions.EasyPermissions;

/**
 * 配送详情
 */
public class DistributionFragment extends BaseFragment implements EasyPermissions.PermissionCallbacks {

    @BindView(R.id.rv_logistics_track)
    RecyclerView rv_logistics_track;

    private String orderId;
    //骑手电话
    private String qsPhone;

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
    @BindView(R.id.tv_title)
    TextView tv_title;
    private final List<DeliveryPSListtBean.DataDTO.LogisticsStatusLogsDTO> logisticsStatusLogsDTOS=new ArrayList<>();
    private TransportDataBean resultData;
    private String extField1;

    public static DistributionFragment newInstance(String orderId,String extField1) {
        DistributionFragment fragment = new DistributionFragment();
        fragment.orderId = orderId;
        fragment.extField1=extField1;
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
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f7f7)
                .init();
    }
    @OnClick({R.id.iv_goback,R.id.tv_order_code_copy})
    void onClick(View view) {
        switch (view.getId()) {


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

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_order_map;
    }
    private  BaseRVAdapter baseRVAdapter;
    private final List<LogisticInfoDataBean.DataDTO.DetailVOListDTO> detailVOListDTOS=new ArrayList<>();
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if(!TextUtils.isEmpty(extField1)&&extField1.equals("3")){//全城配
            tv_title.setText("物流详情");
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
                        holder.setImageResource(R.id.iv_state, R.mipmap.logistics_point_s2);
                        holder.getImageView(R.id.iv_state).setColorFilter(Color.parseColor("#0787F3"));

                    }else {
                        user_info.setVisibility(View.GONE);
                        holder.getView(R.id.view_lineLeft).setVisibility(View.VISIBLE);
                        holder.setImageResource(R.id.iv_state, R.mipmap.logistics_point_n2);
                        holder.getImageView(R.id.iv_state).setColorFilter(Color.parseColor("#C9CDCF"));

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
            tv_title.setText("配送详情");
            ll_kuaidiGS.setVisibility(View.GONE);
            baseRVAdapter=new BaseRVAdapter(getActivity(),detailVOListDTOS) {
                @Override
                public int getLayoutId(int viewType) {
                    return R.layout.home_logistics_track_list_item;
                }

                @Override
                public void onBind(BaseViewHolder holder, int position) {
                    RelativeLayout user_info=holder.getView(R.id.user_info);
                    TextView tv_name_phone_desc=holder.getTextView(R.id.tv_name_phone_desc);
                    if(position==0){
                        holder.setImageResource(R.id.iv_state, R.mipmap.logistics_point_s2);
                        holder.getImageView(R.id.iv_state).setColorFilter(Color.parseColor("#0787F3"));
                        holder.getView(R.id.view_lineLeft).setVisibility(View.INVISIBLE);
                        if(detailVOListDTOS!=null&&!TextUtils.isEmpty(resultData.data.courierName)){
                            if(!TextUtils.isEmpty(resultData.data.courierName)){
                                user_info.setVisibility(View.VISIBLE);
                                tv_name_phone_desc.setText(resultData.data.courierName);
                            }else {
                                user_info.setVisibility(View.GONE);
                            }
                        }else {
                            user_info.setVisibility(View.GONE);
                        }
                    }else {
                        holder.setImageResource(R.id.iv_state, R.mipmap.logistics_point_n2);
                        holder.getImageView(R.id.iv_state).setColorFilter(Color.parseColor("#C9CDCF"));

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
        rv_logistics_track.setAdapter(baseRVAdapter);


    }

    private void ordergetLogisticInfo() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode",orderId);
        Log.d("==极速达===","===333==="+orderId);
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .ordergetLogisticInfo(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    Log.d("==极速达===","444=="+result.data.deliveryCompanyName);
                    if (result != null && result.code.equals("0")) {
                        detailVOListDTOS.clear();
                        detailVOListDTOS.addAll(result.data.detailVOList);
                        baseRVAdapter.notifyDataSetChanged();

                    }
                }, throwable -> {

                    hideLoading();
                });

    }

    private void getetLogisticInfoType() {
        HashMap<String, Object> map = new HashMap<>();
        map.put("orderCode", orderId);

        RetrofitClient.getInstance()
                .getNewApiService()
                .transportGetType(map)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    Log.d("====骑手信息==",result.code+"=="+result.data.courierName);
                    if (result != null && result.code.equals("0")) {
                        resultData=result;
                        qsPhone=result.data.courierPhone;
                        Log.d("====骑手信息=2222=",result.code+"=="+result.data.courierName);
                        ordergetLogisticInfo();
                    }
                }, throwable -> {
                    hideLoading();
                });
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
                    Log.d("====物流信息==",""+result);
                    if (result != null && result.code.equals("0")) {
                        Glide.with(getActivity())
                                .load(result.data.deliveryLogoUrl)
                                .apply(GlideUtils.circleCrop(8))
                                .into(iv_logoKDGS);
                        _tv_kuaidiGS.setText("快递公司："+result.data.orderInfoDelivery.deliverySheetCompanyName);
                        tv_order_code.setText("物流单号："+result.data.orderInfoDelivery.deliveryId);
                        tv_order_code_copy.setText(" 复制");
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
                    PermissionsUtils.getInstance(DistributionFragment.this, new PermissionsUtils.OnPermissionListener() {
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