package com.yijiago.ecstore.widget.business;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.DigitsKeyListener;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.usercenter.JiuLongVipFragment;
import com.yijiago.ecstore.popup.CartEditPopup;
import com.yijiago.ecstore.popup.PhysicalCardActivationPopup;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/6/24 1:10
 * @description : 购物车加减控件
 */
public class BuyWidget extends LinearLayout implements View.OnClickListener, TextWatcher {

    public BuyWidget(@NonNull Context context) {
        this(context, null);
    }

    public BuyWidget(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public BuyWidget(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        init(context, attrs, defStyleAttr);
    }

    private int mBuyMax = Integer.MAX_VALUE;  // 最大购买数量，默认最大值
    private int inputValue = 1; //购买数量
    private int inventory = Integer.MAX_VALUE; //商品库存，默认最大值
    private int mBuyMin = 1;// 商品最小购买数量，默认值为1
    private int mStep = 1; // 步长--每次增加的个数，默认是1
    private int mPosition = 0; // 设置改变的位置，默认是0; //集合数据中会用到
    private int minPurchaseQty;//起订量
    private boolean isEdit;//是否能编辑

    private OnWarnListener mOnWarnListener;
    private OnChangeValueListener mOnChangeValueListener;

    private EditText etInput;
    private ImageView icPlus;
    private ImageView icMinus;
    private boolean isAdd;//是否点击的加号
    BaseFragment mFragment;

    private void init(Context context, AttributeSet attrs, int defStyleAttr) {
        //得到属性
        if (attrs != null) {
            TypedArray typeArray = getContext().obtainStyledAttributes(attrs, R.styleable.BuyWidget);
            boolean editable = typeArray.getBoolean(R.styleable.BuyWidget_editable, false);
            // 左右两面的宽度
            int imageWidth = typeArray.getDimensionPixelSize(R.styleable.BuyWidget_ImageWidth, -1);
            // 中间内容框的宽度
            int contentWidth = typeArray.getDimensionPixelSize(R.styleable.BuyWidget_contentWidth, -1);
            // 中间字体的大小
            int contentTextSize = typeArray.getDimensionPixelSize(R.styleable.BuyWidget_contentTextSize, -1);
            // 中间字体的颜色
            int contentTextColor = typeArray.getColor(R.styleable.BuyWidget_contentTextColor, 0xff000000);
            // 整个控件的background
            Drawable background = typeArray.getDrawable(R.styleable.BuyWidget_all_background);
            // 左面控件的背景
            Drawable leftBackground = typeArray.getDrawable(R.styleable.BuyWidget_leftBackground);
            // 右面控件的背景
            Drawable rightBackground = typeArray.getDrawable(R.styleable.BuyWidget_rightBackground);
            // 中间控件的背景
            Drawable contentBackground = typeArray.getDrawable(R.styleable.BuyWidget_contentBackground);
            // 左面控件的资源
            Drawable leftResources = typeArray.getDrawable(R.styleable.BuyWidget_leftResources);
            // 右面控件的资源
            Drawable rightResources = typeArray.getDrawable(R.styleable.BuyWidget_rightResources);
            // 资源回收
            typeArray.recycle();

            LayoutInflater.from(context).inflate(R.layout.layout_buy_widget, this);

            icPlus = findViewById(R.id.ic_plus);
            icMinus = findViewById(R.id.ic_minus);
            etInput = findViewById(R.id.et_input);
            View bgView = findViewById(R.id.ly_navigator);

            icPlus.setOnClickListener(this);
            icMinus.setOnClickListener(this);
            etInput.addTextChangedListener(this);

            setEditable(editable);
            etInput.setTextColor(contentTextColor);

            etInput.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(isEdit){
                        CartEditPopup popup = new CartEditPopup(getContext(), mFragment, getNumber());
                        popup.setOnSuccessListener(new CartEditPopup.OnSuccessListener(){
                            @Override
                            public void onSuccess(int num) {
                                if(minPurchaseQty > 0){
                                    if(num < minPurchaseQty){
                                        //补全
                                        inputValue = minPurchaseQty;
                                    }else {
                                        if(mStep > 1){
                                            if(num % minPurchaseQty != 0){
                                                inputValue += (minPurchaseQty - inputValue % minPurchaseQty);
                                            } else {
                                                inputValue = num;
                                            }
                                        } else {
                                            inputValue = num;
                                        }
                                    }
                                }else {
                                    inputValue = num;
                                }
                                onNumberInput();
                            }
                        });
                        if (!popup.isShowing()) {
                            //显示窗口 设置layout在PopupWindow中显示的位置
                            popup.showAtLocation(etInput, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 0);
                        }

                    }
                }
            });

            // 设置两边按钮的宽度
            if (imageWidth > 0) {
                LayoutParams textParams = new LayoutParams(imageWidth, LayoutParams.MATCH_PARENT);
                icPlus.setLayoutParams(textParams);
                icMinus.setLayoutParams(textParams);
            }

            // 设置中间输入框的宽度
            if (contentWidth > 0) {
                LayoutParams textParams = new LayoutParams(contentWidth, LayoutParams.MATCH_PARENT);
                etInput.setLayoutParams(textParams);
            }
            if (contentTextColor > 0) {
                etInput.setTextSize(contentTextColor);
            }
            if (contentTextSize > 0) {
                etInput.setTextSize(TypedValue.COMPLEX_UNIT_PX, contentTextSize);
            }
            if (background != null) {
                setBackgroundDrawable(background);
                bgView.setBackground(background);
            }

            if (contentBackground != null) {
                etInput.setBackground(contentBackground);
            }

            if (leftBackground != null) {
                icMinus.setBackground(leftBackground);
            }

            if (rightBackground != null) {
                icPlus.setBackground(rightBackground);
            }
            if (leftResources != null) {
                icMinus.setImageDrawable(leftResources);
            }
            if (rightResources != null) {
                icPlus.setImageDrawable(rightResources);
            }
        }
    }

    private void setEditable(boolean editable) {
        if (editable) {
            etInput.setFocusable(true);
            etInput.setKeyListener(new DigitsKeyListener());
        } else {
            etInput.setFocusable(false);
            etInput.setKeyListener(null);
        }
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.ic_plus) {
            // 加
            isAdd = true;
            if (inputValue < Math.min(mBuyMax, inventory)) {
                if(minPurchaseQty > 0){
                    if(inputValue < minPurchaseQty){
                        //补全
                        inputValue = minPurchaseQty;
                    }else {
                        if(mStep > 1){
                            if(inputValue % minPurchaseQty != 0){
                                inputValue += (minPurchaseQty - inputValue % minPurchaseQty);
                            } else {
                                inputValue += mStep;
                            }
                        } else {
                            inputValue += mStep;
                        }
                    }
                }else {
                    inputValue += mStep;
                }
                //正常添加
                //etInput.setText("" + inputValue);
                onNumberInput();
            } else if (inventory < mBuyMax) {
                //库存不足
                warningForInventory();
            } else {
                //超过最大购买数
                warningForBuyMax();
            }
        } else if (id == R.id.ic_minus) {
            // 减
            isAdd = false;
            if (inputValue > mBuyMin) {
                if(minPurchaseQty > 0){
                    if(inputValue <= minPurchaseQty){
                        inputValue = 0;
                    }else {
                        if(mStep > 1){
                            if(inputValue % minPurchaseQty != 0){
                                inputValue -= inputValue % minPurchaseQty;
                            }else {
                                inputValue -= mStep;
                            }
                        } else {
                            inputValue -= mStep;
                        }
                    }
                } else {
                    inputValue -= mStep;
                }
                //etInput.setText(inputValue + "");
                onNumberInput();
            } else {
                // 低于最小购买数
                warningForBuyMin();
            }
        } else if (id == R.id.et_input) {
            // 输入框
            etInput.setSelection(etInput.getText().toString().length());
        }
    }

    private void update() {
        etInput.setText(Math.min(Math.min(inputValue, mBuyMax), inventory) + "");
    }

    /**
     * 低于最小购买数
     * Warning for buy min.
     */
    private void warningForBuyMin() {
        if (mOnWarnListener != null) mOnWarnListener.onWarningForBuyMin(mBuyMin);
    }

    /**
     * 超过的最大购买数限制
     * Warning for buy max.
     */
    private void warningForBuyMax() {
        if (mOnWarnListener != null) mOnWarnListener.onWarningForBuyMax(mBuyMax);
    }

    /**
     * 超过的库存限制
     * Warning for inventory.
     */
    private void warningForInventory() {
        if (mOnWarnListener != null) mOnWarnListener.onWarningForInventory(inventory);
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        //onNumberInput();
    }

    /**
     * 监听输入的数据变化
     */
    private void onNumberInput() {
        //当前数量
        int count = getNumber();
        if (count < mBuyMin) {
            //手动输入
            inputValue = mBuyMin;
            etInput.setText(inputValue + "");
            if (mOnChangeValueListener != null) {
                mOnChangeValueListener.onChangeValue(inputValue, mPosition);
            }
            return;
        }
        int limit = Math.min(mBuyMax, inventory);
        if (count > limit) {
            if (inventory < mBuyMax) {
                //库存不足
                warningForInventory();
            } else {
                //超过最大购买数
                warningForBuyMax();
            }
        } else {
            inputValue = count;
            if (mOnChangeValueListener != null) {
                mOnChangeValueListener.onChangeValue(inputValue, mPosition);
            }
        }
    }

    public BuyWidget setCurrentNumber(int currentNumber) {
        if (currentNumber < mBuyMin) {
            inputValue = mBuyMin;
        } else {
            inputValue = Math.min(Math.min(mBuyMax, inventory), currentNumber);
        }
        etInput.setText(inputValue + "");
        return this;
    }

    public int getInventory() {
        return inventory;
    }

    public BuyWidget setInventory(int inventory) {
        this.inventory = inventory;
        update();
        return this;
    }

    public BuyWidget setBean(Object bean) {
        this.inventory = inventory;
        return this;
    }

    public int getBuyMax() {
        return mBuyMax;
    }

    public BuyWidget setBuyMax(int buyMax) {
        mBuyMax = buyMax;
        update();
        return this;
    }

    public BuyWidget setPosition(int position) {
        mPosition = position;
        return this;
    }

    public int getPosition() {
        return mPosition;
    }

    public BuyWidget setBuyMin(int buyMin) {
        mBuyMin = buyMin;
        return this;
    }

    public BuyWidget setOnWarnListener(OnWarnListener onWarnListener) {
        mOnWarnListener = onWarnListener;
        return this;
    }

    public BuyWidget setOnChangeValueListener(OnChangeValueListener onChangeValueListener) {
        mOnChangeValueListener = onChangeValueListener;
        return this;
    }

    public void setMinPurchaseQty(int minPurchaseQty) {
        this.minPurchaseQty = minPurchaseQty;
    }

    public void setIsEdit(boolean isEdit) {
        this.isEdit = isEdit;
    }
    public void setBaseFragment(BaseFragment fragment) {
        this.mFragment = fragment;
    }

    public int getStep() {
        return mStep;
    }

    public BuyWidget setStep(int step) {
        mStep = step;
        return this;
    }

    public boolean getIsAdd() {
        return isAdd;
    }

    @Override
    public void afterTextChanged(Editable s) {
    }

    /**
     * 得到输入框的数量
     */
    public int getNumber() {
        try {
            int etInputNum = Integer.parseInt(etInput.getText().toString());
            return inputValue;
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        etInput.setText(mBuyMin + "");
        return mBuyMin;
    }

    public interface OnWarnListener {
        void onWarningForInventory(int inventory);

        void onWarningForBuyMax(int max);

        void onWarningForBuyMin(int min);
    }

    public static class OnSimpleWareListener implements OnWarnListener {
        @Override
        public void onWarningForInventory(int inventory) {
        }

        @Override
        public void onWarningForBuyMax(int max) {
        }

        @Override
        public void onWarningForBuyMin(int min) {
        }
    }

    public interface OnChangeValueListener {
        void onChangeValue(int value, int position);
    }

}
