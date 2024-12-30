package cn.walmart.app.wemorder.order.platform.bean;


public class ReceiveAddressBean {

    private String code;
    private String message;
    private Data data;
    private boolean success;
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

    public void setSuccess(boolean success) {
        this.success = success;
    }
    public boolean getSuccess() {
        return success;
    }

    public static class Data {

        private String userMobile;
        private String detailAddress;
        private String userName;
        public void setUserMobile(String userMobile) {
            this.userMobile = userMobile;
        }
        public String getUserMobile() {
            return userMobile;
        }

        public void setDetailAddress(String detailAddress) {
            this.detailAddress = detailAddress;
        }
        public String getDetailAddress() {
            return detailAddress;
        }

        public void setUserName(String userName) {
            this.userName = userName;
        }
        public String getUserName() {
            return userName;
        }

    }

}
