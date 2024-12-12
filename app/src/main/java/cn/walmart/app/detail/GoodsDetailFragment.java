package cn.walmart.app.detail;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.LinearLayoutCompat;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.gyf.immersionbar.ImmersionBar;
import com.shuyu.gsyvideoplayer.GSYVideoManager;
import com.shuyu.gsyvideoplayer.listener.GSYSampleCallBack;
import com.shuyu.gsyvideoplayer.video.StandardGSYVideoPlayer;
import com.youth.banner.listener.OnPageChangeListener;

import org.greenrobot.eventbus.EventBus;

import java.util.Objects;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentGoodsDetailBinding;
import cn.walmart.app.detail.adapter.BannerVideoHolder;
import cn.walmart.app.detail.widget.StandardBottomSheet;
import cn.walmart.app.event.TabBarEvent;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.LoginActivity;
import cn.walmart.app.platform.MainFragment;
import me.yokeyword.fragmentation.SupportFragment;

public class GoodsDetailFragment extends HyperBaseFragment {

    private FragmentGoodsDetailBinding binding;
    private GoodsDetailViewModel viewModel;

    private StandardGSYVideoPlayer player;

    private ModuleProduct moduleProduct;
    private ModuleReviews moduleReviews;
    private ModuleFeature moduleFeature;

    private int productTop, reviewsTop, featureTop;
    private int appBarHeight, dividerHeight;
    private int scrollPosition = 0;
    private int smoothScrollPosition = -1;

    public static void startFragment(SupportFragment supportFragment, String goodsId) {
        GoodsDetailFragment fragment = new GoodsDetailFragment();
        Bundle bundle = new Bundle();
        bundle.putString("goodsId", goodsId);
        fragment.setArguments(bundle);
        supportFragment.start(fragment);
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
    protected void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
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
        });
        viewModel.init.observe(this, it -> {
            binding.nestedScrollView.setVisibility(it ? View.VISIBLE : View.INVISIBLE);
            binding.clBottomLayout.setVisibility(it ? View.VISIBLE : View.INVISIBLE);
            binding.layoutNetworkError.getRoot().setVisibility(it ? View.GONE : View.VISIBLE);
        });
        viewModel.productVO.observe(this, it -> {
            if (binding == null) return;
            if (it.canSale != null && it.canSale == 0) {
                binding.btnAddCart.setEnabled(false);
                binding.btnAddCart.setText("商品已下架");
            } else if (it.stockNum != null && it.stockNum == 0) {
                binding.btnAddCart.setEnabled(false);
                binding.btnAddCart.setText("商品补货中");
            } else {
                binding.btnAddCart.setEnabled(true);
                binding.btnAddCart.setText("加入购物车");
            }
        });
        viewModel.fetchProductInfo(getGoodsId());
    }

    private void initView() {

        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("商品"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("评价"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("详情"));

        moduleProduct = new ModuleProduct(this, viewModel, binding.moduleProduct);
        moduleReviews = new ModuleReviews(this, viewModel, binding.moduleReviews);
        moduleFeature = new ModuleFeature(this, viewModel, binding.moduleFeature);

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
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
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

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        binding.fab.setOnClickListener(v -> binding.nestedScrollView.smoothScrollTo(0, productTop));
        binding.btnAddCart.setOnClickListener(v -> {
            if (AccountHelper.getInstance().isLogin()) {
                if (viewModel.standardUI.getValue() != null) {
                    StandardBottomSheet bottomSheet = new StandardBottomSheet(viewModel);
                    bottomSheet.show(getChildFragmentManager(), "bottom_sheet");
                } else {
                    if (viewModel.productVO.getValue() != null &&
                            viewModel.productVO.getValue().hermesType != null &&
                            viewModel.productVO.getValue().hermesType == 1400 &&
                            viewModel.cartItemCount.getValue() != null &&
                            viewModel.cartItemCount.getValue() > 0
                    ) {
                        showToast("新人价商品限购1件，超出将以原价加入购物车");
                    }
                    viewModel.addCart(getGoodsId(), 1);
                }
            } else {
                startActivity(new Intent(getContext(), LoginActivity.class));
            }
        });
        binding.moduleProduct.banner.addOnPageChangeListener(new OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                stopVideo(position);
            }

            @Override
            public void onPageSelected(int position) {
                if (binding == null) return;
                stopVideo(position);
                binding.moduleProduct.banner.isAutoLoop(true);
                binding.moduleProduct.banner.start();
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }

        });
        binding.viewCartIcon.setOnClickListener(v -> {
            popTo(MainFragment.class, false);
            EventBus.getDefault().post(new TabBarEvent()
                    .setPageType(TabBarEvent.PAGE_HOME)
                    .setEventType(TabBarEvent.EVENT_TYPE_CHANGED)
                    .setIndex(MainFragment.TAB_INDEX_CART));
        });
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

    private void stopVideo(int position) {
        if (binding == null) return;
        if (player == null) {
            RecyclerView.ViewHolder viewHolder = binding.moduleProduct.banner.getAdapter().getViewHolder();
            if (viewHolder instanceof BannerVideoHolder) {
                BannerVideoHolder holder = (BannerVideoHolder) viewHolder;
                player = holder.player;
                if (position != 0) {
                    player.onVideoPause();
                }
                initPlayListener();
            }
        } else {
            if (position != 0) {
                player.onVideoPause();
            }
        }
    }

    private void initPlayListener() {
        player.setVideoAllCallBack(new GSYSampleCallBack() {
            @Override
            public void onClickStartIcon(String url, Object... objects) {
                super.onClickStartIcon(url, objects);
                if (binding == null) return;
                binding.moduleProduct.banner.isAutoLoop(false);
                binding.moduleProduct.banner.stop();
            }
        });
        player.getFullscreenButton().setOnClickListener(v -> {
            if (viewModel.bannerList.getValue() != null && !viewModel.bannerList.getValue().isEmpty()) {
                Intent intent = new Intent(getContext(), GoodsVideoActivity.class);
                intent.putExtra("videoUrl", viewModel.bannerList.getValue().get(0).pictureUrl);
                startActivity(intent);
            }
        });
    }


    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(binding.tabLayout)
                .statusBarDarkFont(true)
                .init();
        if (player != null) {
            player.onVideoResume();
        }
        if (viewModel != null) {
            viewModel.getScreenCartCount(getGoodsId());
        }
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        if (player != null) {
            player.onVideoPause();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        GSYVideoManager.releaseAllVideos();
        if (moduleProduct != null) {
            moduleProduct.onDestroyView();
            moduleReviews.onDestroyView();
            moduleFeature.onDestroyView();
        }
        binding = null;
    }
}
