package com.yijiago.ecstore.platform.usercenter.fragment.Invoicing;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.AbsoluteSizeSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.usercenter.bean.CompanyListBean;
import com.yijiago.ecstore.platform.usercenter.bean.InvoicingListBean;
import com.yijiago.ecstore.popup.CompanyQueryPopup;
import com.yijiago.ecstore.popup.InvoicingResetPopup;
import com.yijiago.ecstore.popup.ShopListPopup;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.EditTextDoubleNumWatchUtil;
import com.yijiago.ecstore.utils.EmojiInputFilter;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.StateButton;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import butterknife.OnTextChanged;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @description : 发票申请
 */
public class InvoicingApplicationFragment extends BaseFragment {

    @BindView(R.id.tv_max_amount)
    TextView tv_max_amount;

    //企业
    @BindView(R.id.tv_enterprise_unit)
    TextView tv_enterprise_unit;
    //个人
    @BindView(R.id.tv_personal)
    TextView tv_personal;

    //邮箱
    @BindView(R.id.tv_mailbox)
    TextView tv_mailbox;
    //短信
    @BindView(R.id.tv_message)
    TextView tv_message;

    @BindView(R.id.ll_personal)
    LinearLayout ll_personal;

    @BindView(R.id.ll_enterprise)
    LinearLayout ll_enterprise;

    @BindView(R.id.ll_mailbox)
    LinearLayout ll_mailbox;

    @BindView(R.id.ll_phone)
    LinearLayout ll_phone;

    @BindView(R.id.et_amount)
    EditText et_amount;

    @BindView(R.id.et_invoice_header)
    EditText et_invoice_header;

    @BindView(R.id.et_buyer_tel)
    EditText et_buyer_tel;

    @BindView(R.id.et_company)
    EditText et_company;

    @BindView(R.id.et_notes)
    EditText et_notes;

    @BindView(R.id.et_address)
    EditText et_address;

    @BindView(R.id.et_duty_paragraph)
    EditText et_duty_paragraph;

    @BindView(R.id.et_mailbox)
    EditText et_mailbox;

    @BindView(R.id.et_phone)
    EditText et_phone;

    @BindView(R.id.et_bank_of_deposit)
    EditText et_bank_of_deposit;

    @BindView(R.id.ll_expand)
    LinearLayout ll_expand;

    @BindView(R.id.commit_btn)
    StateButton commit_btn;

    @BindView(R.id.rv_keyword_vague)
    RecyclerView rv_keyword_vague;

    ShopItemAdapter shopAdapter;

    private double maxAmount;
    private boolean isPersonal;
    private boolean isMailbox;
    private boolean listenForChanges = false;
    private boolean isOpen = false;

    public static InvoicingApplicationFragment getInstance(double maxAmount) {
        InvoicingApplicationFragment fragment = new InvoicingApplicationFragment();
        Bundle bundle = new Bundle();
        bundle.putDouble("amount", maxAmount);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.invoicing_invoicing_appl;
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

    @OnClick({R.id.iv_goback, R.id.tv_enterprise_unit, R.id.tv_personal,
            R.id.tv_mailbox, R.id.tv_message, R.id.commit_btn, R.id.rl_more})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_enterprise_unit: {
                if (!tv_enterprise_unit.isSelected()) {
                    tv_enterprise_unit.setSelected(true);
                    tv_personal.setSelected(false);
                    ll_enterprise.setVisibility(View.VISIBLE);
                    ll_personal.setVisibility(View.GONE);
                    isPersonal = false;
                    verifyInput();
                }
            }
            break;
            case R.id.tv_personal: {
                if (!tv_personal.isSelected()) {
                    tv_personal.setSelected(true);
                    tv_enterprise_unit.setSelected(false);
                    ll_enterprise.setVisibility(View.GONE);
                    ll_personal.setVisibility(View.VISIBLE);
                    isPersonal = true;
                    verifyInput();
                }
            }
            break;
            case R.id.tv_mailbox: {
                if (!tv_mailbox.isSelected()) {
                    tv_mailbox.setSelected(true);
                    tv_message.setSelected(false);
                    ll_mailbox.setVisibility(View.VISIBLE);
                    ll_phone.setVisibility(View.GONE);
                    isMailbox = true;
                    verifyInput();
                }
            }
            break;
            case R.id.tv_message: {
                if (!tv_message.isSelected()) {
                    tv_message.setSelected(true);
                    tv_mailbox.setSelected(false);
                    ll_mailbox.setVisibility(View.GONE);
                    ll_phone.setVisibility(View.VISIBLE);
                    isMailbox = false;
                    verifyInput();
                }
            }
            break;
            case R.id.commit_btn:
                commitInfo();
                break;
            case R.id.rl_more:
                isOpen = !isOpen;
                defaultOpen();
                break;
        }
    }

    @OnTextChanged({R.id.et_amount, R.id.et_invoice_header, R.id.et_company,
            R.id.et_duty_paragraph, R.id.et_mailbox, R.id.et_phone})
    void onNameTextChanged(CharSequence s, int start, int before, int count) {
        verifyInput();
    }

    /**
     * 申请按钮状态
     */
    private void verifyInput() {
        final String amount = et_amount.getText().toString();
        final String invoice_header = et_invoice_header.getText().toString();
        final String company_name = et_company.getText().toString();
        final String duty_paragraph = et_duty_paragraph.getText().toString();
        final String mailbox = et_mailbox.getText().toString();
        final String phone = et_phone.getText().toString();

        if (TextUtils.isEmpty(amount) || Double.parseDouble(amount) > maxAmount) {
            commit_btn.setEnabled(false);
            if(!TextUtils.isEmpty(amount) && Double.parseDouble(amount) > maxAmount){
                showToast("开票金额输入有误");
            }
            return;
        }

        if (TextUtils.isEmpty(invoice_header) && isPersonal) {
            commit_btn.setEnabled(false);
            return;
        }

        if (TextUtils.isEmpty(company_name) && !isPersonal) {
            commit_btn.setEnabled(false);
            return;
        }

        if (TextUtils.isEmpty(duty_paragraph) && !isPersonal) {
            commit_btn.setEnabled(false);
            return;
        }

        if (TextUtils.isEmpty(mailbox) && isMailbox) {
            commit_btn.setEnabled(false);
            return;
        }

        if (TextUtils.isEmpty(phone) && !isMailbox) {
            commit_btn.setEnabled(false);
            return;
        }

        commit_btn.setEnabled(true);
    }

    private void defaultSelect(){
        tv_enterprise_unit.setSelected(true);
        tv_personal.setSelected(false);
        ll_enterprise.setVisibility(View.VISIBLE);
        ll_personal.setVisibility(View.GONE);
        isPersonal = false;

        tv_mailbox.setSelected(true);
        tv_message.setSelected(false);
        ll_mailbox.setVisibility(View.VISIBLE);
        ll_phone.setVisibility(View.GONE);
        isMailbox = true;
    }

    private void defaultOpen(){
        if(isOpen){
            ll_expand.setVisibility(View.VISIBLE);
        }else {
            ll_expand.setVisibility(View.GONE);
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        maxAmount = getArguments().getDouble("amount");
        tv_max_amount.setText(PriceUtils.zHuan2(maxAmount));
        defaultSelect();
        defaultOpen();

        et_company.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (listenForChanges) {
                    listenForChanges = false;
                    return;
                }
                queryCompany(s.toString());
            }
        });

        et_invoice_header.setFilters(new InputFilter[]{new EmojiInputFilter(50)});
        et_company.setFilters(new InputFilter[]{new EmojiInputFilter(100)});
        et_duty_paragraph.setFilters(new InputFilter[]{new EmojiInputFilter(20)});
        et_address.setFilters(new InputFilter[]{new EmojiInputFilter(80)});
        et_bank_of_deposit.setFilters(new InputFilter[]{new EmojiInputFilter(100)});
        EditTextDoubleNumWatchUtil.watchEditView(et_amount);

        shopAdapter = new ShopItemAdapter(null);
        rv_keyword_vague.setAdapter(shopAdapter);

        et_company.setOnFocusChangeListener(new android.view.View.
                OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    // 此处为得到焦点时的处理内容
                } else {
                    // 此处为失去焦点时的处理内容
                    if(rv_keyword_vague != null){
                        rv_keyword_vague.setVisibility(View.GONE);
                    }
                }
            }
        });

    }

    public void queryCompany(String keyWord) {
        Map<String, Object> options = new HashMap<>();
        options.put("keyWord", keyWord);

        RetrofitClient.getInstance().getNewApiService()
                .nameSearchList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result != null && result.getData() != null && result.getData().size() > 0){
                        rv_keyword_vague.setVisibility(View.VISIBLE);
                        shopAdapter.setNewData(result.getData());
                        shopAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                            @Override
                            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                                CompanyListBean.Data item = shopAdapter.getItem(i);
                                switch (view.getId()) {
                                    case R.id.name:
                                        listenForChanges = true;
                                        et_company.setText(item.getName());
                                        getInvoiceData(item.getName());
                                        rv_keyword_vague.setVisibility(View.GONE);
                                        break;
                                }
                            }
                        });
                        /*CompanyQueryPopup companyQueryPopup = new CompanyQueryPopup(getContext(), InvoicingApplicationFragment.this, result.getData());
                        companyQueryPopup.mCallBack = new CompanyQueryPopup.CallBack() {
                            @Override
                            public void callBack(String name) {
                                listenForChanges = true;
                                et_company.setText(name);
                                getInvoiceData(name);
                            }
                        };
                        companyQueryPopup.showPopupWindow(et_company);*/
                    } else {
                        rv_keyword_vague.setVisibility(View.GONE);
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getInvoiceData(String keyWord) {
        Map<String, Object> options = new HashMap<>();
        options.put("keyWord", keyWord);
        options.put("companyId", "2100001");
        RetrofitClient.getInstance().getNewApiService()
                .getInvoiceListInfo(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(invoiceVO -> {
                    if(invoiceVO != null && invoiceVO.get(0) != null){
                        if(!StringUtil.isEmpty(invoiceVO.get(0).getCreditCode())){
                            et_duty_paragraph.setText(invoiceVO.get(0).getCreditCode());
                        }
                        if(!StringUtil.isEmpty(invoiceVO.get(0).getTel())){
                            et_buyer_tel.setText(invoiceVO.get(0).getTel());
                        }
                        if(!StringUtil.isEmpty(invoiceVO.get(0).getAddress())){
                            et_address.setText(invoiceVO.get(0).getAddress());
                        }
                        if(!StringUtil.isEmpty(invoiceVO.get(0).getBank()) && !StringUtil.isEmpty(invoiceVO.get(0).getBankAccount())){
                            et_bank_of_deposit.setText(invoiceVO.get(0).getBank()+" "+invoiceVO.get(0).getBankAccount());
                        }
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void commitInfo(){

        if (isMailbox && (TextUtils.isEmpty(et_mailbox.getText().toString()) || !StringUtil.isEmail(et_mailbox.getText().toString()))) {
            showToast("请确认邮箱是否输入正确");
            return;
        }

        if (!isMailbox && (TextUtils.isEmpty(et_phone.getText().toString()) || !StringUtil.isMoile(et_phone.getText().toString()))) {
            showToast("请确认手机号是否输入正确");
            return;
        }

        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("headerType", isPersonal ? "1" : "2");
        option.put("price", et_amount.getText().toString());
        option.put("pushMode", isMailbox ? "0" : "1");
        option.put("remark", et_notes.getText().toString());
        if(isPersonal){
            option.put("buyerName", et_invoice_header.getText().toString());
        } else {
            option.put("buyerTel", et_buyer_tel.getText().toString());
            option.put("buyerName", et_company.getText().toString());
            option.put("buyerAddress", et_address.getText().toString());
            option.put("buyerTaxNum", et_duty_paragraph.getText().toString());
            option.put("buyerAccount", et_bank_of_deposit.getText().toString());
        }
        if(isMailbox){
            option.put("email", et_mailbox.getText().toString());
        }else {
            option.put("buyerPhone", et_phone.getText().toString());
        }

        RetrofitClient.getInstance().getNewApiService()
                .requestBillingNew(option)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    if(result.isSuccessful()){
                        showToast(result.getData());
                        pop();
                    } else {
                        showToast(result.getMessage());
                    }
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    Timber.e(throwable);

                    ToastUtil.alert(getContext(), throwable.getMessage());
                });

    }

    class ShopItemAdapter extends BaseQuickAdapter<CompanyListBean.Data, BaseViewHolderExt> {
        public ShopItemAdapter(@Nullable List<CompanyListBean.Data> data) {
            super(R.layout.popup_company_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CompanyListBean.Data item) {
            helper.setText(R.id.name, item.getName());
            helper.addOnClickListener(R.id.name);
        }
    }

}
