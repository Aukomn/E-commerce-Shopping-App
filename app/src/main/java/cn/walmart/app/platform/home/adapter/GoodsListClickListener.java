package cn.walmart.app.platform.home.adapter;

import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;

/**
 * 商品列表，item的点击
 */
public interface GoodsListClickListener {
    void onClick(GoodModuleDataBean.ListObj bean);
    void onAddClick(GoodModuleDataBean.ListObj bean);
}
