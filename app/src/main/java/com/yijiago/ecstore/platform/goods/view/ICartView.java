package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.MultipleData;
import com.yijiago.ecstore.platform.goods.bean.ProductStatusBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;

import java.util.List;

public abstract class ICartView extends LinearLayout {
    public ICartView(Context context) {
        super(context);
    }

    public ICartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public ICartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }


    public abstract void setListener(OnPayViewClickListener listener);

    public abstract void setCardNum(int cartTotalNum, int size);

    public abstract void setProductStatus(ProductStatusBean.Data productStatus);

    public abstract void setMultipleData(MultipleData data);

    public abstract void setEconomizeMoney(double money);

    public abstract void setPackInfo(List<GuiGeBean> result);

    public abstract void setPeiSongData(ShopDetailBean.DataBean data);

    public abstract void setTotalPrice(double totalPrice,double beforeAmount,double packagingFee,String cannotCheckoutReason);

    public abstract void setPeiSongPromotion(String promotionName);

    public abstract void setType(String globalType, boolean isCouponGoods, int currType);

    public abstract void setOutDistance(boolean outDistance);

    public abstract void setStatus(boolean isXiaJia);
    public abstract void setIsStart(boolean isStart);

    public abstract void setDiscount(double discount);

    public abstract void setCartPeiSong(double peiSong);

    public abstract void setStockNum(int stockNum);
    public abstract void setStockNumJD(boolean isJDStockNum);
    public abstract void setAddCartFlag(boolean addCartFlag);

    public abstract void setGroupType(int groupType);

    public abstract void setStoreState(boolean storeState);
}
