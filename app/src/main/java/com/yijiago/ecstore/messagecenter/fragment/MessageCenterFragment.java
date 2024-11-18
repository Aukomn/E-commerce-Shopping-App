package com.yijiago.ecstore.messagecenter.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.HttpSchedulers;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.messagecenter.activity.CustomerServiceActivity;
import com.yijiago.ecstore.messagecenter.adapter.MessageItemAdapter;
import com.yijiago.ecstore.messagecenter.bean.MessageListBean;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.widget.BadgeValueTextView;
import com.yijiago.ecstore.widget.YJGEmptyView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * @author : LuoSheng
 * @version : 1.0
 * @date : 2021/7/24 0:58
 * @description : 消息中心
 */
public class MessageCenterFragment extends BaseFragment implements View.OnClickListener {

    @BindView(R.id.rv_notification)
    public RecyclerView rvNotification;

    /**
     * 交易物流角标
     */
    @BindView(R.id.message_logistics_count)
    BadgeValueTextView messageLogisticsCount;

    /**
     * 账户通知角标
     */
    @BindView(R.id.account_notification_count)
    BadgeValueTextView accountNotificationCount;

    /**
     * 活动促销角标
     */
    @BindView(R.id.event_promotion_count)
    BadgeValueTextView eventPromotionCount;

    /**
     * 通知消息角标
     */
    @BindView(R.id.message_notification_count)
    BadgeValueTextView messageNotificationCount;

    /**
     * 消息列表适配器
     */
    private MessageItemAdapter messageItemAdapter;

    /**
     * 布局文件
     */
    @Override
    protected int getLayoutId() {
        return R.layout.message_center_fragment;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        //初始化RecyclerView
        initRecyclerView();

        //客服消息列表
        getCustomerService();
    }

    private void getMessage(){
        getMsgLogisticsCount();
        getMsgAccountNotificationCount();
        getMsgPromotionCount();
        getMsgMessageNotificationCount();
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this).titleBar(R.id.ly_title_bar).init();
        getMessage();
    }

    /**
     * 初始化RecyclerView
     */
    private void initRecyclerView() {
        messageItemAdapter = new MessageItemAdapter(null);

        rvNotification.setLayoutManager(new LinearLayoutManager(getContext()));
        rvNotification.setAdapter(messageItemAdapter);

        messageItemAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int i) {
                //点击进入平台客服中心
                startActivity(CustomerServiceActivity.newInstance(getActivity()));
            }
        });
    }

    @OnClick({R.id.iv_goback, R.id.rl_message_logistics, R.id.rl_account_notification,
            R.id.rl_event_promotion, R.id.rl_message_notification})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;

            case R.id.rl_message_logistics:
                // 交易物流
                start(MsgLogisticsFragment.newInstance());
                break;

            case R.id.rl_account_notification:
                // 账户通知
                start(MsgAccountNotificationFragment.newInstance());
                break;

            case R.id.rl_event_promotion:
                // 活动促销
                start(MsgEventPromotionFragment.newInstance());
                break;

            case R.id.rl_message_notification:
                // 通知消息
                start(MsgNotificationFragment.newInstance());
                break;
        }
    }


    //交易物流
    private void getMsgLogisticsCount() {
        Map<String, Object> options = new HashMap<>();
        options.put("modeType", 1);
        options.put("categoryParent", 0);
        RetrofitClient.getInstance().getNewApiService()
                .getMsgSummary(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(MsgCountBean -> {
                    //if(MsgCountBean.getUnReadMsgCount() > 0){
                        messageLogisticsCount.setText(MsgCountBean.getUnReadMsgCount()+"");
                        if(MsgCountBean.getUnReadMsgCount() > 99){
                            messageLogisticsCount.setText("99+");
                        }
                    //}
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }
    //账户通知
    private void getMsgAccountNotificationCount() {
        Map<String, Object> options = new HashMap<>();
        options.put("modeType", 1);
        options.put("categoryParent",1);
        RetrofitClient.getInstance().getNewApiService()
                .getMsgSummary(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(MsgCountBean -> {
                    //if(MsgCountBean.getUnReadMsgCount() > 0){
                        accountNotificationCount.setText(MsgCountBean.getUnReadMsgCount()+"");
                        if(MsgCountBean.getUnReadMsgCount() > 99){
                            accountNotificationCount.setText("99+");
                        }
                    //}
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //活动促销
    private void getMsgPromotionCount() {
        Map<String, Object> options = new HashMap<>();
        options.put("modeType", 1);
        options.put("categoryParent", 2);
        RetrofitClient.getInstance().getNewApiService()
                .getMsgSummary(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(MsgCountBean -> {
                    //if(MsgCountBean.getUnReadMsgCount() > 0){
                        eventPromotionCount.setText(MsgCountBean.getUnReadMsgCount()+"");
                        if(MsgCountBean.getUnReadMsgCount() > 99){
                            eventPromotionCount.setText("99+");
                        }
                    //}
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    //通知消息
    private void getMsgMessageNotificationCount() {
        Map<String, Object> options = new HashMap<>();
        options.put("modeType", 1);
        options.put("categoryParent", 3);
        RetrofitClient.getInstance().getNewApiService()
                .getMsgSummary(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(HttpSchedulers.applySchedulers())
                .subscribe(MsgCountBean -> {
                    //if(MsgCountBean.getUnReadMsgCount() > 0){
                        messageNotificationCount.setText(MsgCountBean.getUnReadMsgCount()+"");
                        if(MsgCountBean.getUnReadMsgCount() > 99){
                            messageNotificationCount.setText("99+");
                        }
                    //}
                }, throwable -> {
                    DialogUtil.dismissYJGLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }





    /**
     * 客服消息列表
     */
    @SuppressLint("CheckResult")
    private void getCustomerService() {
        showLoading();

        String userId = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.id", "");
        Map<String, Object> options = new HashMap<>();
        Map<String, Object> filters = new HashMap<>();
        filters.put("partnerid", userId);
        options.put("page", 1);
        options.put("limit", 100);
        options.put("filters", filters);
        options.put("platformId", 3);

        RetrofitClient.getInstance().getNewApiService()
                .listCsRespMsg(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    if (result == null || result.getData() == null) {
                        messageItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_NO_MESSAGE));
                        //zm 暂时这么处理
//                        List<MessageListBean.MessageList> msgLists = new ArrayList<>();
//                        msgLists.add(getCSMessage());
//                        messageItemAdapter.setNewData(msgLists);
                        return;
                    }

                    if (result.getData().getList()==null||result.getData().getList().size()==0){
                        messageItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_NO_MESSAGE));
                        return;
                    }


                    List<MessageListBean.MessageList> msgLists = result.getData().getList();
//                    if (msgLists == null) {
//                        msgLists = new ArrayList<>();
//                    }
//                    msgLists.add(getCSMessage());
                    messageItemAdapter.setNewData(msgLists);



                }, throwable -> {
                    hideLoading();
                    showToast(throwable.getMessage());
//                    messageItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_DEFAULT));
                    //zm 暂时 这么处理
//                    List<MessageListBean.MessageList> msgLists = new ArrayList<>();
//                    msgLists.add(getCSMessage());
//                    messageItemAdapter.setNewData(msgLists);
//                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 假的客服入口
     */
    private MessageListBean.MessageList getCSMessage() {
        MessageListBean.MessageList bean = new MessageListBean.MessageList();
        bean.setAgentNick("(假)小易客服");
        bean.setMsgType("平台");
        bean.setMsg("暂无新消息");
        return bean;
    }
}
