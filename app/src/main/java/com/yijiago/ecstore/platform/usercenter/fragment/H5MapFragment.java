package com.yijiago.ecstore.platform.usercenter.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;

import com.amap.api.maps.AMap;
import com.amap.api.maps.AMapWrapper;
import com.amap.api.maps.CameraUpdate;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.maps.model.BitmapDescriptor;
import com.amap.api.maps.model.CameraPosition;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.MarkerOptions;
import com.gyf.immersionbar.ImmersionBar;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.widget.MAWebViewWrapper;
import com.yijiago.ecstore.widget.MyWebView;

import retrofit2.http.PUT;

/**
 * 创建时间：2021/8/10
 * 作者：张海清
 */
public class H5MapFragment extends BaseFragment {
    private float lat, lot;
    private String address;

    public static H5MapFragment getInstance(float lat, float lot, String address) {
        H5MapFragment h5MapFragment = new H5MapFragment();
        Bundle bundle = new Bundle();
        bundle.putFloat("lat", lat);
        bundle.putFloat("lot", lot);
        bundle.putString("address", address);
        h5MapFragment.setArguments(bundle);
        return h5MapFragment;
    }

    private AMapWrapper aMapWrapper;
    private MAWebViewWrapper webViewWrapper;
    private MyWebView webView;

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_h5_map;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_white)
                .init();
    }

    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        this.lat = getArguments().getFloat("lat");
        this.lot = getArguments().getFloat("lot");
        this.address = getArguments().getString("address");
        webView = findViewById(R.id.webview);
        findViewById(R.id.iv_goback).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pop();
            }
        });
        webViewWrapper = new MAWebViewWrapper(webView);
        aMapWrapper = new AMapWrapper(getContext(), webViewWrapper);
        aMapWrapper.onCreate();
        aMapWrapper.getMapAsyn(new AMap.OnMapReadyListener() {
            @Override
            public void onMapReady(AMap map) {
                LatLng latLng = new LatLng(lat, lot);
                Marker marker = map.addMarker(new MarkerOptions().position(latLng).title(address));
                marker.showInfoWindow();
                CameraUpdate cameraUpdate = CameraUpdateFactory.newCameraPosition(new CameraPosition(latLng, 15, 30, 0));
                map.animateCamera(cameraUpdate);
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        aMapWrapper.onDestroy();
    }
}
