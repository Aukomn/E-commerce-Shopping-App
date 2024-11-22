package cn.walmart.app;

import android.content.Context;

import java.util.List;

import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.platform.goods.fragment.GoodsDetailFragment;
import cn.walmart.app.platform.home.bean.LinkBean;
import cn.walmart.app.platform.home.bean.RefBean;
import cn.walmart.app.utils.ToastUtil;

/**
 * link跳转动作处理(全局通用)
 */
public class LinkDataUtil {

    public static void setLinkClick(BaseFragment mFragment, LinkBean bean) {
        if (bean == null) return;
        //1:外链 2商品详情 3:搜索 4:站内页 5:搜索 6:营销页 7: null 8：加车商品
        switch (bean.getType()) {
            case "1"://外链
                String data = bean.getData();
                break;
            case "2"://商品详情
                List<RefBean> ref = bean.getRef();
                long mpId = ref.get(0).getMpId();
                //跳转
                mFragment.start(GoodsDetailFragment.newInstance(String.valueOf(mpId)));
                break;
            case "3"://搜索(关键字)
                String key = bean.getData();
                break;
            case "4"://站内页
                break;
            case "5"://搜索(类目)

                break;
            case "6"://营销页
                break;
            case "7"://任务组（不清楚是什么）
                break;
            case "8"://加车动作
                break;
            default:
                ToastUtil.alert(mFragment.getContext(),"this is link");
                break;

        }
    }
}
