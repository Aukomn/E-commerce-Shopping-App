package cn.walmart.app.wemorder.order.platform.model;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@IntDef({Trade.TYPE_NORMAL, Trade.TYPE_MARKETS, Trade.TYPE_PAYMENT_BILL, Trade.TYPE_SHOP, Trade.TYPE_OVERSEA})
@Retention(RetentionPolicy.SOURCE)
public @interface TradeType {

}
