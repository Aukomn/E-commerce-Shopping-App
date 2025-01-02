package cn.walmart.app.wemother.coupon.bean;


public class GetCouponNumBean {

    private int onLineNum;
    private int offLineCount;
    private int universalCount;
    private int totalCount;

    public void setOnLineNum(int onLineNum) {
        this.onLineNum = onLineNum;
    }

    public int getOnLineNum() {
        return onLineNum;
    }

    public void setOffLineCount(int offLineCount) {
        this.offLineCount = offLineCount;
    }

    public int getOffLineCount() {
        return offLineCount;
    }

    public void setUniversalCount(int universalCount) {
        this.universalCount = universalCount;
    }

    public int getUniversalCount() {
        return universalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getTotalCount() {
        return totalCount;
    }

}