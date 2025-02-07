package cn.walmart.app.wemother.search.widget;

import android.content.Context;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.KeyboardUtils;

import java.sql.Array;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import cn.walmart.app.R;
import cn.walmart.app.wemcategory.data.FieldType;
import cn.walmart.app.wemcategory.adapter.FilterDeliverAdapter;
import cn.walmart.app.wemcategory.model.FilterEntity;
import cn.walmart.app.wemcategory.data.SortType;
import cn.walmart.app.wemother.improveorder.PriceFilterAdapter;

public class FilterView extends LinearLayout {

    public static final String FROM_CATEGORY = "FROM_CATEGORY";
    public static final String FROM_SEARCH = "FROM_SEARCH";
    public static final String FROM_IMPROVE = "FROM_IMPROVE";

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

    private String adapterName;
    private String adapterPriceRange;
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
                if (deliveryDTO.isSelected) {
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

    public void showImprovePriceView(String from, String priceRange, FilterPriceCallback callback) {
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
        switch (from) {
            case FROM_CATEGORY:
                adapter.setTextSizeSP(13);
                break;
            case FROM_SEARCH:
            case FROM_IMPROVE:
                adapter.setTextSizeSP(14);
                break;
        }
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

//        LinearLayout etLowLayout = findViewById(R.id.et_low_layout);
        EditText etLow = findViewById(R.id.et_low);
//        LinearLayout etHighLayout = findViewById(R.id.et_high_layout);
        EditText etHigh = findViewById(R.id.et_high);

        adapter.setOnItemClickListener((baseQuickAdapter, v, position) -> {
            for (int i = 0; i < adapter.getData().size(); i++) {
                adapter.getData().get(i).isSelected = i == position;
                adapter.notifyItemChanged(i);
            }
            PriceFilterAdapter.PriceRangeChoice priceRangeChoice = adapter.getItem(position);
            adapterName = priceRangeChoice.name;
            adapterPriceRange = priceRangeChoice.priceRange;
//            callback.callback(false, priceRangeChoice.name, priceRangeChoice.priceRange);

            etLow.setText("");
            etHigh.setText("");
            etLow.clearFocus();
            etHigh.clearFocus();
            currentTab = "clear";
//            clear();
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
                }
            }
        });

        if (!isMatched) {
            resumePriceRange(priceRange, etLow, etHigh);
        }

        TextView btnDone = findViewById(R.id.btn_done);
        btnDone.setOnClickListener(v -> {
            if (inputError(etLow, etHigh)) {
                callback.callback(false, adapterName, adapterPriceRange);
            } else {
                callback.callback(false, "自定义区间", getPriceRange(etLow, etHigh));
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
            KeyboardUtils.hideSoftInput(view);
            currentTab = "clear";
            clear();
        });
    }

    public void showImproveSortView(String from, boolean showDefaultChoice, String currentLabel, FilterSortCallback callback) {
        clear();
        if (currentTab.equals("showImproveSortView")) {
            currentTab = "clear";
            callback.callback(true, "", "", 0);
            return;
        }
        currentTab = "showImproveSortView";
        View view = LayoutInflater.from(getContext()).inflate(R.layout.popup_improve_sort, null);
        addView(view);

        // TODO 垃圾做法，有时间再改
        String textDefault = getContext().getString(R.string.sort_default);
        String textSale = getContext().getString(R.string.sale_num_from_high_to_low);
        String textPriceHighToLow = getContext().getString(R.string.price_from_high_to_low);
        String textPriceLowToHigh = getContext().getString(R.string.price_from_low_to_high);
        if (!showDefaultChoice) {
            findViewById(R.id.sort_default_layout).setVisibility(GONE);
        }
        TextView sort_default = findViewById(R.id.sort_default);// 综合排序
        TextView sort_sale_num = findViewById(R.id.sort_sale_num);//销量
        TextView sort_price_high_to_low = findViewById(R.id.sort_price_high_to_low);//价格从高到低
        TextView sort_price_low_to_high = findViewById(R.id.sort_price_low_to_high);//价格从低到高

        for (TextView textView : new TextView[]{sort_default, sort_sale_num, sort_price_high_to_low, sort_price_low_to_high}) {
            textView.getPaint().setFakeBoldText(textView.getText().toString().equals(currentLabel));
        }

        float density = getResources().getDisplayMetrics().density;
        int padding = 0;
        switch (from) {
            case FROM_CATEGORY:
                padding = (int) (10 * density);
                sort_default.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                sort_sale_num.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                sort_price_low_to_high.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                sort_price_high_to_low.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                break;
            case FROM_SEARCH:
            case FROM_IMPROVE:
                padding = (int) (12 * density);
                sort_default.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                sort_sale_num.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                sort_price_low_to_high.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                sort_price_high_to_low.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                break;
        }
        sort_default.setPadding(0, padding, 0, padding);
        sort_sale_num.setPadding(0, padding, 0, padding);
        sort_price_low_to_high.setPadding(0, padding, 0, padding);
        sort_price_high_to_low.setPadding(0, padding, 0, padding);

        ((ImageView) findViewById(R.id.sort_default_icon)).setImageResource(R.drawable.icon_filter_unchecked);
        ((ImageView) findViewById(R.id.sort_sale_num_icon)).setImageResource(R.drawable.icon_filter_unchecked);
        ((ImageView) findViewById(R.id.sort_price_high_to_low_icon)).setImageResource(R.drawable.icon_filter_unchecked);
        ((ImageView) findViewById(R.id.sort_price_low_to_high_icon)).setImageResource(R.drawable.icon_filter_unchecked);

        int selectedIndex = 0;
        if (currentLabel == null || currentLabel.equals(textDefault)) {
            if (showDefaultChoice) {
                selectedIndex = 0;
                ((ImageView) findViewById(R.id.sort_default_icon)).setImageResource(R.drawable.icon_filter_checked);
            } else {
                selectedIndex = 1;
                ((ImageView) findViewById(R.id.sort_sale_num_icon)).setImageResource(R.drawable.icon_filter_checked);
            }
        } else if (currentLabel.equals(textSale)) {
            selectedIndex = 1;
            ((ImageView) findViewById(R.id.sort_sale_num_icon)).setImageResource(R.drawable.icon_filter_checked);
        } else if (currentLabel.equals(textPriceLowToHigh)) {
            selectedIndex = 2;
            ((ImageView) findViewById(R.id.sort_price_low_to_high_icon)).setImageResource(R.drawable.icon_filter_checked);
        } else if (currentLabel.equals(textPriceHighToLow)) {
            selectedIndex = 3;
            ((ImageView) findViewById(R.id.sort_price_high_to_low_icon)).setImageResource(R.drawable.icon_filter_checked);
        } else {
            if (showDefaultChoice) {
                selectedIndex = 0;
                ((ImageView) findViewById(R.id.sort_default_icon)).setImageResource(R.drawable.icon_filter_checked);
            } else {
                selectedIndex = 1;
                ((ImageView) findViewById(R.id.sort_sale_num_icon)).setImageResource(R.drawable.icon_filter_checked);
            }
        }

        findViewById(R.id.sort_default_layout).setOnClickListener(v -> {
            callback.callback(false, textDefault, null, 0);
            currentTab = "clear";
            clear();
        });
        findViewById(R.id.sort_sale_num_layout).setOnClickListener(v -> {
            callback.callback(false, textSale, FieldType.SALE_NUM, SortType.DEC);
            currentTab = "clear";
            clear();
        });
        findViewById(R.id.sort_price_high_to_low_layout).setOnClickListener(v -> {
            callback.callback(false, textPriceHighToLow, FieldType.PRICE, SortType.DEC);
            currentTab = "clear";
            clear();
        });
        findViewById(R.id.sort_price_low_to_high_layout).setOnClickListener(v -> {
            callback.callback(false, textPriceLowToHigh, FieldType.PRICE, SortType.ASC);
            currentTab = "clear";
            clear();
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
        return lowStr.isEmpty() && highStr.isEmpty();
    }

    private String getPriceRange(EditText min, EditText max) {
        String lowStr = min.getText().toString().replace("￥", "").trim();
        String highStr = max.getText().toString().replace("￥", "").trim();
        if (TextUtils.isEmpty(lowStr)) {
            if (TextUtils.isEmpty(highStr)) {
                return "0,";
            } else {
                return "0," + highStr;
            }
        } else {
            if (TextUtils.isEmpty(highStr)) {
                return lowStr + ",";
            } else {
                return lowStr + "," + highStr;
            }
        }
    }

    private void resumePriceRange(String priceRange, EditText min, EditText max) {
        if (priceRange == null || !priceRange.contains(",")) {
            min.setText("");
            max.setText("");
        } else {
            String[] values = priceRange.split(",");
            if (priceRange.startsWith(",")) {
                min.setText("");
                max.setText(values[1]);
            } else if (priceRange.endsWith(",")) {
                if (values[0].equals("0")) {
                    max.setText("");
                } else {
                    min.setText(values[0]);
                }
                max.setText("");
            } else {
                if (values[0].equals("0")) {
                    max.setText("");
                } else {
                    min.setText(values[0]);
                }
                max.setText(values[1]);
            }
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
