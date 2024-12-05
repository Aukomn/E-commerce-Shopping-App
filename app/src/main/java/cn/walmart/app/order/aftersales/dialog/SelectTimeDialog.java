package cn.walmart.app.order.aftersales.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.List;

import cn.walmart.app.R;

public class SelectTimeDialog extends Dialog {
    RecyclerView rv_catalogue;
    RecyclerView rv_catalogue_content;
    Context context;
    SelectTimeAdapter selectTimeAdapter;
    public SelectTimeDialog(@NonNull Context context) {
        super(context);
        this.context = context;
    }
    List<SelectTimeBean.DataDTO.ArriveStoreTimeListDTO> arriveStoreTimeListDTOS;
  public void  setList(List<SelectTimeBean.DataDTO.ArriveStoreTimeListDTO> arriveStoreTimeListDTOS){
        this.arriveStoreTimeListDTOS=arriveStoreTimeListDTOS;
  }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_selecttime);
        rv_catalogue = findViewById(R.id.rv_catalogue);
        rv_catalogue_content = findViewById(R.id.rv_catalogue_content);
        rv_catalogue.setLayoutManager(new LinearLayoutManager(context));
        rv_catalogue_content.setLayoutManager(new LinearLayoutManager(context));
        selectTimeAdapter=new SelectTimeAdapter(R.layout.item_selecttime);
        rv_catalogue_content.setAdapter(selectTimeAdapter);
        selectTimeAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                for(int index=0;index<arriveStoreTimeListDTOS.size();index++){
                    arriveStoreTimeListDTOS.get(index).setCanChoice(false);
                }
                arriveStoreTimeListDTOS.get(i).setCanChoice(false);
                selectTimeAdapter.notifyDataSetChanged();
            }
        });

    }


    @Override
    public void show() {
        super.show();
        selectTimeAdapter.setNewData(arriveStoreTimeListDTOS);
        Window window = getWindow();
        WindowManager.LayoutParams attributes = window.getAttributes();
        attributes.height = WindowManager.LayoutParams.WRAP_CONTENT;
        attributes.width = WindowManager.LayoutParams.MATCH_PARENT;
        attributes.gravity= Gravity.BOTTOM;
        window.setAttributes(attributes);
    }
}
