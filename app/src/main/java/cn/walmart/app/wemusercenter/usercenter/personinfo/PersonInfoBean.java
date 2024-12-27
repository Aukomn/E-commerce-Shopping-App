package cn.walmart.app.wemusercenter.usercenter.personinfo;

/**
 * 个人中心信息类
 */
public class PersonInfoBean {

    private String headPicUrl;
    private int sex;
    private Object birthday;
    private String nickname;
    private long id;
    private Object constellation;
    private Object signature;
    private String mobile;
    private Object identityCardNo;
    private Object identityCardName;
    private int identityVerifyStatus;
    private Object identityVerifyFailureNum;
    private String extField1;
    private Object sexStr;

    public String getHeadPicUrl() {
        return headPicUrl;
    }

    public void setHeadPicUrl(String headPicUrl) {
        this.headPicUrl = headPicUrl;
    }

    public int getSex() {
        return sex;
    }

    public void setSex(int sex) {
        this.sex = sex;
    }

    public Object getBirthday() {
        return birthday;
    }

    public void setBirthday(Object birthday) {
        this.birthday = birthday;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Object getConstellation() {
        return constellation;
    }

    public void setConstellation(Object constellation) {
        this.constellation = constellation;
    }

    public Object getSignature() {
        return signature;
    }

    public void setSignature(Object signature) {
        this.signature = signature;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public Object getIdentityCardNo() {
        return identityCardNo;
    }

    public void setIdentityCardNo(Object identityCardNo) {
        this.identityCardNo = identityCardNo;
    }

    public Object getIdentityCardName() {
        return identityCardName;
    }

    public void setIdentityCardName(Object identityCardName) {
        this.identityCardName = identityCardName;
    }

    public int getIdentityVerifyStatus() {
        return identityVerifyStatus;
    }

    public void setIdentityVerifyStatus(int identityVerifyStatus) {
        this.identityVerifyStatus = identityVerifyStatus;
    }

    public Object getIdentityVerifyFailureNum() {
        return identityVerifyFailureNum;
    }

    public void setIdentityVerifyFailureNum(Object identityVerifyFailureNum) {
        this.identityVerifyFailureNum = identityVerifyFailureNum;
    }

    public String getExtField1() {
        return extField1;
    }

    public void setExtField1(String extField1) {
        this.extField1 = extField1;
    }

    public Object getSexStr() {
        return sexStr;
    }

    public void setSexStr(Object sexStr) {
        this.sexStr = sexStr;
    }

    @Override
    public String toString() {
        return "PersonInfoBean{" +
                "headPicUrl='" + headPicUrl + '\'' +
                ", sex=" + sex +
                ", birthday=" + birthday +
                ", nickname='" + nickname + '\'' +
                ", id=" + id +
                ", mobile='" + mobile + '\'' +
                ", sexStr=" + sexStr +
                '}';
    }
}
