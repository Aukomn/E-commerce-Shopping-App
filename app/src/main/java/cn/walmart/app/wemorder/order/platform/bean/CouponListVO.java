package cn.walmart.app.wemorder.order.platform.bean;

//老接口bean
public class CouponListVO {

    private CouponsVO coupons;
    private int youhuiCount;
    private int diyongCount;

    public CouponsVO getCoupons() {
        return coupons;
    }

    public void setCoupons(CouponsVO coupons) {
        this.coupons = coupons;
    }

    public int getYouhuiCount() {
        return youhuiCount;
    }

    public void setYouhuiCount(int youhuiCount) {
        this.youhuiCount = youhuiCount;
    }

    public int getDiyongCount() {
        return diyongCount;
    }

    public void setDiyongCount(int diyongCount) {
        this.diyongCount = diyongCount;
    }


}
