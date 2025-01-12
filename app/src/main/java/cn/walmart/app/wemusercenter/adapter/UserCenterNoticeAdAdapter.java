package cn.walmart.app.wemusercenter.adapter;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageWebpUrl;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.youth.banner.adapter.BannerAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemhome.bean.PictureListBean;
import cn.walmart.app.wemutil.GlideUtils;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

public class UserCenterNoticeAdAdapter extends BannerAdapter<PictureListBean, BaseViewHolderExt> {

    private final Fragment fragment;
    private final View.OnClickListener onClickListener;
    private int screenWidth;

    public UserCenterNoticeAdAdapter(Fragment fragment, List<PictureListBean> datas, View.OnClickListener onClickListener) {
        super(datas);
        this.fragment = fragment;
        this.onClickListener = onClickListener;
        screenWidth = ScreenUtils.getScreenWidthNew()-ScreenUtils.dp2px(16);
    }

    @Override
    public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
        return new BaseViewHolderExt(LayoutInflater.from(parent.getContext()).inflate(R.layout.fragment_mine_ad_item, parent, false));
    }

    @Override
    public void onBindView(BaseViewHolderExt holder, PictureListBean data, int position, int size) {
        ImageView imageView = holder.getView(R.id.iv_iamge);
        if (null != data) {
//            Glide.with(mContext).load(item.getPictureUrl() + "?eo-img.format=webp&eo-img.resize=w/" + ScreenUtils.dp2px(48))
//                    .apply(new RequestOptions()
//                            .apply(GlideUtils.circleCrop(12))
//                            .error(R.drawable.wem_image_product_placeholder)
//                            .placeholder(R.drawable.wem_image_product_placeholder))
//                    .into(imageView);


            holder.loadImage(R.id.iv_iamge, fragment.getContext(), data.getImgSrc() + getImageWebpUrl() + ScreenUtils.dp2px(screenWidth));
        }
        if (onClickListener != null) {
            imageView.setTag(data);
            imageView.setOnClickListener(onClickListener);
        }
    }
}

