package cn.walmart.app.widget;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.PopupWindow;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.event.TabSelectEvent;
import cn.walmart.app.o2ohome.shopdetails.adapter.AllKindsTabAdapter;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.mode.ThreeColumnsTitle;
import cn.walmart.app.utils.LogUtils;
import cn.walmart.app.utils.WidgetsSkipHelper;

/**
 * 首页所有频道 tab popuwindow
 *
 */
public class AllkindTabsPopuWinsow {

    private final static String TAG = AllkindTabsPopuWinsow.class.getSimpleName();
    private static PopupWindow popupWindow;
    private RecyclerView rvAllKindsTab;  //  tab列表recyclerView
    private AllKindsTabAdapter mAllKindsAdapter;
    private static Window mWindow;
    private static int curPos;  //  当前已选中位置
    // 创建并配置PopupWindow的方法
    public static void createPopupWindow(Context context, List<ThreeColumnsTitle> allCate, Window window) {
        mWindow = window;
        // 获取窗口的属性对象
        WindowManager.LayoutParams layoutParams = window.getAttributes();
        // 设置透明度，取值范围是0.0f（完全透明）到1.0f（完全不透明），这里设置为0.5f表示半透明，可根据需求调整
//        layoutParams.alpha = 0.5f;
        // 将修改后的属性应用到窗口
        window.setAttributes(layoutParams);
        // 加载布局视图
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View contentView = inflater.inflate(R.layout.layout_all_kind_tabs, null);

        // 创建PopupWindow实例
        popupWindow = new PopupWindow(contentView,  ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        // 设置PopupWindow可获取焦点，以便点击外部可关闭
        popupWindow.setFocusable(true);
        // 设置外部区域可点击
        popupWindow.setOutsideTouchable(true);
        // 设置背景为透明，避免显示异常
        popupWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        // 为PopupWindow添加关闭监听，当关闭时恢复窗口的透明度
//        popupWindow.setOnDismissListener(new PopupWindow.OnDismissListener() {
//            @Override
//            public void onDismiss() {
//                WindowManager.LayoutParams layoutParams = mWindow.getAttributes();
//                layoutParams.alpha = 1.0f;
//                mWindow.setAttributes(layoutParams);
//            }
//        });

        View closeButton = contentView.findViewById(R.id.iv_close);
        if (closeButton!= null) {
            closeButton.setOnClickListener(v -> dismissPopupWindow());
        }

        RecyclerView rvAllKindsTab = contentView.findViewById(R.id.rv_all_tabs);
        rvAllKindsTab.setLayoutManager(new GridLayoutManager(context.getApplicationContext(), 3));

        AllKindsTabAdapter mAllKindsAdapter = new AllKindsTabAdapter(allCate);
        rvAllKindsTab.setAdapter(mAllKindsAdapter);
        for (int i = 0; i < allCate.size(); i++) {
            ThreeColumnsTitle cateInfo = allCate.get(i);
            if(cateInfo.getCheck()){
                curPos = i;
                break;
            }
        }
        mAllKindsAdapter.setOnItemClickListener((baseQuickAdapter, view, selectPos) -> {
            LogUtils.d(TAG, "pos==" + selectPos);
            if(curPos == selectPos){
                return;
            }
            if (!allCate.isEmpty()) {
                for (int j = 0; j < allCate.size(); j++) {
                    ThreeColumnsTitle cateInfo = allCate.get(j);
                    cateInfo.setCheck(j == selectPos);
                }
                EventBus.getDefault().post(new TabSelectEvent(mAllKindsAdapter,TabSelectEvent.EVENT_TYPE_CHANGED,selectPos));
                mAllKindsAdapter.notifyDataSetChanged();
                dismissPopupWindow();
            }
        });
        contentView.findViewById(R.id.empty_area).setOnClickListener(v -> popupWindow.dismiss());
    }

    //  刷新页签 tab数据
    public void refreshThreeColumns(ThreeColumnsTitle cate,List<ThreeColumnsTitle> allCates) {
        if (allCates!=null && !allCates.isEmpty()) {
            for (int i = 0; i < allCates.size(); i++) {
                final ThreeColumnsTitle cateInfo = allCates.get(i);
                String title = cateInfo.getTitle();
                cateInfo.setCheck(cate.getTitle().equals(title));
            }
            mAllKindsAdapter.notifyDataSetChanged();
        }
    }

    public static boolean isShowing(){
        return popupWindow != null && popupWindow.isShowing();
    }

    // 显示PopupWindow在指定父容器中心位置的方法
    public static void showPopupWindowAtLocation(ViewGroup parentView) {
        if (popupWindow!= null) {
            popupWindow.showAtLocation(parentView, Gravity.CENTER, 0, 0);
        }
    }

    // 显示PopupWindow在指定视图下方的方法（作为下拉式弹出）
    public static void showPopupWindowAsDropDown(View triggerView) {
        if (popupWindow!= null) {
            popupWindow.showAsDropDown(triggerView);
        }
    }

    // 关闭PopupWindow的方法
    public static void dismissPopupWindow() {
        if (isShowing()) {
            popupWindow.dismiss();
        }
    }


}
