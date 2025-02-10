package cn.walmart.app.wemmodel;

import android.os.Parcel;
import android.os.Parcelable;

public class GoodsBannerBean implements Parcelable {

    public Long id;
    public Integer type;
    public Integer sortValue;
    public Integer isMainPicture;
    public String pictureUrl;
    public String videoUrl;
    public String playTime;
    public Long merchantProductId;
    public Long itemId;
    public Integer clientType;
    public Boolean isVideo;
    public String compressPictureUrl;
    public String url300x300;
    public String url600x600;
    public String url1300x1300;


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(this.id);
        dest.writeValue(this.type);
        dest.writeValue(this.sortValue);
        dest.writeValue(this.isMainPicture);
        dest.writeString(this.pictureUrl);
        dest.writeString(this.videoUrl);
        dest.writeString(this.playTime);
        dest.writeValue(this.merchantProductId);
        dest.writeValue(this.itemId);
        dest.writeValue(this.clientType);
        dest.writeValue(this.isVideo);

        dest.writeString(this.compressPictureUrl);
        dest.writeString(this.url300x300);
        dest.writeString(this.url600x600);
        dest.writeString(this.url1300x1300);

    }

    public void readFromParcel(Parcel source) {
        this.id = (Long) source.readValue(Long.class.getClassLoader());
        this.type = (Integer) source.readValue(Integer.class.getClassLoader());
        this.sortValue = (Integer) source.readValue(Integer.class.getClassLoader());
        this.isMainPicture = (Integer) source.readValue(Integer.class.getClassLoader());
        this.pictureUrl = source.readString();
        this.videoUrl = source.readString();
        this.playTime = source.readString();
        this.merchantProductId = (Long) source.readValue(Long.class.getClassLoader());
        this.itemId = (Long) source.readValue(Long.class.getClassLoader());
        this.clientType = (Integer) source.readValue(Integer.class.getClassLoader());
        this.isVideo = (Boolean) source.readValue(Boolean.class.getClassLoader());

        this.compressPictureUrl = source.readString();
        this.url300x300 = source.readString();
        this.url600x600 = source.readString();
        this.url1300x1300 = source.readString();

    }

    public GoodsBannerBean() {
    }

    protected GoodsBannerBean(Parcel in) {
        this.id = (Long) in.readValue(Long.class.getClassLoader());
        this.type = (Integer) in.readValue(Integer.class.getClassLoader());
        this.sortValue = (Integer) in.readValue(Integer.class.getClassLoader());
        this.isMainPicture = (Integer) in.readValue(Integer.class.getClassLoader());
        this.pictureUrl = in.readString();
        this.videoUrl = in.readString();
        this.playTime = in.readString();
        this.merchantProductId = (Long) in.readValue(Long.class.getClassLoader());
        this.itemId = (Long) in.readValue(Long.class.getClassLoader());
        this.clientType = (Integer) in.readValue(Integer.class.getClassLoader());
        this.isVideo = (Boolean) in.readValue(Boolean.class.getClassLoader());

        this.compressPictureUrl = in.readString();
        this.url300x300 = in.readString();
        this.url600x600 = in.readString();
        this.url1300x1300 = in.readString();
    }

    public static final Parcelable.Creator<GoodsBannerBean> CREATOR = new Parcelable.Creator<GoodsBannerBean>() {
        @Override
        public GoodsBannerBean createFromParcel(Parcel source) {
            return new GoodsBannerBean(source);
        }

        @Override
        public GoodsBannerBean[] newArray(int size) {
            return new GoodsBannerBean[size];
        }
    };
}
