package cn.walmart.app.wemwidget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.RelativeLayout;

import cn.walmart.app.databinding.ViewFlexBoxBinding;

public class FlexBoxItem extends RelativeLayout {
    private final ViewFlexBoxBinding binding = ViewFlexBoxBinding.inflate(LayoutInflater.from(getContext()));

    public FlexBoxItem(Context context) {
        super(context);
    }

    public FlexBoxItem(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public FlexBoxItem(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setText(String content) {
        binding.textView.setText(content);
    }
}
