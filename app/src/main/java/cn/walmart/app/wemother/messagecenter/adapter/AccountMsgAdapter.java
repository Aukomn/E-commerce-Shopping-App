package cn.walmart.app.wemother.messagecenter.adapter;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseSectionQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.Collections;

import cn.walmart.app.R;
import cn.walmart.app.wemother.messagecenter.model.entity.OrderSectionEntity;

/**
 * @author j0d0pdy
 */
public class AccountMsgAdapter extends BaseSectionQuickAdapter<OrderSectionEntity, BaseViewHolder> {
    public AccountMsgAdapter() {
        super(R.layout.item_account_msg, R.layout.item_section_list_header_time, Collections.emptyList());
    }

    @Override
    protected void convertHead(BaseViewHolder baseViewHolder, OrderSectionEntity orderSectionEntity) {
        baseViewHolder.setText(R.id.date_tv, orderSectionEntity.header);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, OrderSectionEntity orderSectionEntity) {
        baseViewHolder.setGone(R.id.unread_flag_v, orderSectionEntity.t.isRead == 0);
        baseViewHolder.setText(R.id.title_tv, orderSectionEntity.t.msgTitle);
        baseViewHolder.setText(R.id.content_tv, orderSectionEntity.t.msgContent);
        baseViewHolder.setText(R.id.sub_content_tv, orderSectionEntity.t.sendTimeStr);
    }
}
