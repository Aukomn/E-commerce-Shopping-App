package cn.walmart.app.platform.home.provider;



import android.view.View;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.gson.Gson;
import com.yijiago.ecstore.R;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.adapter.MainNavAdapter;
import com.yijiago.ecstore.platform.home.bean.ListBean;
import com.yijiago.ecstore.platform.home.bean.MainNavAdapterBean;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.TemplateVariableBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;

public class MainNavigationProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    public MainNavigationProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }
    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_FUNC_BANNER;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_main_nav;
    }

    @Override
    public void convert(@NonNull BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        RecyclerView rvBig = helper.getView(R.id.rv_big_function);
        RecyclerView rvSmall = helper.getView(R.id.rv_small_function);
        TemplateVariableBean data = item.getModuleListBean().getTemplateVariable();
        if (data.getList()!= null && data.getList().size()>0){
            int row = data.getRow();
            int column = data.getColumn();
            //处理数据，获取大金刚区和小金刚区数据
            ArrayList<MainNavAdapterBean> bigList = new ArrayList();
            ArrayList<MainNavAdapterBean> smallList = new ArrayList();
            for (int i = 0; i< data.getList().size();i++){
                // 直接解析为JSONArray，然后转换为List<ListBean>
                JSONArray jsonArray = JSON.parseArray(data.getList().get(i));
                int index = jsonArray.size();
                if(data.isShowAtom()){
                    index = jsonArray.size() - column;
                }
                for (Object obj : jsonArray) {
                    ListBean bean = JSON.parseObject(obj.toString(), ListBean.class);
                    //if (bean.getOpen()){
                        MainNavAdapterBean b = new MainNavAdapterBean();
                        b.setName(bean.getName());
                        b.setIcon(bean.getImg());
                        if (i<index){
                            bigList.add(b);
                        }else{
                            smallList.add(b);
                        }
                    //}
                }
            }
            GridLayoutManager gm;
            if (bigList.size() > row*column){
                gm = new GridLayoutManager(mContext,row,RecyclerView.HORIZONTAL,false);
            }else{
                gm = new GridLayoutManager(mContext,column,RecyclerView.VERTICAL,false);
            }
            rvBig.setLayoutManager(gm);
            MainNavAdapter bigAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav);
            rvBig.setAdapter(bigAdapter);
            bigAdapter.setNewData(bigList);
            if (smallList.isEmpty()){
                rvSmall.setVisibility(View.GONE);
            }else{
                rvSmall.setVisibility(View.VISIBLE);
                if (smallList.size() > 5){
                    LinearLayoutManager lm = new LinearLayoutManager(mContext,RecyclerView.HORIZONTAL,false);
                    rvSmall.setLayoutManager(lm);
                }else{
                    GridLayoutManager lm = new GridLayoutManager(mContext,row,RecyclerView.HORIZONTAL,false);
                    rvSmall.setLayoutManager(lm);
                }
                MainNavAdapter smallAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav);
                rvSmall.setAdapter(smallAdapter);
                smallAdapter.setNewData(smallList);
            }

        }
    }
}

