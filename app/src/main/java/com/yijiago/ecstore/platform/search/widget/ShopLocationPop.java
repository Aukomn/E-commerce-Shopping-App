package com.yijiago.ecstore.platform.search.widget;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.adapter.LeftAdapter;
import com.yijiago.ecstore.platform.search.adapter.RightAdapter;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;

import java.util.ArrayList;
import java.util.List;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import razerdp.basepopup.BasePopupWindow;

public class ShopLocationPop extends BasePopupWindow {
    private List<GoodsSearchBean.NavCategoryTreeResult> list = new ArrayList<>();
    private OnSelectListener listener;

    public void setListener(OnSelectListener listener) {
        this.listener = listener;
    }

    public ShopLocationPop(Context context) {
        super(context);
    }

    public ShopLocationPop(Context context, int width, int height) {
        super(context, width, height);
    }

    public ShopLocationPop(Fragment fragment) {
        super(fragment);
    }

    public ShopLocationPop(Fragment fragment, int width, int height) {
        super(fragment, width, height);
    }

    public ShopLocationPop(Dialog dialog) {
        super(dialog);
    }

    public ShopLocationPop(Dialog dialog, int width, int height) {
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
                    if (!result.isSelect()) {
                        for (GoodsSearchBean.Children child : result.getChildren()) {
                            child.setSelect(false);
                        }
                    }
                }
                if (listener != null) listener.onSelect(children);
                dismiss();
            }
        });
        return view;
    }

    public void setData(List<GoodsSearchBean.NavCategoryTreeResult> list) {
        if (this.list != null && !this.list.isEmpty()) return;
        GoodsSearchBean.NavCategoryTreeResult result = new GoodsSearchBean.NavCategoryTreeResult();
        result.setId(0);
        result.setName("附近");
        GoodsSearchBean.Children children = new GoodsSearchBean.Children();
        children.setId(0);
        children.setName("500");
        children.setName_lan2("500m");
        GoodsSearchBean.Children children1 = new GoodsSearchBean.Children();
        children1.setId(0);
        children1.setName("3000");
        children1.setName_lan2("3km");
        GoodsSearchBean.Children children2 = new GoodsSearchBean.Children();
        children2.setId(0);
        children2.setName("5000");
        children2.setName_lan2("5km");
        GoodsSearchBean.Children children3 = new GoodsSearchBean.Children();
        children3.setId(0);
        children3.setName("10000");
        children3.setName_lan2("10km");
        List<GoodsSearchBean.Children> childrenList = new ArrayList<>();
        childrenList.add(children);
        childrenList.add(children1);
        childrenList.add(children2);
        childrenList.add(children3);
        result.setChildren(childrenList);

        this.list.add(result);
        if (list != null && !list.isEmpty()) {
            this.list.addAll(list);
        }
        if (this.list != null && !this.list.isEmpty()) {
            this.list.get(0).setSelect(true);
            leftAdapter.setNewData(this.list);
            rightAdapter.setNewData(this.list.get(0).getChildren());
        }
    }

    public interface OnSelectListener {
        void onSelect(GoodsSearchBean.Children bean);
    }

}
