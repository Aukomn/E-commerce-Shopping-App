package com.yijiago.ecstore.platform.search.helper;

import com.yijiago.ecstore.R;

import java.util.HashMap;
import java.util.Map;

public class LabelHelper {
    private static Map<String, Integer> labelMap = new HashMap<>();

    static {
        labelMap.put("到店", R.drawable.bg_ff4050_r3);
        labelMap.put("到家", R.drawable.bg_22b38c_r3);
        labelMap.put("自营", R.drawable.bg_03c4cb_r3);
        labelMap.put("全球购", R.drawable.bg_7242fd_r3);
        labelMap.put("社区团购", R.drawable.bg_7242fd_r3);
        labelMap.put("自提团", R.drawable.bg_ff4050_r10);
        labelMap.put("快递团", R.drawable.bg_ff4050_r10);
        labelMap.put("服务团", R.drawable.bg_ff4050_r10);
    }

    public static int getRes(String key) {
        if (labelMap.containsKey(key)) {
            return labelMap.get(key);
        }
        return R.drawable.bg_ff4050_r3;
    }

    public static int getRes2(String key) {
        if (labelMap.containsKey(key) && !"到家".equals(key)) {
            return labelMap.get(key);
        }
        return R.drawable.bg_ff4050_r3;
    }
}
