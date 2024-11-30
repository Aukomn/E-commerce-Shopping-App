package cn.walmart.app.popup;

import android.content.Context;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.Animation;
import android.widget.EditText;
import android.widget.TextView;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.walmart.app.R;
import cn.walmart.app.widget.StateButton;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

/**
 * 增加自定义地址标签
 */
public class DiyAddressTagPopup extends BasePopupWindow {

    TextView cancel, errorTv;
    StateButton confirm;
    OnSuccessListener onSuccessListener;
    EditText et_content;

    public DiyAddressTagPopup(Context context) {
        super(context);
        initViews();
    }

    public void setOnSuccessListener(OnSuccessListener onSuccessListener) {
        this.onSuccessListener = onSuccessListener;
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_diy_address_tag);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(true);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(false);
    }

    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.cancel:
                    dismiss();
                    break;
                case R.id.confirm:
                    if (et_content != null) {
                        String tag = et_content.getText().toString();
                        if (!TextUtils.isEmpty(tag)) {
                            onSuccessListener.onSuccess(tag);
                            dismiss();
                        }
                    }
                    break;
            }
        }
    };

    //限制只能输入中文，英文，数字
    InputFilter typeFilter = new InputFilter() {
        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            Pattern p = Pattern.compile("[0-9a-zA-Z|\u4e00-\u9fa5]+");
            Matcher m = p.matcher(source.toString());
            if (!m.matches()) return "";
            return null;
        }
    };

    private void initViews() {

        cancel = findViewById(R.id.cancel);
        confirm = findViewById(R.id.confirm);
        cancel.setOnClickListener(onClickListener);
        confirm.setOnClickListener(onClickListener);
        et_content = findViewById(R.id.et_content);
        errorTv = findViewById(R.id.tv_error);
        et_content.setFilters(new InputFilter[]{typeFilter, new InputFilter.LengthFilter(10)});
        et_content.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String content = et_content.getText().toString();
                confirm.setEnabled(!TextUtils.isEmpty(content));
            }
        });

    }

    public interface OnSuccessListener {
        void onSuccess(String tag);
    }

}
