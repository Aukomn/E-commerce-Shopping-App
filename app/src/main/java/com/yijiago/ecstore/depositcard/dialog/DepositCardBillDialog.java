package com.yijiago.ecstore.depositcard.dialog;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.depositcard.bean.DepositCardBillItemBean;
import com.yijiago.ecstore.depositcard.bean.DepositCardItemBean;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.dialog.BaseDialog;
import com.yijiago.ecstore.widget.drawable.CornerBorderDrawable;
import com.yijiago.ecstore.widget.listview.AbsListViewAdapter;
import com.yijiago.ecstore.widget.viewHoler.ViewHolder;

import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

public class DepositCardBillDialog extends BaseDialog implements View.OnClickListener {

    ///卡
    DepositCardItemBean.TykList mCardModel;

    ///列表
    ListView mListView;

    ///卡号
    TextView mNumberView;

    ///余额
    TextView mBalanceView;

    ///适配器
    DepositCardAdapter mAdapter;

    //账单列表
    List<DepositCardBillItemBean> billList;

    class DepositCardAdapter extends AbsListViewAdapter {

        public DepositCardAdapter(@NonNull Context context) {

            super(context);

            getEmptyImageView().setImageResource(R.mipmap.address_empty);

            TextView textView = getEmptyTextView();

            textView.setText("暂时没有账单数据");

            textView.setTextSize(18);

            textView.setTextColor(Color.parseColor("#717171"));
        }

        @Override
        public int numberOfItemInSection(int section) {

            return billList.size();
        }

        @Override
        public View getViewForIndexPath(int indexInSection, int section, View convertView, ViewGroup parent) {

            if (convertView == null) {

                convertView = LayoutInflater.from(mContext).inflate(R.layout.deposit_card_bill_item, parent, false);
            }

            DepositCardBillItemBean model = billList.get(indexInSection);

            TextView balance = ViewHolder.get(convertView, R.id.price);

            balance.setText(model.getMoney());

            TextView time = ViewHolder.get(convertView, R.id.time);

            time.setText(model.getDate());

            TextView name = ViewHolder.get(convertView, R.id.name);

            name.setText(model.getMkt());

            return convertView;
        }
    }

    public DepositCardBillDialog(@NonNull Context context, DepositCardItemBean.TykList mCardModel) {

        super(context);

        this.mCardModel = mCardModel;

        RetrofitClient.getInstance()
                .getNewApiService()
                .mzkLogs(mCardModel.getTrack())
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    billList = result;

                    mAdapter = new DepositCardAdapter(mContext);
                    mListView.setAdapter(mAdapter);

                }, throwable -> {
                });


        mNumberView.setText("卡号：" + mCardModel.getTrack());
        mBalanceView.setText(mCardModel.getYe());


    }

    @Override
    public void onConfigure(Window window, AppBaseContainer.LayoutParams contentViewLayoutParams) {

        window.setWindowAnimations(R.style.home_ad_animate);

        WindowManager.LayoutParams layoutParams = window.getAttributes();

        layoutParams.gravity = Gravity.CENTER;

        window.setAttributes(layoutParams);
    }

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {

        parent.setBackgroundColor(Color.TRANSPARENT);

        View view = LayoutInflater.from(mContext).inflate(R.layout.deposit_card_bill_dialog,
                parent, false);

        CornerBorderDrawable corner = new CornerBorderDrawable();

        corner.setBackgroundColor(getContext().getResources().getColor(R.color.white));

        corner.setCornerRadius(SizeUtil.pxFormDip(5, getContext()));

        corner.attachView(view);

        View seting = view.findViewById(R.id.close);

        seting.setOnClickListener(this);

        view.findViewById(R.id.close_icon).setOnClickListener(this);

        CornerBorderDrawable setingCorner = new CornerBorderDrawable();

        setingCorner.setBackgroundColor(getContext().getResources().getColor(R.color.red_FC3D46));

        setingCorner.setCornerRadius(SizeUtil.pxFormDip(5, getContext()));

        setingCorner.attachView(seting);

        mListView = view.findViewById(R.id.list_view);

        mNumberView = view.findViewById(R.id.card_number);

        mBalanceView = view.findViewById(R.id.balance);

        return view;
    }

    @Override
    public void onClick(View v) {

        switch (v.getId()) {
            case R.id.close_icon:
            case R.id.close: {
                dismiss();
            }
            break;
        }
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }
}
