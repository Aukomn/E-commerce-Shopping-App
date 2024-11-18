package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.activities.bean.LotteryListBean;
import com.yijiago.ecstore.activities.bean.LuckDrawBean;
import com.yijiago.ecstore.activities.view.LuckyPanView;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.ToastUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;

/**
 * @description : 抽奖转盘 - 活动
 */
public class TurntablePopup extends BasePopupWindow {

    private LuckyPanView mLuckyTurntable;
    private ImageView iv_go,iv_poster,iv_close;
    private TextView tv_luck_num;
    private Animation mStartAnimation;
    private Animation mEndAnimation;
    private int mPrizeGrade = 6; //奖品级别，0代表没有
    private int mItemCount = 3;
    private int[] mPrizePosition = {0, 4, 2, 1, 5, 3}; //奖品在转盘中的位置(到达一等奖的距离)

    String[] mStrs = new String[6];
    private Bitmap[] mImgsBitmap = new Bitmap[6];
    Long[] prizeId = new Long[6];
    Bitmap bgBitmap;
    long themeRefId;
    int luckNum;
    String topPoster;
    private BaseFragment mFragment;
    Context context;

    LuckyPrizePopup luckyPrizePopup;
    boolean isRunning;

    public TurntablePopup(BaseFragment mFragment,Context context,String[] mStrs, Bitmap[] mImgsBitmap,
                          Bitmap bgBitmap, long themeRefId, int luckNum, Long[] prizeId, String topPoster) {
        super(context);
        setOutSideDismiss(false);
        this.context = context;
        this.mFragment = mFragment;
        //lotteryThemeWrite();
        if(mStrs.length == 6){
            this.mStrs[4] = mStrs[0];
            this.mStrs[5] = mStrs[1];
            this.mStrs[0] = mStrs[2];
            this.mStrs[1] = mStrs[3];
            this.mStrs[2] = mStrs[4];
            this.mStrs[3] = mStrs[5];
        }
        //this.mStrs = mStrs;
        if(mImgsBitmap.length == 6){
            this.mImgsBitmap[4] = mImgsBitmap[0];
            this.mImgsBitmap[5] = mImgsBitmap[1];
            this.mImgsBitmap[0] = mImgsBitmap[2];
            this.mImgsBitmap[1] = mImgsBitmap[3];
            this.mImgsBitmap[2] = mImgsBitmap[4];
            this.mImgsBitmap[3] = mImgsBitmap[5];
        }
        //this.mImgsBitmap = mImgsBitmap;
        this.bgBitmap = bgBitmap;
        this.themeRefId = themeRefId;
        this.luckNum = luckNum;
        /*if(prizeId.length == 6){
            this.prizeId[4] = prizeId[0];
            this.prizeId[5] = prizeId[1];
            this.prizeId[0] = prizeId[2];
            this.prizeId[1] = prizeId[3];
            this.prizeId[2] = prizeId[4];
            this.prizeId[3] = prizeId[5];
        }*/
        this.prizeId = prizeId;
        this.topPoster = topPoster;
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_circle_turntable);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(true);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(false);
    }

    private void initView() {

        mLuckyTurntable = (LuckyPanView) findViewById(R.id.surface_pan);
        iv_poster = (ImageView) findViewById(R.id.iv_poster);
        iv_close = (ImageView) findViewById(R.id.iv_close);
        mLuckyTurntable.setBgBitmap(bgBitmap);
        mLuckyTurntable.setStrs(mStrs);
        mLuckyTurntable.setImgs(mImgsBitmap);
        iv_go = (ImageView) findViewById(R.id.iv_go);
        tv_luck_num = (TextView) findViewById(R.id.tv_luck_num);
        tv_luck_num.setText(luckNum+"");

        mStartAnimation = AnimationUtils.loadAnimation(getContext(), R.anim.rotate_anim);
        mStartAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }
        });

        iv_go.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isRunning){
                    return;
                }
                // 没次数了
                if (luckNum > 0) {
                    isRunning = true;
                    lotteryThemeWrite();
                }else {
                    mFragment.showToast("没有抽奖次数了");
                }
            }
        });
        iv_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        if(StringUtil.isEmpty(topPoster)){
            iv_poster.setVisibility(View.INVISIBLE);
        }else {
            Glide.with(getContext()).load(topPoster).into(iv_poster);
        }

        luckyPrizePopup = new LuckyPrizePopup(context);

        setDismiss(true);
    }

    public void turntableRotate(){
        mStartAnimation.reset();
        mLuckyTurntable.startAnimation(mStartAnimation);

        if (mEndAnimation != null) {
            mEndAnimation.cancel();
        }

        new Handler().postDelayed(new Runnable() {

            public void run() {
                endAnimation();
            }
        }, 2000);
    }

    // 结束动画，慢慢停止转动，抽中的奖品定格在指针指向的位置
    private void endAnimation() {

        /*int position = mPrizePosition[mPrizeGrade - 6];
        float toDegreeMin = 360 / mItemCount * (position - 0.5f) + 1;
        Log.v("asaaaaa","toDegreeMin=="+toDegreeMin);
        Random random = new Random();
        int randomInt = random.nextInt(360 / mItemCount - 1);
        float toDegree = toDegreeMin + randomInt + 360 * 5; //5周 + 偏移量*/

        float toDegreeMin = 60 * ( 6 - prizeNum);
        Log.v("sadasdasd","toDegreeMin=="+toDegreeMin);

        // 按中心点旋转 toDegree度
        // 参数：旋转的开始角度、旋转的结束角度、X轴的伸缩模式、X坐标的伸缩值、Y轴的伸缩模式、Y坐标的伸缩值
        mEndAnimation = new RotateAnimation(0, toDegreeMin, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        mEndAnimation.setDuration(3000); // 设置旋转时间
        mEndAnimation.setRepeatCount(0); // 设置重复次数
        mEndAnimation.setFillAfter(true);// 动画执行完后是否停留在执行完的状态
        mEndAnimation.setInterpolator(new DecelerateInterpolator()); // 动画播放的速度
        mEndAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                isRunning = false;
                if (!luckyPrizePopup.isShowing()) {
                    luckyPrizePopup.setAwardsVO(awardsVO);
                    luckyPrizePopup.showPopupWindow();
                }
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        mLuckyTurntable.startAnimation(mEndAnimation);
        mStartAnimation.cancel();
    }

    protected void setDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
    }

    private LuckDrawBean.AwardsVO awardsVO;
    private int prizeNum;
    private void lotteryThemeWrite() {
        Map<String, Object> options = new HashMap<>();
        String mMobile = CacheUtil.loadPrefsString(App.getInstance(), "com.yijiago.user.mobile", "");
        options.put("themeId", themeRefId);
        options.put("mobile", mMobile);
        RetrofitClient.getInstance().getNewApiService()
                .luckDraw(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    if(result.getData().getAwardsVO() == null){
                        mFragment.showToast(result.getData().getDrawResultDesc());
                        return;
                    }
                    luckNum --;
                    tv_luck_num.setText(luckNum+"");
                    awardsVO = result.getData().getAwardsVO();
                    for(int i=0;i<prizeId.length;i++){
                        if(result.getData().getAwardsVO().getId() == prizeId[i]){
                            prizeNum = i;
                            Log.v("sadasdasd","sasasdsas=="+prizeNum);
                        }
                    }
                    turntableRotate();
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alert(getContext(), throwable.getMessage());
                });
    }

}