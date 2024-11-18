package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.Date;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

public class GoodsCommentContainerView extends  IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_COMMENT);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;

    public GoodsCommentContainerView(Context context, SupportFragment fragment, GoodsDetailCallback callback) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public GoodsCommentContainerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsCommentContainerView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.goods_detail_comment_container_item,null);
        holder = new BaseViewHolderExt(view);
        addView(view);
    }


    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        this.data.totalCommentSize = bean.totalCommentSize;
        setCommentData(holder, bean.commentList);
    }

    private void setCommentData(BaseViewHolderExt holder, List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> result) {
        if (result == null || result.isEmpty()){
//            holder.setGone(R.id.ll_container,false);
            holder.setGone(R.id.ll_container,true);
            LinearLayout views = holder.getView(R.id.ll_container);
            GoodsCommentTitleView titleView = new GoodsCommentTitleView(getContext(), null, callback, false);
            titleView.setData(this.data);
            views.addView(titleView);
        }else {
            holder.setGone(R.id.ll_container,true);
            LinearLayout views = holder.getView(R.id.ll_container);
            GoodsCommentTitleView titleView = new GoodsCommentTitleView(getContext(), null, callback, true);
            titleView.setData(this.data);
            views.addView(titleView);
            int size = Math.min(result.size(),1);
            for (int i = 0; i < size; i++) {
                GoodsDetailBean bean = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_COMMENT);
                bean.comment = result.get(i);
//                GoodsCommentView commentView = new GoodsCommentView(getContext(), fragment, null, i == size - 1);
//                commentView.setData(bean);

//                views.addView(commentView);
            }
        }
    }

}
