package cn.walmart.app.wemmembercode;

import android.os.Bundle;

import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import me.yokeyword.fragmentation.SupportFragment;

/**
 * @author : LiChao
 * @version : 2.6.0
 * @date : 2021/7/9 0:07
 * @description : 主页 - 会员码
 * 需要的接口    userCommissionAccount  getAdSource  getFjUserQrcode mzkList
 */
public class MemberCodeFragment extends BaseFragment {

    public static final String OPEN_URL = "openUrl";

    public static SupportFragment newInstance(String openUrl) {
        MemberCodeFragment fragment = new MemberCodeFragment();
        Bundle bundle = new Bundle();
        bundle.putString(OPEN_URL, openUrl);
        fragment.setArguments(bundle);
        return fragment;
    }


    @Override
    protected int getLayoutId() {
        return R.layout.fragment_member_code;
    }



}
