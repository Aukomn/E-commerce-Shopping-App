package com.yijiago.ecstore.platform.search.widget;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexWrap;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.gson.Gson;
import com.lxj.xpopup.core.DrawerPopupView;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.search.adapter.FilterAdapter;
import com.yijiago.ecstore.platform.search.bean.AttributeBean;
import com.yijiago.ecstore.platform.search.bean.AttributeData;
import com.yijiago.ecstore.platform.search.bean.CloneListBean;
import com.yijiago.ecstore.platform.search.bean.FilterBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.widget.recyclerView.itementity.SectionEntityImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Description: 自定义抽屉弹窗
 * Create by dance, at 2018/12/20
 */
public class CustomDrawerPopupView extends DrawerPopupView implements View.OnClickListener{

    TextView reset;
    TextView confirm;
    RecyclerView recyclerView;
    FilterAdapter adapter;
    Map<String,String> map = new HashMap<>();
    private List<SectionEntityImpl<FilterBean>> list;
    private GoodsSearchBean searchResult;
    private String min = "";
    private String max = "";
    OnConfirmListener onConfirmListener;
    OnConfirmListener2 onConfirmListener2;

    public CustomDrawerPopupView(@NonNull Context context) {
        super(context);
        reset = findViewById(R.id.reset);
        confirm = findViewById(R.id.confirm);
        reset.setOnClickListener(this);
        confirm.setOnClickListener(this);
        recyclerView = findViewById(R.id.recyclerView);
        adapter = new FilterAdapter(null);
        recyclerView.setLayoutManager(new FlexboxLayoutManager(getContext(), FlexDirection.ROW, FlexWrap.WRAP));
        recyclerView.setAdapter(adapter);
        adapter.setOnItemSelectListener(new FilterAdapter.OnItemSelectListener() {
            @Override
            public void select(FilterBean bean) {
                Log.e("szfdzf",bean.toString());
                bean.parent.updateSelectName(bean.name);
                if (map.containsKey(bean.type)){
                    String string = map.get(bean.type);
                    String[] ids = string.split(",");
                    int index = -1;
                    for (int i = 0; i < ids.length; i++) {
                        if (ids[i].equals(String.valueOf(bean.id))){
                            index = i;
                            ids[i] = "";
                        }
                    }
                    if (index > -1){
                        String sn = "";
                        boolean first = true;
                        for (String id : ids) {
                            if (!TextUtils.isEmpty(id)){
                                if (first){
                                    first = false;
                                    sn = id;
                                }else {
                                    sn += ","+id;
                                }
                            }
                        }
                        string = sn;
                    }else {
                        string = TextUtils.isEmpty(string) ? String.valueOf(bean.id) : string+","+bean.id;
                    }
                    map.put(bean.type,string);
                }else {
                    map.put(bean.type,String.valueOf(bean.id));
                }
                Log.e("szfdzf",map.toString());
                adapter.notifyDataSetChanged();
            }

            @Override
            public void expand(SectionEntityImpl<FilterBean> entity) {
                FilterBean bean = entity.t;
                int index = list.indexOf(entity);
                if (bean.isExpand){
                    for (int i = 0; i < bean.child.size(); i++) {
                        list.remove(index +1);
                    }
                    bean.isExpand = false;
                }else {
                    for (int i = 0; i < bean.child.size(); i++) {
                        list.add(index+1+i,new SectionEntityImpl<>(bean.child.get(i)));
                    }
                    bean.isExpand = true;
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void minPriceChange(String minPrice) {
                min = minPrice;
                if (!TextUtils.isEmpty(min)) {
                    map.put(FilterBean.PRICE_FILTER, min + "," + max);
                }else {
                    map.put(FilterBean.PRICE_FILTER, "");
                }
            }

            @Override
            public void maxPriceChange(String maxPrice) {
                max = maxPrice;
                if (!TextUtils.isEmpty(min)) {
                    map.put(FilterBean.PRICE_FILTER, min + "," + max);
                }else {
                    map.put(FilterBean.PRICE_FILTER, "");
                }
            }
        });
    }

    public void setList(List<SectionEntityImpl<FilterBean>> list){
        this.list = list;
        adapter.setNewData(list);
    }

    public void setList2(List<SectionEntityImpl<FilterBean>> list,Map<String,String> map){
        this.list = list;
        this.map = map;
        adapter.setNewData(list);
    }

    public void setOnConfirmListener(OnConfirmListener onConfirmListener) {
        this.onConfirmListener = onConfirmListener;
    }

    public void setOnConfirmListener(OnConfirmListener2 onConfirmListener2) {
        this.onConfirmListener2 = onConfirmListener2;
    }

    @Override
    protected int getImplLayoutId() {
        return R.layout.custom_drawer_popup;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()){
            case R.id.reset:
                map.clear();
                min = "";
                max = "";
                setData(searchResult,true);
                break;
            case R.id.confirm:
                if (onConfirmListener != null)onConfirmListener.confirm(map);
                if (onConfirmListener2 != null)onConfirmListener2.confirm(map,list);
                dismiss();
            break;
        }

    }

    public void setData(GoodsSearchBean searchResult,boolean isReset) {
        if (this.searchResult != null && !isReset)return;
        this.searchResult = searchResult;
        //折扣与服务
        List<SectionEntityImpl<FilterBean>> list = new ArrayList<>();
        FilterBean bean = new FilterBean(FilterBean.CATEGORY_FILTER,"0","折扣与服务");
        FilterBean bean1 = new FilterBean(FilterBean.CATEGORY_FILTER,"1","免邮");
        FilterBean bean2 = new FilterBean(FilterBean.CATEGORY_FILTER,"2","联盛团");
        FilterBean bean3 = new FilterBean(FilterBean.CATEGORY_FILTER,"3","秒杀");
        FilterBean bean4 = new FilterBean(FilterBean.CATEGORY_FILTER,"4","积分商品");
        FilterBean bean5 = new FilterBean(FilterBean.CATEGORY_FILTER,"5","可用联盛卡券");
        bean1.parent = bean;
        bean2.parent = bean;
        bean3.parent = bean;
        bean4.parent = bean;
        bean5.parent = bean;
        bean.child.add(bean1);
        bean.child.add(bean2);
        bean.child.add(bean3);
        bean.child.add(bean4);
        bean.child.add(bean5);

        FilterBean priceBean = new FilterBean(FilterBean.PRICE_FILTER,"0","价格区间");

        list.add(new SectionEntityImpl<>(true,"折扣与服务",bean));
        list.add(new SectionEntityImpl<>(bean1));
        list.add(new SectionEntityImpl<>(bean2));
        list.add(new SectionEntityImpl<>(bean3));
        list.add(new SectionEntityImpl<>(bean4));
        list.add(new SectionEntityImpl<>(bean5));
        list.add(new SectionEntityImpl<>(true,"价格区间",priceBean));

        //品牌
        FilterBean brandBean = new FilterBean(FilterBean.BRAND_FILTER,"0","品牌");
        if(searchResult.getBrandResult() != null && !searchResult.getBrandResult().isEmpty()){
            list.add(new SectionEntityImpl<>(true,"品牌",brandBean));
        }
        for (GoodsSearchBean.BrandResult brandResult : searchResult.getBrandResult()) {
            FilterBean brand = new FilterBean(FilterBean.BRAND_FILTER,String.valueOf(brandResult.getId()),brandResult.getName());
            brand.parent = brandBean;
            brandBean.child.add(brand);
            list.add(new SectionEntityImpl<>(brand));
        }

        //分类
        FilterBean navCategoryBean = new FilterBean(FilterBean.BRAND_FILTER,"0","分类");
        if(searchResult.getNavCategoryTreeResult() != null && !searchResult.getNavCategoryTreeResult().isEmpty()){
            list.add(new SectionEntityImpl<>(true,"分类",navCategoryBean));
        }
        for (GoodsSearchBean.NavCategoryTreeResult navCategoryTreeResult : searchResult.getNavCategoryTreeResult()) {
            FilterBean brand = new FilterBean(FilterBean.CATEGORY_FILTER,String.valueOf(navCategoryTreeResult.getId()),navCategoryTreeResult.getName());
            brand.parent = navCategoryBean;
            navCategoryBean.child.add(brand);
            list.add(new SectionEntityImpl<>(brand));
        }

        //属性
        /*for (AttributeData attributeData : searchResult.getAttributeResult()) {
            FilterBean attrBean = new FilterBean(FilterBean.ATTRIBUTE_FILTER,"0",attributeData.getName());
            list.add(new SectionEntityImpl<>(true,attributeData.getName(),attrBean));
            for (AttributeBean value : attributeData.getAttributeValues()) {
                FilterBean attr = new FilterBean(FilterBean.ATTRIBUTE_FILTER,value.getCode(),value.getValue());
                attr.parent = attrBean;
                attrBean.child.add(attr);
                list.add(new SectionEntityImpl<>(attr));
            }
        }*/
        setList(list);
    }

    public interface OnConfirmListener{
        void confirm(Map<String,String> map);
    }

    public interface OnConfirmListener2{
        void confirm(Map<String,String> map, List<SectionEntityImpl<FilterBean>> list);
    }
}