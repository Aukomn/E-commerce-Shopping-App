package cn.walmart.app.platform.usercenter.fragment.Invoicing;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.event.OrderButtonEvent;
import cn.walmart.app.event.OrderEvent;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.listener.OnSimpleTextWatcher;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link InvoicingNewFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class InvoicingNewFragment extends BaseFragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;
    @BindView(R.id.tv_personal)
    TextView tv_personal;
    @BindView(R.id.tv_enterprise_unit)
    TextView tv_enterprise_unit;
    @BindView(R.id.ll_enterpriseView)
    LinearLayout ll_enterpriseView;
    @BindView(R.id.ll_personalView)
    LinearLayout ll_personalView;
    @BindView(R.id.et_SPRenName)
    EditText et_SPRenName;
    @BindView(R.id.et_SPREmail)
    EditText et_SPREmail;
    @BindView(R.id.et_QYName)
    EditText et_QYName;
    @BindView(R.id.et_NSRSbiehao)
    EditText et_NSRSbiehao;
    @BindView(R.id.SPREmail2)
    EditText SPREmail2;
    @BindView(R.id.commit_btn)
    TextView commit_btn;
    @BindView(R.id.et_SPRenphone)
    EditText et_SPRenphone;
    @BindView(R.id.et_SPRenphoneQY)
    EditText et_SPRenphoneQY;
    @BindView(R.id.et_danweidz)
    EditText et_danweidz;
    @BindView(R.id.et_danweiDH)
    EditText et_danweiDH;
    @BindView(R.id.et_yinhang)
    EditText et_yinhang;
    @BindView(R.id.et_yinhangZH)
    EditText et_yinhangZH;
    private int invoiceTitleType=1;

    public static InvoicingNewFragment newInstance(String param1, String param2) {
        InvoicingNewFragment fragment = new InvoicingNewFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f5f5f5)
                .init();
    }
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_invoicing_new;
    }


    public void onLazyInitView(@Nullable Bundle savedInstanceState){
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        initView();
    }

    private void initView(){
        tv_personal.setSelected(true);
        tv_enterprise_unit.setSelected(false);
        ll_personalView.setVisibility(View.VISIBLE);
        ll_enterpriseView.setVisibility(View.GONE);
        OnSimpleTextWatcher onSimpleTextWatcher=  new OnSimpleTextWatcher(){
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                if (TextUtils.isEmpty(et_SPRenName.getText().toString()) || TextUtils.isEmpty(et_SPRenphone.getText().toString()) || TextUtils.isEmpty(et_SPREmail.getText().toString())) {
                    commit_btn.setEnabled(false);
                    commit_btn.setAlpha(0.4f);
                    return;
                }
                commit_btn.setEnabled(true);
                commit_btn.setAlpha(1);


            }
        };
        et_SPRenName.addTextChangedListener(onSimpleTextWatcher);
        et_SPRenphone.addTextChangedListener(onSimpleTextWatcher);
        et_SPREmail.addTextChangedListener(onSimpleTextWatcher);

        OnSimpleTextWatcher onSimpleTextWatcher1= new OnSimpleTextWatcher(){
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                if (TextUtils.isEmpty(et_QYName.getText().toString())||TextUtils.isEmpty(et_SPRenphoneQY.getText().toString()) || TextUtils.isEmpty(et_NSRSbiehao.getText().toString()) || TextUtils.isEmpty(SPREmail2.getText().toString())) {
                    commit_btn.setEnabled(false);
                    commit_btn.setAlpha(0.4f);
                    return;
                }
                commit_btn.setEnabled(true);
                commit_btn.setAlpha(1);


            }
        };
        et_QYName.addTextChangedListener(onSimpleTextWatcher1);
        et_NSRSbiehao.addTextChangedListener(onSimpleTextWatcher1);
        SPREmail2.addTextChangedListener(onSimpleTextWatcher1);
        et_SPRenphoneQY.addTextChangedListener(onSimpleTextWatcher1);
    }
    @OnClick({R.id.iv_goback,R.id.tv_personal,R.id.tv_enterprise_unit,R.id.commit_btn})
    public void OnEvenView(View view){
        switch (view.getId()){
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_personal:
                invoiceTitleType=1;
                tv_personal.setSelected(true);
                tv_enterprise_unit.setSelected(false);
                commit_btn.setEnabled(false);
                commit_btn.setAlpha(0.4f);

                ll_personalView.setVisibility(View.VISIBLE);
                ll_enterpriseView.setVisibility(View.GONE);
                break;
            case R.id.tv_enterprise_unit:
                invoiceTitleType=2;
                tv_personal.setSelected(false);
                tv_enterprise_unit.setSelected(true);
                commit_btn.setEnabled(false);
                commit_btn.setAlpha(0.4f);
                ll_personalView.setVisibility(View.GONE);
                ll_enterpriseView.setVisibility(View.VISIBLE);
                break;
            case R.id.commit_btn:
                if(invoiceTitleType==1){
                    if(TextUtils.isEmpty( et_SPRenName.getText().toString())){
                        showToast("请输入收票人姓名");
                        return;
                    }
                    if(TextUtils.isEmpty( et_SPRenphone.getText().toString())){
                        showToast("请输入收票人手机");
                        return;
                    }
                    if (TextUtils.isEmpty(et_SPREmail.getText().toString()) || !StringUtil.isEmail(et_SPREmail.getText().toString())) {
                        showToast("收票人邮箱格式不正确");
                        return;
                    }


                }else {
                    if(TextUtils.isEmpty( et_QYName.getText().toString())){
                        showToast("请输入企业名称");
                        return;
                    }
                    if(TextUtils.isEmpty( et_NSRSbiehao.getText().toString())){
                        showToast("请输入税号");
                        return;
                    }
                    if(TextUtils.isEmpty( et_SPRenphoneQY.getText().toString())){
                        showToast("请输入收票人手机");
                        return;
                    }

                    if (TextUtils.isEmpty(SPREmail2.getText().toString()) || !StringUtil.isEmail(SPREmail2.getText().toString())) {
                        showToast("收票人邮箱格式不正确");
                        return;
                    }
                }
                if(mParam2.equals("1")){//申请开票
                    cimmitOpen();
                }else {//再次开票
                    cimmitTwoOpen();
                }
                break;
        }
    }
    private void cimmitOpen(){
        Map<String, Object> option = new HashMap<>();
        option.put("orderCode",mParam1);
        option.put("invoiceType","1");
        option.put("invoiceTitleType",invoiceTitleType);
        if(invoiceTitleType==1){
            option.put("invoiceTitleContent", et_SPRenName.getText().toString());
            option.put("email", et_SPREmail.getText().toString());
            option.put("phone", et_SPRenphone.getText().toString());

        }else {
            option.put("invoiceTitleContent", et_QYName.getText().toString());
            option.put("taxpayerIdentificationCode", et_NSRSbiehao.getText().toString());
            option.put("email", SPREmail2.getText().toString());
            option.put("registerAddress", et_danweidz.getText().toString());
            option.put("registerPhone", et_danweiDH.getText().toString());
            option.put("bankDeposit", et_yinhang.getText().toString());
            option.put("bankAccount", et_yinhangZH.getText().toString());
            option.put("phone", et_SPRenphoneQY.getText().toString());


        }
        Log.d("===开发票==","=="+option.toString());
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .requestBillingApplyNew(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    if(result.isSuccessful()){
                        showToast("申请成功");
                        pop();
                        updataEvent();
                    } else {
                        showToast(result.getMessage());
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }
    private void updataEvent(){
        EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA, mParam1));
        EventBus.getDefault().post(new OrderButtonEvent(true));

    }
    private void cimmitTwoOpen(){
        Map<String, Object> option = new HashMap<>();
        option.put("orderCode",mParam1);
        option.put("invoiceType","1");
        option.put("invoiceTitleType",invoiceTitleType);
        if(invoiceTitleType==1){
            option.put("invoiceTitleContent", et_SPRenName.getText().toString());
            option.put("email", et_SPREmail.getText().toString());
            option.put("phone", et_SPRenphone.getText().toString());

        }else {
            option.put("invoiceTitleContent", et_QYName.getText().toString());
            option.put("taxpayerIdentificationCode", et_NSRSbiehao.getText().toString());
            option.put("email", SPREmail2.getText().toString());
            option.put("registerAddress", et_danweidz.getText().toString());
            option.put("registerPhone", et_danweiDH.getText().toString());
            option.put("bankDeposit", et_yinhang.getText().toString());
            option.put("bankAccount", et_yinhangZH.getText().toString());
            option.put("phone", et_SPRenphoneQY.getText().toString());

        }
        Log.d("===再次开发票==","=="+option.toString());

        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .requestInvoiceReopenNew(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    if(result.isSuccessful()){
                        showToast("开票成功");
                        pop();
                        updataEvent();
                    } else {
                        showToast(result.getMessage());
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

}