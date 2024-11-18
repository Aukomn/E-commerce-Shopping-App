package com.yijiago.ecstore.event;

import com.yijiago.ecstore.location.AddressInfo;
import com.yijiago.ecstore.order.platform.bean.AddressVO;
import com.yijiago.ecstore.utils.StringUtil;

public class AddressEvent extends BaseEvent {

    //地址事件
    public static final int TYPE_DELETE_ADDRESS = 0; //删除收货地址
    public static final int TYPE_EDIT_ADDRESS = 1; //编辑收货地址
    public static final int TYPE_ADD_ADDRESS = 2; //新建收货地址
    public static final int TYPE_SELECT_ADDRESS = 3; //选择收货地址

    //收货地址id
    private String mAddressId;

    //地址信息
    private AddressVO mAddressInfo;

    //剩余收货地址数量
    private int mAddressCount;

    public AddressEvent(Object sender, int type) {
        super(sender, type);
    }

    public String getAddressId() {
        if (StringUtil.isEmpty(mAddressId) && mAddressInfo != null) {
            return mAddressInfo.getAddr_id();
        } else {
            return mAddressId;
        }
    }

    public void setAddressId(String addressId) {
        mAddressId = addressId;
    }

    public int getAddressCount() {
        return mAddressCount;
    }

    public void setAddressCount(int addressCount) {
        mAddressCount = addressCount;
    }

    public void setAddressInfo(AddressVO addressInfo) {
        mAddressInfo = addressInfo;
    }

    public AddressVO getAddressInfo() {
        return mAddressInfo;
    }
}
