package com.yijiago.ecstore.platform.goods.fragment;

import android.view.View;
import android.widget.ImageView;

import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * 查看大图
 */
public class LookBigImgFragment extends BaseFragment {
    @BindView(R.id.iv_big_img)
    ImageView iv_big_img;
    private String url;

    public static LookBigImgFragment newInstance(String url) {

        LookBigImgFragment fragment = new LookBigImgFragment();
        fragment.url = url;
        return fragment;
    }


    @Override
    protected int getLayoutId() {
        return R.layout.look_big_img_fragment;
    }


    @Override
    public void onSupportVisible() {
        super.onSupportInvisible();
        ImmersionBar.with(this)
                .titleBar(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
        final BaseViewHolderExt helper = new BaseViewHolderExt(getRootView());
        helper.loadImage(R.id.iv_big_img, this.getActivity(), url);

    }

    @OnClick({R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }


}
