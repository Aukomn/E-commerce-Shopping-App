package cn.walmart.app.platform.home.adapter;

import android.graphics.Rect;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.myorder.NoScrollLayoutManager;
import cn.walmart.app.platform.home.bean.MainNavAdapterBean;
import cn.walmart.app.utils.ScreenUtil;

public class MainNavigationListAdapter extends BaseQuickAdapter<List<MainNavAdapterBean>, BaseViewHolder> {
    private MainNavOnClick clickListener;
    private int clown;
    public MainNavigationListAdapter(int clown, MainNavOnClick listener) {
        super(R.layout.item_main_nav_list);
        this.clown = clown;
        clickListener = listener;
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, List<MainNavAdapterBean> data) {
        RecyclerView childList = holder.getView(R.id.rvMainNav);
        if (data!= null && data.size() > 0){
            childList.setLayoutManager(new NoScrollLayoutManager(mContext,RecyclerView.HORIZONTAL,false));
            MainNavAdapter mAdapter = null;
            if (clown > 4){
                mAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav2);
            }else {
                mAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav);
            }
            //计算item的间距
            int screenW = ScreenUtil.getDisplayWidth();
            int space = 0;
            if (clown > 5){//UI显示五个半
                space = (int) ((screenW - ScreenUtil.dp2px(24f) - (5.5 * ScreenUtil.dp2px(50f))) / 5);
            }else if (clown == 5){//均分
                space = (screenW - ScreenUtil.dp2px(24f) - clown * ScreenUtil.dp2px(50f)) / 4;
            }else {
                space = (screenW - ScreenUtil.dp2px(24f) - clown * ScreenUtil.dp2px(56f)) / (clown-1);
            }
            childList.addItemDecoration(new HorizontalGridLayoutDecoration(ScreenUtil.dp2px(12f),space,data.size()));
            mAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
                MainNavAdapterBean bean = (MainNavAdapterBean) baseQuickAdapter.getData().get(i);
                if (clickListener != null){
                    clickListener.onClick(bean);
                }
            });
            childList.setAdapter(mAdapter);
            mAdapter.setNewData(data);
        }
    }

    public interface MainNavOnClick{
        void onClick(MainNavAdapterBean bean);
    }
    public class HorizontalGridLayoutDecoration extends RecyclerView.ItemDecoration {
        private int side;
        private int space;
        private int size;
        public HorizontalGridLayoutDecoration(int side,int space,int size) {
            this.side = side;
            this.space = space;
            this.size = size;
        }
        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            // 设置水平间距
            if (parent.getChildAdapterPosition(view) == 0){//第一个
                outRect.left = side;
            }else if (parent.getChildAdapterPosition(view) == size - 1){//最后一个
                outRect.left = space;
                outRect.right = side;
            }else {//中间的
                outRect.left = space;
            }
        }
    }
}
