package cn.walmart.app.wemwidget.dialog;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;

public abstract class NewBaseBottomDialog extends NewBaseDialog{
    public NewBaseBottomDialog(@NonNull Context context) {
        super(context);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Window window = getWindow();
        if (window != null) {
            // The status bar should always be transparent because of the window animation.
            window.setStatusBarColor(0);

            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
                // It can be transparent for API 23 and above because we will handle switching the status
                // bar icons to light or dark as appropriate. For API 21 and API 22 we just set the
                // translucent status bar.
                window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            }

            int edgeToEdgeFlags =
                    View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
            window.getDecorView().setSystemUiVisibility(edgeToEdgeFlags);
        }
        super.onCreate(savedInstanceState);
    }
}
