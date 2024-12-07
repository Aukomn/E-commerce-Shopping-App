package cn.walmart.app.platform.home.provider;



import cn.walmart.app.LinkDataUtil;
import cn.walmart.app.R;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.sobot.chat.widget.horizontalgridpage.SpaceItemDecoration;
import com.sobot.chat.widget.horizontalgridpage.SpaceItemDecoration2;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.adapter.MainNavAdapter;
import cn.walmart.app.platform.home.bean.LinkBean;
import cn.walmart.app.platform.home.bean.ListBean;
import cn.walmart.app.platform.home.bean.MainNavAdapterBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.RefBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.utils.ColorUtil;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

/**
 * 首页金刚区组件（大金刚+小金刚）
 */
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
        String pageBgColor = item.getModuleListBean().getPageBgColor();
        if(!StringUtil.isEmpty(pageBgColor)) {
            //helper.setBackgroundColor(R.id.ly_func_bg, Color.parseColor(pageBgColor));
        }
        LinearLayout llView = helper.getView(R.id.llMainNav);
        RelativeLayout rlHeadView = helper.getView(R.id.rlHeadView);
        RelativeLayout ly_nav = helper.getView(R.id.ly_nav);
        ImageView ivBg = helper.getView(R.id.iv_navigation_bg);
        RecyclerView rvBig = helper.getView(R.id.rv_big_function);
        RecyclerView rvSmall = helper.getView(R.id.rv_small_function);
        TemplateVariableBean data = item.getModuleListBean().getTemplateVariable();
        //获取整体主题样式
        int bgMarginTop = Integer.parseInt(data.getMarginTop());
        int bgMarginBottom = Integer.parseInt(data.getMarginBottom());
        int bgMarginHor = Integer.parseInt(data.getPageMargin());//左右边距
        int bgStyle = data.getBgStyle();
        ViewGroup.MarginLayoutParams bgLayoutParams = (ViewGroup.MarginLayoutParams) llView.getLayoutParams();
        if (bgMarginHor > 0){
            bgLayoutParams.leftMargin = ScreenUtil.px2dp(bgMarginHor);
            bgLayoutParams.rightMargin = ScreenUtil.px2dp(bgMarginHor);
        }
        if (bgMarginTop > 0){
            bgLayoutParams.topMargin = ScreenUtil.px2dp(bgMarginTop);
        }
        if (bgMarginBottom > 0){
            bgLayoutParams.bottomMargin = ScreenUtil.px2dp(bgMarginBottom);
        }
        if (bgStyle == 2){
            String bgImg = data.getBgImg();
            Glide.with(mContext).load(bgImg).into(ivBg);
        }else {
            String bgColor = data.getBgColor();
            if (bgColor.contains("linear-gradient")){
                Drawable drw = ColorUtil.parseLinearGradient(bgColor);
                Glide.with(mContext).load(drw).into(ivBg);
            }else {
                int c = ColorUtil.hex2Int(bgColor, Color.parseColor("#fff"));
                Glide.with(mContext).load(c).into(ivBg);
            }

        }
        //是否显示卡片头
        boolean isShowHead = data.isShowPageHeader();
        if (isShowHead){
            rlHeadView.setVisibility(View.VISIBLE);
        }else {
            rlHeadView.setVisibility(View.GONE);
            RelativeLayout.LayoutParams rlm = (RelativeLayout.LayoutParams) ly_nav.getLayoutParams();
            rlm.setMargins(0,0,0,0);
            ly_nav.setLayoutParams(rlm);
        }
        //获取字体数据
        String fontColor = data.getColor();
        int fontSize = data.getFontSize()/2;
        //遍历处理数据
        if (data.getList()!= null && data.getList().size()>0){
            llView.setVisibility(View.VISIBLE);
            int row = data.getRow();
            if(data.isShowAtom()){
                row--;
            }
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
                    if (bean != null && bean.getImg()!= null  && !bean.getImg().isEmpty() && bean.getOpen()){
                        MainNavAdapterBean b = new MainNavAdapterBean();
                        b.setName(bean.getName());
                        b.setIcon(bean.getImg());
                        b.setLink(bean.getLink());
                        b.setShowMark(bean.isShowMark());
                        b.setMarkTitle(bean.getMarkTitle());
                        b.setMarkColor(bean.getMarkColor());
                        b.setMarkImg(bean.getMarkImg());
                        if (!TextUtils.isEmpty(fontColor)){
                            b.setFontColor(fontColor);
                        }
                        if (fontSize > 0){
                            b.setFontSize(fontSize);
                        }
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
//            bigList = setNavList(13);
//            smallList = setNavList(4);
            int clo = bigList.size() / row;
            if (bigList.size()>0){
                rvBig.setVisibility(View.VISIBLE);
                MainNavAdapter bigAdapter;
                if (row > 1){
                    if (bigList.size() % row > 0){
                        clo++;
                    }
                    if (clo>5){//横向滑动
                        rvBig.setLayoutManager(new GridLayoutManager(mContext,row,RecyclerView.HORIZONTAL,false));
                        bigAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav3);

                        int c = (bigList.size()-1) / row +1;//列数
                        int start = -1;
                        // 进行转换并输出
                        ArrayList<List<MainNavAdapterBean>> bigListMap = new ArrayList();
                        for (int r = 1; r <= row; r++) {
                            ArrayList<MainNavAdapterBean> list = new ArrayList();
                            for (int index = 0; index < bigList.size(); index++) {
                                if (index > start && index < r * c){
                                    start = index;
                                    list.add(bigList.get(index));
                                }
                            }
                            bigListMap.add(list);
                        }
                        bigList.clear();
                        for (int cl = 0;cl < c;cl++){
                            for (int m = 0;m<bigListMap.size();m++){
                                List<MainNavAdapterBean> rowList = bigListMap.get(m);
                                int index = cl;
                                if (cl > rowList.size()){
                                    index = rowList.size()-1;
                                }
                                if(rowList.size() > index){
                                    bigList.add(rowList.get(index));
                                }

                            }
                        }
                    }else{//均分
                        rvBig.setLayoutManager(new GridLayoutManager(mContext,clo));
                        bigAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav);
                    }
                }else {
                    if (clo>5){//横向滑动
                        rvBig.setLayoutManager(new LinearLayoutManager(mContext,RecyclerView.HORIZONTAL,false));
                        bigAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav2);
                    }else {//整屏均分
                        rvBig.setLayoutManager(new GridLayoutManager(mContext,bigList.size()));
                        bigAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav);
                    }
                }
                rvBig.setAdapter(bigAdapter);
                bigAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
                    MainNavAdapterBean bean = bigAdapter.getData().get(i);
                    LinkDataUtil.setLinkClick(mFragment,bean.getLink());
                });
                bigAdapter.setNewData(bigList);
            }else {
                rvBig.setVisibility(View.GONE);
            }

            //设置小金刚区数据
            if (smallList.isEmpty()){
                rvSmall.setVisibility(View.GONE);
            }else{
                MainNavAdapter smallAdapter;
                rvSmall.setVisibility(View.VISIBLE);
                if (smallList.size() > 5){
                    LinearLayoutManager lm = new LinearLayoutManager(mContext,RecyclerView.HORIZONTAL,false);
                    rvSmall.setLayoutManager(lm);
                    smallAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav_small2);
                }else{
                    StaggeredGridLayoutManager lm = new StaggeredGridLayoutManager(smallList.size(), StaggeredGridLayoutManager.VERTICAL);
                    rvSmall.setLayoutManager(lm);
                    smallAdapter = new MainNavAdapter(R.layout.item_widgets_main_nav_small);
                }
                rvSmall.setAdapter(smallAdapter);
                smallAdapter.setNewData(smallList);
                smallAdapter.setOnItemClickListener((baseQuickAdapter, view, i) -> {
                    MainNavAdapterBean bean = smallAdapter.getData().get(i);
                    LinkDataUtil.setLinkClick(mFragment,bean.getLink());
                });
            }

        }else {
            llView.setVisibility(View.GONE);
        }
    }

    private ArrayList<MainNavAdapterBean> setNavList(int size){
        ArrayList<MainNavAdapterBean> list = new ArrayList<>();
        for (int i = 0; i < size;i++){
            MainNavAdapterBean b = new MainNavAdapterBean();
            b.setName("name"+i);
            b.setIcon("");
            LinkBean l = new LinkBean();
            RefBean r = new RefBean();
            r.setMmpId(2410170000000189L);
            List<RefBean> lf = new ArrayList<>();
            lf.add(r);
            l.setRef(lf);
            b.setLink(l);
            list.add(b);
        }
        return list;
    }
}

