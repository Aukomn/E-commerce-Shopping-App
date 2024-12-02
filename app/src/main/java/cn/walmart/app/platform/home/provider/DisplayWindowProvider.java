package cn.walmart.app.platform.home.provider;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.AnimationSet;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.listener.OnPageChangeListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import cn.walmart.app.LinkDataUtil;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.MagicCubeDataBean;
import cn.walmart.app.platform.home.bean.MagicCubesBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.utils.ColorUtil;
import cn.walmart.app.utils.MySpannableString;
import cn.walmart.app.widget.RatioImageView;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * 首页橱窗组件
 */
public class DisplayWindowProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private final BaseFragment mFragment;
    private int moduleType = 1;
    //module对应的商品数据
    private HashMap<Integer, List<GoodModuleDataBean.ListObj>> windowGoodsMap = new HashMap<>();
    private HashMap<Banner, Integer> bannerMap = new HashMap<>();

    private MutableLiveData<List<List<BannerData>>> moduleGoods = new MutableLiveData<>();

    @Override
    public int viewType() {
        return CmsHomeAdapter.DISPLAY_WINDOW;
    }

    @Override
    public int layout() {
        return R.layout.provider_home_display_window;
    }

    public DisplayWindowProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public void convert(@NonNull BaseViewHolderExt holder, PlatformPageMultiItem item, int position) {
        windowGoodsMap.clear();
        bannerMap.clear();
        ReleasePageBean.ModuleListBean moduleListBean = item.getModuleListBean();
        TemplateVariableBean templateVariableBean = moduleListBean.getTemplateVariable();
        moduleType = templateVariableBean.getStyle();
        LinearLayout llProvider = holder.getView(R.id.llProvider);
        llProvider.removeAllViews();
        //橱窗栏目样式
        List<MagicCubesBean> magicCubes = templateVariableBean.getMagicCubes();
        if (magicCubes != null) {
            //int space8 = ScreenUtil.px2dp(16);
            for (int i = 0; i < magicCubes.size(); i++) {
                windowGoodsMap.put(i, new ArrayList<>());
                if (magicCubes.get(i).getSize().equals("1")) {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
                    lp.setMargins(8, 8, 8, 0);
                    llProvider.addView(setWindowView1(magicCubes.get(i)), lp);
                } else {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f);
                    lp.setMargins(8, 8, 8, 0);
                    llProvider.addView(setWindowView2(magicCubes.get(i)), lp);
                }
            }
        }
        initObserver();
        getGoodsData(moduleListBean.getId(), moduleListBean.getGroupKeys());
    }

    private void initObserver() {
        moduleGoods.observe(this.mFragment, new Observer<List<List<BannerData>>>() {
            @Override
            public void onChanged(List<List<BannerData>> list) {
                Iterator<Map.Entry<Banner, Integer>> iterator = bannerMap.entrySet().iterator();
                for (int i = 0; i < list.size(); i++) {
                    List<BannerData> bannerData = list.get(i);
                    if (iterator.hasNext()){
                        Map.Entry<Banner, Integer> entry = iterator.next();
                        Banner banner = entry.getKey();
                        if (entry.getValue() == 1) {
                            BannerItemAdapter bannerItemAdapter = new BannerItemAdapter(bannerData);
                            banner.setAdapter(bannerItemAdapter);
                        } else {
                            BannerItem2Adapter bannerItemAdapter = new BannerItem2Adapter(bannerData);
                            banner.setAdapter(bannerItemAdapter);
                        }
                    }
                }
            }
        });
    }

    /**
     * 获取橱窗组件的所有商品
     *
     * @param moduleId
     * @param groupKeys
     */
    private void getGoodsData(long moduleId, String groupKeys) {
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null || positioner.isEmpty()) {
            positioner = "2410170000000004-1-0,2410180000000029-2-0,2410160000000308-3-7.468023";
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProductDisplayWindow(moduleId, positioner, groupKeys, 1, 100)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<GoodModuleDataBean.ListObj> list = result.getListObj();
                    if (list != null) {
                        for (GoodModuleDataBean.ListObj good : list) {
                            int index = Integer.parseInt(good.getIndex());
                            if (index < windowGoodsMap.size()) {
                                windowGoodsMap.get(index).add(good);
                            }
                        }
                        List<List<BannerData>> data = new ArrayList<>();
                        if (moduleType == 1) {
                            for (Integer index : windowGoodsMap.keySet()) {
                                List<GoodModuleDataBean.ListObj> obj = windowGoodsMap.get(index);
                                List<BannerData> child = new ArrayList<>();
                                for (int i = 0; i < obj.size(); i++) {
                                    if (i % 2 == 0) {
                                        BannerData bd = new BannerData();
                                        bd.setPicUrl1(obj.get(i).getPicUrl());
                                        bd.setPrice1(obj.get(i).getPrice());
                                        child.add(bd);
                                    } else {
                                        BannerData bd = child.get(child.size() - 1);
                                        bd.setPicUrl2(obj.get(i).getPicUrl());
                                        bd.setPrice2(obj.get(i).getPrice());
                                    }
                                }
                                data.add(child);
                            }
                        } else if (moduleType == 2) {
                            for (Integer index : windowGoodsMap.keySet()) {
                                List<GoodModuleDataBean.ListObj> obj = windowGoodsMap.get(index);
                                List<BannerData> child = new ArrayList<>();
                                if (index == 0) {
                                    for (int i = 0; i < obj.size(); i++) {
                                        if (i % 2 == 0) {
                                            BannerData bd = new BannerData();
                                            bd.setPicUrl1(obj.get(i).getPicUrl());
                                            bd.setPrice1(obj.get(i).getPrice());
                                            child.add(bd);
                                        } else {
                                            BannerData bd = child.get(child.size() - 1);
                                            bd.setPicUrl2(obj.get(i).getPicUrl());
                                            bd.setPrice2(obj.get(i).getPrice());
                                        }
                                    }
                                } else {
                                    for (int i = 0; i < obj.size(); i++) {
                                        BannerData bd = new BannerData();
                                        bd.setPicUrl1(obj.get(i).getPicUrl());
                                        bd.setPrice1(obj.get(i).getPrice());
                                        child.add(bd);
                                    }
                                }
                                data.add(child);
                            }
                        } else {
                            for (List<GoodModuleDataBean.ListObj> obj : windowGoodsMap.values()) {
                                List<BannerData> child = new ArrayList<>();
                                for (int i = 0; i < obj.size(); i++) {
                                    BannerData bd = new BannerData();
                                    bd.setPicUrl1(obj.get(i).getPicUrl());
                                    bd.setPrice1(obj.get(i).getPrice());
                                    child.add(bd);
                                }
                                data.add(child);
                            }
                        }
                        moduleGoods.postValue(data);
                    }
                });
    }

    private View setWindowView1(MagicCubesBean magicCubesBean) {
        List<MagicCubeDataBean> listBean = magicCubesBean.getDataList();
        View v = LayoutInflater.from(mContext).inflate(R.layout.provider_home_display_window1, null);
        if (listBean != null && listBean.size() > 0) {
            ConstraintLayout clCard = v.findViewById(R.id.clCard);
            View bgTop = v.findViewById(R.id.bgTop);
            TextView tvTitle = v.findViewById(R.id.tvName);
            TextView tvSlogan = v.findViewById(R.id.tvSlogan);
            TextView tvValue = v.findViewById(R.id.tvValue);
            MagicCubeDataBean bean = listBean.get(0);
            if (bean.getBgStyle() == 1) {
                int[] colors = new int[]{
                        Color.parseColor(bean.getBgColor()),
                        Color.parseColor("#ffffff")
                };
                GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
                bgTop.setBackgroundDrawable(drawable);
            } else {
                setViewBg(clCard, "", bean.getBgImg(), bean.getBgStyle());
            }
            tvTitle.setText(bean.getTitleName());
            tvTitle.setTextColor(Color.parseColor(bean.getTitleColor()));
            if (bean.getImg() != null && !bean.getImg().isEmpty()) {
                setViewBg(tvTitle, "", bean.getImg(), 2);
            }
            tvSlogan.setText(bean.getSubTitleName());
            tvSlogan.setTextColor(Color.parseColor(bean.getSubTitleNameColor()));
            Banner banner = v.findViewById(R.id.banner);
            banner.setScrollTime(400);
            banner.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    LinkDataUtil.setLinkClick(mFragment,bean.getLink());
                }
            });
            banner.addOnPageChangeListener(new OnPageChangeListener() {
                @Override
                public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                    if (positionOffset < 0.5){
                        tvValue.setAlpha(1-positionOffset * 2);
                    }else {
                        tvValue.setAlpha(positionOffset);
                    }
                }

                @Override
                public void onPageSelected(int position) {
                    BannerData bean = (BannerData) banner.getAdapter().getData(position);
                    if (bean.getPrice1() == null || bean.getPrice1().isEmpty()) {
                        tvValue.setVisibility(View.GONE);
                    } else {
                        tvValue.setVisibility(View.VISIBLE);
                        setTextPrice(tvValue, bean.getPrice1());
                    }
                }

                @Override
                public void onPageScrollStateChanged(int state) {

                }
            });
            bannerMap.put(banner, 1);
        }
        return v;
    }

    private View setWindowView2(MagicCubesBean magicCubesBean) {
        List<MagicCubeDataBean> listBean = magicCubesBean.getDataList();
        View v = LayoutInflater.from(mContext).inflate(R.layout.provider_home_display_window2, null);
        if (listBean != null && listBean.size() > 0) {
            ConstraintLayout clCard = v.findViewById(R.id.clCard);
            View bgTop = v.findViewById(R.id.bgTop);
            TextView tvTitle = v.findViewById(R.id.tvName);
            TextView tvSlogan = v.findViewById(R.id.tvSlogan);
            TextView tvTab = v.findViewById(R.id.tvTab);
            MagicCubeDataBean bean = listBean.get(0);
            if (bean.getBgStyle() == 1) {
                int[] colors = new int[]{
                        Color.parseColor(bean.getBgColor()),
                        Color.parseColor("#ffffff")
                };
                GradientDrawable drawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
                bgTop.setBackgroundDrawable(drawable);
            } else {
                setViewBg(clCard, "", bean.getBgImg(), bean.getBgStyle());
            }
            tvTitle.setText(bean.getTitleName());
            tvTitle.setTextColor(Color.parseColor(bean.getTitleColor()));
            if (bean.getImg() != null && !bean.getImg().isEmpty()) {
                setViewBg(tvTitle, "", bean.getImg(), 2);
            }
            if (bean.getAirStyle() == 1) {
                if (bean.getAirTitle().isEmpty()) {
                    tvTab.setVisibility(View.GONE);
                } else {
                    tvTab.setVisibility(View.VISIBLE);
                    tvTab.setText(bean.getAirTitle());
                    tvTab.setTextColor(Color.parseColor(bean.getAirTitleColor()));
                    if (bean.getAirColor().contains("linear-gradient")) {
                        Drawable drw = ColorUtil.parseLinearGradient(bean.getAirColor());
                        tvTab.setBackground(drw);
                    } else {
                        tvTab.setBackgroundColor(Color.parseColor(bean.getAirColor()));
                    }
                }
            } else {
                if (bean.getAirImg().isEmpty()) {
                    tvTab.setVisibility(View.GONE);
                } else {
                    tvTab.setVisibility(View.VISIBLE);
                    setViewBg(tvTab, "", bean.getAirImg(), 2);
                }
            }

            tvSlogan.setText(bean.getSubTitleName());
            tvSlogan.setTextColor(Color.parseColor(bean.getSubTitleNameColor()));
            TextView tvValue1 = v.findViewById(R.id.tvValue1);
            TextView tvValue2 = v.findViewById(R.id.tvValue2);
            LinearLayout llValue = v.findViewById(R.id.llValue);
            Banner banner = v.findViewById(R.id.banner1);
            banner.setScrollTime(400);
            banner.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    LinkDataUtil.setLinkClick(mFragment,bean.getLink());
                }
            });
            banner.addOnPageChangeListener(new OnPageChangeListener() {
                @Override
                public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                    if (positionOffset < 0.5){
                        llValue.setAlpha(1-positionOffset * 2);
                    }else {
                        llValue.setAlpha(positionOffset);
                    }
                }

                @Override
                public void onPageSelected(int position) {
                    BannerData bean = (BannerData) banner.getAdapter().getData(position);
                    if (bean.getPrice1() == null || bean.getPrice1().isEmpty()) {
                        tvValue1.setVisibility(View.GONE);
                    } else {
                        tvValue1.setVisibility(View.VISIBLE);
                        setTextPrice(tvValue1, bean.getPrice1());
                    }
                    if (bean.getPrice2() == null || bean.getPrice2().isEmpty()) {
                        tvValue2.setVisibility(View.GONE);
                    } else {
                        tvValue2.setVisibility(View.VISIBLE);
                        setTextPrice(tvValue2, bean.getPrice2());
                    }
                }

                @Override
                public void onPageScrollStateChanged(int state) {
                }
            });
            bannerMap.put(banner, 2);
        }
        return v;
    }

    private void setViewBg(View v, String color, String img, int type) {
        if (type == 1) {
            v.setBackgroundColor(Color.parseColor(color));
        } else if (type == 2) {
            Glide.with(mContext)
                    .asDrawable()
                    .load(img)
                    .into(new CustomTarget<Drawable>() {
                        @Override
                        public void onResourceReady(@NonNull Drawable resource,
                                                    @Nullable Transition<? super Drawable> transition) {
                            v.setBackgroundDrawable(resource);
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                        }
                    });
        }
    }

    class BannerItemAdapter extends BannerAdapter<BannerData, BaseViewHolderExt> {

        public BannerItemAdapter(List<BannerData> list) {
            super(list);
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(mContext, R.layout.item_banner_display_window, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, BannerData data, int position, int size) {
            RatioImageView imageView = holder.getView(R.id.ivImage);
            Glide.with(mContext).load(data.getPicUrl1()).into(imageView);
        }
    }

    class BannerItem2Adapter extends BannerAdapter<BannerData, BaseViewHolderExt> {

        public BannerItem2Adapter(List<BannerData> list) {
            super(list);
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(mContext, R.layout.item_banner_display_window2, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, BannerData data, int position, int size) {
            RatioImageView imageView1 = holder.getView(R.id.ivImage1);
            RatioImageView imageView2 = holder.getView(R.id.ivImage2);
            Glide.with(mContext).load(data.getPicUrl1()).into(imageView1);
            Glide.with(mContext).load(data.getPicUrl2()).into(imageView2);
        }
    }

    class BannerData {
        private String picUrl1;
        private String picUrl2;
        private String price1;
        private String price2;

        public String getPicUrl1() {
            return picUrl1;
        }

        public void setPicUrl1(String picUrl1) {
            this.picUrl1 = picUrl1;
        }

        public String getPicUrl2() {
            return picUrl2;
        }

        public void setPicUrl2(String picUrl2) {
            this.picUrl2 = picUrl2;
        }

        public String getPrice1() {
            return price1;
        }

        public void setPrice1(String price1) {
            this.price1 = price1;
        }

        public String getPrice2() {
            return price2;
        }

        public void setPrice2(String price2) {
            this.price2 = price2;
        }
    }

    private void setTextPrice(TextView tv, String price) {
        String pri = String.format("%.2f", Float.valueOf(price));
        MySpannableString mySpan = new MySpannableString(mContext, "¥" + pri);
        mySpan.first("¥").size(10).first(pri.substring(pri.indexOf("."))).size(12);
        tv.setText(mySpan);
    }

    private void setAlphaAnimation(View view) {
        // 创建一个AnimationSet
        AnimationSet animationSet = new AnimationSet(true);
        // 创建第一个淡入动画（AlphaAnimation）
        AlphaAnimation fadeInAnimation = new AlphaAnimation(0.0f, 1.0f);
        fadeInAnimation.setDuration(200); // 淡入时间500毫秒
        // 创建第二个淡出动画（AlphaAnimation）
        AlphaAnimation fadeOutAnimation = new AlphaAnimation(1.0f, 0.0f);
        fadeOutAnimation.setDuration(200); // 淡出时间500毫秒
        fadeOutAnimation.setStartOffset(0); // 开始淡出的时间延迟1000毫秒
        // 将两个动画添加到AnimationSet中
        animationSet.addAnimation(fadeInAnimation);
        animationSet.addAnimation(fadeOutAnimation);
        // 应用动画到View
        view.startAnimation(animationSet);
    }
}
