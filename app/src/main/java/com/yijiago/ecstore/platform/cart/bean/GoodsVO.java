package com.yijiago.ecstore.platform.cart.bean;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.home.bean.ActivityVO;
import com.yijiago.ecstore.platform.home.bean.BatchpriceVO;
import com.yijiago.ecstore.platform.home.bean.PreSaleVO;

import java.util.List;

public class GoodsVO {

    /**
     * @return 首页活动商品才显示原价
     */
    public boolean isActiveGoods() {
        if (activityDetail != null || preshellDetail != null || batchpriceDetail != null) {
            return true;
        }
        return false;
    }

    /**
     * @return 是否售罄
     */
    public boolean isSoldOut() {
        return store <= 0;
    }

    /**
     * @return 是否下架
     */
    public boolean isRemoved() {
        return !"onsale".equals(status);
    }

    /**
     * @param checked
     */
    public void setChecked(boolean checked) {
        is_checked = checked ? 1 : 0;
    }

    /**
     * @return 限购数量
     */
    public int getLimitCount() {
        final ActivityVO activityDetail = getActivityDetail();
        if (activityDetail != null) {
            return activityDetail.getActivity_quantity();
        }

        final PreSaleVO preshellDetail = getPreshellDetail();
        if (preshellDetail != null) {
            return preshellDetail.getMax_buy();
        }

        final BatchpriceVO batchpriceDetail = getBatchpriceDetail();
        if (batchpriceDetail != null) {
            return batchpriceDetail.getMax_buy();
        }

        return 0;
    }

    /**
     * @return 满减折扣
     */
    public String getPromotionOffer() {
        if (promotions != null) {
            for (PromotionVO promotionVO : promotions) {
                final String promotion_type = promotionVO.getPromotion_type();
                if (promotion_type.equals("xydiscount")) {
                    return promotionVO.getPromotion_tag();
                }
            }
        }

        return "";
    }

    /**
     * @return 积分信息
     */
    public String getPromotionIntegral() {
        if (promotions != null) {
            for (PromotionVO promotionVO : promotions) {
                final String promotion_type = promotionVO.getPromotion_type();
                if (promotion_type.equals("pointpromotion")) {
                    return promotionVO.getPromotion_tag();
                }
            }
        }

        return "";
    }

    public String getBatchPriceLabel() {
        if (batchpriceDetail != null) {
            return batchpriceDetail.getLableName();
        }
        return "";
    }

    /**
     * @return 积分信息
     */
    public String getPromotionSpecial() {
        return batch_tag;
    }

    public String getPromotionPreference() {
        return "";
    }

    /**
     * cart_id : 18430
     * item_id : 41151
     * sku_id : 50153
     * cartid : 0
     * sell_area :
     * contain_tax : 0
     * selected_promotion : 3976
     * cat_id : 923
     * sub_stock : 0
     * promise_id : 1,6
     * point_rate : 0.5
     * spec_descarr : null
     * storeCode : 0
     * spec_info :
     * bn : 123412341234
     * barcode :
     * m_spec : 1/100g
     * is_gift : 0
     * is_sup : null
     * store : 93
     * status : onsale
     * price : {"discount_price":"10.00","price":"45.000","mkt_price":"50.000","total_price":"90.00","postal_articles_tax":0,"blance_voucher":0,"isfreeshipment":1,"coupon_price":0,"admin_coupon_price":0,"voucher_price":0,"admin_voucher_price":0}
     * batch_tag : 特价
     * quantity : 2
     * area : true
     * title : 测试商品G，请勿下单！
     * image_default_id : https://image.yijiago.com/0d/e9/56/d04050a241022b94943f111cc9a76ed299c4127a.png_t.png
     * weight : 0.20
     * valid : true
     * is_checked : 1
     * promotions : [{"promotion_id":3976,"rel_promotion_id":1499,"promotion_type":"xydiscount","shop_id":362,"promotion_name":"0324满减测试","promotion_tag":"满2件减10","promotion_desc":"满2件减10描述","used_platform":"0","start_time":1585015199,"end_time":1585238399,"created_time":1585017855,"check_status":"agree","lableName":"满2件减10","valid":true,"goods_point_status":"1"},{"promotion_type":"pointpromotion","promotion_name":"积分翻倍测试0324","promotion_tag":"多倍积分"}]
     * promotion_type : xydiscount
     * promotion_id : 3976
     * point : 50
     * gift : null
     * promise_info : [{"promise_id":1,"logo":"https://www.yijiago.com/images/d8/37/6b/3ae41129f2e7caef683467e5127eff084d68f9d5.png","content":"100%正品保证","createtime":null,"type":"0"},{"promise_id":6,"logo":"https://www.yijiago.com/images/78/1f/8c/5497fc1ae51384dc8ced2ecec9c575418b44f9ba.png","content":"赠品不支持退货","createtime":null,"type":"0"}]
     */

    private String cart_id;
    private String item_id;
    private String sku_id;
    private String title;
    private String spec_info;
    private String image_default_id;

    private int quantity;

    private String sell_area;
    private int contain_tax;
    private String selected_promotion;
    private String cat_id;
    private int sub_stock;
    private String promise_id;
    private double point_rate;
    private Object spec_descarr;
    private String storeCode;
    private String bn;
    private String barcode;
    private String m_spec;
    private int is_gift;
    private int is_sup;
    private int store;
    private String status;
    private PriceVO price;
    private String batch_tag;
    private boolean area;
    private String pic_path;
    private String weight;
    private boolean valid;
    private int is_checked;
    private String promotion_type;
    private int promotion_id;
    private int point;
    private int pointpromotion;// 积分
    private int batch;// 特价
    private Object gift;
    private String approve_status;
    private List<PromotionVO> promotions;
    private List<PromiseVO> promise_info;

    private ActivityVO activityDetail;
    private PreSaleVO preshellDetail;
    private BatchpriceVO batchpriceDetail;

    public String getApprove_status() {
        return approve_status;
    }

    public void setApprove_status(String approve_status) {
        this.approve_status = approve_status;
    }

    public int getPointpromotion() {
        return pointpromotion;
    }

    public void setPointpromotion(int pointpromotion) {
        this.pointpromotion = pointpromotion;
    }

    public int getBatch() {
        return batch;
    }

    public void setBatch(int batch) {
        this.batch = batch;
    }

    public PreSaleVO getPreshellDetail() {
        return preshellDetail;
    }

    public void setPreshellDetail(PreSaleVO preshellDetail) {
        this.preshellDetail = preshellDetail;
    }

    public BatchpriceVO getBatchpriceDetail() {
        return batchpriceDetail;
    }

    public void setBatchpriceDetail(BatchpriceVO batchpriceDetail) {
        this.batchpriceDetail = batchpriceDetail;
    }

    public ActivityVO getActivityDetail() {
        return activityDetail;
    }

    public void setActivityDetail(ActivityVO activityDetail) {
        this.activityDetail = activityDetail;
    }

    public String getPic_path() {
        return pic_path;
    }

    public void setPic_path(String pic_path) {
        this.pic_path = pic_path;
    }

    public String getCart_id() {
        return cart_id;
    }

    public void setCart_id(String cart_id) {
        this.cart_id = cart_id;
    }

    public String getItem_id() {
        return item_id;
    }

    public void setItem_id(String item_id) {
        this.item_id = item_id;
    }

    public String getSku_id() {
        return sku_id;
    }

    public void setSku_id(String sku_id) {
        this.sku_id = sku_id;
    }

    public String getSell_area() {
        return sell_area;
    }

    public void setSell_area(String sell_area) {
        this.sell_area = sell_area;
    }

    public int getContain_tax() {
        return contain_tax;
    }

    public void setContain_tax(int contain_tax) {
        this.contain_tax = contain_tax;
    }

    public String getSelected_promotion() {
        return selected_promotion;
    }

    public void setSelected_promotion(String selected_promotion) {
        this.selected_promotion = selected_promotion;
    }

    public String getCat_id() {
        return cat_id;
    }

    public void setCat_id(String cat_id) {
        this.cat_id = cat_id;
    }

    public int getSub_stock() {
        return sub_stock;
    }

    public void setSub_stock(int sub_stock) {
        this.sub_stock = sub_stock;
    }

    public String getPromise_id() {
        return promise_id;
    }

    public void setPromise_id(String promise_id) {
        this.promise_id = promise_id;
    }

    public double getPoint_rate() {
        return point_rate;
    }

    public void setPoint_rate(double point_rate) {
        this.point_rate = point_rate;
    }

    public Object getSpec_descarr() {
        return spec_descarr;
    }

    public void setSpec_descarr(Object spec_descarr) {
        this.spec_descarr = spec_descarr;
    }

    public String getStoreCode() {
        return storeCode;
    }

    public void setStoreCode(String storeCode) {
        this.storeCode = storeCode;
    }

    public String getSpec_info() {
        return spec_info;
    }

    public void setSpec_info(String spec_info) {
        this.spec_info = spec_info;
    }

    public String getBn() {
        return bn;
    }

    public void setBn(String bn) {
        this.bn = bn;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public String getM_spec() {
        return m_spec;
    }

    public void setM_spec(String m_spec) {
        this.m_spec = m_spec;
    }

    public int getIs_gift() {
        return is_gift;
    }

    public void setIs_gift(int is_gift) {
        this.is_gift = is_gift;
    }

    public int getIs_sup() {
        return is_sup;
    }

    public void setIs_sup(int is_sup) {
        this.is_sup = is_sup;
    }

    public int getStore() {
        return store;
    }

    public void setStore(int store) {
        this.store = store;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public PriceVO getPrice() {
        return price;
    }

    public void setPrice(PriceVO price) {
        this.price = price;
    }

    public String getBatch_tag() {
        return batch_tag;
    }

    public void setBatch_tag(String batch_tag) {
        this.batch_tag = batch_tag;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public boolean isArea() {
        return area;
    }

    public void setArea(boolean area) {
        this.area = area;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImage_default_id() {
        return image_default_id;
    }

    public void setImage_default_id(String image_default_id) {
        this.image_default_id = image_default_id;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public int getIs_checked() {
        return is_checked;
    }

    public void setIs_checked(int is_checked) {
        this.is_checked = is_checked;
    }

    public String getPromotion_type() {
        return promotion_type;
    }

    public void setPromotion_type(String promotion_type) {
        this.promotion_type = promotion_type;
    }

    public int getPromotion_id() {
        return promotion_id;
    }

    public void setPromotion_id(int promotion_id) {
        this.promotion_id = promotion_id;
    }

    public int getPoint() {
        return point;
    }

    public void setPoint(int point) {
        this.point = point;
    }

    public Object getGift() {
        return gift;
    }

    public void setGift(Object gift) {
        this.gift = gift;
    }

    public List<PromotionVO> getPromotions() {
        return promotions;
    }

    public void setPromotions(List<PromotionVO> promotions) {
        this.promotions = promotions;
    }

    public List<PromiseVO> getPromise_info() {
        return promise_info;
    }

    public void setPromise_info(List<PromiseVO> promise_info) {
        this.promise_info = promise_info;
    }

    public int getGoodsStateCover() {
        if (isSoldOut()) {
            return R.mipmap.goods_sold_out;
        } else if (isRemoved()) {
            return R.mipmap.not_on_sale;
        }
        return 0;
    }

}
