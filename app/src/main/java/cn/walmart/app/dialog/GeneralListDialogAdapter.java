package cn.walmart.app.dialog;

import android.graphics.Color;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

import java.util.List;

/**
 * ClassName: GeneralListDialogAdapter
 * Description:
 *
 * @author zhuming
 * @date 2021/5/6 6:05 PM
 */
public class GeneralListDialogAdapter extends BaseQuickAdapter<ListChannelBean, BaseViewHolderExt> {
    public GeneralListDialogAdapter(@Nullable List<ListChannelBean> data) {
        super(R.layout.item_general_list_dialog_layout, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt holder, ListChannelBean bean) {
        //判断没有label 怎隐藏该条目
        if (!TextUtils.isEmpty(bean.label)) {
            holder.setText(R.id.label, bean.label);
            holder.setGone(R.id.label, true);
            holder.setGone(R.id.v_line, true);
        } else {
            holder.setGone(R.id.label, false);
            holder.setGone(R.id.v_line, false);
        }

        //设置字体颜色
        if (!TextUtils.isEmpty(bean.color)) {
            holder.setTextColor(R.id.label, Color.parseColor(bean.color));
        }

        //设置点击事件
        if (bean.onClickListener != null) {
            holder.setOnClickListener(R.id.root_view, bean.onClickListener);
        }

        //不显示最后一个item线
        holder.setGone(R.id.v_line, getItemCount() - 1 != holder.getLayoutPosition());
    }
}
