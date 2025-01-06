package cn.walmart.app.wemother.goods.detail.adapter;

import android.annotation.SuppressLint;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseMultiItemQuickAdapter;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.chad.library.adapter.base.entity.MultiItemEntity;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;

import org.greenrobot.eventbus.EventBus;

import java.util.List;
import java.util.stream.Collectors;

import cn.walmart.app.R;
import cn.walmart.app.databinding.LayoutStandardAttrItemBinding;
import cn.walmart.app.databinding.LayoutStandardItemBinding;
import cn.walmart.app.databinding.LayoutStandardStepItemBinding;
import cn.walmart.app.wemhome.selectcity.utils.DisplayUtil;
import cn.walmart.app.wemother.goods.detail.model.Standard;
import cn.walmart.app.wemother.goods.detail.model.StandardStepView;
import cn.walmart.app.wemother.goods.detail.model.StandardUI;
import cn.walmart.app.wemother.goods.detail.model.StandardView;
import cn.walmart.app.wemother.goods.detail.viewmodel.GoodsDetailViewModel;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.ThreadUtil;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemwidget.listener.OnSimpleTextWatcher;

public class StandardAdapter extends BaseMultiItemQuickAdapter<MultiItemEntity, BaseViewHolder> {

    public static final int TYPE_STANDARD_LIST = 0xff1024;
    public static final int TYPE_STANDARD_STEPPING = 0xff2048;

    private final GoodsDetailViewModel viewModel;

    public StandardAdapter(List<MultiItemEntity> data, GoodsDetailViewModel viewModel) {
        super(data);
        this.viewModel = viewModel;
        addItemType(TYPE_STANDARD_LIST, R.layout.layout_standard_item);
        addItemType(TYPE_STANDARD_STEPPING, R.layout.layout_standard_step_item);
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    protected void convert(@NonNull BaseViewHolder baseViewHolder, MultiItemEntity entity) {
        switch (entity.getItemType()) {
            case TYPE_STANDARD_LIST:
                StandardView view = (StandardView) entity;
                LayoutStandardItemBinding itemBinding = LayoutStandardItemBinding.bind(baseViewHolder.itemView);
                itemBinding.tvStandardTitle.setText(view.getTitle());
                itemBinding.recyclerStandard.setLayoutManager(new FlexboxLayoutManager(itemBinding.getRoot().getContext(), FlexDirection.ROW, FlexWrap.WRAP));
                BaseQuickAdapter<Standard, BaseViewHolder> adapter = new BaseQuickAdapter<>(R.layout.layout_standard_attr_item, view.getList().stream().filter(Standard::isEnable).collect(Collectors.toList())) {
                    @Override
                    protected void convert(@NonNull BaseViewHolder baseAttrViewHolder, Standard item) {
                        LayoutStandardAttrItemBinding attrItemBinding = LayoutStandardAttrItemBinding.bind(baseAttrViewHolder.itemView);
                        attrItemBinding.clMainLayout.setMaxWidth(ScreenUtils.getScreenWidth()-DisplayUtil.dip2px(mContext,32));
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
                        }
                        if (!item.isCheck() && !item.isStockZero() && item.isEnable()) {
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
                    if (item.isCheck()){
                        ToastUtil.alertCenter(v.getContext(), "至少选择一个项");
                        return;
                    }
                    if (item.isStockZero()) return;
                    if (!item.isEnable()) return;
                    viewModel.standardUI.getValue().setCheck(item);

                    if (baseViewHolder.getBindingAdapter() != null) {
                        baseViewHolder.getBindingAdapter().notifyDataSetChanged();
                    }
                    adapter.notifyDataSetChanged();
                    ThreadUtil.getMainHandler().post(() -> viewModel.refresh.setValue(viewModel.standardUI.getValue().getCheckItemMpId()));
                    StandardUI mStandardUI = viewModel.standardUI.getValue();
                    mStandardUI.step.setValue(1);
                    viewModel.standardUI.setValue(mStandardUI);
                    viewModel.standardTitle.setValue(viewModel.standardUI.getValue().getStandardBuild());
                });
                break;
            case TYPE_STANDARD_STEPPING:
                StandardStepView stepView = (StandardStepView) entity;
                LayoutStandardStepItemBinding itemStepBinding = LayoutStandardStepItemBinding.bind(baseViewHolder.itemView);
                itemStepBinding.tvStandardTitle.setText(stepView.getTitle());
                itemStepBinding.editStepValue.setText(String.valueOf(stepView.getValue()));
                updateImageIcon(itemStepBinding, stepView);
                itemStepBinding.ivStepAdd.setOnClickListener(v -> {
                    stepView.autoAdd();

//                    StandardUI mStandardUI = viewModel.standardUI.getValue();
//                    mStandardUI.step.setValue(stepView.getValue());
//                    viewModel.standardUI.setValue(mStandardUI);

                    EventBus.getDefault().post(stepView);


                    itemStepBinding.editStepValue.setText(String.valueOf(stepView.getValue()));
                    updateImageIcon(itemStepBinding, stepView);
                });
                itemStepBinding.ivStepRemove.setOnClickListener(v -> {
                    stepView.autoRemove();

//                    StandardUI mStandardUI = viewModel.standardUI.getValue();
//                    mStandardUI.step.setValue(stepView.getValue());
//                    viewModel.standardUI.setValue(mStandardUI);

                    EventBus.getDefault().post(stepView);


                    itemStepBinding.editStepValue.setText(String.valueOf(stepView.getValue()));
                    updateImageIcon(itemStepBinding, stepView);
                });
                itemStepBinding.editStepValue.addTextChangedListener(new OnSimpleTextWatcher() {
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        super.onTextChanged(s, start, before, count);
                        try {
                            int value = Integer.parseInt(s.toString());
                            if (value > stepView.getStock()) {
                                value = stepView.getStock();
                                itemStepBinding.editStepValue.setText(String.valueOf(value));
                                itemStepBinding.editStepValue.setSelection(itemStepBinding.editStepValue.getText().toString().length());
                            }
                            stepView.setValue(value);
//                            StandardUI mStandardUI = viewModel.standardUI.getValue();
//                            mStandardUI.step.setValue(stepView.getValue());
//                            viewModel.standardUI.setValue(mStandardUI);

                            EventBus.getDefault().post(stepView);

                        } catch (Exception e) {
                            itemStepBinding.editStepValue.setText("0");
                        }
                        updateImageIcon(itemStepBinding, stepView);
                    }
                });
                break;
        }
    }

    private void updateImageIcon(LayoutStandardStepItemBinding itemStepBinding, StandardStepView stepView) {
        Glide.with(itemStepBinding.ivStepAdd).load(stepView.canAdd() ? R.drawable.ic_add_blue : R.drawable.ic_add_white)
                .into(itemStepBinding.ivStepAdd);
        Glide.with(itemStepBinding.ivStepRemove).load(stepView.canRemove() ? R.drawable.ic_subtract_blue : R.drawable.ic_subtract)
                .into(itemStepBinding.ivStepRemove);
    }

}
