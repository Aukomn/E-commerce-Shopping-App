package cn.walmart.app.messagecenter.adapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.walmart.app.messagecenter.model.entity.UnreadMsg;

/**
 * @author j0d0pdy
 */
public class MsgListAdapter extends BaseQuickAdapter<UnreadMsg, BaseViewHolder> {

    public MsgListAdapter(@Nullable List<UnreadMsg> data) {
        super(data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, UnreadMsg unreadMsg) {

    }
}
