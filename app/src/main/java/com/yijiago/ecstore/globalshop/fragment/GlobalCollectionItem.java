package com.yijiago.ecstore.globalshop.fragment;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.makeramen.roundedimageview.RoundedImageView;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.service.shopdetails.bean.ShopDetailBean;

import org.greenrobot.eventbus.EventBus;

import butterknife.BindView;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class GlobalCollectionItem extends LinearLayout implements View.OnClickListener {

    /**
     * 头部信息
     */
    @BindView(R.id.iv_shop_logo)
    RoundedImageView ivShopLogo;
    /**
     * 店铺名
     */
    @BindView(R.id.tv_shop_name)
    TextView tvShopName;
    /**
     * 关注数
     */
    @BindView(R.id.tv_follow_num)
    TextView tvFollowNum;
    /**
     * 收藏
     */
    @BindView(R.id.iv_collection)
    ImageView ivCollection;
    @BindView(R.id.tv_collection_text)
    TextView tvCollectionText;

    /**
     * 判断是否已经收藏
     */
    private int mIsCollectShop;

    BaseFragment mFragment;
    private String mShopId;
    private ShopDetailBean.DataBean mCurShopDataBean;

    public GlobalCollectionItem(Context context) {
        super(context);
    }

    public void setFragment(BaseFragment fragment, String mShopId, ShopDetailBean.DataBean mCurShopDataBean) {
        mFragment = fragment;
        this.mShopId = mShopId;
        this.mCurShopDataBean = mCurShopDataBean;
    }

    public GlobalCollectionItem(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public GlobalCollectionItem(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        //findViewById(R.id.wx_login).setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        switch (id) {
            /*case R.id.wx_login:
                weixinLogin();
                break;*/
        }
    }

    /**
     * 查询是否收藏该店铺
     */
    private void getCollectedState() {
        if (TextUtils.isEmpty(mShopId)) {
            return;
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .queryShopFavorite(mShopId, "3", "3", "2100001", "")
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    mIsCollectShop = result.getData().getIsFavorite();
                    if (result.getData().getIsFavorite() == 0) {//未收藏
                        tvCollectionText.setText("收藏");
                        tvCollectionText.setTextColor(getResources().getColor(R.color.color_666666));
                        ivCollection.setImageResource(R.mipmap.no_collection_icon);
                        updateFavoriteNum(false);
                    } else {
                        tvCollectionText.setText("已收藏");
                        tvCollectionText.setTextColor(getResources().getColor(R.color.card_red_color));
                        ivCollection.setImageResource(R.mipmap.ic_already_collection);
                        updateFavoriteNum(true);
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
            if (!mFragment.isDestroyed && tvFollowNum != null) {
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
                    tvFollowNum.setText(favoriteNum + "人关注");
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
            if (TextUtils.isEmpty(mShopId)) {
                return;
            }
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .addShopFavorite(mShopId, "3", "3", "2100001")
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState();
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        } else {
            //删除收藏状态
            if (TextUtils.isEmpty(mShopId)) {
                return;
            }
            RetrofitClient.getInstance()
                    .getNewApiService()
                    .deleteShopFavorite(mShopId, "3", "3", "2100001")
                    .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        getCollectedState();
                    }, throwable -> {
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
    }
}
