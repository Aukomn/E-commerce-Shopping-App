package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.haibin.calendarview.Calendar;
import com.haibin.calendarview.CalendarView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.group.bean.FilterParamBean;
import com.yijiago.ecstore.widget.SeaEditText;

import razerdp.basepopup.BasePopup;
import razerdp.basepopup.BasePopupWindow;

/**
 * 分销订单搜索筛选框
 */
public class GroupSaleOrderSearchFilterPopup extends PopupWindow implements CalendarView.OnCalendarRangeSelectListener, CalendarView.OnMonthChangeListener, CalendarView.OnCalendarInterceptListener {
    private TextView mTvStartTime, mTvEndTime, mTvOrderKind, mTvCetainTimeSelect;
    private SeaEditText mEditPhoneNum, mEditOrderNum;
    private LinearLayout mLlAllKindHolder, mLlNormalHolder, mLlTimeSelectHolder;
    private TextView mTvKindAll, mTvKindZiTi, mTvKindExpress, mTvKindService;
    private int mKindSelectPos = 0;
    private FilterParamBean mFilterParamBean = new FilterParamBean();
    BaseFragment mFragment;
    private View.OnClickListener mOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.tv_kind_all:
                    hindAllKindSelectView("全部", 0);
                    break;
                case R.id.tv_kind_express:
                    hindAllKindSelectView("快递团", 2);
                    break;
                case R.id.tv_kind_ziti:
                    hindAllKindSelectView("自提团", 1);
                    break;
                case R.id.tv_kind_service:
                    hindAllKindSelectView("服务团", 3);
                    break;
                case R.id.tv_start_time:
                    mLlTimeSelectHolder.setVisibility(View.VISIBLE);
                    mLlNormalHolder.setVisibility(View.GONE);
                    mTvCetainTimeSelect.setText("请选择开始时间");
                    mTvCetainTimeSelect.setBackgroundResource(R.drawable.bg_filter_cancle);
                    mTvCetainTimeSelect.setEnabled(false);
                    initCalendar();
                    break;
                case R.id.tv_end_time:
                    mLlTimeSelectHolder.setVisibility(View.VISIBLE);
                    mLlNormalHolder.setVisibility(View.GONE);
                    mTvCetainTimeSelect.setText("请选择开始时间");
                    mTvCetainTimeSelect.setBackgroundResource(R.drawable.bg_filter_cancle);
                    mTvCetainTimeSelect.setEnabled(false);
                    initCalendar();
                    break;
                case R.id.tv_order_kind:
                    mTvOrderKind.setVisibility(View.GONE);
                    mLlAllKindHolder.setVisibility(View.VISIBLE);
                    changeKindSelectState(mKindSelectPos);
                    break;
                case R.id.tv_close:
                    dismiss();
                    break;
                case R.id.iv_close:
                    mLlTimeSelectHolder.setVisibility(View.GONE);
                    mLlNormalHolder.setVisibility(View.VISIBLE);
                    if (mTvEndTime.getText().toString().isEmpty()) {
                        mTvStartTime.setText("");
                    }
                    break;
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

    private void hindAllKindSelectView(String kind, int selectPos) {
        mTvOrderKind.setVisibility(View.VISIBLE);
        mLlAllKindHolder.setVisibility(View.GONE);
        mTvOrderKind.setText(kind);
        mKindSelectPos = selectPos;
    }

    private void changeKindSelectState(int pos) {
        int color = Color.parseColor("#333333");
        mTvKindZiTi.setTextColor(color);
        mTvKindZiTi.setBackgroundResource(R.drawable.bg_filter);
        mTvKindExpress.setTextColor(color);
        mTvKindExpress.setBackgroundResource(R.drawable.bg_filter);
        mTvKindAll.setTextColor(color);
        mTvKindAll.setBackgroundResource(R.drawable.bg_filter);
        mTvKindService.setTextColor(color);
        mTvKindService.setBackgroundResource(R.drawable.bg_filter);
        int selectColor = Color.parseColor("#FF4050");
        switch (pos) {
            case 0:
                mTvKindAll.setTextColor(selectColor);
                mTvKindAll.setBackgroundResource(R.drawable.bg_filter_select);
                break;
            case 1:
                mTvKindZiTi.setTextColor(selectColor);
                mTvKindZiTi.setBackgroundResource(R.drawable.bg_filter_select);
                break;
            case 2:
                mTvKindExpress.setTextColor(selectColor);
                mTvKindExpress.setBackgroundResource(R.drawable.bg_filter_select);
                break;
            case 3:
                mTvKindService.setTextColor(selectColor);
                mTvKindService.setBackgroundResource(R.drawable.bg_filter_select);
                break;
        }
    }


    public GroupSaleOrderSearchFilterPopup(Context context, BaseFragment fragment) {
        this.mFragment = fragment;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.pop_group_sale_order_search_filter, null);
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
        mTvEndTime = view.findViewById(R.id.tv_end_time);
        mTvOrderKind = view.findViewById(R.id.tv_order_kind);
        mEditOrderNum = view.findViewById(R.id.edt_order_num);
        mEditPhoneNum = view.findViewById(R.id.edt_phone_num);
        mLlAllKindHolder = view.findViewById(R.id.ll_all_kind_holder);
        mTvKindAll = view.findViewById(R.id.tv_kind_all);
        mTvKindExpress = view.findViewById(R.id.tv_kind_express);
        mTvKindService = view.findViewById(R.id.tv_kind_service);
        mTvKindZiTi = view.findViewById(R.id.tv_kind_ziti);
        mLlNormalHolder = view.findViewById(R.id.ll_normal_holder);
        mLlTimeSelectHolder = view.findViewById(R.id.ll_time_select_holder);
        mTvCetainTimeSelect = view.findViewById(R.id.tv_time_select_cetain);

        mTvKindAll.setOnClickListener(mOnClickListener);
        mTvKindExpress.setOnClickListener(mOnClickListener);
        mTvKindService.setOnClickListener(mOnClickListener);
        mTvKindZiTi.setOnClickListener(mOnClickListener);
        mTvOrderKind.setOnClickListener(mOnClickListener);
        mTvStartTime.setOnClickListener(mOnClickListener);
        mTvEndTime.setOnClickListener(mOnClickListener);
        mTvCetainTimeSelect.setOnClickListener(mOnClickListener);
        view.findViewById(R.id.tv_close).setOnClickListener(mOnClickListener);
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
            mTvStartTime.setText(calendar.getYear() + "年" + calendar.getMonth() + "月" + calendar.getDay());
            mTvCetainTimeSelect.setText("请选择结束日期");
            mTvCetainTimeSelect.setBackgroundResource(R.drawable.bg_filter_cancle);
            mTvCetainTimeSelect.setEnabled(false);
            mTvEndTime.setText("");
        } else {
            mTvEndTime.setText(calendar.getYear() + "年" + calendar.getMonth() + "月" + calendar.getDay());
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
            String replace = start.replace("年", "-");
            String result = replace.replace("月", "-");
            mFilterParamBean.setStartTime(result);
            String end = mTvEndTime.getText().toString();
            String endreplace = end.replace("年", "-");
            String endresult = endreplace.replace("月", "-");
            mFilterParamBean.setEndTime(endresult);
        }
        mFilterParamBean.setOrderKind(mKindSelectPos);
        mFilterParamBean.setOrderName(mEditPhoneNum.getText().toString().trim());
        mFilterParamBean.setOrderNum(mEditOrderNum.getText().toString().trim());
        return mFilterParamBean;
    }
}
