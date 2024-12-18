package cn.walmart.app.popup;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.PopupWindow;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.address.bean.PopTextBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

/**
 * 列表黑色气泡
 */
public class ListPopup extends PopupWindow {

    RecyclerView recyclerView;
    OnItemClickListener onItemClickListener;
    List<PopTextBean> mDataList;
    Context context;

    public ListPopup setOnItemClickListener(OnItemClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
        return this;
    }

    public ListPopup(Context context, List<? extends PopTextBean> dataList) {
        super(context);
        this.context = context;
        this.mDataList = new ArrayList<>(dataList);
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.popup_list, null);
        initViews(view);

        //设置SelectPicPopupWindow的View
        this.setContentView(view);

//        //设置SelectPicPopupWindow弹出窗体的宽
//        this.setWidth(LinearLayout.LayoutParams.MATCH_PARENT);
//        //设置SelectPicPopupWindow弹出窗体的高
//        this.setHeight(LinearLayout.LayoutParams.WRAP_CONTENT);
        //设置SelectPicPopupWindow弹出窗体可点击
//        this.setFocusable(true);
//        //设置SelectPicPopupWindow弹出窗体动画效果
        this.setAnimationStyle(R.style.DialogFadeAnimation);
//        //实例化一个ColorDrawable颜色为半透明
//        ColorDrawable dw = new ColorDrawable(Color.TRANSPARENT);
//        //设置SelectPicPopupWindow弹出窗体的背景
        this.setBackgroundDrawable(context.getDrawable(R.mipmap.bg_pop_white));
        setOutsideTouchable(true);
    }


    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        recyclerView.setAdapter(new BaseQuickAdapter<PopTextBean, BaseViewHolderExt>(R.layout.popup_list_item, mDataList) {

            @Override
            protected void convert(@NonNull BaseViewHolderExt holder, PopTextBean popTextBean) {
                holder.setText(R.id.tv_text, popTextBean.getText());
                int position = holder.getLayoutPosition();
                holder.setGone(R.id.line_h, position != (mDataList.size() - 1));
                holder.setOnClickListener(R.id.tv_text, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (onItemClickListener != null) {
                            onItemClickListener.onItemClick(ListPopup.this, position);
                        }
                    }
                });
            }
        });
    }

    public interface OnItemClickListener {
        void onItemClick(ListPopup listPopup, int position);
    }

}
