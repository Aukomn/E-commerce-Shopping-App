package cn.walmart.app.wemother.group.bean;

public class ShareRequestItem {

    private String title;
    private String imageUrl;
    private String price;
    private String oldPrice;
    private int top;
    public void setTitle(String title) {
        this.title = title;
    }
    public String getTitle() {
        return title;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    public String getImageUrl() {
        return imageUrl;
    }

    public void setPrice(String price) {
        this.price = price;
    }
    public String getPrice() {
        return price;
    }

    public void setOldPrice(String oldPrice) {
        this.oldPrice = oldPrice;
    }
    public String getOldPrice() {
        return oldPrice;
    }

    public void setTop(int top) {
        this.top = top;
    }
    public int getTop() {
        return top;
    }

}
