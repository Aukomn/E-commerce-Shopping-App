package com.yijiago.ecstore.platform.goods.adapter;

import android.graphics.Color;
import android.util.Log;
import android.view.View;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseSectionQuickAdapter;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.platform.goods.bean.GuiGeBean;
import com.yijiago.ecstore.platform.goods.bean.GuiGePriceBean;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.widget.recyclerView.itementity.SectionEntityImpl;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 规格适配器
 */
public class CenterGuiGeAdapter extends BaseSectionQuickAdapter<SectionEntityImpl<GuiGeBean>, BaseViewHolderExt> {

    //已经选择的规格数据
    List<GuiGeBean> selectBean = new ArrayList<>();
    //当规格的选择出现变化时回调给pop
    private SelectChange selectChange;
    private Map<String, GuiGePriceBean> mpIdMap = new HashMap<>();
    private Map<String, String> guiGeMap = new HashMap<>();

    public CenterGuiGeAdapter(List<SectionEntityImpl<GuiGeBean>> data) {
        super(R.layout.guige_name, R.layout.guige_title, data);
    }

    public List<GuiGeBean> getSelectBean() {
        return selectBean;
    }

    public CenterGuiGeAdapter setSelectChange(SelectChange selectChange) {
        this.selectChange = selectChange;
        return this;
    }

    public CenterGuiGeAdapter setSelectBean(List<GuiGeBean> selectBean) {
        this.selectBean = selectBean;
        return this;
    }

    public void setMpIdMap(Map<String, GuiGePriceBean> mpIdMap) {
        this.mpIdMap = mpIdMap;
    }

    public void setGuiGeMap(Map<String, String> guiGeMap) {
        this.guiGeMap = guiGeMap;
    }

    @Override
    protected void convertHead(BaseViewHolderExt holder, SectionEntityImpl<GuiGeBean> entity) {
        GuiGeBean bean = entity.t;
        holder.setText(R.id.tv_title, bean.attName);
    }

    @Override
    protected void convert(@NonNull @NotNull BaseViewHolderExt holder, SectionEntityImpl<GuiGeBean> entity) {
        GuiGeBean bean = entity.t;
        holder.setText(R.id.tv_name, bean.attValue);
        holder.setBackgroundRes(R.id.tv_name, bean.isSelect ? R.drawable.bg_ff2942_round2 : R.drawable.bg_f2f2f2_fill_r100);
        holder.setTextColor(R.id.tv_name, bean.isSelect ? Color.parseColor("#FF4050") : Color.parseColor("#666666"));
        holder.setOnClickListener(R.id.tv_name, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                select(bean);
            }
        });
        if(bean.mpId != 0){//单一多规格的时候，直接用bean.noNum判断库存
            if (bean.noNum && bean.mpId != 0) {
                holder.getView(R.id.tv_name).setAlpha(0.36f);
                holder.getView(R.id.tv_name).setClickable(false);
            } else {
                holder.getView(R.id.tv_name).setAlpha(1f);
                holder.getView(R.id.tv_name).setClickable(true);
            }
        } else {
            if (bean.sellOut) {
                holder.getView(R.id.tv_name).setAlpha(0.36f);
                holder.getView(R.id.tv_name).setClickable(false);
            } else {
                holder.getView(R.id.tv_name).setAlpha(1f);
                holder.getView(R.id.tv_name).setClickable(true);
            }
        }
    }

    /**
     * 选择规格或者取消选择
     *
     * @param bean
     */
    private void select(GuiGeBean bean) {
        if (bean.isSelect) {//如果已经选择 再次点击直接取消
            bean.isSelect = false;
            selectBean.remove(bean);
            checkNum(bean);//取消的时候，也要检测一下库存，防止有些不能选中的状态不能恢复
            notifyPop();
            notifyDataSetChanged();
            return;
        }
        //否则进行循环检查同一类型有没有被选中的，并将其取消选择
        for (int i = 0; i < getItemCount(); i++) {
            SectionEntityImpl<GuiGeBean> sectionEntity = getItem(i);
            GuiGeBean item = sectionEntity.t;
            if (!item.isHead) {
                if (item.attName.equals(bean.attName)) {
                    item.isSelect = false;
                    selectBean.remove(item);
                }
            }
        }
        bean.isSelect = true;
        selectBean.add(bean);

        checkNum(bean);//选中的时候，检测一下库存

        notifyPop();
        notifyDataSetChanged();
    }

    private void checkNum(GuiGeBean bean) {
        //查一下库存
        //if(selectBean.size() > 0){        //选中不用>0，有全部取消选中的情况（可以考虑一进来就调用，不用等选中）
            //记录选中的销售属性
            List<String> saleValues =new ArrayList<>();
            for (int i = 0; i < selectBean.size(); i++) {
                if(!"0".equals(selectBean.get(i).attValueId)){
                    saleValues.add(selectBean.get(i).attValueId);
                }
            }
            //创建一个临时选中的销售属性，同一类型如果有选中，需要临时清除掉，再加入那种类型下其他属性来查询
            List<String> saleValuesTemp =new ArrayList<>();
            saleValuesTemp.addAll(saleValues);
            //遍历所有属性（包括isHead）
            for (int i = 0; i < getItemCount(); i++) {
                //定义一个boolean属性，表示遍历到了selectBean里面存在的类型（需要用saleValuesTemp清除，并添加这一类型下的所有属性来检测库存）
                boolean isSelectItem = false;
                SectionEntityImpl<GuiGeBean> sectionEntity = getItem(i);
                GuiGeBean item = sectionEntity.t;
                //遍历销售属性（不包括isHead）
                if(!item.isHead && !"0".equals(item.attValueId)) {
                    //遍历到了点击的那种类型，不用判断，因为不会影响点击的那种类型的库存
                    if (item.attName.equals(bean.attName)) {
                        continue;
                    }
                    //遍历选中的销售属性，临时清除掉同一种类型的属性
                    for (int j = 0; j < selectBean.size(); j++) {
                        if(!"0".equals(selectBean.get(j).attValueId)){
                            if (selectBean.get(j).attNameId == item.attNameId) {
                                isSelectItem = true;
                                saleValuesTemp.remove(selectBean.get(j).attValueId);
                            }
                        }
                    }
                    //如果清除过了，就用saleValuesTemp来检测临时组合的属性
                    if(isSelectItem){
                        //清除过了，加入这个类型下的属性来检测库存
                        saleValuesTemp.add(item.attValueId);
                        String mpKey = getMpKey(saleValuesTemp);
                        //初始值，都是可售的
                        item.sellOut = false;
                        if (guiGeMap.containsKey(mpKey)) {
                            //找到这种组合下的商品ID
                            String mpId = guiGeMap.get(mpKey);
                            if(!StringUtil.isEmpty(mpId) && mpIdMap.size() > 0){
                                GuiGePriceBean guiGePriceBean = mpIdMap.get(mpId);
                                if(guiGePriceBean != null){
                                    //找到这种商品id的库存
                                    if(guiGePriceBean.num == 0){
                                        item.sellOut = true;
                                    }
                                }
                            }
                        }
                        //查完需要去掉这种属性
                        saleValuesTemp.remove(item.attValueId);
                    }else {
                        //同一类型下，没有选中，直接添加属性来查询
                        saleValues.add(item.attValueId);
                        String mpKey = getMpKey(saleValues);
                        //初始值，都是可售的
                        item.sellOut = false;
                        if (guiGeMap.containsKey(mpKey)) {
                            //找到这种组合下的商品ID
                            String mpId = guiGeMap.get(mpKey);
                            if(!StringUtil.isEmpty(mpId) && mpIdMap.size() > 0){
                                GuiGePriceBean guiGePriceBean = mpIdMap.get(mpId);
                                if(guiGePriceBean != null){
                                    //找到这种商品id的库存
                                    if(guiGePriceBean.num == 0){
                                        item.sellOut = true;
                                    }
                                }
                            }
                        }
                        //查完需要去掉这种属性
                        saleValues.remove(item.attValueId);
                    }
                } else {
                    //当isSelectItem为ture,同一类型下选中的属性被清除，再遍历到item.isHead时，重置saleValuesTemp，进入下一个类型的判断
                    saleValuesTemp.clear();
                    saleValuesTemp.addAll(saleValues);
                }
            }
        //}
    }

    /**
     * 通知pop更新数据
     */
    private void notifyPop() {
        if (selectChange != null) {
            int count = 0;
            for (int i = 0; i < getItemCount(); i++) {
                SectionEntityImpl<GuiGeBean> item = getItem(i);
                if (item.isHeader) {
                    count++;
                }
            }
            selectChange.selectChange(selectBean, count == selectBean.size());
        }
    }

    private String getMpKey(List<String> keys) {
        Iterator<String> iterator = guiGeMap.keySet().iterator();
        String mpKey = "";
        while (iterator.hasNext()) {
            String mapKey = iterator.next();
            String[] split = mapKey.split(",");
            boolean isEqual = true;
            if (split.length > 0){
                for (String s : split) {
                    if (!keys.contains(s)) {
                        isEqual = false;
                        break;
                    }
                }
            }else {
                isEqual = false;
            }
            if (isEqual){
                mpKey = mapKey;
            }
        }
        return mpKey;
    }

    public interface SelectChange {
        void selectChange(List<GuiGeBean> selectBean, boolean canBuy);
    }

}
