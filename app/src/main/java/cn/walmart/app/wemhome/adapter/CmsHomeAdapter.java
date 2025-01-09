package cn.walmart.app.wemhome.adapter;

import android.os.Build;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.chad.library.adapter.base.MultipleItemRvAdapter;

import java.util.List;

import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemhome.PlatformHomeFragment;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ThreeColumnsTitle;
import cn.walmart.app.wemhome.provider.BlankSpaceProvider;
import cn.walmart.app.wemhome.provider.CouponProvider;
import cn.walmart.app.wemhome.provider.CustomerNewTryBuyProvider;
import cn.walmart.app.wemhome.provider.DisplayWindowProvider;
import cn.walmart.app.wemhome.provider.GoodsTwoClownProvider;
import cn.walmart.app.wemhome.provider.HeatMapProvider;
import cn.walmart.app.wemhome.provider.MainNavigationProvider;
import cn.walmart.app.wemhome.provider.RichTextProvider;
import cn.walmart.app.wemhome.provider.WidgetsTabsProvider;
import cn.walmart.app.wemwidget.BaseViewHolderExt;


public class CmsHomeAdapter extends MultipleItemRvAdapter<PlatformPageMultiItem, BaseViewHolderExt> {

    private final BaseFragment mFragment;
    PlatformHomeFragment platformHomeFragment;
    //实例化页签，去分页加载
    WidgetsTabsProvider widgetsTabsProvider;
    GoodsTwoClownProvider goodsTwoClownProvider;

    public static final int ITEM_FUNC_BANNER = 1;// 功能导航
    public static final int ITEM_HEAT_MAP = 2;//热图区
    public static final int ITEM_TABS = 3;//页签
    public static final int ITEM_COUPON = 4;//优惠券
    public static final int DISPLAY_WINDOW = 5;//橱窗
    public static final int CUSTOMER_NEW_TRY_BUY = 0;//新人尝鲜价
    public static final int GOODS_TWO_CLOWN = 6;//商品组件--瀑布流
    public static final int  BLANK_SPACE = 7;//辅助空白
    public static final int  RICH_TEXT = 8;//富文本


    public CmsHomeAdapter(BaseFragment mFragment) {
        super(null);
        this.mFragment = mFragment;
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
        //优惠劵
        mProviderDelegate.registerProvider(new CouponProvider(mFragment,this));
        //新人尝鲜价（商品组件）
        mProviderDelegate.registerProvider(new CustomerNewTryBuyProvider(mFragment,this));
        goodsTwoClownProvider = new GoodsTwoClownProvider(mFragment,this);
        mProviderDelegate.registerProvider(goodsTwoClownProvider);
        //辅助空白
        mProviderDelegate.registerProvider(new BlankSpaceProvider(mFragment));
        //富文本
        mProviderDelegate.registerProvider(new RichTextProvider(mFragment));
    }

    public void toPosition(long tabId,long itemId){
        if(platformHomeFragment != null){
            platformHomeFragment.scrollToPosition(tabId,itemId);
        }
    }

    public void setDefaultTab(int defaultTab){
        if(platformHomeFragment != null){
            platformHomeFragment.setDefaultTab(defaultTab);
        }
    }

    public static boolean isHttp = true;//避免removeItem的时候，接口重复请求，暂时使用

    /**
     * 移除无数据的item
     * @param item
     */
    public void removeItem(PlatformPageMultiItem item){
        isHttp = false;
        getData().remove(item);
        notifyDataSetChanged();
        //notifyItemRemoved(item);
    }


    @Override
    public void setNewData(@Nullable List<PlatformPageMultiItem> data) {
        super.setNewData(data);
        isHttp = true;
    }
}
