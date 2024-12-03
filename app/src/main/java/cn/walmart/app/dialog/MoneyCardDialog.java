package cn.walmart.app.dialog;

import android.app.Activity;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.login.AccountHelper;
import cn.walmart.app.login.bean.UserInfoBean;
import cn.walmart.app.platform.usercenter.adapters.UserMoneyCardListAdapter;
import cn.walmart.app.platform.usercenter.bean.MoneyCardItemBean;
import cn.walmart.app.platform.usercenter.bean.MoneySaveCardBean;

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
        View.OnClickListener onClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        };
        ivClose.setOnClickListener(onClickListener);
    }

    /**
     * 刷新省钱卡优惠券数据
     * @param data
     */
    private void bindBuyCouponAction(List<MoneyCardItemBean> data) {
        if (data == null){
            data = new ArrayList<>();
            MoneyCardItemBean data1 = new MoneyCardItemBean();
            data1.setFaceValue("5");
            data1.setUseLimit(69);
            MoneyCardItemBean data2 = new MoneyCardItemBean();
            data2.setFaceValue("7");
            data2.setUseLimit(89);
            MoneyCardItemBean data3 = new MoneyCardItemBean();
            data3.setFaceValue("12");
            data3.setUseLimit(119);
            data.add(data1);
            data.add(data2);
            data.add(data3);
        }
        if (couponListAdapter == null){
            couponListAdapter = new UserMoneyCardListAdapter((ArrayList<MoneyCardItemBean>) data);
            ticketRecycler.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
            ticketRecycler.setAdapter(couponListAdapter);
        }
        couponListAdapter.setNewData(data);
        couponListAdapter.notifyDataSetChanged();

    }

    public MoneyCardDialog setData(MoneySaveCardBean cardBean){
        tvCardNum.setText(""+cardBean.getTotalMoney());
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
