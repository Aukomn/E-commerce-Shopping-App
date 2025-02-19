package cn.walmart.app.wemcategory.data;

import android.text.TextUtils;
import android.util.ArrayMap;
import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import cn.walmart.app.wemmodel.ShareInfo;
import cn.walmart.app.wemhome.bean.StoreIdTypeBean;

public class CategoryProductReq {
    private String keyword;
    private String navCategoryIds;//导航类目id（多个,号分割）新的接口方式导航类目id直接用这个参数传递,平台类目id就用categoryIds传递。就不需要再传categoryType
    private String priceRange;// 价格区间 50,100 代表价格区间50元到100元
    private int searchRequestType = 4; //搜索底部推荐 0;首页瀑布流 2;搜索3;分类页为您推荐4;分类页排序 5;商详页推荐 6;购物车瀑布流7;适用商品页推荐8;有效商品过滤9
    // private int sortType = 13; // 排序方式 “10”,”综合”,”12”, “最新发布”, “13”,”价格从低到高”,”14”, “价格从高到低”,”15”, “销量从高到低”,”16”, “评分从高到低”,”17”,”评论数量从高到低”,”23”,”积分价格从低到高”,”24”, “积分价格从高到低”
    private Integer sortBy; // 排序 0升序1降序
    private final List<String> firstFrontCateIds = new ArrayList<>(); //一级类目id 23,321
    private final List<String> secondFrontCateIds = new ArrayList<>(); //二级类目id  321
    private final List<String> thirdFrontCateIds = new ArrayList<>();//三级前台类目集合  eg:12113,32111
    private String positioner;//店铺配送方式集合 2410170000000004-1,2410170000000004-2  店铺id+ 配送方式
    private String field = null;
    private String sequenceId;
    private int pageNum = 1;
    private final int pageSize = 10;

    private String storeList; //凑单参数
    private String promotionId;//凑单参数
    private String promotionType;//凑单参数

    public void setStoreList(String storeList) {
        this.storeList = storeList;
    }

    public void setPromotionId(String promotionId) {
        this.promotionId = promotionId;
    }

    public void setPromotionType(String promotionType) {
        this.promotionType = promotionType;
    }

    private int deliveryCode;

    public void setDeliveryCode(int deliveryCode) {
        this.deliveryCode = deliveryCode;
    }

    public int getDeliveryCode() {
        return deliveryCode;
    }

    public void setNavCategoryIds(long navCategoryIds) {
        this.navCategoryIds = String.valueOf(navCategoryIds);
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getNavCategoryIds() {
        return navCategoryIds;
    }

    public void setPriceRange(String priceRange) {
        this.priceRange = priceRange;
    }

    public String getPriceRange() {
        return priceRange;
    }

    public void setField(@FieldType String field) {
        this.field = field;
    }

    public String getField() {
        return field;
    }

    public void setSortBy(@SortType Integer sortBy) {
        this.sortBy = sortBy;
    }

    public Integer getSortBy() {
        return sortBy;
    }

    public void setSearchRequestType(int searchRequestType) {
        this.searchRequestType = searchRequestType;
    }

    public void setFirstFrontCateIds(String firstFrontCateIds) {
        this.firstFrontCateIds.clear();
        this.firstFrontCateIds.add(firstFrontCateIds);
    }

    public void setSecondFrontCateIds(String secondFrontCateIds) {
        this.secondFrontCateIds.clear();
        this.thirdFrontCateIds.clear();
        this.secondFrontCateIds.add(secondFrontCateIds);
    }

    public void setThirdFrontCateIds(String thirdFrontCateIds) {
        this.thirdFrontCateIds.clear();
        this.thirdFrontCateIds.add(thirdFrontCateIds);
    }

    public void setThirdFrontCateIds(String[] thirdFrontCateIds) {
        this.thirdFrontCateIds.clear();
        this.thirdFrontCateIds.addAll(Arrays.asList(thirdFrontCateIds));
    }

    public void setThirdFrontCateIdList(List<String> thirdFrontCateIds) {
        this.thirdFrontCateIds.clear();
        this.thirdFrontCateIds.addAll(thirdFrontCateIds);
    }

    public void setPositioner(String positioner) {
        this.positioner = positioner;
    }

    public void setSequenceId(String sequenceId) {
        this.sequenceId = sequenceId;
    }

    public void firstPage() {
        this.pageNum = 1;
    }

    public void nextPage() {
        this.pageNum += 1;
    }

    public void lastPage() {
        this.pageNum -= 1;
        if (pageNum <= 1) {
            pageNum = 1;
        }
    }

    public int getPageNum() {
        return pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public Map<String, Object> getParams() {
        return createMap();
    }

    public Map<String, Object> getImproveParams(String storeId) {
        Map<String, Object> params = new ArrayMap<>();
//        params.put("is_point_mp", 0);
        params.put("pageNum", pageNum);
        params.put("pageSize", pageSize);
        if (ShareInfo.getInstance().getLatLng() != null) {
            params.put("latitude", ShareInfo.getInstance().getLatLng().latitude);
            params.put("longitude", ShareInfo.getInstance().getLatLng().longitude);
        } else { //test
            params.put("latitude", 22.544656);
            params.put("longitude", 114.012133);
        }
        params.put("areaCode", ShareInfo.getInstance().getAreaCode());
//        params.put("historyType", 0);
        params.put("preview", 1);
        if (field != null) {
            params.put("field", field);
            if (sortBy != null) {
                params.put("sortBy", sortBy);
            }
        } else {
            // 默认按销量从高到低
            params.put("field", FieldType.SALE_NUM);
            params.put("sortBy", SortType.DEC);
        }

        params.put("searchRequestType", searchRequestType);
        if (storeList != null) {
            params.put("storeList", storeList);
        }
        if (firstFrontCateIds != null && !firstFrontCateIds.isEmpty()) {
            params.put("firstFrontCateIds", firstFrontCateIds.get(0));
        }
        if (secondFrontCateIds != null && !secondFrontCateIds.isEmpty()) {
            params.put("secondFrontCateIds", secondFrontCateIds.get(0));
        }
        if (thirdFrontCateIds != null && !thirdFrontCateIds.isEmpty()) {
            params.put("thirdFrontCateIds", thirdFrontCateIds);
        }
        if (promotionId != null) {
            params.put("promotionId", promotionId);
        }
        if (promotionType != null) {
            params.put("promotionType", promotionType);
        }
        Log.d("getImproveParams", "getImproveParams. storeId: " + storeId);
        if(!TextUtils.isEmpty(storeId)){
            params.put("positioner", searchPositionerByStoreId(storeId));
        }else{
            List<StoreIdTypeBean> stores = ShareInfo.getInstance().getStoreIdTypeList();
            if (stores != null && !stores.isEmpty()) {
                //替换deliverCode方式
//            positioner = replaceDeliverCode(positioner, deliveryCode);
                //筛选deliverCode方式
//            positioner = searchDeliverCode(positioner, deliveryCode);
                //筛选deliverCode方式
                positioner = searchDeliverCode(stores, deliveryCode);
                params.put("positioner", positioner);
            } else {
                params.put("positioner", ShareInfo.getInstance().getPositioner());
            }
        }
        if (!TextUtils.isEmpty(priceRange) && !priceRange.equals("0,")) {
            params.put("priceRange", priceRange);
        }
        if (!TextUtils.isEmpty(sequenceId)) {
            params.put("sequenceId", sequenceId);
        }
        params.put("deliveryType", deliveryCode);
        return params;
    }

    private String searchPositionerByStoreId(String storeId) {
        for (String positioner : ShareInfo.getInstance().getPositioner().split(",")) {
            if (positioner.contains(storeId)) {
                return positioner;
            }
        }
        return ShareInfo.getInstance().getPositioner();
    }

    public Map<String, Object> getSearchParams(String deviceId) {
        Map<String, Object> params = createMapSearch();
        params.put("guid", deviceId);
        params.put("keyword", keyword);
        params.put("searchRequestType", 3);
        params.put("is_point_mp", 0);
        params.put("deliveryType", deliveryCode);
        return params;
    }

    public Map<String, Object> getRecommendedParams() {
        Map<String, Object> params = new ArrayMap<>();
        params.put("searchRequestType", 0);
        params.put("is_point_mp", 0);
        params.put("pageNum", pageNum);
        params.put("pageSize", pageSize);
        if (ShareInfo.getInstance().getLatLng() != null) {
            params.put("latitude", ShareInfo.getInstance().getLatLng().latitude);
            params.put("longitude", ShareInfo.getInstance().getLatLng().longitude);
        } else { //test
            params.put("latitude", 22.544656);
            params.put("longitude", 114.012133);
        }
        params.put("areaCode", ShareInfo.getInstance().getAreaCode());
        params.put("historyType", 0);
        params.put("preview", 1);
        params.put("keyword", keyword);
        params.put("positioner", ShareInfo.getInstance().getPositioner());
        if (!TextUtils.isEmpty(sequenceId)) {
            params.put("sequenceId", sequenceId);
        }
        params.put("deliveryType", deliveryCode);
        return params;
    }

    private Map<String, Object> createMap() {
        Map<String, Object> params = new ArrayMap<>();
        params.put("pageNum", pageNum);
        params.put("pageSize", pageSize);
        if (ShareInfo.getInstance().getLatLng() != null) {
            params.put("latitude", ShareInfo.getInstance().getLatLng().latitude);
            params.put("longitude", ShareInfo.getInstance().getLatLng().longitude);
        } else {
            params.put("latitude", 22.544656);
            params.put("longitude", 114.012133);
        }
        params.put("areaCode", ShareInfo.getInstance().getAreaCode());
        params.put("historyType", 0);
        params.put("preview", 1);
        if (field != null) {
            params.put("field", field);
            if (sortBy != null) {
                params.put("sortBy", sortBy);
            }
        }
        boolean isRecommend = false;
        if (secondFrontCateIds != null && secondFrontCateIds.size() > 0) {
            isRecommend = "0".equals(secondFrontCateIds.get(0));
        }
        params.put("searchRequestType", isRecommend ? 4 : 5);
        if (!isRecommend && thirdFrontCateIds.isEmpty()) {
            params.put("navCategoryIds", "");
            navCategoryIds = "";
        } else {
            params.put("navCategoryIds", (isRecommend ? firstFrontCateIds : thirdFrontCateIds).get(0));
            navCategoryIds = (isRecommend ? firstFrontCateIds : thirdFrontCateIds).get(0);
        }
        params.put("firstFrontCateIds", firstFrontCateIds);
        params.put("thirdFrontCateIds", thirdFrontCateIds);
        List<StoreIdTypeBean> stores = ShareInfo.getInstance().getStoreIdTypeList();
        if (stores != null && !stores.isEmpty()) {
            positioner = searchDeliverCode(stores, deliveryCode);
            params.put("positioner", positioner);
        } else {
            params.put("positioner", ShareInfo.getInstance().getPositioner());
        }
        if (!TextUtils.isEmpty(priceRange) && !priceRange.equals("0,")) {
            params.put("priceRange", priceRange);
        }
        if (!TextUtils.isEmpty(sequenceId)) {
            params.put("sequenceId", sequenceId);
        }
        params.put("deliveryType", deliveryCode);
        return params;
    }

    private Map<String, Object> createMapSearch() {
        Map<String, Object> params = new ArrayMap<>();
        params.put("pageNum", pageNum);
        params.put("pageSize", pageSize);
        if (ShareInfo.getInstance().getLatLng() != null) {
            params.put("latitude", ShareInfo.getInstance().getLatLng().latitude);
            params.put("longitude", ShareInfo.getInstance().getLatLng().longitude);
        } else { //test
            params.put("latitude", 22.544656);
            params.put("longitude", 114.012133);
        }
        params.put("areaCode", ShareInfo.getInstance().getAreaCode());
        params.put("historyType", 0);
        params.put("preview", 1);
        if (field != null) {
            params.put("field", field);
            if (sortBy != null) {
                params.put("sortBy", sortBy);
            }
        }

//        String positioner = ShareInfo.getInstance().getPositioner();
        List<StoreIdTypeBean> stores = ShareInfo.getInstance().getStoreIdTypeList();
        if (stores != null && !stores.isEmpty()) {
            //替换deliverCode方式
//            positioner = replaceDeliverCode(positioner, deliveryCode);
            //筛选deliverCode方式
//            positioner = searchDeliverCode(positioner, deliveryCode);
            //筛选deliverCode方式
            positioner = searchDeliverCode(stores, deliveryCode);
            params.put("positioner", positioner);
        } else {
            params.put("positioner", ShareInfo.getInstance().getPositioner());
        }
        if (!TextUtils.isEmpty(priceRange) && !priceRange.equals("0,")) {
            params.put("priceRange", priceRange);
        }
        if (!TextUtils.isEmpty(sequenceId)) {
            params.put("sequenceId", sequenceId);
        }
        return params;
    }

    private String searchDeliverCode(List<StoreIdTypeBean> stores, int deliveryCode) {
        StringBuilder stringBuilder = new StringBuilder();
        boolean isFirst = true;
        for (StoreIdTypeBean store : stores) {
            if (deliveryCode == 0) {
                if (!isFirst) {
                    stringBuilder.append(",");
                }
                stringBuilder.append(store.getStoreId());
                stringBuilder.append("-");
                stringBuilder.append(store.getDeliveryType());
                stringBuilder.append("-");
                stringBuilder.append(store.getStoreDistance());
                isFirst = false;
            } else {
                if (store.getDeliveryType() == deliveryCode) {
                    if (!isFirst) {
                        stringBuilder.append(",");
                    }
                    stringBuilder.append(store.getStoreId());
                    stringBuilder.append("-");
                    stringBuilder.append(store.getDeliveryType());
                    stringBuilder.append("-");
                    stringBuilder.append(store.getStoreDistance());
                    isFirst = false;
                }
            }
        }
        return stringBuilder.toString();
    }

    private String searchDeliverCode(String positioner, int deliveryCode) {
        String[] parts = positioner.split(",");
        if (deliveryCode == 0) {
            return positioner;
        } else {
            StringBuilder stringBuilder = new StringBuilder();
            for (String part : parts) {
                if (part.contains("-" + deliveryCode + "-")) {
                    stringBuilder.append(part);
                    stringBuilder.append(",");
                }
            }
            return stringBuilder.toString();
        }
    }

    private String replaceDeliverCode(String positioner, int deliveryCode) {
        String[] parts = positioner.split(",");
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            int start = part.indexOf('-');
            int end = part.lastIndexOf('-');
            if (start != -1 && end != -1) {
                if (i > 0) {
                    stringBuilder.append(",");
                }
                stringBuilder.append(part.substring(0, start));
                stringBuilder.append("-").append(deliveryCode).append("-");
                stringBuilder.append(part.substring(end + 1));
            }
        }
        return stringBuilder.toString();
    }


}
