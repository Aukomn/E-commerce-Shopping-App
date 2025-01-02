package cn.walmart.app.wemother.search.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import com.gyf.immersionbar.ImmersionBar;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemother.search.event.RefreshSearchResultEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.Nullable;

import org.greenrobot.eventbus.EventBus;

import butterknife.BindView;
import butterknife.OnClick;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * @author : SongZhiFei
 * @version : 1.0
 * @date : 2021/7/16 0:52
 * @description : 平台搜索结果页 - 容器
 */
public class PlatformSearchResultFragment extends BaseFragment {

    private static final String EXTRA_NAVCATEGORYIDS = "navCategoryIds";
    private static final String EXTRA_KEY_WORD = "keyword";

    private static final int SEARCH_ALL = 0;
    private static final int SEARCH_JISUDA = 1;
    private static final int SEARCH_YOUXUAN = 2;
    private static final int SEARCH_QUANQIU = 3;

    @BindView(R.id.et_keyword)
    EditText mKeywordTV;

    @BindView(R.id.tv_all)
    TextView mTvAll;

    @BindView(R.id.speed_up_text)
    TextView mTvSpeed;

    @BindView(R.id.preferred_life_text)
    TextView mTvYouXuan;

    @BindView(R.id.global_shopping_text)
    TextView mTvGlobal;

//    @BindView(R.id.ly_pull_refresh)
//    SmartRefreshLayout mRefreshLy;
//
//    @BindView(R.id.rv_goods_list)
//    RecyclerView mGoodsListRV;

    //分类选择项
//    ChoiceScreenFragment screenFragment;

    //分类弹窗
//    private HomeScreenPopupItem screenPopup;


    Map<Integer, SupportFragment> mFragments;
    List<TextView> mLabel;

    // 搜索类型
    private String navCategoryIds = "";
    // 搜索字段
    private String mKeyword = "";

//    static final int PAGE_SIZE = 100;
//    int page = 1;
//    GoodsItemAdapter mGoodsItemAdapter;

    public static SupportFragment newInstance(String keyword) {
        return newInstance("", keyword);
    }

    public static SupportFragment newInstance(String navCategoryIds, String keyword) {
        PlatformSearchResultFragment fragment = new PlatformSearchResultFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_NAVCATEGORYIDS, navCategoryIds);
        bundle.putString(EXTRA_KEY_WORD, keyword);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.platform_search_result;
    }

    @Override
    public void onCreate(@Nullable @org.jetbrains.annotations.Nullable Bundle bundle) {
        super.onCreate(bundle);
        navCategoryIds = getArguments().getString(EXTRA_NAVCATEGORYIDS);
        mKeyword = getArguments().getString(EXTRA_KEY_WORD);
    }

    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

//        screenFragment = findViewById(R.id.overall_choice_screen);
//        screenPopup = findViewById(R.id.screen_popup);
//        screenFragment.setScreenPopup(screenPopup);

        if (!TextUtils.isEmpty(mKeyword)) {
            mKeywordTV.setText(mKeyword);
        }

        mKeywordTV.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String string = mKeywordTV.getText().toString();
                    if (!TextUtils.isEmpty(string)){
                        EventBus.getDefault().post(new RefreshSearchResultEvent(string));
                    }
                    return true;
                }
                return false;
            }
        });

        mFragments = getFragments();
        mLabel = getTextLabel();
        mLabel.get(0).setTextColor(Color.parseColor("#FF4050"));
        loadMultipleRootFragment(R.id.ly_container, SEARCH_ALL
                , mFragments.get(SEARCH_ALL)
                , mFragments.get(SEARCH_JISUDA)
                , mFragments.get(SEARCH_YOUXUAN)
                , mFragments.get(SEARCH_QUANQIU));

//        mRefreshLy.setEnableRefresh(true);
//        mRefreshLy.setOnRefreshListener(refreshLayout -> {
//            page = 1;
//
//            getSearchGoodsByKeyword(keyword);
//        });
//
//        mGoodsItemAdapter = new GoodsItemAdapter(null);
//        mGoodsItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
//        mGoodsItemAdapter.setOnItemChildClickListener((adapter, view, position) -> {
//            final GoodsSearchBean.ProductList item = mGoodsItemAdapter.getItem(position);
//            switch (view.getId()) {
//                case R.id.ly_item:
//                    //start(PlatformGoodsDetailFragment.newInstance(item.getMpId()));
//                    start(new HomeGoodsDetailFragment());
//                    break;
//                case R.id.iv_add_to_cart:
//                    addGoodsToCart(item.getMpId());
//                    break;
//            }
//        });
//
//        mGoodsListRV.setLayoutManager(new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL));
//        if (mGoodsListRV.getItemDecorationCount() == 0) {
//            mGoodsListRV.addItemDecoration(new GridItemDecoration.Builder(getContext())
//                    .horSize(getResources().getDimensionPixelSize(R.dimen.dp_8))
//                    .verSize(getResources().getDimensionPixelSize(R.dimen.dp_8))
//                    .showLastDivider(false)
//                    .build());
//        }
//        mGoodsListRV.setAdapter(mGoodsItemAdapter);
//
//        getSearchGoodsByKeyword(keyword);
    }

    @OnClick({R.id.iv_goback, R.id.et_keyword, R.id.tv_all, R.id.speed_up, R.id.preferred_life, R.id.global_shopping,R.id.tv_search})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_search:
                String string = mKeywordTV.getText().toString();
                if (!TextUtils.isEmpty(string)){
                    EventBus.getDefault().post(new RefreshSearchResultEvent(string));
                }
                break;
            case R.id.et_keyword:
//                pop();
                break;
            case R.id.tv_all:
                // 全部
                changeFragment(0);
                break;
            case R.id.speed_up:
                // 极速达
                changeFragment(1);
                break;
            case R.id.preferred_life:
                // 优选生活
                changeFragment(2);
                break;
            case R.id.global_shopping:
                // 全球购
                changeFragment(3);
                break;
        }
    }

    private void changeFragment(int position) {
        showHideFragment(mFragments.get(position));
        for (int i = 0; i < mLabel.size(); i++) {
            if (i == position) {
                mLabel.get(i).setTextColor(Color.parseColor("#FF4050"));
            } else {
                mLabel.get(i).setTextColor(Color.parseColor("#333333"));
            }
        }
    }

    private List<TextView> getTextLabel() {
        final List<TextView> list = new ArrayList<>();
        list.add(mTvAll);
        list.add(mTvSpeed);
        list.add(mTvYouXuan);
        list.add(mTvGlobal);
        return list;
    }

    private Map<Integer, SupportFragment> getFragments() {
        LinkedHashMap<Integer, SupportFragment> map = new LinkedHashMap<>();
        map.put(SEARCH_ALL, SearchAllFragment.newInstance(navCategoryIds, mKeyword));
        map.put(SEARCH_JISUDA, SearchJiSuFragment.newInstance(navCategoryIds, mKeyword));
        map.put(SEARCH_YOUXUAN, SearchYouXuanFragment.newInstance(navCategoryIds, mKeyword));
        map.put(SEARCH_QUANQIU, SearchAllFragment.newInstance(navCategoryIds, mKeyword,true,false));
        return map;
    }

//    private void getSearchGoodsByKeyword(String keyword){
//        RetrofitClient.getInstance()
//                .getNewApiService()
//                .getSearchList("3000","10","1","20","3","310101","",keyword)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(searchResult -> {
//                    mRefreshLy.finishRefresh();//完成刷新
//
//                    final List<GoodsSearchBean.ProductList> itemList = searchResult.getProductList();
//
//                    mGoodsItemAdapter.setNewData(itemList);
//
//                }, throwable -> {
//                    Timber.e(throwable, throwable.getMessage());
//
//                    showToast(throwable.getMessage());
//                });
//    }

//    @SuppressLint("CheckResult")
//    private void addGoodsToCart(long mapId) {
//        showLoading();
//
//        Map<String, Object> options = new HashMap<>();
//        options.put("areaCode",ShareInfo.getInstance().getAreaCode());
//        options.put("num","1");
//        options.put("lang","zh_CN");
//        options.put("platformId","3");
//        options.put("describeType","0");
//        options.put("mpId",mapId);
//
//        RetrofitClient.getInstance().getNewApiService()
//                .addCart(options)
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(result -> {
//                    hideLoading();
//                    if(result.getCode() == 0){
//                        ToastUtil.alert(getContext(),"添加成功");
//                    }else {
//                        ToastUtil.alert(getContext(),result.getMessage());
//                    }
//
//                }, throwable -> {
//                    hideLoading();
//                    Timber.e(throwable, throwable.getMessage());
//                });
//    }

//    class GoodsItemAdapter extends BaseQuickAdapter<GoodsSearchBean.ProductList, BaseViewHolderExt> {
//
//        public GoodsItemAdapter(@Nullable List<GoodsSearchBean.ProductList> data) {
//            super(R.layout.platform_search_result_item, data);
//        }
//
//        @Override
//        protected void convert(@NonNull BaseViewHolderExt helper, GoodsSearchBean.ProductList item) {
//            helper.loadImage(R.id.iv_goods_picture, getContext(), item.getPicUrl())
//                    .setTextFormatPrice(R.id.tv_price, item.getPrice())
//                    .setTextFormatPriceStrickout(R.id.tv_price2, item.getMarketPrice())
//                    .setText(R.id.tv_goods_title, item.getName())
//                    .addOnClickListener(R.id.ly_item, R.id.iv_add_to_cart);
//        }
//    }

}
