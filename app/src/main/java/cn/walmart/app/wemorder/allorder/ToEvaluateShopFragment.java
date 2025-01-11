package cn.walmart.app.wemorder.allorder;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageUrl;
import static cn.walmart.app.wemutil.PermissionsUtils.CarmPermissions;
import static cn.walmart.app.wemutil.PermissionsUtils.PERMISSION_CAMERA;
import static cn.walmart.app.wemutil.PermissionsUtils.necessaryPermissions;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.Html;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.azhon.appupdate.utils.LogUtil;
import com.blankj.utilcode.util.SizeUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.Transformation;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.gyf.immersionbar.ImmersionBar;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.multi.BaseMultiplePermissionsListener;
import com.karumi.dexter.listener.single.BasePermissionListener;
import com.karumi.dexter.listener.single.CompositePermissionListener;
import com.karumi.dexter.listener.single.SnackbarOnDeniedPermissionListener;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.wanglu.photoviewerlibrary.PhotoViewer;
import com.zhihu.matisse.Matisse;
import com.zhihu.matisse.MimeType;
import com.zhihu.matisse.internal.entity.CaptureStrategy;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.App;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.launcher.ProtocolDetailActivity;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.wemmodel.EntryTerm;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.buriedpoint.ParamExt;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemmodel.event.OrderButtonEvent;
import cn.walmart.app.wemmodel.event.OrderEvent;
import cn.walmart.app.wemmodel.event.PayEvent;
import cn.walmart.app.wemorder.allorder.bean.ImageLocalMedia;
import cn.walmart.app.wemorder.allorder.bean.OrderListBean;
import cn.walmart.app.wemorder.order.PermissionChecker;
import cn.walmart.app.wemorder.order.comment.widget.GoodsCommentAddScoreView;
import cn.walmart.app.wemorder.orderbean.LocalMedia;
import cn.walmart.app.wemorder.orderbean.SATISFACTIONDataBean;
import cn.walmart.app.wemother.LocationManager;
import cn.walmart.app.wemusercenter.dialog.PromptNewPopup;
import cn.walmart.app.wemusercenter.usercenter.bean.CommentNewAddBean;
import cn.walmart.app.wemusercenter.usercenter.bean.GetUrlPicBean;
import cn.walmart.app.wemusercenter.usercenter.bean.ShopBiaoQianDataBean;
import cn.walmart.app.wemusercenter.usercenter.layoutmanage.FlowLayoutNewManager;
import cn.walmart.app.wemutil.AppUtil;
import cn.walmart.app.wemutil.DeviceUtil;
import cn.walmart.app.wemutil.DialogUtil;
import cn.walmart.app.wemutil.FileUtil;
import cn.walmart.app.wemutil.GlideUtils;
import cn.walmart.app.wemutil.KeyboardUtils;
import cn.walmart.app.wemutil.NewGlideEngine;
import cn.walmart.app.wemutil.PermissionsUtils;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.SharedPreferencesUtils;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointConstantPath;
import cn.walmart.app.wemutil.buriedpoint.BuriedPointUtil;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.wemwidget.NoScrollLayoutManager;
import cn.walmart.app.wemwidget.Round8ImageView;
import cn.walmart.app.wemwidget.StateButton;
import cn.walmart.app.wemwidget.adapter.BaseRVAdapter;
import cn.walmart.app.wemwidget.adapter.holder.BaseViewHolder;
import io.reactivex.Observable;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.functions.Function;
import io.reactivex.schedulers.Schedulers;
import pub.devrel.easypermissions.EasyPermissions;
import razerdp.basepopup.QuickPopupBuilder;
import razerdp.basepopup.QuickPopupConfig;
import razerdp.util.SimpleAnimationUtils;
import timber.log.Timber;
/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ToEvaluateShopFragment#newInstance} factory method to
 * create an instance of this fragment.
 */

/**
 * 评价
 */
public class ToEvaluateShopFragment extends BaseFragment implements EasyPermissions.PermissionCallbacks {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;
    @BindView(R.id.recyclerEvaluate)
    RecyclerView recyclerEvaluate;
    @BindView(R.id.ll_PJView)
    LinearLayout ll_PJView;
    @BindView(R.id.shop_QSscore)
    GoodsCommentAddScoreView shop_QSscore;
    @BindView(R.id.logistics_SJscore)
    GoodsCommentAddScoreView logistics_SJscore;
    @BindView(R.id.tv_QSMYD)
    TextView tv_QSMYD;
    @BindView(R.id.tv_SJMYD)
    TextView tv_SJMYD;
    @BindView(R.id.tv_NMPingJ)
    TextView tv_NMPingJ;
    @BindView(R.id.reccy_QSMYDView)
    RecyclerView reccy_QSMYDView;
    @BindView(R.id.reccy_SJMYDView)
    RecyclerView reccy_SJMYDView;
    @BindView(R.id.ll_serviceView)
    LinearLayout ll_serviceView;
    @BindView(R.id.ll_serviceViewAll)
    LinearLayout ll_serviceViewAll;
    @BindView(R.id.ll_pjguize)
    LinearLayout ll_pjguize;
    private static final int REQUEST_CODE_TAKE_PHOTO = 1;
    private static final int REQUEST_CODE_CHOICE_PHOTO = 2;
    Uri photoUri;
    private BaseRVAdapter baseRVAdapterAll;
    private String logisticsRate="";//物流评分
    private String serviceRate="";//服务评分
    private String riderCode;//骑手满意度标签字典code
    private String merchantCode;//商家满意度满意度标签字典code
    private BaseRVAdapter baseRVAdapterQS;
    private BaseRVAdapter baseRVAdapterSJ;
    private int heightInPxLayout;
    @BindView(R.id.btn_yijianHP)
    StateButton btn_yijianHP;
    @BindView(R.id.llAllLayoutView)
    LinearLayout llAllLayoutView;
    @BindView(R.id.scrollview)
    NestedScrollView scrollview;
    @BindView(R.id.tv_commentGZ)
    TextView tv_commentGZ;
    private int imageSelPosinfather;
    private int imageSelPosinson;
    EditText editTextInput;


    public static ToEvaluateShopFragment newInstance(String param1, String param2,String referPath,String referPageName) {
        ToEvaluateShopFragment fragment = new ToEvaluateShopFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        args.putString("referPath", referPath);
        args.putString("referPageName", referPageName);
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();

        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f5f5f5)
                .init();
    }
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_to_evaluate_shop;
    }
    public void onLazyInitView(@Nullable Bundle savedInstanceState){
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
        initView();
        hideParentSoftKeyborad();
        bumpProtocolPage(1007);
    }
//    private List<LocalMedia> selectList = new ArrayList<>();

    private void initView() {
//        selectList.clear();
//        selectList.add(new LocalMedia());

        shop_QSscore.setScoreHandler(new GoodsCommentAddScoreView.GoodsCommentAddScoreHandler() {
            @Override
            public void onScoreChange(int score) {
                logisticsRate=score+"";
                tv_QSMYD.setVisibility(View.VISIBLE);
                switch (score){
                    case 1:
                        tv_QSMYD.setText("非常差");
                        break;
                    case 2:
                        tv_QSMYD.setText("很差");
                        break;
                    case 3:
                        tv_QSMYD.setText("一般");
                        break;
                    case 4:
                        tv_QSMYD.setText("很好");
                        break;
                    case 5:
                        tv_QSMYD.setText("非常满意");
                        break;
                }
                for (int i=0;i<satisfactionDataBeanListQS.size();i++){
                    satisfactionDataBeanListQS.get(i).setSelect(false);
                }
                baseRVAdapterQS.notifyDataSetChanged();

                if(score>0){
                    reccy_QSMYDView.setVisibility(View.VISIBLE);
                }else {
                    reccy_QSMYDView.setVisibility(View.GONE);
                }

            }
        });
        logistics_SJscore.setScoreHandler(new GoodsCommentAddScoreView.GoodsCommentAddScoreHandler() {
            @Override
            public void onScoreChange(int score) {
                serviceRate=score+"";
                tv_SJMYD.setVisibility(View.VISIBLE);
                switch (score){
                    case 1:
                        tv_SJMYD.setText("非常差");
                        break;
                    case 2:
                        tv_SJMYD.setText("很差");
                        break;
                    case 3:
                        tv_SJMYD.setText("一般");
                        break;
                    case 4:
                        tv_SJMYD.setText("很好");
                        break;
                    case 5:
                        tv_SJMYD.setText("非常满意");
                        break;
                }
                for (int i=0;i<satisfactionDataBeanListSJ.size();i++){
                    satisfactionDataBeanListSJ.get(i).setSelect(false);
                }
                baseRVAdapterSJ.notifyDataSetChanged();
                if(score>0){
                    reccy_SJMYDView.setVisibility(View.VISIBLE);
                }else {
                    reccy_SJMYDView.setVisibility(View.GONE);
                }

            }
        });
        NoScrollLayoutManager layoutManager = new NoScrollLayoutManager(getActivity());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerEvaluate.setLayoutManager(layoutManager);
//        recyclerEvaluate.setLayoutManager(new LinearLayoutManager(getActivity(),LinearLayoutManager.VERTICAL,false));

        recyclerEvaluate.setHasFixedSize(true);
        setRecyCommotView();
        reccy_QSMYDView.setLayoutManager(new FlowLayoutNewManager());
        reccy_QSMYDView.setHasFixedSize(true);
        reccy_QSMYDView.setNestedScrollingEnabled(false);
        baseRVAdapterQS=new BaseRVAdapter(getActivity(),satisfactionDataBeanListQS) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_shoppingjia_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                TextView tv_shuxing=holder.getTextView(R.id.tv_shuxing);
                if(position<=5){
                    tv_shuxing.setVisibility(View.VISIBLE);
                    tv_shuxing.setText(satisfactionDataBeanListQS.get(position).name);
                    if(satisfactionDataBeanListQS.get(position).isSelect()){
                        tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_xuanzhong_item_layout));
                        tv_shuxing.setTextColor(Color.parseColor("#0787F3"));
                    }else {
                        tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_shuxing_item));
                        tv_shuxing.setTextColor(Color.parseColor("#111314"));
                    }
                }else {
                    tv_shuxing.setVisibility(View.GONE);
                }

                tv_shuxing.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        satisfactionDataBeanListQS.get(position).setSelect(!satisfactionDataBeanListQS.get(position).isSelect());
                        notifyDataSetChanged();

                    }
                });
            }


        };
        reccy_QSMYDView.setAdapter(baseRVAdapterQS);
        reccy_SJMYDView.setLayoutManager(new FlowLayoutNewManager());
        reccy_SJMYDView.setHasFixedSize(true);
        reccy_SJMYDView.setNestedScrollingEnabled(false);
        baseRVAdapterSJ=new BaseRVAdapter(getActivity(),satisfactionDataBeanListSJ) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_shoppingjia_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                TextView tv_shuxing=holder.getTextView(R.id.tv_shuxing);
                if(position<=5){
                    tv_shuxing.setVisibility(View.VISIBLE);
                    tv_shuxing.setText(satisfactionDataBeanListSJ.get(position).name);
                    if(satisfactionDataBeanListSJ.get(position).isSelect()){
                        tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_xuanzhong_item_layout));
                        tv_shuxing.setTextColor(Color.parseColor("#0787F3"));
                    }else {
                        tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_shuxing_item));
                        tv_shuxing.setTextColor(Color.parseColor("#111314"));
                    }
                }else {
                    tv_shuxing.setVisibility(View.GONE);
                }

                tv_shuxing.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        satisfactionDataBeanListSJ.get(position).setSelect(!satisfactionDataBeanListSJ.get(position).isSelect());
                        notifyDataSetChanged();

                    }
                });
            }


        };
        reccy_SJMYDView.setAdapter(baseRVAdapterSJ);
//        setLayoutVieweHeight();
        getGoodList();
        getShopFWBiaoQian(1);
        getShopFWBiaoQian(2);
//        getSaveData();
        upStarEventPoint();
    }
    /**
     * 进入页面上报
     */
    private void upStarEventPoint(){
        if(getPreFragment()!=null){
            referPageUrl=getPreFragment().getClass().getName();
        }
        ParamExt paramExt=new ParamExt();
        paramExt.setOrder_id(mParam1);
        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        path.path= BuriedPointConstantPath.commentCreate; // 页面主路径
        path.pageName="发表评价"; // 页面名称
        path.pageId=""+mParam1; // 页面ID
        path.referPageUrl=""+referPageUrl; // 前向页面路径
        path.referPath=""+referPath; // 前向页面主路径
        path.referPageName=""+referPageName; // 前向页面名称
        path.referPageId=""+referPageId; // 前向页面ID
        Log.d("===进入上报传参==","=="+new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageViewPoint(true,path,paramExt);
    }
    @Override
    public void onStop() {
        super.onStop();
        upEndEventPoint();
    }
    /**
     * 页面离开上报
     */
    private long starTime=System.currentTimeMillis();
    private void upEndEventPoint(){
        ParamExt paramExt=new ParamExt();
        paramExt.setOrder_id(mParam1);
        Path path=new Path();
        path.pageUrl=getClass().getName(); // 页面路径
        path.path= BuriedPointConstantPath.commentCreate; // 页面主路径
        path.pageName="发表评价"; // 页面名称
        path.pageId=mParam1; // 页面ID
        path.referPageUrl=""+referPageUrl; // 前向页面路径
        path.referPath=""+referPath; // 前向页面主路径
        path.referPageName=""+referPageName; // 前向页面名称
        path.referPageId=""+referPageId; // 前向页面ID
        Log.d("===离开上报传参==","=="+new Gson().toJson(path));
        BuriedPointUtil.getInstance().addPageLeavePoint(path,paramExt);
    }
    protected void hideParentSoftKeyborad(){
        //点空白处隐藏软键盘
        scrollview.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        KeyboardUtils.hideSoftKeyboard(getActivity());
                        break;
                    case MotionEvent.ACTION_MOVE:
                        KeyboardUtils.hideSoftKeyboard(getActivity());
                        break;
                }
                return false;
            }
        });
    }
    private void setLayoutVieweHeight(){
        int heightInPxTop = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, ll_PJView.getHeight(), getResources().getDisplayMetrics());
        int heightInPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, ll_serviceView.getHeight(), getResources().getDisplayMetrics());
        int heightInPx2 = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, ll_pjguize.getHeight(), getResources().getDisplayMetrics());

        ll_serviceViewAll.getLayoutParams().height = heightInPx+heightInPx2;
        ll_serviceViewAll.requestLayout();
        llAllLayoutView.getLayoutParams().height=heightInPxTop+heightInPx+heightInPx2;
        llAllLayoutView.requestLayout();

    }
    private BaseRVAdapter  baseRVAdapterImage;
    private int Phootoposition;
    private void setRecyCommotView(){
        baseRVAdapterAll= new BaseRVAdapter(getActivity(),orderlist) {
            private final Map<Integer,String> etDataMap = new HashMap<>();
            private String getEtData(int position){
                return etDataMap.get(position);
            }
            private void setEtData(int position,String content){
                etDataMap.put(position,content);
            }
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_shoppinglist_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                ImageView iv_picture=holder.getImageView(R.id.iv_picture);
                ImageView iv_pingjiaCP=holder.getImageView(R.id.iv_pingjiaCP);
                ImageView iv_pingjiaHP=holder.getImageView(R.id.iv_pingjiaHP);
                RecyclerView recy_PJBQView=holder.getView(R.id.recy_PJBQView);
                LinearLayout ll_pingjiaView=holder.getView(R.id.ll_pingjiaView);
                TextView tv_ShopName=holder.getView(R.id.tv_ShopName);
                tv_ShopName.setText(orderlist.get(position).getProductCname());

                if(detailInfo!=null&&detailInfo.getOrderSource()==19){
                    iv_picture.setImageResource(R.mipmap.shengqianka_image);
                }else {
                    Glide.with(mContext)
                            .load(orderlist.get(position).getProductPicPath())
                            .apply(GlideUtils.circleCrop(8))
                            .into(iv_picture);
                }
                EditText et_pingjia=holder.getView(R.id.et_pingjia);

                if(!TextUtils.isEmpty(orderlist.get(position).getContentPJ())){
                    et_pingjia.setText(orderlist.get(position).getContentPJ());
                }
                String etData = getEtData(position);
                if(!TextUtils.isEmpty(etData)){
                    orderlist.get(position).setContentPJ(etData);
                    et_pingjia.setTag(etData);
                    et_pingjia.setText(etData);
                }


                if(position==0){
                    editTextInput=et_pingjia;
                    InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.showSoftInput(editTextInput, InputMethodManager.SHOW_IMPLICIT);
                    editTextInput.setFocusable(true);
                    editTextInput.requestFocus();
                    imm.showSoftInput(editTextInput,0);
                }

                TextView tv_wordText=holder.getTextView(R.id.tv_wordText);
                et_pingjia.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                    }
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                    }
                    @Override
                    public void afterTextChanged(Editable s) {
                        String content=s.toString().trim();
                        if (s.length()>=200){
                            showToast("评价字数超出范围");
                        }
                        if(content.length()>0){
                            if(s.length()>200){
                                String content2=et_pingjia.getText().toString();
                                String sss=content2.substring(0,200);
                                et_pingjia.setTag(sss);
                                setEtData(position,sss);
                                et_pingjia.setText(sss);
                                orderlist.get(position).setContentPJ(sss);
                                tv_wordText.setText(sss.length()+"/200");

                                return;
                            }
                        }
                        tv_wordText.setText(content.length()+"/200");
                        orderlist.get(position).setContentPJ(s.toString());
                        if(!TextUtils.isEmpty(content)){
                            et_pingjia.setTag(content);
                            setEtData(position,content);
                        }

                    }
                });
                //拦截事件滑动，输入框内容可上下滑动
                et_pingjia.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent motionEvent) {
                        v.getParent().requestDisallowInterceptTouchEvent(true);
                        switch (motionEvent.getAction() & MotionEvent.ACTION_MASK) {
                            case MotionEvent.ACTION_MOVE:
                                et_pingjia.setFocusable(false);
                                break;
                            case MotionEvent.ACTION_UP:
                                et_pingjia.setFocusable(true);
                                et_pingjia.setFocusableInTouchMode(true);
                                v.getParent().requestDisallowInterceptTouchEvent(false);
                                break;
                        }
                        return false;
                    }
                });
//                recy_PJBQView.setLayoutManager(new GridLayoutManager(getActivity(),4,LinearLayoutManager.VERTICAL,false));
//                recy_PJBQView.setHasFixedSize(true);
                getShopBiaoQian(position,orderlist.get(position).getTypePJ(),recy_PJBQView);
                RecyclerView recy_imageView=holder.getView(R.id.recy_imageView);
                recy_imageView.setLayoutManager(new GridLayoutManager(getActivity(),4,LinearLayoutManager.VERTICAL,false));
                if(orderlist.get(position).getSelectList()==null){
                    List<LocalMedia> localMedia=new ArrayList<>();
                    localMedia.add(new LocalMedia());
                    orderlist.get(position).setSelectList(localMedia);
                }
                baseRVAdapterImage= new BaseRVAdapter(getActivity(),orderlist.get(position).getSelectList()) {
                    @Override
                    public int getLayoutId(int viewType) {
                        return R.layout.recy_image_updata_layout;
                    }

                    @Override
                    public void onBind(BaseViewHolder holder, int position3) {
                        Round8ImageView iv_imageshow=holder.getView(R.id.iv_imageshow);
                        TextView tv_Addimage=holder.getTextView(R.id.tv_Addimage);
                        ImageView iv_remove=holder.getImageView(R.id.iv_remove);
                        RelativeLayout rl_ImageView=holder.getView(R.id.rl_ImageView);
                        if(position3==orderlist.get(position).getSelectList().size()-1){
                            if(position3>0){
                                tv_Addimage.setText(orderlist.get(position).getSelectList().size()-1+"/6");
                            }else {
                                tv_Addimage.setText("上传图片");
                            }

                            iv_remove.setVisibility(View.GONE);
                            tv_Addimage.setVisibility(View.VISIBLE);
                            iv_imageshow.setVisibility(View.GONE);

                        }else {
                            iv_imageshow.setVisibility(View.VISIBLE);
                            iv_remove.setVisibility(View.VISIBLE);

                            Transformation<Bitmap> transformation = new RoundedCorners(SizeUtils.dp2px(8));
                            Glide.with(holder.itemView.getContext()).load(orderlist.get(position).getSelectList().get(position3).getPath() + getImageUrl() + ScreenUtils.dp2px(74))
                                    .apply(new RequestOptions()
                                            .transform(transformation)
                                            .placeholder(R.drawable.wem_image_product_placeholder))
                                    .into(iv_imageshow);
                            tv_Addimage.setVisibility(View.GONE);
                        }

                        if(position3==6){
                            rl_ImageView.setVisibility(View.GONE);
                        }else {
                            rl_ImageView.setVisibility(View.VISIBLE);

                        }
                        iv_imageshow.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                List<String> imageList=new ArrayList<>();
                                imageList.clear();
                                for (int i = 0; i < orderlist.get(position).getSelectList().size()-1; i++) {
                                    imageList.add(orderlist.get(position).getSelectList().get(i).getPath());
                                }
                                PhotoViewer.INSTANCE
                                        //设置图片数据
                                        .setData((ArrayList<String>)  imageList)
                                        //设置当前位置
                                        .setCurrentPage(position3)
                                        .setIndicatorType("INDICATOR_TYPE_TEXT")
                                        //设置图片控件容器
                                        //他需要容器的目的是
                                        //显示缩放动画
                                        .setImgContainer(recy_imageView)
                                        //设置图片加载回调
                                        .setShowImageViewInterface((imageView, url) -> {
                                            Glide.with(getActivity())
                                                    .load(url)
                                                    .into(imageView);
                                        })
                                        //启动界面
                                        .start(ToEvaluateShopFragment.this);
                            }
                        });
                        iv_remove.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                orderlist.get(position).getSelectList().remove(position3);
                                notifyDataSetChanged();
                            }
                        });
                        tv_Addimage.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                imageSelPosinfather=position;
                                imageSelPosinson=position3;
                                if(position3<6){
//                                    addImage();
                                    Phootoposition=position;

                                    Log.d("===report=1=","report=="+checkStoragePermission(getActivity()));
//                                    final SnackbarOnDeniedPermissionListener snackbarOnDeniedPermissionListener = SnackbarOnDeniedPermissionListener.Builder
//                                            .with(getView(), "权限被拒绝，请授权后使用")
//                                            .withOpenSettingsButton(R.string.str_opening)
//                                            .build();
//                                    Dexter.withActivity(getActivity())
//                                            .withPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
//                                            .withListener(new CompositePermissionListener(new BasePermissionListener() {
//                                                @Override
//                                                public void onPermissionGranted(PermissionGrantedResponse response) {
//                                                    super.onPermissionGranted(response);
//                                                    Matisse.from(getActivity())
//                                                            .choose(MimeType.ofImage(), false)
//                                                            .countable(true)
//                                                            .capture(true)//相机是否使用
//                                                            .theme(R.style.Matisse_Dracula)
//                                                            .captureStrategy(new CaptureStrategy(true, "cn.walmart.app.fileprovider", "test"))
//                                                            .maxSelectable(7- orderlist.get(position).getSelectList().size())
//                                                            .restrictOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
//                                                            .thumbnailScale(0.85f)
//                                                            .imageEngine(new NewGlideEngine())
//                                                            .showSingleMediaType(true)
//                                                            .originalEnable(true)
//                                                            .maxOriginalSize(1)
//                                                            .autoHideToolbarOnSingleTap(true)
//                                                            .forResult(Constant.CHOOSE_REQUEST);
//
//                                                }
//                                            }, snackbarOnDeniedPermissionListener))
//                                            .check();
                                    if ( checkStoragePermission(getActivity())) {
                                        Matisse.from(getActivity())
                                                .choose(MimeType.ofImage(), false)
                                                .countable(true)
                                                .capture(true)//相机是否使用
                                                .theme(R.style.Matisse_Dracula)
                                                .captureStrategy(new CaptureStrategy(true, "cn.walmart.app.fileprovider", "test"))
                                                .maxSelectable(7- orderlist.get(position).getSelectList().size())
                                                .restrictOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
                                                .thumbnailScale(0.85f)
                                                .imageEngine(new NewGlideEngine())
                                                .showSingleMediaType(true)
                                                .originalEnable(true)
                                                .maxOriginalSize(1)
                                                .autoHideToolbarOnSingleTap(true)
                                                .forResult(Constant.CHOOSE_REQUEST);
                                    }else {
                                        PermissionsUtils.getInstance(ToEvaluateShopFragment.this, new PermissionsUtils.OnPermissionListener() {
                                            @Override
                                            public void isResult(boolean isSuccess) {
                                                Log.d("===权限==","=="+isSuccess);
                                                if (isSuccess){
                                                    Dexter.withActivity(getActivity())
                                                            .withPermissions(
                                                                    Manifest.permission.CAMERA,
                                                                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                                                                    Manifest.permission.READ_MEDIA_IMAGES,
                                                                    Manifest.permission.READ_EXTERNAL_STORAGE)
                                                            .withListener(new BaseMultiplePermissionsListener() {
                                                                @Override
                                                                public void onPermissionsChecked(MultiplePermissionsReport report) {
                                                                    super.onPermissionsChecked(report);
                                                                    Log.d("===report=1=","report=="+report.areAllPermissionsGranted());
//                                                    if (report.areAllPermissionsGranted()) {
                                                                    Matisse.from(getActivity())
                                                                            .choose(MimeType.ofImage(), false)
                                                                            .countable(true)
                                                                            .capture(true)//相机是否使用
                                                                            .theme(R.style.Matisse_Dracula)
                                                                            .captureStrategy(new CaptureStrategy(true, "cn.walmart.app.fileprovider", "test"))
                                                                            .maxSelectable(7- orderlist.get(Phootoposition).getSelectList().size())
                                                                            .restrictOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
                                                                            .thumbnailScale(0.85f)
                                                                            .imageEngine(new NewGlideEngine())
                                                                            .showSingleMediaType(true)
                                                                            .originalEnable(true)
                                                                            .maxOriginalSize(1)
                                                                            .autoHideToolbarOnSingleTap(true)
                                                                            .forResult(Constant.CHOOSE_REQUEST);
//
//                                                    }
                                                                }
                                                            })
                                                            .check();
                                                }
                                            }
                                        }).showPermissionDialog(PERMISSION_CAMERA);
                                    }


                                }else {
                                    showToast("最多选择6张图片");
                                }

                            }
                        });

                    }

                };
                recy_imageView.setAdapter(baseRVAdapterImage);
                if(!TextUtils.isEmpty(orderlist.get(position).getTypePJ())){
                    if(orderlist.get(position).getTypePJ().equals("0")){
                        iv_pingjiaHP.setImageResource(R.mipmap.pingjia_haoping_icons);
                        iv_pingjiaCP.setImageResource(R.mipmap.chaping_icons);
                    }else if(orderlist.get(position).getTypePJ().equals("1")){
                        iv_pingjiaCP.setImageResource(R.mipmap.pingjia_chaping_icons);
                        iv_pingjiaHP.setImageResource(R.mipmap.haoping_icons);
                    }
                    ll_pingjiaView.setVisibility(View.VISIBLE);
                }else {
                    ll_pingjiaView.setVisibility(View.GONE);
                }

                if(orderlist.get(position).getTypePJ()!=null&&orderlist.get(position).getTypePJ().equals("1")){
                    et_pingjia.setHint("我哪里做的不好，你一定要告诉我！");
                }else {
                    et_pingjia.setHint("尽情夸奖我吧！");
                }

                iv_pingjiaCP.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        orderlist.get(position).setTypePJ("1");
                        et_pingjia.setText("");
//                        et_pingjia.setHint("我哪里做的不好，你一定要告诉我！");
                        if(orderlist.get(position).getEvaluateTagNamesDTOList()!=null){
                            orderlist.get(position).getEvaluateTagNamesDTOList().clear();
                        }
                        KeyboardUtils.showSoftInput(et_pingjia);
                        getShopBiaoQian(position,"1",recy_PJBQView);
                        notifyItemChanged(position);
                    }
                });
                iv_pingjiaHP.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        orderlist.get(position).setTypePJ("0");
                        et_pingjia.setText("");
                        KeyboardUtils.showSoftInput(et_pingjia);
                        if(orderlist.get(position).getEvaluateTagNamesDTOList()!=null){
                            orderlist.get(position).getEvaluateTagNamesDTOList().clear();
                        }
                        getShopBiaoQian(position ,"0",recy_PJBQView);
                        notifyItemChanged(position);


                    }
                });

            }

        };
        recyclerEvaluate.setAdapter(baseRVAdapterAll);

    }


    /**
     * 动态权限申请
     */
    public void getPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.CAPTURE_AUDIO_OUTPUT) &&
//                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.CAMERA) &&
                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.READ_PHONE_STATE) &&
                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.READ_MEDIA_AUDIO) &&
                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.READ_MEDIA_IMAGES) &&
                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.READ_MEDIA_VIDEO) &&
                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.WRITE_CALENDAR) &&
                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.SYSTEM_ALERT_WINDOW)

            ) {
            } else {
                PermissionChecker.requestPermissions(getActivity(), new String[]{
                        Manifest.permission.CAPTURE_AUDIO_OUTPUT,
//                        Manifest.permission.CAMERA,
                        Manifest.permission.READ_PHONE_STATE,
                        Manifest.permission.READ_MEDIA_AUDIO,
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.READ_MEDIA_VIDEO,
                        Manifest.permission.WRITE_CALENDAR,
                        Manifest.permission.SYSTEM_ALERT_WINDOW}, 1);

            }
        } else {
            if (PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.CAPTURE_AUDIO_OUTPUT) &&
//                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.CAMERA) &&
                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.READ_PHONE_STATE) &&
                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) &&
                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.READ_EXTERNAL_STORAGE) &&
                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.WRITE_CALENDAR) &&
                    PermissionChecker.checkSelfPermission(getActivity(), Manifest.permission.SYSTEM_ALERT_WINDOW)

            ) {
            } else {
                PermissionChecker.requestPermissions(getActivity(), new String[]{
                        Manifest.permission.CAPTURE_AUDIO_OUTPUT,
//                        Manifest.permission.CAMERA,
                        Manifest.permission.READ_PHONE_STATE,
                        Manifest.permission.WRITE_CALENDAR,
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.SYSTEM_ALERT_WINDOW}, 1);

            }
        }

    }
    public boolean locationEnable() {
        return EasyPermissions.hasPermissions(getContext(), CarmPermissions());
    }


    private final List<OrderListBean.Items> orderlist=new ArrayList<>();
    private OrderListBean.Data detailInfo;

    private void getGoodList() {
        Map<String, Object> options = new HashMap<>();
//        options.put("flag", "fdpimcsr");
//        options.put("orderCode", orderCode);
//        options.put("platformId", 3);
        options.put("flag", "fdpimcsro");
        options.put("orderCode", mParam1);
        options.put("platformId", 3);
//        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getOrderDetails(options)
                .map(new ResultCodeTransformFunction<>())
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    detailInfo=result;
                    orderlist.clear();
                    for (int i=0;i<result.getOrders().size();i++){
                        List<OrderListBean.Items> items =result.getOrders().get(i).getItems();
//                        Log.d("===数量==","=="+items.get(i).getReturnSuccessItemNum()+"=="+items.get(i).getReturnIngItemNum());
//                        for (int ii=0;ii<items.size();ii++){
//                            //筛选 已售后 或者 售后中 的商品 不能评价
//                            if(items.get(ii).getReturnSuccessItemNum()<=0&&items.get(ii).getReturnIngItemNum()<=0){
//                                List<LocalMedia> selectimage = new ArrayList<>();
//                                selectimage.add(new LocalMedia());
//                                items.get(i).setSelectList(selectimage);
//                                items.get(i).setContentPJ("");
//                                orderlist.add(items.get(ii));
//                            }
//
//                        }
                        orderlist.addAll(items);

                    }
                    baseRVAdapterAll.notifyDataSetChanged();
//                    heightInPxLayout=(int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, ll_PJView.getHeight(), getResources().getDisplayMetrics());

                }, throwable -> {
                    hideLoading();
                    ToastUtil.alert(getContext(), "系统异常！");
                    Timber.e(throwable, throwable.getMessage());
                });
    }
    private void OnBackDialog(){
        new PromptNewPopup(getContext())
                .setTitle("真的要离开吗？大家很需要您的体验分享")
                .setLeftText("退出评价")
                .setRightText("继续填写")
                .withLeftClick(v->{
                    String evaluate=new Gson().toJson(orderlist);
                    Log.d("===evaluate==","=="+evaluate);
                    SharedPreferencesUtils.saveString(getActivity(),mParam1,evaluate);
                    String evaluateQS=new Gson().toJson(satisfactionDataBeanListQS);
                    Log.d("===evaluate==","=QS="+evaluate);
                    SharedPreferencesUtils.saveString(getActivity(),mParam1+"QS",evaluateQS);
                    String evaluateSJ=new Gson().toJson(satisfactionDataBeanListSJ);
                    Log.d("===evaluate==","=QS="+evaluateSJ);
                    SharedPreferencesUtils.saveString(getActivity(),mParam1+"SJ",evaluateSJ);
                    pop();
                })

                .withRightClick(v -> {

                })
                .setOutSideDismiss(false)
                .showPopupWindow();
    }
    /**
     *          if(tv_NMPingJ.isSelected()){
     *             storeCommentDTO.isHideUserName=0;
     *         }else {
     *             storeCommentDTO.isHideUserName=1;
     *         }
     *         storeCommentDTO.logisticsRate=logisticsRate;
     *         storeCommentDTO.serviceRate=serviceRate;
     *         detailInfo.getOrderSource()
     * 数据已经保存，剩余骑手 商家 星级 是否匿名  是否是省钱卡订单 字段没保存
     */

    private void getSaveData(){
        String  evaluateData=SharedPreferencesUtils.getString(getActivity(),mParam1,"");
        Log.d("===evaluateData==","=="+evaluateData);
        if(!TextUtils.isEmpty(evaluateData)){
            Type listType = new TypeToken<List<OrderListBean.Items>>() {}.getType();
            List<OrderListBean.Items> itemsList = new Gson().fromJson(evaluateData, listType);
            orderlist.clear();
            orderlist.addAll(itemsList);
            baseRVAdapterAll.notifyDataSetChanged();
            Log.d("===evaluate==","=Data="+itemsList.size());
        }else {
            getGoodList();
        }

        String  evaluateQS=SharedPreferencesUtils.getString(getActivity(),mParam1+"QS","");
        if(!TextUtils.isEmpty(evaluateQS)){
            Type BeanListQS = new TypeToken<List<SATISFACTIONDataBean>>() {}.getType();
            List<SATISFACTIONDataBean> itemsListQS = new Gson().fromJson(evaluateQS, BeanListQS);
            satisfactionDataBeanListQS.clear();
            satisfactionDataBeanListQS.addAll(itemsListQS);
            Log.d("===evaluate==","=Data=QS="+satisfactionDataBeanListQS.size());
            baseRVAdapterSJ.notifyDataSetChanged();
            reccy_SJMYDView.setVisibility(View.VISIBLE);
        }else {
            getShopFWBiaoQian(1);
        }
        String  evaluateSJ=SharedPreferencesUtils.getString(getActivity(),mParam1+"SJ","");
        if(!TextUtils.isEmpty(evaluateSJ)){
            Type BeanListSJ = new TypeToken<List<SATISFACTIONDataBean>>() {}.getType();
            List<SATISFACTIONDataBean> itemsListSJ = new Gson().fromJson(evaluateSJ, BeanListSJ);
            satisfactionDataBeanListSJ.clear();
            satisfactionDataBeanListSJ.addAll(itemsListSJ);
            Log.d("===evaluate==","=Data=SJ="+satisfactionDataBeanListQS.size());
            baseRVAdapterQS.notifyDataSetChanged();
            reccy_QSMYDView.setVisibility(View.VISIBLE);
        }else {
            getShopFWBiaoQian(2);
        }

    }
    private EntryTerm entryTerm;
    private void bumpProtocolPage(int protocolId) {
        showLoading();
        Disposable subscribe = fetchProtocol(protocolId)
                .subscribe(
                        result -> {
                            hideLoading();
                            if (result == null || result.isEmpty()) {
                                showToast("获取评价规则失败");
                                return;
                            }
                            entryTerm=result.get(0);
                             Log.d("====规则==","=="+result.get(0).getContent());

                            tv_commentGZ.setText(Html.fromHtml(result.get(0).getContent().replace("&nbsp;","")));

                        }, throwable -> {
                            Timber.e(throwable);
                            showToast(throwable.getMessage());
                            hideLoading();
                        }
                );
    }

    private Observable<List<EntryTerm>> fetchProtocol(int protocolId) {
        return RetrofitClient.getInstance().getNewApiService()
                .getEntryTermsList(1, 1, new int[]{protocolId})
                .map(new ResultCodeTransformFunction<>())
                .timeout(5, TimeUnit.SECONDS)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread());
    }
    private int ScrollService;
    private boolean isOneHP=false;
    @OnClick({R.id.iv_goback,R.id.tv_NMPingJ,R.id.commit_btn,R.id.btn_yijianHP,R.id.ll_pingjiaGZ})
    public void OnEvenView(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:

                OnBackDialog();
                break;
            case R.id.btn_yijianHP:
//                shop_QSscore.setScore(5);
//                logistics_SJscore.setScore(5);
//                logisticsRate=5+"";
//                serviceRate=5+"";
                isOneHP=true;
                for (int i=0;i<orderlist.size();i++){
                    orderlist.get(i).setTypePJ("0");
                    if(!TextUtils.isEmpty(orderlist.get(i).getContentPJ())){
                        orderlist.get(i).setContentPJ(orderlist.get(i).getContentPJ());
                    }else {
                        orderlist.get(i).setContentPJ("");

                    }

                    if(orderlist.get(i).getEvaluateTagNamesDTOList()!=null){
                        orderlist.get(i).getEvaluateTagNamesDTOList().clear();
                    }
                }
                KeyboardUtils.showSoftInput(editTextInput);
                baseRVAdapterAll.notifyDataSetChanged();
//                tv_QSMYD.setVisibility(View.VISIBLE);
//                tv_SJMYD.setVisibility(View.VISIBLE);
//                reccy_QSMYDView.setVisibility(View.VISIBLE);
//                reccy_SJMYDView.setVisibility(View.VISIBLE);
                break;
            case R.id.tv_NMPingJ:
                tv_NMPingJ.setSelected(!tv_NMPingJ.isSelected());
                break;
            case R.id.ll_pingjiaGZ:
//                showToast("评价规则后台还未配置");
                if(entryTerm==null){
                    showToast("暂无评价规则");
                    return;
                }
                Intent intent = new Intent(getActivity(), ProtocolDetailActivity.class);
                intent.putExtra("detail", entryTerm);
                startActivity(intent);
                break;
            case R.id.commit_btn:
                for (int i=0;i<orderlist.size();i++){
                    if(TextUtils.isEmpty(orderlist.get(i).getTypePJ())){
                        showToast("请选择评价的商品");
                        return;
                    }
                }
                if(TextUtils.isEmpty(logisticsRate)){
                    showToast("请完成骑手服务评价");

                    int[] location = new int[2];
                    shop_QSscore.getLocationOnScreen(location);
                    int offset = location[1] - scrollview.getScrollY();
                    if(ScrollService>0){
                        scrollview.smoothScrollTo(0, ScrollService);
                    }
                    if (offset < 0) {
                        return;
                    }
                    ScrollService=offset;
                    scrollview.smoothScrollTo(0, offset);

                    return;
                }
                int QiShouBQ=0;
                for (int i=0;i<satisfactionDataBeanListQS.size();i++){
                    if(satisfactionDataBeanListQS.get(i).isSelect()){
                        QiShouBQ++;
                    }
                }
                if(QiShouBQ==0){
                    showToast("请选择骑手服务标签");

                    return;
                }
                if(TextUtils.isEmpty(serviceRate)){
                    showToast("请完成商家服务评价");
                    int[] location = new int[2];
                    logistics_SJscore.getLocationOnScreen(location);
                    int offset = location[1] - scrollview.getScrollY();
                    if (offset < 0) {
                        offset=0;
                    }
                    scrollview.smoothScrollTo(0, offset);
                    return;
                }
                int SJBQ=0;
                for (int i=0;i<satisfactionDataBeanListSJ.size();i++){
                    if(satisfactionDataBeanListSJ.get(i).isSelect()){
                        SJBQ++;
                    }
                }
                if(SJBQ==0){
                    showToast("请选择商家服务标签");
                    return;
                }

                commitPG();
                break;
        }
    }

    private void commitPG(){
        CommentNewAddBean commentNewAddBean=new CommentNewAddBean();
        commentNewAddBean.orderCode=mParam1;
        commentNewAddBean.platformId=0;
        commentNewAddBean.storeId=mParam2;
        CommentNewAddBean.StoreCommentDTO storeCommentDTO=new CommentNewAddBean.StoreCommentDTO();
        if(tv_NMPingJ.isSelected()){
            storeCommentDTO.isHideUserName=0;
        }else {
            storeCommentDTO.isHideUserName=1;
        }
        storeCommentDTO.logisticsRate=logisticsRate;
        storeCommentDTO.serviceRate=serviceRate;
        riderCode="";
        for (int i=0;i<satisfactionDataBeanListQS.size();i++){
            if(satisfactionDataBeanListQS.get(i).isSelect()){
                if(TextUtils.isEmpty(riderCode)){
                    riderCode=satisfactionDataBeanListQS.get(i).code;
                }else {
                    riderCode +=","+satisfactionDataBeanListQS.get(i).code;
                }
            }
        }
        storeCommentDTO.riderCode=riderCode;
        commentNewAddBean.storeComment=storeCommentDTO;
        merchantCode="";
        for (int i=0;i<satisfactionDataBeanListSJ.size();i++){
            if(satisfactionDataBeanListSJ.get(i).isSelect()){
                if(TextUtils.isEmpty(merchantCode)){
                    merchantCode=satisfactionDataBeanListSJ.get(i).code;
                }else {
                    merchantCode +=","+satisfactionDataBeanListSJ.get(i).code;
                }
            }
        }
        storeCommentDTO.merchantCode=merchantCode;
        List<CommentNewAddBean.UserMPCommentListDTO> userMPCommentListDTOS=new ArrayList<>();
        for (int i=0;i<orderlist.size();i++){
            CommentNewAddBean.UserMPCommentListDTO userMPCommentListDTO=new CommentNewAddBean.UserMPCommentListDTO();
            if(!TextUtils.isEmpty(orderlist.get(i).getContentPJ())){
                userMPCommentListDTO.content= orderlist.get(i).getContentPJ();
            }else {
                if(orderlist.get(i).getTypePJ().equals("0")){
                    userMPCommentListDTO.content="用户默认五星好评";
                }else {
                    userMPCommentListDTO.content="用户默认五星差评";
                }
            }
            if(tv_NMPingJ.isSelected()){
                userMPCommentListDTO.isHideUserName=0;
            }else {
                userMPCommentListDTO.isHideUserName=1;
            }

            userMPCommentListDTO.areaCode= LocationManager.getInstance().getAreaCode();
            userMPCommentListDTO.areaName=LocationManager.getInstance().getAreaName();
            userMPCommentListDTO.cityCode= ShareInfo.getInstance().getCityCode();
            userMPCommentListDTO.cityName=LocationManager.getInstance().getCity();
            userMPCommentListDTO.provinceCode= ShareInfo.getInstance().getProvinceCode();
            userMPCommentListDTO.provinceName= LocationManager.getInstance().getProvinceName();
            userMPCommentListDTO.mainMpId=orderlist.get(i).getStoreMpId();
            userMPCommentListDTO.soItemId=orderlist.get(i).getSoItemId();
            userMPCommentListDTO.type=orderlist.get(i).getTypePJ();
            userMPCommentListDTO.mainOrderCode=mParam1;


            List<CommentNewAddBean.UserMPCommentListDTO.MpcPicListDTO> mpcPicListDTOS=new ArrayList<>();
            if(orderlist.get(i).getSelectList()!=null){
                for (int img=0;img<orderlist.get(i).getSelectList().size();img++){
                    if(!TextUtils.isEmpty(orderlist.get(i).getSelectList().get(img).getPath())){
                        CommentNewAddBean.UserMPCommentListDTO.MpcPicListDTO mpcPicListDTO=new CommentNewAddBean.UserMPCommentListDTO.MpcPicListDTO();
                        mpcPicListDTO.type=orderlist.get(i).getSelectList().get(img).getType();
                        mpcPicListDTO.url=orderlist.get(i).getSelectList().get(img).getPath();
                        mpcPicListDTOS.add(mpcPicListDTO);
                    }
                }
            }

            userMPCommentListDTO.mpcPicList=mpcPicListDTOS;
            List<CommentNewAddBean.UserMPCommentListDTO.EvaluateItemsDTO> evaluateItemsDTOS=new ArrayList<>();

            String ids = "";
            List<ShopBiaoQianDataBean.evaluateTagNamesDTO> tagList = orderlist.get(i).getEvaluateTagNamesDTOList();
            for (int ii=0;ii<tagList.size();ii++){
                ShopBiaoQianDataBean.evaluateTagNamesDTO bean = tagList.get(ii);
                String id = bean.evaluateTagId;
                if (bean.isSelect()){
                    if (ids.equals(id)){
                        for (CommentNewAddBean.UserMPCommentListDTO.EvaluateItemsDTO dto : evaluateItemsDTOS){
                            if (dto.evaluateTagId.equals(id)){
                                List<String> nameList = dto.chooseTags;
                                nameList.add(bean.evaluateTagNames);
                                break;
                            }
                        }
                    }else {
                        ids = id;
                        CommentNewAddBean.UserMPCommentListDTO.EvaluateItemsDTO evaluateItemsDTO=new CommentNewAddBean.UserMPCommentListDTO.EvaluateItemsDTO();
                        ArrayList<String> nameList = new ArrayList<>();
                        evaluateItemsDTO.evaluateTagId=bean.evaluateTagId;
                        nameList.add(bean.evaluateTagNames);
                        evaluateItemsDTO.chooseTags = nameList;
                        evaluateItemsDTOS.add(evaluateItemsDTO);
                    }
                }


            }
            userMPCommentListDTO.evaluateItems=evaluateItemsDTOS;

            userMPCommentListDTOS.add(userMPCommentListDTO);
        }
        commentNewAddBean.userMPCommentList=userMPCommentListDTOS;

        Log.d("====去评价===","=="+new Gson().toJson(commentNewAddBean));
        showLoading();
        RetrofitClient.getInstance()
                .getNewApiService()
                .getcommentadd(commentNewAddBean)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    Log.d("=====result==","=="+result.getData());
                    hideLoading();
                    if (result != null && result.isSuccessful()) {
                        pop();
                        EventBus.getDefault().post(new OrderButtonEvent(true));
                        EventBus.getDefault().post(new OrderEvent(this, OrderEvent.TYPE_UPDATE_DATA, mParam1));
                        showToast("提交成功");
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void getShopBiaoQian(int position,String tagFlag,RecyclerView recyclerView){
        Map<String, Object> option = new HashMap<>();
        option.put("mpId", orderlist.get(position).getStoreMpId());
//        option.put("mpId", "2411130000009065");
        option.put("tagFlag", tagFlag);
        recyclerView.setLayoutManager(new FlowLayoutNewManager());
        RetrofitClient.getInstance()
                .getNewApiService()
                .getShopevaluateTags(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    List<ShopBiaoQianDataBean.evaluateTagNamesDTO> evaluateTagNamesDTOS=new ArrayList<>();
                    if (result != null && result.code==0) {
                        evaluateTagNamesDTOS.clear();
                        for (int i=0;i<result.data.size();i++){
                            for (int i2=0;i2<result.data.get(i).evaluateTagNames.size();i2++){
                                ShopBiaoQianDataBean.evaluateTagNamesDTO evaluateTagNamesDTO=new ShopBiaoQianDataBean.evaluateTagNamesDTO();
                                evaluateTagNamesDTO.evaluateTagId=result.data.get(i).evaluateTagId+"";
                                evaluateTagNamesDTO.evaluateTagNames= result.data.get(i).evaluateTagNames.get(i2);
                                evaluateTagNamesDTOS.add(evaluateTagNamesDTO);
                            }
                        }
                        if(orderlist.get(position).getEvaluateTagNamesDTOList()==null||orderlist.get(position).getEvaluateTagNamesDTOList().size()==0){
//                            List<ShopBiaoQianDataBean.evaluateTagNamesDTO> evaluateTagNamesDTOS1=orderlist.get(position).getEvaluateTagNamesDTOList();
                            orderlist.get(position).setEvaluateTagNamesDTOList(evaluateTagNamesDTOS);
                            if(tagFlag.equals("0")){
                                for(int i2=0;i2<orderlist.get(position).getEvaluateTagNamesDTOList().size();i2++){
                                    if(i2<=2){
                                        orderlist.get(position).getEvaluateTagNamesDTOList().get(i2).setSelect(true);
                                    }
                                }
                            }else if(tagFlag.equals("1")){
                                for(int i2=0;i2<orderlist.get(position).getEvaluateTagNamesDTOList().size();i2++){
                                    orderlist.get(position).getEvaluateTagNamesDTOList().get(i2).setSelect(false);
                                }
                            }
                        }else {
                            for(int i2=0;i2<orderlist.get(position).getEvaluateTagNamesDTOList().size();i2++){
                                orderlist.get(position).getEvaluateTagNamesDTOList().get(i2).setSelect(orderlist.get(position).getEvaluateTagNamesDTOList().get(i2).isSelect());
                            }
                        }


                        BaseRVAdapter BaseRVAdapterSP=new BaseRVAdapter(getActivity(),orderlist.get(position).getEvaluateTagNamesDTOList()) {
                            @Override
                            public int getLayoutId(int viewType) {
//                                return R.layout.recy_shoppingjia_shop_item_layout;
                                return R.layout.recy_shoppingjia_item_layout;


                            }
                            @Override
                            public void onBind(BaseViewHolder holder2, int position2) {
                                TextView tv_shuxing=holder2.getTextView(R.id.tv_shuxing);
                                tv_shuxing.setText(orderlist.get(position).getEvaluateTagNamesDTOList().get(position2).evaluateTagNames);

                                if(orderlist.get(position).getEvaluateTagNamesDTOList().get(position2).isSelect()){
                                    tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_xuanzhong_item_layout));
                                    tv_shuxing.setTextColor(Color.parseColor("#0787F3"));
                                }else {
                                    tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_shuxing_item));
                                    tv_shuxing.setTextColor(Color.parseColor("#111314"));
                                }
                                tv_shuxing.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        View currentFocusView = getActivity().getCurrentFocus();
                                        if(currentFocusView!=null){
                                            currentFocusView.clearFocus();
                                        }
                                        orderlist.get(position).getEvaluateTagNamesDTOList().get(position2).setSelect(!orderlist.get(position).getEvaluateTagNamesDTOList().get(position2).isSelect());
//                                        notifyItemChanged(position2);
                                        notifyDataSetChanged();
                                    }
                                });
                            }

                        };
                        recyclerView.setAdapter(BaseRVAdapterSP);
//                        baseRVAdapterAll.notifyDataSetChanged();

                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }
    private final List<SATISFACTIONDataBean> satisfactionDataBeanListQS=new ArrayList<>();
    private final List<SATISFACTIONDataBean> satisfactionDataBeanListSJ=new ArrayList<>();

    private void getShopFWBiaoQian(int type){
        Map<String, Object> option = new HashMap<>();
        if(type==1){
            option.put("categories", "RIDER SATISFACTION");
        }else {
            option.put("categories", "MERCHANT SATISFACTION");
        }
        option.put("pool", "social");
        RetrofitClient.getInstance()
                .getNewApiService()
                .getShoplistMultiCode(option)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribeOn(Schedulers.io())
                .subscribe(result -> {
                    hideLoading();
                    if (result != null && result.isSuccessful()) {
                        JSONObject jsonObject=new JSONObject(result.getData().toString());
                        if(type==1){
                            JSONArray jsonArray=jsonObject.optJSONArray("RIDER SATISFACTION");
                            satisfactionDataBeanListQS.clear();
                            for (int i=0;i<jsonArray.length();i++){
                                SATISFACTIONDataBean satisfactionDataBean=new SATISFACTIONDataBean();
                                JSONObject dataresult=jsonArray.getJSONObject(i);
                                satisfactionDataBean.id=dataresult.optString("id");
                                satisfactionDataBean.name=dataresult.optString("name");
                                satisfactionDataBean.code=dataresult.optString("code");
                                satisfactionDataBeanListQS.add(satisfactionDataBean);
                            }
                        }else {
                            JSONArray jsonArray=jsonObject.optJSONArray("MERCHANT SATISFACTION");
                            satisfactionDataBeanListSJ.clear();
                            for (int i=0;i<jsonArray.length();i++){
                                SATISFACTIONDataBean satisfactionDataBean=new SATISFACTIONDataBean();
                                JSONObject dataresult=jsonArray.getJSONObject(i);
                                satisfactionDataBean.id=dataresult.optString("id");
                                satisfactionDataBean.name=dataresult.optString("name");
                                satisfactionDataBean.code=dataresult.optString("code");
                                satisfactionDataBeanListSJ.add(satisfactionDataBean);
                            }
                        }
                        baseRVAdapterSJ.notifyDataSetChanged();
                        baseRVAdapterQS.notifyDataSetChanged();
                        reccy_SJMYDView.setVisibility(View.GONE);
                        reccy_QSMYDView.setVisibility(View.GONE);
                    }
                }, throwable -> {
                    hideLoading();
                    Timber.e(throwable, throwable.getMessage());
                });
    }
    private List<Uri> mCurrentSelecteduri = new ArrayList<>();//图片集合
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (data == null || data.getExtras() == null) {
            return;
        }
        if (requestCode == Constant.CHOOSE_REQUEST) {
            List<LocalMedia> localList = new ArrayList<>();
            mCurrentSelecteduri = Matisse.obtainResult(data);
            for (Uri uripath : mCurrentSelecteduri) {
                LocalMedia localMedia = new LocalMedia();
                localMedia.setUriPath(uripath);
                localMedia.setPath(uripath.getPath());
                localList.add(localMedia);
            }
            for (int img=0;img<localList.size();img++) {
                doUploadPhoto(localList.get(img).getUriPath(),img);
            }
            for (int i = 0; i < orderlist.get(imageSelPosinfather).getSelectList().size(); i++) {
                LocalMedia localMedia2 = orderlist.get(imageSelPosinfather).getSelectList().get(i);
                localList.add(localMedia2);
            }
            orderlist.get(imageSelPosinfather).getSelectList().clear();
            orderlist.get(imageSelPosinfather).getSelectList().addAll(localList);
        }

    }
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void updateRecyImage(ImageLocalMedia event) {
       if(event!=null&&event.isImageShow()){
           List<LocalMedia> localList=event.getSelectList();
           for (int img=0;img<localList.size();img++) {
               doUploadPhoto(localList.get(img).getUriPath(),img);

           }
           for (int i = 0; i < orderlist.get(imageSelPosinfather).getSelectList().size(); i++) {
               LocalMedia localMedia2 = orderlist.get(imageSelPosinfather).getSelectList().get(i);
               localList.add(localMedia2);
           }
           orderlist.get(imageSelPosinfather).getSelectList().clear();
           orderlist.get(imageSelPosinfather).getSelectList().addAll(localList);
//           baseRVAdapterImage.notifyItemChanged(imageSelPosinson);
//           baseRVAdapterAll.notifyItemChanged(imageSelPosinfather);
       }
    }
    private final List<String> mCurrentSelectedPath = new ArrayList<>();//图片集合


    @SuppressLint("CheckResult")
    private void doUploadPhoto(Uri photoUri,int imgposinon) {
        DialogUtil.showLoadingDialog(getContext());
        Observable.just(photoUri)
                .flatMap(new Function<Uri, Observable<GetUrlPicBean>>() {
                    @Override
                    public Observable<GetUrlPicBean> apply(Uri uri) throws Exception {

                        final InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
                        Bitmap bm = BitmapFactory.decodeStream(inputStream);
                        String urlType = "";
                        if(uri != null && uri.toString().contains(".")){
                            urlType = uri.toString().substring(uri.toString().lastIndexOf("."));
                        }
                        final byte[] bytes = FileUtil.bmpToByteArray(bm,urlType);
//                        final byte[] bytes = FileUtil.toByteArray(inputStream);
                        final String photoBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP);

                        String str = "data:image/png;base64," + photoBase64;
                        Timber.i("Uri: %s, Base64：%s ", uri.toString(), photoBase64);
                        HashMap<String, String> map = new HashMap<>();
                        map.put("file", str);

                        Log.v("accv", "photoBase64==" + str);
                        return RetrofitClient.getInstance().getNewApiService()
                                .putStringWithForm(map)
                                .map(new ResultCodeTransformFunction<>());
                    }
                })
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(uploadVO -> {
                    DialogUtil.dismissLoadingDialog();
//                    List<LocalMedia> localList=new ArrayList<>();
                    final String uploadVOUrl = uploadVO.getUrl();
//                    LocalMedia localMedia=new  LocalMedia();
//                    localMedia.setType("img");
//                    localMedia.setPath(uploadVOUrl);
//                    localList.add(localMedia);
//                    for (int i = 0; i < orderlist.get(imageSelPosinfather).getSelectList().size(); i++) {
//                        LocalMedia localMedia2 = orderlist.get(imageSelPosinfather).getSelectList().get(i);
//                        localMedia2.setPath(uploadVOUrl);
//                        localList.add(localMedia2);
//                    }
//                    Log.d("====img===",imgposinon+"==="+imgposinon+"=="+uploadVOUrl);
                    orderlist.get(imageSelPosinfather).getSelectList().get(imgposinon).setType("img");
                    orderlist.get(imageSelPosinfather).getSelectList().get(imgposinon).setPath(uploadVOUrl);
                    baseRVAdapterImage.notifyItemChanged(imageSelPosinson);
                    baseRVAdapterAll.notifyItemChanged(imageSelPosinfather);
                }, throwable -> {
                    DialogUtil.dismissLoadingDialog();
                    ToastUtil.alert(getContext(), throwable.getMessage());

                    Timber.e(throwable, throwable.getMessage());
                });
    }





    private void doChoicePhoto() {
        final Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_CODE_CHOICE_PHOTO);
    }

    public static boolean checkStoragePermission(Context context) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onPermissionsGranted(int requestCode, List<String> perms) {
        Log.d("===perms=1=",checkStoragePermission(getContext())+"=qq="+perms.toString());
        if(perms.toString().contains("android.permission.READ_MEDIA_IMAGES")||perms.toString().contains("android.permission.CAMERA")){
            Matisse.from(this)
                    .choose(MimeType.ofImage(), false)
                    .countable(true)
                    .capture(true)//相机是否使用
                    .theme(R.style.Matisse_Dracula)
                    .captureStrategy(new CaptureStrategy(true, "cn.walmart.app.fileprovider", "test"))
                    .maxSelectable(7- orderlist.get(Phootoposition).getSelectList().size())
                    .restrictOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
                    .thumbnailScale(0.85f)
                    .imageEngine(new NewGlideEngine())
                    .showSingleMediaType(true)
                    .originalEnable(true)
                    .maxOriginalSize(1)
                    .autoHideToolbarOnSingleTap(true)
                    .forResult(Constant.CHOOSE_REQUEST);
        }
        if (checkStoragePermission(getActivity())) {
            Log.d("===perms=2=","=qq="+perms.toString());


        } else {
            Log.d("===perms=3=","=qq="+perms.toString());

//            Dexter.withActivity(getActivity())
//                    .withPermissions(
//                            Manifest.permission.CAMERA,
//                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
//                            Manifest.permission.READ_MEDIA_IMAGES,
//                            Manifest.permission.READ_EXTERNAL_STORAGE)
//                    .withListener(new BaseMultiplePermissionsListener() {
//                        @Override
//                        public void onPermissionsChecked(MultiplePermissionsReport report) {
//                            super.onPermissionsChecked(report);
//                            Log.d("===report=1=","report=="+report.areAllPermissionsGranted());
////                            if (report.areAllPermissionsGranted()) {
//
//
////                            }
//                        }
//                    })
//                    .check();

        }
    }

    @Override
    public void onPermissionsDenied(int requestCode, List<String> perms) {
        Log.d("===perms=22=",checkStoragePermission(App.getInstance())+"==000"+perms.toString());
        if (checkStoragePermission(getContext())) {
            Log.d("===perms=22=","==xx"+perms.toString());

        } else {
            Log.d("===perms=22=","==vv=="+perms.toString());


        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        EasyPermissions.onRequestPermissionsResult(requestCode,permissions,grantResults,this);
    }
}