package cn.walmart.app.platform.dialog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.walmart.app.R;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.order.groupbuy.bean.MerchantSelfBean;
import cn.walmart.app.platform.cart.bean.NewCartBean;
import cn.walmart.app.utils.DialogUtil;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.AppBaseContainer;
import cn.walmart.app.widget.dialog.NewBaseDialog;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: SwitchYtaiDialog
 * Description: 选择业态
 */
public class SwitchYtaiDialog extends NewBaseDialog {
    private UpdateCallBack callBack;
    private RecyclerView recyclerView;
    private TextView type1;
    private TextView time;
    private TextView type2;

    private SwitchYtaiAdapter switchYtaiAdapter;
    private final int mSelectSelfPositionId = 0;
    private final int id = 0;
    private final List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean.OptionalDeliveryTypeListBean> list;

    public SwitchYtaiDialog(Context context, List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean.OptionalDeliveryTypeListBean> list) {
        super(context);
        this.list = list;

//        getSettlementWithCheckStore(storeId);
    }

    /**
     * 订单id
     */

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundResource(R.drawable.shape_bg_f6f7fb_top_co_16);
//        parent.setBackgroundColor(Color.WHITE);
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_trans_type, parent, false);

        //关闭
        view.findViewById(R.id.iv_close).setOnClickListener(view12 -> {
            SwitchYtaiDialog.this.dismiss();
        });

        recyclerView = view.findViewById(R.id.recycler_view);
//        llGlobalEmpty = view.findViewById(R.id.type1);
        switchYtaiAdapter = new SwitchYtaiAdapter(list);
        switchYtaiAdapter.setOnItemChildClickListener(getOnItemChildClickListener());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
//                .colorResId(R.color.color_eeeeee)
//                .sizeResId(R.dimen.dp_1)
                .margin(0, R.dimen.dp_12)
//                .showLastDivider()
                .build());
        recyclerView.setAdapter(switchYtaiAdapter);
        return view;
    }

    @Override
    public void onConfigure(Window window, AppBaseContainer.LayoutParams contentViewLayoutParams) {
        //设置位置在屏幕底部
        window.setGravity(Gravity.BOTTOM);
        //设置弹入弹出动画
        window.setWindowAnimations(R.style.Theme_dialog_loading);
        //设置为全屏dialog
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = (int) (ScreenUtil.getDisplayHeight() * 0.55);
    }


    /**
     * item 点击事件
     */
    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.check_type:SwitchYtaiDialog.this.dismiss();
                if (callBack!=null){
                    callBack.onCallBack(list.get(position));
                }
//                    MerchantSelfBean item = addressAdapter.getItem(position);
//                    if (item != null) {
//                        savePickUpInfo(item);
//                    }
                    break;
            }
        };
    }

    /**
     * 保存自提点信息
     */
//    @SuppressLint("CheckResult")
//    private void savePickUpInfo(MerchantSelfBean item) {
//        DialogUtil.showLoadingDialog(getContext());
//        Map<String, Object> options = new HashMap<>();
//        options.put("pickupAddressId", item.getSelfPositionId());
//        options.put("id", id);
//        RetrofitClient.getInstance().getNewApiService()
//                .savePickUpInfo(options)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(selfBeanList -> {
//                    DialogUtil.dismissLoadingDialog();
//                    if (callBack != null && item != null) {
//                        callBack.onCallBack(item);
//                    }
//                    dismiss();
//                }, throwable -> {
//                    DialogUtil.dismissLoadingDialog();
//                    ToastUtil.alert(getContext(), throwable.getMessage());
//                    Timber.e(throwable, throwable.getMessage());
//                });
//    }

    /**
     * 自提点地址适配器
     */
    static class SwitchYtaiAdapter extends BaseQuickAdapter<NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean.OptionalDeliveryTypeListBean, BaseViewHolderExt> {

        public SwitchYtaiAdapter(@Nullable List<NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean.OptionalDeliveryTypeListBean> data) {
            super(R.layout.dialog_item_trans_type, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean.OptionalDeliveryTypeListBean selfStation) {
            //店铺名
            if (!TextUtils.isEmpty(selfStation.getDeliveryName())) {
                holder.setText(R.id.type_name, selfStation.getDeliveryName());
            }
            if (!TextUtils.isEmpty(selfStation.getDeliveryName())) {
                holder.setText(R.id.type_time, selfStation.getDeliveryDesc());
            }
//                holder.setVisible(R.id.tv_shop_name, true);
//            } else {
//                holder.setVisible(R.id.tv_shop_name, false);
//            }
//
//            //选中状态
////            holder.setChecked(R.id.checkbox, mSelectSelfPositionId == selfStation.getSelfPositionId());
//
//            //店铺地址信息
//            if (!TextUtils.isEmpty(selfStation.getPositionAddress())) {
//                holder.setText(R.id.tv_shop_address, selfStation.getPositionAddress());
//                holder.setVisible(R.id.tv_shop_address, true);
//            } else {
//                holder.setVisible(R.id.tv_shop_address, false);
//            }

            //添加点击事件
            holder.addOnClickListener(R.id.check_type);
        }
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }

    public void setUpdateCallBack(UpdateCallBack callBack) {
        this.callBack = callBack;
    }

    public interface UpdateCallBack {
        void onCallBack(NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean.OptionalDeliveryTypeListBean bean);
    }
}
