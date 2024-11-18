package com.yijiago.ecstore.platform.cart.bean;

public class Shopcart {

    private int count;// 商品数量

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void add(String skuId) {
        this.count++;
    }

    public void add(String skuId, int count) {
        this.count += count;
    }

    public void remove(String skuId) {
        this.count--;
    }

    public void remove(String skuId, int quantity) {
        this.count += quantity;
    }

    public void clear() {
        this.count = 0;
    }

}
