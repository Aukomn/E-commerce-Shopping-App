package cn.walmart.app.wemother.login.bean;

public class DeviceInfo {

    private final String ip;
    private String model;
    private final String browser;
    private final String systemVersion;
    private final String systemType;
    private final String timeZone;
    private final String sourceType;
    private final String sourceParameter;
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
