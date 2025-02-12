package cn.walmart.app.wemorder.dialog;

import android.view.View;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import cn.walmart.app.R;
import cn.walmart.app.wemusercenter.dialog.CallServiceTipsPopup;

public class PopupWindowCall extends CallServiceTipsPopup {

    private TextView tv_lianxititle;

    public PopupWindowCall(Fragment context) {
        super(context);
    }


    @Override
    protected void initView() {
        super.initView();
         tv_lianxititle=findViewById(R.id.tv_lianxititle);

    }

    public void update(String typeTitle, String phone){

        switch (typeTitle){
            case "1":
                tv_lianxititle.setText("联系客服");
                break;
            case "2":
                findViewById(R.id.tv_titlevalue).setVisibility(View.GONE);
//                tv_lianxititle.setText("联系骑手");
                tv_lianxititle.setVisibility(View.GONE);
                break;
        }
        tv_call_phone.setText("呼叫 "+phone);
    }
}
