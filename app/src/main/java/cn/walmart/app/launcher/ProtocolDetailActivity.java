package cn.walmart.app.launcher;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.R;
import cn.walmart.app.databinding.ActivityProtocolDetailBinding;
import cn.walmart.app.launcher.bean.EntryTerm;

/**
 * @author j0d0pdy
 */
public class ProtocolDetailActivity extends AppCompatActivity {
    private ActivityProtocolDetailBinding mViewBinding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mViewBinding = ActivityProtocolDetailBinding.inflate(LayoutInflater.from(this));
        setContentView(mViewBinding.getRoot());

        setView();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mViewBinding = null;
    }

    private void setView() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            //5.0 全透明实现
            //getWindow.setStatusBarColor(Color.TRANSPARENT)
            Window window = getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            //4.4 全透明状态栏
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);//黑色

        EntryTerm detail = getIntent().getParcelableExtra("detail");

        mViewBinding.titleTv.setText(detail.getTitle());
        mViewBinding.detailWb.loadData(detail.getContent(),
                "text/html; charset=utf-8", "UTF-8");
        mViewBinding.backIv.setOnClickListener(v -> finish());
    }
}
