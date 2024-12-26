package cn.walmart.app.platform.dialog;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;

import cn.walmart.app.R;
import cn.walmart.app.platform.cart.bean.NewCartBean;
import cn.walmart.app.widget.AppBaseContainer;
import cn.walmart.app.widget.dialog.NewBaseDialog;

//优惠券说明
public class CouponDecDialog extends NewBaseDialog {

    private TextView decTv;

    private final int mSelectSelfPositionId = 0;
    private final int id = 0;
    private final String dec;

    public CouponDecDialog(Context context, String dec) {
        super(context);
        this.dec = dec;


    }

    /**
     * 订单id
     */

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundResource(R.drawable.shape_bg_white_top_co_16);
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_coupon_dec, parent, false);

        //关闭
        view.findViewById(R.id.iv_close).setOnClickListener(view12 -> {
            CouponDecDialog.this.dismiss();
        });
        decTv = view.findViewById(R.id.dialog_dec_tv);
        decTv.setText(dec);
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
    }


    @Override
    public boolean showNavigationBar() {
        return false;
    }


    public interface UpdateCallBack {
        void onCallBack(NewCartBean.CartStoreListBean.CartStoreHermesListBean.ItemListBean.OptionalDeliveryTypeListBean bean);
    }
}
