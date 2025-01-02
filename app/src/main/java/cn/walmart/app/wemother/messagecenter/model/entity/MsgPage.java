package cn.walmart.app.wemother.messagecenter.model.entity;

import java.util.List;

/**
 * @author j0d0pdy
 */
public class MsgPage {
    public int pageNo;
    public int totalCount;
    public int pageSize;
    public int totalPage;
    public List<MsgDate> data;
}
