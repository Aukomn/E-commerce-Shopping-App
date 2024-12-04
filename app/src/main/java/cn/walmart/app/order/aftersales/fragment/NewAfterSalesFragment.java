package cn.walmart.app.order.aftersales.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.gyf.immersionbar.ImmersionBar;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.Viewpager2adapter;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.databinding.FragmentNewaftersalesBinding;
import cn.walmart.app.databinding.FragmentOrderBinding;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.utils.ToastUtil;

public class NewAfterSalesFragment  extends BaseFragment {

    FragmentNewaftersalesBinding binding;
    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_newaftersales;
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentNewaftersalesBinding.bind(view);
        ArrayList<Fragment> mlistfragment=new ArrayList<Fragment>();
        mlistfragment.add(OnlineAfterSalesListorderFragment.newInstance());
        mlistfragment.add(StoreAfterSalesListorderFragment.newInstance());
        Viewpager2adapter viewpager2adapter=new Viewpager2adapter(this,mlistfragment);
        binding.viewpager.setAdapter(viewpager2adapter);
        binding.viewpager.setUserInputEnabled(false) ;
        initClickListener();
    }
    public static NewAfterSalesFragment newInstance(String orderCode) {
        NewAfterSalesFragment fragment = new NewAfterSalesFragment();
        return fragment;
    }
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f7f7)
                .init();
    }

    public void initClickListener(){
        binding.ivGoback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pop();
            }
        });

    }
}
