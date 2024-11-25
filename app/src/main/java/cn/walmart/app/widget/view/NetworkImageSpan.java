package cn.walmart.app.widget.view;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.style.ImageSpan;

import com.bumptech.glide.Glide;

import java.util.concurrent.ExecutionException;

import cn.walmart.app.R;

/**
 * @author j0d0pdy
 */
public class NetworkImageSpan extends ImageSpan {
    private final Context context;
    private final String imageUrl;

    public NetworkImageSpan(Context context, String imageUrl) {
        super(context, R.drawable.ic_launcher, ImageSpan.ALIGN_BOTTOM);
        this.context = context;
        this.imageUrl = imageUrl;
    }

    @Override
    public Drawable getDrawable() {
        Drawable drawable = null;
        try {
            drawable = Glide.with(context)
                    .asDrawable()
                    .load(imageUrl)
                    .submit()
                    .get();
        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        int drawableWidth = drawable.getIntrinsicWidth();
        int drawableHeight = drawable.getIntrinsicHeight();
        drawable.setBounds(0, 0, drawableWidth, drawableHeight);
        return drawable;
    }
}
