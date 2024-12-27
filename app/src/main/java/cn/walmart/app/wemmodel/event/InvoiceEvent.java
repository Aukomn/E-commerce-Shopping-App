package cn.walmart.app.wemmodel.event;

//发票事件
public class InvoiceEvent {
    private String companyName;
    private String companyNo;

    public InvoiceEvent(String companyName, String companyNo) {
        this.companyName = companyName;
        this.companyNo = companyNo;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyNo() {
        return companyNo;
    }

    public void setCompanyNo(String companyNo) {
        this.companyNo = companyNo;
    }
}
