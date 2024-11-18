package com.yijiago.ecstore.utils;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.LeadingMarginSpan;

public class SpannableStringUtil {
    /**
     * 首行缩进的SpannableString
     *
     * @param margin      缩进距离
     * @param description 描述信息
     */
    public static SpannableString getSpannableString(int margin, String description) {
        SpannableString spannableString = new SpannableString(description);
        LeadingMarginSpan leadingMarginSpan = new LeadingMarginSpan.Standard(margin, 0);//仅首行缩进
        spannableString.setSpan(leadingMarginSpan, 0, description.length(), Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
        return spannableString;
    }
}
