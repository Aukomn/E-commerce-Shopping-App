package cn.walmart.app.wemhome;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.gyf.immersionbar.ImmersionBar;
import com.igexin.sdk.PushManager;

import java.util.Calendar;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.databinding.FragmentMsgCentreBinding;
import cn.walmart.app.wemhome.adapter.MsgListAdapter;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemother.messagecenter.adapter.PrivateMsgType;
import cn.walmart.app.wemother.messagecenter.fragment.OrderMsgFragment;
import cn.walmart.app.wemother.messagecenter.model.entity.UnreadMsg;
import cn.walmart.app.wemother.messagecenter.utils.NotificationPermissionHelper;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;

/**
 * @author j0d0pdy
 * 消息通知
 */
public class MsgCentreFragment extends BaseFragment {
    private static final String SP_KEY_NOTIFICATION_HINT_DATE = "notification_permission_hint_time";

    private FragmentMsgCentreBinding mViewBinding;
    private MsgCentreViewModel mViewModel;

    private MsgListAdapter msgListAdapter;
    private boolean isFirst=true;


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
        BuriedPointUtil.getInstance().addPageViewPoint(isFirst,getPath(),null);

    }

    @Override
    public void onResume() {
        super.onResume();
        setNotifiHintView();
    }
    private void setNotifiHintView(){
        NotificationPermissionHelper permissionHelper = new NotificationPermissionHelper(requireContext());
//        Log.d("====Notif==","==11="+needShowHint());
        final long current = System.currentTimeMillis();
        if (permissionHelper.hasNotificationPermission()) {
            mViewBinding.hintOpenNotifyLayout.setVisibility(View.GONE);

        } else if (needShowHint()) {
            mViewBinding.hintOpenNotifyLayout.setVisibility(View.VISIBLE);
            mViewBinding.closeHintBtn.setOnClickListener(v -> {
                CacheUtil.savePrefs(requireContext(), SP_KEY_NOTIFICATION_HINT_DATE, String.valueOf(current));
                mViewBinding.hintOpenNotifyLayout.setVisibility(View.GONE);
            });
            mViewBinding.goOpenBtn.setOnClickListener(v -> permissionHelper.openNotificationSettings());
        } else {
            mViewBinding.hintOpenNotifyLayout.setVisibility(View.GONE);
        }

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mViewBinding.backIv.setOnClickListener(v -> pop());


        mViewBinding.clearBtn.setOnClickListener(v -> mViewModel.clearUnread(MsgCentreFragment.this));

        msgListAdapter = new MsgListAdapter();
        msgListAdapter.setOnItemClickListener((baseQuickAdapter, view1, i) -> {
            UnreadMsg item = msgListAdapter.getItem(i);
            if (item == null) {
                return;
            }

            if (item.messageType == PrivateMsgType.ORDER.value) {
                start(new OrderMsgFragment());

            } else if (item.messageType == PrivateMsgType.ACCOUNT.value) {
                start(new AccountMsgFragment());

            } else if (item.messageType == PrivateMsgType.MARKETING.value) {
                start(new MarketingMsgFragment());
            }
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    mViewModel.getUnreadMsgList(MsgCentreFragment.this);
                }
            },1000);
        });
        mViewBinding.msgListRv.setLayoutManager(new LinearLayoutManager(getContext()));
        mViewBinding.msgListRv.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .color(Color.TRANSPARENT)
                .size(getResources().getDimensionPixelSize(R.dimen.dp_8))
                .showFirstDivider()
                .showLastDivider()
                .build());
        mViewBinding.msgListRv.setAdapter(msgListAdapter);

        CacheUtil.savePrefs(getContext(), Constant.prefs.KEY_APP_BADGENUM, 0);
        PushManager.getInstance().setBadgeNum(getContext(), 0);
    }

    private boolean needShowHint() {
        final String savedTimeStr = CacheUtil.loadPrefsString(requireContext(), SP_KEY_NOTIFICATION_HINT_DATE, null);

        if (savedTimeStr != null) {
            Calendar todayMidnight = Calendar.getInstance();
            todayMidnight.set(Calendar.HOUR_OF_DAY, 0);
            todayMidnight.set(Calendar.MINUTE, 0);
            todayMidnight.set(Calendar.SECOND, 0);
            todayMidnight.set(Calendar.MILLISECOND, 0);

            return Long.parseLong(savedTimeStr) < todayMidnight.getTimeInMillis();
        } else {
            return true;
        }
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        mViewModel = new ViewModelProvider(this).get(MsgCentreViewModel.class);

        mViewModel.unreadMsgListLiveData.observe(this,
                unreadMsgList -> msgListAdapter.setNewData(unreadMsgList));

        mViewModel.clearLiveData.observe(this, response -> {
            if (response != null) {
                showToast(getString(R.string.cleared));
                mViewModel.getUnreadMsgList(this);
            }
        });

        mViewModel.getUnreadMsgList(this);
    }

    @Override
    public Path getPath() {
        Path path=super.getPath();
        path.pageUrl = getClass().getName();
        path.path = BuriedPointConstantPath.messageCenter;
        path.pageName = "消息中心";

        return path;
    }

    @Override
    public void onSupportInvisible() {
        super.onSupportInvisible();
        isFirst=false;
        BuriedPointUtil.getInstance().addPageLeavePoint(getPath(),null);
    }
}
