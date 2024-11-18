package com.yijiago.ecstore.platform.search.bean;

import android.text.TextUtils;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class FilterBean {
    public static String CATEGORY_FILTER = "navCategoryIds";
    public static String PRICE_FILTER = "priceRange";
    public static String BRAND_FILTER = "brandIds";
    public static String ATTRIBUTE_FILTER = "attrValueIds";

    public String type;
    public String id;
    public String name;
    public boolean isSelect;
    public String selectName;
    public String minPrice;
    public String maxPrice;
    public FilterBean parent;
    public List<FilterBean> child =new ArrayList<>();
    public boolean isExpand = true;

    public FilterBean() {
    }

    public FilterBean(String type, String id, String name) {
        this.type = type;
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public FilterBean setId(String id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public FilterBean setName(String name) {
        this.name = name;
        return this;
    }

    public void updateSelectName(String name){
        if (TextUtils.isEmpty(selectName)){
            selectName = name;
        }else {
            String[] names = selectName.split(",");
            int index = -1;
            for (int i = 0; i < names.length; i++) {
                if (names[i].equals(name)){
                    index = i;
                    names[i] = "";
                }
            }
            if (index > -1){
                String sn = "";
                boolean first = true;
                for (String string : names) {
                    if (!TextUtils.isEmpty(string)) {
                        if (first) {
                            first = false;
                            sn = string;
                        } else {
                            sn += "," + string;
                        }
                    }
                }
                selectName = sn;
            }else {
                selectName += ","+name;
            }
        }
        Log.e("szfdzf","selectName:"+selectName);
    }

//    @Override
//    public String toString() {
//        return "FilterBean{" +
//                "id=" + id +
//                ", name='" + name + '\'' +
//                ", isSelect=" + isSelect +
//                ", selectName='" + selectName + '\'' +
//                '}';
//    }
}
