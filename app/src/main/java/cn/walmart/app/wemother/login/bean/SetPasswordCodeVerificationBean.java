/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemother.login.bean;

public class SetPasswordCodeVerificationBean {

    private String code;
    private String verificationSign;

    public void setCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public void setVerificationSign(String verificationSign) {
        this.verificationSign = verificationSign;
    }

    public String getVerificationSign() {
        return verificationSign;
    }

}