package cn.walmart.app.wemother.address.dialog;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.TextView;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.walmart.app.R;
import cn.walmart.app.wemutil.ToastUtil;

/**
 * 增加自定义地址标签
 */
public class DiyAddressTagDialog extends Dialog {

    public static final String REG = "[0-9a-zA-Z|\u4e00-\u9fa5]+";
    private TextView cancel, errorTv;
    private TextView sureTv;
    private OnSuccessListener onSuccessListener;
    private EditText et_content;

    public DiyAddressTagDialog(Activity activity) {
        super(activity, R.style.DialogTheme_Common);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_diy_address_tag);
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        WindowManager.LayoutParams params = getWindow().getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        getWindow().setAttributes(params);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        setCanceledOnTouchOutside(false);
        initView();
    }

    public DiyAddressTagDialog setOnSuccessListener(OnSuccessListener onSuccessListener) {
        this.onSuccessListener = onSuccessListener;
        return this;
    }

    protected void initView() {
        cancel = findViewById(R.id.cancel);
        sureTv = findViewById(R.id.tv_sure);
        View.OnClickListener onClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switch (v.getId()) {
                    case R.id.cancel:
                        dismiss();
                        break;
                    case R.id.tv_sure:
                        if (et_content != null) {
                            String tag = et_content.getText().toString();
                            if (!TextUtils.isEmpty(tag)) {
                                Pattern p = Pattern.compile(REG);
                                String content = et_content.getText().toString();
                                Matcher m = p.matcher(content);
                                if (!TextUtils.isEmpty(content) && !m.matches()) {
                                    ToastUtil.alertCenter(getContext(), "不可含特殊字符，请重新输入");
                                    return;
                                }
                                onSuccessListener.onSuccess(tag);
                            }
                            dismiss();
                        }
                        break;
                }
            }
        };
        cancel.setOnClickListener(onClickListener);
        sureTv.setOnClickListener(onClickListener);
        et_content = findViewById(R.id.et_content);
        errorTv = findViewById(R.id.tv_error);
        et_content.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                Pattern p = Pattern.compile(REG);
                String content = et_content.getText().toString();
                Matcher m = p.matcher(content);
                if (content.length() > 6) {
                    String substring = content.substring(0, 6);
                    et_content.setText(substring);
                    et_content.setSelection(substring.length());
                    /*errorTv.setText("最多展示6个字符");
                    errorTv.setVisibility(View.VISIBLE);*/
                } else {
                    if (!TextUtils.isEmpty(content) && !m.matches()) {
                        errorTv.setText("不可含特殊字符，请重新输入");
                        errorTv.setVisibility(View.VISIBLE);
                    } else {
                        errorTv.setVisibility(View.GONE);
                    }
                }
            }
        });
        et_content.requestFocus();
    }

    public interface OnSuccessListener {
        void onSuccess(String tag);
    }

}
