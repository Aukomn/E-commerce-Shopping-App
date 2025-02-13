package cn.walmart.app.home.decoration.service;

public enum ServiceType {

    //新人尝鲜价
    SERVICE_UNKNOWN(0x10920000),
    //新人尝鲜价
    SERVICE_NEW_TRY(0x21921001),
    //功能导航
    SERVICE_BANNER(0x32922002),
    //热图区
    SERVICE_HEAT(0x43923003),
    //页签
    SERVICE_TABS(0x54924004),
    //优惠券
    SERVICE_COUPON(0x65925005),
    //橱窗
    SERVICE_WINDOW(0x76926006),
    //两行商品列表
    SERVICE_TWO_COLUMN(0x87927007),
    //辅助空白
    SERVICE_BLANK_SPACE(0x98928008),
    //富文本
    SERVICE_RICH_TEXT(0x09929009);

    private final int itemType;

    ServiceType(int itemType) {
        this.itemType = itemType;
    }

    public int getItemType() {
        return itemType;
    }

}
