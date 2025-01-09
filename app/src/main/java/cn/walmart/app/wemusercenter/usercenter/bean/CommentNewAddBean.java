package cn.walmart.app.wemusercenter.usercenter.bean;

import java.util.List;

public class CommentNewAddBean {

    public String orderCode;
    public int platformId;
    public StoreCommentDTO storeComment;
    public String storeId;
    public List<UserMPCommentListDTO> userMPCommentList;

    public static class StoreCommentDTO {
        public int isHideUserName;
        public String logisticsRate;
        public String serviceRate;
        public String riderCode;
        public String merchantCode;
    }

    public static class UserMPCommentListDTO {
        public String areaCode;
        public String areaName;
        public List<String> chooseTags;
        public String cityCode;
        public String cityName;
        public String content;
        public String countryCode;
        public String countryName;
        public String evaluateTagId;
        public int isHideUserName;
        public long mainMpId;
        public String mainOrderCode;
        public List<MpcPicListDTO> mpcPicList;
        public int platformId;
        public String provinceCode;
        public String provinceName;
        public long soItemId;
        public String type;
        public List<EvaluateItemsDTO> evaluateItems;

        public static class MpcPicListDTO {
            public String type;
            public String url;
        }

        public static class EvaluateItemsDTO {
            public String evaluateTagId;
            public List<String> chooseTags;
        }
    }
}
