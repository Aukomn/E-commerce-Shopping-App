package cn.walmart.app.wemcategory.data;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @author j0d0pdy
 */
@IntDef({SortType.DEFAULT, SortType.ASC, SortType.DEC})
@Retention(RetentionPolicy.SOURCE)
public @interface SortType {
    // 默认
    int DEFAULT = -1;
    // 升序
    int ASC = 0;
    // 降序
    int DEC = 1;
}
