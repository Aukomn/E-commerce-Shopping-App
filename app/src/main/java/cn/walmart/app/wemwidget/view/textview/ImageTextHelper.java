package cn.walmart.app.wemwidget.view.textview;

import android.graphics.drawable.Drawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ImageSpan;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;

/**
 * @author j0d0pdy
 */
public class ImageTextHelper {
    private final TextView textView;

    public ImageTextHelper(TextView textView) {
        this.textView = textView;
    }

    public void insertNetworkImage(String imageUrl, String text) {
        // Create a SpannableString with a placeholder character
        final SpannableString spannableString = new SpannableString("  " + text);  // Two spaces for image placeholder

        // Calculate the height of the TextView line
        final int lineHeight = textView.getLineHeight();

        Glide.with(textView.getContext())
                .load(imageUrl)
                .into(new CustomTarget<Drawable>() {
                    @Override
                    public void onResourceReady(@NonNull Drawable drawable,
                                                @Nullable Transition<? super Drawable> transition) {
                        // Calculate the proportional width based on the original aspect ratio
                        float aspectRatio = (float) drawable.getIntrinsicWidth() /
                                (float) drawable.getIntrinsicHeight();
                        int calculatedWidth = (int) (lineHeight * aspectRatio);

                        // Set the bounds of the drawable
                        drawable.setBounds(0, 0, calculatedWidth, lineHeight);

                        // Create ImageSpan with the scaled drawable
                        ImageSpan imageSpan = new ImageSpan(drawable, ImageSpan.ALIGN_BOTTOM);

                        // Apply the image span to the first two characters (placeholder)
                        spannableString.setSpan(
                                imageSpan,
                                0,  // Start position
                                1,  // End position
                                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                        );

                        // Set the final text to the TextView
                        textView.setText(spannableString);
                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                        // Handle cleared state if needed
                    }
                });
    }
}
