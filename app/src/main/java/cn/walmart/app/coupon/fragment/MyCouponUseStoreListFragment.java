package cn.walmart.app.coupon.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import com.blankj.utilcode.util.GsonUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;
import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.coupon.adapters.CouponChildAdapter;
import cn.walmart.app.coupon.adapters.CouponListAdapter;
import cn.walmart.app.coupon.adapters.CouponsItemAdapter;
import cn.walmart.app.coupon.adapters.MyCouponUseStoreListAdapter;
import cn.walmart.app.coupon.bean.CouponItemBean;
import cn.walmart.app.coupon.bean.GetCouponListBean;
import cn.walmart.app.coupon.bean.MyCouponDetail2Bean;
import cn.walmart.app.coupon.bean.MyCouponItemBean;
import cn.walmart.app.widget.YJGEmptyView;
import cn.walmart.app.widget.YJGLoadMoreView;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

public class MyCouponUseStoreListFragment extends BaseFragment {

    @BindView(R.id.iv_goback)
    ImageView ivGoback;


    private MyCouponDetail2Bean.DataDTO item;
    public static MyCouponUseStoreListFragment getInstance(String data) {
        MyCouponUseStoreListFragment fragment = new MyCouponUseStoreListFragment();
        Bundle bundle = new Bundle();
        bundle.putString("data", data);
        fragment.setArguments(bundle);
        return fragment;
    }

    @BindView(R.id.rv_coupons_use_store_list)
    RecyclerView rv_coupons_list;


    MyCouponUseStoreListAdapter adapter;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        super.onLazyInitViewExt(savedInstanceState);
        item = GsonUtils.fromJson(getArguments().getString("data"), MyCouponDetail2Bean.DataDTO.class);

        adapter = new MyCouponUseStoreListAdapter(item.getStoreList());
        adapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_ORDER));

        rv_coupons_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_1_half)
                .colorResId(R.color.color_e3e5e6)
                .showLastDivider()
                .build());
        rv_coupons_list.setAdapter(adapter);
    }



    @OnClick(R.id.iv_goback)
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }


    @Override
    protected int getLayoutId() {
        return R.layout.my_coupon_use_store_list;
    }


}
