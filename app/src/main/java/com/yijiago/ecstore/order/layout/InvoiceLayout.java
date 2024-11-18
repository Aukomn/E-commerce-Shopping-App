package com.yijiago.ecstore.order.layout;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.order.platform.model.Trade;

import androidx.annotation.Nullable;

/**
 * ClassName: InvoiceLayout
 * Description:发票信息
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class InvoiceLayout extends LinearLayout implements View.OnClickListener {
    private TextView tvInvoiceInfo;
    private LinearLayout llInvoiceInfo;
    private ImageView ivRightArrow;

    public InvoiceLayout(Context context) {
        super(context);
        initView(context);
    }

    public InvoiceLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public InvoiceLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_invoice_info, this);
        tvInvoiceInfo = findViewById(R.id.tv_invoice_info);
        ivRightArrow = findViewById(R.id.iv_right_arrow);
        llInvoiceInfo = findViewById(R.id.ll_invoice_info);

        llInvoiceInfo.setOnClickListener(this);
    }

    /**
     * 点击事件
     */
    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.ll_invoice_info:
                if (callBack != null) {
                    //callBack.onClick();
                }
                break;
            default:
                break;
        }
    }

    /**
     * 设置发票数据
     */
    public void setInvoiceData(CheckoutBean checkoutBean, int orderType) {
        if (checkoutBean == null) {
            return;
        }
        //商家支持发票的状态。0：不支持 1:支持
        int supportInvoice = 0;
        int operateType = -1;
        //店铺数量
        int merchantListSize = 0;

        if (checkoutBean.getMerchantList() != null && !checkoutBean.getMerchantList().isEmpty()) {
            merchantListSize = checkoutBean.getMerchantList().size();
            supportInvoice = checkoutBean.getMerchantList().get(0).getSupportInvoice();
            operateType = checkoutBean.getMerchantList().get(0).getOperateType();
        }

        if (orderType == SysGlobal.OperateType.TYPE_4 || orderType == SysGlobal.OperateType.TYPE_0 || orderType == SysGlobal.OperateType.TYPE_5) {
            //全球购 到家订单 联盛团
//            this.setVisibility(VISIBLE);
            if (supportInvoice == 0){
                this.setVisibility(GONE);
            } else {
                this.setVisibility(VISIBLE);
            }
        } else if (orderType == SysGlobal.OperateType.TYPE_1) {
            if (operateType == SysGlobal.OperateType.TYPE_1 && merchantListSize == 1 && supportInvoice == 0) {
                //实体店铺 且 只有一个店铺 且 店铺不支持发票
                this.setVisibility(GONE);
            } else {
                this.setVisibility(VISIBLE);
            }
        } else {
            this.setVisibility(VISIBLE);
        }

        if (supportInvoice == 0) {
            if (operateType == SysGlobal.OperateType.TYPE_2) {
                //跨境类型商品
                //tvInvoiceInfo.setText("跨境商品暂不支持开发票");
                ivRightArrow.setVisibility(GONE);
            } else {
                //其他类型商品
                //tvInvoiceInfo.setText("该商户不支持线上开票，如需开票请联系商户");
                //ivRightArrow.setVisibility(VISIBLE);
            }
            llInvoiceInfo.setClickable(false);
        } else {
            //ivRightArrow.setVisibility(VISIBLE);
            String invoiceInfo = "";
            if (checkoutBean.getOrderInvoice() != null && checkoutBean.getOrderInvoice().getInvoice() != null) {
                if (checkoutBean.getOrderInvoice().getInvoice().getInvoiceTitleType() == 1) {
                    //个人
                    invoiceInfo = checkoutBean.getOrderInvoice().getInvoice().getInvoiceTitleContent();
                } else if (checkoutBean.getOrderInvoice().getInvoice().getInvoiceTitleType() == 2) {
                    //企业
                    invoiceInfo = checkoutBean.getOrderInvoice().getInvoice().getInvoiceTitleContent() + "\n" + checkoutBean.getOrderInvoice().getInvoice().getTaxpayerIdentificationCode();
                }
            }
            //tvInvoiceInfo.setText(TextUtils.isEmpty(invoiceInfo) ? "未选择" : invoiceInfo);
            llInvoiceInfo.setClickable(true);
        }
    }

    public InvoiceCallBack callBack;

    public void setCallBackListener(InvoiceCallBack callBack) {
        this.callBack = callBack;
    }

    public interface InvoiceCallBack {
        void onClick();
    }
}
