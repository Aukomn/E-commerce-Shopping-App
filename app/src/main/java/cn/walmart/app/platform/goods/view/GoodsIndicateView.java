package cn.walmart.app.platform.goods.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import cn.walmart.app.R;
import cn.walmart.app.group.widget.BannerRelativeLayoutView;
import cn.walmart.app.platform.goods.bean.GoodsDetailBean;
import cn.walmart.app.platform.goods.helper.GoodsDetailCallback;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.tabBar.TabEntity;
import cn.walmart.app.widget.tabBar.listener.OnSimpleTabSelectListener;

import java.util.ArrayList;

import me.yokeyword.fragmentation.SupportFragment;

public class GoodsIndicateView extends IGoodItemView{

    private  boolean isGlobal;
    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_INDECATE);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;

    public GoodsIndicateView(Context context, SupportFragment fragment, GoodsDetailCallback callback) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public GoodsIndicateView(Context context, SupportFragment fragment, GoodsDetailCallback callback,boolean isGlobal) {
        super(context);
        this.isGlobal = isGlobal;
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public GoodsIndicateView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsIndicateView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
//        ViewGroup.LayoutParams layoutParams = getLayoutParams();
//        layoutParams.height = LayoutParams.WRAP_CONTENT;
//        setLayoutParams(layoutParams);
        View view = LayoutInflater.from(context).inflate(R.layout.platform_goods_detail_indicate,null);
        holder = new BaseViewHolderExt(view);
        addView(view);
        setData(data);
        setVisibility(GONE);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        CommonTabLayout mTabLy = holder.getView(R.id.ly_tab_bar);
        mTabLy.setTabData(isGlobal? getGlobalTabEntities() : getTabEntities());
        mTabLy.setCurrentTab(0);
        mTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
//                        scrollToByTabPosition(position);
            }
        });
    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();

        tabEntityList.add(new TabEntity("详情"));
        tabEntityList.add(new TabEntity("评论"));
//        tabEntityList.add(new TabEntity("搭配"));

        return tabEntityList;
    }

    private ArrayList<CustomTabEntity> getGlobalTabEntities() {
        final ArrayList<CustomTabEntity> tabEntityList = new ArrayList<>();

        tabEntityList.add(new TabEntity("图文详情"));
        tabEntityList.add(new TabEntity("规格包装（假）"));
        tabEntityList.add(new TabEntity("售后服务（假）"));

        return tabEntityList;
    }
}
