package cn.walmart.app.wemutil;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewTreeObserver;

public class KeyboardListener {

    private View rootView;

    public KeyboardListener(View rootView) {
        this.rootView = rootView;
        setupKeyboardListener();
    }

    public interface OnKeyboardListener{
         void onKeyboardShown() ;

         void onKeyboardHidden();
    }

    private OnKeyboardListener onKeyboardListener;

    public void setOnKeyboardListener(OnKeyboardListener onKeyboardListener) {
        this.onKeyboardListener = onKeyboardListener;
    }
    private boolean isClose=false;
    private void setupKeyboardListener() {
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                rootView.getWindowVisibleDisplayFrame(r);
                int heightDiff = rootView.getRootView().getHeight() - (r.bottom - r.top);
                
                if (heightDiff > 200) {// 软键盘弹出
                    onKeyboardShown();
                    isClose=false;
                } else { // 软键盘收起
                    if(isClose){
                        return;
                    }
                    isClose=true;
                    onKeyboardHidden();
                }
            }
        });
    }

    private void onKeyboardShown() {
       if(onKeyboardListener!=null){
           onKeyboardListener.onKeyboardShown();
       }
    }

    private void onKeyboardHidden() {
        if(onKeyboardListener!=null){
            onKeyboardListener.onKeyboardHidden();
        }
    }

    public void release(){
        onKeyboardListener=null;
    }
}