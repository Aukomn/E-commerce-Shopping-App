package com.yijiago.ecstore.popup;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.amap.api.maps2d.model.LatLng;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.bean.model.ShareInfo;
import com.yijiago.ecstore.order.groupbuy.bean.SearchSelfStationBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;

public class SelfStationListPopup extends BasePopupWindow {
    BaseFragment mFragment;
    Context mContext;
    private RecyclerView recyclerView;
    private View bg_view;
    private ImageView tv_close;
    private TextView btn_known;
    private String promotionId;
    private int page = 1;
    private SelfStationAdapter selfStationAdapter;


    public SelfStationListPopup(Context context, BaseFragment mFragment, String promotionId) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.promotionId = promotionId;
        setOutSideDismiss(true);
        setBackgroundColor(0);
        setPopupGravity(Gravity.BOTTOM);

        initViews();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.ly_self_station);
        bg_view = findViewById(R.id.bg_view);
        tv_close = findViewById(R.id.tv_close);
        btn_known = findViewById(R.id.btn_known);
        selfStationAdapter = new SelfStationAdapter(null);
        selfStationAdapter.setEnableLoadMore(false);
        selfStationAdapter.setOnLoadMoreListener(() -> {
            getSelfStationList();
        });
        recyclerView.setAdapter(selfStationAdapter);

        bg_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        tv_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        btn_known.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        getSelfStationList();

    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.self_station_list);
    }

    private void getSelfStationList() {
        Map<String, Object> map = new HashMap<>();
        map.put("pageNo", page);
        map.put("pageSize", 10);
        map.put("promotionId", promotionId);
        LatLng latLng = ShareInfo.getInstance().getLatLng();
        if (latLng != null) {
            map.put("longitude", latLng.longitude);
            map.put("latitude", latLng.latitude);
        }
        RetrofitClient.getInstance().getNewApiService()
                .getSearchSelfPosition(map)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(searchResult -> {

                    if (searchResult.getSelfStationList() == null) {
                        selfStationAdapter.loadMoreComplete();
                        selfStationAdapter.loadMoreEnd(false);
                        return;
                    }

                    if (page == 1) {
                        selfStationAdapter.setNewData(searchResult.getSelfStationList());
                    } else {
                        selfStationAdapter.addData(searchResult.getSelfStationList());
                    }

                    checkNoMoreData(searchResult.getTotalCount());
                    page++;
                }, throwable -> {
                });
    }

    /**
     * 分页加载是否没有更多数据了
     */
    private void checkNoMoreData(int totalCount) {
        selfStationAdapter.loadMoreComplete();
        if (page * 10 >= totalCount) {
            selfStationAdapter.loadMoreEnd(false);
        } else {
            selfStationAdapter.setEnableLoadMore(true);
        }
    }


    class SelfStationAdapter extends BaseQuickAdapter<SearchSelfStationBean.SelfStationItem, BaseViewHolderExt> {
        public SelfStationAdapter(@Nullable List<SearchSelfStationBean.SelfStationItem>  data) {
            super(R.layout.self_station_list_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, SearchSelfStationBean.SelfStationItem item) {
            helper.setText(R.id.tv_address,item.getOrgName())
                    .setText(R.id.tv_address_desc,item.getProvince() + "" + item.getCity() +
                            "" + item.getRegion() + "" + item.getDetailAddress());

        }
    }

}
