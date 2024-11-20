package cn.walmart.app.activities.bean;

import android.os.Parcel;
import android.os.Parcelable;

public class BigImageBean implements Parcelable {
    public String urlVideo;
    public String urlImage;

    public String getUrlVideo() {
        return urlVideo;
    }

    public void setUrlVideo(String urlVideo) {
        this.urlVideo = urlVideo;
    }

    public String getUrlImage() {
        return urlImage;
    }

    public void setUrlImage(String urlImage) {
        this.urlImage = urlImage;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.urlVideo);
        dest.writeString(this.urlImage);
    }

    public BigImageBean() {
    }

    protected BigImageBean(Parcel in) {
        this.urlVideo = in.readString();
        this.urlImage = in.readString();
    }

    public static final Parcelable.Creator<BigImageBean> CREATOR =
            new Parcelable.Creator<BigImageBean>() {
                @Override
                public BigImageBean createFromParcel(Parcel source) {
                    return new BigImageBean(source);
                }

                @Override
                public BigImageBean[] newArray(int size) {
                    return new BigImageBean[size];
                }
            };
}
