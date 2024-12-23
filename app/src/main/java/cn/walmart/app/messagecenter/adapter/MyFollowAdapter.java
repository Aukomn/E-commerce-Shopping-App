package cn.walmart.app.messagecenter.adapter;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.order.myorder.bean.OrderListBean;
import cn.walmart.app.platform.search.helper.LabelHelper;
import cn.walmart.app.platform.usercenter.bean.CollectionGoodBean;
import cn.walmart.app.widget.TagTextView;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * ClassName: OrderListIAdapter
 * Description:我的关注
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.adapter
 * @date 2021/7/17 10:35 PM
 */
public class MyFollowAdapter extends BaseQuickAdapter<CollectionGoodBean.ListObj, BaseViewHolderExt> {
    private final Context mContext;

    public MyFollowAdapter(Context context, List<CollectionGoodBean.ListObj> data) {
        super(R.layout.fragment_order_list_item_2, data);
        this.mContext = context;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt holder, CollectionGoodBean.ListObj item) {
        TagTextView tagTextView = holder.getView(R.id.tv_order_title);
        String tagText = "";
        if (item.getProductOperateType() != null && !TextUtils.isEmpty(item.getProductOperateType().getIconText())) {
            tagText = item.getProductOperateType().getIconText();
        }
        tagTextView.setContentAndTag(item.getChineseName(), tagText, LabelHelper.getRes(tagText));

        holder.loadImage(R.id.rv_goods_cover, mContext, item.getPicUrl());
        holder.setText(R.id.tv_order_price, "￥66.00");
    }
}
