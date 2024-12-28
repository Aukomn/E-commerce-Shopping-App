package cn.walmart.app.wemmodel;

import java.util.List;

public class SaleStatus {
    public List<SaleStatusBean> dataList;

    public class SaleStatusBean {
        public String mpId;
        public int canSale;
        public int saleNum;
    }
}
