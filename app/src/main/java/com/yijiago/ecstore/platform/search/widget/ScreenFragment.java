package com.yijiago.ecstore.platform.search.widget;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.lxj.xpopup.XPopup;
import com.lxj.xpopup.core.BasePopupView;
import com.lxj.xpopup.enums.PopupPosition;
import com.yijiago.ecstore.R;

//右边分类
public class ScreenFragment extends LinearLayout implements View.OnClickListener{

    private HomeScreenPopupItem screenPopup;

    //综合 分类 距离 店铺 筛选
    private TextView sort_all, category, distance,sort_price,sort_screen;

    private ImageView iv_all_class_state;


    public ScreenFragment(Context context) {
        super(context);
    }

    public ScreenFragment(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public ScreenFragment(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setScreenPopup(HomeScreenPopupItem screenPopup) {
        this.screenPopup = screenPopup;
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();


        sort_all = findViewById(R.id.sort_all);
        category = findViewById(R.id.category);
        distance = findViewById(R.id.distance);
        sort_price = findViewById(R.id.sort_price);
        sort_screen = findViewById(R.id.sort_screen);
        iv_all_class_state = findViewById(R.id.iv_all_class_state);

        findViewById(R.id.sort_all).setOnClickListener(this);
        findViewById(R.id.category).setOnClickListener(this);
        findViewById(R.id.distance).setOnClickListener(this);
        findViewById(R.id.sort_price).setOnClickListener(this);
        findViewById(R.id.sort_screen).setOnClickListener(this);


    }


    //当前点击的按钮
    private int currentClick;

    @Override
    public void onClick(View view) {

        int id = view.getId();
        switch (id){
            case R.id.sort_all :
                popup(R.id.sort_all);
                break;
            case R.id.category :
                popup2(R.id.category);
                break;
            case R.id.sort_screen :
                onClickScreen(view);
                break;

        }

    }

    private void popup(int clickId) {
        if(currentClick == clickId){
            screenPopup.setVisibility(GONE);
            currentClick = 0;//隐藏时，将点击显示的clickId重置
        }else {
            currentClick = clickId;
            screenPopup.setVisibility(VISIBLE);
            screenPopup.update();
        }
        ObjectAnimator.ofFloat(iv_all_class_state, "rotation", 0f, 180f)
                .setDuration(400)
                .start();
    }
    private void popup2(int clickId) {
        if(currentClick == clickId){
            screenPopup.setVisibility(GONE);
            currentClick = 0;//隐藏时，将点击显示的clickId重置
        }else {
            currentClick = clickId;
            screenPopup.setVisibility(VISIBLE);
            screenPopup.update2();
        }
    }

    //筛选弹框View
    private BasePopupView mScreenClassesPopup;
    //选择筛选
    private void onClickScreen(View v){


        CustomDrawerPopupView drawerPopupView = new CustomDrawerPopupView(getContext());

        if (mScreenClassesPopup != null && mScreenClassesPopup.isShown()) {

            mScreenClassesPopup.dismiss();
        } else {
            mScreenClassesPopup = new XPopup.Builder(getContext())
                    .popupPosition(PopupPosition.Right)//右边
                    .hasStatusBarShadow(false) //启用状态栏阴影
                    .asCustom(drawerPopupView)
                    .show();

        }

    }
}
