package cn.walmart.app.detail.entity;

import android.os.Parcel;
import android.os.Parcelable;

public class EvaluateTag implements Parcelable {

    private Long key;
    private Long evaluateTagId;
    private String evaluateTagName;
    private Integer count;

    public Long getKey() {
        return key;
    }

    public void setKey(Long key) {
        this.key = key;
    }

    public Long getEvaluateTagId() {
        return evaluateTagId;
    }

    public void setEvaluateTagId(Long evaluateTagId) {
        this.evaluateTagId = evaluateTagId;
    }

    public String getEvaluateTagName() {
        return evaluateTagName;
    }

    public void setEvaluateTagName(String evaluateTagName) {
        this.evaluateTagName = evaluateTagName;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeValue(this.key);
        dest.writeValue(this.evaluateTagId);
        dest.writeString(this.evaluateTagName);
        dest.writeValue(this.count);
    }

    public void readFromParcel(Parcel source) {
        this.key = (Long) source.readValue(Long.class.getClassLoader());
        this.evaluateTagId = (Long) source.readValue(Long.class.getClassLoader());
        this.evaluateTagName = source.readString();
        this.count = (Integer) source.readValue(Integer.class.getClassLoader());
    }

    public EvaluateTag() {
    }

    protected EvaluateTag(Parcel in) {
        this.key = (Long) in.readValue(Long.class.getClassLoader());
        this.evaluateTagId = (Long) in.readValue(Long.class.getClassLoader());
        this.evaluateTagName = in.readString();
        this.count = (Integer) in.readValue(Integer.class.getClassLoader());
    }

    public static final Parcelable.Creator<EvaluateTag> CREATOR = new Parcelable.Creator<EvaluateTag>() {
        @Override
        public EvaluateTag createFromParcel(Parcel source) {
            return new EvaluateTag(source);
        }

        @Override
        public EvaluateTag[] newArray(int size) {
            return new EvaluateTag[size];
        }
    };
}
