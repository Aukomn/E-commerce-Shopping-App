package cn.walmart.app.wemwidget.popup;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.widget.EditText;
import android.widget.RadioGroup;

import cn.walmart.app.R;
import cn.walmart.app.wemorder.order.platform.bean.InvoiceVO;
import cn.walmart.app.wemorder.order.platform.model.InvoiceVat;
import cn.walmart.app.wemutil.ToastUtil;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

public class MakeInvoicePopup extends BasePopupWindow {

    View mTypeLy;

    View mInvoiceDetailLy;

    RadioGroup mMakeInvoiceTypeRG;

    View mInputLy;

    EditText mCompanyET;

    RadioGroup mMakeActionRG;

    View.OnClickListener confirmListener;

    InvoiceVO mInvoiceVO = new InvoiceVO();

    View.OnClickListener onClickListener = v -> {
        switch (v.getId()) {
            case R.id.iv_close:
                dismiss();
                break;
            case R.id.btn_confirm:
                if (verifyMakeInvoiceInfo()) {
                    if (confirmListener != null) {
                        confirmListener.onClick(v);
                    }
                    dismiss();
                }
                break;
        }
    };

    private boolean verifyMakeInvoiceInfo() {
        final boolean isMakeInvoice = mMakeActionRG.getCheckedRadioButtonId() != R.id.rb_make_without;
        final boolean isPersonal = mMakeInvoiceTypeRG.getCheckedRadioButtonId() == R.id.rb_personal;

        final String company = mCompanyET.getText().toString().trim();
        if (isMakeInvoice && !isPersonal) {
            if (TextUtils.isEmpty(company)) {
                ToastUtil.alert(getContext(), "发票抬头不能为空");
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

    RadioGroup.OnCheckedChangeListener checkedChangeListener = (group, checkedId) -> {
        switch (group.getId()) {
            case R.id.rg_choice_invoice_type:
                boolean isCompanyType = checkedId == R.id.rb_company;

                mInputLy.setVisibility(isCompanyType ? View.VISIBLE : View.GONE);
                break;
            case R.id.rg_choice_make_invoice:

                boolean isShowDetail = checkedId == R.id.rb_make;

                mTypeLy.setVisibility(isShowDetail ? View.VISIBLE : View.GONE);
                mInvoiceDetailLy.setVisibility(isShowDetail ? View.VISIBLE : View.GONE);
                mMakeInvoiceTypeRG.setVisibility(isShowDetail ? View.VISIBLE : View.GONE);
                break;
        }
    };

    public MakeInvoicePopup(Context context) {
        super(context);
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);

        initViews();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_make_invoice);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
    }

    private void initViews() {

        findViewById(R.id.iv_close).setOnClickListener(onClickListener);
        findViewById(R.id.btn_confirm).setOnClickListener(onClickListener);

        mTypeLy = findViewById(R.id.ly_type);
//        findViewById(R.id.btn_invoice_type);
        mInvoiceDetailLy = findViewById(R.id.ly_invoice_detail);

        mMakeInvoiceTypeRG = findViewById(R.id.rg_choice_invoice_type);
        mMakeInvoiceTypeRG.setOnCheckedChangeListener(checkedChangeListener);

        mInputLy = findViewById(R.id.ly_input);
        mCompanyET = findViewById(R.id.et_invoice_title);

        mMakeActionRG = findViewById(R.id.rg_choice_make_invoice);
        mMakeActionRG.setOnCheckedChangeListener(checkedChangeListener);
    }

    public MakeInvoicePopup withConfirmClick(View.OnClickListener listener) {
        this.confirmListener = listener;
        return this;
    }

    public InvoiceVO getInvoice() {
        return mInvoiceVO;
    }

}
