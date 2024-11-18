package com.yijiago.ecstore.group.fragment;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.azhon.appupdate.utils.LogUtil;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.flyco.tablayout.listener.OnTabSelectListener;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpObserver;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.ShareInfoBean;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.group.bean.CommunityGrouponCategoryBean;
import com.yijiago.ecstore.group.bean.GroupBannerBean;
import com.yijiago.ecstore.group.widget.GroupBannerLayoutView;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.fragment.PlatformSearchFragment;
import com.yijiago.ecstore.popup.GroupClassificationPopup;
import com.yijiago.ecstore.popup.PeriodCatePopup;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.BadgeValueTextView;
import com.yijiago.ecstore.widget.tabBar.ScrollerTabLayout;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.viewpager.adapter.QuickPagerAdapter;
import com.youth.banner.Banner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

import com.yijiago.ecstore.widget.AutofitViewPager;

/**
 * 活动页-联盛团首页 (正在开团 开团预告)
 * 包含两个子fragment:
 * 通过参数判断是否开团：1.正在开团 0：预计开团
 * <p>
 * 页面接口：
 * 1、获取分享信息 api/share/shareInfo 注意：获取分享的shareCode,该值在团期分享的接口中依然使用
 * 2、联盛团头部banner ad-whale-web/dolphin/getAdSource
 * 3、联盛团分享图片 /api/sharePosters/getGroupListShare
 * <p>
 * 页面布局结构：
 * 1、NestedScrollView 嵌套 ViewPager,ViewPager 中的fragment使用RecyclerView加载数据
 * <p>
 * 联盛团团期分享：
 * 1、分享海报的图片链接来源 ad-whale-web/dolphin/getAdSource 接口中imageUrl字段值
 */
public class GroupHomeFragment extends BaseFragment {
    @BindView(R.id.ll_container)
    RelativeLayout llContainer;

    @BindView(R.id.ly_banner)
    Banner lyBanner;

    @BindView(R.id.cbl_banner)
    GroupBannerLayoutView cblBanner;

    @BindView(R.id.cbl_banner_card)
    CardView cblBannerCard;

    @BindView(R.id.ly_tab_bar)
    ScrollerTabLayout lyTabBar;

    @BindView(R.id.vp_list)
    AutofitViewPager mVpList;

    @BindView(R.id.scroll_view)
    NestedScrollView stickyScrollView;

    /*@BindView(R.id.scroll_view)
    CustomNestedScrollView scrollView;*/

    @BindView(R.id.iv_return_top)
    ImageView ivReturnTop;

    @BindView(R.id.et_keyword)
    TextView etKeyword;
    @BindView(R.id.et_keyword_bottom)
    TextView et_keyword_bottom;
    @BindView(R.id.et_keyword_title)
    TextView etKeywordTitle;


    @BindView(R.id.group_open_group)
    TextView groupOpenGroup;

    @BindView(R.id.group_group_forecast)
    TextView groupGroupForecast;

    @BindView(R.id.group_open_linear)
    LinearLayout groupOpenLinear;

    @BindView(R.id.ll_searc_title)
    LinearLayout llSearcTitle;

    @BindView(R.id.ll_search)
    LinearLayout llSearch;

    @BindView(R.id.ll_search_top)
    LinearLayout ll_search_top;

    @BindView(R.id.ly_search_bar_linear)
    LinearLayout ly_search_bar_linear;

    @BindView(R.id.ly_tab_bar_linear)
    LinearLayout lyTabBarLinear;

    @BindView(R.id.ly_tab_bar_title_linear)
    LinearLayout lyTabBarTitleLinear;

    @BindView(R.id.ll_ll_search)
    LinearLayout ll_ll_search;

    @BindView(R.id.ly_tab_title_bar)
    ScrollerTabLayout lyTabBarTitle;
    @BindView(R.id.tv_pre_comment_badge)
    BadgeValueTextView tvPreCommentBadge;

    @BindView(R.id.group_muen_image)
    ImageView groupMuenImage;

    @BindView(R.id.group_muen_title_image)
    ImageView groupMuenTitleImage;

    @BindView(R.id.group_open_underline)
    View group_open_underline;

    @BindView(R.id.group_close_underline)
    View group_close_underline;


    private static ShareInfoBean mShareInfo;


    private GroupClassificationPopup groupClassificationPopup;

    GroupHomeFragment mGroupHomeFragment;

    /**
     * 分享的url
     */
    private String shareImageUrl = "";
    /**
     * 分享id
     */
    private String shareHermesId = "";

    /**
     * 分享弹框
     */
    private ShareNavPopup mShareNavPopup;


    /**
     * 初始化筛选的view
     */


    int height;
    int searchTopHeight;
    public List<Fragment> fragments;

    private String grouponCategoryId = "";

    private int getCount;


    private List<CommunityGrouponCategoryBean.DataDTO> dataDTOList = new ArrayList<>();

    private boolean active = true;


    private int getSelectPstion = 0;

    boolean isYuGao;
    String cateId;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_group_home;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        initView();
        getShareInfo();
        getWidgetsInfo(true);
        getCommunityGrouponCategory(active);
        getWidgetsInfo();
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void initView() {
        mGroupHomeFragment = new GroupHomeFragment();
        ArrayList<CustomTabEntity> titles = getTabEntities();
        fragments = getFragments(titles);
        groupOpenGroup.setTextColor(getContext().getResources().getColor(R.color.color_ff2942));
        groupGroupForecast.setTextColor(getContext().getResources().getColor(R.color.color_222222));
        group_open_underline.setVisibility(View.VISIBLE);
        group_close_underline.setVisibility(View.GONE);
        if(ll_search_top != null){
            searchTopHeight = ll_search_top.getMeasuredHeight();
        }

        groupMuenTitleImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                groupClassificationPopup = new GroupClassificationPopup(getContext(), mGroupHomeFragment, dataDTOList, getSelectPstion);
                groupClassificationPopup.mCallBack = new GroupClassificationPopup.CallBack() {
                    @Override
                    public void callBack(CommunityGrouponCategoryBean.DataDTO children, int pstion) {
                        getSelectPstion = pstion;
                        lyTabBar.notifyDataSetChanged();
                        lyTabBarTitle.notifyDataSetChanged();
                        lyTabBar.setCurrentTab(pstion);
                        lyTabBarTitle.setCurrentTab(pstion);

                        lyTabBarTitle.setCurrentTab(pstion, true);
                        lyTabBar.setCurrentTab(pstion, true);
                        if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
                            Fragment fragment = fragments.get(mVpList.getCurrentItem());
                            GroupHomeSubFragment subFragment = null;
                            if (fragment instanceof GroupHomeSubFragment) {
                                subFragment = (GroupHomeSubFragment) fragment;
                            }
                            if (subFragment != null) {
                                int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                                grouponCategoryId = children.getId();
                                subFragment.grouponCategoryId = grouponCategoryId;
                                subFragment.page = 1;
                                subFragment.getWidgetsInfo(status, grouponCategoryId);
                            }
                        }
                    }
                };


                groupClassificationPopup.showPopupWindow(lyTabBarTitleLinear);
                setShowBottomUi();
                groupClassificationPopup.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
                    @Override
                    public void onDismiss() {
                        setDismissBottomUi();
                    }
                });
            }
        });


        groupMuenImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                groupClassificationPopup = new GroupClassificationPopup(getContext(), mGroupHomeFragment, dataDTOList, getSelectPstion);
                groupClassificationPopup.mCallBack = new GroupClassificationPopup.CallBack() {
                    @Override
                    public void callBack(CommunityGrouponCategoryBean.DataDTO children, int pstion) {
                        getSelectPstion = pstion;
                        lyTabBar.notifyDataSetChanged();
                        lyTabBarTitle.notifyDataSetChanged();
                        lyTabBar.setCurrentTab(pstion);
                        lyTabBarTitle.setCurrentTab(pstion);

                        lyTabBarTitle.setCurrentTab(pstion, true);
                        lyTabBar.setCurrentTab(pstion, true);

                        if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
                            Fragment fragment = fragments.get(mVpList.getCurrentItem());
                            GroupHomeSubFragment subFragment = null;
                            if (fragment instanceof GroupHomeSubFragment) {
                                subFragment = (GroupHomeSubFragment) fragment;
                            }
                            if (subFragment != null) {
                                int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                                grouponCategoryId = children.getId();
                                subFragment.grouponCategoryId = grouponCategoryId;
                                subFragment.page = 1;
                                subFragment.getWidgetsInfo(status, grouponCategoryId);
                            }
                        }
                    }
                };
                groupClassificationPopup.showPopupWindow(lyTabBarLinear);
                setShowTopUi();
                groupClassificationPopup.setOnDismissListener(new BasePopupWindow.OnDismissListener() {
                    @Override
                    public void onDismiss() {
                        setDismissTopUi();
                    }
                });
            }
        });


        lyTabBar.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                lyTabBarTitle.setScrollX(scrollX);
            }
        });

        lyTabBarTitle.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                lyTabBar.setScrollX(scrollX);
            }
        });

        lyTabBar.setOnTabSelectListener(new OnTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                //刷新tab选中状态
                lyTabBar.notifyDataSetChanged();
                lyTabBarTitle.notifyDataSetChanged();
                lyTabBar.setCurrentTab(position);
                lyTabBarTitle.setCurrentTab(position);
                if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
                    Fragment fragment = fragments.get(mVpList.getCurrentItem());
                    GroupHomeSubFragment subFragment = null;
                    if (fragment instanceof GroupHomeSubFragment) {
                        subFragment = (GroupHomeSubFragment) fragment;
                    }
                    if (subFragment != null) {
                        int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                        grouponCategoryId = dataDTOList.get(position).getId();
                        subFragment.grouponCategoryId = grouponCategoryId;
                        subFragment.page = 1;
                        subFragment.getWidgetsInfo(status, grouponCategoryId);

                    }
                }
            }

            @Override
            public void onTabReselect(int position) {

            }
        });


        lyTabBarTitle.setOnTabSelectListener(new OnTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                lyTabBar.notifyDataSetChanged();
                lyTabBarTitle.notifyDataSetChanged();
                lyTabBar.setCurrentTab(position);
                lyTabBarTitle.setCurrentTab(position);
                if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
                    Fragment fragment = fragments.get(mVpList.getCurrentItem());
                    GroupHomeSubFragment subFragment = null;
                    if (fragment instanceof GroupHomeSubFragment) {
                        subFragment = (GroupHomeSubFragment) fragment;
                    }
                    if (subFragment != null) {
                        int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                        grouponCategoryId = dataDTOList.get(position).getId();
                        subFragment.grouponCategoryId = grouponCategoryId;
                        subFragment.page = 1;
                        subFragment.getWidgetsInfo(status, grouponCategoryId);
                    }
                }


            }

            @Override
            public void onTabReselect(int position) {

            }
        });


        stickyScrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (groupOpenLinear != null & llSearch != null & lyTabBarTitleLinear != null & lyTabBarLinear != null) {
                    if (dataDTOList.size() == 0 || dataDTOList == null) {
                        llSearch.setVisibility(View.VISIBLE);
                        lyTabBarTitleLinear.setVisibility(View.GONE);
                        lyTabBarLinear.setVisibility(View.GONE);

                        if (scrollY == 0) {
                            llSearch.setVisibility(View.VISIBLE);
                            ll_ll_search.setVisibility(View.GONE);
                            setDefaultUi();
                        } else {
                            llSearch.setVisibility(View.VISIBLE);
                            ll_ll_search.setVisibility(View.VISIBLE);
                            setGlideUi(false);
                        }

                        if (scrollY > oldScrollY) {
                            ll_ll_search.setVisibility(View.GONE);
                            setSlideUpUi(false);
                        }

                    } else {
                        if (scrollY == 0) {
                            llSearch.setVisibility(View.VISIBLE);
                            lyTabBarTitleLinear.setVisibility(View.GONE);
                            lyTabBarLinear.setVisibility(View.VISIBLE);
                            ll_ll_search.setVisibility(View.GONE);
                            setDefaultUi();
                        } else if (scrollY > height) {
                            llSearch.setVisibility(View.VISIBLE);
                            if(scrollY > height + searchTopHeight){
                                lyTabBarTitleLinear.setVisibility(View.VISIBLE);
                            }
                            lyTabBarLinear.setVisibility(View.VISIBLE);
                            ll_ll_search.setVisibility(View.VISIBLE);
                            setGlideUi(true);
                        } else {
                            ll_ll_search.setVisibility(View.GONE);
                            llSearch.setVisibility(View.VISIBLE);
                            lyTabBarTitleLinear.setVisibility(View.GONE);
                            lyTabBarLinear.setVisibility(View.VISIBLE);
                            setGlideUi(true);
                        }

                        if (scrollY > oldScrollY) {
                            if(scrollY > height + searchTopHeight){
                                lyTabBarTitleLinear.setVisibility(View.VISIBLE);
                            }
                            ll_ll_search.setVisibility(View.GONE);
                            setSlideUpUi(true);
                        }

                    }

                    //https://github.com/CymChad/BaseRecyclerViewAdapterHelper/issues/1954
                    //https://www.jianshu.com/p/7194f79819cb
                    //https://github.com/CymChad/BaseRecyclerViewAdapterHelper/issues/1821
                    //用scroll滑动来加载下一页
                    if (scrollY > 0 && scrollY == (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) {
                        onLoadMoreRequested();
                    }
                }
            }
        });


        groupOpenGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                mVpList.setCurrentItem(0);
                groupOpenGroup.setTextColor(getContext().getResources().getColor(R.color.color_ff2942));
                groupGroupForecast.setTextColor(getContext().getResources().getColor(R.color.color_222222));
                group_open_underline.setVisibility(View.VISIBLE);
                group_close_underline.setVisibility(View.GONE);

//                if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
//                    Fragment fragment = fragments.get(mVpList.getCurrentItem());
//                    GroupHomeSubFragment subFragment = null;
//                    if (fragment instanceof GroupHomeSubFragment) {
//                        subFragment = (GroupHomeSubFragment) fragment;
//                    }
//                    if (subFragment != null) {
//                        subFragment.grouponCategoryId = grouponCategoryId;
//                        int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
//                        subFragment.page = 1;
//                        subFragment.getWidgetsInfo(status, grouponCategoryId);
//                    }
//                }


            }
        });
        groupGroupForecast.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mVpList.setCurrentItem(1);
                groupGroupForecast.setTextColor(getContext().getResources().getColor(R.color.color_ff2942));
                groupOpenGroup.setTextColor(getContext().getResources().getColor(R.color.color_222222));
                group_open_underline.setVisibility(View.GONE);
                group_close_underline.setVisibility(View.VISIBLE);
//                if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
//                    Fragment fragment = fragments.get(mVpList.getCurrentItem());
//                    GroupHomeSubFragment subFragment = null;
//                    if (fragment instanceof GroupHomeSubFragment) {
//                        subFragment = (GroupHomeSubFragment) fragment;
//                    }
//                    if (subFragment != null) {
//                        subFragment.grouponCategoryId = grouponCategoryId;
//                        int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
//                        subFragment.page = 1;
//                        subFragment.getWidgetsInfo(status, grouponCategoryId);
//                    }
//                }

            }
        });


        mVpList.setOffscreenPageLimit(2);

        mVpList.setAdapter(new

                QuickPagerAdapter(getChildFragmentManager(), fragments));


        etKeyword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String promotionIds = "";
                if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
                    Fragment fragment = fragments.get(mVpList.getCurrentItem());
                    GroupHomeSubFragment subFragment = null;
                    if (fragment instanceof GroupHomeSubFragment) {
                        subFragment = (GroupHomeSubFragment) fragment;
                    }
                    if (subFragment != null) {
                        promotionIds = subFragment.getCurrentPromotionIds();
                    }
                    SupportFragment platformSearchFragment = PlatformSearchFragment.newInstance("groupHomeFragment");
                    ((SupportFragment) getParentFragment()).start(platformSearchFragment);
                    if (platformSearchFragment instanceof PlatformSearchFragment) {
                        ((PlatformSearchFragment) platformSearchFragment).setPromotionIds(promotionIds);
                        int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                        ((PlatformSearchFragment) platformSearchFragment).setState(status);
                    }
                }
            }
        });
        et_keyword_bottom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String promotionIds = "";
                if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
                    Fragment fragment = fragments.get(mVpList.getCurrentItem());
                    GroupHomeSubFragment subFragment = null;
                    if (fragment instanceof GroupHomeSubFragment) {
                        subFragment = (GroupHomeSubFragment) fragment;
                    }
                    if (subFragment != null) {
                        promotionIds = subFragment.getCurrentPromotionIds();
                    }
                    SupportFragment platformSearchFragment = PlatformSearchFragment.newInstance("groupHomeFragment");
                    ((SupportFragment) getParentFragment()).start(platformSearchFragment);
                    if (platformSearchFragment instanceof PlatformSearchFragment) {
                        ((PlatformSearchFragment) platformSearchFragment).setPromotionIds(promotionIds);
                        int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                        ((PlatformSearchFragment) platformSearchFragment).setState(status);
                    }
                }
            }
        });
        etKeywordTitle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String promotionIds = "";
                if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
                    Fragment fragment = fragments.get(mVpList.getCurrentItem());
                    GroupHomeSubFragment subFragment = null;
                    if (fragment instanceof GroupHomeSubFragment) {
                        subFragment = (GroupHomeSubFragment) fragment;
                    }
                    if (subFragment != null) {
                        promotionIds = subFragment.getCurrentPromotionIds();
                    }
                    SupportFragment platformSearchFragment = PlatformSearchFragment.newInstance("groupHomeFragment");
                    start(platformSearchFragment);
                    if (platformSearchFragment instanceof PlatformSearchFragment) {
                        ((PlatformSearchFragment) platformSearchFragment).setPromotionIds(promotionIds);
                        int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                        ((PlatformSearchFragment) platformSearchFragment).setState(status);
                    }
                }
            }
        });


//
//        etKeyword.setOnEditorActionListener(new TextView.OnEditorActionListener() {
//            @Override
//            public boolean onEditorAction(TextView textView, int actionId, KeyEvent keyEvent) {
//                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
//                    String promotionIds = "";
//                    if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
//                        Fragment fragment = fragments.get(mVpList.getCurrentItem());
//                        GroupHomeSubFragment subFragment = null;
//                        if (fragment instanceof GroupHomeSubFragment) {
//                            subFragment = (GroupHomeSubFragment) fragment;
//                        }
//                        if (subFragment != null) {
//                            promotionIds = subFragment.getCurrentPromotionIds();
//                        }
//                    }
//                    //执行对应的操作
//                    hideSoftInput();
//                    int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
//                    GroupHomeSearchResultFragment fragment = GroupHomeSearchResultFragment.newInstance(textView.getText().toString().trim(), promotionIds, status);
//                    fragment.setParentFragment((SupportFragment) getParentFragment());
//                    ((SupportFragment) getParentFragment()).start(fragment);
//                    return true;
//                }
//                return false;
//            }
//        });
//
//        etKeywordTitle.setOnEditorActionListener(new TextView.OnEditorActionListener() {
//            @Override
//            public boolean onEditorAction(TextView textView, int actionId, KeyEvent keyEvent) {
//                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
//                    String promotionIds = "";
//                    if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
//                        Fragment fragment = fragments.get(mVpList.getCurrentItem());
//                        GroupHomeSubFragment subFragment = null;
//                        if (fragment instanceof GroupHomeSubFragment) {
//                            subFragment = (GroupHomeSubFragment) fragment;
//                        }
//                        if (subFragment != null) {
//                            promotionIds = subFragment.getCurrentPromotionIds();
//                        }
//                    }
//                    //执行对应的操作
//                    hideSoftInput();
//                    int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
//                    GroupHomeSearchResultFragment fragment = GroupHomeSearchResultFragment.newInstance(textView.getText().toString().trim(), promotionIds, status);
//                    fragment.setParentFragment((SupportFragment) getParentFragment());
//                    ((SupportFragment) getParentFragment()).start(fragment);
//                    return true;
//                }
//                return false;
//            }
//        });


        /*scrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
//                Log.i("aaaa","scrollY:"+scrollY+"  oldScrollY："+oldScrollY);
                if (ivReturnTop != null) {
                    if (scrollY > 1500) {
                        ivReturnTop.setVisibility(View.VISIBLE);
                    } else {
                        ivReturnTop.setVisibility(View.GONE);
                    }
                }
                LogUtils.d("scrollY:" + scrollY + "  oldScrollY：" + oldScrollY);
            }
        });*/
        mVpList.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset,
                                       int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                if (position == 0) {
//                    int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                    mVpList.setCurrentItem(0);
                    groupOpenGroup.setTextColor(getContext().getResources().getColor(R.color.color_ff2942));
                    groupGroupForecast.setTextColor(getContext().getResources().getColor(R.color.color_222222));
                    group_open_underline.setVisibility(View.VISIBLE);
                    group_close_underline.setVisibility(View.GONE);
                    int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                    if (status == 1) {
                        active = true;
                    } else {
                        active = false;
                    }
                    getCommunityGrouponCategory(active);

                    if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
                        Fragment fragment = fragments.get(mVpList.getCurrentItem());
                        GroupHomeSubFragment subFragment = null;
                        if (fragment instanceof GroupHomeSubFragment) {
                            subFragment = (GroupHomeSubFragment) fragment;
                        }
                        if (subFragment != null) {
                            /*subFragment.grouponCategoryId = "";
                            subFragment.page = 1;
                            subFragment.getWidgetsInfo(status, "");*/
                        }
                    }


                } else if (position == 1) {
//                    int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                    mVpList.setCurrentItem(1);
                    groupGroupForecast.setTextColor(getContext().getResources().getColor(R.color.color_ff2942));
                    groupOpenGroup.setTextColor(getContext().getResources().getColor(R.color.color_222222));
                    group_open_underline.setVisibility(View.GONE);
                    group_close_underline.setVisibility(View.VISIBLE);

                    int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                    if (status == 1) {
                        active = true;
                    } else {
                        active = false;
                    }
                    getCommunityGrouponCategory(active);
                    if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
                        Fragment fragment = fragments.get(mVpList.getCurrentItem());
                        GroupHomeSubFragment subFragment = null;
                        if (fragment instanceof GroupHomeSubFragment) {
                            subFragment = (GroupHomeSubFragment) fragment;
                        }
                        if (subFragment != null) {
                            /*subFragment.grouponCategoryId = "";

                            subFragment.page = 1;
                            subFragment.getWidgetsInfo(status, "");*/
                        }
                    }


                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });

        if(isYuGao){
            mVpList.setCurrentItem(1);
            groupGroupForecast.setTextColor(getContext().getResources().getColor(R.color.color_ff2942));
            groupOpenGroup.setTextColor(getContext().getResources().getColor(R.color.color_222222));
            group_open_underline.setVisibility(View.GONE);
            group_close_underline.setVisibility(View.VISIBLE);
        }
    }

    public void onLoadMoreRequested(){
        if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
            Fragment fragment = fragments.get(mVpList.getCurrentItem());
            GroupHomeSubFragment subFragment = null;
            if (fragment instanceof GroupHomeSubFragment) {
                subFragment = (GroupHomeSubFragment) fragment;
            }
            if (subFragment != null) {
                if(subFragment.isEnableLoadMore){
                    int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                    subFragment.getWidgetsInfo(status, subFragment.grouponCategoryId);
                }
            }
        }
    }

    //上滑UI
    public void setSlideUpUi(boolean hasCate){
        if(hasCate){
            ly_search_bar_linear.setBackgroundResource(R.drawable.bg_ffffff);
        } else {
            ly_search_bar_linear.setBackgroundResource(R.drawable.bg_fffffff_bottom_r12);
        }
    }

    //下滑UI
    public void setGlideUi(boolean hasCate){
        ly_search_bar_linear.setBackgroundResource(R.drawable.bg_ffffff);
        if(hasCate){
            ll_ll_search.setBackgroundResource(R.drawable.bg_ffffff);
        } else {
            ll_ll_search.setBackgroundResource(R.drawable.bg_fffffff_bottom_r12);
        }
        lyTabBarTitleLinear.setBackgroundResource(R.drawable.bg_fffffff_bottom_r12);
    }

    //默认UI
    public void setDefaultUi(){
        ly_search_bar_linear.setBackgroundResource(R.drawable.bg_f6f7fb);
    }

    //弹窗弹起UI
    public void setShowTopUi(){
        ly_search_bar_linear.setBackgroundResource(R.drawable.bg_ffffff);
        lyTabBarLinear.setBackgroundResource(R.drawable.bg_ffffff);
        ll_search_top.setBackgroundResource(R.drawable.bg_ffffff);
    }

    //弹窗消失UI
    public void setDismissTopUi(){
        ly_search_bar_linear.setBackgroundResource(R.drawable.bg_f6f7fb);
        lyTabBarLinear.setBackgroundResource(R.drawable.bg_f6f7fb);
        ll_search_top.setBackgroundResource(R.drawable.bg_f6f7fb);
    }

    //bottom弹窗弹起UI
    public void setShowBottomUi(){
        lyTabBarTitleLinear.setBackgroundResource(R.drawable.bg_ffffff);
    }

    //bottom弹窗消失UI
    public void setDismissBottomUi(){
        lyTabBarTitleLinear.setBackgroundResource(R.drawable.bg_fffffff_bottom_r12);
    }

    private List<Fragment> getFragments(ArrayList<CustomTabEntity> titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < titles.size(); i++) {
            GroupHomeSubFragment fragment = GroupHomeSubFragment.newInstance(((SupportFragment) getParentFragment()), i == 0 ? 1 : 0);
            fragments.add(fragment);
        }
        return fragments;
    }

    @OnClick({R.id.iv_goback, R.id.ly_shre, R.id.iv_return_top})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                //返回
                ((SupportFragment) getParentFragment()).pop();
                break;

            case R.id.ly_shre:
                //分享
                getGroupShareImg();
                break;

            case R.id.iv_return_top:
                /*//回到顶部
                if (scrollView != null) {
                    scrollView.smoothScrollTo(0, 0);
                }*/
                break;
        }
    }

    /**
     * 获取分享信息
     */
    @SuppressLint("CheckResult")
    private void getShareInfo() {
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        RetrofitClient.getInstance().getNewApiService()
                .getShareData("52", sessionId, "3", tuanZhangId)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<ShareInfoBean>(_mActivity) {
                    @Override
                    public void onSuccess(ShareInfoBean shareInfoBean) {
                        GroupHomeFragment.setShareCode(shareInfoBean);
                    }
                });
    }


    @SuppressLint("CheckResult")
    private void getWidgetsInfo(boolean loading) {
        if (loading) {
            DialogUtil.showYJGLoadingDialog(getContext());
        }
        //pageCode=LS_TEAM_ACTIVITIES_PAGE&adCode=carousel&platform=5&companyId=2100001
        RetrofitClient.getInstance().getNewApiService()
                .getGroupBannerList("LS_TEAM_ACTIVITIES_PAGE", "carousel,testAd", "5")
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<GroupBannerBean>(_mActivity) {
                    @Override
                    public void onSuccess(GroupBannerBean groupBannerBean) {


                        if (groupBannerBean != null && groupBannerBean.getTestAd() != null && !groupBannerBean.getTestAd().isEmpty()) {
                            shareImageUrl = groupBannerBean.getTestAd().get(0).getImageUrl();
                            shareHermesId = groupBannerBean.getTestAd().get(0).getId() + "";
                        }
                        if (groupBannerBean != null) {
                            cblBanner.setMultiItem(lyBanner, groupBannerBean.getCarousel(), (SupportFragment) getParentFragment());

                            int w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
                            int h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);
                            cblBannerCard.measure(w, h);
                            height = cblBannerCard.getMeasuredHeight();
                            int width = cblBannerCard.getMeasuredWidth();
                            if (height == 0) {
                                cblBannerCard.setVisibility(View.GONE);
                                groupOpenLinear.setVisibility(View.VISIBLE);
                                tvPreCommentBadge.setVisibility(View.VISIBLE);
                                llSearch.setVisibility(View.VISIBLE);
                                llSearcTitle.setVisibility(View.GONE);
                                lyTabBarTitleLinear.setVisibility(View.GONE);
                                lyTabBarLinear.setVisibility(View.VISIBLE);
                            } else {
                                cblBannerCard.setVisibility(View.VISIBLE);
                            }
                        }
                    }
                });
    }


    @SuppressLint("CheckResult")
    public void getCommunityGrouponCategory(boolean active) {
        getSelectPstion = 0;
        DialogUtil.showYJGLoadingDialog(getContext());
        Map<String, Object> options = new HashMap<>();
        Map<String, Object> filters = new HashMap<>();
//        options.put("page", 1);
//        options.put("limit", 10);
        filters.put("active", active);
        options.put("filters", filters);
        RetrofitClient.getInstance().getNewApiService()
                .getCommunityGrouponCategory(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(releasePageBean -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    if (releasePageBean.getData() == null || releasePageBean.getData().size() == 0) {
                        dataDTOList.clear();
                        lyTabBarLinear.setVisibility(View.GONE);
                        lyTabBarTitleLinear.setVisibility(View.GONE);
                    } else {
                        if (height == 0) {
                            lyTabBarLinear.setVisibility(View.VISIBLE);
                            lyTabBarTitleLinear.setVisibility(View.GONE);
                        } else {
                            lyTabBarLinear.setVisibility(View.VISIBLE);
                            lyTabBarTitleLinear.setVisibility(View.GONE);
                        }
                        dataDTOList.clear();
                        dataDTOList = releasePageBean.getData();
                        CommunityGrouponCategoryBean.DataDTO dataDTO = new CommunityGrouponCategoryBean.DataDTO();
                        dataDTO.setName("全部");
                        dataDTO.setId("");
                        dataDTOList.add(0, dataDTO);
                        String[] arrayTitle = new String[dataDTOList.size()];
                        for (int i = 0; i < dataDTOList.size(); i++) {
                            arrayTitle[i] = dataDTOList.get(i).getName();
                        }
                        lyTabBar.setTitles(arrayTitle);
                        lyTabBarTitle.setTitles(arrayTitle);
                        if(!StringUtil.isEmpty(cateId)){
                            for (int i=0;i<dataDTOList.size();i++){
                                if(cateId.equals(dataDTOList.get(i).getId())){
                                    lyTabBar.setCurrentTab(i);
                                    lyTabBarTitle.setCurrentTab(i);
                                    lyTabBarTitle.setCurrentTab(i, true);
                                    lyTabBar.setCurrentTab(i, true);
                                    if (fragments != null && fragments.size() > mVpList.getCurrentItem()) {
                                        Fragment fragment = fragments.get(mVpList.getCurrentItem());
                                        GroupHomeSubFragment subFragment = null;
                                        if (fragment instanceof GroupHomeSubFragment) {
                                            subFragment = (GroupHomeSubFragment) fragment;
                                        }
                                        if (subFragment != null) {
                                            int status = mVpList.getCurrentItem() == 0 ? 1 : 0;
                                            grouponCategoryId = cateId;
                                            subFragment.grouponCategoryId = grouponCategoryId;
                                            subFragment.page = 1;
                                            subFragment.getWidgetsInfo(status, grouponCategoryId);
                                        }
                                    }
                                }
                            }
                        }else {
                            lyTabBar.setCurrentTab(0);
                            lyTabBarTitle.setCurrentTab(0);
                        }

                    }
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    dataDTOList.clear();
                    lyTabBarLinear.setVisibility(View.GONE);
                    lyTabBarTitleLinear.setVisibility(View.GONE);
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @SuppressLint("CheckResult")
    public void getWidgetsInfo() {
        Map<String, Object> options = new HashMap<>();
        options.put("pageNum", 1);
        options.put("pageSize", 1);
        options.put("started", 0);
        options.put("areaCode", ShareInfo.getInstance().getAreaCode());
        options.put("grouponCategoryId", "");
        RetrofitClient.getInstance().getNewApiService()
                .getListPageUpgrade(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(releasePageBean -> {
                    getCount = releasePageBean.getTotal();
                    if (getCount == 0) {
                        tvPreCommentBadge.setVisibility(View.GONE);
                    } else {
                        tvPreCommentBadge.setVisibility(View.VISIBLE);
                        if (getCount > 99) {
                            tvPreCommentBadge.setText("99+");
                        } else {
                            tvPreCommentBadge.setText(getCount + "");
                        }
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    tvPreCommentBadge.setVisibility(View.GONE);
                });
    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();
        tabEntityList.add(new TabEntity("正在开团"));
        tabEntityList.add(new TabEntity("开团预告"));
        return tabEntityList;
    }

    /**
     * 获取分享的code
     */
    public static String getShareCode() {
        if (mShareInfo != null) {
            return mShareInfo.getShareCode();
        }
        return "";
    }

    public static void setShareCode(ShareInfoBean shareInfo) {
        mShareInfo = shareInfo;
    }

    /**
     * 获取分享图片
     * {
     * "mobile": "13520326925",
     * "scene": "",
     * "page": "pages/lsTuan/pages/index/index",
     * "title": "联盛团,团优惠",
     * "path": "pages/lsTuan/pages/index/index?shareCode=",
     * "imageUrl": "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/ad-whale-web/1627029324363_90.1577828342491_6ea32872-74b4-42d2-9906-c2fcfec56725.png",
     * "groupListImageUrl": "https://public-2020.ks3-cn-shanghai.ksyun.com/stg/ad-whale-web/1627029324363_90.1577828342491_6ea32872-74b4-42d2-9906-c2fcfec56725.png",
     * "companyId": 2100001
     * }
     */
    @SuppressLint("CheckResult")
    private void getGroupShareImg() {
        DialogUtil.showYJGLoadingDialog(getContext());
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Map<String, Object> options = new HashMap<>();
        if (userinfo != null) {
            options.put("mobile", userinfo.getMobile());
        }
        options.put("title", "联盛团,团优惠");
        options.put("page", Constant.web.URL_GROUP_INDEX_PAGE);
        options.put("path", String.format(Constant.web.URL_GROUP_INDEX, shareHermesId, getShareCode()));
        if (TextUtils.isEmpty(shareImageUrl)) {
            Fragment fragment = fragments.get(0);
            if (fragment instanceof GroupHomeSubFragment) {
                shareImageUrl = ((GroupHomeSubFragment) fragment).getFirstPeriodImageUrl();
            }
        }
        if (!TextUtils.isEmpty(shareImageUrl)) {
            options.put("imageUrl", shareImageUrl);
            options.put("groupListImageUrl", shareImageUrl);
        }
        options.put("scene", getShareCode());
        options.put("ut", AccountHelper.getInstance().getToken());
        RetrofitClient.getInstance().getNewApiService()
                .getGroupListShareImg(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    String s = share.getData().replace("data:image/png;base64,", "");
                    byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    showShareNavPopup(decodedByte);
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 显示分享弹框
     */
    private void showShareNavPopup(Bitmap shareBitmap) {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }
        mShareNavPopup.setShareType(ShareNavPopup.TYPE_TUAN);
        mShareNavPopup.setSharedTitle("联盛团,优惠团");
        mShareNavPopup.setSharedImageURL(shareImageUrl);
        mShareNavPopup.setPlaybillBitmap(shareBitmap);
        //mShareNavPopup.setShareId(shareHermesId);
        mShareNavPopup.setShareCode(getShareCode());
        mShareNavPopup.setSharedURL(String.format(Constant.web.URL_GROUP_INDEX, shareHermesId, getShareCode()));
        mShareNavPopup.showPopupWindow();

        mShareNavPopup.setGoodsOnClickListener(new ShareNavPopup.GoodsOnClickListener() {
            @Override
            public void onClick() {

//
//                ((SupportFragment) getParentFragment()).start(GroupShareCustomFragment.newInstance(promotionIds));
            }
        });
    }


    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        // 同级 Fragment 设置后导致无法修正，放在每次显示该页面时重新设置
        ImmersionBar.with(this).titleBar(R.id.ly_search_bar).init();
        getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        if (lyBanner != null) {
            lyBanner.start();
        }
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        if (lyBanner != null) {
            lyBanner.stop();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    public void onYuGao() {
        isYuGao = true;
    }

    public void setCateId(String cateId) {
        this.cateId = cateId;
    }


}
