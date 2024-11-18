package com.yijiago.ecstore.popup;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.CouponBean;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;

import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;
import razerdp.basepopup.BasePopupWindow;

/**
 * 全球购参数
 */
public class ParameterPop extends BasePopupWindow implements View.OnClickListener {

    GoodsDetailBean bean;

    public ParameterPop(SupportFragment fragment, GoodsDetailBean bean) {
        super(fragment);
        this.bean = bean;
        initView();
    }
    @SuppressLint("WrongViewCast")
    private void initView() {
        findViewById(R.id.space).setOnClickListener(this);
        findViewById(R.id.tv_close).setOnClickListener(this);
        TextView tv_changuo = findViewById(R.id.tv_changuo);
        TextView tv_fahuodi = findViewById(R.id.tv_fahuodi);
        TextView tv_baozhiqi = findViewById(R.id.tv_baozhiqi);
        TextView tv_pinpai = findViewById(R.id.tv_pinpai);
        LinearLayout rl_changuo = findViewById(R.id.rl_changuo);
        LinearLayout rl_fahuodi = findViewById(R.id.rl_fahuodi);
        LinearLayout rl_baozhiqi = findViewById(R.id.rl_baozhiqi);
        LinearLayout rl_pinpai = findViewById(R.id.rl_pinpai);
        tv_changuo.setText(bean.country);
        rl_changuo.setVisibility(TextUtils.isEmpty(bean.country) ? GONE : VISIBLE);
        tv_fahuodi.setText(bean.warehouseName);
        rl_fahuodi.setVisibility(TextUtils.isEmpty(bean.warehouseName) ? GONE : VISIBLE);
        tv_baozhiqi.setText(bean.expiration + "天");
        rl_baozhiqi.setVisibility(TextUtils.isEmpty(bean.expiration) ? GONE : VISIBLE);
        tv_pinpai.setText("品牌：" + bean.branchName);
        rl_pinpai.setVisibility(TextUtils.isEmpty(bean.branchName) ? GONE : VISIBLE);
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.parameter_pop);
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.space:
            case R.id.tv_close:
                dismiss();
                break;
        }
    }

}
