package cn.walmart.app.order.aftersales.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.GsonUtils;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.math.BigDecimal;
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
import cn.walmart.app.order.o2ohome.adapter.AfterSaleDetailsAdapter;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.ResponseBody;
import timber.log.Timber;

//售后详情tv_apply
public class AfterSaleDetailsFragment extends BaseFragment {
    List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> itemsDTOList;
    @BindView(R.id.iv_goback)
    ImageView iv_goback;
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview;

    @BindView(R.id.tv_apply)
    TextView tv_apply;
    AfterSaleDetailsAdapter afterSaleDetailsAdapter;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_aftersaledetails;
    }
    public static final String EXTRA_ORDER_CODE = "orderCode";
    public static AfterSaleDetailsFragment newInstance(String orderCode) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        AfterSaleDetailsFragment fragment = new AfterSaleDetailsFragment();
        fragment.setArguments(bundle);
        return fragment;
    }
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_F3F5F6)
                .init();
    }
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        itemsDTOList = new ArrayList<>();
        recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        afterSaleDetailsAdapter = new AfterSaleDetailsAdapter();
        recyclerview.setAdapter(afterSaleDetailsAdapter);
        afterSaleDetailsAdapter.setNewData(itemsDTOList);
        View foot_aftersaledetails = LayoutInflater.from(getContext()).inflate(R.layout.foot_aftersaledetails, null);
        afterSaleDetailsAdapter.addFooterView(foot_aftersaledetails);
        iv_goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pop();
            }
        });
        tv_apply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getMyorderdetailreturncancel();
            }
        });
        getmyorderdetailOrderCode();
    }

    @SuppressLint("CheckResult")
    public void getmyorderdetailOrderCode() {
        showLoading();
        Log.v("--->getMyorderdetailre","orderCode="+getArguments().getString(EXTRA_ORDER_CODE));
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMyorderdetailreturnid(getArguments().getString(EXTRA_ORDER_CODE))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(new Observer<ResponseBody>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }
                    @Override
                    public void onNext(ResponseBody responseBody) {
                        try {
                            String results=  responseBody.string();
                            Log.v("--->getmyorderdetail","results="+results);
                            FileWriteUtils.writeTxtToFile(results);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.v("--->getmyorderdetail", "onNextException=" + e.getMessage());
                        }

                    }

                    @Override
                    public void onError(Throwable e) {
                        Log.v("--->getmyorderdetail", "onErrorException=" + e.getMessage());
                    }

                    @Override
                    public void onComplete() {
                      hideLoading();
                    }
                });

    }

    public void getMyorderdetailreturncancel(){
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMyorderdetailreturncancel(getArguments().getString(EXTRA_ORDER_CODE))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(new Observer<ResponseBody>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(ResponseBody responseBody) {
                        try {
                            String results=  responseBody.string();
                            Log.v("--->returncancel","results="+results);
                            FileWriteUtils.writeTxtToFile(results);
                        } catch (Exception e) {
                            e.printStackTrace();
                            Log.v("--->returncancel", "onNextException=" + e.getMessage());
                        }
                    }

                    @Override
                    public void onError(Throwable e) {
                        Log.v("--->returncancel", "onNextException=" + e.getMessage());
                    }

                    @Override
                    public void onComplete() {
                             hideLoading();
                    }
                });
    }
}
