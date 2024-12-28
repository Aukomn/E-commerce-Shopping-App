package cn.walmart.app.platform.home.adapter;

import android.os.Build;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.chad.library.adapter.base.MultipleItemRvAdapter;

import java.util.List;

import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.cmsformat.homepage.CmsHomePageFragment;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.fragment.PlatformHomeFragment;
import cn.walmart.app.platform.home.mode.ThreeColumnsTitle;
import cn.walmart.app.platform.home.provider.BannerProvider;
import cn.walmart.app.platform.home.provider.BlankSpaceProvider;
import cn.walmart.app.platform.home.provider.Cdata0Provider;
import cn.walmart.app.platform.home.provider.Cdata10Provider;
import cn.walmart.app.platform.home.provider.Cdata1Provider;
import cn.walmart.app.platform.home.provider.Cdata2Provider;
import cn.walmart.app.platform.home.provider.Cdata3Provider;
import cn.walmart.app.platform.home.provider.Cdata4Provider;
import cn.walmart.app.platform.home.provider.Cdata5Provider;
import cn.walmart.app.platform.home.provider.Cdata6Provider;
import cn.walmart.app.platform.home.provider.Cdata7Provider;
import cn.walmart.app.platform.home.provider.Cdata8Provider;
import cn.walmart.app.platform.home.provider.Cdata9Provider;
import cn.walmart.app.platform.home.provider.CountDownProvider;
import cn.walmart.app.platform.home.provider.CouponProvider;
import cn.walmart.app.platform.home.provider.CustomerNewTryBuyProvider;
import cn.walmart.app.platform.home.provider.DefaultProvider;
import cn.walmart.app.platform.home.provider.DisplayWindowProvider;
import cn.walmart.app.platform.home.provider.GoodsTwoClownProvider;
import cn.walmart.app.platform.home.provider.HeatMapProvider;
import cn.walmart.app.platform.home.provider.LianShengGroupPagingProvider;
import cn.walmart.app.platform.home.provider.MainNavigationProvider;
import cn.walmart.app.platform.home.provider.MultiPicProvider;
import cn.walmart.app.platform.home.provider.NavSearchProviderStyle1;
import cn.walmart.app.platform.home.provider.NavSearchProviderStyle2;
import cn.walmart.app.platform.home.provider.NearbyShopsPagingProvider;
import cn.walmart.app.platform.home.provider.RectangleShopPagingProvider;
import cn.walmart.app.platform.home.provider.RectangleShopProvider;
import cn.walmart.app.platform.home.provider.RichTextProvider;
import cn.walmart.app.platform.home.provider.SecKillProvider;
import cn.walmart.app.platform.home.provider.ShopBannerProvider;
import cn.walmart.app.platform.home.provider.ShopListPagingProvider;
import cn.walmart.app.platform.home.provider.ShopListProvider;
import cn.walmart.app.platform.home.provider.SingleLargePagingProvider;
import cn.walmart.app.platform.home.provider.SingleLargeProvider;
import cn.walmart.app.platform.home.provider.SingleRollingGoodProvider;
import cn.walmart.app.platform.home.provider.SingleRollingShopProvider;
import cn.walmart.app.platform.home.provider.SingleSmallPagingProvider;
import cn.walmart.app.platform.home.provider.SingleSmallProvider;
import cn.walmart.app.platform.home.provider.SlideProvider;
import cn.walmart.app.platform.home.provider.ThreeColumnsPagingProvider;
import cn.walmart.app.platform.home.provider.ThreeColumnsProvider;
import cn.walmart.app.platform.home.provider.TitleProvider;
import cn.walmart.app.platform.home.provider.TwoColumnsPagingProvider;
import cn.walmart.app.platform.home.provider.TwoColumnsProvider;
import cn.walmart.app.platform.home.provider.VideoProvider;
import cn.walmart.app.platform.home.provider.WidgetsTabsProvider;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;


public class CmsHomeAdapter extends MultipleItemRvAdapter<PlatformPageMultiItem, BaseViewHolderExt> {

    private BaseFragment mFragment;

    CmsHomePageFragment cmsHomePageFragment;
    PlatformHomeFragment platformHomeFragment;
    //实例化页签，去分页加载
    WidgetsTabsProvider widgetsTabsProvider;
    GoodsTwoClownProvider goodsTwoClownProvider;
    TwoColumnsPagingProvider twoColumnsPagingProvider;
    ShopListPagingProvider shopListPagingProvider;
    NearbyShopsPagingProvider nearbyShopsPagingProvider;
    RectangleShopPagingProvider rectangleShopPagingProvider;
    ThreeColumnsPagingProvider threeColumnsPagingProvider;
    SingleSmallPagingProvider singleSmallPagingProvider;
    SingleLargePagingProvider singleLargePagingProvider;
    LianShengGroupPagingProvider lianShengGroupPagingProvider;

    VideoProvider videoProvider;

    public static final int ITEM_FUNC_BANNER = 2;// 功能导航
    public static final int ITEM_HEAT_MAP = 19;//热图区
    public static final int ITEM_TABS = 21;//页签
    public static final int ITEM_COUPON = 29;//优惠券
    public static final int DISPLAY_WINDOW = 48;//橱窗
    public static final int ITEM_GOODS_R1C2 = 31;//一行两列
    //未分页的情况，单独处理下(固定数量)
    public static final int ITEM_GOODS_R1C2_FIX_NUM = 41;//一行两列

    public static final int ITEM_BANNER = 1;// banner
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
    public static final int ITEM_GOODS_R1C3 = 20;//一行三列商品
    public static final int SINGLE_ROLLING_SHOP = 22;//单行滚动店铺
    public static final int RECTANGLE_SHOP = 23;//矩形店铺
    public static final int SHOP_LIST = 24;//店铺列表
    public static final int COUNT_DOWN = 25;//倒计时挂件
    public static final int SINGLE_ROLLING_GOODS = 26;//单行滚动商品
    public static final int SINGLE_LARGE = 27;//单行大图
    public static final int LIAN_SHENG_GROUP_PAGING = 47;//联盛团分页
    public static final int SINGLE_SMALL = 28;//单行小图
    public static final int LIAN_SHENG_GROUP = 30;//联盛团
    public static final int SEC_KILL = 32;//秒杀
    public static final int  NAV_SEARCH_1 = 33;//搜索框样式1
    public static final int  NAV_SEARCH_2 = 34;//搜索框样式2
    public static final int  SHOP_BANNER = 35;//店铺轮播
    public static final int  BLANK_SPACE = 36;//辅助空白
    public static final int  NEAR_SHOPS = 37;//附近商店
    public static final int  RICH_TEXT = 38;//富文本
    public static final int  DEFAULT_TYPE = 39;//默认type，防止出现未定义的type，出现闪退
    public static final int ITEM_GOODS_R1C3_FIX_NUM = 42;//一行三列商品
    public static final int SINGLE_LARGE_FIX_NUM = 43;//单行大图
    public static final int SINGLE_SMALL_FIX_NUM = 44;//单行小图

    public static final int RECTANGLE_SHOP_FIX_NUM = 45;//矩形店铺
    public static final int SHOP_LIST_FIX_NUM = 46;//店铺列表
    public static final int CUSTOMER_NEW_TRY_BUY = 0;//新人尝鲜价
    public static final int GOODS_TWO_CLOWN = 49;//商品组件--瀑布流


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
        //lastCmsTypeNum = CmsHomeAdapter.ITEM_TABS;
        switch (lastCmsTypeNum) {
            case CmsHomeAdapter.GOODS_TWO_CLOWN:
                if(goodsTwoClownProvider != null){
                    goodsTwoClownProvider.load();
                }
                break;
            case CmsHomeAdapter.ITEM_TABS:
                if(widgetsTabsProvider != null){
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
    protected void convert(@NonNull BaseViewHolderExt helper, PlatformPageMultiItem item) {
        if (item.getItemType()==ITEM_TABS){
            isHttp = true;
        }
        super.convert(helper, item);
    }

    @Override
    public void registerItemProvider() {
        //功能导航
        //mProviderDelegate.registerProvider(new FuncBannerProvider(mFragment));
        mProviderDelegate.registerProvider(new MainNavigationProvider(mFragment));
        //热图
        mProviderDelegate.registerProvider(new HeatMapProvider(mFragment));
        //页签
        widgetsTabsProvider = new WidgetsTabsProvider(mFragment,this);
        mProviderDelegate.registerProvider(widgetsTabsProvider);
        //橱窗
        mProviderDelegate.registerProvider(new DisplayWindowProvider(mFragment));
        //一行两列
        twoColumnsPagingProvider = new TwoColumnsPagingProvider(mFragment);
        mProviderDelegate.registerProvider(twoColumnsPagingProvider);
        //一行三列
        threeColumnsPagingProvider = new ThreeColumnsPagingProvider(mFragment);
        mProviderDelegate.registerProvider(threeColumnsPagingProvider);
        //优惠劵
        mProviderDelegate.registerProvider(new CouponProvider(mFragment,this));
        //新人尝鲜价（商品组件）
        mProviderDelegate.registerProvider(new CustomerNewTryBuyProvider(mFragment,this));
        goodsTwoClownProvider = new GoodsTwoClownProvider(mFragment,this);
        mProviderDelegate.registerProvider(goodsTwoClownProvider);
        //辅助空白
        mProviderDelegate.registerProvider(new BlankSpaceProvider(mFragment));

        //首页banner
        mProviderDelegate.registerProvider(new BannerProvider(mFragment));
        //跑马灯消息
//        mProviderDelegate.registerProvider(new BulletinProvider(mFragment));
        //单列多图
        mProviderDelegate.registerProvider(new MultiPicProvider(mFragment));
        //标题挂件---更多》》
        mProviderDelegate.registerProvider(new TitleProvider(mFragment));
        //视频
//        videoProvider = new VideoProvider();
//        mProviderDelegate.registerProvider(videoProvider);
        //单行多图
        mProviderDelegate.registerProvider(new SlideProvider(mFragment));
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
//        lianShengGroupPagingProvider = new LianShengGroupPagingProvider(mFragment);
//        mProviderDelegate.registerProvider(lianShengGroupPagingProvider);
        //单行小图
        singleSmallPagingProvider = new SingleSmallPagingProvider(mFragment);
        mProviderDelegate.registerProvider(singleSmallPagingProvider);
        //联盛团
//        mProviderDelegate.registerProvider(new LianShengGroupProvider(mFragment));
        //秒杀
        mProviderDelegate.registerProvider(new SecKillProvider(mFragment));
        //搜索框样式1
        mProviderDelegate.registerProvider(new NavSearchProviderStyle1(mFragment));
        //搜索框样式2
        mProviderDelegate.registerProvider(new NavSearchProviderStyle2(mFragment));
        //店铺轮播
        mProviderDelegate.registerProvider(new ShopBannerProvider(mFragment));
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

//    @Override
//    public void onBindViewHolder(BaseViewHolderExt holder, int position) {
//        super.onBindViewHolder(holder, position);
//        onLisionRecyBing.onRecyViewHolser(holder,position);
//    }
//    public OnLisionRecyBing onLisionRecyBing;
//    public void setOnLisonViewHolder(OnLisionRecyBing onLisionRecy){
//        onLisionRecyBing=onLisionRecy;
//    }

    public interface OnLisionRecyBing{
        void onRecyViewHolser(BaseViewHolderExt holder,int position);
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
    public static boolean isHttp = true;//避免removeItem的时候，接口重复请求，暂时使用

    /**
     * 移除无数据的item
     * @param item
     */
    public void removeItem(PlatformPageMultiItem item){
        getData().remove(item);
        isHttp = false;
        notifyDataSetChanged();
        //notifyItemRemoved(item);
    }


    @Override
    public void setNewData(@Nullable List<PlatformPageMultiItem> data) {
        super.setNewData(data);
        isHttp = true;
    }
}
