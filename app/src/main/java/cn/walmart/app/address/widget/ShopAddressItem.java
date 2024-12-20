package cn.walmart.app.address.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import cn.walmart.app.R;
import cn.walmart.app.address.bean.AddressListItem;
import cn.walmart.app.utils.SizeUtil;

import java.util.Locale;

//店铺地址item
public class ShopAddressItem extends RelativeLayout {

    //地址
    private TextView mAddressTextView;

    //编辑
    private ImageView mEditTextView;

    //昵称
    private TextView mNameTextView;

    //性别
    private TextView mSexTextView;

    //手机号
    private TextView mMobileTextView;

    //打钩
    private ImageView mTickImageView;

    //不在服务范围内
    private ImageView mOutsideImageView;

    //是否显示打钩
    private boolean mShowTick = true;

    //分割线
    private View mDivider;

    //是否是最后一个
    private boolean mLast = true;

    //地址信息
    private AddressListItem mAddressInfo;

    public ShopAddressItem(Context context) {
        super(context);
    }

    public ShopAddressItem(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ShopAddressItem(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public ImageView getEditTextView() {
        return mEditTextView;
    }

    public ImageView getTickImageView() {
        return mTickImageView;
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        mAddressTextView = findViewById(R.id.address);
        mEditTextView = findViewById(R.id.edit);
        mNameTextView = findViewById(R.id.name);
        mSexTextView = findViewById(R.id.sex);
        mMobileTextView = findViewById(R.id.mobile);
        mTickImageView = findViewById(R.id.tick);
        mOutsideImageView = findViewById(R.id.outside);
        mDivider = findViewById(R.id.divider);
    }

    public ImageView getOutsideImageView() {
        return mOutsideImageView;
    }

    public void setShowTick(boolean showTick) {
        if (mShowTick != showTick) {
            mShowTick = showTick;
            mTickImageView.setVisibility(mShowTick ? VISIBLE : GONE);
            LayoutParams params = (LayoutParams) mAddressTextView.getLayoutParams();
            params.leftMargin = mShowTick ? 0 : SizeUtil.pxFormDip(25, getContext());
        }
    }

//    public void setAddressInfo(AddressListItem addressInfo) {
//        mAddressInfo = addressInfo;
//        if (mAddressInfo.getExactAddress() == null) {
//
//            String[] arrs = mAddressInfo.getDetailAddress().split(" ");
//            String detail = "";
//            if(arrs != null && arrs.length >= 3){
//                detail = arrs[1];
//            }
//            mAddressTextView.setText(detail);
//        } else {
//            mAddressTextView.setText(String.format(Locale.getDefault(), "%s  %s", mAddressInfo.getExactAddress(), mAddressInfo.getDetailAddress()));
//        }
//        mNameTextView.setText(mAddressInfo.getUserName());
//        try {
//            mSexTextView.setText(getSexString(Integer.parseInt(mAddressInfo.getSex())));
//        } catch (Exception e) {
//            mSexTextView.setText(getSexString(0));
//        }
//        mMobileTextView.setText(mAddressInfo.getMobile());
//    }

    //性别字符串
    public String getSexString(int sex) {
        return sex == 0 ? "先生" : "女士";
    }

    public void setLast(boolean last) {
        if (mLast != last) {
            mLast = last;
            LayoutParams params = (LayoutParams) mDivider.getLayoutParams();
            params.leftMargin = mLast ? 0 : SizeUtil.pxFormDip(15, getContext());
        }
    }
}
