package cn.walmart.app.wemcategory.view;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import com.blankj.utilcode.util.KeyboardUtils;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import cn.walmart.app.R;
import cn.walmart.app.wemcategory.adapter.FilterAdapter;
import cn.walmart.app.wemcategory.model.FilterEntity;
import cn.walmart.app.wemcategory.data.SortType;
import cn.walmart.app.wemcategory.adapter.ThreeCategoryPopupAdapter;
import cn.walmart.app.databinding.PopupAllPrimaryCategoryBinding;
import cn.walmart.app.databinding.PopupFilterBinding;
import cn.walmart.app.databinding.PopupPriceSortBinding;
import cn.walmart.app.wemcategory.adapter.PrimaryCategoryAdapter;
import cn.walmart.app.wemcategory.model.CategoryEntity;
import cn.walmart.app.wemcategory.model.SecondaryCategoryEntity;


public class CategoryPopup {

    public static void showAllPrimaryCategory(Context context, View view, List<CategoryEntity.CategoryList> data, PrimaryCategoryCallback callback) {
        PopupAllPrimaryCategoryBinding binding = PopupAllPrimaryCategoryBinding.inflate(LayoutInflater.from(context));
        PopupWindow popupWindow = new PopupWindow();
        popupWindow.setContentView(binding.getRoot());
        popupWindow.setWidth(ViewGroup.LayoutParams.MATCH_PARENT);
        popupWindow.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        popupWindow.setOutsideTouchable(true);
        popupWindow.showAsDropDown(view);
        binding.btnPackUp.setOnClickListener(v -> popupWindow.dismiss());
        PrimaryCategoryAdapter adapter = new PrimaryCategoryAdapter(R.layout.item_primary_category_popup);
        binding.recyclerView.setLayoutManager(new GridLayoutManager(context, 5));
        binding.recyclerView.setItemAnimator(null);
        binding.recyclerView.setAdapter(adapter);
        adapter.setNewData(data);
        adapter.setOnItemClickListener((baseQuickAdapter, v, i) -> {
            for (int index = 0; index < adapter.getData().size(); index++) {
                adapter.getData().get(index).setChecked(index == i);
                adapter.notifyItemChanged(index);
            }
            callback.callback(adapter.getItem(i), i);
            popupWindow.dismiss();

        });

        binding.emptyArea.setOnClickListener(v -> popupWindow.dismiss());
    }

    public static void showAllThreeCategory(Context context, View view, List<SecondaryCategoryEntity> data, ThreeCategoryCallback callback) {
        PopupAllPrimaryCategoryBinding binding = PopupAllPrimaryCategoryBinding.inflate(LayoutInflater.from(context));
        PopupWindow popupWindow = new PopupWindow();
        popupWindow.setContentView(binding.getRoot());
        popupWindow.setOutsideTouchable(true);
        popupWindow.setWidth(view.getWidth());
        popupWindow.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        popupWindow.showAsDropDown(view);

        binding.contentCl.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_ffffff_bottom_r12));
        binding.btnPackUp.setOnClickListener(view1 -> popupWindow.dismiss());
        ThreeCategoryPopupAdapter adapter = new ThreeCategoryPopupAdapter();
//        FlexboxLayoutManager flexboxLayoutManager = new FlexboxLayoutManager(context);
//        flexboxLayoutManager.setFlexWrap(FlexWrap.WRAP);
//        flexboxLayoutManager.setFlexDirection(FlexDirection.ROW);
//        flexboxLayoutManager.setAlignItems(AlignItems.STRETCH);
//        flexboxLayoutManager.setJustifyContent(JustifyContent.FLEX_START);
        GridLayoutManager layoutManager = new GridLayoutManager(context,3);
        binding.recyclerView.setLayoutManager(layoutManager);
        binding.recyclerView.setItemAnimator(null);
        binding.recyclerView.setAdapter(adapter);
        adapter.setNewData(data);
        adapter.setOnItemClickListener((baseQuickAdapter, view1, i) -> {
            callback.callback(adapter.getItem(i), i);
            popupWindow.dismiss();
        });
        binding.emptyArea.setOnClickListener(v -> popupWindow.dismiss());
    }

    public static void showPriceSort(Context context, View view, PriceSortCallback callback) {
        PopupPriceSortBinding binding = PopupPriceSortBinding.inflate(LayoutInflater.from(context));
        PopupWindow popupWindow = new PopupWindow();
        popupWindow.setContentView(binding.getRoot());
        popupWindow.setOutsideTouchable(true);

        popupWindow.setWidth(view.getWidth());
        popupWindow.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        popupWindow.showAsDropDown(view);
        AtomicInteger type = new AtomicInteger(SortType.DEFAULT);
        binding.radioGroup.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            if (checkedId == R.id.btn_high_to_low) {
                type.set(SortType.DEC);
            } else if (checkedId == R.id.btn_low_to_high) {
                type.set(SortType.ASC);
            }
        });
        binding.etLow.setOnFocusChangeListener((view12, b) -> KeyboardUtils.showSoftInput(view12));
        binding.etHigh.setOnFocusChangeListener((view12, b) -> KeyboardUtils.showSoftInput(view12));
        binding.btnDone.setOnClickListener(view1 -> {
            float low = 0;
            float high = 0;
            String lowStr = binding.etLow.getText().toString().trim();
            String highStr = binding.etHigh.getText().toString().trim();
            if (!TextUtils.isEmpty(lowStr)) {
                low = Float.parseFloat(lowStr);
            }
            if (!TextUtils.isEmpty(highStr)) {
                high = Float.parseFloat(highStr);
            }
            if (callback != null) {
                callback.callback(type.get(), low, high);
            }
            popupWindow.dismiss();

        });
    }

    public static void showFilter(Context context, View view, List<FilterEntity.DeliveryDTO> data, FilterCallback callback) {
        PopupFilterBinding binding = PopupFilterBinding.inflate(LayoutInflater.from(context));
        PopupWindow popupWindow = new PopupWindow();
        popupWindow.setContentView(binding.getRoot());
        popupWindow.setOutsideTouchable(true);

        popupWindow.setWidth(view.getWidth());
        popupWindow.setHeight(ViewGroup.LayoutParams.WRAP_CONTENT);
        popupWindow.showAsDropDown(view);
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
            callback.callback(adapter.getItem(mPosition.get()), mPosition.get());
            popupWindow.dismiss();
        });

        binding.grayCover.setOnClickListener(v -> {
            popupWindow.dismiss();
        });

    }

    public interface PrimaryCategoryCallback {
        void callback(CategoryEntity.CategoryList object, int position);
    }

    public interface ThreeCategoryCallback {
        void callback(SecondaryCategoryEntity item, int position);
    }

    public interface PriceSortCallback {
        void callback(int type, float low, float high);
    }

    public interface ImproveSortCallback {
        void callback(String name, String fieldType, int sortType);
    }

    public interface ImprovePriceCallback {
        void callback(String name, String priceRange);
    }

    public interface ImproveDeliverCallback {
        void callback(String name, int deliverCode);
    }

    public interface FilterCallback {
        void callback(FilterEntity.DeliveryDTO item, int position);
    }
}
