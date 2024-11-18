package com.yijiago.ecstore.platform.cart.bean;

public class ShopcartGoodsBean {

    public void setChecked(boolean checked) {
        setIs_checked(checked ? 1 : 0);
    }

    /**
     * {"cart_id":1,"is_checked":1,"selected_promotion":13,"totalQuantity":2},{"cart_id":7,"is_checked":1,"selected_promotion":0,"totalQuantity":1}
     */
    private String cart_id;
    private int is_checked;
    private String selected_promotion;
    private int totalQuantity;

    public ShopcartGoodsBean() {
    }

    public ShopcartGoodsBean(String cart_id, boolean checked, int totalQuantity) {
        this.cart_id = cart_id;
        this.is_checked = checked ? 1 : 0;
        this.totalQuantity = totalQuantity;
    }

    public String getCart_id() {
        return cart_id;
    }

    public void setCart_id(String cart_id) {
        this.cart_id = cart_id;
    }

    public int getIs_checked() {
        return is_checked;
    }

    public void setIs_checked(int is_checked) {
        this.is_checked = is_checked;
    }

    public String getSelected_promotion() {
        return selected_promotion;
    }

    public void setSelected_promotion(String selected_promotion) {
        this.selected_promotion = selected_promotion;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

}
