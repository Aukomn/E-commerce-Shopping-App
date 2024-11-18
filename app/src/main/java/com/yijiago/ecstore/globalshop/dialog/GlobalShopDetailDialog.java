package com.yijiago.ecstore.globalshop.dialog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.willy.ratingbar.ScaleRatingBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.o2ohome.shopdetails.fragment.HomeShopDetailsFragment;
import com.yijiago.ecstore.order.platform.bean2.CheckoutBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.popup.HomeShopDetailInfoPop;
import com.yijiago.ecstore.service.shopdetails.bean.ServiceShopInfoBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.service.shopdetails.fragment.ServiceShopQualificationsFragment;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.dialog.BaseDialog;

import org.w3c.dom.ProcessingInstruction;
import org.w3c.dom.Text;

import java.io.PipedReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import me.yokeyword.fragmentation.SupportFragment;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import timber.log.Timber;

/**
 * ClassName: DeliveryTimeListDialog
 * Description: 全球购店铺详情信息
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.o2ohome.dialog
 * @date 2021/6/27 6:51 PM
 */
public class GlobalShopDetailDialog extends BaseDialog {
    private TextView tvShopName;
    private ScaleRatingBar lyRating;
    private TextView tvStartNum;
    private RoundedImageView ivShopLogo;
    private TextView tvShopIntroduce;
    private TextView tvShopDesc;

    private SupportFragment mFragment;
    private String mStoreId;

    public GlobalShopDetailDialog(SupportFragment fragment, Context context, String storeId) {
        super(context);
        this.mFragment = fragment;
        this.mStoreId = storeId;
    }

    @Override
    public void onConfigure(Window window, AppBaseContainer.LayoutParams contentViewLayoutParams) {
        //设置位置在屏幕底部
        window.setGravity(Gravity.BOTTOM);
        //设置弹入弹出动画
        window.setWindowAnimations(R.style.Theme_dialog_loading);
        //设置为全屏dialog
        WindowManager.LayoutParams params = window.getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = WindowManager.LayoutParams.WRAP_CONTENT;
    }

    @NonNull
    @Override
    public View getContentView(AppBaseContainer parent) {
        parent.setBackgroundColor(Color.TRANSPARENT);
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_global_shop_detail, parent, false);
        initView(view);
        return view;
    }

    /**
     * 初始化view
     */
    private void initView(View view) {
        tvShopName = view.findViewById(R.id.tv_shop_name);
        lyRating = view.findViewById(R.id.ly_rating);
        tvStartNum = view.findViewById(R.id.tv_start_num);
        ivShopLogo = view.findViewById(R.id.iv_shop_logo);
        tvShopIntroduce = view.findViewById(R.id.tv_shop_introduce);
        tvShopDesc = view.findViewById(R.id.tv_shop_desc);

        TextView tvLookNatural = view.findViewById(R.id.tv_look_natural);
        tvLookNatural.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //查看资质
                showShopInfoPop();
            }
        });
    }

    public void setData(ShopDetailBean.DataBean bean) {
        if (bean == null) {
            return;
        }
        Glide.with(getContext()).load(bean.getLogoUrl()).into(ivShopLogo);
        tvShopName.setText(bean.getDepartmentName());
        float rate = Float.parseFloat(bean.getMerchantRate());
        lyRating.setRating(rate);
        tvStartNum.setText(rate + "");
        tvShopIntroduce.setText(bean.getShortDesc());
        tvShopDesc.setText(bean.getDesc());
    }

    /**
     * 取店铺资质信息
     */
    @SuppressLint("CheckResult")
    private void showShopInfoPop() {
        if (TextUtils.isEmpty(mStoreId)) {
            return;
        }
        DialogUtil.showLoadingDialog(getContext());
        RequestBody requestBody = RequestBody.create(MediaType.parse("text/plain"), mStoreId);
        RetrofitClient.getInstance().getNewApiService()
                .getShopInfo(requestBody)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    DialogUtil.dismissLoadingDialog();
                    handlerShopInfo(result);
                    //((SupportFragment) fragment).start(ServiceShopQualificationsFragment.getInstance(pics));
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 处理店铺信息
     */
    private void handlerShopInfo(ServiceShopInfoBean shopInfoBean) {
        if (shopInfoBean == null || shopInfoBean.getData() == null) {
            if(shopInfoBean!=null && !TextUtils.isEmpty(shopInfoBean.getMessage())){
                ToastUtil.alert(getContext(),shopInfoBean.getMessage());
            }
            return;
        }
        if (shopInfoBean.getData().getListObj() == null || shopInfoBean.getData().getListObj().isEmpty()) {
            return;
        }

        try {
            ArrayList<String> fileUrls = new ArrayList<>();
            for (ServiceShopInfoBean.DataBean.Item item : shopInfoBean.getData().getListObj()) {
                String fileUrl = item.getFileUrl();
                if (TextUtils.isEmpty(fileUrl)) {
                    return;
                }
                if (fileUrl.contains(",")) {
                    String[] arrUrls = fileUrl.split(",");
                    fileUrls.addAll(Arrays.asList(arrUrls));
                } else {
                    fileUrls.add(fileUrl);
                }
            }
            GlobalShopDetailDialog.this.dismiss();
            if (mFragment != null) {
                ((SupportFragment) mFragment).start(ServiceShopQualificationsFragment.getInstance(fileUrls));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean showNavigationBar() {
        return false;
    }

    private GlobalShopCallBack callBack;

    public void setGlobalShopCallBack(GlobalShopCallBack callBack) {
        this.callBack = callBack;
    }

    public interface GlobalShopCallBack {
        void onCallBack();
    }
}
