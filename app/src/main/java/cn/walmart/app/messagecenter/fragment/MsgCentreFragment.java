package cn.walmart.app.messagecenter.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.databinding.FragmentMsgCentreBinding;
import cn.walmart.app.messagecenter.viewmodel.MsgCentreViewModel;

/**
 * @author j0d0pdy
 */
public class MsgCentreFragment extends BaseFragment {
    private FragmentMsgCentreBinding mViewBinding;
    private MsgCentreViewModel mViewModel;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_msg_centre;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        mViewBinding = FragmentMsgCentreBinding.inflate(inflater);
        return mViewBinding.getRoot();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.white)
                .init();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mViewBinding.clearBtn.setOnClickListener(v -> mViewModel.clearUnread(MsgCentreFragment.this));

        mViewBinding.closeHintBtn.setOnClickListener(v -> mViewBinding.hintOpenNotifyLayout.setVisibility(View.GONE));

        mViewBinding.goOpenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        mViewModel = new ViewModelProvider(this).get(MsgCentreViewModel.class);

        mViewModel.unreadMsgListLiveData.observe(this, unreadMsgList -> {

        });

        mViewModel.clearLiveData.observe(this, response -> {

        });

        mViewModel.getUnreadMsgList(this);
    }
}
