package cn.walmart.app.home;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageWebpUrl;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentFloorDcBinding;
import cn.walmart.app.home.decoration.DecorationWidget;
import cn.walmart.app.home.decoration.entity.HomeTabSelectEvent;
import cn.walmart.app.home.decoration.utils.IOThreadUtil;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;

public class FloorDcFragment extends HyperBaseFragment {

    private FragmentFloorDcBinding binding;

    private DecorationWidget decorationWidget;
    boolean isVisible = false;

    public static FloorDcFragment newInstance(String id) {
        Bundle args = new Bundle();
        args.putString("type", "2");
        args.putString("id", id);
        FloorDcFragment fragment = new FloorDcFragment();
        fragment.setArguments(args);
        BuriedPointUtil.getInstance().setContainerPageId(id);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFloorDcBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        initView();
        initContainer();
        initData();
    }

    private void initView() {
        decorationWidget = new DecorationWidget(this, binding.decorationWidget);
        binding.ivBack.setOnClickListener(v -> pop());
    }

    private void initContainer() {
        decorationWidget.onCreatedView();
        decorationWidget.getViewModel().decorationModuleName.observe(this, name -> {
            binding.tvToolbarTitle.setText(name);
        });
        decorationWidget.getViewModel().decorationBackground.observe(this, bgImage -> {
            Glide.with(this).load(bgImage + getImageWebpUrl() + ScreenUtils.getScreenWidth()).into(binding.ivBackgroundTop);
        });
        decorationWidget.getViewModel().decorationBgColor.observe(this, bgColor -> {
            binding.constraintLayout.setBackgroundColor(Color.parseColor(bgColor));
        });
    }

    private void initData(){
        decorationWidget.initData();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        isVisible = true;
        ImmersionBar.with(this).titleBar(binding.toolbar).statusBarDarkFont(true).init();
        IOThreadUtil.runIOThread(()->BuriedPointUtil.getInstance().addPageViewPoint(true, getPath(), null));
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        isVisible = false;
        IOThreadUtil.runIOThread(()->BuriedPointUtil.getInstance().addPageLeavePoint(getPath(), null));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if(decorationWidget != null){
            decorationWidget.onDestroyView();
            decorationWidget = null;
        }
        binding = null;
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }
    @Override
    public Path getPath() {
        Path path = super.getPath();
        path.path = BuriedPointConstantPath.decorate;
        path.pageName = "装修活动页";
        path.referPath = BuriedPointConstantPath.homePage;
        path.referPageName = "首页";
        path.pageId = BuriedPointUtil.getInstance().getContainerPageId();
        path.referPageId = BuriedPointUtil.getInstance().getHomePageId();
        path.pageUrl = "cn.walmart.app.home.FloorDcFragment";
        path.referPageUrl = "cn.walmart.app.home.HomeDcFragment";
        return path;
    }
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void clickTabScrollTop(HomeTabSelectEvent event) {
        if (isVisible && event.getType() == 2) {
            decorationWidget.refreshTopTabs();
        }
    }
}
