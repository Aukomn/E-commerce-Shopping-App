package cn.walmart.app.launcher;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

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
        EntryTerm detail = getIntent().getParcelableExtra("detail");

        mViewBinding.titleTv.setText(detail.getTitle());
        mViewBinding.detailWb.loadData(detail.getContent(),
                "text/html; charset=utf-8", "UTF-8");
        mViewBinding.backIv.setOnClickListener(v -> finish());
    }
}
