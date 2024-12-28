package cn.walmart.app.wemorder.order.platform.bean;

import org.json.JSONObject;

public class PaymentBillVO {

    /**
     * total_amount : 99
     * exception_amount : 0
     * pay_amount : 99
     * prom_amount : 0
     * huhuibao : {"r_voucher":0,"voucher":0,"useable":0}
     * smalldeposit : {"change_balance":97472.74,"useable":99}
     * useprice_blance_voucher : 0
     * useprice_smalldeposit : 0
     * payment_money : 99
     * get_points : 4
     */

    private double total_amount;
    private double exception_amount;
    private double pay_amount;
    private double prom_amount;
    private HuhuibaoVO huhuibao;
    private SmallDepositVO smalldeposit;
    private double useprice_blance_voucher;
    private double useprice_smalldeposit;
    private double payment_money;
    private int get_points;
    private double generalcard_blance;
    private double usable_generalcard;
    private double paybill_discount_fee;
    private OrderDepositCardInfo generalcard;
    private String points_point_total;
    private String points_usable_point;
    private String points_usable_point_number;

    public static PaymentBillVO parseJsonObject(JSONObject object) {

        PaymentBillVO paymentBillVO = new PaymentBillVO();

        paymentBillVO.total_amount = object.optDouble("total_amount");
        paymentBillVO.exception_amount = object.optDouble("exception_amount");
        paymentBillVO.pay_amount = object.optDouble("pay_amount");
        paymentBillVO.useprice_blance_voucher = object.optDouble("useprice_blance_voucher");
        paymentBillVO.useprice_smalldeposit = object.optDouble("useprice_smalldeposit");
        paymentBillVO.payment_money = object.optDouble("payment_money");
        paymentBillVO.get_points = object.optInt("get_points");
        paymentBillVO.generalcard_blance = object.optDouble("generalcard_blance");
        paymentBillVO.usable_generalcard = object.optDouble("usable_generalcard");
        paymentBillVO.paybill_discount_fee = object.optDouble("paybill_discount_fee");
        paymentBillVO.points_point_total = object.optString("points_point_total");
        paymentBillVO.points_usable_point = object.optString("points_usable_point");
        paymentBillVO.points_usable_point_number = object.optString("points_usable_point_number");

        JSONObject huhuibaoObject = object.optJSONObject("huhuibao");
        HuhuibaoVO huhuibaoVO = new HuhuibaoVO();
        huhuibaoVO.setR_voucher(huhuibaoObject.optDouble("r_voucher"));
        huhuibaoVO.setUseable(huhuibaoObject.optDouble("useable"));
        huhuibaoVO.setVoucher(huhuibaoObject.optDouble("voucher"));
        paymentBillVO.huhuibao = huhuibaoVO;

        JSONObject smallDepositObject = object.optJSONObject("smalldeposit");
        SmallDepositVO smallDepositVO = new SmallDepositVO();
        smallDepositVO.setUseable(smallDepositObject.optDouble("useable"));
        smallDepositVO.setChange_balance(smallDepositObject.optDouble("change_balance"));
        paymentBillVO.smalldeposit = smallDepositVO;

        JSONObject cardObject = object.optJSONObject("generalcard");
        OrderDepositCardInfo cardInfo = new OrderDepositCardInfo();
        cardInfo.setGeneralcard_blance(cardObject.optDouble("generalcard_blance"));
        cardInfo.setUsable_generalcard(cardObject.optDouble("usable_generalcard"));

        paymentBillVO.generalcard = cardInfo;

        return paymentBillVO;
    }

    public String getPoints_point_total() {
        return points_point_total;
    }

    public String getPoints_usable_point() {
        return points_usable_point;
    }

    public String getPoints_usable_point_number() {
        return points_usable_point_number;
    }

    public void setPoints_point_total(String points_point_total) {
        this.points_point_total = points_point_total;
    }

    public void setPoints_usable_point(String points_usable_point) {
        this.points_usable_point = points_usable_point;
    }

    public void setPoints_usable_point_number(String points_usable_point_number) {
        this.points_usable_point_number = points_usable_point_number;
    }

    public OrderDepositCardInfo getGeneralcard() {
        return generalcard;
    }

    public void setGeneralcard(OrderDepositCardInfo generalcard) {
        this.generalcard = generalcard;
    }

    public double getPaybill_discount_fee() {
        return paybill_discount_fee;
    }

    public void setPaybill_discount_fee(double paybill_discount_fee) {
        this.paybill_discount_fee = paybill_discount_fee;
    }

    public double getTotal_amount() {
        return total_amount;
    }

    public void setTotal_amount(double total_amount) {
        this.total_amount = total_amount;
    }

    public double getException_amount() {
        return exception_amount;
    }

    public void setException_amount(double exception_amount) {
        this.exception_amount = exception_amount;
    }

    public double getGeneralcard_blance() {
        return generalcard_blance;
    }

    public void setGeneralcard_blance(double generalcard_blance) {
        this.generalcard_blance = generalcard_blance;
    }

    public double getUsable_generalcard() {
        return usable_generalcard;
    }

    public void setUsable_generalcard(double usable_generalcard) {
        this.usable_generalcard = usable_generalcard;
    }

    public double getPay_amount() {
        return pay_amount;
    }

    public void setPay_amount(double pay_amount) {
        this.pay_amount = pay_amount;
    }

    public double getProm_amount() {
        return prom_amount;
    }

    public void setProm_amount(double prom_amount) {
        this.prom_amount = prom_amount;
    }

    public HuhuibaoVO getHuhuibao() {
        return huhuibao;
    }

    public void setHuhuibao(HuhuibaoVO huhuibao) {
        this.huhuibao = huhuibao;
    }

    public SmallDepositVO getSmalldeposit() {
        return smalldeposit;
    }

    public void setSmalldeposit(SmallDepositVO smalldeposit) {
        this.smalldeposit = smalldeposit;
    }

    public double getUseprice_blance_voucher() {
        return useprice_blance_voucher;
    }

    public void setUseprice_blance_voucher(double useprice_blance_voucher) {
        this.useprice_blance_voucher = useprice_blance_voucher;
    }

    public double getUseprice_smalldeposit() {
        return useprice_smalldeposit;
    }

    public void setUseprice_smalldeposit(double useprice_smalldeposit) {
        this.useprice_smalldeposit = useprice_smalldeposit;
    }

    public double getPayment_money() {
        return payment_money;
    }

    public void setPayment_money(double payment_money) {
        this.payment_money = payment_money;
    }

    public int getGet_points() {
        return get_points;
    }

    public void setGet_points(int get_points) {
        this.get_points = get_points;
    }


}
