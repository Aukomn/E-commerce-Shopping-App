package com.yijiago.ecstore.platform.search.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.model.OneLevelModel;
import com.yijiago.ecstore.platform.search.model.TwoLevelModel;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

//左边分类
public class HomeScreenPopupItem extends LinearLayout {

    RecyclerView rv_one_level;
    RecyclerView rv_two_level;

    OneLevelScreenItemAdapter oneLevelScreenItemAdapter;
    TwoLevelScreenItemAdapter twoLevelScreenItemAdapter;

    List<OneLevelModel> list1 = new ArrayList<>();
    List<TwoLevelModel> list2 = new ArrayList<>();
    List<TwoLevelModel> list3 = new ArrayList<>();
    List<TwoLevelModel> list4 = new ArrayList<>();


    public HomeScreenPopupItem(@NonNull Context context) {
        super(context);
    }

    public HomeScreenPopupItem(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public HomeScreenPopupItem(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        rv_one_level = findViewById(R.id.rv_one_level);
        rv_two_level = findViewById(R.id.rv_two_level);

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        rv_one_level.setLayoutManager(layoutManager);

        LinearLayoutManager layoutManager2 = new LinearLayoutManager(getContext());
        layoutManager2.setOrientation(LinearLayoutManager.VERTICAL);
        rv_two_level.setLayoutManager(layoutManager2);

        oneLevelScreenItemAdapter = new OneLevelScreenItemAdapter(null);
        twoLevelScreenItemAdapter = new TwoLevelScreenItemAdapter(null);
        //默认选中第一个
        oneLevelScreenItemAdapter.check(0);
        oneLevelScreenItemAdapter.setOnItemClickListener((adapter, view, position) -> {
            oneLevelScreenItemAdapter.check(position);
        });
        twoLevelScreenItemAdapter.setOnItemClickListener((adapter, view, position) -> {
            twoLevelScreenItemAdapter.check(position);
        });
        rv_one_level.setAdapter(oneLevelScreenItemAdapter);
        rv_two_level.setAdapter(twoLevelScreenItemAdapter);

        OneLevelModel oneLevelModel = new OneLevelModel();
        oneLevelModel.setScreen_string("111");
        list1.add(oneLevelModel);
        OneLevelModel oneLevelModel2 = new OneLevelModel();
        oneLevelModel2.setScreen_string("2222");
        list1.add(oneLevelModel2);
        oneLevelScreenItemAdapter.setNewData(list1);
        TwoLevelModel oneLevelModel3 = new TwoLevelModel();
        oneLevelModel3.setScreen_string("111");
        list2.add(oneLevelModel3);
        TwoLevelModel oneLevelModel4 = new TwoLevelModel();
        oneLevelModel4.setScreen_string("2222");
        list2.add(oneLevelModel4);
        TwoLevelModel oneLevelModel5 = new TwoLevelModel();
        oneLevelModel5.setScreen_string("3333");
        list2.add(oneLevelModel5);

        TwoLevelModel oneLevelModel6 = new TwoLevelModel();
        oneLevelModel6.setScreen_string("aaa");
        list3.add(oneLevelModel6);
        TwoLevelModel oneLevelModel7 = new TwoLevelModel();
        oneLevelModel7.setScreen_string("bbb");
        list3.add(oneLevelModel7);
        TwoLevelModel oneLevelModel8 = new TwoLevelModel();
        oneLevelModel8.setScreen_string("cc");
        list3.add(oneLevelModel8);
        TwoLevelModel oneLevelModel9 = new TwoLevelModel();
        oneLevelModel9.setScreen_string("dd");
        list3.add(oneLevelModel9);

        TwoLevelModel oneLevelModel10 = new TwoLevelModel();
        oneLevelModel10.setScreen_string("品类1");
        list4.add(oneLevelModel10);
        TwoLevelModel oneLevelModel11 = new TwoLevelModel();
        oneLevelModel11.setScreen_string("品类2");
        list4.add(oneLevelModel11);
        TwoLevelModel oneLevelModel12 = new TwoLevelModel();
        oneLevelModel12.setScreen_string("品类3");
        list4.add(oneLevelModel12);
        TwoLevelModel oneLevelModel13 = new TwoLevelModel();
        oneLevelModel13.setScreen_string("品类4");
        list4.add(oneLevelModel13);


    }

    class OneLevelScreenItemAdapter extends BaseQuickAdapter<OneLevelModel, BaseViewHolderExt> {

        public OneLevelScreenItemAdapter(@Nullable List<OneLevelModel> data) {
            super(R.layout.one_level_cate_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, OneLevelModel item) {
            helper.setText(R.id.screen_text, item.getScreen_string())
            .setTextColor(R.id.screen_text,item.isCheck() ?
                    getContext().getResources().getColor(R.color.color_ff101b) :
                    getContext().getResources().getColor(R.color.color_black));
            helper.getConvertView().setBackgroundColor(item.isCheck() ?
                    getContext().getResources().getColor(R.color.color_white) :
                    getContext().getResources().getColor(R.color.color_f7f7f7));
        }

        public void check(int index) {
            for (int i = 0; i < getData().size(); i++) {
                final OneLevelModel item = getData().get(i);
                if (i == index) {
                    item.setCheck(true);
                } else {
                    item.setCheck(false);
                }
            }

            if(index == 0){
                twoLevelScreenItemAdapter.setNewData(list2);
            }else if(index == 1){
                twoLevelScreenItemAdapter.setNewData(list3);
            }

            notifyDataSetChanged();
        }
    }

    class TwoLevelScreenItemAdapter extends BaseQuickAdapter<TwoLevelModel, BaseViewHolderExt> {

        public TwoLevelScreenItemAdapter(@Nullable List<TwoLevelModel> data) {
            super(R.layout.one_level_cate_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, TwoLevelModel item) {
            helper.setText(R.id.screen_text, item.getScreen_string())
                    .setTextColor(R.id.screen_text,item.isCheck() ?
                            getContext().getResources().getColor(R.color.color_ff101b) :
                            getContext().getResources().getColor(R.color.color_black));
        }

        public void check(int index) {
            for (int i = 0; i < getData().size(); i++) {
                final TwoLevelModel item = getData().get(i);
                if (i == index) {
                    item.setCheck(true);
                } else {
                    item.setCheck(false);
                }
            }
            notifyDataSetChanged();
            setVisibility(GONE);
        }
    }

    public void update(){
        rv_one_level.setVisibility(VISIBLE);
        rv_two_level.setVisibility(VISIBLE);
        oneLevelScreenItemAdapter.setNewData(list1);
        twoLevelScreenItemAdapter.notifyDataSetChanged();
    }

    public void update2(){
        rv_one_level.setVisibility(GONE);
        rv_two_level.setVisibility(VISIBLE);
        twoLevelScreenItemAdapter.setNewData(list4);
    }
}
