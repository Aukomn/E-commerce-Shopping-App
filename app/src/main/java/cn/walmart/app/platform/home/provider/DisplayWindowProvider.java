package cn.walmart.app.platform.home.provider;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.text.Spannable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.chad.library.adapter.base.provider.BaseItemProvider;
import com.trello.rxlifecycle3.android.FragmentEvent;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.base.network.RetrofitClient;
import cn.walmart.app.base.network.transform.ResultCodeTransformFunction;
import cn.walmart.app.bean.model.ShareInfo;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.home.adapter.CmsHomeAdapter;
import cn.walmart.app.platform.home.bean.MagicCubeDataBean;
import cn.walmart.app.platform.home.bean.MagicCubesBean;
import cn.walmart.app.platform.home.bean.PlatformPageMultiItem;
import cn.walmart.app.platform.home.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.utils.ColorUtil;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;
import cn.walmart.app.widget.view.textview.CustomImageSpan;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;

/**
 * 首页橱窗组件
 */
public class DisplayWindowProvider extends BaseItemProvider<PlatformPageMultiItem, BaseViewHolderExt> {
    private final BaseFragment mFragment;
    private int moduleType = 1;

    @Override
    public int viewType() {
        return CmsHomeAdapter.DISPLAY_WINDOW;
    }

    @Override
    public int layout() {
        return R.layout.provider_home_display_window;
    }

    public DisplayWindowProvider(BaseFragment mFragment) {
        this.mFragment = mFragment;
    }

    @Override
    public void convert(@NonNull BaseViewHolderExt holder, PlatformPageMultiItem item, int position) {
        ReleasePageBean.ModuleListBean moduleListBean = item.getModuleListBean();
        TemplateVariableBean templateVariableBean = moduleListBean.getTemplateVariable();
        moduleType = templateVariableBean.getStyle();
        LinearLayout llProvider = holder.getView(R.id.llProvider);
        //橱窗栏目样式
        List<MagicCubesBean> magicCubes = templateVariableBean.getMagicCubes();
        if (magicCubes != null){
            for (int i = 0;i < magicCubes.size();i++){
                if (magicCubes.get(i).getSize().equals("1")){
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT,1f);
                    lp.setMargins(8,0,8,0);
                    llProvider.addView(setWindowView1(magicCubes.get(i)),lp);
                }else {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT,2f);
                    lp.setMargins(8,0,8,0);
                    llProvider.addView(setWindowView2(magicCubes.get(i)),lp);
                }
            }
        }

        //getGoodsData(moduleListBean.getId(), moduleListBean.getGroupKeys());
    }

    /**
     * 获取橱窗组件的所有商品
     * @param moduleId
     * @param groupKeys
     */
    private void getGoodsData(long moduleId,String groupKeys){
        String positioner = ShareInfo.getInstance().getPositioner();
        if (positioner == null || positioner.isEmpty()) {
            positioner = "2410170000000004-1-0,2410180000000029-2-0,2410160000000308-3-7.468023";
        }
        RetrofitClient.getInstance()
                .getNewApiService()
                .getProductDisplayWindow(moduleId,positioner,groupKeys,1,100)
                .map(new ResultCodeTransformFunction<>())
                .compose(mFragment.bindUntilEvent(FragmentEvent.DESTROY_VIEW))
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(result -> {
                    List<GoodModuleDataBean.ListObj> list = result.getListObj();
                    if (list != null){
                        for (GoodModuleDataBean.ListObj good : list){
                            if (good.getIndex() == "0"){

                            }
                        }
                    }
                });
    }

    private View setWindowView1(MagicCubesBean magicCubesBean){
        List<MagicCubeDataBean> listBean = magicCubesBean.getDataList();
        View v = LayoutInflater.from(mContext).inflate(R.layout.provider_home_display_window1,null);
        if (listBean != null && listBean.size() > 0){
            ConstraintLayout clCard = v.findViewById(R.id.clCard);
            TextView tvTitle = v.findViewById(R.id.tvName);
            TextView tvSlogan = v.findViewById(R.id.tvSlogan);
            MagicCubeDataBean bean = listBean.get(0);
            setViewBg(clCard,bean.getBgColor(),bean.getBgImg(),bean.getBgStyle());
            tvTitle.setText(bean.getTitleName());
            tvTitle.setTextColor(Color.parseColor(bean.getTitleColor()));
            if (bean.getImg() != null && !bean.getImg().isEmpty()){
                setViewBg(tvTitle,"",bean.getImg(),2);
            }
            tvSlogan.setText(bean.getSubTitleName());
            tvSlogan.setTextColor(Color.parseColor(bean.getSubTitleNameColor()));
        }
        return v;
    }
    private View setWindowView2(MagicCubesBean magicCubesBean){
        List<MagicCubeDataBean> listBean = magicCubesBean.getDataList();
        View v = LayoutInflater.from(mContext).inflate(R.layout.provider_home_display_window2,null);
        if (listBean != null && listBean.size() > 0){
            ConstraintLayout clCard = v.findViewById(R.id.clCard);
            TextView tvTitle = v.findViewById(R.id.tvName);
            TextView tvSlogan = v.findViewById(R.id.tvSlogan);
            TextView tvTab = v.findViewById(R.id.tvTab);
            MagicCubeDataBean bean = listBean.get(0);
            setViewBg(clCard,bean.getBgColor(),bean.getBgImg(),bean.getBgStyle());
            tvTitle.setText(bean.getTitleName());
            tvTitle.setTextColor(Color.parseColor(bean.getTitleColor()));
            if (bean.getImg() != null && !bean.getImg().isEmpty()){
                setViewBg(tvTitle,"",bean.getImg(),2);
            }
            if (bean.getAirTitle().isEmpty()){
                tvTab.setVisibility(View.GONE);
            }else {
                tvTab.setVisibility(View.VISIBLE);
                tvTab.setText(bean.getAirTitle());
                tvTab.setTextColor(Color.parseColor(bean.getAirTitleColor()));
                if (bean.getAirColor().contains("linear-gradient")){
                    Drawable drw = ColorUtil.parseLinearGradient(bean.getAirColor());
                    tvTab.setBackground(drw);
                }else {
                    tvTab.setBackgroundColor(Color.parseColor(bean.getAirColor()));
                }
            }
            tvSlogan.setText(bean.getSubTitleName());
            tvSlogan.setTextColor(Color.parseColor(bean.getSubTitleNameColor()));
        }
        return v;
    }

    private void setViewBg(View v,String color,String img,int type){
        if (type == 1){
            v.setBackgroundColor(Color.parseColor(color));
        }else if (type == 2){
            Glide.with(mContext)
                    .asDrawable()
                    .load(img)
                    .into(new CustomTarget<Drawable>() {
                        @Override
                        public void onResourceReady(@NonNull Drawable resource,
                                                    @Nullable Transition<? super Drawable> transition) {
                            v.setBackgroundDrawable(resource);
                        }

                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {}
                    });
        }
    }
}
