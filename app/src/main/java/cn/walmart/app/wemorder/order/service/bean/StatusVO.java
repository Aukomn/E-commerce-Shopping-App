package cn.walmart.app.wemorder.order.service.bean;

public class StatusVO {

    public boolean isSuccessful() {
        return "success".equalsIgnoreCase(status);
    }

    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}
