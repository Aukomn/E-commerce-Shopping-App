package cn.walmart.app.messagecenter.fragment;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.databinding.FragmentMsgCentreBinding;
import cn.walmart.app.messagecenter.adapter.MsgListAdapter;
import cn.walmart.app.messagecenter.viewmodel.MsgCentreViewModel;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

/**
 * @author j0d0pdy
 */
public class MsgCentreFragment extends BaseFragment {
    private FragmentMsgCentreBinding mViewBinding;
    private MsgCentreViewModel mViewModel;

    private MsgListAdapter msgListAdapter;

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

        mViewBinding.goOpenBtn.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setAction("android.settings.APP_NOTIFICATION_SETTINGS");
            intent.putExtra("app_package", App.getInstance().getPackageName());
            intent.putExtra("app_uid", App.getInstance().getApplicationInfo().uid);
            // for Android 8 and above
            intent.putExtra("android.provider.extra.APP_PACKAGE", App.getInstance().getPackageName());
            startActivity(intent);
        });

        msgListAdapter = new MsgListAdapter();
        msgListAdapter.setOnItemClickListener((baseQuickAdapter, view1, i) -> {

        });
        mViewBinding.msgListRv.setLayoutManager(new LinearLayoutManager(getContext()));
        mViewBinding.msgListRv.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .color(Color.TRANSPARENT)
                .size(getResources().getDimensionPixelSize(R.dimen.dp_8))
                .showFirstDivider()
                .showLastDivider()
                .build());
        mViewBinding.msgListRv.setAdapter(msgListAdapter);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        mViewModel = new ViewModelProvider(this).get(MsgCentreViewModel.class);

        mViewModel.unreadMsgListLiveData.observe(this,
                unreadMsgList -> msgListAdapter.setNewData(unreadMsgList));

        mViewModel.clearLiveData.observe(this, response -> {

        });

        mViewModel.getUnreadMsgList(this);
    }
}
