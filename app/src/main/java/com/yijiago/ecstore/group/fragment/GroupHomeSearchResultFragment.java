package com.yijiago.ecstore.group.fragment;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnLoadMoreListener;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.group.GroupFragment;
import com.yijiago.ecstore.group.adapter.GroupSearchAdapter;
import com.yijiago.ecstore.group.bean.GroupHomeSearchBean;
import com.yijiago.ecstore.group.bean.GroupSearchListBean;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceNewBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;


/**
 * ClassName: GroupHomeSearchResultFragment
 * Description: 联盛团搜索结果页
 * <p>
 * 页面接口：
 * 1、联盛团搜索接口 search/hermes/search
 * 2、联盛团团期分享图片 /api/sharePosters/getGroupServiceShare
 */
public class GroupHomeSearchResultFragment extends BaseFragment {
    @BindView(R.id.et_keyword)
    EditText etKeyword;

    @BindView(R.id.rv_container)
    RecyclerView rvContainer;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout refreshLayout;

    @BindView(R.id.tv_search)
    TextView tvSearch;

    private static final String EXTRA_KEY_WORD = "keyword";
    private static final String EXTRA_PROMOTION_IDS = "promotionIds";
    public static final String EXTRA_CART_STATUS = "status";

    private String mKeyword;
    private String mPromotionIds;

    private int page = 1;
    private GroupSearchAdapter mGroupAdapter;

    /**
     * 状态 1.正在开团 0：预计开团
     */
    private int status;
    private SupportFragment mFragment;
    private Bitmap shareBitmap;

    private GroupHomeSearchBean mGroupSearchListBean;

    public static GroupHomeSearchResultFragment newInstance(String keyword, String promotionIds, int status) {
        GroupHomeSearchResultFragment fragment = new GroupHomeSearchResultFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_KEY_WORD, keyword);
        bundle.putString(EXTRA_PROMOTION_IDS, promotionIds);
        bundle.putInt(EXTRA_CART_STATUS, status);
        fragment.setArguments(bundle);
        return fragment;
    }

    public void setParentFragment(SupportFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_group_home_search_result;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            mKeyword = getArguments().getString(EXTRA_KEY_WORD);
            mPromotionIds = getArguments().getString(EXTRA_PROMOTION_IDS);
            status = getArguments().getInt(EXTRA_CART_STATUS);
        }
        if (!TextUtils.isEmpty(mKeyword)) {
            etKeyword.setText(mKeyword);
        }

        initRecyclerView();
        etKeyword.setOnEditorActionListener(actionListener);
        getSearchGroupList(true);
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        rvContainer.setLayoutManager(new LinearLayoutManager(getContext()));
        rvContainer.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_8)
                .showLastDivider()
                .build());
        mGroupAdapter = new GroupSearchAdapter(this.getContext(), null, status);
        mGroupAdapter.setOnItemChildClickListener(getOnItemChildClickListener());
//        mGroupAdapter.openLoadAnimation(BaseQuickAdapter.ALPHAIN);
        mGroupAdapter.setLoadMoreView(new YJGLoadMoreView());
        mGroupAdapter.setEnableLoadMore(false);

        rvContainer.setAdapter(mGroupAdapter);

        //刷新的refreshLayout
        refreshLayout.setEnableRefresh(true);
        refreshLayout.setEnableLoadMore(false);

        refreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                page = 1;
                getSearchGroupList(false);
            }
        });

//        mGroupAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
//        });
        mGroupAdapter.setOnLoadMoreListener(() -> {
            page++;
            getSearchGroupList(false);
        });



        mGroupAdapter.setGoodsOnClickListener(new GroupSearchAdapter.GoodsOnClickListener() {
            @Override
            public void onClick(GroupSearchListBean bean) {
                if (bean.getId() > 0) {
                    start(PeriodAllGoodsFragment.newInstance(bean.getId() + "", status));
                }
            }
        });

        tvSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //执行对应的操作
                hideSoftInput();
                mKeyword = etKeyword.getText().toString().trim();
                getSearchGroupList(true);
            }
        });
    }


    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            final GroupSearchListBean item = mGroupAdapter.getItem(position);
            switch (view.getId()) {
                case R.id.ll_share:
                    //分享
                    getGroupListShareImg(item);
                    break;
            }
        };
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        // 同级 Fragment 设置后导致无法修正，放在每次显示该页面时重新设置
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @OnClick({R.id.iv_goback})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    private TextView.OnEditorActionListener actionListener = new TextView.OnEditorActionListener() {
        @Override
        public boolean onEditorAction(TextView textView, int actionId, KeyEvent keyEvent) {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                //执行对应的操作
                hideSoftInput();
                mKeyword = textView.getText().toString().trim();
                getSearchGroupList(true);
                return true;
            }
            return false;
        }
    };

    @SuppressLint("CheckResult")
    private void getSearchGroupList(boolean isShowLoading) {
        if (TextUtils.isEmpty(mKeyword)) {
            return;
        }
        if (isShowLoading) {
            showLoading();
        }
        ShareInfo instance = ShareInfo.getInstance();
        Map<String, Object> map = new HashMap<>();
        map.put("pageNo", page);
        map.put("pageSize", 10);
        map.put("areaCode", instance.getAreaCode());
        map.put("channelCode", "");
        map.put("companyId", "2100001");
        map.put("keyword", mKeyword);
        //map.put("storeIds", mPromotionIds);
        RetrofitClient.getInstance().getNewApiService()
                .getGroupHomeSearch(mKeyword, instance.getAreaCode(), page, 10, "2100001")
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<GroupHomeSearchBean>(_mActivity) {
                    @Override
                    public void onSuccess(GroupHomeSearchBean groupSearchListBean) {
                        mGroupSearchListBean = groupSearchListBean;
                        hideLoading();
                        bindData(groupSearchListBean.getHermesInfoList());
                    }

                    @Override
                    public void onFailure(String code, String message) {
                        super.onFailure(code, message);
                        hideLoading();
                        if (page == 1) {
                            mGroupAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
                        }
                    }
                });
    }


    /**
     * 绑定数据
     */
    private void bindData(List<GroupSearchListBean> itemList) {
        if (page == 1) {
            refreshLayout.finishRefresh(true);
            mGroupAdapter.setNewData(itemList);
        } else {
            mGroupAdapter.loadMoreComplete();
            mGroupAdapter.addData(itemList);
        }
        checkNoMoreData();
    }

    private void checkNoMoreData() {
        if (page * 10 >= mGroupSearchListBean.getTotalCount()) {
            mGroupAdapter.setEnableLoadMore(false);
        } else {
            mGroupAdapter.setEnableLoadMore(true);
        }
    }



    /**
     * 获取团期分享海报接口
     */
    @SuppressLint("CheckResult")
    private void getGroupListShareImg(GroupSearchListBean item) {
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        showLoading();
        Map<String, Object> options = new HashMap<>();
        String tuanZhangName = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_NAME);
        if (!StringUtil.isEmpty(tuanZhangName)) {
            options.put("name", tuanZhangName);
        } else if (userinfo != null) {
            options.put("name", userinfo.getMobile());
        }
        options.put("page", Constant.web.URL_GROUP_ACTIVE_PAGE);
        if (item != null) {
            options.put("title", item.getTitle());
            options.put("activityText", item.getTitle());
            options.put("goodsUrl", String.format(Constant.web.URL_GROUP_ACTIVE_PAGE + "?hermesId=%s", item.getId()));
            options.put("path", String.format(Constant.web.URL_GROUP_ACTIVE, item.getId(), GroupHomeFragment.getShareCode()));
            options.put("commodityDesc", "活动时间:" + DateUtil.getTime(item.getStartTimeLong(), 17) + "-" + DateUtil.getTime(item.getEndTimeLong(), 17));
            if (item.getMpInfoList() != null && !item.getMpInfoList().isEmpty()) {
                options.put("imageUrl", item.getMpInfoList().get(0).getPicUrl());
                options.put("commodityImageUrl", item.getMpInfoList().get(0).getPicUrl());
                options.put("goodsUrl", item.getMpInfoList().get(0).getPicUrl());
                options.put("oldPrice", item.getMpInfoList().get(0).getOrgPrice());
                options.put("price", item.getMpInfoList().get(0).getPrice());
            }
        }
        if (item != null && item.getId() > 0) {
            options.put("scene", GroupHomeFragment.getShareCode() + "," + item.getId());
        } else {
            options.put("scene", GroupHomeFragment.getShareCode());
        }
        RetrofitClient.getInstance().getNewApiService()
                .getGroupServiceShareImg(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    shareBitmap = decodedByte;
                    hideLoading();
                    showShareNavPopup(item);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 显示分享弹框
     */
    private ShareNavPopup mShareNavPopup;

    private void showShareNavPopup(GroupSearchListBean item) {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }
        mShareNavPopup.setShareType(ShareNavPopup.TYPE_TUAN_ACTIVE);
        long hermesId = 0;
        if (item != null) {
            hermesId = item.getId();
            mShareNavPopup.setSharedTitle(item.getTitle());
            List<GroupSearchListBean.ViewProductsEntity> products = item.getMpInfoList();
            if (products != null && !products.isEmpty()) {
                String imagePath = products.get(0).getPicUrl();
                if (!TextUtils.isEmpty(imagePath)) {
                    mShareNavPopup.setSharedImageURL(imagePath);
                }
                mShareNavPopup.setSharedContent(products.get(0).productName);
            }
            mShareNavPopup.setShareId(hermesId + "");
        }
        String shareCode = GroupHomeFragment.getShareCode();
        mShareNavPopup.setShareCode(shareCode);
        mShareNavPopup.setSharedURL(String.format(Constant.web.URL_GROUP_ACTIVE, hermesId, shareCode));
        mShareNavPopup.setPlaybillBitmap(shareBitmap);
        mShareNavPopup.showPopupWindow();

        mShareNavPopup.setGoodsOnClickListener(new ShareNavPopup.GoodsOnClickListener() {
            @Override
            public void onClick() {
                mShareNavPopup.dismiss();

                long promotionIds = item.getId();

                String getPromotionIds = String.valueOf(promotionIds);

                start(GroupShareCustomFragment.newInstance(getPromotionIds, status));
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (shareBitmap != null) {
            shareBitmap.recycle();
        }
    }

}
