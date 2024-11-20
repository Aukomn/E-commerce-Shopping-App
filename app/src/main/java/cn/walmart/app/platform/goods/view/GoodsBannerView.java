package cn.walmart.app.platform.goods.view;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;

import org.jetbrains.annotations.NotNull;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import cn.walmart.app.R;
import cn.walmart.app.activities.BannerImageDetailActivity;
import cn.walmart.app.activities.bean.BigImageBean;
import cn.walmart.app.group.widget.BannerRelativeLayoutView;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;
import cn.walmart.app.platform.goods.bean.GoodsDetailBean;
import cn.walmart.app.platform.goods.helper.GoodsDetailCallback;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.popup.PermissionExplainPopup;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import me.yokeyword.fragmentation.SupportFragment;
import pub.devrel.easypermissions.EasyPermissions;

public class GoodsBannerView extends IGoodItemView {
    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_BANNER);
    private BaseViewHolderExt holder;
    private SupportFragment fragment;
    private GoodsDetailCallback callback;
    private BannerRelativeLayoutView view;

    /**
     * 是否允许放大
     */
    private boolean enableEnlarge = false;

    public void setEnableEnlarge(boolean enableEnlarge) {
        this.enableEnlarge = enableEnlarge;
    }

    public GoodsBannerView(Context context, SupportFragment fragment,
                           GoodsDetailCallback callback) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public GoodsBannerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsBannerView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.goods_banner_layout, null);
        holder = new BaseViewHolderExt(view);
        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        view = holder.getView(R.id.banner);
        if (bean.bannerBeans.isEmpty()) {
            return;
        }
        LinearLayout indicatorLayout = holder.getView(R.id.ll_indicator);
        indicatorLayout.setVisibility(View.VISIBLE);
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.width = ScreenUtils.getScreenWidth();
        GoodsBannerBean goodsBannerBean = bean.bannerBeans.get(0);
        Glide.with(getContext()).asBitmap().load(goodsBannerBean.pictureUrl)
             .into(new SimpleTarget<Bitmap>() {
                 @Override
                 public void onResourceReady(@NonNull @NotNull Bitmap resource,
                                             @Nullable @org.jetbrains.annotations.Nullable Transition<? super Bitmap> transition) {
                     try {
                         int picHeight = (int) (layoutParams.width * (resource.getHeight() * 1f
                                 / resource.getWidth()));
                         layoutParams.height = ScreenUtils.getScreenWidth();
                         view.setLayoutParams(layoutParams);
                         choiceReadPhoneState(holder, bean.bannerBeans, fragment, picHeight);
                     } catch (Exception e) {
                         e.printStackTrace();
                     }
                 }
             });

        // 点击进入大图详情
//        view.setListener((position, data) -> {
//
//            if (!enableEnlarge) {
//                return;
//            }
//
//            // 传递数据过去
//            if (!bean.bannerBeans.isEmpty()) {
//
//                Intent intent = new Intent(view.getContext(),
//                                           BannerImageDetailActivity.class);
//
//                ArrayList<BigImageBean> beanList = new ArrayList<>();
//                for (GoodsBannerBean bannerBean : bean.bannerBeans) {
//                    BigImageBean bigImageBean = new BigImageBean();
//                    bigImageBean.urlImage = bannerBean.pictureUrl;
//                    bigImageBean.urlVideo = bannerBean.videoUrl;
//                    beanList.add(bigImageBean);
//                }
//                intent.putParcelableArrayListExtra("data", beanList);
//                view.getContext().startActivity(intent);
//            }
//        });

    }

    PermissionExplainPopup permissionExplainPopup;

    private void choiceReadPhoneState(BaseViewHolderExt helper, List<GoodsBannerBean> item,
                                      SupportFragment fragment, int picHeight) {
        final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener =
                SnackbarOnDeniedPermissionListener.Builder
                        .with(fragment.getView(), "权限被拒绝，请授权后使用")
                        .withOpenSettingsButton(R.string.str_opening)
                        .build();
        String[] permissions = neededPermissions();
        if (!EasyPermissions.hasPermissions(fragment.getActivity(), permissions)) {
            permissionExplainPopup = new PermissionExplainPopup(fragment.getActivity());
            permissionExplainPopup.setContent(
                    "手机信息权限使用说明：\n用于获取网络状态,加载商品图片").showPopupWindow();
        }
        Dexter.withActivity(fragment.getActivity())
              .withPermission(Manifest.permission.READ_PHONE_STATE)
              .withListener(new CompositePermissionListener(new BasePermissionListener() {
                  @Override
                  public void onPermissionGranted(PermissionGrantedResponse response) {
                      super.onPermissionGranted(response);
                      if (permissionExplainPopup != null && permissionExplainPopup.isShowing()) {
                          permissionExplainPopup.dismiss();
                      }
                      view.setMultiItem(helper, item, fragment, picHeight);
                  }

                  @Override
                  public void onPermissionDenied(PermissionDeniedResponse response) {
                      super.onPermissionDenied(response);
                      if (permissionExplainPopup != null && permissionExplainPopup.isShowing()) {
                          permissionExplainPopup.dismiss();
                      }
                  }
              }))
              .check();
    }

    private String[] neededPermissions() {
        return new String[]{Manifest.permission.READ_PHONE_STATE};
    }

    public void needCloseVideo() {
        if (view != null) {
            view.stopVideo();
        }
    }
}
