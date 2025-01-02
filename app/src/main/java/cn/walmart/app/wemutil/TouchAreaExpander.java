package cn.walmart.app.wemutil;

import android.annotation.SuppressLint;
import android.graphics.Rect;
import android.view.MotionEvent;
import android.view.TouchDelegate;
import android.view.View;
import android.view.ViewGroup;

import androidx.coordinatorlayout.widget.ViewGroupUtils;

import java.util.HashMap;
import java.util.Map;

public class TouchAreaExpander {

    /**
     * 扩大 View 的触摸区域。
     *
     * @param view 需要扩大触摸区域的 View。
     * @param dx   扩大的像素值，正数表示扩大，负数表示缩小。
     * @param dy   扩大的像素值，正数表示扩大，负数表示缩小。
     */
    @SuppressLint("RestrictedApi")
    public static void expandTouchArea(View view, int dx, int dy) {
        ViewGroup parentView = (ViewGroup) view.getParent();
        if (parentView == null) return;

        if (parentView.getTouchDelegate() == null) {
            parentView.setTouchDelegate(new MultiTouchDelegate(null, view));
        }

        view.post(() -> {
            Rect rect = new Rect();
            ViewGroupUtils.getDescendantRect(parentView, view, rect);
            rect.inset(-dx, -dy);
            ((MultiTouchDelegate) parentView.getTouchDelegate()).delegateViewMap.put(view, rect);
        });
    }

    private static class MultiTouchDelegate extends TouchDelegate {

        private final Map<View, Rect> delegateViewMap = new HashMap<>();
        private View delegateView;

        public MultiTouchDelegate(Rect bound, View delegateView) {
            super(bound, delegateView);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int x = (int) event.getX();
            int y = (int) event.getY();
            boolean handled = false;

            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    delegateView = findDelegateViewUnder(x, y);
                    break;
                case MotionEvent.ACTION_CANCEL:
                    delegateView = null;
                    break;
            }
            if (delegateView != null) {
                event.setLocation(delegateView.getWidth() / 2f, delegateView.getHeight() / 2f);
                handled = delegateView.dispatchTouchEvent(event);
            }
            return handled;
        }

        private View findDelegateViewUnder(int x, int y) {
            for (Map.Entry<View, Rect> entry : delegateViewMap.entrySet()) {
                if (entry.getValue().contains(x, y)) {
                    return entry.getKey();
                }
            }
            return null;
        }
    }

}