package com.yijiago.ecstore.base;

import android.content.Context;

import androidx.lifecycle.ViewModel;

import com.yijiago.ecstore.utils.DialogUtil;

public class BaseViewModel extends ViewModel {
    public void showLoading(Context context){
        DialogUtil.showYJGLoadingDialog(context);
    }

    public void hideLoading(){
        DialogUtil.dismissYJGLoadingDialog();
    }
}
