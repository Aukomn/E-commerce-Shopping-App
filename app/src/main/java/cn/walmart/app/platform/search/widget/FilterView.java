package cn.walmart.app.platform.search.widget;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.MotionEvent;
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
import cn.walmart.app.category.FieldType;
import cn.walmart.app.category.FilterDeliverAdapter;
import cn.walmart.app.category.FilterEntity;
import cn.walmart.app.category.SortType;
import cn.walmart.app.platform.improveorder.PriceFilterAdapter;

public class FilterView extends LinearLayout {

    public static final String SORT_DEFAULT = "综合排序";
    public static final String SORT_SALE_NUM_FROM_HIGH_TO_LOW = "销量从高到低";
    public static final String SORT_PRICE_FROM_HIGH_TO_LOW = "价格从高到低";
    public static final String SORT_PRICE_FROM_LOW_TO_HIGH = "价格从低到高";

    public String currentTab = "clear";

    public FilterView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public void clear() {
        removeAllViews();
    }

    @Deprecated
    public void showPriceView(int priceSortBy, String priceRange, FilterSortAndPriceCallback callback) {
        clear();
        if (currentTab.equals("showPriceView")) {
            currentTab = "clear";
            callback.callback(true, "", 0, "");
            return;
        }
        currentTab = "showPriceView";
        View view = LayoutInflater.from(getContext()).inflate(R.layout.popup_price_sort, null);
        addView(view);
        RadioGroup mRadioGroup = findViewById(R.id.radioGroup);
        AtomicInteger type = new AtomicInteger(priceSortBy);
        mRadioGroup.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            if (checkedId == R.id.btn_high_to_low) {
                type.set(SortType.DEC);
            } else if (checkedId == R.id.btn_low_to_high) {
                type.set(SortType.ASC);
            } else {
                type.set(SortType.DEFAULT);
            }
        });
        EditText etLow = findViewById(R.id.et_low);
        EditText etHigh = findViewById(R.id.et_high);
//        etLow.setOnFocusChangeListener((view11, b) -> KeyboardUtils.showSoftInput(view11));
//        etHigh.setOnFocusChangeListener((view12, b) -> KeyboardUtils.showSoftInput(view12));
        etLow.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if (b) {
                    etHigh.setFocusable(false);
                    etHigh.setFocusableInTouchMode(false);
                }
            }
        });
        etHigh.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View view, boolean b) {
                if (b) {
                    etLow.setFocusable(false);
                    etLow.setFocusableInTouchMode(false);
                }
            }
        });
        etLow.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    etHigh.setFocusable(false);
                    etHigh.setFocusableInTouchMode(false);
                    etLow.requestFocus();
                    etLow.setFocusable(true);
                    etLow.setFocusableInTouchMode(true);
                }
                return false;
            }
        });
        etHigh.setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    etLow.setFocusable(false);
                    etLow.setFocusableInTouchMode(false);
                    etHigh.requestFocus();
                    etHigh.setFocusable(true);
                    etHigh.setFocusableInTouchMode(true);
                }
                return false;
            }
        });

        findViewById(R.id.btn_done).setOnClickListener(view1 -> {
            if (callback != null) {
                if (inputError(etLow, etHigh)) {
                    callback.callback(true, null, 0, null);
                } else {
                    callback.callback(false, FieldType.PRICE, type.get(), getPriceRange(etLow, etHigh));
                }
            }
            currentTab = "clear";
            clear();
        });
        switch (priceSortBy) {
            case SortType.DEFAULT:
                ((RadioButton) findViewById(R.id.btn_default)).setChecked(true);
                break;
            case SortType.ASC:
                ((RadioButton) findViewById(R.id.btn_low_to_high)).setChecked(true);
                break;
            case SortType.DEC:
                ((RadioButton) findViewById(R.id.btn_high_to_low)).setChecked(true);
                break;

        }
        findViewById(R.id.gray_cover).setOnClickListener(v -> clear());

        resumePriceRange(priceRange, etLow, etHigh);
        if (!etLow.getText().toString().isEmpty()) {
            etLow.setTextColor(0xFF0787F3);
            etLow.setBackgroundResource(R.drawable.shape_bg_e6f3f6_co_90);
        }
        if (!etHigh.getText().toString().isEmpty()) {
            etHigh.setTextColor(0xFF0787F3);
            etHigh.setBackgroundResource(R.drawable.shape_bg_e6f3f6_co_90);
        }

        etLow.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    etLow.setTextColor(0xFF111314);
                    etLow.setBackgroundResource(R.drawable.shape_bg_f3f5f6_co_90);
                } else {
                    if (!etLow.getText().toString().isEmpty()) {
                        etLow.setTextColor(0xFF0787F3);
                        etLow.setBackgroundResource(R.drawable.shape_bg_e6f3f6_co_90);
                    }
                }
            }
        });

        etHigh.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    etHigh.setTextColor(0xFF111314);
                    etHigh.setBackgroundResource(R.drawable.shape_bg_f3f5f6_co_90);
                } else {
                    if (!etHigh.getText().toString().isEmpty()) {
                        etHigh.setTextColor(0xFF0787F3);
                        etHigh.setBackgroundResource(R.drawable.shape_bg_e6f3f6_co_90);
                    }
                }
            }
        });
    }

    @Deprecated
    public void showDeliverView(List<FilterEntity.DeliveryDTO> deliverList, FilterDeliverCallback callback) {
        clear();
        if (currentTab.equals("showFilterView")) {
            currentTab = "clear";
            return;
        }
        currentTab = "showFilterView";
        View view = LayoutInflater.from(getContext()).inflate(R.layout.popup_filter, null);
        addView(view);

        if (!deliverList.isEmpty()) {
            boolean hasSelected = false;
            for (FilterEntity.DeliveryDTO deliveryDTO : deliverList) {
                if (deliveryDTO.isSelected == true) {
                    hasSelected = true;
                    break;
                }
            }
            if (!hasSelected) {
                deliverList.get(0).isSelected = true;
            }
        }

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        recyclerView.setItemAnimator(null);
        FilterDeliverAdapter adapter = new FilterDeliverAdapter();
        recyclerView.setAdapter(adapter);
        adapter.addData(deliverList);
        adapter.setOnItemClickListener((baseQuickAdapter, v, position) -> {
            for (int i = 0; i < adapter.getData().size(); i++) {
                adapter.getData().get(i).isSelected = false;
                adapter.notifyItemChanged(i);
            }

            FilterEntity.DeliveryDTO deliveryDTO = adapter.getItem(position);
            deliveryDTO.isSelected = true;
            callback.callback(deliveryDTO.deliveryName, deliveryDTO.deliveryCode);
            currentTab = "clear";
            clear();
        });

        findViewById(R.id.gray_cover).setOnClickListener(v -> clear());
    }

    public void showImprovePriceView(String priceRange, FilterPriceCallback callback) {
        clear();
        if (currentTab.equals("showImprovePriceView")) {
            currentTab = "clear";
            callback.callback(true, "", "");
            return;
        }
        currentTab = "showImprovePriceView";
        View view = LayoutInflater.from(getContext()).inflate(R.layout.popup_price_sort_improve, null);
        addView(view);

        if (priceRange == null) {
            priceRange = "0,";
        }

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        recyclerView.setItemAnimator(null);
        PriceFilterAdapter adapter = new PriceFilterAdapter();
        recyclerView.setAdapter(adapter);
        List<PriceFilterAdapter.PriceRangeChoice> list = adapter.getPriceRangeChoiceData();
        adapter.addData(list);

        boolean isMatched = false;
        for (int i = 0, len = list.size(); i < len; i++) {
            PriceFilterAdapter.PriceRangeChoice priceRangeChoice = list.get(i);
            if (priceRangeChoice.priceRange.equals(priceRange)) {
                priceRangeChoice.isSelected = true;
                adapter.notifyItemChanged(i);
                isMatched = true;
                break;
            }
        }

        EditText etLow = findViewById(R.id.et_low);
        EditText etHigh = findViewById(R.id.et_high);

        AtomicInteger mPosition = new AtomicInteger();
        adapter.setOnItemClickListener((baseQuickAdapter, v, position) -> {
            for (int i = 0; i < adapter.getData().size(); i++) {
                adapter.getData().get(i).isSelected = i == position;
                adapter.notifyItemChanged(i);
            }
            mPosition.set(position);
            etLow.clearFocus();
            etHigh.clearFocus();
            KeyboardUtils.hideSoftInput(view);
        });

        TextView btnReset = findViewById(R.id.btn_reset);
        btnReset.setOnClickListener(v -> {
            for (int i = 0; i < adapter.getData().size(); i++) {
                adapter.getData().get(i).isSelected = false;
                adapter.notifyItemChanged(i);
            }
            callback.callback(false, "全部", "0,");
            etLow.clearFocus();
            etHigh.clearFocus();
            currentTab = "clear";
            clear();
        });

        etLow.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    for (int i = 0; i < adapter.getData().size(); i++) {
                        adapter.getData().get(i).isSelected = false;
                        adapter.notifyItemChanged(i);
                    }
                    mPosition.set(-1);
                    etLow.setTextColor(0xFF111314);
                    etLow.setBackgroundResource(R.drawable.shape_bg_f3f5f6_co_90);
                } else {
                    if (!etLow.getText().toString().isEmpty()) {
                        etLow.setTextColor(0xFF0787F3);
                        etLow.setBackgroundResource(R.drawable.shape_bg_e6f3f6_co_90);
                    }
                }
            }
        });
        etLow.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString();
                if (text.startsWith("￥ ")) {
                    if (text.length() == 2) {
                        etLow.setText("");//清除，显示hint
                    }
                } else {
                    if (text.isEmpty()) {
                        //清除，显示hint
                    } else {
                        String newText = "￥ " + text;
                        etLow.setText(newText);
                        etLow.setSelection(newText.length());
                    }
                }
            }
        });

        etHigh.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    for (int i = 0; i < adapter.getData().size(); i++) {
                        adapter.getData().get(i).isSelected = false;
                        adapter.notifyItemChanged(i);
                    }
                    mPosition.set(-1);
                    etHigh.setTextColor(0xFF111314);
                    etHigh.setBackgroundResource(R.drawable.shape_bg_f3f5f6_co_90);
                } else {
                    if (!etHigh.getText().toString().isEmpty()) {
                        etHigh.setTextColor(0xFF0787F3);
                        etHigh.setBackgroundResource(R.drawable.shape_bg_e6f3f6_co_90);
                    }
                }
            }
        });
        etHigh.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString();
                if (text.startsWith("￥ ")) {
                    if (text.length() == 2) {
                        etHigh.setText("");//清除，显示hint
                    }
                } else {
                    if (text.isEmpty()) {
                        //清除，显示hint
                    } else {
                        String newText = "￥ " + text;
                        etHigh.setText(newText);
                        etHigh.setSelection(newText.length());
                    }
                }
            }
        });

        if (!isMatched) {
            resumePriceRange(priceRange, etLow, etHigh);
            if (!etLow.getText().toString().isEmpty()) {
                etLow.setTextColor(0xFF0787F3);
                etLow.setBackgroundResource(R.drawable.shape_bg_e6f3f6_co_90);
            }
            if (!etHigh.getText().toString().isEmpty()) {
                etHigh.setTextColor(0xFF0787F3);
                etHigh.setBackgroundResource(R.drawable.shape_bg_e6f3f6_co_90);
            }
        }

        TextView btnDone = findViewById(R.id.btn_done);
        btnDone.setOnClickListener(v -> {
            if (mPosition.get() == -1) {
                if (inputError(etLow, etHigh)) {
                    callback.callback(true, null, null);
                } else {
                    callback.callback(false, "自定义区间", getPriceRange(etLow, etHigh));
                }
            } else {
                PriceFilterAdapter.PriceRangeChoice priceRangeChoice = adapter.getItem(mPosition.get());
                callback.callback(false, priceRangeChoice.name, priceRangeChoice.priceRange);
            }
            etLow.clearFocus();
            etHigh.clearFocus();
            currentTab = "clear";
            clear();
        });

        findViewById(R.id.gray_cover).setOnClickListener(v -> {
            callback.callback(true, null, null);
            etLow.clearFocus();
            etHigh.clearFocus();
            currentTab = "clear";
            clear();
        });
    }

    public void showImproveSortView(boolean hasDefault, String currentLabel, FilterSortCallback callback) {
        clear();
        if (currentTab.equals("showImproveSortView")) {
            currentTab = "clear";
            callback.callback(true, "", "", 0);
            return;
        }
        currentTab = "showImproveSortView";
        View view = LayoutInflater.from(getContext()).inflate(R.layout.popup_improve_sort, null);
        String textDefault = getContext().getString(R.string.sort_default);
        String textSale = getContext().getString(R.string.sale_num_from_high_to_low);
        String textPriceLowToHigh = getContext().getString(R.string.price_from_low_to_high);
        String textPriceHighToLow = getContext().getString(R.string.price_from_high_to_low);
        if (!hasDefault) {
            view.findViewById(R.id.btn_default).setVisibility(GONE);
        }
        if (currentLabel == null || currentLabel.equals(textDefault)) {
            if (hasDefault) {
                ((RadioButton) view.findViewById(R.id.btn_default)).setChecked(true);
                ((RadioButton) view.findViewById(R.id.btn_default)).setTypeface(null, Typeface.BOLD);
            } else {
                ((RadioButton) view.findViewById(R.id.btn_sale_num)).setChecked(true);
                ((RadioButton) view.findViewById(R.id.btn_sale_num)).setTypeface(null, Typeface.BOLD);
            }
            ((RadioButton) view.findViewById(R.id.btn_price_low_to_high)).setChecked(false);
            ((RadioButton) view.findViewById(R.id.btn_price_high_to_low)).setChecked(false);
        } else if (currentLabel.equals(textSale)) {
            ((RadioButton) view.findViewById(R.id.btn_default)).setChecked(false);
            ((RadioButton) view.findViewById(R.id.btn_sale_num)).setChecked(true);
            ((RadioButton) view.findViewById(R.id.btn_sale_num)).setTypeface(null, Typeface.BOLD);
            ((RadioButton) view.findViewById(R.id.btn_price_low_to_high)).setChecked(false);
            ((RadioButton) view.findViewById(R.id.btn_price_high_to_low)).setChecked(false);
        } else if (currentLabel.equals(textPriceLowToHigh)) {
            ((RadioButton) view.findViewById(R.id.btn_default)).setChecked(false);
            ((RadioButton) view.findViewById(R.id.btn_sale_num)).setChecked(false);
            ((RadioButton) view.findViewById(R.id.btn_price_low_to_high)).setChecked(true);
            ((RadioButton) view.findViewById(R.id.btn_price_low_to_high)).setTypeface(null, Typeface.BOLD);
            ((RadioButton) view.findViewById(R.id.btn_price_high_to_low)).setChecked(false);
        } else if (currentLabel.equals(textPriceHighToLow)) {
            ((RadioButton) view.findViewById(R.id.btn_default)).setChecked(false);
            ((RadioButton) view.findViewById(R.id.btn_sale_num)).setChecked(false);
            ((RadioButton) view.findViewById(R.id.btn_price_low_to_high)).setChecked(false);
            ((RadioButton) view.findViewById(R.id.btn_price_high_to_low)).setChecked(true);
            ((RadioButton) view.findViewById(R.id.btn_price_high_to_low)).setTypeface(null, Typeface.BOLD);
        } else {
            ((RadioButton) view.findViewById(R.id.btn_default)).setChecked(false);
            ((RadioButton) view.findViewById(R.id.btn_sale_num)).setChecked(true);
            ((RadioButton) view.findViewById(R.id.btn_sale_num)).setTypeface(null, Typeface.BOLD);
            ((RadioButton) view.findViewById(R.id.btn_price_low_to_high)).setChecked(false);
            ((RadioButton) view.findViewById(R.id.btn_price_high_to_low)).setChecked(false);
        }

        addView(view);
        RadioGroup mRadioGroup = findViewById(R.id.radioGroup);
        mRadioGroup.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            switch (checkedId) {
                case R.id.btn_default:
                    callback.callback(false, textDefault, null, 0);
                    currentTab = "clear";
                    clear();
                    break;
                case R.id.btn_sale_num:
                    callback.callback(false, textSale, FieldType.SALE_NUM, SortType.DEC);
                    currentTab = "clear";
                    clear();
                    break;
                case R.id.btn_price_low_to_high:
                    callback.callback(false, textPriceLowToHigh, FieldType.PRICE, SortType.ASC);
                    currentTab = "clear";
                    clear();
                    break;
                case R.id.btn_price_high_to_low:
                    callback.callback(false, textPriceHighToLow, FieldType.PRICE, SortType.DEC);
                    currentTab = "clear";
                    clear();
                    break;
            }
        });
        findViewById(R.id.gray_cover).setOnClickListener(v -> {
            callback.callback(true, null, null, 0);
            currentTab = "clear";
            clear();
        });
    }

    @Deprecated
    public void showImproveDeliverView(List<FilterEntity.DeliveryDTO> deliverList, FilterDeliverCallback callback) {
        clear();
        if (currentTab.equals("showImproveDeliverView")) {
            currentTab = "clear";
            return;
        }
        currentTab = "showImproveDeliverView";
        View view = LayoutInflater.from(getContext()).inflate(R.layout.popup_improve_deliver, null);
        addView(view);

        // TODO 赶时间，做法很挫....
        RadioGroup mRadioGroup = findViewById(R.id.radioGroup);
        RadioButton[] buttons = new RadioButton[6];
        buttons[0] = findViewById(R.id.btn_item0);
        buttons[1] = findViewById(R.id.btn_item1);
        buttons[2] = findViewById(R.id.btn_item2);
        buttons[3] = findViewById(R.id.btn_item3);
        buttons[4] = findViewById(R.id.btn_item4);
        buttons[5] = findViewById(R.id.btn_item5);
        for (int i = 0; i < deliverList.size() && i < 6; i++) {
            FilterEntity.DeliveryDTO deliveryDTO = deliverList.get(i);
            buttons[i].setText(deliveryDTO.deliveryName);
            buttons[i].setVisibility(VISIBLE);
            buttons[i].setChecked(deliveryDTO.isSelected);
            if (deliveryDTO.isSelected) {
                buttons[i].setTypeface(null, Typeface.BOLD);
            } else {
                buttons[i].setTypeface(null, Typeface.NORMAL);
            }
        }
        mRadioGroup.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            String deliveryName;
            int deliverCode;
            switch (checkedId) {
                case R.id.btn_item0:
                    deliveryName = deliverList.get(0).deliveryName;
                    deliverCode = deliverList.get(0).deliveryCode;
                    break;
                case R.id.btn_item1:
                    deliveryName = deliverList.get(1).deliveryName;
                    deliverCode = deliverList.get(1).deliveryCode;
                    break;
                case R.id.btn_item2:
                    deliveryName = deliverList.get(2).deliveryName;
                    deliverCode = deliverList.get(2).deliveryCode;
                    break;
                case R.id.btn_item3:
                    deliveryName = deliverList.get(3).deliveryName;
                    deliverCode = deliverList.get(3).deliveryCode;
                    break;
                case R.id.btn_item4:
                    deliveryName = deliverList.get(4).deliveryName;
                    deliverCode = deliverList.get(4).deliveryCode;
                    break;
                case R.id.btn_item5:
                    deliveryName = deliverList.get(5).deliveryName;
                    deliverCode = deliverList.get(5).deliveryCode;
                    break;
                default:
                    deliveryName = deliverList.get(0).deliveryName;
                    deliverCode = deliverList.get(0).deliveryCode;
            }
            callback.callback(deliveryName, deliverCode);
            currentTab = "clear";
            clear();
        });
        findViewById(R.id.gray_cover).setOnClickListener(v -> clear());
    }

    private boolean inputError(EditText min, EditText max) {
        String lowStr = min.getText().toString().trim();
        String highStr = max.getText().toString().trim();
        if (lowStr.isEmpty() && highStr.isEmpty()) {
            return true;
        }
        return false;
    }

    private String getPriceRange(EditText min, EditText max) {
        float low = 0;
        float high = 0;
        String lowStr = min.getText().toString().replace("￥", "").trim();
        String highStr = max.getText().toString().replace("￥", "").trim();
        if (!TextUtils.isEmpty(lowStr)) {
            low = Float.parseFloat(lowStr);
        }
        if (!TextUtils.isEmpty(highStr)) {
            high = Float.parseFloat(highStr);
        }
        if (high == 0) {
            return String.format("%f", low) + ",";
        } else {
            return String.format("%f", low) + "," + String.format("%f", high);
        }
    }

    private void resumePriceRange(String priceRange, EditText min, EditText max) {
        if (priceRange == null || !priceRange.contains(",") || priceRange.contains("E")) {
            min.setText("");
            max.setText("");
        } else {
            String[] values = priceRange.split(",");
            if (priceRange.startsWith(",")) {
                min.setText("");

                float maxValue = Float.parseFloat(values[1]);
                max.setText(maxValue == 0 ? "" : toString(maxValue));
            } else if (priceRange.endsWith(",")) {
                float minValue = Float.parseFloat(values[0]);
                min.setText(minValue == 0 ? "" : toString(minValue));

                max.setText("");
            } else {
                float minValue = Float.parseFloat(values[0]);
                min.setText(minValue == 0 ? "" : toString(minValue));

                float maxValue = Float.parseFloat(values[1]);
                max.setText(maxValue == 0 ? "" : toString(maxValue));
            }
        }
    }

    public static String toString(float f) {
        String string = String.format("%f", f);
        return cutFloatEnd(string);
    }

    public static String cutFloatEnd(String floatString) {
        if (!floatString.contains(".")) {
            return floatString;
        }
        if (floatString.endsWith("0")) {
            return cutFloatEnd(floatString.substring(0, floatString.length() - 1));
        } else if (floatString.endsWith(".")) {
            return floatString.substring(0, floatString.length() - 1);
        } else {
            return floatString;
        }
    }

    public interface FilterDeliverCallback {
        void callback(String name, int deliverCode);
    }

    public interface FilterSortCallback {
        void callback(boolean closeClick, String name, String fieldType, int sortType);
    }

    public interface FilterPriceCallback {
        void callback(boolean closeClick, String name, String priceRange);
    }

    public interface FilterSortAndPriceCallback {
        void callback(boolean closeClick, String fieldType, int sortType, String priceRange);
    }

}
