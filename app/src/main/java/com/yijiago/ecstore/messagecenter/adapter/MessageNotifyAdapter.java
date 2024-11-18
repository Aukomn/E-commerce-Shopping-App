package com.yijiago.ecstore.messagecenter.adapter;

import android.content.Context;
import android.text.Html;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.azhon.appupdate.utils.LogUtil;
import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.messagecenter.bean.MessageNotifyBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

/**
 * ClassName: MessageItemAdapter
 * Description: 消息中心基类适配器
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.messagecenter.adapter
 * @date 2021/7/15 10:14 PM
 *
 * 主要逻辑：
 * 1、通过判断类型区分加载的item布局
 *    交易物流 ITEM_MSG_LOGISTICS
 *    账户通知 ITEM_ACCOUNT_NOTIFY
 *    交易物流 ITEM_EVENT_PROMOTION
 *    通知消息 ITEM_NOTIFY_MESSAGE
 *
 */
public class MessageNotifyAdapter extends BaseMultiItemQuickAdapter<MessageNotifyBean.NotifyInfo, BaseViewHolderExt> {
    public static final int ITEM_MSG_LOGISTICS = 0;
    public static final int ITEM_ACCOUNT_NOTIFY = 1;
    public static final int ITEM_EVENT_PROMOTION = 2;
    public static final int ITEM_NOTIFY_MESSAGE = 3;
    private Context mContext;

    public MessageNotifyAdapter(Context context) {
        super(null);
        this.mContext = context;
        addItemType(ITEM_MSG_LOGISTICS, R.layout.message_center_logistics_item);
        addItemType(ITEM_ACCOUNT_NOTIFY, R.layout.message_center_account_notify_item);
        addItemType(ITEM_EVENT_PROMOTION, R.layout.message_center_event_promotion_item);
        addItemType(ITEM_NOTIFY_MESSAGE, R.layout.message_center_msg_notification_item);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, MessageNotifyBean.NotifyInfo item) {
        switch (item.getItemType()) {
            case ITEM_MSG_LOGISTICS:
                //交易物流
                helper.setText(R.id.tv_time, item.getSendTimeStr());
                helper.setText(R.id.tv_title, item.getMsgTitle());
                helper.setText(R.id.tv_content, updateContent(item.getMsgContent()));
                helper.loadImage(R.id.iv_cover, mContext, item.getCoverUrl());
                break;

            case ITEM_ACCOUNT_NOTIFY:
                //账户通知
                helper.setText(R.id.tv_time, item.getSendTimeStr());
                helper.setText(R.id.tv_title, item.getMsgTitle());
                helper.setText(R.id.tv_content, updateContent(item.getMsgContent()));
                break;

            case ITEM_EVENT_PROMOTION:
                //交易物流
                helper.setText(R.id.tv_time, item.getSendTimeStr());
                helper.setText(R.id.tv_title, item.getMsgTitle());
                helper.setText(R.id.tv_content, updateContent(item.getMsgContent()));
                if (TextUtils.isEmpty(item.getH5Url())) {
                    helper.setGone(R.id.iv_cover, false);
                } else {
                    helper.setGone(R.id.iv_cover, true);
                    helper.loadImage(R.id.iv_cover, mContext, item.getH5Url(),10);
                }
                break;

            case ITEM_NOTIFY_MESSAGE:
                //通知消息

                break;
        }
    }

    /**
     * 修改数据
     */
    private String updateContent(String content) {
        if (!TextUtils.isEmpty(content)) {
            if (content.contains("<p>")) {
                content = content.replaceAll("<p>", "");
            }
            if (content.contains("</p>")) {
                content = content.replaceAll("</p>", "");
            }
            if (content.contains("<br />")) {
                content = content.replaceAll("<br />", "\n");
            }
            if (content.contains("&nbsp;")) {
                content = content.replaceAll("&nbsp;", "");
            }
        }
        return content;
    }
}
