package cn.walmart.app.category;

import java.io.Serializable;
import java.util.List;

public class CategoryProductResp implements Serializable {
    public int totalNum;
    public String sequenceId;
    public int isHaveNext; //  #0无数据  1有数据，可翻页
    public List<CategoryProductEntity> dataList;
}
