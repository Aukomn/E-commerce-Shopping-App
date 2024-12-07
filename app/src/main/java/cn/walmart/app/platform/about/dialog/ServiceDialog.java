package cn.walmart.app.platform.about.dialog;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import cn.walmart.app.R;
import cn.walmart.app.dialog.BottomDialog;

public class ServiceDialog extends BottomDialog {

    public ServiceDialog(@NonNull Activity activity) {
        super(activity);
    }

    @NonNull
    @Override
    protected View createContentView() {
        View view= LayoutInflater.from(activity).inflate(R.layout.dialog_service,null);
        TextView cancel = view.findViewById(R.id.cancel);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        return view;
    }
}
