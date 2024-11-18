package com.yijiago.ecstore.order.comment.model;

import java.util.List;

//评价userMPCommentVOList对象
public class UserMPCommentVOList {

    //主键ID
    public long id;

    //商家ID
    public long merchantId;

    //商品ID
    public long mpId;

    //主商品ID
    public long mainMpId;

    //商品编码
    public String mpCode;

    //商品名称
    public String mpName;

    //商品图片地址
    public String mpPicPath;

    //订单ID
    public String orderId;

    //订单编码
    public String orderCode;

    //订单项id
    public String soItemId;

    //评分
    public String rate;

    //评价内容
    public String content;

    //末级类目
    public long categoryId;

    //二次评价内容
    public String replyContent;

    //订单来源
    public String orderSource;

}
