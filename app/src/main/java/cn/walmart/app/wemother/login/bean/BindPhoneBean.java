/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemother.login.bean;

/**
 * Auto-generated: 2020-12-15 11:18:3
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
public class BindPhoneBean {

    private boolean binded;
    private User_info user_info;
    private String user_flag;

    private long user_id;
    private String accessToken;

    public void setUser_id(long user_id) {
        this.user_id = user_id;
    }

    public long getUser_id() {
        return user_id;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getAccessToken() {
        return accessToken;
    }


    public void setBinded(boolean binded) {
        this.binded = binded;
    }

    public boolean getBinded() {
        return binded;
    }

    public void setUser_info(User_info user_info) {
        this.user_info = user_info;
    }

    public User_info getUser_info() {
        return user_info;
    }

    public void setUser_flag(String user_flag) {
        this.user_flag = user_flag;
    }

    public String getUser_flag() {
        return user_flag;
    }

    public class User_info {

        private String openid;
        private String access_token;
        private String nickname;
        private String figureurl;

        public void setOpenid(String openid) {
            this.openid = openid;
        }

        public String getOpenid() {
            return openid;
        }

        public void setAccess_token(String access_token) {
            this.access_token = access_token;
        }

        public String getAccess_token() {
            return access_token;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public String getNickname() {
            return nickname;
        }

        public void setFigureurl(String figureurl) {
            this.figureurl = figureurl;
        }

        public String getFigureurl() {
            return figureurl;
        }

    }

}