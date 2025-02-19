package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_NEW_TRY;

import android.text.TextUtils;
import android.view.View;

import com.chad.library.adapter4.BaseQuickAdapter;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.home.decoration.DecorationViewModel;
import cn.walmart.app.home.decoration.base.DecorationBaseInterFace;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemmodel.event.CartNumberEvent;
import cn.walmart.app.wemother.WidgetsGoodsCommonsHelper;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemwidget.LinkBean;

public class CustomerNewTryBuyHandler {
    private BaseQuickAdapter<?, ?> serviceAdapter;
    private BaseFragment mFragment;
    private DecorationViewModel mViewModel;

    public CustomerNewTryBuyHandler(BaseFragment fragment, DecorationViewModel viewModel) {
        this.mFragment = fragment;
        this.mViewModel = viewModel;
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }

    public BaseQuickAdapter<?, ?> build() {
        serviceAdapter = new CustomerNewTryBuyAdapter(SERVICE_NEW_TRY.getItemType());
        setListener((DecorationSingleAdapter) serviceAdapter);
        return serviceAdapter;
    }

    private void setListener(DecorationSingleAdapter adapter) {
        adapter.setLister(new DecorationBaseInterFace() {
            @Override
            public void setClickListener(View view, Object item, int position) {
                switch (view.getId()) {
                    case R.id.rlAdd:
                        GoodModuleDataBean.ListObj data = (GoodModuleDataBean.ListObj) item;
                        if (AppCommonValueUtils.userIsLoginClick()) {
                            int[] rlAddLocation = new int[2];
                            view.getLocationOnScreen(rlAddLocation);
                            //增加加购动效需点击位置
                            mViewModel.addProductToCart(null, position, ShareInfo.getInstance().getPositioner(), data.getMpId(), "1400".equals(data.getHermesType()) ? 8 : 0, rlAddLocation);
                        }
                        break;
                    case R.id.ll_new_customer_item:
                        GoodModuleDataBean.ListObj data1 = (GoodModuleDataBean.ListObj) item;
                        WidgetsGoodsCommonsHelper widgetsGoodsCommonsHelper = new WidgetsGoodsCommonsHelper(mFragment);
                        widgetsGoodsCommonsHelper.clickItem(data1.getMpId());
                        break;
                    default://更多
                        LinkDataUtil.setLinkClick(mFragment, (LinkBean) item);
                        break;
                }
            }

            @Override
            public void setBuriedPointListener(View view, Object item, int parentPosition, int childPosition, boolean isClick) {

            }
        });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onSelectTab(CartNumberEvent event) {
        if (event.getStartLocation() != null || TextUtils.isEmpty(event.getIds())) {//动画
            return;
        }
        if (serviceAdapter != null) {
            CustomerNewTryBuyGoodsAdapter goodsAdapter = ((CustomerNewTryBuyAdapter) serviceAdapter).getGoodsAdapter();
            if (goodsAdapter != null && goodsAdapter.getData() != null) {
                String id = event.getIds();
                String[] idList = id.split(",");
                for (int i = 0; i < goodsAdapter.getData().size(); i++) {
                    String goodsId = goodsAdapter.getData().get(i).getMpId();
                    for (String mpId : idList) {
                        if (mpId.equals(goodsId)) {
                            goodsAdapter.getData().get(i).setQuantityInCart(event.getNum());
                            goodsAdapter.notifyItemChanged(i);
                            return;
                        }
                    }
                }

            }
        }
    }

}
