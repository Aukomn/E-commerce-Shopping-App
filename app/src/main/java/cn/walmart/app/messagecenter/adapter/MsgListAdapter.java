package cn.walmart.app.messagecenter.adapter;

import android.text.TextUtils;
import android.widget.ImageView;
import android.widget.TextView;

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
        ImageView iconView = baseViewHolder.getView(R.id.icon_iv);
        TextView titleView = baseViewHolder.getView(R.id.title_tv);

        if (unreadMsg.messageType == PrivateMsgType.ORDER.value) {
            iconView.setImageResource(R.drawable.icon_msg_centre_order);
            titleView.setText(R.string.msg_of_order);
        } else if (unreadMsg.messageType == PrivateMsgType.ACCOUNT.value) {
            iconView.setImageResource(R.drawable.icon_msg_centre_account);
            titleView.setText(R.string.my_account);
        } else if (unreadMsg.messageType == PrivateMsgType.MARKETING.value) {
            iconView.setImageResource(R.drawable.icon_msg_centre_marketing);
            titleView.setText(R.string.marketing_activity);
        } else {
            if (unreadMsg.iconUrl != null) {
                Glide.with(mContext).load(unreadMsg).centerCrop().into(iconView);
            }

            if (unreadMsg.msgTitle != null) {
                titleView.setText(unreadMsg.msgTitle);
            }
        }

        baseViewHolder.setText(R.id.content_tv, unreadMsg.msgContent);
        if (TextUtils.isEmpty(unreadMsg.msgContent)){
            baseViewHolder.setGone(R.id.content_iv,false);
        }else {
            baseViewHolder.setGone(R.id.content_iv,true);
        }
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
