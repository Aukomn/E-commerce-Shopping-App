package com.yijiago.ecstore.platform.search.widget;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;

/**
 * @author : LuoSheng
 * @version : 2.6.0
 * @date : 2021/7/4 16:20
 * @description : 促销标签控件 (默认不显示左侧文案区域)
 */
public class CouponView extends LinearLayout {

    // 单一促销
    public static final int TYPE_ENOUGH_ONE_ONE = 1;            // 第X+1件原价 | 限购X件
    public static final int TYPE_ENOUGH_ONE_TWO = 7;            // 第X+1件原价
    public static final int TYPE_ENOUGH_ONE_THREE = 8;          // 第X+1件原价
    // 满量/满额促销
    public static final int TYPE_ENOUGH_TWO_ONE = 1001;         // 满X元 打N折
    public static final int TYPE_ENOUGH_TWO_TWO = 1002;         // 满X元 减N元
    public static final int TYPE_ENOUGH_TWO_THREE = 1003;       // 满X件 打N折
    public static final int TYPE_ENOUGH_TWO_FOUR = 1004;        // 满X件 减N元
    // 满赠/买赠促销
    public static final int TYPE_ENOUGH_THREE_ONE = 1005;       // 满额返券 | 满X元赠
    public static final int TYPE_ENOUGH_THREE_TWO = 1006;       // 买X件赠
    public static final int TYPE_ENOUGH_THREE_THREE = 1007;     // 买X赠Y
    // 换购
    public static final int TYPE_ENOUGH_FOUR_ONE = 1018;        // 满X元可换购
    public static final int TYPE_ENOUGH_FOUR_TWO = 1019;        // 满X件可换购
    // 组合促销
    public static final int TYPE_ENOUGH_FIVE_ONE = 1016;        // 满X件 付N元
    public static final int TYPE_ENOUGH_FIVE_TWO = 1017;        // 满X件 付N件
    // 单品X件优惠
    public static final int TYPE_ENOUGH_SIX_ONE = 1032;         // 第X件Y折
    public static final int TYPE_ENOUGH_SIX_TWO = 1033;         // 第X件Y元
    public static final int TYPE_ENOUGH_SIX_THREE = 1034;       // 第X件Y元
    // 积分促销
    public static final int TYPE_ENOUGH_SEVEN_ONE = 3400;       // 多倍积分
    // 新客立减
    public static final int TYPE_ENOUGH_EIGHT_ONE = 666;        // 暂无
    // label
    public static final int TYPE_LABEL = 10087;      //促销标签
    public static final int TYPE_DETAIL = 10089;      //详情标签

    private RelativeLayout rlAll;
    private TextView tvLeft;
    private View viewCenter;
    private TextView tvRight;
    private View viewLeft;
    private View viewRigth;
    private String left;
    private String right;
    private int type;

    public CouponView(Context context) {
        super(context);
        init();
    }

    public CouponView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CouponView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.coupon_view, null);
        rlAll = view.findViewById(R.id.rl_all);
        tvLeft = view.findViewById(R.id.tv_left);
        viewCenter = view.findViewById(R.id.view_center);
        tvRight = view.findViewById(R.id.tv_right);
        addView(view);
    }

    /**
     * 通过type值设置不用的样式 (如果判断条件不通用 , 自己根据自己需求复制这个方法另外写判断条件)
     */
    public CouponView setPromotionType(int promotionType) {
        switch (promotionType) {
            case TYPE_ENOUGH_ONE_ONE:
            case TYPE_ENOUGH_ONE_TWO:
            case TYPE_ENOUGH_ONE_THREE:
                setTypeOne();
                break;
            case TYPE_ENOUGH_TWO_ONE:
            case TYPE_ENOUGH_TWO_TWO:
            case TYPE_ENOUGH_TWO_THREE:
            case TYPE_ENOUGH_TWO_FOUR:
            case TYPE_ENOUGH_SEVEN_ONE:
                setTypeSix();
                break;
            case TYPE_ENOUGH_THREE_ONE:
            case TYPE_ENOUGH_THREE_TWO:
            case TYPE_ENOUGH_THREE_THREE:
            case TYPE_ENOUGH_FIVE_ONE:
            case TYPE_ENOUGH_FIVE_TWO:
                setTypeTwo();
                break;
            case TYPE_ENOUGH_FOUR_ONE:
            case TYPE_ENOUGH_FOUR_TWO:
                setTypeThree();
                break;
            case TYPE_ENOUGH_SIX_ONE:
            case TYPE_ENOUGH_SIX_TWO:
            case TYPE_ENOUGH_SIX_THREE:
                setTypeFour();
                break;
            case TYPE_ENOUGH_EIGHT_ONE:
                setTypeFive();
                break;
            case TYPE_LABEL:
                setTypeSeven();
                break;
            case TYPE_DETAIL:
                setTypeEight();
                break;
            default:
                setTypeOne();
                break;
        }
        return this;
    }

    public CouponView setText(String left, String right) {
        setLeftText(left);
        setRigthText(right);
        return this;
    }

    /**
     * 设置左侧文字 (不设置则不显示左侧区域)
     */
    public CouponView setLeftText(String left) {
        this.left = left;
        update();
        return this;
    }

    /**
     * 设置右侧文字
     */
    public CouponView setRigthText(String right) {
        this.right = right;
        update();
        return this;
    }

    private void update(){
        if (!TextUtils.isEmpty(left) && !TextUtils.isEmpty(right)) {
            tvLeft.setText(left);
            tvLeft.setVisibility(View.VISIBLE);
            viewCenter.setVisibility(View.VISIBLE);
            tvRight.setText(right);
            tvRight.setVisibility(View.VISIBLE);
            if (type == 1){
                //tvLeft.setBackgroundResource(R.drawable.bg_ffbdbd_left_r4);
            }else if (type == 2){
                //tvLeft.setBackgroundResource(R.drawable.bg_fcccb4_left_r4);
            }else if (type == 3){
                //tvLeft.setBackgroundResource(R.drawable.bg_99f2ff_left_r4);
            }else if (type == 4){
//                tvLeft.setBackgroundResource(R.drawable.bg_white_fill_s_four);
            }else if (type == 5){
//                tvLeft.setBackgroundResource(R.drawable.bg_white_fill_s_four);
            }else if (type == 6){
                /*viewCenter.setVisibility(View.GONE);
                tvLeft.setVisibility(View.GONE);*/
            }
            viewCenter.setVisibility(View.GONE);
            tvLeft.setVisibility(View.GONE);
            setVisibility(VISIBLE);
        }else if (!TextUtils.isEmpty(left) && TextUtils.isEmpty(right)){
            tvLeft.setText(left);
            tvLeft.setVisibility(View.VISIBLE);
            tvRight.setVisibility(View.GONE);
            viewCenter.setVisibility(View.GONE);
            if (type == 1){
                //tvLeft.setBackgroundResource(R.drawable.bg_ffbdbd_r4);
            }else if (type == 2){
                //tvLeft.setBackgroundResource(R.drawable.bg_fcccb4_r4);
            }else if (type == 3){
                //tvLeft.setBackgroundResource(R.drawable.bg_99f2ff_r4);
            }else if (type == 4){
//                tvLeft.setBackgroundResource(R.drawable.bg_white_fill_s_four);
            }else if (type == 5){
//                tvLeft.setBackgroundResource(R.drawable.bg_white_fill_s_four);
            }
            setVisibility(VISIBLE);
        }else if (TextUtils.isEmpty(left) && !TextUtils.isEmpty(right)){
            Log.e("szfdzf","right:"+right+"  rlAll.getVisibility():"+rlAll.getVisibility());
            viewCenter.setVisibility(View.GONE);
            tvRight.setText(right);
            tvRight.setVisibility(View.VISIBLE);
            tvLeft.setVisibility(View.GONE);
            setVisibility(VISIBLE);
        }else {
            Log.e("szfdzf","hahhfhfhfdh");

            setVisibility(GONE);
        }
//        if (!TextUtils.isEmpty(right)) {
//            tvRight.setText(right);
//        }
    }

    public CouponView setTypeOne() {
        type = 1;
        rlAll.setBackgroundResource(R.drawable.bg_coupon_one);
        //tvLeft.setBackgroundResource(R.drawable.bg_ffbdbd_left_r4);
        tvLeft.setTextColor(getContext().getResources().getColor(R.color.color_ff4050));
        tvRight.setTextColor(getContext().getResources().getColor(R.color.color_ff4050));
        return this;
    }

    public CouponView setTypeTwo() {
        type = 2;
        rlAll.setBackgroundResource(R.drawable.bg_coupon_two);
        //tvLeft.setBackgroundResource(R.drawable.bg_fcccb4_left_r4);
        tvLeft.setTextColor(getContext().getResources().getColor(R.color.color_ff5a00));
        tvRight.setTextColor(getContext().getResources().getColor(R.color.color_ff5a00));
        return this;
    }

    public CouponView setTypeThree() {
        type = 3;
        rlAll.setBackgroundResource(R.drawable.bg_coupon_three);
        //tvLeft.setBackgroundResource(R.drawable.bg_99f2ff_left_r4);
        tvLeft.setTextColor(getContext().getResources().getColor(R.color.color_09aec6));
        tvRight.setTextColor(getContext().getResources().getColor(R.color.color_09aec6));
        return this;
    }

    public CouponView setTypeFour() {
        type = 4;
        rlAll.setBackgroundResource(R.drawable.bg_coupon_four);
        //tvLeft.setTextColor(getContext().getResources().getColor(R.color.color_c416c6));
        tvRight.setTextColor(getContext().getResources().getColor(R.color.color_c416c6));
        return this;
    }

    public CouponView setTypeFive() {
        type = 5;
        rlAll.setBackgroundResource(R.drawable.bg_coupon_five);
        //tvLeft.setTextColor(getContext().getResources().getColor(R.color.color_00b14f));
        tvRight.setTextColor(getContext().getResources().getColor(R.color.color_00b14f));
        return this;
    }

    public CouponView setTypeSix() {
        type = 6;
        rlAll.setBackgroundResource(R.drawable.bg_coupon_one);
        //tvLeft.setBackgroundResource(R.drawable.bg_ffbdbd_left_r4);
        tvLeft.setTextColor(getContext().getResources().getColor(R.color.color_ff4050));
        tvRight.setTextColor(getContext().getResources().getColor(R.color.color_ff4050));
        return this;
    }

    public CouponView setTypeSeven() {
        type = 7;
        rlAll.setBackgroundResource(R.drawable.bg_coupon_seven);
        //tvLeft.setBackgroundResource(R.drawable.bg_ffbdbd_left_r4);
        tvLeft.setTextColor(getContext().getResources().getColor(R.color.color_ff4050));
        tvRight.setTextColor(getContext().getResources().getColor(R.color.color_ff4050));
        return this;
    }

    public CouponView setTypeEight() {
        type = 8;
        rlAll.setBackgroundResource(R.drawable.bg_fceff2_r25);
        //tvLeft.setBackgroundResource(R.drawable.bg_ffbdbd_left_r4);
        tvLeft.setTextColor(getContext().getResources().getColor(R.color.color_ff2942));
        tvRight.setTextColor(getContext().getResources().getColor(R.color.color_ff2942));
        return this;
    }

}
