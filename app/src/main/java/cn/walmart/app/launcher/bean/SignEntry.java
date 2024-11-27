package cn.walmart.app.launcher.bean;

/**
 * @author j0d0pdy
 */
public class SignEntry {
    private int entryType;
    private long entryTermsId;
    private int versionNo;

    public int getEntryType() {
        return entryType;
    }

    public void setEntryType(int entryType) {
        this.entryType = entryType;
    }

    public long getEntryTermsId() {
        return entryTermsId;
    }

    public void setEntryTermsId(long entryTermsId) {
        this.entryTermsId = entryTermsId;
    }

    public int getVersionNo() {
        return versionNo;
    }

    public void setVersionNo(int versionNo) {
        this.versionNo = versionNo;
    }
}
