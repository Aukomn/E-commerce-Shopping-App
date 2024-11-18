package com.yijiago.ecstore.platform.goods.fragment;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseSectionQuickAdapter;
import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.chad.library.adapter.base.entity.SectionEntity;
import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetail;
import com.yijiago.ecstore.platform.goods.bean.ShopVO;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.tabBar.TabEntity;
import com.yijiago.ecstore.widget.tabBar.listener.OnSimpleTabSelectListener;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;

//图文详情
public class GoodsDetailMoreFragment extends LinearLayout {

    SmartRefreshLayout mRefreshLy;

    CommonTabLayout mTabLy;

    RecyclerView mMorePagerLy;

    DetailMorePagerAdapter mPagerAdapter;

    GoodsDetail mGoodsDetail;

    public GoodsDetailMoreFragment(Context context) {
        super(context);
    }

    public GoodsDetailMoreFragment(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public GoodsDetailMoreFragment(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        mRefreshLy = findViewById(R.id.ly_pull_refresh);
        mTabLy = findViewById(R.id.ly_tab_bar);
        mMorePagerLy = findViewById(R.id.ly_detail_more_pager);

        mRefreshLy.setEnableRefresh(true);
        mRefreshLy.setEnableOverScrollBounce(true);

    }

    public void setGoodsDetail(GoodsDetail goodsDetail) {
        this.mGoodsDetail = goodsDetail;
        loadInfo();
    }

    public void loadInfo(){
        final ArrayList<CustomTabEntity> tabEntities = new ArrayList<>();
        tabEntities.add(new TabEntity("图文详情", 0, 0));
        if (!mGoodsDetail.getShop().isService()) {
            tabEntities.add(new TabEntity("规格包装", 0, 0));
            tabEntities.add(new TabEntity("售后服务", 0, 0));
        }

//        final ArrayList<Fragment> fragments = new ArrayList<>();
//        fragments.add(new GoodsDetailImagesFragment());
//        fragments.add(new GoodsDetailStandardsFragment());
//        fragments.add(new GoodsDetailSalesServiceFragment());
//        mTabLy.setTabData(tabEntities, getActivity(), R.id.ly_detail_more_pager, fragments);

        mTabLy.setTabData(tabEntities);
        mTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                //mMorePagerLy.setCurrentItem(position);
            }
        });
        if (mGoodsDetail.getShop().isService()) {
            mTabLy.setTextsize(17);
            mTabLy.setIndicatorHeight(0);
            mTabLy.setTextSelectColor(getResources().getColor(R.color.color_333333));
        }

        final List<PagerItemEntity> pagerItemList = new ArrayList<>();
        pagerItemList.add(new PagerItemEntity(DetailMorePagerAdapter.ITEM_IMAGES, mGoodsDetail));
        if (!mGoodsDetail.getShop().isService()) {
            pagerItemList.add(new PagerItemEntity(DetailMorePagerAdapter.ITEM_STANDARDS, mGoodsDetail));
            pagerItemList.add(new PagerItemEntity(DetailMorePagerAdapter.ITEM_SALES_SERVICE, mGoodsDetail));
        }

        mPagerAdapter = new DetailMorePagerAdapter(pagerItemList);

        //mMorePagerLy.setOrientation(ViewPager2.ORIENTATION_HORIZONTAL);
        mMorePagerLy.setAdapter(mPagerAdapter);
        /*mMorePagerLy.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                mTabLy.postDelayed(() -> {
                    mTabLy.setCurrentTab(position);
                }, 200);
            }
        });*/
    }

    class DetailMorePagerAdapter extends BaseMultiItemQuickAdapter<PagerItemEntity, BaseViewHolderExt> {

        public static final int ITEM_IMAGES = 0;
        public static final int ITEM_STANDARDS = 1;
        public static final int ITEM_SALES_SERVICE = 2;

        public DetailMorePagerAdapter(List<PagerItemEntity> data) {
            super(data);

            addItemType(ITEM_IMAGES, R.layout.platform_goods_detail_more_images);
            addItemType(ITEM_STANDARDS, R.layout.platform_goods_detail_more_standards);
            addItemType(ITEM_SALES_SERVICE, R.layout.platform_goods_detail_more_sales_service);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PagerItemEntity item) {
            switch (item.getItemType()) {
                case ITEM_IMAGES:

                     helper.loadWebData(R.id.wv_more_images, item.getGoodsDetail().getItem().getWap_desc());
                    break;
                case ITEM_STANDARDS:

                    bindBasicInfo(helper, item);
                    break;
                case ITEM_SALES_SERVICE:

                    final ShopVO shop = item.getGoodsDetail().getShop();
                    if (shop != null) {
                        final String after_service = shop.getAfter_service();
                        if (!TextUtils.isEmpty(after_service)) {
                            helper.setText(R.id.tv_sale_after_service, after_service);
                        }
                    }
                    break;
            }
        }

        private void bindBasicInfo(BaseViewHolderExt helper, PagerItemEntity item) {
            final GoodsDetail goodsDetail = item.getGoodsDetail();
            if (goodsDetail == null || goodsDetail.getItem() == null) {
                return;
            }

            final LinkedHashMap<String, LinkedHashMap<String, String>> params = goodsDetail.getItem().getParams();
            if (params == null || params.size() == 0) {
                return;
            }

            final List<StandardsBasicItem> basicItemList = new ArrayList();
            for (Map.Entry<String, LinkedHashMap<String, String>> entry : params.entrySet()) {
                basicItemList.add(new StandardsBasicItem(true, entry.getKey()));
                for (Map.Entry<String, String> basicKeyValue : entry.getValue().entrySet()) {
                    basicItemList.add(new StandardsBasicItem(basicKeyValue));
                }
            }

            RecyclerView basicInfoRV = helper.getView(R.id.rv_basic_info);
            basicInfoRV.setAdapter(new BaseSectionQuickAdapter<StandardsBasicItem, BaseViewHolderExt>(
                    R.layout.platform_goods_detail_more_standards_item,
                    R.layout.platform_goods_detail_more_standards_header, basicItemList) {
                @Override
                protected void convertHead(BaseViewHolderExt helper, StandardsBasicItem item) {
                    helper.setText(R.id.tv_basic_info_section, item.header);
                }

                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, StandardsBasicItem item) {
                    helper.setTextExt(R.id.tv_basic_field, item.t.getKey() + "：")
                            .setText(R.id.tv_basic_desc, item.t.getValue());
                }
            });
        }
    }

    class PagerItemEntity implements MultiItemEntity {
        private int itemType;
        private GoodsDetail goodsDetail;

        @Override
        public int getItemType() {
            return itemType;
        }

        public PagerItemEntity(int itemType, GoodsDetail goodsDetail) {
            this.itemType = itemType;
            this.goodsDetail = goodsDetail;
        }

        public void setItemType(int itemType) {
            this.itemType = itemType;
        }

        public GoodsDetail getGoodsDetail() {
            return goodsDetail;
        }

        public void setGoodsDetail(GoodsDetail goodsDetail) {
            this.goodsDetail = goodsDetail;
        }
    }

    class StandardsBasicItem extends SectionEntity<Map.Entry<String, String>> {
        public StandardsBasicItem(boolean isHeader, String header) {
            super(isHeader, header);
        }

        public StandardsBasicItem(Map.Entry<String, String> stringStringMap) {
            super(stringStringMap);
        }
    }

}
