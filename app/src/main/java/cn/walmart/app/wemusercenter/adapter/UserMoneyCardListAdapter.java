package cn.walmart.app.wemusercenter.adapter;

import static cn.walmart.app.wemutil.StringUtil.floatToString;

import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemusercenter.usercenter.bean.MoneyCardItemBean;
import cn.walmart.app.wemutil.MySpannableString;
import cn.walmart.app.wemutil.OtfUtil;

/**
 * 省钱卡优惠券列表适配器
 */
public class UserMoneyCardListAdapter extends BaseQuickAdapter<MoneyCardItemBean, BaseViewHolder> {
    public UserMoneyCardListAdapter(@Nullable List<MoneyCardItemBean> data) {
        super(R.layout.fragment_coupon_list_item, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, MoneyCardItemBean item) {
        if (item.getTag() != null && !item.getTag().isEmpty()) {
            helper.setVisible(R.id.ivTag, true);
            helper.setText(R.id.tvTag, item.getTag());
        }else {
            helper.setGone(R.id.ivTag,false);
            helper.setText(R.id.tvTag, "");
        }

        TextView tv_coupon_value = helper.getView(R.id.tv_coupon_value);
        tv_coupon_value.setTypeface(OtfUtil.getBogleBold());
        String faceValue = item.getFaceValue();
        if (faceValue.contains(".")){
            tv_coupon_value.setText(new MySpannableString(mContext,faceValue).first(faceValue.substring(faceValue.indexOf("."))).size(18));
        }else {
            tv_coupon_value.setText(faceValue);
        }

        helper.setText(R.id.tv_coupon_notice, "满" + floatToString(item.getUseLimit()) + "可用");
        helper.addOnClickListener(R.id.ll_coupon_item);

    }
}
