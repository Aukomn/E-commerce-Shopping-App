package com.yijiago.ecstore.platform.search.widget;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.adapter.LeftAdapter;
import com.yijiago.ecstore.platform.search.adapter.RightAdapter;
import com.yijiago.ecstore.platform.search.adapter.SortAdapter;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.LeftBean;
import com.yijiago.ecstore.platform.search.bean.RightBean;

import java.util.List;

import razerdp.basepopup.BasePopupWindow;

public class ClassifyPop extends BasePopupWindow {
    private List<GoodsSearchBean.NavCategoryTreeResult> list;
    private OnSelectListener listener;

    public void setListener(OnSelectListener listener) {
        this.listener = listener;
    }

    public ClassifyPop(Context context) {
        super(context);
    }

    public ClassifyPop(Context context, int width, int height) {
        super(context, width, height);
    }

    public ClassifyPop(Fragment fragment) {
        super(fragment);
    }

    public ClassifyPop(Fragment fragment, int width, int height) {
        super(fragment, width, height);
    }

    public ClassifyPop(Dialog dialog) {
        super(dialog);
    }

    public ClassifyPop(Dialog dialog, int width, int height) {
        super(dialog, width, height);
    }

    private RecyclerView recyclerViewLeft;
    private LeftAdapter leftAdapter;
    private RecyclerView recyclerViewRight;
    private RightAdapter rightAdapter;

    @Override
    public View onCreateContentView() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.classify_view, null);
        recyclerViewLeft = view.findViewById(R.id.recyclerView_left);
        recyclerViewLeft.setLayoutManager(new LinearLayoutManager(getContext()));
        leftAdapter = new LeftAdapter(null);
        recyclerViewLeft.setAdapter(leftAdapter);
        leftAdapter.setOnLeftSelect(new LeftAdapter.OnLeftSelect() {
            @Override
            public void onSelect(GoodsSearchBean.NavCategoryTreeResult leftBean) {
                rightAdapter.setNewData(leftBean.getChildren());
            }
        });

        recyclerViewRight = view.findViewById(R.id.recyclerView_right);
        recyclerViewRight.setLayoutManager(new LinearLayoutManager(getContext()));
        rightAdapter = new RightAdapter(null);
        recyclerViewRight.setAdapter(rightAdapter);
        rightAdapter.setOnRightSelect(new RightAdapter.OnRightSelect() {
            @Override
            public void onSelect(GoodsSearchBean.Children children) {
                for (GoodsSearchBean.NavCategoryTreeResult result : list) {
                    if (!result.isSelect()){
                        for (GoodsSearchBean.Children child : result.getChildren()) {
                            child.setSelect(false);
                        }
                    }
                }
                if (listener != null)listener.onSelect(children);
                dismiss();
            }
        });
        return view;
    }

    public void setData(List<GoodsSearchBean.NavCategoryTreeResult> list){
        if (this.list != null && !this.list.isEmpty())return;
        this.list = list;
        if (list != null && !list.isEmpty()){
            list.get(0).setSelect(true);
            leftAdapter.setNewData(list);
            rightAdapter.setNewData(list.get(0).getChildren());
        }
    }

    public interface OnSelectListener{
        void onSelect(GoodsSearchBean.Children bean);
    }

}
