package cn.walmart.app.platform.goods.fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.gyf.immersionbar.ImmersionBar;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.activities.bean.BigImageBean;
import cn.walmart.app.base.fragment.BaseFragment;

public class BannerImageFragment extends BaseFragment {
    @BindView(R.id.iv_goback)
    ImageView ivGoback;
    private ArrayList<BigImageBean> mData;

    public BannerImageFragment(ArrayList<BigImageBean> bigImageBeans) {
        this.mData = bigImageBeans;
    }

    @Override
    protected int getLayoutId() {
        getActivity().getWindow()
                     .setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_banner_image;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                    .titleBarMarginTop(R.id.ly_title_bar)
                    .autoDarkModeEnable(true)
                    .statusBarColor(R.color.status_bar)
                    .init();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        Glide.with(getContext())
             .load(mData.get(0))
             .into(new SimpleTarget<Drawable>() {
                 @Override
                 public void onResourceReady(Drawable resource,
                                             Transition<? super Drawable> transition) {
                     // 图片加载完成，可以在这里处理resource
                     ivGoback.setImageDrawable(resource);
                 }
             });

        return super.onCreateView(inflater, container, savedInstanceState);
    }

    @OnClick({R.id.iv_goback})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    public void onPageLoaded() {

    }
}
