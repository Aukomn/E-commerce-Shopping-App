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

/**
 * 自提管理搜索筛选框
 */
public class GroupPickupOrderSearchFilterPopup extends PopupWindow implements CalendarView.OnCalendarRangeSelectListener, CalendarView.OnMonthChangeListener, CalendarView.OnCalendarInterceptListener {
    private TextView mTvCetainTimeSelect;
    private TextView mTvStartTime, iv_close_pop;
    private SeaEditText mEditPhoneNum, mEditOrderNum;
    private LinearLayout mLlNormalHolder, mLlTimeSelectHolder;
    private FilterParamBean mFilterParamBean = new FilterParamBean();
    BaseFragment mFragment;
    private View.OnClickListener mOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.tv_start_time:
                    mLlTimeSelectHolder.setVisibility(View.VISIBLE);
                    mLlNormalHolder.setVisibility(View.GONE);
                    mTvCetainTimeSelect.setText("请选择开始时间");
                    mTvCetainTimeSelect.setBackgroundResource(R.drawable.bg_filter_cancle);
                    mTvCetainTimeSelect.setEnabled(false);
                    initCalendar();
                    break;
                case R.id.iv_close_pop:
                    dismiss();
                    break;
                case R.id.iv_close:
                case R.id.tv_time_select_cetain:
                    mLlTimeSelectHolder.setVisibility(View.GONE);
                    mLlNormalHolder.setVisibility(View.VISIBLE);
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
            return;
        }
    }


    public GroupPickupOrderSearchFilterPopup(Context context, BaseFragment fragment) {
        this.mFragment = fragment;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.pop_pickup_order_search_filter, null);
        initView(view);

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
        mTvStartTime = view.findViewById(R.id.tv_start_time);
        iv_close_pop = view.findViewById(R.id.iv_close_pop);
        mEditOrderNum = view.findViewById(R.id.edt_order_num);
        mEditPhoneNum = view.findViewById(R.id.edt_phone_num);
        mLlNormalHolder = view.findViewById(R.id.ll_normal_holder);
        mLlTimeSelectHolder = view.findViewById(R.id.ll_time_select_holder);
        mTvCetainTimeSelect = view.findViewById(R.id.tv_time_select_cetain);

        mTvStartTime.setOnClickListener(mOnClickListener);
        iv_close_pop.setOnClickListener(mOnClickListener);
        mTvCetainTimeSelect.setOnClickListener(mOnClickListener);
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

    int startYear, startMonth, startDay;

    @Override
    public void onCalendarRangeSelect(Calendar calendar, boolean isEnd) {
        if (!isEnd) {
            startYear = calendar.getYear();
            startMonth = calendar.getMonth();
            startDay = calendar.getDay();
            mTvStartTime.setText(startYear + "年" + startMonth + "月" + startDay
                    + "-" + startYear + "年" + startMonth + "月" + startDay);
            mTvCetainTimeSelect.setText("请选择结束日期或者确定");
            mTvCetainTimeSelect.setBackgroundResource(R.drawable.bg_filter_certain);
            mTvCetainTimeSelect.setEnabled(true);
        } else {
            mTvStartTime.setText(startYear + "年" + startMonth + "月" + startDay
                    + "-" + calendar.getYear() + "年" + calendar.getMonth() + "月" + calendar.getDay());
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

    public FilterParamBean getFilterParams() {
        String start = mTvStartTime.getText().toString();
        if (!TextUtils.isEmpty(start)) {
            String[] typeArr = start.split("-");
            if (typeArr.length == 2) {
                String startTime = typeArr[0];
                String endTime = typeArr[1];
                String replace = startTime.replace("年", "-");
                String result = replace.replace("月", "-");
                mFilterParamBean.setStartTime(result);
                String endrePlace = endTime.replace("年", "-");
                String endResult = endrePlace.replace("月", "-");
                mFilterParamBean.setEndTime(endResult);
            }
        }
        mFilterParamBean.setOrderName(mEditPhoneNum.getText().toString().trim());
        mFilterParamBean.setOrderNum(mEditOrderNum.getText().toString().trim());
        return mFilterParamBean;
    }
}
