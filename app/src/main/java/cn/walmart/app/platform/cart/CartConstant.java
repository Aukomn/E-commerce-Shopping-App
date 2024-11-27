package cn.walmart.app.platform.cart;

public final class CartConstant {

    /******商品状态******/
    //正常
    public static final int CART_PRODUCT_NORMAL = 1;
    //库存不足
    public static final int CART_PRODUCT_INSUFFICIENT_INVENTORY = 2;
    //库存紧张
    public static final int CART_PRODUCT_INVENTORY_SHORTAGE = 3;
    //商品已失效
    public static final int CART_PRODUCT_PRODUCT_HAS_EXPIRED = 4;
    //不支持购买
    public static final int CART_PRODUCT_CANNOT_BE_PURCHASED = 5;
    //不在销售区域
    public static final int CART_PRODUCT_NOT_IN_SALES_AREA = 6;
}
