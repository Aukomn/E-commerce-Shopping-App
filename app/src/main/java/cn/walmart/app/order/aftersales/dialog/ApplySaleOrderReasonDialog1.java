package cn.walmart.app.order.aftersales.dialog;

import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.blankj.utilcode.util.ScreenUtils;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.databinding.DialogCancelOrderReason1Binding;
import cn.walmart.app.databinding.DialogCancelOrderReasonBinding;
import cn.walmart.app.order.platform.adapter.CancelOrderReasonAdapter;
import cn.walmart.app.order.platform.adapter.CancelOrderReasonAdapter1;
import cn.walmart.app.order.platform.bean.CancelOrderReason;

public class ApplySaleOrderReasonDialog1 extends Dialog {
    private final DialogCancelOrderReason1Binding binding = DialogCancelOrderReason1Binding.inflate(LayoutInflater.from(getContext()));
    private CancelOrderReason reason;
    public ApplySaleOrderReasonDialog1(@NonNull Context context, List<CancelOrderReason> list,String returnReason) {
        super(context, R.style.custom_dialog2);
        setContentView(binding.getRoot());
        setCancelable(false);
        setCanceledOnTouchOutside(false);
        Window window = getWindow();
        if (window != null) {
            int height = (int) (ScreenUtils.getScreenHeight() * 0.7);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.BOTTOM);
        }
        binding.tvTitle.setText("选择退款原因");
        binding.tvSubtitle.setVisibility(View.GONE);
        binding.btnSubmit.setText("确定");
        binding.btnClose.setOnClickListener(view -> dismiss());
        CancelOrderReasonAdapter1 mAdapter = new CancelOrderReasonAdapter1();
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(context,LinearLayoutManager.VERTICAL,false));
        for(int indx=0;indx<list.size();indx++){
            if(list.get(indx).code.equals(returnReason)){
                list.get(indx).isCheck=true;
            }
        }
        mAdapter.setNewData(list);

        binding.recyclerView.setAdapter(mAdapter);
        mAdapter.notifyDataSetChanged();
        mAdapter.setOnItemClickListener((baseQuickAdapter, view, position) -> {
            for (int i = 0; i < mAdapter.getData().size(); i++) {
                mAdapter.getData().get(i).isCheck = i == position;
                mAdapter.notifyItemChanged(i);
            }
            reason = mAdapter.getItem(position);
            binding.btnSubmit.setEnabled(true);
            binding.btnSubmit.setAlpha(1);
            if (onCheckListener != null) {
                onCheckListener.onCheck(reason);
                dismiss();
            }
        });
        binding.btnSubmit.setVisibility(View.GONE);
    }

    public interface OnCheckListener {
        void onCheck(CancelOrderReason item);
    }

    private OnCheckListener onCheckListener;

    public ApplySaleOrderReasonDialog1 setOnCheckListener(OnCheckListener onCheckListener) {
        this.onCheckListener = onCheckListener;
        return this;
    }

    public static ApplySaleOrderReasonDialog1 newInstance(Context context, List<CancelOrderReason> list,String returnReason) {
        return new ApplySaleOrderReasonDialog1(context, list,returnReason);
    }
}
