package com.yijiago.ecstore.order.platform.fragment;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.address.fragment.MapFragment;
import com.yijiago.ecstore.address.model.PoiInfo;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.order.platform.bean.OnSiteInfoBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;

import butterknife.BindView;
import butterknife.OnClick;
import butterknife.OnTextChanged;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

public class HomeVisitDetails extends BaseFragment {

    public static final String EXTRA_RETURN_ID = "returnId";
    String returnId;

    @BindView(R.id.tv_submit_time)
    TextView tv_submit_time;

    @BindView(R.id.tv_consignee)
    TextView tv_consignee;

    @BindView(R.id.tv_mobile)
    TextView tv_mobile;

    @BindView(R.id.tv_distribute_address)
    TextView tv_distribute_address;

    @BindView(R.id.tv_company)
    TextView tv_company;

    @BindView(R.id.tv_company_mobile)
    TextView tv_company_mobile;

    @BindView(R.id.tv_company_address)
    TextView tv_company_address;

    @BindView(R.id.tv_express_delivery)
    TextView tv_express_delivery;

    @BindView(R.id.tv_time)
    TextView tv_time;

    @BindView(R.id.tv_money_way)
    TextView tv_money_way;

    @BindView(R.id.tv_item_information)
    TextView tv_item_information;

    @BindView(R.id.tv_status)
    TextView tv_status;

    public static SupportFragment newInstance(String returnId) {
        HomeVisitDetails fragment = new HomeVisitDetails();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_RETURN_ID, returnId);
        fragment.setArguments(bundle);
        return fragment;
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

    @Override
    protected int getLayoutId() {
        return R.layout.on_site_info;
    }

    @OnClick({R.id.iv_goback, R.id.save_btn})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.save_btn:
                start(ReasonCancellation.newInstance(taskId, orderId, id, returnCode));
                break;
            default:
                break;
        }

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            returnId = getArguments().getString(EXTRA_RETURN_ID, "");
        }

        kd100OrderGet();
    }

    private void kd100OrderGet() {
        RetrofitClient.getInstance().getNewApiService()
                .kd100OrderGet(returnId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(dataBean -> {
                    if(dataBean != null && dataBean.getData() != null){
                        bindData(dataBean.getData());
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

    String taskId;
    String orderId;
    int id;
    String returnCode;
    private void bindData(OnSiteInfoBean.Data data) {
        taskId = data.getTaskId();
        orderId = data.getOrderId();
        id = data.getId();
        returnCode = data.getReturnCode();

        tv_submit_time.setText("提交时间："+data.getCreateTime());
        tv_consignee.setText(data.getSendName());
        tv_mobile.setText(data.getSendMobile());
        tv_distribute_address.setText(data.getSendAddress());
        tv_company.setText(data.getReceiveName());
        tv_company_mobile.setText(data.getReceiveMobile());
        tv_company_address.setText(data.getReceiveAddress());
        tv_express_delivery.setText(!StringUtil.isEmpty(data.getCompanyName()) ? data.getCompanyName() : "");
        tv_time.setText(!StringUtil.isEmpty(data.getPickupTime()) ? data.getPickupTime() : "");
        tv_item_information.setText(!StringUtil.isEmpty(data.getCargo()) ? data.getCargo() : "");
        tv_money_way.setText(!StringUtil.isEmpty(data.getPayment()) ? data.getPayment() : "");
        tv_status.setText(!StringUtil.isEmpty(data.getStatusStr()) ? data.getStatusStr() : "");

    }

}
