package cn.walmart.app.wemwidget.recyclerview;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.scwang.smartrefresh.layout.api.RefreshFooter;
import com.scwang.smartrefresh.layout.api.RefreshKernel;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.constant.RefreshState;
import com.scwang.smartrefresh.layout.constant.SpinnerStyle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import cn.walmart.app.R;

public class CategoryRefreshNextFooter extends LinearLayout implements RefreshFooter {
    private TextView mTextView;
    private final String loadingFinsh = "加载完成";
    protected boolean mNoMoreData = false;
    ImageView mRefreshGifIV;

    public CategoryRefreshNextFooter(Context context) {
        super(context);
        initView(context);
    }

    public CategoryRefreshNextFooter(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public CategoryRefreshNextFooter(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    private void initView(Context context) {
        LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = layoutInflater.inflate(R.layout.layout_refresh_category_next_footer, this);
        mTextView = view.findViewById(R.id.tv_state);
        mRefreshGifIV = findViewById(R.id.iv_refresh);
//        mTextView.setTextColor(Color.parseColor("#808080"));
    }

    /**
     * 设置数据全部加载完成，将不能再次触发加载功能
     */
    @Override
    public boolean setNoMoreData(boolean noMoreData) {
        Log.i("zm123","setNoMoreData mNoMoreData"+mNoMoreData+" noMoreData:"+noMoreData);
        if (mNoMoreData != noMoreData) {
            mNoMoreData = noMoreData;
            if (noMoreData) {
                mTextView.setText("已经滑到底了");
            }
        }
        return true;
    }

    @NonNull
    @Override
    public View getView() {
        return this;
    }

    @Override
    public SpinnerStyle getSpinnerStyle() {
        return SpinnerStyle.Translate;//指定为平移，不能null
    }

    @Override
    public void setPrimaryColors(int... colors) {

    }

    @Override
    public void onInitialized(@NonNull RefreshKernel kernel, int height, int maxDragHeight) {

    }

    @Override
    public void onMoving(boolean isDragging, float percent, int offset, int height, int maxDragHeight) {
    }

    @Override
    public void onReleased(@NonNull RefreshLayout refreshLayout, int height, int maxDragHeight) {
        if (mNoMoreData) {
        }
    }

    @Override
    public void onStartAnimator(@NonNull RefreshLayout refreshLayout, int height, int maxDragHeight) {
        if (mNoMoreData) {
        }
    }

    @Override
    public int onFinish(@NonNull RefreshLayout refreshLayout, boolean success) {
        if (mNoMoreData) return 500;
        mTextView.setText(loadingFinsh);
        return 0;//延迟500毫秒之后再弹回
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
    }

    @Override
    public void onHorizontalDrag(float percentX, int offsetX, int offsetMax) {

    }

    @Override
    public boolean isSupportHorizontalDrag() {
        return false;
    }

    @Override
    public void onStateChanged(@NonNull RefreshLayout refreshLayout, @NonNull RefreshState oldState, @NonNull RefreshState newState) {
        if (mNoMoreData) return;
        switch (newState) {
            case PullUpToLoad:
                mTextView.setText("上滑加载更多");
                Glide.with(getContext()).load(R.mipmap.gif_loading).fitCenter().into(mRefreshGifIV);
                break;

            case Loading:
                mTextView.setText("加载中");
                Glide.with(getContext()).load(R.mipmap.gif_loading).fitCenter().into(mRefreshGifIV);
                break;

            case ReleaseToLoad:
//                mTextView.setText("已经滑到底了");
                break;
        }
    }
}
