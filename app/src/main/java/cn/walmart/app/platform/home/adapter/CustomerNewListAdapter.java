package cn.walmart.app.platform.home.adapter;

import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.myorder.NoScrollLayoutManager;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.provider.CustomerNewTryBuyProvider;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.widget.HorizontalGridLayoutDecoration;

/**
 * 新人尝鲜价
 */
public class CustomerNewListAdapter extends BaseQuickAdapter<List<GoodModuleDataBean.ListObj>, BaseViewHolder> {

    public CustomerNewListAdapter() {
        super(R.layout.item_main_nav_list);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, List<GoodModuleDataBean.ListObj> data) {
        RecyclerView childList = holder.getView(R.id.rvMainNav);
        if (data != null && data.size() > 0) {
            childList.setLayoutManager(new NoScrollLayoutManager(mContext, RecyclerView.HORIZONTAL, false));
            CustomerNewTryBuyProvider.CustomerNewTryBuyViewAdapter mAdapter = new CustomerNewTryBuyProvider.CustomerNewTryBuyViewAdapter(data);
            //计算item的间距
            int screenW = ScreenUtil.getDisplayWidth();
            int space = ScreenUtil.dp2px(4f);
            int subWidth = ScreenUtil.dp2px(104f) * data.size() + ScreenUtil.dp2px(24f) + (space * (data.size() - 1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(subWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
            holder.itemView.setLayoutParams(lp);
            childList.addItemDecoration(new HorizontalGridLayoutDecoration(ScreenUtil.dp2px(12f), space));
            childList.setAdapter(mAdapter);
            mAdapter.setNewData(data);
        }
    }
}
