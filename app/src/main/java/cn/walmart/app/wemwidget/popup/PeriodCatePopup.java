package cn.walmart.app.wemwidget.popup;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemother.search.bean.GoodsSearchBean;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import razerdp.basepopup.BasePopupWindow;

public class PeriodCatePopup extends BasePopupWindow {
    BaseFragment mFragment;
    Context mContext;
    private RecyclerView recyclerView;
    private View bg_view;
    private List<GoodsSearchBean.Children> cateList = new ArrayList<>();
    ///回调
    public CallBack mCallBack;

    public PeriodCatePopup(Context context, BaseFragment mFragment, List<GoodsSearchBean.Children> data) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.cateList = data;
        setOutSideDismiss(true);
        setBackgroundColor(0);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.rc_all_kind);
        bg_view = findViewById(R.id.bg_view);
        CateAdapter adapter = new CateAdapter(cateList);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        recyclerView.setAdapter(adapter);

        bg_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                adapter.setKeyWorkPos(i);
                GoodsSearchBean.Children children = cateList.get(i);
                mCallBack.callBack(children);
                dismiss();
                if(adapter != null){
                    adapter.notifyDataSetChanged();
                }
            }
        });

    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_period_cate);
    }


    class CateAdapter extends BaseQuickAdapter<GoodsSearchBean.Children, BaseViewHolderExt> {
        //三级类目id选中位置，默认为0
        private int mKeyWorkPos = 0;

        public int getKeyWorkPos() {
            return mKeyWorkPos;
        }

        public void setKeyWorkPos(int mKeyWorkPos) {
            this.mKeyWorkPos = mKeyWorkPos;
        }

        public CateAdapter(List<GoodsSearchBean.Children> data) {
            super(R.layout.item_all_hot_work_recommend, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, GoodsSearchBean.Children item) {
            TextView tvName = helper.getView(R.id.tv_name);
            tvName.setText(item.getName());
            if (mKeyWorkPos == helper.getAdapterPosition()) {
                tvName.setTextColor(Color.parseColor("#FF4050"));
                tvName.getPaint().setFakeBoldText(true);
            } else {
                tvName.setTextColor(Color.parseColor("#666666"));
                tvName.getPaint().setFakeBoldText(false);
            }
        }

        public void resetData(List<GoodsSearchBean.Children> data) {
            setNewData(data);
        }
    }

    public interface CallBack{
        void callBack(GoodsSearchBean.Children children);
    }
}
