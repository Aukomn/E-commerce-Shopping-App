package cn.walmart.app.wemmodel.buriedpoint;

public class SearchResultBuriedPoint {
    private String component_id;
    private String component_name;
    private String keyword;
    private String search_type;
    private String upc;
    private String upc_name;
    private String upc_index;
    private String upc_type;
    private String upc_biztype;
    private String spu_id;
    private String spu_name;
    private String recommend_service;
    private String original_price;
    private String current_price;

    public SearchResultBuriedPoint(String component_id, String component_name, String keyword, String search_type, String upc, String upc_name, String upc_index, String upc_type, String upc_biztype, String spu_id, String spu_name, String recommend_service, String original_price, String current_price) {
        this.component_id = component_id;
        this.component_name = component_name;
        this.keyword = keyword;
        this.search_type = search_type;
        this.upc = upc;
        this.upc_name = upc_name;
        this.upc_index = upc_index;
        this.upc_type = upc_type;
        this.upc_biztype = upc_biztype;
        this.spu_id = spu_id;
        this.spu_name = spu_name;
        this.recommend_service = recommend_service;
        this.original_price = original_price;
        this.current_price = current_price;
    }

    public String getComponent_id() {
        return component_id;
    }

    public void setComponent_id(String component_id) {
        this.component_id = component_id;
    }

    public String getComponent_name() {
        return component_name;
    }

    public void setComponent_name(String component_name) {
        this.component_name = component_name;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getSearch_type() {
        return search_type;
    }

    public void setSearch_type(String search_type) {
        this.search_type = search_type;
    }

    public String getUpc() {
        return upc;
    }

    public void setUpc(String upc) {
        this.upc = upc;
    }

    public String getUpc_name() {
        return upc_name;
    }

    public void setUpc_name(String upc_name) {
        this.upc_name = upc_name;
    }

    public String getUpc_index() {
        return upc_index;
    }

    public void setUpc_index(String upc_index) {
        this.upc_index = upc_index;
    }

    public String getUpc_type() {
        return upc_type;
    }

    public void setUpc_type(String upc_type) {
        this.upc_type = upc_type;
    }

    public String getUpc_biztype() {
        return upc_biztype;
    }

    public void setUpc_biztype(String upc_biztype) {
        this.upc_biztype = upc_biztype;
    }

    public String getSpu_id() {
        return spu_id;
    }

    public void setSpu_id(String spu_id) {
        this.spu_id = spu_id;
    }

    public String getSpu_name() {
        return spu_name;
    }

    public void setSpu_name(String spu_name) {
        this.spu_name = spu_name;
    }

    public String getRecommend_service() {
        return recommend_service;
    }

    public void setRecommend_service(String recommend_service) {
        this.recommend_service = recommend_service;
    }

    public String getOriginal_price() {
        return original_price;
    }

    public void setOriginal_price(String original_price) {
        this.original_price = original_price;
    }

    public String getCurrent_price() {
        return current_price;
    }

    public void setCurrent_price(String current_price) {
        this.current_price = current_price;
    }
}
