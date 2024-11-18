package com.yijiago.ecstore.order.myorder.bean;

import java.util.List;


public class VerificationRecordOrderBean {


    private String code;
    private String message;
    private Data data;
    private Boolean success;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public static class Data {
        private String code;
        private String message;
        private List<Data.DataItem> data;
        private Integer total;
        private Integer totalPages;
        private Boolean success;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public List<DataItem> getData() {
            return data;
        }

        public void setData(List<DataItem> data) {
            this.data = data;
        }

        public Integer getTotal() {
            return total;
        }

        public void setTotal(Integer total) {
            this.total = total;
        }

        public Integer getTotalPages() {
            return totalPages;
        }

        public void setTotalPages(Integer totalPages) {
            this.totalPages = totalPages;
        }

        public Boolean getSuccess() {
            return success;
        }

        public void setSuccess(Boolean success) {
            this.success = success;
        }

        public static class DataItem {
            private String id;
            private Long soItemId;
            private String products;
            private String productName;
            private String artNo;
            private String productPicPath;
            private Integer verifyNum;
            private String standard;
            private String createTime;

            public String getId() {
                return id;
            }

            public void setId(String id) {
                this.id = id;
            }

            public Long getSoItemId() {
                return soItemId;
            }

            public void setSoItemId(Long soItemId) {
                this.soItemId = soItemId;
            }

            public String getProducts() {
                return products;
            }

            public void setProducts(String products) {
                this.products = products;
            }

            public String getProductName() {
                return productName;
            }

            public void setProductName(String productName) {
                this.productName = productName;
            }

            public String getArtNo() {
                return artNo;
            }

            public void setArtNo(String artNo) {
                this.artNo = artNo;
            }

            public String getProductPicPath() {
                return productPicPath;
            }

            public void setProductPicPath(String productPicPath) {
                this.productPicPath = productPicPath;
            }

            public Integer getVerifyNum() {
                return verifyNum;
            }

            public void setVerifyNum(Integer verifyNum) {
                this.verifyNum = verifyNum;
            }

            public String getStandard() {
                return standard;
            }

            public void setStandard(String standard) {
                this.standard = standard;
            }

            public String getCreateTime() {
                return createTime;
            }

            public void setCreateTime(String createTime) {
                this.createTime = createTime;
            }
        }
    }
}
