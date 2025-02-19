package cn.walmart.app.home.decoration.adapter;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemhome.bean.ThreeColumnsTitle;
import cn.walmart.app.wemutil.StringUtil;
/**
 * 页签组件的子adapter
 */
public class CategoryTabItemAdapter extends BaseQuickAdapter<ThreeColumnsTitle, BaseViewHolder> {
    public CategoryTabItemAdapter(@Nullable List<ThreeColumnsTitle> data) {
        super(R.layout.wem_widgets_tab_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, ThreeColumnsTitle tabsBean) {
        try {
            LinearLayout llTab = holder.getView(R.id.llTab);
            if (getData().size()<=4){
                llTab.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
            }else {
                llTab.getLayoutParams().width = LinearLayout.LayoutParams.WRAP_CONTENT;
            }
            ImageView tabIcon = holder.getView(R.id.ivTabIcon);
            TextView tvTitle = holder.getView(R.id.tvTabTitle);
            TextView tvSecondTitle = holder.getView(R.id.tvTabSecondTitle);
            if (StringUtil.isEmpty(tabsBean.getPic())) {
                tabIcon.setVisibility(View.GONE);
                tvTitle.setVisibility(View.VISIBLE);
            } else {
                tabIcon.setVisibility(View.VISIBLE);
                RequestBuilder<Drawable> requestBuilder = Glide.with(mContext).load(tabsBean.getPic());
                if (tabsBean.getWidth() > 0) {
                    ViewGroup.LayoutParams params = tabIcon.getLayoutParams();
                    params.width = tabsBean.getWidth() ;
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
                            tabsBean.setWidth((int) (imageViewHeight * aspectRatio));
                            params.width = tabsBean.getWidth() ;
                            return false;
                        }
                    });
                }

                requestBuilder.into(tabIcon);
                tvTitle.setVisibility(View.GONE);
            }
            tvTitle.setText(tabsBean.getTitle());
            tvSecondTitle.setText(tabsBean.getName());
            holder.setChecked(R.id.tvTabSecondTitle, tabsBean.getCheck());

            ImageView ivSelectFire = holder.getView(R.id.ivSelectFire);
            if (tabsBean.getCheck()) {
                tvTitle.setTextSize(16);
                tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
                ivSelectFire.setVisibility(View.VISIBLE);
                if (tabIcon.getVisibility()==View.VISIBLE){
                    animation(tabIcon);
                }
            } else {
                ivSelectFire.setVisibility(View.INVISIBLE);
                tvTitle.setTextSize(14);
                tvTitle.setTypeface(Typeface.DEFAULT);
                if (tabIcon.getVisibility()==View.VISIBLE){
                    animationE(tabIcon);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void animation(View view){
        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 1.1f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 1.1f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(scaleUpX, scaleUpY);
        animatorSet.setDuration(300);
        animatorSet.start();
    }
    private void animationE(View view){
        ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 1.0f);
        ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(scaleUpX, scaleUpY);
        animatorSet.setDuration(300);
        animatorSet.start();
    }
}
