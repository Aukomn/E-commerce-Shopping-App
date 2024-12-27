package cn.walmart.app.wemother.goods.detail.model;

public class Standard {

    private String image;

    private boolean enable = true;

    private boolean check;
    private boolean stockZero;

    private String mainAttrValueId;
    private String attrValueId;
    private String attrValueName;

    private String mpId;

    public Standard(String attrValueId, String attrValueName, String mpId) {
        this.attrValueId = attrValueId;
        this.attrValueName = attrValueName;
        this.mpId = mpId;
    }

    public Standard(String mainAttrValueId, String attrValueId, String attrValueName, String mpId) {
        this.mainAttrValueId = mainAttrValueId;
        this.attrValueId = attrValueId;
        this.attrValueName = attrValueName;
        this.mpId = mpId;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public boolean isEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }

    public boolean isCheck() {
        return check;
    }

    public void setCheck(boolean check) {
        this.check = check;
    }

    public boolean isStockZero() {
        return stockZero;
    }

    public void setStockZero(boolean stockZero) {
        this.stockZero = stockZero;
    }

    public String getMainAttrValueId() {
        return mainAttrValueId;
    }

    public void setMainAttrValueId(String mainAttrValueId) {
        this.mainAttrValueId = mainAttrValueId;
    }

    public String getAttrValueId() {
        return attrValueId;
    }

    public void setAttrValueId(String attrValueId) {
        this.attrValueId = attrValueId;
    }

    public String getAttrValueName() {
        return attrValueName;
    }

    public void setAttrValueName(String attrValueName) {
        this.attrValueName = attrValueName;
    }

    public String getMpId() {
        return mpId;
    }

    public void setMpId(String mpId) {
        this.mpId = mpId;
    }
}
