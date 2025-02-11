package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_WINDOW;

import android.view.View;

import com.chad.library.adapter4.BaseQuickAdapter;

import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.home.decoration.base.DecorationBaseInterFace;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.viewmodel.DecorationViewModel;
import cn.walmart.app.wemutil.LinkDataUtil;
import cn.walmart.app.wemwidget.LinkBean;

public class DisplayWindowHandler {
    private BaseQuickAdapter<?, ?> serviceAdapter;
    private HyperBaseFragment mFragment;
    private DecorationViewModel mViewModel;
    public DisplayWindowHandler(HyperBaseFragment fragment, DecorationViewModel viewModel) {
        this.mFragment = fragment;
        this.mViewModel = viewModel;

    }
    public BaseQuickAdapter<?, ?> build(){
        serviceAdapter = new DisplayWindowAdapter(SERVICE_WINDOW.getItemType());
        setListener((DecorationSingleAdapter)serviceAdapter);
        return serviceAdapter;
    }
    private void setListener(DecorationSingleAdapter adapter){
        adapter.setLister(new DecorationBaseInterFace() {
            @Override
            public void setClickListener(View view, Object item, int position) {
                LinkDataUtil.setLinkClick((BaseFragment) mFragment.getParentFragment(), (LinkBean) item);
            }

            @Override
            public void setBuriedPointListener(View view, Object item, int position) {

            }
        });
    }

}
