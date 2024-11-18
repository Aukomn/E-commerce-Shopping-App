package com.yijiago.ecstore.platform.home.bean;

public class VideoInfoBean {

    private String fileName;
    private long fileSize;
    private String imagsrc;
    private String url;
    private String fileType;
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    public String getFileName() {
        return fileName;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
    public long getFileSize() {
        return fileSize;
    }

    public void setImagsrc(String imagsrc) {
        this.imagsrc = imagsrc;
    }
    public String getImagsrc() {
        return imagsrc;
    }

    public void setUrl(String url) {
        this.url = url;
    }
    public String getUrl() {
        return url;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
    public String getFileType() {
        return fileType;
    }

}
