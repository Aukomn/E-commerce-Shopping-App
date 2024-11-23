package cn.walmart.app.order.platform.bean;

import java.util.List;

public class ReturnAgainCartDataBean {


    public String code;
    public String message;
    public DataDTO data;
    public boolean success;

    public static class DataDTO {
        public Object invalidType;
        public Object invalidItemList;
        public List<ItemListDTO> itemList;

        public static class ItemListDTO {
            public boolean isCheckBox=false;
            public Object itemId;
            public Object checked;
            public long storeMpId;
            public int num;
            public double price;
            public String chineseName;
            public String picUrl;
            public Object attr;
            public int status;
            public double stockNum;
            public Object createTime;
            public Object refId;
            public Object parentId;
        }
    }
}
