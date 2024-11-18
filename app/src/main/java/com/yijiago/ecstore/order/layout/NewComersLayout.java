package com.yijiago.ecstore.order.layout;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;

import java.util.List;

/**
 * ClassName: NewComersLayout
 * Description: 新人立减
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class NewComersLayout extends LinearLayout {
    private TextView tvNewPersonSubPrice;
    private LinearLayout llNewPersonSub;

    public NewComersLayout(Context context) {
        super(context);
        initView(context);
    }

    public NewComersLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public NewComersLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_new_comers, this);
        tvNewPersonSubPrice = findViewById(R.id.tv_new_person_sub_price);
        llNewPersonSub = findViewById(R.id.ll_new_person_sub);
    }

    /**
     * 设置数据
     */
    @SuppressLint("SetTextI18n")
    public void setNewComersData(List<CheckoutBean.ExpenseList> expenseList) {
        if (expenseList == null || expenseList.isEmpty()) {
            this.setVisibility(GONE);
            llNewPersonSub.setVisibility(GONE);
            return;
        }

        CheckoutBean.ExpenseList tempBean = null;
        for (CheckoutBean.ExpenseList bean : expenseList) {
            if ("新客立减".equals(bean.getLabel())) {
                tempBean = bean;
                break;
            }
        }

        if (tempBean != null) {
            this.setVisibility(VISIBLE);
            llNewPersonSub.setVisibility(VISIBLE);
            tvNewPersonSubPrice.setText(tempBean.getOperator() + "￥" + tempBean.getValue());
        } else {
            this.setVisibility(GONE);
            llNewPersonSub.setVisibility(GONE);
        }
    }
}
