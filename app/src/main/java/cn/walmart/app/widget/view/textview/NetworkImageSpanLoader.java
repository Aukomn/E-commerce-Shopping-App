package cn.walmart.app.widget.view.textview;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;

/**
 * @author j0d0pdy
 */
public class NetworkImageSpanLoader {
    private final Context context;

    public interface OnSpannableLoadedListener {
        void onSpannableLoaded(SpannableString spannableString);
    }

    public NetworkImageSpanLoader(Context context) {
        this.context = context;
    }

    public void loadImageSpan(String url, final TextView textView, final String text,
                              final OnSpannableLoadedListener listener) {
        final SpannableString spannableString = new SpannableString(" " + text);

        Glide.with(context)
                .asDrawable()
                .load(url)
                .into(new CustomTarget<Drawable>() {
                    @Override
                    public void onResourceReady(@NonNull Drawable resource,
                                                @Nullable Transition<? super Drawable> transition) {
                        int textViewHeight = textView.getHeight();
                        int imageWidth = resource.getIntrinsicWidth() * textViewHeight / resource.getIntrinsicHeight();

                        CustomImageSpan imageSpan = new CustomImageSpan(resource, imageWidth);
                        spannableString.setSpan(imageSpan, 0, 1,
                                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                        textView.setText(spannableString);

                        if (listener != null) {
                            listener.onSpannableLoaded(spannableString);
                        }
                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                        // Handle cleared state if needed
                    }
                });
    }
}
