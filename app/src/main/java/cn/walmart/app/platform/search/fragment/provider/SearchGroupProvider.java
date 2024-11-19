package cn.walmart.app.platform.search.fragment.provider;


import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.azhon.appupdate.utils.LogUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.group.GroupFragment;
import cn.walmart.app.group.adapter.GroupSearchAdapter;
import cn.walmart.app.group.bean.GroupHomeSearchBean;
import cn.walmart.app.group.bean.GroupSearchListBean;
import cn.walmart.app.group.fragment.PeriodAllGoodsFragment;
import cn.walmart.app.group.fragment.PeriodAllGoodsOldFragment;
import cn.walmart.app.platform.search.bean.SearchAllDataBean;
import cn.walmart.app.platform.search.bean.SearchMultiItem;
import cn.walmart.app.platform.search.bean.ShopSearchBean;
import cn.walmart.app.platform.search.fragment.adapter.SearchResultGroupAdapter;
import cn.walmart.app.platform.search.fragment.adapter.SearchResultListAdapter;
import cn.walmart.app.platform.search.fragment.all.SearchAllGoodsResultFragment;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.YJGLoadMoreView;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

//搜索-联盛团
public class SearchGroupProvider extends BaseItemProvider<SearchMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    private String mKeyWord;
    private SearchResultGroupAdapter mGroupAdapter;

    public SearchGroupProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return SearchResultListAdapter.ITEM_LIAN_SHEN_TUAN;
    }

    @Override
    public int layout() {
        return R.layout.provider_search_group;
    }

    @Override
    public void convert(BaseViewHolderExt helper, SearchMultiItem item, int position) {
        mKeyWord = item.getKeyword();
        SearchAllDataBean searchAllDataBean = item.getModule();
        GroupHomeSearchBean groupHomeSearchBean = searchAllDataBean.getGroupHomeSearchBean();
        List<GroupSearchListBean> itemList = groupHomeSearchBean.getHermesInfoList();
        if (!StringUtil.isEmpty(mKeyWord)) {
            helper.setText(R.id.tv_keyword, mKeyWord)
                    .setText(R.id.tv_keyword2, mKeyWord);
        }
        RecyclerView rvContainer = helper.getView(R.id.rv_container);
        mGroupAdapter = new SearchResultGroupAdapter(mFragment.getContext(), null);
        rvContainer.setLayoutManager(new LinearLayoutManager(mFragment.getContext()));
        rvContainer.setAdapter(mGroupAdapter);

        mGroupAdapter.setGoodsOnClickListener(new SearchResultGroupAdapter.GoodsOnClickListener() {
            @Override
            public void onClick(GroupSearchListBean bean) {
                if (mFragment != null && bean.getId() > 0) {
                    //为了解决当前的父类是GroupHomeFragment跳转问题 ，因此单独传入GroupFragment
                    mFragment.start(PeriodAllGoodsFragment.newInstance(bean.getId() + "", 1));
                }
            }
        });

        mGroupAdapter.setNewData(itemList);

        
        if (itemList != null && itemList.size() > 0) {
            helper.setText(R.id.tv_type_search, "联盛团")
                    .setGone(R.id.search_empty, false)
                    .setGone(R.id.ly_more, true);
        } else {
            helper.setGone(R.id.search_empty, true)
                    .setGone(R.id.ly_more, true);
            helper.setText(R.id.tv_into, "前往")
                    .setText(R.id.tv_keyword2, "联盛团")
                    .setText(R.id.tv_type_search, "查看");
            if (!StringUtil.isEmpty(mKeyWord)) {
                TextView not_keyword_content = helper.getView(R.id.not_keyword_content);
                SpannableStringBuilder builder = new SpannableStringBuilder("与“" + mKeyWord + "”相关的联盛团内容");
                builder.setSpan(new ForegroundColorSpan(ContextCompat.getColor(mFragment.getContext(), R.color.color_ff101b)), 2, mKeyWord.length() + 2,
                        Spanned.SPAN_INCLUSIVE_EXCLUSIVE);
                not_keyword_content.setText(builder);
            }
        }

        helper.setOnClickListener(R.id.ly_more, v -> {
            mFragment.start(new GroupFragment());
        }).setOnClickListener(R.id.ly_title, v -> {
            mFragment.start(new GroupFragment());
        });

    }
}
