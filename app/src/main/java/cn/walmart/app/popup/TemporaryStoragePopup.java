package cn.walmart.app.popup;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.azhon.appupdate.utils.DensityUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.trello.rxlifecycle3.android.FragmentEvent;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.order.o2ohome.model.LocationNameBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.platform.goods.bean.GuiGeBean;
import cn.walmart.app.platform.home.bean.ShopStateBean;
import cn.walmart.app.platform.search.bean.BusinessTime;
import cn.walmart.app.platform.search.bean.ShopBean;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.TimerHelper;
import cn.walmart.app.widget.recyclerView.itementity.SectionEntityImpl;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

public class TemporaryStoragePopup extends BasePopupWindow {
    BaseFragment mFragment;
    Context mContext;
    private RecyclerView locationRecyclerView;
    private RecyclerView rangeRecyclerView;
    List<LocationNameBean> location = new ArrayList<>();
    List<LocationNameBean> range = new ArrayList<>();
    ///回调
    public CallBack mCallBack;

    WalmartCheckoutBean.SpecifyLocation specifyLocation;
    private List<WalmartCheckoutBean.PlaceList> placeList;
    private List<WalmartCheckoutBean.ScopeList> scopeList;

    public TemporaryStoragePopup(Context context, BaseFragment mFragment, WalmartCheckoutBean.SpecifyLocation specifyLocation) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.specifyLocation = specifyLocation;
        setOutSideDismiss(true);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
    }

    private final View.OnClickListener mOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.iv_close:
                    dismiss();
                    break;
                case R.id.tv_sure:
                    Log.v("dsasssss","=="+selectLocation+"=="+selectAvailable);
                    if(StringUtil.isEmpty(selectLocation) && !StringUtil.isEmpty(selectAvailable)){
                        //这种情况，不做任何操作
                        return;
                    }
                    mCallBack.callBack();
                    dismiss();
                    break;
            }
        }
    };

    private void initViews() {
        Log.v("结算页","specifyLocation==="+specifyLocation);
        if(specifyLocation != null){
            placeList = specifyLocation.getPlaceList();
            scopeList = specifyLocation.getScopeList();
        }
        findViewById(R.id.iv_close).setOnClickListener(mOnClickListener);
        findViewById(R.id.tv_sure).setOnClickListener(mOnClickListener);
        locationRecyclerView = findViewById(R.id.rv_location_list);
        rangeRecyclerView = findViewById(R.id.rv_range_list);
        locationRecyclerView.setLayoutManager(new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP));
        rangeRecyclerView.setLayoutManager(new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP));
        LocationItemAdapter adapter = new LocationItemAdapter(placeList);
        locationRecyclerView.setAdapter(adapter);

        RangeItemAdapter rangeItemAdapter = new RangeItemAdapter(scopeList);
        rangeRecyclerView.setAdapter(rangeItemAdapter);

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {

            }
        });

    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_temporary_storage);
    }


    String selectLocation;
    class LocationItemAdapter extends BaseQuickAdapter<WalmartCheckoutBean.PlaceList, BaseViewHolderExt> {
        public LocationItemAdapter(@Nullable List<WalmartCheckoutBean.PlaceList> data) {
            super(R.layout.delivery_location_name, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, WalmartCheckoutBean.PlaceList item) {
            helper.setText(R.id.tv_name, item.getName());
            if(item.getChecked() == 1){
                selectLocation = item.getName();
            }
            helper.setBackgroundRes(R.id.tv_name, item.getChecked() == 1 ? R.drawable.bg_cfe9ff_r34 : R.drawable.bg_f3f5f6_r34);
            helper.setTextColor(R.id.tv_name, item.getChecked() == 1 ? Color.parseColor("#0787F3") : Color.parseColor("#111314"));
            helper.setOnClickListener(R.id.tv_name, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    select(item);
                }
            });
        }

        private void select(WalmartCheckoutBean.PlaceList bean) {
            if (bean.getChecked() == 0) {
                for (WalmartCheckoutBean.PlaceList item : placeList){
                    item.setChecked(0);
                }
                bean.setChecked(1);
                selectLocation = bean.getName();
            } else if (bean.getChecked() == 1){
                bean.setChecked(0);
                selectLocation = "";
            }
            notifyDataSetChanged();
        }
    }

    String selectAvailable;
    class RangeItemAdapter extends BaseQuickAdapter<WalmartCheckoutBean.ScopeList, BaseViewHolderExt> {
        public RangeItemAdapter(@Nullable List<WalmartCheckoutBean.ScopeList> data) {
            super(R.layout.delivery_location_name, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, WalmartCheckoutBean.ScopeList item) {
            helper.setText(R.id.tv_name, item.getName());
            if(item.getChecked() == 1){
                selectAvailable = item.getName();
            }
            helper.setBackgroundRes(R.id.tv_name, item.getChecked() == 1 ? R.drawable.bg_cfe9ff_r34 : R.drawable.bg_f3f5f6_r34);
            helper.setTextColor(R.id.tv_name, item.getChecked() == 1 ? Color.parseColor("#0787F3") : Color.parseColor("#111314"));
            helper.setOnClickListener(R.id.tv_name, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    select(item);
                }
            });
        }

        private void select(WalmartCheckoutBean.ScopeList bean) {
            if (bean.getChecked() == 0) {
                for (WalmartCheckoutBean.ScopeList item : scopeList){
                    item.setChecked(0);
                }
                bean.setChecked(1);
                selectAvailable = bean.getName();
            } else if (bean.getChecked() == 1){
                bean.setChecked(0);
                selectAvailable = "";
            }
            notifyDataSetChanged();
        }
    }


    public interface CallBack {
        void callBack();
    }
}
