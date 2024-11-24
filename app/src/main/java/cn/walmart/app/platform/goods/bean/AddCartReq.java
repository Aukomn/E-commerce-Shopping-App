package cn.walmart.app.platform.goods.bean;

import cn.walmart.app.bean.model.ShareInfo;

import java.io.Serializable;
import java.util.List;

public class AddCartReq implements Serializable {
    public int activityPlatform = 1;
    public int businessType = 1;
    public AddressReq addAddress;
    public GoodsReq detail;
    public String positioner;
    public List<Object> materialGroupList;
    public List<Object> combinationGroupList;
    public List<GoodsReq> details;
    public static AddCartReq getParams() {
        AddCartReq addCartReq = new AddCartReq();
        addCartReq.activityPlatform = 1;
        addCartReq.businessType = 1;
        addCartReq.positioner = ShareInfo.getInstance().getPositioner();
        addCartReq.addAddress = createAddress();
        return addCartReq;
    }

    public static AddressReq createAddress() {
        AddressReq address = new AddressReq();
//        address.cityCode = ShareInfo.getInstance().getAreaCode();
//        address.regionCode = ShareInfo.getInstance().getAreaCode();
        address.cityCode = "310115";
        address.regionCode = "310115";
        address.provinceCode = ShareInfo.getInstance().getPriceAreaCode();
//        address.longitude = ShareInfo.getInstance().getLatLng().longitude;
//        address.latitude = ShareInfo.getInstance().getLatLng().latitude;
        address.longitude = 114.012133;
        address.latitude = 22.544656;
        return address;
    }

    public static class GoodsReq {
        public int itemType;
        public int num;
        public String storeMpId;

        public GoodsReq(int itemType, int num, String storeMpId) {
            this.itemType = itemType;
            this.num = num;
            this.storeMpId = storeMpId;
        }
    }

    public static class AddressReq {
        public String cityCode;
        public double latitude;
        public double longitude;
        public String provinceCode;
        public String regionCode;

    }


}


