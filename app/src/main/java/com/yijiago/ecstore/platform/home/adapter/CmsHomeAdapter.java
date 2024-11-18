package com.yijiago.ecstore.platform.home.adapter;

import android.os.Build;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.RequiresApi;

import com.chad.library.adapter.base.MultipleItemRvAdapter;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.cmsformat.homepage.CmsHomePageFragment;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.fragment.PlatformHomeFragment;
import com.yijiago.ecstore.platform.home.mode.ThreeColumnsTitle;
import com.yijiago.ecstore.platform.home.provider.BannerProvider;
import com.yijiago.ecstore.platform.home.provider.BlankSpaceProvider;
import com.yijiago.ecstore.platform.home.provider.BulletinProvider;
import com.yijiago.ecstore.platform.home.provider.Cdata0Provider;
import com.yijiago.ecstore.platform.home.provider.Cdata10Provider;
import com.yijiago.ecstore.platform.home.provider.Cdata1Provider;
import com.yijiago.ecstore.platform.home.provider.Cdata2Provider;
import com.yijiago.ecstore.platform.home.provider.Cdata3Provider;
import com.yijiago.ecstore.platform.home.provider.Cdata4Provider;
import com.yijiago.ecstore.platform.home.provider.Cdata5Provider;
import com.yijiago.ecstore.platform.home.provider.Cdata6Provider;
import com.yijiago.ecstore.platform.home.provider.Cdata7Provider;
import com.yijiago.ecstore.platform.home.provider.Cdata8Provider;
import com.yijiago.ecstore.platform.home.provider.Cdata9Provider;
import com.yijiago.ecstore.platform.home.provider.CountDownProvider;
import com.yijiago.ecstore.platform.home.provider.CouponProvider;
import com.yijiago.ecstore.platform.home.provider.DefaultProvider;
import com.yijiago.ecstore.platform.home.provider.FuncBannerProvider;
import com.yijiago.ecstore.platform.home.provider.HeatMapProvider;
import com.yijiago.ecstore.platform.home.provider.LianShengGroupPagingProvider;
import com.yijiago.ecstore.platform.home.provider.LianShengGroupProvider;
import com.yijiago.ecstore.platform.home.provider.MultiPicProvider;
import com.yijiago.ecstore.platform.home.provider.NavSearchProviderStyle1;
import com.yijiago.ecstore.platform.home.provider.NavSearchProviderStyle2;
import com.yijiago.ecstore.platform.home.provider.NearbyShopsPagingProvider;
import com.yijiago.ecstore.platform.home.provider.NearbyShopsProvider;
import com.yijiago.ecstore.platform.home.provider.RectangleShopPagingProvider;
import com.yijiago.ecstore.platform.home.provider.RectangleShopProvider;
import com.yijiago.ecstore.platform.home.provider.RichTextProvider;
import com.yijiago.ecstore.platform.home.provider.SecKillProvider;
import com.yijiago.ecstore.platform.home.provider.ShopBannerProvider;
import com.yijiago.ecstore.platform.home.provider.ShopListPagingProvider;
import com.yijiago.ecstore.platform.home.provider.ShopListProvider;
import com.yijiago.ecstore.platform.home.provider.SingleLargePagingProvider;
import com.yijiago.ecstore.platform.home.provider.SingleLargeProvider;
import com.yijiago.ecstore.platform.home.provider.SingleRollingGoodProvider;
import com.yijiago.ecstore.platform.home.provider.SingleRollingShopProvider;
import com.yijiago.ecstore.platform.home.provider.SingleSmallPagingProvider;
import com.yijiago.ecstore.platform.home.provider.SingleSmallProvider;
import com.yijiago.ecstore.platform.home.provider.SlideProvider;
import com.yijiago.ecstore.platform.home.provider.ThreeColumnsPagingProvider;
import com.yijiago.ecstore.platform.home.provider.ThreeColumnsProvider;
import com.yijiago.ecstore.platform.home.provider.TitleProvider;
import com.yijiago.ecstore.platform.home.provider.TwoColumnsPagingProvider;
import com.yijiago.ecstore.platform.home.provider.TwoColumnsProvider;
import com.yijiago.ecstore.platform.home.provider.VideoProvider;
import com.yijiago.ecstore.platform.home.provider.WidgetsTabsProvider;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;


public class CmsHomeAdapter extends MultipleItemRvAdapter<PlatformPageMultiItem, BaseViewHolderExt> {

    private BaseFragment mFragment;

    CmsHomePageFragment cmsHomePageFragment;
    PlatformHomeFragment platformHomeFragment;
    //实例化页签，去分页加载
    WidgetsTabsProvider widgetsTabsProvider;
    TwoColumnsPagingProvider twoColumnsPagingProvider;
    ShopListPagingProvider shopListPagingProvider;
    NearbyShopsPagingProvider nearbyShopsPagingProvider;
    RectangleShopPagingProvider rectangleShopPagingProvider;
    ThreeColumnsPagingProvider threeColumnsPagingProvider;
    SingleSmallPagingProvider singleSmallPagingProvider;
    SingleLargePagingProvider singleLargePagingProvider;
    LianShengGroupPagingProvider lianShengGroupPagingProvider;

    VideoProvider videoProvider;

    public static final int ITEM_BANNER = 1;// banner
    public static final int ITEM_FUNC_BANNER = 2;// 功能导航
    public static final int ITEM_BULLETIN = 3;// 跑马灯消息
    public static final int ITEM_TITLE = 4;// 标题挂件
    public static final int ITEM_VIDEO = 5;//视频
    public static final int ITEM_MULTI_PIC = 6;//单列多图

    //魔方
    public static final int ITEM_CDATA_0 = 7;
    public static final int ITEM_CDATA_1 = 8;
    public static final int ITEM_CDATA_2 = 9;
    public static final int ITEM_CDATA_3 = 10;
    public static final int ITEM_CDATA_4 = 11;
    public static final int ITEM_CDATA_5 = 12;
    public static final int ITEM_CDATA_6 = 13;
    public static final int ITEM_CDATA_7 = 14;
    public static final int ITEM_CDATA_8 = 15;
    public static final int ITEM_CDATA_9 = 16;
    public static final int ITEM_CDATA_10 = 17;

    public static final int ITEM_SLIDE_SHOW = 18;//单行多图
    public static final int ITEM_HEAT_MAP = 19;//热图区
    public static final int ITEM_GOODS_R1C3 = 20;//一行三列商品
    public static final int ITEM_TABS = 21;//页签
    public static final int SINGLE_ROLLING_SHOP = 22;//单行滚动店铺
    public static final int RECTANGLE_SHOP = 23;//矩形店铺
    public static final int SHOP_LIST = 24;//店铺列表
    public static final int COUNT_DOWN = 25;//倒计时挂件

    public static final int SINGLE_ROLLING_GOODS = 26;//单行滚动商品
    public static final int SINGLE_LARGE = 27;//单行大图
    public static final int LIAN_SHENG_GROUP_PAGING = 47;//联盛团分页
    public static final int SINGLE_SMALL = 28;//单行小图
    public static final int ITEM_COUPON = 29;//优惠券
    public static final int LIAN_SHENG_GROUP = 30;//联盛团
    public static final int ITEM_GOODS_R1C2 = 31;//一行两列
    public static final int SEC_KILL = 32;//秒杀
    public static final int  NAV_SEARCH_1 = 33;//搜索框样式1
    public static final int  NAV_SEARCH_2 = 34;//搜索框样式2
    public static final int  SHOP_BANNER = 35;//店铺轮播
    public static final int  BLANK_SPACE = 36;//辅助空白
    public static final int  NEAR_SHOPS = 37;//附近商店
    public static final int  RICH_TEXT = 38;//富文本
    public static final int  DEFAULT_TYPE = 39;//默认type，防止出现未定义的type，出现闪退

    //未分页的情况，单独处理下(固定数量)
    public static final int ITEM_GOODS_R1C2_FIX_NUM = 41;//一行两列
    public static final int ITEM_GOODS_R1C3_FIX_NUM = 42;//一行三列商品
    public static final int SINGLE_LARGE_FIX_NUM = 43;//单行大图
    public static final int SINGLE_SMALL_FIX_NUM = 44;//单行小图

    public static final int RECTANGLE_SHOP_FIX_NUM = 45;//矩形店铺
    public static final int SHOP_LIST_FIX_NUM = 46;//店铺列表

    public CmsHomeAdapter(BaseFragment mFragment) {
        super(null);
        this.mFragment = mFragment;
        finishInitialize();
    }

    public CmsHomeAdapter(BaseFragment mFragment, CmsHomePageFragment cmsHomePageFragment) {
        super(null);
        this.mFragment = mFragment;
        this.cmsHomePageFragment = cmsHomePageFragment;
        finishInitialize();
    }

    public CmsHomeAdapter(BaseFragment mFragment, PlatformHomeFragment platformHomeFragment) {
        super(null);
        this.mFragment = mFragment;
        this.platformHomeFragment = platformHomeFragment;
        finishInitialize();
    }

    public void checkItem(ThreeColumnsTitle cate){
        widgetsTabsProvider.refreshThreeColumns(cate);
    }

    public void checkNSFenLei(TextView tv_fenlei){
        nearbyShopsPagingProvider.showFenLeiPop(tv_fenlei);
    }

    public void checkNSMerge(TextView tv_merge){
        nearbyShopsPagingProvider.showPop(tv_merge);
    }

    public void checkNSFilter(TextView tv_filter){
        nearbyShopsPagingProvider.showScreenPop(tv_filter);
    }

    public void checkNSDistance(){
        nearbyShopsPagingProvider.clickDistance();
    }

    //通知页签里的内容去分页
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void load(int lastCmsTypeNum){
        switch (lastCmsTypeNum) {
            case CmsHomeAdapter.ITEM_TABS:
                if(widgetsTabsProvider != null){
                    Log.v("asdasdasdas","00000==========tabCurrentWidgets");
                    widgetsTabsProvider.load();
                }
                break;
            case CmsHomeAdapter.SHOP_LIST:
                if(shopListPagingProvider != null){
                    shopListPagingProvider.load();
                }
                break;
            case CmsHomeAdapter.ITEM_GOODS_R1C2:
                if(twoColumnsPagingProvider != null){
                    twoColumnsPagingProvider.load();
                }
                break;
            case CmsHomeAdapter.NEAR_SHOPS:
                if(nearbyShopsPagingProvider != null){
                    nearbyShopsPagingProvider.load();
                }
                break;
            case CmsHomeAdapter.RECTANGLE_SHOP:
                if(rectangleShopPagingProvider != null){
                    rectangleShopPagingProvider.load();
                }
                break;
            case CmsHomeAdapter.ITEM_GOODS_R1C3:
                if(threeColumnsPagingProvider != null){
                    threeColumnsPagingProvider.load();
                }
                break;
            case CmsHomeAdapter.SINGLE_SMALL:
                if(singleSmallPagingProvider != null){
                    singleSmallPagingProvider.load();
                }
                break;
            case CmsHomeAdapter.SINGLE_LARGE:
                if(singleLargePagingProvider != null){
                    singleLargePagingProvider.load();
                }
                break;
            case CmsHomeAdapter.LIAN_SHENG_GROUP_PAGING:
                if(lianShengGroupPagingProvider != null){
                    lianShengGroupPagingProvider.load();
                }
                break;
        }
    }

    public void stopVideo(){
        if(videoProvider != null){
            videoProvider.stopVideo();
        }
    }

    @Override
    protected int getViewType(PlatformPageMultiItem platformPageMultiItem) {
        int type = platformPageMultiItem.getItemType();
        return type;
    }

    @Override
    public void registerItemProvider() {
        //首页banner
        mProviderDelegate.registerProvider(new BannerProvider(mFragment));
        //跑马灯消息
        mProviderDelegate.registerProvider(new BulletinProvider(mFragment));
        //功能导航
        mProviderDelegate.registerProvider(new FuncBannerProvider(mFragment));
        //热图
        mProviderDelegate.registerProvider(new HeatMapProvider(mFragment));
        //单列多图
        mProviderDelegate.registerProvider(new MultiPicProvider(mFragment));
        //标题挂件---更多》》
        mProviderDelegate.registerProvider(new TitleProvider(mFragment));
        //视频
        videoProvider = new VideoProvider();
        mProviderDelegate.registerProvider(videoProvider);
        //页签
        widgetsTabsProvider = new WidgetsTabsProvider(mFragment,this);
        mProviderDelegate.registerProvider(widgetsTabsProvider);
        //单行多图
        mProviderDelegate.registerProvider(new SlideProvider(mFragment));
        //一行三列
        threeColumnsPagingProvider = new ThreeColumnsPagingProvider(mFragment);
        mProviderDelegate.registerProvider(threeColumnsPagingProvider);
        //魔方0
        mProviderDelegate.registerProvider(new Cdata0Provider(mFragment));
        //魔方1
        mProviderDelegate.registerProvider(new Cdata1Provider(mFragment));
        //魔方2
        mProviderDelegate.registerProvider(new Cdata2Provider(mFragment));
        //魔方3
        mProviderDelegate.registerProvider(new Cdata3Provider(mFragment));
        //魔方4
        mProviderDelegate.registerProvider(new Cdata4Provider(mFragment));
        //魔方5
        mProviderDelegate.registerProvider(new Cdata5Provider(mFragment));
        //魔方6
        mProviderDelegate.registerProvider(new Cdata6Provider(mFragment));
        //魔方7
        mProviderDelegate.registerProvider(new Cdata7Provider(mFragment));
        //魔方8
        mProviderDelegate.registerProvider(new Cdata8Provider(mFragment));
        //魔方9
        mProviderDelegate.registerProvider(new Cdata9Provider(mFragment));
        //魔方10
        mProviderDelegate.registerProvider(new Cdata10Provider(mFragment));
        //单行滚动店铺
        mProviderDelegate.registerProvider(new SingleRollingShopProvider(mFragment));
        //矩形店铺
        rectangleShopPagingProvider = new RectangleShopPagingProvider(mFragment);
        mProviderDelegate.registerProvider(rectangleShopPagingProvider);
        //店铺列表
        shopListPagingProvider = new ShopListPagingProvider(mFragment);
        mProviderDelegate.registerProvider(shopListPagingProvider);
        //倒计时
        mProviderDelegate.registerProvider(new CountDownProvider(mFragment));
        //单行滚动商品
        mProviderDelegate.registerProvider(new SingleRollingGoodProvider(mFragment));
        //单行大图
        singleLargePagingProvider = new SingleLargePagingProvider(mFragment);
        mProviderDelegate.registerProvider(singleLargePagingProvider);
        //连胜团（分页）
        lianShengGroupPagingProvider = new LianShengGroupPagingProvider(mFragment);
        mProviderDelegate.registerProvider(lianShengGroupPagingProvider);
        //单行小图
        singleSmallPagingProvider = new SingleSmallPagingProvider(mFragment);
        mProviderDelegate.registerProvider(singleSmallPagingProvider);
        //优惠劵
        mProviderDelegate.registerProvider(new CouponProvider(mFragment));
        //联盛团
        mProviderDelegate.registerProvider(new LianShengGroupProvider(mFragment));
        //一行两列
        twoColumnsPagingProvider = new TwoColumnsPagingProvider(mFragment);
        mProviderDelegate.registerProvider(twoColumnsPagingProvider);
        //秒杀
        mProviderDelegate.registerProvider(new SecKillProvider(mFragment));
        //搜索框样式1
        mProviderDelegate.registerProvider(new NavSearchProviderStyle1(mFragment));
        //搜索框样式2
        mProviderDelegate.registerProvider(new NavSearchProviderStyle2(mFragment));
        //店铺轮播
        mProviderDelegate.registerProvider(new ShopBannerProvider(mFragment));
        //辅助空白
        mProviderDelegate.registerProvider(new BlankSpaceProvider(mFragment));
        //附近推荐
        nearbyShopsPagingProvider = new NearbyShopsPagingProvider(mFragment,this);
        mProviderDelegate.registerProvider(nearbyShopsPagingProvider);
        //富文本
        mProviderDelegate.registerProvider(new RichTextProvider(mFragment));
        //默认类型
        mProviderDelegate.registerProvider(new DefaultProvider());

        //一行两列未分页
        mProviderDelegate.registerProvider(new TwoColumnsProvider(mFragment));
        //一行三列未分页
        mProviderDelegate.registerProvider(new ThreeColumnsProvider(mFragment));
        //单行大图未分页
        mProviderDelegate.registerProvider(new SingleLargeProvider(mFragment));
        //单行小图未分页
        mProviderDelegate.registerProvider(new SingleSmallProvider(mFragment));
        //矩形店铺未分页
        mProviderDelegate.registerProvider(new RectangleShopProvider(mFragment));
        //店铺列表未分页
        mProviderDelegate.registerProvider(new ShopListProvider(mFragment));

    }

    public void toPosition(long tabId,long itemId){
        if(platformHomeFragment != null){
            platformHomeFragment.scrollToPosition(tabId,itemId);
        }else if(cmsHomePageFragment != null){
            cmsHomePageFragment.scrollToPosition(tabId,itemId);
        }
    }

    public void setDefaultTab(int defaultTab){
        if(platformHomeFragment != null){
            platformHomeFragment.setDefaultTab(defaultTab);
        }
    }

    public void setSortTypeDesc(String sortTypeDesc){
        if(cmsHomePageFragment != null){
            cmsHomePageFragment.setSortTypeDesc(sortTypeDesc);
        }
    }

    public void setAdapterEmpty(){
        if(cmsHomePageFragment != null){
            cmsHomePageFragment.setAdapterEmpty();
        }
    }
}
