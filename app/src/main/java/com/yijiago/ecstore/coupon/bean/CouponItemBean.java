package com.yijiago.ecstore.coupon.bean;

import android.graphics.Color;
import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;

import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.utils.ColorUtil;

import java.util.List;

/**
 * 创建时间：2021/8/4
 * 作者：张海清
 */
public class CouponItemBean implements Parcelable {
    private String couponThemeId;
    private String themeTitle;
    private int effdateCalcMethod;
    private long startTime;
    private long endTime;
    private String effDays;
    private int couponDiscountType;
    private double couponAmount;
    private String couponDiscount;
    private double couponValue;
    private int individualLimit;
    private int useLimit;
    private int totalLimit;
    private int drawedCoupons;
    private int overFlg;
    private int userOverFlg;
    private String useUpLimit;
    private String couponUnit;
    private long realCouponThemeId;
    private int receiveStatus;
    private String merchantId;
    private int themeType;
    private String themeDesc;
    private String userDayOverFlg;
    private String merchantIds;
    private int couponDeductionType;//1表示运费券
    private String useRule;
    private int isStarted;
    private List<String> releaseChannels;
    private String weekDay;
    private String timeSlot;
    private String fTypeId;
    private int hasLast;
    private int hasUniversal;
    private int hasRandom;//是否随机金额：0、否，1、是
    private String couponThreshold;
    private String eventId;
    private String storeNames;
    private int applicablePlatform;
    private int canShare;
    private int canUseCounpon;
    private List<String> channelCodes;
    private String couponCode;
    private long couponId;
    private int couponLimitType;
    private int couponUseType;
    private double couponValueNow;
    private String endTimeStr;
    private String merchantName;
    private String moneyRule;
    private int overDate;
    private String payLimitStr;
    private String refDescription;
    private String startTimeStr;
    private long themeId;
    private int type;
    private int useRange;
    private List<String> userPayLimit;
    private int payForVirtual;//1表示买单券
    private boolean canSelect;
    private double couponActuallyShareAmount;
    private double useNum;
    private int selected;
    private int isAvailable = 1;//1表示可用
    public int isSuperposition;//1表示该券可叠加，=0表示不可叠加
    public int superpositionNum;//表示该券活动配置的最多可叠加的次数
    public int maxSuperpositionNum;//表示该订单在同类型可叠加券数量

    public int getIsSuperposition() {
        return isSuperposition;
    }

    public void setIsSuperposition(int isSuperposition) {
        this.isSuperposition = isSuperposition;
    }

    public int getSuperpositionNum() {
        return superpositionNum;
    }

    public void setSuperpositionNum(int superpositionNum) {
        this.superpositionNum = superpositionNum;
    }

    public int getMaxSuperpositionNum() {
        return maxSuperpositionNum;
    }

    public void setMaxSuperpositionNum(int maxSuperpositionNum) {
        this.maxSuperpositionNum = maxSuperpositionNum;
    }

    public boolean isCanSelect() {
        return canSelect;
    }

    public void setCanSelect(boolean canSelect) {
        this.canSelect = canSelect;
    }

    public double getCouponActuallyShareAmount() {
        return couponActuallyShareAmount;
    }

    public void setCouponActuallyShareAmount(double couponActuallyShareAmount) {
        this.couponActuallyShareAmount = couponActuallyShareAmount;
    }

    public double getUseNum() {
        return useNum;
    }

    public void setUseNum(double useNum) {
        this.useNum = useNum;
    }

    public int getSelected() {
        return selected;
    }

    public void setSelected(int selected) {
        this.selected = selected;
    }

    public int getIsAvailable() {
        return isAvailable;
    }

    public void setIsAvailable(int isAvailable) {
        this.isAvailable = isAvailable;
    }

    public String getCouponThemeId() {
        return couponThemeId;
    }

    public void setCouponThemeId(String couponThemeId) {
        this.couponThemeId = couponThemeId;
    }

    public String getThemeTitle() {
        return themeTitle;
    }

    public void setThemeTitle(String themeTitle) {
        this.themeTitle = themeTitle;
    }

    public int getEffdateCalcMethod() {
        return effdateCalcMethod;
    }

    public void setEffdateCalcMethod(int effdateCalcMethod) {
        this.effdateCalcMethod = effdateCalcMethod;
    }

    public long getStartTime() {
        return startTime;
    }

    /**
     * 是否可以领取优惠券
     */
    public boolean getIsGetCoupon() {
        boolean getState;
        if (receiveStatus == 1) {
            getState = true;
        } else {//其他情况默认为已领取
            getState = false;
        }
        return getState;
    }

    public String getCouponGetState() {
        String getState = "";
        if (receiveStatus == 1) {
            getState = "立即领取";
        } else if (receiveStatus == 2) {
            getState = "已领完";
        } else {//其他情况默认为已领取
            getState = "已领取";
        }
        return getState;
    }

    public int getCouponColor() {
        int color = Color.RED;
        if (getIsGetCoupon()) {
            color = ColorUtil.hex2Int("#FF4050", Color.RED);
        } else {
            color = ColorUtil.hex2Int("#BABABA", Color.RED);
        }
        return color;
    }

    public int getOfflineCouponColor() {
        int color = Color.RED;
        if (getIsGetCoupon()) {
            color = ColorUtil.hex2Int("#ffffff", Color.WHITE);
        } else {
            color = ColorUtil.hex2Int("#BABABA", Color.RED);
        }
        return color;
    }

    /**
     * 判断优惠券是否可以使用
     *
     * @param
     * @return
     */
    public boolean isCouponsEnable() {
        return isAvailable == 1;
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

    public String getEffDays() {
        return effDays;
    }

    public void setEffDays(String effDays) {
        this.effDays = effDays;
    }

    public int getCouponDiscountType() {
        return couponDiscountType;
    }

    public void setCouponDiscountType(int couponDiscountType) {
        this.couponDiscountType = couponDiscountType;
    }

    public double getCouponAmount() {
        return couponAmount;
    }

    public void setCouponAmount(double couponAmount) {
        this.couponAmount = couponAmount;
    }

    public String getCouponDiscount() {
        return couponDiscount;
    }

    public void setCouponDiscount(String couponDiscount) {
        this.couponDiscount = couponDiscount;
    }

    public double getCouponValue() {
        return couponValue;
    }

    public void setCouponValue(double couponValue) {
        this.couponValue = couponValue;
    }

    public int getIndividualLimit() {
        return individualLimit;
    }

    public void setIndividualLimit(int individualLimit) {
        this.individualLimit = individualLimit;
    }

    public int getUseLimit() {
        return useLimit;
    }

    public void setUseLimit(int useLimit) {
        this.useLimit = useLimit;
    }

    public int getTotalLimit() {
        return totalLimit;
    }

    public void setTotalLimit(int totalLimit) {
        this.totalLimit = totalLimit;
    }

    public int getDrawedCoupons() {
        return drawedCoupons;
    }

    public void setDrawedCoupons(int drawedCoupons) {
        this.drawedCoupons = drawedCoupons;
    }

    public int getOverFlg() {
        return overFlg;
    }

    public void setOverFlg(int overFlg) {
        this.overFlg = overFlg;
    }

    public int getUserOverFlg() {
        return userOverFlg;
    }

    public void setUserOverFlg(int userOverFlg) {
        this.userOverFlg = userOverFlg;
    }

    public String getUseUpLimit() {
        return useUpLimit;
    }

    public void setUseUpLimit(String useUpLimit) {
        this.useUpLimit = useUpLimit;
    }

    public String getCouponUnit() {
        return couponUnit;
    }

    public void setCouponUnit(String couponUnit) {
        this.couponUnit = couponUnit;
    }

    public long getRealCouponThemeId() {
        return realCouponThemeId;
    }

    public void setRealCouponThemeId(long realCouponThemeId) {
        this.realCouponThemeId = realCouponThemeId;
    }

    public int getReceiveStatus() {
        return receiveStatus;
    }

    public void setReceiveStatus(int receiveStatus) {
        this.receiveStatus = receiveStatus;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public int getThemeType() {
        return themeType;
    }

    public void setThemeType(int themeType) {
        this.themeType = themeType;
    }

    public String getThemeDesc() {
        return themeDesc;
    }

    public void setThemeDesc(String themeDesc) {
        this.themeDesc = themeDesc;
    }

    public String getUserDayOverFlg() {
        return userDayOverFlg;
    }

    public void setUserDayOverFlg(String userDayOverFlg) {
        this.userDayOverFlg = userDayOverFlg;
    }

    public String getMerchantIds() {
        return merchantIds;
    }

    public void setMerchantIds(String merchantIds) {
        this.merchantIds = merchantIds;
    }

    public int getCouponDeductionType() {
        return couponDeductionType;
    }

    public void setCouponDeductionType(int couponDeductionType) {
        this.couponDeductionType = couponDeductionType;
    }

    public String getUseRule() {
        return useRule;
    }

    public void setUseRule(String useRule) {
        this.useRule = useRule;
    }

    public int getIsStarted() {
        return isStarted;
    }

    public void setIsStarted(int isStarted) {
        this.isStarted = isStarted;
    }

    public List<String> getReleaseChannels() {
        return releaseChannels;
    }

    public void setReleaseChannels(List<String> releaseChannels) {
        this.releaseChannels = releaseChannels;
    }

    public String getWeekDay() {
        return weekDay;
    }

    public void setWeekDay(String weekDay) {
        this.weekDay = weekDay;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getfTypeId() {
        return fTypeId;
    }

    public void setfTypeId(String fTypeId) {
        this.fTypeId = fTypeId;
    }

    public int getHasLast() {
        return hasLast;
    }

    public void setHasLast(int hasLast) {
        this.hasLast = hasLast;
    }

    public int getHasUniversal() {
        return hasUniversal;
    }

    public void setHasUniversal(int hasUniversal) {
        this.hasUniversal = hasUniversal;
    }

    public int getHasRandom() {
        return hasRandom;
    }

    public void setHasRandom(int hasRandom) {
        this.hasRandom = hasRandom;
    }

    public String getCouponThreshold() {
        return couponThreshold;
    }

    public void setCouponThreshold(String couponThreshold) {
        this.couponThreshold = couponThreshold;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getStoreNames() {
        return storeNames;
    }

    public void setStoreNames(String storeNames) {
        this.storeNames = storeNames;
    }

    public int getApplicablePlatform() {
        return applicablePlatform;
    }

    public void setApplicablePlatform(int applicablePlatform) {
        this.applicablePlatform = applicablePlatform;
    }

    public int getCanShare() {
        return canShare;
    }

    public void setCanShare(int canShare) {
        this.canShare = canShare;
    }

    public int getCanUseCounpon() {
        return canUseCounpon;
    }

    public void setCanUseCounpon(int canUseCounpon) {
        this.canUseCounpon = canUseCounpon;
    }

    public List<String> getChannelCodes() {
        return channelCodes;
    }

    public void setChannelCodes(List<String> channelCodes) {
        this.channelCodes = channelCodes;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public long getCouponId() {
        return couponId;
    }

    public void setCouponId(long couponId) {
        this.couponId = couponId;
    }

    public int getCouponLimitType() {
        return couponLimitType;
    }

    public void setCouponLimitType(int couponLimitType) {
        this.couponLimitType = couponLimitType;
    }

    public int getCouponUseType() {
        return couponUseType;
    }

    public void setCouponUseType(int couponUseType) {
        this.couponUseType = couponUseType;
    }

    public double getCouponValueNow() {
        return couponValueNow;
    }

    public void setCouponValueNow(double couponValueNow) {
        this.couponValueNow = couponValueNow;
    }

    public String getEndTimeStr() {
        return endTimeStr;
    }

    public void setEndTimeStr(String endTimeStr) {
        this.endTimeStr = endTimeStr;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public String getMoneyRule() {
        return moneyRule;
    }

    public void setMoneyRule(String moneyRule) {
        this.moneyRule = moneyRule;
    }

    public int getOverDate() {
        return overDate;
    }

    public void setOverDate(int overDate) {
        this.overDate = overDate;
    }

    public String getPayLimitStr() {
        return payLimitStr;
    }

    public void setPayLimitStr(String payLimitStr) {
        this.payLimitStr = payLimitStr;
    }

    public String getRefDescription() {
        return refDescription;
    }

    public void setRefDescription(String refDescription) {
        this.refDescription = refDescription;
    }

    public String getStartTimeStr() {
        return startTimeStr;
    }

    public void setStartTimeStr(String startTimeStr) {
        this.startTimeStr = startTimeStr;
    }

    public long getThemeId() {
        return themeId;
    }

    public void setThemeId(long themeId) {
        this.themeId = themeId;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getUseRange() {
        return useRange;
    }

    public void setUseRange(int useRange) {
        this.useRange = useRange;
    }

    public List<String> getUserPayLimit() {
        return userPayLimit;
    }

    public void setUserPayLimit(List<String> userPayLimit) {
        this.userPayLimit = userPayLimit;
    }

    public int getPayForVirtual() {
        return payForVirtual;
    }

    public void setPayForVirtual(int payForVirtual) {
        this.payForVirtual = payForVirtual;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.couponThemeId);
        dest.writeString(this.themeTitle);
        dest.writeInt(this.effdateCalcMethod);
        dest.writeLong(this.startTime);
        dest.writeLong(this.endTime);
        dest.writeString(this.effDays);
        dest.writeInt(this.couponDiscountType);
        dest.writeDouble(this.couponAmount);
        dest.writeString(this.couponDiscount);
        dest.writeDouble(this.couponValue);
        dest.writeInt(this.individualLimit);
        dest.writeInt(this.useLimit);
        dest.writeInt(this.totalLimit);
        dest.writeInt(this.drawedCoupons);
        dest.writeInt(this.overFlg);
        dest.writeInt(this.userOverFlg);
        dest.writeString(this.useUpLimit);
        dest.writeString(this.couponUnit);
        dest.writeLong(this.realCouponThemeId);
        dest.writeInt(this.receiveStatus);
        dest.writeString(this.merchantId);
        dest.writeInt(this.themeType);
        dest.writeString(this.themeDesc);
        dest.writeString(this.userDayOverFlg);
        dest.writeString(this.merchantIds);
        dest.writeInt(this.couponDeductionType);
        dest.writeString(this.useRule);
        dest.writeInt(this.isStarted);
        dest.writeStringList(this.releaseChannels);
        dest.writeString(this.weekDay);
        dest.writeString(this.timeSlot);
        dest.writeString(this.fTypeId);
        dest.writeInt(this.hasLast);
        dest.writeInt(this.hasUniversal);
        dest.writeInt(this.hasRandom);
        dest.writeString(this.couponThreshold);
        dest.writeString(this.eventId);
        dest.writeString(this.storeNames);
        dest.writeInt(this.applicablePlatform);
        dest.writeInt(this.canShare);
        dest.writeInt(this.canUseCounpon);
        dest.writeStringList(this.channelCodes);
        dest.writeString(this.couponCode);
        dest.writeLong(this.couponId);
        dest.writeInt(this.couponLimitType);
        dest.writeInt(this.couponUseType);
        dest.writeDouble(this.couponValueNow);
        dest.writeString(this.endTimeStr);
        dest.writeString(this.merchantName);
        dest.writeString(this.moneyRule);
        dest.writeInt(this.overDate);
        dest.writeString(this.payLimitStr);
        dest.writeString(this.refDescription);
        dest.writeString(this.startTimeStr);
        dest.writeLong(this.themeId);
        dest.writeInt(this.type);
        dest.writeInt(this.useRange);
        dest.writeStringList(this.userPayLimit);
        dest.writeInt(this.payForVirtual);
        dest.writeByte(this.canSelect ? (byte) 1 : (byte) 0);
        dest.writeDouble(this.couponActuallyShareAmount);
        dest.writeDouble(this.useNum);
        dest.writeInt(this.selected);
        dest.writeInt(this.isAvailable);
    }

    public CouponItemBean() {
    }

    protected CouponItemBean(Parcel in) {
        this.couponThemeId = in.readString();
        this.themeTitle = in.readString();
        this.effdateCalcMethod = in.readInt();
        this.startTime = in.readLong();
        this.endTime = in.readLong();
        this.effDays = in.readString();
        this.couponDiscountType = in.readInt();
        this.couponAmount = in.readDouble();
        this.couponDiscount = in.readString();
        this.couponValue = in.readDouble();
        this.individualLimit = in.readInt();
        this.useLimit = in.readInt();
        this.totalLimit = in.readInt();
        this.drawedCoupons = in.readInt();
        this.overFlg = in.readInt();
        this.userOverFlg = in.readInt();
        this.useUpLimit = in.readString();
        this.couponUnit = in.readString();
        this.realCouponThemeId = in.readLong();
        this.receiveStatus = in.readInt();
        this.merchantId = in.readString();
        this.themeType = in.readInt();
        this.themeDesc = in.readString();
        this.userDayOverFlg = in.readString();
        this.merchantIds = in.readString();
        this.couponDeductionType = in.readInt();
        this.useRule = in.readString();
        this.isStarted = in.readInt();
        this.releaseChannels = in.createStringArrayList();
        this.weekDay = in.readString();
        this.timeSlot = in.readString();
        this.fTypeId = in.readString();
        this.hasLast = in.readInt();
        this.hasUniversal = in.readInt();
        this.hasRandom = in.readInt();
        this.couponThreshold = in.readString();
        this.eventId = in.readString();
        this.storeNames = in.readString();
        this.applicablePlatform = in.readInt();
        this.canShare = in.readInt();
        this.canUseCounpon = in.readInt();
        this.channelCodes = in.createStringArrayList();
        this.couponCode = in.readString();
        this.couponId = in.readLong();
        this.couponLimitType = in.readInt();
        this.couponUseType = in.readInt();
        this.couponValueNow = in.readDouble();
        this.endTimeStr = in.readString();
        this.merchantName = in.readString();
        this.moneyRule = in.readString();
        this.overDate = in.readInt();
        this.payLimitStr = in.readString();
        this.refDescription = in.readString();
        this.startTimeStr = in.readString();
        this.themeId = in.readLong();
        this.type = in.readInt();
        this.useRange = in.readInt();
        this.userPayLimit = in.createStringArrayList();
        this.payForVirtual = in.readInt();
        this.canSelect = in.readByte() != 0;
        this.couponActuallyShareAmount = in.readDouble();
        this.useNum = in.readDouble();
        this.selected = in.readInt();
        this.isAvailable = in.readInt();
    }

    public static final Parcelable.Creator<CouponItemBean> CREATOR = new Parcelable.Creator<CouponItemBean>() {
        @Override
        public CouponItemBean createFromParcel(Parcel source) {
            return new CouponItemBean(source);
        }

        @Override
        public CouponItemBean[] newArray(int size) {
            return new CouponItemBean[size];
        }
    };

    public void init(CouponBean couponBean) {
        setThemeDesc(couponBean.themeDesc);
        setThemeTitle(couponBean.themeTitle);
        setStoreNames(couponBean.storeNames);
        setCouponThreshold(couponBean.couponThreshold);
        setHasLast(couponBean.hasLast);
        setCouponDeductionType(couponBean.couponDeductionType);
        setThemeType(couponBean.themeType);
        setCouponValue(couponBean.couponValue);
        setCouponDiscountType(couponBean.couponDiscountType);
        setEndTime(couponBean.endTime);
        setStartTime(couponBean.startTime);
        setPayForVirtual(couponBean.payForVirtual);
        setCouponValueNow(couponBean.couponValueNow);
    }
}
