package cn.walmart.app.group.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.group.bean.GroupGoodsListBean;
import cn.walmart.app.platform.search.bean.GroupCustomShareBean;
import cn.walmart.app.platform.search.helper.LabelHelper;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.Constants;
import cn.walmart.app.utils.DateUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.TagTextView;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.timber.TimerWidget;

import java.util.List;

import timber.log.Timber;

/**
 * ClassName: GroupHomeAdapter
 * Description: 联盛团适配器
 *
 * @author zhuming
 * @package_name cn.walmart.app.group.adapter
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
