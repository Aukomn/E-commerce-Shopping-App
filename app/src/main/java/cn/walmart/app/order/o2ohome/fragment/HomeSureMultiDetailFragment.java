package cn.walmart.app.order.o2ohome.fragment;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.gyf.immersionbar.ImmersionBar;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.bundle.DataHolder;
import cn.walmart.app.order.platform.bean2.CheckoutBean;
import cn.walmart.app.utils.PriceUtils;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.List;

import butterknife.BindView;
import butterknife.OnClick;

/**
 * ClassName: HomeSureMutilDetailFragment
 * Description: 到家订单确认页多商品详情
 *
 * @author zhuming
 * @package_name cn.walmart.app.order.o2ohome.fragment
 * @date 2021/6/28 2:38 PM
 */
public class HomeSureMultiDetailFragment extends BaseFragment {
    @BindView(R.id.tv_title)
    TextView tvTitle;

    @BindView(R.id.recycler_view)
    RecyclerView recyclerView;

    @BindView(R.id.tv_no_data)
    TextView tvNoData;

    public static HomeSureMultiDetailFragment newInstance() {
        return new HomeSureMultiDetailFragment();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.home_sure_mutil_detail_fragment;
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

    @SuppressLint("SetTextI18n")
    @Override
    public void onLazyInitView(@Nullable Bundle savedInstanceState) {
        super.onLazyInitView(savedInstanceState);
        /*List<CheckoutBean.ProductList> productList = DataHolder.getInstance().getProductList();
        tvNoData.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
        if (productList == null || productList.size() <= 0) {
            tvNoData.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            return;
        }
        tvTitle.setText("商品清单（" + productList.size() + "）");
        MultiDetailAdapter detailAdapter = new MultiDetailAdapter(productList, getContext());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(detailAdapter);
        detailAdapter.notifyDataSetChanged();*/
    }

    @OnClick({R.id.iv_goback})
    public void onViewClick(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
        }
    }


    static class MultiDetailAdapter extends BaseQuickAdapter<CheckoutBean.ProductList, BaseViewHolderExt> {
        private final Context mContext;

        public MultiDetailAdapter(@Nullable List<CheckoutBean.ProductList> data, Context context) {
            super(R.layout.home_checkout_goods_list_item, data);
            this.mContext = context;
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt holder, CheckoutBean.ProductList productBean) {
            ImageView imageView = holder.getView(R.id.iv_goods_cover);
            Glide.with(mContext).load(productBean.getPicUrl()).fitCenter().into(imageView);
            holder.setVisible(R.id.rl_once_shop_info, true);
            holder.setText(R.id.tv_goods_name, productBean.getName());
            StringBuilder builderTag = new StringBuilder();
            for (CheckoutBean.PropertyTagBean tag : productBean.getPropertyTags()) {
                builderTag.append(tag.getName()).append(":").append(tag.getValue()).append(" ");
            }
            /*if (TextUtils.isEmpty(builderTag.toString())) {
                holder.setGone(R.id.tv_goods_specs, false);
                if (!TextUtils.isEmpty(productBean.getCheckProductAttr())) {
                    holder.setGone(R.id.tv_goods_specs, true);
                    holder.setText(R.id.tv_goods_specs, productBean.getCheckProductAttr());
                }
            } else {
                holder.setGone(R.id.tv_goods_specs, true);
                if (!TextUtils.isEmpty(productBean.getCheckProductAttr())) {
                    holder.setText(R.id.tv_goods_specs, builderTag.toString() + "," + productBean.getCheckProductAttr());
                } else {
                    holder.setText(R.id.tv_goods_specs, builderTag.toString());
                }
            }*/
            holder.setText(R.id.tv_goods_price, "￥" + PriceUtils.zHuan2(productBean.getProductAmount()) + "");
            holder.setText(R.id.tv_goods_count, "x" + productBean.getNum());

            //处方药标签
            //holder.setGone(R.id.tv_medical_type, productBean.getIsMedicalRx() == 1);

//            if (productBean.getOriginalPrice() > 0) {
//                holder.setVisible(R.id.tv_goods_market_price, true);
//                holder.setText(R.id.tv_goods_market_price, "￥" + productBean.getOriginalPrice() + "");
//                TextView textView = holder.getView(R.id.tv_goods_market_price);
//                textView.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
//            } else {
//                holder.setVisible(R.id.tv_goods_market_price, false);
//            }
        }
    }
}
