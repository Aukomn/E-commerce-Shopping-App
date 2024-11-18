package com.yijiago.ecstore.platform.goods.view;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.webkit.WebView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.goods.bean.GoodsDetailBean;
import com.yijiago.ecstore.platform.goods.helper.GoodsDetailCallback;
import com.yijiago.ecstore.popup.GoodsShuiFeiPopup;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import me.yokeyword.fragmentation.SupportFragment;

public class GoodsGlobalInfoView extends  IGoodItemView{

    GoodsDetailBean data = new GoodsDetailBean(GoodsDetailBean.TYPE_GOODS_DETAIL);
    private BaseViewHolderExt holder;
    private  SupportFragment fragment;
    private GoodsDetailCallback callback;

    private TextView tv_shuifei;
    private TextView tv_changuo;
    private TextView tv_fahuodi;
    private TextView tv_baozhiqi;
    private TextView tv_canshu;
    private RelativeLayout rl_cansh;
    private RelativeLayout rl_changuo;
    private View view_changuo;
    private RelativeLayout rl_fahuodi;
    private RelativeLayout rl_baozhiqi;
    private View view_fahuodi;
    private View view_baozhiqi;
    private GoodsShuiFeiPopup shuiFeiPopup;

    public GoodsGlobalInfoView(Context context, SupportFragment fragment, GoodsDetailCallback callback) {
        super(context);
        this.fragment = fragment;
        this.callback = callback;
        init(context);
    }

    public GoodsGlobalInfoView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public GoodsGlobalInfoView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        View view = LayoutInflater.from(context).inflate(R.layout.goods_global_info_view,null);
        tv_canshu = view.findViewById(R.id.tv_canshu);
        tv_fahuodi = view.findViewById(R.id.tv_fahuodi);
        tv_baozhiqi = view.findViewById(R.id.tv_baozhiqi);
        tv_changuo = view.findViewById(R.id.tv_changuo);
        tv_shuifei = view.findViewById(R.id.tv_shuifei);
        rl_cansh = view.findViewById(R.id.rl_cansh);
        view_fahuodi = view.findViewById(R.id.view_fahuodi);
        view_baozhiqi = view.findViewById(R.id.view_baozhiqi);
        rl_fahuodi = view.findViewById(R.id.rl_fahuodi);
        rl_baozhiqi = view.findViewById(R.id.rl_baozhiqi);
        view_changuo = view.findViewById(R.id.view_changuo);
        rl_changuo = view.findViewById(R.id.rl_changuo);
        tv_shuifei.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (shuiFeiPopup == null) {
                    shuiFeiPopup = new GoodsShuiFeiPopup(context);
                }
                shuiFeiPopup.showPopupWindow();
            }
        });
        holder = new BaseViewHolderExt(view);
        addView(view);
    }

    @Override
    public GoodsDetailBean getData() {
        return data;
    }

    @Override
    public void setData(GoodsDetailBean bean) {
        tv_changuo.setText(bean.country);
        rl_changuo.setVisibility(TextUtils.isEmpty(bean.country) ? GONE : VISIBLE);
        view_changuo.setVisibility(TextUtils.isEmpty(bean.country) ? GONE : VISIBLE);
        tv_fahuodi.setText(bean.warehouseName);
        rl_fahuodi.setVisibility(TextUtils.isEmpty(bean.warehouseName) ? GONE : VISIBLE);
        view_fahuodi.setVisibility(TextUtils.isEmpty(bean.warehouseName) ? GONE : VISIBLE);
        tv_baozhiqi.setText(bean.expiration+"天");
        rl_baozhiqi.setVisibility(TextUtils.isEmpty(bean.expiration) ? GONE : VISIBLE);
        view_baozhiqi.setVisibility(TextUtils.isEmpty(bean.expiration) ? GONE : VISIBLE);
        tv_canshu.setText("品牌："+bean.branchName);
        rl_cansh.setVisibility(TextUtils.isEmpty(bean.branchName) ? GONE : VISIBLE);
    }
}
