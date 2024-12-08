package cn.walmart.app.order.myorder.bean;

import java.util.List;

import cn.walmart.app.platform.usercenter.bean.LocalMedia;

public class ImageLocalMedia {
    private boolean isImageShow;

    public boolean isImageShow() {
        return isImageShow;
    }

    public void setImageShow(boolean imageShow) {
        isImageShow = imageShow;
    }

    public ImageLocalMedia(boolean isImageShow) {
        this.isImageShow = isImageShow;
    }

    public List<LocalMedia> selectList;

    public List<LocalMedia> getSelectList() {
        return selectList;
    }

    public void setSelectList(List<LocalMedia> selectList) {
        this.selectList = selectList;
    }
}
