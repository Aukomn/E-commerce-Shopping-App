package cn.walmart.app.wemorder.order.comment.bean;

import java.util.ArrayList;

public class CommentGoodsBean {

    public ArrayList<MpShinePicList> mpShinePicList;
    public ArrayList<String> mpcPicList;
    private String id;
    private long merchantId;
    private long mpId;
    private String mainMpId;
    private String mpCode;
    private String mpName;
    private String mpPicPath;
    private String productPriceFinal;
    private String orderId;
    private String orderCode;
    private long soItemId;
    private int rate;
    private String content;
    private String createTime;
    private int commentType;
    private String canEdit;
    private long categoryId;
    private String replyContent;
    private String replyCommentTime;
    private int orderSource;
    private String point;
    private String urlStr;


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

    public long getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(long merchantId) {
        this.merchantId = merchantId;
    }

    public long getMpId() {
        return mpId;
    }

    public void setMpId(long mpId) {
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

    public long getSoItemId() {
        return soItemId;
    }

    public void setSoItemId(long soItemId) {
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

    public int getCommentType() {
        return commentType;
    }

    public void setCommentType(int commentType) {
        this.commentType = commentType;
    }

    public String getCanEdit() {
        return canEdit;
    }

    public void setCanEdit(String canEdit) {
        this.canEdit = canEdit;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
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

    public int getOrderSource() {
        return orderSource;
    }

    public void setOrderSource(int orderSource) {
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
