package cn.walmart.app.wemother.goods.detail.adapter;

import android.content.Context;
import android.text.TextUtils;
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


public class BannerMultipleTypesAdapter extends BannerAdapter<GoodsBannerBean, RecyclerView.ViewHolder> {

    private final Context context;
    private final SparseArray<RecyclerView.ViewHolder> vHMap = new SparseArray<>();
    private final List<GoodsBannerBean> list;
    private final OnVideoClickListener fullWindowsListener;
    private boolean isMiddle;

    public BannerMultipleTypesAdapter(Context context, List<GoodsBannerBean> list, OnVideoClickListener fullWindowsListener, boolean isMiddle) {
        super(list);
        this.list = list;
        this.context = context;
        this.fullWindowsListener = fullWindowsListener;
        this.isMiddle = isMiddle;
    }

    @Override
    public RecyclerView.ViewHolder onCreateHolder(ViewGroup parent, int viewType) {
        if (viewType == 7 || viewType == 4) {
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
        if (holder.getItemViewType() == 7 || holder.getItemViewType() == 4) {
            BannerVideoHolder videoHolder = (BannerVideoHolder) holder;
            videoHolder.player.setUp(TextUtils.isEmpty(data.url1300)?data.pictureUrl:data.url1300, true, null);

            ImageView imageView = new ImageView(context);
            Glide.with(imageView).load(TextUtils.isEmpty(data.url1300)?data.pictureUrl:data.url1300).centerCrop().into(imageView);
            videoHolder.player.setThumbImageView(imageView);
            imageView.setOnClickListener(v -> {
                fullWindowsListener.click(data.pictureUrl);
            });
            vHMap.append(position, videoHolder);
        } else {
            BannerImageHolder imageHolder = (BannerImageHolder) holder;
            if (position == 0) {
                Glide.with(imageHolder.imageView)
                        .load(TextUtils.isEmpty(data.url1300)?data.pictureUrl:data.url1300)
                        .error(R.drawable.ic_goods_detail_default_svg)
                        .centerCrop()
                        .thumbnail(Glide.with(imageHolder.imageView)
                                .load(isMiddle ? data.url600 : data.url300)
                        ) // 加载缩略图
                        .into(imageHolder.imageView);


                ;
            } else {
                Glide.with(imageHolder.imageView)
                        .load(TextUtils.isEmpty(data.url1300)?data.pictureUrl:data.url1300)
                        .placeholder(R.drawable.ic_goods_detail_default_svg)
                        .error(R.drawable.ic_goods_detail_default_svg)
                        .centerCrop()
//                        .thumbnail(Glide.with(imageHolder.imageView)
//                                .load(data.url300))
                        .into(imageHolder.imageView);
            }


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
