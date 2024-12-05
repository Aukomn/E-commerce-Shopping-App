package cn.walmart.app.detail.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import com.google.android.flexbox.FlexboxLayout;

public class LimitedFlexboxLayout extends FlexboxLayout {

    public LimitedFlexboxLayout(Context context) {
        super(context);
    }

    public LimitedFlexboxLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public LimitedFlexboxLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        int childCount = getChildCount();
        int totalWidth = 0;
        int maxWidth = MeasureSpec.getSize(widthMeasureSpec);

        for (int i = 0; i < childCount; i++) {
            View child = getChildAt(i);
            measureChild(child, widthMeasureSpec, heightMeasureSpec);
            totalWidth += child.getMeasuredWidth();

            if (totalWidth > maxWidth) {
                for (int j = i; j < childCount; j++) {
                    getChildAt(j).setVisibility(GONE);
                }
                break;
            }
        }
    }
}
