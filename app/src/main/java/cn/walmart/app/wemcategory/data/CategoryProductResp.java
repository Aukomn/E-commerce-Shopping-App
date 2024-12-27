package cn.walmart.app.wemcategory.data;

import java.io.Serializable;
import java.util.List;

import cn.walmart.app.wemcategory.model.CategoryProductEntity;

public class CategoryProductResp implements Serializable {
    public int totalNum;
    public String sequenceId;
    public int isHaveNext; //  #0无数据  1有数据，可翻页
    public List<CategoryProductEntity> dataList;
}
