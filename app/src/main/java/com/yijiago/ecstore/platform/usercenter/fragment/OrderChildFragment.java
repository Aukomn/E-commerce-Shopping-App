package com.yijiago.ecstore.platform.usercenter.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Parcel;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.azhon.appupdate.utils.LogUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.group.bean.FilterParamBean;
import com.yijiago.ecstore.group.fragment.CommissionManagementFragment;
import com.yijiago.ecstore.group.fragment.GroupSaleOrderFragment;
import com.yijiago.ecstore.group.fragment.ZiTiManagementFragment;
import com.yijiago.ecstore.order.service.fragment.ServiceOrderDetailFragment;
import com.yijiago.ecstore.platform.usercenter.adapters.GroupOrderItemAdapter;
import com.yijiago.ecstore.platform.usercenter.bean.GroupOrderBean;
import com.yijiago.ecstore.popup.PromptPopup;
import com.yijiago.ecstore.qrcode.fragment.QRCodeScanFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.YJGLoadMoreView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;

import static com.yijiago.ecstore.utils.DateUtil.DateFormatYMd;

/**
 * 团长自提管理页面 分销订单子页面 佣金管理子页面
 */
public class OrderChildFragment extends BaseFragment {
    public static final String ZITI_TYPE = "type";
    public static final String ZITI_POS = "pos";
    public static final int TYPE_ZITI = 0X01;
    //分销订单
    public static final int TYPE_GROUP_SALE_ORDER = 0X02;
    //佣金管理
    public static final int TYPE_COMMISSION_MANAGER = 0X03;


    @BindView(R.id.rc_order_list)
    RecyclerView mRcOrderList;
    @BindView(R.id.fl_notice_all_holder)
    LinearLayout mFlNoticeAllHolder;
    @BindView(R.id.tv_notice_all)
    TextView mTvNoticeAll;
    @BindView(R.id.image_select_all)
    ImageView mTvSelectAll;
    @BindView(R.id.tv_notice_all_cancel)
    TextView tvNoticeAllCancel;


    @BindView(R.id.fl_check)
    LinearLayout flCheck;
    @BindView(R.id.tv_fl_check)
    TextView tvFlCheck;


    @BindView(R.id.ly_pull_refresh)
    SmartRefreshLayout mRefreshLayout;


    private FilterParamBean filterParams;


    boolean isAllSelect = false;

    //表示哪个页面
    private int mOrderType;
    /**
     * 自提页面 0 表示全部订单 1表示待提现 2表示已完成 3表示已退款
     */
    private int mOrderPos;
    private GroupOrderItemAdapter mOrderItemAdapter;
    private boolean mLoadData = false;
    private int mPageNum = 1;

    private Fragment preFragment;

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        mOrderType = getArguments().getInt(ZITI_TYPE);
        mOrderPos = getArguments().getInt(ZITI_POS);
        preFragment = getParentFragment();
        switch (mOrderType) {
            case TYPE_ZITI:
                switch (mOrderPos) {
                    case 0:
                        mTvNoticeAll.setEnabled(false);

                        if(preFragment != null && preFragment instanceof ZiTiManagementFragment){
                            flCheck.setVisibility(View.VISIBLE);
                            mFlNoticeAllHolder.setVisibility(View.GONE);
                        }

                        break;
                    default:
                        if(preFragment != null && preFragment instanceof ZiTiManagementFragment) {
                            flCheck.setVisibility(View.VISIBLE);
                            mFlNoticeAllHolder.setVisibility(View.GONE);
                        }
                        break;
                }
                break;
            default:
                if(preFragment != null && preFragment instanceof ZiTiManagementFragment) {
                    flCheck.setVisibility(View.VISIBLE);
                    mFlNoticeAllHolder.setVisibility(View.GONE);
                }
                break;
        }

//        mFlNoticeAllHolder.setVisibility(View.GONE);
//        flCheck.setVisibility(View.VISIBLE);

        mRefreshLayout.setEnableRefresh(false);
        mRefreshLayout.setEnableLoadMore(false);
        mRefreshLayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                getListData();
            }
        });
        mOrderItemAdapter = new GroupOrderItemAdapter(mOrderType, mOrderPos, null);
        mOrderItemAdapter.setLoadMoreView(new YJGLoadMoreView());
        mOrderItemAdapter.setEnableLoadMore(false);


        mOrderItemAdapter.setOnLoadMoreListener(() -> {
            getListData();
        });
        mOrderItemAdapter.setOnItemChildClickListener(getOnItemChildClickListener());

        //扫描核销
        flCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((SupportFragment) getParentFragment()).start(QRCodeScanFragment.newInstance(QRCodeScanFragment.TYPE_OTHER, new QRCodeScanFragment.OnScanResultListener() {
                    @Override
                    public void onScanResult(int type, String result) {
                        //startSearch(result);
                        showToast(result);
                    }

                    @Override
                    public int describeContents() {
                        return 0;
                    }

                    @Override
                    public void writeToParcel(Parcel dest, int flags) {

                    }
                }));
            }
        });


        mTvSelectAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isAllSelect) {
                    mTvSelectAll.setImageResource(R.mipmap.icon_ziti_unselected);
                    multipleChoose(-2);
                    isAllSelect = false;
                    setBottomNoticeState(mOrderItemAdapter.getSelectData());
                } else {
                    isAllSelect = true;
                    mTvSelectAll.setImageResource(R.mipmap.icon_ziti_selected);
                    multipleChoose(-1);

                    setBottomNoticeState(mOrderItemAdapter.getSelectData());
                }


            }
        });

        //取消选择

        tvNoticeAllCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                multipleChoose(-2);

            }
        });


        mRcOrderList.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .sizeResId(R.dimen.dp_8)
                .colorResId(R.color.color_transparent)
                .showFirstDivider()
                .showLastDivider()
                .build());
        mRcOrderList.setAdapter(mOrderItemAdapter);
        getListData();
    }


    public void multipleChoose(int position) {

        if (position == -1) {  //全选
            List<GroupOrderBean.DataBean> data = mOrderItemAdapter.getData();  //替换成自己的数据源
            for (GroupOrderBean.DataBean bean : data) {
                bean.setSlect(true);
            }


        } else if (position == -2) { //取消全选
            List<GroupOrderBean.DataBean> data = mOrderItemAdapter.getData();
            for (GroupOrderBean.DataBean bean : data) {
                bean.setSlect(false);
            }

            if(preFragment != null && preFragment instanceof ZiTiManagementFragment) {
                mFlNoticeAllHolder.setVisibility(View.GONE);
                flCheck.setVisibility(View.VISIBLE);
            }
        } else {
            GroupOrderBean.DataBean item = mOrderItemAdapter.getData().get(position);
            if (item.isSlect()) {
                item.setSlect(false);  //内置一个选择状态字段
                if (mOrderItemAdapter.getSelectData().size() == 0) {
                    if(preFragment != null && preFragment instanceof ZiTiManagementFragment) {
                        mFlNoticeAllHolder.setVisibility(View.VISIBLE);
                        flCheck.setVisibility(View.GONE);
                    }
                }
            } else {
                item.setSlect(true);
                switch (mOrderType) {
                    case TYPE_ZITI:
                        switch (mOrderPos) {
                            case 0:
                                if(preFragment != null && preFragment instanceof ZiTiManagementFragment) {
                                    mFlNoticeAllHolder.setVisibility(View.VISIBLE);
                                    flCheck.setVisibility(View.GONE);
                                }
                                break;
                        }


                }
            }
        }

        mOrderItemAdapter.notifyDataSetChanged();  //更新数据源,在这里更新之后,activity里面的数据也会同步更新

    }


    /**
     * 获取列表数据
     */
    private void getListData() {
        mLoadData = true;
        if (mPageNum == 1) {
            showLoading();
        }

        Map<String, Object> option = new HashMap<>();
        option.put("pageNum", mPageNum);
        option.put("pageSize", 10);
        option.put("companyId", "2100001");
        switch (mOrderType) {
            case TYPE_COMMISSION_MANAGER://佣金管理页面
                String currentTime = DateUtil.getCurrentTime(DateFormatYMd);
                option.put("startTime", currentTime + " 00:00:00");
                option.put("endTime", currentTime + " 23:59:00");
                switch (mOrderPos) {
                    case 0://全部
                        option.put("orderStatus", "");
                        option.put("groupType", "");
                        break;
                    case 1://代发货
                        option.put("orderStatus", 2000);
                        option.put("groupType", "");
                        break;
                    case 2://待使用
                        option.put("orderStatus", 1050);
                        option.put("groupType", 2);
                        break;
                    case 3://已完成
                        option.put("orderStatus", 1999);
                        option.put("groupType", "");
                        break;
                    case 4://已退款
                        option.put("orderStatus", 9000);
                        option.put("groupType", "");
                        break;
                }
                break;
            case TYPE_ZITI:
                option.put("mixParam", searchKey);
                option.put("exReturn", "");
                option.put("flag", "1");
                option.put("selfStationId", CacheUtil.getObject(getContext(), Constants.TUAN_ZHANG_ZITI_ID));
                switch (mOrderPos) {

                    case 0://代提货
                        option.put("orderStatus", 2000);
                        option.put("groupType", 0);

                        break;
                    case 1://退款 /售后
//                        option.put("orderStatus", 2100);
//                        option.put("groupType", 0);

                        option.put("orderStatus", 9000);
                        option.put("groupType", 0);

                        break;

                    case 2://全部
                        option.put("orderStatus", "");
                        option.put("groupType", 0);

                        break;
//                    case 3://已退款
//                        option.put("orderStatus", 9000);
//                        option.put("groupType", 0);
//                        break;
                }
                break;
            case TYPE_GROUP_SALE_ORDER: //分销订单

                if (null != filterParams) {
                    if (!TextUtils.isEmpty(filterParams.getStartTime())) {
                        option.put("startTime", filterParams.getStartTime() + " 00:00:00");
                        option.put("endTime", filterParams.getEndTime() + " 00:00:00");
                    }

                    switch (filterParams.getOrderKind()) {
                        case 0:
                            option.put("groupType", "");
                            break;
                        case 1:
                            option.put("groupType", "0");
                            break;
                        case 2:
                            option.put("groupType", "1");
                            break;
                        case 3:
                            option.put("groupType", "2");
                            break;
                    }
                    if (!TextUtils.isEmpty(filterParams.getOrderName())) {
                        option.put("mixParam", filterParams.getOrderName());
                    }
                    if (!TextUtils.isEmpty(filterParams.getOrderNum())) {
                        option.put("orderCode", filterParams.getOrderNum());
                    }
                }
                switch (mOrderPos) {
                    case 0://全部
                        option.put("orderStatus", "");
                        //option.put("groupType", "");
                        break;
                    case 1://代发货
                        option.put("orderStatus", 2000);
                        //option.put("groupType", "");
                        break;
                    case 2://待使用
                        option.put("orderStatus", 1050);
                        //option.put("groupType", 2);
                        break;
                    case 3://已完成
                        option.put("orderStatus", 1999);
                        //option.put("groupType", "");
                        break;
                    case 4://已退款
                        option.put("orderStatus", 9000);
                        //option.put("groupType", "");
                        break;
                }
                break;
        }
        RetrofitClient.getInstance().getNewApiService()
                .getZiTiList(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    hideLoading();
                    setData(restut.getData(), restut.getTotal());
                }, throwable -> {
                    hideLoading();
                });

    }

    /**
     * 设置数据
     *
     * @param data
     * @param total
     */
    private void setData(List<GroupOrderBean.DataBean> data, int total) {


        for (int i = 0; i < data.size(); i++) {
            GroupOrderBean.DataBean dataBean = data.get(i);
            if (isAllSelect) {
                dataBean.setSlect(true);
            }
            data.set(i, dataBean);
        }

        if (mPageNum == 1) {
            mOrderItemAdapter.setNewData(data);
        } else {
            mOrderItemAdapter.addData(data);
        }
        switch (mOrderType) {
            case TYPE_GROUP_SALE_ORDER:
                mOrderItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_GROUP_SALE_ORDER));
                break;
            case TYPE_ZITI:
                mOrderItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_GROUP_SALE_ORDER));
                break;
            case TYPE_COMMISSION_MANAGER:
                mOrderItemAdapter.setEmptyView(new YJGEmptyView(getContext(), YJGEmptyView.TYPE_GROUP_SALE_ORDER));
                break;
        }
        mOrderItemAdapter.loadMoreComplete();
        if (mPageNum * 10 >= total) {
            mOrderItemAdapter.setEnableLoadMore(false);
        } else {
            mOrderItemAdapter.setEnableLoadMore(true);
        }
        mPageNum++;
    }

    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.card_root:
                    if(preFragment != null && (preFragment instanceof GroupSaleOrderFragment || preFragment instanceof CommissionManagementFragment)){
                        break;
                    }
                    switch (mOrderType) {
                        case TYPE_ZITI:
                            GroupOrderBean.DataBean dataBean = mOrderItemAdapter.getData().get(position);

                            Log.e("liansheng", dataBean.getStartDeliverGoodTime() + "====lian==========" + dataBean.getEndDeliverGoodTime());
                            ((SupportFragment) getParentFragment()).start(ZiTiOrderDetailFragment.getInstance(dataBean.getOrderCode()));
                            break;
                        default:
                            GroupOrderBean.DataBean bean = mOrderItemAdapter.getData().get(position);
                            switch (bean.getGroupType()) {
                                case 0://自提团
                                    Log.e("liansheng", bean.getStartDeliverGoodTime() + "====lian==== 0======" + bean.getEndDeliverGoodTime());

                                    ((SupportFragment) getParentFragment()).start(ZiTiOrderDetailFragment.getInstance(bean.getOrderCode()));
                                    break;
                                case 1://快递团
                                    ((SupportFragment) getParentFragment()).start(NormalOrderDetailFragment.getInstance(bean.getOrderCode()));
                                    break;
                                case 2://服务团
                                    ((SupportFragment) getParentFragment()).start(ServiceOrderDetailFragment.newInstance(bean.getOrderCode()));
                                    break;
                            }
                            break;
                    }
                    break;


                case R.id.ziti_contact_user:
                    switch (mOrderType) {
                        case TYPE_ZITI:
                            GroupOrderBean.DataBean dataBean = mOrderItemAdapter.getData().get(position);


                            if (TextUtils.isEmpty(dataBean.getGoodReceiverMobile())) {
                                ToastUtil.alertCenter(getContext(), "提货人手机号为空");
                            } else {
                                doContractService(dataBean.getGoodReceiverMobile());
                            }


                    }
                    break;


                case R.id.iv_select:
                    switch (mOrderType) {
                        case TYPE_ZITI:
//                            GroupOrderBean.DataBean dataBean = mOrderItemAdapter.getData().get(position);
                            mTvSelectAll.setImageResource(R.mipmap.icon_ziti_unselected);
                            isAllSelect = false;
                            multipleChoose(position);

                            setBottomNoticeState(mOrderItemAdapter.getSelectData());


                            break;
                    }
                    break;


                case R.id.ziti_sms_notification:
                    switch (mOrderType) {
                        case TYPE_ZITI:
                            GroupOrderBean.DataBean dataBean = mOrderItemAdapter.getData().get(position);
                            ArrayList<GroupOrderBean.DataBean> selectDataSms = new ArrayList<>();
                            selectDataSms.add(dataBean);
                            noticeDelivery(selectDataSms);
                            break;
                    }
                    break;

            }
        };
    }

    private void setBottomNoticeState(ArrayList<GroupOrderBean.DataBean> selectData) {
        if (selectData.size() == 0) {

            mTvNoticeAll.setEnabled(false);
            isAllSelect = false;

            mTvNoticeAll.setBackgroundResource(R.drawable.shape_r22_red_ff4050_nul_checkl);
            if(preFragment != null && preFragment instanceof ZiTiManagementFragment) {
                mFlNoticeAllHolder.setVisibility(View.GONE);
                flCheck.setVisibility(View.VISIBLE);
            }

        } else {
            if (selectData.size() >= mOrderItemAdapter.getData().size()) {
                isAllSelect = true;
                mTvSelectAll.setImageResource(R.mipmap.icon_ziti_selected);
            }
            mTvNoticeAll.setBackgroundResource(R.drawable.shape_r22_red_ff4050_nul_checkl);
            mTvNoticeAll.setEnabled(true);
            mTvNoticeAll.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    noticeDelivery(selectData);
                }
            });
        }
    }

    /**
     * 发送自提通知
     *
     * @param selectData
     */
    private void noticeDelivery(ArrayList<GroupOrderBean.DataBean> selectData) {
        Map<String, Object> option = new HashMap<>();
        option.put("companyId", "2100001");
        ArrayList<String> orders = new ArrayList<>();
        for (GroupOrderBean.DataBean dataBean : selectData) {
            orders.add(dataBean.getOrderCode());
        }
        option.put("orderCodes", orders);
        RetrofitClient.getInstance().getNewApiService()
                .noticeDelivery(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    if (restut.isSuccessful()) {
                        ToastUtil.alert(getContext(), "批量发送成功");
                    }
                }, throwable -> {
                    hideLoading();
                });
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_user_center_ziti_child;
    }

    /**
     * 重新加载数据
     *
     * @param filterParams
     */
    public void reLoadData(FilterParamBean filterParams) {
        this.filterParams = filterParams;
        mPageNum = 1;
        if (mLoadData) {
            getListData();
        }
    }

    private String searchKey;

    public void setSearchParams(String searchKey) {
        this.searchKey = searchKey;
        mPageNum = 1;
        getListData();
    }


    /**
     * 拨打电话
     *
     * @param tel 电话号码
     */
    private void doContractService(String tel) {
        if (TextUtils.isEmpty(tel)) {
            showToast("未发现提货人联系方式");
            return;
        }

        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打 " + tel);
        promptPopup.setConfirmText("拨打");
        promptPopup.withConfirmClick(v -> {
            final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                    .with(getView(), "权限被拒绝，请授权后使用")
                    .withOpenSettingsButton(R.string.str_opening)
                    .build();

            Dexter.withActivity(getActivity())
                    .withPermission(Manifest.permission.CALL_PHONE)
                    .withListener(new CompositePermissionListener(new BasePermissionListener() {
                        @Override
                        public void onPermissionGranted(PermissionGrantedResponse response) {
                            super.onPermissionGranted(response);

                            AppUtil.makeSafePhoneCall(getContext(), tel);
                        }
                    }, snackbarOnDeniedPermissionListener))
                    .check();
        }, true);
        promptPopup.showPopupWindow();
    }

}
