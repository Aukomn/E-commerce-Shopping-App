/**
 * Copyright 2020 bejson.com
 */
package cn.walmart.app.wemother.login.bean;

public class EncryptionBean {

    private String type;
    private String code;
    private String message;
    private String fullStackTrace;
    private String trace;
    private String ut;
    private String total;
    private Data data;
    private boolean success;
    public void setType(String type) {
        this.type = type;
    }
    public String getType() {
        return type;
    }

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

    public void setFullStackTrace(String fullStackTrace) {
        this.fullStackTrace = fullStackTrace;
    }
    public String getFullStackTrace() {
        return fullStackTrace;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }
    public String getTrace() {
        return trace;
    }

    public void setUt(String ut) {
        this.ut = ut;
    }
    public String getUt() {
        return ut;
    }

    public void setTotal(String total) {
        this.total = total;
    }
    public String getTotal() {
        return total;
    }

    public void setData(Data data) {
        this.data = data;
    }
    public Data getData() {
        return data;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

    public static class Data {

        private String cacheKey;
        private String identification;
        private String timeOut;
        private String cacheCompanyId;
        private String refreshTime;
        private int type;
        private String version;
        private String privateKey;
        private String publicKey;
        private String expirationTime;
        private String ageing;
        public void setCacheKey(String cacheKey) {
            this.cacheKey = cacheKey;
        }
        public String getCacheKey() {
            return cacheKey;
        }

        public void setIdentification(String identification) {
            this.identification = identification;
        }
        public String getIdentification() {
            return identification;
        }

        public void setTimeOut(String timeOut) {
            this.timeOut = timeOut;
        }
        public String getTimeOut() {
            return timeOut;
        }

        public void setCacheCompanyId(String cacheCompanyId) {
            this.cacheCompanyId = cacheCompanyId;
        }
        public String getCacheCompanyId() {
            return cacheCompanyId;
        }

        public void setRefreshTime(String refreshTime) {
            this.refreshTime = refreshTime;
        }
        public String getRefreshTime() {
            return refreshTime;
        }

        public void setType(int type) {
            this.type = type;
        }
        public int getType() {
            return type;
        }

        public void setVersion(String version) {
            this.version = version;
        }
        public String getVersion() {
            return version;
        }

        public void setPrivateKey(String privateKey) {
            this.privateKey = privateKey;
        }
        public String getPrivateKey() {
            return privateKey;
        }

        public void setPublicKey(String publicKey) {
            this.publicKey = publicKey;
        }
        public String getPublicKey() {
            return publicKey;
        }

        public void setExpirationTime(String expirationTime) {
            this.expirationTime = expirationTime;
        }
        public String getExpirationTime() {
            return expirationTime;
        }

        public void setAgeing(String ageing) {
            this.ageing = ageing;
        }
        public String getAgeing() {
            return ageing;
        }

    }

}