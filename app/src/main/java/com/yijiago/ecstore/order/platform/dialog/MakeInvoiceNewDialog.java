package com.yijiago.ecstore.order.platform.dialog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.event.InvoiceEvent;
import com.yijiago.ecstore.order.platform.activity.SearchInvoiceActivity;
import com.yijiago.ecstore.order.platform.bean.InvoiceVO;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.model.InvoiceVat;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.dialog.BaseDialog;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.HashMap;
import java.util.Map;

import androidx.annotation.NonNull;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * ClassName: MakeInvoiceNewDialog
 * Description: 发票弹框
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.groupbuy.dialog
 * @date 2021/6/27 10:33 PM
 */
public class MakeInvoiceNewDialog extends BaseDialog implements View.OnClickListener {
    private RadioGroup mMakeInvoiceTypeRG;

    //蒙层
    private TextView tvCoverCompanyName;
    private TextView tvCoverCompanyNo;
    private EditText mCompanyName;
    private EditText mCompanyNo;
    private RelativeLayout rlCompanyNo;

    private RadioGroup mMakeActionRG;
    private RadioButton rbCompany;
    private RadioButton rbInvoiceType;
    private RadioButton rbInvoiceContent;

    private InvoiceVO mInvoiceVO = new InvoiceVO();

    private SupportFragment mFragment;
    private CheckoutBean.OrderInvoice mOrderInvoice;

    public MakeInvoiceNewDialog(Context context, SupportFragment fragment, CheckoutBean.OrderInvoice orderInvoice) {
        super(context);
        this.mFragment = fragment;
        this.mOrderInvoice = orderInvoice;
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }

    @Override
    public void onConfigure(Window window, AppBaseContainer.LayoutParams contentViewLayoutParams) {
        //设置位置在屏幕底部
        window.setGravity(Gravity.BOTTOM);
        //设置弹入弹出动画
        window.setWindowAnimations(R.style.Theme_dialog_loading);
        //设置为全屏dialog
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
    }

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundColor(Color.TRANSPARENT);
        View view = LayoutInflater.from(mContext).inflate(R.layout.popup_make_invoice_new, parent, false);
        initViews(view);
        return view;
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }

    private void initViews(View view) {
        view.findViewById(R.id.iv_close).setOnClickListener(this);
        view.findViewById(R.id.btn_confirm).setOnClickListener(this);
        mMakeInvoiceTypeRG = view.findViewById(R.id.rg_choice_invoice_type);
        mMakeInvoiceTypeRG.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {
                switch (checkedId) {
                    case R.id.rb_personal:
                        //个人/事业单位
                        mCompanyName.setHint("请填写个人名称");
                        mCompanyName.setText("");
                        mCompanyNo.setText("");
                        rlCompanyNo.setVisibility(View.GONE);
                        tvCoverCompanyName.setVisibility(View.GONE);
                        tvCoverCompanyNo.setVisibility(View.GONE);
                        break;

                    case R.id.rb_company:
                        //企业
                        mCompanyName.setHint("请填写企业名称");
                        mCompanyName.setText("");
                        mCompanyNo.setText("");
                        rlCompanyNo.setVisibility(View.VISIBLE);
                        tvCoverCompanyName.setVisibility(View.VISIBLE);
                        tvCoverCompanyNo.setVisibility(View.VISIBLE);
                        break;

                    case R.id.rb_invoice_content:
                        //商品/服务明细

                        break;
                }
            }
        });
        tvCoverCompanyName = view.findViewById(R.id.tv_cover_company_name);
        tvCoverCompanyNo = view.findViewById(R.id.tv_cover_company_no);
        mCompanyName = view.findViewById(R.id.et_company_name);
        tvCoverCompanyName.setOnClickListener(this);
        tvCoverCompanyNo.setOnClickListener(this);
        mCompanyNo = view.findViewById(R.id.et_company_no);
        rlCompanyNo = view.findViewById(R.id.rl_company_no);
        rbCompany = view.findViewById(R.id.rb_company);
        rbInvoiceType = view.findViewById(R.id.rb_invoice_type);
        rbInvoiceContent = view.findViewById(R.id.rb_invoice_content);

        mMakeActionRG = view.findViewById(R.id.rg_invoice_content);
        mMakeActionRG.setOnCheckedChangeListener(checkedChangeListener);

        if (mOrderInvoice != null) {
            for (CheckoutBean.InvoiceContentBean invoiceContentBean : mOrderInvoice.getInvoiceContentList()) {
                mCompanyName.setText(invoiceContentBean.getUnitName());
                mCompanyNo.setText(invoiceContentBean.getTaxpayerIdentificationCode());
                rbInvoiceContent.setText(invoiceContentBean.getInvoiceContent());
            }
            //1:普票3：普票和增票
            int type = mOrderInvoice.getMerchantSupportInvoiceType();
            if (type == 3) {
                rbInvoiceType.setText("普通发票和增票发票");
            } else {
                rbInvoiceType.setText("普通发票");
            }
        }
        
        setDefaultView();
    }

    private void setDefaultView() {
        //企业
        mCompanyName.setHint("请填写企业名称");
        mCompanyName.setText("");
        mCompanyNo.setText("");
        rlCompanyNo.setVisibility(View.VISIBLE);
        tvCoverCompanyName.setVisibility(View.VISIBLE);
        tvCoverCompanyNo.setVisibility(View.VISIBLE);
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_close:
                dismiss();
                break;
            case R.id.btn_confirm:
                if (verifyMakeInvoiceInfo()) {
                    saveInvoiceData();
                }
                break;

            case R.id.tv_cover_company_name:
            case R.id.tv_cover_company_no:
                if (rbCompany.isChecked()) {
                    mFragment.startActivity(new Intent(mFragment.getActivity(), SearchInvoiceActivity.class));
                }
                break;
        }
    }

    RadioGroup.OnCheckedChangeListener checkedChangeListener = new RadioGroup.OnCheckedChangeListener() {
        @Override
        public void onCheckedChanged(RadioGroup radioGroup, int checkedId) {
            switch (checkedId) {
                case R.id.rb_personal:
                    //个人/事业单位
                    mCompanyName.setHint("请填写个人名称");
                    mCompanyName.setText("");
                    mCompanyNo.setText("");
                    rlCompanyNo.setVisibility(View.GONE);
                    tvCoverCompanyName.setVisibility(View.GONE);
                    tvCoverCompanyNo.setVisibility(View.GONE);
                    break;

                case R.id.rb_company:
                    //企业
                    mCompanyName.setHint("请填写企业名称");
                    mCompanyName.setText("");
                    mCompanyNo.setText("");
                    rlCompanyNo.setVisibility(View.VISIBLE);
                    tvCoverCompanyName.setVisibility(View.VISIBLE);
                    tvCoverCompanyNo.setVisibility(View.VISIBLE);
                    break;

                case R.id.rb_invoice_content:
                    //商品/服务明细

                    break;
            }
        }
    };

    /**
     * {"areaCode":"310115","invoiceMode":2,"invoiceTitleContent":"联盛易佳电子商务有限公司","invoiceTitleType":2,
     * "invoiceType":1,"isNeedDetails":1,"platformId":3,"taxpayerIdentificationCode":"91360403314613600C","companyId":2100001}
     */
    @SuppressLint("CheckResult")
    private void saveInvoiceData() {
        DialogUtil.showLoadingDialog(mFragment.getContext());
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("invoiceMode", 2);
        options.put("invoiceTitleContent", mCompanyName.getText().toString());
        int invoiceTitleType = 1;
        if (rbCompany.isChecked()) {
            invoiceTitleType = 2;
        }
        options.put("invoiceTitleType", invoiceTitleType);
        options.put("invoiceType", 1);
        options.put("isNeedDetails", 1);
        options.put("platformId", "3");
        options.put("taxpayerIdentificationCode", mCompanyNo.getText().toString());

        RetrofitClient.getInstance().getNewApiService()
                .saveInvoiceInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if (withConfirmClick != null) {
                        withConfirmClick.onCallBack();
                    }
                    dismiss();
                    DialogUtil.dismissLoadingDialog();
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }


    @Override
    public void dismiss() {
        super.dismiss();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    @Override
    public void show() {
        super.show();
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onInvoiceEvent(InvoiceEvent event) {
        if (event != null) {
            mCompanyName.setText(event.getCompanyName());
            mCompanyNo.setText(event.getCompanyNo());
        }
    }

    private boolean verifyMakeInvoiceInfo() {
        final boolean isMakeInvoice = mMakeActionRG.getCheckedRadioButtonId() == R.id.rb_invoice_content;
        final boolean isPersonal = mMakeInvoiceTypeRG.getCheckedRadioButtonId() == R.id.rb_personal;

        final String company = mCompanyName.getText().toString().trim();
        if (isMakeInvoice && isPersonal) {
            if (TextUtils.isEmpty(company)) {
                ToastUtil.alert(getContext(), "发票抬头不能为空");
                return false;
            }
        }

        final String companyNo = mCompanyNo.getText().toString().trim();
        if (rbCompany.isChecked()) {
            if (TextUtils.isEmpty(companyNo)) {
                ToastUtil.alert(getContext(), "发票税号不能为空");
                return false;
            }
        }

        final InvoiceVat invoiceVat = new InvoiceVat();
        if (!isMakeInvoice) {
            mInvoiceVO.setInvoice_type(InvoiceVat.TYPE_NOTUSE);
        } else if (isPersonal) {
            mInvoiceVO.setInvoice_title(InvoiceVat.TITLE_INDIVIDUAL);
            mInvoiceVO.setInvoice_type(InvoiceVat.TYPE_NORAML);
            invoiceVat.setTitle(InvoiceVat.TITLE_INDIVIDUAL);
        } else {
            mInvoiceVO.setInvoice_title(InvoiceVat.TITLE_UNIT);
            mInvoiceVO.setInvoice_type(InvoiceVat.TYPE_NORAML);
            invoiceVat.setTitle(InvoiceVat.TITLE_UNIT);
            invoiceVat.setContent(company);
        }
        mInvoiceVO.setInvoice_content(company);
        mInvoiceVO.setInvoice_vat(invoiceVat);
        return true;
    }

    private WithConfirmClick withConfirmClick;

    public MakeInvoiceNewDialog setWithConfirmClick(WithConfirmClick listener) {
        this.withConfirmClick = listener;
        return this;
    }

    public interface WithConfirmClick {
        void onCallBack();
    }

    public InvoiceVO getInvoice() {
        return mInvoiceVO;
    }

}
