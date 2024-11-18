package com.yijiago.ecstore.platform.home.provider;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.platform.home.adapter.CmsHomeAdapter;
import com.yijiago.ecstore.platform.home.bean.Link;
import com.yijiago.ecstore.platform.home.bean.LinkBean;
import com.yijiago.ecstore.platform.home.bean.ListBean;
import com.yijiago.ecstore.platform.home.bean.NavigationBean;
import com.yijiago.ecstore.platform.home.bean.PlatformPageMultiItem;
import com.yijiago.ecstore.platform.home.bean.ReleasePageBean;
import com.yijiago.ecstore.platform.home.bean.TemplateVariableBean;
import com.yijiago.ecstore.platform.membercode.mode.PaymentChannelVO;
import com.yijiago.ecstore.utils.ColorUtil;
import com.yijiago.ecstore.utils.ScreenUtil;
import com.yijiago.ecstore.utils.StringUtil;
import com.yijiago.ecstore.utils.WidgetsSkipHelper;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;
import com.youth.banner.Banner;
import com.youth.banner.adapter.BannerAdapter;
import com.youth.banner.indicator.CircleIndicator;
import com.youth.banner.indicator.RoundLinesIndicator;

import java.util.ArrayList;
import java.util.List;


//首页挂件--功能导航
public class FuncBannerProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    //图片导航文字统一颜色定义
    private String sizeColor;
    //背景色
    String pageBgColor;
    private boolean showChoice;
    private boolean showYun;

    public FuncBannerProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_FUNC_BANNER;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_function;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        List<String> listOfStrings = module.getTemplateVariable().getList();
        List<ListBean> listOfBeans = new ArrayList<>();
        if (!listOfStrings.isEmpty()) {
            String jsonString = listOfStrings.get(0); // 获取第一个（大金刚数据）
            // 直接解析为JSONArray，然后转换为List<ListBean>
            JSONArray jsonArray = JSON.parseArray(jsonString);
            for (Object obj : jsonArray) {
                ListBean bean = JSON.parseObject(obj.toString(), ListBean.class);
                listOfBeans.add(bean);
            }
        }
        List<ListBean> listOfBeansSmall = new ArrayList<>();
        /*if (!listOfStrings.isEmpty() && listOfStrings.size() > 1) {
            String jsonString = listOfStrings.get(1); // 获取第二个（小金刚数据）
            // 直接解析为JSONArray，然后转换为List<ListBean>
            JSONArray jsonArray = JSON.parseArray(jsonString);
            for (Object obj : jsonArray) {
                ListBean bean = JSON.parseObject(obj.toString(), ListBean.class);
                listOfBeansSmall.add(bean);
            }
            RecyclerView smallRv = helper.getView(R.id.rv_small_function);
            FunctionSmallItemAdapter functionSmallItemAdapter = new FunctionSmallItemAdapter(listOfBeansSmall);
            smallRv.setAdapter(functionSmallItemAdapter);
        }*/


        //TemplateVariableBean templateVariableBean = module.getTemplateVariable();
        //List<NavigationBean> navigation = module.getTemplateVariable().getNavigation();
        //int selected = templateVariableBean.getSelected();
        //int selectedStyle = templateVariableBean.getSelectedStyle();
        //不知道参数含义，先写死成原来的布局
        int selected = 2;
        int selectedStyle = 2;
        //只做了4种情况，11,12,21,22(selected=3时,也就是一行x个，默认的是显示5个，所以下面的判断有峨眉问题)

        //显示几屏
        int pageCount = 0;
        //一屏显示几个
        int pageNumCount = (selected == 1 ? 4 * selectedStyle : 5 * selectedStyle);
        //一行显示几个
        int numCount = (selected == 1 ? 4 : 5);
        if (listOfBeans != null) {
            final int size = listOfBeans.size();
            final int i = size / pageNumCount;
            final int i1 = (size % pageNumCount) == 0 ? 0 : 1;
            pageCount = i + i1;
        }
        // 每页pageNumCount个 Item, 超过pageNumCount个进行拆分，
        final ArrayList<List<ListBean>> funcsList = new ArrayList<>();
        Log.v("acc", "funcsList==" + funcsList.size());
        for (int i = 0; i < pageCount; i++) {
            final int start = i * pageNumCount;
            final int end = Math.min((i + 1) * pageNumCount, listOfBeans.size());
            final List<ListBean> funcPagerList = listOfBeans.subList(start, end);

            funcsList.add(funcPagerList);
        }
        Banner navigationFuncLy = helper.getView(R.id.ly_navigator_function);
        navigationFuncLy.setIndicator(new RoundLinesIndicator(mContext));
        navigationFuncLy.setAdapter(new NavigationPagerAdapter(funcsList, pageCount > 1, numCount));
        BannerAdapter adapter = navigationFuncLy.getAdapter();
        if (adapter == null) {
            navigationFuncLy.setAdapter(new NavigationPagerAdapter(funcsList, pageCount > 1, numCount));
        } else {
            adapter.setDatas(funcsList);
        }

    }

    class NavigationPagerAdapter extends BannerAdapter<List<ListBean>, BaseViewHolderExt> {

        private boolean hasMultiPage;// 控制指示器padding
        private int numCount;//一行显示几个

        public NavigationPagerAdapter(List<List<ListBean>> datas, boolean hasMultiPage, int numCount) {
            super(datas);
            this.hasMultiPage = hasMultiPage;
            this.numCount = numCount;
        }

        @Override
        public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
            final View view = View.inflate(mContext,
                    R.layout.fragment_new_home_navigation_function, null);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            view.setLayoutParams(params);

            return new BaseViewHolderExt(view);
        }

        @Override
        public void onBindView(BaseViewHolderExt holder, List<ListBean> data, int position, int size) {

            final BaseQuickAdapter<ListBean, BaseViewHolderExt> funcItemAdapter = new BaseQuickAdapter<ListBean, BaseViewHolderExt>(
                    R.layout.fragment_new_home_navigation_function_item, data) {
                @Override
                protected void convert(@NonNull BaseViewHolderExt helper, ListBean item) {
                    try {
                        helper.loadImage(R.id.iv_func_icon, mContext, item.getImg())
                                .setText(R.id.tv_func_name, item.getName())
                                .setOnClickListener(R.id.ly_item, view -> {
                                    WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                                    LinkBean link = item.getLink();
                                    //widgetsSkipHelper.skipFragment(link);
                                });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };

            RecyclerView functionsRV = holder.getView(R.id.rv_functions);
            GridLayoutManager layoutManager = new GridLayoutManager(mContext, numCount);
            layoutManager.setOrientation(GridLayoutManager.VERTICAL);
            functionsRV.setLayoutManager(layoutManager);
            functionsRV.setAdapter(funcItemAdapter);
            functionsRV.setPadding(
                    ScreenUtil.dp2px(12),
                    0,
                    ScreenUtil.dp2px(12),
                    hasMultiPage ? ScreenUtil.dp2px(20) : ScreenUtil.dp2px(8)
            );
        }

    }

    public class FunctionSmallItemAdapter extends BaseQuickAdapter<ListBean, BaseViewHolderExt> {

        public FunctionSmallItemAdapter(@Nullable List<ListBean> data) {
            super(R.layout.fragment_navigation_function_item_small, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, ListBean item) {
            try {
                helper.loadImage(R.id.iv_func_icon, mContext, item.getImg())
                        .setText(R.id.tv_func_name, item.getName())
                        .setOnClickListener(R.id.ly_item, view -> {
                            WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                            LinkBean link = item.getLink();
                            //widgetsSkipHelper.skipFragment(link);
                        });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

}
