package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageWebpUrl;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemhome.selectcity.utils.DisplayUtil;
import cn.walmart.app.wemorder.allorder.NoScrollGridLayoutManager;
import cn.walmart.app.wemorder.order.platform.bean.CouponInfo;
import cn.walmart.app.wemutil.BitmapUtils;
import cn.walmart.app.wemutil.ColorUtil;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemwidget.NoScrollLayoutManager;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.GridItemDecoration;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;

/**
 * 优惠券组件
 */
public class CouponWidgetAdapter extends DecorationSingleAdapter<PlatformPageMultiItem, EngineViewHolder> {

    private List<CouponInfo.CouponItem> mCouponList;

    public CouponWidgetAdapter(int viewType) {
        super(viewType);
    }

    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder holder, @Nullable PlatformPageMultiItem item) {
        LinearLayout llItem = holder.getView(R.id.llItem);
        if (item != null && item.getEngineList() != null && !item.getEngineList().isEmpty()) {

            List<CouponInfo.CouponItem> mCouponList = (List<CouponInfo.CouponItem>) item.getEngineList();

            RecyclerView rvCoupon = holder.getView(R.id.rvCoupon);
            ReleasePageBean.ModuleListBean module = item.getModuleListBean();
            TemplateVariableBean temp = module.getTemplateVariable();

            // 1是颜色 2是图片
            int mBgStyle = module.getTemplateVariable().getBgStyle();
            if (mBgStyle == 1 && !StringUtil.isEmpty(temp.getBgColor())) {
                if (temp.getBgColor().contains("linear-gradient")) {
                    Drawable drw = ColorUtil.parseLinearGradient(temp.getBgColor());
                    rvCoupon.setBackground(drw);
                } else {
                    rvCoupon.setBackgroundColor(Color.parseColor(temp.getBgColor()));
                }
            } else if (mBgStyle == 2 && !TextUtils.isEmpty(temp.getBgImg())) {
                Glide.with(getContext())
                        .asBitmap()
                        .load(temp.getBgImg() + getImageWebpUrl() + ScreenUtils.getScreenWidth())
                        .into(new SimpleTarget<Bitmap>() {
                            @Override
                            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                                // TODO: 2025/1/16   这里看着不太对
                                int parentWidth = ScreenUtils.getScreenWidth();
                                int parentHeight = rvCoupon.getHeight();
                                resource = BitmapUtils.zoomImg(resource, parentWidth, parentHeight);
                                rvCoupon.setBackground(new BitmapDrawable(getContext().getResources(), resource));
                            }
                        });
            }

            int bgMarginTop = Integer.parseInt((TextUtils.isEmpty(temp.getMarginTop())) ? "0" : temp.getMarginTop());
            int bgMarginBottom = Integer.parseInt((TextUtils.isEmpty(temp.getMarginBottom())) ? "0" : temp.getMarginBottom());
            int bgMarginHor = Integer.parseInt((TextUtils.isEmpty(temp.getPageMargin())) ? "0" : temp.getPageMargin());//左右边距
            llItem.setPadding(0, ScreenUtil.dp2px(bgMarginTop), 0, ScreenUtil.dp2px(bgMarginBottom));

            int column = module.getTemplateVariable().getRowCouponNum();
            if (rvCoupon.getItemDecorationCount() > 0) {
                for (int i = 0; i < rvCoupon.getItemDecorationCount() - 1; i++) {
                    rvCoupon.removeItemDecorationAt(i);
                }
            }
            if (column == 1) {
                CouponWidget1Adapter mAdapter = new CouponWidget1Adapter(mCouponList);
                if (rvCoupon.getItemDecorationCount() == 0) {
                    rvCoupon.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                            .sizeResId(R.dimen.dp_8)
                            .colorResId(R.color.color_transparent)
                            .build());
                }
                rvCoupon.setLayoutManager(new NoScrollLayoutManager(getContext(), LinearLayoutManager.VERTICAL,
                        false));
                mAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                    @Override
                    public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                        CouponInfo.CouponItem item = mAdapter.getData().get(i);
                        addClickEvent(view, item, i);
                    }
                });
                rvCoupon.setAdapter(mAdapter);
            } else {
                CouponWidget2Adapter mAdapter = new CouponWidget2Adapter(mCouponList);
                rvCoupon.setLayoutManager(new NoScrollGridLayoutManager(getContext(), 2));
                rvCoupon.addItemDecoration(new GridItemDecoration.Builder(getContext())
                        .size(DisplayUtil.dip2px(getContext(), 3.5f))
                        .color(R.color.color_transparent)
                        .build());
                mAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                    @Override
                    public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                        CouponInfo.CouponItem item = mAdapter.getData().get(i);
                        addClickEvent(view, item, i);
                    }
                });
                rvCoupon.setAdapter(mAdapter);
            }
        } else {
            llItem.setVisibility(View.GONE);
        }
    }


    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return new EngineViewHolder(R.layout.wem_widgets_coupon, viewGroup);
    }

}
