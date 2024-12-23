package cn.walmart.app.order.aftersales.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.time.LocalDate;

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
        Log.d("===result==","=="+result);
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
            LocalDate localDate=LocalDate.now();
            LocalDate  tomorrow=  localDate.plusDays(1);
            String datatime=result.split(" ")[0];
            String datatimeHour=result.split(" ")[1];

            String startime=datatimeHour.split("-")[0];
            String endtime=datatimeHour.split("-")[1];

//            String endtime1=result.split(" ")[1].split("-")[0];
//            String endtime2=result.split(" ")[1].split("-")[1];
            String startimeD=startime.split(":")[0]+":"+startime.split(":")[1];

            String endtimeD=endtime.split(":")[0]+":"+endtime.split(":")[1];
            String TimeContent="";
            if(localDate.toString().equals(datatime)){
                TimeContent="今天"+startimeD+"-"+endtimeD;
            }else if(tomorrow.toString().equals(datatime)){
                TimeContent="明天"+startimeD+"-"+endtimeD;
            }else {
                TimeContent=result.split(" ")[0]+startimeD+"-"+endtimeD;
            }
            String htmlTime="取货人员将于"+"<font color='#0787F3'>"+TimeContent+ "</font>"+"联系您取货，取货时间选定无法修改";
            tv.setText(Html.fromHtml(htmlTime));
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
