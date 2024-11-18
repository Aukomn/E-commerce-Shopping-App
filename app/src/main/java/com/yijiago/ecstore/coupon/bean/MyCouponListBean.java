package com.yijiago.ecstore.coupon.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.List;

public class MyCouponListBean {

    private List<CouponItemBean> canUseCouponList;
    private int canUserCount;
    private int count;
    private int expiredCount;
    private List<CouponItemBean> expiredCouponList;
    private int inactiveCount;
    private List<CouponItemBean> inactiveCouponList;
    private int offLineCount;
    private List<CouponItemBean> offLineCouponList;
    private List<CouponItemBean> shareCouponList;
    private int sharedCount;
    private int universalCount;
    private List<CouponItemBean> universalCouponList;
    private int usedCount;
    private List<CouponItemBean> usedCouponList;

    public void setCanUseCouponList(List<CouponItemBean> canUseCouponList) {
        this.canUseCouponList = canUseCouponList;
    }

    public List<CouponItemBean> getCanUseCouponList() {
        return canUseCouponList;
    }

    public void setCanUserCount(int canUserCount) {
        this.canUserCount = canUserCount;
    }

    public int getCanUserCount() {
        return canUserCount;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getCount() {
        return count;
    }

    public void setExpiredCount(int expiredCount) {
        this.expiredCount = expiredCount;
    }

    public int getExpiredCount() {
        return expiredCount;
    }

    public void setExpiredCouponList(List<CouponItemBean> expiredCouponList) {
        this.expiredCouponList = expiredCouponList;
    }

    public List<CouponItemBean> getExpiredCouponList() {
        return expiredCouponList;
    }

    public void setInactiveCount(int inactiveCount) {
        this.inactiveCount = inactiveCount;
    }

    public int getInactiveCount() {
        return inactiveCount;
    }

    public void setInactiveCouponList(List<CouponItemBean> inactiveCouponList) {
        this.inactiveCouponList = inactiveCouponList;
    }

    public List<CouponItemBean> getInactiveCouponList() {
        return inactiveCouponList;
    }

    public void setOffLineCount(int offLineCount) {
        this.offLineCount = offLineCount;
    }

    public int getOffLineCount() {
        return offLineCount;
    }

    public void setOffLineCouponList(List<CouponItemBean> offLineCouponList) {
        this.offLineCouponList = offLineCouponList;
    }

    public List<CouponItemBean> getOffLineCouponList() {
        return offLineCouponList;
    }

    public void setShareCouponList(List<CouponItemBean> shareCouponList) {
        this.shareCouponList = shareCouponList;
    }

    public List<CouponItemBean> getShareCouponList() {
        return shareCouponList;
    }

    public void setSharedCount(int sharedCount) {
        this.sharedCount = sharedCount;
    }

    public int getSharedCount() {
        return sharedCount;
    }

    public void setUniversalCount(int universalCount) {
        this.universalCount = universalCount;
    }

    public int getUniversalCount() {
        return universalCount;
    }

    public void setUniversalCouponList(List<CouponItemBean> universalCouponList) {
        this.universalCouponList = universalCouponList;
    }

    public List<CouponItemBean> getUniversalCouponList() {
        return universalCouponList;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public void setUsedCouponList(List<CouponItemBean> usedCouponList) {
        this.usedCouponList = usedCouponList;
    }

    public List<CouponItemBean> getUsedCouponList() {
        return usedCouponList;
    }
}