package com.yijiago.ecstore.platform.search.widget;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.lxj.xpopup.core.BasePopupView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.adapter.SortAdapter;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;

import org.jetbrains.annotations.NotNull;

import java.util.List;

import razerdp.basepopup.BasePopupWindow;

public class SortPop extends BasePopupWindow {
    public SortPop(Context context) {
        super(context);
    }

    public SortPop(Context context, int width, int height) {
        super(context, width, height);
    }

    public SortPop(Fragment fragment) {
        super(fragment);
    }

    public SortPop(Fragment fragment, int width, int height) {
        super(fragment, width, height);
    }

    public SortPop(Dialog dialog) {
        super(dialog);
    }

    public SortPop(Dialog dialog, int width, int height) {
        super(dialog, width, height);
    }

    private RecyclerView recyclerView;
    private SortAdapter sortAdapter;

    @Override
    public View onCreateContentView() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.sort_pop, null);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        sortAdapter = new SortAdapter(null);
        recyclerView.setAdapter(sortAdapter);
        return view;
    }

    public void setData(List<GoodsSearchBean.SortByList> list){
        if (sortAdapter != null){
            sortAdapter.setNewData(list);
        }
    }

    public void setOnItemClickListener(BaseQuickAdapter.OnItemClickListener listener){
        sortAdapter.setOnItemClickListener(listener);
    }

    public void setCurType(String sortType) {
        sortAdapter.setCurType(sortType);
        sortAdapter.notifyDataSetChanged();
    }
}
