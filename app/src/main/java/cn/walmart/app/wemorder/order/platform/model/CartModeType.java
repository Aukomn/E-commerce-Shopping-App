package cn.walmart.app.wemorder.order.platform.model;

import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@StringDef({CartMode.MODE_CART, CartMode.MODE_FASTBUY})
@Retention(RetentionPolicy.SOURCE)
public @interface CartModeType {
}
