package cn.walmart.app.wemhome.bean;

import java.util.List;

/**
 * 首页接口数据
 */
public class ReleasePageBean {

    public static final int TYPE_SUPERMARKETS = 1;//超市到家
    public static final int TYPE_FOOD = 2;//餐饮到家
    public static final int TYPE_DRUG = 3;//医药到家
    public static final int TYPE_GLOBAL = 4;//全球购
    public static final int TYPE_CHOICE = 5;//精选好货
    public static final int TYPE_MALL = 6;//商圈首页
    public static final int TYPE_MARKETING = 7;//营销页
    public static final int TYPE_CONSULTATION_DETAILS = 8;//资讯详情页
    public static final int TYPE_SHOP_MARKETING = 9;//店铺营销页
    private long id;
    private List<ModuleListBean> moduleList;

    private String typeStr;

    private String name;

    private String tradeName;

    private String backTopJson;

    private String bgColor;
    private String bgImg;

    private String displayTitle;

    private String sharePosters;

    private String shareImg;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getBgImg() {
        return bgImg;
    }

    public void setBgImg(String bgImg) {
        this.bgImg = bgImg;
    }

    public String getSharePosters() {
        return sharePosters;
    }

    public void setSharePosters(String sharePosters) {
        this.sharePosters = sharePosters;
    }

    public String getShareImg() {
        return shareImg;
    }

    public void setShareImg(String shareImg) {
        this.shareImg = shareImg;
    }

    public String getDisplayTitle() {
        return displayTitle;
    }

    public void setDisplayTitle(String displayTitle) {
        this.displayTitle = displayTitle;
    }

    public String getBgColor() {
        return bgColor;
    }

    public void setBgColor(String bgColor) {
        this.bgColor = bgColor;
    }

    public List<ModuleListBean> getModuleList() {
        return moduleList;
    }

    public void setModuleList(List<ModuleListBean> moduleList) {
        this.moduleList = moduleList;
    }

    public String getTypeStr() {
        return typeStr;
    }

    public void setTypeStr(String typeStr) {
        this.typeStr = typeStr;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTradeName() {
        return tradeName;
    }

    public void setTradeName(String tradeName) {
        this.tradeName = tradeName;
    }

    public String getBackTopJson() {
        return backTopJson;
    }

    public void setBackTopJson(String backTopJson) {
        this.backTopJson = backTopJson;
    }

    public int getCmsType() {
        switch (typeStr) {
            case "超市到家首页":
                return TYPE_SUPERMARKETS;
            case "餐饮外卖首页":
                return TYPE_FOOD;
            case "医药到家首页":
                return TYPE_DRUG;
            case "全球购首页":
                return TYPE_GLOBAL;
            case "精选好货首页":
                return TYPE_CHOICE;
            case "商圈首页":
                return TYPE_MALL;
            case "营销页":
                return TYPE_MARKETING;
            case "资讯详情页":
                return TYPE_CONSULTATION_DETAILS;
            case "店铺营销页":
                return TYPE_SHOP_MARKETING;

        }
        return TYPE_SUPERMARKETS;
    }

    public String getCmsTitle() {
        switch (typeStr) {
            case "超市到家首页":
                return "超市到家";
            case "餐饮外卖首页":
                return "餐饮外卖";
            case "医药到家首页":
                return "医药到家";
            case "全球购首页":
                return "全球购";
            case "精选好货首页":
                return "精选好货";
            case "商圈首页":
                return "商圈";
            case "营销页":
            case "资讯详情页":
            case "店铺营销页":
                return name;
        }
        return "超市到家";
    }

    public static class ModuleListBean {
        private long companyId;
        private long createTime;
        private String createUserid;
        private String createUsername;
        private int dataType;
        private long endDate;
        private long id;
        private int isDeleted;
        private String name;
        private long pageId;
        private String remark;
        private int renderType;
        private int sortValue;
        private long startDate;
        private int status;
        private String templateCode;
        private TemplateVariableBean templateVariable;
        private String updateTime;
        private String updateUserid;
        private String updateUsername;
        private String pageBgColor;
        private boolean showChoice;
        private boolean showYun;
        private String groupKeys;
        private String displayTitle;

        public String getGroupKeys() {
            return groupKeys;
        }

        public void setGroupKeys(String groupKeys) {
            this.groupKeys = groupKeys;
        }

        public boolean getShowYun() {
            return showYun;
        }

        public void setShowYun(boolean showYun) {
            this.showYun = showYun;
        }

        public boolean getShowChoice() {
            return showChoice;
        }

        public void setShowChoice(boolean showChoice) {
            this.showChoice = showChoice;
        }

        public String getPageBgColor() {
            return pageBgColor;
        }

        public void setPageBgColor(String pageBgColor) {
            this.pageBgColor = pageBgColor;
        }

        public void setCompanyId(long companyId) {
            this.companyId = companyId;
        }

        public long getCompanyId() {
            return companyId;
        }

        public void setCreateTime(long createTime) {
            this.createTime = createTime;
        }

        public long getCreateTime() {
            return createTime;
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

        public void setDataType(int dataType) {
            this.dataType = dataType;
        }

        public int getDataType() {
            return dataType;
        }

        public void setEndDate(long endDate) {
            this.endDate = endDate;
        }

        public long getEndDate() {
            return endDate;
        }

        public void setId(long id) {
            this.id = id;
        }

        public long getId() {
            return id;
        }

        public void setIsDeleted(int isDeleted) {
            this.isDeleted = isDeleted;
        }

        public int getIsDeleted() {
            return isDeleted;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public void setPageId(long pageId) {
            this.pageId = pageId;
        }

        public long getPageId() {
            return pageId;
        }

        public void setRemark(String remark) {
            this.remark = remark;
        }

        public String getRemark() {
            return remark;
        }

        public void setRenderType(int renderType) {
            this.renderType = renderType;
        }

        public int getRenderType() {
            return renderType;
        }

        public void setSortValue(int sortValue) {
            this.sortValue = sortValue;
        }

        public int getSortValue() {
            return sortValue;
        }

        public void setStartDate(long startDate) {
            this.startDate = startDate;
        }

        public long getStartDate() {
            return startDate;
        }

        public void setStatus(int status) {
            this.status = status;
        }

        public int getStatus() {
            return status;
        }

        public void setTemplateCode(String templateCode) {
            this.templateCode = templateCode;
        }

        public String getTemplateCode() {
            return templateCode;
        }

        public void setTemplateVariable(TemplateVariableBean templateVariable) {
            this.templateVariable = templateVariable;
        }

        public TemplateVariableBean getTemplateVariable() {
            return templateVariable;
        }

        public void setUpdateTime(String updateTime) {
            this.updateTime = updateTime;
        }

        public String getUpdateTime() {
            return updateTime;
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

        public String getDisplayTitle() {
            return displayTitle;
        }

        public void setDisplayTitle(String displayTitle) {
            this.displayTitle = displayTitle;
        }
    }

}
