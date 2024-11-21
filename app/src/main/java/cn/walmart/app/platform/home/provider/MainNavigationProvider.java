package cn.walmart.app.platform.home.provider;



import cn.walmart.app.R;

import android.view.View;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.sobot.chat.widget.horizontalgridpage.SpaceItemDecoration;
import com.sobot.chat.widget.horizontalgridpage.SpaceItemDecoration2;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.adapter.MainNavAdapter;
import cn.walmart.app.platform.home.bean.ListBean;
import cn.walmart.app.platform.home.bean.MainNavAdapterBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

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
                for (int j = 0;j<jsonArray.size();j++) {
                    ListBean bean = JSON.parseObject(jsonArray.get(j).toString(), ListBean.class);
                    if (bean.getOpen()){
                        MainNavAdapterBean b = new MainNavAdapterBean();
                        b.setName(bean.getName());
                        b.setIcon(bean.getImg());
                        if (j<index){
                            bigList.add(b);
                        }else{
                            smallList.add(b);
                        }
                    }
                }
            }
            //设置大金刚区数据
            //每行显示的数量
            //todo 制造假数据，调整UI
            /*bigList.clear();
            smallList.clear();
            for (int i = 0; i < 9;i++){
                MainNavAdapterBean b = new MainNavAdapterBean();
                b.setName("name"+i);
                bigList.add(b);
            }
            for (int i = 0; i < 5;i++){
                MainNavAdapterBean b = new MainNavAdapterBean();
                b.setName("name"+i);
                smallList.add(b);
            }*/
            int clo = bigList.size() / row;
            if (bigList.size()>0){
                rvBig.setVisibility(View.VISIBLE);
                if (row > 1){
                    if (bigList.size() % row > 0){
                        clo++;
                    }
                    if (clo>5){//横向滑动
                        rvBig.setLayoutManager(new GridLayoutManager(mContext,row,RecyclerView.VERTICAL,false));
                    }else{//均分
                        rvBig.setLayoutManager(new GridLayoutManager(mContext,clo));
                    }
                }else {
                    if (clo>5){//横向滑动
                        rvBig.setLayoutManager(new LinearLayoutManager(mContext,RecyclerView.HORIZONTAL,false));
                    }else {//整屏均分
                        rvBig.setLayoutManager(new GridLayoutManager(mContext,bigList.size()));
                    }
                }
                MainNavAdapter bigAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav);
                rvBig.setAdapter(bigAdapter);
                bigAdapter.setNewData(bigList);
            }else {
                rvBig.setVisibility(View.GONE);
            }

            //设置小金刚区数据
            if (smallList.isEmpty()){
                rvSmall.setVisibility(View.GONE);
            }else{
                rvSmall.setVisibility(View.VISIBLE);
                if (smallList.size() > 5){
                    LinearLayoutManager lm = new LinearLayoutManager(mContext,RecyclerView.HORIZONTAL,false);
                    rvSmall.setLayoutManager(lm);
                    //rvSmall.addItemDecoration(new SpaceItemDecoration2(0,20,0,0));
                }else{
                    GridLayoutManager lm = new GridLayoutManager(mContext,smallList.size());
                    rvSmall.setLayoutManager(lm);
                }
                MainNavAdapter smallAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav_small);
                rvSmall.setAdapter(smallAdapter);
                smallAdapter.setNewData(smallList);
            }

        }
    }
}

