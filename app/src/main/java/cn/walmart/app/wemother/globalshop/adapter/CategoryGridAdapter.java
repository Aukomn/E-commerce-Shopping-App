package cn.walmart.app.wemother.globalshop.adapter;

import android.content.Context;

import androidx.annotation.NonNull;

import com.chad.library.adapter.base.BaseQuickAdapter;
import cn.walmart.app.R;
import cn.walmart.app.wemother.shop.shopdetails.bean.ChildCategoryBean;
import cn.walmart.app.wemwidget.BaseViewHolderExt;

import java.util.ArrayList;

/**
 * ClassName: Category2Adapter
 * Description: 分类商品表格展示
 *
 * @author zhuming
 * @package_name cn.walmart.app.globalshop.adapter
 * @date 2021/7/8 9:53 PM
 */
public class CategoryGridAdapter extends BaseQuickAdapter<ChildCategoryBean.DataBean, BaseViewHolderExt> {
    private final Context mContext;

    public CategoryGridAdapter(Context context, ArrayList<ChildCategoryBean.DataBean> data) {
        super(R.layout.item_home_category_grid, data);
        this.mContext = context;
    }

    @Override
    protected void convert(@NonNull BaseViewHolderExt helper, ChildCategoryBean.DataBean item) {
        helper.loadImage(R.id.iv_goods_cover, mContext, item.getPictureUrl());
        helper.setText(R.id.tv_name, item.getName());
    }
}
