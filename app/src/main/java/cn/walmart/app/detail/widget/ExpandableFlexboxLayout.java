package cn.walmart.app.detail.widget;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RoundRectShape;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import androidx.annotation.NonNull;

import com.google.android.flexbox.AlignSelf;
import com.google.android.flexbox.FlexLine;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayout;

import java.util.List;

public class ExpandableFlexboxLayout extends FlexboxLayout {

    private boolean isExpanded = false;
    private final int maxLinesWhenCollapsed = 2;

    private View expandIndicator;
    private View collapseIndicator;
    private static final String TAG = "ExpandableFlexboxLayout";

    public ExpandableFlexboxLayout(Context context) {
        super(context);
        init();
    }

    public ExpandableFlexboxLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ExpandableFlexboxLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // 创建默认的展开/收起图标
        Drawable expandDrawable = createExpandDrawable();
        Drawable collapseDrawable = createCollapseDrawable();

        // 创建默认的 ImageView 作为指示器
        // 默认的 alignSelf 属性值
        int expandIndicatorAlignSelf = AlignSelf.FLEX_END;
        expandIndicator = createDefaultIndicator(expandDrawable, expandIndicatorAlignSelf);
        int collapseIndicatorAlignSelf = AlignSelf.FLEX_END;
        collapseIndicator = createDefaultIndicator(collapseDrawable, collapseIndicatorAlignSelf);

        // 将指示器添加到 FlexboxLayout 中
        // 不要在这里添加,而是在onMeasure根据情况添加
        //super.addView(expandIndicator);
        //super.addView(collapseIndicator);

        // 初始状态下隐藏指示器
        expandIndicator.setVisibility(View.GONE);
        collapseIndicator.setVisibility(View.GONE);

        // 设置点击事件
        expandIndicator.setOnClickListener(v -> expand());
        collapseIndicator.setOnClickListener(v -> collapse());

        // 设置 flexWrap, 确保可以换行
        setFlexWrap(FlexWrap.WRAP);
    }

    /**
     * 创建带有背景的展开图标(纯黑背景)
     */
    private Drawable createExpandDrawable() {
        // 修改为纯黑背景
        return createIndicatorWithBackground(Color.BLACK);
    }

    /**
     * 创建带有背景的收起图标 (纯黑背景)
     */
    private Drawable createCollapseDrawable() {
        // 修改为纯黑背景
        return createIndicatorWithBackground(Color.BLACK);
    }

    /**
     * 创建带有背景的 Drawable
     *
     * @param color 背景颜色
     * @return 带背景的 Drawable
     */
    private Drawable createIndicatorWithBackground(int color) {
        // 1. 创建圆角矩形背景
        float[] outerRadii = new float[8];
        for (int i = 0; i < 8; i++) {
            outerRadii[i] = 44f; // 圆角半径，根据你的要求设置为 44dp
        }
        RoundRectShape roundRectShape = new RoundRectShape(outerRadii, null, null);
        ShapeDrawable background = new ShapeDrawable(roundRectShape);
        background.getPaint().setColor(color); // 背景颜色

        int backgroundWidth = (int) (40 * getResources().getDisplayMetrics().density); // 背景宽度 40dp
        int backgroundHeight = (int) (26 * getResources().getDisplayMetrics().density); // 背景高度 26dp
        background.setIntrinsicWidth(backgroundWidth);
        background.setIntrinsicHeight(backgroundHeight);

        return background;
    }

    /**
     * 创建默认的 ImageView 作为指示器
     */
    private ImageView createDefaultIndicator(Drawable drawable, int alignSelf) {
        ImageView imageView = new ImageView(getContext());
        imageView.setImageDrawable(drawable);
        // 图标大小是背景大小，确保图标完全显示在背景中
        int width = (int) (40 * getResources().getDisplayMetrics().density);
        int height = (int) (26 * getResources().getDisplayMetrics().density);
        LayoutParams lp = new LayoutParams(width, height);
        lp.setAlignSelf(alignSelf);
        imageView.setLayoutParams(lp);
        return imageView;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        // 在 onMeasure 后检查是否需要显示指示器
        post(this::checkOverflow);
    }

    private void checkOverflow() {
        Log.d(TAG, "checkOverflow: getFlexLines().size() = " + getFlexLines().size());
        // 只有当超过最大行数且未展开时才显示 expandIndicator
        if (getFlexLines().size() > maxLinesWhenCollapsed && !isExpanded) {
            setupExpandIndicator(); // 在这里 setupExpandIndicator 确保图标被添加和测量
        } else if (isExpanded) {
            // 展开状态，直接显示收起图标
            if (collapseIndicator.getParent() == null) {
                addView(collapseIndicator);
            }
            collapseIndicator.setVisibility(View.VISIBLE);
            if (expandIndicator.getParent() != null) {
                removeView(expandIndicator);
            }
            expandIndicator.setVisibility(View.GONE);
        } else {
            // 少于等于两行，不需要显示指示器
            if (expandIndicator.getParent() != null) {
                removeView(expandIndicator);
            }
            expandIndicator.setVisibility(View.GONE);
            if (collapseIndicator.getParent() != null) {
                removeView(collapseIndicator);
            }
            collapseIndicator.setVisibility(View.GONE);
        }
        Log.d(TAG, "checkOverflow: expandIndicator.getVisibility() = " + expandIndicator.getVisibility());
    }

    /**
     * 设置展开指示器的位置
     */
    private void setupExpandIndicator() {
        Log.d(TAG, "setupExpandIndicator: called");

        // 确保 expandIndicator 被添加到父布局并测量
        if (expandIndicator.getParent() == null) {
            addView(expandIndicator);
            expandIndicator.setVisibility(View.GONE); // 初始状态下设置为 GONE
            Log.d(TAG, "setupExpandIndicator: added expandIndicator to parent for measurement");
        }

        // 手动触发一次测量
        expandIndicator.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
                MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));

        // 获取第二行的最后一个可见 item 的索引
        int secondLineLastVisibleItemIndex = getSecondLineLastVisibleItemIndex();
        Log.d(TAG, "setupExpandIndicator: secondLineLastVisibleItemIndex = " + secondLineLastVisibleItemIndex);

        // 如果第二行没有可见的 item，则直接返回
        if (secondLineLastVisibleItemIndex == -1) {
            Log.d(TAG, "setupExpandIndicator: no second line, returning");
            return;
        }
        // 获取最后一个可见 item 的 view
        View lastVisibleItem = getChildAt(secondLineLastVisibleItemIndex);
        if (lastVisibleItem == null) {
            // 这种情况理论上不应该出现，因为 secondLineLastVisibleItemIndex 是根据可见 item 索引得到的
            Log.e(TAG, "setupExpandIndicator: lastVisibleItem is null, returning");
            return;
        }

        // 测量指示器的宽度和高度
        int indicatorWidth = expandIndicator.getMeasuredWidth();
        Log.d(TAG, "setupExpandIndicator: indicatorWidth = " + indicatorWidth);

        // 获取 FlexboxLayout 的 padding
        int parentPaddingRight = getPaddingRight();
        int parentPaddingEnd = getPaddingEnd();

        int paddingRight = Math.max(parentPaddingRight, parentPaddingEnd);
        // 计算第二行末尾的剩余空间
        int secondLineEndSpace = getWidth() - paddingRight - (lastVisibleItem.getRight());
        Log.d(TAG, "setupExpandIndicator: secondLineEndSpace = " + secondLineEndSpace);

        // 检查第二行末尾是否有足够的空间放置指示器
        if (secondLineEndSpace >= indicatorWidth) {
            // 空间足够，将指示器放置在第二行末尾
            Log.d(TAG, "setupExpandIndicator: enough space at end of second line");
            ((LayoutParams) expandIndicator.getLayoutParams()).setFlexShrink(0);
            expandIndicator.setVisibility(View.VISIBLE);
        } else {
            // 空间不足，需要向前查找合适的位置放置指示器
            Log.d(TAG, "setupExpandIndicator: not enough space, searching for suitable position");
            boolean isIndicatorAdded = false;
            for (int i = secondLineLastVisibleItemIndex; i >= 0; i--) {
                View currentItem = getChildAt(i);
                if (currentItem == null || currentItem == expandIndicator || currentItem == collapseIndicator)
                    continue;

                // 获取当前 item 所在行的剩余空间
                int currentItemLineRemainingSpace = getWidth() - paddingRight - currentItem.getRight();

                // 判断当前 item 是否是其所在行的最后一个元素
                boolean isCurrentItemLastInLine = true;
                for (int j = i + 1; j <= secondLineLastVisibleItemIndex; j++) {
                    View nextItem = getChildAt(j);
                    if (nextItem != null && nextItem != expandIndicator && nextItem != collapseIndicator && nextItem.getVisibility() != View.GONE) {
                        isCurrentItemLastInLine = false;
                        break;
                    }
                }

                Log.d(TAG, "setupExpandIndicator: checking item at index " + i + ", isCurrentItemLastInLine = " + isCurrentItemLastInLine + ", currentItemLineRemainingSpace = " + currentItemLineRemainingSpace);

                if (isCurrentItemLastInLine && currentItemLineRemainingSpace >= indicatorWidth) {
                    // 如果当前 item 是其所在行的最后一个元素，并且该行剩余空间足够放置指示器，则放置指示器
                    Log.d(TAG, "setupExpandIndicator: found suitable position at index " + i);
                    ((LayoutParams) expandIndicator.getLayoutParams()).setFlexShrink(0);
                    expandIndicator.setVisibility(View.VISIBLE);
                    isIndicatorAdded = true;
                    break;
                } else if (!isCurrentItemLastInLine) {
                    // 如果当前 item 不是其所在行的最后一个元素，跳过当前 item，继续向前查找
                    continue;
                } else if (currentItem.getLeft() <= paddingRight) {
                    // 如果当前 item 是其所在行的第一个元素（最左边的元素），并且该行剩余空间不足以放置指示器，则放置指示器
                    Log.d(TAG, "setupExpandIndicator: found suitable position at index " + i);
                    ((LayoutParams) expandIndicator.getLayoutParams()).setFlexShrink(0);
                    expandIndicator.setVisibility(View.VISIBLE);
                    isIndicatorAdded = true;
                    break;
                }
            }
            if (!isIndicatorAdded) {
                // 如果遍历完第二行的所有元素都没有找到合适的位置，则将指示器添加到 FlexboxLayout 的末尾
                Log.d(TAG, "setupExpandIndicator: could not find suitable position, adding to end");
                ((LayoutParams) expandIndicator.getLayoutParams()).setFlexShrink(0);
                expandIndicator.setVisibility(View.VISIBLE);
            }
        }
        // 隐藏从第三行开始的所有 item
        hideViewsBeyondMaxLines(secondLineLastVisibleItemIndex);

        // 使用 ViewTreeObserver.OnGlobalLayoutListener 确保在布局完成后再设置可见性
        getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                // 在布局完成后，再次检查 expandIndicator 的可见性
                if (expandIndicator.getVisibility() != View.VISIBLE) {
                    Log.w(TAG, "onGlobalLayout: expandIndicator visibility was changed unexpectedly, setting back to VISIBLE");
                    expandIndicator.setVisibility(View.VISIBLE);
                }
                // 移除监听器，避免重复执行
                getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
    }

    /**
     * 获取第二行的最后一个可见 item 的索引
     */
    private int getSecondLineLastVisibleItemIndex() {
        List<FlexLine> lines = getFlexLinesInternal();
        if (lines.size() < maxLinesWhenCollapsed) {
            return -1; // 没有第二行
        }

        FlexLine secondLine = lines.get(maxLinesWhenCollapsed - 1); // 获取第二行
        int itemCount = 0;
        for (int i = 0; i < maxLinesWhenCollapsed - 1; i++) {
            itemCount += lines.get(i).getItemCount();
        }
        int lastVisibleItemIndex = -1;
        for (int i = 0; i < secondLine.getItemCount(); i++) {
            int index = itemCount + i;
            if (index < getChildCount()) {
                View child = getChildAt(index);
                if (child != null && child.getVisibility() != View.GONE) {
                    lastVisibleItemIndex = index;
                }
            }
        }

        return lastVisibleItemIndex;
    }

    private void expand() {
        Log.d(TAG, "expand: called");
        if (isExpanded) return;

        isExpanded = true;
        if (expandIndicator.getParent() != null) {
            removeView(expandIndicator);
        }
        expandIndicator.setVisibility(View.GONE);
        if (collapseIndicator.getParent() == null) {
            addView(collapseIndicator);
        }
        collapseIndicator.setVisibility(View.VISIBLE);

        final int initialHeight = getMeasuredHeight();
        // 测量展开后的高度
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child != expandIndicator && child != collapseIndicator) {
                child.setVisibility(View.VISIBLE);
            }
        }
        measureChildren(MeasureSpec.makeMeasureSpec(getWidth(), MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        final int expandedHeight = getMeasuredHeight();
        // 动画展开
        animateHeightChange(initialHeight, expandedHeight, () -> {
            // 动画结束后的操作，可选
        });
    }

    private void collapse() {
        Log.d(TAG, "collapse: called");
        if (!isExpanded) return;

        isExpanded = false;
        if (collapseIndicator.getParent() != null) {
            removeView(collapseIndicator);
        }
        collapseIndicator.setVisibility(View.GONE);

        final int initialHeight = getMeasuredHeight();
        final int collapsedHeight = calculateCollapsedHeight();
        // 动画收起
        // 动画结束后的操作，隐藏超出 maxLinesWhenCollapsed 的行
        animateHeightChange(initialHeight, collapsedHeight, this::setupExpandIndicator);
    }

    /**
     * 隐藏超出 maxLinesWhenCollapsed 的行
     */
    private void hideViewsBeyondMaxLines(int secondLineLastVisibleItemIndex) {
        Log.d(TAG, "hideViewsBeyondMaxLines: secondLineLastVisibleItemIndex = " + secondLineLastVisibleItemIndex);
        if (secondLineLastVisibleItemIndex == -1) {
            return; // 没有第二行
        }
        for (int i = secondLineLastVisibleItemIndex + 1; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child != null && child != expandIndicator && child != collapseIndicator) {
                Log.d(TAG, "hideViewsBeyondMaxLines: hiding view at index " + i);
                child.setVisibility(View.GONE);
            }
        }
    }

    /**
     * 计算收起状态下的高度
     */
    private int calculateCollapsedHeight() {
        int collapsedHeight = 0;
        List<FlexLine> lines = getFlexLinesInternal();

        if (lines.isEmpty()) {
            return getPaddingTop() + getPaddingBottom();
        }

        for (int i = 0; i < Math.min(lines.size(), maxLinesWhenCollapsed); i++) {
            FlexLine line = lines.get(i);
            int lineHeight = 0;
            for (int j = 0; j < line.getItemCount(); j++) {
                int viewIndex = i * lines.size() + j;
                if (viewIndex < getChildCount()) {
                    View child = getChildAt(viewIndex);
                    if (child != null && child.getVisibility() != View.GONE) {
                        lineHeight = Math.max(lineHeight, child.getMeasuredHeight());
                    }
                }
            }
            collapsedHeight += lineHeight;
        }

        return collapsedHeight + getPaddingTop() + getPaddingBottom();
    }

    private void animateHeightChange(int startHeight, int endHeight, Runnable onAnimationEnd) {
        ValueAnimator animator = ValueAnimator.ofInt(startHeight, endHeight);
        long animationDuration = 300L;
        animator.setDuration(animationDuration);
        animator.addUpdateListener(animation -> {
            getLayoutParams().height = (int) animation.getAnimatedValue();
            requestLayout();
        });
        animator.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animation) {
            }

            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
                onAnimationEnd.run();
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animation) {
            }
        });
        animator.start();
    }

    public void notifyLayoutChanged() {
        requestLayout();
    }
}