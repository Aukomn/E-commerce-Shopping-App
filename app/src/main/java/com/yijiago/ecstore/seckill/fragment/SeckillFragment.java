package com.yijiago.ecstore.seckill.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.azhon.appupdate.utils.LogUtil;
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
import com.yijiago.ecstore.bean.ShareInfoBean;
import com.yijiago.ecstore.group.bean.ShareRequestItem;
import com.yijiago.ecstore.group.fragment.GroupHomeFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.login.bean.UserInfoBean;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.order.myorder.bean.OrderListBean;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.platform.search.helper.LabelHelper;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.popup.QuickNavPopup;
import com.yijiago.ecstore.popup.ShareNavPopup;
import com.yijiago.ecstore.seckill.bean.SecondKillGoodsList;
import com.yijiago.ecstore.seckill.bean.SecondKillTimeList;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.refresh.DefaultRefreshFooter;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * 商品秒杀类
 * <p>
 * 页面接口：
 * 1、获取秒杀时间 api/promotion/secondkill/timeList
 * 2、获取秒杀商品列表 api/promotion/secondkill/killList
 * <p>
 * 页面方法：
 * 1、handlerSecondSkillList() 绑定秒杀类表数据
 * <p>
 * 接口逻辑：
 * 1、秒杀列表的请求参数 部分是从秒杀头部接口获取的
 */
@SuppressLint("CheckResult")
public class SeckillFragment extends BaseFragment implements OnRefreshListener, OnLoadMoreListener {
    @BindView(R.id.rl_container)
    RelativeLayout rlContainer;

    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLy;

    @BindView(R.id.rv_container)
    RecyclerView mContainerRV;

    @BindView(R.id.ll_back_home)
    LinearLayout llBackHome;

    @BindView(R.id.iv_more)
    ImageView ivMore;

    //回到顶部
    @BindView(R.id.iv_return_top)
    ImageView ivReturnTop;

    @BindView(R.id.sv_scroller)
    NestedScrollView svScroller;

    /**
     * 秒杀时间
     */
    @BindView(R.id.rv_time_list)
    RecyclerView rvTimeList;
    @BindView(R.id.tv_active_state)
    TextView tvActiveState;
    @BindView(R.id.tw_remain_timer)
    TimerWidget twRemainTimer;

    private GoodsAdapter mHomeAdapter;
    private ShareNavPopup mShareNavPopup;

    private SecondKillHeadTimeAdapter headTimeAdapter;

    private String nocache;
    private String platformId;
    /**
     * 当前活动id
     */
    private long curPromotionId = 0;
    private int curPage = 1;

    public static final String EXTRA_NO_CACHE = "nocache";
    public static final String EXTRA_PLATFORM_ID = "platformId";

    /**
     * 当前的商品数据
     */
    private SecondKillGoodsList mCurGoodsList;

    /**
     * 当前展示秒杀状态
     */
    private int mCurSecKillStatus = 0;

    /**
     * 页面数据总条数
     */
    private int totalCount = 0;

    private Bitmap shareBitmap;
    private String shareCardUrl;//分享的卡片
    private SecondKillTimeList secondKillTimeList;

    public static SeckillFragment newInstance(String nocache, String platformId) {
        SeckillFragment fragment = new SeckillFragment();
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_NO_CACHE, nocache);
        bundle.putString(EXTRA_PLATFORM_ID, platformId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.seckill;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.card_red_color)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        if (getArguments() != null) {
            nocache = getArguments().getString(EXTRA_NO_CACHE);
            platformId = getArguments().getString(EXTRA_PLATFORM_ID);
        }
        initRecycleView();
        initTimeListRecyclerView();
        getHeaderTimeList();
    }

    /**
     * 初始化头部信息
     */
    private void initTimeListRecyclerView() {
        rvTimeList.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvTimeList.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.white)
                .sizeResId(R.dimen.dp_18)
                .build());
        headTimeAdapter = new SecondKillHeadTimeAdapter(null);
        rvTimeList.setAdapter(headTimeAdapter);

        headTimeAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int position) {
                List<SecondKillTimeList.TimesBean> timesBeans = headTimeAdapter.getData();
                if (timesBeans == null || timesBeans.size() <= 0) {
                    return;
                }
                SecondKillTimeList.TimesBean timesBean = timesBeans.get(position);
                startRemainTime(timesBean);
                curPromotionId = timesBean.getPromotionId();
                mCurSecKillStatus = timesBean.getStatus();
                curPage = 1;
                getChoiceTimeSLList(true);
                for (int i = 0; i < timesBeans.size(); i++) {
                    if (position == i) {
                        timesBeans.get(i).setCurrentSelect(2);
                    } else {
                        timesBeans.get(i).setCurrentSelect(0);
                    }
                }
                headTimeAdapter.notifyDataSetChanged();
            }
        });
    }

    /**
     * 初始化RecycleView
     */
    private void initRecycleView() {
        mRefreshLy.setEnableRefresh(true);
        mRefreshLy.setOnRefreshListener(this);
        mRefreshLy.setOnLoadMoreListener(this);
        mRefreshLy.setRefreshFooter(new DefaultRefreshFooter(getContext()));

        mContainerRV.setLayoutManager(new LinearLayoutManager(getContext()));
        mHomeAdapter = new GoodsAdapter(null);
        mContainerRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_8)
                .build());
        mContainerRV.setAdapter(mHomeAdapter);

        svScroller.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                if (scrollY > 1200) {
                    ivReturnTop.setVisibility(View.VISIBLE);
                } else {
                    ivReturnTop.setVisibility(View.INVISIBLE);
                }
            }
        });

        mHomeAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                SecondKillGoodsList.MerchantProductsBean bean = (SecondKillGoodsList.MerchantProductsBean) adapter.getData().get(i);
                //进入详情页
                if (bean != null) {
                    SeckillFragment.this.start(GoodsDetailFragment.newInstance(String.valueOf(bean.getMpId())));
                }
            }
        });
    }

    @OnClick({R.id.iv_goback, R.id.iv_share, R.id.iv_more, R.id.tv_back_home, R.id.iv_return_top})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;

            case R.id.iv_share:
                // 分享
                if (secondKillTimeList != null && secondKillTimeList.getTimeList().size() > 0) {
                    SecondKillTimeList.TimeListBean timeListBean = secondKillTimeList.getTimeList().get(0);

                    getShareInfo(timeListBean);


                }
                break;

            case R.id.iv_more:
                // 更多
                QuickNavPopup quickNavPopup = new QuickNavPopup(getContext(), SeckillFragment.this);
                quickNavPopup.hideView(1);
                quickNavPopup.showPopupWindow(ivMore);
                break;

            case R.id.tv_back_home:
                // 更多--返回首页
                llBackHome.setVisibility(View.GONE);
                pop();
                break;

            case R.id.iv_return_top:
                // 回到顶部
                rollBackTop();
                break;
        }
    }

    /**
     * 获取头部秒杀时间的时间列表
     * nocache:"1624967002872", promotionId:"3", type:"2100001"
     */
    private void getHeaderTimeList() {
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getSecondKillTimeList(nocache, platformId, "2100001")
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(timeList -> {
                    secondKillTimeList = timeList;
                    if (timeList != null && timeList.getTimeList().size() > 0) {
                        SecondKillTimeList.TimeListBean timeListBean = timeList.getTimeList().get(0);
                        for (SecondKillTimeList.TimesBean time : timeListBean.getTimes()) {
                            if (time.getStatus() == 2) {
                                curPromotionId = time.getPromotionId();
                                mCurSecKillStatus = 2;
                                time.setCurrentSelect(2);
                                startRemainTime(time);
                                break;
                            }
                        }

                        headTimeAdapter.setNewData(timeListBean.getTimes());
                        if (curPromotionId == 0) {
                            curPromotionId = timeListBean.getTimes().get(0).getPromotionId();
                            mCurSecKillStatus = timeListBean.getTimes().get(0).getStatus();

                        }
                        getChoiceTimeSLList(true);
                    } else {
                        hideLoading();
                    }
                }, throwable -> {
                    mHomeAdapter.removeAllHeaderView();
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
        ;
    }

    /**
     * 获取分享信息
     */
    @SuppressLint("CheckResult")
    private void getShareInfo(SecondKillTimeList.TimeListBean timeListBean) {
        String sessionId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.sessionId", "");
        String tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
        RetrofitClient.getInstance().getNewApiService()
                .getShareData("52", sessionId, "3", tuanZhangId)
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(new HttpObserver<ShareInfoBean>(_mActivity) {
                    @Override
                    public void onSuccess(ShareInfoBean shareInfoBean) {
                        getShareImgReal(timeListBean.getTimes().get(0).getPromotionId(), timeListBean.getTimes().get(0).getSharePoster(), timeListBean.getTimes().get(0).getProgramSharePictures(), timeListBean.getTimes().get(0).getPromotionTitle(),shareInfoBean.shareCode);
                    }
                });
    }


    /**
     * 处理选择时间秒列表
     */
    private void getChoiceTimeSLList(boolean isLoading) {
        if (curPromotionId <= 0) {
            return;
        }
        //判断loading是否在显示
        if (!DialogUtil.isShowing() && isLoading) {
            showLoading();
        }
        RetrofitClient.getInstance().getNewApiService()
                .getSecondKillList(curPromotionId, 10, curPage)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(timeList -> {
                    hideLoading();
                    handlerSecondSkillList(timeList);
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 处理
     */
    private void handlerSecondSkillList(SecondKillGoodsList timeList) {
        mRefreshLy.finishRefresh();//完成刷新
        mRefreshLy.finishLoadMore();
        this.mCurGoodsList = timeList;
        if (timeList == null) {
            return;
        }
        if (timeList.getListObj().size() > 0) {
            SecondKillGoodsList.GoodsListBean goodsListBean = timeList.getListObj().get(0);
            if (goodsListBean == null) {
                return;
            }
            if (goodsListBean.getMerchantProducts() == null || goodsListBean.getMerchantProducts().isEmpty()) {
                mRefreshLy.setEnableLoadMore(false);
            } else {
                mRefreshLy.setEnableLoadMore(true);
            }
            if (curPage == 1) {
                mHomeAdapter.setNewData(goodsListBean.getMerchantProducts());
            } else {
                mHomeAdapter.addData(goodsListBean.getMerchantProducts());
            }
        } else {
            mRefreshLy.setEnableLoadMore(false);
        }
    }

    @Override
    public void onRefresh(@NonNull @NotNull RefreshLayout refreshLayout) {
        curPage = 1;
        getChoiceTimeSLList(false);
    }

    @Override
    public void onLoadMore(@NonNull @NotNull RefreshLayout refreshLayout) {
        curPage++;
        getChoiceTimeSLList(false);
    }

    /**
     * 显示分享弹框
     */
    private void showShareNavPopup(String title, long promotionId,String shareCode) {
        if (mShareNavPopup == null) {
            mShareNavPopup = new ShareNavPopup(getContext());
        }
        mShareNavPopup.setShareType(ShareNavPopup.TYPE_SECOND_KILL);
        mShareNavPopup.setSharedTitle(title);
        mShareNavPopup.setShareId(promotionId + "");
        mShareNavPopup.setSharedImageURL(shareCardUrl);
        mShareNavPopup.setSharedURL(String.format(Constant.web.URL_SECOND_KILL_PAGE, shareCode));
//        mShareNavPopup.setSharedURL(Constant.web.URL_SECOND_KILL);
        mShareNavPopup.setPlaybillBitmap(shareBitmap);
        mShareNavPopup.showPopupWindow();
    }


    //联盛团分享图片
    private void getShareImgReal(long promotionId, String sharePicUrl, String shareCardUrl, String promotionTitle,String shareCode) {
        showLoading();
        UserInfoBean.UserInfo userinfo = null;
        try {
            userinfo = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (userinfo == null) {
            return;
        }
        Map<String, Object> options = new HashMap<>();
        options.put("scene", promotionId);//mpid=123456&code=xxxxxx
        options.put("path", Constant.web.URL_SECOND_KILL);
        options.put("name", userinfo.getNickname());
        options.put("userHead", userinfo.getHeadPicUrl());
        options.put("activityName", promotionTitle);
        options.put("activityUrl", sharePicUrl);
        RetrofitClient.getInstance().getNewApiService()
                .getSeckillPosterShare(options)
//                .map(new ResultCodeTransformFunction<>())
//                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(share -> {
                    hideLoading();
                    if (!TextUtils.isEmpty(share.getData())) {
                        getPicUrl(share.getData());
                        getShareImgCardReal(promotionId, shareCardUrl, promotionTitle);
                        showShareNavPopup(promotionTitle, promotionId,shareCode);
                    }
                }, throwable -> {
                    hideLoading();
                    Log.e("szfdzf", "share ：" + throwable.getMessage());
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //联盛团分享卡片
    private void getShareImgCardReal(long promotionId, String sharePicUrl, String promotionTitle) {
        hideLoading();
        getCardPicUrl(sharePicUrl);
    }

    /**
     * 将后台返回的base64格式的数据转为bitmap格式
     */
    public void getCardPicUrl(String url) {
        shareCardUrl = url;
    }


    /**
     * 将后台返回的base64格式的数据转为bitmap格式
     *
     * @param base64
     */
    public void getPicUrl(String base64) {
        String s = base64.replace("data:image/png;base64,", "");
        byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        shareBitmap = decodedByte;
//        if (shareNavPopup != null) {
//            shareNavPopup.setPlaybillBitmap(shareBitmap);
//        }
    }


//    /**
//     * 分享弹窗
//     */
//    private void showShare() {
//        hideLoading();
//        if (shareBitmap == null) return;
//        if (shareData != null) {
//            if (shareNavPopup == null) {
//                shareNavPopup = new ShareNavPopup(getContext());
//            }
//            shareNavPopup.setShareType(ShareNavPopup.TYPE_ORDER);
//            shareNavPopup.setGoodId(goodsId);
//            shareNavPopup.setPlaybillBitmap(shareBitmap);
//            shareNavPopup.setSharedTitle(shareData.title);
//            shareNavPopup.setSharedContent(shareData.content);
//            shareNavPopup.setSharedImageURL(shareCardUrl);
////            shareNavPopup.setSharedCardImage(shareCardBitmap);
//            shareNavPopup.setSharedURL(String.format(Constant.web.URL_GROUP_ACTIVE, detailInfo.getOrders().get(0).getSoCommunityGroupon().getHermesId(), mShareCode));
//            shareNavPopup.setShareCode(mShareCode);
//            shareNavPopup.showPopupWindow();
//        }
//    }


    /**
     * 开始倒计时
     * SecondKillGoodsList.GoodsListBean
     */
    private void startRemainTime(SecondKillTimeList.TimesBean timesBean) {
        long subTime;
        if (timesBean.getStatus() == 2) {
            tvActiveState.setText("距结束");
            subTime = timesBean.getEndTime() - System.currentTimeMillis();
        } else if (timesBean.getStatus() == 1) {
            tvActiveState.setText("距开始");
            subTime = timesBean.getStartTime() - System.currentTimeMillis();
        } else {
            tvActiveState.setText("已结束");
            subTime = 0;
        }
        twRemainTimer.dynamicShow(new TimerWidget.DynamicConfig.Builder()
                .setShowDay(subTime > 24 * 60 * 60 * 1000)
                .setShowHour(true)
                .setShowSecond(true)
                .setShowMinute(true)
                .build());
        twRemainTimer.setOnCountdownEndListener(new TimerWidget.OnCountdownEndListener() {
            @Override
            public void onEnd(TimerWidget cv) {
                //倒计时结束监听
            }
        });
        twRemainTimer.start(subTime);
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

    /**
     * 返回顶部
     */
    public void rollBackTop() {
        if (svScroller != null) {
            svScroller.scrollTo(0, 0);
        }
    }

    /**
     * 头部时间的选择
     */
    public class SecondKillHeadTimeAdapter extends BaseQuickAdapter<SecondKillTimeList.TimesBean, BaseViewHolderExt> {

        public SecondKillHeadTimeAdapter(@Nullable List<SecondKillTimeList.TimesBean> data) {
            super(R.layout.seckill_header_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, SecondKillTimeList.TimesBean item) {
            //1表示即将开始 2表示秒杀中 3表示已结束
            if (item.getCurrentSelect() == 2) {
                holder.setBackgroundRes(R.id.ll_second_kill_time, R.drawable.red_round_background);
                holder.setTextColorRes(R.id.tv_content, R.color.white);
                holder.setTextColorRes(R.id.tv_time, R.color.white);
            } else {
                holder.setBackgroundRes(R.id.ll_second_kill_time, R.drawable.shape_r8_white_fff_null);
                holder.setTextColorRes(R.id.tv_content, R.color.color_333333);
                holder.setTextColorRes(R.id.tv_time, R.color.color_333333);
            }
            holder.setText(R.id.tv_content, item.getStatusStr());
            holder.setText(R.id.tv_time, item.getTimeStr());
        }
    }

    public class GoodsAdapter extends BaseQuickAdapter<SecondKillGoodsList.MerchantProductsBean, BaseViewHolderExt> {

        public GoodsAdapter(@Nullable List<SecondKillGoodsList.MerchantProductsBean> data) {
            super(R.layout.seckill_goods_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, SecondKillGoodsList.MerchantProductsBean item) {
            TagTextView tagTextView = holder.getView(R.id.ttv_shop_name);
            holder.setVisible(R.id.tv_now_grab, mCurSecKillStatus == 2);
            String tagText = "";
            if (item.getProductOperateType() != null && !TextUtils.isEmpty(item.getProductOperateType().getIconText())) {
                tagText = item.getProductOperateType().getIconText();
            }
            tagTextView.setContentAndTag(item.getName(), tagText, LabelHelper.getRes(tagText));
            holder.loadImage(R.id.iv_goods_cover, getContext(), item.getPicUrl());
            holder.setText(R.id.tv_shop_name, item.getName());
            ProgressBar progressBar = holder.getView(R.id.pb_second_skill);
            progressBar.setMax((int) item.getAllStock());
            progressBar.setProgress(item.getSaleStock());
            double allStock = item.getAllStock();
            double percent = allStock > 0 ? item.getSaleStock() / allStock : 0;
            if (percent >= 1) {
                holder.setText(R.id.tv_second_kill_percent, "100%");
            } else {
                holder.setText(R.id.tv_second_kill_percent, (int) (percent * 100) + "%");
            }

            CouponView couponView = holder.getView(R.id.cv_1);
            if (item.getPromotionIcon() != null && !item.getPromotionIcon().isEmpty()) {
                couponView.setVisibility(View.VISIBLE);
                PromotionIcon promotionBean = item.getPromotionIcon().get(0);
                couponView.setPromotionType(promotionBean.getPromotionType());
                couponView.setLeftText(promotionBean.getIconText());
                couponView.setRigthText(promotionBean.getDescription());
            } else {
                couponView.setVisibility(View.GONE);
            }
            holder.setText(R.id.tv_second_kill_price, "￥" + item.getPromotionPrice());
        }
    }
}
