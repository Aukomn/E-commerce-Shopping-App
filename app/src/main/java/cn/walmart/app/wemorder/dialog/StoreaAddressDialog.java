package cn.walmart.app.wemorder.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import cn.walmart.app.R;
import cn.walmart.app.wemorder.order.platform.bean.ShopMessageDataBean;

//dialog_storeaaddress
public class StoreaAddressDialog  extends Dialog {
    Context context;
    ShopMessageDataBean.DataDTO dataDTO;
   public void setdata(ShopMessageDataBean.DataDTO dataDTO){
       this.dataDTO=dataDTO;
   }
    public StoreaAddressDialog(@NonNull Context context) {
        super(context,R.style.AlertDialogStyle);
        this.context = context;
    }

    TextView tv_main2,tv_main4,tv_main6;
    ImageView iv_close;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_storeaaddress);
        tv_main2=findViewById(R.id.tv_main2);
        tv_main4=findViewById(R.id.tv_main4);
        tv_main6=findViewById(R.id.tv_main6);
        iv_close=findViewById(R.id.iv_close);
        iv_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
    }
    @Override
    public void show() {
        super.show();
        try {
            tv_main2.setText(dataDTO.storeName);
            tv_main4.setText(dataDTO.detailAddress);
            tv_main6.setText(dataDTO.contactMobileNo);
        }catch (Exception e){
            e.printStackTrace();
            Log.v("--->show","Exception="+e.getMessage());
        }
        Window window = getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.height = WindowManager.LayoutParams.WRAP_CONTENT;
        attributes.width = WindowManager.LayoutParams.MATCH_PARENT;
        attributes.gravity= Gravity.BOTTOM;
        window.setAttributes(attributes);
    }
}
