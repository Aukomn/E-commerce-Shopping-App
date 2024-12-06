package cn.walmart.app.utils;

import android.view.View;

import java.util.LinkedList;
import java.util.Queue;

/**
 * @author j0d0pdy
 */
public class CartAnimationQueue {
    private final Queue<AnimationItem> animationQueue;
    private final AddToCartAnimator animator;
    private boolean isAnimating;

    public CartAnimationQueue(AddToCartAnimator animator) {
        this.animator = animator;
        this.animationQueue = new LinkedList<>();
        this.isAnimating = false;
    }

    public void addToQueue(View sourceView, int productImageResId) {
        animationQueue.offer(new AnimationItem(sourceView, productImageResId));
        if (!isAnimating) {
            startNextAnimation();
        }
    }

    private void startNextAnimation() {
        if (animationQueue.isEmpty()) {
            isAnimating = false;
            return;
        }

        isAnimating = true;
        AnimationItem item = animationQueue.poll();
        animator.startAnimation(item.sourceView, item.productImageResId);

        // Start next animation after delay
        // Delay between animations
        item.sourceView.postDelayed(new Runnable() {
            @Override
            public void run() {
                startNextAnimation();
            }
        }, 1000);
    }

    private static class AnimationItem {
        View sourceView;
        int productImageResId;

        AnimationItem(View sourceView, int productImageResId) {
            this.sourceView = sourceView;
            this.productImageResId = productImageResId;
        }
    }
}
