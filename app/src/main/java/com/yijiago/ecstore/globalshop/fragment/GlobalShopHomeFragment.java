package com.yijiago.ecstore.globalshop.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;
import com.makeramen.roundedimageview.RoundedImageView;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.event.MainTabSelectEvent;
import com.yijiago.ecstore.globalshop.dialog.GlobalShopDetailDialog;
import com.yijiago.ecstore.platform.MainFragment;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetail;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.popup.BBCShopNavPopup;
import com.yijiago.ecstore.popup.QuickNavPopup;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ScreenUtil;

import org.greenrobot.eventbus.EventBus;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * 全球购店铺首页home
 */
@SuppressLint("CheckResult")
public class GlobalShopHomeFragment extends BaseFragment {

    //    @BindView(R.id.et_keyword)
//    EditText etKeyword;
    @BindView(R.id.ll_search)
    LinearLayout llSearch;
    @BindView(R.id.iv_more)
    ImageView ivMore;
    /**
     * 头部信息
     */
    @BindView(R.id.iv_shop_logo)
    RoundedImageView ivShopLogo;
    /**
     * 店铺名
     */
    @BindView(R.id.tv_shop_name)
    TextView tvShopName;
    /**
     * 关注数
     */
    @BindView(R.id.tv_follow_num)
    TextView tvFollowNum;
    /**
     * 收藏
     */
    @BindView(R.id.iv_collection)
    ImageView ivCollection;
    @BindView(R.id.tv_collection_text)
    TextView tvCollectionText;
    /**
     * 店铺id
     */
    private String mStoreId = "";
    /**
     * 判断是否已经收藏
     */
    private int mIsCollectShop;
    /**
     * 判断当前是不是商品分类fragment true:分类fragment  false:商品
     */
    private boolean isSortFragment = false;

    private BBCShopNavPopup quickNavPopup;

    private BaseFragment mFragment;
    //是否配置了首页
    private boolean hasHomePage;

    public GlobalShopHomeFragment setParentFragment(BaseFragment mFragment) {
        this.mFragment = mFragment;
        return this;
    }

    private final static String EXTRA_KEY_STORE_ID = "extra_key_store_id";

    public static GlobalShopHomeFragment newInstance(String mStoreId) {
        GlobalShopHomeFragment fragment = new GlobalShopHomeFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_STORE_ID, mStoreId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_global_home;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_search_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            mStoreId = getArguments().getString(EXTRA_KEY_STORE_ID);
        }
        //判断是否配置首页
        isSetHomePage();
        //initView();
        getStoreInfo();
        getCollectedState();
        getPosterData();
    }

    private void isSetHomePage() {
        RetrofitClient.getInstance().getNewApiService()
                .getHomeDetailsReleasePage("zh_CN", "1", "0", "11", mStoreId, "3")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(ReleasePageBeans -> {
                    //配置首页
                    if (ReleasePageBeans.getData() != null) {
                        initView(true);
                    } else {//没有配置
                        initView(false);
                    }

                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    initView(false);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 初始化view
     */
    private void initView(boolean hasHomePage) {
        this.hasHomePage = hasHomePage;
        if(hasHomePage){
            loadFragment(GlobalShopHomeTabFragment.newInstance(mStoreId).setParentFragment((BaseFragment) getParentFragment()), 0);
        }else {
            loadFragment(GlobalShopHomeSubGoodsFragment.newInstance(mStoreId).setParentFragment((SupportFragment) getParentFragment()), 0);
        }
    }

    @OnClick({R.id.iv_goback, R.id.iv_shop_logo, R.id.ll_head_info, R.id.ll_search, R.id.iv_collection,
            R.id.tv_collection_text, R.id.ll_share, R.id.iv_more})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                //返回
                ((SupportFragment) getParentFragment()).pop();
                break;
            case R.id.iv_shop_logo:
            case R.id.ll_head_info:
                //头部店铺详情信息
                showShopDetailDialog();
                break;
            case R.id.ll_search:
                ((SupportFragment) getParentFragment()).start(PlatformSearchFragment.newInstance("supermarketGlobal", mStoreId));
                break;
            case R.id.iv_collection:
            case R.id.tv_collection_text:
                // 头部收藏
                changeCollectionState();
                break;
            case R.id.ll_share:
                // 头部分享
                showShareNavPopup();
                break;
            case R.id.iv_more:
                // 顶部更多
                showQuickNavPopup();
                break;
        }
    }

    /**
     * 更多弹框
     */
    private void showQuickNavPopup() {
        if (quickNavPopup == null) {
            quickNavPopup = new BBCShopNavPopup(getContext(), mFragment);
        }
        quickNavPopup.showPopupWindow(ivMore);
    }

    /**
     * 显示配送时间选择
     */
    private GlobalShopDetailDialog detailDialog;

    private void showShopDetailDialog() {
        if (detailDialog == null) {
            detailDialog = new GlobalShopDetailDialog((SupportFragment) getParentFragment(), getContext(), mStoreId);
        }
        detailDialog.setData(mCurShopDataBean);
        detailDialog.setGlobalShopCallBack(new GlobalShopDetailDialog.GlobalShopCallBack() {
            @Override
            public void onCallBack() {
                //查看资质
            }
        });
        if (!detailDialog.isShowing()) {
            detailDialog.show();
        }
    }

    /**
     * 获取头部店铺信息
     * 2106150000000155
     */
    private void getStoreInfo() {
        if (TextUtils.isEmpty(mStoreId)) {
            return;
        }
        showLoading();
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mStoreId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getStoreHome(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    bindStoreInfo(restut);
                }, throwable -> {
                    hideLoading();
                });
    }

    /**
     * 绑定店铺信息
     */
    private ShopDetailBean.DataBean mCurShopDataBean;

    private void bindStoreInfo(ShopDetailBean bean) {
        if (bean == null || bean.getData() == null) {
            return;
        }
        mCurShopDataBean = bean.getData();
        Glide.with(getContext()).load(bean.getData().getLogoUrl()).into(ivShopLogo);
        tvShopName.setText(bean.getData().getDepartmentName());
        tvFollowNum.setText(bean.getData().getFavoriteNum() + "人关注");
    }

    /**
     * 查询是否收藏该店铺
     */
    private void getCollectedState() {
        if (TextUtils.isEmpty(mStoreId)) {
            return;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryShopFavorite(mStoreId, "3", "3", "2100001", "")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mIsCollectShop = result.getData().getIsFavorite();
                    if (result.getData().getIsFavorite() == 0) {//未收藏
                        tvCollectionText.setText("收藏");
                        tvCollectionText.setTextColor(getResources().getColor(R.color.color_666666));
                        ivCollection.setImageResource(R.mipmap.no_collection_icon);
                        updateFavoriteNum(false);
                    } else {
                        tvCollectionText.setText("已收藏");
                        tvCollectionText.setTextColor(getResources().getColor(R.color.card_red_color));
                        ivCollection.setImageResource(R.mipmap.ic_already_collection);
                        updateFavoriteNum(true);
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 更新关注数
     */
    private void updateFavoriteNum(boolean isType) {
        try {
            if (!isDestroyed && tvFollowNum != null) {
                if (mCurShopDataBean != null) {
                    int favoriteNum = mCurShopDataBean.getFavoriteNum();
                    if (isType) {
                        favoriteNum = favoriteNum + 1;
                    } else {
                        if (favoriteNum > 0) {
                            favoriteNum = favoriteNum - 1;
                        }
                    }
                    mCurShopDataBean.setFavoriteNum(favoriteNum);
                    tvFollowNum.setText(favoriteNum + "人关注");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 修改收藏状态
     */
    private void changeCollectionState() {
        if (mIsCollectShop == 0) {//未收藏
            if (TextUtils.isEmpty(mStoreId)) {
                return;
            }
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .addShopFavorite(mStoreId, "3", "3", "2100001")
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState();
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        } else {
            //删除收藏状态
            if (TextUtils.isEmpty(mStoreId)) {
                return;
            }
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .deleteShopFavorite(mStoreId, "3", "3", "2100001")
                    .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState();
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
    }

    /**
     * 获取海报信息
     */
    private void getPosterData() {
        Map<String, Object> options = new HashMap<>();
        options.put("storeId", mStoreId);
        options.put("pageNum", 1);
        options.put("pageSize", 99);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getPosterList(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    setPosterData();
                }, throwable -> {
                    hideLoading();
                });
    }

    private void setPosterData() {
//        BannerItemAdapter mBannerAdapter = new BannerItemAdapter(data);
//        lyBanner.setIndicator(new CircleIndicator(getContext()));
//        lyBanner.setAdapter(mBannerAdapter);
    }

    /**
     * 加载Fragment
     *
     * @param type 0：添加 1：替换
     */
    public void loadFragment(Fragment fragment, int type) {
        //得到一个碎片管理器的实例
        FragmentManager manager = getChildFragmentManager();
        //得到一个碎片事务的实例并开启这个事务
        FragmentTransaction transaction = manager.beginTransaction();
        if (type == 1) {
            //将容器中的Fragment替换为指定的Fragment
            transaction.replace(R.id.fl_container, fragment);
        } else {
            //将容器中的Fragment添加为指定的Fragment
            transaction.add(R.id.fl_container, fragment);
        }
        //添加回退栈
        transaction.addToBackStack(null);
        //提交事务
        transaction.commitAllowingStateLoss();
    }

    /**
     * 替换fragment
     */
    public void replaceFragment() {
        if (isSortFragment) {
            if (ivMore != null) {
                ivMore.setVisibility(View.VISIBLE);
            }
            if(hasHomePage){
                loadFragment(GlobalShopHomeTabFragment.newInstance(mStoreId).setParentFragment((BaseFragment) getParentFragment()), 0);
            }else {
                loadFragment(GlobalShopHomeSubGoodsFragment.newInstance(mStoreId).setParentFragment((SupportFragment) getParentFragment()), 0);
            }
            //loadFragment(GlobalShopHomeSubGoodsFragment.newInstance(mStoreId).setParentFragment((SupportFragment) getParentFragment()), 1);
            isSortFragment = false;
        } else {
            if (ivMore != null) {
                ivMore.setVisibility(View.GONE);
            }
            loadFragment(GlobalShopHomeSubSortFragment.newInstance(mStoreId).setParentFragment((SupportFragment) getParentFragment()), 1);
            isSortFragment = true;
        }
    }

    /**
     * 分享
     */
    private ShareNavPopup mShareNavPopup;

    private void showShareNavPopup() {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }
        mShareNavPopup.setShareType(ShareNavPopup.TYPE_SHOP);
        if (mCurShopDataBean != null) {
            mShareNavPopup.setSharedTitle(mCurShopDataBean.getMerchantName());
            mShareNavPopup.setSharedContent(mCurShopDataBean.getDepartmentName());
            mShareNavPopup.setSharedURL(Constant.web.URL_SHOP_HOME + mCurShopDataBean.getStoreId());
            mShareNavPopup.setSharedImageURL(mCurShopDataBean.getLogoUrl());
        }
        mShareNavPopup.showPopupWindow();
    }

    public static String geFileFromAssetsForAS(Context context, String fileName) {
        if (context == null || TextUtils.isEmpty(fileName)) {
            return null;
        }

        StringBuilder s = new StringBuilder("");
        try {
            InputStreamReader in = new InputStreamReader(context.getClass().getClassLoader().getResourceAsStream("assets/" + fileName));
            BufferedReader br = new BufferedReader(in);
            String line;
            while ((line = br.readLine()) != null) {
                s.append(line);
            }
            return s.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private RecyclerView.OnScrollListener getOnScrollChangeListener() {
        return new RecyclerView.OnScrollListener() {

            int totalDy = 0;
            int bannerHeight = ScreenUtil.dp2px(240);
            int screenHeight = ScreenUtil.getDisplayHeight();

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
            }

            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                totalDy = Math.max(0, totalDy + dy);
                // 搜索栏渐变
                float alpha = Math.max(0f, Math.min(1f, (float) totalDy / bannerHeight));

                Timber.d("Dy: %d - ScrollY：%d", dy, totalDy);
            }
        };
    }

}
