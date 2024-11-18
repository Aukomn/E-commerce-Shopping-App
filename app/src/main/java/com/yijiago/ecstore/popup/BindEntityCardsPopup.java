package com.yijiago.ecstore.popup;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultTransformFunction;
import com.yijiago.ecstore.login.bean.LoginResult;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.dialog.AlertController;

import java.util.HashMap;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

public class BindEntityCardsPopup extends BasePopupWindow {

    Context mContext;

    EditText number_text;

    Button bind_button;

    //关联的fragment
    private BaseFragment mFragment;

    String cid;

    OnBindListener mListener;

    public BindEntityCardsPopup(Context context, BaseFragment mFragment, String cid) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.cid = cid;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        setAdjustInputMethod(false);

        initViews();
    }


    private void initViews() {
        findViewById(R.id.question_tip).setOnClickListener(onClickListener);
        findViewById(R.id.cancel).setOnClickListener(onClickListener);
        findViewById(R.id.call_customer_service).setOnClickListener(onClickListener);

        number_text = findViewById(R.id.number_text);
        bind_button = findViewById(R.id.bind_button);
        findViewById(R.id.bind_button).setOnClickListener(onClickListener);

        number_text.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // 输入的内容变化的监听
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                bind_button.setEnabled(!StringUtil.isEmpty(s) && s.length() >= 6);
                if(!StringUtil.isEmpty(s) && s.length() >= 6){
                    AppUtil.hideSoftInputMethod(getContext(), number_text);
                }
            }
        });
    }

    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.question_tip:
                    /*CardBindTipsDialog dialog = new CardBindTipsDialog(getContext());
                    dialog.show();*/
                    break;
                case R.id.cancel:
                    dismiss();
                    break;
                case R.id.call_customer_service:
                    AlertController controller = AlertController.buildAlert(getContext(), "是否拨打 400-079-2999" , "取消", "拨打");
                    controller.setOnItemClickListener(new AlertController.OnItemClickListener() {
                        @Override
                        public void onItemClick(AlertController controller, int index) {
                            if (index == 1) {
                                //AppUtil.makePhoneCall(mContext, "400-079-2999", false);
                            }
                        }
                    });
                    controller.show();
                    break;
                case R.id.bind_button:
                    bindCard();
                    break;
            }
        }
    };

    public void bindCard() {
        Map<String, Object> options = new HashMap<>();
        options.put("cid",cid);
        options.put("memberCardNo",number_text.getText().toString());
        RetrofitClient.getInstance()
                .getNewApiService()
                .memberCardBinding(options)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(loginResult -> {
                    mFragment.hideLoading();
                    if(loginResult.getSuccess()){
                        mFragment.showToast("绑定成功");
                        this.mListener.onBindSuccess(loginResult);
                        dismiss();
                    }else {
                        mFragment.showToast("绑定失败");
                    }

                }, throwable -> {
                    mFragment.hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                    mFragment.showToast(throwable.getMessage());
                });

    }

    public void setOnBindListener(OnBindListener listener) {
        this.mListener = listener;
    }

    public interface OnBindListener {
        void onBindSuccess(LoginResult loginResult);
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.bind_entity_card_content);
    }
}
