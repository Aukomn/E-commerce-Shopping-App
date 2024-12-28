package cn.walmart.app.wemutil;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import cn.walmart.app.R;
import cn.walmart.app.wemother.goods.detail.widget.CartIconView;

/**
 * @author j0d0pdy
 */
public class AddToCartAnimator {

    public static final String TYPE_CATEGORY = "TYPE_CATEGORY";
    public static final String TYPE_SEARCH = "TYPE_SEARCH";
    public static final String TYPE_IMPROVE = "TYPE_IMPROVE";
    public static final String TYPE_DETAIL = "TYPE_DETAIL";

    private static final long DURATION = 480L;
    private final Context context;
    private final ViewGroup rootView;
    private final View cartView;
    private ImageView flyingItem;

    public AddToCartAnimator(Context context, ViewGroup rootView, View cartView) {
        this.context = context;
        this.rootView = rootView;
        this.cartView = cartView;

    }

    /**
     * Start the animation from a source view to the cart
     *
     * @param sourceView        The view where animation starts (e.g., "Add to Cart" button)
     * @param productImageResId Resource ID of the product image to animate
     */
    public void startAnimation(View sourceView, int productImageResId, Runnable onFinish, String fromType) {
        // Get the locations on screen
        int[] sourceLocation = new int[2];
        int[] cartLocation = new int[2];

        sourceView.getLocationInWindow(sourceLocation);
        cartView.getLocationInWindow(cartLocation);

        // Create the flying item view
        if (flyingItem == null) {
            flyingItem = new ImageView(context);
            flyingItem.setImageResource(R.drawable.bg_0787f3);
            flyingItem.setScaleType(ImageView.ScaleType.FIT_CENTER);

            // Set initial size (same as source view)
//            int size = Math.min(sourceView.getWidth(), sourceView.getHeight());
//            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
//                    fromType.equals(TYPE_DETAIL) ? size / 2 : size, fromType.equals(TYPE_DETAIL) ? size / 2 : size);

            int size=ScreenUtil.dp2px(16);
            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(size, size);

            flyingItem.setLayoutParams(params);

            // Add to root view
            rootView.addView(flyingItem);
        }

        // Set initial position
        flyingItem.setX(sourceLocation[0]);
        flyingItem.setY(sourceLocation[1]);
        flyingItem.setVisibility(View.VISIBLE);
        flyingItem.bringToFront();

        // Calculate control points for bezier curve
        float startX = sourceLocation[0];
        float startY = sourceLocation[1];
        float endX = cartLocation[0];
        float endY = cartLocation[1];

        float controlX = (startX + endX) / 2f;
        float controlY = (startY + endY) / 2f;

        switch (fromType) {
            case TYPE_CATEGORY:
                // Control point for bezier curve (peak of the arc)
                controlX = (startX + endX) / 2f;
                // Adjust this value to change arc height
                controlY = Math.min(startY, endY) - 300f;
                break;
            case TYPE_DETAIL:
                // Control point for bezier curve (peak of the arc)
                float marginTempY = Math.abs(startX - endX);
                controlX = startX;
                endX = endX + (float) cartView.getWidth() / 2;
                startX = (float) sourceView.getWidth() / 2 + startX;

                // Adjust this value to change arc height
                controlY = Math.min(startY, endY) - 300f;
                break;
            case TYPE_SEARCH:
            case TYPE_IMPROVE:
                float marginY = Math.abs(startY - endY);
                controlX = Math.min(startX, endX) - marginY / 2;
                controlY = (startY + endY) / 2f;
                break;
        }

        // Create path for curved motion
        Path path = new Path();
        path.moveTo(startX, startY);
        path.quadTo(controlX, controlY, endX, endY);

        // Create PathMeasure for path coordinates
        final PathMeasure pathMeasure = new PathMeasure(path, false);
        final float pathLength = pathMeasure.getLength();
        final float[] point = new float[2];

        // Create value animator
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        // Duration in milliseconds
        animator.setDuration(DURATION);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());

        animator.addUpdateListener(animation -> {
            float fraction = animation.getAnimatedFraction();

            // Get point on path
            pathMeasure.getPosTan(pathLength * fraction, point, null);

            // Update position
            flyingItem.setX(point[0]);
            flyingItem.setY(point[1]);

            // Scale animation
//            float scale = 1f - (fraction * 0.5f);
//            flyingItem.setScaleX(scale);
//            flyingItem.setScaleY(scale);

            // Rotation animation
            flyingItem.setRotation(fraction * 360f);
        });

        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationStart(Animator animation) {
                // Optional: Disable button during animation
                sourceView.setEnabled(false);

                // Start with full alpha
                flyingItem.setAlpha(1.0f);
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                // Hide flying item
                flyingItem.setVisibility(View.GONE);

                // Re-enable button
                sourceView.setEnabled(true);

                // Optional: Add bounce animation to cart
                animateCartBounce();

                if (null != onFinish) {
                    onFinish.run();
                }
            }
        });

        // Start animation
        animator.start();
    }

    /**
     * Animate cart bounce effect when item arrives
     */
    private void animateCartBounce() {
        if ((cartView instanceof CartIconView)) {
            return;
        }
        ValueAnimator bounceAnimator = ValueAnimator.ofFloat(0f, 1f);
        bounceAnimator.setDuration(300);
        bounceAnimator.setInterpolator(new AccelerateDecelerateInterpolator());

        bounceAnimator.addUpdateListener(animation -> {
            float fraction = animation.getAnimatedFraction();
            float scale = 1f + (float) Math.sin(fraction * Math.PI) * 0.2f;

            cartView.setScaleX(scale);
            cartView.setScaleY(scale);
        });

        bounceAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                cartView.setScaleX(1f);
                cartView.setScaleY(1f);
            }
        });

        bounceAnimator.start();
    }
}
