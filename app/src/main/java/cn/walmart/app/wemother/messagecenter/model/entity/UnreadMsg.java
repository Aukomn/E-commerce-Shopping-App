package cn.walmart.app.wemother.messagecenter.model.entity;

import android.text.TextUtils;

import com.chad.library.adapter.base.entity.MultiItemEntity;

import java.io.Serializable;

/**
 * @author j0d0pdy
 */
public class UnreadMsg implements MultiItemEntity, Serializable {
    public static final int TYPE_NORMAL = 0;
    public static final int TYPE_EMPTY = 1;

    public int messageType;
    public int unReadMsgCount;
    public String msgTitle;
    public String msgContent;
    public String coverUrl;
    public String h5Url;
    public String appUrl;
    public String iconUrl;
    public Long latestTime;
    public String latestTimeStr;
    public String labelName;
    public Long categoryId;
    public String categoryName;
    public String categoryPic;
    public Object sort;
    public Object switchon;

    @Override
    public int getItemType() {
        return TextUtils.isEmpty(msgContent) ? TYPE_EMPTY : TYPE_NORMAL;
    }
}
