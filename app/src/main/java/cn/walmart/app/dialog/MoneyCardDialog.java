package cn.walmart.app.dialog;

import android.app.Activity;
import android.text.method.ScrollingMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import cn.walmart.app.R;

/**
 * 省钱卡到账弹框
 */
public class MoneyCardDialog extends BaseDialog {

    public MoneyCardDialog(@NonNull Activity activity) {
        super(activity);
    }

    TextView tvTitle;
    TextView tvContent;
    TextView tvLeft;
    TextView tvRight;

    @NonNull
    @Override
    protected View createContentView() {
        return LayoutInflater.from(activity).inflate(R.layout.dialog_money_card_get, null);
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


    public MoneyCardDialog withLeftClick(View.OnClickListener listener) {
        withLeftClick(listener, true);
        return this;
    }

    public MoneyCardDialog withLeftClick(View.OnClickListener listener, boolean dismissWhenClick) {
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

    public MoneyCardDialog withRightClick(View.OnClickListener listener) {
        withRightClick(listener, true);
        return this;
    }

    public MoneyCardDialog withRightClick(View.OnClickListener listener, boolean dismissWhenClick) {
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
