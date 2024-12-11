package cn.walmart.app.platform.home.bean;

import cn.walmart.app.R;

import java.util.ArrayList;
import java.util.List;

/**
 * 首页接口数据与原来的结构不一致，重新定义方便解析
 */
public class NewWidgets {

    private String widgets_type;

    private ParamsBean params;

    public class ParamsBean {
        /*
        * "selected": "2",
            "titleicon": "http://www.yijiago.com/themes/appmall/images/m_goods.png",
            "title": "测试TEST标题",
            "titlecolor": "#FF0000",
            "background": "https://beta.helltemplar.top/images/ac/ca/69/d252022c70530a070c8cfda468bc3138f876f194.jpg",
            "moreurlcolor": "#FF0000",
            "moreurltext": "我要更多",
            "moreurlicon": "http://pre.yijiago.com/images/4e/71/51/62503069204512dfc04890bbfaec9777d22cc6ef.png_l.png",
            "more_url": "#/help",
            *
        * */

        private String bgimg;

        private List<PicBean> text;

        private String title;

        private String titleicon;

        private String titlecolor;

        private String background;

        private String bgcolor;

        private String moreurlcolor;

        private String moreurltext;

        private String moreurlicon;

        private String more_url;

        private String selected;

        private String link;

        private String logo;

        private String logotarget;

        private List<ItemBean> item;
        private List<ItemBean> item_hot;// 合并数据，太乱了

        private List<PicBean> pic;

        private List<List<StyleGroupBean>> styleGroup;

        public List<List<StyleGroupBean>> getStyleGroup() {
            return styleGroup;
        }

        public List<ItemBean> getItem_hot() {
            return item_hot;
        }

        public void setItem_hot(List<ItemBean> item_hot) {
            this.item_hot = item_hot;
        }

        public String getLink() {
            return link;
        }

        public void setLink(String link) {
            this.link = link;
        }

        public String getBgcolor() {
            return bgcolor;
        }

        public void setBgcolor(String bgcolor) {
            this.bgcolor = bgcolor;
        }

        public void setStyleGroup(List<List<StyleGroupBean>> styleGroup) {
            this.styleGroup = styleGroup;
        }

        public class StyleGroupBean {
            private String id;

            private String width;

            public String getId() {
                return id;
            }

            public void setId(String id) {
                this.id = id;
            }

            public String getWidth() {
                return width;
            }

            public void setWidth(String width) {
                this.width = width;
            }
        }

        public String getLogo() {
            return logo;
        }

        public void setLogo(String logo) {
            this.logo = logo;
        }

        public String getLogotarget() {
            return logotarget;
        }

        public void setLogotarget(String logotarget) {
            this.logotarget = logotarget;
        }

        public List<ItemBean> getItem() {
            final List<ItemBean> itemBeanList = new ArrayList<ItemBean>();
            if (item_hot != null && !item_hot.isEmpty()) {
                for (ItemBean itemBean : item_hot) {
                    itemBean.setHot(true);
                    itemBeanList.add(itemBean);
                }
            }
            if (item != null && !item.isEmpty()) {
                itemBeanList.addAll(item);
            }
            return itemBeanList;
        }

        public void setItem(List<ItemBean> item) {
            this.item = item;
        }

        public String getTitle() {
            return title != null ? title.trim() : "";
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public List<PicBean> getPic() {
            return pic;
        }

        public void setPic(List<PicBean> pic) {
            this.pic = pic;
        }

        public String getTitleicon() {
            return titleicon;
        }

        public void setTitleicon(String titleicon) {
            this.titleicon = titleicon;
        }

        public String getTitlecolor() {
            return titlecolor;
        }

        public void setTitlecolor(String titlecolor) {
            this.titlecolor = titlecolor;
        }

        public String getBackground() {
            return background;
        }

        public void setBackground(String background) {
            this.background = background;
        }

        public String getMoreurlcolor() {
            return moreurlcolor;
        }

        public void setMoreurlcolor(String moreurlcolor) {
            this.moreurlcolor = moreurlcolor;
        }

        public String getMoreurltext() {
            return moreurltext;
        }

        public void setMoreurltext(String moreurltext) {
            this.moreurltext = moreurltext;
        }

        public String getMoreurlicon() {
            return moreurlicon;
        }

        public void setMoreurlicon(String moreurlicon) {
            this.moreurlicon = moreurlicon;
        }

        public String getMore_url() {
            return more_url;
        }

        public void setMore_url(String more_url) {
            this.more_url = more_url;
        }

        public String getSelected() {
            return selected;
        }

        public void setSelected(String selected) {
            this.selected = selected;
        }

        public String getBgimg() {
            return bgimg;
        }

        public void setBgimg(String bgimg) {
            this.bgimg = bgimg;
        }

        public List<PicBean> getText() {
            return text;
        }

        public void setText(List<PicBean> text) {
            this.text = text;
        }

        public class ItemBean {

            private boolean isHot;

            public String getDiscount() {
                final double currentPrice = getCurrentPrice();
                final double sourcePrice = getSourcePrice();

                if (currentPrice <= 0 || sourcePrice <= 0) {
                    return "";
                }
                if (currentPrice == sourcePrice) {
                    return "";
                }

                return String.format("%.1f折", currentPrice / sourcePrice * 10);
            }

            public int getGoodsLabel() {
//                if (activityDetail != null) {
//                    return R.mipmap.ic_goods_label_snap_up;
////                }
////                if (preshellDetail != null) {
//                    return R.mipmap.ic_goods_label_pre_sales;
////                }
////                if (isHot) {
//                    return R.mipmap.goods_hot;
//                }
                return 0;
            }

            public String getGoodsActiveDescLabel() {
                if (batchpriceDetail != null) {
                    return batchpriceDetail.getLableName();
                }
                if (promotion_tag != null && !promotion_tag.isEmpty()) {
                    return promotion_tag.get(0);
                }

                return "";
            }

            /**
             * @return 当前价格（处理活动商品价格问题）
             */
            public double getCurrentPrice() {
                if (activityDetail != null) {
                    return activityDetail.getActivity_price();
                }
                if (preshellDetail != null) {
                    return preshellDetail.getItemList().get(0).getPreshell_price();
                }
                if (batchpriceDetail != null) {
                    return batchpriceDetail.getItemList().get(0).getChangeprice();
                }
                return price;
            }

            /**
             * @return 原格（处理活动商品价格问题）
             */
            public double getSourcePrice() {
                if (activityDetail != null) {
                    return activityDetail.getPrice();
                }
                if (preshellDetail != null) {
                    return preshellDetail.getItemList().get(0).getPrice();
                }
                if (batchpriceDetail != null) {
                    return batchpriceDetail.getItemList().get(0).getPrice();
                }
                return mkt_price;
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

            private String item_id;
            private String title;
            private String image_default_id;
            private double price;
            private double mkt_price;
            private String basePrice;
            private int is_freeshipment;
            private int is_oversea;
            private int is_selfshop;
            private int shop_id;
            private String publish_status;
            private String recommend_status;
            private int sold_quantity;
            private String nospec;
            private int sku_id;
            private Object promotion;
            private int realStore;
            private int sold_num;
            private List<String> promotion_tag;
            private ActivityBean activity;
            private ActivityVO activityDetail;
            private PreSaleVO preshellDetail;
            private BatchpriceVO batchpriceDetail;

            public boolean isHot() {
                return isHot;
            }

            public void setHot(boolean hot) {
                isHot = hot;
            }

            public List<String> getPromotion_tag() {
                return promotion_tag;
            }

            public void setPromotion_tag(List<String> promotion_tag) {
                this.promotion_tag = promotion_tag;
            }

            public String getBasePrice() {
                return basePrice;
            }

            public void setBasePrice(String basePrice) {
                this.basePrice = basePrice;
            }

            public ActivityVO getActivityDetail() {
                return activityDetail;
            }

            public void setActivityDetail(ActivityVO activityDetail) {
                this.activityDetail = activityDetail;
            }

            public BatchpriceVO getBatchpriceDetail() {
                return batchpriceDetail;
            }

            public void setBatchpriceDetail(BatchpriceVO batchpriceDetail) {
                this.batchpriceDetail = batchpriceDetail;
            }

            public int getSold_num() {
                return sold_num;
            }

            public void setSold_num(int sold_num) {
                this.sold_num = sold_num;
            }

            public PreSaleVO getPreshellDetail() {
                return preshellDetail;
            }

            public void setPreshellDetail(PreSaleVO preshellDetail) {
                this.preshellDetail = preshellDetail;
            }

            public int getRealStore() {
                return realStore;
            }

            public void setRealStore(int realStore) {
                this.realStore = realStore;
            }

            public String getItem_id() {
                return item_id;
            }

            public void setItem_id(String item_id) {
                this.item_id = item_id;
            }

            public String getTitle() {
                return title;
            }

            public void setTitle(String title) {
                this.title = title;
            }

            public double getPrice() {
                return price;
            }

            public void setPrice(double price) {
                this.price = price;
            }

            public String getImage_default_id() {
                return image_default_id;
            }

            public void setImage_default_id(String image_default_id) {
                this.image_default_id = image_default_id;
            }

            public double getMkt_price() {
                return mkt_price;
            }

            public void setMkt_price(double mkt_price) {
                this.mkt_price = mkt_price;
            }

            public int getIs_freeshipment() {
                return is_freeshipment;
            }

            public void setIs_freeshipment(int is_freeshipment) {
                this.is_freeshipment = is_freeshipment;
            }

            public int getIs_oversea() {
                return is_oversea;
            }

            public void setIs_oversea(int is_oversea) {
                this.is_oversea = is_oversea;
            }

            public int getIs_selfshop() {
                return is_selfshop;
            }

            public void setIs_selfshop(int is_selfshop) {
                this.is_selfshop = is_selfshop;
            }

            public int getShop_id() {
                return shop_id;
            }

            public void setShop_id(int shop_id) {
                this.shop_id = shop_id;
            }

            public String getPublish_status() {
                return publish_status;
            }

            public void setPublish_status(String publish_status) {
                this.publish_status = publish_status;
            }

            public String getRecommend_status() {
                return recommend_status;
            }

            public void setRecommend_status(String recommend_status) {
                this.recommend_status = recommend_status;
            }

            public int getSold_quantity() {
                return sold_quantity;
            }

            public void setSold_quantity(int sold_quantity) {
                this.sold_quantity = sold_quantity;
            }

            public String getNospec() {
                return nospec;
            }

            public void setNospec(String nospec) {
                this.nospec = nospec;
            }

            public int getSku_id() {
                return sku_id;
            }

            public void setSku_id(int sku_id) {
                this.sku_id = sku_id;
            }

            public Object getPromotion() {
                return promotion;
            }

            public void setPromotion(Object promotion) {
                this.promotion = promotion;
            }

            public ActivityBean getActivity() {
                return activity;
            }

            public void setActivity(ActivityBean activity) {
                this.activity = activity;
            }

            public class ActivityBean {
                private String activity_id;
                private String item_id;
                private String activity_tag;
                private String price;
                private String activity_price;

                public String getActivity_id() {
                    return activity_id;
                }

                public void setActivity_id(String activity_id) {
                    this.activity_id = activity_id;
                }

                public String getItem_id() {
                    return item_id;
                }

                public void setItem_id(String item_id) {
                    this.item_id = item_id;
                }

                public String getActivity_tag() {
                    return activity_tag;
                }

                public void setActivity_tag(String activity_tag) {
                    this.activity_tag = activity_tag;
                }

                public String getPrice() {
                    return price;
                }

                public void setPrice(String price) {
                    this.price = price;
                }

                public String getActivity_price() {
                    return activity_price;
                }

                public void setActivity_price(String activity_price) {
                    this.activity_price = activity_price;
                }
            }
        }

        public class PicBean {

            /*{
                "id": "1582080608343",
                "link": "https://beta.helltemplar.top/images/8d/64/48/e28fc300f3eedf97bf25b79a8eb742432297006a.png_l.png",
                "linktext": "时间",
                "linktextcolor": "rgb(11,22,33)",
                "linkext": "https://beta.helltemplar.top/images/ac/ca/69/d252022c70530a070c8cfda468bc3138f876f194.jpg",
                "linktarget": "22"

                "l_img": "https://beta.helltemplar.top/images/18/b1/eb/b545c5b0e26587dc4f8025cc73e151f4846af594.jpg",
                "width": "580",
                "height": "270",
                "s_img": "https://beta.helltemplar.top/images/6c/4a/aa/b175e66127c8b2c76b303f9e25016ef4c49c515c.jpg",
                "s_width": "300",
                "s_height": "200"
            }*/

            private String id;
            private String link;
            private String linkback;
            private String linktext;
            private String linktextcolor;
            private String linkext;
            private String url_type;
            private String linktarget;
            private String linkinfo;
            private String logo;
            private String l_img;

            private int width;
            private int height;

            private String s_img;
            private int s_width;
            private int s_height;

            public String getLinkback() {
                return linkback;
            }

            public void setLinkback(String linkback) {
                this.linkback = linkback;
            }

            public String getL_img() {
                return l_img;
            }

            public void setL_img(String l_img) {
                this.l_img = l_img;
            }

            public int getWidth() {
                return width;
            }

            public void setWidth(int width) {
                this.width = width;
            }

            public int getHeight() {
                return height;
            }

            public void setHeight(int height) {
                this.height = height;
            }

            public String getS_img() {
                return s_img;
            }

            public void setS_img(String s_img) {
                this.s_img = s_img;
            }

            public int getS_width() {
                return s_width;
            }

            public void setS_width(int s_width) {
                this.s_width = s_width;
            }

            public int getS_height() {
                return s_height;
            }

            public void setS_height(int s_height) {
                this.s_height = s_height;
            }

            public String getLogo() {
                return logo;
            }

            public void setLogo(String logo) {
                this.logo = logo;
            }

            public String getLinktext() {
                return linktext;
            }

            public void setLinktext(String linktext) {
                this.linktext = linktext;
            }

            public String getLinktextcolor() {
                return linktextcolor;
            }

            public void setLinktextcolor(String linktextcolor) {
                this.linktextcolor = linktextcolor;
            }

            public String getLinkext() {
                return linkext;
            }

            public void setLinkext(String linkext) {
                this.linkext = linkext;
            }

            public String getId() {
                return id;
            }

            public void setId(String id) {
                this.id = id;
            }

            public String getLink() {
                return link;
            }

            public void setLink(String link) {
                this.link = link;
            }

            public String getUrl_type() {
                return url_type;
            }

            public void setUrl_type(String url_type) {
                this.url_type = url_type;
            }

            public String getLinktarget() {
                return linktarget;
            }

            public void setLinktarget(String linktarget) {
                this.linktarget = linktarget;
            }

            public String getLinkinfo() {
                return linkinfo;
            }

            public void setLinkinfo(String linkinfo) {
                this.linkinfo = linkinfo;
            }
        }
    }

    public String getWidgets_type() {
        return widgets_type;
    }

    public void setWidgets_type(String widgets_type) {
        this.widgets_type = widgets_type;
    }

    public ParamsBean getParams() {
        return params;
    }

    public void setParams(ParamsBean params) {
        this.params = params;
    }

}
