package com.yijiago.ecstore.platform.home.provider;

import android.media.MediaMetadataRetriever;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.RequiresApi;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.kk.taurus.playerbase.assist.OnVideoViewEventHandler;
import com.kk.taurus.playerbase.entity.DataSource;
import com.kk.taurus.playerbase.event.OnPlayerEventListener;
import com.kk.taurus.playerbase.receiver.ReceiverGroup;
import com.kk.taurus.playerbase.widget.BaseVideoView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.VideoInfoBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.video.ControllerCover;
import com.yijiago.ecstore.video.DataInter;
import com.yijiago.ecstore.video.LoadingCover;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.widget.QuickPopup;

import static com.yijiago.ecstore.video.DataInter.ReceiverKey.KEY_CONTROLLER_COVER;
import static com.yijiago.ecstore.video.DataInter.ReceiverKey.KEY_LOADING_COVER;

//首页挂件--视频
public class VideoProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {

    QuickPopup mFullScreenPlayerPopup;
    BaseVideoView mVideoLy;

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_VIDEO;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_video;
    }

    public void stopVideo(){
        if(mVideoLy != null){
            if(mVideoLy.isPlaying()){
                mVideoLy.stop();
            }
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        VideoInfoBean videoInfo = module.getTemplateVariable().getVideoInfo();
        String uri = videoInfo.getUrl();
        String imagsrc = module.getTemplateVariable().getSrc();
        final ImageView startVideoTV = helper.getView(R.id.tv_start_video);
        final ImageView thumbPictureIV = helper.getView(R.id.iv_thumb_picture);

        final ReceiverGroup receiverGroup = new ReceiverGroup();
        receiverGroup.addReceiver(KEY_CONTROLLER_COVER, new ControllerCover(mContext));
        receiverGroup.addReceiver(KEY_LOADING_COVER, new LoadingCover(mContext));

        mVideoLy = helper.getView(R.id.ly_player);
        mVideoLy.setReceiverGroup(receiverGroup);
        mVideoLy.setEventHandler(new OnVideoViewEventHandler() {
            @Override
            public void onAssistHandle(BaseVideoView assist, int eventCode, Bundle bundle) {
                super.onAssistHandle(assist, eventCode, bundle);
                switch (eventCode) {
                    case DataInter.Event.EVENT_CODE_REQUEST_OFF_VOLUME:
                        mVideoLy.setVolume(0f, 0f);
                        break;
                    case DataInter.Event.EVENT_CODE_REQUEST_ON_VOLUME:
                        mVideoLy.setVolume(1f, 1f);
                        break;
                    case DataInter.Event.EVENT_CODE_REQUEST_TOGGLE_SCREEN:
                        mVideoLy.pause();

                        if (!StringUtil.isEmpty(uri)) {
                            fullScreenPlayer(mVideoLy, uri);
                        }
                        break;
                    case DataInter.Event.EVENT_CODE_ERROR_SHOW:
                        mVideoLy.stop();
                        break;
                }
            }
        });
        mVideoLy.setOnPlayerEventListener((eventCode, bundle) -> {
            switch (eventCode) {
                case OnPlayerEventListener.PLAYER_EVENT_ON_VIDEO_RENDER_START:
                    //设置一个背景色，防止不是全屏时，看不清暂停按钮
                    int picHeight = thumbPictureIV.getHeight();
                    if(picHeight > 0){
                        RelativeLayout.LayoutParams lp = new
                                RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT,
                                RelativeLayout.LayoutParams.WRAP_CONTENT);
                        lp.height = picHeight;
                        lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                        mVideoLy.setLayoutParams(lp);
                    }
                    mVideoLy.setBackgroundColor(mContext.getColor(R.color.color_cccccc));
                    break;
                case OnPlayerEventListener.PLAYER_EVENT_ON_PLAY_COMPLETE:
                    startVideoTV.setVisibility(View.VISIBLE);
                    break;
            }
        });

        Glide.with(mContext).load(imagsrc).into(thumbPictureIV);
        thumbPictureIV.setVisibility(View.VISIBLE);
        startVideoTV.setVisibility(View.VISIBLE);

        if (!StringUtil.isEmpty(uri)) {
            Observable.just(uri)
                    .map(url -> {
                        HashMap<String, String> headers = new HashMap<>();
                        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
                        mmr.setDataSource(url, headers);
                        String duration = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);

                        return Long.parseLong(duration);
                    })
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(aLong -> {
                    });
        }

        startVideoTV.setVisibility(View.VISIBLE);
        startVideoTV.setOnClickListener(v -> {
            thumbPictureIV.setVisibility(View.GONE);
            startVideoTV.setVisibility(View.GONE);

            if (!StringUtil.isEmpty(uri)) {
                mVideoLy.setDataSource(new DataSource(uri));
            }
            mVideoLy.start();
        });
    }

    private void fullScreenPlayer(BaseVideoView targetVideo, String resourceUrl) {
        if (mFullScreenPlayerPopup != null && mFullScreenPlayerPopup.isShowing()) {
            mFullScreenPlayerPopup.dismiss();
            return;
        }

        mFullScreenPlayerPopup = QuickPopupBuilder.with(mContext)
                .contentView(R.layout.layout_full_screen_player)
                .config(new QuickPopupConfig()
                        .withClick(R.id.iv_exit_full_player, null, true)
                        .dismissListener(new BasePopupWindow.OnDismissListener() {
                            @Override
                            public void onDismiss() {
                                BaseVideoView videoLy = mFullScreenPlayerPopup.findViewById(R.id.ly_player_container);

                                targetVideo.rePlay(videoLy.getCurrentPosition());

                                videoLy.stop();
                                videoLy.stopPlayback();
                            }
                        })
                )
                .show();

        final ReceiverGroup receiverGroup = new ReceiverGroup();
        receiverGroup.addReceiver(KEY_CONTROLLER_COVER, new ControllerCover(mContext));
        receiverGroup.addReceiver(KEY_LOADING_COVER, new LoadingCover(mContext));
        receiverGroup.getGroupValue().putBoolean(DataInter.Key.KEY_CONTROLLER_SCREEN_SWITCH_STATE, false);

        final BaseVideoView videoLy = mFullScreenPlayerPopup.findViewById(R.id.ly_player_container);
        videoLy.setReceiverGroup(receiverGroup);
        videoLy.setEventHandler(new OnVideoViewEventHandler() {
            @Override
            public void onAssistHandle(BaseVideoView assist, int eventCode, Bundle bundle) {
                super.onAssistHandle(assist, eventCode, bundle);
                switch (eventCode) {
                    case DataInter.Event.EVENT_CODE_REQUEST_OFF_VOLUME:
                        videoLy.setVolume(0f, 0f);
                        break;
                    case DataInter.Event.EVENT_CODE_REQUEST_ON_VOLUME:
                        videoLy.setVolume(1f, 1f);
                        break;
                    case DataInter.Event.EVENT_CODE_REQUEST_TOGGLE_SCREEN:
                        mFullScreenPlayerPopup.dismiss();
                        break;
                    case DataInter.Event.EVENT_CODE_ERROR_SHOW:
                        videoLy.stop();
                        break;
                }
            }
        });
        videoLy.setOnPlayerEventListener((eventCode, bundle) -> {
            switch (eventCode) {
                case OnPlayerEventListener.PLAYER_EVENT_ON_PLAY_COMPLETE:
                    videoLy.rePlay(0);
                    break;
            }
        });
        videoLy.setDataSource(new DataSource(resourceUrl));
        videoLy.start(targetVideo.getCurrentPosition());
    }


}
