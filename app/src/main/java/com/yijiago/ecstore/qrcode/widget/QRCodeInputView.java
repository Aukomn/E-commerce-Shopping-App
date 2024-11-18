package com.yijiago.ecstore.qrcode.widget;

import android.content.Context;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.AttributeSet;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.ColorUtil;
import com.yijiago.ecstore.utils.SizeUtil;
import com.yijiago.ecstore.widget.drawable.CornerBorderDrawable;

//二维码扫码输入框
public class QRCodeInputView extends FrameLayout {

    //输入框
    private EditText mEditText;

    //切换按钮
    private TextView mChangeTextView;

    //确定按钮
    private TextView mConfirmTextView;

    public QRCodeInputView(@NonNull Context context) {
        super(context);
    }

    public QRCodeInputView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public QRCodeInputView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        TextView textView = findViewById(R.id.tip);
        SpannableStringBuilder builder = new SpannableStringBuilder("请输入要添加的券/码");
        builder.setSpan(new ForegroundColorSpan(ContextCompat.getColor(getContext(), R.color.color_ff101b)), 7,
                builder.length(),
                Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        textView.setText(builder);

        mEditText = findViewById(R.id.edit_text);
        mChangeTextView = findViewById(R.id.change);
        mConfirmTextView = findViewById(R.id.confirm);


        CornerBorderDrawable.setDrawable(mConfirmTextView, SizeUtil.pxFormDip(15, getContext()), ColorUtil
                .whitePercentColor(0, 0.7f));
        CornerBorderDrawable.setDrawable(mChangeTextView, SizeUtil.pxFormDip(15, getContext()), ColorUtil
                .whitePercentColor(0, 0.7f));
    }

    public EditText getEditText() {
        return mEditText;
    }

    public TextView getChangeTextView() {
        return mChangeTextView;
    }

    public TextView getConfirmTextView() {
        return mConfirmTextView;
    }
}
