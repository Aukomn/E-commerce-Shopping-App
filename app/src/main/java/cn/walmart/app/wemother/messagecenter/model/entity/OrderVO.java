package cn.walmart.app.wemother.messagecenter.model.entity;

import java.util.List;

/**
 * @author j0d0pdy
 */
public class OrderVO {
    public int pageNo;
    public int totalCount;
    public int pageSize;
    public int totalPage;

    public int targetPageNo;
    public boolean succeed;

    public List<OrderSectionEntity> data;
}
