package cn.walmart.app.messagecenter.adapter;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.messagecenter.bean.MessageListBean;
import cn.walmart.app.messagecenter.bean.ParamsBean;
import cn.walmart.app.utils.JsonHelper;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/24 1:11
 * @description : 消息中心 - 消息列表
 */
public class MessageItemAdapter extends BaseQuickAdapter<MessageListBean.MessageList, BaseViewHolderExt> {

    public MessageItemAdapter(@Nullable ArrayList<MessageListBean.MessageList> data) {
        super(R.layout.message_center_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, MessageListBean.MessageList item) {

//        String s = item.getParams();
//        ParamsBean paramsBean = JsonHelper.parseJson2Obj(s, ParamsBean.class);

        /*.loadImage(R.id.img, getContext(), item.getLocalUri())*/

//        msg	消息内容	String
//        params.msgTitle	店铺名称	String
//        params.logoUrl	店铺头像	String

        helper.setText(R.id.tv_title, item.getAgentNick());
        helper.setText(R.id.tv_type, item.getMsgType());
        helper.setText(R.id.tv_content, item.getMsg());
        helper.setText(R.id.tv_time, item.getUpdateTime());
    }
}
