package cn.walmart.app.wemorder.order.comment.bean;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.ArrayList;

public class AddCommentGoodsBean {

    public ArrayList<MpShinePicList> mpShinePicList;
    @JSONField(name = "mpShinePicList")
    public ArrayList<String> shinePicList;
    public ArrayList<String> addShinePicList;
    private String id;
    private String mpCommentId;
    private String merchantId;
    private String mpId;
    private String mainMpId;
    private String mpCode;
    private String mpName;
    private String mpPicPath;
    private String productPriceFinal;
    private String orderId;
    private String orderCode;
    private String soItemId;
    private String orderItemId;
    private int rate;
    private String content;
    private String createTime;
    private String commentType;
    private String canEdit;
    private String categoryId;
    private String replyContent;
    private String replyCommentTime;
    private String orderSource;
    private String point;
    private String urlStr;
    private String addContent;

    public String getAddContent() {
        return addContent;
    }

    public void setAddContent(String addContent) {
        this.addContent = addContent;
    }

    public String getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(String orderItemId) {
        this.orderItemId = orderItemId;
    }

    public String getMpCommentId() {
        return mpCommentId;
    }

    public void setMpCommentId(String mpCommentId) {
        this.mpCommentId = mpCommentId;
    }

    public String getUrlStr() {
        return urlStr;
    }

    public void setUrlStr(String urlStr) {
        this.urlStr = urlStr;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public String getMpId() {
        return mpId;
    }

    public void setMpId(String mpId) {
        this.mpId = mpId;
    }

    public String getMainMpId() {
        return mainMpId;
    }

    public void setMainMpId(String mainMpId) {
        this.mainMpId = mainMpId;
    }

    public String getMpCode() {
        return mpCode;
    }

    public void setMpCode(String mpCode) {
        this.mpCode = mpCode;
    }

    public String getMpName() {
        return mpName;
    }

    public void setMpName(String mpName) {
        this.mpName = mpName;
    }

    public String getMpPicPath() {
        return mpPicPath;
    }

    public void setMpPicPath(String mpPicPath) {
        this.mpPicPath = mpPicPath;
    }

    public String getProductPriceFinal() {
        return productPriceFinal;
    }

    public void setProductPriceFinal(String productPriceFinal) {
        this.productPriceFinal = productPriceFinal;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public String getSoItemId() {
        return soItemId;
    }

    public void setSoItemId(String soItemId) {
        this.soItemId = soItemId;
    }

    public int getRate() {
        return rate;
    }

    public void setRate(int rate) {
        this.rate = rate;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }


    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getCommentType() {
        return commentType;
    }

    public void setCommentType(String commentType) {
        this.commentType = commentType;
    }

    public String getCanEdit() {
        return canEdit;
    }

    public void setCanEdit(String canEdit) {
        this.canEdit = canEdit;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getReplyContent() {
        return replyContent;
    }

    public void setReplyContent(String replyContent) {
        this.replyContent = replyContent;
    }

    public String getReplyCommentTime() {
        return replyCommentTime;
    }

    public void setReplyCommentTime(String replyCommentTime) {
        this.replyCommentTime = replyCommentTime;
    }

    public String getOrderSource() {
        return orderSource;
    }

    public void setOrderSource(String orderSource) {
        this.orderSource = orderSource;
    }

    public String getPoint() {
        return point;
    }

    public void setPoint(String point) {
        this.point = point;
    }

    public static class MpShinePicList {

        public String url;
        public String name;
        public boolean deletable;

    }

}
