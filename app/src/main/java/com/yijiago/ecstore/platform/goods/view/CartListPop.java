package com.yijiago.ecstore.platform.goods.view;

import android.app.Dialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.cart.model.CartListBean;
import com.yijiago.ecstore.platform.goods.adapter.GoodsItemAdapter;
import com.yijiago.ecstore.platform.goods.event.RemoveCartEvent;
import com.yijiago.ecstore.utils.StringUtil;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

import razerdp.basepopup.BasePopupWindow;

/**
 * @author : SongZhiFei
 * @version : 1.0
 * @date : 2021/7/25 21:07
 * @description : 购物车弹窗
 */
public class CartListPop extends BasePopupWindow {

    private boolean canBuy;
    private BaseFragment fragment;
    private RecyclerView recyclerView;
    private GoodsItemAdapter adapter;
    private RelativeLayout rl_root;
    private RelativeLayout rl_container;
    private TextView tv_clean_cart;
    private TextView tv_packprice;
    private TextView tv_packages_title;
    private ViewGroup parent;
    private ICartView cartView;

    public CartListPop(Context context, BaseFragment fragment) {
        super(context);
        this.fragment = fragment;
    }

    public CartListPop(Context context, int width, int height) {
        super(context, width, height);
    }

    public CartListPop(Fragment fragment) {
        super(fragment);
    }

    public CartListPop(Fragment fragment, int width, int height) {
        super(fragment, width, height);
    }

    public CartListPop(Dialog dialog) {
        super(dialog);
    }

    public CartListPop(Dialog dialog, int width, int height) {
        super(dialog, width, height);
    }

    @Override
    public View onCreateContentView() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.cart_list_pop, null);

        rl_root = view.findViewById(R.id.rl_root);
        tv_clean_cart = view.findViewById(R.id.tv_clean_cart);
        tv_packages_title = view.findViewById(R.id.tv_packages_title);
        tv_packprice = view.findViewById(R.id.tv_packprice);
        rl_container = view.findViewById(R.id.rl_container);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new GoodsItemAdapter(null, fragment);
        recyclerView.setAdapter(adapter);
        rl_root.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
            }
        });
        tv_clean_cart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                EventBus.getDefault().post(new RemoveCartEvent());
            }
        });
        return view;
    }

    public void setData(List<CartListBean.ProductList> list) {
        adapter.setFragment(fragment);
        adapter.setNewData(list);
    }

    public void setPackagePrice(String packagePrice) {


        if (!TextUtils.isEmpty(packagePrice)) {
            double parseDouble = 0;
            try {
                parseDouble = Double.parseDouble(packagePrice);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
            if (parseDouble == 0) {
                tv_packprice.setVisibility(View.GONE);
                tv_packages_title.setVisibility(View.GONE);
            } else {
                tv_packprice.setVisibility(View.VISIBLE);
                tv_packages_title.setVisibility(View.VISIBLE);
                tv_packprice.setText("¥" + StringUtil.getPrice(parseDouble));
            }
        } else {
            tv_packprice.setVisibility(View.GONE);
            tv_packages_title.setVisibility(View.GONE);
        }
    }

    public void setView(ICartView cartView) {
        parent = (ViewGroup) cartView.getParent();
        this.cartView = cartView;
        if (parent != null){
            parent.removeView(cartView);
        }
        rl_container.addView(cartView);

    }

    @Override
    public void dismiss() {
        super.dismiss();
        if (parent != null){
            rl_container.removeView(cartView);
            parent.addView(cartView);
        }
    }
}
