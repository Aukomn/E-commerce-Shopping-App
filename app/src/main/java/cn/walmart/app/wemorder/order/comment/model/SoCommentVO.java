package cn.walmart.app.wemorder.order.comment.model;

import java.util.List;

//评价SoCommentVO对象
public class SoCommentVO {

    //平台来源
    public String platformId;

    //商家评分 1~5
    public long rateMerchant;

    //物流评分 1~5
    public long rateLogistics;

    //到家订单评价（0-不满意1-满意）
    public String rateHome;

    //到家订单评价标签 json数组,如[‘送达不通知’,’送达超时’.....]
    public List<String> rateHomeFlagList;

    //订单编码
    public String orderCode;
}
