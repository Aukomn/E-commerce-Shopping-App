package cn.walmart.app.wemother.shop.shopdetails.bean;

import cn.walmart.app.wemother.shop.bean.PromotionBean;

import java.util.ArrayList;
import java.util.List;

/**
 * 作者：张海清
 * 促销信息标签
 */
public class PromotionIcon {

    private String iconText;//促销类型说明
    private String iconUrl;
    private String bgColor;
    private String fontColor;
    private String description;//促销描述
    private String ruleDesc;
    private String promotionName;//营销活动名称
    private int weight;
    private int promotionType;//营销活动类型
    private String promotionId;
    private double captainCommission;//团长佣金
    private double selfCommission;//自购佣金
    private long startTime;
    private long endTime;
    private int promType;//营销活动type

    public int getPromType() {
        return promType;
    }

    public void setPromType(int promType) {
        this.promType = promType;
    }

    public double getCaptainCommission() {
        return captainCommission;
    }

    public void setCaptainCommission(double captainCommission) {
        this.captainCommission = captainCommission;
    }

    public double getSelfCommission() {
        return selfCommission;
    }

    public void setSelfCommission(double selfCommission) {
        this.selfCommission = selfCommission;
    }

    public String getPromotionId() {
        return promotionId;
    }

    public void setPromotionId(String promotionId) {
        this.promotionId = promotionId;
    }

    private final List<PromotionBean> promotions = new ArrayList<>();

    public String getPromotionName() {
        return promotionName;
    }

    public void setPromotionName(String promotionName) {
        this.promotionName = promotionName;
    }

    public List<PromotionBean> getPromotions() {
        return promotions;
    }

    public int getPromotionType() {
        return promotionType;
    }

    public void setPromotionType(int promotionType) {
        this.promotionType = promotionType;
    }

    public void setIconText(String iconText) {
        this.iconText = iconText;
    }

    public String getIconText() {
        return iconText;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setBgColor(String bgColor) {
        this.bgColor = bgColor;
    }

    public String getBgColor() {
        return bgColor;
    }

    public void setFontColor(String fontColor) {
        this.fontColor = fontColor;
    }

    public String getFontColor() {
        return fontColor;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }
}
