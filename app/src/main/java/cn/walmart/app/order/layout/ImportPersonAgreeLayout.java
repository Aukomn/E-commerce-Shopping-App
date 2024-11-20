package cn.walmart.app.order.layout;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import cn.walmart.app.R;
import cn.walmart.app.constant.SysGlobal;
import cn.walmart.app.order.platform.dialog.CouponUseExplainDialog;
import cn.walmart.app.order.platform.model.Trade;

/**
 * ClassName: FreightFeeTotalLayout
 * Description: 提交订单则表示您同意 进口个人申报委托协议
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class ImportPersonAgreeLayout extends LinearLayout {

    public ImportPersonAgreeLayout(Context context) {
        super(context);
        initView(context);
    }

    public ImportPersonAgreeLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public ImportPersonAgreeLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_person_agree, this);
        LinearLayout llPersonAgree = findViewById(R.id.ll_person_agree);
        llPersonAgree.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                // 进口个人申报委托协议
                CouponUseExplainDialog dialog = new CouponUseExplainDialog(getContext(), SysGlobal.EntryType.TYPE_17);
                dialog.show();
            }
        });
    }

    /**
     * 设置进口协议数据
     */
    public void setAgreeData(boolean visible) {
        this.setVisibility(visible ? View.VISIBLE : View.GONE);
    }
}
