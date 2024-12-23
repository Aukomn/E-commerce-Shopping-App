package cn.walmart.app.popup;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.order.o2ohome.model.LocationNameBean;
import cn.walmart.app.order.o2ohome.model.OutStockBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import razerdp.basepopup.BasePopupWindow;

public class OutStockPopup extends BasePopupWindow {
    BaseFragment mFragment;
    Context mContext;
    private RecyclerView rv_store_info_list;
    ///回调
    public CallBack mCallBack;

    Map<String, String> leakGoodsMap;
    List<OutStockBean> outStockList = new ArrayList<>();

    public OutStockPopup(Context context, BaseFragment mFragment, List<OutStockBean> outStockList) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.outStockList = outStockList;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
    }

    private final View.OnClickListener mOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.iv_close:
                    dismiss();
                    break;
                case R.id.tv_sure:
                    mCallBack.callBack(selectLeakGoodsCode, selectLeakGoodsInfo);
                    dismiss();
                    break;
            }
        }
    };
 private OutStockItemAdapter adapter;
    private void initViews() {
        Log.v("结算页","leakGoodsMap==="+leakGoodsMap);
        findViewById(R.id.iv_close).setOnClickListener(mOnClickListener);
        findViewById(R.id.tv_sure).setOnClickListener(mOnClickListener);
        rv_store_info_list = findViewById(R.id.rv_store_info_list);
        if(outStockList != null && !outStockList.isEmpty()){
            outStockList.get(0).setChecked(1);
            selectLeakGoodsCode = outStockList.get(0).getLeakGoodCode();
            selectLeakGoodsInfo = outStockList.get(0).getLeakGoodInfo();
        }
        adapter = new OutStockItemAdapter(outStockList);
        rv_store_info_list.setAdapter(adapter);

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {

            }
        });

    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_out_stock);
    }

    @Override
    public void showPopupWindow() {
        super.showPopupWindow();
        for (int i = 0; i <outStockList.size() ; i++) {
            var outStock= outStockList.get(i);
            outStock.setChecked(0);
            if(TextUtils.isEmpty(selectLeakGoodsInfo)){
                if(i==0){
                    outStock.setChecked(1);
                    selectLeakGoodsCode=outStock.getLeakGoodCode();
                    selectLeakGoodsInfo=outStock.getLeakGoodInfo();
                }
            }else{
                if(outStock.getLeakGoodInfo().equals(selectLeakGoodsInfo)){
                    outStock.setChecked(1);
                    selectLeakGoodsCode=outStock.getLeakGoodCode();
                    selectLeakGoodsInfo=outStock.getLeakGoodInfo();
                }
            }
        }
        if(adapter!=null){
            adapter.notifyDataSetChanged();
        }
    }

    private String selectLeakGoodsCode, selectLeakGoodsInfo;

    public void setSelectLeakGoodsInfo(String selectLeakGoodsInfo) {
        this.selectLeakGoodsInfo = selectLeakGoodsInfo;
    }

    class OutStockItemAdapter extends BaseQuickAdapter<OutStockBean, BaseViewHolderExt> {
        public OutStockItemAdapter(@Nullable List<OutStockBean> data) {
            super(R.layout.popup_out_stock_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, OutStockBean item) {
            helper.setText(R.id.tv_out_stock_info, item.getLeakGoodInfo())
                    .setGone(R.id.iv_checked, item.getChecked() == 1)
                    .setTextColor(R.id.tv_out_stock_info, item.getChecked() == 1 ? Color.parseColor("#0787F3") : Color.parseColor("#111314"))
                    .setOnClickListener(R.id.rl_out_stock_item, new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            select(item);
                        }
            });
        }

        private void select(OutStockBean bean) {
            if (bean.getChecked() == 0) {
                for (OutStockBean item : outStockList){
                    item.setChecked(0);
                }
                bean.setChecked(1);
                selectLeakGoodsCode = bean.getLeakGoodCode();
                selectLeakGoodsInfo = bean.getLeakGoodInfo();
                notifyDataSetChanged();
            }
        }
    }


    public interface CallBack {
        void callBack(String selectLeakGoodsCode, String selectLeakGoodsInfo);
    }
}
