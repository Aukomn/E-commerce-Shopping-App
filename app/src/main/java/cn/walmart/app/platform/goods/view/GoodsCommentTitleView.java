package cn.walmart.app.platform.goods.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;

import cn.walmart.app.R;
import cn.walmart.app.group.widget.BannerRelativeLayoutView;
import cn.walmart.app.platform.goods.bean.GoodsDetailBean;
import cn.walmart.app.platform.goods.fragment.GoodsEvaluateFragment;
import cn.walmart.app.platform.goods.helper.GoodsDetailCallback;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import me.yokeyword.fragmentation.SupportFragment;

public class GoodsCommentTitleView extends IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_COMMENT_TITLE);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;
    private boolean hasComment;


    public GoodsCommentTitleView(Context context, SupportFragment fragment, GoodsDetailCallback callback, boolean hasComment) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        this.hasComment = hasComment;
        init(context);
    }

    public GoodsCommentTitleView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsCommentTitleView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
//        ViewGroup.LayoutParams layoutParams = getLayoutParams();
//        layoutParams.height = LayoutParams.WRAP_CONTENT;
//        setLayoutParams(layoutParams);
        View view = LayoutInflater.from(context).inflate(R.layout.comment_title,null);
        holder = new BaseViewHolderExt(view);
        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        holder.setText(R.id.tv_title,"商品评价("+bean.totalCommentSize+")");
        RelativeLayout rl_top_bg = holder.getView(R.id.rl_top_bg);
        if(hasComment){
            rl_top_bg.setBackgroundResource(R.drawable.bg_ffffff_top_r12);
        } else {
            rl_top_bg.setBackgroundResource(R.drawable.bg_ffffff_r12);
        }
        holder.setOnClickListener(R.id.tv_more, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (callback != null)callback.gotoAllComment();
            }
        });
    }
}
