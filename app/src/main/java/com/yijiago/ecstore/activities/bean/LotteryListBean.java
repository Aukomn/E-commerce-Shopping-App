package com.yijiago.ecstore.activities.bean;

import java.util.List;

public class LotteryListBean {

    private String code;
    private String message;
    private String errMsg;
    private Data data;
    private String stackTrace;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public void setErrMsg(String errMsg) {
        this.errMsg = errMsg;
    }
    public String getErrMsg() {
        return errMsg;
    }

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }
    public String getStackTrace() {
        return stackTrace;
    }

    public static class LotteryAwardsPOList {

        private long id;
        private String createUserid;
        private String createUsername;
        private long createTime;
        private String serverIp;
        private String companyId;
        private String isDeleted;
        private String versionNo;
        private String updateUserid;
        private String updateUsername;
        private String updateTime;
        private String exchangeAddress;
        private int dayLimit;
        private int remainNum;
        private long themeRefId;
        private int awardsLevel;
        private int winningNum;
        private int winningRate;
        private String awardsName;
        private String awardsPicUrl;
        private int awardsCategory;
        private String awardsRefId;
        private String awardsRefName;
        private String awardsRefPicUrl;
        private int awardsRefNum;
        private String isAvailable;
        private String createUserip;
        private String createUsermac;
        private String createTimeDb;
        private String updateUserip;
        private String updateUsermac;
        private String updateTimeDb;
        private String clientVersionno;
        public void setId(long id) {
            this.id = id;
        }
        public long getId() {
            return id;
        }

        public void setCreateUserid(String createUserid) {
            this.createUserid = createUserid;
        }
        public String getCreateUserid() {
            return createUserid;
        }

        public void setCreateUsername(String createUsername) {
            this.createUsername = createUsername;
        }
        public String getCreateUsername() {
            return createUsername;
        }

        public void setCreateTime(long createTime) {
            this.createTime = createTime;
        }
        public long getCreateTime() {
            return createTime;
        }

        public void setServerIp(String serverIp) {
            this.serverIp = serverIp;
        }
        public String getServerIp() {
            return serverIp;
        }

        public void setCompanyId(String companyId) {
            this.companyId = companyId;
        }
        public String getCompanyId() {
            return companyId;
        }

        public void setIsDeleted(String isDeleted) {
            this.isDeleted = isDeleted;
        }
        public String getIsDeleted() {
            return isDeleted;
        }

        public void setVersionNo(String versionNo) {
            this.versionNo = versionNo;
        }
        public String getVersionNo() {
            return versionNo;
        }

        public void setUpdateUserid(String updateUserid) {
            this.updateUserid = updateUserid;
        }
        public String getUpdateUserid() {
            return updateUserid;
        }

        public void setUpdateUsername(String updateUsername) {
            this.updateUsername = updateUsername;
        }
        public String getUpdateUsername() {
            return updateUsername;
        }

        public void setUpdateTime(String updateTime) {
            this.updateTime = updateTime;
        }
        public String getUpdateTime() {
            return updateTime;
        }

        public void setExchangeAddress(String exchangeAddress) {
            this.exchangeAddress = exchangeAddress;
        }
        public String getExchangeAddress() {
            return exchangeAddress;
        }

        public void setDayLimit(int dayLimit) {
            this.dayLimit = dayLimit;
        }
        public int getDayLimit() {
            return dayLimit;
        }

        public void setRemainNum(int remainNum) {
            this.remainNum = remainNum;
        }
        public int getRemainNum() {
            return remainNum;
        }

        public void setThemeRefId(long themeRefId) {
            this.themeRefId = themeRefId;
        }
        public long getThemeRefId() {
            return themeRefId;
        }

        public void setAwardsLevel(int awardsLevel) {
            this.awardsLevel = awardsLevel;
        }
        public int getAwardsLevel() {
            return awardsLevel;
        }

        public void setWinningNum(int winningNum) {
            this.winningNum = winningNum;
        }
        public int getWinningNum() {
            return winningNum;
        }

        public void setWinningRate(int winningRate) {
            this.winningRate = winningRate;
        }
        public int getWinningRate() {
            return winningRate;
        }

        public void setAwardsName(String awardsName) {
            this.awardsName = awardsName;
        }
        public String getAwardsName() {
            return awardsName;
        }

        public void setAwardsPicUrl(String awardsPicUrl) {
            this.awardsPicUrl = awardsPicUrl;
        }
        public String getAwardsPicUrl() {
            return awardsPicUrl;
        }

        public void setAwardsCategory(int awardsCategory) {
            this.awardsCategory = awardsCategory;
        }
        public int getAwardsCategory() {
            return awardsCategory;
        }

        public void setAwardsRefId(String awardsRefId) {
            this.awardsRefId = awardsRefId;
        }
        public String getAwardsRefId() {
            return awardsRefId;
        }

        public void setAwardsRefName(String awardsRefName) {
            this.awardsRefName = awardsRefName;
        }
        public String getAwardsRefName() {
            return awardsRefName;
        }

        public void setAwardsRefPicUrl(String awardsRefPicUrl) {
            this.awardsRefPicUrl = awardsRefPicUrl;
        }
        public String getAwardsRefPicUrl() {
            return awardsRefPicUrl;
        }

        public void setAwardsRefNum(int awardsRefNum) {
            this.awardsRefNum = awardsRefNum;
        }
        public int getAwardsRefNum() {
            return awardsRefNum;
        }

        public void setIsAvailable(String isAvailable) {
            this.isAvailable = isAvailable;
        }
        public String getIsAvailable() {
            return isAvailable;
        }

        public void setCreateUserip(String createUserip) {
            this.createUserip = createUserip;
        }
        public String getCreateUserip() {
            return createUserip;
        }

        public void setCreateUsermac(String createUsermac) {
            this.createUsermac = createUsermac;
        }
        public String getCreateUsermac() {
            return createUsermac;
        }

        public void setCreateTimeDb(String createTimeDb) {
            this.createTimeDb = createTimeDb;
        }
        public String getCreateTimeDb() {
            return createTimeDb;
        }

        public void setUpdateUserip(String updateUserip) {
            this.updateUserip = updateUserip;
        }
        public String getUpdateUserip() {
            return updateUserip;
        }

        public void setUpdateUsermac(String updateUsermac) {
            this.updateUsermac = updateUsermac;
        }
        public String getUpdateUsermac() {
            return updateUsermac;
        }

        public void setUpdateTimeDb(String updateTimeDb) {
            this.updateTimeDb = updateTimeDb;
        }
        public String getUpdateTimeDb() {
            return updateTimeDb;
        }

        public void setClientVersionno(String clientVersionno) {
            this.clientVersionno = clientVersionno;
        }
        public String getClientVersionno() {
            return clientVersionno;
        }

    }

    public static class Data {

        private List<LotteryAwardsPOList> lotteryAwardsPOList;
        private long themeRefId;
        private int luckNum;
        private String topPoster;
        private String background;
        private String pendant;
        private String popTips;
        private String turntable;
        public void setLotteryAwardsPOList(List<LotteryAwardsPOList> lotteryAwardsPOList) {
            this.lotteryAwardsPOList = lotteryAwardsPOList;
        }
        public List<LotteryAwardsPOList> getLotteryAwardsPOList() {
            return lotteryAwardsPOList;
        }

        public void setThemeRefId(long themeRefId) {
            this.themeRefId = themeRefId;
        }
        public long getThemeRefId() {
            return themeRefId;
        }

        public void setLuckNum(int luckNum) {
            this.luckNum = luckNum;
        }
        public int getLuckNum() {
            return luckNum;
        }

        public void setTopPoster(String topPoster) {
            this.topPoster = topPoster;
        }
        public String getTopPoster() {
            return topPoster;
        }

        public void setBackground(String background) {
            this.background = background;
        }
        public String getBackground() {
            return background;
        }

        public void setPendant(String pendant) {
            this.pendant = pendant;
        }
        public String getPendant() {
            return pendant;
        }

        public void setPopTips(String popTips) {
            this.popTips = popTips;
        }
        public String getPopTips() {
            return popTips;
        }

        public void setTurntable(String turntable) {
            this.turntable = turntable;
        }
        public String getTurntable() {
            return turntable;
        }

    }

}
