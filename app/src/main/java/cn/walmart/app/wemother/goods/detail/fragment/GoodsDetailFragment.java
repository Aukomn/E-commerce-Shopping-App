package cn.walmart.app.wemother.goods.detail.fragment;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.shuyu.gsyvideoplayer.GSYVideoManager;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.List;
import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentGoodsDetailBinding;
import cn.walmart.app.shimmerlayout.Skeleton;
import cn.walmart.app.shimmerlayout.SkeletonScreen;
import cn.walmart.app.wemhome.MainFragment;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.AddCartEvent;
import cn.walmart.app.wemmodel.event.AddCartSuccessEvent;
import cn.walmart.app.wemmodel.event.TabBarEvent;
import cn.walmart.app.wemother.coupon.event.OnCouponDetailPauseEvent;
import cn.walmart.app.wemother.goods.detail.module.ModuleFeature;
import cn.walmart.app.wemother.goods.detail.module.ModuleProduct;
import cn.walmart.app.wemother.goods.detail.module.ModuleReviews;
import cn.walmart.app.wemother.goods.detail.viewmodel.GoodsDetailViewModel;
import cn.walmart.app.wemother.goods.detail.widget.OnSimpleTabSelectedListener;
import cn.walmart.app.wemother.goods.detail.widget.StandardBottomSheet;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.LoginActivity;
import cn.walmart.app.wemutil.AddToCartAnimator;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.network.NetworkEvent;
import me.yokeyword.fragmentation.ISupportFragment;
import me.yokeyword.fragmentation.SupportFragment;

public class GoodsDetailFragment extends HyperBaseFragment {

    private FragmentGoodsDetailBinding binding;
    private GoodsDetailViewModel viewModel;

    private int productTop, reviewsTop, featureTop;
    private int appBarHeight, dividerHeight;
    private int scrollPosition = 0;
    private int smoothScrollPosition = -1;
    private boolean isFirst = true;
    private ParamExt paramExt = new ParamExt();
    private boolean hasUpc;

    public static void startFragment(SupportFragment supportFragment, String goodsId) {

        List<Fragment> list = supportFragment.getFragmentManager().getFragments();
        Fragment fragment1 = null;
        if (list == null) {
            GoodsDetailFragment fragment = new GoodsDetailFragment();
            Bundle bundle = new Bundle();
            bundle.putString("goodsId", goodsId);
            fragment.setArguments(bundle);
            supportFragment.start(fragment);
        } else {
            for (int i = list.size() - 1; i >= 0; i--) {

                if (list.get(i) instanceof GoodsDetailFragment) {
                    fragment1 = list.get(i);
                    break;
                }
            }
            if (fragment1 == null) {
                GoodsDetailFragment fragment = new GoodsDetailFragment();
                Bundle bundle = new Bundle();
                bundle.putString("goodsId", goodsId);
                fragment.setArguments(bundle);
                supportFragment.start(fragment);
            } else {
                Bundle bundle = new Bundle();
                bundle.putString("goodsId", goodsId);
                fragment1.setArguments(bundle);
                supportFragment.start((ISupportFragment) fragment1, SINGLETASK);
            }
        }
    }

    public static SupportFragment newInstance(String goodsId) {
        GoodsDetailFragment fragment = new GoodsDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putString("goodsId", goodsId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGoodsDetailBinding.inflate(inflater, container, false);
        binding.appBarLayout.setBackgroundColor(Color.TRANSPARENT);
        binding.appBarLayout.setOutlineProvider(null);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        EventBus.getDefault().register(this);
    }

    @Override
    public void onNewBundle(Bundle args) {
        super.onNewBundle(args);
        if (getArguments() == null)
            return;
        viewModel.fetchProductInfo(getArguments().getString("goodsId"));
    }

    private SkeletonScreen skeletonScreen;

    private Handler handler;

    private boolean hasAdd;

    //骨架屏
    private void starShimmerLayout() {
//        StatusTopBar(true);
        skeletonScreen = Skeleton.bind(binding.nestedScrollView)
                .load(R.layout.layout_goodsdetail_layout_skeleton)
                .angle(0)
                .shimmer(false)
                .duration(1200)
                .color(R.color.color_F3F5F6)
                .show();

    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        starShimmerLayout();
        initArguments();
        initViewModel();
        initView();
        initListener();
    }

    private void initArguments() {
        if (getGoodsId() == null) {
            showToast("缺少 goodsId 参数");
            pop();
        }
    }

    private String getGoodsId() {
        if (viewModel != null && viewModel.standardUI.getValue() != null) {
            return viewModel.standardUI.getValue().getCheckItemMpId();
        } else {
            if (getArguments() == null) return null;
            return getArguments().getString("goodsId");
        }
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(GoodsDetailViewModel.class);
        initBaseViewModel(viewModel);
        viewModel.refresh.observe(this, it -> viewModel.fetchProductInfo(it));
        viewModel.cartCount.observe(this, it -> binding.viewCartIcon.setBadgeCount(it));
        viewModel.reviewsList.observe(this, it -> {
            binding.moduleReviews.getRoot().setVisibility(!it.getData().isEmpty() ? View.VISIBLE : View.GONE);
            Objects.requireNonNull(binding.tabLayout.getTabAt(1))
                    .view.setVisibility(!it.getData().isEmpty() ? View.VISIBLE : View.INVISIBLE);
            if (skeletonScreen != null) {
                skeletonScreen.hide();
            }
        });
        viewModel.init.observe(this, it -> {
            binding.nestedScrollView.setVisibility(it ? View.VISIBLE : View.INVISIBLE);
            binding.clBottomLayout.setVisibility(it ? View.VISIBLE : View.INVISIBLE);
            binding.layoutNetworkError.getRoot().setVisibility(it ? View.GONE : View.VISIBLE);
            if (skeletonScreen != null) {
                skeletonScreen.hide();
            }
        });
        viewModel.productVO.observe(this, it -> {

            if (binding == null) return;

            if (it.canSale != null && it.canSale == 0) {
                binding.btnAddCart.setEnabled(false);
                binding.btnAddCart.setCanShow(false);
                binding.btnAddCart.setText("商品已下架");
            } else if (it.stockNum != null && it.stockNum == 0) {
                binding.btnAddCart.setEnabled(true);
                binding.btnAddCart.setCanShow(false);
                binding.btnAddCart.setText("商品补货中");
            } else {
                binding.btnAddCart.setCanShow(true);
                binding.btnAddCart.setEnabled(true);
                binding.btnAddCart.setText("加入购物车");
            }


        });
        viewModel.fetchProductInfo(getGoodsId());

        viewModel.paramEXt.observeForever(paramExt -> {
            boolean needSend = TextUtils.isEmpty(getParamExt().getUpc());
            if (!TextUtils.isEmpty(paramExt.getUpc())) {
                getParamExt().setUpc(paramExt.getUpc());
            }
            getParamExt().setUpc_name(paramExt.getUpc_name());
            getParamExt().setUpc_biztype(paramExt.getUpc_biztype());
            if (!TextUtils.isEmpty(paramExt.getSpu_id())) {
                getParamExt().setSpu_id(paramExt.getSpu_id());
            }
            getParamExt().setSpu_name(paramExt.getSpu_name());
            getParamExt().setUpc_type(paramExt.getUpc_type());
            getParamExt().setOriginal_price(paramExt.getOriginal_price());
            getParamExt().setCurrent_price(paramExt.getCurrent_price());

            if (needSend && !hasAdd) {
                hasAdd = true;
                BuriedPointUtil.getInstance().addPageViewPoint(isFirst, getPath(), getNewParamExt());
            }
        });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEvent(OnCouponDetailPauseEvent event) {
        if (event.isFromGoodsDetail) {
            if (product != null) {
                product.showCouponBottomSheet();
            }
        }
    }

    private ModuleProduct product;

    private void initView() {

        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("商品"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("评价"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("详情"));

        product = new ModuleProduct(this, viewModel, binding.moduleProduct);
        new ModuleReviews(this, viewModel, binding.moduleReviews);
        new ModuleFeature(this, viewModel, binding.moduleFeature);

        LinearLayoutCompat linearLayoutCompat = (LinearLayoutCompat) binding.nestedScrollView.getChildAt(0);
        if (linearLayoutCompat != null) {
            dividerHeight = linearLayoutCompat.getDividerDrawable() != null ? linearLayoutCompat.getDividerDrawable().getIntrinsicHeight() : 0;
        }

        binding.getRoot().getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            if (binding == null) return;
            appBarHeight = binding.appBarLayout.getHeight();
            productTop = binding.moduleProduct.getRoot().getTop();
            reviewsTop = binding.moduleReviews.getRoot().getTop() - dividerHeight;
            featureTop = binding.moduleFeature.getRoot().getTop() - 2 * dividerHeight;
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            binding.nestedScrollView.setOnScrollChangeListener((View.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                if (binding == null) return;
                float alpha = Math.min(1, scrollY / (250 * getResources().getDisplayMetrics().density));
                binding.tabLayout.setAlpha(alpha);
                updateTabSelection(scrollY);
            });
        } else {
            binding.nestedScrollView.setOnScrollChangeListener((NestedScrollView.OnScrollChangeListener) (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                if (binding == null) return;
                float alpha = Math.min(1, scrollY / (250 * getResources().getDisplayMetrics().density));
                binding.tabLayout.setAlpha(alpha);
                updateTabSelection(scrollY);
            });
        }
    }

    private void initListener() {
        binding.ivBack.setOnClickListener(v -> pop());
        binding.layoutNetworkError.btnErrorRetry.setOnClickListener(v -> {
            binding.layoutNetworkError.getRoot().setVisibility(View.GONE);
            viewModel.fetchProductInfo(getGoodsId());
        });
        Objects.requireNonNull(binding.tabLayout.getTabAt(0))
                .view.setOnClickListener(v -> {
                    if (binding == null) return;
                    if (smoothScrollPosition == 0 || (scrollPosition == 2 && smoothScrollPosition == 1)) {
                        binding.nestedScrollView.smoothScrollTo(0, productTop - appBarHeight);
                    }
                });
        Objects.requireNonNull(binding.tabLayout.getTabAt(1))
                .view.setOnClickListener(v -> {
                    if (binding == null) return;
                    if (smoothScrollPosition == 1) {
                        binding.nestedScrollView.smoothScrollTo(0, reviewsTop - appBarHeight);
                    }
                });
        Objects.requireNonNull(binding.tabLayout.getTabAt(2))
                .view.setOnClickListener(v -> {
                    if (binding == null) return;
                    if (smoothScrollPosition == 2 || (scrollPosition == 0 && smoothScrollPosition == 1)) {
                        binding.nestedScrollView.smoothScrollTo(0, featureTop - appBarHeight);
                    }
                });
        binding.tabLayout.addOnTabSelectedListener(new OnSimpleTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                super.onTabSelected(tab);
                if (binding == null) return;
                if (smoothScrollPosition == tab.getPosition()) return;
                int scrollToY = productTop;
                scrollPosition = -1;
                switch (tab.getPosition()) {
                    case 1:
                        scrollPosition = 1;
                        scrollToY = reviewsTop;
                        break;
                    case 2:
                        scrollPosition = 2;
                        scrollToY = featureTop;
                        break;
                }
                if (scrollPosition == -1) scrollPosition = 0;
                binding.nestedScrollView.smoothScrollTo(0, scrollToY);
                smoothScrollPosition = -1;
            }
        });
        binding.fab.setOnClickListener(v -> binding.nestedScrollView.smoothScrollTo(0, productTop));
        binding.btnAddCart.setOnClickListener(v -> {

            if (!binding.btnAddCart.isCanShow()){
                ToastUtil.alertCenter(getContext(), "商品补货中");
                return;
            }

            if (AccountHelper.getInstance().isLogin()) {
                if (viewModel.standardUI.getValue() != null) {
                    StandardBottomSheet bottomSheet = new StandardBottomSheet(viewModel);
                    bottomSheet.show(getChildFragmentManager(), "bottom_sheet");
                } else {
                    addCart();
                }
            } else {
                startActivity(new Intent(getContext(), LoginActivity.class));
            }

        });
        binding.viewCartIcon.setOnClickListener(v -> {
            if (AccountHelper.getInstance().isLogin()) {
                popTo(MainFragment.class, false);
                EventBus.getDefault().post(new TabBarEvent()
                        .setPageType(TabBarEvent.PAGE_HOME)
                        .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                        .setIndex(MainFragment.TAB_INDEX_CART));
//                start(CartContainerFragment.newInstance());

            } else {
                startActivity(new Intent(getContext(), LoginActivity.class));
            }
        });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onAddCartEvent(AddCartSuccessEvent event) {
        binding.viewCartIcon.startAnimation();
        ParamExt paramExt1 = getNewParamExt();
        paramExt1.setComponent_id("product_details_add_to_cart");
        paramExt1.setComponent_name("商详页加车");

//        if (viewModel.standardUI.getValue() != null) {
//            MerchantProductBean.GoodsSerial goodsSerial = viewModel.standardUI.getValue().getCheckItem();
//            if (goodsSerial != null) {
//                getParamExt().setSpu_id(goodsSerial.spuId);
//                getParamExt().setSpu_name(goodsSerial.spuName);
//            }
//        }


        BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.name_add_to_cart, BuriedPointConstant.name_add_to_cart, paramExt1, getPath());

        AddToCartAnimator addToCartAnimator = new AddToCartAnimator(getContext(), binding.getRoot(), binding.viewCartIcon);
        addToCartAnimator.startAnimation(
                binding.btnAddCart,
                R.drawable.bg_0787f3,
                () -> {
                },
                AddToCartAnimator.TYPE_DETAIL
        );
    }

    private void addCart() {
        if (viewModel.productVO.getValue() != null &&
                viewModel.productVO.getValue().hermesType != null &&
                viewModel.productVO.getValue().hermesType == 1400 &&
                viewModel.cartItemCount.getValue() != null &&
                viewModel.cartItemCount.getValue() > viewModel.productVO.getValue().hermesStockNum.intValue()
        ) {
//            showToast("新人价商品限购" + viewModel.productVO.getValue().hermesStockNum.intValue() + "件，超出将以原价加入购物车");
        }
        // 加车成功再显示动画
        viewModel.addCart(getGoodsId(), viewModel.standardUI.getValue() == null ? 1 : viewModel.standardUI.getValue().step.getValue());
    }

    private void updateTabSelection(int scrollY) {
        if (binding == null) return;
        int targetScrollY = scrollY + appBarHeight;
        if (targetScrollY < reviewsTop) {
            if (scrollPosition != 0) {
                smoothScrollPosition = scrollPosition;
            }
            scrollPosition = 0;
            binding.tabLayout.setScrollPosition(0, 0, true, true);
            binding.fab.setVisibility(View.GONE);
        } else if (targetScrollY < featureTop && binding.moduleReviews.getRoot().getVisibility() == View.VISIBLE) {
            if (scrollPosition != 1) {
                smoothScrollPosition = scrollPosition;
            }
            scrollPosition = 1;
            binding.tabLayout.setScrollPosition(1, 0, true, true);
            binding.fab.setVisibility(View.VISIBLE);
        } else {
            if (scrollPosition != 2) {
                smoothScrollPosition = scrollPosition;
            }
            scrollPosition = 2;
            binding.tabLayout.setScrollPosition(2, 0, true, true);
            binding.fab.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(binding.tabLayout)
                .statusBarDarkFont(true)
                .init();
        GSYVideoManager.onResume();
        handler = new Handler();

        handler.postDelayed(() -> {
            if (!hasAdd) {
                hasAdd = true;
                BuriedPointUtil.getInstance().addPageViewPoint(isFirst, getPath(), null);
            }
        }, 500);

    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        GSYVideoManager.onPause();
        isFirst = false;
        handler = null;
        BuriedPointUtil.getInstance().addPageLeavePoint(getPath(), getNewParamExt());
    }

    @Override
    public Path getPath() {
        Path path = super.getPath();
        path.path = BuriedPointConstantPath.goodsDetail;
        if (!TextUtils.isEmpty(getParamExt().getSpu_id())) {
            path.pageId = getParamExt().getSpu_id();
        } else if (!TextUtils.isEmpty(getParamExt().getUpc())) {
            path.pageId = getParamExt().getUpc();
        }
        path.pageName = "商品详情页";

        return path;

    }

    public ParamExt getParamExt() {
        if (paramExt == null) {
            paramExt = new ParamExt();
        }
        return paramExt;
    }

    private ParamExt getNewParamExt() {
        Gson gson = new Gson();
        return gson.fromJson(gson.toJson(getParamExt()), ParamExt.class);
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onAddCartEvent(AddCartEvent event) {
        if (binding != null) {
            if (event.getType() == 0) {
                binding.btnAddCart.performClick();
            } else {
                if (AccountHelper.getInstance().isLogin()) {
                    addCart();
                } else {
                    startActivity(new Intent(getContext(), LoginActivity.class));
                }
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        EventBus.getDefault().unregister(this);
        GSYVideoManager.releaseAllVideos();
        binding = null;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onNetWorkConnect(NetworkEvent event) {
        Log.e("network---", event.isOld() + "onNetWorkConnect: 网络发生变化了" + event.isNow());
        if (!event.isOld() && event.isNow()) {//old  为false ，now 为true  代表无网到有网 这时候更新接口
            viewModel.refresh.observe(this, it -> viewModel.fetchProductInfo(it));
            viewModel.fetchProductInfo(getGoodsId());
        }
    }
}
