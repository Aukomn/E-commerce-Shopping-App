package cn.walmart.app.wemorder.order.platform.bean;

import com.amap.api.maps2d.model.LatLng;

import java.io.Serializable;

public class AddressVO implements Serializable {

    public boolean isMarkets() {
        return is_sup == 1;
    }

    //是否在服务范围内
    public boolean support;

    //经纬度
    private LatLng latLng;

    public LatLng getLatLng(){
        latLng = new LatLng(getLat(), getLng());
        return latLng;
    }

    /**
     * addr_id : 766816
     * user_id : 123401
     * name : 测试
     * area : 山西省 运城市 垣曲县 辖区内
     * addr : 测量理解下我
     * zip : null
     * tel : null
     * mobile : 15807159115
     * email : null
     * def_addr : 1
     * unit : null
     * is_sup : 0
     * sex : 2
     * lng : null
     * lat : null
     * areas : null
     * areaid : 140000,140800,140827,900674
     * mobile_hide : 158****9115
     */

    private String addr_id;
    private String user_id;
    private String name;
    private String area;
    private String addr;
    private String zip;
    private String tel;
    private String mobile;
    private String email;
    private int def_addr;
    private String unit;
    private int is_sup;
    private int sex;
    private double lng;
    private double lat;
    private String areas;
    private String areaid;
    private String mobile_hide;
    private String addrdetail;

    public String getAddrdetail() {
        return addrdetail;
    }

    public void setAddrdetail(String addrdetail) {
        this.addrdetail = addrdetail;
    }

    public String getAddr_id() {
        return addr_id;
    }

    public void setAddr_id(String addr_id) {
        this.addr_id = addr_id;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getAddr() {
        return addr;
    }

    public void setAddr(String addr) {
        this.addr = addr;
    }

    public String getZip() {
        return zip;
    }

    public void setZip(String zip) {
        this.zip = zip;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getDef_addr() {
        return def_addr;
    }

    public void setDef_addr(int def_addr) {
        this.def_addr = def_addr;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public int getIs_sup() {
        return is_sup;
    }

    public void setIs_sup(int is_sup) {
        this.is_sup = is_sup;
    }

    public int getSex() {
        return sex;
    }

    public void setSex(int sex) {
        this.sex = sex;
    }

    public double getLng() {
        return lng;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public String getAreaid() {
        return areaid;
    }

    public void setAreaid(String areaid) {
        this.areaid = areaid;
    }

    public String getMobile_hide() {
        return mobile_hide;
    }

    public void setMobile_hide(String mobile_hide) {
        this.mobile_hide = mobile_hide;
    }

    public String getAreas() {
        return areas;
    }

    public void setAreas(String areas) {
        this.areas = areas;
    }
}
