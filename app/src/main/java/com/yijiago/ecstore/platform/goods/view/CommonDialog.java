package com.yijiago.ecstore.platform.goods.view;

import android.app.Dialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.databinding.DialogCommonBinding;

public class CommonDialog extends Dialog {
    private String title = "";
    private String content = "";

    public CommonDialog setTitle(String title) {
        this.title = title;
        return this;
    }

    public CommonDialog setContent(String content) {
        this.content = content;
        return this;
    }

    public CommonDialog(@NonNull Context context) {
        super(context, R.style.bottomDialog);
        DialogCommonBinding binding = DialogCommonBinding.inflate(LayoutInflater.from(getContext()));
        setContentView(binding.getRoot());
        setCancelable(false);
        Window window = getWindow();
        if (window != null) {
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        if (!TextUtils.isEmpty(title)) {
            binding.tvTitle.setText(title);
        }
        if (!TextUtils.isEmpty(content)) {
            binding.tvContent.setText(content);
        }
        binding.ivClose.setOnClickListener(view -> dismiss());

    }

    public static CommonDialog newInstance(Context context){
        return new CommonDialog(context);
    }
}
