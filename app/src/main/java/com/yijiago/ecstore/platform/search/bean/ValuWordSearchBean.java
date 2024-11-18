package com.yijiago.ecstore.platform.search.bean;

import java.util.List;

public class ValuWordSearchBean{

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    //    public List<ValuWord> getHotword() {
//        return hotword;
//    }
//
//    public void setHotword(List<ValuWord> hotword) {
//        this.hotword = hotword;
//    }
//
//    private List<ValuWord> hotword;
//
//
//    public static class ValuWord {
//        public String getKeyword() {
//            return keyword;
//        }
//
//        public void setKeyword(String keyword) {
//            this.keyword = keyword;
//        }
//
//        public int getCount() {
//            return count;
//        }
//
//        public void setCount(int count) {
//            this.count = count;
//        }
//
//        public Object getAttachedInfo() {
//            return attachedInfo;
//        }
//
//        public void setAttachedInfo(Object attachedInfo) {
//            this.attachedInfo = attachedInfo;
//        }
//
    private String keyword;
    private int count;

//
//    }

}
