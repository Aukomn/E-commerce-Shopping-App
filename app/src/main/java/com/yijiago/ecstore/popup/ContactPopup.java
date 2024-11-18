package com.yijiago.ecstore.popup;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.messagecenter.activity.CustomerServiceActivity;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.widget.recyclerView.NoRecyclerView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

import razerdp.basepopup.BasePopupWindow;

public class ContactPopup extends BasePopupWindow implements View.OnClickListener {

    private final String shopKfId;
    BaseFragment mFragment;
    Context mContext;
    private TextView tv_cancel;
    private NoRecyclerView noRecyclerView;
    private List<String> shopPhone = new ArrayList<>();

    public ContactPopup(Context context, BaseFragment mFragment, String shopKfId, List<String> shopPhone) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.shopKfId = shopKfId;
        this.shopPhone = shopPhone;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
    }

    private void initViews() {
        noRecyclerView = findViewById(R.id.phone_recy);
        tv_cancel = findViewById(R.id.tv_cancel);

        if (!TextUtils.isEmpty(shopKfId)) {
            shopPhone.add("联系客服");
        }

        PhoneItemAdapter adapter = new PhoneItemAdapter(shopPhone);
        noRecyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                if (shopPhone.get(i).equals("联系客服")) {
                    mContext.startActivity(CustomerServiceActivity.newInstance((Activity) mContext));
                } else {
                    doContractService(shopPhone.get(i));

                }

                dismiss();
            }
        });

        this.setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss() {
                shopPhone.remove("联系客服");
            }
        });


        tv_cancel.setOnClickListener(this);

    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_contact_phone);
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
//            case R.id.tv_phone1:
//                doContractService(shopPhone.get(0));
//                break;
//            case R.id.tv_phone2:
//                if (TextUtils.isEmpty(shopKfId)) {
//                    doContractService(shopPhone.get(1));
//                } else {
//                    ToastUtil.alert(mContext, "在线客服");
//                }
//
//                break;
            case R.id.tv_cancel:
                dismiss();
                break;
        }
    }

    private void doContractService(String tel) {


        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打 " + tel);
        promptPopup.setConfirmText("拨打");
        promptPopup.withConfirmClick(v -> {
            final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                    .with(getContentView(), "权限被拒绝，请授权后使用")
                    .withOpenSettingsButton(R.string.str_opening)
                    .build();

            Dexter.withActivity((Activity) mContext)
                    .withPermission(Manifest.permission.CALL_PHONE)
                    .withListener(new CompositePermissionListener(new BasePermissionListener() {
                        @Override
                        public void onPermissionGranted(PermissionGrantedResponse response) {
                            super.onPermissionGranted(response);

                            AppUtil.makeSafePhoneCall(getContext(), tel);
                        }
                    }, snackbarOnDeniedPermissionListener))
                    .check();
        }, true);
        promptPopup.showPopupWindow();
    }

    class PhoneItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {
        public PhoneItemAdapter(@Nullable List<String> data) {
            super(R.layout.item_call_phone, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.setText(R.id.tv_cancel1, item);
        }
    }
}
