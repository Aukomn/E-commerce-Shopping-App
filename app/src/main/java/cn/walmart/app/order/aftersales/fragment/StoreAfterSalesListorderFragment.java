package cn.walmart.app.order.aftersales.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.alibaba.fastjson.JSON;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.Constant;
import cn.walmart.app.base.FileWriteUtils;
import cn.walmart.app.base.fragment.BaseFragment;

import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.databinding.FragmentStoreAftersaleslistorderBinding;
import cn.walmart.app.order.aftersales.bean.AfterOrderBean;
import cn.walmart.app.order.o2ohome.adapter.StoreAfterSalesListorderAdapter;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.ResponseBody;
//门店订单
public class StoreAfterSalesListorderFragment extends BaseFragment {
    FragmentStoreAftersaleslistorderBinding binding;
    String limit = "10";
    int page = 1;
    List<AfterOrderBean.DataDTO> dataDTOList;
    StoreAfterSalesListorderAdapter storeAfterSalesListorderAdapter;
    public static StoreAfterSalesListorderFragment newInstance() {
        StoreAfterSalesListorderFragment fragment = new StoreAfterSalesListorderFragment();
        return fragment;
    }
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_store_aftersaleslistorder;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentStoreAftersaleslistorderBinding.bind(view);
        storeAfterSalesListorderAdapter=new StoreAfterSalesListorderAdapter();
        binding.recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerview.setAdapter(storeAfterSalesListorderAdapter);
        dataDTOList=new ArrayList<>();
        storeAfterSalesListorderAdapter.setNewData(dataDTOList);
        binding.smartrefreshlayout.setOnRefreshLoadMoreListener(new OnRefreshLoadMoreListener() {
            @Override
            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
                binding.smartrefreshlayout.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        page=1;
                        dataDTOList.clear();

                        binding.smartrefreshlayout.finishRefresh(true);
                        binding.smartrefreshlayout.finishLoadMore(true);
                    }
                }, Constant.POSTDELAYED);
            }

            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                binding.smartrefreshlayout.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        page=page+1;

                        binding.smartrefreshlayout.finishRefresh(true);
                        binding.smartrefreshlayout.finishLoadMore(true);
                    }
                }, Constant.POSTDELAYED);
            }
        });

    }

}
