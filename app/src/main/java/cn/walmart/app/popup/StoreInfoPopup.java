package cn.walmart.app.popup;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.o2ohome.fragment.HomeCheckoutFragment;
import cn.walmart.app.order.o2ohome.model.StoreInfoItemBean;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

public class StoreInfoPopup extends BasePopupWindow {

    RecyclerView rv_store_info_list;
    ImageView close;
    WalmartCheckoutBean.StoreInfo storeInfo;
    ArrayList<StoreInfoItemBean> itemList = new ArrayList<>();

    public StoreInfoPopup(Context context, WalmartCheckoutBean.StoreInfo storeInfo) {
        super(context);
        this.storeInfo = storeInfo;
        setOutSideDismiss(false);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_store_info);
    }

    @Override
    protected Animation onCreateShowAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(true);
    }

    @Override
    protected Animation onCreateDismissAnimation() {
        return SimpleAnimationUtils.getDefaultScaleAnimation(false);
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
            storeInfoItemBean2.setContent(storeInfo.getProvinceName() + storeInfo.getRegionName() + storeInfo.getDetailAddress());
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