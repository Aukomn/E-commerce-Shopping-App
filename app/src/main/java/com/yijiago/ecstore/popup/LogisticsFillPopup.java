package com.yijiago.ecstore.popup;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.event.OrderEvent;
import com.yijiago.ecstore.order.aftersales.bean.FillLogisticsBean;
import com.yijiago.ecstore.qrcode.QRCodeScanActivity;
import com.yijiago.ecstore.qrcode.QRCodeUtils;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * 物流轨迹信息
 */
public class LogisticsFillPopup extends Activity {

    TextView select_wuliu;
    EditText input_danhao;
//    EditText input_phone;
    Button submit;
    RecyclerView rv_express_list;

    long merchantId;
    String returnCode;
    LogisticsAdapter logisticsAdapter;
    Context mContext;
    ImageView iv_scan;

    //当前选中的快递信息
    FillLogisticsBean fillLogisticsItem;
    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.iv_close:
                    finish();
                    break;
            }
        }
    };


    @Override
    protected void onResume() {
        super.onResume();
        if (!TextUtils.isEmpty(QRCodeUtils.qrcode)) {
            input_danhao.setText(QRCodeUtils.qrcode);
        }

    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        this.requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.popup_logistics_fill);
        mContext = this;

        returnCode = getIntent().getStringExtra("returnCode");
        merchantId = getIntent().getLongExtra("merchantId", 0L);
        initViews();
    }


    //    public LogisticsFillPopup(Context context, BaseFragment mFragment, String returnCode, long merchantId) {
//        super(context);
//        setPopupGravity(Gravity.BOTTOM);
//        this.merchantId = merchantId;
//        this.returnCode = returnCode;
//        this.mFragment = mFragment;
//        this.mContext = context;
//
//        initViews();
//    }

//    @Override
//    public View onCreateContentView() {
//        return createPopupById(R.layout.popup_logistics_fill);
//    }
//
//    @Override
//    protected Animation onCreateShowAnimation() {
//        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
//    }
//
//    @Override
//    protected Animation onCreateDismissAnimation() {
//        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
//    }

    private void initViews() {
        select_wuliu = findViewById(R.id.select_wuliu);
        iv_scan = findViewById(R.id.iv_scan);
        input_danhao = findViewById(R.id.input_danhao);
//        input_phone = findViewById(R.id.input_phone);
        submit = findViewById(R.id.submit);
        findViewById(R.id.iv_close).setOnClickListener(onClickListener);
        rv_express_list = findViewById(R.id.rv_express_list);
        logisticsAdapter = new LogisticsAdapter(null);
        logisticsAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.ly_item:
                    rv_express_list.setVisibility(View.GONE);
                    final FillLogisticsBean item = logisticsAdapter.getItem(position);
                    fillLogisticsItem = item;
                    select_wuliu.setText(item.getDeliveryCompanyName());
                    break;
            }
        });
        rv_express_list.setAdapter(logisticsAdapter);
        select_wuliu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getExpressList();
                rv_express_list.setVisibility(View.VISIBLE);
            }
        });
        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitExpressInfo();
            }
        });
        select_wuliu.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                changeStates();
            }
        });
        input_danhao.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                input_danhao.setFocusable(true);
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                changeStates();
            }
        });
//        input_phone.addTextChangedListener(new TextWatcher() {
//
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//                input_danhao.setFocusable(true);
//            }
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
//
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {
//                changeStates();
//            }
//        });


        iv_scan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LogisticsFillPopup.this, QRCodeScanActivity.class);
                startActivity(intent);
//                start(QRCodeScanFragment.newInstance(QRCodeScanFragment.TYPE_UNKNOWN));
            }
        });

    }

    public void changeStates() {
        submit.setEnabled(!StringUtil.isEmpty(select_wuliu.getText()) && !StringUtil.isEmpty(input_danhao.getText()));
    }

    private void submitExpressInfo() {
        DialogUtil.showLoadingDialog(mContext);
        Map<String, Object> options = new HashMap<>();
        options.put("courierNumber", input_danhao.getText().toString());
        options.put("returnCode", returnCode);
        options.put("deliveryCompanyName", fillLogisticsItem.getDeliveryCompanyName());
        options.put("deliveryCompanyId", fillLogisticsItem.getId());
        options.put("takeGoodsMobile", "");

        RetrofitClient.getInstance().getNewApiService()
                .submitEditLogistics(options)
                //.map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    if (result.isSuccessful()) {
                        ToastUtil.alert(this, "填写成功");
                    }
                    //发EventBus刷新售后列表
                    EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA));
                    finish();
                    QRCodeUtils.qrcode = "";

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    ToastUtil.alert(this, throwable.getMessage());
                });
    }


    private void getExpressList() {
        DialogUtil.showLoadingDialog(mContext);
        Map<String, Object> filters = new HashMap<>();
        filters.put("isAvailable", "1");
        filters.put("merchantId", merchantId);
        Map<String, Object> options = new HashMap<>();
        options.put("filters", filters);

        RetrofitClient.getInstance().getNewApiService()
                .getMerchantExpressConfig(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    logisticsAdapter.setNewData(result);

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                });
    }

    class LogisticsAdapter extends BaseQuickAdapter<FillLogisticsBean, BaseViewHolderExt> {

        public LogisticsAdapter(@Nullable List<FillLogisticsBean> data) {
            super(R.layout.popup_logistics_fill_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, FillLogisticsBean item) {

            helper.setText(R.id.title, item.getDeliveryCompanyName())
                    .addOnClickListener(R.id.ly_item);
        }
    }


}
