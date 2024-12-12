package cn.walmart.app.order.platform.dialog;

import android.app.Dialog;
import android.content.Context;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ScreenUtils;
import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.baseadapter.BaseRVAdapter;
import cn.walmart.app.baseadapter.BaseViewHolder;
import cn.walmart.app.databinding.DialogCancelOrderReasonBinding;
import cn.walmart.app.order.platform.adapter.CancelOrderReasonAdapter;
import cn.walmart.app.order.platform.bean.CancelOrderReason;

import java.util.List;

public class CancelOrderReasonDialog extends Dialog {
    private final DialogCancelOrderReasonBinding binding = DialogCancelOrderReasonBinding.inflate(LayoutInflater.from(getContext()));

    private CancelOrderReason reason;
    private boolean isCheckAddcat=true;


    public CancelOrderReasonDialog(@NonNull Context context, List<CancelOrderReason> list,int orderSource) {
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
        binding.btnClose.setOnClickListener(view -> dismiss());
        CancelOrderReasonAdapter mAdapter = new CancelOrderReasonAdapter();
//        binding.recyclerView.setLayoutManager(new LinearLayoutManager(context));
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(context,LinearLayoutManager.VERTICAL,false));
        mAdapter.setNewData(list);
//        binding.checkboxJC.setChecked(true);
//        binding.checkboxJC.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if(binding.checkboxJC.isChecked()){
//                    binding.checkboxJC.setChecked(false);
//                }else {
//                    binding.checkboxJC.setChecked(true);
//                }
//                if (onCheckListener != null) {
//                    onCheckListener.onISAddCheck(binding.checkboxJC.isChecked());
//                }
//            }
//        });

        if(orderSource!=19){
            isCheckAddcat=true;
            binding.checkboxJC.setImageResource(R.drawable.ic_checked);
            binding.llJiangbenbtn.setVisibility(View.VISIBLE);

        }else {
            binding.llJiangbenbtn.setVisibility(View.GONE);
        }

        binding.llJiangbenbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isCheckAddcat){
                    isCheckAddcat=false;
                    binding.checkboxJC.setImageResource(R.drawable.ic_unchecked);

                }else {
                    isCheckAddcat=true;
                    binding.checkboxJC.setImageResource(R.drawable.ic_checked);
                }
                if (onCheckListener != null) {
                    onCheckListener.onISAddCheck(isCheckAddcat);
                }
            }
        });

        binding.recyclerView.setAdapter(mAdapter);

        mAdapter.setOnItemClickListener((baseQuickAdapter, view, position) -> {
            for (int i = 0; i < mAdapter.getData().size(); i++) {
                mAdapter.getData().get(i).isCheck = i == position;
                mAdapter.notifyItemChanged(i);
            }
            reason = mAdapter.getItem(position);
            binding.btnSubmit.setEnabled(true);
            binding.btnSubmit.setAlpha(1);
        });
        binding.btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (onCheckListener != null) {
                    onCheckListener.onCheck(reason);
                    dismiss();
                }
            }
        });
    }

    public interface OnCheckListener {
        void onCheck(CancelOrderReason item);

        void onISAddCheck(boolean isAddCheck);

    }

    private OnCheckListener onCheckListener;

    public CancelOrderReasonDialog setOnCheckListener(OnCheckListener onCheckListener) {
        this.onCheckListener = onCheckListener;
        return this;
    }

    public static CancelOrderReasonDialog newInstance(Context context, List<CancelOrderReason> list,int orderSource) {
        return new CancelOrderReasonDialog(context, list,orderSource);
    }
}
