package cn.walmart.app.order.layout;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.AttributeSet;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;

import cn.walmart.app.R;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.event.RemarkEvent;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.utils.ToastUtil;
import cn.walmart.app.widget.keyboad.KeyboardVisibleEvent;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.HashMap;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: RemarkLayout
 * Description:订单备注
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.layout
 * @date 2021/7/14 8:02 PM
 */
public class RemarkLayout extends LinearLayout {
    /**
     * 记录多个备注
     */
    private HashMap<Long, String> remarkMap = new HashMap<>();

    private EditText etRemark;

    /**
     * 是否输入了备注
     */
    private boolean isInputReMarkEnd = true;

    /**
     * 主动保持
     */
    private boolean isActiveSave = false;

    private CheckoutBean.MerchantList mCurMerchantList;

    public RemarkLayout(Context context) {
        super(context);
        initView(context);
    }

    public RemarkLayout(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public RemarkLayout(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public void initView(Context context) {
        inflate(context, R.layout.include_checkout_order_notes, this);
        etRemark = findViewById(R.id.et_remark);
        etRemark.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                isInputReMarkEnd = false;
            }

            @Override
            public void afterTextChanged(Editable editable) {
                //软键盘已经隐藏,做逻辑
                isInputReMarkEnd = true;
            }
        });
        etRemark.post(new Runnable() {
            @Override
            public void run() {
                etRemark.setHintTextColor(Color.parseColor("#888E91"));
            }
        });
    }

    /**
     * 设置数据
     */
    public void setRemarkData(CheckoutBean.MerchantList merchantList) {
        this.mCurMerchantList = merchantList;
        if (merchantList != null) {
            etRemark.setText(!TextUtils.isEmpty(merchantList.getRemark()) ? merchantList.getRemark() : "");
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEventMainThread(KeyboardVisibleEvent event) {
        //Toast.makeText(getContext(), event.isVisible ? "键盘弹起" : "键盘收起", Toast.LENGTH_SHORT).show();
        if (event.isVisible) {
            return;
        }
        try {
            String content = etRemark.getText().toString().trim();
            long merchantId = mCurMerchantList != null ? mCurMerchantList.getMerchantId() : 0;
            String getRemark = TextUtils.isEmpty(remarkMap.get(merchantId)) ? "" : remarkMap.get(merchantId);
            if (!content.equals(getRemark) && isInputReMarkEnd) {
                remarkMap.put(merchantId, content);
                saveRemarkInfo(content);
                isInputReMarkEnd = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 保存备注信息
     * {
     * "areaCode": "110114",
     * "platformId": 3,
     * "id": 0,
     * "remark": "那你就买",
     * "companyId": 3000
     * }
     */
    @SuppressLint("CheckResult")
    private void saveRemarkInfo(String remarkContent) {
        Map<String, Object> options = new HashMap<>();
        ShareInfo info = ShareInfo.getInstance();
        options.put("areaCode", info.getAreaCode());
        options.put("platformId", "3");
        options.put("id", mCurMerchantList != null ? mCurMerchantList.getId() : 0);
        options.put("remark", remarkContent);
        RetrofitClient.getInstance().getNewApiService()
                .saveRemarkInfo(options)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(jsonObject -> {
                    if (isActiveSave) {
                        return;
                    }
                    if (callBack != null) {
                        callBack.onCallBack();
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                    ToastUtil.alertCenter(getContext(), throwable.getMessage());
                });
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        //Log.e("remarkLayout", "remark---onAttachedToWindow");
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        //Log.e("remarkLayout", "remark---onDetachedFromWindow");
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
    }

    public RemarkCallBack callBack;

    public void setCallBackListener(RemarkCallBack callBack) {
        this.callBack = callBack;
    }

    public interface RemarkCallBack {
        void onCallBack();
    }
}
