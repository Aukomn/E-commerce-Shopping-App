package cn.walmart.app.wemusercenter;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gyf.immersionbar.ImmersionBar;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemother.login.AccountHelper;
import cn.walmart.app.wemother.login.bean.UserInfoBean;
import cn.walmart.app.wemusercenter.about.adapter.PictureAdapter;
import cn.walmart.app.wemusercenter.about.viewmodel.IndividualViewModel;
import cn.walmart.app.wemusercenter.about.viewmodel.PictureBean;
import cn.walmart.app.wemusercenter.usercenter.bean.GetUrlPicBean;
import cn.walmart.app.wemhome.selectcity.utils.ToastUtils;
import cn.walmart.app.wemutil.CacheUtil;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.FileUtil;
import cn.walmart.app.wemutil.ImageUtils;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemwidget.SpaceItemDecoration;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

public class ChoiceUseHeadIconFragment extends BaseFragment {

    @BindView(R.id.recycler_view)
    RecyclerView recycler_view;

    @BindView(R.id.tv_persion_picture_head_btn)
    TextView tvPersionPictureHeadBtn;

    private PictureAdapter adapter;

    private int mPosition = -1;
    private IndividualViewModel mViewModel;
    private static final String KEY_CUSTOMIZE_SWITCH = "customizeSwitch";

    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_persion_picture_update_info;
    }

    private void initInfo() {
        mViewModel = new ViewModelProvider(this).get(IndividualViewModel.class);
        List<PictureBean> list = new ArrayList<>();
        list.add(new PictureBean(1, false, R.mipmap.picture1));
        list.add(new PictureBean(2, false, R.mipmap.picture2));
        list.add(new PictureBean(3, false, R.mipmap.picture3));
        list.add(new PictureBean(4, false, R.mipmap.picture4));
        list.add(new PictureBean(5, false, R.mipmap.picture5));
        list.add(new PictureBean(6, false, R.mipmap.picture6));
        GridLayoutManager gridlayoutmanager = new GridLayoutManager(getContext(), 3);
        adapter = new PictureAdapter(R.layout.item_picture_update);
        recycler_view.addItemDecoration(new SpaceItemDecoration(ScreenUtils.dp2px(10), ScreenUtils.dp2px(10), 0, SpaceItemDecoration.GRIDLAYOUT));
        recycler_view.setLayoutManager(gridlayoutmanager);
        recycler_view.setAdapter(adapter);
        adapter.setOnItemClickListener((adapter, view, position) -> {
            mPosition = position;
            for (int i = 0; i < adapter.getData().size(); i++) {
                ((PictureBean) adapter.getData().get(i)).setSelect(i == position);
            }
            adapter.notifyDataSetChanged();

            tvPersionPictureHeadBtn.setEnabled(true);
            tvPersionPictureHeadBtn.setBackgroundResource(R.drawable.shape_persion_picture_update_button);
        });
        adapter.setNewData(list);

        mViewModel.updateLiveData.observe(getViewLifecycleOwner(), s -> {
            if (!StringUtil.isEmpty(s)) {
                ToastUtils.show("修改头像成功");
                pop();
            }
        });
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        initInfo();
    }

    @SuppressLint("CheckResult")
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.status_bar)
                .init();


    }

    @OnClick({R.id.iv_goback, R.id.tv_persion_picture_head_btn})
    public void onViewClicked(View view) {
        int i = 0;
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;

            case R.id.tv_persion_picture_head_btn:
                if (mPosition == -1) {
                    ToastUtils.show("请选择头像");
                    return;
                }
                doUploadPhoto(ImageUtils.getMipmapUri(getActivity(), adapter.getItem(mPosition).getIcon()));
                break;
        }
    }

    @SuppressLint("CheckResult")
    private void doUploadPhoto(Uri photoUri) {
        DialogUtil.showLoadingDialog(getContext());
        Observable.just(photoUri)
                .flatMap(new Function<Uri, Observable<GetUrlPicBean>>() {
                    @Override
                    public Observable<GetUrlPicBean> apply(Uri uri) throws Exception {

                        final InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
                        Bitmap bm = BitmapFactory.decodeStream(inputStream);
                        String urlType = "";
                        if (uri != null && uri.toString().contains(".")) {
                            urlType = uri.toString().substring(uri.toString().lastIndexOf("."));
                        }
                        final byte[] bytes = FileUtil.bmpToByteArray(bm, urlType);
                        final String photoBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP);

                        String str = "data:image/png;base64," + photoBase64;
                        Timber.i("Uri: %s, Base64：%s ", uri.toString(), photoBase64);

                        HashMap<String, String> map = new HashMap<>();
                        map.put("file", str);

                        Log.v("accv", "photoBase64==" + photoBase64);
                        return RetrofitClient.getInstance().getNewApiService()
                                .putStringWithForm(map)
                                .map(new ResultCodeTransformFunction<>());
                    }
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(uploadVO -> {
                    DialogUtil.dismissLoadingDialog();
                    final String uploadVOUrl = uploadVO.getUrl();
                    Log.d("===uploadVOUrl==", "==" + uploadVOUrl);
                    UserInfoBean.UserInfo userInfoBean = AccountHelper.getInstance().getUserInfo().getData().getUserInfo();
                    userInfoBean.setHeadPicUrl(uploadVOUrl);
//                    ToastUtils.show("上传成功");
                    final boolean open = CacheUtil.loadPrefsBoolean(requireContext(), KEY_CUSTOMIZE_SWITCH, false);
                    mViewModel.updateCustomizeStatus(ChoiceUseHeadIconFragment.this, open ? "1" : "0");

                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    ToastUtil.alert(getContext(), throwable.getMessage());

                    Timber.e(throwable, throwable.getMessage());
                });
    }
}

