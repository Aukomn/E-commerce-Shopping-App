package cn.walmart.app.wemmodel.event;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

//标签栏事件
public class TabBarEvent extends BaseEvent {

    @IntDef(value = {
            PAGE_HOME,
            PAGE_MARKETS,
            PAGE_MALL,
            PAGE_GLOBAL,
            PAGE_SPECIAL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Page {
    }

    public static final int PAGE_HOME = 0;// 平台首页
    public static final int PAGE_MARKETS = 1;// 超市到家
    public static final int PAGE_MALL = 2;// 购物中心
    public static final int PAGE_GLOBAL = 3;// 全球购
    public static final int PAGE_SPECIAL = 4;// 精选好货

    @IntDef(value = {
            EVENT_TYPE_CHANGED,
            EVENT_TYPE_HOLDER,
            EVENT_TYPE_BADGE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EventType {
    }

    public static final int EVENT_TYPE_CHANGED = 0;// 切换 Tab
    public static final int EVENT_TYPE_HOLDER = 1;// 显示回到顶部按钮
    public static final int EVENT_TYPE_BADGE = 2;// 更新 Tab 角标
    //隐藏标签
    public static final int HIDE_TAB = 1;
    //是否隐藏标签栏
    private boolean mHideTab = false;

    public boolean isHideTab() {
        return mHideTab;
    }

    public TabBarEvent(Object sender, int type, boolean hideTab) {
        super(sender, type);
        mHideTab = hideTab;
    }

    //选择某个标签
    @Deprecated
    public static final int SELECT_TAB = 0;
    // 显示隐藏 Tab Holder
    @Deprecated
    public static final int TYPE_TAB_HOLDER = 1;
    // 更新 Tab Badge 状态
    @Deprecated
    public static final int TYPE_TAB_BADGE = 2;

    //下标
    private int mIndex;

    private boolean holderStatus;

    private int badgeNumber;

    @Page
    private int pageType;
    @EventType
    private int eventType;

    public int getIndex() {
        return mIndex;
    }

    public TabBarEvent setIndex(int index) {
        this.mIndex = index;
        return this;
    }

    public TabBarEvent() {
        super();
    }

    public TabBarEvent(Object sender, int type, int position) {
        super(sender, type);
        mIndex = position;
    }

    public boolean isHolderStatus() {
        return holderStatus;
    }

    public TabBarEvent setHolderStatus(boolean holderStatus) {
        this.holderStatus = holderStatus;
        return this;
    }

    public int getBadgeNumber() {
        return badgeNumber;
    }

    public TabBarEvent setBadgeNumber(int badgeNumber) {
        this.badgeNumber = badgeNumber;
        return this;
    }

    @Page
    public int getPageType() {
        return pageType;
    }

    public TabBarEvent setPageType(@Page int pageType) {
        this.pageType = pageType;
        return this;
    }

    @EventType
    public int getEventType() {
        return eventType;
    }

    public TabBarEvent setEventType(@EventType int eventType) {
        this.eventType = eventType;
        return this;
    }
}
