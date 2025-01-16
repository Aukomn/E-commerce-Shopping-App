package cn.walmart.app.base.fragment;

import android.util.Log;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import java.util.List;

import cn.walmart.app.wemmodel.buriedpoint.Path;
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

            path.referPageUrl = preFragment.getClass().getName();
            if (preFragment instanceof PathBaseFragment) {
                PathBaseFragment pathBaseFragment = (PathBaseFragment) preFragment;

                FragmentManager childFragmentManager = pathBaseFragment.getChildFragmentManager();
                Log.i("aa----","pathBaseFragment"+pathBaseFragment);

                List<Fragment> childFragments = childFragmentManager.getFragments();
                for (Fragment childFragment : childFragments) {
                    if (childFragment.isVisible()) {
                        if (childFragment instanceof PathBaseFragment){
                            pathBaseFragment= (PathBaseFragment) childFragment;
                        }
                        break;
                    }
                }

                path.referPath = pathBaseFragment.getPath().path;
                path.referPageUrl = pathBaseFragment.getPath().pageUrl;
                path.referPageId = pathBaseFragment.getPath().pageId;
                path.referPageName = pathBaseFragment.getPath().pageName;
            }
        }
        path.pageUrl = getClass().getName();

        return path;
    }

}
