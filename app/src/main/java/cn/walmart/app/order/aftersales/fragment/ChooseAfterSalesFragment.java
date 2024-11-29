package cn.walmart.app.order.aftersales.fragment;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.blankj.utilcode.util.ObjectUtils;
import com.google.gson.Gson;
import com.gyf.immersionbar.ImmersionBar;

import com.luck.picture.lib.basic.PictureSelector;
import com.luck.picture.lib.config.PictureConfig;
import com.luck.picture.lib.config.PictureMimeType;
import com.luck.picture.lib.config.SelectMimeType;
import com.luck.picture.lib.engine.CompressFileEngine;
import com.luck.picture.lib.entity.LocalMedia;
import com.luck.picture.lib.interfaces.OnKeyValueResultCallbackListener;
import com.luck.picture.lib.interfaces.OnResultCallbackListener;
import com.sobot.chat.api.apiUtils.GsonUtil;
import com.trello.rxlifecycle3.android.FragmentEvent;

import org.w3c.dom.Text;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.order.myorder.bean.MyorderdetailOrderBean;
import cn.walmart.app.order.myorder.bean.MyreverseordercenterRequest;
import cn.walmart.app.order.o2ohome.adapter.ChooseAfterSalesAdapter;
import cn.walmart.app.order.o2ohome.adapter.SelectPicAdapter;
import cn.walmart.app.order.o2ohome.model.GlideEngine;
import cn.walmart.app.order.platform.bean.CancelOrderReason;
import cn.walmart.app.order.platform.dialog.ApplySaleOrderReasonDialog;
import cn.walmart.app.order.platform.dialog.CancelOrderReasonDialog;
import cn.walmart.app.platform.home.selectcity.utils.ToastUtils;
import cn.walmart.app.utils.BigDecimalUtils;
import cn.walmart.app.utils.GlideUtils;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import okhttp3.ResponseBody;
import timber.log.Timber;
import top.zibin.luban.Luban;
import top.zibin.luban.OnCompressListener;

public class ChooseAfterSalesFragment extends BaseFragment {
    @BindView(R.id.recyclerview)
    RecyclerView recyclerview;
    @BindView(R.id.iv_goback)
    ImageView iv_goback;
    @BindView(R.id.tv_apply)
    TextView tv_apply;

    @BindView(R.id.tv_price)
    TextView tvPrice;
    ConstraintLayout ctl_refund;

    ConstraintLayout ctl_return;

    TextView tv_select_reason;
    CheckBox cb_refund;
    CheckBox cb_refund_return;
    String type = "";
    CheckBox cb_store;
    CheckBox cb_floor;
    String goodsReturnType = "";
    String returnReason = "";
    ChooseAfterSalesAdapter chooseAfterSalesAdapter;
    CancelOrderReason cancelOrderReason;
    String addresult = "0";
    ConstraintLayout ctl_store_refund;
    ConstraintLayout ctl_floor_return;
    EditText et_reason;
    RecyclerView picry;
    List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO> selectresultlist;
    PictureSelector pictureSelector;
    SelectPicAdapter selectPicAdapter;
    ArrayList<LocalMedia> localMedialist ;
    List<String>  returnPicList;
    @Override
    protected int getLayoutId() {
        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        return R.layout.fragment_chooseaftersales;
    }

    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f7f7f7)
                .init();
    }

    public static final String EXTRA_ORDER_CODE = "orderCode";
    public static final String ITEMLIST = "itemList";

    public static ChooseAfterSalesFragment newInstance(String orderCode, String selectresult) {
        Bundle bundle = new Bundle();
        bundle.putString(EXTRA_ORDER_CODE, orderCode);
        bundle.putString(ITEMLIST, selectresult);
        ChooseAfterSalesFragment fragment = new ChooseAfterSalesFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @SuppressLint({"CheckResult", "MissingInflatedId"})
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {

        iv_goback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pop();
            }
        });
        returnPicList=new ArrayList<>();
        recyclerview.setLayoutManager(new LinearLayoutManager(getContext()));
        chooseAfterSalesAdapter = new ChooseAfterSalesAdapter();
        //添加默认的分割线
        try {
            selectresultlist = JSON.parseArray(getArguments().getString(ITEMLIST, ""), MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.class);
            for (int index = 0; index < selectresultlist.size(); index++) {
                List<MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionDTO> list = new ArrayList<>();
                MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionDTO proportionDTO0 = new MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionDTO("0.1", "0");
                MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionDTO proportionDTO1 = new MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionDTO("0.3", "0");
                MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionDTO proportionDTO2 = new MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionDTO("0.5", "0");
                MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionDTO proportionDTO3 = new MyorderdetailOrderBean.DataDTO.OrdersDTO.ItemsDTO.ProportionDTO("1", "1");
                list.add(proportionDTO0);
                list.add(proportionDTO1);
                list.add(proportionDTO2);
                list.add(proportionDTO3);
                selectresultlist.get(index).setProportionDTOList(list);
                for(int kkk=0;kkk<selectresultlist.get(index).getProportionDTOList().size();kkk++){
                    if(selectresultlist.get(index).getProportionDTOList().get(kkk).getCheck().equals("1")){
                        selectresultlist.get(index).setTotalAmount(BigDecimalUtils.multiply1(selectresultlist.get(index).getSupportedReturnTypes().get(0).getProductItemUnionAmount(),selectresultlist.get(index).getApplynum()).toString());
                      Log.v("--->getTotalAmount","-->"+ selectresultlist.get(index).getTotalAmount());
                    }
                }

            }
            chooseAfterSalesAdapter.setNewData(selectresultlist);
            recyclerview.setAdapter(chooseAfterSalesAdapter);

            for (int index = 0; index < selectresultlist.size(); index++) {
                addresult=   BigDecimalUtils.add1(addresult,selectresultlist.get(index).getTotalAmount()).toString();
            }
            tvPrice.setText("¥ " + addresult);

            chooseAfterSalesAdapter.setChoosepercent(new ChooseAfterSalesAdapter.Choosepercent() {
                @Override
                public void selectResult() {
                    addresult="0";
                    for (int index = 0; index < selectresultlist.size(); index++) {
                        addresult=  BigDecimalUtils.add1(addresult,selectresultlist.get(index).getTotalAmount()).toString();

                    }
                    tvPrice.setText("¥ " + addresult);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

        View head_chooseaftersales = LayoutInflater.from(requireContext()).inflate(R.layout.head_chooseaftersales, null);
        View foot_chooseaftersales = LayoutInflater.from(requireContext()).inflate(R.layout.foot_chooseaftersales, null);
        chooseAfterSalesAdapter.addHeaderView(head_chooseaftersales);
        chooseAfterSalesAdapter.addFooterView(foot_chooseaftersales);
        cb_refund = head_chooseaftersales.findViewById(R.id.cb_refund);
        cb_refund_return = head_chooseaftersales.findViewById(R.id.cb_refund_return);
        tv_select_reason = foot_chooseaftersales.findViewById(R.id.tv_select_reason);
        ctl_refund = head_chooseaftersales.findViewById(R.id.ctl_refund);
        ctl_return = head_chooseaftersales.findViewById(R.id.ctl_return);
        cb_store = foot_chooseaftersales.findViewById(R.id.cb_store);
        cb_floor = foot_chooseaftersales.findViewById(R.id.cb_floor);
        et_reason = foot_chooseaftersales.findViewById(R.id.et_reason);
        ctl_store_refund = foot_chooseaftersales.findViewById(R.id.ctl_store_refund);
        ctl_floor_return = foot_chooseaftersales.findViewById(R.id.ctl_floor_return);
        picry=foot_chooseaftersales.findViewById(R.id.picry);
        picry.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        pictureSelector=PictureSelector.create(requireActivity());
        localMedialist =new ArrayList<LocalMedia>();
        selectPicAdapter= new SelectPicAdapter();
        localMedialist.add(new LocalMedia());
        picry.setAdapter(selectPicAdapter);
        selectPicAdapter.setList(localMedialist);
        selectPicAdapter.setOnItem(new SelectPicAdapter.OnItemClick() {
            @Override
            public void Click(int position) {
                if (localMedialist.size() - 1 == position) {
                    if(TextUtils.isEmpty(localMedialist.get(position).getRealPath())){
                        choicePic();
                    }
                }
            }

            @Override
            public void delete(int position) {
                localMedialist.remove(position);
                if(localMedialist.size()==0||localMedialist.size()==6){
                    localMedialist.add(new LocalMedia());
                }
                selectPicAdapter.setList(localMedialist);
            }
        });
        tv_select_reason.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getCancelReason(getArguments().getString(EXTRA_ORDER_CODE));

            }
        });
        ctl_store_refund.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                goodsReturnType = "0";
                cb_store.setChecked(true);
                cb_floor.setChecked(false);
            }
        });
        ctl_floor_return.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                goodsReturnType = "1";
                cb_floor.setChecked(true);
                cb_store.setChecked(false);
            }
        });

        ctl_refund.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                type = "2";
                cb_refund.setChecked(true);
                cb_refund_return.setChecked(false);
            }
        });

  //      androidx.core.content.OnConfigurationChangedProvider
        ctl_return.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                type = "3";
                cb_refund.setChecked(false);
                cb_refund_return.setChecked(true);
            }
        });

        tv_apply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (type.isEmpty()) {
                    ToastUtils.show("请选择退款方式");
                    return;
                }
                if (goodsReturnType.isEmpty()) {
                    ToastUtils.show("请选择退货方式");
                    return;
                }
                showLoading();
                MyreverseordercenterRequest myreverseordercenterRequest = new MyreverseordercenterRequest();
                List<MyreverseordercenterRequest.ItemListDTO> itemListDTOList = new ArrayList<>();

                for (int index = 0; index < selectresultlist.size(); index++) {
                    MyreverseordercenterRequest.ItemListDTO itemListDTO = new MyreverseordercenterRequest.ItemListDTO();
                    itemListDTO.setApplyUnionReturnAmount(BigDecimalUtils.multiply1(selectresultlist.get(index).getApplynum(), selectresultlist.get(index).getApplynum()).toString());
                    itemListDTO.setGoodsStatus(2);
                    itemListDTO.setReturnProductItemNum(2);
                    itemListDTO.setReturnReason(returnReason);
                    if (!TextUtils.isEmpty(et_reason.getText().toString())) {
                        itemListDTO.setReturnRemark(et_reason.getText().toString());
                    }
                    itemListDTO.setSoItemId(selectresultlist.get(index).getSoItemId());
                    itemListDTOList.add(itemListDTO);
                }
                myreverseordercenterRequest.setItemList(itemListDTOList);
                myreverseordercenterRequest.setType(type);
                myreverseordercenterRequest.setGoodsReturnType(goodsReturnType);
                myreverseordercenterRequest.setOrderCode(getArguments().getString(EXTRA_ORDER_CODE));

                RetrofitClient.getInstance()
                        .getNewApiService()
                        .postMyreverseordercenter(myreverseordercenterRequest)
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribeOn(Schedulers.io())
                        .subscribe(result -> {
                            try {
                                String results = result.string();
                                Log.v("--->postMyreverseord", "results=" + results);

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }, throwable -> {
                            Timber.e(throwable, throwable.getMessage());
                            hideLoading();
                        });
            }
        });
    }

    private void getCancelReason(String orderNo) {
        List<String> list = new ArrayList<>();
        list.add("ORDER_CANCEL_REASON_NEW");
        Map<String, Object> params = new ArrayMap<>();
        params.put("categorys", list);
        params.put("platformId", 3);
        showLoading();
        RetrofitClient.getInstance().getNewApiService()
                .getCancelReason(params)
                .compose(this.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    hideLoading();
                    if (result.isSuccess() && !ObjectUtils.isEmpty(result.getData())) {
                        showCancelDialog(orderNo, result.getData().getCancelReasonList());
                    }
                }, throwable -> {
                    hideLoading();

                    Timber.e(throwable, throwable.getMessage());
                });
    }

    private void showCancelDialog(String orderNo, List<CancelOrderReason> list) {
        ApplySaleOrderReasonDialog.newInstance(getContext(), list)
                .setOnCheckListener(item -> {
                    tv_select_reason.setText(item.value);
                    cancelOrderReason = item;
                    returnReason = item.code;
                }).show();
    }
    private void choicePic() {
        for(int index=0;index<localMedialist.size();index++){
            if(TextUtils.isEmpty(localMedialist.get(index).getPath())){
                localMedialist.remove(index);
            }
        }
        pictureSelector.create(this)
                .openGallery(SelectMimeType.ofImage())
                .setImageEngine(new GlideEngine()) // 这里就是设置图片加载引擎
                .setMaxSelectNum(6)
                .setSelectedData(localMedialist) // 设置已被选中的数据
                .forResult(PictureConfig.CHOOSE_REQUEST);
    }
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == PictureConfig.CHOOSE_REQUEST || requestCode == PictureConfig.REQUEST_CAMERA) {
                localMedialist.clear();
                ArrayList<LocalMedia> result = PictureSelector.obtainSelectorList(data);
                localMedialist.addAll(result);
                if(localMedialist.size()<6){
                    localMedialist.add(new LocalMedia());
                }
                selectPicAdapter.setList(localMedialist);
                  ArrayList<Uri> resulturi=new ArrayList<>();
                for(int index=0;index<localMedialist.size();index++){
                    Log.v("--->getRealPath","getRealPath="+localMedialist.get(index).getPath());
                    if(!TextUtils.isEmpty(localMedialist.get(index).getPath())){
                        resulturi.add(Uri.parse(localMedialist.get(index).getPath()));
                    }
                }
                try {
                    updatePersonAvatar(resulturi);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        } else if (resultCode == RESULT_CANCELED) {
            if(localMedialist.size()==0||localMedialist.size()<6){
                localMedialist.add(new LocalMedia());
            }
            selectPicAdapter.setList(localMedialist);
        }
    }

    @SuppressLint("CheckResult")
    public void updatePersonAvatar(ArrayList<Uri> urilist) throws Exception {
        //returnPicList
        for(int index=0;index<urilist.size();index++){
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("data:image/png;base64,").append(convertUriToBase64(_mActivity, urilist.get(index)));
            HashMap<String, Object> map = new HashMap<>();
            map.put("file", stringBuilder.toString());
            RetrofitClient.getInstance().getNewApiService().updatePersonAvatar(map)
                    .map(new ResultCodeTransformFunction<>())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        Log.v("--->updatePersonAvatar","result="+new Gson().toJson(result));
                    }, throwable -> {
                        hideLoading();
                        Log.v("--->updatePersonAvatar","throwable="+throwable.getMessage());
                        Timber.e(throwable, throwable.getMessage());
                    });
        }
    }
    public static String convertUriToBase64(Context context, Uri imageUri) throws Exception {
        ContentResolver contentResolver = context.getContentResolver();
        InputStream inputStream = contentResolver.openInputStream(imageUri);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            byteArrayOutputStream.write(buffer, 0, bytesRead);
        }

        byte[] imageBytes = byteArrayOutputStream.toByteArray();
        return Base64.encodeToString(imageBytes, Base64.DEFAULT);
    }
}
