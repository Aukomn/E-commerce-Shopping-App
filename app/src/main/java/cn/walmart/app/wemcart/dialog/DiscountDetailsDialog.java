package cn.walmart.app.wemcart.dialog;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemcart.bean.NewCartBean;
import cn.walmart.app.wemutil.MoneyTextUtils;
import cn.walmart.app.wemwidget.AppBaseContainer;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.dialog.NewBaseBottomDialog;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.VerticalDividerItemDecoration;

/**
 * ClassName: DiscountDetailsDialog
 * Description: 优惠明细
 */
public class DiscountDetailsDialog extends NewBaseBottomDialog {
    private UpdateCallBack callBack;
    private RecyclerView recyclerView;
    private TextView total_price_tv;


    private DiscountDetailsAdapter discountDetailsAdapter;
    private final int mSelectSelfPositionId = 0;
    private final int id = 0;
    private final NewCartBean.CartSummaryBean cartSummaryBean;

    public DiscountDetailsDialog(Context context, NewCartBean.CartSummaryBean cartSummaryBean) {
        super(context);
        this.cartSummaryBean = cartSummaryBean;
//        getSettlementWithCheckStore(storeId);
    }

    /**
     * 订单id
     */

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundResource(R.drawable.shape_bg_f6f7fb_top_co_16);

        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_order_detail, parent, false);
        total_price_tv = view.findViewById(R.id.total_price_tv);
        if (cartSummaryBean != null) {
            total_price_tv.setText(MoneyTextUtils.to00(cartSummaryBean.getTotalOriginalAmount()));

        }
        //关闭
        view.findViewById(R.id.iv_close).setOnClickListener(view12 -> {
            DiscountDetailsDialog.this.dismiss();
        });

        recyclerView = view.findViewById(R.id.recycler);

//        llGlobalEmpty = view.findViewById(R.id.type1);
        discountDetailsAdapter = new DiscountDetailsAdapter(cartSummaryBean.getSubSummaryList());
        discountDetailsAdapter.setOnItemChildClickListener(getOnItemChildClickListener());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.addItemDecoration(new VerticalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.color_e3e5e6)
                .sizeResId(R.dimen.dp_1_half)
                .margin(0, 16)
                .showLastDivider()
                .build());
        recyclerView.setAdapter(discountDetailsAdapter);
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
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
//
//        int edgeToEdgeFlags =
//                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
//        window.getDecorView().setSystemUiVisibility(edgeToEdgeFlags);
    }


    /**
     * item 点击事件
     */
    private BaseQuickAdapter.OnItemChildClickListener getOnItemChildClickListener() {
        return (adapter, view, position) -> {
            switch (view.getId()) {
                case R.id.check_type:
                    DiscountDetailsDialog.this.dismiss();
                    if (callBack != null) {
//                        callBack.onCallBack(list.get(position));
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
    static class DiscountDetailsAdapter extends BaseQuickAdapter<NewCartBean.CartSummaryBean.SubSummaryListBean, BaseViewHolderExt> {

        public DiscountDetailsAdapter(@Nullable List<NewCartBean.CartSummaryBean.SubSummaryListBean> data) {
            super(R.layout.dialog_item_discount_details, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, NewCartBean.CartSummaryBean.SubSummaryListBean hermesBean) {
            //店铺名
            if (!TextUtils.isEmpty(hermesBean.getGroup())) {
                holder.setText(R.id.group, hermesBean.getGroup());
            }
            try {
//            if (!TextUtils.isEmpty(hermesBean.getSubOriginalAmount())) {
                holder.setText(R.id.subOriginalAmount, "¥" + MoneyTextUtils.to00(hermesBean.getSubOriginalAmount()));
//            }
                holder.setText(R.id.subCouponDiscountAmount, "- ¥" +MoneyTextUtils.to00( hermesBean.getSubCouponDiscountAmount()));
//            if (!TextUtils.isEmpty(hermesBean.getDeliveryName())) {
                holder.setText(R.id.subHermesDiscountAmount, "- ¥" +MoneyTextUtils.to00( hermesBean.getSubHermesDiscountAmount()));
//            }
                if(hermesBean.getSubCouponDiscountAmount()>0){
                    holder.getView(R.id.rl_youhuiquan).setVisibility(View.VISIBLE);
                }else {
                    holder.getView(R.id.rl_youhuiquan).setVisibility(View.GONE);

                }
                if(hermesBean.getSubHermesDiscountAmount()>0){
                    holder.getView(R.id.rl_manjian).setVisibility(View.VISIBLE);
                }else {
                    holder.getView(R.id.rl_manjian).setVisibility(View.GONE);

                }

                holder.setText(R.id.subFreight, "+ ¥" +MoneyTextUtils.to00( hermesBean.getSubFreight()));
                holder.setText(R.id.subPackageFee, "+ ¥" + MoneyTextUtils.to00(hermesBean.getSubPackageFee()));
                holder.setText(R.id.subOrderAmount, "¥" +MoneyTextUtils.to00( hermesBean.getSubOrderAmount()));
            } catch (NullPointerException e) {
                e.printStackTrace();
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
        void onCallBack(NewCartBean.HermesBean bean);
    }
}
