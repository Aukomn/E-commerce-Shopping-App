package cn.walmart.app.order.aftersales.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;

import cn.walmart.app.R;

public class SelectTimeResultDialog extends Dialog {
    Context context;
    TextView tv;
    public SelectTimeResultDialog(@NonNull Context context) {
        super(context,R.style.AlertDialogStyle);
        this.context = context;
    }
    String result;
    public void  selectTime(String result){
        this.result=result;
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_selecttimeresult);
        tv=findViewById(R.id.tv);
        findViewById(R.id.btn_cancel).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onClickEventLisstion.OnClickEvent(false);
//                dismiss();
            }
        });
        findViewById(R.id.btn_sure).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                dismiss();
                onClickEventLisstion.OnClickEvent(true);

            }
        });
    }
    private OnClickEventLisstion onClickEventLisstion;
    public void setOnEvenOclickListion(OnClickEventLisstion listion ){
        onClickEventLisstion=listion;
    }
    public interface OnClickEventLisstion{
        void OnClickEvent(boolean isOk);
    }
    @Override
    public void show() {
        super.show();
        try {
            tv.setText("取货人员将于"+result+"联系您取货，取货时间选定无法修改");
        }catch (Exception e){
            e.printStackTrace();
        }
        Window window = getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.height = WindowManager.LayoutParams.WRAP_CONTENT;
        attributes.width = WindowManager.LayoutParams.MATCH_PARENT;
        attributes.gravity= Gravity.CENTER;
        window.setAttributes(attributes);
    }
}
