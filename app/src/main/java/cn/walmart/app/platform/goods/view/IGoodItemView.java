package cn.walmart.app.platform.goods.view;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import cn.walmart.app.platform.goods.bean.GoodsDetailBean;

public abstract class IGoodItemView extends LinearLayout {

    public IGoodItemView(Context context) {
        super(context);
    }

    public IGoodItemView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public IGoodItemView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public abstract GoodsDetailBean getData();

    public abstract void setData(GoodsDetailBean data);

}
