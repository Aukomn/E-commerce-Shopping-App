package cn.walmart.app.group.widget;

import android.content.Context;
import android.media.MediaMetadataRetriever;
import android.os.Build;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.kk.taurus.playerbase.entity.DataSource;
import com.kk.taurus.playerbase.event.OnPlayerEventListener;
import com.kk.taurus.playerbase.receiver.ReceiverGroup;
import com.kk.taurus.playerbase.widget.BaseVideoView;

import cn.walmart.app.R;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.listener.OnBannerListener;
import com.youth.banner.listener.OnPageChangeListener;

import java.util.HashMap;
import java.util.List;

import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;

//联盛团banner
public class BannerRelativeLayoutView extends RelativeLayout {

    public interface OnBannerRelativeLayoutViewClickListener {
        void onBannerClick(int position, GoodsBannerBean data);
    }

    private OnBannerRelativeLayoutViewClickListener listener;

    public void setListener(
            OnBannerRelativeLayoutViewClickListener listener) {
        this.listener = listener;
    }

    private SupportFragment fragment;
    private Banner mBannerLy;
    private BaseVideoView currVideo;
    private LinearLayout currPlay;
    private int currPos = -1;
    private boolean isStart;
    int videoPicHeight;

    public BannerRelativeLayoutView(@NonNull Context context) {
        super(context);
    }

    public BannerRelativeLayoutView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public BannerRelativeLayoutView(@NonNull Context context, @Nullable AttributeSet attrs,
                                    int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
    }


    public void setMultiItem(BaseViewHolderExt helper, List<GoodsBannerBean> item,
                             SupportFragment fragment, int picHeight) {
        this.fragment = fragment;
        this.videoPicHeight = picHeight;
        mBannerLy = helper.getView(R.id.ly_banner);
        TextView indicate = helper.getView(R.id.tv_indicator);
        TextView videoView = helper.getView(R.id.tv_video);
        if (item == null || item.size() == 0) {
            mBannerLy.setVisibility(View.GONE);
            return;
        }
        setIndicate(1, item, indicate, videoView);

        BannerItemAdapter mBannerAdapter = new BannerItemAdapter(item);
        mBannerAdapter.setOnBannerListener(new OnBannerListener<GoodsBannerBean>() {
            @Override
            public void OnBannerClick(GoodsBannerBean data, int position) {
//                ToastUtil.alert(fragment.getContext(), "position:" + position + "  " + data.pictureUrl);
                if (listener != null) {
                    listener.onBannerClick(position, data);
                }
            }
        });
        mBannerLy.addOnPageChangeListener(new OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset,
                                       int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                setIndicate(position, item, indicate, videoView);
                if (currPos != position && isStart) {
                    isStart = false;
                    if (currVideo != null) {
                        currVideo.stop();
                        if (currPlay != null) {
                            currPlay.setVisibility(VISIBLE);
                        }
                    }
                }
                mBannerLy.isAutoLoop(true);
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

        mBannerLy.setVisibility(View.VISIBLE);
        mBannerLy.setAdapter(mBannerAdapter);

    }

    private void setIndicate(int position, List<GoodsBannerBean> list, TextView indicate,
                             TextView videoView) {
        if (list.get(position).isVideo) {
            videoView.setVisibility(View.VISIBLE);
        } else {
            videoView.setVisibility(View.GONE);
        }
        StringBuilder builder = new StringBuilder();
        builder.append("图(").append(position + 1).append("/").append(list.size()).append(")");
        indicate.setText(builder.toString());
    }

    class BannerItemAdapter extends BannerAdapter<GoodsBannerBean, BaseViewHolderExt> {

        public BannerItemAdapter(List<GoodsBannerBean> datas) {
            super(datas);
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(getContext(), R.layout.image_item, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, GoodsBannerBean data, int position,
                               int size) {
            holder.loadImage(R.id.iv_banner_picture, getContext(), data.pictureUrl);
            String uri = data.videoUrl;
            TextView startVideoTV = holder.getView(R.id.tv_play);
            RelativeLayout rl_item = holder.getView(R.id.rl_item);
            LinearLayout startVideoLL = holder.getView(R.id.ll_play);
            ImageView pic = holder.getView(R.id.iv_banner_picture);
            BaseVideoView mVideoLy = holder.getView(R.id.ly_player);
            pic.setVisibility(View.VISIBLE);
            final ReceiverGroup receiverGroup = new ReceiverGroup();
            mVideoLy.setReceiverGroup(receiverGroup);
            mVideoLy.setOnPlayerEventListener((eventCode, bundle) -> {
                switch (eventCode) {
                    case OnPlayerEventListener.PLAYER_EVENT_ON_PLAY_COMPLETE:
                        if (!TextUtils.isEmpty(data.videoUrl)) {
                            startVideoLL.setVisibility(View.VISIBLE);
                            mBannerLy.isAutoLoop(true);
                        }
                        break;
                }
            });

            LayoutParams layoutParams = new
                    LayoutParams(LayoutParams.MATCH_PARENT,
                                 LayoutParams.WRAP_CONTENT);
            layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT;
            layoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT;
            pic.setLayoutParams(layoutParams);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                rl_item.setBackgroundColor(fragment.getContext().getColor(R.color.color_white));
            }

            if (!TextUtils.isEmpty(data.videoUrl)) {

                if (videoPicHeight > 0) {
                    LayoutParams lp = new
                            LayoutParams(LayoutParams.MATCH_PARENT,
                                         LayoutParams.WRAP_CONTENT);
                    lp.addRule(RelativeLayout.CENTER_VERTICAL);
                    lp.height = videoPicHeight;
                    lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                    pic.setLayoutParams(lp);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        rl_item.setBackgroundColor(
                                fragment.getContext().getColor(R.color.color_black));
                    }
                }

                //startVideoTV.setText(TextUtils.isEmpty(data.playTime) ? "播放":data.playTime);
//                mVideoLy.setEventHandler(new OnVideoViewEventHandler() {
//                    @Override
//                    public void onAssistHandle(BaseVideoView assist, int eventCode, Bundle bundle) {
//                        super.onAssistHandle(assist, eventCode, bundle);
//                        switch (eventCode) {
//                            case InterEvent.CODE_REQUEST_PAUSE:
//                                mBannerLy.isAutoLoop(true);
//                                startVideoLL.setVisibility(View.VISIBLE);
//                                break;
//                            case DataInter.Event.EVENT_CODE_REQUEST_OFF_VOLUME:
//                                mVideoLy.setVolume(0f, 0f);
//                                break;
//                            case DataInter.Event.EVENT_CODE_REQUEST_ON_VOLUME:
//                                mVideoLy.setVolume(1f, 1f);
//                                break;
//                            case DataInter.Event.EVENT_CODE_REQUEST_TOGGLE_SCREEN:
//    //                            mVideoLy.pause();
//
//    //                            fullScreenPlayer(mVideoLy, uri);
//                                break;
//                            case DataInter.Event.EVENT_CODE_ERROR_SHOW:
//                                mVideoLy.stop();
//                                break;
//                        }
//                    }
//                });

                Observable.just(uri)
                          .map(url -> {
                              String duration = "0";
                              try {
                                  HashMap<String, String> headers = new HashMap<>();
                                  MediaMetadataRetriever mmr = new MediaMetadataRetriever();
                                  mmr.setDataSource(url, headers);
                                  duration = mmr.extractMetadata(
                                          MediaMetadataRetriever.METADATA_KEY_DURATION);
                              } catch (Exception e) {
                                  e.printStackTrace();
                              }

                              return Long.parseLong(duration);
                          })
                          .subscribeOn(Schedulers.io())
                          .observeOn(AndroidSchedulers.mainThread())
                          .subscribe(aLong -> {
                          });
                startVideoLL.setVisibility(TextUtils.isEmpty(data.videoUrl) ? GONE : View.VISIBLE);
                startVideoLL.setOnClickListener(v -> {
                    startVideoLL.setVisibility(View.GONE);
                    mVideoLy.setVisibility(View.VISIBLE);
                    pic.setVisibility(View.GONE);
                    if (mVideoLy != null) {
                        mVideoLy.stop();
                    }
                    isStart = true;
                    mBannerLy.isAutoLoop(false);
                    mVideoLy.setDataSource(new DataSource(uri));
                    mVideoLy.start();
                    currVideo = mVideoLy;
                    currPlay = startVideoLL;
                    currPos = position;
                });
            } else {
                Log.e("ffff-------",
                      "position:" + position + "  size:" + size + "  data:" + data.videoUrl);
                startVideoLL.setVisibility(View.GONE);
                mVideoLy.setVisibility(View.GONE);

            }
            Log.e("ffff", "position:" + position + "  size:" + size + "  data:" + data.videoUrl);

        }
    }

    public void stopVideo() {
        if (currVideo != null) {
            if (currVideo.isPlaying()) {
                currVideo.stop();
            }
        }
    }


}
