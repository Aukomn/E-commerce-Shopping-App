package cn.walmart.app.wemcategory.data;

import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@StringDef({FieldType.PRICE, FieldType.SALE_NUM})
@Retention(RetentionPolicy.SOURCE)
public @interface FieldType {
    String PRICE = "price";
    String SALE_NUM = "saleNum";
}
