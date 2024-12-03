package cn.walmart.app.detail.adapter;

import android.content.Context;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.util.BannerUtils;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.platform.goods.bean.GoodsBannerBean;


public class BannerMultipleTypesAdapter extends BannerAdapter<GoodsBannerBean, RecyclerView.ViewHolder> {

    private final Context context;
    private final SparseArray<RecyclerView.ViewHolder> vHMap = new SparseArray<>();
    private final List<GoodsBannerBean> list;

    public BannerMultipleTypesAdapter(Context context, List<GoodsBannerBean> list) {
        super(list);
        this.list = list;
        this.context = context;
    }

    @Override
    public RecyclerView.ViewHolder onCreateHolder(ViewGroup parent, int viewType) {
        switch (viewType) {
            case 1:
                return new BannerImageHolder(BannerUtils.getView(parent, R.layout.banner_image));
            case 7:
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
        int viewType = holder.getItemViewType();
        switch (viewType) {
            case 1:
                BannerImageHolder imageHolder = (BannerImageHolder) holder;
                vHMap.append(position, imageHolder);
                Glide.with(imageHolder.imageView)
                        .load(data.pictureUrl)
                        .placeholder(R.drawable.ic_goods_detail_banner_dafault)
                        .error(R.drawable.ic_goods_detail_banner_dafault)
                        .centerCrop()
                        .into(imageHolder.imageView);
                break;
            case 7:
                BannerVideoHolder videoHolder = (BannerVideoHolder) holder;
                vHMap.append(position, videoHolder);
                videoHolder.player.setUp(data.pictureUrl, true, null);
                videoHolder.player.getBackButton().setVisibility(View.GONE);
                ImageView imageView = new ImageView(context);
                Glide.with(imageView).load(data.pictureUrl).centerCrop().into(imageView);
                videoHolder.player.setThumbImageView(imageView);
                break;
        }
    }

}
