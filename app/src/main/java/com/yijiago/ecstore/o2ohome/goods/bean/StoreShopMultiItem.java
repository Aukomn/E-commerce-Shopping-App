package com.yijiago.ecstore.o2ohome.goods.bean;

import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.yijiago.ecstore.platform.goods.bean.RateVO;

import java.util.List;

public class StoreShopMultiItem implements MultiItemEntity {

    private int itemType;
    private List<StoreShopVO.ShowAllBean> storeTicketList;
    private List<RateVO> storeRateList;
    private ShopVO shopVO;

    @Override
    public int getItemType() {
        return itemType;
    }

    public StoreShopMultiItem(int itemType) {
        this.itemType = itemType;
    }

    public void setTicketList(List<StoreShopVO.ShowAllBean> show_all) {
        storeTicketList = show_all;
    }

    public void setRateDataBeanList(List<RateVO> rateList) {
        storeRateList = rateList;
    }

    public List<StoreShopVO.ShowAllBean> getStoreTicketList() {
        return storeTicketList;
    }

    public void setStoreTicketList(List<StoreShopVO.ShowAllBean> storeTicketList) {
        this.storeTicketList = storeTicketList;
    }

    public List<RateVO> getStoreRateList() {
        return storeRateList;
    }

    public void setStoreRateList(List<RateVO> storeRateList) {
        this.storeRateList = storeRateList;
    }

    public ShopVO getShopVO() {
        return shopVO;
    }

    public void setShopVO(ShopVO shopVO) {
        this.shopVO = shopVO;
    }
}
