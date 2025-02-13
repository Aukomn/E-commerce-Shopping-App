package cn.walmart.app.wemmodel;

import android.text.TextUtils;

import com.amap.api.maps2d.model.LatLng;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.wemhome.bean.StoreIdTypeBean;
import cn.walmart.app.wemmodel.location.CityChoiceInfo;
import cn.walmart.app.wemmodel.location.CurrentAddressInfo;
import cn.walmart.app.wemmodel.location.LocationAddressInfo;
import cn.walmart.app.wemorder.order.o2ohome.model.ShopInfo;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemother.address.model.AddressListItem;
import cn.walmart.app.wemother.address.model.AutoAddressBean;

//共享的地址信息，超市到家地址选择收货地址时，这里的mAddressInfo需要更新
//共享的信息
public class ShareInfo {

    private static ShareInfo shareInfo;

    private ShareInfo() {
    }

    //单例
    public static ShareInfo getInstance() {
        synchronized (ShareInfo.class) {
            if (shareInfo == null) {
                shareInfo = new ShareInfo();
            }
            return shareInfo;
        }
    }

    //当前地址信息
    private LocationAddressInfo mLocationAddressInfo;

    //当前用户手动搜索的地址
    private AutoAddressBean autoAddressBean;

    //当前选择城市(搜索地址时，搜索框框选择的城市)
    private CityChoiceInfo cityChoiceInfo;

    //当前收货地址信息 优先使用（涉及到传经纬度，优先用收货地址的经纬度，如果没有，选择当前定位经纬度）
    private CurrentAddressInfo mAddressInfo;

    //是否点击了商圈气泡
    public boolean isClickPopup;

    //当前用户选择的门店
    public ShopInfo shopInfo;

    //是否点击了新人礼包
    public boolean isClickCouponPopup;

    //购物卡界面是否点击了弹窗
    public boolean isClickCardPopup;

    //会员码页是否点击了弹窗
    public boolean isClickMemberPopup;

    ///是否没有店铺
    public boolean noShop;

    //门店列表
    public ArrayList<ShopInfo> shopInfos;

    //当前用户确认订单的门店
    private ShopInfo mConfirmShopInfo;
    private boolean isNew;//是否是新注册用户

    public boolean isNew() {
        return isNew;
    }

    public void setNew(boolean aNew) {
        isNew = aNew;
    }

    //有咩有地址
    public boolean hasAddress() {
        return mAddressInfo != null || mLocationAddressInfo != null;
    }

    //默认地址
    public boolean isDefaultLocation() {
        return mLocationAddressInfo != null && mLocationAddressInfo.isDefault;
    }

    //欢迎页广告
    public ADInfoPhp welcomeAdInfo;

    //启动页广告
    public ADInfoPhp startAdInfo;

    //店铺首页是否可以显示弹窗广告 有欢迎页和广告的时候不能显示
    public boolean shopAdDisplayEnable = true;

    private List<CategoryIdBean> categoryIdBeanList;
    /** 店铺配送信息 */
    private List<StoreIdTypeBean> storeIdTypeList;
    /** 店铺和配送拼接 */
    private String positioner;
    private String sids;

    public String getSids() {
        return sids;
    }

    public void setSids(String sids) {
        this.sids = sids;
    }

    public void setPositioner(String positioner) {
        this.positioner = positioner;
    }

    public String getPositioner() {
        return positioner;
    }

    /** 店铺配送方式 */
    public List<StoreIdTypeBean> getStoreIdTypeList() {
        return storeIdTypeList;
    }

    public void setStoreIdTypeList(List<StoreIdTypeBean> storeIdTypeList) {
        this.storeIdTypeList = storeIdTypeList;
    }

    /** 收货地址列表 */
    private List<AddressListItem> deliveryAddressList;

    /** 店铺信息是否初始化完成 */
    private boolean isPositionerInited = false;

    public boolean isPositionerInited() {
        return isPositionerInited;
    }

    public void setPositionerInited(boolean positionerInited) {
        isPositionerInited = positionerInited;
    }

    public List<AddressListItem> getDeliveryAddressList() {
        return deliveryAddressList;
    }

    public void setDeliveryAddressList(List<AddressListItem> deliveryAddressList) {
        this.deliveryAddressList = deliveryAddressList;
    }

    //当前位置（涉及到传经纬度，优先用收货地址的经纬度，如果没有，选择当前定位经纬度）
    public LatLng getLatLng() {
        if (mAddressInfo != null && mAddressInfo.deliveryAddressInfo != null) {
            return mAddressInfo.deliveryAddressInfo.getLatLng();
        } else if (mLocationAddressInfo != null) {
            return mLocationAddressInfo.latLng;
        }

        return null;
    }

    //当前地址
    public String getAddress(boolean needDetailAddress) {
        if (mAddressInfo != null && mAddressInfo.deliveryAddressInfo != null) {
            String detail = mAddressInfo.deliveryAddressInfo.detailAddress;
            if (TextUtils.isEmpty(mAddressInfo.deliveryAddressInfo.exactAddressNew)){
                if (detail != null) {
                    String[] arrs = detail.split(" ");
                    if (arrs.length >= 3) {
                        if (needDetailAddress) {
                            detail = arrs[1] + arrs[2];
                        } else {
                            detail = arrs[1];
                        }
                    } else if (arrs.length == 2) {
                        if (needDetailAddress) {
                            detail = arrs[0] + arrs[1];
                        } else {
                            detail = arrs[0];
                        }
                    }
                }
            }else {
                if (!needDetailAddress){
                    detail = mAddressInfo.deliveryAddressInfo.detailAddress.replace(mAddressInfo.deliveryAddressInfo.exactAddressNew,"");
                }
            }


            return TextUtils.isEmpty(detail) ? "未获取到地址" : detail;
        } else if (mLocationAddressInfo != null) {
            return mLocationAddressInfo.address;
        }

        return null;
    }

    //当前地址
    public String getAddress() {
        return getAddress(false);
    }

    //当前省名称
    public String getProvinceName() {
        if (mAddressInfo != null && mAddressInfo.deliveryAddressInfo != null) {
            return mAddressInfo.deliveryAddressInfo.provinceName;
        } else if (mLocationAddressInfo != null) {
            return mLocationAddressInfo.provinceName;
        }
        return null;
    }

    //当前市名称
    public String getCityName() {
        if (mAddressInfo != null && mAddressInfo.deliveryAddressInfo != null) {
            return mAddressInfo.deliveryAddressInfo.cityName;
        } else if (mLocationAddressInfo != null) {
            return mLocationAddressInfo.cityName;
        }
        return null;
    }

    //当前省code
    public String getProvinceCode() {
        if (mAddressInfo != null && mAddressInfo.deliveryAddressInfo != null) {
            return mAddressInfo.deliveryAddressInfo.provinceCode;
        } else if (mLocationAddressInfo != null) {
            return mLocationAddressInfo.getProvinceCode();
        }
        return null;
    }

    //当前市code
    public String getCityCode() {
        if (mAddressInfo != null && mAddressInfo.deliveryAddressInfo != null) {
            return mAddressInfo.deliveryAddressInfo.cityCode;
        } else if (mLocationAddressInfo != null) {
            return mLocationAddressInfo.getCityCode();
        }
        return null;
    }

    public String getAreaName() {
        if (mAddressInfo != null && mAddressInfo.deliveryAddressInfo != null) {
            return mAddressInfo.deliveryAddressInfo.regionName;
        } else if (mLocationAddressInfo != null) {
            return mLocationAddressInfo.areaName;
        }
        return null;
    }

    //当前选择城市编码
    public String getAreaCode() {
        /*if (cityChoiceInfo != null && !TextUtils.isEmpty(cityChoiceInfo.areaCode)) {
            return cityChoiceInfo.areaCode;
        }
        //设置默认编码为九江，防止为空
        return "360400";*/
        //区号改为到家区号
//        if (mLocationAddressInfo != null && !TextUtils.isEmpty(mLocationAddressInfo.areaCode)) {
//            return mLocationAddressInfo.areaCode;
//        }
        if (mAddressInfo != null && mAddressInfo.deliveryAddressInfo != null) {
            return mAddressInfo.deliveryAddressInfo.regionCode;
        } else if (mLocationAddressInfo != null) {
            return mLocationAddressInfo.areaCode;
        }

        //设置默认编码为九江浔阳区，防止为空
        return "360403";
    }

    //当前选择城市编码(专为价格接口设置，取到家定位区域编码)
    public String getPriceAreaCode() {
        if (mLocationAddressInfo != null && !TextUtils.isEmpty(mLocationAddressInfo.areaCode)) {
            return mLocationAddressInfo.areaCode;
        }
        //设置默认编码为九江浔阳区，防止为空
        return "360403";
    }

    public String getDetailsAddress() {
        if (mLocationAddressInfo != null) {
            return mLocationAddressInfo.cityName + mLocationAddressInfo.areaName + mLocationAddressInfo.address;
        }

        return "九江市浔阳区";
    }

    //当前错误
    public int getLocationError() {
        if (mAddressInfo != null) {
            return LocationManager.ERROR_NOT;
        } else if (mLocationAddressInfo != null) {
            return mLocationAddressInfo.error;
        }

        return LocationManager.ERROR_OTHER;
    }

    //是否是收货地址
    public boolean isShipAddress() {
        return mAddressInfo != null;
    }

    public String getAddressId() {
        if (mAddressInfo != null && mAddressInfo.deliveryAddressInfo != null
                && mAddressInfo.deliveryAddressInfo.receiverId != 0) {
            return mAddressInfo.deliveryAddressInfo.receiverId + "";
        }
        return "";
    }

    /** 获取当前选中的收货地址,null则没有选收货地址 */
    public CurrentAddressInfo getAddressInfo() {
        return mAddressInfo;
    }

    public void setCurrentAddressInfo(CurrentAddressInfo addressInfo) {
        mAddressInfo = addressInfo;
    }

    public void setLocationAddressInfo(LocationAddressInfo locationAddressInfo) {
        mLocationAddressInfo = locationAddressInfo;
        if (!mLocationAddressInfo.autoLocation) {
            mAddressInfo = null;
        }
    }

    public void setAutoAddressBean(AutoAddressBean autoAddressBean) {
        this.autoAddressBean = autoAddressBean;
    }

    public AutoAddressBean getAutoAddressBean() {
        return autoAddressBean;
    }


    //设置查询的城市
    public void setSelectCity(CityChoiceInfo cityInfo) {
        cityChoiceInfo = cityInfo;
    }

    //设置查询的城市
    public CityChoiceInfo getSelectCity() {
        return cityChoiceInfo;
    }

    public void setConfirmShopInfo(ShopInfo confirmShopInfo) {
        mConfirmShopInfo = confirmShopInfo;
    }

    //获取当前确认订单的门店
    public ShopInfo getConfirmShopInfo() {
        if (mConfirmShopInfo == null) {
            return shopInfo;
        }
        return mConfirmShopInfo;
    }

    //是否存在店铺列表
    public boolean existShopInfos() {
        return shopInfos != null && shopInfos.size() > 0;
    }

    public void setCategoryIdBeanList(List<CategoryIdBean> categoryIdBeanList) {
        this.categoryIdBeanList = categoryIdBeanList;
    }

    //获取分类cms ID
    public List<CategoryIdBean> getCategoryIdBeanList() {
        return categoryIdBeanList;
    }

    public void setClickPopup(boolean isClickPopup) {
        this.isClickPopup = isClickPopup;
    }

    public void setClickCouponPopup(boolean isClickCouponPopup) {
        this.isClickCouponPopup = isClickCouponPopup;
    }

    public void setClickCardPopup(boolean isClickCardPopup) {
        this.isClickCardPopup = isClickCardPopup;
    }

    public void setClickMemberPopup(boolean isClickMemberPopup) {
        this.isClickMemberPopup = isClickMemberPopup;
    }

    /**
     * 重置配送地址信息
     */
    public void reset() {
        setCurrentAddressInfo(null);
        setPositioner("");
        setDeliveryAddressList(new ArrayList<>());
        setStoreIdTypeList(new ArrayList<>());
    }
}
