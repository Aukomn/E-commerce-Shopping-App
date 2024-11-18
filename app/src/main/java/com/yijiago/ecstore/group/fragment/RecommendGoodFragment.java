package com.yijiago.ecstore.group.fragment;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.goods.fragment.GoodsDetailFragment;
import com.yijiago.ecstore.popup.CreateGoodsListPopup;
import com.yijiago.ecstore.popup.GoodItemsListPopup;

import butterknife.BindView;
import butterknife.OnClick;

//推荐好物
public class RecommendGoodFragment extends BaseFragment {

    @BindView(R.id.ly_title_bar)
    RelativeLayout ly_title_bar;

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f6f7fb)
                .init();
    }

    @OnClick({R.id.iv_goback,R.id.tv_create_list})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_create_list:
                showPopupGoodItem();
                break;
        }
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_recommend_good;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

    }

    private void showPopupGoodItem() {
        CreateGoodsListPopup createGoodsListPopup = new CreateGoodsListPopup(getContext(), RecommendGoodFragment.this);
        createGoodsListPopup.setOnSuccessListener(new CreateGoodsListPopup.OnSuccessListener(){
            @Override
            public void onSuccess() {
            }
        });
        if (!createGoodsListPopup.isShowing()) {
            //显示窗口 设置layout在PopupWindow中显示的位置
            createGoodsListPopup.showAtLocation(ly_title_bar, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
        }
    }


}
