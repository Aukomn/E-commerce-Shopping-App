package cn.walmart.app.wemusercenter.dialog;

import static cn.walmart.app.wemutil.StringUtil.floatToString;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemwidget.dialog.BaseDialog;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.bean.UserInfoBean;
import cn.walmart.app.wemusercenter.adapter.UserMoneyCardListAdapter;
import cn.walmart.app.platform.usercenter.bean.MoneyCardItemBean;
import cn.walmart.app.platform.usercenter.bean.MoneySaveCardBean;
import cn.walmart.app.wemutil.MySpannableString;
import cn.walmart.app.wemutil.OtfUtil;

/**
 * 省钱卡到账弹框
 */
public class MoneyCardDialog extends BaseDialog {

    public MoneyCardDialog(@NonNull Activity activity) {
        super(activity,R.style.DialogTheme_Common);
    }

    ImageView ivClose;
    ImageView ivAvatar;
    TextView tvUserName;
    TextView tvCardNum;
    TextView tvSlogan;
    RecyclerView ticketRecycler;

    private UserMoneyCardListAdapter couponListAdapter;

    @NonNull
    @Override
    protected View createContentView() {
        return LayoutInflater.from(activity).inflate(R.layout.dialog_money_card_get, null);
    }

    @Override
    protected void initView() {
        super.initView();
        ivClose = findViewById(R.id.ivClose);
        ticketRecycler = findViewById(R.id.ticket_recycler);
        tvCardNum = findViewById(R.id.tvCardNum);
        tvUserName = findViewById(R.id.tvUserName);
        ivAvatar = findViewById(R.id.ivAvatar);
        tvSlogan = findViewById(R.id.money_saving_card_login);
        UserInfoBean.UserInfo userInfoBean = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
        String avatar = userInfoBean.getHeadPicUrl();
        //String userName = userInfoBean.getNickname();
        String mobile = userInfoBean.getMobile();
        Glide.with(getContext()).load(avatar).into(ivAvatar);
        /*if (!TextUtils.isEmpty(userName)) {
            tvUserName.setText(userName);
        } else {

        }*/
        String phoneNumber = mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
        tvUserName.setText(phoneNumber);
        tvCardNum.setTypeface(OtfUtil.getBogleBold());
        View.OnClickListener onClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        };
        ivClose.setOnClickListener(onClickListener);
        ShareInfo.getInstance().setNew(false);
    }

    /**
     * 刷新省钱卡优惠券数据
     * @param data
     */
    private void bindBuyCouponAction(List<MoneyCardItemBean> data) {
        if (data == null){
            return;
        }
        if (couponListAdapter == null){
            couponListAdapter = new UserMoneyCardListAdapter(null);
            ticketRecycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
            ticketRecycler.setAdapter(couponListAdapter);
        }
        couponListAdapter.setNewData(data);
        couponListAdapter.notifyDataSetChanged();

    }

    public MoneyCardDialog setData(MoneySaveCardBean cardBean){
        String faceValue = floatToString(cardBean.getTotalMoney());
        if (faceValue.contains(".")){
            tvCardNum.setText(new MySpannableString(getContext(),faceValue).first(faceValue.substring(faceValue.indexOf("."))).size(18));
        }else {
            tvCardNum.setText(faceValue);
        }
        tvSlogan.setText("注册即送超值省钱卡 每月可用" + cardBean.getCouponTotalNum() + "张券");
        bindBuyCouponAction(cardBean.currentDetail.getInterests());
        return this;
    }

    public MoneyCardDialog withNextClick(View.OnClickListener listener) {
        withNextClick(listener, true);
        return this;
    }

    public MoneyCardDialog withNextClick(View.OnClickListener listener, boolean dismissWhenClick) {
        findViewById(R.id.tvNext).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onClick(v);
                if (dismissWhenClick) {
                    dismiss();
                }
            }
        });
        return this;
    }

}
