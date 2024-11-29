package cn.walmart.app.messagecenter.adapter;

import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import cn.walmart.app.R;
import cn.walmart.app.messagecenter.model.entity.UnreadMsg;

/**
 * @author j0d0pdy
 */
public class MsgListAdapter extends BaseQuickAdapter<UnreadMsg, BaseViewHolder> {

    public MsgListAdapter() {
        super(R.layout.item_private_msg);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, UnreadMsg unreadMsg) {
        if (unreadMsg.iconUrl != null) {
            ImageView iconView = baseViewHolder.getView(R.id.icon_iv);
            Glide.with(mContext).load(unreadMsg).centerCrop().into(iconView);
        }

        baseViewHolder.setText(R.id.title_tv, unreadMsg.msgTitle);
        baseViewHolder.setText(R.id.content_tv, unreadMsg.msgContent);

        if (unreadMsg.unReadMsgCount > 0) {
            baseViewHolder.setVisible(R.id.unread_count_tv, true);
            baseViewHolder.setText(R.id.unread_count_tv,
                    unreadMsg.unReadMsgCount > 99
                            ? String.valueOf(unreadMsg.unReadMsgCount)
                            : "99+");

        } else {
            baseViewHolder.setVisible(R.id.unread_count_tv, false);
        }
    }
}
