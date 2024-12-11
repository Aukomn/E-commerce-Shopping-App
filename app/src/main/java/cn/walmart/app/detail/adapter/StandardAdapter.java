package cn.walmart.app.detail.adapter;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;

import java.util.List;
import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.databinding.LayoutStandardAttrItemBinding;
import cn.walmart.app.databinding.LayoutStandardItemBinding;
import cn.walmart.app.detail.GoodsDetailViewModel;
import cn.walmart.app.detail.entity.Standard;
import cn.walmart.app.detail.entity.StandardView;
import cn.walmart.app.utils.ThreadUtil;
import cn.walmart.app.utils.ToastUtil;

public class StandardAdapter extends BaseMultiItemQuickAdapter<StandardView, BaseViewHolder> {

    public static final int TYPE_STANDARD_LIST = 0xff1024;
    public static final int TYPE_STANDARD_STEPPING = 0xff2048;

    private final GoodsDetailViewModel viewModel;

    public StandardAdapter(List<StandardView> data, GoodsDetailViewModel viewModel) {
        super(data);
        this.viewModel = viewModel;
        addItemType(TYPE_STANDARD_LIST, R.layout.layout_standard_item);
        addItemType(TYPE_STANDARD_STEPPING, R.layout.layout_standard_item);
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, StandardView view) {
        switch (view.getItemType()) {
            case TYPE_STANDARD_LIST:
                LayoutStandardItemBinding itemBinding = LayoutStandardItemBinding.bind(baseViewHolder.itemView);
                itemBinding.tvStandardTitle.setText(view.getTitle());
                itemBinding.recyclerStandard.setLayoutManager(new FlexboxLayoutManager(itemBinding.getRoot().getContext(), FlexDirection.ROW, FlexWrap.WRAP));
                BaseQuickAdapter<Standard, BaseViewHolder> adapter = new BaseQuickAdapter<>(R.layout.layout_standard_attr_item, view.getList().stream().filter(Standard::isEnable).collect(Collectors.toList())) {
                    @Override
                    protected void convert(@NonNull BaseViewHolder baseAttrViewHolder, Standard item) {
                        LayoutStandardAttrItemBinding attrItemBinding = LayoutStandardAttrItemBinding.bind(baseAttrViewHolder.itemView);
                        attrItemBinding.ivStandard.setVisibility(TextUtils.isEmpty(item.getImage()) ? View.GONE : View.VISIBLE);
                        if (!TextUtils.isEmpty(item.getImage())) {
                            Glide.with(attrItemBinding.ivStandard)
                                    .load(item.getImage())
                                    .circleCrop()
                                    .into(attrItemBinding.ivStandard);
                            attrItemBinding.clMainLayout.setPadding(
                                    attrItemBinding.clMainLayout.getResources().getDimensionPixelSize(R.dimen.dp_4),
                                    attrItemBinding.clMainLayout.getResources().getDimensionPixelSize(R.dimen.dp_4),
                                    attrItemBinding.clMainLayout.getResources().getDimensionPixelSize(R.dimen.dp_8),
                                    attrItemBinding.clMainLayout.getResources().getDimensionPixelSize(R.dimen.dp_4)
                            );
                        } else {
                            attrItemBinding.clMainLayout.setPadding(
                                    attrItemBinding.clMainLayout.getResources().getDimensionPixelSize(R.dimen.dp_4),
                                    attrItemBinding.clMainLayout.getResources().getDimensionPixelSize(R.dimen.dp_4),
                                    attrItemBinding.clMainLayout.getResources().getDimensionPixelSize(R.dimen.dp_4),
                                    attrItemBinding.clMainLayout.getResources().getDimensionPixelSize(R.dimen.dp_4)
                            );
                        }
                        attrItemBinding.ivZero.setVisibility(item.isStockZero() ? View.VISIBLE : View.INVISIBLE);
                        attrItemBinding.tvStandard.setText(item.getAttrValueName());
                        if (item.isStockZero() || !item.isEnable()) {
                            attrItemBinding.tvStandard.setTextColor(0xff888e91);
                            attrItemBinding.clMainLayout.setBackground(ContextCompat.getDrawable(attrItemBinding.getRoot().getContext(), R.drawable.shape_goods_detail_gray_99dp));
                        }
                        if (item.isCheck()) {
                            attrItemBinding.tvStandard.setTextColor(0xff0787f3);
                            attrItemBinding.clMainLayout.setBackground(ContextCompat.getDrawable(attrItemBinding.getRoot().getContext(), R.drawable.shape_goods_detail_check_select));
                        } else {
                            attrItemBinding.tvStandard.setTextColor(0xff111314);
                            attrItemBinding.clMainLayout.setBackground(ContextCompat.getDrawable(attrItemBinding.getRoot().getContext(), R.drawable.shape_goods_detail_gray_99dp));
                        }
                    }
                };
                itemBinding.recyclerStandard.setAdapter(adapter);
                adapter.setOnItemClickListener((baseQuickAdapter, v, p) -> {
                    if (viewModel.standardUI.getValue() == null) return;
                    Standard item = ((Standard) baseQuickAdapter.getData().get(p));
                    String errorToast = viewModel.standardUI.getValue().showErrorToast(item);
                    if (errorToast != null) {
                        ToastUtil.alertCenter(v.getContext(), errorToast);
                    }
                    if (item.isCheck()) return;
                    if (item.isStockZero()) return;
                    if (!item.isEnable()) return;
                    viewModel.standardUI.getValue().setCheck(item);
                    if (baseViewHolder.getBindingAdapter() != null) {
                        baseViewHolder.getBindingAdapter().notifyDataSetChanged();
                    }
                    adapter.notifyDataSetChanged();
                    ThreadUtil.getMainHandler().post(() -> viewModel.refresh.setValue(viewModel.standardUI.getValue().getCheckItemMpId()));
                    viewModel.standardUI.setValue(viewModel.standardUI.getValue());
                    viewModel.standardTitle.setValue(viewModel.standardUI.getValue().getStandardBuild());
                });
                break;
            case TYPE_STANDARD_STEPPING:

                break;
        }
    }
}
