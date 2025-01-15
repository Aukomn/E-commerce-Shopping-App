package cn.walmart.app.home.decoration.service;

public enum ServiceType {

    //新人尝鲜价
    SERVICE_UNKNOWN(0x81920000),
    //新人尝鲜价
    SERVICE_NEW_TRY(0x81920001),
    //功能导航
    SERVICE_BANNER(0x81920002),
    //热图区
    SERVICE_HEAT(0x81920003),
    //页签
    SERVICE_TABS(0x81920004),
    //优惠券
    SERVICE_COUPON(0x81920005),
    //橱窗
    SERVICE_WINDOW(0x81920006),
    //两行商品列表
    SERVICE_TWO_COLUMN(0x81920007),
    //辅助空白
    SERVICE_BLANK_SPACE(0x81920008),
    //富文本
    SERVICE_RICH_TEXT(0x81920009);

    private final int itemType;

    ServiceType(int itemType) {
        this.itemType = itemType;
    }

    public int getItemType() {
        return itemType;
    }

}
