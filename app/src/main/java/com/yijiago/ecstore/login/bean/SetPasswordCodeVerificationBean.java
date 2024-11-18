/**
 * Copyright 2020 bejson.com
 */
package com.yijiago.ecstore.login.bean;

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