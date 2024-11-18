package com.yijiago.ecstore.platform.goods.bean;

import java.util.ArrayList;

public class RateVO {

    private String nick;
    private String content;
    private ArrayList<String> rate_pic;// 类型有时不一致
    private int score;
    private long created_time;
    private RateVO addInfo;
    private String reply_content;

    private String user_id;
    private String user_name;

    public String getUser_name() {
        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getNick() {
        return nick;
    }

    public void setNick(String nick) {
        this.nick = nick;
    }

    public String getContent() {
        return content == null ? "" : content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public ArrayList<String> getRate_pic() {
        return rate_pic;
    }

    public void setRate_pic(ArrayList<String> rate_pic) {
        this.rate_pic = rate_pic;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public long getCreated_time() {
        return created_time;
    }

    public void setCreated_time(long created_time) {
        this.created_time = created_time;
    }

    public RateVO getAddInfo() {
        return addInfo;
    }

    public void setAddInfo(RateVO addInfo) {
        this.addInfo = addInfo;
    }

    public String getReply_content() {
        return reply_content == null ? "" : reply_content;
    }

    public void setReply_content(String reply_content) {
        this.reply_content = reply_content;
    }

}
