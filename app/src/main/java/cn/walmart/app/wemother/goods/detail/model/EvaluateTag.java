package cn.walmart.app.wemother.goods.detail.model;

import android.os.Parcel;
import android.os.Parcelable;

public class EvaluateTag implements Parcelable {

    private Long key;
    private Long evaluateTagId;
    private String evaluateTagName;
    private Integer count;
    private int position;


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

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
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
        dest.writeInt(this.position);
    }

    public EvaluateTag() {
    }

    protected EvaluateTag(Parcel in) {
        this.key = (Long) in.readValue(Long.class.getClassLoader());
        this.evaluateTagId = (Long) in.readValue(Long.class.getClassLoader());
        this.evaluateTagName = in.readString();
        this.count = (Integer) in.readValue(Integer.class.getClassLoader());
        this.position = in.readInt();
    }

    public static final Creator<EvaluateTag> CREATOR = new Creator<EvaluateTag>() {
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
