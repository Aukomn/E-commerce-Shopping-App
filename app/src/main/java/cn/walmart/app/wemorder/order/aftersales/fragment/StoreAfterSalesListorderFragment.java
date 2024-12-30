package cn.walmart.app.wemorder.order.aftersales.fragment;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshLoadMoreListener;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.base.fragment.BaseFragment;

import cn.walmart.app.databinding.FragmentStoreAftersaleslistorderBinding;
import cn.walmart.app.wemorder.orderbean.AfterOrderBean;
import cn.walmart.app.wemorder.aftersale.adapter.StoreAfterSalesListorderAdapter;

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
