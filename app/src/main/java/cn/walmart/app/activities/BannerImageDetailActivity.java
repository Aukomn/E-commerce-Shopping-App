package cn.walmart.app.activities;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import android.view.View;

import java.util.ArrayList;
import java.util.List;

import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;
import cn.walmart.app.R;
import cn.walmart.app.activities.adapter.TwoPageAdapter;
import cn.walmart.app.activities.bean.BigImageBean;
import cn.walmart.app.base.activity.BaseActivity;
import cn.walmart.app.platform.goods.fragment.BannerImageFragment;
import cn.walmart.app.platform.goods.fragment.BannerVideoFragment;

public class BannerImageDetailActivity extends BaseActivity {

    ViewPager2 viewpage;

    com.google.android.material.tabs.TabLayout mTabLayout;

    private final List<Fragment> mFragments = new ArrayList<>();
    private final List<String> titles = new ArrayList<>();

    @Override
    protected int getLayoutId() {
        return R.layout.activity_banner_image_detail;
    }

    @Override
    protected void init(View view) {
        viewpage = findViewById(R.id.viewpage);
        mTabLayout = findViewById(R.id.tab_layout);

        ArrayList<BigImageBean> bigImageBeans = getIntent().getParcelableArrayListExtra("data");

        titles.add("视频");
        titles.add("图片");
        mFragments.add(new BannerVideoFragment(bigImageBeans));
        mFragments.add(new BannerImageFragment(bigImageBeans));

        TwoPageAdapter adapter = new TwoPageAdapter(this, titles, mFragments);
        viewpage.setAdapter(adapter);
        TabLayoutMediator tabLayoutMediator = new TabLayoutMediator(mTabLayout, viewpage,
                                                                    (tab, position) -> tab.setText(
                                                                            titles.get(
                                                                                    position)));
        tabLayoutMediator.attach();
        viewpage.setOffscreenPageLimit(2);

        viewpage.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrolled(int position, float positionOffset,
                                       int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);
            }

            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                ((TwoPageAdapter) (viewpage.getAdapter())).notifyPageLoaded(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {
                super.onPageScrollStateChanged(state);
            }
        });

        mTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {

            @Override
            public void onTabSelected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });
    }
}