package com.yijiago.ecstore.popup;

import android.content.Context;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.azhon.appupdate.utils.DensityUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.platform.home.bean.ShopStateBean;
import com.yijiago.ecstore.platform.search.bean.BusinessTime;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.platform.usercenter.bean.CompanyListBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

public class CompanyQueryPopup extends BasePopupWindow {
    BaseFragment mFragment;
    Context mContext;
    private RecyclerView recyclerView;
    ///回调
    public CallBack mCallBack;

    public CompanyQueryPopup(Context context, BaseFragment mFragment,  List<CompanyListBean.Data> data) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        setOutSideDismiss(true);
        setOutSideTouchable(true);
        setBackgroundColor(0);
        setPopupGravity(Gravity.BOTTOM);
        initViews(data);
    }

    public void queryCompany(String keyWord) {
        Map<String, Object> options = new HashMap<>();
        options.put("keyWord", keyWord);

        RetrofitClient.getInstance().getNewApiService()
                .nameSearchList(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result != null && result.getData() != null && result.getData().size() > 0){
                        initViews(result.getData());
                    }

                }, throwable -> {
                    mFragment.hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void initViews(List<CompanyListBean.Data> data) {
        Log.v("dasaaa","=="+data.size());
        recyclerView = findViewById(R.id.phone_recy);
        ShopItemAdapter adapter = new ShopItemAdapter(data);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                CompanyListBean.Data companyData = adapter.getItem(i);;
                mCallBack.callBack(companyData.getName());
                dismiss();
            }
        });

    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_company_list);
    }


    class ShopItemAdapter extends BaseQuickAdapter<CompanyListBean.Data, BaseViewHolderExt> {
        public ShopItemAdapter(@Nullable List<CompanyListBean.Data> data) {
            super(R.layout.popup_company_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CompanyListBean.Data item) {
            helper.setText(R.id.name, item.getName());
        }
    }

    public interface CallBack{
        void callBack(String name);
    }
}
