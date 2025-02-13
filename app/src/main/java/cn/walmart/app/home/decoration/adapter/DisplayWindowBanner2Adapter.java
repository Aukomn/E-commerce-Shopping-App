package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageUrl;
import static cn.walmart.app.wemutil.AppCommonValueUtils.getNearestEven;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.bumptech.glide.Glide;
import com.youth.banner.adapter.BannerAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemhome.bean.DisplayWindowBannerDataBean;
import cn.walmart.app.wemhome.bean.MagicCubeDataBean;
import cn.walmart.app.wemutil.MySpannableString;
import cn.walmart.app.wemutil.OtfUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.RatioImageView;
/**
 * 橱窗组件的子adapter--两个商品的bannerAdapter
 */
class DisplayWindowBanner2Adapter extends BannerAdapter<DisplayWindowBannerDataBean, BaseViewHolderExt> {
    private MagicCubeDataBean magicCubeDataBean = null;
    private int index;
    private Context mContext;

    public DisplayWindowBanner2Adapter(Context context, List<DisplayWindowBannerDataBean> list, MagicCubeDataBean magicCubeDataBean, int index) {
        super(list);
        mContext = context;
        this.magicCubeDataBean = magicCubeDataBean;
        this.index = index;
    }

    @Override
    public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
        final View view = View.inflate(mContext, R.layout.item_banner_display_window2, null);
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        view.setLayoutParams(params);
        return new BaseViewHolderExt(view);
    }

    @Override
    public void onBindView(BaseViewHolderExt holder, DisplayWindowBannerDataBean data, int position, int size) {
        ConstraintLayout clItem = holder.getView(R.id.clItem);
        RatioImageView imageView1 = holder.getView(R.id.ivImage1);
        RatioImageView imageView2 = holder.getView(R.id.ivImage2);
        setTextPrice(holder.getView(R.id.tvValue1), data.getPrice1());
        setTextPrice(holder.getView(R.id.tvValue2), data.getPrice2());
        Glide.with(mContext).load(data.getPicUrl1() + getImageUrl() + getNearestEven(ScreenUtil.dp2px(78))).placeholder(R.drawable.wem_image_product_placeholder).error(R.drawable.wem_image_product_placeholder).into(imageView1);
        Glide.with(mContext).load(data.getPicUrl2() + getImageUrl() + getNearestEven(ScreenUtil.dp2px(78))).placeholder(R.drawable.wem_image_product_placeholder).error(R.drawable.wem_image_product_placeholder).into(imageView2);
        /*clItem.setOnClickListener(v -> {
            if (magicCubeDataBean != null) {
                // TODO: 2025/1/16
//                addPoint(BuriedPointConstant.type_tap, index, magicCubeDataBean.getTitleName(), magicCubeDataBean.getLink());
//                LinkDataUtil.setLinkClick(mFragment, magicCubeDataBean.getLink());
            }
        });
        holder.addOnClickListener(R.id.clItem);*/
        clItem.setClickable(false);
    }

    private void setTextPrice(TextView tv, String price) {
        tv.setTypeface(OtfUtil.getBogleBold());
        if (price != null && !price.isEmpty()) {
            //String pri = String.format("%.2f", Float.valueOf(price));
            String pri = PriceUtils.zHuan2(Double.parseDouble(price));
            MySpannableString mySpan = new MySpannableString(mContext, "¥" + pri);
            if (pri.contains(".")) {
                mySpan.first("¥").size(10).first(pri.substring(pri.indexOf("."))).size(12);
            } else {
                mySpan.first("¥").size(10);
            }
            tv.setText(mySpan);
            tv.setBackgroundResource(R.drawable.bg_fde9e7_r20);
        } else {
            tv.setText("");
            tv.setBackground(null);
        }
    }
}