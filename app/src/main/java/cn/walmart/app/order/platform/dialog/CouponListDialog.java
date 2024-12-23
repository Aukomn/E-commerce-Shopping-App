package cn.walmart.app.order.platform.dialog;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;

import com.flyco.tablayout.CommonTabLayout;
import com.flyco.tablayout.listener.CustomTabEntity;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.sobot.chat.widget.kpswitch.util.StatusBarHeightUtil;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.group.widget.NoScrollViewPager;
import cn.walmart.app.group.widget.NoScrollViewPager2;
import cn.walmart.app.order.fragment.CheckoutBaseFragment;
import cn.walmart.app.order.platform.bean.AllCouponPagingBean;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.order.platform.fragment.CouponListFragment;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.widget.tabBar.TabEntity;
import cn.walmart.app.widget.tabBar.listener.OnSimpleTabSelectListener;
import cn.walmart.app.widget.viewpager.adapter.QuickPagerAdapter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import me.yokeyword.fragmentation.SupportFragment;

/**
 * ClassName: CouponDilaog
 * Description: 优惠券列表
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.platform.dialog
 * @date 2021/7/3 11:23 AM
 */
public class CouponListDialog extends DialogFragment {
    private CommonTabLayout mTabLy;
    private NoScrollViewPager2 viewPager;

    private List<WalmartCheckoutBean.CouponList> couponsAvailable;
    private List<WalmartCheckoutBean.CouponList> couponsNoAvailable;

    private QuickPagerAdapter pagerAdapter;
    private int height;
    private List<Fragment> fragments;
    List<WalmartCheckoutBean.CouponList> couponList;
    //最佳优惠
    List<String> bestCouponList = new ArrayList<>();
    List<String> currrentCouponList = new ArrayList<>();

    public Map<String, Integer> couponsStatus;
    //优惠金额
    private double discountAmount;

    BaseFragment mFragment;

    public CouponListDialog(Context context, BaseFragment fragment, List<WalmartCheckoutBean.CouponList> couponList, List<String> bestCouponList,List<String> currentCouponList, double discountAmount) {
        this.couponList = couponList;
        this.bestCouponList = bestCouponList;
        this.currrentCouponList=currentCouponList;
        this.discountAmount = discountAmount;
        this.mFragment = fragment;
        couponsAvailable = new ArrayList<>();
        couponsNoAvailable = new ArrayList<>();
        couponsStatus = new HashMap<>();
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle savedInstanceState) {
        getDialog().requestWindowFeature(Window.FEATURE_NO_TITLE);
        height = (int) (ScreenUtil.getDisplayHeight() * 0.7);
        View view = inflater.inflate(R.layout.popup_coupons_dialog, container, false);
        viewPager = view.findViewById(R.id.view_pager_coupons);
        mTabLy = view.findViewById(R.id.ly_tab);
        mTabLy.setOnTabSelectListener(new OnSimpleTabSelectListener() {
            @Override
            public void onTabSelect(int position) {
                super.onTabSelect(position);
                viewPager.setCurrentItem(position, true);
            }
        });
        view.findViewById(R.id.iv_close).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                resetStatus();
            }
        });

        view.findViewById(R.id.tv_use_explain).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CouponUseExplainDialog dialog = new CouponUseExplainDialog(getContext(), SysGlobal.EntryType.TYPE_14);
                dialog.show();
            }
        });

        view.findViewById(R.id.tv_confirm).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(fragments != null && fragments.size() > 0){
                    CouponListFragment fragment = (CouponListFragment) fragments.get(0);
                    List<String> couponId = fragment.getCheckedCoupon();
                    updateCoupon(couponId);
                }
            }
        });

        handlerCouponsData();
        mTabLy.setTabData(getTabEntities());
        viewPager.setOffscreenPageLimit(2);
        fragments = getFragments(getTabEntities());
        pagerAdapter = new QuickPagerAdapter(getChildFragmentManager(), fragments);
        viewPager.setAdapter(pagerAdapter);

        this.getDialog().setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override
            public boolean onKey(DialogInterface dialog, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    dismiss();
                    resetStatus();
                    return true;
                }
                return false;
            }
        });
        return view;
    }

    public void resetStatus() {
        if (couponsStatus.size() > 0) {
            for (Map.Entry<String, Integer> entry : couponsStatus.entrySet()) {
                for (WalmartCheckoutBean.CouponList bean : couponsAvailable) {
                    if (!TextUtils.isEmpty(entry.getKey()) && entry.getKey().equals(bean.getCouponCode())) {
                        bean.setChecked(entry.getValue());
                    }
                }
            }
        }
    }


    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog().getWindow();
        if (window != null) {
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
            window.getDecorView().setOnSystemUiVisibilityChangeListener(new View.OnSystemUiVisibilityChangeListener() {
                @Override
                public void onSystemUiVisibilityChange(int visibility) {
                    int uiOptions = View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                            //布局位于状态栏下方
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                            //全屏
                            View.SYSTEM_UI_FLAG_FULLSCREEN |
                            //隐藏导航栏
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                    if (Build.VERSION.SDK_INT >= 19) {
                        uiOptions |= 0x00001000;
                    } else {
                        uiOptions |= View.SYSTEM_UI_FLAG_LOW_PROFILE;
                    }
                    window.getDecorView().setSystemUiVisibility(uiOptions);
                }
            });

            // 一定要设置Background，如果不设置，window属性设置无效
            window.setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.color_333333)));
            DisplayMetrics dm = new DisplayMetrics();
            if (getActivity() != null) {
                WindowManager windowManager = getActivity().getWindowManager();
                if (windowManager != null) {
                    windowManager.getDefaultDisplay().getMetrics(dm);
                    WindowManager.LayoutParams params = window.getAttributes();
                    params.gravity = Gravity.BOTTOM;
                    // 使用ViewGroup.LayoutParams，以便Dialog 宽度充满整个屏幕
                    params.width = ViewGroup.LayoutParams.MATCH_PARENT;
                    params.height = height;
                    window.setAttributes(params);
                }
            }
        }
    }

    public void showDialog(@NonNull FragmentManager manager) {
        super.show(manager, "dialog_show");
    }

    /**
     * 处理优惠卷数据
     */
    private void handlerCouponsData() {
        if (couponList == null) {
            return;
        }
        if (couponsAvailable.size() > 0) {
            couponsAvailable.clear();
        }
        if (couponsNoAvailable.size() > 0) {
            couponsNoAvailable.clear();
        }

        //0不可使用 1可使用
        if (couponList != null && couponList.size() > 0) {
            for (WalmartCheckoutBean.CouponList couponItem : couponList) {
                if (couponItem.getIsAvailable() == 0) {
                    couponsNoAvailable.add(couponItem);
                } else {
                    couponsAvailable.add(couponItem);
                }
            }
        }

        //记录第一次进入状态
        if (couponsAvailable.size() > 0) {
            for (WalmartCheckoutBean.CouponList bean : couponsAvailable) {
                couponsStatus.put(bean.getCouponCode(), bean.getChecked());
            }
        }
    }

    private List<Fragment> getFragments(ArrayList<CustomTabEntity> titles) {
        final ArrayList<Fragment> fragments = new ArrayList<>();
        for (int i = 0; i < titles.size(); i++) {
            CouponListFragment fragment = CouponListFragment.newInstance(i);
            fragment.setCouponListVOS(i == 0 ? couponsAvailable : couponsNoAvailable);
            fragment.setBaseFragment(mFragment);
            fragment.setBestCouponList(bestCouponList);
            fragment.setDiscountAmount(discountAmount);
            fragment.setCurrentCouponList(currrentCouponList);
            fragments.add(fragment);
        }
        return fragments;
    }

    private ArrayList<CustomTabEntity> getTabEntities() {
        final ArrayList<CustomTabEntity> tabEntities = new ArrayList<>();
        tabEntities.add(new TabEntity("可用优惠券(" + couponsAvailable.size() + ")"));
        tabEntities.add(new TabEntity("不可用优惠券(" + couponsNoAvailable.size() + ")"));
        return tabEntities;
    }

    public void setTitleNum(AllCouponPagingBean resultBean){
        mTabLy.getTitleView(0).setText(String.format("可用优惠券（%s）", resultBean.getAvailable().getNumber()+""));
        mTabLy.getTitleView(1).setText(String.format("不可用优惠券（%s张）", resultBean.getNoavailable().getNumber()+""));
    }

    public void setDismiss(){
        dismiss();
    }

    public double getDiscountAmount(){
        return discountAmount;
    }

    public interface OnKeyLister {
        void onCallBack(List<String> couponId);
    }

    private OnKeyLister onKeyLister;

    public void setOnKeyLister(OnKeyLister onKeyLister) {
        this.onKeyLister = onKeyLister;
    }

    public void updateCoupon(List<String> couponId) {
        onKeyLister.onCallBack(couponId);
        dismiss();
    }

}
