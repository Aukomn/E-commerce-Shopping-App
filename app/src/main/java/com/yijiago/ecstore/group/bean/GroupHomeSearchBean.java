package com.yijiago.ecstore.group.bean;

import java.util.List;

/**
 * ClassName: GroupGoodsListBean
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.group.bean
 * @date 2021/7/1 12:52 AM
 */
public class GroupHomeSearchBean {
    private int companyId;
    private int totalCount;
    private List<GroupSearchListBean> hermesInfoList;

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public List<GroupSearchListBean> getHermesInfoList() {
        return hermesInfoList;
    }

    public void setHermesInfoList(List<GroupSearchListBean> hermesInfoList) {
        this.hermesInfoList = hermesInfoList;
    }
}
