package cn.walmart.app.home.decoration.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.scwang.smart.refresh.layout.api.RefreshHeader;
import com.scwang.smart.refresh.layout.simple.SimpleComponent;

import cn.walmart.app.R;

public class HomeDcRefreshHeader extends SimpleComponent implements RefreshHeader {

    public HomeDcRefreshHeader(Context context) {
        this(context, null);
    }

    public HomeDcRefreshHeader(Context context, AttributeSet attrs) {
        super(context, attrs, 0);
        init();
    }

    private void init() {
        View.inflate(getContext(), R.layout.hyper_view_refresh_header, this);
        ImageView loadingBody = findViewById(R.id.iv_loading_body);
        Glide.with(loadingBody).asGif().load(R.mipmap.gif_loading).into(loadingBody);
    }


}
