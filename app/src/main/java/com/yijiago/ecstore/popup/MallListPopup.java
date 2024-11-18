package com.yijiago.ecstore.popup;

import android.content.Context;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.mall.MallVO;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.PriceUtils;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

//商圈列表
public class MallListPopup extends BasePopupWindow {

    View mPermissionNavLy;

    BaseFragment mFragment;

    RecyclerView mMallListRV;

    MallItemAdapter mMallItemAdapter;

    OnChangeMallListener mListener;

    public void setOnChangedMallListener(OnChangeMallListener listener) {
        mListener = listener;
    }

    public MallListPopup(Context context,BaseFragment mFragment) {
        super(context);
        this.mFragment = mFragment;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
    }


    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
    }

    private void initViews() {
        findViewById(R.id.iv_goback).setOnClickListener(v -> {
            dismiss();
        });
        findViewById(R.id.btn_opening_location_permission).setOnClickListener(v -> {
        });
        //findViewById(R.id.ly_title_bar).setPadding(0, ScreenUtil.getStatusBarHeight(), 0, 0);

        mPermissionNavLy = findViewById(R.id.ly_permission_tips);

        mMallItemAdapter = new MallItemAdapter(null);
        mMallItemAdapter.setOnItemChildClickListener((baseQuickAdapter, view, i) -> {
            final MallVO item = mMallItemAdapter.getItem(i);
            if (item.isOpening()) {
                switch (view.getId()) {
                    case R.id.ly_choice_mall:
                        // 全局记录购物中心
                        AccountHelper.getInstance().setMall(item);
                        AccountHelper.getInstance().setMallIdBindMallVO(item);
                        if (mListener != null) {
                            mListener.onChangedMall(item);
                        }
//                        EventBus.getDefault().post(new MallEvent(this, MallEvent.TYPE_MALL_CHANGED));
                        dismiss();
                        break;
                }
            } else {
                ToastUtil.alert(getContext(), "敬请期待");
            }
        });

        mMallListRV = findViewById(R.id.rv_mall_list);
        mMallListRV.setLayoutManager(new LinearLayoutManager(getContext()));
        mMallListRV.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .showFirstDivider()
                .showLastDivider()
                .colorResId(R.color.color_transparent)
                .sizeResId(R.dimen.dp_6)
                .build());
        mMallListRV.setAdapter(mMallItemAdapter);

        updateState();

        //AccountHelper.getInstance().doLoginIfNeed(mFragment,(currentFragment) -> {
            getMallInfo();
        //});
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.fragment_mall_list);
    }

    public void updateState() {
        mPermissionNavLy.setVisibility(View.GONE);
    }

    private void getMallInfo() {

        DialogUtil.showLoadingDialog(getContext());

        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng == null) {
            latLng = new LatLng(0, 0);
        }
        Log.v("abcc", "latLng.latitude==" + latLng.latitude);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getMallListByPosition(latLng.longitude, latLng.latitude)
                .map(new ResultTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(mallList -> {
                    DialogUtil.dismissLoadingDialog();
                    Log.v("abcc", "mallList==" + mallList);
                    mMallItemAdapter.setNewData(mallList);

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();

                    ToastUtil.alert(getContext(), throwable.getMessage());
                    Log.v("abcc", "throwable==");
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    class MallItemAdapter extends BaseQuickAdapter<MallVO, BaseViewHolderExt> {

        public MallItemAdapter(@Nullable List<MallVO> data) {
            super(R.layout.fragment_mall_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, MallVO item) {
            double distance = item.getDistance();
            if(distance > 1000){
                helper.setText(R.id.tv_mall_tag, PriceUtils.zHuan1(distance/1000) + "km");
            }else {
                if(distance < 100){
                    helper.setText(R.id.tv_mall_tag, "100m以内");
                }else {
                    helper.setText(R.id.tv_mall_tag, PriceUtils.zHuan1(distance) + "m");
                }
            }
            helper.loadImage(R.id.iv_mall_tag, getContext(), item.getTradeAreaBackgroundImg())
                    .setText(R.id.tv_mall_name, item.getName())
                    .setVisible(R.id.iv_enjoy_looking_forward, item.isOpening())
                    .addOnClickListener(R.id.ly_choice_mall);
        }
    }

    public interface OnChangeMallListener {
        void onChangedMall(MallVO mallVO);
    }

}
