package com.yijiago.ecstore.platform.search.fragment.adapter;

import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.search.bean.SearchTypeItemBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

/**
 * 作者：lichao
 * 索结果页分类
 */
public class NewPlatformSearchCateAdapter extends BaseQuickAdapter<SearchTypeItemBean, BaseViewHolderExt> {
    //默认为0，选中全部
    private int mKeyWorkPos = 0;
    BaseFragment mFragment;

    public int getKeyWorkPos() {
        return mKeyWorkPos;
    }

    public void setKeyWorkPos(int mKeyWorkPos) {
        this.mKeyWorkPos = mKeyWorkPos;
    }

    public NewPlatformSearchCateAdapter(@Nullable List<SearchTypeItemBean> data, BaseFragment fragment) {
        super(R.layout.platform_item_search_type, data);
        this.mFragment = fragment;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, SearchTypeItemBean item) {
        if (mKeyWorkPos == helper.getAdapterPosition()) {
            helper.loadImage(R.id.iv_type, mFragment.getContext(), item.getPic());
        }else {
            helper.loadImage(R.id.iv_type, mFragment.getContext(), item.getPic2());
        }
        helper.addOnClickListener(R.id.iv_type);
    }

    public void setSelectPos(int pos) {
        this.mKeyWorkPos = pos;
        notifyDataSetChanged();
    }

}
