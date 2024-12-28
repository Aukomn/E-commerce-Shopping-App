package cn.walmart.app.wemorder.order.service.bean;

import cn.walmart.app.wemorder.order.platform.bean.DiscountVO;

import java.util.LinkedHashMap;
import java.util.List;

public class CouponsInfoVO {

    private Object is_use;
    private int count;
    private int noCount;
    private LinkedHashMap<String, List<DiscountVO>> isList;
    private LinkedHashMap<String, List<DiscountVO>> noList;
    private List<String> use_code;

    public Object getIs_use() {
        return is_use;
    }

    public void setIs_use(Object is_use) {
        this.is_use = is_use;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getNoCount() {
        return noCount;
    }

    public void setNoCount(int noCount) {
        this.noCount = noCount;
    }

    public LinkedHashMap<String, List<DiscountVO>> getIsList() {
        return isList;
    }

    public void setIsList(LinkedHashMap<String, List<DiscountVO>> isList) {
        this.isList = isList;
    }

    public LinkedHashMap<String, List<DiscountVO>> getNoList() {
        return noList;
    }

    public void setNoList(LinkedHashMap<String, List<DiscountVO>> noList) {
        this.noList = noList;
    }

    public List<String> getUse_code() {
        return use_code;
    }

    public void setUse_code(List<String> use_code) {
        this.use_code = use_code;
    }

}
