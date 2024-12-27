package cn.walmart.app.wemusercenter.usercenter.bean;

import java.util.List;

import cn.walmart.app.wemorder.orderbean.LocalMedia;

public class ShopBiaoQianDataBean {


    public int status;
    public int code;
    public boolean success;
    public List<DataDTO> data;
    public Object message;
    public Object desc;
    public String trace;
    public  class DataDTO {
        public long evaluateTagId;
        public List<evaluateTagNamesDTO> evaluateTagNames;

        public List<evaluateTagNamesDTO> getEvaluateTagNames() {
            return evaluateTagNames;
        }

        public void setEvaluateTagNames(List<evaluateTagNamesDTO> evaluateTagNames) {
            this.evaluateTagNames = evaluateTagNames;
        }

        public long getEvaluateTagId() {
            return evaluateTagId;
        }

        public void setEvaluateTagId(long evaluateTagId) {
            this.evaluateTagId = evaluateTagId;
        }
    }
    public static class evaluateTagNamesDTO {
        public String evaluateTagNames;
        private  boolean isSelect=false;
        public String evaluateTagId;
        public   List<LocalMedia> selectList;

        public List<LocalMedia> getSelectList() {
            return selectList;
        }

        public void setSelectList(List<LocalMedia> selectList) {
            this.selectList = selectList;
        }

        public String getEvaluateTagNames() {
            return evaluateTagNames;
        }

        public void setEvaluateTagNames(String evaluateTagNames) {
            this.evaluateTagNames = evaluateTagNames;
        }

        public boolean isSelect() {
            return isSelect;
        }

        public void setSelect(boolean select) {
            isSelect = select;
        }

        public String getEvaluateTagId() {
            return evaluateTagId;
        }

        public void setEvaluateTagId(String evaluateTagId) {
            this.evaluateTagId = evaluateTagId;
        }
    }
}
