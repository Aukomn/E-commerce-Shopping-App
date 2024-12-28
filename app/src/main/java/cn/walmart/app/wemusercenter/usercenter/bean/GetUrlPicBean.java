package cn.walmart.app.wemusercenter.usercenter.bean;

public class GetUrlPicBean {

    /**
     * {
     * "success": false,
     * "url": "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/social/1625365890261_19.763044025608878_06ca8f21-4c29-42cd-8202-5eaccdaf316e.png",
     * "uploadPath": null,
     * "originName": "temp.png",
     * "ext": "png",
     * "bytes": null,
     * "errMsg": null,
     * "image": false,
     * "imageWidth": null,
     * "imageHeight": null,
     * "rotate": 0,
     * "horizontal": null
     * },
     */
    private boolean success;
    private String url;
    private String uploadPath;
    private String originName;
    private String ext;
    private String bytes;
    private String errMsg;
    private boolean image;
    private String imageWidth;
    private String imageHeight;
    private int rotate;
    private String horizontal;

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public boolean getSuccess() {
        return success;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public void setUploadPath(String uploadPath) {
        this.uploadPath = uploadPath;
    }

    public String getUploadPath() {
        return uploadPath;
    }

    public void setOriginName(String originName) {
        this.originName = originName;
    }

    public String getOriginName() {
        return originName;
    }

    public void setExt(String ext) {
        this.ext = ext;
    }

    public String getExt() {
        return ext;
    }

    public void setBytes(String bytes) {
        this.bytes = bytes;
    }

    public String getBytes() {
        return bytes;
    }

    public void setErrMsg(String errMsg) {
        this.errMsg = errMsg;
    }

    public String getErrMsg() {
        return errMsg;
    }

    public void setImage(boolean image) {
        this.image = image;
    }

    public boolean getImage() {
        return image;
    }

    public void setImageWidth(String imageWidth) {
        this.imageWidth = imageWidth;
    }

    public String getImageWidth() {
        return imageWidth;
    }

    public void setImageHeight(String imageHeight) {
        this.imageHeight = imageHeight;
    }

    public String getImageHeight() {
        return imageHeight;
    }

    public void setRotate(int rotate) {
        this.rotate = rotate;
    }

    public int getRotate() {
        return rotate;
    }

    public void setHorizontal(String horizontal) {
        this.horizontal = horizontal;
    }

    public String getHorizontal() {
        return horizontal;
    }

}