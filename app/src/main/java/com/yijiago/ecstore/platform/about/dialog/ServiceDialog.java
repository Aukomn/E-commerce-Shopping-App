package com.yijiago.ecstore.platform.about.dialog;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.dialog.BottomDialog;

public class ServiceDialog extends BottomDialog {

    public ServiceDialog(@NonNull Activity activity) {
        super(activity);
    }

    @NonNull
    @Override
    protected View createContentView() {
        View view= LayoutInflater.from(activity).inflate(R.layout.dialog_service,null);
        return view;
    }
}
