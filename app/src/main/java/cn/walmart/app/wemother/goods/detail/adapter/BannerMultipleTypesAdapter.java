package cn.walmart.app.wemother.goods.detail.adapter;

import android.content.Context;
import android.os.Build;
import android.util.SparseArray;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.util.BannerUtils;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemmodel.GoodsBannerBean;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ScreenUtils;


public class BannerMultipleTypesAdapter extends BannerAdapter<GoodsBannerBean, RecyclerView.ViewHolder> {

    private final Context context;
    private final SparseArray<RecyclerView.ViewHolder> vHMap = new SparseArray<>();
    private final List<GoodsBannerBean> list;
    private final OnVideoClickListener fullWindowsListener;

    public BannerMultipleTypesAdapter(Context context, List<GoodsBannerBean> list, OnVideoClickListener fullWindowsListener) {
        super(list);
        this.list = list;
        this.context = context;
        this.fullWindowsListener = fullWindowsListener;
    }

    @Override
    public RecyclerView.ViewHolder onCreateHolder(ViewGroup parent, int viewType) {
        if (viewType == 7) {
            return new BannerVideoHolder(BannerUtils.getView(parent, R.layout.banner_video));
        }
        return new BannerImageHolder(BannerUtils.getView(parent, R.layout.banner_image));
    }

    @Override
    public int getItemViewType(int position) {
        return list.get(getRealPosition(position)).type;
    }

    @Override
    public void onBindView(RecyclerView.ViewHolder holder, GoodsBannerBean data, int position, int size) {
        if (holder.getItemViewType() == 7) {
            BannerVideoHolder videoHolder = (BannerVideoHolder) holder;
            videoHolder.player.setUp(data.pictureUrl, true, null);

            ImageView imageView = new ImageView(context);
            Glide.with(imageView).load(data.pictureUrl).centerCrop().into(imageView);
            videoHolder.player.setThumbImageView(imageView);
            imageView.setOnClickListener(v -> {
                fullWindowsListener.click(data.pictureUrl);
            });
            vHMap.append(position, videoHolder);
        } else {
            String format;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                format = "AVIF";
            } else {
                format = "webp";
            }
            BannerImageHolder imageHolder = (BannerImageHolder) holder;
            Glide.with(imageHolder.imageView)
                    .load(data.pictureUrl+"?eo-img.format=" + format + "&eo-img.resize=w/" + ScreenUtils.getScreenWidthNew())
                    .placeholder(R.drawable.ic_goods_detail_default_svg)
                    .error(R.drawable.ic_goods_detail_default_svg)
                    .centerCrop()
                    .into(imageHolder.imageView);

            vHMap.append(position, imageHolder);
        }
    }

    public SparseArray<RecyclerView.ViewHolder> getVHMap() {
        return vHMap;
    }

    public interface OnVideoClickListener {
        void click(String url);
    }

}
