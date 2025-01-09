package cn.walmart.app.wemother.search.fragment;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseSectionQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexLine;
import com.google.android.flexbox.FlexWrap;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import cn.walmart.app.R;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstant;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.shop.shopdetails.fragment.HomeShopDetailsFragment;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemother.search.bean.HotwordSearchBean;
import cn.walmart.app.wemother.search.bean.SearchHistoryEntity;
import cn.walmart.app.wemother.search.bean.ValuWordSearchBean;
import cn.walmart.app.wemother.search.event.SaveSearchHistoryEvent;
import cn.walmart.app.wemother.search.widget.MaxLineFlexboxLayoutManager;
import cn.walmart.app.wemusercenter.dialog.PromptNewPopup;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.DeviceUtil;
import cn.walmart.app.wemutil.KeyboardUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemwidget.recyclerview.itementity.SectionEntityImpl;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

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

    private static final int REQUEST_CODE = 1028;

    @BindView(R.id.et_keyword)
    EditText mKeywordET;

    @BindView(R.id.rv_keyword_record)
    RecyclerView mKeywordRecordRV;

    @BindView(R.id.rv_keyword_vague)
    RecyclerView mKeywordVagueRV;

    @BindView(R.id.tv_search)
    TextView mTvSearch;

    KeywordItemAdapter mKeywordItemAdapter;

    //fragment容器
    private FrameLayout mFragmentContainer;
    private GoodsItemAdapter mGoodsItemAdapter;
    private final FuzzySearchAdapter fuzzySearchAdapter = new FuzzySearchAdapter();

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
    private boolean foldSearchKeywordList = true;

    private boolean layoutByClearHistory = false;

    private long startTime = 0;

    public static SupportFragment newInstance() {
        PlatformSearchFragment fragment = new PlatformSearchFragment();
        return fragment;
//        return ImproveOrderFragment.newInstanceTest();
    }

    public static SupportFragment newInstance(String from) {
        PlatformSearchFragment fragment = new PlatformSearchFragment();
        Bundle bundle = new Bundle();
        bundle.putString(FROM, from);
        fragment.setArguments(bundle);
        return fragment;
//        return ImproveOrderFragment.newInstanceTest();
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
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        startTime = System.currentTimeMillis();
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("is_newly_open", true);
        } catch (Exception e) {
        }
        Path path = new Path("", BuriedPointConstantPath.search, "", "", "", BuriedPointConstantPath.homePage, "", "");
        BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.browse_wxapp_page, BuriedPointConstant.browse_wxapp_page, jsonObject.toString(), path);
    }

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
        _getSearchHistoryListFromLocalAndRefreshUI();

        startTime = System.currentTimeMillis();
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("is_newly_open", false);
        } catch (Exception e) {
        }
        Path path = new Path("", BuriedPointConstantPath.search, "", "", "", BuriedPointConstantPath.homePage, "", "");

        BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.browse_wxapp_page, BuriedPointConstant.browse_wxapp_page, jsonObject.toString(), path);

    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        startTime = System.currentTimeMillis();
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("stay_time", System.currentTimeMillis() - startTime);
        } catch (Exception e) {
        }
        Path path = new Path("", BuriedPointConstantPath.search, "", "", "", BuriedPointConstantPath.homePage, "", "");
        BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.leave_wxapp_page, BuriedPointConstant.leave_wxapp_page, jsonObject.toString(), path);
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
        mKeywordItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.tv_clear_search_record:
                    new PromptNewPopup(getContext()).setImg()
                            .setTitle("提示")
                            .setContent("是否清空历史记录？")
                            .setLeftText("取消")
                            .setRightText("清空")
                            .setImgGone()
                            .withRightClick(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    layoutByClearHistory = true;
                                    clearSearchHistory();
                                    _getSearchHistoryListFromLocalAndRefreshUI();
                                }
                            })
                            .setOutSideDismiss(false)
                            .showPopupWindow();
                    break;
                case R.id.tv_keyword:
                    doSearch(mKeywordItemAdapter.getItem(position).t);

                    JSONObject jsonObject = new JSONObject();
                    try {
                        jsonObject.put("component_id", "latest_search");
                        jsonObject.put("component_name", "最近搜索");
                        jsonObject.put("keyword", mKeywordItemAdapter.getItem(position).t);
                    } catch (Exception e) {
                    }

                    Path path = new Path("", BuriedPointConstantPath.search, "", "", "", BuriedPointConstantPath.homePage, "", "");
                    BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_tap, BuriedPointConstant.name_tap_latest_search, jsonObject.toString(), path);
                    break;
                case R.id.iv_keyword_fold:
                    foldSearchKeywordList = false;
                    _getSearchHistoryListFromLocalAndRefreshUI();
                    break;
            }
        });
        MaxLineFlexboxLayoutManager flexboxLayoutManager = new MaxLineFlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP);
        mKeywordRecordRV.setLayoutManager(flexboxLayoutManager);
        flexboxLayoutManager.setOnLayoutCompletedListener(new MaxLineFlexboxLayoutManager.OnLayoutCompletedListener() {
            @Override
            public void onLayoutCompleted(RecyclerView.State state) {
                Log.d("Alex", "onLayoutCompleted");
                if (!layoutByClearHistory) {
                    showSoftInput(mKeywordET);
                    layoutByClearHistory = false;
                }
                if (!foldSearchKeywordList) {
                    if (mKeywordVagueRV.getVisibility() == View.INVISIBLE) {
                        mKeywordRecordRV.setVisibility(View.VISIBLE);
                    }
                    return;
                }
                int showItemCount = 0;
                int countLine = 3;
                List<FlexLine> flexLines = flexboxLayoutManager.getFlexLines();
                if (flexLines.size() <= 3) {//第一行item是header
                    if (mKeywordVagueRV.getVisibility() == View.INVISIBLE) {
                        mKeywordRecordRV.setVisibility(View.VISIBLE);
                    }
                    return;
                }
                for (FlexLine flexLine : flexLines) {
                    int itemCount = flexLine.getItemCount();
                    if (countLine <= 0) {
                        break;
                    }
                    countLine--;
                    showItemCount += itemCount;
                    // 处理每行的数量
                    Log.d("Alex", "Line item count: " + itemCount);
                }
                showItemCount -= 1;
                Log.d("Alex", "2 line item count = " + showItemCount);

                int finalShowItemCount = showItemCount;
                post(new Runnable() {
                    @Override
                    public void run() {
                        List<SectionEntityImpl<String>> keywordList = mKeywordItemAdapter.getData();
                        List<SectionEntityImpl<String>> keywordListNew = new ArrayList<>();
                        keywordListNew.addAll(keywordList.subList(0, finalShowItemCount));
                        keywordListNew.add(new SectionEntityImpl<>("展开"));
                        mKeywordItemAdapter.setNewData(keywordListNew);
                        if (mKeywordVagueRV.getVisibility() == View.INVISIBLE) {
                            mKeywordRecordRV.setVisibility(View.VISIBLE);
                        }
//                        keywordList.subList(finalShowItemCount, keywordList.size()).clear();
//                        mKeywordItemAdapter.notifyDataSetChanged();
                    }
                });
            }
        });

//        FlexboxLayoutManager layoutManager=new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP);
//        mKeywordRecordRV.setLayoutManager(layoutManager);
        mKeywordRecordRV.setAdapter(mKeywordItemAdapter);


        mFragmentContainer = findViewById(R.id.fragment_container);

        //获取搜索文本
        if (!StringUtil.isEmpty(searchHint)) {
            mKeywordET.setHint(searchHint);
        } else {
            getWidgetsInfo();
        }

        mKeywordET.setHighlightColor(getResources().getColor(R.color.high_light_color));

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
                if (key.equals("展开")) {
                    foldSearchKeywordList = false;
                    _getSearchHistoryListFromLocalAndRefreshUI();
                } else {
                    doSearch(key);
                    KeyboardUtils.hideSoftInput(mKeywordET);

                    JSONObject jsonObject = new JSONObject();
                    try {
                        jsonObject.put("component_id", "sugword_search");
                        jsonObject.put("component_name", "联想词搜索");
                        jsonObject.put("keyword", key);
                        jsonObject.put("element_index", i);
                        jsonObject.put("recommend_service", "");
                    } catch (Exception e) {
                    }

                    Path path = new Path("", BuriedPointConstantPath.search, "", "", "", BuriedPointConstantPath.homePage, "", "");
                    BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_tap, BuriedPointConstant.name_tap_sugword_search, jsonObject.toString(), path);
                }
            }
        });

        viewModel.fuzzyKeys.observe(getViewLifecycleOwner(), data -> {
            if (mKeywordET.getText().toString().isEmpty()) {
                // 删除过快，清空结果
                fuzzySearchAdapter.setNewData(new ArrayList<>());
                return;
            }
            mKeywordRecordRV.setVisibility(View.GONE);
            mKeywordVagueRV.setVisibility(View.VISIBLE);
            fuzzySearchAdapter.setNewData(data);

            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put("component_id", "sugword_search");
                jsonObject.put("component_name", "联想词搜索");
                jsonObject.put("keyword", mKeywordET.getText().toString());
                jsonObject.put("recommend_service", "");
            } catch (Exception e) {
            }

            Path path = new Path("", BuriedPointConstantPath.search, "", "", "", BuriedPointConstantPath.homePage, "", "");
            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_view, BuriedPointConstant.name_view_sugword_search, jsonObject.toString(), path);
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

        getSearchHistory();
    }

    @OnClick({R.id.iv_goback, R.id.tv_search})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_search:
                doSearch(mKeywordET.getText().toString().trim());
                JSONObject jsonObject = new JSONObject();
                try {
                    jsonObject.put("component_id", "manual_word_search");
                    jsonObject.put("component_name", "手动搜索");
                    jsonObject.put("keyword", mKeywordET.getText().toString().trim());
                } catch (Exception e) {
                }

                Path path = new Path("", BuriedPointConstantPath.search, "", "", "", BuriedPointConstantPath.homePage, "", "");
                BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_tap, BuriedPointConstant.name_tap__manual_word_search, jsonObject.toString(), path);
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
//                .getAdSource("3", ShareInfo.getInstance().getAreaCode(), "3000", "searchword,hotword", "0", "A0000089C5A75B", "HOME")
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
     * 执行搜索
     *
     * @param keyword 搜索关键词
     */

    private void doSearch(String keyword) {
        if (TextUtils.isEmpty(keyword)) {
            ToastUtil.alertCenter(requireContext(), "请输入搜索商品");
            return;
        }

        Timber.i("Keyword: %s", keyword);

        KeyboardUtils.hideSoftInput(mKeywordET);

        appendSearchHistoryToLocal(keyword);

        ISupportFragment preFragment = getPreFragment();
        startForResult(SearchAllFragment.newInstance(keyword), REQUEST_CODE);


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
//        appendSearchHistoryToLocal(event.keyword);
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
            if (item.t.equals("展开")) {
                helper.getView(R.id.tv_keyword).setVisibility(View.GONE);
                helper.getView(R.id.iv_keyword_fold).setVisibility(View.VISIBLE);
                helper.addOnClickListener(R.id.iv_keyword_fold);
            } else {
                helper.getView(R.id.tv_keyword).setVisibility(View.VISIBLE);
                helper.getView(R.id.iv_keyword_fold).setVisibility(View.GONE);
                helper.setText(R.id.tv_keyword, item.t);
                helper.addOnClickListener(R.id.tv_keyword);
            }
        }
    }

    // 模糊搜索   需要添加请求头，规范中文编码格式
    @SuppressLint("CheckResult")
    private void getSearchGoodsByKeyword(String keyword) {
        Log.i("Alex", "getSearchGoodsByKeyword");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchValuList("3000", "3", keyword)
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

    private String mPromotionIds;

    public void setPromotionIds(String mPromotionIds) {
        this.mPromotionIds = mPromotionIds;
    }


    private int state;

    public void setState(int state) {
        this.state = state;
    }

    //============搜索历史相关代码

    private void getSearchHistory() {
        if (AccountHelper.getInstance().isLogin()) {
            _getSearchHistoryListFromServerAndRefreshUI();
        } else {
            _getSearchHistoryListFromLocalAndRefreshUI();
        }
    }

    private void clearSearchHistory() {
        if (AccountHelper.getInstance().isLogin()) {
            _clearSearchHistoryListFromServerAndRefreshUI();
        } else {
            _clearSearchHistoryListFromLocalAndRefreshUI();
        }
    }

    @SuppressLint("CheckResult")
    private void _getSearchHistoryListFromServerAndRefreshUI() {
        Log.i("Alex", "getSearchHistoryListFromServer");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getSearchHistoryList(50, 0, DeviceUtil.getDeviceId(getContext()))
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    // 替换本地历史，然后显示本地数据
                    _setSearchHistoryToLocal(result.getData());
                    _getSearchHistoryListFromLocalAndRefreshUI();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    @Override
    public void onFragmentResult(int requestCode, int resultCode, Bundle data) {
        super.onFragmentResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            boolean clearKeyword = data.getBoolean(SearchAllFragment.RESULT_CLEAR_KEYWORD);
            if (clearKeyword) {
                mKeywordET.setText("");
            }
        }
    }

    /**
     * 节省网络请求，使用本地缓存的数据
     */
    private void _getSearchHistoryListFromLocalAndRefreshUI() {
        Log.i("Alex", "getHistoryKeywordListFromLocal");
        final String history = CacheUtil.loadPrefsString(getContext()
                , Constant.prefs.KEY_SEARCH_RECORD, "");
        if (TextUtils.isEmpty(history)) {
            findViewById(R.id.fragment_container).setBackgroundColor(0xFFFFFFFF);
            return;
        }
        final String[] searchHistoryList = history.split("\\|");
        if (searchHistoryList.length == 0) {
            findViewById(R.id.fragment_container).setBackgroundColor(0xFFFFFFFF);
            return;
        }
        findViewById(R.id.fragment_container).setBackgroundResource(R.drawable.shape_bg_white_top_co_12);
        List<SectionEntityImpl<String>> keywordList = new ArrayList<>();
        keywordList.add(new SectionEntityImpl<>(true, "最近搜索"));
        int count = 0;
        for (String keyword : searchHistoryList) {
            keywordList.add(new SectionEntityImpl<>(keyword));
            count++;
            if (count >= 10) {// 只展示10个
                break;
            }
        }
        if (mKeywordItemAdapter != null) {
            if (foldSearchKeywordList) {
                mKeywordRecordRV.setVisibility(View.INVISIBLE);
            }
            mKeywordItemAdapter.setNewData(keywordList);

            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put("component_id", "latest_search");
                jsonObject.put("component_name", "最近搜索");
            } catch (Exception e) {
            }

            Path path = new Path("", BuriedPointConstantPath.search, "", "", "", BuriedPointConstantPath.homePage, "", "");
            BuriedPointUtil.getInstance().addPoint(BuriedPointConstant.type_view, BuriedPointConstant.name_view_latest_search, jsonObject.toString(), path);
        }
    }

    @SuppressLint("CheckResult")
    private void _clearSearchHistoryListFromServerAndRefreshUI() {
        Log.i("Alex", "clearSearchHistoryListFromServer");
        RetrofitClient.getInstance()
                .getNewApiService()
                .deleteSearchHistoryList(10, 0, DeviceUtil.getDeviceId(getContext()))
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    _clearSearchHistoryListFromLocalAndRefreshUI();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    showToast(throwable.getMessage());
                });
    }

    /**
     * 清空历史数据
     */
    private void _clearSearchHistoryListFromLocalAndRefreshUI() {
        Log.i("Alex", "_clearSearchHistoryListFromLocal");
        CacheUtil.removePrefs(getContext(), Constant.prefs.KEY_SEARCH_RECORD);
        if (mKeywordItemAdapter != null) {
            mKeywordItemAdapter.setNewData(new ArrayList<>());
        }
    }

    /**
     * 保存历史搜索的关键词
     */
    private void appendSearchHistoryToLocal(String keyword) {
        Log.i("Alex", "appendSearchHistoryToLocal");
        String history = CacheUtil.loadPrefsString(getContext()
                , Constant.prefs.KEY_SEARCH_RECORD, "");
        if (TextUtils.isEmpty(history)) {
            CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_SEARCH_RECORD, keyword);
        } else {
            history = history.replace(keyword + "|", "").replace(keyword, "");
            CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_SEARCH_RECORD, String.format("%s|%s", keyword, history));
        }
    }

    private void _setSearchHistoryToLocal(List<SearchHistoryEntity> data) {
        Log.i("Alex", "_setSearchHistoryToLocal");
        StringBuilder sb = new StringBuilder();
        for (SearchHistoryEntity entity : data) {
            sb.append(entity.keyword);
            sb.append("|");
        }
        CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_SEARCH_RECORD, sb.toString());
    }

}
