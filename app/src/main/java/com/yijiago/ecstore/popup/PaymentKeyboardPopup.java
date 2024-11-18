package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.widget.EditText;
import android.widget.TextView;

import com.chaoliu.spanlite.SpanBuilder;
import com.chaoliu.spanlite.SpanLite;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.widget.listener.OnSimpleTextWatcher;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

public class PaymentKeyboardPopup extends BasePopupWindow {

    public ConfirmCallBack mCallBack;

    boolean isCash;
    TextView tv_confirm;

    public void setCash(boolean isCash, boolean isEnabled){
        this.isCash = isCash;
        if(isEnabled){
            tv_confirm.setBackgroundColor(Color.parseColor("#ff101b"));
            tv_confirm.setEnabled(true);
        } else {
            tv_confirm.setBackgroundColor(Color.parseColor("#F8CED6"));
            tv_confirm.setEnabled(false);
        }
    }

    View.OnClickListener onClickListener = v -> {
        switch (v.getId()) {
            case R.id.tv_number_0:

                appendCodeToInput("0");
                break;
            case R.id.tv_number_1:

                appendCodeToInput("1");
                break;
            case R.id.tv_number_2:

                appendCodeToInput("2");
                break;
            case R.id.tv_number_3:

                appendCodeToInput("3");
                break;
            case R.id.tv_number_4:

                appendCodeToInput("4");
                break;
            case R.id.tv_number_5:

                appendCodeToInput("5");
                break;
            case R.id.tv_number_6:

                appendCodeToInput("6");
                break;
            case R.id.tv_number_7:

                appendCodeToInput("7");
                break;
            case R.id.tv_number_8:

                appendCodeToInput("8");
                break;
            case R.id.tv_number_9:

                appendCodeToInput("9");
                break;
            case R.id.tv_number_decimal:

                appendCodeToInput(".");
                break;
            case R.id.iv_delete:

                removeLastCode();
                break;
            case R.id.tv_confirm:
                if(isCash){
                    mCallBack.confirm();
                }
                dismiss();
                break;
        }
    };

    public interface ConfirmCallBack{
        void confirm();
    }


    EditText mInputET;

    public PaymentKeyboardPopup(Context context) {
        super(context);
        setOutSideDismiss(true);
        setOutSideTouchable(false);
        setBackground(0);
        setPopupGravity(Gravity.BOTTOM);

        initViews();
        setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss() {
                if(!isCash){
                    mCallBack.confirm();
                }
            }
        });
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_payment_keyboard);
    }

    private void initViews() {

        findViewById(R.id.tv_number_0).setOnClickListener(onClickListener);
        findViewById(R.id.tv_number_1).setOnClickListener(onClickListener);
        findViewById(R.id.tv_number_2).setOnClickListener(onClickListener);
        findViewById(R.id.tv_number_3).setOnClickListener(onClickListener);
        findViewById(R.id.tv_number_4).setOnClickListener(onClickListener);
        findViewById(R.id.tv_number_5).setOnClickListener(onClickListener);
        findViewById(R.id.tv_number_6).setOnClickListener(onClickListener);
        findViewById(R.id.tv_number_7).setOnClickListener(onClickListener);
        findViewById(R.id.tv_number_8).setOnClickListener(onClickListener);
        findViewById(R.id.tv_number_9).setOnClickListener(onClickListener);
        findViewById(R.id.tv_number_decimal).setOnClickListener(onClickListener);
        findViewById(R.id.iv_delete).setOnClickListener(onClickListener);
        findViewById(R.id.tv_confirm).setOnClickListener(onClickListener);
        tv_confirm = findViewById(R.id.tv_confirm);
    }

    public void withEditText(EditText editText) {
        if(isCash){
            tv_confirm.setText("提现");
        }
        this.mInputET = editText;
        this.mInputET.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                if(isCash){
                    return;
                }
                if (TextUtils.isEmpty(s)) {
                    mInputET.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                } else {
                    mInputET.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
                }
            }
        });
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(1.0f, 0f, 400);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getTranslateVerticalAnimation(0f, 1.0f, 400);
    }

    private void appendCodeToInput(String code) {
        final String input = mInputET.getText().toString().trim();
        tv_confirm.setBackgroundColor(Color.parseColor("#ff101b"));
        tv_confirm.setEnabled(true);
        if (TextUtils.isEmpty(input)) {
            if(isCash){
                SpanLite.with(mInputET)
                        .append(SpanBuilder.Builder(code)
                                .build())
                        .active();
            } else {
                SpanLite.with(mInputET)
                        .append(SpanBuilder.Builder("￥")
                                .drawTextSizeAbsolute(ScreenUtil.sp2px(18))
                                .build())
                        .append(SpanBuilder.Builder(code)
                                .build())
                        .active();
            }
        } else {
            // 保留两位小数
            if (input.contains(".")) {
                final int pointIndex = input.indexOf(".");
                if (input.length() - 2 > pointIndex) {
                    return;
                }
            }
            mInputET.append(code);
        }
    }

    private void removeLastCode() {
        final String input = mInputET.getText().toString().trim();
        if(isCash){
            if (TextUtils.isEmpty(input) || input.length() == 1) {
                mInputET.setText("");
                tv_confirm.setBackgroundColor(Color.parseColor("#F8CED6"));
                tv_confirm.setEnabled(false);
            } else {
                SpanLite.with(mInputET)
                        .append(SpanBuilder.Builder(input.substring(0, input.length() - 1))
                                .build())
                        .active();
            }
            return;
        }
        if (TextUtils.isEmpty(input) || input.length() == 2) {
            mInputET.setText("");
        } else {

            SpanLite.with(mInputET)
                    .append(SpanBuilder.Builder("￥")
                            .drawTextSizeAbsolute(ScreenUtil.sp2px(18))
                            .build())
                    .append(SpanBuilder.Builder(input.substring(1, input.length() - 1))
                            .build())
                    .active();
        }
    }

}
