package cn.walmart.app.home.decoration.adapter;

import static cn.walmart.app.wemutil.AppCommonValueUtils.getImageUrl;
import static cn.walmart.app.wemutil.AppCommonValueUtils.getNearestEven;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.youth.banner.adapter.BannerAdapter;

import java.util.List;

import cn.walmart.app.R;
import cn.walmart.app.wemhome.bean.MagicCubeDataBean;
import cn.walmart.app.wemmodel.GoodModuleDataBean;
import cn.walmart.app.wemutil.MySpannableString;
import cn.walmart.app.wemutil.OtfUtil;
import cn.walmart.app.wemutil.PriceUtils;
import cn.walmart.app.wemutil.ScreenUtil;
import cn.walmart.app.wemwidget.BaseViewHolderExt;
import cn.walmart.app.wemwidget.RatioImageView;
/**
 * 橱窗组件的子adapter--单个商品的bannerAdapter
 */
class DisplayWindowBanner1Adapter extends BannerAdapter<GoodModuleDataBean.ListObj, BaseViewHolderExt> {
    private MagicCubeDataBean magicCubeDataBean = null;
    private int index;
    private Context mContext;

    public DisplayWindowBanner1Adapter(Context context,List<GoodModuleDataBean.ListObj> list, MagicCubeDataBean magicCubeDataBean, int index) {
        super(list);
        mContext = context;
        this.magicCubeDataBean = magicCubeDataBean;
        this.index = index;
    }

    @Override
    public BaseViewHolderExt onCreateHolder(ViewGroup parent, int viewType) {
        final View view = View.inflate(mContext, R.layout.item_banner_display_window, null);
        ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        view.setLayoutParams(params);
        return new BaseViewHolderExt(view);
    }

    @Override
    public void onBindView(BaseViewHolderExt holder, GoodModuleDataBean.ListObj data, int position, int size) {
        setTextPrice(holder.getView(R.id.tvValue), data.getPrice());
        RatioImageView imageView = holder.getView(R.id.ivImage);
        Glide.with(mContext).load(data.getPicUrl() + getImageUrl() + getNearestEven(ScreenUtil.dp2px(78))).placeholder(R.drawable.wem_image_product_placeholder).error(R.drawable.wem_image_product_placeholder).into(imageView);
        /*imageView.setOnClickListener(v -> {
            if (magicCubeDataBean != null) {
                // TODO: 2025/1/16
//                addPoint(BuriedPointConstant.type_tap, index, magicCubeDataBean.getTitleName(), magicCubeDataBean.getLink());
//                LinkDataUtil.setLinkClick(mFragment, magicCubeDataBean.getLink());
            }
        });*/
        imageView.setClickable(false);
        //holder.addOnClickListener(R.id.ivImage);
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
