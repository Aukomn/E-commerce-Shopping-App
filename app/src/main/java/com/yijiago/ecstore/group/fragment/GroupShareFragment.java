package com.yijiago.ecstore.group.fragment;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.login.AccountHelper;
import com.yijiago.ecstore.utils.GetBitmapUtil;
import com.yijiago.ecstore.utils.ShareWXHelper;

import java.util.HashMap;
import java.util.Map;

import butterknife.BindView;
import butterknife.OnClick;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

//推广二维码
public class GroupShareFragment extends BaseFragment {
    private final static String CAPTAIN_NAME = "captainName";
    String captainName;

    @BindView(R.id.share_image)
    ImageView share_image;

    Bitmap imageBase64;

    public static GroupShareFragment newInstance(String captainName) {
        GroupShareFragment fragment = new GroupShareFragment();
        Bundle bundle = new Bundle();
        bundle.putString(CAPTAIN_NAME, captainName);
        fragment.setArguments(bundle);
        return fragment;
    }

    @OnClick({R.id.ly_wechat_friend, R.id.ly_wechat_moments, R.id.ly_save_playbill,R.id.iv_goback})
    void onClick(View view) {
        switch (view.getId()) {
            case R.id.ly_wechat_friend:
                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneSession, imageBase64);
                break;
            case R.id.ly_wechat_moments:
                ShareWXHelper.getInstance().shareImage(getContext(), SendMessageToWX.Req.WXSceneTimeline, imageBase64);
                break;
            case R.id.ly_save_playbill:
                saveImage();
                break;
            case R.id.iv_goback:
                pop();
                break;
        }
    }

    private void saveImage() {
        share_image.setDrawingCacheEnabled(true);
        share_image.buildDrawingCache();
        Bitmap bitmap = Bitmap.createBitmap(share_image.getDrawingCache());
        share_image.setDrawingCacheEnabled(false);
        GetBitmapUtil.saveImageToGallery(bitmap);
        showToast("保存到相册成功");
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        captainName = getArguments().getString(CAPTAIN_NAME);
        getChiefShareCode();
    }

    private void getChiefShareCode() {
        final String token = AccountHelper.getInstance().getToken();
        Map<String, Object> options = new HashMap<>();
        options.put("captainName", captainName);
        options.put("scene", "kk");
        options.put("page", "pages/index/index");
        options.put("ut", token);

        RetrofitClient.getInstance().getNewApiService()
                .findChiefShareCode(options)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(chiefPromotionBean -> {
                    hideLoading();
                    getPicUrl(chiefPromotionBean.getData());
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    public void getPicUrl(String base64) {
        String s = base64.replace("data:image/png;base64,", "");
        byte[] decodedString = Base64.decode(s, Base64.DEFAULT);
        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        imageBase64 = decodedByte;
        share_image.setImageBitmap(decodedByte);
    }


    @Override
    protected int getLayoutId() {
        return R.layout.group_share;
    }
}
