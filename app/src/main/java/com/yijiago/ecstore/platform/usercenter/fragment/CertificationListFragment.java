package com.yijiago.ecstore.platform.usercenter.fragment;

import android.annotation.SuppressLint;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.platform.usercenter.bean.CertificationBean;
import com.yijiago.ecstore.widget.dialog.PrivacyPolicyDialog;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class CertificationListFragment extends BaseFragment implements View.OnClickListener {
    RecyclerView recyclerView;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
        getRealNameList();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.certification_list_fragment;
    }

    @SuppressLint("CheckResult")
    private void getRealNameList() {
        showLoading();
        recyclerView = findViewById(R.id.rv_mall_list);
        CertificationListAdapter certificationListAdapter = new CertificationListAdapter(null);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        Map<String, Object> options = new HashMap<>();
        options.put("companyId", "2100001");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getRealNameAuthList(options)
                .map(new ResultCodeTransformFunction<List<CertificationBean>>())
                .timeout(5, TimeUnit.SECONDS)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(certificationBeanList -> {
                    hideLoading();
                    certificationListAdapter.setNewData(certificationBeanList);
                    recyclerView.setAdapter(certificationListAdapter);
                    certificationListAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                        @Override
                        public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                            switch (view.getId()) {
                                case R.id.certification_edit:
                                    start(new CertificationFragment(certificationListAdapter.getData().get(i)));
                                    break;
                                case R.id.certification_del:
                                    doDeleteOrder(certificationListAdapter,i);
                                    break;
                            }
                        }
                    });
                }, throwable -> {
                    hideLoading();
                    Timber.i(throwable, throwable.getMessage());
                });
    }

    private void doDeleteOrder(CertificationListAdapter certificationListAdapter, int position) {
        PrivacyPolicyDialog dialog = new PrivacyPolicyDialog(getContext(), R.layout.certification_del_dialog);
        dialog.setPositive("确定");
        dialog.setNegtive("取消");
        dialog.setOnClickBottomListener(new PrivacyPolicyDialog.OnClickBottomListener() {
            @Override
            public void onPositiveClick() {
                deletedId(certificationListAdapter,position);
                dialog.dismiss();
            }

            @Override
            public void onNegtiveClick() {
                dialog.dismiss();
            }

            @Override
            public void onCounterClick() {

            }
        });
        dialog.show();
    }

    private void deletedId(CertificationListAdapter certificationListAdapter, int position) {
        showLoading();
        Map<String, Object> options = new HashMap<>();
        options.put("id", certificationListAdapter.getData().get(position).getId());
        RetrofitClient.getInstance().getNewApiService()
                .deleteRealName(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if(result.isSuccessful()){
                        showToast("删除成功");
                        certificationListAdapter.remove(position);
                    }else {
                        showToast(result.getMessage());
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    @OnClick({R.id.iv_goback,R.id.add_certification})
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.add_certification:
                start(new CertificationFragment(null));
                break;
        }
    }



    private class CertificationListAdapter extends BaseQuickAdapter<CertificationBean, BaseViewHolderExt> {
        public CertificationListAdapter(@Nullable @org.jetbrains.annotations.Nullable List<CertificationBean> data) {
            super(R.layout.certification_list_item_fragment);
        }

        @Override
        protected void convert(@NonNull @NotNull BaseViewHolderExt holder, CertificationBean bean) {
            holder.setText(R.id.certification_id, bean.getIdentityCardNumber());
            holder.setText(R.id.certification_name, bean.getRealName());
            holder.addOnClickListener(R.id.certification_del);
            holder.addOnClickListener(R.id.certification_edit);
        }
    }

}
