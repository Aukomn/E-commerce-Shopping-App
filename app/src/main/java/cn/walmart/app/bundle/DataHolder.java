package cn.walmart.app.bundle;

import cn.walmart.app.group.bean.GroupGoodsListBean;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;

import java.util.List;

/**
 * ClassName: DataHolder
 * Description:缓存bundle数据
 *
 * @author zhuming
 * @package_name cn.walmart.app.bundle
 * @date 2021/6/28 2:52 PM
 */
public class DataHolder {
    private static final DataHolder holder = new DataHolder();

    public static DataHolder getInstance() {
        return holder;
    }

    private List<WalmartCheckoutBean.MpList> productList;

    public List<WalmartCheckoutBean.MpList> getProductList() {
        return productList;
    }

    public void setProductList(List<WalmartCheckoutBean.MpList> productList) {
        this.productList = productList;
    }
}
