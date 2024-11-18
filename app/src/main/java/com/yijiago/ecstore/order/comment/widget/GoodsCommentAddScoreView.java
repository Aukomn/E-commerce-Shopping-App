package com.yijiago.ecstore.order.comment.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.utils.SizeUtil;

import androidx.annotation.Nullable;

//商品添加评价评分
public class GoodsCommentAddScoreView extends LinearLayout {

    //评分
    private int mScore = 0;

    //回调
    private GoodsCommentAddScoreHandler mScoreHandler;

    //是否是指示器
    private boolean isIndicator =  false;

    public void setIndicator(boolean indicator) {
        isIndicator = indicator;
    }

    public void setScoreHandler(GoodsCommentAddScoreHandler scoreHandler) {
        mScoreHandler = scoreHandler;
    }

    public GoodsCommentAddScoreView(Context context) {
        this(context, null);
    }

    public GoodsCommentAddScoreView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public GoodsCommentAddScoreView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        setClickable(true);
        for (int i = 0; i < 5; i++) {
            ImageView imageView = new ImageView(context);
            imageView.setImageResource(R.mipmap.star_big_n);
            LayoutParams params = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams
                    .WRAP_CONTENT);
            params.leftMargin = i != 0 ? SizeUtil.pxFormDip(5, context) : 0;
            params.gravity = Gravity.CENTER_VERTICAL;
            addView(imageView, params);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getAction();
        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                if(!isIndicator){
                    int index = (int) (event.getX() / (getWidth() / 5));
                    if(index < 0){
                        index = 0;
                    }else if(index >= 5){
                        index = 4;
                    }

                    int score = index + 1;
                    if (mScore == score) {
                        score--;
                    }
                    if (score == 0) {
                        score = 1;
                    }

                    setScore(score);
                    if (mScoreHandler != null) {
                        mScoreHandler.onScoreChange(mScore);
                    }
                }
            }
        }
        return super.onTouchEvent(event);
    }

    public void setScore(int score) {
        if (mScore != score) {
            mScore = score;
            int count = getChildCount();
            for (int i = 0; i < mScore && i < count; i++) {
                ImageView imageView = (ImageView) getChildAt(i);
                imageView.setImageResource(R.mipmap.star_big_s);
            }

            for (int i = mScore; i < count; i++) {
                ImageView imageView = (ImageView) getChildAt(i);
                imageView.setImageResource(R.mipmap.star_big_n);
            }
        }
    }

    //回调
    public interface GoodsCommentAddScoreHandler {

        //评分改变
        void onScoreChange(int score);
    }
}
