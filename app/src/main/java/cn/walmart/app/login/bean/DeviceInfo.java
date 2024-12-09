package cn.walmart.app.login.bean;

public class DeviceInfo {

    private String OS;
    private String brand;
    private String model;
    private String loginAddress;

    public DeviceInfo(String OS, String brand, String model, String loginAddress) {
        this.OS = OS;
        this.brand = brand;
        this.model = model;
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
