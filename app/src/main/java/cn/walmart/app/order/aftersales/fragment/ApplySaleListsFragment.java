package cn.walmart.app.order.aftersales.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.blankj.utilcode.util.GsonUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;

import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;
import com.shuyu.gsyvideoplayer.utils.FileUtils;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.FileWriteUtils;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;

import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.order.myorder.bean.MyreverseordercenterRequest;
import cn.walmart.app.order.o2ohome.adapter.ApplySaleListAdapter;
import cn.walmart.app.order.o2ohome.adapter.ApplySaleListFinshAdapter;
import cn.walmart.app.platform.home.selectcity.utils.ToastUtils;
import cn.walmart.app.utils.BigDecimalUtils;
import cn.walmart.app.utils.FileUtil;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import kotlinx.coroutines.flow.Flow;
import me.yokeyword.fragmentation.SupportFragment;
import timber.log.Timber;


//售后列表
public class ApplySaleListsFragment extends BaseFragment {
    @BindView(R.id.rv_order_list)
    RecyclerView mOrderListRV;
    @BindView(R.id.iv_goback)
    ImageView iv_goback;
    @BindView(R.id.go_pay)
    TextView go_pay;

    @BindView(R.id.cb_item_choice)
    CheckBox cb_item_choice;
    @BindView(R.id.tv_select_all)
    TextView tv_select_all;

    @BindView(R.id.ctl_enter)
    ConstraintLayout ctl_enter;

    String orderCode = "";
    ApplySaleListAdapter applySaleListAdapter;
    ApplySaleListFinshAdapter applySaleListFinshAdapter;
    List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> itemsDTOList;
    @BindView(R.id.smartrefreshlayout)
    SmartRefreshLayout smartrefreshlayout;
    RecyclerView salefinshrecyclerview;
    List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> salefinshList;
   String storeId="";

    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_applysale_lists;
    }

    public static final String EXTRA_ORDER_CODE = "orderCode";

    public static ApplySaleListsFragment newInstance(String orderCode) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        ApplySaleListsFragment fragment = new ApplySaleListsFragment();
        fragment.setArguments(bundle);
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

    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        orderCode = getArguments().getString(EXTRA_ORDER_CODE);
        iv_goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pop();
            }
        });

        itemsDTOList = new ArrayList<>();
        applySaleListAdapter = new ApplySaleListAdapter();
        mOrderListRV.setLayoutManager(new LinearLayoutManager(getContext()));
        mOrderListRV.setAdapter(applySaleListAdapter);
        View foot_applysalelists = LayoutInflater.from(requireContext()).inflate(R.layout.foot_applysalelists, null);
        applySaleListAdapter.addFooterView(foot_applysalelists);
        salefinshrecyclerview = foot_applysalelists.findViewById(R.id.salefinshrecyclerview);
        salefinshrecyclerview.setLayoutManager(new LinearLayoutManager(getContext()));

        applySaleListFinshAdapter = new ApplySaleListFinshAdapter();
        salefinshrecyclerview.setAdapter(applySaleListFinshAdapter);
        salefinshList = new ArrayList<>();
        applySaleListFinshAdapter.setNewData(salefinshList);
        getmyorderdetailOrderCode();
        setClickListener();
    }

    @SuppressLint("CheckResult")
    public void setClickListener() {
        applySaleListAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
            @Override
            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int position) {
                if (view.getId() == R.id.iv_check) {
                    if (itemsDTOList.get(position).getChecked().equals("1")) {
                        itemsDTOList.get(position).setChecked("0");
                    } else {
                        itemsDTOList.get(position).setChecked("1");
                    }
                    applySaleListAdapter.notifyItemChanged(position);
                    List<String> selectList = new ArrayList<>();
                    for (int index = 0; index < itemsDTOList.size(); index++) {
                        if (itemsDTOList.get(index).getChecked().equals("1")) {
                            selectList.add(itemsDTOList.get(index).getChecked());
                        }
                    }
                    go_pay.setText("确定(" + selectList.size() + ")");
                    if (itemsDTOList.size() == selectList.size()) {
                        cb_item_choice.setChecked(true);
                    } else {
                        cb_item_choice.setChecked(false);
                    }
                }
                if (view.getId() == R.id.iv_reduce) {
                    if (BigDecimalUtils.compareBig(itemsDTOList.get(position).getApplynum(), "0")) {
                        itemsDTOList.get(position).setApplynum(BigDecimalUtils.sub(itemsDTOList.get(position).getApplynum(), "1").toString());
                    }
                    applySaleListAdapter.notifyItemChanged(position);
                }

                if (view.getId() == R.id.iv_add) {
                    if (BigDecimalUtils.compareBig1(itemsDTOList.get(position).getSupportedReturnTypes().get(0).getAvailableReturnProductItemNum(), itemsDTOList.get(position).getApplynum())) {
                        itemsDTOList.get(position).setApplynum(BigDecimalUtils.add(itemsDTOList.get(position).getApplynum(), "1").toString());
                    }
                    applySaleListAdapter.notifyItemChanged(position);
                }
            }
        });
        cb_item_choice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cb_item_choice.setChecked(cb_item_choice.isChecked());
                if (cb_item_choice.isChecked()) {
                    for (int index = 0; index < itemsDTOList.size(); index++) {
                        if (itemsDTOList.get(index).getChecked().equals("0")) {
                            itemsDTOList.get(index).setChecked("1");
                        }
                    }
                } else {
                    for (int index = 0; index < itemsDTOList.size(); index++) {
                        if (itemsDTOList.get(index).getChecked().equals("1")) {
                            itemsDTOList.get(index).setChecked("0");
                        }
                    }
                }
                applySaleListAdapter.notifyDataSetChanged();
                List<String> selectList = new ArrayList<>();
                for (int index = 0; index < itemsDTOList.size(); index++) {
                    if (itemsDTOList.get(index).getChecked().equals("1")) {
                        selectList.add(itemsDTOList.get(index).getChecked());
                    }
                }

                go_pay.setText("确定(" + selectList.size() + ")");
            }
        });

        tv_select_all.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                cb_item_choice.setChecked(!cb_item_choice.isChecked());
                if (cb_item_choice.isChecked()) {
                    for (int index = 0; index < itemsDTOList.size(); index++) {
                        if (itemsDTOList.get(index).getChecked().equals("0")) {
                            itemsDTOList.get(index).setChecked("1");
                        }
                    }
                } else {
                    for (int index = 0; index < itemsDTOList.size(); index++) {
                        if (itemsDTOList.get(index).getChecked().equals("1")) {
                            itemsDTOList.get(index).setChecked("0");
                        }
                    }
                }
                applySaleListAdapter.notifyDataSetChanged();
                List<String> selectList = new ArrayList<>();
                for (int index = 0; index < itemsDTOList.size(); index++) {
                    if (itemsDTOList.get(index).getChecked().equals("1")) {
                        selectList.add(itemsDTOList.get(index).getChecked());
                    }
                }

                go_pay.setText("确定(" + selectList.size() + ")");
            }
        });
        smartrefreshlayout.setEnableLoadMore(false);
        smartrefreshlayout.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                smartrefreshlayout.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        smartrefreshlayout.finishRefresh();
                    }
                }, 1000);

            }
        });
        go_pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> selectlist = new ArrayList<>();
                for (int index = 0; index < itemsDTOList.size(); index++) {
                    if (itemsDTOList.get(index).checked.equals("1")) {
                        for (int kkk = 0; kkk < itemsDTOList.get(index).getSupportedReturnTypes().size(); kkk++) {
                            Log.v("--->SupportedReturn",""+new Gson().toJson(itemsDTOList.get(index).getSupportedReturnTypes().get(kkk)));
                           if(!itemsDTOList.get(index).getSupportedReturnTypes().get(kkk).getType().equals("2")){
                               itemsDTOList.get(index).getSupportedReturnTypes().remove(kkk);
                           }
                        }
                        selectlist.add(itemsDTOList.get(index));
                    }
                }
                if (selectlist.size() == 0) {
                    ToastUtils.show("请至少选择一个");
                    return;
                }

                startWithPop(ChooseAfterSalesFragment.newInstance(orderCode, new Gson().toJson(selectlist),storeId));

            }
        });

    }

    @SuppressLint("CheckResult")
    public void getmyorderdetailOrderCode() {

        RetrofitClient.getInstance()
                .getNewApiService()
                .getmyorderdetailOrderCode(orderCode, "fdpimcsro")
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    try {
                        String results = result.string();

                         FileWriteUtils.writeTxtToFile(results);
                        MyorderdetailOrderBean myorderdetailOrderBean = JSON.parseObject(results, MyorderdetailOrderBean.class);
                        if (myorderdetailOrderBean.getCode().equals("0")) {
                            storeId=myorderdetailOrderBean.getData().getStoreId();

                            if (myorderdetailOrderBean.getData().getOperations().getCanAfterSale().isDisplay()) {
                                ctl_enter.setVisibility(View.VISIBLE);
                            } else {
                                ctl_enter.setVisibility(View.GONE);
                            }
                            List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO>  ordersDTOItems = myorderdetailOrderBean.getData().getOrders().get(0).getItems();
                            for(int index=0;index<ordersDTOItems.size();index++){
                                if(ordersDTOItems.get(index).getSupportedReturnTypes().isEmpty()){
                                    salefinshList.add(ordersDTOItems.get(index));
                                  }else {
                                    List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO> supportedReturnTypes = ordersDTOItems.get(index).getSupportedReturnTypes();
                                    for(int kkk=0;kkk<supportedReturnTypes.size();kkk++){
                                        if(supportedReturnTypes.get(kkk).getType().equals("2")){
                                            itemsDTOList.add(ordersDTOItems.get(index));
                                            if(BigDecimalUtils.compareBig1(supportedReturnTypes.get(kkk).getReturnedReturnProductItemNum(),"0")){
                                                ordersDTOItems.get(index).setApplynum(supportedReturnTypes.get(kkk).getReturnedReturnProductItemNum());
                                                salefinshList.add(ordersDTOItems.get(index));
                                            }
                                        }
                                    }
                                 }
                                }
                            for(int index=0;index<itemsDTOList.size();index++){
                                List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.SupportedReturnTypesDTO> supportedReturnTypes = itemsDTOList.get(index).getSupportedReturnTypes();
                                for(int kkk=0;kkk<supportedReturnTypes.size();kkk++){
                                    BigDecimal bigDecimal = new BigDecimal(supportedReturnTypes.get(kkk).getAvailableReturnProductItemNum()).setScale(0, RoundingMode.DOWN);
                                    itemsDTOList.get(index).setApplynum(bigDecimal.toString());
                                }
                            }
                            applySaleListAdapter.setNewData(itemsDTOList);
                            applySaleListFinshAdapter.setNewData(salefinshList);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Log.v("--->Exception","getMessage="+e.getMessage());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());

                });
    }
}
