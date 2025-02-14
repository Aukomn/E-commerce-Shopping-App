package cn.walmart.app.wemcategory;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ObjectUtils;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.databinding.FragmentCategoryBinding;
import cn.walmart.app.shimmerlayout.Skeleton;
import cn.walmart.app.shimmerlayout.SkeletonScreen;
import cn.walmart.app.wemcategory.adapter.CategoryProductAdapter;
import cn.walmart.app.wemcategory.adapter.PrimaryCategoryAdapter;
import cn.walmart.app.wemcategory.adapter.SecondaryCategoryAdapter;
import cn.walmart.app.wemcategory.adapter.ThreeCategoryAdapter;
import cn.walmart.app.wemcategory.data.CategoryProductReq;
import cn.walmart.app.wemcategory.model.CategoryEntity;
import cn.walmart.app.wemcategory.model.CategoryProductEntity;
import cn.walmart.app.wemcategory.model.SecondaryCategoryEntity;
import cn.walmart.app.wemcategory.view.CategoryPopup;
import cn.walmart.app.wemcategory.viewmodel.CategoryViewModel;
import cn.walmart.app.wemmodel.AddCartReq;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.buriedpoint.RecommendService;
import cn.walmart.app.wemmodel.event.AddressChangeSuccessEvent;
import cn.walmart.app.wemmodel.event.CartNumberEvent;
import cn.walmart.app.wemmodel.event.CategoryEvent;
import cn.walmart.app.wemmodel.event.UserEvent;
import cn.walmart.app.wemmodel.event.UserInfoSavedEvent;
import cn.walmart.app.wemmodel.viewmodel.GoodsDetailsViewModel;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemother.address.fragment.ShopAddressSelectFragment;
import cn.walmart.app.wemother.goods.detail.fragment.GoodsDetailFragment;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.search.fragment.PlatformSearchFragment;
import cn.walmart.app.wemother.search.fragment.SearchViewModel;
import cn.walmart.app.wemother.search.widget.FilterView;
import cn.walmart.app.wemutil.AddToCartAnimator;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemutil.LogUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.network.NetworkEvent;
import cn.walmart.app.wemwidget.LinkBean;
import cn.walmart.app.wemwidget.YJGEmptyView;
import cn.walmart.app.wemwidget.recyclerview.CategoryRefreshNextFooter;
import cn.walmart.app.wemwidget.recyclerview.CenterLinearLayoutManager;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.wemwidget.refresh.CategoryRefreshFooter;
import cn.walmart.app.wemwidget.refresh.CategoryRefreshHeader;
import cn.walmart.app.wemwidget.tabbar.TabLayout;
import me.yokeyword.fragmentation.SupportFragment;

public class CategoryFragment extends BaseFragment {
    private FragmentCategoryBinding binding;
    private CategoryViewModel mViewModel;
    private SearchViewModel searchViewModel;
    private GoodsDetailsViewModel detailsViewModel;

    private String categoryCode = "";
    private boolean showBack = false;
    private boolean isPositionerSuccess = false;

    private boolean isOnSupportVisible = false;
    private final CategoryProductReq params = new CategoryProductReq();

    private PrimaryCategoryAdapter primaryCategoryAdapter;

    private final SecondaryCategoryAdapter secondaryCategoryAdapter = new SecondaryCategoryAdapter();

    private final ThreeCategoryAdapter threeCategoryAdapter = new ThreeCategoryAdapter();

    private final List<CategoryProductEntity> categoryProducts = new ArrayList<>();
    private final CategoryProductAdapter productAdapter = new CategoryProductAdapter(categoryProducts, 1);

    // 标记1级分类的当前选定的index
    private int firstIndex = 0;
    // 标记2级分类的当前选定的index 没有二级分类index为-1
    private int secondIndex = -1;
    // 标记3级分类的当前选定的index  没有三级分类index为-1
    private int threeIndex = -1;
    // 最后一页
//    private booleaHn lastPage = false;
    private CenterLinearLayoutManager rvFirstLayoutManager;
    private CenterLinearLayoutManager rvSecondLayoutManager;
    private CenterLinearLayoutManager rvThirdLayoutManager;
    private LinearLayoutManager linearLayoutManager;

    private YJGEmptyView emptyView = null;
    @BindView(R.id.relaViewlayout)
    RelativeLayout relaViewlayout;

    public static CategoryFragment newInstance(boolean showBack, String categoryCode) {
        CategoryFragment fragment = new CategoryFragment();
        Bundle bundle = new Bundle();
        bundle.putBoolean("showBack", showBack);
        bundle.putString("categoryCode", categoryCode);
        fragment.setArguments(bundle);
        return fragment;
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_category;
    }

    private SkeletonScreen skeletonScreen;
    private SkeletonScreen skeletonScreen2;

    //骨架屏
    private void starShimmerLayout(View view) {
//        StatusTopBar(true);
        skeletonScreen = Skeleton.bind(view)
                .load(R.layout.layout_fenlei_layout_skeleton)
                .angle(0)
                .shimmer(false)
                .duration(1200)
                .color(R.color.color_F3F5F6)
                .show();
    }

    private void starShimmerShangPinLayout() {
        skeletonScreen2 = Skeleton.bind(binding.rvProduct)
                .load(R.layout.layout_fenlei_layout_shangpin_skeleton)
                .adapter(productAdapter)
                .angle(0)
                .shimmer(false)
                .frozen(false)
                .duration(1200)
                .color(R.color.color_F3F5F6)
                .show();
    }

    @Override
    public void onLazyInitView(Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);/*
        if (showBack) {
            starShimmerLayout(relaViewlayout);
        }*/

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }

        showBack = getIntentShowBack();
        categoryCode = getIntentCategoryCode();
        binding = FragmentCategoryBinding.bind(view);
//        RelativeLayout relaViewl=view.findViewById(R.id.relaView);
        if (!showBack) {
            StatusTopBar(true);
            starShimmerLayout(binding.relaView);
//            if(skeletonScreen!=null){
//                new Handler().postDelayed(new Runnable() {
//                    @Override
//                    public void run() {
//                        skeletonScreen.hide();
//                    }
//                },2000);
//            }
        } else {
            starShimmerLayout(relaViewlayout);
        }
        starShimmerShangPinLayout();
        Log.d("===分类==", "==" + skeletonScreen);

        binding.btnBack.setVisibility(showBack ? View.VISIBLE : View.GONE);
        binding.gotoCartLayout.setVisibility(showBack ? View.VISIBLE : View.GONE);
        binding.btnBack.setOnClickListener(v -> EventBus.getDefault().post(new CategoryContainerEvent()));

        binding.gotoCartLayout.setOnClickListener(v -> {
            //进入购物车
            AccountHelper.getInstance().doLoginIfNeed(this, (currentFragment) -> {
//                ((SupportFragment) getParentFragment()).start(CartContainerFragment.newInstance());
                LinkBean linkBean = new LinkBean();
                linkBean.setType("4");
                linkBean.setData("购物车");
                LinkDataUtil.setReferPath(getPath());
                LinkDataUtil.setLinkClick((BaseFragment) getParentFragment(), linkBean);
            });
        });
        binding.etKey.setOnClickListener(v -> {
            ((SupportFragment) getParentFragment()).start(PlatformSearchFragment.newInstance("category"));
        });

        //设置全局的Header构建器
        binding.refreshLayout.setRefreshHeader(new CategoryRefreshHeader(getContext()));

        setPrimary();
        setSecondary();
        setThird();

        setProductList();

        // 急速達
        binding.filterDeliverType.setOnClickListener(v -> {
            mViewModel.isNewProduct = 1;
            mViewModel.isHaveNext = 0;
            binding.filterView.clear();
            binding.sortSaleNumNameCheckBox.setChecked(false);
            binding.filterPriceNameCheckBox.setChecked(false);
            int defaultDeliverCode;
            if (searchViewModel.defaultDelivery.getValue() == null) {
                defaultDeliverCode = 1;
            } else {
                defaultDeliverCode = searchViewModel.defaultDelivery.getValue().deliveryCode;
            }
            if (params.getDeliveryCode() != defaultDeliverCode) {
                params.setDeliveryCode(defaultDeliverCode);
                refreshDeliverImageText(defaultDeliverCode, true);
            } else {
                params.setDeliveryCode(0);
                refreshDeliverImageText(defaultDeliverCode, false);
            }
            params.firstPage();
            getProducts(false);
        });

        // 排序
        binding.sortSaleNum.setOnClickListener(v -> {
            mViewModel.isNewProduct = 1;
            mViewModel.isHaveNext = 0;
            binding.sortSaleNumNameCheckBox.setChecked(true);
            binding.filterPriceNameCheckBox.setChecked(false);
            String text = binding.sortSaleNumName.getText().toString();
            switch (text) {
                case "综合":
                    text = FilterView.SORT_DEFAULT;
                    break;
                case "销量":
                    text = FilterView.SORT_SALE_NUM_FROM_HIGH_TO_LOW;
                    break;
                case "价格":
                    switch (params.getSortBy()) {
                        case 0:
                            text = FilterView.SORT_PRICE_FROM_LOW_TO_HIGH;
                            break;
                        case 1:
                            text = FilterView.SORT_PRICE_FROM_HIGH_TO_LOW;
                            break;
                    }
            }
            binding.filterView.showImproveSortView(FilterView.FROM_CATEGORY, true, text, (closeClick, name, fieldType, sortType) -> {
                binding.sortSaleNumNameCheckBox.setChecked(false);
                if (closeClick) {
                    return;
                }
                switch (name) {
                    case FilterView.SORT_DEFAULT:
                        binding.sortSaleNumName.setText("综合");
                        break;
                    case FilterView.SORT_SALE_NUM_FROM_HIGH_TO_LOW:
                        binding.sortSaleNumName.setText("销量");
                        break;
                    case FilterView.SORT_PRICE_FROM_LOW_TO_HIGH:
                    case FilterView.SORT_PRICE_FROM_HIGH_TO_LOW:
                        binding.sortSaleNumName.setText("价格");
                        break;
                }
                if (fieldType == null) {
                    binding.sortSaleNumName.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                } else {
                    binding.sortSaleNumName.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                }
                skeletonScreen2.show();
                params.setField(fieldType);
                params.setSortBy(sortType);
                Log.i("sortType", "sortType= " + params.getSortBy() + "  name=" + name + "  fieldType=" + params.getField());
                params.firstPage();
                getProducts(false);
            });
        });

        // 价格区间
        binding.filterPrice.setOnClickListener(v -> {
            mViewModel.isNewProduct = 1;
            mViewModel.isHaveNext = 0;
            binding.sortSaleNumNameCheckBox.setChecked(false);
            binding.filterPriceNameCheckBox.setChecked(true);
            binding.filterView.showImprovePriceView(FilterView.FROM_CATEGORY, params.getPriceRange(), (closeClick, name, priceRange) -> {
                binding.filterPriceNameCheckBox.setChecked(false);
                if (closeClick) {
                    return;
                }
                params.setPriceRange(priceRange);
                if (name.equals("全部")) {
                    binding.filterPriceName.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
                } else {
                    binding.filterPriceName.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0787f3));
                }
                skeletonScreen2.show();
                params.firstPage();
                params.setPriceRange(priceRange);
                getProducts(false);
            });
        });

        binding.ivDown.setOnClickListener(v -> CategoryPopup.showAllThreeCategory(requireContext(),
                binding.topLine, threeCategoryAdapter.getData(), (item, position) -> {
                    skeletonScreen2.show();
                    threeIndex = position;
                    updateThreeData();
                    long id = threeCategoryAdapter.getItem(position).getId();
                    params.setNavCategoryIds(id);
                    params.firstPage();
                    params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
                    params.setThirdFrontCateIds(String.valueOf(id));
                    getProducts(false);
                }));

        binding.btnReload.setOnClickListener(v -> refresh(binding.refreshLayout));

    }

    private void refreshDeliverImageText(int defaultDeliverCode, boolean selected) {
        switch (defaultDeliverCode) {
            case 1:
                if (selected) {
                    binding.filterDeliverTypeName.setImageResource(R.drawable.text_jisuda_selected);
                } else {
                    binding.filterDeliverTypeName.setImageResource(R.drawable.text_jisuda_unselected);
                }
                break;
            case 2:
                if (selected) {
                    binding.filterDeliverTypeName.setImageResource(R.drawable.text_zhunshida_selected);
                } else {
                    binding.filterDeliverTypeName.setImageResource(R.drawable.text_zhunshida_unselected);
                }
                break;
            case 3:
                if (selected) {
                    binding.filterDeliverTypeName.setImageResource(R.drawable.text_quanchengpei_selected);
                } else {
                    binding.filterDeliverTypeName.setImageResource(R.drawable.text_quanchengpei_unselected);
                }
                break;
        }
    }

    private void setPrimary() {
        binding.btnAll.setOnClickListener(v -> {
            // 显示全部一级分类
            List<CategoryEntity.CategoryList> data = primaryCategoryAdapter.getData();
            CategoryPopup.showAllPrimaryCategory(requireContext(), binding.llQuery, data, (item, position) -> {
                BuriedPointUtil.getInstance().cleanByPath(BuriedPointConstantPath.classification);
//                firstIndex = position;
//                updateFirstData();
//                params.setNavCategoryIds(item.getId());
//                params.firstPage();
//
//                binding.rvCategory.post(() -> mViewModel.getNextLevelCateList(CategoryFragment.this, item.getId()));

                skeletonScreen2.show();
                //获取分类刷新筛选标签
                setSelectTagNewStatue();
                //  刷新二级分类列表、三级分类列表 、 商品列表数据
                mViewModel.isNewProduct = 1;
                mViewModel.isHaveNext = 0;
                mViewModel.sequenceId = "";
                params.setSequenceId("");
                params.setField(null);
                firstIndex = position;
                updateFirstData();
                Long id = primaryCategoryAdapter.getItem(position).getId();
                params.setNavCategoryIds(id);
                params.firstPage();
                params.setFirstFrontCateIds(String.valueOf(id));
                secondIndex = 0;
                threeIndex = 0;
                secondaryCategoryAdapter.setNewData(null);
                threeCategoryAdapter.setNewData(null);
                mViewModel.getNextLevelCateList(CategoryFragment.this, id);

                new Handler().postDelayed(() -> linearLayoutManager.scrollToPosition(0), 500);

                BuriedPointUtil.getInstance().cleanByPath(BuriedPointConstantPath.classification);

                ParamExt paramExt = new ParamExt();
                paramExt.setComponent_id("category1");
                paramExt.setComponent_name("一级分类");
                paramExt.setCat_id_1(String.valueOf(id));
                paramExt.setCat_name_1(primaryCategoryAdapter.getItem(position).getName());

//                BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_tap, BuriedPointConstant.name_tap_category1, paramExt, getPath());
            });
        });

        primaryCategoryAdapter = new PrimaryCategoryAdapter(R.layout.item_primary_category);
        binding.rvCategory.setItemAnimator(null);
        rvFirstLayoutManager = new CenterLinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false);
        binding.rvCategory.setLayoutManager(rvFirstLayoutManager);
        binding.rvCategory.addItemDecoration(
                new VerticalDividerItemDecoration.Builder(getContext())
                        .color(Color.TRANSPARENT)
                        .size(getResources().getDimensionPixelSize(R.dimen.dp_2))
                        .showFirstDivider()
                        .showLastDivider()
                        .build()
        );

        binding.rvCategory.setAdapter(primaryCategoryAdapter);

        primaryCategoryAdapter.setOnItemClickListener((baseQuickAdapter, v, position) -> {
            BuriedPointUtil.getInstance().cleanByPath(BuriedPointConstantPath.classification);
            binding.refreshLayout.setEnableAutoLoadMore(false);
            binding.refreshLayout.setRefreshFooter(new CategoryRefreshFooter(getContext()));
            skeletonScreen2.show();
            //获取分类刷新筛选标签
            setSelectTagNewStatue();
            //  刷新二级分类列表、三级分类列表 、 商品列表数据
            mViewModel.isNewProduct = 1;
            mViewModel.isHaveNext = 0;
            mViewModel.sequenceId = "";
            params.setSequenceId("");
            params.setField(null);
            firstIndex = position;
            updateFirstData();
            Long id = primaryCategoryAdapter.getItem(position).getId();
            params.setNavCategoryIds(id);
            params.firstPage();
            params.setFirstFrontCateIds(String.valueOf(id));
            secondIndex = 0;
            threeIndex = 0;
            secondaryCategoryAdapter.setNewData(null);
            threeCategoryAdapter.setNewData(null);
            mViewModel.getNextLevelCateList(CategoryFragment.this, id);

            new Handler().postDelayed(() -> linearLayoutManager.scrollToPosition(0), 500);
//            ParamExt paramExt = new ParamExt();
//            paramExt.setComponent_id("category1");
//            paramExt.setComponent_name("一级分类");
//            paramExt.setCat_id_1(String.valueOf(id));
//            paramExt.setCat_name_1(primaryCategoryAdapter.getItem(position).getName());
//
//            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_tap, BuriedPointConstant.name_tap_category1, paramExt, getPath());
        });
    }

    private void setSecondary() {
        //binding.rvSecondaryCategory.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvSecondLayoutManager = new CenterLinearLayoutManager(requireContext());
        binding.rvSecondaryCategory.setLayoutManager(rvSecondLayoutManager);
        binding.rvSecondaryCategory.setItemAnimator(null);
        binding.rvSecondaryCategory.setAdapter(secondaryCategoryAdapter);
        secondaryCategoryAdapter.setOnItemClickListener((baseQuickAdapter, v, position) -> {
            binding.refreshLayout.setEnableAutoLoadMore(false);
            binding.refreshLayout.setRefreshFooter(new CategoryRefreshFooter(getContext()));
            skeletonScreen2.show();
            //获取分类刷新筛选标签
            setSelectTagNewStatue();
            mViewModel.isNewProduct = 1;
            mViewModel.isHaveNext = 0;
            mViewModel.sequenceId = "";
            params.setSequenceId("");
            secondIndex = position;
            updateSecondData();
            if (secondIndex == 0) {
                binding.lilaThree.setVisibility(View.GONE);
            } else {
                binding.lilaThree.setVisibility(View.VISIBLE);
            }
            List<SecondaryCategoryEntity> children = secondaryCategoryAdapter.getItem(position).getChildren();
            if (ObjectUtils.isEmpty(children)) {
                binding.lilaThree.setVisibility(View.GONE);
                threeCategoryAdapter.setNewData(null);
                long id = secondaryCategoryAdapter.getItem(position).getId();
                if (id == 0) {
                    Long firstid = primaryCategoryAdapter.getItem(firstIndex).getId();
                    params.setNavCategoryIds(firstid);
                    params.setFirstFrontCateIds(String.valueOf(firstid));
                    params.setSecondFrontCateIds("0");
                    List<String> thirdFrontCateIdList = getThirdFrontCateIdList();
                    params.setThirdFrontCateIdList(thirdFrontCateIdList);
                    threeIndex = 0;
                    params.setSearchRequestType(4);
                } else {
                    if (threeCategoryAdapter.getData() != null && threeCategoryAdapter.getData().size() > 0) {
                        params.setNavCategoryIds(threeCategoryAdapter.getItem(0).getId());
                        params.setSearchRequestType(5);
                    }
                }
                getProducts(false);

                BuriedPointUtil.getInstance().cleanByPath(BuriedPointConstantPath.classification);

//                ParamExt paramExt = new ParamExt();
//                paramExt.setComponent_id("category2");
//                paramExt.setComponent_name("二级分类");
//                paramExt.setCat_id_1(String.valueOf(primaryCategoryAdapter.getItem(position).getId()));
//                paramExt.setCat_name_1(primaryCategoryAdapter.getItem(position).getName());
//                paramExt.setCat_id_2(String.valueOf(id == 0 ? "recommendGoods" : id));
//                paramExt.setCat_name_2(secondaryCategoryAdapter.getItem(position).getName());
//
//                BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_tap, BuriedPointConstant.name_tap_category2, paramExt, getPath());
                return;
            }

            setThreeCategoryData(children);

            new Handler().postDelayed(() -> linearLayoutManager.scrollToPosition(0), 500);
            BuriedPointUtil.getInstance().cleanByPath(BuriedPointConstantPath.classification);


            ParamExt paramExt = new ParamExt();
            paramExt.setComponent_id("category2");
            paramExt.setComponent_name("二级分类");
            paramExt.setCat_id_1(String.valueOf(primaryCategoryAdapter.getItem(position).getId()));
            paramExt.setCat_name_1(primaryCategoryAdapter.getItem(position).getName());
            paramExt.setCat_id_2(String.valueOf(secondaryCategoryAdapter.getItem(position).getId() == 0 ? "recommendGoods" : secondaryCategoryAdapter.getItem(position).getId()));
            paramExt.setCat_name_2(secondaryCategoryAdapter.getItem(position).getName());

//            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_tap, BuriedPointConstant.name_tap_category2, paramExt, getPath());
        });
    }

    private void setThird() {
//        FlexboxLayoutManager flexboxLayoutManager = new FlexboxLayoutManager(requireContext());
//        flexboxLayoutManager.setFlexWrap(FlexWrap.WRAP);
//        flexboxLayoutManager.setFlexDirection(FlexDirection.ROW);
//        flexboxLayoutManager.setAlignItems(AlignItems.STRETCH);
//        flexboxLayoutManager.setJustifyContent(JustifyContent.FLEX_START);
//        binding.rvThreeCategory.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvThirdLayoutManager = new CenterLinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false);
        binding.rvThreeCategory.setLayoutManager(rvThirdLayoutManager);
        binding.rvThreeCategory.setItemAnimator(null);
        binding.rvThreeCategory.setAdapter(threeCategoryAdapter);
        threeCategoryAdapter.setOnItemClickListener((baseQuickAdapter, v, position) -> {
            binding.refreshLayout.setEnableAutoLoadMore(false);
            binding.refreshLayout.setRefreshFooter(new CategoryRefreshFooter(getContext()));
            skeletonScreen2.show();
            mViewModel.isNewProduct = 1;
            mViewModel.isHaveNext = 0;
            mViewModel.sequenceId = "";
            params.setSequenceId("");
            threeIndex = position;
            updateThreeData();
            long id = threeCategoryAdapter.getItem(position).getId();
            params.setNavCategoryIds(id);
            params.firstPage();
            params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
            params.setThirdFrontCateIds(String.valueOf(id));
            getProducts(false);


            new Handler().postDelayed(() -> linearLayoutManager.scrollToPosition(0), 500);
            BuriedPointUtil.getInstance().cleanByPath(BuriedPointConstantPath.classification);


//            ParamExt paramExt = new ParamExt();
//            paramExt.setComponent_id("category3");
//            paramExt.setComponent_name("三级分类");
//            paramExt.setCat_id_1(String.valueOf(primaryCategoryAdapter.getItem(position).getId()));
//            paramExt.setCat_name_1(primaryCategoryAdapter.getItem(position).getName());
//            paramExt.setCat_id_2(String.valueOf(secondaryCategoryAdapter.getItem(position).getId()));
//            paramExt.setCat_name_2(secondaryCategoryAdapter.getItem(position).getName());
//            paramExt.setCat_id_2(String.valueOf(id));
//            paramExt.setCat_name_3(threeCategoryAdapter.getItem(position).getName());
//
//            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_tap, BuriedPointConstant.name_tap_category3, paramExt, getPath());
        });
    }

    private void setProductList() {
        linearLayoutManager = new LinearLayoutManager(requireContext());
        binding.rvProduct.setLayoutManager(linearLayoutManager);
        binding.rvProduct.addItemDecoration(
                new HorizontalDividerItemDecoration.Builder(getContext())
                        .colorResId(R.color.color_e3e5e6)
                        .sizeResId(R.dimen.dp_1_half)
                        .showLastDivider()
                        .build()
        );
        binding.rvProduct.setItemAnimator(null);
        //productAdapter.setEmptyView(R.layout.view_empty_list, binding.rvProduct);
        //productAdapter.getEmptyView().findViewById(R.id.noDataLayout).setVisibility(View.VISIBLE);
        //productAdapter.getEmptyView().findViewById(R.id.empty_hint_tv2).setVisibility(View.GONE);

        productAdapter.bindToRecyclerView(binding.rvProduct);

        productAdapter.setOnAddShoppingListener((item, position)
                -> AccountHelper.getInstance().doLoginIfNeed(CategoryFragment.this, currentFragment -> {
            if (showBack) {
                AddCartReq.GoodsReq req = new AddCartReq.GoodsReq(0, 1, item.mpId.toString());
                AddCartReq params = AddCartReq.getParams();
                params.detail = req;
                // 加购物车动画
                ViewGroup rootView = (ViewGroup) getRootView();
                AddToCartAnimator addToCartAnimator = new AddToCartAnimator(getContext(), rootView, binding.tvCartBadge);
                addToCartAnimator.startAnimation(
                        Objects.requireNonNull(productAdapter.getViewByPosition(position, R.id.btn_add)),
                        R.mipmap.ic_add,
                        () -> detailsViewModel.addCart(CategoryFragment.this, params),
                        AddToCartAnimator.TYPE_IMPROVE
                );
                mViewModel.updateCartCount();
            } else {
                ViewGroup rootView = (ViewGroup) getParentFragment().getView().getRootView();
                TabLayout tabLayout = rootView.findViewById(R.id.ly_main_tabs);
                View cartIcon = tabLayout.getMsgView(3);

                AddToCartAnimator addToCartAnimator = new AddToCartAnimator(getContext(), rootView, cartIcon);
                addToCartAnimator.startAnimation(
                        Objects.requireNonNull(productAdapter.getViewByPosition(position, R.id.btn_add)),
                        R.drawable.icon_add_cart, () -> {
                            AddCartReq.GoodsReq req = new AddCartReq.GoodsReq((item.hermesType != null && item.hermesType == 1400)
                                    ? 8 : 0, 1, item.mpId.toString()
                            );
                            AddCartReq params = AddCartReq.getParams();
                            params.detail = req;
                            detailsViewModel.addCart(CategoryFragment.this, params);
                        },
                        AddToCartAnimator.TYPE_CATEGORY
                );
            }
            CategoryEntity.CategoryList primaryBean = primaryCategoryAdapter.getData().get(firstIndex);
            SecondaryCategoryEntity secondaryBean = secondaryCategoryAdapter.getData().get(secondIndex);
            SecondaryCategoryEntity threeBean;
            if (threeIndex >= 0 && threeCategoryAdapter.getData() != null && threeCategoryAdapter.getData().size() > 0) {
                threeBean = threeCategoryAdapter.getData().get(threeIndex);
            } else {
                threeBean = new SecondaryCategoryEntity();
            }
            RecommendService recommendService = new RecommendService();
            if (item.recommendService != null) {
                recommendService.setTrace_id(item.recommendService.traceId);
                recommendService.setAlg_id(item.recommendService.algId);
                recommendService.setRequest_id(item.recommendService.requestId);
            }

            ParamExt data = new ParamExt("categoryGoods", "分类页商品", showBack ? "element" : "categoryTab", item.code, item.mpName, String.valueOf(position + 1), item.deliveryType, item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "", item.spuId, item.spuName, item.strikeThroughPrice, (item.hermesPrice != null && item.hermesPrice > 0) ? item.hermesPrice : item.salePriceWithTax, getSortType(), recommendService, String.valueOf(primaryBean.getId()), primaryBean.getName(), String.valueOf(secondaryBean.getId() == 0 ? "recommendGoods" : secondaryBean.getId()), secondaryBean.getName(), threeBean.getId() == 0 ? null : String.valueOf(threeBean.getId()), threeBean.getName());

            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_add_to_cart, BuriedPointConstant.name_add_to_cart, data, getPath());

        }));

        productAdapter.setOnItemClickListener((baseQuickAdapter, v, position) -> {
            isPositionerSuccess = true;

            CategoryProductEntity item = (CategoryProductEntity) baseQuickAdapter.getItem(position);
            CategoryEntity.CategoryList primaryBean = primaryCategoryAdapter.getData().get(firstIndex);
            SecondaryCategoryEntity secondaryBean = secondaryCategoryAdapter.getData().get(secondIndex);
            SecondaryCategoryEntity threeBean;
            if (threeIndex >= 0 && threeCategoryAdapter.getData() != null && threeCategoryAdapter.getData().size() > 0) {
                threeBean = threeCategoryAdapter.getData().get(threeIndex);
            } else {
                threeBean = new SecondaryCategoryEntity();
            }
            RecommendService recommendService = new RecommendService();
            if (item.recommendService != null) {
                recommendService.setAlg_id(item.recommendService.algId);
                recommendService.setRequest_id(item.recommendService.requestId);
                recommendService.setTrace_id(item.recommendService.traceId);
            }
            ParamExt data = new ParamExt("categoryGoods", "分类页商品", showBack ? "element" : "categoryTab", item.code, item.mpName, String.valueOf(position + 1), item.deliveryType, item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "", item.spuId, item.spuName, item.strikeThroughPrice, (item.hermesPrice != null && item.hermesPrice > 0) ? item.hermesPrice : item.salePriceWithTax, getSortType(), recommendService, String.valueOf(primaryBean.getId()), primaryBean.getName(), String.valueOf(secondaryBean.getId() == 0 ? "recommendGoods" : secondaryBean.getId()), secondaryBean.getName(), threeBean.getId() == 0 ? null : String.valueOf(threeBean.getId()), threeBean.getName());

            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_trigger_sku_component, BuriedPointConstant.name_tap_sku_card, data, getPath());

            // 进入商品详情
            ((SupportFragment) getParentFragment()).start(GoodsDetailFragment.newInstance(String.valueOf(item.mpId)));
        });

        binding.refreshLayout.setOnRefreshLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                if (mViewModel.isHaveNext == 1) {
                    binding.refreshLayout.setEnableAutoLoadMore(true);
                    binding.refreshLayout.setRefreshFooter(new CategoryRefreshNextFooter(getContext()));
                    mViewModel.isNewProduct = 0;

                    params.nextPage();

                    if (secondIndex == 0) {
                        long id = primaryCategoryAdapter.getItem(firstIndex).getId();
                        params.setNavCategoryIds(id);
                        params.setSearchRequestType(4);
                        params.setFirstFrontCateIds(String.valueOf(id));
//                        params.setSecondFrontCateIds("0");
//                        params.setThirdFrontCateIds("0");
                        params.setSequenceId(mViewModel.sequenceId);
                    } else {
                        if (threeCategoryAdapter.getData() != null && threeCategoryAdapter.getData().size() > 0) {
                            long id = threeCategoryAdapter.getItem(threeIndex).getId();
                            params.setNavCategoryIds(id);
                            params.setSearchRequestType(5);
                            params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                            params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
                            params.setThirdFrontCateIds(String.valueOf(id));
                            params.setSequenceId(mViewModel.sequenceId);
                        }
                    }
                    getProducts(false);
                    return;
                }
                skeletonScreen2.show();
                new Handler().postDelayed(() -> linearLayoutManager.scrollToPosition(0), 500);
                BuriedPointUtil.getInstance().cleanByPath(BuriedPointConstantPath.classification);
                binding.refreshLayout.setEnableAutoLoadMore(false);
                binding.refreshLayout.setRefreshFooter(new CategoryRefreshFooter(getContext()));
                params.setSequenceId("");
                params.firstPage();
                mViewModel.isNewProduct = 1;
                //获取分类刷新筛选标签
                setSelectTagNewStatue();
                // 和下拉刷新相反，加载下一分类
                // 有三级分类的情况
                if (threeCategoryAdapter.getData() != null && threeCategoryAdapter.getData().size() > 0) {
                    if (threeIndex < threeCategoryAdapter.getData().size() - 1) {
                        threeIndex += 1;

                        updateThreeData();
                        long id = threeCategoryAdapter.getItem(threeIndex).getId();
                        params.setNavCategoryIds(id);
                        params.setSearchRequestType(5);
                        params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                        params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
                        params.setThirdFrontCateIds(String.valueOf(id));
                        getProducts(false);

                        new Handler().postDelayed(() -> linearLayoutManager.scrollToPosition(0), 500);
                        return;
                    }

                    if (secondIndex < secondaryCategoryAdapter.getData().size() - 1) {
                        secondIndex += 1;
                        updateSecondData();
                        threeCategoryAdapter.setNewData(secondaryCategoryAdapter.getItem(secondIndex).getChildren());

                        if (secondIndex == 0) {
                            threeIndex = -1;
                            long id = primaryCategoryAdapter.getItem(firstIndex).getId();
                            List<String> thirdFrontCateIdList = getThirdFrontCateIdList();
                            params.setThirdFrontCateIdList(thirdFrontCateIdList);
                            params.setNavCategoryIds(id);
                            params.setSearchRequestType(4);
                            params.setFirstFrontCateIds(String.valueOf(id));
                            params.setSecondFrontCateIds("");
                            binding.lilaThree.setVisibility(View.GONE);
                        } else {
                            threeIndex = 0;
                            updateThreeData();
                            if (threeCategoryAdapter.getData() != null && threeCategoryAdapter.getData().size() > 0) {
                                binding.lilaThree.setVisibility(View.VISIBLE);
                                long id = threeCategoryAdapter.getItem(threeIndex).getId();
                                params.setNavCategoryIds(id);
                                params.setSearchRequestType(5);
                                params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                                params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
                                params.setThirdFrontCateIds(String.valueOf(id));
                            } else {
                                binding.lilaThree.setVisibility(View.GONE);
                                params.setNavCategoryIds(0);
                                params.setSearchRequestType(5);
                                params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                                params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
                                params.setThirdFrontCateIds("0");
                            }
                        }
                        getProducts(false);
                        return;
                    }
                    if (firstIndex < primaryCategoryAdapter.getData().size() - 1) {
                        firstIndex += 1;
                        updateFirstData();
                        params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                        mViewModel.getNextLevelCateList(CategoryFragment.this, primaryCategoryAdapter.getItem(firstIndex).getId());
                        return;
                    } else {
                        binding.refreshLayout.finishLoadMore();
                        return;
                    }
                } else {
                    binding.lilaThree.setVisibility(View.GONE);
                }
                //没有三级分类 有二级分类
//                threeIndex = -1;
                if (secondaryCategoryAdapter.getData() != null && secondaryCategoryAdapter.getData().size() > 0) {
                    if (secondIndex < secondaryCategoryAdapter.getData().size() - 1) {
                        secondIndex += 1;
                        updateSecondData();
                        threeCategoryAdapter.setNewData(secondaryCategoryAdapter.getItem(secondIndex).getChildren());
                        if (threeCategoryAdapter.getData() != null && threeCategoryAdapter.getData().size() > 0) {
                            binding.lilaThree.setVisibility(View.VISIBLE);
                            threeIndex = 0;
                            updateThreeData();
                            params.setNavCategoryIds(threeCategoryAdapter.getData().get(threeIndex).getId());
                            params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                            params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
                            params.setThirdFrontCateIds(String.valueOf(threeCategoryAdapter.getData().get(threeIndex).getId()));
                            params.firstPage();
                            params.setSearchRequestType(5);
                            getProducts(false);
                            return;
                        } else {
                            binding.lilaThree.setVisibility(View.GONE);
                            params.setNavCategoryIds(0);
                            params.setSearchRequestType(5);
                            params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                            params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
                            params.setThirdFrontCateIds("0");
                            binding.lilaThree.setVisibility(View.GONE);
                        }
                        threeIndex = -1;
                        getProducts(false);
                        return;
                    }

                    if (firstIndex < primaryCategoryAdapter.getData().size() - 1) {
                        firstIndex += 1;
                        updateFirstData();
                        params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                        mViewModel.getNextLevelCateList(CategoryFragment.this, primaryCategoryAdapter.getItem(firstIndex).getId());
                        return;
                    } else {

                        binding.refreshLayout.finishRefresh();
                        binding.refreshLayout.finishLoadMore();
                        return;
                    }
                }
                // 没有三级分类和二级分类

                threeIndex = -1;
                secondIndex = -1;
                if (firstIndex < primaryCategoryAdapter.getData().size() - 1) {
                    binding.lilaThree.setVisibility(View.GONE);
                    firstIndex += 1;
                    updateFirstData();
                    params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));

                    mViewModel.getNextLevelCateList(CategoryFragment.this, primaryCategoryAdapter.getItem(firstIndex).getId());
                    return;
                }

                refreshLayout.finishLoadMore();
                showToast("没有更多数据了");
            }

            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                refresh(refreshLayout);
            }
        });

        binding.rvProduct.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    getVisiblePosition();
                    // 当RecyclerView滑动停止时，重新加载图片
//                    Glide.with(getContext()).resumeRequests();
                } else {
//                    int totalItemCount = linearLayoutManager.getItemCount();
//                    int lastVisibleItem = linearLayoutManager.findLastVisibleItemPosition();
//
//                    // 判断是否滑动到了20%的位置
//                    if (lastVisibleItem >= totalItemCount - 5) {
//                        // 加载下一页的数据
//                        if (mViewModel.isHaveNext == 1) {
//                            binding.refreshLayout.setRefreshFooter(new CategoryRefreshNextFooter(getContext()));
//                            mViewModel.isNewProduct = 0;
//                            params.nextPage();
//                            if (secondIndex == 0) {
//                                long id = primaryCategoryAdapter.getItem(firstIndex).getId();
//                                params.setNavCategoryIds(id);
//                                params.setSearchRequestType(4);
//                                params.setFirstFrontCateIds(String.valueOf(id));
////                        params.setSecondFrontCateIds("0");
////                        params.setThirdFrontCateIds("0");
//                                params.setSequenceId(mViewModel.sequenceId);
//                            } else {
//                                if (threeCategoryAdapter.getData() != null && threeCategoryAdapter.getData().size() > 0) {
//                                    long id = threeCategoryAdapter.getItem(threeIndex).getId();
//                                    params.setNavCategoryIds(id);
//                                    params.setSearchRequestType(5);
//                                    params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
//                                    params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
//                                    params.setThirdFrontCateIds(String.valueOf(id));
//                                    params.setSequenceId(mViewModel.sequenceId);
//                                }
//                            }
//                            getProducts();
//                            return;
//                        }
//                    }

                    // 当RecyclerView正在滑动时，暂停加载图片
//                    Glide.with(getContext()).pauseRequests();
                }
            }
        });
    }

    private void getVisiblePosition() {

        int firstVisibleItemPosition = linearLayoutManager.findFirstVisibleItemPosition();
        int lastVisibleItemPosition = linearLayoutManager.findLastVisibleItemPosition();
        Log.e("addOnScrollListener", "firstVisibleItemPosition=" + firstVisibleItemPosition + " &lastVisibleItemPosition=" + lastVisibleItemPosition);
        if (firstVisibleItemPosition > -1 && firstVisibleItemPosition < lastVisibleItemPosition && lastVisibleItemPosition < productAdapter.getItemCount()) {
            CategoryEntity.CategoryList primaryBean;
            if (firstIndex >= 0 && primaryCategoryAdapter.getData() != null && primaryCategoryAdapter.getData().size() > 0) {
                primaryBean = primaryCategoryAdapter.getData().get(firstIndex);
            } else {
                primaryBean = new CategoryEntity.CategoryList();
            }
            SecondaryCategoryEntity secondaryBean;
            if (secondIndex >= 0 && secondaryCategoryAdapter.getData() != null && secondaryCategoryAdapter.getData().size() > 0) {
                secondaryBean = secondaryCategoryAdapter.getData().get(secondIndex);
            } else {
                secondaryBean = new SecondaryCategoryEntity();
            }
            SecondaryCategoryEntity threeBean;
            if (threeIndex >= 0 && threeCategoryAdapter.getData() != null && threeCategoryAdapter.getData().size() > 0) {
                threeBean = threeCategoryAdapter.getData().get(threeIndex);
            } else {
                threeBean = new SecondaryCategoryEntity();
            }
            for (int position = firstVisibleItemPosition; position < lastVisibleItemPosition; position++) {
                CategoryProductEntity item = productAdapter.getItem(position);
                RecommendService recommendService = new RecommendService();
                if (item.recommendService != null) {
                    recommendService.setAlg_id(item.recommendService.algId);
                    recommendService.setRequest_id(item.recommendService.requestId);
                    recommendService.setTrace_id(item.recommendService.traceId);
                }
                ParamExt data = new ParamExt("categoryGoods", "分类页商品", showBack ? "element" : "categoryTab", item.code, item.mpName, String.valueOf(position + 1), item.deliveryType, item.deliveryTags != null && item.deliveryTags.size() > 0 ? item.deliveryTags.get(0) : "", item.spuId, item.spuName, item.strikeThroughPrice, (item.hermesPrice != null && item.hermesPrice > 0) ? item.hermesPrice : item.salePriceWithTax, getSortType(), recommendService, String.valueOf(primaryBean.getId()), primaryBean.getName(), String.valueOf(secondaryBean.getId() == 0 ? "recommendGoods" : secondaryBean.getId()), secondaryBean.getName(), threeBean.getId() == 0 ? null : String.valueOf(threeBean.getId()), threeBean.getName());

                BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_expose_sku_component, BuriedPointConstant.name_view_sku_card, data, getPath());
            }
        }
    }

    private void refresh(@NonNull RefreshLayout refreshLayout) {
        mViewModel.isNewProduct = 1;
        mViewModel.isHaveNext = 0;
        skeletonScreen2.show();
        // 下拉刷新时，加载前一个三级分类数据，如果没有三级分类或者三级分类已加载完，
        // 就加载二级分类前一个类的数据（此时三级分类默认加载第一个）
        //如果二级分类加载完就加载一级分类前一个分类的数据
        mViewModel.sequenceId = "";
        params.setSequenceId("");
        BuriedPointUtil.getInstance().cleanByPath(BuriedPointConstantPath.classification);
        if (!threeCategoryAdapter.getData().isEmpty()) {  //第三级有数据的情况
            if (threeIndex > 0) {
                refreshThird();
                return;
            }
            //获取分类刷新筛选标签
            setSelectTagNewStatue();
            if (secondIndex > 0) {
                refreshSecondary();
                return;
            }

            threeIndex = -1;
            secondIndex = -1;
            if (firstIndex > 0) {
                firstIndex -= 1;
                updateFirstData();
                params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                mViewModel.getNextLevelCateList(CategoryFragment.this, primaryCategoryAdapter.getItem(firstIndex).getId());

            } else {
                refreshLayout.finishRefresh();
                return;
            }
        }

        threeIndex = -1;
        //获取分类刷新筛选标签
        setSelectTagNewStatue();
        //没三级分类 有二级分类
        if (!secondaryCategoryAdapter.getData().isEmpty()) {
            if (secondIndex > 0) {
                secondIndex -= 1;
                updateSecondData();
                params.firstPage();
                threeCategoryAdapter.setNewData(secondaryCategoryAdapter.getItem(secondIndex).getChildren());
                if (!threeCategoryAdapter.getData().isEmpty()) {
                    binding.lilaThree.setVisibility(View.VISIBLE);
                    threeIndex = threeCategoryAdapter.getData().size() - 1;
                    updateThreeData();
                    long id = threeCategoryAdapter.getItem(threeIndex).getId();
                    params.setNavCategoryIds(id);
                    params.setSearchRequestType(5);
                    params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                    params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
                    params.setThirdFrontCateIds(String.valueOf(id));
                } else {
                    binding.lilaThree.setVisibility(View.GONE);
                    params.setNavCategoryIds(primaryCategoryAdapter.getItem(firstIndex).getId());
                    params.setSearchRequestType(4);
                    params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                    params.setThirdFrontCateIds("");
                }

                getProducts(false);
                return;
            }
            if (firstIndex > 0) {
                firstIndex -= 1;
                updateFirstData();
                params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
                mViewModel.getNextLevelCateList(CategoryFragment.this, primaryCategoryAdapter.getItem(firstIndex).getId());
            } else {
                //TODO
                refreshLayout.finishRefresh();
            }
            return;
        }

        threeIndex = -1;
        secondIndex = -1;
        if (firstIndex > 0) {
            firstIndex -= 1;
            updateFirstData();
            params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
            mViewModel.getNextLevelCateList(CategoryFragment.this, primaryCategoryAdapter.getItem(firstIndex).getId());
            return;
        }
        showToast("已是最新数据");
        refreshLayout.finishRefresh();
    }

    private void refreshThird() {
        threeIndex -= 1;
        updateThreeData();
        long id = threeCategoryAdapter.getItem(threeIndex).getId();
        params.setNavCategoryIds(id);
        params.setSearchRequestType(5);
        params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
        params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
        params.setThirdFrontCateIds(String.valueOf(id));
        getProducts(false);
    }

    private void refreshSecondary() {
        secondIndex -= 1;
        updateSecondData();
        if (secondIndex == 0) {
            threeCategoryAdapter.setNewData(null);
            params.firstPage();
            threeIndex = 0;
            params.setSearchRequestType(4);
            //获取分类刷新筛选标签
            setSelectTagNewStatue();
            //  刷新二级分类列表、三级分类列表 、 商品列表数据
            Long id = primaryCategoryAdapter.getItem(firstIndex).getId();
            params.setNavCategoryIds(id);
            params.setFirstFrontCateIds(String.valueOf(id));
            params.setSecondFrontCateIds("0");
            binding.lilaThree.setVisibility(View.GONE);
            List<String> thirdFrontCateIdList = getThirdFrontCateIdList();
            params.setThirdFrontCateIdList(thirdFrontCateIdList);

        } else {
            threeCategoryAdapter.setNewData(secondaryCategoryAdapter.getItem(secondIndex).getChildren());
            threeIndex = threeCategoryAdapter.getData().size() - 1;
            updateThreeData();

            long id = threeCategoryAdapter.getItem(threeIndex).getId();
            params.setNavCategoryIds(id);
            params.setSearchRequestType(5);
            params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
            params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
            params.setThirdFrontCateIds(String.valueOf(id));
//        } else {
//            threeIndex = -1;
//            threeCategoryAdapter.setNewData(secondaryCategoryAdapter.getItem(secondIndex).getChildren());
//            params.setThirdFrontCateIdList(getThirdFrontCateIdList());
//            params.setNavCategoryIds(primaryCategoryAdapter.getItem(firstIndex).getId());
//            params.setSearchRequestType(4);
//            params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
//            params.setThirdFrontCateIds("");
//            params.setSecondFrontCateIds("");
//            binding.lilaThree.setVisibility(View.GONE);
        }
        getProducts(false);
    }

    @NonNull
    private List<String> getThirdFrontCateIdList() {
        List<SecondaryCategoryEntity> secondaryCategoryAdapterData = secondaryCategoryAdapter.getData();

        if (secondaryCategoryAdapterData.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> thirdFrontCateIdList = new ArrayList<>();
        for (SecondaryCategoryEntity secondaryCategoryEntity : secondaryCategoryAdapterData) {
            List<SecondaryCategoryEntity> secondaryCategoryEntityChildren = secondaryCategoryEntity.getChildren();

            if (secondaryCategoryEntityChildren != null && !secondaryCategoryEntityChildren.isEmpty()) {
                for (SecondaryCategoryEntity secondCategoryChild : secondaryCategoryEntityChildren) {
                    thirdFrontCateIdList.add(String.valueOf(secondCategoryChild.getId()));
                }

            } else {
                if (secondaryCategoryEntity.getId() != 0) {
                    thirdFrontCateIdList.add(String.valueOf(secondaryCategoryEntity.getId()));
                }
            }
        }

        return thirdFrontCateIdList;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        isOnSupportVisible = true;
        ImmersionBar.with(this)
                .titleBar(R.id.ll_top)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_2Effffff)
                .init();

        if (isPositionerSuccess) {
            isPositionerSuccess = false;
        } else {
            if (showBack) {
                mViewModel.getCateList(this);
                searchViewModel.getFilter(CategoryFragment.this);
            }
            if (AccountHelper.getInstance().isLogin()) {
                mViewModel.updateCartCount();
            }
        }

        ParamExt paramExt = new ParamExt();
        paramExt.setFrom(showBack ? "element" : "categoryTab");//用户点击底部tab进入分类页：categoryTab，从资源位进入分类页：element
        BuriedPointUtil.getInstance().addPageViewPoint(false, getPath(), paramExt);
    }

    public Path getPath() {
        Path path = super.getPath();
        path.pageUrl = getClass().getName();
        path.path = BuriedPointConstantPath.classification;
        path.pageId = "";
        path.pageName = "分类页";
        return path;
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        isOnSupportVisible = false;
        ParamExt paramExt = new ParamExt();
        paramExt.setFrom(showBack ? "element" : "categoryTab");//用户点击底部tab进入分类页：categoryTab，从资源位进入分类页：element
        BuriedPointUtil.getInstance().addPageLeavePoint(getPath(), paramExt);
    }

    private void getProducts(boolean isShowLoading) {
        if (isShowLoading) {
            showLoading();
        }
        mViewModel.getProducts(CategoryFragment.this, params);
    }

    /**
     * 重置筛选相关view的状态
     */
    private void setSelectTagNewStatue() {

        params.setDeliveryCode(0);

        binding.sortSaleNumName.setText("综合");
        binding.sortSaleNumName.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));


        binding.filterPriceName.setText("筛选");
        binding.filterPriceName.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_5c6163));
        binding.sortSaleNumNameCheckBox.setChecked(false);
        binding.filterPriceNameCheckBox.setChecked(false);
        int defaultDeliverCode;
        if (searchViewModel.defaultDelivery.getValue() == null) {
            defaultDeliverCode = 1;
        } else {
            Integer code = searchViewModel.defaultDelivery.getValue().deliveryCode;
            defaultDeliverCode = code == null ? 0 : code;
        }
        refreshDeliverImageText(defaultDeliverCode, false);
        params.setPriceRange("0,");
        params.setField(null);
        params.setSortBy(null);
        params.firstPage();
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        mViewModel = new ViewModelProvider(this).get(CategoryViewModel.class);
        searchViewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        detailsViewModel = new ViewModelProvider(this).get(GoodsDetailsViewModel.class);

        searchViewModel.defaultDelivery.observe(getViewLifecycleOwner(), data -> {
            Integer deliveryCode = data.deliveryCode;
            if (deliveryCode != null) {
                refreshDeliverImageText(deliveryCode, false);
            }
        });

        mViewModel.categoryData.observe(getViewLifecycleOwner(), data -> {
            List<CategoryEntity.CategoryList> list = data.getCategoryList();
            if (list != null && list.size() > 0) {
                binding.relaView.removeView(getEmptyView());
                binding.refreshLayout.setEnableLoadMore(true);
                Long id = 0L;
                if (!StringUtil.isEmpty(categoryCode)) {
                    for (int i = 0; i < list.size(); i++) {
                        if (categoryCode.equals(list.get(i).getCategoryCode())) {
                            firstIndex = i;
                            id = list.get(i).getId();
                            break;
                        }
                    }
                    if (id != 0L) {
                        params.setFirstFrontCateIds(String.valueOf(id));
                        mViewModel.getNextLevelCateList(CategoryFragment.this, id);
                    } else {
//                        showToast("没有该分类");
                        id = list.get(0).getId();
                        params.setFirstFrontCateIds(String.valueOf(id));
                        mViewModel.getNextLevelCateList(CategoryFragment.this, id);
                    }
                } else {
                    firstIndex = 0;
                    params.setFirstFrontCateIds(String.valueOf(list.get(firstIndex).getId()));
                    mViewModel.getNextLevelCateList(CategoryFragment.this, list.get(firstIndex).getId());
                }
                primaryCategoryAdapter.setNewData(list);
                updateFirstData();
            } else {
                binding.relaView.removeView(getEmptyView());
                binding.relaView.addView(getEmptyView());
                primaryCategoryAdapter.setNewData(null);
                secondaryCategoryAdapter.setNewData(null);
                threeCategoryAdapter.setNewData(null);
                productAdapter.setNewData(null);
                productAdapter.setEmptyView(R.layout.view_empty_list, binding.rvProduct);
                productAdapter.getEmptyView().findViewById(R.id.noDataLayout).setVisibility(View.VISIBLE);
            }

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (skeletonScreen != null) {
                        skeletonScreen.hide();
                    }
                }
            }, 500);
        });

        detailsViewModel.addCartGoods.observe(getViewLifecycleOwner(), result -> {
            if (result.first) {
                if (result.second == null) {
                    return;
                }

                List<CategoryProductEntity> itemList = productAdapter.getData();
                for (int i = 0, len = itemList.size(); i < len; i++) {
                    CategoryProductEntity entity = itemList.get(i);
                    if (entity.mpId == null) {
                        continue;
                    }
                    if (entity.mpId == Long.parseLong(result.second.storeMpId)) {
                        if (entity.quantityInCart == null) {
                            entity.quantityInCart = result.second.num;
                            entity.showAddAnimation = true;
                        } else {
                            entity.quantityInCart += result.second.num;
                        }
                        productAdapter.notifyItemChanged(i);
                        break;
                    }
                }

                EventBus.getDefault().post(new CartNumberEvent());
            } else {
                showToast("添加商品失败！");
            }
        });

        mViewModel.secondaryCategory.observe(getViewLifecycleOwner(), data -> {
            if (data == null || ObjectUtils.isEmpty(data.getChildren())) {
                secondaryCategoryAdapter.setNewData(new ArrayList<>());
                threeCategoryAdapter.setNewData(new ArrayList<>());
                getProducts(false);
                return;
            }

            Iterator iterator = data.getChildren().iterator();
            while (iterator.hasNext()) {
                SecondaryCategoryEntity children = (SecondaryCategoryEntity) iterator.next();
                if (children != null) {
                    if (children.getId() != 0 && (children.getChildren() == null || children.getChildren().size() == 0)) {
                        iterator.remove();
                    }
                }
            }

            secondIndex = 0;

            secondaryCategoryAdapter.setNewData(data.getChildren());
            params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));

            if (secondIndex == 0) {
                binding.lilaThree.setVisibility(View.GONE);
                List<String> thirdFrontCateIdList = new ArrayList<>();
                if (data.getChildren() != null && data.getChildren().size() > 0) {
                    for (SecondaryCategoryEntity item : data.getChildren()) {
                        if (item.getChildren() != null && item.getChildren().size() > 0) {
                            for (SecondaryCategoryEntity item1 : item.getChildren()) {
                                thirdFrontCateIdList.add(item1.getId() + "");
                            }
                        } else {
                            if (item.getId() != 0) {
                                thirdFrontCateIdList.add(item.getId() + "");
                            } else {
                                threeCategoryAdapter.setNewData(null);
                            }
                        }
                    }
                }
                params.setThirdFrontCateIdList(thirdFrontCateIdList);
                params.setField(null);
                params.setNavCategoryIds(primaryCategoryAdapter.getItem(firstIndex).getId());
                getProducts(false);
            } else {
                binding.lilaThree.setVisibility(View.VISIBLE);
            }
        });

        mViewModel.categoryProduct.observe(getViewLifecycleOwner(), data -> {
            if (mViewModel.isHaveNext == 1) {
                binding.refreshLayout.setEnableAutoLoadMore(true);
                binding.refreshLayout.setRefreshFooter(new CategoryRefreshNextFooter(getContext()));
            } else {
                binding.refreshLayout.setEnableAutoLoadMore(false);
                binding.refreshLayout.setRefreshFooter(new CategoryRefreshFooter(getContext()));
            }
            if (data == null || data.isEmpty()) {
                productAdapter.setNewData(null);
                productAdapter.notifyDataSetChanged();
                binding.refreshLayout.finishRefresh();
                binding.refreshLayout.finishLoadMore();
                productAdapter.setEmptyView(R.layout.view_empty_list, binding.rvProduct);
                productAdapter.getEmptyView().findViewById(R.id.noDataLayout).setVisibility(View.VISIBLE);
            } else {
                productAdapter.setNewData(data);
                binding.llDefault.setVisibility(View.GONE);
            }
            if (isOnSupportVisible) {
                getVisiblePosition();
            }
//            new Handler().postDelayed(new Runnable() {
//                @Override
//                public void run() {
            if (skeletonScreen2 != null) {
                skeletonScreen2.hide();
            }
//                }
//            }, 500);
        });

        mViewModel.refreshOrLoadMore.observe(getViewLifecycleOwner(), aBoolean -> {
            if (aBoolean) {
                binding.refreshLayout.finishRefresh();
                binding.refreshLayout.finishLoadMore();
            }
        });
        mViewModel.cartGoodsCount.observe(getViewLifecycleOwner(), map -> {
            if (productAdapter != null && productAdapter.getData() != null && productAdapter.getData().size() > 0) {
                for (int i = 0; i < productAdapter.getData().size(); i++) {
                    CategoryProductEntity entity = productAdapter.getData().get(i);
                    String key = String.valueOf(entity.mpId);
                    if (map.containsKey(key)) {
                        if (map.get(key) != null) {
                            if (map.get(key).intValue() != entity.quantityInCart) {
                                entity.quantityInCart = map.get(key).intValue();
                                productAdapter.notifyItemChanged(i);
                            }
                        }
                    }
                }
            }
        });

        detailsViewModel = new ViewModelProvider(this).get(GoodsDetailsViewModel.class);

        detailsViewModel.addCartSuccess.observe(getViewLifecycleOwner(), success -> {
            if (success) {
//                showToast("已加入购物车");
                detailsViewModel.getCartCount(CategoryFragment.this);
            } else {
                showToast("操作失败，请再次尝试");
            }
        });
        detailsViewModel.cartCount.observe(getViewLifecycleOwner(), count -> {
            if (count > 0) {
                binding.tvCartBadge.setVisibility(View.VISIBLE);
                if (count < 100) {
                    binding.tvCartBadge.setText(String.valueOf(count));
                } else {
                    binding.tvCartBadge.setText("99+");
                }
                return;
            }
            binding.tvCartBadge.setVisibility(View.GONE);
        });
        if (AccountHelper.getInstance().isLogin() && showBack) {
            detailsViewModel.getCartCount(CategoryFragment.this);
        }
    }

    private void setThreeCategoryData(List<SecondaryCategoryEntity> data) {
        if (!ObjectUtils.isEmpty(data)) {
            for (int i = 0; i < data.size(); i++) {
                data.get(i).setSelected(i == 0);
            }
            threeIndex = 0;
            params.setNavCategoryIds(data.get(threeIndex).getId());
            params.setFirstFrontCateIds(String.valueOf(primaryCategoryAdapter.getItem(firstIndex).getId()));
            params.setSecondFrontCateIds(String.valueOf(secondaryCategoryAdapter.getItem(secondIndex).getId()));
            params.setThirdFrontCateIds(String.valueOf(data.get(threeIndex).getId()));
            params.firstPage();
            params.setSearchRequestType(5);
            getProducts(false);
        }
        threeCategoryAdapter.setNewData(data);
        updateThreeData();
    }

    private void updateFirstData() {
        for (int i = 0; i < primaryCategoryAdapter.getData().size(); i++) {
            primaryCategoryAdapter.getData().get(i).setChecked(i == firstIndex);
        }
        primaryCategoryAdapter.notifyDataSetChanged();
        new Handler().postDelayed(() -> rvFirstLayoutManager.smoothScrollToPosition(binding.rvCategory, new RecyclerView.State(), firstIndex), 500);
    }

    private void updateSecondData() {
        for (int i = 0; i < secondaryCategoryAdapter.getData().size(); i++) {
            secondaryCategoryAdapter.getData().get(i).setSelected(i == secondIndex);
        }
        secondaryCategoryAdapter.notifyDataSetChanged();
        new Handler().postDelayed(() -> rvSecondLayoutManager.smoothScrollToPosition(binding.rvSecondaryCategory, new RecyclerView.State(), secondIndex), 500);
    }

    private void updateThreeData() {
        for (int i = 0; i < threeCategoryAdapter.getData().size(); i++) {
            threeCategoryAdapter.getData().get(i).setSelected(i == threeIndex);
        }
        threeCategoryAdapter.notifyDataSetChanged();
        new Handler().postDelayed(() -> rvThirdLayoutManager.smoothScrollToPosition(binding.rvThreeCategory, new RecyclerView.State(), threeIndex), 500);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void categoryBack(UserInfoSavedEvent event) {

    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void comeChangeCategory(CategoryEvent event) {
        categoryCode = event.getCategoryId();
        //todo:匹配类目
        mViewModel.isNewProduct = 1;
        if (primaryCategoryAdapter.getData() != null && primaryCategoryAdapter.getData().size() > 0) {
            Long id = 0L;
            for (int i = 0; i < primaryCategoryAdapter.getData().size(); i++) {
                if (categoryCode.equals(primaryCategoryAdapter.getData().get(i).getCategoryCode())) {
                    firstIndex = i;
                    id = primaryCategoryAdapter.getData().get(i).getId();
                    updateFirstData();
                    break;
                }
            }
            if (id != 0L) {
                params.setFirstFrontCateIds(String.valueOf(id));
                mViewModel.getNextLevelCateList(CategoryFragment.this, id);
            } else {
//                showToast("没有该分类");
                id = primaryCategoryAdapter.getData().get(0).getId();
                params.setFirstFrontCateIds(String.valueOf(id));
                mViewModel.getNextLevelCateList(CategoryFragment.this, id);
            }
        }
    }

    private boolean getIntentShowBack() {
        if (getArguments() != null) {
            return getArguments().getBoolean("showBack");
        }
        return false;
    }

    private String getIntentCategoryCode() {
        if (getArguments() != null && !TextUtils.isEmpty(getArguments().getString("categoryCode"))) {
            return getArguments().getString("categoryCode");
        }
        return null;
    }

    /**
     * 更改店铺事件触发
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPositionerSuccess(AddressChangeSuccessEvent event) {
        switch (event.getType()) {
            case AddressChangeSuccessEvent.TYPE_CHANGE_SUCCESS:
                //修改地址成功
                isPositionerSuccess = true;
                Log.v("分类页", "有修改地址，监听到刷新");
                ShareInfo info = ShareInfo.getInstance();
                if (info.getLocationError() == LocationManager.ERROR_NOT) {
                    mViewModel.isHaveNext = 0;
                    mViewModel.isNewProduct = 1;
                    mViewModel.sequenceId = "";
                    params.setSequenceId("");
                    firstIndex = 0;
                    secondIndex = -1;
                    threeIndex = -1;
//                    if (isVisible()) {
                    mViewModel.getCateList(this);
                    searchViewModel.getFilter(this);
                    if (AccountHelper.getInstance().isLogin() && showBack) {
                        detailsViewModel.getCartCount(CategoryFragment.this);
                    }
//                    }
                }
                break;
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onUserLoginChange(UserEvent userEvent) {
        if (userEvent.getType() == UserEvent.TYPE_LOGOUT) {
            //获取分类刷新筛选标签
            setSelectTagNewStatue();
        }

    }

    /**
     * 兜底图
     */
    private YJGEmptyView getEmptyView() {
        binding.refreshLayout.setEnableLoadMore(false);
        if (emptyView == null) {
            emptyView = new YJGEmptyView(getContext(), YJGEmptyView.TYPE_HOME_NO_STORE);
            emptyView.setEmptyActionListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ((SupportFragment) getParentFragment()).start(new ShopAddressSelectFragment());
                }
            });
        }
        return emptyView;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    public String getSortType() {
        String soryBy = "";
        if ((params.getSortBy() == null || params.getSortBy() == 0) && StringUtil.isEmpty(params.getField())) {
            soryBy = "综合";
        } else if (params.getSortBy() == 1 && "saleNum".equals(params.getField())) {
            soryBy = "销量";
        } else if (params.getSortBy() == 1 && "price".equals(params.getField())) {
            soryBy = "价格-降序";
        } else if (params.getSortBy() == 0 && "price".equals(params.getField())) {
            soryBy = "价格-升序";
        } else {
            soryBy = "";
        }
        return soryBy;
    }

    @SuppressLint("NewApi")
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onCartNumberEvent(CartNumberEvent event) {
        String ids = "";
        if (!TextUtils.isEmpty(event.getIds())) {
            ids = event.getIds();
        } else {
            if (productAdapter != null && productAdapter.getData() != null && productAdapter.getData().size() > 0) {
                for (CategoryProductEntity entity : productAdapter.getData()) {
                    if (TextUtils.isEmpty(ids)) {
                        ids += entity.mpId;
                    } else {
                        ids += "," + entity.mpId;
                    }

                }
            }
        }
        mViewModel.getGoodsCount(this, ids);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onNetWorkConnect(NetworkEvent event) {
        Log.e("network---", event.isOld() + "onNetWorkConnect: 网络发生变化了" + event.isNow());
        if (!event.isOld() && event.isNow()) {//old  为false ，now 为true  代表无网到有网 这时候更新接口
            mViewModel.isHaveNext = 0;
            mViewModel.isNewProduct = 1;
            mViewModel.sequenceId = "";
            params.setSequenceId("");
            firstIndex = 0;
            secondIndex = -1;
            threeIndex = -1;
            mViewModel.getCateList(this);
            searchViewModel.getFilter(this);
            if (AccountHelper.getInstance().isLogin() && showBack) {
                detailsViewModel.getCartCount(CategoryFragment.this);
            }
        }
    }
}