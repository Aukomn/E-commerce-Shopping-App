package cn.walmart.app.wemorder.order.service.bean;

public class AddGoods {

    /**
     * created_time : 1584758334
     * is_checked : 1
     * user_id : 123395
     * user_ident : 2b673b8b165a728efe4628bfaed50b9a
     * shop_id : 362
     * obj_type : item
     * item_id : 41151
     * sku_id : 50153
     * title : 测试商品G，请勿下单！
     * image_default_id : https://image.yijiago.com/0d/e9/56/d04050a241022b94943f111cc9a76ed299c4127a.png
     * quantity : 1
     * is_gift : null
     * is_sup : 0
     * promotion_id : null
     * modified_time : 1584758334
     */

    private int created_time;
    private String is_checked;
    private String user_id;
    private String user_ident;
    private int shop_id;
    private String obj_type;
    private int item_id;
    private String sku_id;
    private String title;
    private String image_default_id;
    private int quantity;
    private Object is_gift;
    private int is_sup;
    private Object promotion_id;
    private int modified_time;

    public int getCreated_time() {
        return created_time;
    }

    public void setCreated_time(int created_time) {
        this.created_time = created_time;
    }

    public String getIs_checked() {
        return is_checked;
    }

    public void setIs_checked(String is_checked) {
        this.is_checked = is_checked;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getUser_ident() {
        return user_ident;
    }

    public void setUser_ident(String user_ident) {
        this.user_ident = user_ident;
    }

    public int getShop_id() {
        return shop_id;
    }

    public void setShop_id(int shop_id) {
        this.shop_id = shop_id;
    }

    public String getObj_type() {
        return obj_type;
    }

    public void setObj_type(String obj_type) {
        this.obj_type = obj_type;
    }

    public int getItem_id() {
        return item_id;
    }

    public void setItem_id(int item_id) {
        this.item_id = item_id;
    }

    public String getSku_id() {
        return sku_id;
    }

    public void setSku_id(String sku_id) {
        this.sku_id = sku_id;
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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Object getIs_gift() {
        return is_gift;
    }

    public void setIs_gift(Object is_gift) {
        this.is_gift = is_gift;
    }

    public int getIs_sup() {
        return is_sup;
    }

    public void setIs_sup(int is_sup) {
        this.is_sup = is_sup;
    }

    public Object getPromotion_id() {
        return promotion_id;
    }

    public void setPromotion_id(Object promotion_id) {
        this.promotion_id = promotion_id;
    }

    public int getModified_time() {
        return modified_time;
    }

    public void setModified_time(int modified_time) {
        this.modified_time = modified_time;
    }

}
