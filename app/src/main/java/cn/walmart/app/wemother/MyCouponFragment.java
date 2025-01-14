package cn.walmart.app.wemother;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.flyco.tablayout.SlidingTabLayout;
import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemother.coupon.MyCouponListFragment;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemwidget.adapter.QuickPagerAdapter;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/12 14:34
 * @description : 我的优惠券 - 容器
 */
public class MyCouponFragment extends BaseFragment {

    @BindView(R.id.ly_tab)
    SlidingTabLayout mTabLy;

    @BindView(R.id.my_coupons)
    ViewPager myCouponsViewPager;

    boolean isFirst=true;

    @Override
    protected int getLayoutId() {
        return R.layout.my_coupons;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();

        BuriedPointUtil.getInstance().addPageViewPoint(isFirst,getPath(),null);
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        isFirst=false;
        BuriedPointUtil.getInstance().addPageLeavePoint(getPath(),null);
    }

    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        bindTab();
    }


    private void bindTab() {
        String[] titles = getTitles();

        myCouponsViewPager.setOffscreenPageLimit(3);
        myCouponsViewPager.setAdapter(new QuickPagerAdapter(getChildFragmentManager(), getFragments(titles)));

        mTabLy.setViewPager(myCouponsViewPager, titles);
    }

    private List<Fragment> getFragments(String[] titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            String orderType = "";
            switch (i) {
                case 0:
                    orderType = "0";
                    break;
                case 1:
                    orderType = "2";
                    break;
                case 2:
                    orderType = "21";
                    break;
                case 3:
                    orderType = "-1";
                    break;
            }
            fragments.add(MyCouponListFragment.getInstance(orderType));
        }
        return fragments;
    }

    private String[] getTitles() {
        return new String[]{"全部", "全场券", "商品券", "历史优惠券"};
    }


    @Override
    public Path getPath() {
        Path path=super.getPath();
        path.path= BuriedPointConstantPath.myCoupon; // 页面主路径
        path.pageName="我的优惠券"; // 页面名称
//        path.pageId=""; // 页面ID

        return path;
    }
}
