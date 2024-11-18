package com.yijiago.ecstore.platform.usercenter.bean;

public class CertificationBean {
    private Long authTime;
    private Object companyId;
    private Integer id;
    private String identityCardImg1;
    private String identityCardImg2;
    private String identityCardNumber;
    private Integer isDeleted;
    private String realName;
    private Object ucUserAddressId;
    private Long userId;

    public Long getAuthTime() {
        return authTime;
    }

    public void setAuthTime(Long authTime) {
        this.authTime = authTime;
    }

    public Object getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Object companyId) {
        this.companyId = companyId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getIdentityCardImg1() {
        return identityCardImg1;
    }

    public void setIdentityCardImg1(String identityCardImg1) {
        this.identityCardImg1 = identityCardImg1;
    }

    public String getIdentityCardImg2() {
        return identityCardImg2;
    }

    public void setIdentityCardImg2(String identityCardImg2) {
        this.identityCardImg2 = identityCardImg2;
    }

    public String getIdentityCardNumber() {
        return identityCardNumber;
    }

    public void setIdentityCardNumber(String identityCardNumber) {
        this.identityCardNumber = identityCardNumber;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public Object getUcUserAddressId() {
        return ucUserAddressId;
    }

    public void setUcUserAddressId(Object ucUserAddressId) {
        this.ucUserAddressId = ucUserAddressId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
