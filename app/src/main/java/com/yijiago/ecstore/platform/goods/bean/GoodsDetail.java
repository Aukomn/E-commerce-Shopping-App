package com.yijiago.ecstore.platform.goods.bean;

import android.text.TextUtils;

import com.yijiago.ecstore.platform.cart.bean.PromiseVO;
import com.yijiago.ecstore.platform.home.bean.BatchpriceVO;
import com.yijiago.ecstore.platform.home.bean.PreSaleVO;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GoodsDetail {

    /**
     * @return 当前价格（处理活动商品价格问题）
     */
    public double getCurrentPrice() {
        if (activityDetail != null) {
            final List<ActivityDetailBean.ListBean> list = activityDetail.getList();
            if (list != null && !list.isEmpty()) {
                return list.get(0).getActivity_price();
            }
        }
        if (preshellDetail != null) {
            return preshellDetail.getItemList().get(0).getPreshell_price();
        }
        if (batchpriceDetail != null) {
            return batchpriceDetail.getItemList().get(0).getChangeprice();
        }
        // 多规格去最低价格
        final ItemBean.SpecBean spec = item.getSpec();
        if (spec != null) {
            double minPrice = Double.MAX_VALUE;
            final List<ItemBean.SpecBean.SpecSkuBean> specSku = spec.getSpecSku();
            if (specSku != null && !specSku.isEmpty()) {
                for (ItemBean.SpecBean.SpecSkuBean specSkuBean : specSku) {
                    minPrice = Math.min(minPrice, specSkuBean.getPrice());
                }
            }

            return minPrice;
        }

        return item.getPrice();
    }

    /**
     * @return 原格（处理活动商品价格问题）
     */
    public double getSourcePrice() {
        if (activityDetail != null) {
            final List<ActivityDetailBean.ListBean> list = activityDetail.getList();
            if (list != null && !list.isEmpty()) {
                return list.get(0).getPrice();
            }
        }
        if (preshellDetail != null) {
            return preshellDetail.getItemList().get(0).getPrice();
        }
        if (batchpriceDetail != null) {
            return batchpriceDetail.getItemList().get(0).getPrice();
        }
        final ItemBean.SpecBean spec = item.getSpec();
        if (spec != null) {
            double minPrice = Double.MAX_VALUE;
            final List<ItemBean.SpecBean.SpecSkuBean> specSku = spec.getSpecSku();
            if (specSku != null && !specSku.isEmpty()) {
                for (ItemBean.SpecBean.SpecSkuBean specSkuBean : specSku) {
                    minPrice = Math.min(minPrice, specSkuBean.getMkt_price());
                }
            }

            return minPrice;
        }

        return item.getMkt_price();
    }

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
     * @return 限购数量
     */
    public int getLimitCount() {
        final ActivityDetailBean activityDetail = getActivityDetail();
        if (activityDetail != null) {
            final List<ActivityDetailBean.ListBean> list = activityDetail.getList();
            if (list != null && list.size() != 0) {
                final ActivityDetailBean.ListBean listBean = list.get(0);

                return listBean.getActivity_quantity();
            }
        }

        final PreSaleVO preshellDetail = getPreshellDetail();
        if (preshellDetail != null) {
            return preshellDetail.getMax_buy();
        }

        final BatchpriceVO batchpriceDetail = getBatchpriceDetail();
        if (batchpriceDetail != null) {
            if(batchpriceDetail.getMax_buy() != 0){
                return batchpriceDetail.getMax_buy();
            }else if(batchpriceDetail.getItemList() != null && batchpriceDetail.getItemList().size() > 0){
                return batchpriceDetail.getItemList().get(0).getMax_buy_day();
            }

        }

        return 0;
    }

    private ItemBean item;
    private ActivityDetailBean activityDetail;
    private CountryVO countryData;
    private ShopVO shop;
    private PromotionTagBean promotionTag;
    private List<CouponVO> coupons;
    private List<PointVO> pointPromotion;
    private BatchpriceBean batchprice;
    private CountRateBean countRate;
    private RateInfoVO rate;
    private CollectVO collect;
    private PreSaleVO preshellDetail;
    private BatchpriceVO batchpriceDetail;

    private int numbers;// 服务类已售数量
//    private ActivityVO activityDetail;


    public int getNumbers() {
        return numbers;
    }

    public void setNumbers(int numbers) {
        this.numbers = numbers;
    }

    public BatchpriceVO getBatchpriceDetail() {
        return batchpriceDetail;
    }

    public void setBatchpriceDetail(BatchpriceVO batchpriceDetail) {
        this.batchpriceDetail = batchpriceDetail;
    }

    public PreSaleVO getPreshellDetail() {
        return preshellDetail;
    }

    public void setPreshellDetail(PreSaleVO preshellDetail) {
        this.preshellDetail = preshellDetail;
    }

    public ActivityDetailBean getActivityDetail() {
        return activityDetail;
    }

    public void setActivityDetail(ActivityDetailBean activityDetail) {
        this.activityDetail = activityDetail;
    }

    public CountryVO getCountryData() {
        return countryData;
    }

    public void setCountryData(CountryVO countryData) {
        this.countryData = countryData;
    }

    public PromotionTagBean getPromotionTag() {
        return promotionTag;
    }

    public void setPromotionTag(PromotionTagBean promotionTag) {
        this.promotionTag = promotionTag;
    }

    public List<PointVO> getPointPromotion() {
        return pointPromotion;
    }

    public void setPointPromotion(List<PointVO> pointPromotion) {
        this.pointPromotion = pointPromotion;
    }

    public CountRateBean getCountRate() {
        return countRate;
    }

    public void setCountRate(CountRateBean countRate) {
        this.countRate = countRate;
    }

    public RateInfoVO getRate() {
        return rate;
    }

    public void setRate(RateInfoVO rate) {
        this.rate = rate;
    }

    public BatchpriceBean getBatchprice() {
        return batchprice;
    }

    public void setBatchprice(BatchpriceBean batchprice) {
        this.batchprice = batchprice;
    }

    public List<CouponVO> getCoupons() {
        return coupons;
    }

    public void setCoupons(List<CouponVO> coupons) {
        this.coupons = coupons;
    }

    public ItemBean getItem() {
        return item;
    }

    public void setItem(ItemBean item) {
        this.item = item;
    }

    public ShopVO getShop() {
        return shop;
    }

    public void setShop(ShopVO shop) {
        this.shop = shop;
    }

    public CollectVO getCollect() {
        return collect;
    }

    public void setCollect(CollectVO collect) {
        this.collect = collect;
    }

    public static class ItemBean {

        public static int TYPE_NORMAL = 0;
        public static int TYPE_SELF = 1;// 自营商品
        public static int TYPE_OVERSEA = 2;// 全球购商品
        public static int TYPE_MARKETS = 3;// 超市到家商品
        public static int TYPE_SERVICE = 4;// 服务类商品
        public static int TYPE_PRE_SALE = 5;// 预售商品
        public static int TYPE_RUSH = 6;// 抢购商品

        /**
         * @return 商品类型匹配来源
         */
        public String getGoodsSourceTag() {
            if (getIs_selfshop() != 0) {
                return "自营 ";
            }

            if (getIs_oversea() != 0) {
                return "全球购 ";
            }

            if (getIs_sup() != 0) {
                return "超市到家 ";
            }

            if (getIs_ser() != 0) {
                return "到店 ";
            }

            return "";
        }

        public int getGoodsType() {
            if (getIs_selfshop() == 1) {
                return TYPE_SELF;
            } else if (getIs_oversea() == 1) {
                return TYPE_OVERSEA;
            } else if (getIs_sup() == 1) {
                return TYPE_MARKETS;
            } else if (getIs_ser() == 1) {
                return TYPE_SERVICE;
//            } else if () {
//                return TYPE_PRE_SALE;
//            } else if () {
//                return TYPE_RUSH;
            } else {
                return TYPE_NORMAL;
            }
        }

        public boolean hasStandardsInfo() {
            return getNospec() == 0;
        }

        // 是否免邮
        private int is_freeshipment;

        // 商品类型
        private int is_selfshop;// 自营商品
        private int is_oversea;// 全球购商品
        private int is_sup;// 超市到家商品
        private int is_ser;// 服务类商品

        private String wap_desc;// 图文详情

        private String item_id;
        private int shop_id;
        private int cat_id;
        private int brand_id;
        private String shop_cat_id;
        private String title;
        private String sub_title;
        private String bn;
        private double price;
        private double cost_price;
        private double mkt_price;
        private int show_mkt_price;
        private String weight;
        private String unit;
        private String default_sku_id;
        private String image_default_id;
        private String approve_status;
        private int order_sort;
        private int modified_time;
        private int has_discount;
        private int is_virtual;
        private int is_timing;
        private int violation;
        private int nospec;
        private int sold_quantity;
        private int store;
        private int freez;
        private int realStore;
        private boolean valid;
        private double point_rate;
        private SpecBean spec;
        private List<String> images;
        private List<NaturePropsBean> natureProps;
        private LinkedHashMap<String, LinkedHashMap<String, String>> params;
        private List<PromiseVO> promise_info;
        private String meal_type;
        //        private LinkedHashMap<String, MealInfoBean> meal_desc;
        private Map<String, MealInfoBean> meal_desc;
        private List<BuyPromptBean> buy_prompt;

        private String vrt_begin_time;
        private String vrt_end_time;

        private String video_default_id;
        private List<String> videos;

        public String getVideo_default_id() {
            return video_default_id;
        }

        public void setVideo_default_id(String video_default_id) {
            this.video_default_id = video_default_id;
        }

        public List<String> getVideos() {
            return videos;
        }

        public void setVideos(List<String> videos) {
            this.videos = videos;
        }

        public String getApprove_status() {
            return approve_status;
        }

        public void setApprove_status(String approve_status) {
            this.approve_status = approve_status;
        }

        public double getPoint_rate() {
            return point_rate;
        }

        public void setPoint_rate(double point_rate) {
            this.point_rate = point_rate;
        }

        public String getVrt_begin_time() {
            return vrt_begin_time;
        }

        public void setVrt_begin_time(String vrt_begin_time) {
            this.vrt_begin_time = vrt_begin_time;
        }

        public String getVrt_end_time() {
            return vrt_end_time;
        }

        public void setVrt_end_time(String vrt_end_time) {
            this.vrt_end_time = vrt_end_time;
        }

        public void setSold_quantity(int sold_quantity) {
            this.sold_quantity = sold_quantity;
        }

        public String getBn() {
            return bn;
        }

        public void setBn(String bn) {
            this.bn = bn;
        }

        public double getCost_price() {
            return cost_price;
        }

        public void setCost_price(double cost_price) {
            this.cost_price = cost_price;
        }

        public int getShow_mkt_price() {
            return show_mkt_price;
        }

        public void setShow_mkt_price(int show_mkt_price) {
            this.show_mkt_price = show_mkt_price;
        }

        public String getWeight() {
            return weight;
        }

        public void setWeight(String weight) {
            this.weight = weight;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public int getOrder_sort() {
            return order_sort;
        }

        public void setOrder_sort(int order_sort) {
            this.order_sort = order_sort;
        }

        public int getModified_time() {
            return modified_time;
        }

        public void setModified_time(int modified_time) {
            this.modified_time = modified_time;
        }

        public int getHas_discount() {
            return has_discount;
        }

        public void setHas_discount(int has_discount) {
            this.has_discount = has_discount;
        }

        public int getIs_virtual() {
            return is_virtual;
        }

        public void setIs_virtual(int is_virtual) {
            this.is_virtual = is_virtual;
        }

        public int getIs_timing() {
            return is_timing;
        }

        public void setIs_timing(int is_timing) {
            this.is_timing = is_timing;
        }

        public int getViolation() {
            return violation;
        }

        public void setViolation(int violation) {
            this.violation = violation;
        }

        public int getFreez() {
            return freez;
        }

        public void setFreez(int freez) {
            this.freez = freez;
        }

        public void setSub_title(String sub_title) {
            this.sub_title = sub_title;
        }

        public String getDefault_sku_id() {
            return default_sku_id;
        }

        public void setDefault_sku_id(String default_sku_id) {
            this.default_sku_id = default_sku_id;
        }

        public double getMkt_price() {
            return mkt_price;
        }

        public void setMkt_price(double mkt_price) {
            this.mkt_price = mkt_price;
        }

        public int getNospec() {
            return nospec;
        }

        public void setNospec(int nospec) {
            this.nospec = nospec;
        }

        public String getWap_desc() {
            return wap_desc == null ? "" : wap_desc;
        }

        public void setWap_desc(String wap_desc) {
            this.wap_desc = wap_desc;
        }

        public int getIs_freeshipment() {
            return is_freeshipment;
        }

        public void setIs_freeshipment(int is_freeshipment) {
            this.is_freeshipment = is_freeshipment;
        }

        public int getIs_selfshop() {
            return is_selfshop;
        }

        public void setIs_selfshop(int is_selfshop) {
            this.is_selfshop = is_selfshop;
        }

        public int getIs_oversea() {
            return is_oversea;
        }

        public void setIs_oversea(int is_oversea) {
            this.is_oversea = is_oversea;
        }

        public int getIs_sup() {
            return is_sup;
        }

        public void setIs_sup(int is_sup) {
            this.is_sup = is_sup;
        }

        public int getIs_ser() {
            return is_ser;
        }

        public void setIs_ser(int is_ser) {
            this.is_ser = is_ser;
        }

        public List<BuyPromptBean> getBuy_prompt() {
            return buy_prompt;
        }

        public void setBuy_prompt(List<BuyPromptBean> buy_prompt) {
            this.buy_prompt = buy_prompt;
        }

        public String getMeal_type() {
            return meal_type;
        }

        public void setMeal_type(String meal_type) {
            this.meal_type = meal_type;
        }

        public Map<String, MealInfoBean> getMeal_desc() {
            return meal_desc;
        }

        public void setMeal_desc(Map<String, MealInfoBean> meal_desc) {
            this.meal_desc = meal_desc;
        }

        public LinkedHashMap<String, LinkedHashMap<String, String>> getParams() {
            return params;
        }

        public void setParams(LinkedHashMap<String, LinkedHashMap<String, String>> params) {
            this.params = params;
        }

        public List<PromiseVO> getPromise_info() {
            return promise_info;
        }

        public void setPromise_info(List<PromiseVO> promise_info) {
            this.promise_info = promise_info;
        }

        public String getImage_default_id() {
            return image_default_id;
        }

        public void setImage_default_id(String image_default_id) {
            this.image_default_id = image_default_id;
        }

        public String getItem_id() {
            return item_id;
        }

        public void setItem_id(String item_id) {
            this.item_id = item_id;
        }

        public int getShop_id() {
            return shop_id;
        }

        public void setShop_id(int shop_id) {
            this.shop_id = shop_id;
        }

        public int getCat_id() {
            return cat_id;
        }

        public void setCat_id(int cat_id) {
            this.cat_id = cat_id;
        }

        public int getBrand_id() {
            return brand_id;
        }

        public void setBrand_id(int brand_id) {
            this.brand_id = brand_id;
        }

        public String getShop_cat_id() {
            return shop_cat_id;
        }

        public void setShop_cat_id(String shop_cat_id) {
            this.shop_cat_id = shop_cat_id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getSub_title() {
            return sub_title;
        }

        public double getPrice() {
            return price;
        }

        public void setPrice(double price) {
            this.price = price;
        }

        public int getSold_quantity() {
            return sold_quantity;
        }

        public int getStore() {
            return store;
        }

        public void setStore(int store) {
            this.store = store;
        }

        public int getRealStore() {
            return realStore;
        }

        public void setRealStore(int realStore) {
            this.realStore = realStore;
        }

        public boolean isValid() {
            return valid;
        }

        public void setValid(boolean valid) {
            this.valid = valid;
        }

        public SpecBean getSpec() {
            return spec;
        }

        public void setSpec(SpecBean spec) {
            this.spec = spec;
        }

        public List<String> getImages() {
            List<String> bannerImages = new ArrayList<>();

            if (videos != null && !videos.isEmpty()) {
                bannerImages.addAll(videos);
            }

            if (images != null && !images.isEmpty()) {
                bannerImages.addAll(images);
            }

            return bannerImages;
        }

        public void setImages(List<String> images) {
            this.images = images;
        }

        public List<NaturePropsBean> getNatureProps() {
            return natureProps;
        }

        public void setNatureProps(List<NaturePropsBean> natureProps) {
            this.natureProps = natureProps;
        }

        public static class SpecBean {

            private List<SpecSkuBean> specSku;
            private List<SpecsBean> specs;

            public List<SpecSkuBean> getSpecSku() {
                return specSku;
            }

            public void setSpecSku(List<SpecSkuBean> specSku) {
                this.specSku = specSku;
            }

            public List<SpecsBean> getSpecs() {
                return specs;
            }

            public void setSpecs(List<SpecsBean> specs) {
                this.specs = specs;
            }

            public static class SpecSkuBean {

                private String spec_sku_key;
                private String sku_id;
                private String item_id;
                private int store;
                private double price;
                private double mkt_price;

                public String getSpec_sku_key() {
                    return spec_sku_key;
                }

                public void setSpec_sku_key(String spec_sku_key) {
                    this.spec_sku_key = spec_sku_key;
                }

                public String getSku_id() {
                    return sku_id;
                }

                public void setSku_id(String sku_id) {
                    this.sku_id = sku_id;
                }

                public String getItem_id() {
                    return item_id;
                }

                public void setItem_id(String item_id) {
                    this.item_id = item_id;
                }

                public int getStore() {
                    return store;
                }

                public void setStore(int store) {
                    this.store = store;
                }

                public double getPrice() {
                    return price;
                }

                public void setPrice(double price) {
                    this.price = price;
                }

                public double getMkt_price() {
                    return mkt_price;
                }

                public void setMkt_price(double mkt_price) {
                    this.mkt_price = mkt_price;
                }
            }

            public static class SpecsBean {

                private String spec_id;
                private String spec_name;
                private List<SpecValuesBean> spec_values;

                public String getSpec_id() {
                    return spec_id;
                }

                public void setSpec_id(String spec_id) {
                    this.spec_id = spec_id;
                }

                public String getSpec_name() {
                    return spec_name;
                }

                public void setSpec_name(String spec_name) {
                    this.spec_name = spec_name;
                }

                public List<SpecValuesBean> getSpec_values() {
                    return spec_values;
                }

                public void setSpec_values(List<SpecValuesBean> spec_values) {
                    this.spec_values = spec_values;
                }

                public static class SpecValuesBean {

                    private boolean isSelected;// 是否选中
                    private boolean isDisabled;// 是否不可用

                    private String spec_value_id;
                    private String spec_value;
                    private String spec_image;

                    public String getSpec_value_id() {
                        return spec_value_id;
                    }

                    public void setSpec_value_id(String spec_value_id) {
                        this.spec_value_id = spec_value_id;
                    }

                    public String getSpec_value() {
                        return spec_value;
                    }

                    public void setSpec_value(String spec_value) {
                        this.spec_value = spec_value;
                    }

                    public String getSpec_image() {
                        return spec_image;
                    }

                    public void setSpec_image(String spec_image) {
                        this.spec_image = spec_image;
                    }

                    public boolean isSelected() {
                        return isSelected;
                    }

                    public void setSelected(boolean selected) {
                        isSelected = selected;
                    }

                    public boolean isDisabled() {
                        return isDisabled;
                    }

                    public void setDisabled(boolean disabled) {
                        isDisabled = disabled;
                    }
                }
            }

        }

        public static class NaturePropsBean {

            private int prop_id;
            private String prop_name;
            private int prop_value_id;
            private String prop_value;

            public int getProp_id() {
                return prop_id;
            }

            public void setProp_id(int prop_id) {
                this.prop_id = prop_id;
            }

            public String getProp_name() {
                return prop_name;
            }

            public void setProp_name(String prop_name) {
                this.prop_name = prop_name;
            }

            public int getProp_value_id() {
                return prop_value_id;
            }

            public void setProp_value_id(int prop_value_id) {
                this.prop_value_id = prop_value_id;
            }

            public String getProp_value() {
                return prop_value;
            }

            public void setProp_value(String prop_value) {
                this.prop_value = prop_value;
            }
        }

        public static class MealInfoBean {

            private String meal_title;
            private LinkedHashMap<String, List<String>> list;

            public String getMeal_title() {
                return meal_title;
            }

            public void setMeal_title(String meal_title) {
                this.meal_title = meal_title;
            }

            public LinkedHashMap<String, List<String>> getList() {
                return list;
            }

            public void setList(LinkedHashMap<String, List<String>> list) {
                this.list = list;
            }
        }

        public static class BuyPromptBean {

            private String prompt_title;
            private List<String> prompt_content;

            /**
             * 数据接口不统一
             *
             * @return
             */
            public ArrayList<String> getPropmtContent() {
                final Object content = getPrompt_content();
                if (content == null || content instanceof String) {
                    return null;
                }

                return (ArrayList<String>) content;
            }

            public String getPrompt_title() {
                return prompt_title;
            }

            public void setPrompt_title(String prompt_title) {
                this.prompt_title = prompt_title;
            }

            public List<String> getPrompt_content() {
                return prompt_content;
            }

            public void setPrompt_content(List<String> prompt_content) {
                this.prompt_content = prompt_content;
            }
        }


    }

    public static class BatchpriceBean {

        /**
         * @return 单品特价描述
         */
        public String getLabelDesc() {
            if (!TextUtils.isEmpty(getStr())) {
                return getStr();
            }

            return getDesc();
        }

        private String lableName;
        private String str;
        private String desc;

        public String getDesc() {
            return desc;
        }

        public void setDesc(String desc) {
            this.desc = desc;
        }

        public String getLableName() {
            return lableName;
        }

        public void setLableName(String lableName) {
            this.lableName = lableName;
        }

        public String getStr() {
            return str;
        }

        public void setStr(String str) {
            this.str = str;
        }
    }

    public static class CountRateBean {
        private int total;

        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
        }
    }

    public static class PromotionTagBean {

        private List<XydiscountBean> xydiscount;

        public List<XydiscountBean> getXydiscount() {
            return xydiscount;
        }

        public void setXydiscount(List<XydiscountBean> xydiscount) {
            this.xydiscount = xydiscount;
        }

        public static class XydiscountBean {

            private String promotion_tag;
            private String promotion_desc;
            private String rules;

            public String getPromotion_desc() {
                return promotion_desc;
            }

            public void setPromotion_desc(String promotion_desc) {
                this.promotion_desc = promotion_desc;
            }

            public String getPromotion_tag() {
                return promotion_tag;
            }

            public void setPromotion_tag(String promotion_tag) {
                this.promotion_tag = promotion_tag;
            }

            public String getRules() {
                return rules;
            }

            public void setRules(String rules) {
                this.rules = rules;
            }
        }

    }

}

