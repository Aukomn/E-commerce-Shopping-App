package cn.walmart.app.wemother.goods.detail.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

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

    @Override
    public int getLayoutId() {
        return R.layout.goods_control_video_layout;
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
    public void setNeedMute(){//设置静音
        getGSYVideoManager().getPlayer().setNeedMute(true);
    }
    public void start(){
        getGSYVideoManager().start();
    }
    public void pause(){
        getGSYVideoManager().pause();
    }

    public void stop(){
        getGSYVideoManager().stop();

    }
}
