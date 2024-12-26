package cn.walmart.app.wemwidget.dialog;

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
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.order.aftersales.dialog.SelectTimeAdapter;
import cn.walmart.app.order.aftersales.dialog.SelectTimeBean;
import cn.walmart.app.utils.ToastUtil;

public class SelectTimeDialog extends Dialog {
   TextView tv;
    RecyclerView rv_catalogue_content;
    Context context;
    AppCompatButton sb_sure;
    SelectTimeAdapter selectTimeAdapter;
    SelectTime selectTime;
    ImageView iv_close;
    int postion=0;
    public void  selectTime( SelectTime selectTime){
        this.selectTime=selectTime;
    }
    public SelectTimeDialog(@NonNull Context context) {
        super(context,R.style.AlertDialogStyle);
        this.context = context;
    }
    List<SelectTimeBean.DataDTO.ArriveStoreTimeListDTO> arriveStoreTimeListDTOS;
    public String time;
  public void  setList(List<SelectTimeBean.DataDTO.ArriveStoreTimeListDTO> arriveStoreTimeListDTOS,String time){
        this.arriveStoreTimeListDTOS=arriveStoreTimeListDTOS;
        this.time=time;
  }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_selecttime);
        tv = findViewById(R.id.tv);
        iv_close= findViewById(R.id.iv_close);
        sb_sure = findViewById(R.id.sb_sure);
        rv_catalogue_content = findViewById(R.id.rv_catalogue_content);
        rv_catalogue_content.setLayoutManager(new LinearLayoutManager(context));
        selectTimeAdapter=new SelectTimeAdapter();
        rv_catalogue_content.setAdapter(selectTimeAdapter);
        selectTimeAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {

                try {
                    // 获取当前时间
                    Calendar calendar = Calendar.getInstance();
                    Date currentTime = calendar.getTime();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    Date   anotherTime = sdf.parse(arriveStoreTimeListDTOS.get(i).getTimeList().get(1));
//                    Log.d("===选择时间==","==="+arriveStoreTimeListDTOS.get(i).getTimeList().get(1));
                    int result = currentTime.compareTo(anotherTime);
                    if(result < 0) {
                        for(int index=0;index<arriveStoreTimeListDTOS.size();index++){
                            arriveStoreTimeListDTOS.get(index).setXZcanChoice(false);
                        }
                        postion=i;
                        arriveStoreTimeListDTOS.get(i).setXZcanChoice(true);
                        selectTimeAdapter.notifyDataSetChanged();
                    } else{
                        ToastUtil.alertCenter(App.getInstance(), "选择时间不能小于当前时间");
                    }
                } catch (ParseException e) {
                    throw new RuntimeException(e);
                }

            }
        });
        iv_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        sb_sure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SelectTimeBean.DataDTO.ArriveStoreTimeListDTO dto=  arriveStoreTimeListDTOS.get(postion);
                if(dto.getXZcanChoice()){
                    selectTime.selectime(dto.getTimeList());
                    dismiss();
                }else {
                    ToastUtil.alertCenter(App.getInstance(), "请选择选择取货时间");
                }

            }
        });
    }
    @Override
    public void show() {
        super.show();
        try {
            tv.setText(time);
            selectTimeAdapter.setNewData(arriveStoreTimeListDTOS);
        }catch (Exception e){
            e.printStackTrace();
        }
        Window window = getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.height = WindowManager.LayoutParams.WRAP_CONTENT;
        attributes.width = WindowManager.LayoutParams.MATCH_PARENT;
        attributes.gravity= Gravity.BOTTOM;
        window.setAttributes(attributes);
    }
    public interface  SelectTime{
      void selectime(List<String> s);
    }
}
