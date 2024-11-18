package com.yijiago.ecstore.group.fragment;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.Constant;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.platform.home.bean.PictureListBean;
import com.yijiago.ecstore.platform.usercenter.fragment.paymentsetting.OpenPartnersFragment;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.ShareWXHelper;
import com.yijiago.ecstore.utils.ToastUtil;
import com.yijiago.ecstore.widget.RatioImageView;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.indicator.CircleIndicator;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import razerdp.widget.QuickPopup;
import timber.log.Timber;

//合伙人推荐
public class PartnerShareFragment extends BaseFragment {

    private final static String PARTNER_ID = "partnerId";
    private final static int REFRESH_COMPLETE = 0;
    String partnerId;

    @BindView(R.id.ly_banner)
    Banner lyBanner;

    @BindView(R.id.recycler_explain)
    RecyclerView recycler_explain;

    List<String> picList = new ArrayList<>();
    List<Integer> mipPicList = new ArrayList<>();

    List<String> stringList = new ArrayList<>();

    public static PartnerShareFragment newInstance(String partnerId) {
        PartnerShareFragment fragment = new PartnerShareFragment();
        Bundle bundle = new Bundle();
        bundle.putString(PARTNER_ID, partnerId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @OnClick({R.id.iv_goback, R.id.generate_poster})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.generate_poster:
                if(picList.size() < 3){
                    return;
                }
                addSharePosterRecode();
                String picUrl = picList.get(lyBanner.getCurrentItem() - 1);
                returnBitMap(picUrl);
                showLoading();
                mHandler.sendEmptyMessageDelayed(REFRESH_COMPLETE, 1500);
                break;
        }
    }


    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f6f7fb)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        partnerId = getArguments().getString(PARTNER_ID);
        picList.clear();
        getChiefShareCode();

        stringList.add("分享专属海报给好友。");
        stringList.add("好友通过海报扫码进入小程序，TA将成为你的下属团长。");
        recycler_explain.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        recycler_explain.setAdapter(new ExplainListItemAdapter(stringList));

        initBitmapList();
    }

    private void initBitmapList() {
        mipPicList.add(R.mipmap.partner_share_bg_1);
        mipPicList.add(R.mipmap.partner_share_bg_2);
        mipPicList.add(R.mipmap.partner_share_bg_3);
        lyBanner.setVisibility(View.VISIBLE);
        lyBanner.setIndicator(new CircleIndicator(getContext()));
        BannerItemAdapter mBannerAdapter = new BannerItemAdapter(mipPicList);
        lyBanner.setAdapter(mBannerAdapter);
        lyBanner.setBannerGalleryEffect(20, 20, 20);
    }

    public class ExplainListItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {
        public ExplainListItemAdapter(@Nullable List<String> data) {
            super(R.layout.partner_share_item_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.setText(R.id.tv_tip, item);
        }
    }

    private void addSharePosterRecode() {
        Map<String, Object> options = new HashMap<>();
        options.put("id", partnerId);
        options.put("platformId", 1);

        RetrofitClient.getInstance().getNewApiService()
                .addSharePosterRecode(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    int bannerId = 3;
    private void getChiefShareCode() {
        Map<String, Object> options = new HashMap<>();
        options.put("partnerId", partnerId);
        options.put("bannerId", bannerId);
        options.put("scene", partnerId);
        options.put("path", "pages/expand/pages/guidePage/index");
        if (!Constant.isOnline()) {
            options.put("checkPath", 0);
            options.put("envVersion", "trial");
        }

        RetrofitClient.getInstance().getNewApiService()
                .inviteCaptain(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.getData() != null) {
                        picList.add(result.getData());
                    }
                    bannerId --;
                    if(bannerId > 0){
                        getChiefShareCode();
                    }
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    class BannerItemAdapter extends BannerAdapter<Integer, BaseViewHolderExt> {

        public BannerItemAdapter(List<Integer> datas) {
            super(datas);
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(getContext(), R.layout.partner_share_item, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);
            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, Integer data, int position, int size) {
            ((ImageView) holder.getView(R.id.iv_banner_picture)).setImageResource(data);
        }
    }

    private void showPlaybillPopup() {
        final QuickPopup quickPopup = QuickPopupBuilder.with(getContext())
                .contentView(R.layout.popup_share_playbill)
                .config(new QuickPopupConfig()
                        .withClick(R.id.ly_wechat_friend, v -> {
                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, playbillBitmap);
                            }
                        }, true)
                        .withClick(R.id.ly_wechat_moments, v -> {
                            if (playbillBitmap != null) {
                                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, playbillBitmap);
                            }

                        }, true)
                        .withClick(R.id.iv_close, null, true)
                        .withDismissAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(false))
                        .withShowAnimation(SimpleAnimationUtils.getDefaultScaleAnimation(true))
                        .dismissOnOutSideTouch(true)
                )
                .show();

        //设置海报图片内容
        ImageView billPic = quickPopup.findViewById(R.id.iv_playbill_image);
        if (playbillBitmap != null) {
            billPic.setImageBitmap(playbillBitmap);
        }
        //赋值海报bitmap
        //playbillBitmap = “xxx”;

        // 保存图片
        quickPopup.findViewById(R.id.ly_save_playbill).setOnClickListener(v -> {
            final View playbillLy = quickPopup.findViewById(R.id.iv_playbill_image);

            playbillLy.setDrawingCacheEnabled(true);
            playbillLy.buildDrawingCache();

            Bitmap bitmap = Bitmap.createBitmap(playbillLy.getDrawingCache());
            playbillLy.setDrawingCacheEnabled(false);

            GetBitmapUtil.saveImageToGallery(bitmap);

            ToastUtil.alert(getContext(), "保存到相册成功");

            quickPopup.dismiss();
        });
    }

    Bitmap playbillBitmap;
    public Bitmap returnBitMap(final String url){
        new Thread(new Runnable() {
            @Override
            public void run() {
                URL imageurl = null;

                try {
                    imageurl = new URL(url);
                } catch (MalformedURLException e) {
                    e.printStackTrace();
                }
                try {
                    HttpURLConnection conn = (HttpURLConnection)imageurl.openConnection();
                    conn.setDoInput(true);
                    conn.connect();
                    InputStream is = conn.getInputStream();
                    playbillBitmap = BitmapFactory.decodeStream(is);
                    is.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }).start();
        return playbillBitmap;
    }

    private Handler mHandler = new Handler() {
        public void handleMessage(android.os.Message msg) {
            switch (msg.what) {
                case REFRESH_COMPLETE:
                    hideLoading();
                    showPlaybillPopup();
                    break;
            }
        }
    };

    @Override
    protected int getLayoutId() {
        return R.layout.partner_share;
    }
}
