package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageWebpUrl;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSON;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;

import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.home.decoration.base.DecorationSingleAdapter;
import cn.walmart.app.home.decoration.engine.EngineViewHolder;
import cn.walmart.app.wemhome.bean.HeatMapCoordinate;
import cn.walmart.app.wemhome.bean.HeatMapDataBean;
import cn.walmart.app.wemhome.bean.PlatformPageMultiItem;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.wemhome.bean.TemplateVariableBean;
import cn.walmart.app.wemutil.AppCommonValueUtils;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemutil.ScreenUtils;
import cn.walmart.app.wemutil.ToastUtil;
import cn.walmart.app.wemwidget.LinkBean;
/**
 * 热图组件
 */
public class HotPictureAdapter extends DecorationSingleAdapter<PlatformPageMultiItem, EngineViewHolder> {

    public HotPictureAdapter(int viewType) {
        super(viewType);
    }

    @Override
    protected void onBindViewHolder(@NonNull EngineViewHolder holder, @Nullable PlatformPageMultiItem item) {
        LinearLayout llItem = holder.getView(R.id.llItem);
        ImageView ivPic = holder.getView(R.id.ivPic);
        ReleasePageBean.ModuleListBean module = item.getModuleListBean();
        TemplateVariableBean temp = module.getTemplateVariable();
        final String bgimgUrl = temp.getSrc();
        List<String> listOfStrings = temp.getList();
        List<HeatMapDataBean> heatMapDataList = new ArrayList<>();
        if (!listOfStrings.isEmpty()) {
            for (String obj : listOfStrings) {
                HeatMapDataBean bean = JSON.parseObject(obj, HeatMapDataBean.class);
                heatMapDataList.add(bean);
            }
        }
        int bgMarginTop = Integer.parseInt((TextUtils.isEmpty(temp.getMarginTop())) ? "0" : temp.getMarginTop());
        int bgMarginBottom = Integer.parseInt((TextUtils.isEmpty(temp.getMarginBottom())) ? "0" : temp.getMarginBottom());
        int bgMarginHor = Integer.parseInt((TextUtils.isEmpty(temp.getPageMargin())) ? "0" : temp.getPageMargin());//左右边距
        llItem.setPadding(0, ScreenUtil.dp2px(bgMarginTop), 0, ScreenUtil.dp2px(bgMarginBottom));
        int screenWidth = ScreenUtils.getScreenWidth();
//        int itemWidth = screenWidth - ScreenUtils.dp2px(bgMarginHor*2);
        int itemWidth = screenWidth - ScreenUtils.dp2px(16);
        if (temp.getWidth() > 0 && temp.getHeight() > 0) {
            int width = temp.getWidth();
            int height = temp.getHeight();
            ViewGroup.LayoutParams params2 = ivPic.getLayoutParams();
            params2.width = LinearLayout.LayoutParams.MATCH_PARENT;
            params2.height = itemWidth * height / width;
            ivPic.setLayoutParams(params2);
            Glide.with(getContext()).load(AppCommonValueUtils.bigWebpImageUrl(bgimgUrl)).centerCrop().into(ivPic);
        } else {
            Glide.with(getContext()).asBitmap().load(AppCommonValueUtils.bigWebpImageUrl(bgimgUrl)).into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                    int width = resource.getWidth();
                    int height = resource.getHeight();
                    ViewGroup.LayoutParams params2 = ivPic.getLayoutParams();
                    params2.width = LinearLayout.LayoutParams.MATCH_PARENT;
                    params2.height = itemWidth * height / width;
                    ivPic.setLayoutParams(params2);
                    Glide.with(getContext()).load(AppCommonValueUtils.bigWebpImageUrl(bgimgUrl)).centerCrop().into(ivPic);
                }
            });
        }
        ivPic.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_UP:
                    onSingleTop(ivPic, event, heatMapDataList);//自定义方法onSingleTop
                    break;
                default:
                    break;
            }
            return true;
        });
    }

    private void onSingleTop(ImageView iv, MotionEvent event, List<HeatMapDataBean> heatMapDataList) {
        // 获取触摸点的坐标 x, y
        float x = event.getX();
        float y = event.getY();
        // 目标点的坐标
        float[] dst = new float[2];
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
        List<HeatMapCoordinate> heatMapCoordinatesList = getCoordinateList(iv, heatMapDataList);
        LinkBean link = null;
        for (HeatMapCoordinate heatMapCoordinate : heatMapCoordinatesList) {
            if ((heatMapCoordinate.getX2() >= dstX && dstX >= heatMapCoordinate.getX1()) && (heatMapCoordinate.getY2() >= dstY && dstY >= heatMapCoordinate.getY1())) {
                if (heatMapCoordinate.isOpen()) {
                    link = heatMapCoordinate.getLink();
                } else {
                    ToastUtil.alert(getContext(), "商品已抢光");
                }
            }
        }
        if (link != null) {
            // TODO: 2025/1/16 点击跳转
            //LinkDataUtil.setLinkClick(mFragment,link);
            addClickEvent(null,link,0);
        }

    }

    /**
     * 获取点击区域
     */
    public List<HeatMapCoordinate> getCoordinateList(ImageView imageView, List<HeatMapDataBean> heatMapDataList) {
        List<HeatMapCoordinate> heatMapCoordinatesList = new ArrayList<>();
        for (HeatMapDataBean heatMapDataBean : heatMapDataList) {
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


    @NonNull
    @Override
    protected EngineViewHolder onCreateViewHolder(@NonNull Context context, @NonNull ViewGroup viewGroup, int viewType) {
        return new EngineViewHolder(R.layout.wem_widgets_hot_picture, viewGroup);
    }

}
