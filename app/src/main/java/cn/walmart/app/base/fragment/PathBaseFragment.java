package cn.walmart.app.base.fragment;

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
