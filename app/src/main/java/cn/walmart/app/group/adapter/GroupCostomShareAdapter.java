package cn.walmart.app.group.adapter;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.platform.search.bean.GroupCustomShareBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

/**
 * ClassName: GroupHomeAdapter
 * Description: 联盛团适配器
 *
 * @author zhuming
 * @package_name cn.walmart.app.group.adapter
 * @date 2021/7/24 10:23 PM
 */
public class GroupCostomShareAdapter extends BaseQuickAdapter<GroupCustomShareBean.DataDTO.ProductListDTO, BaseViewHolderExt> {

    private final Context mContext;

    /**
     * 1.正在开团 0：预计开团
     */
    private int mStatus;
    private String tuanZhangId;

    public GroupCostomShareAdapter(Context context, @Nullable List<GroupCustomShareBean.DataDTO.ProductListDTO> data) {
        super(R.layout.group_custom_share_goods_item, data);
        this.mContext = context;


    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt holder, GroupCustomShareBean.DataDTO.ProductListDTO item) {

        holder.setText(R.id.tv_title,item.getName());

    }

    private GoodsOnClickListener goodsOnClickListener;

    public void setGoodsOnClickListener(GoodsOnClickListener listener) {
        this.goodsOnClickListener = listener;
    }

    public interface GoodsOnClickListener {
        void onClick(GroupCustomShareBean.DataDTO.ProductListDTO bean);
    }


}
