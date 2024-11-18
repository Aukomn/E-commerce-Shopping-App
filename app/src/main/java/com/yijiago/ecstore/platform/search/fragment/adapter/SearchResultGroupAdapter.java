package com.yijiago.ecstore.platform.search.fragment.adapter;

import android.content.Context;
import android.os.Build;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.App;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.constant.SysGlobal;
import com.yijiago.ecstore.group.bean.GroupSearchListBean;
import com.yijiago.ecstore.o2ohome.goods.bean.DetailPriceBean;
import com.yijiago.ecstore.platform.goods.bean.GoodModuleDataBean;
import com.yijiago.ecstore.platform.search.helper.LabelHelper;
import com.yijiago.ecstore.utils.CacheUtil;
import com.yijiago.ecstore.utils.Constants;
import com.yijiago.ecstore.utils.DateUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.TagTextView;
import com.yijiago.ecstore.widget.recyclerView.itemdecoration.VerticalDividerItemDecoration;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.yijiago.ecstore.widget.timber.TimerWidget;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import timber.log.Timber;

/**
 * ClassName: GroupHomeAdapter
 * Description: 搜索结果页联盛团适配器
 *
 * @author lichao
 * @package_name com.yijiago.ecstore.group.adapter
 * @date 2021/12/2 10:23 PM
 */
public class SearchResultGroupAdapter extends BaseQuickAdapter<GroupSearchListBean, BaseViewHolderExt> {

    private Context mContext;

    private String tuanZhangId;

    public SearchResultGroupAdapter(Context context, @Nullable List<GroupSearchListBean> data) {
        super(R.layout.provider_search_group_item, data);
        this.mContext = context;
        tuanZhangId = CacheUtil.getObject(App.getInstance(), Constants.TUAN_ZHANG_ID);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void convert(@NonNull BaseViewHolderExt holder, GroupSearchListBean item) {
        getPriceStockList(holder,item);
    }

    public void setMultiItem(BaseViewHolderExt holder, GroupSearchListBean item){
        TagTextView tagTextView = holder.getView(R.id.title);
        tagTextView.setContentAndTag(item.getTitle(), item.getGroupTypeStr(), LabelHelper.getRes(item.getGroupTypeStr()));
        RecyclerView recyclerView = holder.getView(R.id.rv_recommendation_goods_item);
        recyclerView.addItemDecoration(new VerticalDividerItemDecoration.Builder(mContext)
                .colorResId(R.color.color_white)
                .sizeResId(R.dimen.dp_8)
                .showLastDivider()
                .build());

        //0：自提团  1：快递团 2：服务团
        if (item.getGroupType() == 0) {
            String time = String.format("提货时间：%s-%s", DateUtil.getTime(item.getStartDeliveryOrPickUpTimeLong(), 19),
                    DateUtil.getTime(item.getEndDeliveryOrPickUpTimeLong(), 19));
            holder.setText(R.id.tv_delivery_pick_time, time);
            holder.setVisible(R.id.tv_delivery_pick_time, true);
        } else if (item.getGroupType() == 1) {
            String time = String.format("发货时间：%s-%s", DateUtil.getTime(item.getStartDeliveryOrPickUpTimeLong(), 10),
                    DateUtil.getTime(item.getEndDeliveryOrPickUpTimeLong(), 10));
            holder.setText(R.id.tv_delivery_pick_time, time);
            holder.setVisible(R.id.tv_delivery_pick_time, true);
        } else {
            holder.setGone(R.id.tv_delivery_pick_time, false);
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false));
        BaseQuickAdapter mAdapter = new BaseQuickAdapter<GroupSearchListBean.ViewProductsEntity, BaseViewHolderExt>(
                R.layout.fragment_new_home_shop_list_item_item_1, item.getMpInfoList()) {
            @Override
            protected void convert(@NonNull BaseViewHolderExt helper, GroupSearchListBean.ViewProductsEntity item) {
                helper.loadImage(R.id.iv_recommend_goods_picture, mContext, item.getPicUrl());
                helper.setTextFormatPrice(R.id.tv_recommend_goods_price, item.getPrice());
                helper.setTextFormatPriceStrickout(R.id.tv_recommend_goods_original_price, item.getOrgPrice());
                if (!StringUtil.isEmpty(tuanZhangId)) {
                    //团长身份
                    helper.setText(R.id.tv_share_earn, String.format("分享赚%s元", item.getCaptainCommission()));
                    helper.setVisible(R.id.tv_share_earn, item.getCaptainCommission() > 0);
                } else {
                    //非团长身份
                    helper.setVisible(R.id.tv_share_earn, false);
                }
                if (item.getStockNum()==0) {
                    helper.setGone(R.id.ll_shop_sell_out, true);
                } else {
                    helper.setGone(R.id.ll_shop_sell_out, false);
                }
            }
        };
        recyclerView.setAdapter(mAdapter);

        //内层商品view的点击
        mAdapter.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                if (item != null && goodsOnClickListener != null) {
                    goodsOnClickListener.onClick(item);
                }
            }
        });

        //外层view的点击
        holder.getView(R.id.ly_item).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (item != null && goodsOnClickListener != null) {
                    goodsOnClickListener.onClick(item);
                }
            }
        });
    }

    //获取价格
    @RequiresApi(api = Build.VERSION_CODES.O)
    public void getPriceStockList(BaseViewHolderExt helper, GroupSearchListBean item) {
        ArrayList<String> goodsIdList = new ArrayList<>();
        List<GroupSearchListBean.ViewProductsEntity> mpInfoList = item.getMpInfoList();
        for (GroupSearchListBean.ViewProductsEntity obj : mpInfoList) {
            goodsIdList.add(obj.getId()+"");
        }
        String goodsId = String.join(",", goodsIdList);

        RetrofitClient.getInstance().getNewApiService()
                .getPriceStockList(goodsId, "3", SysGlobal.getAreaCode())
                .map(new ResultCodeTransformFunction<>())
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    for (GroupSearchListBean.ViewProductsEntity obj : mpInfoList) {
                        for (DetailPriceBean.Plist plist : result.getPlist()) {
                            if (obj.getId() == plist.getMpId()) {
                                obj.setStockNum(plist.getStockNum());
                            }
                        }
                    }
                    setMultiItem(helper, item);
                }, throwable -> {

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private GoodsOnClickListener goodsOnClickListener;

    public void setGoodsOnClickListener(GoodsOnClickListener listener) {
        this.goodsOnClickListener = listener;
    }

    public interface GoodsOnClickListener {
        void onClick(GroupSearchListBean bean);
    }
}
