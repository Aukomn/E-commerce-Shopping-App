package com.yijiago.ecstore.category;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@IntDef({SortType.ASC, SortType.DEC})
@Retention(RetentionPolicy.SOURCE)
public @interface SortType {
    int ASC = 0; //升序
    int DEC = 1; //降序
}
