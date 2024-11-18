package com.yijiago.ecstore.platform.goods.bean;

import android.text.TextUtils;

import java.util.List;
import java.util.Map;

public class RateInfoVO {

    private int total_results;
    private List<RateVO> rate;
    private Map<String, String> userName;

    public Map<String, String> getUserName() {
        return userName;
    }

    public void setUserName(Map<String, String> userName) {
        this.userName = userName;
    }

    public int getTotal_results() {
        return total_results;
    }

    public void setTotal_results(int total_results) {
        this.total_results = total_results;
    }

    public List<RateVO> getRate() {
        if (rate != null && !rate.isEmpty() && userName != null && !userName.isEmpty()) {
            for (RateVO rateVO : rate) {
                final String nick = rateVO.getNick();
                if (TextUtils.isEmpty(nick) && userName != null) {
                    rateVO.setNick(userName.get(rateVO.getUser_id()));
                }
            }
        }
        return rate;
    }

    public void setRate(List<RateVO> rate) {
        this.rate = rate;
    }

}
