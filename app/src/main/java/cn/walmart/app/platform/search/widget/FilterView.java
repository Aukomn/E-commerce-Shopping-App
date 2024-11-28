package cn.walmart.app.platform.search.widget;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.KeyboardUtils;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import cn.walmart.app.R;
import cn.walmart.app.category.CategoryPopup;
import cn.walmart.app.category.FieldType;
import cn.walmart.app.category.FilterAdapter;
import cn.walmart.app.category.FilterEntity;
import cn.walmart.app.category.SortType;
import cn.walmart.app.platform.improveorder.PriceFilterAdapter;

public class FilterView extends LinearLayout {

    public FilterView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public void showPriceView(CategoryPopup.PriceSortCallback callback) {
        clear();
        View view = LayoutInflater.from(getContext()).inflate(R.layout.popup_price_sort, null);
        addView(view);
        RadioGroup mRadioGroup = findViewById(R.id.radioGroup);
        AtomicInteger type = new AtomicInteger(SortType.DEFAULT);
        mRadioGroup.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            if (checkedId == R.id.btn_high_to_low) {
                type.set(SortType.DEC);
            } else if (checkedId == R.id.btn_low_to_high) {
                type.set(SortType.ASC);
            }
        });
        EditText etLow = findViewById(R.id.et_low);
        EditText etHigh = findViewById(R.id.et_high);
        etLow.setOnFocusChangeListener((view12, b) -> KeyboardUtils.showSoftInput(view12));
        etHigh.setOnFocusChangeListener((view12, b) -> KeyboardUtils.showSoftInput(view12));
        findViewById(R.id.btn_done).setOnClickListener(view1 -> {
            float low = 0;
            float high = 0;
            String lowStr = etLow.getText().toString().trim();
            String highStr = etHigh.getText().toString().trim();
            if (!TextUtils.isEmpty(lowStr)) {
                low = Float.parseFloat(lowStr);
            }
            if (!TextUtils.isEmpty(highStr)) {
                high = Float.parseFloat(highStr);
            }
            if (callback != null) {
                callback.callback(type.get(), low, high);
            }
            clear();
        });
        findViewById(R.id.gray_cover).setOnClickListener(v -> clear());
    }

    public void showFilterView(List<FilterEntity.DeliveryDTO> data, CategoryPopup.FilterCallback callback) {
        clear();
        View view = LayoutInflater.from(getContext()).inflate(R.layout.popup_filter, null);
        addView(view);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        recyclerView.setItemAnimator(null);
        FilterAdapter adapter = new FilterAdapter();
        recyclerView.setAdapter(adapter);
        adapter.addData(data);
        AtomicInteger mPosition = new AtomicInteger();
        adapter.setOnItemClickListener((baseQuickAdapter, v, position) -> {
            for (int i = 0; i < adapter.getData().size(); i++) {
                adapter.getData().get(i).isSelected = i == position;
                adapter.notifyItemChanged(i);
            }
            mPosition.set(position);


        });
        TextView btnReset = findViewById(R.id.btn_reset);
        btnReset.setOnClickListener(v -> {
            for (int i = 0; i < adapter.getData().size(); i++) {
                adapter.getData().get(i).isSelected = false;
                adapter.notifyItemChanged(i);
            }
            callback.callback(null, -1);
            clear();
        });

        TextView btnDone = findViewById(R.id.btn_done);
        btnDone.setOnClickListener(v -> {
            callback.callback(adapter.getItem(mPosition.get()), mPosition.get());
            clear();
        });

        findViewById(R.id.gray_cover).setOnClickListener(v -> clear());
    }

    public void showImprovePriceView(CategoryPopup.ImprovePriceCallback callback) {
        clear();
        View view = LayoutInflater.from(getContext()).inflate(R.layout.popup_price_sort_improve, null);
        addView(view);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        recyclerView.setItemAnimator(null);
        PriceFilterAdapter adapter = new PriceFilterAdapter();
        recyclerView.setAdapter(adapter);
        adapter.addData(adapter.getPriceFilterData());

        AtomicInteger mPosition = new AtomicInteger();
        adapter.setOnItemClickListener((baseQuickAdapter, v, position) -> {
            for (int i = 0; i < adapter.getData().size(); i++) {
                adapter.getData().get(i).isSelected = i == position;
                adapter.notifyItemChanged(i);
            }
            mPosition.set(position);


        });
        TextView btnReset = findViewById(R.id.btn_reset);
        btnReset.setOnClickListener(v -> {
            for (int i = 0; i < adapter.getData().size(); i++) {
                adapter.getData().get(i).isSelected = false;
                adapter.notifyItemChanged(i);
            }
            callback.callback("全部", 0, 0);
            clear();
        });

        TextView btnDone = findViewById(R.id.btn_done);
        btnDone.setOnClickListener(v -> {
            PriceFilterAdapter.PriceRange priceRange = adapter.getItem(mPosition.get());
            callback.callback(priceRange.name, priceRange.min, priceRange.max);
            clear();
        });

        findViewById(R.id.gray_cover).setOnClickListener(v -> clear());
    }

    public void showImproveSortView(CategoryPopup.ImproveSortCallback callback) {
        clear();
        View view = LayoutInflater.from(getContext()).inflate(R.layout.popup_improve_sort, null);
        addView(view);

        RadioGroup mRadioGroup = findViewById(R.id.radioGroup);
        mRadioGroup.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            switch (checkedId) {
                case R.id.btn_sale_num:
                    callback.callback(getContext().getString(R.string.sale_num_from_high_to_low), FieldType.SALE_NUM, SortType.DEC);
                    clear();
                    break;
                case R.id.btn_price_low_to_high:
                    callback.callback(getContext().getString(R.string.price_from_low_to_high), FieldType.PRICE, SortType.ASC);
                    clear();
                    break;
                case R.id.btn_price_high_to_low:
                    callback.callback(getContext().getString(R.string.price_from_high_to_low), FieldType.PRICE, SortType.DEC);
                    clear();
                    break;
            }
        });
        findViewById(R.id.gray_cover).setOnClickListener(v -> clear());
    }

    public void showImproveDeliverView(List<FilterEntity.DeliveryDTO> filterList, CategoryPopup.ImproveDeliverCallback callback) {
        clear();
        View view = LayoutInflater.from(getContext()).inflate(R.layout.popup_improve_deliver, null);
        addView(view);

        RadioGroup mRadioGroup = findViewById(R.id.radioGroup);
        for (FilterEntity.DeliveryDTO deliveryDTO : filterList) {
            View itemView = LayoutInflater.from(getContext()).inflate(R.layout.popup_improve_deliver_item, null);
            RadioButton radioButton = itemView.findViewById(R.id.btn_item);
            radioButton.setText(deliveryDTO.deliveryName);
            mRadioGroup.addView(itemView);
        }
        mRadioGroup.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            Log.i("Alex", "+++++++++++++" + checkedId);
//            switch (checkedId) {
//                case R.id.btn_sale_num:
//                    callback.callback(getContext().getString(R.string.sale_num_from_high_to_low), FieldType.SALE_NUM, SortType.DEC);
//                    clear();
//                    break;
//                case R.id.btn_price_low_to_high:
//                    callback.callback(getContext().getString(R.string.price_from_low_to_high), FieldType.PRICE, SortType.ASC);
//                    clear();
//                    break;
//                case R.id.btn_price_high_to_low:
//                    callback.callback(getContext().getString(R.string.price_from_high_to_low), FieldType.PRICE, SortType.DEC);
//                    clear();
//                    break;
//            }
        });
        findViewById(R.id.gray_cover).setOnClickListener(v -> clear());
    }

    public void clear() {
        removeAllViews();
    }
}
