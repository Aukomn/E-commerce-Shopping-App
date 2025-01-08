package cn.walmart.app.wemmodel.buriedpoint;



public class ParamGoodsExt {
    private String component_id;
    private String component_name;
    private int component_index;
    private String component_title;
    private String tab_1;
    private int tab_1_index;
    private String upc;
    private String upc_name;
    private String upc_index;
    private int upc_type;
    private String upc_biztype;
    private String spu_id;
    private String spu_name;
    private RecommendService recommend_service;
    private double original_price;
    private double current_price;

    public void setComponent_id(String component_id) {
        this.component_id = component_id;
    }

    public void setComponent_name(String component_name) {
        this.component_name = component_name;
    }

    public void setComponent_index(int component_index) {
        this.component_index = component_index;
    }

    public void setComponent_title(String component_title) {
        this.component_title = component_title;
    }

    public void setTab_1(String tab_1) {
        this.tab_1 = tab_1;
    }

    public void setTab_1_index(int tab_1_index) {
        this.tab_1_index = tab_1_index;
    }

    public void setUpc(String upc) {
        this.upc = upc;
    }

    public void setUpc_name(String upc_name) {
        this.upc_name = upc_name;
    }

    public void setUpc_index(String upc_index) {
        this.upc_index = upc_index;
    }

    public void setUpc_type(int upc_type) {
        this.upc_type = upc_type;
    }

    public void setUpc_biztype(String upc_biztype) {
        this.upc_biztype = upc_biztype;
    }

    public void setSpu_id(String spu_id) {
        this.spu_id = spu_id;
    }

    public void setSpu_name(String spu_name) {
        this.spu_name = spu_name;
    }

    public void setRecommend_service(RecommendService recommend_service) {
        this.recommend_service = recommend_service;
    }

    public void setOriginal_price(double original_price) {
        this.original_price = original_price;
    }

    public void setCurrent_price(double current_price) {
        this.current_price = current_price;
    }
}
