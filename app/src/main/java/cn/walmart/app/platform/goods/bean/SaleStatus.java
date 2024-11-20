package cn.walmart.app.platform.goods.bean;

import java.util.List;

public class SaleStatus {
    public List<SaleStatusBean> dataList;

    public class SaleStatusBean {
        public String mpId;
        public int canSale;
        public int saleNum;
    }
}
