package com.yijiago.ecstore.group.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.group.bean.GroupGoodsListBean;
import com.yijiago.ecstore.platform.search.bean.GroupCustomShareBean;
import com.yijiago.ecstore.platform.search.helper.LabelHelper;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import java.util.List;

import timber.log.Timber;

/**
 * ClassName: GroupHomeAdapter
 * Description: 联盛团适配器
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.group.adapter
 * @date 2021/7/24 10:23 PM
 */
public class GroupCostomShareAdapter extends BaseQuickAdapter<GroupCustomShareBean.DataDTO.ProductListDTO, BaseViewHolderExt> {

    private Context mContext;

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
