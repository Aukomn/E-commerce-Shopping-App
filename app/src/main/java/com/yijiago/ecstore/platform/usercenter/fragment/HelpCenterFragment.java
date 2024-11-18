package com.yijiago.ecstore.platform.usercenter.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.cmsformat.CmsFormatFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopBaseFragment;
import com.yijiago.ecstore.platform.usercenter.bean.ArticleByCategoryBean;
import com.yijiago.ecstore.platform.usercenter.bean.CmsCategoryListBean;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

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
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/6/29 0:35
 * @description : 我的  - 帮助中心
 */
public class HelpCenterFragment extends BaseFragment {
    public static final String TAG = HelpCenterFragment.class.getSimpleName();

    @BindView(R.id.ly_search_bar)
    LinearLayout lySearchBar;
    @BindView(R.id.iv_goback)
    View mGobackLy;

    @BindView(R.id.rv_list)
    RecyclerView rvList;

    OneItemAdapter oneAdapter;      // 外层适配器

    public static HelpCenterFragment newInstance() {
        HelpCenterFragment fragment = new HelpCenterFragment();
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_help_center;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        initAdapter();

        getListData();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    /**
     * 初始化 - 适配器
     */
    private void initAdapter() {
        oneAdapter = new OneItemAdapter(null);
        rvList.setLayoutManager(new LinearLayoutManager(getContext()));
        rvList.setAdapter(oneAdapter);
    }

    private List<CmsCategoryListBean.ChildrenBean> oneListData = new ArrayList<>();

    /**
     * 请求接口 - 一级数据
     */
    @SuppressLint("CheckResult")
    private void getListData() {
        showLoading();

        RetrofitClient.getInstance()
                .getNewApiService()
                .getCmsCategoryList("help", 2, "2100001")
                .flatMap(categoryTypeSecBean -> {

                    // 一级数据赋值
                    oneListData.clear();
                    if (categoryTypeSecBean.getData() != null && categoryTypeSecBean.getData().size() > 0) {
                        oneListData = categoryTypeSecBean.getData().get(0).getChildren();
                    }

                    // 根据一级ID - 请求二级数据
                    ArrayList<String> goodsIdList = new ArrayList<>();
                    for (CmsCategoryListBean.ChildrenBean obj : oneListData) {
                        goodsIdList.add("" + obj.getId());
                    }

                    Map<String, Object> options1 = new HashMap<>();
                    options1.put("platform", 2);
                    options1.put("categoryIdList", goodsIdList);
                    options1.put("companyId", "2100001");
                    return RetrofitClient.getInstance()
                            .getNewApiService()
                            .getCmsPageListArticleByCategory(options1);
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(categoryLeftBean -> {
                    hideLoading();
                    initListData(categoryLeftBean.getData());
                }, throwable -> {
                    hideLoading();
                    ToastUtil.alert(getContext(), throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 设置 一级数据内部集合 (二级数据)
     */
    private void initListData(List<List<ArticleByCategoryBean>> list) {
        if (oneListData != null && oneListData.size() > 0) {
            for (int i = 0; i < oneListData.size(); i++) {
                oneListData.get(i).setChild_list(list.get(i));
            }
            oneAdapter.setNewData(oneListData);
        }
    }

    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    class OneItemAdapter extends BaseQuickAdapter<CmsCategoryListBean.ChildrenBean, BaseViewHolderExt> {

        public OneItemAdapter(@Nullable List<CmsCategoryListBean.ChildrenBean> data) {
            super(R.layout.item_help_center, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CmsCategoryListBean.ChildrenBean item) {
            // 标题
            helper.setText(R.id.tv_title, item.getCategoryName());
            // 列表
            RecyclerView rv_list = helper.getView(R.id.rv_list);
            ChildAdapter childAdapter = new ChildAdapter(null);
            rv_list.setLayoutManager(new LinearLayoutManager(getContext()));
            rv_list.setAdapter(childAdapter);
            childAdapter.setNewData(item.getChild_list());
        }
    }

    class ChildAdapter extends BaseQuickAdapter<ArticleByCategoryBean, BaseViewHolderExt> {

        public ChildAdapter(@Nullable List<ArticleByCategoryBean> data) {
            super(R.layout.item_help_center_child, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ArticleByCategoryBean item) {
            // 标题
            helper.setText(R.id.tv_title, item.getName());

            helper.getView(R.id.ly_item).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    // 跳转 - 各cms业态整合页面
                    start(CmsFormatFragment.newInstance("" + item.getId()));
                }
            });
        }
    }

}
