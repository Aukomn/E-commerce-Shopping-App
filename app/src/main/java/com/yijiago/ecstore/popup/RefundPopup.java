package com.yijiago.ecstore.popup;

import android.Manifest;
import android.content.Context;
import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.method.ScrollingMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.karumi.dexter.Dexter;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.utils.AppUtil;
import com.yijiago.ecstore.utils.StringUtil;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

/**
 * @description : 退款弹窗
 */
public class RefundPopup extends BasePopupWindow {

    ImageView ivType;
    TextView tvTitle;
    TextView tvContent;
    TextView tvLeft;
    TextView tvRight;
    Context mContext;

    boolean tellPhone;
    String phone;
    BaseFragment mFragment;

    public RefundPopup(Context context, BaseFragment fragment) {
        super(context);
        mContext = context;
        mFragment = fragment;
        setOutSideDismiss(false);

        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_refund_of_deposit);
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
        ivType = findViewById(R.id.iv_type);
        tvTitle = findViewById(R.id.tv_title);
        tvContent = findViewById(R.id.tv_content);
        tvLeft = findViewById(R.id.tv_left);
        tvRight = findViewById(R.id.tv_right);

        tvContent.setMovementMethod(ScrollingMovementMethod.getInstance());

        tvLeft.setOnClickListener(onClickListener);
        tvRight.setOnClickListener(onClickListener);
        tvContent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(tellPhone && !StringUtil.isEmpty(phone)){
                    doContractService(phone);
                }
            }
        });

        setDismiss(true);
    }

    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            dismiss();
        }
    };

    protected void setDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
    }

    public RefundPopup setNewDismiss(boolean outSideDismiss) {
        setOutSideDismiss(outSideDismiss);
        return this;
    }

    public RefundPopup setImg() {
        setImg(R.mipmap.ic_del_shopping_cart_goods);
        return this;
    }

    public RefundPopup setImg(int resId) {
        ivType.setVisibility(View.VISIBLE);
        ivType.setImageResource(resId);
        return this;
    }

    public RefundPopup setTitle(CharSequence charSequence) {
        tvTitle.setVisibility(View.VISIBLE);
        tvTitle.setText(charSequence);
        return this;
    }

    public RefundPopup setTitleColor(String titleColor) {
        tvTitle.setVisibility(View.VISIBLE);
        tvTitle.setTextColor(Color.parseColor(titleColor));
        return this;
    }

    public RefundPopup setContent(CharSequence charSequence) {
        tvContent.setVisibility(View.VISIBLE);
        tvContent.setText(charSequence);
        return this;
    }

    public RefundPopup setContentPhone(String charSequence) {
        tvContent.setVisibility(View.VISIBLE);
        tellPhone = true;
        showRequestRecord(charSequence, getPhone(charSequence));
        return this;
    }

    public RefundPopup setLeftText(CharSequence charSequence) {
        tvLeft.setVisibility(View.VISIBLE);
        tvLeft.setText(charSequence);
        return this;
    }

    public RefundPopup setRightText(CharSequence charSequence) {
        tvRight.setVisibility(View.VISIBLE);
        tvRight.setText(charSequence);
        return this;
    }

    public RefundPopup withLeftClick(View.OnClickListener listener) {
        withLeftClick(listener, true);
        return this;
    }

    public RefundPopup withLeftClick(View.OnClickListener listener, boolean dismissWhenClick) {
        findViewById(R.id.tv_left).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onClick(v);
                if (dismissWhenClick) {
                    dismiss();
                }
            }
        });
        return this;
    }

    public RefundPopup withRightClick(View.OnClickListener listener) {
        withRightClick(listener, true);
        return this;
    }

    public RefundPopup withRightClick(View.OnClickListener listener, boolean dismissWhenClick) {
        findViewById(R.id.tv_right).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onClick(v);
                if (dismissWhenClick) {
                    dismiss();
                }
            }
        });
        return this;
    }

    public RefundPopup setRightBg() {
        tvRight.setBackgroundResource(R.drawable.shape_r20_null_gray_999);
        tvRight.setTextColor(Color.parseColor("#333333"));
        return this;
    }

    public RefundPopup setImgGone() {
        ivType.setVisibility(View.GONE);
        return this;
    }

    /**
     * 手机号码
     * 移动：134[0-8],135,136,137,138,139,150,151,157,158,159,182,187,188
     * 联通：130,131,132,152,155,156,185,186
     * 电信：133,1349,153,180,189,181(增加),199
     */
    public String getPhone(String sParam) {
        if (sParam.length() <= 0)
            return "";
        //识别手机号码的正则表达式
        Pattern cellPhonePattern = Pattern.compile("((13[0-9])|(14[5|7])|(15([0-3]|[5-9]))|(18[0-9])|(19[0-9]))\\d{8}");
        //识别座机号码的正则表达式
        Pattern landLinePattern = Pattern.compile("(0\\d{2}-\\d{8}(-\\d{1,4})?)|(0\\d{3}-\\d{7,8}(-\\d{1,4})?)");
        // Pattern pattern = Pattern.compile(regex);
        Matcher matcher = cellPhonePattern .matcher(sParam);
        StringBuffer bf = new StringBuffer();
        while (matcher.find()) {
            bf.append(matcher.group()).append(",");
        }
        int len = bf.length();
        if (len > 0) {
            bf.deleteCharAt(len - 1);
        }
        phone = bf.toString();
        return bf.toString();
    }

    public void showRequestRecord(String desc, String str) {
        //创建 SpannableString 对象
        SpannableString mStyledText = new SpannableString(desc);
        //   mStyledText.setSpan(new ForegroundColorSpan(Color.BLUE), 7, 18, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        Pattern mPattern = Pattern.compile(str);
        Matcher mMatcher = mPattern.matcher(desc);
        while (mMatcher.find()) {
            ClickableSpan what = new ClickableSpan() {
                @Override
                public void onClick(View view) {
                    //这里的代码是对按钮点击事件的处理。

                }

                @Override
                public void updateDrawState(TextPaint ds) {
                    super.updateDrawState(ds);
                    ds.setUnderlineText(false);//去掉下划线
                    ds.setColor(ContextCompat.getColor(mContext,R.color.colorPrimary));//设置字体颜色

                }
            };
            mStyledText.setSpan(what, mMatcher.start(), mMatcher.end(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            tvContent.setText(mStyledText);
            tvContent.setMovementMethod(LinkMovementMethod.getInstance());
            tvContent.setHighlightColor(ContextCompat.getColor(mContext,android.R.color.transparent));
        }
    }

    /**
     * 拨打电话
     *
     * @param tel 电话号码
     */
    private void doContractService(String tel) {
        final PromptPopup promptPopup = new PromptPopup(getContext());
        promptPopup.setContent("是否拨打 " + tel);
        promptPopup.setConfirmText("拨打");
        promptPopup.withConfirmClick(v -> {
            final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
                    .with(mFragment.getView(), "权限被拒绝，请授权后使用")
                    .withOpenSettingsButton(R.string.str_opening)
                    .build();

            Dexter.withActivity(mFragment.getActivity())
                    .withPermission(Manifest.permission.CALL_PHONE)
                    .withListener(new CompositePermissionListener(new BasePermissionListener() {
                        @Override
                        public void onPermissionGranted(PermissionGrantedResponse response) {
                            super.onPermissionGranted(response);

                            AppUtil.makeSafePhoneCall(getContext(), tel);
                        }
                    }, snackbarOnDeniedPermissionListener))
                    .check();
        }, true);
        promptPopup.showPopupWindow();
    }

}