package cn.walmart.app.widget.view.textview;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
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

public class ImageTextHelper {
    private final TextView textView;

    public ImageTextHelper(TextView textView) {
        this.textView = textView;
    }

    public void insertNetworkImage(String imageUrl, String text) {
        final SpannableString spannableString = new SpannableString("  " + text);
        final int lineHeight = textView.getLineHeight();

        Glide.with(textView.getContext())
                .load(imageUrl)
                .into(new CustomTarget<Drawable>() {
                    @Override
                    public void onResourceReady(@NonNull Drawable drawable,
                                                @Nullable Transition<? super Drawable> transition) {
                        // Get original dimensions
                        int originalWidth = drawable.getIntrinsicWidth();
                        int originalHeight = drawable.getIntrinsicHeight();

                        // Calculate new width based on aspect ratio
                        float aspectRatio = (float) originalWidth / originalHeight;
                        int newWidth = (int) (lineHeight * aspectRatio);

                        // Convert drawable to bitmap for scaling
                        Bitmap bitmap = null;
                        if (drawable instanceof BitmapDrawable) {
                            bitmap = ((BitmapDrawable) drawable).getBitmap();
                        } else {
                            // Create bitmap for non-BitmapDrawable
                            bitmap = Bitmap.createBitmap(
                                    originalWidth,
                                    originalHeight,
                                    Bitmap.Config.ARGB_8888
                            );
                            android.graphics.Canvas canvas = new android.graphics.Canvas(bitmap);
                            drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
                            drawable.draw(canvas);
                        }

                        // Scale the bitmap
                        Bitmap scaledBitmap = Bitmap.createScaledBitmap(
                                bitmap,
                                newWidth,
                                lineHeight,
                                true  // filter for better quality
                        );

                        // Create drawable from scaled bitmap
                        BitmapDrawable scaledDrawable = new BitmapDrawable(
                                textView.getResources(),
                                scaledBitmap
                        );

                        // Create ImageSpan with the scaled drawable
                        ImageSpan imageSpan = new ImageSpan(
                                scaledDrawable,
                                ImageSpan.ALIGN_BOTTOM
                        );

                        // Apply the image span
                        spannableString.setSpan(
                                imageSpan,
                                0,
                                1,
                                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                        );

                        // Set the final text
                        textView.setText(spannableString);
                    }

                    @Override
                    public void onLoadCleared(@Nullable Drawable placeholder) {
                        // Handle cleared state if needed
                    }
                });
    }
}
