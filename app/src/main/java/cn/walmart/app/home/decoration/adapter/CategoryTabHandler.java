package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.home.decoration.service.ServiceType.SERVICE_TABS;

import android.view.View;

import android.util.Pair;

import com.chad.library.adapter4.BaseQuickAdapter;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.List;

import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.home.decoration.base.DecorationBaseInterFace;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.entity.HomeTabSelectEvent;
import cn.walmart.app.home.decoration.utils.IOThreadUtil;
import cn.walmart.app.home.decoration.DecorationViewModel;
import cn.walmart.app.wemhome.bean.ThreeColumnsTitle;
import cn.walmart.app.wemmodel.ShareInfo;

public class CategoryTabHandler {
    private BaseQuickAdapter<?, ?> serviceAdapter;
    private BaseFragment mFragment;
    private DecorationViewModel mViewModel;
    public CategoryTabHandler(BaseFragment fragment, DecorationViewModel viewModel) {
        this.mFragment = fragment;
        this.mViewModel = viewModel;
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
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
                if (position == -2){
                    mViewModel.engineTabsTop.postValue((Pair<List<ThreeColumnsTitle>,String>)item);
                    return;
                }
                if (position == -1){
                    mViewModel.engineTabsList.postValue((List<ThreeColumnsTitle>)item);
                    /*if (mViewModel.engineTabsTop.getValue() == null){
                        mViewModel.engineTabsTop.postValue(new Pair<>((List<ThreeColumnsTitle>)item,""));
                    }else {
                        mViewModel.engineTabsTop.getValue().first.clear();
                        mViewModel.engineTabsTop.getValue().first.addAll((List<ThreeColumnsTitle>)item);
                    }*/
                }else {
                    if (item instanceof ThreeColumnsTitle){
                        mViewModel.engineGoodsStyle.put(((ThreeColumnsTitle) item).getModuleId(),((ThreeColumnsTitle) item).getTemplateVariableBean());
                        IOThreadUtil.runIOThread(()-> mViewModel.loadNewMainListData(String.valueOf(((ThreeColumnsTitle) item).getModuleId()),
                                ShareInfo.getInstance().getAreaCode(),
                                ShareInfo.getInstance().getPositioner()));
                    }
                }
                HomeTabSelectEvent event = new HomeTabSelectEvent(position,2);
                event.setV(view);
                EventBus.getDefault().post(event);
            }

            @Override
            public void setBuriedPointListener(View view, Object item, int parentPosition, int childPosition, boolean isClick) {

            }
        });
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onSelectTab(HomeTabSelectEvent event) {
        if (event.getType() == 1 && serviceAdapter != null){
            ((CategoryTabAdapter)serviceAdapter).selectTab(event.getIndex());
        }
    }

}
