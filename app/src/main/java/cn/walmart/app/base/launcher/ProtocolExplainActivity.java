package cn.walmart.app.base.launcher;

import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.gyf.immersionbar.ImmersionBar;

import cn.walmart.app.databinding.ActivityProtocolExplainBinding;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;

/**
 * @author j0d0pdy
 */
public class ProtocolExplainActivity extends AppCompatActivity {
    private ActivityProtocolExplainBinding mViewBinding;

    boolean isFirst=true;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mViewBinding = ActivityProtocolExplainBinding.inflate(LayoutInflater.from(this));
        setContentView(mViewBinding.getRoot());

        mViewBinding.goShoppingBtn.setOnClickListener(v -> finish());

        ImmersionBar.with(this).init();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BuriedPointUtil.getInstance().addPageViewPoint(isFirst,getPath(),null);
    }

    @Override
    protected void onPause() {
        super.onPause();
        isFirst=false;
        BuriedPointUtil.getInstance().addPageLeavePoint(getPath(),null);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        mViewBinding = null;
    }

    private Path getPath(){
        Path path=new Path();
        path.pageUrl = getClass().getName(); // 页面路径
        path.path = BuriedPointConstantPath.refuseAgreementDesc; // 页面主路径
        path.pageName = "拒绝用户协议授权说明页"; // 页面名称
        return path;

    }
}
