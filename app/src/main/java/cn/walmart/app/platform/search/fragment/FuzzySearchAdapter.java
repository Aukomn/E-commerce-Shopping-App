package cn.walmart.app.platform.search.fragment;

import android.graphics.Color;
import android.text.SpannableString;
import android.text.method.LinkMovementMethod;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import cn.walmart.app.R;
import cn.walmart.app.platform.search.bean.FuzzySearchEntity;

public class FuzzySearchAdapter extends BaseQuickAdapter<FuzzySearchEntity, BaseViewHolder> {
    private String key;

    public FuzzySearchAdapter() {
        super(R.layout.item_keys_layout);
    }

    public void setKey(String key) {
        this.key = key;
    }

    @Override
    protected void convert(@NonNull BaseViewHolder holder, FuzzySearchEntity item) {
        Log.e("lg", "position-----" + holder.getLayoutPosition());
        TextView textView = holder.getView(R.id.tv_item);
        if (key.equals(item.keyword)) {
            textView.setTextColor(ContextCompat.getColor(mContext, R.color.color_0787f3));
            textView.setText(item.keyword);
            return;
        }
        int start = item.keyword.indexOf(key);
        if (start == -1) {
            textView.setText(item.keyword);
            return;
        }
        int end = start + key.length();
        SpannableString spannableString = new SpannableString(item.keyword);
        spannableString.setSpan(new ForegroundColorSpan(Color.parseColor("#0787F3")), start, end, SpannableString.SPAN_INCLUSIVE_INCLUSIVE);
        textView.setText(spannableString);
        //会拦截点击事件
//        textView.setMovementMethod(LinkMovementMethod.getInstance());

    }
}
