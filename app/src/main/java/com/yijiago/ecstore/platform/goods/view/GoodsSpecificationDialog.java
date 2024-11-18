package com.yijiago.ecstore.platform.goods.view;

import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.AlignItems;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.databinding.DialogGoodsSpecificationBinding;
import com.yijiago.ecstore.platform.goods.adapter.GoodsSpecificationAdapter;
import com.yijiago.ecstore.platform.goods.bean.GoodsSpecification;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;

import java.util.List;

public class GoodsSpecificationDialog extends Dialog {
    private final DialogGoodsSpecificationBinding binding = DialogGoodsSpecificationBinding.inflate(getLayoutInflater());
    private List<GuiGeBean> list;

    public GoodsSpecificationDialog setList(List<GuiGeBean> list) {
        this.list = list;
        return this;
    }

    private int count = 0;

    public GoodsSpecificationDialog(@NonNull Context context) {
        super(context, R.style.custom_dialog2);
        setContentView(binding.getRoot());
        setCancelable(false);
        setCanceledOnTouchOutside(false);
        Window window = getWindow();
        if (window != null) {
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        GoodsSpecificationAdapter colorAdapter = new GoodsSpecificationAdapter();
        FlexboxLayoutManager flexboxLayoutManager = new FlexboxLayoutManager(getContext());
        flexboxLayoutManager.setFlexWrap(FlexWrap.WRAP);
        flexboxLayoutManager.setFlexDirection(FlexDirection.ROW);
        flexboxLayoutManager.setAlignItems(AlignItems.STRETCH);
        flexboxLayoutManager.setJustifyContent(JustifyContent.FLEX_START);
        binding.rvColor.setLayoutManager(flexboxLayoutManager);
        binding.rvColor.setAdapter(colorAdapter);
        colorAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                //  刷新数据
            }
        });


        GoodsSpecificationAdapter sizeAdapter = new GoodsSpecificationAdapter();
        FlexboxLayoutManager layoutManager = new FlexboxLayoutManager(getContext());
        layoutManager.setFlexWrap(FlexWrap.WRAP);
        layoutManager.setFlexDirection(FlexDirection.ROW);
        layoutManager.setAlignItems(AlignItems.STRETCH);
        layoutManager.setJustifyContent(JustifyContent.FLEX_START);
        binding.rvSize.setLayoutManager(layoutManager);
        binding.rvSize.setAdapter(sizeAdapter);
        sizeAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                //  刷新数据
            }
        });


        binding.btnAdd.setOnClickListener(view -> {
            count++;
            binding.etNumber.setText(String.valueOf(count));
        });

        binding.btnSubtract.setOnClickListener(view -> {
            if (count > 0) {
                count--;
            }
            binding.etNumber.setText(String.valueOf(count));
        });

        binding.btnAddCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //加入购物车
            }
        });

    }
}
