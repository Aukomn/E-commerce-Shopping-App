package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.webkit.WebView;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import me.yokeyword.fragmentation.SupportFragment;

public class GoodsGuiGeView extends  IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_DETAIL);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;

    public GoodsGuiGeView(Context context, SupportFragment fragment, GoodsDetailCallback callback) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public GoodsGuiGeView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsGuiGeView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.goods_guige_info,null);
        holder = new BaseViewHolderExt(view);
        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        holder.setGone(R.id.rl_root,bean.hasGuiGe);
        if (!TextUtils.isEmpty(bean.currGuiGe)){
            holder.setText(R.id.tv_desc,bean.currGuiGe);
            holder.setTextColor(R.id.tv_desc, Color.parseColor("#333333"));
        }else {
            holder.setText(R.id.tv_desc,"请选择商品规格");
            holder.setTextColor(R.id.tv_desc, Color.parseColor("#666666"));
        }
        holder.setOnClickListener(R.id.rl_root, new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null)callback.choiceGuiGe(bean);
            }
        });
    }
}
