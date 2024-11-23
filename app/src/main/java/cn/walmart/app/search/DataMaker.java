package cn.walmart.app.search;

import android.content.Context;

import com.alibaba.fastjson.JSON;
import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import cn.walmart.app.category.CategoryProductEntity;
import cn.walmart.app.platform.search.bean.FuzzySearchEntity;
import cn.walmart.app.utils.FileUtil;

public class DataMaker {
    public static List<FuzzySearchEntity> getSuggestData() {
        List<FuzzySearchEntity> list = new ArrayList<>();
        FuzzySearchEntity entity1 = new FuzzySearchEntity();
        entity1.keyword = "suggest1";
        entity1.count = 120;
        list.add(entity1);
        FuzzySearchEntity entity2 = new FuzzySearchEntity();
        entity2.keyword = "suggest2";
        entity2.count = 100;
        list.add(entity2);
        FuzzySearchEntity entity3 = new FuzzySearchEntity();
        entity3.keyword = "suggest3";
        entity3.count = 90;
        list.add(entity3);
        return list;
    }

    public static List<CategoryProductEntity> getSearchResult(Context context) {
        String data = "";
        try {
            InputStream is = context.getAssets().open("data/searchResult.json");
            byte[] array = new byte[is.available()];
            is.read(array);
            data = new String(array);
            is.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return JSON.parseArray(data, CategoryProductEntity.class);
    }
}
