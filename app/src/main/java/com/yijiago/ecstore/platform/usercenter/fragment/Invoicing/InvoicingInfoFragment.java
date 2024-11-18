package com.yijiago.ecstore.platform.usercenter.fragment.Invoicing;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.usercenter.bean.InvoicingListBean;
import com.yijiago.ecstore.utils.DateUtil;


import butterknife.BindView;
import butterknife.OnClick;

/**
 * @description : 发票详情
 */
public class InvoicingInfoFragment extends BaseFragment {

    @BindView(R.id.tv_send_type)
    TextView tv_send_type;

    @BindView(R.id.tv_accept_type)
    TextView tv_accept_type;

    @BindView(R.id.tv_accept_info)
    TextView tv_accept_info;

    @BindView(R.id.tv_header_type)
    TextView tv_header_type;

    @BindView(R.id.ll_personal)
    LinearLayout ll_personal;

    @BindView(R.id.ll_enterprise)
    LinearLayout ll_enterprise;

    @BindView(R.id.tv_invoice_header)
    TextView tv_invoice_header;

    @BindView(R.id.tv_company)
    TextView tv_company;

    @BindView(R.id.tv_duty_paragraph)
    TextView tv_duty_paragraph;

    @BindView(R.id.tv_address)
    TextView tv_address;

    @BindView(R.id.tv_buyer_tel)
    TextView tv_buyer_tel;

    @BindView(R.id.tv_bank_of_deposit)
    TextView tv_bank_of_deposit;

    @BindView(R.id.tv_notes)
    TextView tv_notes;

    @BindView(R.id.tv_price)
    TextView tv_price;

    @BindView(R.id.tv_time)
    TextView tv_time;


    public static InvoicingInfoFragment getInstance(InvoicingListBean.ListObj listObj) {
        InvoicingInfoFragment fragment = new InvoicingInfoFragment();
        Bundle bundle = new Bundle();
        bundle.putParcelable("info", listObj);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.invoicing_item_info;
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

    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        InvoicingListBean.ListObj listObj = getArguments().getParcelable("info");
        setInfo(listObj);

    }

    private void setInfo(InvoicingListBean.ListObj listObj) {
        if(listObj.getPushMode() == 0 || listObj.getPushMode() == 2){
            tv_send_type.setText("电子邮箱");
            tv_accept_type.setText("电子邮箱");
            tv_accept_info.setText(listObj.getEmail());
        } else if (listObj.getPushMode() == 1){
            tv_send_type.setText("手机短信");
            tv_accept_type.setText("手机号码");
            tv_accept_info.setText(listObj.getBuyerPhone());
        }

        tv_header_type.setText(listObj.getHeaderType() == 1 ? "个人/非企业单位" : "企业单位");
        ll_personal.setVisibility(listObj.getHeaderType() == 1 ? View.VISIBLE : View.GONE);
        ll_enterprise.setVisibility(listObj.getHeaderType() == 1 ? View.GONE : View.VISIBLE);
        if(listObj.getHeaderType() == 1){
            tv_invoice_header.setText(listObj.getBuyerName());
        } else if(listObj.getHeaderType() == 2){
            tv_company.setText(listObj.getBuyerName());
            tv_duty_paragraph.setText(listObj.getBuyerTaxNum());
            tv_address.setText(listObj.getBuyerAddress());
            tv_buyer_tel.setText(listObj.getBuyerTel());
            tv_bank_of_deposit.setText(listObj.getBuyerAccount());
        }
        tv_notes.setText(listObj.getRemark());
        tv_price.setText(listObj.getPrice()+"元");
        tv_time.setText(DateUtil.formatTime(listObj.getInvoiceDate(), DateUtil.DateFormatYMdHm2));

    }

}
