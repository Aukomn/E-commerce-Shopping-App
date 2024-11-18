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
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.makeramen.roundedimageview.RoundedImageView;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.willy.ratingbar.ScaleRatingBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.event.RefreshCollectionGoodsInfo;
import com.yijiago.ecstore.event.RefreshCollectionInfo;
import com.yijiago.ecstore.service.shopdetails.bean.ServiceShopInfoBean;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;
import com.yijiago.ecstore.service.shopdetails.fragment.ServiceShopQualificationsFragment;
import com.yijiago.ecstore.utils.DialogUtil;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.AppBaseContainer;
import com.yijiago.ecstore.widget.dialog.BaseDialog;

import org.greenrobot.eventbus.EventBus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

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
public class NewGlobalShopDetailDialog extends BaseDialog {
    private TextView tvShopName;
    private TextView tvStartNum;
    private RoundedImageView ivShopLogo;
    private TextView tvShopIntroduce;
    private TextView tvShopDesc;
    private TextView tvCollectionText;
    private ImageView ivCollection;

    private BaseFragment mFragment;
    private String mStoreId;

    /**
     * 判断是否已经收藏
     */
    private int mIsCollectShop;

    public NewGlobalShopDetailDialog(BaseFragment fragment, Context context, String storeId) {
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
        View view = LayoutInflater.from(mContext).inflate(R.layout.dialog_global_shop_detail_new, parent, false);
        initView(view);
        return view;
    }

    /**
     * 初始化view
     */
    private void initView(View view) {
        tvShopName = view.findViewById(R.id.tv_shop_name);
        tvStartNum = view.findViewById(R.id.tv_start_num);
        ivShopLogo = view.findViewById(R.id.iv_shop_logo);
        tvShopIntroduce = view.findViewById(R.id.tv_shop_introduce);
        tvShopDesc = view.findViewById(R.id.tv_shop_desc);
        tvCollectionText = view.findViewById(R.id.tv_collection_text);
        ivCollection = view.findViewById(R.id.iv_collection);

        TextView tvLookNatural = view.findViewById(R.id.tv_look_natural);
        tvLookNatural.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //查看资质
                showShopInfoPop();
            }
        });
        RelativeLayout rl_collection = view.findViewById(R.id.rl_collection);
        rl_collection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                changeCollectionState();
            }
        });
    }

    /**
     * 绑定店铺信息
     */
    private ShopDetailBean.DataBean mCurShopDataBean;
    public void setData(ShopDetailBean.DataBean bean) {
        if (bean == null) {
            return;
        }
        getStoreInfo();
        Glide.with(getContext()).load(bean.getLogoUrl()).into(ivShopLogo);
        tvShopName.setText(bean.getDepartmentName());
        tvStartNum.setText("收藏人数 "+bean.getFavoriteNum());
        tvShopIntroduce.setText(bean.getShortDesc());
        tvShopDesc.setText(bean.getDesc());
        getCollectedState(false);
    }

    /**
     * 获取头部店铺信息
     * 2106150000000155
     */
    private void getStoreInfo() {
        if (TextUtils.isEmpty(mStoreId)) {
            return;
        }
        Map<String, Object> option = new HashMap<>();
        option.put("storeId", mStoreId);
        RetrofitClient.getInstance()
                .getNewApiService()
                .getStoreHome(option)
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(restut -> {
                    mCurShopDataBean = restut.getData();
                }, throwable -> {
                });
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
            NewGlobalShopDetailDialog.this.dismiss();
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

    /**
     * 查询是否收藏该店铺
     */
    private void getCollectedState(boolean change) {
        if (TextUtils.isEmpty(mStoreId)) {
            return;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryShopFavorite(mStoreId, "3", "3", "2100001", "")
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mIsCollectShop = result.getData().getIsFavorite();
                    if (result.getData().getIsFavorite() == 0) {//未收藏
                        tvCollectionText.setText("收藏");
                        tvCollectionText.setTextColor(mFragment.getResources().getColor(R.color.color_666666));
                        ivCollection.setImageResource(R.mipmap.no_collection_icon);
                        if(change)updateFavoriteNum(false);
                    } else {
                        tvCollectionText.setText("已收藏");
                        tvCollectionText.setTextColor(mFragment.getResources().getColor(R.color.card_red_color));
                        ivCollection.setImageResource(R.mipmap.ic_already_collection);
                        if(change)updateFavoriteNum(true);
                    }
                    if(change){
                        EventBus.getDefault().post(new RefreshCollectionInfo());
                        EventBus.getDefault().post(new RefreshCollectionGoodsInfo());
                    }
                }, throwable -> {
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    /**
     * 更新关注数
     */
    private void updateFavoriteNum(boolean isType) {
        try {
            if (!mFragment.isDestroyed && tvStartNum != null) {
                if (mCurShopDataBean != null) {
                    int favoriteNum = mCurShopDataBean.getFavoriteNum();
                    if (isType) {
                        favoriteNum = favoriteNum + 1;
                    } else {
                        if (favoriteNum > 0) {
                            favoriteNum = favoriteNum - 1;
                        }
                    }
                    mCurShopDataBean.setFavoriteNum(favoriteNum);
                    tvStartNum.setText("收藏人数 "+favoriteNum);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 修改收藏状态
     */
    private void changeCollectionState() {
        if (mIsCollectShop == 0) {//未收藏
            if (TextUtils.isEmpty(mStoreId)) {
                return;
            }
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .addShopFavorite(mStoreId, "3", "3", "2100001")
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState(true);
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        } else {
            //删除收藏状态
            if (TextUtils.isEmpty(mStoreId)) {
                return;
            }
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .deleteShopFavorite(mStoreId, "3", "3", "2100001")
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState(true);
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
    }
}
