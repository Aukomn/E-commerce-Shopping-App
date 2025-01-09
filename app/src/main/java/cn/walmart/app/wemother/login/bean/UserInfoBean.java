package cn.walmart.app.wemother.login.bean;

public class UserInfoBean {
    private String code;
    private Data data;

    public boolean isSuccessful() {
        return "0".equals(code);
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public Data getData() {
        if (data == null){
            data = new Data();
        }
        return data;
    }

    public static class Data {

        private UserInfo userInfo;

        public void setUserInfo(UserInfo userInfo) {
            this.userInfo = userInfo;
        }

        public UserInfo getUserInfo() {
            return userInfo;
        }

    }

    public static class UserInfo {

        private String id;
        private String headPicUrl;
        private long identityTypeCode;
        private int memberNumber;
        private String mobile;
        private boolean newMember;
        private String nickname;
        private int sex;
        private String userId;
        private long birthday;
        private String realName;
        private String userAddress;
        private String extField1;

        public String getExtField1() {
            return extField1;
        }

        public void setExtField1(String extField1) {
            this.extField1 = extField1;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public void setUserAddress(String userAddress) {
            this.userAddress = userAddress;
        }

        public String getUserAddress() {
            return userAddress;
        }

        public void setRealName(String realName) {
            this.realName = realName;
        }

        public String getRealName() {
            return realName;
        }

        public void setBirthday(long birthday) {
            this.birthday = birthday;
        }

        public long getBirthday() {
            return birthday;
        }

        public void setHeadPicUrl(String headPicUrl) {
            this.headPicUrl = headPicUrl;
        }

        public String getHeadPicUrl() {
            return headPicUrl;
        }

        public void setIdentityTypeCode(long identityTypeCode) {
            this.identityTypeCode = identityTypeCode;
        }

        public long getIdentityTypeCode() {
            return identityTypeCode;
        }

        public void setMemberNumber(int memberNumber) {
            this.memberNumber = memberNumber;
        }

        public int getMemberNumber() {
            return memberNumber;
        }

        public void setMobile(String mobile) {
            this.mobile = mobile;
        }

        public String getMobile() {
            return mobile;
        }

        public void setNewMember(boolean newMember) {
            this.newMember = newMember;
        }

        public boolean getNewMember() {
            return newMember;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getNickname() {
            return nickname;
        }

        public void setSex(int sex) {
            this.sex = sex;
        }

        public int getSex() {
            return sex;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public String getUserId() {
            return userId;
        }

    }

}
