package com.yijiago.ecstore.bean;

public class JiGuangMsgBean {

    private int ad_t;
    private String n_content;
    private N_extras n_extras;
    private int n_flag;
    private int n_style;
    private String n_uri_action;
    private String n_uri_activity;
    private String msg_id;
    private String rom_type;
    private long notification_id;
    private String _j_data_;

    public void setAd_t(int ad_t) {
        this.ad_t = ad_t;
    }

    public int getAd_t() {
        return ad_t;
    }

    public void setN_content(String n_content) {
        this.n_content = n_content;
    }

    public String getN_content() {
        return n_content;
    }

    public void setN_extras(N_extras n_extras) {
        this.n_extras = n_extras;
    }

    public N_extras getN_extras() {
        return n_extras;
    }

    public void setN_flag(int n_flag) {
        this.n_flag = n_flag;
    }

    public int getN_flag() {
        return n_flag;
    }

    public void setN_style(int n_style) {
        this.n_style = n_style;
    }

    public int getN_style() {
        return n_style;
    }

    public void setN_uri_action(String n_uri_action) {
        this.n_uri_action = n_uri_action;
    }

    public String getN_uri_action() {
        return n_uri_action;
    }

    public void setN_uri_activity(String n_uri_activity) {
        this.n_uri_activity = n_uri_activity;
    }

    public String getN_uri_activity() {
        return n_uri_activity;
    }

    public void setMsg_id(String msg_id) {
        this.msg_id = msg_id;
    }

    public String getMsg_id() {
        return msg_id;
    }

    public void setRom_type(String rom_type) {
        this.rom_type = rom_type;
    }

    public String getRom_type() {
        return rom_type;
    }

    public void setNotification_id(long notification_id) {
        this.notification_id = notification_id;
    }

    public long getNotification_id() {
        return notification_id;
    }

    public void set_j_data_(String _j_data_) {
        this._j_data_ = _j_data_;
    }

    public String get_j_data_() {
        return _j_data_;
    }

    public static class N_extras {

        private String extra;
        private String msgType;

        public void setExtra(String extra) {
            this.extra = extra;
        }

        public String getExtra() {
            return extra;
        }

        public void setMsgType(String msgType) {
            this.msgType = msgType;
        }

        public String getMsgType() {
            return msgType;
        }

    }

    public static class extraBean {

        private String appUrl;
        private String mark;

        public void setAppUrl(String appUrl) {
            this.appUrl = appUrl;
        }

        public String getAppUrl() {
            return appUrl;
        }

        public void setMark(String mark) {
            this.mark = mark;
        }

        public String getMark() {
            return mark;
        }

    }

}
