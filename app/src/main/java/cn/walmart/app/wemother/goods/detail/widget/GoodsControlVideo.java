package cn.walmart.app.wemother.goods.detail.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;

import com.blankj.utilcode.util.NetworkUtils;
import com.shuyu.gsyvideoplayer.listener.GSYSampleCallBack;
import com.shuyu.gsyvideoplayer.video.StandardGSYVideoPlayer;

import cn.walmart.app.R;

public class GoodsControlVideo extends StandardGSYVideoPlayer {

    public GoodsControlVideo(Context context) {
        super(context);
    }

    public GoodsControlVideo(Context context, Boolean fullFlag) {
        super(context, fullFlag);
    }

    public GoodsControlVideo(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public boolean isNeedMute = false;

    @Override
    public int getLayoutId() {
        return R.layout.goods_control_video_layout;
    }

    @Override
    protected void init(Context context) {
        super.init(context);
        ImageView iv_sound = findViewById(R.id.iv_sound);
        iv_sound.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                iv_sound.setImageResource(isNeedMute ? R.mipmap.icon_sound_on : R.mipmap.icon_sound_off);
                isNeedMute = !isNeedMute;
                setNeedMute(isNeedMute);
            }
        });
        setVideoAllCallBack(new GSYSampleCallBack() {

            @Override
            public void onAutoComplete(String url, Object... objects) {
                super.onAutoComplete(url, objects);
                if (!isNeedMute) {
                    stop();
                }
            }
        });
    }

    @Override
    protected void touchSurfaceMoveFullLogic(float absDeltaX, float absDeltaY) {
        super.touchSurfaceMoveFullLogic(absDeltaX, absDeltaY);
        mChangePosition = false;
        mChangeVolume = false;
        mBrightness = false;
    }

    @Override
    protected void setProgressAndTime(long progress, long secProgress, long currentTime, long totalTime, boolean forceChange) {
        super.setProgressAndTime(progress, secProgress, currentTime, totalTime, forceChange);
    }

    @Override
    protected void touchDoubleUp(MotionEvent e) {
        super.touchDoubleUp(e);
    }

    public void start() {
        getGSYVideoManager().start();
    }

    public void pause() {
        getGSYVideoManager().pause();
    }

    public void stop() {
        getGSYVideoManager().stop();

    }

    public void setNeedMute(boolean isNeedMute) {
        getGSYVideoManager().getPlayer().setNeedMute(isNeedMute);

    }
}
