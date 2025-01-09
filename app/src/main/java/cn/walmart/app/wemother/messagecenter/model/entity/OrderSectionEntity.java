package cn.walmart.app.wemother.messagecenter.model.entity;

import com.chad.library.adapter.base.entity.SectionEntity;

/**
 * @author j0d0pdy
 */
public class OrderSectionEntity extends SectionEntity<MsgItem> {
    public OrderSectionEntity(MsgItem item) {
        super(item);
    }

    public OrderSectionEntity(boolean isHeader, String header) {
        super(isHeader, header);
    }
}
