package cn.walmart.app.base;

import android.content.Context;

import androidx.lifecycle.ViewModel;

import cn.walmart.app.utils.DialogUtil;

public class BaseViewModel extends ViewModel {
    public void showLoading(Context context){
        DialogUtil.showYJGLoadingDialog(context);
    }

    public void hideLoading(){
        DialogUtil.dismissYJGLoadingDialog();
    }
}
