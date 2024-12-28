package cn.walmart.app.wemwidget.popup;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;

import cn.walmart.app.R;
import cn.walmart.app.wemorder.order.o2ohome.model.StoreInfoItemBean;
import cn.walmart.app.wemother.checkout.bean.WalmartCheckoutBean;
import cn.walmart.app.wemwidget.recyclerview.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import razerdp.basepopup.BasePopupWindow;

public class StoreInfoPopup extends BasePopupWindow {

    RecyclerView rv_store_info_list;
    ImageView close;
    WalmartCheckoutBean.StoreInfo storeInfo;
    ArrayList<StoreInfoItemBean> itemList = new ArrayList<>();

    public StoreInfoPopup(Context context, WalmartCheckoutBean.StoreInfo storeInfo) {
        super(context);
        this.storeInfo = storeInfo;
        setOutSideDismiss(true);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_store_info);
    }

    private void initView() {
        rv_store_info_list = findViewById(R.id.rv_store_info_list);
        close = findViewById(R.id.close);

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        if(storeInfo != null){
            StoreInfoItemBean storeInfoItemBean = new StoreInfoItemBean();
            storeInfoItemBean.setTitle("门店主体");
            storeInfoItemBean.setContent(storeInfo.getStoreName());
            itemList.add(storeInfoItemBean);
            StoreInfoItemBean storeInfoItemBean2 = new StoreInfoItemBean();
            storeInfoItemBean2.setTitle("门店地址");
            storeInfoItemBean2.setContent(storeInfo.getProvinceName() + storeInfo.getCityName() + storeInfo.getRegionName() + storeInfo.getDetailAddress());
            itemList.add(storeInfoItemBean2);
            StoreInfoItemBean storeInfoItemBean3 = new StoreInfoItemBean();
            storeInfoItemBean3.setTitle("门店联系方式");
            storeInfoItemBean3.setContent(storeInfo.getContactsMobile());
            itemList.add(storeInfoItemBean3);
        }

        rv_store_info_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.transparent)
                .sizeResId(R.dimen.dp_18)
                .showLastDivider()
                .build());
        StoreItemAdapter storeItemAdapter = new StoreItemAdapter(itemList);
        rv_store_info_list.setAdapter(storeItemAdapter);

    }


    class StoreItemAdapter extends BaseQuickAdapter<StoreInfoItemBean, BaseViewHolderExt> {
        public StoreItemAdapter(@Nullable ArrayList<StoreInfoItemBean> data) {
            super(R.layout.popup_store_info_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, StoreInfoItemBean item) {

            helper.setText(R.id.tv_title, item.getTitle())
                    .setText(R.id.tv_content, item.getContent());
        }
    }

    OnCloseListener onClosListener;

    public void setCloseListener(OnCloseListener onSuccessListener) {
        this.onClosListener = onSuccessListener;
    }

    public interface OnCloseListener {
        void close();
    }

}