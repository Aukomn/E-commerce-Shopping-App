package cn.walmart.app.platform.home.bean;

import com.google.gson.annotations.SerializedName;
import java.util.List;

import cn.walmart.app.wemwidget.LinkBean;

public class HomePopupADListBean {

    @SerializedName("adInfos")
    private List<AdInfo> adInfos;

    @SerializedName("totalCount")
    private int totalCount;

    @SerializedName("companyId")
    private int companyId;

    public List<AdInfo> getAdInfos() { return adInfos; }
    public void setAdInfos(List<AdInfo> adInfos) { this.adInfos = adInfos; }
    public int getTotalCount() { return totalCount; }
    public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
    public int getCompanyId() { return companyId; }
    public void setCompanyId(int companyId) { this.companyId = companyId; }

    public static class AdInfo {

        @SerializedName("id")
        private long id;

        @SerializedName("style")
        private int style;

        @SerializedName("adMaterialList")
        private List<AdMaterial> adMaterialList;


        public long getId() { return id; }
        public void setId(long id) { this.id = id; }
        public int getStyle() { return style; }
        public void setStyle(int style) { this.style = style; }
        public List<AdMaterial> getAdMaterialList() { return adMaterialList; }
        public void setAdMaterialList(List<AdMaterial> adMaterialList) { this.adMaterialList = adMaterialList; }

        public static class AdMaterial {

            private long id;
            private int type;

            private MaterialContent materialContent;

            private long createTime;


            private int sort;
            private int buttonPosition;

            public int getButtonPosition() {
                return buttonPosition;
            }

            public void setButtonPosition(int buttonPosition) {
                this.buttonPosition = buttonPosition;
            }

            public long getId() { return id; }
            public void setId(long id) { this.id = id; }
            public int getType() { return type; }
            public void setType(int type) { this.type = type; }
            public MaterialContent getMaterialContent() { return materialContent; }
            public void setMaterialContent(MaterialContent materialContent) { this.materialContent = materialContent; }
            public long getCreateTime() { return createTime; }
            public void setCreateTime(long createTime) { this.createTime = createTime; }
            public int getSort() { return sort; }
            public void setSort(int sort) { this.sort = sort; }

            public static class MaterialContent {

                private Coupon coupon;

                private Video video;

                private int type;

                private Picture picture;
                private int buttonPosition;

                public int getButtonPosition() {
                    return buttonPosition;
                }

                public void setButtonPosition(int buttonPosition) {
                    this.buttonPosition = buttonPosition;
                }

                public Coupon getCoupon() { return coupon; }
                public void setCoupon(Coupon coupon) { this.coupon = coupon; }
                public Video getVideo() { return video; }
                public void setVideo(Video video) { this.video = video; }
                public int getType() { return type; }
                public void setType(int type) { this.type = type; }
                public Picture getPicture() { return picture; }
                public void setPicture(Picture picture) { this.picture = picture; }

                public static class Coupon {
                    private List<?> table;

                }

                public static class Video {
                    private Object link;
                    private Object videoMove;
                }

                public static class Picture {

                    private String img;
                    private LinkBean link;

                    private int buttonPosition;

                    public LinkBean getLink() {
                        return link;
                    }

//                    public String getLinkUrl() {
//                        String linkUrl = null;
//                       if(link!=null){
//                           linkUrl=link.toString();
//                       }
//                       return linkUrl;
//                    }

                    public void setLink(LinkBean link) {
                        this.link = link;
                    }

                    public String getImg() { return img; }
                    public void setImg(String img) { this.img = img; }
                    public int getButtonPosition() { return buttonPosition; }
                    public void setButtonPosition(int buttonPosition) { this.buttonPosition = buttonPosition; }
                }
            }
        }
    }
}