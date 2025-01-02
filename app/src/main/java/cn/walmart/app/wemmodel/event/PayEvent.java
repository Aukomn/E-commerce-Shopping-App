package cn.walmart.app.wemmodel.event;

//支付事件
public class PayEvent extends BaseEvent {

    //事件类型
    public static final int TYPE_PAY_SUCCESS = 0; //支付成功
    public static final int TYPE_PAY_FAIL = 1; //支付失败
    public static final int TYPE_PAY_CANCEL = 2; //支付取消


    public static final String PAY_CANCEL_MESSAGE ="pay_cancel";
    public static final int TYPE_PAY_SUCCESS_CMB = 100; //H5聚合支付成功单独判断
    private String paymentInfo;

    public PayEvent(Object sender, int type) {
        super(sender, type);
    }

    public PayEvent(Object sender, int type, String paymentInfo) {
        super(sender, type);
        this.paymentInfo = paymentInfo;
    }

    public String getPaymentInfo() {
        return paymentInfo;
    }

    public void setPaymentInfo(String paymentInfo) {
        this.paymentInfo = paymentInfo;
    }
}
