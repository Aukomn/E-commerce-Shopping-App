package cn.walmart.app.wemother.group.adapter;

import android.content.Context;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.AbsoluteSizeSpan;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemother.group.widget.BottomGuiGePop;
import cn.walmart.app.wemother.search.bean.GoodsSearchBean;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.Constants;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.TagHelper;
import cn.walmart.app.wemwidget.TagTextView;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

/**
 * ClassName: GoodSearchAdapter
 * Description:
 *
 * @author zhuming
 * @package_name cn.walmart.app.group.adapter
 * @date 2021/7/3 9:38 AM
 */
public class GoodShareSearchAdapter extends BaseQuickAdapter<GoodsSearchBean.ProductList, BaseViewHolderExt> {

    private final Context mContext;
    private final String tuanZhangId;
    private BottomGuiGePop bottomGuiGePop;
    private final BaseFragment mFragment;

    public GoodShareSearchAdapter(Context context, List<GoodsSearchBean.ProductList> data, BaseFragment mFragment) {
        super(R.layout.group_custom_share_goods_item, data);
        this.mContext = context;
        this.mFragment = mFragment;
        tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, GoodsSearchBean.ProductList bean) {
        //商品封面
        holder.loadImage(R.id.iv_cover, holder.itemView.getContext(), bean.getPicUrl());

        //商品名称
        TagTextView tagTextView = holder.getView(R.id.tv_title);
        String tagText = "";
        String bgColor = "";
        if (bean.getNewTypeOfOperation() != null && !TextUtils.isEmpty(bean.getNewTypeOfOperation().getIconText())) {
            tagText = bean.getNewTypeOfOperation().getIconText();
            bgColor = bean.getNewTypeOfOperation().getBgColor();
        }

        if (getSelectData().size()>=3){
            for (int i = 0; i < getSelectData().size(); i++) {
                if (getSelectData().get(i)==bean){
                    holder.setGone(R.id.group_share_zhutui, true);
                }
            }
        }else {
            for (int i = 0; i < getSelectData().size(); i++) {
                if (getSelectData().get(i)==bean){
                    holder.setGone(R.id.group_share_zhutui, false);
                    holder.setGone(R.id.iv_zhutui, false);
                    bean.setAllSlect(false);


                }
            }
        }


        tagTextView.setContentAndTag(bean.getName(), tagText, TagHelper.getDrawable(bgColor));
        holder.addOnClickListener(R.id.iv_select);
        if (bean.isSlect()) {
            ((ImageView) holder.getView(R.id.iv_select)).setImageResource(R.mipmap.icon_ziti_selected);
//            holder.setGone(R.id.group_share_zhutui, true);
        } else {
            ((ImageView) holder.getView(R.id.iv_select)).setImageResource(R.mipmap.icon_ziti_unselected);
             holder.setGone(R.id.group_share_zhutui, false);
             holder.setGone(R.id.iv_zhutui, false);
        }

        if (getSelectData().size() >= 3) {
            if (bean.isSlect()) {
                ((ImageView) holder.getView(R.id.iv_select)).setImageResource(R.mipmap.icon_ziti_selected);
            } else {
                ((ImageView) holder.getView(R.id.iv_select)).setImageResource(R.mipmap.group_share_unclick_fouse);
                holder.getView(R.id.iv_select).setFocusable(false);
                holder.getView(R.id.iv_select).setClickable(false);
            }
        }

//        for (int i = 0; i < getData().size(); i++) {
        if (bean.isAllSlect()) {
            holder.setGone(R.id.iv_zhutui, true);
            TextView textView = holder.getView(R.id.group_share_zhutui);
            textView.setTextColor(mContext.getResources().getColor(R.color.color_999999));
            textView.setBackgroundResource(R.color.transparent);
        } else {
            holder.setGone(R.id.iv_zhutui, false);
            TextView textView = holder.getView(R.id.group_share_zhutui);
//                textView.setTextColor(R.color.color_ff4050);
            textView.setTextColor(mContext.getResources().getColor(R.color.color_ff4050));
            textView.setBackgroundResource(R.drawable.shape_r20_null_red_ff4050_bold);
        }
//        }


        holder.setOnClickListener(R.id.group_share_zhutui, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                holder.setGone(R.id.iv_zhutui, true);
                for (int i = 0; i < getData().size(); i++) {
                    getData().get(i).setAllSlect(bean == getData().get(i));
                }
                notifyDataSetChanged();

            }
        });


        //跳转商品
        holder.getView(R.id.ll_item).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callBackListener != null) {
                    callBackListener.onItemClick(bean);
                }
            }
        });


        //价格
        if (bean.getPrice() != 0) {
            String price = "¥ " + bean.getPrice();
            SpannableString spanColor = new SpannableString(price);
            spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(20)), 2, price.indexOf("."), 0);
            holder.setText(R.id.group_share_price, spanColor);

        } else {
            holder.setText(R.id.group_share_price, "");
        }

        //原价
        TextView originPrice = holder.getView(R.id.group_share_original_price);
        if (bean.getOriginalPrice() > 0 && bean.getOriginalPrice() > bean.getPrice()) {
            holder.setTextFormatPriceStrickout(R.id.group_share_original_price, bean.getOriginalPrice());
        } else {
            holder.setText(R.id.group_share_original_price, "");
        }


    }

    private ClickCallBackListener callBackListener;

    public void setClickCallBackListener(ClickCallBackListener listener) {
        this.callBackListener = listener;
    }

    public interface ClickCallBackListener {
        //item点击
        void onItemClick(GoodsSearchBean.ProductList bean);

        //加入购物车成功
        void onAddCartSuccess(GoodsSearchBean.ProductList bean);
    }

    public ArrayList<GoodsSearchBean.ProductList> getSelectData() {
        ArrayList<GoodsSearchBean.ProductList> result = new ArrayList<>();
        List<GoodsSearchBean.ProductList> data = getData();
        for (GoodsSearchBean.ProductList iten : data) {
            if (iten.isSlect()) {
                result.add(iten);
            }
        }
        return result;
    }


}
