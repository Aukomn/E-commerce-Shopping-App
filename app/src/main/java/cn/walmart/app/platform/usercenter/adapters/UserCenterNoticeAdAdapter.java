package cn.walmart.app.platform.usercenter.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;

import com.youth.banner.adapter.BannerAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.platform.home.bean.PictureListBean;
import cn.walmart.app.platform.home.bean.TemplateVariableBean;
import cn.walmart.app.widget.recyclerView.viewholder.BaseViewHolderExt;

public class UserCenterNoticeAdAdapter extends BannerAdapter<PictureListBean, BaseViewHolderExt> {

    private Fragment fragment;
    private View.OnClickListener onClickListener;

    public UserCenterNoticeAdAdapter(Fragment fragment, List<PictureListBean> datas, View.OnClickListener onClickListener) {
        super(datas);
        this.fragment = fragment;
        this.onClickListener = onClickListener;
    }

    @Override
    public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
        return new BaseViewHolderExt(LayoutInflater.from(parent.getContext()).inflate(R.layout.fragment_mine_ad_item,parent,false));
    }

    @Override
    public void onBindView(BaseViewHolderExt holder, PictureListBean data, int position, int size) {
        ImageView imageView = holder.getView(R.id.iv_iamge);
        if(null != data){
            holder.loadImage(R.id.iv_iamge, fragment.getContext(), data.getImgSrc());
        }
        if (onClickListener != null) {
            imageView.setTag(data);
            imageView.setOnClickListener(onClickListener);
        }
    }
}

