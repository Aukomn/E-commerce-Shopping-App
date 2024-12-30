package cn.walmart.app.wemusercenter.usercenter.bean;

import java.util.List;

public class ShopBiaoQianBean {


    public int status;
    public int code;
    public boolean success;
    public List<DataDTO> data;
    public Object message;
    public Object desc;
    public String trace;

    public static class DataDTO {
        public long evaluateTagId;
        public List<String> evaluateTagNames;
    }
}
