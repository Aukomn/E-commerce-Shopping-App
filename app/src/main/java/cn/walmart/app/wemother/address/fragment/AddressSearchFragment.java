package cn.walmart.app.wemother.address.fragment;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.amap.api.maps2d.AMapUtils;
import com.amap.api.maps2d.model.LatLng;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.core.PoiItem;
import com.amap.api.services.poisearch.PoiResult;
import com.amap.api.services.poisearch.PoiSearch;

import java.util.ArrayList;

import cn.walmart.app.R;
import cn.walmart.app.wemother.address.model.AutoAddressBean;
import cn.walmart.app.wemother.address.model.PoiInfo;
import cn.walmart.app.wemother.address.widget.AddressSearchItem;
import cn.walmart.app.wemother.address.widget.ShopAddressSearchBar;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.location.CityChoiceInfo;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemorder.order.o2ohome.model.ShopInfo;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.StringUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.constant.AppConstant;
import cn.walmart.app.wemwidget.listview.AbsListViewAdapter;
import cn.walmart.app.wemwidget.listview.StickListView;

/**
 * @author : LiChao
 * @version : 1.0
 * @date : 2021/7/10 11:48
 * @description : 收货地址管理 - 地址搜索
 */
public class AddressSearchFragment extends BaseFragment implements PoiSearch.OnPoiSearchListener {

    //当前搜索的关键字
    private String mSearchKey;

    //关联的搜索栏
    private ShopAddressSearchBar mSearchBar;

    //搜索回调
    private AddressSearchHandler mAddressSearchHandler;

    //地址搜索api
    private PoiSearch mPoiSearch;

    //周边信息
    private ArrayList<PoiInfo> mPoiInfos;

    //适配器
    private AddressSearchAdapter mAdapter;

    //当前第几页
    protected int mCurPage;

    protected StickListView mListView;

    @Override
    protected int getLayoutId() {
        return R.layout.recycler_view_fragment;
    }

    private final Context mContext;

    public AddressSearchFragment(Context context) {
        this.mContext = context;
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);

        mListView = findViewById(R.id.list_view);
        mListView.setDividerHeight(0);

        /*getBackToTopButton().setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                if(scrollState == SCROLL_STATE_TOUCH_SCROLL && mSearchBar != null){
                    AppUtil.hideSoftInputMethod(mContext, mSearchBar.getEditText());
                }
            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {

            }
        });*/

        mAdapter = new AddressSearchAdapter(mContext);
        mListView.setAdapter(mAdapter);
        if (!StringUtil.isEmpty(mSearchKey)) {
            searchNear();
        }
    }

    public void setSearchKey(String searchKey) {
        mSearchKey = searchKey;
    }

    public void setSearchBar(ShopAddressSearchBar searchBar) {
        mSearchBar = searchBar;
    }

    public void setAddressSearchHandler(AddressSearchHandler addressSearchHandler) {
        mAddressSearchHandler = addressSearchHandler;
    }

    //搜索
    public void search() {
        mCurPage = 1;
        searchNear();
    }

    //搜索周边
    private void searchNear() {

        if (mPoiSearch != null) {
            mPoiSearch.setOnPoiSearchListener(null);
        }

        if (mAdapter == null) {
            mAdapter = new AddressSearchAdapter(mContext);
        }
//        LatLng latLng = LocationManager.getInstance().getHistoryLatLng();
//        if (latLng != null) {
        if (StringUtil.isEmpty(mSearchKey)) {
            mAdapter.setLoadMoreEnable(false);
            mAdapter.setShouldDisplayEmptyView(false);
            mPoiInfos = null;
            mAdapter.notifyDataSetChanged();
        } else {
            CityChoiceInfo selectCity = ShareInfo.getInstance().getSelectCity();
            String cityName = "";
            if (selectCity != null && !TextUtils.isEmpty(selectCity.getCityName())) {
                cityName = selectCity.getCityName();
            }
            PoiSearch.Query query = new PoiSearch.Query(mSearchKey, "", cityName);
            query.setPageNum(mCurPage);
            query.setPageSize(30);
            query.setCityLimit(true);
//                query.setLocation(new LatLonPoint(latLng.latitude, latLng.longitude));
            query.setDistanceSort(true);
            mPoiSearch = new PoiSearch(mContext, query);
            mPoiSearch.setOnPoiSearchListener(this);
            mPoiSearch.searchPOIAsyn();
        }
//        } else {
//            mAdapter.setLoadMoreEnable(false);
//            mAdapter.setShouldDisplayEmptyView(true);
//            mAdapter.notifyDataSetChanged();
//        }
    }

    @Override
    public void onPoiSearched(PoiResult poiResult, int i) {
        mAdapter.setShouldDisplayEmptyView(true);
        if (i == 1000 && poiResult != null) {
            if (mPoiInfos == null) {
                mPoiInfos = new ArrayList<>();
            }

            if (mCurPage == AppConstant.HttpFirstPage) {
                mPoiInfos.clear();
            }

            ArrayList<PoiItem> poiItems = poiResult.getPois();
            int count = 0;
            if (poiItems != null) {
                count = poiItems.size();
                for (PoiItem item : poiItems) {
                    PoiInfo info = new PoiInfo(item);

                    LatLonPoint point = item.getLatLonPoint();
                    LatLng latLng = new LatLng(point.getLatitude(), point.getLongitude());
                    LatLng center = LocationManager.getInstance().getHistoryLatLng();
                    info.distance = AppUtil.formatDistance((int) AMapUtils.calculateLineDistance(latLng, center));

                    // TODO 地址不可用
                    info.support = isInside(latLng.latitude, latLng.longitude);
                    info.support = true;
                    mPoiInfos.add(info);
                }
            }
            mAdapter.setLoadMoreEnable(mPoiInfos.size() > 0);
            mAdapter.loadMoreComplete(count >= poiResult.getQuery().getPageSize());
        } else {
            mCurPage--;
            mAdapter.loadMoreComplete(false);
        }
    }

    @Override
    public void onPoiItemSearched(PoiItem poiItem, int i) {

    }

    //当前地址是否在服务范围内
    private boolean isInside(double latitude, double longitude) {

        if (ShareInfo.getInstance().existShopInfos()) {
            ArrayList<ShopInfo> shopInfos = ShareInfo.getInstance().shopInfos;
            LatLng latLng = new LatLng(latitude, longitude);
            for (ShopInfo info : shopInfos) {
                if (info.isInside(latLng)) {
                    return true;
                }
            }
        }
        return false;
    }

    //适配器
    private class AddressSearchAdapter extends AbsListViewAdapter {

        public AddressSearchAdapter(@NonNull Context context) {
            super(context);

            View emptyView = LayoutInflater.from(context).inflate(R.layout.address_search_empty_view, null);
//            TextView textView = emptyView.findViewById(R.id.again);
//            CornerBorderDrawable.setDrawable(textView, SizeUtil.pxFormDip(3, context),
//                    0, SizeUtil.pxFormDip(1,
//                            context), ContextCompat.getColor(context, R.color.color_ff101b));
//            textView.setOnClickListener(new OnSingleClickListener() {
//                @Override
//                public void onSingleClick(View v) {
//                    //重新查找
//                    if (mSearchBar != null) {
//                        mSearchBar.getEditText().setText("");
//                        //getContext()可能为空
//                        AppUtil.showSoftInputMethod(_mActivity, mSearchBar.getEditText());
//                    }
//                }
//            });
            setEmptyView(emptyView);
        }

        @Override
        public void onLoadMore() {
            mCurPage++;
            searchNear();
        }

        @Override
        public View getViewForIndexPath(int indexInSection, int section, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.address_search_item, parent, false);
            }
            AddressSearchItem item = (AddressSearchItem) convertView;
            item.setPoiInfo(mSearchKey, mPoiInfos.get(indexInSection));

            return convertView;
        }

        @Override
        public int numberOfItemInSection(int section) {
            return mPoiInfos != null ? mPoiInfos.size() : 0;
        }

        @Override
        public void onItemClick(int indexInSection, int section, View view) {
            PoiInfo info = mPoiInfos.get(indexInSection);
            if (!info.support) {
                //getContext()可能为空
                ToastUtil.alert(_mActivity, "该地址附近暂无服务门店，请重新选择!");
                return;
            }

            if (mAddressSearchHandler != null) {
                mAddressSearchHandler.onSelectAddress(info);
            }
            if (info != null) {
                ShareInfo shareInfo = ShareInfo.getInstance();
                AutoAddressBean autoAddressBean = new AutoAddressBean();
                autoAddressBean.setProvinceCode(info.getProvinceCode());
                autoAddressBean.setCityCode(info.getAdCode().substring(0, 4) + "00");
                autoAddressBean.setAdCode(info.getAdCode());
                autoAddressBean.setProvinceName(info.getProvinceName());
                autoAddressBean.setCityName(info.getCityName());
                autoAddressBean.setAdName(info.getAdName());
                autoAddressBean.setTitle(info.poiItem.getTitle());
                autoAddressBean.setSnippet(info.poiItem.getSnippet());
                shareInfo.setAutoAddressBean(autoAddressBean);
            }
            //会引起AddressEditFragment页面view空指针,关掉自己就行
            //((SupportFragment) getParentFragment()).pop();
            pop();
        }
    }

    //搜索回调
    public interface AddressSearchHandler {

        //选择某个搜索地址
        void onSelectAddress(PoiInfo info);
    }
}
