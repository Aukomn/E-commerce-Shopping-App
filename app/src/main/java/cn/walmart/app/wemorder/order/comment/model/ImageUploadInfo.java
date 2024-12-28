package cn.walmart.app.wemorder.order.comment.model;


//图片上传信息
public class ImageUploadInfo {

    //本地地址
    private String localUri;

    //服务器地址
    private String netUri;

    public String getLocalUri() {
        return localUri;
    }

    public void setLocalUri(String localUri) {
        this.localUri = localUri;
    }

    public String getNetUri() {
        return netUri;
    }

    public void setNetUri(String netUri) {
        this.netUri = netUri;
    }
}
