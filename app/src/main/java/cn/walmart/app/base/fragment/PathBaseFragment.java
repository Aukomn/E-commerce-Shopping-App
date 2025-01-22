package cn.walmart.app.base.fragment;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import java.util.List;

import cn.walmart.app.wemcart.fragment.CartFragment;
import cn.walmart.app.wemcategory.CategoryFragment;
import cn.walmart.app.wemhome.PlatformHomeFragment;
import cn.walmart.app.wemmembercode.MemberCodeFragment;
import cn.walmart.app.wemmodel.buriedpoint.Path;
import cn.walmart.app.wemusercenter.UserCenterFragment;
import me.yokeyword.fragmentation.ISupportFragment;
import me.yokeyword.fragmentation.SupportFragment;

public class PathBaseFragment extends SupportFragment {
    private Path path;

    public Path getPath() {
        if (path == null) {
            path = new Path();
        }
        ISupportFragment preFragment = getPreFragment();
        if (preFragment != null) {
            if (! isTab()){
                path.referPageUrl = preFragment.getClass().getName();
            }


            if (preFragment instanceof PathBaseFragment) {
                PathBaseFragment pathBaseFragment = (PathBaseFragment) preFragment;
                FragmentManager childFragmentManager = pathBaseFragment.getChildFragmentManager();
                List<Fragment> childFragments = childFragmentManager.getFragments();
                for (Fragment childFragment : childFragments) {
                    if (childFragment.isVisible()) {
                        if (childFragment instanceof PathBaseFragment){
                            pathBaseFragment= (PathBaseFragment) childFragment;
                        }
                        break;
                    }
                }

                if (! isTab()){
                    path.referPath = pathBaseFragment.getPath().path;
                    path.referPageUrl = pathBaseFragment.getPath().pageUrl;
                    path.referPageId = pathBaseFragment.getPath().pageId;
                    path.referPageName = pathBaseFragment.getPath().pageName;
                }

            }
        }
        path.pageUrl = getClass().getName();

        return path;
    }

    private boolean isTab( ){
        return this instanceof PlatformHomeFragment
                || this instanceof CategoryFragment
                || this instanceof MemberCodeFragment
                || this instanceof CartFragment
                || this instanceof UserCenterFragment;
    }

}
