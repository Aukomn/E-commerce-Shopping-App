package cn.walmart.app.platform.home.provider;


import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.provider.BaseItemProvider;

import cn.walmart.app.LinkDataUtil;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.HeatMapCoordinate;
import cn.walmart.app.platform.home.bean.HeatMapDataBean;
import cn.walmart.app.platform.home.bean.Link;
import cn.walmart.app.platform.home.bean.LinkBean;
import cn.walmart.app.platform.home.bean.ListBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.platform.home.selectcity.utils.ScreenUtils;
import cn.walmart.app.utils.ScreenUtil;
import cn.walmart.app.utils.StringUtil;
import cn.walmart.app.utils.WidgetsSkipHelper;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.List;

/**
 * 首页热图组件
 * 单图，动态点击区域
 */
public class HeatMapProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private BaseFragment mFragment;
    //背景色
    String pageBgColor;
    private boolean showChoice;
    private boolean showYun;

    public HeatMapProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }
    @Override
    public int viewType() {
        return CmsHomeAdapter.ITEM_HEAT_MAP;
    }

    @Override
    public int layout() {
        return R.layout.provider_widgets_heat_map;
    }

    @Override
    public void convert(BaseViewHolderExt helper, PlatformPageMultiItem data, int position) {
        pageBgColor = data.getModuleListBean().getPageBgColor();
        showChoice = data.getModuleListBean().getShowChoice();
        showYun = data.getModuleListBean().getShowYun();
        ReleasePageBean.ModuleListBean module = data.getModuleListBean();
        TemplateVariableBean temp = module.getTemplateVariable();
        final String bgimgUrl = urlSwitch(temp.getSrc());

        List<String> listOfStrings = temp.getList();
        List<HeatMapDataBean> heatMapDataList = new ArrayList<>();
        if (!listOfStrings.isEmpty()) {
            for (String obj : listOfStrings) {
                HeatMapDataBean bean = JSON.parseObject(obj, HeatMapDataBean.class);
                heatMapDataList.add(bean);
            }
        }
        LinearLayout llView = helper.getView(R.id.ly_nav);
        if(!StringUtil.isEmpty(pageBgColor)) {
            //llView.setBackgroundColor(Color.parseColor(pageBgColor));
        }
        ImageView imageView = helper.getView(R.id.iv_bg);

        int bgMarginTop = Integer.parseInt((TextUtils.isEmpty(temp.getMarginTop()))? "0":temp.getMarginTop());
        int bgMarginBottom = Integer.parseInt((TextUtils.isEmpty(temp.getMarginBottom()))? "0":temp.getMarginBottom());
        int bgMarginHor = Integer.parseInt((TextUtils.isEmpty(temp.getPageMargin()))? "0":temp.getPageMargin());//左右边距
        ViewGroup.MarginLayoutParams bgLayoutParams = (ViewGroup.MarginLayoutParams) llView.getLayoutParams();
        if (bgMarginHor > 0){
            bgLayoutParams.leftMargin = ScreenUtil.dp2px(bgMarginHor);
            bgLayoutParams.rightMargin = ScreenUtil.dp2px(bgMarginHor);
        }
        if (bgMarginTop > 0){
            bgLayoutParams.topMargin = ScreenUtil.dp2px(bgMarginTop);
        }
        /*if (bgMarginBottom > 0){
            bgLayoutParams.bottomMargin = ScreenUtil.dp2px(bgMarginBottom);
        }*/


        int screenWidth = ScreenUtils.getScreenWidth();
        int itemWidth = screenWidth - ScreenUtils.dp2px(bgMarginHor*2);
        Glide.with(mFragment).asBitmap().load(bgimgUrl+"?eo-img.resize=w/"+itemWidth).into(new SimpleTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                int width = resource.getWidth();
                int height = resource.getHeight();
                LinearLayout linearLayout = helper.getView(R.id.ly_nav);
                if (linearLayout != null) {
                   ViewGroup.LayoutParams params =  linearLayout.getLayoutParams();
                    params.width = LinearLayout.LayoutParams.MATCH_PARENT;
                    params.height = itemWidth * height / width;
                    linearLayout.setLayoutParams(params);
                    ViewGroup.LayoutParams params2 =  imageView.getLayoutParams();
                    params2.width = LinearLayout.LayoutParams.MATCH_PARENT;
                    params2.height = itemWidth * height / width;
                    imageView.setLayoutParams(params2);
                    Glide.with(mFragment).load(bgimgUrl).centerCrop().into(imageView);
                }
            }
        });

        imageView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                // TODO Auto-generated method stub
                switch (event.getAction()) {
                    case MotionEvent.ACTION_UP:
                        onSingleTop(imageView,event,heatMapDataList);//自定义方法onSingleTop
                        break;

                    default:
                        break;
                }
                return true;
            }
        });

    }

    /**
     * 获取点击区域
     */
    public List<HeatMapCoordinate> getCoordinateList(ImageView imageView,List<HeatMapDataBean> heatMapDataList){
        List<HeatMapCoordinate> heatMapCoordinatesList = new ArrayList<>();
        for(HeatMapDataBean heatMapDataBean : heatMapDataList){
            double top = heatMapDataBean.getTop();
            double left = heatMapDataBean.getLeft();
            double width = heatMapDataBean.getWidth();
            double height = heatMapDataBean.getHeight();

            //x轴最大值
            int ivX = imageView.getRight();
            //Y轴最大值
            int ivY = imageView.getBottom();
            //范围
            double x1 = ivX * left;
            double x2 = ivX * left + width * ivX;
            double y1 = ivY * top;
            double y2 = ivY * top + height * ivY;

            HeatMapCoordinate heatMapCoordinate = new HeatMapCoordinate();
            heatMapCoordinate.setX1(x1);
            heatMapCoordinate.setX2(x2);
            heatMapCoordinate.setY1(y1);
            heatMapCoordinate.setY2(y2);
            heatMapCoordinate.setOpen(heatMapDataBean.isOpen());
            heatMapCoordinate.setLink(heatMapDataBean.getLink());

            heatMapCoordinatesList.add(heatMapCoordinate);
        }
        return heatMapCoordinatesList;
    }

    private void onSingleTop(ImageView iv,MotionEvent event,List<HeatMapDataBean> heatMapDataList) {
        // TODO Auto-generated method stub
        // 获取触摸点的坐标 x, y
        float x = event.getX();
        float y = event.getY();
        // 目标点的坐标
        float dst[] = new float[2];
        // 获取到ImageView的matrix
        Matrix imageMatrix = iv.getImageMatrix();
        // 创建一个逆矩阵
        Matrix inverseMatrix = new Matrix();
        // 求逆，逆矩阵被赋值
        imageMatrix.invert(inverseMatrix);
        // 通过逆矩阵映射得到目标点 dst 的值
        inverseMatrix.mapPoints(dst, new float[]{x, y});
        // 判断dstX, dstY在Bitmap上的位置即可
        int dstX = (int) dst[0];
        int dstY = (int) dst[1];

        //坐标信息放在点击事件里获取，以免界面没加载好，获取的最大x和y坐标不准(getBottom获得的是0)
        List<HeatMapCoordinate> heatMapCoordinatesList = getCoordinateList(iv,heatMapDataList);
        LinkBean link = null;
        for(HeatMapCoordinate heatMapCoordinate : heatMapCoordinatesList){
            if(heatMapCoordinate.isOpen() && (heatMapCoordinate.getX2() >= dstX && dstX >= heatMapCoordinate.getX1())&&(heatMapCoordinate.getY2() >= dstY && dstY >= heatMapCoordinate.getY1())) {
                WidgetsSkipHelper widgetsSkipHelper = new WidgetsSkipHelper(mFragment);
                link = heatMapCoordinate.getLink();
                /*link.setShowChoice(showChoice);
                link.setShowYun(showYun);
                widgetsSkipHelper.skipFragment(link);*/
            }
        }
        if (link != null){
            LinkDataUtil.setLinkClick(mFragment,link);
        }

    }

    //改变bitmap尺寸的方法
    public static Bitmap zoomImg(Bitmap bm, int newWidth, int newHeight) {
        // 获得图片的宽高
        int width = bm.getWidth();
        int height = bm.getHeight();
        // 计算缩放比例
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        // 取得想要缩放的matrix参数
        Matrix matrix = new Matrix();
        matrix.postScale(scaleWidth, scaleHeight);
        // 得到新的图片
        Bitmap newbm = Bitmap.createBitmap(bm, 0, 0, width, height, matrix, true);
        return newbm;
    }

    public String urlSwitch(String url) {
        if (!url.startsWith("http")) {
            url = "https://" + url;
        }
        return url;
    }
}
