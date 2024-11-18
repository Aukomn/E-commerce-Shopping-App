package com.yijiago.ecstore.platform.usercenter.bean;

public class HasPayPassWordBean {

    private boolean hasPayPassword;
    private String mobile;
    private String nickname;
    private String payPassword;
    private String paySalt;
    private String paySaltUpdateTime;
    private long userId;
    private String username;
    public void setHasPayPassword(boolean hasPayPassword) {
        this.hasPayPassword = hasPayPassword;
    }
    public boolean getHasPayPassword() {
        return hasPayPassword;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }
    public String getMobile() {
        return mobile;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
    public String getNickname() {
        return nickname;
    }

    public void setPayPassword(String payPassword) {
        this.payPassword = payPassword;
    }
    public String getPayPassword() {
        return payPassword;
    }

    public void setPaySalt(String paySalt) {
        this.paySalt = paySalt;
    }
    public String getPaySalt() {
        return paySalt;
    }

    public void setPaySaltUpdateTime(String paySaltUpdateTime) {
        this.paySaltUpdateTime = paySaltUpdateTime;
    }
    public String getPaySaltUpdateTime() {
        return paySaltUpdateTime;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }
    public long getUserId() {
        return userId;
    }

    public void setUsername(String username) {
        this.username = username;
    }
    public String getUsername() {
        return username;
    }

}