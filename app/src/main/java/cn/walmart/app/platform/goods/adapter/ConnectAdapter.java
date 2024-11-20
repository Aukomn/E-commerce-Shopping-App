package cn.walmart.app.platform.goods.adapter;

import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.messagecenter.activity.CustomerServiceActivity;
import cn.walmart.app.platform.goods.bean.ConnectBean;
import cn.walmart.app.utils.AppUtil;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

public class ConnectAdapter extends BaseQuickAdapter<ConnectBean, BaseViewHolderExt> {

    private BaseFragment fragment;

    public ConnectAdapter setFragment(BaseFragment fragment) {
        this.fragment = fragment;
        return this;
    }

    public ConnectAdapter(@Nullable List<ConnectBean> data, BaseFragment fragment) {
        super(R.layout.fragment_connect_item, data);
        this.fragment = fragment;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ConnectBean item) {
        if (!TextUtils.isEmpty(item.phone)) {
            helper.setTextColorRes(R.id.tv_item, R.color.color_1f69ff);
            helper.setText(R.id.tv_item, item.phone);
        } else {
            helper.setText(R.id.tv_item, "联系客服");
            helper.setTextColorRes(R.id.tv_item, R.color.color_333333);
        }
//        helper.setTextColor(R.id.tv_item,!TextUtils.isEmpty(item.phone) ? Color.parseColor("") : "联系客服");
        helper.setOnClickListener(R.id.tv_item, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!TextUtils.isEmpty(item.phone)) {
//                    AlertController controller = AlertController.buildAlert(helper.itemView.getContext(), "是否拨打 " + item.phone, "取消", "拨打");
//                    controller.setOnItemClickListener(new AlertController.OnItemClickListener() {
//                        @Override
//                        public void onItemClick(AlertController controller, int index) {
                            AppUtil.makeCallPhoneDial(mContext, item.phone);
//                        }
//                    });
//                    controller.show();
                } else {
                    if (fragment != null) {
                        fragment.startActivity(CustomerServiceActivity.newInstance(fragment.getActivity()));
                    }
                }
            }
        });
    }

}