package cn.walmart.app.wemmodel.event;

import android.net.Uri;

public class PictureEntityEvent extends BaseEvent {

    //事件类型
    public static final int TYPE_PICTURE = 0;

    private Uri pictureUrl;

    public PictureEntityEvent(Object sender, int type) {
        super(sender, type);
    }

    public PictureEntityEvent(Object sender, int type, Uri pictureUrl) {
        super(sender, type);
        this.pictureUrl = pictureUrl;
    }

    public Uri getPictureUrl() {
        return pictureUrl;
    }

    public void setPictureUrl(Uri pictureUrl) {
        this.pictureUrl = pictureUrl;
    }
}
