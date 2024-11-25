package cn.walmart.app.platform.search.fragment;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.blankj.utilcode.util.ObjectUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseSectionQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.R;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.group.fragment.GroupHomeSearchResultFragment;
import cn.walmart.app.group.fragment.PeriodAllSearchResultFragment;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.o2ohome.shopdetails.fragment.HomeShopDetailsSearchFragment;
import cn.walmart.app.o2ohome.shopdetails.fragment.YunShopDetailsSearchFragment;
import cn.walmart.app.platform.goods.fragment.GoodsDetailFragment;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.search.bean.HotwordSearchBean;
import cn.walmart.app.platform.search.bean.SearchHistoryEntity;
import cn.walmart.app.platform.search.bean.ValuWordSearchBean;
import cn.walmart.app.platform.search.event.SaveSearchHistoryEvent;
import cn.walmart.app.platform.search.fragment.all.SearchAllGoodsResultFragment;
import cn.walmart.app.platform.search.fragment.all.SearchAllHomeResultFragment;
import cn.walmart.app.platform.search.fragment.classify.DaoJiaSearchFragment;
import cn.walmart.app.platform.search.fragment.classify.GlobalSearchFragment;
import cn.walmart.app.platform.search.fragment.classify.ServiceSearchFragment;
import cn.walmart.app.popup.PromptPopup;
import cn.walmart.app.utils.CacheUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.recyclerView.itementity.SectionEntityImpl;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.ISupportFragment;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/4 0:06
 * @description : 预搜索页 (热门搜索、历史搜索)
 */
public class PlatformSearchFragment extends BaseFragment {

    public static final String FROM = "from";
    public static final String TAG_ID = "tag_id";
    public static final String CMS_TYPE = "cmsType";
    public static final String KEYWORD = "keyword";
    public static final String SEARCH_HINT = "searchHint";
    public static final String IS_NEW_UI = "isNewUi";

    @BindView(R.id.et_keyword)
    EditText mKeywordET;

    @BindView(R.id.rv_keyword_record)
    RecyclerView mKeywordRecordRV;

    @BindView(R.id.rv_keyword_vague)
    RecyclerView mKeywordVagueRV;

    @BindView(R.id.tv_search)
    TextView mTvSearch;

    KeywordItemAdapter mKeywordItemAdapter;

    List<SectionEntityImpl<String>> hotKeywordItems;
    List<SectionEntityImpl<String>> historyKeywordItems;

    //fragment容器
    private FrameLayout mFragmentContainer;
    private GoodsItemAdapter mGoodsItemAdapter;
    private FuzzySearchAdapter fuzzySearchAdapter = new FuzzySearchAdapter();

    // 从哪个页面进来的 (用于处理后续跳转页面)
    private String fromTag = "";
    // 往后传递的id
    private String fromId = "";
    private int cmsType;
    //从搜索页回来的
    private String keyWord;
    //cms业态带来的搜索提示文字
    private String searchHint;
    private boolean isNewUi;

    public static SupportFragment newInstance() {
        PlatformSearchFragment fragment = new PlatformSearchFragment();
        return fragment;
    }

    public static SupportFragment newInstance(String from) {
        PlatformSearchFragment fragment = new PlatformSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString(FROM, from);
        fragment.setArguments(bundle);
        return fragment;
    }


    public static SupportFragment newInstance(String from, String keyWord, boolean search) {
        PlatformSearchFragment fragment = new PlatformSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString(FROM, from);
        bundle.putString(KEYWORD, keyWord);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String from, String id) {
        PlatformSearchFragment fragment = new PlatformSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString(FROM, from);
        bundle.putString(TAG_ID, id);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String from, String id, boolean search, boolean isNewUi) {
        PlatformSearchFragment fragment = new PlatformSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString(FROM, from);
        bundle.putString(TAG_ID, id);
        bundle.putBoolean(IS_NEW_UI, isNewUi);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String from, String id, String keyWord, boolean search) {
        PlatformSearchFragment fragment = new PlatformSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString(FROM, from);
        bundle.putString(TAG_ID, id);
        bundle.putString(KEYWORD, keyWord);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String from, int cmsType, String searchHint, boolean hasSearchTxt) {
        PlatformSearchFragment fragment = new PlatformSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString(FROM, from);
        bundle.putInt(CMS_TYPE, cmsType);
        bundle.putString(SEARCH_HINT, searchHint);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SupportFragment newInstance(String from, int cmsType, String keyWord) {
        PlatformSearchFragment fragment = new PlatformSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString(FROM, from);
        bundle.putInt(CMS_TYPE, cmsType);
        bundle.putString(KEYWORD, keyWord);
        fragment.setArguments(bundle);
        return fragment;
    }


    private SearchViewModel viewModel;

    @Override
    protected int getLayoutId() {
        return R.layout.platform_search;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        Log.i("Alex", "onSupportVisible");
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_F3F5F6)
                .init();

        updateSearchHistory();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        EventBus.getDefault().register(this);

        if (getArguments() != null) {
            fromTag = getArguments().getString(FROM, "");
            fromId = getArguments().getString(TAG_ID, "");
            cmsType = getArguments().getInt(CMS_TYPE, 0);
            keyWord = getArguments().getString(KEYWORD);
            searchHint = getArguments().getString(SEARCH_HINT);
            isNewUi = getArguments().getBoolean(IS_NEW_UI);
        }

        if (!StringUtil.isEmpty(keyWord)) {
            mKeywordET.setText(keyWord);
            mKeywordET.setSelection(keyWord.length());
            mKeywordRecordRV.setVisibility(View.INVISIBLE);
            mKeywordVagueRV.setVisibility(View.VISIBLE);
            getSearchGoodsByKeyword(keyWord);
        }

        if (TextUtils.equals(HomeShopDetailsFragment.TAG, fromTag) || TextUtils.equals("ArrivalShopCmsFragment", fromTag)
                || TextUtils.equals("HomeShopAllCateFragment", fromTag)) {
            mKeywordET.setHint("搜索店铺内商品");
            mTvSearch.setVisibility(View.GONE);
        }

        mKeywordItemAdapter = new KeywordItemAdapter(null);
        mKeywordRecordRV.setVisibility(View.VISIBLE);
        mKeywordVagueRV.setVisibility(View.INVISIBLE);
        updateSearchHistory();
        mKeywordItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.tv_clear_search_record:
                    PromptPopup promptPopup = new PromptPopup(getContext());
                    promptPopup.setContent("是否清空历史记录？");
                    promptPopup.withConfirmClick(v -> {
                        deleteSearchHistoryListFromServer();
                        clearSearchHistoryList();
                        updateSearchHistory();
                    }, true);
                    promptPopup.showPopupWindow();
                    break;
                case R.id.tv_keyword:
                    doSearch(mKeywordItemAdapter.getItem(position).t);
                    break;
            }
        });

        mKeywordRecordRV.setLayoutManager(new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP));
        mKeywordRecordRV.setAdapter(mKeywordItemAdapter);

        mFragmentContainer = findViewById(R.id.fragment_container);

        //获取搜索文本
        if (!StringUtil.isEmpty(searchHint)) {
            mKeywordET.setHint(searchHint);
        } else {
            getWidgetsInfo();
        }

//        getHotSearchKeywords();

        getSearchHistoryListFromServer();

        mKeywordET.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    doSearch(mKeywordET.getText().toString().trim());
                    return true;
                }
                return false;
            }
        });
        mKeywordET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (TextUtils.isEmpty(s.toString())) {
                    mKeywordRecordRV.setVisibility(View.VISIBLE);
                    mKeywordVagueRV.setVisibility(View.INVISIBLE);
                } else {
                    mKeywordRecordRV.setVisibility(View.INVISIBLE);
                    mKeywordVagueRV.setVisibility(View.VISIBLE);
                    String keyword = s.toString();
                    fuzzySearchAdapter.setKey(keyword);
                    viewModel.fuzzySearch(PlatformSearchFragment.this, keyword);

//                    getSearchGoodsByKeyword(keyword);
                }
            }
        });


        mKeywordVagueRV.setLayoutManager(new LinearLayoutManager(requireContext()));
        mKeywordVagueRV.setAdapter(fuzzySearchAdapter);
        fuzzySearchAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                String key = fuzzySearchAdapter.getItem(i).keyword;
                doSearch(key);
                appendSearchHistory(key);
                hideSoftInput();
            }
        });

        viewModel.fuzzyKeys.observe(getViewLifecycleOwner(), data -> {
            if (mKeywordET.getText().toString().isEmpty()) {
                // 删除过快，清空结果
                fuzzySearchAdapter.setNewData(new ArrayList<>());
                return;
            }
            if (!ObjectUtils.isEmpty(data)) {
                mKeywordRecordRV.setVisibility(View.GONE);
                mKeywordVagueRV.setVisibility(View.VISIBLE);
                fuzzySearchAdapter.setNewData(data);
            }
        });

//        mGoodsItemAdapter = new GoodsItemAdapter(null);
//        mGoodsItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
//        mKeywordVagueRV.setAdapter(mGoodsItemAdapter);

//        mGoodsItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
//            ValuWordSearchBean item = mGoodsItemAdapter.getItem(position);
//            switch (view.getId()) {
//                case R.id.ly_item:
//                    //start(NewPlatformSearchResultFragment.newInstance(item.getKeyword()));
//                    //start(PlatformSearchResultFragment.newInstance(item.getKeyword()));
//                    doSearch(item.getKeyword());
//                    appendSearchHistory(item.getKeyword());
//                    hideSoftInput();
//                    break;
//            }
//        });

        showSoftInputFromWindow(_mActivity, mKeywordET);
    }

    @OnClick({R.id.iv_goback, R.id.tv_search})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_search:
                doSearch(mKeywordET.getText().toString().trim());
                break;
        }
    }

    //获取搜索文本
    private void getWidgetsInfo() {
        Log.i("Alex", "getWidgetsInfo");
        RetrofitClient.getInstance().getNewApiService()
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
                                mKeywordET.setHint(searchTxt);

                                if (TextUtils.equals(HomeShopDetailsFragment.TAG, fromTag) || TextUtils.equals("ArrivalShopCmsFragment", fromTag)
                                        || TextUtils.equals("HomeShopAllCateFragment", fromTag)) {
                                    mKeywordET.setHint("搜索店铺内商品");
                                    mTvSearch.setVisibility(View.GONE);
                                }
                                break;
                            }
                        }
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 获取热门搜素关键词
     */
//    @SuppressLint("CheckResult")
//    private void getHotSearchKeywords() {
//        Log.i("Alex", "getHotSearchKeywords");
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .getAdSource("3", ShareInfo.getInstance().getAreaCode(), "2100001", "searchword,hotword", "0", "A0000089C5A75B", "HOME")
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(hotwordSearchBean -> {
//                    Log.i("Alex", "getHotSearchKeywords2222");
//
//                    final List<SectionEntityImpl<String>> keywordItems = new ArrayList<>();
//
//                    historyKeywordItems = getHistoryKeywordList();
//                    if (!TextUtils.equals(HomeShopDetailsFragment.TAG, fromTag)) {
//                        hotKeywordItems = getHotKeywordList2(hotwordSearchBean.getHotword());
//                        keywordItems.addAll(hotKeywordItems);
//                    }
//                    keywordItems.addAll(historyKeywordItems);
//
//                    mKeywordItemAdapter.setNewData(keywordItems);
//
//
//                }, throwable -> {
//                    Timber.e(throwable, throwable.getMessage());
//
//                    showToast(throwable.getMessage());
//                });
//    }
    @SuppressLint("CheckResult")
    private void getSearchHistoryListFromServer() {
        Log.i("Alex", "getSearchHistoryListFromServer");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchHistoryList(50, 0, "38400000-8cf0-11bd-b23e-10b96e4ef00d")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<SearchHistoryEntity> historyEntityList = result.getData();
                    if (historyEntityList != null && !historyEntityList.isEmpty()) {
                        historyKeywordItems.clear();
                        historyKeywordItems.add(new SectionEntityImpl<>(true, "历史搜索"));
                        // server数据覆盖本地数据
                        clearSearchHistoryList();
                        for (SearchHistoryEntity keyword : result.getData()) {
                            historyKeywordItems.add(new SectionEntityImpl<>(keyword.keyword));
                            appendSearchHistory(keyword.keyword);
                        }
                    }
                    final List<SectionEntityImpl<String>> keywordItems = new ArrayList<>();
                    keywordItems.addAll(historyKeywordItems);
                    mKeywordItemAdapter.setNewData(keywordItems);
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    private void deleteSearchHistoryListFromServer() {
        Log.i("Alex", "deleteSearchHistoryListFromServer");
        RetrofitClient.getInstance()
                .getNewApiService()
                .deleteSearchHistoryList(50, 0, "38400000-8cf0-11bd-b23e-10b96e4ef00d")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    historyKeywordItems.clear();
                    clearSearchHistoryList();
                    mKeywordItemAdapter.setNewData(new ArrayList<>());
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    /**
     * 获取热门搜索内容数据
     */
    private List<SectionEntityImpl<String>> getHotKeywordList2(List<HotwordSearchBean.Hotword> hotWordList) {
        Log.i("Alex", "getHotKeywordList2");
        final List<SectionEntityImpl<String>> keywordList = new ArrayList<>();
        if (hotWordList != null) {
            if (hotWordList.size() > 0) {
                //无数据不需要添加标题
                keywordList.add(new SectionEntityImpl<>(true, "热门搜索"));
            }
            for (HotwordSearchBean.Hotword hotWord : hotWordList) {
                keywordList.add(new SectionEntityImpl<>(hotWord.getContent()));
            }
        }
        return keywordList;
    }

//    private List<SectionEntityImpl<String>> getHotKeywordList(List<NewWidgets> widgetsList) {
//        final List<SectionEntityImpl<String>> keywordList = new ArrayList<>();
//        if (widgetsList != null
//                && widgetsList.get(0) != null
//                && widgetsList.get(0).getParams() != null
//                && widgetsList.get(0).getParams().getPic() != null) {
//            final List<NewWidgets.ParamsBean.PicBean> pic = widgetsList.get(0).getParams().getPic();
//            if (pic != null && !pic.isEmpty()) {
//                keywordList.add(new SectionEntityImpl<>(true, "热门搜索"));
//                for (NewWidgets.ParamsBean.PicBean picBean : pic) {
//                    keywordList.add(new SectionEntityImpl<>(picBean.getLinkinfo()));
//                }
//            }
//        }
//
//        return keywordList;
//    }

    /**
     * 获取历史搜索数据 从sp中获取
     */
    private List<SectionEntityImpl<String>> getHistoryKeywordListFromLocal() {
        Log.i("Alex", "getHistoryKeywordList");
        List<SectionEntityImpl<String>> keywordList = new ArrayList<>();

        final String[] searchHistoryList = getSearchHistoryList();
        if (searchHistoryList != null && searchHistoryList.length != 0) {
            //无数据不需要添加标题
            keywordList.add(new SectionEntityImpl<>(true, "历史搜索"));
            for (String keyword : searchHistoryList) {
                keywordList.add(new SectionEntityImpl<>(keyword));
            }
        }

        return keywordList;
    }

    /**
     * 更新搜索历史的数据
     */
    private void updateSearchHistory() {
        Log.i("Alex", "updateSearchHistory");
        if (mKeywordItemAdapter != null) {
            List<SectionEntityImpl<String>> keywordItems = new ArrayList<>();

            historyKeywordItems = getHistoryKeywordListFromLocal();
            if (null != hotKeywordItems)
                keywordItems.addAll(hotKeywordItems);
            keywordItems.addAll(historyKeywordItems);

            mKeywordItemAdapter.setNewData(keywordItems);
        }
    }

    /**
     * 清空历史数据
     */
    private void clearSearchHistoryList() {
        Log.i("Alex", "clearSearchHistoryList");
        CacheUtil.removePrefs(getContext(), Constant.prefs.KEY_SEARCH_RECORD);
    }

    /**
     * 保存历史搜索的关键词
     */
    private void appendSearchHistory(String keyword) {
        Log.i("Alex", "appendSearchHistory");
        String history = CacheUtil.loadPrefsString(getContext()
                , Constant.prefs.KEY_SEARCH_RECORD, "");
        if (TextUtils.isEmpty(history)) {
            CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_SEARCH_RECORD, keyword);
        } else {
            history = history.replace(keyword + "|", "").replace(keyword, "");
            CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_SEARCH_RECORD, String.format("%s|%s", keyword, history));
        }
    }

    /**
     * 获取sp中的数据
     */
    private String[] getSearchHistoryList() {
        final String history = CacheUtil.loadPrefsString(getContext()
                , Constant.prefs.KEY_SEARCH_RECORD, "");
        if (TextUtils.isEmpty(history)) {
            return null;
        }
        return history.split("\\|");
    }

    /**
     * 执行搜索
     *
     * @param keyword 搜索关键词
     */
    private void doSearch(String keyword) {
        if (TextUtils.isEmpty(keyword)) {
            return;
        }

        Timber.i("Keyword: %s", keyword);

        hideSoftInput();

        appendSearchHistory(keyword);

        ISupportFragment preFragment = getPreFragment();
        start(SearchAllFragment.newInstance(keyword));
//        start(GoodsDetailFragment.newInstance("2411130000008703"));

        // 跳转搜索结果页
//        if ("supermarketHome".equals(fromTag)) {
//            //start(HomeSearchResultFragment.newInstance(keyword));
//            if (cmsType == ReleasePageBean.TYPE_MALL) {
//                if (preFragment instanceof SearchAllGoodsResultFragment) {
//                    start(SearchAllGoodsResultFragment.newInstance(3, keyword, "10"), SupportFragment.SINGLETASK);
//                } else {
//                    startWithPop(SearchAllGoodsResultFragment.newInstance(3, keyword, "10"));
//                }
//                //start(ServiceSearchFragment.newInstance(keyword));
//            } else if (cmsType == ReleasePageBean.TYPE_GLOBAL) {
//                if (preFragment instanceof SearchAllGoodsResultFragment) {
//                    start(SearchAllGoodsResultFragment.newInstance(2, keyword, "10"), SupportFragment.SINGLETASK);
//                } else {
//                    startWithPop(SearchAllGoodsResultFragment.newInstance(2, keyword, "10"));
//                }
//                //start(GlobalSearchFragment.newInstance(keyword,"",true,false));
//            } else if (cmsType == ReleasePageBean.TYPE_CHOICE) {
//                if (preFragment instanceof SearchAllGoodsResultFragment) {
//                    start(SearchAllGoodsResultFragment.newInstance(1, keyword, "10", true), SupportFragment.SINGLETASK);
//                } else {
//                    startWithPop(SearchAllGoodsResultFragment.newInstance(1, keyword, "10", true));
//                }
//                //start(GlobalSearchFragment.newInstance(keyword,"",false,true));
//            } else if (cmsType == ReleasePageBean.TYPE_SUPERMARKETS || cmsType == ReleasePageBean.TYPE_FOOD || cmsType == ReleasePageBean.TYPE_DRUG) {
//                //start(DaoJiaSearchFragment.newInstance(keyword));
//                if (preFragment instanceof SearchAllHomeResultFragment) {
//                    start(SearchAllHomeResultFragment.newInstance(keyword, "10"), SupportFragment.SINGLETASK);
//                } else {
//                    startWithPop(SearchAllHomeResultFragment.newInstance(keyword, "10"));
//                }
//            } else {
//                startWithPop(HomeShopDetailsSearchFragment.newInstance(fromId, keyword, cmsType));
//            }
//        } else if (TextUtils.equals(HomeShopDetailsFragment.TAG, fromTag)) {
//            // 类型 - 到家店铺
//            startWithPop(HomeShopDetailsSearchFragment.newInstance(fromId, keyword, cmsType));
//        } else if (TextUtils.equals("ArrivalShopCmsFragment", fromTag)) {
//            // 类型 - 到家店铺
//            if (preFragment instanceof HomeShopDetailsSearchFragment) {
//                start(HomeShopDetailsSearchFragment.newInstance(fromId, keyword, cmsType), SupportFragment.SINGLETASK);
//            } else {
//                startWithPop(YunShopDetailsSearchFragment.newInstance(fromId, keyword, cmsType, false));
//                //startWithPop(HomeShopDetailsSearchFragment.newInstance(fromId, keyword, cmsType));
//            }
//        } else if (TextUtils.equals("HomeShopAllCateFragment", fromTag)) {
//            // 类型 - 到家店铺
//            if (isNewUi) {
//                startWithPop(YunShopDetailsSearchFragment.newInstance(fromId, keyword, cmsType, true));
//            } else {
//                startWithPop(YunShopDetailsSearchFragment.newInstance(fromId, keyword, cmsType, false));
//                //startWithPop(HomeShopDetailsSearchFragment.newInstance(fromId, keyword, cmsType));
//            }
//        } else if ("supermarketGlobal".equals(fromTag)) {
//            start(GlobalSearchFragment.newInstance(keyword, fromId));
//        } else if ("periodAllGoodsFragment".equals(fromTag)) {
//            start(PeriodAllSearchResultFragment.newInstance(keyword, mPromotionIds));
//        } else if ("groupHomeFragment".equals(fromTag)) {
//            start(GroupHomeSearchResultFragment.newInstance(keyword, mPromotionIds, state));
//        } else {
//            if (preFragment instanceof NewPlatformSearchResultFragment) {
//                start(NewPlatformSearchResultFragment.newInstance(keyword), SupportFragment.SINGLETASK);
//            } else {
//                startWithPop(NewPlatformSearchResultFragment.newInstance(keyword));
//            }
//            //start(PlatformSearchResultFragment.newInstance(keyword));
//        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void saveSearchHistoryEvent(SaveSearchHistoryEvent event) {
        appendSearchHistory(event.keyword);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        EventBus.getDefault().unregister(this);
    }

    /**
     * 热门搜索、历史记录的适配器
     */
    class KeywordItemAdapter extends BaseSectionQuickAdapter<SectionEntityImpl<String>, BaseViewHolderExt> {
        public KeywordItemAdapter(List<SectionEntityImpl<String>> data) {
            super(R.layout.platform_search_item, R.layout.platform_search_section, data);
        }

        @Override
        protected void convertHead(BaseViewHolderExt helper, SectionEntityImpl<String> item) {
            final String section = item.header;
            helper.setText(R.id.tv_name, section)
                    .setVisible(R.id.tv_clear_search_record, true)
                    .addOnClickListener(R.id.tv_clear_search_record);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, SectionEntityImpl<String> item) {
            helper.setText(R.id.tv_keyword, item.t)
                    .addOnClickListener(R.id.tv_keyword);
        }
    }

    // 模糊搜索   需要添加请求头，规范中文编码格式
    @SuppressLint("CheckResult")
    private void getSearchGoodsByKeyword(String keyword) {
        Log.i("Alex", "getSearchGoodsByKeyword");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchValuList("2100001", "3", keyword)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(valuWordSearchBean -> {

//                    List<ValuWordSearchBean>  list = new ArrayList<>();
//                    ValuWordSearchBean bean = new ValuWordSearchBean();
//                    bean.setKeyword("得到的");
//                    bean.setCount(11);
//                    ValuWordSearchBean bean1 = new ValuWordSearchBean();
//                    bean1.setKeyword("ddddfd");
//                    bean1.setCount(32);
//                    list.add(bean);
//                    list.add(bean1);

                    mGoodsItemAdapter.setNewData(valuWordSearchBean);

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    class GoodsItemAdapter extends BaseQuickAdapter<ValuWordSearchBean, BaseViewHolderExt> {

        public GoodsItemAdapter(@Nullable @org.jetbrains.annotations.Nullable List<ValuWordSearchBean> data) {
            super(R.layout.platform_search_vague_item, data);
        }

        @Override
        protected void convert(@NonNull @NotNull BaseViewHolderExt helper, ValuWordSearchBean item) {
            helper.setText(R.id.tv_goods, item.getKeyword())
                    .setText(R.id.tv_goods_num, "约" + item.getCount() + "个结果")
                    .addOnClickListener(R.id.ly_item);
        }

    }

    /**
     * EditText获取焦点并显示软键盘
     */
    public void showSoftInputFromWindow(Activity activity, EditText editText) {
        editText.setFocusable(true);
        editText.setFocusableInTouchMode(true);
        editText.requestFocus();

        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.toggleSoftInput(InputMethodManager.SHOW_IMPLICIT, InputMethodManager.HIDE_NOT_ALWAYS);
    }

    private String mPromotionIds;

    public void setPromotionIds(String mPromotionIds) {
        this.mPromotionIds = mPromotionIds;
    }


    private int state;

    public void setState(int state) {
        this.state = state;
    }


}
