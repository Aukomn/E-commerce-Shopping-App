package cn.walmart.app.order.o2ohome.dialog;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.order.o2ohome.model.PackingTipBean;
import cn.walmart.app.order.o2ohome.model.StoreInfoItemBean;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.widget.recyclerView.itemdecoration.HorizontalDividerItemDecoration;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import razerdp.basepopup.BasePopupWindow;

//包装费说明
public class PackingTipsPopup extends BasePopupWindow {

    RecyclerView rv_packing_list;
    ImageView close;
    ArrayList<PackingTipBean> packingTipList = new ArrayList<>();

    public PackingTipsPopup(Context context, ArrayList<PackingTipBean> packingTipList) {
        super(context);
        this.packingTipList = packingTipList;
        setOutSideDismiss(true);
        initView();
    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_packing_tips);
    }


    private void initView() {
        rv_packing_list = findViewById(R.id.rv_packing_list);
        close = findViewById(R.id.close);

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });

        rv_packing_list.addItemDecoration(new HorizontalDividerItemDecoration.Builder(getContext())
                .colorResId(R.color.transparent)
                .sizeResId(R.dimen.dp_18)
                .showLastDivider()
                .build());
        PackingListItemAdapter packingListItemAdapter = new PackingListItemAdapter(packingTipList);
        rv_packing_list.setAdapter(packingListItemAdapter);

    }


    class PackingListItemAdapter extends BaseQuickAdapter<PackingTipBean, BaseViewHolderExt> {
        public PackingListItemAdapter(@Nullable ArrayList<PackingTipBean> data) {
            super(R.layout.popup_packing_tips_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, PackingTipBean item) {
            helper.setText(R.id.tv_title, item.getPackingName())
                    .setText(R.id.tv_price, "¥"+ PriceUtils.zHuan22(Double.valueOf(item.getFee())));

            RecyclerView rv_packing_list_item = helper.getView(R.id.rv_packing_list_item);
            PackingItemAdapter packingItemAdapter = new PackingItemAdapter(item.getInfo());
            rv_packing_list_item.setAdapter(packingItemAdapter);
        }
    }

    class PackingItemAdapter extends BaseQuickAdapter<String, BaseViewHolderExt> {
        int interestsIndex = 1;
        public PackingItemAdapter(@Nullable List<String> data) {
            super(R.layout.popup_packing_tips_item_item, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, String item) {
            helper.setText(R.id.tv_item_content, interestsIndex + "、" + item);
            interestsIndex++;
            /*helper.setText(R.id.tv_title, item.getTitle())
                    .setText(R.id.tv_content, item.getContent());*/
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