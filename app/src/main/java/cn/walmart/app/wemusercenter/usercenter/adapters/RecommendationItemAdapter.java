package cn.walmart.app.wemusercenter.usercenter.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;

import cn.walmart.app.R;
import cn.walmart.app.wemusercenter.usercenter.bean.UserCenterHomePageAdPager;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import com.youth.banner.adapter.BannerAdapter;

import java.util.List;

/**
 * @author : 张海清
 * @version : 1.0
 * @date : 2021/7/9 9:25
 * @description : 个人中心 - banner适配器
 */
public class RecommendationItemAdapter extends BannerAdapter<UserCenterHomePageAdPager.DataBean.PERSIONALHOMEPAGEBean, BaseViewHolderExt> {

    private final Fragment fragment;
    private final View.OnClickListener onClickListener;

    public RecommendationItemAdapter(Fragment fragment, List<UserCenterHomePageAdPager.DataBean.PERSIONALHOMEPAGEBean> datas, View.OnClickListener onClickListener) {
        super(datas);
        this.fragment = fragment;
        this.onClickListener = onClickListener;
    }

    @Override
    public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
        return new BaseViewHolderExt(LayoutInflater.from(parent.getContext()).inflate(R.layout.fragment_mine_ad_item,parent,false));
    }

    @Override
    public void onBindView(BaseViewHolderExt holder, UserCenterHomePageAdPager.DataBean.PERSIONALHOMEPAGEBean data, int position, int size) {
        ImageView imageView = holder.getView(R.id.iv_iamge);
        holder.loadImage(R.id.iv_iamge, fragment.getContext(), data.getImageUrl());
        if (onClickListener != null) {
            imageView.setTag(data);
            imageView.setOnClickListener(onClickListener);
        }
    }
}

