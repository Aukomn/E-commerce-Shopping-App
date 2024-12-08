package cn.walmart.app.platform.usercenter.bean;

import android.net.Uri;

public class LocalMedia {
    private long id;

    private String path;
    private String type;
    private Uri UriPath;

    public Uri getUriPath() {
        return UriPath;
    }

    public void setUriPath(Uri uriPath) {
        UriPath = uriPath;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}