package cn.walmart.app.wemorder.order.comment.model;

//商品评价原因
public class GoodsCommentReasonInfo {

    //原因
    public String reason;

    //是否选中
    public boolean tick;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isTick() {
        return tick;
    }

    public void setTick(boolean tick) {
        this.tick = tick;
    }
}
