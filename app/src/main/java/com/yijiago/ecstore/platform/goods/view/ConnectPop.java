package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.messagecenter.activity.CustomerServiceActivity;
import com.yijiago.ecstore.platform.goods.adapter.ConnectAdapter;
import com.yijiago.ecstore.platform.goods.bean.ConnectBean;
import com.yijiago.ecstore.utils.AppUtil;

import java.util.List;

import razerdp.basepopup.BasePopupWindow;

public class ConnectPop extends BasePopupWindow {
    private BaseFragment fragment;
    private RecyclerView recyclerView;
    private ConnectAdapter adapter;
    private RelativeLayout rl_root;
    private TextView tv_cancel;

    public ConnectPop(BaseFragment fragment) {
        this(fragment.getContext(), fragment);
    }

    public ConnectPop(Context context, BaseFragment fragment) {
        super(context);
        this.fragment = fragment;
    }

    @Override
    public View onCreateContentView() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.connect_pop, null);

        rl_root = view.findViewById(R.id.rl_root);
        tv_cancel = view.findViewById(R.id.tv_cancel);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ConnectAdapter(null, fragment);
        recyclerView.setAdapter(adapter);
        rl_root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        tv_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
//        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
//            @Override
//            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
//                Object item = baseQuickAdapter.getItem(i);
//                if (item instanceof )
//                if (!TextUtils.isEmpty(item.phone)){
//                    AlertController controller = AlertController.buildAlert(helper.itemView.getContext(), "是否拨打 400-628-0792" , "取消", "拨打");
//                    controller.setOnItemClickListener(new AlertController.OnItemClickListener() {
//                        @Override
//                        public void onItemClick(AlertController controller, int index) {
//                            AppUtil.makePhoneCall(mContext, "400-628-0792", false);
//                        }
//                    });
//                    controller.show();
//                }else {
//                }
//            }
//        });
        return view;
    }

    public void setData(List<ConnectBean> list) {
        adapter.setFragment(fragment);
//        adapter.setNewData(list);
        adapter.setNewData(list);
    }

}
