package cn.walmart.app.platform.search;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.BitmapDrawable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;

import androidx.annotation.NonNull;

import com.blankj.utilcode.util.KeyboardUtils;

import java.util.concurrent.atomic.AtomicInteger;

import cn.walmart.app.R;
import cn.walmart.app.category.CategoryPopup;
import cn.walmart.app.category.SortType;

public class PriceFilterDialog extends Dialog {

    public PriceFilterDialog(@NonNull Context context, CategoryPopup.PriceSortCallback callback) {
        super(context, android.R.style.Theme_Black_NoTitleBar);
        init(context);
        setContentView(R.layout.margin_top_dialog_layout);
        findViewById(R.id.dialog_topView).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        findViewById(R.id.dialog_gray_cover).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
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
            dismiss();
        });

    }

    private void init(Context context) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.MATCH_PARENT;
        getWindow().setAttributes(lp);
        getWindow().setBackgroundDrawable(new BitmapDrawable(context.getResources()));
        setCanceledOnTouchOutside(true);
        setCancelable(true);
    }

}
