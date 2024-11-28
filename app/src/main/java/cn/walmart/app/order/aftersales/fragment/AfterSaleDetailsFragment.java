package cn.walmart.app.order.aftersales.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.GsonUtils;
import com.google.gson.Gson;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.order.o2ohome.adapter.AfterSaleDetailsAdapter;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class AfterSaleDetailsFragment extends BaseFragment {
    List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> itemsDTOList;
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview;
    AfterSaleDetailsAdapter afterSaleDetailsAdapter;
    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_aftersaledetails;
    }
    public static final String EXTRA_ORDER_CODE = "orderCode";
    public static final String ITEMLIST = "itemList";
///oms-api/frontapi/myorderdetail/order/info/get    ?orderCode=241111376566296004&flag=fdpimcsro
    public static AfterSaleDetailsFragment newInstance(String orderCode, String selectresult) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putString(ITEMLIST, selectresult);
        AfterSaleDetailsFragment fragment = new AfterSaleDetailsFragment();
        fragment.setArguments(bundle);
        return fragment;
    }
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        itemsDTOList=new ArrayList<>();
        recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        afterSaleDetailsAdapter=new AfterSaleDetailsAdapter();
        recyclerview.setAdapter(afterSaleDetailsAdapter);
        afterSaleDetailsAdapter.setNewData(itemsDTOList);
         View foot_aftersaledetails=  LayoutInflater.from(getContext()).inflate(R.layout.foot_aftersaledetails,null);
        afterSaleDetailsAdapter.addFooterView(foot_aftersaledetails);
    }

    @SuppressLint("CheckResult")
    public void getmyorderdetailOrderCode(){
        Map<String,Object> hashMap=new HashMap<String,Object>();
        hashMap.put("flag","fdpimcsro");
        hashMap.put("orderCode",getArguments().getString(EXTRA_ORDER_CODE));
        RetrofitClient.getInstance()
                .getNewApiService()
                .getmyorderdetailOrderCode(hashMap)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    try {
                        String  results=result.string();
                        //   Log.v("--->getmyorderdetail",results);
                        MyorderdetailOrderBean myorderdetailOrderBean=  GsonUtils.fromJson(new Gson(),results,MyorderdetailOrderBean.class);
                        Log.v("--->getmyorderdetail","getOrders="+myorderdetailOrderBean.getData().getOrders().size()+",getItems="+myorderdetailOrderBean.getData().getOrders().get(0).getItems().size());
//                        for(int index=0;index<myorderdetailOrderBean.getData().getOrders().get(0).getItems().size();index++){
//                        }
                        if(myorderdetailOrderBean.getData().getOrders().size()>0&&myorderdetailOrderBean.getData().getOrders().get(0).getItems().size()>0){
                            itemsDTOList.addAll(myorderdetailOrderBean.getData().getOrders().get(0).getItems());
                            for(int index=0;index<itemsDTOList.size();index++){
                                BigDecimal bigDecimal = new BigDecimal(itemsDTOList.get(index).getSupportedReturnTypes().get(0).getAvailableReturnProductItemNum());
                                itemsDTOList.get(index).getSupportedReturnTypes().get(0).setAvailableReturnProductItemNum(bigDecimal.setScale( 0, BigDecimal.ROUND_DOWN ).longValue()+"");
                                itemsDTOList.get(index).setApplynum(bigDecimal.setScale( 0, BigDecimal.ROUND_DOWN ).longValue()+"");
                            }

                        }
                        afterSaleDetailsAdapter.notifyDataSetChanged();
                    }catch (Exception e){
                        e.printStackTrace();
                    }


                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    Log.v("--->getmyorderdetail","throwable="+throwable.getMessage());
                });
    }
}
