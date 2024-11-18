package com.yijiago.ecstore.platform.goods.bean;

import java.util.List;

/**
 * Copyright 2022 bejson.com
 */
public class ServicePlanBean {

    private String code;
    private String message;
    private Data data;
    private String trace;
    private String errorMessage;
    public void setCode(String code) {
        this.code = code;
    }
    public String getCode() {
        return code;
    }

    public void setMessage(String message) {
        this.message = message;
    }
    public String getMessage() {
        return message;
    }

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }
    public String getTrace() {
        return trace;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    public String getErrorMessage() {
        return errorMessage;
    }

    public static class Items {

        private String title;
        private String value;
        private List<Items> items;
        public void setTitle(String title) {
            this.title = title;
        }
        public String getTitle() {
            return title;
        }

        public void setValue(String value) {
            this.value = value;
        }
        public String getValue() {
            return value;
        }

        public void setItems(List<Items> items) {
            this.items = items;
        }
        public List<Items> getItems() {
            return items;
        }

    }

    public static class ContentObject {

        private String title;
        private String value;
        private List<Items> items;
        public void setTitle(String title) {
            this.title = title;
        }
        public String getTitle() {
            return title;
        }

        public void setValue(String value) {
            this.value = value;
        }
        public String getValue() {
            return value;
        }

        public void setItems(List<Items> items) {
            this.items = items;
        }
        public List<Items> getItems() {
            return items;
        }

    }

    public static class Data {

        private long refId;
        private long merchantProductId;
        private String content;
        private int isAvailable;
        private ContentObject contentObject;
        public void setRefId(long refId) {
            this.refId = refId;
        }
        public long getRefId() {
            return refId;
        }

        public void setMerchantProductId(long merchantProductId) {
            this.merchantProductId = merchantProductId;
        }
        public long getMerchantProductId() {
            return merchantProductId;
        }

        public void setContent(String content) {
            this.content = content;
        }
        public String getContent() {
            return content;
        }

        public void setIsAvailable(int isAvailable) {
            this.isAvailable = isAvailable;
        }
        public int getIsAvailable() {
            return isAvailable;
        }

        public void setContentObject(ContentObject contentObject) {
            this.contentObject = contentObject;
        }
        public ContentObject getContentObject() {
            return contentObject;
        }

    }

}
