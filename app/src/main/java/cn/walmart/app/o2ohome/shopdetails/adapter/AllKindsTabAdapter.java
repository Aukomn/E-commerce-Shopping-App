package cn.walmart.app.o2ohome.shopdetails.adapter;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.platform.home.mode.ThreeColumnsTitle;
import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;
import cn.walmart.app.utils.GlideUtils;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

public class AllKindsTabAdapter extends BaseQuickAdapter<ThreeColumnsTitle, BaseViewHolderExt> {

    public AllKindsTabAdapter(@Nullable List<ThreeColumnsTitle> data) {
        super(R.layout.item_all_kind_tab, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ThreeColumnsTitle threeColumnsTitle) {
        TextView tvName = helper.getView(R.id.tv_tab_title);
        tvName.setText(threeColumnsTitle.getTitle());
        ImageView tabIcon = helper.getView(R.id.iv_tab_icon);
        if (StringUtil.isEmpty(threeColumnsTitle.getPic())) {
            tabIcon.setVisibility(View.GONE);
            tvName.setVisibility(View.VISIBLE);
        } else {
            tabIcon.setVisibility(View.VISIBLE);
            RequestBuilder<Drawable> requestBuilder = Glide.with(mContext).load(threeColumnsTitle.getPic());
            if (threeColumnsTitle.getWidth() > 0) {
                ViewGroup.LayoutParams params = tabIcon.getLayoutParams();
                params.width = threeColumnsTitle.getWidth();
            } else {
                requestBuilder.listener(new RequestListener<>() {
                    @Override
                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                        return false;
                    }

                    @Override
                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                        int width = resource.getIntrinsicWidth();
                        int height = resource.getIntrinsicHeight();
                        float aspectRatio = (float) width / height;
                        ViewGroup.LayoutParams params = tabIcon.getLayoutParams();
                        int imageViewHeight = params.height;
                        threeColumnsTitle.setWidth((int) (imageViewHeight * aspectRatio));
                        params.width = threeColumnsTitle.getWidth();
                        return false;
                    }
                });
            }

            requestBuilder.into(tabIcon);
            tvName.setVisibility(View.GONE);
        }

        if (threeColumnsTitle.getCheck()) {
            tvName.setTextColor(Color.parseColor("#ff0787f3"));
//            tvName.getPaint().setFakeBoldText(true);
            helper.itemView.setSelected(true);
        } else {
            tvName.setTextColor(Color.parseColor("#ff111314"));
//            tvName.getPaint().setFakeBoldText(false);
            helper.itemView.setSelected(false);
        }
        helper.addOnClickListener(R.id.tv_name);

//        tvName.setOnClickListener(v -> {
//            if(threeColumnsTitle.getCheck()){
//                return;
//            }
//            int pos = getParentPosition(threeColumnsTitle);
//            LogUtils.d(TAG,"Select pos==" + pos);
//            threeColumnsTitle.setCheck(true);
//            getOnItemClickListener().onItemClick(AllKindsTabAdapter.this, tvName, pos);
//            notifyDataSetChanged();
//        });
    }
}
