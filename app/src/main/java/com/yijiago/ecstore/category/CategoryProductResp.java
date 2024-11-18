package com.yijiago.ecstore.category;

import java.io.Serializable;
import java.util.List;

public class CategoryProductResp implements Serializable {
    public int isHaveNext; //  #0无数据  1有数据，可翻页
    public List<CategoryProductEntity> dataList;
}
