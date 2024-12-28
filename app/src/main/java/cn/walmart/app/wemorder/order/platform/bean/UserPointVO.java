package cn.walmart.app.wemorder.order.platform.bean;

public class UserPointVO {

    /**
     * huhuibi : 0
     * points : 0
     * huhuibao : {"r_voucher":0,"voucher":0}
     * smalldeposit : 94796.75
     */
    private double huhuibi;
    private double points;
    private HuhuibaoVO huhuibao;
    private double smalldeposit;

    public double getHuhuibi() {
        return huhuibi;
    }

    public void setHuhuibi(double huhuibi) {
        this.huhuibi = huhuibi;
    }

    public double getPoints() {
        return points;
    }

    public void setPoints(double points) {
        this.points = points;
    }

    public HuhuibaoVO getHuhuibao() {
        return huhuibao;
    }

    public void setHuhuibao(HuhuibaoVO huhuibao) {
        this.huhuibao = huhuibao;
    }

    public double getSmalldeposit() {
        return smalldeposit;
    }

    public void setSmalldeposit(double smalldeposit) {
        this.smalldeposit = smalldeposit;
    }
}