package cn.walmart.app.platform.goods.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.blankj.utilcode.util.ObjectUtils;
import cn.walmart.app.databinding.ViewGoodCommonBinding;
import cn.walmart.app.platform.goods.bean.GoodsDetailBean;
import cn.walmart.app.platform.goods.fragment.CommentAdapter;
import cn.walmart.app.platform.goods.fragment.LookBigImgFragment;
import cn.walmart.app.widget.FlexBoxItem;

import me.yokeyword.fragmentation.SupportFragment;

public class GoodsCommentView extends IGoodItemView {

    private GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_COMMENT);
    private ViewGoodCommonBinding binding = ViewGoodCommonBinding.inflate(LayoutInflater.from(getContext()));

    private SupportFragment fragment;

    public GoodsCommentView(Context context, SupportFragment fragment) {
        super(context);
        this.fragment = fragment;
        init(context);
    }

    public GoodsCommentView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsCommentView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        addView(binding.getRoot());
    }


    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        StringBuilder builder = new StringBuilder("(");
        builder.append(bean.totalCommentSize);
        builder.append(")");
        binding.tvCommonCount.setText(builder.toString());

//        for (int i = 0; i < 5; i++) {
//            FlexBoxItem view = new FlexBoxItem(getContext());
//            view.setText("" + i);
//            binding.flexboxLayout.addView(view);
//        }
        if (ObjectUtils.isEmpty(bean.commentList)) {
            binding.tvMore.setVisibility(View.GONE);
            return;
        }

        CommentAdapter commentAdapter = new CommentAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        binding.rvComment.setLayoutManager(layoutManager);
        binding.rvComment.setAdapter(commentAdapter);
        commentAdapter.setNewData(bean.commentList);
        commentAdapter.setOnPicturePreview(url -> fragment.start(LookBigImgFragment.newInstance(url)));


    }


}
