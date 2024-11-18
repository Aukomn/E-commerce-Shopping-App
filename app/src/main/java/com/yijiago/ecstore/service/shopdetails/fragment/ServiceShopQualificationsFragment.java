package com.yijiago.ecstore.service.shopdetails.fragment;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.bean.PromotionIcon;
import com.yijiago.ecstore.platform.search.widget.CouponView;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;

/**
 * 作者：张海清
 * 商家资质页
 */
public class ServiceShopQualificationsFragment extends BaseFragment implements View.OnClickListener {
    private ImageView ivBig;
    ArrayList<String> pics;

    @BindView(R.id.rv_pic)
    RecyclerView rv_pic;

    public static ServiceShopQualificationsFragment getInstance(ArrayList<String> pics) {
        ServiceShopQualificationsFragment fragment = new ServiceShopQualificationsFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable("data", pics);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        pics = (ArrayList<String>) getArguments().getSerializable("data");
        findViewById(R.id.iv_goback).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pop();
            }
        });
        PicViewAdapter picViewAdapter = new PicViewAdapter(pics);
        rv_pic.setAdapter(picViewAdapter);

        ivBig = findViewById(R.id.iv_big);
        ivBig.setOnClickListener(this);
        if (null == pics || pics.size() == 0) {
            return;
        }
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_service_shop_qualifications;
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_big:
                ivBig.setVisibility(View.GONE);
                break;
        }
    }

    public class PicViewAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {

        public PicViewAdapter(@Nullable List<String> data) {
            super(R.layout.qualifications_pic_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, String item) {
            holder.loadImage(R.id.iv_pic,getContext(),item)
                    .setOnClickListener(R.id.iv_pic, view -> {
                        Glide.with(getContext()).load(item).into(ivBig);
                        ivBig.setVisibility(View.VISIBLE);
                    });
        }
    }
}
