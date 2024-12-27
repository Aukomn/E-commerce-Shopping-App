package cn.walmart.app.platform.dialog;

import android.content.Context;
import android.widget.TextView;

import cn.walmart.app.R;
import cn.walmart.app.wemwidget.dialog.BaseBottomSheetDialog;

//优惠券说明
public class CouponDecDialog extends BaseBottomSheetDialog {

    public CouponDecDialog(Context context, String dec) {
        super(context);
        setContentView(R.layout.dialog_coupon_dec);
        //关闭
        findViewById(R.id.iv_close).setOnClickListener(view12 -> {
            CouponDecDialog.this.dismiss();
        });
        TextView decTv = findViewById(R.id.dialog_dec_tv);
        decTv.setText(dec);
    }

}