package cn.walmart.app.platform.home.provider;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.SpannableString;
import android.text.style.AbsoluteSizeSpan;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.detail.GoodsDetailActivity;
import cn.walmart.app.platform.goods.fragment.GoodsDetailFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.KillInfoBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.SeckillDownTimeColorBean;
import cn.walmart.app.platform.home.bean.SeckillFoolJumpBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.seckill.bean.SecondKillGoodsList;
import cn.walmart.app.seckill.fragment.SeckillFragment;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.WidgetsSkipHelper;
import cn.walmart.app.widget.recyclerView.itemdecoration.GridItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.timber.TimerWidget;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;


//首页挂件--秒杀
public class SecKillProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    //场次颜色
    String seckillPlayColor;
    //跳转相关参数
    SeckillFoolJumpBean seckillFoolJump;
    //倒计时颜色
    SeckillDownTimeColorBean seckillDownTimeColor;
    //商品显示数量
    int goodsNumber;

    public SecKillProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.SEC_KILL;
    }

    @Override
    public int layout() {
        return R.layout.fragment_new_home_goods_seckill;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        final TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        seckillFoolJump = templateVariableBean.getSeckillFoolJump();
        seckillDownTimeColor = templateVariableBean.getSeckillDownTimeColor();
        seckillPlayColor = templateVariableBean.getSeckillPlayColor();
        goodsNumber = templateVariableBean.getGoodsNumber();

        RelativeLayout ly_sec_kill_title = helper.getView(R.id.ly_sec_kill_title);
        if (!StringUtil.isEmpty(templateVariableBean.getSeckillFoolBgUrl())) {
            Glide.with(mFragment).asBitmap().load(templateVariableBean.getSeckillFoolBgUrl()).into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                    Drawable drawable = new BitmapDrawable(resource);
                    ly_sec_kill_title.setBackground(drawable);
                }
            });
        }
        if (!StringUtil.isEmpty(seckillFoolJump.getFoolJumpTitle())) {
            helper.setText(R.id.tv_section_more, seckillFoolJump.getFoolJumpTitle() + ">");
        }

        try {
            helper.loadImage(R.id.iv_section_ahead, mContext, templateVariableBean.getSeckillFoolIconUrl())
                    .setText(R.id.sec_kill_title, templateVariableBean.getSeckillFoolTitleName())
                    .setTextColor(R.id.sec_kill_title, Color.parseColor(templateVariableBean.getSeckillFoolTitleColor()))
                    .setOnClickListener(R.id.tv_section_more, v -> {
                        if(seckillFoolJump.getLink() != null){
                            WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                            widgetsSkipHelper.skipFragment(seckillFoolJump.getLink());
                        }else {
                            mFragment.start(new SeckillFragment());
                        }
                    });
        } catch (Exception e) {
            e.printStackTrace();
        }

        getSeckillInfo(helper);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getSeckillInfo(BaseViewHolderExt helper) {
        RetrofitClient.getInstance().getNewApiService()
                .getSeckillInfo()
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    initTitle(helper, result);
                    getSeckillGoods(helper, result.getPromotionId());

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void initTitle(BaseViewHolderExt helper, KillInfoBean killInfoBean) {
        helper.setText(R.id.time, killInfoBean.getStartHour() + "点场")
                .setTextColor(R.id.time, Color.parseColor(seckillPlayColor));

        long startTime = killInfoBean.getStartTime();
        long endTime = killInfoBean.getEndTime();
        long sysTime = killInfoBean.getSysTime();
        long countDowntime = 0;
        if (killInfoBean.getStatus() == 1) {
            helper.setText(R.id.tv_active_state, "距开始")
                    .setTextColor(R.id.tv_active_state, Color.parseColor(seckillDownTimeColor.getFont()));
            countDowntime = startTime - sysTime;
        } else if (killInfoBean.getStatus() == 2) {
            helper.setText(R.id.tv_active_state, "距结束")
                    .setTextColor(R.id.tv_active_state, Color.parseColor(seckillDownTimeColor.getFont()));
            countDowntime = endTime - sysTime;
        }

        TimerWidget mPaymentTimeoutLy = helper.getView(R.id.ly_active_timer);
        mPaymentTimeoutLy.start(countDowntime);

        mPaymentTimeoutLy.dynamicShow(new TimerWidget.DynamicConfig.Builder()
                .setSuffixTextColor(!StringUtil.isEmpty(seckillDownTimeColor.getBg()) ? Color.parseColor(seckillDownTimeColor.getBg()) : Color.parseColor("#ffffff"))
                .setTimeTextColor(!StringUtil.isEmpty(seckillDownTimeColor.getNumber()) ? Color.parseColor(seckillDownTimeColor.getNumber()) : Color.parseColor("#FF4050"))
                .setBackgroundInfo(new TimerWidget.DynamicConfig.BackgroundInfo().setColor(
                        !StringUtil.isEmpty(seckillDownTimeColor.getBg()) ? Color.parseColor(seckillDownTimeColor.getBg()) : Color.parseColor("#ffffff")
                ))
                .build());
    }

    //获取商品
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void getSeckillGoods(BaseViewHolderExt helper, long id) {

        RetrofitClient.getInstance().getNewApiService()
                .getSecondKillList(id, goodsNumber, 1)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mFragment.hideLoading();
                    List<SecondKillGoodsList.MerchantProductsBean> merchantProducts = result.getListObj().get(0).getMerchantProducts();
                    if (merchantProducts != null && merchantProducts.size() > 0) {
                        if (merchantProducts.size() > 4) {
                            merchantProducts = merchantProducts.subList(0, 4);
                        }
                        setMultiItem(helper, merchantProducts);
                    }

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void setMultiItem(BaseViewHolderExt helper, List<SecondKillGoodsList.MerchantProductsBean> merchantProductsBeans) {


        helper.setGone(R.id.rv_recommendation_goods, merchantProductsBeans != null && !merchantProductsBeans.isEmpty());

        final BaseQuickAdapter mAdapter = new BaseQuickAdapter<SecondKillGoodsList.MerchantProductsBean, BaseViewHolderExt>(
                R.layout.fragment_new_home_goods_seckill_item, merchantProductsBeans) {
            @Override
            protected void convert(@NonNull BaseViewHolderExt helper, SecondKillGoodsList.MerchantProductsBean item) {
                try {
                    helper.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getPicUrl())
                            .setTextFormatPriceStrickout(R.id.tv_recommend_goods_price_2, item.getOriginalPrice())
                            .setText(R.id.tv_recommend_goods_price, getPrice("¥" + StringUtil.getPrice(item.getPromotionPrice())))
                            .setText(R.id.tv_recommend_goods_description, item.getName())
                            .setOnClickListener(R.id.ly_item, v -> {
                                // 到家商品不参与秒杀，直接跳到详情
//                                mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(item.getMpId())));
                                GoodsDetailActivity.startActivity(mFragment.getContext(), String.valueOf(item.getMpId()));
                            });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };

        final RecyclerView recommendGoodsRV = helper.getView(R.id.rv_recommendation_goods);
        if (recommendGoodsRV.getItemDecorationCount() == 0) {
            // recyclerview 回收导致重复添加 ItemDecoration
            recommendGoodsRV.addItemDecoration(new GridItemDecoration.Builder(mContext)
                    .verSize(mContext.getResources().getDimensionPixelSize(R.dimen.dp_6))
                    .showLastDivider(false)
                    .build());
        }
        recommendGoodsRV.setAdapter(mAdapter);
    }

    private SpannableString getPrice(String price) {
        SpannableString spanColor = new SpannableString(price);
        spanColor.setSpan(new AbsoluteSizeSpan(ScreenUtil.sp2px(18)), price.indexOf("¥") + 1, price.indexOf("."), 0);
        return spanColor;
    }

}