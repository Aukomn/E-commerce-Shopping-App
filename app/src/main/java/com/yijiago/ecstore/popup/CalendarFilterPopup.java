package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import com.haibin.calendarview.Calendar;
import com.haibin.calendarview.CalendarView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.group.bean.FilterParamBean;
import com.yijiago.ecstore.widget.SeaEditText;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 分销订单搜索筛选框
 */
public class CalendarFilterPopup extends PopupWindow implements CalendarView.OnCalendarRangeSelectListener, CalendarView.OnMonthChangeListener, CalendarView.OnCalendarInterceptListener {
    BaseFragment mFragment;

    private TextView mTvCetainTimeSelect, mTvStartTime;
    String startTime;
    String endTime;
    private View.OnClickListener mOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.iv_close:
                    dismiss();
                    break;
            }
        }
    };
    private CalendarView mCalendarView;

    private void initCalendar() {
        if (null != mCalendarView) {
            mCalendarView.clearMultiSelect();
            mCalendarView.clearSelectRange();
            mCalendarView.clearSchemeDate();
        }
        //mCalendarView.setSelectCalendarRange(2023,5,9,2023,6,8);
        setDefaultDate();
    }

    private void setDefaultDate() {
        SimpleDateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd");
        String maxDateStr = mCalendarView.getCurYear()+"-"+mCalendarView.getCurMonth()+"-"+mCalendarView.getCurDay();
        String minDateStr = "";
        java.util.Calendar calc =java.util.Calendar.getInstance();
        try {
            calc.setTime(sdf.parse(maxDateStr));
            calc.add(calc.DATE, -30);
            Date minDate = calc.getTime();
            int monthAgoYear = minDate.getYear() + 1900;
            int monthAgoMonth = minDate.getMonth() + 1;
            int monthAgoDay = minDate.getDate();
            mCalendarView.setSelectCalendarRange(monthAgoYear,monthAgoMonth,monthAgoDay,
                    mCalendarView.getCurYear(),mCalendarView.getCurMonth(),mCalendarView.getCurDay());
            minDateStr = sdf.format(minDate);
        } catch (ParseException e1) {
            // TODO Auto-generated catch block
            e1.printStackTrace();
        }
    }


    public CalendarFilterPopup(Context context, BaseFragment fragment) {
        this.mFragment = fragment;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.calendar_filter_pop, null);
        initView(view);
        initCalendar();
        //设置SelectPicPopupWindow的View
        this.setContentView(view);

        //设置SelectPicPopupWindow弹出窗体的宽
        this.setWidth(LinearLayout.LayoutParams.MATCH_PARENT);
        //设置SelectPicPopupWindow弹出窗体的高
        this.setHeight(LinearLayout.LayoutParams.MATCH_PARENT);
        //设置SelectPicPopupWindow弹出窗体可点击
        this.setFocusable(true);
        //设置SelectPicPopupWindow弹出窗体动画效果
        this.setAnimationStyle(R.style.take_photo_anim);
        //实例化一个ColorDrawable颜色为半透明
        ColorDrawable dw = new ColorDrawable(0xb0000000);
        //设置SelectPicPopupWindow弹出窗体的背景
        this.setBackgroundDrawable(dw);
    }

    private void initView(View view) {
        initViewCalendar(view);
        mTvCetainTimeSelect = view.findViewById(R.id.tv_time_select_cetain);
        mTvCetainTimeSelect.setOnClickListener(mOnClickListener);
        mTvCetainTimeSelect.setText("请选择开始时间");
        mTvCetainTimeSelect.setBackgroundResource(R.drawable.bg_filter_cancle);
        view.findViewById(R.id.iv_close).setOnClickListener(mOnClickListener);
    }

    public void initViewCalendar(View view) {
        mCalendarView = view.findViewById(R.id.calendarView);
        mCalendarView.setOnCalendarRangeSelectListener(this);
        mCalendarView.setOnMonthChangeListener(this);
        //设置日期拦截事件，当前有效
        mCalendarView.setOnCalendarInterceptListener(this);


        mCalendarView.setRange(2000, 1, 1,

                mCalendarView.getCurYear(), mCalendarView.getCurMonth(), mCalendarView.getCurDay()

        );
        mCalendarView.post(new Runnable() {
            @Override
            public void run() {
                mCalendarView.scrollToCurrent();
            }
        });
    }

    @Override
    public void onCalendarSelectOutOfRange(Calendar calendar) {

    }

    @Override
    public void onSelectOutOfRange(Calendar calendar, boolean isOutOfMinRange) {

    }

    @Override
    public void onCalendarRangeSelect(Calendar calendar, boolean isEnd) {
        if (!isEnd) {
            startTime = calendar.getYear() + "-" + calendar.getMonth() + "-" + calendar.getDay();
            mTvCetainTimeSelect.setText("请选择结束日期");
            mTvCetainTimeSelect.setBackgroundResource(R.drawable.bg_filter_cancle);
            mTvCetainTimeSelect.setEnabled(false);
        } else {
            endTime = calendar.getYear() + "-" + calendar.getMonth() + "-" + calendar.getDay();
            mTvCetainTimeSelect.setText("确定");
            mTvCetainTimeSelect.setBackgroundResource(R.drawable.bg_filter_certain);
            mTvCetainTimeSelect.setEnabled(true);
        }
    }

    @Override
    public void onMonthChange(int year, int month) {

    }

    @Override
    public boolean onCalendarIntercept(Calendar calendar) {
        return false;
    }

    @Override
    public void onCalendarInterceptClick(Calendar calendar, boolean isClick) {

    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

}
