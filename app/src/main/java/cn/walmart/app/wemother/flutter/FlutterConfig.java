package cn.walmart.app.wemother.flutter;

import java.util.Arrays;
import java.util.List;

import cn.walmart.app.BuildConfig;
import cn.walmart.app.wemutil.constant.Constant;

/**
 * @author j0d0pdy
 */
public final class FlutterConfig {
    public static List<String> getEntryArgs(String flutterEntry) {
        return Arrays.asList(flutterEntry, Constant.Env.QA.equals(BuildConfig.FLAVOR) ? Constant.Env.QA : Constant.Env.PRO);
    }
}
