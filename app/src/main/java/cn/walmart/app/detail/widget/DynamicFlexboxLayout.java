package cn.walmart.app.detail.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.flexbox.FlexLine;
import com.google.android.flexbox.FlexboxLayout;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;


public class DynamicFlexboxLayout extends FlexboxLayout {
    private View moreView;
    private boolean isOpen;
    private LinkedHashSet<View> childs = new LinkedHashSet<>();
    private int start = 0;

    public DynamicFlexboxLayout(Context context) {
        super(context);
    }

    public DynamicFlexboxLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public DynamicFlexboxLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);

        if (getMoreView() == null || isOpen) {
            return;
        }
        List<FlexLine> mFlexLines = getFlexLines();
        if (mFlexLines.size() > 2) {
            if (start == 0) {
                start = mFlexLines.get(0).getItemCount() + mFlexLines.get(1).getItemCount();
                View moreView = getMoreView();
                measureChild(moreView, widthMeasureSpec, heightMeasureSpec);

                int totalWidth = 0;
                while (totalWidth < moreView.getMeasuredWidth()) {
                    start -= 1;
                    View child = getChildAt(start);
                    measureChild(child, widthMeasureSpec, heightMeasureSpec);
                    totalWidth += child.getMeasuredWidth();
                }
            }
            close();
        }


    }

    @Override
    public void addView(View child, int index, ViewGroup.LayoutParams params) {
        super.addView(child, index, params);
        if (child != getMoreView()) {
            childs.add(child);
        }
    }

    public View getMoreView() {
        return moreView;
    }

    public void setMoreView(View moreView) {
        this.moreView = moreView;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void clickMore() {
        isOpen = !isOpen;
        if (isOpen) {
            open();
        } else {
            close();
        }
    }

    private void close() {
        if (getMoreView().getParent() == null) {
            removeViewsInLayout(start, getChildCount() - start);
            addView(getMoreView());
        } else {
            removeViews(start, getChildCount() - start - 1);
        }
    }

    private void open() {
        Iterator<View> iterator = childs.iterator();

        int n = start;
        for (int i = 0; i < n && iterator.hasNext(); i++) {
            iterator.next(); // 跳过前n个元素
        }
        while (iterator.hasNext()) {
            View child = iterator.next();
            ViewGroup parent = (ViewGroup) child.getParent();
            if (parent!=null){
                parent.removeView(child);
            }
            addView(child, getChildCount() - 1);
        }

    }

}
