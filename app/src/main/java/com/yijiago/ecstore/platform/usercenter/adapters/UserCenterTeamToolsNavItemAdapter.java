package com.yijiago.ecstore.platform.usercenter.adapters;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.usercenter.model.ServiceNavItem;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 适配器 -
 */
public class UserCenterTeamToolsNavItemAdapter extends BaseQuickAdapter<ServiceNavItem, BaseViewHolderExt> {

    public UserCenterTeamToolsNavItemAdapter(@Nullable List<ServiceNavItem> data) {
        super(R.layout.fragment_user_center_team_tools_nav_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ServiceNavItem item) {
        helper.setImageResource(R.id.image, item.getSrc())
                .setText(R.id.title, item.getTitle())
                .addOnClickListener(R.id.ly_item);
    }
}
