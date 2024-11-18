package com.yijiago.ecstore.platform.cate.fragment;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.platform.cate.bena.CategoryLeftBean;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.TemplateVariableBean;
import com.yijiago.ecstore.platform.home.selectcity.utils.ScreenUtils;
import com.yijiago.ecstore.platform.search.fragment.NewPlatformSearchResultFragment;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchResultFragment;
import com.yijiago.ecstore.platform.search.fragment.SearchClassificationFragment;
import com.yijiago.ecstore.platform.search.fragment.classify.DaoJiaSearchFragment;
import com.yijiago.ecstore.platform.search.fragment.classify.GlobalSearchFragment;
import com.yijiago.ecstore.platform.search.fragment.classify.ServiceSearchFragment;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ThreadUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.RatioImageView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.youth.banner.adapter.BannerAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/29 0:35
 * @description : 主页 - 平台分类页 (容器子类 , 用于有父级容器添加使用 , 严禁直接跳转此类 , 跳转需要使用 PlatformClassificationContainerFragment)
 * (包含 超市到家 餐饮外卖 医药到家 全球购 热门商圈)
 */
public class PlatformClassificationFragment extends BaseFragment {

    public static final String TAG = PlatformClassificationFragment.class.getSimpleName();

    private static final String TAG_IS_GOBACK = "is_goback";
    private static final String TAG_TYPE = "type";

    @BindView(R.id.ly_search_bar)
    LinearLayout lySearchBar;
    @BindView(R.id.iv_goback)
    View mGobackLy;
    @BindView(R.id.rv_category)
    RecyclerView mCategoryRV;
    @BindView(R.id.rl_banner)
    RelativeLayout rlBanner;
    @BindView(R.id.iv_banner)
    ImageView ivBanner;
    //    @BindView(R.id.ly_banner)
//    Banner mBannerLy;
    @BindView(R.id.rv_category_right)
    RecyclerView mCategoryRight;

    CategoryItemAdapter mCategoryAdapter;   // 左侧适配器
    RightItemAdapter rightItemAdapter;      // 右侧适配器
    @BindView(R.id.tv_search)
    TextView mTvSearch;

    // 到家商家：01超市，02餐饮，03药店，04水果店
    // 1：实物类商家，2跨境购商家，3：服务类商家，4：全平台
    private String mType = "";

    private int bWidth;

    /**
     * 容器子类 , 用于有父级容器添加使用 , 严禁直接跳转此类 , 跳转需要使用 PlatformClassificationContainerFragment
     */
    public static PlatformClassificationFragment newInstance(boolean isGoback, String type) {
        PlatformClassificationFragment fragment = new PlatformClassificationFragment();
        Bundle bundle = new Bundle();
        bundle.putBoolean(TAG_IS_GOBACK, isGoback);
        bundle.putString(TAG_TYPE, type);
        fragment.setArguments(bundle);
        return fragment;
    }

    /**
     * 容器子类 , 用于有父级容器添加使用 , 严禁直接跳转此类 , 跳转需要使用 PlatformClassificationContainerFragment
     */
    public static PlatformClassificationFragment newInstance(boolean isGoback) {
        PlatformClassificationFragment fragment = new PlatformClassificationFragment();
        Bundle bundle = new Bundle();
        bundle.putBoolean(TAG_IS_GOBACK, isGoback);
        fragment.setArguments(bundle);
        return fragment;
    }

    //各业态首页，加载的时候不知道类型，需要进来的时候单独设置type
    public void setType(String type) {
        mType = type;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_platform_classification;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
//        ImmersionBar.with(this)
//                .fitsSystemWindows(false)
//                .statusBarDarkFont(true)
//                .statusBarColor(R.color.color_white)
//                .init();
//        lySearchBar.setPadding(0, ScreenUtil.getStatusBarHeight(), 0, 0);

        Bundle arguments = getArguments();
        boolean isGoback = arguments.getBoolean(TAG_IS_GOBACK, false);
        if (StringUtil.isEmpty(mType)) {
            mType = arguments.getString(TAG_TYPE, "4");
        }

        if (isGoback) {
            mGobackLy.setVisibility(View.VISIBLE);
        } else {
            mGobackLy.setVisibility(View.GONE);
        }

        int screenWidth = ScreenUtils.getScreenWidth();
        bWidth = screenWidth - ScreenUtils.dp2px(114);

        initAdapter();

        //获取搜索文本
        getWidgetsInfo();

        // 查询接口
        getCategoryTypeSec();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
    }

    /**
     * 初始化 - 适配器
     */
    private void initAdapter() {
        // 左侧适配器
        mCategoryAdapter = new CategoryItemAdapter(null);
        mCategoryAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (mCategoryAdapter != null) {
                    mCategoryAdapter.check(position);
                }
            }
        });
        mCategoryRV.setAdapter(mCategoryAdapter);
        // 右侧适配器
        rightItemAdapter = new RightItemAdapter(null);
//        if (mCategoryRight.getItemDecorationCount() == 0) {
//            mCategoryRight.addItemDecoration(new GridItemDecoration.Builder(getContext())
//                    .horSize(getResources().getDimensionPixelSize(R.dimen.dp_12))
//                    .verSize(getResources().getDimensionPixelSize(R.dimen.dp_12))
//                    .showLastDivider(false)
//                    .build());
//        }
        mCategoryRight.setLayoutManager(new LinearLayoutManager(getContext()));
        mCategoryRight.setAdapter(rightItemAdapter);
    }

    //获取搜索文本
    @SuppressLint("CheckResult")
    private void getWidgetsInfo() {
        RetrofitClient.getInstance()
                .getNewApiService()
                .getReleasePage("2", "zh_CN", "0", "1", "3")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {
                    if (ReleasePageBeans != null && ReleasePageBeans.getModuleList().size() != 0) {
                        for (ReleasePageBean.ModuleListBean module : ReleasePageBeans.getModuleList()) {
                            final String widgets_type = module.getTemplateCode();
                            if ("header".equals(widgets_type)) {//导航搜索
                                TemplateVariableBean templateVariable = module.getTemplateVariable();
                                //搜索提示文字
                                String searchTxt = templateVariable.getSearchTxt();
                                mTvSearch.setText(searchTxt);
                                break;
                            }
                        }
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 设置右侧顶部Banner数据
     */
    private void initBanner(String src) {
        if (!TextUtils.isEmpty(src)) {
            rlBanner.setVisibility(View.VISIBLE);
            RequestOptions requestOptions = new RequestOptions()
                    .centerCrop()
                    .diskCacheStrategy(DiskCacheStrategy.ALL);
            Glide.with(getContext())
                    .asBitmap()
                    .load(src)
                    .apply(requestOptions)
                    .listener(new RequestListener<Bitmap>() {
                                  @Override
                                  public boolean onLoadFailed(@Nullable GlideException e, Object o, Target<Bitmap> target, boolean b) {
                                      return false;
                                  }

                                  @Override
                                  public boolean onResourceReady(Bitmap bitmap, Object o, Target<Bitmap> target, DataSource dataSource, boolean b) {
                                      ThreadUtil.runOnMainThread(new Runnable() {
                                          @Override
                                          public void run() {
                                              int bHeight = Math.round(1.0f * bWidth * bitmap.getHeight() / bitmap.getWidth());
                                              ivBanner.getLayoutParams().height = bHeight;
                                              ivBanner.setImageBitmap(bitmap);
                                          }
                                      });
                                      return true;
                                  }
                              }
                    ).submit();
        } else {
            rlBanner.setVisibility(View.GONE);
        }

//        mBannerLy.getLayoutParams().width = bWidth;
//        mBannerLy.getLayoutParams().height = bHeight;
//
//        BannerItemAdapter mBannerAdapter = new BannerItemAdapter(data);
//        mBannerLy.setIndicator(new CircleIndicator(getContext()));
//        mBannerLy.setAdapter(mBannerAdapter);
    }

    /**
     * 类目查询 -> 分类数据查询 (左侧集合)
     */
    @SuppressLint("CheckResult")
    private void getCategoryTypeSec() {
        DialogUtil.showYJGLoadingDialog(getContext());

        RetrofitClient.getInstance()
                .getNewApiService()
                .getListOperateTypeSec(mType)
                .flatMap(categoryTypeSecBean -> {
                    // 获取 父级ID
                    long parentId = categoryTypeSecBean.getData().getParentId();
                    // 分类数据查询 - 根据 父级ID 查询 "左侧集合"
                    Map<String, Object> options = new HashMap<>();
                    options.put("parentId", parentId);
                    options.put("platformId", "3");
                    options.put("treeHigh", "1");
                    return RetrofitClient.getInstance()
                            .getNewApiService()
                            .listChildrenCategoryWithNologin(options);
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(categoryLeftBean -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    initCate(categoryLeftBean);
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    ToastUtil.alert(getContext(), throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 设置 左侧 集合数据 - 选中第0位
     */
    private void initCate(CategoryLeftBean categoryLeftBean) {
        mCategoryAdapter.setNewData(categoryLeftBean.getData());
        mCategoryAdapter.check(0); // 选中方法里会请求接口

//        initRightCate(categoryLeftBean.getData().get(0));
    }

    /**
     * 根据 左侧 集合选中ID进行分类数据查询 (右侧_二级标题集合)
     */
    @SuppressLint("CheckResult")
    private void initRightCate(CategoryLeftBean.Data data) {
        DialogUtil.showYJGLoadingDialog(getContext());

        Map<String, Object> options = new HashMap<>();
        options.put("parentId", data.getId());
        options.put("platformId", "3");
        options.put("treeHigh", "2");

        RetrofitClient.getInstance()
                .getNewApiService()
                .listChildrenCategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(category -> {
//                    hideLoading();
                    initBanner(data.getPictureUrl());
                    if (TextUtils.equals("4", mType)) {
                        // 只有"全平台"有三级类目
                        getRightData1(category);
                    } else {
                        // 其余类型只有二级类目
                        DialogUtil.dismissYJGLoadingDialog();
                        initRightThreeData(category);
                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    private List<CategoryLeftBean.Data> rightTitleListData = new ArrayList<>();

    /**
     * 遍历 "右侧_二级标题项" 根据id请求 "二级标题底部_三级商品集合" 的数据接口
     */
    private void getRightData1(CategoryLeftBean categoryLeftBean) {
        rightItemAdapter.setNewData(null);
        rightTitleListData.clear();
        if (categoryLeftBean.getData() != null && categoryLeftBean.getData().size() > 0) {
            for (CategoryLeftBean.Data mBean : categoryLeftBean.getData()) {
                if (mBean.getLevel() == 3) {
                    rightTitleListData.add(mBean);
                    getRightData2(mBean.getId());
                }
            }
        } else {
            DialogUtil.dismissYJGLoadingDialog();
        }
    }

    /**
     * 二级标题底部_三级商品集合
     */
    @SuppressLint("CheckResult")
    private void getRightData2(long id) {
        Map<String, Object> options = new HashMap<>();
        options.put("parentId", id);
        options.put("platformId", "3");
        options.put("treeHigh", "2");

        RetrofitClient.getInstance()
                .getNewApiService()
                .listChildrenCategoryWithNologin(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(category -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    initRightTwoData(id, category);
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                });
    }

    /**
     * 每一个 "二级标题底部_三级商品集合" 接口请求返回数据后 遍历 "右侧_二级标题项" 根据id对比插入数据
     */
    private void initRightTwoData(long id, CategoryLeftBean categoryLeftBean) {
        if (categoryLeftBean.getData() != null && categoryLeftBean.getData().size() > 0) {
            for (CategoryLeftBean.Data titleBean : rightTitleListData) {
                long titleId = titleBean.getId();
                for (CategoryLeftBean.Data gridBean : categoryLeftBean.getData()) {
                    if (titleId == gridBean.getParentId()) {
                        titleBean.setRightGridListData(categoryLeftBean.getData());
                        break;
                    }
                }
            }
            rightItemAdapter.setNewData(rightTitleListData);
        } else {
            for (CategoryLeftBean.Data titleBean : rightTitleListData) {
                long titleId = titleBean.getId();
                if (titleId == id) {
                    rightTitleListData.remove(titleBean);
                    break;
                }
            }
        }
    }

    private void initRightThreeData(CategoryLeftBean categoryLeftBean) {
        rightTitleListData.clear();
        if (categoryLeftBean.getData() != null && categoryLeftBean.getData().size() > 0) {
            CategoryLeftBean.Data data = new CategoryLeftBean.Data();
            List<CategoryLeftBean.Data> list = new ArrayList<>();
            for (CategoryLeftBean.Data mBean : categoryLeftBean.getData()) {
                if (mBean.getLevel() == 3) {
                    list.add(mBean);
                }
            }
            data.setRightGridListData(list);
            rightTitleListData.add(data);
            rightItemAdapter.setNewData(rightTitleListData);
        }
    }

    @OnClick({R.id.iv_goback, R.id.ly_search})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.ly_search:
                // 搜索 - 跳转 预搜索页
                ((SupportFragment) getParentFragment()).start(PlatformSearchFragment.newInstance(TAG));
                break;
        }
    }

    class CategoryItemAdapter extends BaseQuickAdapter<CategoryLeftBean.Data, BaseViewHolderExt> {

        private int checkPosition = -1;

        public CategoryItemAdapter(@Nullable List<CategoryLeftBean.Data> data) {
            super(R.layout.item_platform_classification, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CategoryLeftBean.Data item) {
            View view_checked_bg = helper.getView(R.id.view_checked_bg);
            View view_checked_line = helper.getView(R.id.view_checked_line);

            if (item.isActive()) {
                view_checked_bg.setVisibility(View.VISIBLE);
                view_checked_line.setVisibility(View.VISIBLE);
            } else {
                view_checked_bg.setVisibility(View.GONE);
                view_checked_line.setVisibility(View.GONE);
            }

            TextView categoryNameTV = helper.getView(R.id.tv_category_name);
            categoryNameTV.setText(item.getName());
            categoryNameTV.setTextColor(item.isActive() ?
                    getContext().getResources().getColor(R.color.color_ff4050) :
                    getContext().getResources().getColor(R.color.color_333333));
        }

        public void check(int position) {
            if (position < 0 || position >= getData().size() || position == checkPosition) {
                return;
            }

            CategoryLeftBean.Data currentCateItem = getItem(position);

            for (CategoryLeftBean.Data item : getData()) {
                item.setActive(false);
                currentCateItem.setActive(true);
            }

            initRightCate(currentCateItem);
            notifyDataSetChanged();
            checkPosition = position;
        }
    }

    class BannerItemAdapter extends BannerAdapter<CategoryLeftBean.Data, BaseViewHolderExt> {

        public BannerItemAdapter(List<CategoryLeftBean.Data> datas) {
            super(datas);
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(getContext(), R.layout.fragment_new_home_image_item, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, CategoryLeftBean.Data data, int position, int size) {
            RatioImageView imageView = holder.getView(R.id.iv_banner_picture);
            imageView.setRatio(0.306f);
            holder.loadImage(R.id.iv_banner_picture, getContext(), data.getPictureUrl());

            imageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    // 跳转 - 罗盛待处理(后端未提供解析参数和方案)
//                    ToastUtil.alertCenter(getContext(), "后端未提供解析参数和方案");
                }
            });
        }
    }

    class RightItemAdapter extends BaseQuickAdapter<CategoryLeftBean.Data, BaseViewHolderExt> {

        public RightItemAdapter(@Nullable List<CategoryLeftBean.Data> data) {
            super(R.layout.platform_cate_right_section, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CategoryLeftBean.Data item) {
            // 标题
            LinearLayout ll_title = helper.getView(R.id.ll_title);
            if (TextUtils.equals("4", mType)) {
                ll_title.setVisibility(View.VISIBLE);
                helper.setText(R.id.right_section_text, item.getName());
            } else {
                ll_title.setVisibility(View.GONE);
            }
            // 格列表
            RecyclerView rvGrid = helper.getView(R.id.rv_grid);
            RightGridAdapter rightGridAdapter = new RightGridAdapter(null);
            rvGrid.setLayoutManager(new GridLayoutManager(getContext(), 3));
            rvGrid.setAdapter(rightGridAdapter);
            rightGridAdapter.setNewData(item.getRightGridListData());
        }
    }

    class RightGridAdapter extends BaseQuickAdapter<CategoryLeftBean.Data, BaseViewHolderExt> {

        public RightGridAdapter(@Nullable List<CategoryLeftBean.Data> data) {
            super(R.layout.platform_cate_right_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CategoryLeftBean.Data item) {
            helper.loadImage(R.id.right_item_icon, getContext(), item.getPictureUrl())
                    .setText(R.id.right_item_text, item.getName());

            helper.getView(R.id.ly_item).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String id = item.getId() + "";
                    if (TextUtils.equals("4", mType)) {
                        // 跳转 - 全平台搜索页
                        ((SupportFragment) getParentFragment()).start(NewPlatformSearchResultFragment.newInstance(id, ""));
                    }else if (TextUtils.equals("01",mType)
                            ||TextUtils.equals("02",mType)
                            ||TextUtils.equals("03",mType)
                            ||TextUtils.equals("04",mType)){
                        ((SupportFragment) getParentFragment()).start(DaoJiaSearchFragment.newInstance("",id));
                    } else if (TextUtils.equals("1", mType)){//实物类
                        ((SupportFragment) getParentFragment()).start(GlobalSearchFragment.newInstance("","",id,false,true));

                    }else if (TextUtils.equals("2", mType)){//跨境购
                        ((SupportFragment) getParentFragment()).start(GlobalSearchFragment.newInstance("","",id,true,false));

                    }else if (TextUtils.equals("3", mType)){//服务类
                        ((SupportFragment) getParentFragment()).start(ServiceSearchFragment.newInstance("",id));

                    }else {
                        // 跳转 - 对应类型搜索页
//                        ((SupportFragment) getParentFragment()).start(SearchClassificationFragment.newInstance(id));
                        ((SupportFragment) getParentFragment()).start(NewPlatformSearchResultFragment.newInstance(id, ""));

                    }
                }
            });
        }
    }

}
