package cn.walmart.app.wemother.goods.detail.model;

import android.os.Parcel;
import android.os.Parcelable;

public class CommentShine implements Parcelable {

    private Long mpCommentId;
    private String videoUrl;
    private String videoCover;
    private String pic;

    public Long getMpCommentId() {
        return mpCommentId;
    }

    public void setMpCommentId(Long mpCommentId) {
        this.mpCommentId = mpCommentId;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public String getVideoCover() {
        return videoCover;
    }

    public void setVideoCover(String videoCover) {
        this.videoCover = videoCover;
    }

    public String getPic() {
        return pic;
    }

    public void setPic(String pic) {
        this.pic = pic;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(this.mpCommentId);
        dest.writeString(this.videoUrl);
        dest.writeString(this.videoCover);
        dest.writeString(this.pic);
    }

    public void readFromParcel(Parcel source) {
        this.mpCommentId = (Long) source.readValue(Long.class.getClassLoader());
        this.videoUrl = source.readString();
        this.videoCover = source.readString();
        this.pic = source.readString();
    }

    public CommentShine() {
    }

    protected CommentShine(Parcel in) {
        this.mpCommentId = (Long) in.readValue(Long.class.getClassLoader());
        this.videoUrl = in.readString();
        this.videoCover = in.readString();
        this.pic = in.readString();
    }

    public static final Parcelable.Creator<CommentShine> CREATOR = new Parcelable.Creator<CommentShine>() {
        @Override
        public CommentShine createFromParcel(Parcel source) {
            return new CommentShine(source);
        }

        @Override
        public CommentShine[] newArray(int size) {
            return new CommentShine[size];
        }
    };
}
