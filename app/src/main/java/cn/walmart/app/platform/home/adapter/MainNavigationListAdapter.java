package cn.walmart.app.platform.home.adapter;

import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.myorder.NoScrollGridLayoutManager;
import cn.walmart.app.order.myorder.NoScrollLayoutManager;
import cn.walmart.app.platform.home.bean.MainNavAdapterBean;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.widget.HorizontalGridLayoutDecoration;

public class MainNavigationListAdapter extends BaseQuickAdapter<List<MainNavAdapterBean>, BaseViewHolder> {
    private final MainNavOnClick clickListener;
    private final int clown;

    public MainNavigationListAdapter(int clown, MainNavOnClick listener) {
        super(R.layout.item_main_nav_list);
        this.clown = clown;
        clickListener = listener;
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, List<MainNavAdapterBean> data) {
        RecyclerView childList = holder.getView(R.id.rvMainNav);
        if (data != null && data.size() > 0) {
            //计算item的间距
            int screenW = ScreenUtil.getDisplayWidth();
            int space = 0;
            if (clown > 5) {//UI显示五个半
                space = (int) ((screenW - ScreenUtil.dp2px(30f) - (5.5 * ScreenUtil.dp2px(55f))) / 5);
                if (space > 0) {
                    int subWidth = ScreenUtil.dp2px(55f) * clown + ScreenUtil.dp2px(24f) + (space * (clown - 1));
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(subWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
                    holder.itemView.setLayoutParams(lp);
                }
            } else if (clown == 5){//均分
                space = (screenW - ScreenUtil.dp2px(40f) - (5 * ScreenUtil.dp2px(55f))) / 4;
                int subWidth = ScreenUtil.dp2px(55f) * clown + ScreenUtil.dp2px(24f) + (space * (clown - 1));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(subWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
                holder.itemView.setLayoutParams(lp);
            }else {
                space = (screenW - ScreenUtil.dp2px(40f) - (clown * ScreenUtil.dp2px(56f))) / (clown-1);
                int subWidth = ScreenUtil.dp2px(56f) * clown + ScreenUtil.dp2px(24f) + (space * (clown - 1));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(subWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
                holder.itemView.setLayoutParams(lp);
            }
            childList.setLayoutManager(new NoScrollLayoutManager(mContext, RecyclerView.HORIZONTAL, false));

            MainNavAdapter mAdapter = null;
            if (clown > 4) {
                mAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav2);
            } else {
                mAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav);
            }
            childList.addItemDecoration(new HorizontalGridLayoutDecoration(ScreenUtil.dp2px(12f), space));
            mAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
                MainNavAdapterBean bean = (MainNavAdapterBean) baseQuickAdapter.getData().get(i);
                if (clickListener != null) {
                    clickListener.onClick(bean);
                }
            });
            childList.setAdapter(mAdapter);
            mAdapter.setNewData(data);
        }
    }

    public interface MainNavOnClick {
        void onClick(MainNavAdapterBean bean);
    }
}
