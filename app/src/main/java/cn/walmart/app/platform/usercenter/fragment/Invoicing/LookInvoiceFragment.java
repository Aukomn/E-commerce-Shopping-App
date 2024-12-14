package cn.walmart.app.platform.usercenter.fragment.Invoicing;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.gyf.immersionbar.ImmersionBar;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.platform.usercenter.bean.LookInvoiceData;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.StateButton;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link LookInvoiceFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class LookInvoiceFragment extends BaseFragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;
    @BindView(R.id.tv_invoiceStuta)
    TextView tv_invoiceStuta;
    @BindView(R.id.tv_invoiceType)
    TextView tv_invoiceType;
    @BindView(R.id.tv_FKFText)
    TextView tv_FKFText;
    @BindView(R.id.tv_SKFText)
    TextView tv_SKFText;
    @BindView(R.id.tv_InvoiceMoney)
    TextView tv_InvoiceMoney;
    @BindView(R.id.tv_ShengQTime)
    TextView tv_ShengQTime;
    @BindView(R.id.tv_PhoneNum)
    TextView tv_PhoneNum;
    @BindView(R.id.tv_email)
    TextView tv_email;
    @BindView(R.id.commit_btn)
    StateButton commit_btn;

    public static LookInvoiceFragment newInstance(String param1, String param2) {
        LookInvoiceFragment fragment = new LookInvoiceFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_look_invoice;
    }
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f5f5f5)
                .init();
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }
    public void onLazyInitView(@Nullable Bundle savedInstanceState){
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        initView();
        getInvoiceData();
    }

    private void initView() {
    }
    @OnClick({R.id.iv_goback,R.id.commit_btn})
    public void OnEvenView(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.commit_btn:
                start(LookInvoicingFragment.newInstance(imageUrl+"", ""));
                break;
        }
    }
    private void getInvoiceData(){
        Map<String, Object> option = new HashMap<>();
        option.put("orderCode",mParam1);
        RetrofitClient.getInstance().getNewApiService()
                .requestLookInvoiceNew(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    if(result.success){
                        Log.d("=====发票==","=="+result.data.pdfUrl);
                        bindDataView(result);
                    } else {
                        showToast(result.message);
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }
    private String imageUrl;
    private void bindDataView(LookInvoiceData result){
        LookInvoiceData.DataDTO dataDTO=result.data;
        imageUrl=dataDTO.pdfUrl;
        switch (dataDTO.invoiceStatus){//发票状态:0开票中,1成功,2有售后,3红冲,4失败, 5待开票,6红冲成功
            case 0:
                tv_invoiceStuta.setText("开票中");
                break;
            case 1:
                tv_invoiceStuta.setText("已开票");
                commit_btn.setVisibility(View.VISIBLE);
                break;
            case 2:
                tv_invoiceStuta.setText("有售后");
                break;
            case 3:
                tv_invoiceStuta.setText("红冲");
                break;
            case 4:
                tv_invoiceStuta.setText("开票失败");
                break;
            case 5:
                tv_invoiceStuta.setText("待开票");
                break;
            case 6:
                tv_invoiceStuta.setText("红冲成功");
                break;
        }
        if(dataDTO.invoiceType==1){
            tv_invoiceType.setText("电子普通发票");
        }
        tv_FKFText.setText(""+dataDTO.invoiceTitleContent);
        tv_SKFText.setText("沃尔玛");
        tv_InvoiceMoney.setText("￥"+dataDTO.invoiceValue);
        tv_ShengQTime.setText(""+dataDTO.createTime);
        tv_PhoneNum.setText(""+dataDTO.goodReceiverMobile);
        tv_email.setText(""+dataDTO.goodReceiverMail);
    }

}