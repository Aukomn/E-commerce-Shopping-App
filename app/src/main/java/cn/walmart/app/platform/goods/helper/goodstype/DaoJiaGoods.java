package cn.walmart.app.platform.goods.helper.goodstype;

import android.content.Context;
import android.util.Log;
import android.widget.LinearLayout;

import cn.walmart.app.o2ohome.goods.bean.MerchantProductBean;
import cn.walmart.app.o2ohome.goods.bean.PromotionBean;
import cn.walmart.app.platform.goods.bean.GoodsDetailBean;
import cn.walmart.app.platform.goods.bean.GuiGeBean;
import cn.walmart.app.platform.goods.bean.MultipleData;
import cn.walmart.app.platform.goods.bean.ServiceBean;
import cn.walmart.app.platform.goods.helper.GoodsDetailCallback;
import cn.walmart.app.platform.goods.helper.GoodsType;
import cn.walmart.app.platform.goods.view.GoodsBannerView;
import cn.walmart.app.platform.goods.view.GoodsCommentContainerView;
import cn.walmart.app.platform.goods.view.GoodsCouponView;
import cn.walmart.app.platform.goods.view.GoodsDetailView;
import cn.walmart.app.platform.goods.view.GoodsIndicateView;
import cn.walmart.app.platform.goods.view.IGoodItemView;
import cn.walmart.app.platform.goods.view.OnPayViewClickListener;
import cn.walmart.app.platform.goods.view.ShopCartView;
import cn.walmart.app.platform.goods.view.TitleDaoJiaView;
import cn.walmart.app.platform.search.bean.ShopBean;
import cn.walmart.app.service.shopdetails.bean.ShopCommentBean;
import cn.walmart.app.service.shopdetails.bean.ShopDetailBean;

import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

import static cn.walmart.app.platform.goods.fragment.GoodsDetailFragment.DAOJIA_TYPE;

/**
 * 到家商品类型
 */
public class DaoJiaGoods extends GoodsType {

    public DaoJiaGoods(LinearLayout container, Context context, SupportFragment fragment, OnPayViewClickListener listener, GoodsDetailCallback callback) {
        super(container, context, fragment, listener, callback);
    }

    /**
     * 初始化scrollview中的子View
     */
    @Override
    public void initHeaderList() {
        IGoodItemView banner = new GoodsBannerView(context,fragment,callback);
        IGoodItemView title = new TitleDaoJiaView(context,fragment,callback);
        IGoodItemView action = new GoodsCouponView(context,fragment,callback,DAOJIA_TYPE);
        IGoodItemView indicate = new GoodsIndicateView(context,fragment,callback);
        IGoodItemView comment = new GoodsCommentContainerView(context,fragment,callback);
        IGoodItemView desc = new GoodsDetailView(context,fragment,callback);
        views.add(banner);
        views.add(title);
        views.add(action);
        views.add(indicate);
        views.add(comment);
        views.add(desc);

        container.addView(banner);
        container.addView(title);
        container.addView(action);
        container.addView(indicate);
        container.addView(comment);
        container.addView(desc);

//        adapter.setNewData(list);
    }

    /**
     * GoodsDetailView在父View中的位置
     * @return
     */
    @Override
    public int getGoodsDetailPosition() {
        return 5;
    }

    /**
     * GoodsCommentContainerView在父View中的位置
     * @return
     */
    @Override
    public int getGoodsCommentPosition() {
        return 4;
    }

    /**
     * 初始化到家类商品底部的迷你购物车View
     * @param context
     */
    @Override
    protected void initCartView(Context context) {
//        super.initCartView(context);
        cartView = new ShopCartView(context);
        cartView.setListener(listener);
    }

    /**
     * 设置商品的基本信息，TitleDaoJiaView的赋值，由于所有TitleView的position都是1，所以直接在父类中进行处理
     * @param result
     */
    @Override
    public void setGoodsName(MerchantProductBean result) {
        super.setGoodsName(result);
    }

    /**
     * 促销数据的赋值 GoodsCouponView
     * @param result
     */
    @Override
    public void setAction(List<PromotionBean> result) {
        super.setAction(result);
        GoodsDetailBean bean = views.get(2).getData();
        bean.promotionIcons = result;
        views.get(2).setData(bean);
    }

    /**
     * 已废弃
     * @return
     */
    @Override
    public int getIndicatePosition() {
        return 3;
    }

    /**
     * 商铺信息赋值
     * @param itemList
     */
    @Override
    public void setShopInfo(List<ShopBean> itemList) {
        super.setShopInfo(itemList);

    }

    /**
     * 商品h5内容赋值 GoodsDetailView
     * @param result
     * @param extField3
     */
    @Override
    public void setGoodsInfo(String result, String extField3) {
        super.setGoodsInfo(result, extField3);
        GoodsDetailBean bean = views.get(5).getData();
        bean.content = result;
        bean.serviceContent = extField3;
        views.get(5).setData(bean);
    }

    /**
     * 商品服务相关
     * @param result
     */
    @Override
    public void setGoodsService(List<ServiceBean> result) {
        super.setGoodsService(result);
    }

    /**
     * 商品规格信息赋值
     * super.setPackInfo(result);中处理的是迷你购物车的赋值
     * @param result
     */
    @Override
    public void setPackInfo(List<GuiGeBean> result) {
        super.setPackInfo(result);
        GoodsDetailBean bean = views.get(1).getData();
        bean.result = result;
        views.get(1).setData(bean);
    }

    /**
     * 商品在购物车中的数量
     * @param cartTotalNum
     * @param size
     * @param currGoodsNum
     */
    @Override
    public void setCardNum(int cartTotalNum, int size, int currGoodsNum) {
        Log.e("szfdzf","setCardNum:"+currGoodsNum);
        super.setCardNum(cartTotalNum, size, currGoodsNum);
        GoodsDetailBean bean = views.get(1).getData();
        bean.cartNum = size;
        bean.currGoodsNum = currGoodsNum;
        views.get(1).setData(bean);
    }

    /**
     * 配送费
     * @param data
     */
    @Override
    public void setBottonData(ShopDetailBean.DataBean data) {
//        super.setBottonData(data);
        cartView.setPeiSongData(data);
        ((TitleDaoJiaView)views.get(1)).setReservationData(data);
    }

    /**
     * 起送量
     * @param data
     */
    @Override
    public void setMultipleData(MultipleData data) {
        GoodsDetailBean bean = views.get(1).getData();
        bean.multipleData = data;
        views.get(1).setData(bean);
    }

    /**
     * 是否超出配送范围
     * @param overDistance
     */
    @Override
    public void setOutDistance(boolean overDistance) {
        super.setOutDistance(overDistance);
        GoodsDetailBean bean = views.get(1).getData();
        bean.outDistance = overDistance;
        views.get(1).setData(bean);

        cartView.setOutDistance(overDistance);
    }

    /**
     * 评论
     * @param result
     * @param total
     */
    @Override
    public void setComment(List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> result, int total) {
        GoodsDetailBean bean = views.get(4).getData();
        bean.commentList = result;
        bean.totalCommentSize = total;
        views.get(4).setData(bean);
    }
}
