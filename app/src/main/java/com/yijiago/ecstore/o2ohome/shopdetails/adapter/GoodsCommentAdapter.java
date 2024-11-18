package com.yijiago.ecstore.o2ohome.shopdetails.adapter;

import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.sobot.chat.utils.StTextUtils;
import com.willy.ratingbar.ScaleRatingBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;

import java.util.Date;
import java.util.List;

/**
 * 作者：张海清
 * 评论列表
 */
public class GoodsCommentAdapter extends RecyclerView.Adapter<GoodsCommentAdapter.HomeShopCommentViewHolder> {
    private int mCommentCount = 0;
    private List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> commentList;
    private GotoOnClick gotoOnClick;

    public void setGotoOnClick(GotoOnClick gotoOnClick) {
        this.gotoOnClick = gotoOnClick;
    }

    @NonNull
    @Override
    public HomeShopCommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new HomeShopCommentViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.goods_detail_rate_list_new_item, parent, false), viewType);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeShopCommentViewHolder holder, int position) {
        setCommentData(holder, commentList.get(position), position);
    }

    @Override
    public int getItemCount() {
        return mCommentCount;
    }

    public void notifyCommentData(List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> listObj) {
        this.commentList = listObj;
        this.mCommentCount = listObj.size();
        notifyDataSetChanged();
    }

    //设置评论
    private void setCommentData(HomeShopCommentViewHolder holder, ShopCommentBean.DataBean.MpcListBean.ListObjBean bean, int position) {
        Glide.with(holder.mIvHead.getContext())
                .load(bean.getUserImg())
                .transform(new CircleCrop())
                .placeholder(R.mipmap.delivery_staff_avatar)
                .error(R.mipmap.delivery_staff_avatar)
                .into(holder.mIvHead);
        holder.tvName.setText(StTextUtils.hexStr2Str(bean.getNickName()));
        holder.tvTime.setText(DateUtil.formatDate(new Date(bean.getCreateTime()), DateUtil.DateFormatYMd));
        holder.ratingBar.setRating(bean.getRate());
        if (TextUtils.isEmpty(bean.getContent())) {
            holder.tvComment.setVisibility(View.GONE);
        } else {
            holder.tvComment.setVisibility(View.VISIBLE);
            holder.tvComment.setText(bean.getContent());
        }

        String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        long commentUserId = bean.getUserId();
        if(bean.getIsCommentatorSee() == 1 && !(commentUserId+"").equals(userId)){
            holder.tvComment.setVisibility(View.VISIBLE);
            holder.tvComment.setText("此用户没有填写任何评价内容");
            holder.llCommontPicHolder.setVisibility(View.GONE);
            holder.cdReplayHolder.setVisibility(View.GONE);
            holder.llAddCommentContentHolder.setVisibility(View.GONE);
            holder.llAddCommontPicHolder.setVisibility(View.GONE);
            holder.cdAddReplayHolder.setVisibility(View.GONE);
            return;
        }

        if (TextUtils.isEmpty(bean.getReplyContent())) {//商家回复
            holder.cdReplayHolder.setVisibility(View.GONE);
        } else {
            holder.cdReplayHolder.setVisibility(View.VISIBLE);
            holder.tvReplayContent.setText(bean.getReplyContent());
        }
        holder.llCommontPicHolder.setVisibility(View.GONE);
        holder.llAddCommontPicHolder.setVisibility(View.GONE);
        if (null != bean.getMpShinePicList() && bean.getMpShinePicList().size() > 0) {
            holder.llCommontPicHolder.setVisibility(View.VISIBLE);
            holder.cdCommentPicOne.setVisibility(View.INVISIBLE);
            holder.cdCommentPicTwo.setVisibility(View.INVISIBLE);
            holder.cdCommentPicThree.setVisibility(View.INVISIBLE);
            holder.cdCommentPicFour.setVisibility(View.INVISIBLE);
            if (bean.getMpShinePicList().size() > 4) {
                bean.setMpShinePicList(bean.getMpShinePicList().subList(0, 4));
            }
            switch (bean.getMpShinePicList().size()) {
                case 4:
                    Glide.with(holder.mIvHead.getContext())
                            .load(bean.getMpShinePicList().get(3))
                            //.transform(new CircleCrop())
                            .placeholder(R.mipmap.delivery_staff_avatar)
                            .error(R.mipmap.delivery_staff_avatar)
                            .into(holder.ivCommentPicFour);
                    holder.cdCommentPicFour.setVisibility(View.VISIBLE);
                case 3:
                    Glide.with(holder.mIvHead.getContext())
                            .load(bean.getMpShinePicList().get(2))
                            //.transform(new CircleCrop())
                            .placeholder(R.mipmap.delivery_staff_avatar)
                            .error(R.mipmap.delivery_staff_avatar)
                            .into(holder.ivCommentPicThree);
                    holder.cdCommentPicThree.setVisibility(View.VISIBLE);
                case 2:
                    Glide.with(holder.mIvHead.getContext())
                            .load(bean.getMpShinePicList().get(1))
                            //.transform(new CircleCrop())
                            .placeholder(R.mipmap.delivery_staff_avatar)
                            .error(R.mipmap.delivery_staff_avatar)
                            .into(holder.ivCommentPicTwo);
                    holder.cdCommentPicTwo.setVisibility(View.VISIBLE);
                case 1:
                    Glide.with(holder.mIvHead.getContext())
                            .load(bean.getMpShinePicList().get(0))
                            //.transform(new CircleCrop())
                            .placeholder(R.mipmap.delivery_staff_avatar)
                            .error(R.mipmap.delivery_staff_avatar)
                            .into(holder.ivCommentPicOne);
                    holder.cdCommentPicOne.setVisibility(View.VISIBLE);
            }

            holder.ivCommentPicOne.setOnClickListener(view -> {
                gotoOnClick.gotoOnClick(bean.getMpShinePicList().get(0));
            });
            holder.ivCommentPicTwo.setOnClickListener(view -> {
                gotoOnClick.gotoOnClick(bean.getMpShinePicList().get(1));
            });
            holder.ivCommentPicThree.setOnClickListener(view -> {
                gotoOnClick.gotoOnClick(bean.getMpShinePicList().get(2));
            });
            holder.ivCommentPicFour.setOnClickListener(view -> {
                gotoOnClick.gotoOnClick(bean.getMpShinePicList().get(3));
            });

        }
        if (null == bean.getAddMPCommentVOList() || bean.getAddMPCommentVOList().size() == 0) {//追加评论
            holder.llAddCommentContentHolder.setVisibility(View.GONE);
            holder.cdAddReplayHolder.setVisibility(View.GONE);
        } else {
            if (!TextUtils.isEmpty(bean.getAddMPCommentVOList().get(0).getAddContent()) || (null != bean.getAddMPCommentVOList().get(0).getAddMpShinePicList() && bean.getAddMPCommentVOList().get(0).getAddMpShinePicList().size() > 0)) {
                holder.llAddCommentContentHolder.setVisibility(View.VISIBLE);
                holder.tvAddCommentTitle.setText(DateUtil.formatTime(bean.getAddMPCommentVOList().get(0).getAddContentTime(), DateUtil.DateFormatYMdHm) + " 追评");
                if (TextUtils.isEmpty(bean.getAddMPCommentVOList().get(0).getAddContent())) {
                    holder.tvAddComment.setVisibility(View.GONE);
                } else {
                    holder.tvAddComment.setVisibility(View.VISIBLE);
                    holder.tvAddComment.setText(bean.getAddMPCommentVOList().get(0).getAddContent());
                }
                if (TextUtils.isEmpty(bean.getAddMPCommentVOList().get(0).getReplyAddContent())) {
                    holder.cdAddReplayHolder.setVisibility(View.GONE);
                } else {
                    holder.cdAddReplayHolder.setVisibility(View.VISIBLE);
                    holder.tvAddReplayContent.setText(bean.getAddMPCommentVOList().get(0).getReplyAddContent());
                }
            } else {
                holder.llAddCommentContentHolder.setVisibility(View.GONE);
            }
            if (null != bean.getAddMPCommentVOList().get(0).getAddMpShinePicList() && bean.getAddMPCommentVOList().get(0).getAddMpShinePicList().size() > 0) {
                holder.llAddCommontPicHolder.setVisibility(View.VISIBLE);
                holder.cdAddCommentPicFour.setVisibility(View.INVISIBLE);
                holder.cdAddCommentPicTwo.setVisibility(View.INVISIBLE);
                holder.cdAddCommentPicThree.setVisibility(View.INVISIBLE);
                holder.cdAddCommentPicFour.setVisibility(View.INVISIBLE);
                switch (bean.getAddMPCommentVOList().get(0).getAddMpShinePicList().size()) {
                    case 4:
                        ImageLoaderUtil.displayImage(holder.ivAddCommentPicFour, bean.getAddMPCommentVOList().get(0).getAddMpShinePicList().get(3));
                        holder.cdAddCommentPicFour.setVisibility(View.VISIBLE);
                    case 3:
                        ImageLoaderUtil.displayImage(holder.ivAddCommentPicThree, bean.getAddMPCommentVOList().get(0).getAddMpShinePicList().get(2));
                        holder.cdAddCommentPicThree.setVisibility(View.VISIBLE);
                    case 2:
                        ImageLoaderUtil.displayImage(holder.ivAddCommentPicTwo, bean.getAddMPCommentVOList().get(0).getAddMpShinePicList().get(1));
                        holder.cdAddCommentPicTwo.setVisibility(View.VISIBLE);
                    case 1:
                        ImageLoaderUtil.displayImage(holder.ivAddCommentPicOne, bean.getAddMPCommentVOList().get(0).getAddMpShinePicList().get(0));
                        holder.cdAddCommentPicOne.setVisibility(View.VISIBLE);
                }

                holder.cdAddCommentPicOne.setOnClickListener(view -> {
                    gotoOnClick.gotoOnClick(bean.getAddMPCommentVOList().get(0).getAddMpShinePicList().get(0));
                });
                holder.cdAddCommentPicTwo.setOnClickListener(view -> {
                    gotoOnClick.gotoOnClick(bean.getAddMPCommentVOList().get(0).getAddMpShinePicList().get(1));
                });
                holder.cdAddCommentPicThree.setOnClickListener(view -> {
                    gotoOnClick.gotoOnClick(bean.getAddMPCommentVOList().get(0).getAddMpShinePicList().get(2));
                });
                holder.cdAddCommentPicFour.setOnClickListener(view -> {
                    gotoOnClick.gotoOnClick(bean.getAddMPCommentVOList().get(0).getAddMpShinePicList().get(3));
                });

            }
        }

        if (position == getItemCount() - 1) {
            holder.llShopHolder.setBackgroundResource(R.drawable.bg_shop_detail_bottom_item);
        } else {
            holder.llShopHolder.setBackgroundColor(Color.WHITE);
        }
    }

    public void addMoreCommentData(List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> listObj) {
        this.commentList.addAll(listObj);
        this.mCommentCount = commentList.size();
        notifyDataSetChanged();
    }


    public interface GotoOnClick {
        void gotoOnClick(String url);
    }

    static class HomeShopCommentViewHolder extends RecyclerView.ViewHolder {
        private final ImageView mIvHead;
        TextView tvName, tvTime, tvComment, tvAddComment, tvReply;
        ScaleRatingBar ratingBar;
        LinearLayout llCommontPicHolder;
        CardView cdCommentPicOne, cdCommentPicTwo, cdCommentPicThree, cdCommentPicFour;
        ImageView ivCommentPicOne, ivCommentPicTwo, ivCommentPicThree, ivCommentPicFour;
        LinearLayout llAddCommontPicHolder;
        CardView cdAddCommentPicOne, cdAddCommentPicTwo, cdAddCommentPicThree, cdAddCommentPicFour;
        ImageView ivAddCommentPicOne, ivAddCommentPicTwo, ivAddCommentPicThree, ivAddCommentPicFour;
        TextView tvReplayContent, tvAddCommentTitle, tvAddReplayContent;
        CardView cdReplayHolder, cdAddReplayHolder;
        LinearLayout llAddCommentContentHolder;
        LinearLayout llShopHolder;


        public HomeShopCommentViewHolder(@NonNull View itemView, int viewType) {
            super(itemView);
            llShopHolder = itemView.findViewById(R.id.ll_root);
            mIvHead = itemView.findViewById(R.id.iv_iamge);
            tvName = itemView.findViewById(R.id.tv_username);
            tvTime = itemView.findViewById(R.id.tv_time);
            ratingBar = itemView.findViewById(R.id.ly_comment_rating);
            tvComment = itemView.findViewById(R.id.tv_content);
            llCommontPicHolder = itemView.findViewById(R.id.ll_comment_pic_holder);
            cdCommentPicOne = itemView.findViewById(R.id.card_pic_one);
            cdCommentPicTwo = itemView.findViewById(R.id.card_pic_two);
            cdCommentPicThree = itemView.findViewById(R.id.card_pic_three);
            cdCommentPicFour = itemView.findViewById(R.id.card_pic_four);
            ivCommentPicOne = itemView.findViewById(R.id.iv_comment_pic_one);
            ivCommentPicTwo = itemView.findViewById(R.id.iv_comment_pic_two);
            ivCommentPicThree = itemView.findViewById(R.id.iv_comment_pic_three);
            ivCommentPicFour = itemView.findViewById(R.id.iv_comment_pic_four);
            tvAddComment = itemView.findViewById(R.id.tv_additional);
            tvReply = itemView.findViewById(R.id.tv_reply);
            llAddCommontPicHolder = itemView.findViewById(R.id.ll_addcomment_pic_holder);
            cdAddCommentPicOne = itemView.findViewById(R.id.card_add_pic_one);
            cdAddCommentPicTwo = itemView.findViewById(R.id.card_addpic_two);
            cdAddCommentPicThree = itemView.findViewById(R.id.card_addpic_three);
            cdAddCommentPicFour = itemView.findViewById(R.id.card_addpic_four);
            ivAddCommentPicOne = itemView.findViewById(R.id.iv_addcomment_pic_one);
            ivAddCommentPicTwo = itemView.findViewById(R.id.iv_addcomment_pic_two);
            ivAddCommentPicThree = itemView.findViewById(R.id.iv_addcomment_pic_three);
            ivAddCommentPicFour = itemView.findViewById(R.id.iv_addcomment_pic_four);
            tvReplayContent = itemView.findViewById(R.id.tv_replay_content);
            tvAddCommentTitle = itemView.findViewById(R.id.tv_add_comment_title);
            cdReplayHolder = itemView.findViewById(R.id.card_replay_holder);
            llAddCommentContentHolder = itemView.findViewById(R.id.ll_add_comment_conent_holder);
            cdAddReplayHolder = itemView.findViewById(R.id.card_add_replay_holder);
            tvAddReplayContent = itemView.findViewById(R.id.tv_add_replay_content);

        }
    }
}

