package com.yijiago.ecstore.platform.goods.helper;

import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;

public interface GoodsDetailCallback {
    void choiceGuiGe(GoodsDetailBean bean);

    void addCard(GoodsDetailBean bean);

    void fav(GoodsDetailBean bean);

    void showCouponList(GoodsDetailBean bean);

    void showParameterPop(GoodsDetailBean bean);

    void showSelfStationList();

    void shoPromotionPop(GoodsDetailBean bean);

    void goToShop();

    void goToAddressList();

    void updateCart(GoodsDetailBean bean , int num);

    void delCart(GoodsDetailBean bean);

    void gotoAllComment();

    void share();

    void refreshPage();

    void popupGoodItem();
}
