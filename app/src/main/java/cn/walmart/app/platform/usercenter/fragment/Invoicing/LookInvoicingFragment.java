package cn.walmart.app.platform.usercenter.fragment.Invoicing;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.gyf.immersionbar.ImmersionBar;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.utils.GlideUtils;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
/**
 * A simple {@link Fragment} subclass.
 * Use the {@link LookInvoicingFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class LookInvoicingFragment extends BaseFragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;
    @BindView(R.id.iv_imaggeShow)
    ImageView iv_imaggeShow;
    public static LookInvoicingFragment newInstance(String param1, String param2) {
        LookInvoicingFragment fragment = new LookInvoicingFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_look_invoicing;
    }
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f5f5f5)
                .init();
    }

    public void onLazyInitView(@Nullable Bundle savedInstanceState){
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        initView();
    }

    private void initView() {
        Glide.with(getActivity())
                .load(mParam1)
                .apply(GlideUtils.circleCrop(1))
                .into(iv_imaggeShow);
    }


    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }
}