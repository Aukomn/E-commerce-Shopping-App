package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_TABS;

import android.view.View;

import com.chad.library.adapter4.BaseQuickAdapter;

import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.home.decoration.base.DecorationBaseInterFace;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.utils.IOThreadUtil;
import cn.walmart.app.home.decoration.DecorationViewModel;
import cn.walmart.app.wemmodel.ShareInfo;

public class CategoryTabHandler {
    private BaseQuickAdapter<?, ?> serviceAdapter;
    private BaseFragment mFragment;
    private DecorationViewModel mViewModel;
    public CategoryTabHandler(BaseFragment fragment, DecorationViewModel viewModel) {
        this.mFragment = fragment;
        this.mViewModel = viewModel;

    }
    public BaseQuickAdapter<?, ?> build(){
        serviceAdapter = new CategoryTabAdapter(SERVICE_TABS.getItemType());
        setListener((DecorationSingleAdapter)serviceAdapter);
        return serviceAdapter;
    }
    private void setListener(DecorationSingleAdapter adapter){
        adapter.setLister(new DecorationBaseInterFace() {
            @Override
            public void setClickListener(View view, Object item, int position) {
                //todo 点击刷新对应的商品瀑布流
                //LinkDataUtil.setLinkClick(mFragment, (LinkBean) item);
                IOThreadUtil.runIOThread(()-> mViewModel.loadNewMainListData(String.valueOf(item), ShareInfo.getInstance().getAreaCode(), ShareInfo.getInstance().getPositioner()));
            }

            @Override
            public void setBuriedPointListener(View view, Object item, int parentPosition, int childPosition, boolean isClick) {

            }
        });
    }

}
