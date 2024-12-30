package cn.walmart.app.wemorder.order.platform.model;

import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@StringDef({InvoiceVat.TYPE_NORAML, InvoiceVat.TYPE_NOTUSE, InvoiceVat.TYPE_VAT})
@Retention(RetentionPolicy.SOURCE)
public @interface InvoiceMakeType {
}
