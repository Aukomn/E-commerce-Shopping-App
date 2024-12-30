package cn.walmart.app.wemusercenter.usercenter.bean;

/**
 * Created by llliao on 2021/7/21 21:16.
 */
public class CollectShopInfoBean {
    private long id;//商家id
    private String merchantRate;//店铺评分
    private String operateType;//店铺经营类型  0到家商家，1实物类商家，2跨境购商家，3服务类商家，4全平台，5联盛团

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getMerchantRate() {
        return merchantRate;
    }

    public void setMerchantRate(String merchantRate) {
        this.merchantRate = merchantRate;
    }

    public String getOperateType() {
        return operateType;
    }

    public void setOperateType(String operateType) {
        this.operateType = operateType;
    }
}
