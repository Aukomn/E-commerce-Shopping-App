package com.yijiago.ecstore.platform.cart.bean;

public class PromiseVO {

    /**
     * promise_id : 1
     * logo : https://www.yijiago.com/images/d8/37/6b/3ae41129f2e7caef683467e5127eff084d68f9d5.png
     * content : 100%正品保证
     * createtime : null
     * type : 0
     */
    private String promise_id;
    private String type;
    private String logo;
    private String content;
    private String createtime;

    public String getPromise_id() {
        return promise_id;
    }

    public void setPromise_id(String promise_id) {
        this.promise_id = promise_id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreatetime() {
        return createtime;
    }

    public void setCreatetime(String createtime) {
        this.createtime = createtime;
    }
}
