package cn.walmart.app.wemusercenter.usercenter.adapters;

import android.content.Context;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.wemusercenter.usercenter.bean.JiuLongInterestsBean;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * Description: jiu long预约adapter
 */
public class JiuLongInterestsListAdapter extends BaseQuickAdapter<JiuLongInterestsBean.Data, BaseViewHolderExt> {
    private final Context mContext;
    private boolean isVip;

    public JiuLongInterestsListAdapter(Context context, ArrayList<JiuLongInterestsBean.Data> data) {
        super(R.layout.jiu_long_interests_list_item, data);
        this.mContext = context;
    }

    public void setVip(boolean isVip) {
        this.isVip = isVip;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, JiuLongInterestsBean.Data item) {
        LinearLayout ly_call_phone = helper.getView(R.id.ly_call_phone);
        ly_call_phone.setSelected(isVip);
        ly_call_phone.setEnabled(isVip);
        helper.loadImage(R.id.iv_icon, mContext, item.getImgUrl())
                .setText(R.id.tv_name, item.getName())
                .setText(R.id.tv_desc, item.getDescr().replaceAll("。", "。\n"))
                .addOnClickListener(R.id.ly_call_phone);
    }
}
