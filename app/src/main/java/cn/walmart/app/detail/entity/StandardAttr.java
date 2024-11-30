package cn.walmart.app.detail.entity;

public class StandardAttr {

    private String image;
    private String body;

    public StandardAttr(String image, String body) {
        this.image = image;
        this.body = body;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

}
