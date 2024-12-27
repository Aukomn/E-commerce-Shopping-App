package cn.walmart.app.wemwidget.dialog;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;

import cn.walmart.app.R;

/**
 * 问询确认弹框
 */
public class AskDialog extends Dialog {

    private CharSequence titleText;
    private CharSequence contentText;
    private CharSequence leftBtnText;
    private CharSequence rightBtnText;
    private ClickListener leftClicklistener;
    private ClickListener rightClickListener;

    public AskDialog(@NonNull Activity activity) {
        super(activity, R.style.DialogTheme_Common);
    }

    TextView tvTitle;
    TextView tvContent;
    TextView tvLeft;
    TextView tvRight;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_ask);
        getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        WindowManager.LayoutParams params = getWindow().getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        getWindow().setAttributes(params);
        setCanceledOnTouchOutside(false);
        initView();
    }

    protected void initView() {
        tvTitle = findViewById(R.id.tv_title);
        tvTitle.setVisibility(View.GONE);
        tvContent = findViewById(R.id.tv_content);
        tvLeft = findViewById(R.id.tv_left);
        tvRight = findViewById(R.id.tv_right);
        tvLeft.setVisibility(View.GONE);
        tvRight.setVisibility(View.GONE);
        tvContent.setVisibility(View.GONE);
        tvContent.setMovementMethod(ScrollingMovementMethod.getInstance());
        setTextView(titleText, tvTitle);
        setTextView(contentText, tvContent);
        setTextView(leftBtnText, tvLeft);
        setTextView(rightBtnText, tvRight);
        tvLeft.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (leftClicklistener != null) {
                    leftClicklistener.onClick(AskDialog.this);
                } else {
                    dismiss();
                }

            }
        });
        tvRight.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (rightClickListener != null) {
                    rightClickListener.onClick(AskDialog.this);
                } else {
                    dismiss();
                }
            }
        });
    }

    private void setTextView(CharSequence text, TextView tv) {
        if (!TextUtils.isEmpty(text)) {
            tv.setVisibility(View.VISIBLE);
            tv.setText(text);
        }
    }


    public AskDialog setDialogTitle(CharSequence charSequence) {
        titleText = charSequence;
        return this;
    }

    public AskDialog setContent(CharSequence charSequence) {
        contentText = charSequence;
        return this;
    }

    public AskDialog setLeftText(CharSequence charSequence) {
        leftBtnText = charSequence;
        return this;
    }

    public AskDialog setRightText(CharSequence charSequence) {
        rightBtnText = charSequence;
        return this;
    }

    public AskDialog withLeftClick(ClickListener listener) {
        leftClicklistener = listener;
        return this;
    }

    public AskDialog withRightClick(ClickListener listener) {
        rightClickListener = listener;
        return this;
    }

    public interface ClickListener {
        void onClick(Dialog dialog);
    }


}
