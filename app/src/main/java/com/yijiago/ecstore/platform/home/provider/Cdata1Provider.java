package com.yijiago.ecstore.platform.home.provider;


import android.graphics.Color;
import android.util.Log;
import android.widget.ImageView;


import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.CubeBean;
import com.yijiago.ecstore.platform.home.bean.Link;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.utils.ImageLoaderUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.WidgetsSkipHelper;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;


//魔方1
public class Cdata1Provider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    //背景色
    String pageBgColor;
    private boolean showChoice;
    private boolean showYun;

    public Cdata1Provider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }
    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_CDATA_1;
    }

    @Override
    public int layout() {
        return R.layout.home_cube_1;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        pageBgColor = item.getModuleListBean().getPageBgColor();
        showChoice = item.getModuleListBean().getShowChoice();
        showYun = item.getModuleListBean().getShowYun();
        if(!StringUtil.isEmpty(pageBgColor)) {
            helper.setBackgroundColor(R.id.ly_cube_1_bg, Color.parseColor(pageBgColor));
        }
        final int typeIndex = item.getModuleListBean().getTemplateVariable().getLayout();
        int a = item.getModuleListBean().getTemplateVariable().getCdata().getChildren().size();
        final List<CubeBean.Children> children = new ArrayList<>();
        for (int i = 0; i < a; i++) {
            List<CubeBean.Children> childrenBean = item.getModuleListBean().getTemplateVariable().getCdata().getChildren().get(i).getChildren();
            if(childrenBean != null && childrenBean.size() > 0){
                children.addAll(childrenBean);
            }else {
                children.add(item.getModuleListBean().getTemplateVariable().getCdata().getChildren().get(i));
            }
        }

        int imgSize = 0;// 不同类型对应图片数量
        if (typeIndex == 0) {
            imgSize = 2;
        } else if (typeIndex == 1) {
            imgSize = 3;
        } else if (typeIndex == 2) {
            imgSize = 3;
        } else if (typeIndex == 3) {
            imgSize = 3;
        } else if (typeIndex == 4) {
            imgSize = 3;
        } else if (typeIndex == 5) {
            imgSize = 5;
        } else if (typeIndex == 6) {
            imgSize = 4;
        } else if (typeIndex == 7) {
            imgSize = 4;
        } else if (typeIndex == 8) {
            imgSize = 4;
        } else if (typeIndex == 9) {
            imgSize = 4;
        } else if (typeIndex == 10) {
            imgSize = 10;
        }

        for (int i = 0; i < imgSize; i++) {
            ImageView imageView = null;
            if (i == 0) {
                imageView = helper.getView(R.id.iv_0);
            } else if (i == 1) {
                imageView = helper.getView(R.id.iv_1);
            } else if (i == 2) {
                imageView = helper.getView(R.id.iv_2);
            } else if (i == 3) {
                imageView = helper.getView(R.id.iv_3);
            } else if (i == 4) {
                imageView = helper.getView(R.id.iv_4);
            } else if (i == 5) {
                imageView = helper.getView(R.id.iv_5);
            } else if (i == 6) {
                imageView = helper.getView(R.id.iv_6);
            } else if (i == 7) {
                imageView = helper.getView(R.id.iv_7);
            } else if (i == 8) {
                imageView = helper.getView(R.id.iv_8);
            } else if (i == 9) {
                imageView = helper.getView(R.id.iv_9);
            }

            if (i >= children.size()) {
                break;
            }
            CubeBean.Children childrenItem = children.get(i);
            imageView.setOnClickListener(v -> {
                WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                Link link = childrenItem.getLink();
                link.setShowChoice(showChoice);
                link.setShowYun(showYun);
                widgetsSkipHelper.skipFragment(link);
            });

            //Glide.with(mFragment).load(childrenItem.getImgUrl()).into(imageView);
            //ImageLoaderUtil.displayRoundImage(imageView, childrenItem.getImgUrl(), 12);
            RoundedCorners roundedCorners = new RoundedCorners(12);//圆角为12
            RequestOptions options = RequestOptions.bitmapTransform(roundedCorners);
            Glide.with(mFragment).load(childrenItem.getImgUrl()).apply(options).into(imageView);
        }
    }

}
