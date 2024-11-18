package com.yijiago.ecstore.order.platform.activity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import com.azhon.appupdate.utils.LogUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.event.InvoiceEvent;
import com.yijiago.ecstore.order.platform.bean.InvoiceVO;
import com.yijiago.ecstore.platform.usercenter.bean.CompanyListBean;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.widget.SeaEditText;
import com.yijiago.ecstore.widget.YJGEmptyView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: SearchInvoiceFragment
 * Description: 发票企业信息搜索
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.platform.fragment
 * @date 2021/7/2 12:22 AM
 */
public class SearchInvoiceActivity extends AppCompatActivity {
    private SeaEditText etCompanyName;
    private RecyclerView rvInvoice, rv_keyword_vague;

    private InvoiceAdapter mAdapter;
    private List<InvoiceVO> invoiceVOList;
    ShopItemAdapter shopAdapter;

    private boolean listenForChanges = false;

    public static SearchInvoiceActivity newInstance() {
        return new SearchInvoiceActivity();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        invoiceVOList = new ArrayList<>();
        ImmersionBar.with(this).fitsSystemWindows(true).statusBarDarkFont(true).statusBarColor(R.color.color_white).init();
        // 默认软键盘不弹出
        //getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        //setSystemBarTransparent();
        setContentView(R.layout.fragment_search_invoice);
        etCompanyName = findViewById(R.id.et_company_name);
        rvInvoice = findViewById(R.id.rv_invoice);
        rv_keyword_vague = findViewById(R.id.rv_keyword_vague);

        rvInvoice.setLayoutManager(new LinearLayoutManager(this));
        rvInvoice.addItemDecoration(new HorizontalDividerItemDecoration.Builder(this)
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_1)
                .showFirstDivider()
                .showLastDivider()
                .build());
        mAdapter = new InvoiceAdapter(null);
        rvInvoice.setAdapter(mAdapter);

        rv_keyword_vague.setLayoutManager(new LinearLayoutManager(this));
        rv_keyword_vague.addItemDecoration(new HorizontalDividerItemDecoration.Builder(this)
                .colorResId(R.color.color_f7f7f7)
                .sizeResId(R.dimen.dp_1)
                .showFirstDivider()
                .showLastDivider()
                .build());
        shopAdapter = new ShopItemAdapter(null);
        rv_keyword_vague.setAdapter(shopAdapter);

        mAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                InvoiceVO data = (InvoiceVO) adapter.getData().get(position);
                if (data != null) {
                    EventBus.getDefault().post(new InvoiceEvent(data.getName(), data.getCreditCode()));
                }

                SearchInvoiceActivity.this.finish();
            }
        });

        etCompanyName.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView textView, int actionId, KeyEvent keyEvent) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String keyWord = etCompanyName.getText().toString().trim();
                    if (TextUtils.isEmpty(keyWord)) {
                        return false;
                    }
                    getInvoiceData(keyWord);
                    hideSoftInput();
                }
                return false;
            }
        });
        etCompanyName.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (listenForChanges) {
                    listenForChanges = false;
                    return;
                }
                queryCompany(s.toString());
            }
        });

        findViewById(R.id.iv_goback).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

        findViewById(R.id.tv_search).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String keyWord = etCompanyName.getText().toString().trim();
                if (!TextUtils.isEmpty(keyWord)) {
                    getInvoiceData(keyWord);
                    hideSoftInput();
                }
            }
        });
    }

    /**
     * 隐藏软键盘
     */
    private void hideSoftInput() {
        InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputMethodManager.isActive()) {
            inputMethodManager.hideSoftInputFromWindow(SearchInvoiceActivity.this.getCurrentFocus().getWindowToken(), 0);
        }
    }

    public void queryCompany(String keyWord) {
        Map<String, Object> options = new HashMap<>();
        options.put("keyWord", keyWord);

        RetrofitClient.getInstance().getNewApiService()
                .nameSearchList(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result != null && result.getData() != null && result.getData().size() > 0){
                        rv_keyword_vague.setVisibility(View.VISIBLE);
                        rvInvoice.setVisibility(View.GONE);
                        shopAdapter.setNewData(result.getData());
                        shopAdapter.setOnItemChildClickListener(new BaseQuickAdapter.OnItemChildClickListener() {
                            @Override
                            public void onItemChildClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                                CompanyListBean.Data item = shopAdapter.getItem(i);
                                switch (view.getId()) {
                                    case R.id.name:
                                        listenForChanges = true;
                                        etCompanyName.setText(item.getName());
                                        getInvoiceData(item.getName());
                                        break;
                                }
                            }
                        });
                    } else {
                        rv_keyword_vague.setVisibility(View.GONE);
                    }

                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    class ShopItemAdapter extends BaseQuickAdapter<CompanyListBean.Data, BaseViewHolderExt> {
        public ShopItemAdapter(@Nullable List<CompanyListBean.Data> data) {
            super(R.layout.popup_company_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CompanyListBean.Data item) {
            helper.setText(R.id.name, item.getName());
            helper.addOnClickListener(R.id.name);
        }
    }

    /**
     * 查询发票信息
     */
    @SuppressLint("CheckResult")
    private void getInvoiceData(String keyWord) {
        rv_keyword_vague.setVisibility(View.GONE);
        rvInvoice.setVisibility(View.VISIBLE);
        DialogUtil.showLoadingDialog(this);
        Map<String, Object> options = new HashMap<>();
        options.put("keyWord", keyWord);
        options.put("companyId", "2100001");
        RetrofitClient.getInstance().getNewApiService()
                .getInvoiceListInfo(options)
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(invoiceVO -> {
                    if (invoiceVOList != null) {
                        if (invoiceVOList.size() > 0) {
                            invoiceVOList.clear();
                        }
                        invoiceVOList.addAll(invoiceVO);
                    }
                    if (mAdapter != null) {
                        mAdapter.setNewData(invoiceVOList);
                    }
                    DialogUtil.dismissLoadingDialog();
                }, throwable -> {
                    if (mAdapter != null) {
                        mAdapter.setEmptyView(new YJGEmptyView(this, YJGEmptyView.TYPE_DEFAULT));
                    }
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * "address":"江西省九江市柴桑区规划路以北规划二路以南渊明北路延伸线以东",
     * "creditCode":"91360403314613600C",
     * "econKind":"其他有限责任公司",
     * "name":"联盛易佳电子商务有限公司",
     * "status":"存续（在营、开业、在册）",
     * "tel":"0792-8320312"
     */
    public class InvoiceAdapter extends BaseQuickAdapter<InvoiceVO, BaseViewHolderExt> {

        public InvoiceAdapter(@Nullable List<InvoiceVO> data) {
            super(R.layout.fragment_search_invoice_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, InvoiceVO invoiceVO) {
            holder.setText(R.id.tv_company_name, invoiceVO.getName());
            holder.setText(R.id.tv_company_no, invoiceVO.getCreditCode());
        }
    }
}
