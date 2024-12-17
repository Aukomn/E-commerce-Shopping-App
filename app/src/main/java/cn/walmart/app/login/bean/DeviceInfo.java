package cn.walmart.app.login.bean;

public class DeviceInfo {

    private String ip;
    private String model;
    private String browser;
    private String systemVersion;
    private String systemType;
    private String timeZone;
    private String sourceType;
    private String sourceParameter;
    private String OS;
    private String brand;
    private String loginAddress;

    public DeviceInfo(String ip,String model,String browser,String systemVersion,String systemType,String timeZone,String sourceType, String sourceParameter,String OS, String brand, String loginAddress) {
        this.ip = ip;
        this.model = model;
        this.browser = browser;
        this.systemVersion = systemVersion;
        this.systemType = systemType;
        this.timeZone = timeZone;
        this.sourceType = sourceType;
        this.sourceParameter = sourceParameter;
        this.OS = OS;
        this.brand = brand;
        this.loginAddress = loginAddress;
    }

    public String getOS() {
        return OS;
    }

    public void setOS(String OS) {
        this.OS = OS;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getLoginAddress() {
        return loginAddress;
    }

    public void setLoginAddress(String loginAddress) {
        this.loginAddress = loginAddress;
    }

}
