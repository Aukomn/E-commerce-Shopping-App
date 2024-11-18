package com.yijiago.ecstore.service.shopdetails.adapters;

import android.graphics.Color;
import android.graphics.Paint;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.willy.ratingbar.ScaleRatingBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.home.selectcity.utils.DisplayUtil;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.service.shopdetails.bean.ShopCommentBean;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.StringUtil;

import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 作者：张海清
 * 服务类店铺数据适配器
 */
public class NewServiceShopDetailAdapter extends RecyclerView.Adapter<NewServiceShopDetailAdapter.NewServiceShopDetailViewHolder> {
    private static final int ITEM_TYPE_SHOP = 0X01;
    private static final int ITEM_TYPE_TITLE = 0X02;
    private static final int ITEM_TYPE_COMMENT = 0X03;
    private final View.OnClickListener listener;
    private int mShopCount = 0;
    private int mCommentCount = 0;
    private int mTotalComment;
    private List<GoodsSearchBean.ProductList> shopDataList;
    private List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> commentList;
    private GotoOnClick gotoOnClick;

    public NewServiceShopDetailAdapter(View.OnClickListener listener) {
        this.listener = listener;
    }

    /**
     * 格式化价格
     *
     * @param price 要格式化的价格
     * @return 价格富文本
     */
    public static CharSequence formatPrice2Point(String price) {
        if (StringUtil.isEmpty(price))
            return "";
        price = String.format(Locale.getDefault(), "%.2f", StringUtil.parseFloat(price));

        SpannableStringBuilder builder = new SpannableStringBuilder(price);

        return builder;
    }

    public void setGotoOnClick(GotoOnClick gotoOnClick) {
        this.gotoOnClick = gotoOnClick;
    }

    @NonNull
    @Override
    public NewServiceShopDetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        switch (viewType) {
            case ITEM_TYPE_SHOP:
                return new NewServiceShopDetailViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_shop_detail_shop, parent, false), viewType);
            case ITEM_TYPE_TITLE:
                return new NewServiceShopDetailViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_service_shop_detail_title, parent, false), viewType);

        }
        return new NewServiceShopDetailViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.home_detail_rate_list_new_item, parent, false), viewType);
    }

    @Override
    public void onBindViewHolder(@NonNull NewServiceShopDetailViewHolder holder, int position) {
        switch (getItemViewType(position)) {
            case ITEM_TYPE_TITLE:
                holder.tvTitle.setText("评价(" + mTotalComment + ")");
                holder.tvSeeAll.setVisibility(View.VISIBLE);
                holder.tvSeeAll.setOnClickListener(listener);
                break;
            case ITEM_TYPE_SHOP:
                GoodsSearchBean.ProductList shopBean = shopDataList.get(position);
                ImageLoaderUtil.displayImage(holder.ivLogo, shopBean.getPicUrl());
                holder.tvShopName.setText(shopBean.getName());
                if (shopBean.getMarketPrice() <= 0 || shopBean.getMarketPrice() <= shopBean.getPrice()) {
                    holder.tvPrice.setVisibility(View.GONE);
                } else {
                    holder.tvPrice.setVisibility(View.VISIBLE);
                    holder.tvPrice.setText("￥" + shopBean.getMarketPrice());
                }
                boolean isLianshenGroup = false;
                if (shopBean.getPromotionIcon() != null && !shopBean.getPromotionIcon().isEmpty()) {
                    for (PromotionIcon icon : shopBean.getPromotionIcon()) {
                        if ("联盛团".equals(icon.getIconText())){
                            isLianshenGroup = true;
                        }
                    }
                }
                //是联盛团商品，划线价取originalPrice
                if(isLianshenGroup){
                    if (shopBean.getOriginalPrice() <= 0 || shopBean.getOriginalPrice() <= shopBean.getPrice()) {
                        holder.tvPrice.setVisibility(View.GONE);
                    } else {
                        holder.tvPrice.setVisibility(View.VISIBLE);
                        holder.tvPrice.setText("￥" + shopBean.getOriginalPrice());
                    }
                }
                holder.tvPrice.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
                holder.tvCurPrice.setText(shopBean.getPrice()+"");
                holder.tvSold.setText("已售" + shopBean.getVolume4sale());
                if (position == mShopCount - 1) {
                    holder.llShopHolder.setBackgroundResource(R.drawable.bg_shop_detail_bottom_item);
                } else {
                    holder.llShopHolder.setBackgroundColor(Color.WHITE);
                }

                List<PromotionIcon> promotionIcon = shopBean.getPromotionIcon();
                holder.CouponViewLeft.setVisibility(View.VISIBLE);
                holder.CouponViewRight.setVisibility(View.VISIBLE);
                if (null == promotionIcon || promotionIcon.size() == 0) {
                    holder.CouponViewLeft.setVisibility(View.GONE);
                    holder.CouponViewRight.setVisibility(View.GONE);
                } else if (promotionIcon.size() == 1) {
                    holder.CouponViewRight.setVisibility(View.GONE);
                    PromotionIcon promotionIcon1 = promotionIcon.get(0);
                    holder.CouponViewLeft.setPromotionType(promotionIcon1.getPromotionType())
                            .setLeftText(promotionIcon1.getIconText())
                            .setRigthText(promotionIcon1.getDescription());
                } else {
                    PromotionIcon promotionIcon1 = promotionIcon.get(0);
                    holder.CouponViewLeft.setPromotionType(promotionIcon1.getPromotionType())
                            .setRigthText(promotionIcon1.getDescription());
                    holder.CouponViewLeft.setLeftText(promotionIcon1.getIconText());
                    PromotionIcon promotionIcon2 = promotionIcon.get(1);
                    holder.CouponViewRight.setPromotionType(promotionIcon2.getPromotionType())
                            .setLeftText(promotionIcon2.getIconText())
                            .setRigthText(promotionIcon2.getDescription());
                }
                holder.mFlRoot.setTag(shopBean);
                holder.mFlRoot.setOnClickListener(listener);
                break;
            default:
                setCommentData(holder, commentList.get(position - mShopCount - 1), position);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return mShopCount + (mCommentCount == 0 ? 0 : mCommentCount + 1);
    }

    @Override
    public int getItemViewType(int position) {
        if (position < mShopCount) {
            return ITEM_TYPE_SHOP;
        } else if (position == mShopCount) {
            return ITEM_TYPE_TITLE;
        }
        return ITEM_TYPE_COMMENT;
    }

    public void notifyShopData(List<GoodsSearchBean.ProductList> dataList) {
        this.shopDataList = dataList;
        this.mShopCount = dataList.size();
        notifyDataSetChanged();
    }

    public void notifyCommentData(List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> listObj, int total) {
        this.commentList = listObj;
        this.mCommentCount = listObj.size();
        this.mTotalComment = total;
        //this.mCommentCount = 3;
        //this.mTotalComment = 3;
        notifyDataSetChanged();
    }


    //设置评论
    private void setCommentData(NewServiceShopDetailViewHolder holder, ShopCommentBean.DataBean.MpcListBean.ListObjBean bean, int position) {
        Glide.with(holder.mIvHead.getContext())
                .load(bean.getUserImg())
                .placeholder(R.mipmap.default_avatar_icon)
                .error(R.mipmap.default_avatar_icon)
                .transform(new CenterCrop())
                .into(holder.mIvHead);
        holder.tvName.setText(bean.getNickName());
        holder.tvTime.setText(DateUtil.formatDate(new Date(bean.getCreateTime()), DateUtil.DateFormatYMd));
        holder.ratingBar.setRating(bean.getRate());
        if (TextUtils.isEmpty(bean.getContent())) {
            holder.tvComment.setVisibility(View.GONE);
        } else {
            holder.tvComment.setVisibility(View.VISIBLE);
            holder.tvComment.setText(bean.getContent());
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
                    ImageLoaderUtil.displayImage(holder.ivCommentPicFour, bean.getMpShinePicList().get(3));
                    holder.cdCommentPicFour.setVisibility(View.VISIBLE);
                case 3:
                    ImageLoaderUtil.displayImage(holder.ivCommentPicThree, bean.getMpShinePicList().get(2));
                    holder.cdCommentPicThree.setVisibility(View.VISIBLE);
                case 2:
                    ImageLoaderUtil.displayImage(holder.ivCommentPicTwo, bean.getMpShinePicList().get(1));
                    holder.cdCommentPicTwo.setVisibility(View.VISIBLE);
                case 1:
                    ImageLoaderUtil.displayImage(holder.ivCommentPicOne, bean.getMpShinePicList().get(0));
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
                holder.tvAddCommentTitle.setText(DateUtil.formatDate(new Date(bean.getCreateTime()), DateUtil.DateFormatYMd) + " 追评");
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
                switch (bean.getAddMPCommentVOList().size()) {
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

    public int getShopCount() {
        return mShopCount;
    }

    public int getTotalComment() {
        return mTotalComment;
    }

    public void addCommentData(List<ShopCommentBean.DataBean.MpcListBean.ListObjBean> listObj, int total) {
        this.commentList.addAll(listObj);
        this.mTotalComment += total;
        notifyDataSetChanged();
    }

    public interface GotoOnClick {
        void gotoOnClick(String url);
    }

    static class NewServiceShopDetailViewHolder extends RecyclerView.ViewHolder {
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
        CouponView CouponViewLeft, CouponViewRight;
        TextView tvTitle, tvSeeAll;
        FrameLayout flTitleHolder;
        ImageView ivLogo;
        TextView tvShopName, tvCurPrice, tvPrice, tvSold;
        LinearLayout llZheKou, llShopHolder;
        FrameLayout mFlRoot;
        private ImageView mIvHead;


        public NewServiceShopDetailViewHolder(@NonNull View itemView, int viewType) {
            super(itemView);
            switch (viewType) {
                case ITEM_TYPE_SHOP:
                    mFlRoot = itemView.findViewById(R.id.fl_root);
                    ivLogo = itemView.findViewById(R.id.img_ticket_logo);
                    tvShopName = itemView.findViewById(R.id.tv_pro_name);
                    tvCurPrice = itemView.findViewById(R.id.tv_price);
                    tvPrice = itemView.findViewById(R.id.tv_discount_price);
                    llZheKou = itemView.findViewById(R.id.ll_root);
                    tvSold = itemView.findViewById(R.id.tv_sold);
                    llShopHolder = itemView.findViewById(R.id.ll_shop_root);
                    CouponViewLeft = itemView.findViewById(R.id.couponview1);
                    CouponViewRight = itemView.findViewById(R.id.couponview2);
                    break;
                case ITEM_TYPE_TITLE:
                    tvTitle = itemView.findViewById(R.id.tv_child_title);
                    tvSeeAll = itemView.findViewById(R.id.tv_see_all);
                    flTitleHolder = itemView.findViewById(R.id.fl_title_root);
                    FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) flTitleHolder.getLayoutParams();
                    params.topMargin = DisplayUtil.dip2px(flTitleHolder.getContext(), 8);
                    flTitleHolder.setLayoutParams(params);
                    break;
                default:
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
                    break;
            }

        }
    }
}
