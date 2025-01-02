package cn.walmart.app.wemorder.order.platform.model;

import android.os.Parcel;
import android.os.Parcelable;

public class InvoiceVat implements Parcelable {

    // 开票类型 normal普通发票，vat 增值税发票, notuse 不需要发票
    public static final String TYPE_NORAML = "normal";
    public static final String TYPE_VAT = "vat";
    public static final String TYPE_NOTUSE = "notuse";

    public static final String TITLE_UNIT = "unit";// 单位
    public static final String TITLE_INDIVIDUAL = "individual";// 个人

    private String title;
    private String content;
    private String company_name;
    private String company_address;
    private String registration_number;
    private String bankname;
    private String bankaccount;
    private String company_phone;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCompany_name() {
        return company_name;
    }

    public void setCompany_name(String company_name) {
        this.company_name = company_name;
    }

    public String getCompany_address() {
        return company_address;
    }

    public void setCompany_address(String company_address) {
        this.company_address = company_address;
    }

    public String getRegistration_number() {
        return registration_number;
    }

    public void setRegistration_number(String registration_number) {
        this.registration_number = registration_number;
    }

    public String getBankname() {
        return bankname;
    }

    public void setBankname(String bankname) {
        this.bankname = bankname;
    }

    public String getBankaccount() {
        return bankaccount;
    }

    public void setBankaccount(String bankaccount) {
        this.bankaccount = bankaccount;
    }

    public String getCompany_phone() {
        return company_phone;
    }

    public void setCompany_phone(String company_phone) {
        this.company_phone = company_phone;
    }


    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.title);
        dest.writeString(this.content);
        dest.writeString(this.company_name);
        dest.writeString(this.company_address);
        dest.writeString(this.registration_number);
        dest.writeString(this.bankname);
        dest.writeString(this.bankaccount);
        dest.writeString(this.company_phone);
    }

    public InvoiceVat() {
    }

    protected InvoiceVat(Parcel in) {
        this.title = in.readString();
        this.content = in.readString();
        this.company_name = in.readString();
        this.company_address = in.readString();
        this.registration_number = in.readString();
        this.bankname = in.readString();
        this.bankaccount = in.readString();
        this.company_phone = in.readString();
    }

    public static final Creator<InvoiceVat> CREATOR = new Creator<InvoiceVat>() {
        @Override
        public InvoiceVat createFromParcel(Parcel source) {
            return new InvoiceVat(source);
        }

        @Override
        public InvoiceVat[] newArray(int size) {
            return new InvoiceVat[size];
        }
    };
}
