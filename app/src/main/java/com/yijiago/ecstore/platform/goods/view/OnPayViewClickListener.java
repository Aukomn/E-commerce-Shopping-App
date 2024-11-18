package com.yijiago.ecstore.platform.goods.view;

import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;

import java.util.List;

public interface OnPayViewClickListener {
    void showCart();

    void returnHome();

    void connectServer();

    void pay();

    void addCart();

    void choiceGuiGe(List<GuiGeBean> result);

    void choiceGuiGeOrPay(List<GuiGeBean> result);
}
