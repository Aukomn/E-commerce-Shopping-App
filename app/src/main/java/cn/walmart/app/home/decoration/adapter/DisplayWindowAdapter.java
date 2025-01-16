package cn.walmart.app.home.decoration.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSON;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.wemhome.bean.HeatMapDataBean;
import cn.walmart.app.wemhome.bean.MagicCubesBean;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemutil.ScreenUtil;

public class DisplayWindowAdapter extends DecorationSingleAdapter<PlatformPageMultiItem, EngineViewHolder> {
    private List<GoodModuleDataBean.ListObj> mGoodsList;
    public DisplayWindowAdapter(int viewType,List<GoodModuleDataBean.ListObj> goodsList) {
        super(viewType);
        mGoodsList = goodsList;
    }

    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder holder, @Nullable PlatformPageMultiItem item) {
        if (mGoodsList != null && mGoodsList.size() > 4){//最少需要4个商品
            ReleasePageBean.ModuleListBean module = item.getModuleListBean();
            TemplateVariableBean temp = module.getTemplateVariable();
            int moduleType = temp.getStyle();
            //处理数据，分成相应类型的数量
            List<MagicCubesBean> magicCubes = temp.getMagicCubes();
            HashMap<Integer, List<GoodModuleDataBean.ListObj>> map = new HashMap<>();
            int index = -1;
            for (GoodModuleDataBean.ListObj obj : mGoodsList) {
                int i = Integer.parseInt(obj.getIndex());
                if (i == index) {
                    map.get(i).add(obj);
                } else {
                    List<GoodModuleDataBean.ListObj> listData = new ArrayList<>();
                    listData.add(obj);
                    map.put(i, listData);
                }
                index = i;
            }
            LinearLayout llItem = holder.getView(R.id.llItem);

            llItem.removeAllViews();
            int radiusStyle = temp.getRadiusStyle();
            float radius = temp.getRadius();
            String pageMargin = temp.getPageMargin();
            String marginTop = temp.getMarginTop();
            String marginBottom = temp.getMarginBottom();
            int bgMarginTop = Integer.parseInt((TextUtils.isEmpty(marginTop)) ? "0" : marginTop);
            int bgMarginBottom = Integer.parseInt((TextUtils.isEmpty(marginBottom)) ? "0" : marginBottom);
            llItem.setPadding(0, ScreenUtil.dp2px(bgMarginTop), 0, ScreenUtil.dp2px(bgMarginBottom));
            //int bgMarginHor = Integer.parseInt((TextUtils.isEmpty(pageMargin))? "0":pageMargin);//左右边距
            int bgMarginHor = 16;//左右边距

        }
    }

    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return new EngineViewHolder(R.layout.wem_widgets_display_window, viewGroup);
    }

}
