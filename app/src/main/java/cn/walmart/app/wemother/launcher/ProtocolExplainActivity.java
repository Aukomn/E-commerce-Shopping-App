package cn.walmart.app.wemother.launcher;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.databinding.ActivityProtocolExplainBinding;

/**
 * @author j0d0pdy
 */
public class ProtocolExplainActivity extends AppCompatActivity {
    private ActivityProtocolExplainBinding mViewBinding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityProtocolExplainBinding.inflate(LayoutInflater.from(this));
        setContentView(mViewBinding.getRoot());

        mViewBinding.goShoppingBtn.setOnClickListener(v -> finish());

        ImmersionBar.with(this).init();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        mViewBinding = null;
    }
}
