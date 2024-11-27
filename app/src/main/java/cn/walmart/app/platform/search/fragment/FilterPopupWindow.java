package cn.walmart.app.platform.search.fragment;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;

import androidx.recyclerview.widget.GridLayoutManager;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import cn.walmart.app.category.CategoryPopup;
import cn.walmart.app.category.FilterAdapter;
import cn.walmart.app.category.FilterEntity;
import cn.walmart.app.databinding.PopupFilterBinding;

public class FilterPopupWindow extends PopupWindow {

    private View view;

    public FilterPopupWindow(Context context, View view, List<FilterEntity.DeliveryDTO> data, CategoryPopup.FilterCallback callback) {
        super();
        this.view = view;
        PopupFilterBinding binding = PopupFilterBinding.inflate(LayoutInflater.from(context));
        setContentView(binding.getRoot());
        setOutsideTouchable(true);

        setWidth(view.getWidth());
        setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        binding.recyclerView.setLayoutManager(new GridLayoutManager(context, 3));
        binding.recyclerView.setItemAnimator(null);
        FilterAdapter adapter = new FilterAdapter();
        binding.recyclerView.setAdapter(adapter);
        adapter.addData(data);
        AtomicInteger mPosition = new AtomicInteger();
        adapter.setOnItemClickListener((baseQuickAdapter, v, position) -> {
            for (int i = 0; i < adapter.getData().size(); i++) {
                adapter.getData().get(i).isSelected = i == position;
                adapter.notifyItemChanged(i);
            }
            mPosition.set(position);


        });
        binding.btnReset.setOnClickListener(v -> {
            for (int i = 0; i < adapter.getData().size(); i++) {
                adapter.getData().get(i).isSelected = false;
                adapter.notifyItemChanged(i);
            }
            callback.callback(null, -1);
            dismiss();
        });

        binding.btnDone.setOnClickListener(v -> {
            callback.callback(adapter.getItem(mPosition.get()), mPosition.get());
            dismiss();
        });

        binding.grayCover.setOnClickListener(v -> {
            dismiss();
        });

        setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss() {

            }
        });
    }

    public void show() {
        showAsDropDown(view);
    }
}
