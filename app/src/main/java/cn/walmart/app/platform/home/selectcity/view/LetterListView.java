package cn.walmart.app.platform.home.selectcity.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.platform.home.selectcity.utils.DisplayUtil;


public class LetterListView extends View {

    OnTouchingLetterChangedListener onTouchingLetterChangedListener;
    public List<String> data = new ArrayList<>();
    int choose = -1;
    Paint paint = new Paint();
    boolean showBkg = false;
    private Context mContext;
    private int singleHeight;
    private int bgPaddingSize;
    private Paint paintCircle;
    private int radius;

    public LetterListView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        this.mContext = context;
        init(context);
    }

    public LetterListView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.mContext = context;
        init(context);
    }

    public LetterListView(Context context) {
        super(context);
        this.mContext = context;
        init(context);
    }

    private void init(Context context) {
        singleHeight = DisplayUtil.dip2px(mContext, 23);
        bgPaddingSize = DisplayUtil.dip2px(mContext, 4);
        paintCircle = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintCircle.setColor(Color.parseColor("#0787F3"));
        paintCircle.setStyle(Paint.Style.FILL);
        radius = DisplayUtil.dip2px(mContext, 10);
    }

    public void updateData(List<String> keys) {
        data.clear();
        data.addAll(keys);
        if (!keys.isEmpty()) {
            setSelectItem(keys.get(0));
        } else {
            invalidate();
        }
    }

    public void setSelectItem(String selectKey) {
        this.choose = data.indexOf(selectKey);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (showBkg) {
            canvas.drawColor(Color.parseColor("#40000000"));
        }
//        int height = getHeight();
        int width = getWidth();
        if (data.isEmpty()) return;
//        int singleHeight = height / data.size();

        for (int i = 0; i < data.size(); i++) {
//            boolean isSelected = i == choose;
            boolean isSelected = false;
            paint.setColor(Color.parseColor(isSelected ? "#FFFFFF" : "#111314"));
            paint.setTextSize(DisplayUtil.sp2px(mContext, 12));
            paint.setAntiAlias(true);

            float xPos = width / 2 - paint.measureText(data.get(i)) / 2;
            float yPos = singleHeight * i + singleHeight;

            if (isSelected) {
                canvas.drawCircle(width / 2, yPos - bgPaddingSize, radius, paintCircle);
            }

            canvas.drawText(data.get(i), xPos, yPos, paint);

            paint.reset();
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        final int action = event.getAction();
        final float y = event.getY();
        final int oldChoose = choose;
        final OnTouchingLetterChangedListener listener = onTouchingLetterChangedListener;
        final int c = (int) (y / (singleHeight * (1 + data.size())) * data.size());
        switch (action) {
            case MotionEvent.ACTION_DOWN:
//                showBkg = true;
                if (oldChoose != c && listener != null) {
                    if (c >= 0 && c < data.size()) {
                        listener.onTouchingLetterChanged(data.get(c), y + singleHeight + singleHeight / 2);
                        choose = c;
                        invalidate();
                    }
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (oldChoose != c && listener != null) {
                    if (c >= 0 && c < data.size()) {
                        listener.onTouchingLetterChanged(data.get(c), y + singleHeight + singleHeight / 2);
                        choose = c;
                        invalidate();
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
                showBkg = false;
//                choose = -1;
                invalidate();
                break;
        }
        return true;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return super.onTouchEvent(event);
    }

    public void setOnTouchingLetterChangedListener(
            OnTouchingLetterChangedListener onTouchingLetterChangedListener) {
        this.onTouchingLetterChangedListener = onTouchingLetterChangedListener;
    }

    public interface OnTouchingLetterChangedListener {
        void onTouchingLetterChanged(String s, float y);
    }

}
