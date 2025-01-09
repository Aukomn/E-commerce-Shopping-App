package cn.walmart.app.wemorder.order.platform.bean;


import cn.walmart.app.wemorder.order.platform.model.InvoiceMakeType;
import cn.walmart.app.wemorder.order.platform.model.InvoiceVat;

public class InvoiceVO {

    /**
     * address : 江西省九江市柴桑区规划路以北规划二路以南渊明北路延伸线以东
     * creditCode : 91360403314613600C
     * name : 联盛易佳电子商务有限公司
     * econKind : 其他有限责任公司
     * tel : 0792-8320312
     * status : 存续（在营、开业、在册）
     */
    public String address;
    public String creditCode;
    public String name;
    public String econKind;
    public String tel;
    public String status;
    public String bank;
    public String bankAccount;
    public String companyId;
    public String createTime;
    public String extField1;
    public String extField2;
    public String extField3;
    public String id;
    public String isDeleted;
    public String number;
    public String updateTime;


    /**
     * invoice_type : notuse
     * invoice_title : individual
     * invoice_content : null
     * invoice_vat : {"company_name":null,"registration_number":null,"company_address":null,"bankname":null,"bankaccount":null,"company_phone":null}
     */


    /**
     * "address":"江西省九江市柴桑区规划路以北规划二路以南渊明北路延伸线以东","bank":"九江银行股份有限公司湓浦支行","bankAccount":"727080100100101823","companyId":null,"createTime":null,"creditCode":"91360403314613600C","econKind":"其他有限责任公司","extField1":null,"extField2":null,"extField3":null,"id":null,"isDeleted":null,"name":"联盛易佳电子商务有限公司","number":null,"status":"存续（在营、开业、在册）","tel":"0792-8320312","updateTime":null
     */

    @InvoiceMakeType
    private String invoice_type;
    private String invoice_title;
    private Object invoice_content;
    private InvoiceVat invoice_vat;


    public String getBank() {
        return bank;
    }

    public void setBank(String bank) {
        this.bank = bank;
    }

    public String getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getExtField1() {
        return extField1;
    }

    public void setExtField1(String extField1) {
        this.extField1 = extField1;
    }

    public String getExtField2() {
        return extField2;
    }

    public void setExtField2(String extField2) {
        this.extField2 = extField2;
    }

    public String getExtField3() {
        return extField3;
    }

    public void setExtField3(String extField3) {
        this.extField3 = extField3;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(String isDeleted) {
        this.isDeleted = isDeleted;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public InvoiceVO() {
        invoice_type = InvoiceVat.TYPE_NOTUSE;
    }

    public String getInvoice_type() {
        return invoice_type;
    }

    public void setInvoice_type(String invoice_type) {
        this.invoice_type = invoice_type;
    }

    public String getInvoice_title() {
        return invoice_title;
    }

    public void setInvoice_title(String invoice_title) {
        this.invoice_title = invoice_title;
    }

    public Object getInvoice_content() {
        return invoice_content;
    }

    public void setInvoice_content(Object invoice_content) {
        this.invoice_content = invoice_content;
    }

    public InvoiceVat getInvoice_vat() {
        return invoice_vat;
    }

    public void setInvoice_vat(InvoiceVat invoice_vat) {
        this.invoice_vat = invoice_vat;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCreditCode() {
        return creditCode;
    }

    public void setCreditCode(String creditCode) {
        this.creditCode = creditCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEconKind() {
        return econKind;
    }

    public void setEconKind(String econKind) {
        this.econKind = econKind;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
