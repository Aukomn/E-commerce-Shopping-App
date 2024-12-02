package cn.walmart.app.dialog;

import android.app.Activity;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import cn.walmart.app.R;

/**
 * 问询确认弹框
 */
public class AskDialog extends BaseDialog {

    public AskDialog(@NonNull Activity activity) {
        super(activity,R.style.DialogTheme_Common);
    }

    TextView tvTitle;
    TextView tvContent;
    TextView tvLeft;
    TextView tvRight;

    @NonNull
    @Override
    protected View createContentView() {
        return LayoutInflater.from(activity).inflate(R.layout.dialog_ask, null);
    }

    @Override
    protected void initView() {
        super.initView();
        tvTitle = findViewById(R.id.tv_title);
        tvTitle.setVisibility(View.GONE);
        tvContent = findViewById(R.id.tv_content);
        tvLeft = findViewById(R.id.tv_left);
        tvRight = findViewById(R.id.tv_right);
        tvLeft.setVisibility(View.GONE);
        tvRight.setVisibility(View.GONE);
        tvContent.setVisibility(View.GONE);
        tvContent.setMovementMethod(ScrollingMovementMethod.getInstance());
        View.OnClickListener onClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        };
        tvLeft.setOnClickListener(onClickListener);
        tvRight.setOnClickListener(onClickListener);
    }


    public AskDialog setDialogTitle(CharSequence charSequence) {
        tvTitle.setVisibility(View.VISIBLE);
        tvTitle.setText(charSequence);
        return this;
    }

    public AskDialog setContent(CharSequence charSequence) {
        tvContent.setVisibility(View.VISIBLE);
        tvContent.setText(charSequence);
        return this;
    }

    public AskDialog setLeftText(CharSequence charSequence) {
        tvLeft.setVisibility(View.VISIBLE);
        tvLeft.setText(charSequence);
        return this;
    }

    public AskDialog setRightText(CharSequence charSequence) {
        tvRight.setVisibility(View.VISIBLE);
        tvRight.setText(charSequence);
        return this;
    }

    public AskDialog withLeftClick(View.OnClickListener listener) {
        withLeftClick(listener, true);
        return this;
    }

    public AskDialog withLeftClick(View.OnClickListener listener, boolean dismissWhenClick) {
        findViewById(R.id.tv_left).setOnClickListener(new View.OnClickListener() {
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

    public AskDialog withRightClick(View.OnClickListener listener) {
        withRightClick(listener, true);
        return this;
    }

    public AskDialog withRightClick(View.OnClickListener listener, boolean dismissWhenClick) {
        findViewById(R.id.tv_right).setOnClickListener(new View.OnClickListener() {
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
