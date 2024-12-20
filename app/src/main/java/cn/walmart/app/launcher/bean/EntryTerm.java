package cn.walmart.app.launcher.bean;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

/**
 * @author j0d0pdy
 */
public class EntryTerm implements Parcelable {
    private String content;
    private String note;
    private int entryType;
    private int platform;
    private int versionNo;
    private boolean requireUpdate;
    private long entryTermsId;
    private String title;
    private String fileUrl;

    public EntryTerm() {
    }

    protected EntryTerm(Parcel in) {
        content = in.readString();
        note = in.readString();
        entryType = in.readInt();
        platform = in.readInt();
        versionNo = in.readInt();
        requireUpdate = in.readByte() != 0;
        entryTermsId = in.readLong();
        title = in.readString();
        fileUrl = in.readString();
    }

    public static final Creator<EntryTerm> CREATOR = new Creator<EntryTerm>() {
        @Override
        public EntryTerm createFromParcel(Parcel in) {
            return new EntryTerm(in);
        }

        @Override
        public EntryTerm[] newArray(int size) {
            return new EntryTerm[size];
        }
    };

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public int getEntryType() {
        return entryType;
    }

    public void setEntryType(int entryType) {
        this.entryType = entryType;
    }

    public int getPlatform() {
        return platform;
    }

    public void setPlatform(int platform) {
        this.platform = platform;
    }

    public int getVersionNo() {
        return versionNo;
    }

    public void setVersionNo(int versionNo) {
        this.versionNo = versionNo;
    }

    public boolean isRequireUpdate() {
        return requireUpdate;
    }

    public void setRequireUpdate(boolean requireUpdate) {
        this.requireUpdate = requireUpdate;
    }

    public long getEntryTermsId() {
        return entryTermsId;
    }

    public void setEntryTermsId(long entryTermsId) {
        this.entryTermsId = entryTermsId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(content);
        dest.writeString(note);
        dest.writeInt(entryType);
        dest.writeInt(platform);
        dest.writeInt(versionNo);
        dest.writeByte((byte) (requireUpdate ? 1 : 0));
        dest.writeLong(entryTermsId);
        dest.writeString(title);
        dest.writeString(fileUrl);
    }
}
