package com.yijiago.ecstore.order.comment.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.comment.model.GoodsCommentReasonInfo;
import com.yijiago.ecstore.widget.recyclerView.NoRecyclerView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;


//超市到家添加评论头部
public class GoodsCommentAddHeader extends LinearLayout implements View.OnClickListener {

    //当前原因
    private final List<GoodsCommentReasonInfo> mReasons = new ArrayList<>();
    //头像
    private ImageView mAvatarImageView;
    //昵称
    private TextView mNameTextView;
    //送达时间
    private TextView mReachTimeTextView;
    //不满意
    private TextView mSatisfiedNotTextView;

    private boolean mSatisfiedNot = false;
    //满意
    private TextView mSatisfiedTextView;

    private boolean mSatisfied = false;
    //满意和不满意原因
    private NoRecyclerView mGridView;
    //适配器
    private PJAdapter mAdapter;

    private LinearLayout ll_satisfied, ll_satisfied_not;
    private ImageView iv_satisfied, iv_satisfied_not;

    private QSPJItemClickLinsenter linsenter;

    public GoodsCommentAddHeader(Context context) {
        super(context);
    }

    public GoodsCommentAddHeader(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public GoodsCommentAddHeader(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        mAvatarImageView = findViewById(R.id.iv_avatar1);
        mNameTextView = findViewById(R.id.qs_name);
        mReachTimeTextView = findViewById(R.id.reach_time);
        mSatisfiedNotTextView = findViewById(R.id.satisfied_not);

        ll_satisfied = findViewById(R.id.ll_satisfied);
        ll_satisfied_not = findViewById(R.id.ll_satisfied_not);
        iv_satisfied = findViewById(R.id.iv_satisfied);
        iv_satisfied_not = findViewById(R.id.iv_satisfied_not);


        mSatisfiedTextView = findViewById(R.id.satisfied);
        ll_satisfied.setOnClickListener(this);
        ll_satisfied_not.setOnClickListener(this);

        mGridView = findViewById(R.id.grid_view);

    }

    public void setName(String name) {
        mNameTextView.setText(name);
    }

    public void setLinsenter(QSPJItemClickLinsenter linsenter) {
        this.linsenter = linsenter;
    }

    public void seTime(String time) {
        mReachTimeTextView.setText("送达时间：" + time);
    }


    public void seTx(String url) {
        Glide.with(getContext()).load(url).into(mAvatarImageView);
    }

    public void setList(List<GoodsCommentReasonInfo> list) {
        this.mReasons.clear();
        this.mReasons.addAll(list);
        reloadData();
    }

    @Override
    public void onClick(View v) {
        if (v == ll_satisfied_not) {
//            if (!mSatisfiedNot) {
            setSatisfied(false);
            setSatisfiedNot(true);
            reloadData();
            linsenter.onNoClick();
//            }
        } else if (v == ll_satisfied) {
//            if (!mSatisfied) {
            setSatisfied(true);
            setSatisfiedNot(false);
            reloadData();
            linsenter.onYesClick();
//            }
        }
    }

    //刷新数据
    private void reloadData() {

        mGridView.setVisibility(mReasons != null && mReasons.size() > 0 ? VISIBLE : GONE);
        if (mAdapter == null) {
            mAdapter = new PJAdapter(mReasons);
            mGridView.setAdapter(mAdapter);
            mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
                @Override
                public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                    mReasons.get(i).tick = !mReasons.get(i).tick;
                    linsenter.onClick(mReasons.get(i).reason, mReasons.get(i).tick);
                    mAdapter.notifyDataSetChanged();

                }
            });
        } else {
            mAdapter.notifyDataSetChanged();
        }
    }

    private void setSatisfied(boolean satisfied) {
        mSatisfied = satisfied;


        if (mSatisfied) {
            mSatisfiedTextView.setTextColor(getResources().getColor(R.color.color_ff4050));
            iv_satisfied.setImageResource(R.mipmap.satisfied);
            ll_satisfied.setBackgroundResource(R.drawable.shape_ffeeef_order);
//            drawable1 = ContextCompat.getDrawable(getContext(), R.mipmap.satisfied);
        } else {
            mSatisfiedTextView.setTextColor(getResources().getColor(R.color.color_666666));
            iv_satisfied.setImageResource(R.mipmap.satisfied1);
            ll_satisfied.setBackgroundResource(R.drawable.shape_grey_order);
//            drawable1 = ContextCompat.getDrawable(getContext(), R.mipmap.satisfied1);
        }

    }

    private void setSatisfiedNot(boolean satisfiedNot) {
        mSatisfiedNot = satisfiedNot;

        if (mSatisfiedNot) {
            mSatisfiedNotTextView.setTextColor(getResources().getColor(R.color.color_ff4050));
            iv_satisfied_not.setImageResource(R.mipmap.satisfied_not);
            ll_satisfied_not.setBackgroundResource(R.drawable.shape_ffeeef_order);
//            drawable1 = ContextCompat.getDrawable(getContext(), R.mipmap.satisfied);
        } else {
            mSatisfiedNotTextView.setTextColor(getResources().getColor(R.color.color_666666));
            iv_satisfied_not.setImageResource(R.mipmap.satisfied_not1);
            ll_satisfied_not.setBackgroundResource(R.drawable.shape_grey_order);
//            drawable1 = ContextCompat.getDrawable(getContext(), R.mipmap.satisfied1);
        }
    }


   public interface QSPJItemClickLinsenter {
        void onClick(String content, boolean tick);
        void onNoClick();
        void onYesClick();
    }

    //适配器
//    private class ReasonAdapter extends AbsListViewAdapter {
//
//        public ReasonAdapter(@NonNull Context context) {
//            super(context);
//        }
//
//        @Override
//        protected boolean shouldDisplayEmptyView() {
//            return false;
//        }
//
//        @Override
//        public View getViewForIndexPath(int indexInSection, int section, View convertView, ViewGroup parent) {
//            if (convertView == null) {
//                convertView = LayoutInflater.from(getContext()).inflate(R.layout.goods_comment_reason_item, parent,
//                        false);
//                CornerBorderDrawable drawable = new CornerBorderDrawable();
//                drawable.setCornerRadius(SizeUtil.pxFormDip(3, getContext()));
//                drawable.setBorderWidth(SizeUtil.pxFormDip(0.5f, getContext()));
//                drawable.attachView(convertView);
//            }
//
//            setInfo(mReasons.get(indexInSection), convertView);
//
//            return convertView;
//        }
//
//        private void setInfo(GoodsCommentReasonInfo info, View view) {
//            CornerBorderDrawable drawable = (CornerBorderDrawable) view.getBackground();
//            drawable.setBorderColor(info.tick ? ContextCompat.getColor(getContext(), R.color.color_ff101b) : Color
//                    .parseColor("#b5b5b5"));
//            TextView textView = view.findViewById(R.id.title);
//            textView.setText(info.reason);
//            textView.setTextColor(ContextCompat.getColor(getContext(), info.tick ? R.color.color_ff101b : R.color
//                    .color_333333));
//        }
//
//        @Override
//        public int numberOfItemInSection(int section) {
//            return mReasons == null ? 0 : mReasons.size();
//        }
//
//        @Override
//        public void onItemClick(int indexInSection, int section, View view) {
//            GoodsCommentReasonInfo info = mReasons.get(indexInSection);
//            info.tick = !info.tick;
//            setInfo(info, view);
//        }
//    }

    class PJAdapter extends BaseQuickAdapter<GoodsCommentReasonInfo, BaseViewHolderExt> {
        public PJAdapter(@Nullable List<GoodsCommentReasonInfo> data) {
            super(R.layout.left_qs_pj, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, GoodsCommentReasonInfo item) {
//            CornerBorderDrawable drawable = (CornerBorderDrawable) helper.itemView.getBackground();
//            drawable.setBorderColor(item.tick ? ContextCompat.getColor(getContext(), R.color.color_ff101b) : Color
//                    .parseColor("#b5b5b5"));

            setInfo(item, helper.itemView);

        }


        private void setInfo(GoodsCommentReasonInfo info, View view) {
            TextView textView = view.findViewById(R.id.tv_pj);
            textView.setText(info.reason);
            textView.setTextColor(ContextCompat.getColor(getContext(), info.tick ? R.color.color_ff4050 : R.color
                    .color_666666));

            if (info.tick) {
                textView.setBackgroundResource(R.drawable.shape_ffeeef_order);
            } else {
                textView.setBackgroundResource(R.drawable.shape_grey_order);
            }
        }
    }
}
