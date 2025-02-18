package cn.walmart.app.wemother.goods.detail.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import cn.walmart.app.R;

public class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ImageViewHolder> {

    private final List<String> smallImageUrls;

    private final List<String> imageUrls;

    public ImageAdapter(List<String> smallImageUrls, List<String> imageUrls) {
        this.imageUrls = imageUrls;
        this.smallImageUrls = smallImageUrls;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_goods_item_image, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {

//        if (smallImageUrls != null) {
//            Glide.with(holder.itemView.getContext())
//                    .load(imageUrls.get(position))
//                    .thumbnail(Glide.with(holder.itemView.getContext())
//                            .load(smallImageUrls.get(position))
//                    )
//                    .into(holder.photoView);
//        } else {
            Glide.with(holder.itemView.getContext())
                    .load(imageUrls.get(position))
                    .into(holder.photoView);
//        }

    }

    @Override
    public int getItemCount() {
        return imageUrls.size();
    }

    public static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView photoView;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            photoView = itemView.findViewById(R.id.photoView);
        }
    }
}