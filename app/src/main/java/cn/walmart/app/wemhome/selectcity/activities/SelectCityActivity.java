package cn.walmart.app.wemhome.selectcity.activities;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.Html;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.wemhome.selectcity.binding.Bind;
import cn.walmart.app.wemhome.selectcity.binding.ViewBinder;
import cn.walmart.app.wemhome.selectcity.model.CityEntity;
import cn.walmart.app.wemhome.selectcity.utils.JsonReadUtil;
import cn.walmart.app.wemhome.selectcity.view.LetterListView;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.location.CityChoiceInfo;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.KeyboardUtils;
import cn.walmart.app.wemwidget.SeaEditText;
import cn.walmart.app.wemwidget.dialog.AskDialog;
import cn.walmart.app.wemwidget.listener.OnSimpleTextWatcher;

/**
 * @author : LiChao
 * @version : 2.6.0
 * @date : 2021/7/9 0:18
 * @description : 城市选择
 */
public class SelectCityActivity extends AppCompatActivity implements AbsListView.OnScrollListener {

    //文件名称
    private final static String CityFileName = "allcity.json";
    private static final String LOCATION_KEY = "#";

    @Bind(R.id.total_city_lv)
    private ListView totalCityLv;
    @Bind(R.id.total_city_letters_lv)
    private LetterListView lettersLv;
    //    @Bind(R.id.search_city_lv)
//    private ListView searchCityLv;
    @Bind(R.id.no_search_result)
    private View noSearchDataView;
    @Bind(R.id.back)
    private ImageView back;
    @Bind(R.id.edit_text)
    SeaEditText edit_text;

    private Handler handler;
    @Bind(R.id.tv_over)
    private TextView overlay; // 对话框首字母TextView
    private OverlayThread overlayThread; // 显示首字母对话框
    //    private boolean mReady = false;
    private boolean isScroll = false;

    private HashMap<String, Integer> alphaIndexer;// 存放存在的汉语拼音首字母和与之对应的列表位置

    protected List<CityEntity> hotCityList = new ArrayList<>();
    protected List<CityEntity> totalCityList = new ArrayList<>();
    protected List<CityEntity> dataCityList = new ArrayList<>();
    //    protected List<CityEntity> curCityList = new ArrayList<>();
    //    protected List<CityEntity> searchCityList = new ArrayList<>();
    protected CityListAdapter cityListAdapter;
//    protected SearchCityListAdapter searchCityListAdapter;

    private CityChoiceInfo locationCity;

    TextView curCityNameTv;

    // 从哪个页面进来的
    private String fromTag = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ImmersionBar.with(this).fitsSystemWindows(true).statusBarDarkFont(true).statusBarColor(R.color.color_white).init();
        // 默认软键盘不弹出
        //getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        //setSystemBarTransparent();

        fromTag = getIntent().getStringExtra("form");

        setContentView(R.layout.select_city_main);

        initView();
        initData();
//        initListener();
        edit_text.addTextChangedListener(new OnSimpleTextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                super.onTextChanged(s, start, before, count);
                setSearchCityList(s.toString());
            }
        });
    }

    private void initView() {
        ViewBinder.bind(this);

        handler = new Handler();
        overlayThread = new OverlayThread();
//        searchCityListAdapter = new SearchCityListAdapter(this, searchCityList);
//        searchCityLv.setAdapter(searchCityListAdapter);

        setLocationCity();
    }

    private void setLocationCity() {
        String city = LocationManager.getInstance().getCity();
        String areaCode = LocationManager.getInstance().getAreaCode();
        if (!TextUtils.isEmpty(city) && !TextUtils.isEmpty(areaCode) && areaCode.length() >= 6) {
            locationCity = new CityChoiceInfo(city, areaCode.substring(0, 4) + "00");
            if (curCityNameTv != null) {
                curCityNameTv.setText(city);
            }
        }
    }

    private void initData() {
        initTotalCityList();
        dataCityList = new ArrayList<>(totalCityList);
        cityListAdapter = new CityListAdapter(this, dataCityList, hotCityList);
        totalCityLv.setAdapter(cityListAdapter);
        totalCityLv.setOnScrollListener(this);
        totalCityLv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                CityEntity cityEntity = dataCityList.get(position);
                if (LOCATION_KEY.equals(cityEntity.getKey())) return;
                showSetCityDialog(cityEntity.getName(), cityEntity.getCityCode());
            }
        });
        lettersLv.setOnTouchingLetterChangedListener(new LetterListViewListener());
//        initOverlay();

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
    }

//    private void initListener() {
//
//        searchCityLv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
//            @Override
//            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
//                CityEntity cityEntity = searchCityList.get(position);
//                showSetCityDialog(cityEntity.getName(), cityEntity.getCityCode());
//            }
//        });
//    }


    /**
     * 设置搜索数据展示
     */
    private void setSearchCityList(String content) {
//        searchCityList.clear();
        dataCityList.clear();
        if (TextUtils.isEmpty(content)) {
//            totalCityLv.setVisibility(View.VISIBLE);
//            lettersLv.setVisibility(View.VISIBLE);
//            searchCityLv.setVisibility(View.GONE);
            dataCityList.addAll(totalCityList);
            cityListAdapter.updateData(dataCityList);
            noSearchDataView.setVisibility(View.GONE);
        } else {
//            totalCityLv.setVisibility(View.GONE);
//            lettersLv.setVisibility(View.GONE);
            for (int i = 0; i < totalCityList.size(); i++) {
                CityEntity cityEntity = totalCityList.get(i);
                if (LOCATION_KEY.equals(cityEntity.getKey())) continue;
                if (cityEntity.getName().contains(content) || cityEntity.getPinyin().contains(content)
                        || cityEntity.getFirst().contains(content)) {
                    dataCityList.add(cityEntity);
                }
            }

            if (dataCityList.size() != 0) {
                noSearchDataView.setVisibility(View.GONE);
//                searchCityLv.setVisibility(View.VISIBLE);
            } else {
                noSearchDataView.setVisibility(View.VISIBLE);
//                searchCityLv.setVisibility(View.GONE);
            }
            cityListAdapter.updateData(dataCityList);
        }
    }

    /**
     * 初始化全部城市列表
     */
    public void initTotalCityList() {
        hotCityList.clear();
        totalCityList.clear();
//        curCityList.clear();

        String cityListJson = JsonReadUtil.getJsonStr(this, CityFileName);
        JSONObject jsonObject;
        try {
            jsonObject = new JSONObject(cityListJson);
            JSONArray array = jsonObject.getJSONArray("City");
            for (int i = 0; i < array.length(); i++) {
                JSONObject object = array.getJSONObject(i);
                String name = object.getString("name");
                String key = object.getString("key");
                String pinyin = object.getString("full");
                String first = object.getString("first");
                String cityCode = object.getString("code");

                CityEntity cityEntity = new CityEntity();
                cityEntity.setName(name);
                cityEntity.setKey(key);
                cityEntity.setPinyin(pinyin);
                cityEntity.setFirst(first);
                cityEntity.setCityCode(cityCode);

                if (key.equals("热门")) {
                    hotCityList.add(cityEntity);
                } else {
//                    if (!cityEntity.getKey().equals("0") && !cityEntity.getKey().equals("1")) {
//                        curCityList.add(cityEntity);
//                    }
//                    if (key.equals("0")) continue;//过滤定位
                    totalCityList.add(cityEntity);
                }
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onScrollStateChanged(AbsListView view, int scrollState) {
        isScroll = scrollState == SCROLL_STATE_TOUCH_SCROLL
                || scrollState == SCROLL_STATE_FLING;
    }

    @Override
    public void onScroll(AbsListView view, int firstVisibleItem,
                         int visibleItemCount, int totalItemCount) {
        if (!isScroll) {
            return;
        }

        if (firstVisibleItem >= 0) {
            String key = getAlpha(dataCityList.get(firstVisibleItem).getKey());
//            if (key != null && (key.equals("定位") || key.equals("热门"))) {
//                return;
//            }
            if (TextUtils.isEmpty(key)) return;
//            overlay.setText(key);
            lettersLv.setSelectItem(key);
//            overlay.setVisibility(View.VISIBLE);
//            handler.removeCallbacks(overlayThread);
//            // 延迟让overlay为不可见
//            handler.postDelayed(overlayThread, 700);
        }
    }

    /**
     * 总城市适配器
     */
    private class CityListAdapter extends BaseAdapter {
        private final Context context;

        private final List<CityEntity> cityList = new ArrayList<>();
        //        private List<CityEntity> hotCityList;
        private final LayoutInflater inflater;
        final int VIEW_TYPE = 2;
        final int VIEW_TYPE_LOCATION = 0;
        final int VIEW_TYPE_CITY = 1;

        CityListAdapter(Context context,
                        List<CityEntity> list,
                        List<CityEntity> hotCityList) {
            this.context = context;
            //this.hotCityList = hotCityList;
            inflater = LayoutInflater.from(context);
            updateData(list);
        }

        public void updateData(List<CityEntity> list) {
            cityList.clear();
            cityList.addAll(list);
            alphaIndexer = new HashMap<>();
            for (int i = 0; i < cityList.size(); i++) {
                // 当前汉语拼音首字母
                String currentStr = cityList.get(i).getKey();
                String previewStr = (i - 1) >= 0 ? cityList.get(i - 1).getKey() : " ";
                if (!previewStr.equals(currentStr)) {
                    String name = getAlpha(currentStr);
                    alphaIndexer.put(name, i);
                }
            }
            List<String> keys = cityList.stream().filter(e -> !TextUtils.isEmpty(e.getKey()))
                    .map(CityEntity::getKey).distinct().collect(Collectors.toList());
            lettersLv.updateData(keys);
            notifyDataSetChanged();
        }

        @Override
        public int getViewTypeCount() {
            return VIEW_TYPE;
        }

        @Override
        public int getItemViewType(int position) {
            return LOCATION_KEY.equals(cityList.get(position).getKey()) ? VIEW_TYPE_LOCATION : VIEW_TYPE_CITY;
        }

        @Override
        public int getCount() {
            return cityList == null ? 0 : cityList.size();
        }

        @Override
        public Object getItem(int position) {
            return cityList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            int viewType = getItemViewType(position);
            if (viewType == VIEW_TYPE_LOCATION) { // 定位
                convertView = inflater.inflate(R.layout.select_city_location_item, null);

                TextView getLocationTv = convertView.findViewById(R.id.cur_city_re_get_location_tv);
                TextView city_item_hint_tv = convertView.findViewById(R.id.city_item_hint_tv);
                curCityNameTv = convertView.findViewById(R.id.cur_city_name_tv);

                if (!LocationManager.getInstance().locationAndGpsEnable()) {
                    getLocationTv.setText("去开启");
                    city_item_hint_tv.setText("未授权定位服务");
                    curCityNameTv.setVisibility(View.GONE);
                    getLocationTv.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            //获取定位
                            /*if (!LocationManager.getInstance().locationAndGpsEnable()) {
                                doApplyPermissions();
                            }*/
                            if (!LocationManager.getInstance().locationAndGpsEnable()) {
                                new AskDialog(SelectCityActivity.this)
                                        .setDialogTitle("提示")
                                        .setContent("获取当前地理位置失败，请确定您已打开定位服务")
                                        .setLeftText("取消")
                                        .setRightText("设置")
                                        .withRightClick(new AskDialog.ClickListener() {
                                            @Override
                                            public void onClick(Dialog dialog) {
                                                dialog.dismiss();
                                                doApplyPermissions();
                                            }
                                        })
                                        .show();
                            }
                        }
                    });
                } else {
                    curCityNameTv.setVisibility(View.VISIBLE);
                    getLocationTv.setText("重新定位");
                    getLocationTv.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            homePageLocation();
                        }
                    });
                    city_item_hint_tv.setText("当前定位");
                    if (locationCity != null) {
                        curCityNameTv.setText(locationCity.getCityName());
                        curCityNameTv.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
//                            if (!locationCity.equals(curSelCity)) {
                                //设置城市代码
                                showSetCityDialog(locationCity.getCityName(), locationCity.getCityCode());
//                            } else {
//                                ToastUtils.show("当前定位城市" + curCityNameTv.getText().toString());
//                            }
                            }
                        });
                    }

                }
            }/* else if (viewType == 1) { //热门城市
                convertView = inflater.inflate(R.layout.recent_city_item, null);
                GridView hotCityGv = convertView.findViewById(R.id.recent_city_gv);
                hotCityGv.setAdapter(new HotCityListAdapter(context, this.hotCityList));
                hotCityGv.setOnItemClickListener(new AdapterView.OnItemClickListener() {

                    @Override
                    public void onItemClick(AdapterView<?> parent, View view,
                                            int position, long id) {
                        CityEntity cityEntity = hotCityList.get(position);
                        showSetCityDialog(cityEntity.getName(), cityEntity.getCityCode());
                    }
                });
            } */ else {
                if (null == convertView) {
                    holder = new ViewHolder();
                    convertView = inflater.inflate(R.layout.city_list_item_layout, null);
                    ViewBinder.bind(holder, convertView);
                    convertView.setTag(holder);
                } else {
                    holder = (ViewHolder) convertView.getTag();
                }
                CityEntity cityEntity = cityList.get(position);
                holder.cityKeyTv.setVisibility(View.VISIBLE);
                holder.cityKeyTv.setText(getAlpha(cityEntity.getKey()));
                String searchText = edit_text.getText().toString().trim();
                String cityName = cityEntity.getName();
                if (!TextUtils.isEmpty(searchText)) {
                    cityName = cityName.replace(searchText, "<font color='#0787F3'>" + searchText + "</font>");
                }
                holder.cityNameTv.setText(Html.fromHtml(cityName));

                if (position >= 1) {
                    CityEntity preCity = cityList.get(position - 1);
                    if (preCity.getKey().equals(cityEntity.getKey())) {
                        holder.cityKeyTv.setVisibility(View.GONE);
                    } else {
                        holder.cityKeyTv.setVisibility(View.VISIBLE);
                    }
                }
            }

            return convertView;
        }

        private class ViewHolder {
            @Bind(R.id.city_name_tv)
            TextView cityNameTv;
            @Bind(R.id.city_key_tv)
            TextView cityKeyTv;
        }
    }

    private void doApplyPermissions() {
        Dexter.withActivity(this)
                .withPermissions(
                        //Manifest.permission.INTERNET,
                        //Manifest.permission.READ_PHONE_STATE,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION)
                .withListener(new BaseMultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        super.onPermissionsChecked(report);
                        if (report.areAllPermissionsGranted()) {
                            if (LocationManager.getInstance().isGpsOPen(SelectCityActivity.this)) {
                                homePageLocation();
                            } else {
                                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
                            }
                        } else {
                            if (!LocationManager.getInstance().isGpsOPen(SelectCityActivity.this)) {
                                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                startActivityForResult(intent, REQUEST_CODE_OPEN_GPS);
                            } else {
                                Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                intent.setData(Uri.parse("package:" + getPackageName()));
                                startActivity(intent);
                            }
                        }
                    }
                })
                .check();
    }

    LocationManager.LocationHandler mLocationHandler;

    public void homePageLocation() {
        DialogUtil.showYJGLoadingDialog(this);
        LocationManager.getInstance().addLocationHandler(mLocationHandler = getLocationHandlerListener());
        LocationManager.getInstance().startLocation(false, new LocationManager.LocationPermissionHandler() {
            @Override
            public Fragment getFragment() {
                return null;
            }
        });
    }

    private LocationManager.LocationHandler getLocationHandlerListener() {
        return new LocationManager.LocationHandler() {
            @Override
            public void onLocationManagerAddressChange() {
//                ShareInfo info = ShareInfo.getInstance();
//                if (info.getLocationError() == LocationManager.ERROR_NOT) {
//                    curCityNameTv.setText(info.getCity());
//                } else {
//                    curCityNameTv.setText(R.string.str_locate_fail);
//                }
            }

            @Override
            public void onLocationManagerStart() {
//                if (LocationManager.getInstance().shouldCallAddressChange()) {
//                }
            }

            @Override
            public void onLocationManagerFinish() {
                DialogUtil.dismissLoadingDialog();
                if (LocationManager.getInstance().getError() == LocationManager.ERROR_NOT) {
                    setLocationCity();
                } else {
                    curCityNameTv.setText(R.string.str_locate_fail);
                }
                if (cityListAdapter != null) {
                    cityListAdapter.notifyDataSetChanged();
                }
            }
        };
    }

    @Override
    protected void onDestroy() {
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
        super.onDestroy();
    }

    //定位所需权限
    public String[] necessaryPermissions() {
        return new String[]{Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION};
    }

    private static final int REQUEST_CODE_OPEN_GPS = 2;

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
//        if (resultCode == Activity.RESULT_OK) {
        switch (requestCode) {
            case REQUEST_CODE_OPEN_GPS:
                if (LocationManager.getInstance().locationAndGpsEnable()) {
                    homePageLocation();
                }
                break;
        }
//        }
    }

//    /**
//     * 热门城市适配器
//     */
//    private class HotCityListAdapter extends BaseAdapter {
//
//        private List<CityEntity> cityEntities;
//        private LayoutInflater inflater;
//
//        HotCityListAdapter(Context mContext, List<CityEntity> cityEntities) {
//            this.cityEntities = cityEntities;
//            inflater = LayoutInflater.from(mContext);
//        }
//
//        @Override
//        public int getCount() {
//            return cityEntities == null ? 0 : cityEntities.size();
//        }
//
//        @Override
//        public Object getItem(int position) {
//            return cityEntities.get(position);
//        }
//
//        @Override
//        public long getItemId(int position) {
//            return position;
//        }
//
//        @Override
//        public View getView(int position, View convertView, ViewGroup parent) {
//            ViewHolder holder;
//            if (null == convertView) {
//                holder = new ViewHolder();
//                convertView = inflater.inflate(R.layout.city_list_grid_item_layout, null);
//                ViewBinder.bind(holder, convertView);
//                convertView.setTag(holder);
//            } else {
//                holder = (ViewHolder) convertView.getTag();
//            }
//            CityEntity cityEntity = cityEntities.get(position);
//            holder.cityNameTv.setText(cityEntity.getName());
//
//            return convertView;
//        }
//
//        private class ViewHolder {
//            @Bind(R.id.city_list_grid_item_name_tv)
//            TextView cityNameTv;
//        }
//    }

//    /**
//     * 搜索城市列表适配器
//     */
//    private class SearchCityListAdapter extends BaseAdapter {
//
//        private List<CityEntity> cityEntities;
//        private LayoutInflater inflater;
//
//        SearchCityListAdapter(Context mContext, List<CityEntity> cityEntities) {
//            this.cityEntities = cityEntities;
//            inflater = LayoutInflater.from(mContext);
//        }
//
//        @Override
//        public int getCount() {
//            return cityEntities == null ? 0 : cityEntities.size();
//        }
//
//        @Override
//        public Object getItem(int position) {
//            return cityEntities.get(position);
//        }
//
//        @Override
//        public long getItemId(int position) {
//            return position;
//        }
//
//        @Override
//        public View getView(int position, View convertView, ViewGroup parent) {
//            ViewHolder holder;
//            if (null == convertView) {
//                holder = new ViewHolder();
//                convertView = inflater.inflate(R.layout.city_list_item_layout, null);
//                ViewBinder.bind(holder, convertView);
//                convertView.setTag(holder);
//            } else {
//                holder = (ViewHolder) convertView.getTag();
//            }
//
//            CityEntity cityEntity = cityEntities.get(position);
//            holder.cityKeyTv.setVisibility(View.GONE);
//            String searchText = edit_text.getText().toString().trim();
//            String cityName = cityEntity.getName();
//            if (!TextUtils.isEmpty(searchText)) {
//                cityName = cityName.replace(searchText, "<font color='#0787F3'>" + searchText + "</font>");
//            }
//            holder.cityNameTv.setText(Html.fromHtml(cityName));
//
//            return convertView;
//        }
//
//
//        private class ViewHolder {
//            @Bind(R.id.city_name_tv)
//            TextView cityNameTv;
//            @Bind(R.id.city_key_tv)
//            TextView cityKeyTv;
//        }
//    }

    /**
     * 获得首字母
     */
    private String getAlpha(String key) {
        if (key.equals(LOCATION_KEY)) {
            return "#";
        } else if (key.equals("1")) {
            return "热门";
        } else {
            return key;
        }
    }


//    /**
//     * 初始化汉语拼音首字母弹出提示框
//     */
//    private void initOverlay() {
//        mReady = true;
//        LayoutInflater inflater = LayoutInflater.from(this);
//        overlay = (TextView) inflater.inflate(R.layout.overlay, null);
//        overlay.setVisibility(View.INVISIBLE);
//        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
//                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
//                WindowManager.LayoutParams.TYPE_APPLICATION,
//                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
//                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
//                PixelFormat.TRANSLUCENT);
//        WindowManager windowManager = (WindowManager) this
//                .getSystemService(Context.WINDOW_SERVICE);
//
//        windowManager.addView(overlay, lp);
//    }


    private class LetterListViewListener implements
            LetterListView.OnTouchingLetterChangedListener {

        @Override
        public void onTouchingLetterChanged(final String s, float y) {
            isScroll = false;
            if (alphaIndexer.get(s) != null) {
                int position = alphaIndexer.get(s);
                totalCityLv.setSelection(position);
//                overlay.setY(y);
//                overlay.setText(s);
//                overlay.setVisibility(View.VISIBLE);
//                handler.removeCallbacks(overlayThread);
//                // 延迟让overlay为不可见
//                handler.postDelayed(overlayThread, 700);
            }
        }
    }

    /**
     * 设置overlay不可见
     */
    private class OverlayThread implements Runnable {
        @Override
        public void run() {
            overlay.setVisibility(View.GONE);
        }
    }

    /**
     * 展示设置城市对话框
     */
    private void showSetCityDialog(final String curCity, final String cityCode) {
        /*if (curCity.equals(curSelCity)) {
            ToastUtils.show("当前定位城市" + curCity);
            return;
        }*/

//        AlertDialog.Builder builder = new AlertDialog.Builder(this);  //先得到构造器
//        builder.setTitle("提示"); //设置标题
//        builder.setMessage("是否设置 " + curCity + " 为您的当前城市？"); //设置内容
//
//        builder.setPositiveButton("确定", new DialogInterface.OnClickListener() { //设置确定按钮
//            @Override
//            public void onClick(DialogInterface dialog, int which) {
//                dialog.dismiss();
        //选中之后做你的方法
        curCityNameTv.setText(curCity);

        ShareInfo info = ShareInfo.getInstance();
//        if ("mapFragment".equals(fromTag)) {
//            info.setSelectCity(curCity);
//        }
        info.setSelectCity(new CityChoiceInfo(curCity, cityCode));

        Intent intent = new Intent();
        setResult(RESULT_OK, intent);
        finish();

//            }
//        });
//        builder.setNegativeButton("取消", new DialogInterface.OnClickListener() { //设置取消按钮
//            @Override
//            public void onClick(DialogInterface dialog, int which) {
//                dialog.dismiss();
//            }
//        });
//
//        builder.create().show();
    }

    //解决点击EditText以外收起键盘问题
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        KeyboardUtils.dispatchTouchHideKeyboard(this, ev);
        return super.dispatchTouchEvent(ev);
    }

    /**
     * 设置沉浸式状态栏
     */
    private void setSystemBarTransparent() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // 5.0 LOLLIPOP解决方案
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            // 4.4 KITKAT解决方案
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }
    }
}
