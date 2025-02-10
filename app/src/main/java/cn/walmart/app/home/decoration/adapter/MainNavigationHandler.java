package cn.walmart.app.home.decoration.adapter;

import android.view.View;

import androidx.annotation.NonNull;

import com.chad.library.adapter4.BaseQuickAdapter;

import cn.walmart.app.R;
import cn.walmart.app.home.decoration.base.DecorationHandler;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;

public class MainNavigationHandler extends DecorationHandler<PlatformPageMultiItem> {

    public MainNavigationHandler(BaseQuickAdapter<PlatformPageMultiItem, ?> adapter) {
        super(adapter);
        adapter.addOnItemChildClickListener(R.id.tv_id,this);
        adapter.addOnItemChildClickListener(R.id.tv_main1,this);
        adapter.addOnItemChildClickListener(R.id.tv_invalid,this);
    }

    @Override
    public void onItemClick(@NonNull BaseQuickAdapter<PlatformPageMultiItem, ?> baseQuickAdapter, @NonNull View view, int position) {
        if(R.id.tv_id == view.getId()){

        }
        if(R.id.tv_main1 == view.getId()){
            PlatformPageMultiItem item = baseQuickAdapter.getItem(position);
        }
    }

}
