package com.yijiago.ecstore.platform.goods.bean;

import android.text.TextUtils;
import android.util.Log;

import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.o2ohome.goods.bean.MerchantProductBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionBean;
import com.yijiago.ecstore.o2ohome.goods.bean.PromotionRule;
import com.yijiago.ecstore.o2ohome.goods.bean.TypeOfOperationBean;
import com.yijiago.ecstore.order.groupbuy.bean.SearchSelfStationBean;
import com.yijiago.ecstore.platform.cart.bean.PromiseVO;
import com.yijiago.ecstore.platform.home.bean.BatchpriceVO;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;

import java.util.ArrayList;
import java.util.List;

public class GoodsDetailBean implements MultiItemEntity {
    public static final int TYPE_BANNER = 0;

    public static final int TYPE_GOODS_TITLE_DAOJIA = 1;//到家商品title
    public static final int TYPE_GOODS_TITLE_NORMAL = 2;//普通商品、全球购商品title
    public static final int TYPE_GOODS_TITLE_SERVER = 3;//服务类商品title
    public static final int TYPE_GOODS_TITLE_LIANSHENG = 4;//联盛团商品title
    public static final int TYPE_GOODS_TITLE_MIAOSHA = 5;//秒杀商品title

    public static final int TYPE_GOODS_COUPON = 6;//活动

    public static final int TYPE_GOODS_SERVICE = 7;//服务

    public static final int TYPE_GOODS_SHOP = 8;//店铺

    public static final int TYPE_GOODS_DETAIL = 9;//商品详情

    public static final int TYPE_GOODS_COMMENT = 10;//商品评论

    public static final int TYPE_GOODS_INDECATE = 11;//layout

    public static final int TYPE_COMMENT_TITLE = 12;//layout

    public static final int TYPE_GOODS_MULTIPLE = 13;//综合在一起

    public static final int TYPE_GOODS_DELIVER = 14;// 地址
    public static final int TYPE_GOODS_RECOMMENDED = 15;// 推荐
    public static final int TYPE_GOODS_NEW_USER = 16;// 新人价详情价格

    public boolean isXiaJia;//是否下架
    public double price;
    public double originPrice;
    public double marketPrice;
    public boolean isFav;
    public ShopBean shopBean;
    public String content;
    public String serviceContent;
    public String peisongFee;//配送费
    public String saleNum;//月售
    public int limitNum;//限购
    public boolean hasGuiGe;//有可选规格
    public String youxiaoqi;//有效期
    public String sharePrice;//分享可获得xx钱
    public long countdownTime;//活动倒计时
    public List<CouponBean> coupons = new ArrayList<>();//优惠券
    public GoodsDetail.PromotionTagBean promotionTag;//领券
    public List<PointVO> pointPromotion = new ArrayList<>();//积分
    public BatchpriceVO batchpriceDetail;//特价
    public List<PromiseVO> promiseVOList = new ArrayList<>();
    public String logistics_type;//配送
    public float star;//星星
    public ShopCommentBean.DataBean.MpcListBean.ListObjBean comment;
    public List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> commentList = new ArrayList<>();
    public int cartNum;//购物车数量
    public List<GuiGeBean> result = new ArrayList<>();//规格
    public boolean isPoint;
    public String packagePrice;
    public String currGuiGe;//当前选择的规格描述
    public String country;
    public String expiration;
    public String branchName;
    public String warehouseName;
    public int operateType;
    public boolean outDistance;
    public String distributionInfo;//配送信息
    public int totalCommentSize;
    public int currGoodsNum;//单规格商品时 该商品的数量
    public int stockNum;//库存
    public boolean isJDStockNum;//京东库存
    public boolean addCartFlag;
    public boolean storeState = true;//true 营业中 false 休息
    public TypeOfOperationBean typeOfOperation;//标签
    public long startDeliveryOrPickUpTime;
    public long endDeliveryOrPickUpTime;
    private int itemType;
    public List<ServiceBean> serviceBeans = new ArrayList<>();//服务
    public boolean isCouponGoods;//是否是券商品
    public ServicePlanBean.ContentObject contentObject;//服务套餐

    public MultipleData multipleData;
    public boolean isCaptain;//是团长

    public float latitude;
    public float longitude;
    public int productSaleTimeLimit;//3为不可售
    public String productSaleTime;
    public String shipToAddress;//送至
    public int safeguard;//保障条款  0：不支持7天无理由退货；1：支持7天无理由退货
    public String warm; ////温区(1:常温，2:活鲜，3:冷鲜，4:冰鲜，5:冷藏，6:冷冻)
    public String deliveryTypes;//配送类型 1:极速达 2:半日达 3:次日达 4:全球购  (用英文逗号隔开)

    public String getSafeguard() {
        if (safeguard == 0) {
            return "不支持7天无理由退货";
        }
        return "支持7天无理由退货";
    }

    public List<MerchantProductBean.DescribeListDTO> goodsDetails = new ArrayList<>();

    public GoodsDetailBean(int itemType) {
        this.itemType = itemType;
    }

    public static String getPackagePrice(String price) {
        if (TextUtils.isEmpty(price)) return "";
        String s = price;
        if ((s.contains(".") && s.endsWith("0")) || s.endsWith(".")) {
            s = s.substring(0, s.length() - 1);
            return getPackagePrice(s);
        } else {
            return s;
        }
//        while (true){
//            if (s.contains(".") && s.endsWith("0")){
//                s = s.substring(0, s.length() - 1);
//            }else if (s.endsWith(".")){
//                s = s.substring(0, s.length() - 1);
//                break;
//            }else {
//                break;
//            }
//        }
//        return s;
    }

    @Override
    public int getItemType() {
        return itemType;
    }

    //banner
    public List<GoodsBannerBean> bannerBeans = new ArrayList<>();

    public String goodsTitle;
    public String goodsDesc;
    public MerchantProductBean.ProductOperateType productOperateType;

    //促销活动
    public List<PromotionBean> promotionIcons = new ArrayList<>();

    //自提团自提点信息
    public List<SearchSelfStationBean.SelfStationItem> selfStationList = new ArrayList<>();
    //自提团自提点数量
    public int totalCount;

    public List<PromotionRule> getPromotionRules() {
        List<PromotionRule> promotionRules = new ArrayList<>();
        if (promotionIcons != null) {
            for (PromotionBean promotionIcon : promotionIcons) {
                if (promotionIcon != null && promotionIcon.promotionRuleList != null) {
                    promotionRules.addAll(promotionIcon.promotionRuleList);
                }
            }
        }
        return promotionRules;
    }

    public boolean canSale = true;//是否可售

    public boolean isGone = false;


}
