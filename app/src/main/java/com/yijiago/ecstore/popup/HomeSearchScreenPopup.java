package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.o2ohome.shopdetails.adapter.HomeSearchFilterAdapter;
import com.yijiago.ecstore.platform.search.bean.FilterBean;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.widget.recyclerView.itementity.SectionEntityImpl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import razerdp.basepopup.BasePopupWindow;

public class HomeSearchScreenPopup extends PopupWindow implements View.OnClickListener {

    private RecyclerView recyclerView;
    private HomeSearchFilterAdapter homeSearchFilterAdapter;
    private TextView reset;
    private TextView confirm;
    Map<String,String> map = new HashMap<>();
    private GoodsSearchBean searchResult;
    private List<SectionEntityImpl<FilterBean>> list;
    OnConfirmListener onConfirmListener;
    String navCategoryIds;

    private String min = "";
    private String max = "";

    private View bg_view;

    Context mContext;

    public HomeSearchScreenPopup(Context context, BaseFragment mFragment) {
        super(context);

        this.mContext = context;
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View view = inflater.inflate(R.layout.home_search_screen_popup, null);
        initViews(view);

        //设置SelectPicPopupWindow的View
        this.setContentView(view);

        //设置SelectPicPopupWindow弹出窗体的宽
        this.setWidth(LinearLayout.LayoutParams.MATCH_PARENT);
        //设置SelectPicPopupWindow弹出窗体的高
        this.setHeight(LinearLayout.LayoutParams.WRAP_CONTENT);
        //设置SelectPicPopupWindow弹出窗体可点击
        this.setFocusable(true);
        //设置SelectPicPopupWindow弹出窗体动画效果
        this.setAnimationStyle(R.style.take_photo_anim);
        //实例化一个ColorDrawable颜色为半透明
        ColorDrawable dw = new ColorDrawable(0xb0000000);
        //设置SelectPicPopupWindow弹出窗体的背景
        this.setBackgroundDrawable(dw);
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recycler);
        homeSearchFilterAdapter = new HomeSearchFilterAdapter(null);
        homeSearchFilterAdapter.setOnItemSelectListener(new HomeSearchFilterAdapter.OnItemSelectListener() {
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
                homeSearchFilterAdapter.notifyDataSetChanged();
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
        recyclerView.setLayoutManager(new GridLayoutManager(mContext, 3));
        recyclerView.setAdapter(homeSearchFilterAdapter);
        reset = view.findViewById(R.id.reset);
        confirm = view.findViewById(R.id.confirm);
        bg_view = view.findViewById(R.id.bg_view);
        reset.setOnClickListener(this);
        confirm.setOnClickListener(this);
        bg_view.setOnClickListener(this);
    }


    public void setOnConfirmListener(OnConfirmListener onConfirmListener) {
        this.onConfirmListener = onConfirmListener;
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
                dismiss();
                break;
            case R.id.bg_view:
                dismiss();
                break;
        }
    }

    public void setData(GoodsSearchBean searchResult, boolean isReset) {
        if (this.searchResult != null && !isReset)return;
        this.searchResult = searchResult;
        //折扣与服务
        List<SectionEntityImpl<FilterBean>> list = new ArrayList<>();
        FilterBean bean = new FilterBean(FilterBean.CATEGORY_FILTER,"0","活动促销(多)");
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

        FilterBean priceBean = new FilterBean(FilterBean.PRICE_FILTER,"0","价格区间（元）");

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
        FilterBean navCategoryBean = new FilterBean(FilterBean.BRAND_FILTER,"0","商品分类(多)");
        if(searchResult.getNavCategoryTreeResult() != null && !searchResult.getNavCategoryTreeResult().isEmpty()){
            list.add(new SectionEntityImpl<>(true,"商品分类(多)",navCategoryBean));
        }
        for (GoodsSearchBean.NavCategoryTreeResult navCategoryTreeResult : searchResult.getNavCategoryTreeResult()) {
            FilterBean brand = new FilterBean(FilterBean.CATEGORY_FILTER,String.valueOf(navCategoryTreeResult.getId()),navCategoryTreeResult.getName());
            brand.parent = navCategoryBean;
            navCategoryBean.child.add(brand);
            list.add(new SectionEntityImpl<>(brand));
        }

        list.add(new SectionEntityImpl<>(true,"活动促销(多)",bean));
        list.add(new SectionEntityImpl<>(bean1));
        list.add(new SectionEntityImpl<>(bean2));
        list.add(new SectionEntityImpl<>(bean3));
        list.add(new SectionEntityImpl<>(bean4));
        list.add(new SectionEntityImpl<>(bean5));
        list.add(new SectionEntityImpl<>(true,"价格区间（元）",priceBean));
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

    public void setList(List<SectionEntityImpl<FilterBean>> list){
        this.list = list;
        homeSearchFilterAdapter.setNewData(list);
    }

    public interface OnConfirmListener{
        void confirm(Map<String,String> map);
    }
}
