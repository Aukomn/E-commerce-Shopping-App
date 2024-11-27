package cn.walmart.app.popup;

import android.content.Context;
import android.view.View;
import android.view.animation.Animation;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;

import cn.walmart.app.R;
import cn.walmart.app.order.o2ohome.model.StoreInfoItemBean;
import cn.walmart.app.order.platform.bean2.WalmartCheckoutBean;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import razerdp.basepopup.BasePopupWindow;
import razerdp.util.SimpleAnimationUtils;

//放置位置说明
public class PlacementLocationTipsPopup extends BasePopupWindow {

    RecyclerView rv_store_info_list;
    ImageView close;
    ArrayList<StoreInfoItemBean> itemList = new ArrayList<>();

    public PlacementLocationTipsPopup(Context context) {
        super(context);
        setOutSideDismiss(true);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_location_tips);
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

        StoreInfoItemBean storeInfoItemBean = new StoreInfoItemBean();
        storeInfoItemBean.setTitle("服务介绍");
        storeInfoItemBean.setContent("开启后，当骑手联系不上您时，将商品放在您选定的位置（若小区有管理要求，将放小区指定位置），避免带回门店二次配送，耽误您收货。");
        itemList.add(storeInfoItemBean);
        StoreInfoItemBean storeInfoItemBean2 = new StoreInfoItemBean();
        storeInfoItemBean2.setTitle("其他说明");
        storeInfoItemBean2.setContent("若有指定其他放置位置，建议使用备注进行说明。");
        itemList.add(storeInfoItemBean2);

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