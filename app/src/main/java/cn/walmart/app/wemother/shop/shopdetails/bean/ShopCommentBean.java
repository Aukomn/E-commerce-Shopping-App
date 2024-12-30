package cn.walmart.app.wemother.shop.shopdetails.bean;

import java.util.ArrayList;
import java.util.List;

/**
 * 作者：张海清
 * 商品、店铺评论
 */
public class ShopCommentBean {
    /**
     * status : 0
     * code : 0
     * success : true
     * data : {"positiveRate":null,"ratingUserCount":null,"mpcList":{"listObj":[{"id":2106280000003226,"userUsername":"1774****770","nickName":"\\u5fae\\u002a\\u002a\\u002a","userImg":"https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132","rate":5,"rateFlag":1,"content":"环境很好，东西也很好吃","createTime":1624851114000,"orderCreateTime":1624850441000,"topflag":null,"isHideUserName":0,"mpAttrList":null,"mpShinePicList":[],"replyContent":null,"replyContentTime":null,"addMPCommentVOList":null,"commentType":null,"canEdit":null,"mpName":"服务类商家测试商品2-单规格","mpCode":"2106200000005210","orderCode":"210628362401332567","mpId":2106200000005368,"mpPicUrl":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624175957732_98.7500208775208_e687ea0e-ff6a-4250-8573-eb3d1d226b9f.png","channelCode":"110001","checkFlag":null,"parentId":null,"selfLike":0,"upNum":0,"isCommentatorSee":0,"userId":2106220000005567,"selfComment":0,"upNumStr":"0"}],"total":0},"mpLabelList":null,"orderSource":null}
     * message : null
     * desc : null
     * trace : 120!$151#@177%&172!$,05fc3d5,14c1a66220939d08
     */

    private int status;
    private String code;
    private boolean success;
    private DataBean data;
    private String message;
    private String desc;
    private String trace;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getTrace() {
        return trace;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }

    public static class DataBean {
        /**
         * positiveRate : null
         * ratingUserCount : null
         * mpcList : {"listObj":[{"id":2106280000003226,"userUsername":"1774****770","nickName":"\\u5fae\\u002a\\u002a\\u002a","userImg":"https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132","rate":5,"rateFlag":1,"content":"环境很好，东西也很好吃","createTime":1624851114000,"orderCreateTime":1624850441000,"topflag":null,"isHideUserName":0,"mpAttrList":null,"mpShinePicList":[],"replyContent":null,"replyContentTime":null,"addMPCommentVOList":null,"commentType":null,"canEdit":null,"mpName":"服务类商家测试商品2-单规格","mpCode":"2106200000005210","orderCode":"210628362401332567","mpId":2106200000005368,"mpPicUrl":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624175957732_98.7500208775208_e687ea0e-ff6a-4250-8573-eb3d1d226b9f.png","channelCode":"110001","checkFlag":null,"parentId":null,"selfLike":0,"upNum":0,"isCommentatorSee":0,"userId":2106220000005567,"selfComment":0,"upNumStr":"0"}],"total":0}
         * mpLabelList : null
         * orderSource : null
         */

        private float positiveRate;
        private int ratingUserCount;
        private MpcListBean mpcList;
        private List<MpLabelListBean> mpLabelList;
        private Object orderSource;

        public float getPositiveRate() {
            return positiveRate;
        }

        public void setPositiveRate(float positiveRate) {
            this.positiveRate = positiveRate;
        }

        public int getRatingUserCount() {
            return ratingUserCount;
        }

        public void setRatingUserCount(int ratingUserCount) {
            this.ratingUserCount = ratingUserCount;
        }

        public MpcListBean getMpcList() {
            return mpcList;
        }

        public void setMpcList(MpcListBean mpcList) {
            this.mpcList = mpcList;
        }

        public List<MpLabelListBean> getMpLabelList() {
            return mpLabelList;
        }

        public void setMpLabelList(List<MpLabelListBean> mpLabelList) {
            this.mpLabelList = mpLabelList;
        }

        public Object getOrderSource() {
            return orderSource;
        }

        public void setOrderSource(Object orderSource) {
            this.orderSource = orderSource;
        }

        public static class MpcListBean {
            /**
             * listObj : [{"id":2106280000003226,"userUsername":"1774****770","nickName":"\\u5fae\\u002a\\u002a\\u002a","userImg":"https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132","rate":5,"rateFlag":1,"content":"环境很好，东西也很好吃","createTime":1624851114000,"orderCreateTime":1624850441000,"topflag":null,"isHideUserName":0,"mpAttrList":null,"mpShinePicList":[],"replyContent":null,"replyContentTime":null,"addMPCommentVOList":null,"commentType":null,"canEdit":null,"mpName":"服务类商家测试商品2-单规格","mpCode":"2106200000005210","orderCode":"210628362401332567","mpId":2106200000005368,"mpPicUrl":"https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624175957732_98.7500208775208_e687ea0e-ff6a-4250-8573-eb3d1d226b9f.png","channelCode":"110001","checkFlag":null,"parentId":null,"selfLike":0,"upNum":0,"isCommentatorSee":0,"userId":2106220000005567,"selfComment":0,"upNumStr":"0"}]
             * total : 0
             */

            private int total;
            private List<ListObjBean> listObj;

            public int getTotal() {
                return total;
            }


            public void setTotal(int total) {
                this.total = total;
            }

            public List<ListObjBean> getListObj() {
                return listObj;
            }

            public void setListObj(List<ListObjBean> listObj) {
                this.listObj = listObj;
            }

            public static class ListObjBean {
                /**
                 * id : 2106280000003226
                 * userUsername : 1774****770
                 * nickName : \u5fae\u002a\u002a\u002a
                 * userImg : https://thirdwx.qlogo.cn/mmopen/vi_32/POgEwh4mIHO4nibH0KlMECNjjGxQUq24ZEaGT4poC6icRiccVGKSyXwibcPq4BWmiaIGuG1icwxaQX6grC9VemZoJ8rg/132
                 * rate : 5
                 * rateFlag : 1
                 * content : 环境很好，东西也很好吃
                 * createTime : 1624851114000
                 * orderCreateTime : 1624850441000
                 * topflag : null
                 * isHideUserName : 0
                 * mpAttrList : null
                 * mpShinePicList : []
                 * replyContent : null
                 * replyContentTime : null
                 * addMPCommentVOList : null
                 * commentType : null
                 * canEdit : null
                 * mpName : 服务类商家测试商品2-单规格
                 * mpCode : 2106200000005210
                 * orderCode : 210628362401332567
                 * mpId : 2106200000005368
                 * mpPicUrl : https://public-2020.ks3-cn-shanghai.ksyun.com/stg/back-product/1624175957732_98.7500208775208_e687ea0e-ff6a-4250-8573-eb3d1d226b9f.png
                 * channelCode : 110001
                 * checkFlag : null
                 * parentId : null
                 * selfLike : 0
                 * upNum : 0
                 * isCommentatorSee : 0
                 * userId : 2106220000005567
                 * selfComment : 0
                 * upNumStr : 0
                 */

                private long id;
                private String userUsername;
                private String nickName;
                private String userImg;
                private int rate;
                private int rateFlag;
                private String content;
                private String createTime;
                private long orderCreateTime;
                private String topflag;
                private int isHideUserName;
                private Object mpAttrList;
                private String replyContent;
                private long replyContentTime;
                private ArrayList<addMPCommentVOItem> addMPCommentVOList;
                private int commentType;
                private Object canEdit;
                private String mpName;
                private String mpCode;
                private String orderCode;
                private long mpId;
                private String mpPicUrl;
                private String channelCode;
                private Object checkFlag;
                private long parentId;
                private int selfLike;
                private int upNum;
                private int isCommentatorSee;
                private long userId;
                private int selfComment;
                private String upNumStr;
                private List<String> mpShinePicList;

                public Long mainMpId;
                public Long merchantId;
                public Long shopId;
                public String userNickname;
                public Object mpAttr;
                public Object mainOrderCode;
                public Integer isAdd;
                public MerchantProductCommentShineDTO snsMerchantProductCommentShine;
                public Object snsMpCommentReplyList;
                public Object followUpCommentList;
                public Boolean up;


                public static class MerchantProductCommentShineDTO{
                    public String mpCommentId;
                    public List<String> pic;
                    public String videoUrl;
                    public String videoCover;
                }
                public long getId() {
                    return id;
                }

                public static class addMPCommentVOItem {

                    /**
                     * addContent : 追加评论
                     * addContentId : 2107250000024072
                     * addContentTime : 1627202610000
                     * addMpShinePicList : ["http://public-2020.ks3-cn-shanghai.ksyun.com/stg/social/1627202608898_61.78946289739999_7ac5dba0-c920-4592-9d23-77138560dd5b.png@base@tag=imgScale&q=80&m=0&h=800&w=800"]
                     * replyAddContent : 商家回复2
                     * replyAddContentTime : 1627202660000
                     */

                    private String addContent;
                    private long addContentId;
                    private long addContentTime;
                    private String replyAddContent;
                    private long replyAddContentTime;
                    private List<String> addMpShinePicList;

                    public String getAddContent() {
                        return addContent;
                    }

                    public void setAddContent(String addContent) {
                        this.addContent = addContent;
                    }

                    public long getAddContentId() {
                        return addContentId;
                    }

                    public void setAddContentId(long addContentId) {
                        this.addContentId = addContentId;
                    }

                    public long getAddContentTime() {
                        return addContentTime;
                    }

                    public void setAddContentTime(long addContentTime) {
                        this.addContentTime = addContentTime;
                    }

                    public String getReplyAddContent() {
                        return replyAddContent;
                    }

                    public void setReplyAddContent(String replyAddContent) {
                        this.replyAddContent = replyAddContent;
                    }

                    public long getReplyAddContentTime() {
                        return replyAddContentTime;
                    }

                    public void setReplyAddContentTime(long replyAddContentTime) {
                        this.replyAddContentTime = replyAddContentTime;
                    }

                    public List<String> getAddMpShinePicList() {
                        return addMpShinePicList;
                    }

                    public void setAddMpShinePicList(List<String> addMpShinePicList) {
                        this.addMpShinePicList = addMpShinePicList;
                    }
                }

                public void setId(long id) {
                    this.id = id;
                }

                public String getUserUsername() {
                    return userUsername;
                }

                public void setUserUsername(String userUsername) {
                    this.userUsername = userUsername;
                }

                public String getNickName() {

                    return nickName;
                }

                public void setNickName(String nickName) {
                    this.nickName = nickName;
                }

                public String getUserImg() {
                    return userImg;
                }

                public void setUserImg(String userImg) {
                    this.userImg = userImg;
                }

                public int getRate() {
                    return rate;
                }

                public void setRate(int rate) {
                    this.rate = rate;
                }

                public int getRateFlag() {
                    return rateFlag;
                }

                public void setRateFlag(int rateFlag) {
                    this.rateFlag = rateFlag;
                }

                public String getContent() {
                    return content;
                }

                public void setContent(String content) {
                    this.content = content;
                }

                public String getCreateTime() {
                    return createTime;
                }

                public void setCreateTime(String createTime) {
                    this.createTime = createTime;
                }

                public long getOrderCreateTime() {
                    return orderCreateTime;
                }

                public void setOrderCreateTime(long orderCreateTime) {
                    this.orderCreateTime = orderCreateTime;
                }

                public String getTopflag() {
                    return topflag;
                }

                public void setTopflag(String topflag) {
                    this.topflag = topflag;
                }

                public int getIsHideUserName() {
                    return isHideUserName;
                }

                public void setIsHideUserName(int isHideUserName) {
                    this.isHideUserName = isHideUserName;
                }

                public Object getMpAttrList() {
                    return mpAttrList;
                }

                public void setMpAttrList(Object mpAttrList) {
                    this.mpAttrList = mpAttrList;
                }

                public String getReplyContent() {
                    return replyContent;
                }

                public void setReplyContent(String replyContent) {
                    this.replyContent = replyContent;
                }

                public long getReplyContentTime() {
                    return replyContentTime;
                }

                public void setReplyContentTime(long replyContentTime) {
                    this.replyContentTime = replyContentTime;
                }

                public ArrayList<addMPCommentVOItem> getAddMPCommentVOList() {
                    return addMPCommentVOList;
                }

                public void setAddMPCommentVOList(ArrayList<addMPCommentVOItem> addMPCommentVOList) {
                    this.addMPCommentVOList = addMPCommentVOList;
                }

                public int getCommentType() {
                    return commentType;
                }

                public void setCommentType(int commentType) {
                    this.commentType = commentType;
                }

                public Object getCanEdit() {
                    return canEdit;
                }

                public void setCanEdit(Object canEdit) {
                    this.canEdit = canEdit;
                }

                public String getMpName() {
                    return mpName;
                }

                public void setMpName(String mpName) {
                    this.mpName = mpName;
                }

                public String getMpCode() {
                    return mpCode;
                }

                public void setMpCode(String mpCode) {
                    this.mpCode = mpCode;
                }

                public String getOrderCode() {
                    return orderCode;
                }

                public void setOrderCode(String orderCode) {
                    this.orderCode = orderCode;
                }

                public long getMpId() {
                    return mpId;
                }

                public void setMpId(long mpId) {
                    this.mpId = mpId;
                }

                public String getMpPicUrl() {
                    return mpPicUrl;
                }

                public void setMpPicUrl(String mpPicUrl) {
                    this.mpPicUrl = mpPicUrl;
                }

                public String getChannelCode() {
                    return channelCode;
                }

                public void setChannelCode(String channelCode) {
                    this.channelCode = channelCode;
                }

                public Object getCheckFlag() {
                    return checkFlag;
                }

                public void setCheckFlag(Object checkFlag) {
                    this.checkFlag = checkFlag;
                }

                public long getParentId() {
                    return parentId;
                }

                public void setParentId(long parentId) {
                    this.parentId = parentId;
                }

                public int getSelfLike() {
                    return selfLike;
                }

                public void setSelfLike(int selfLike) {
                    this.selfLike = selfLike;
                }

                public int getUpNum() {
                    return upNum;
                }

                public void setUpNum(int upNum) {
                    this.upNum = upNum;
                }

                public int getIsCommentatorSee() {
                    return isCommentatorSee;
                }

                public void setIsCommentatorSee(int isCommentatorSee) {
                    this.isCommentatorSee = isCommentatorSee;
                }

                public long getUserId() {
                    return userId;
                }

                public void setUserId(long userId) {
                    this.userId = userId;
                }

                public int getSelfComment() {
                    return selfComment;
                }

                public void setSelfComment(int selfComment) {
                    this.selfComment = selfComment;
                }

                public String getUpNumStr() {
                    return upNumStr;
                }

                public void setUpNumStr(String upNumStr) {
                    this.upNumStr = upNumStr;
                }

                public List<String> getMpShinePicList() {
                    return mpShinePicList;
                }

                public void setMpShinePicList(List<String> mpShinePicList) {
                    this.mpShinePicList = mpShinePicList;
                }
            }
        }

        public static class MpLabelListBean {
            private String labelName;
            private int labelNum;
            private int labelflag;
            private boolean isSelect;//是否选中

            public String getLabelName() {
                return labelName;
            }

            public void setLabelName(String labelName) {
                this.labelName = labelName;
            }

            public int getLabelNum() {
                return labelNum;
            }

            public void setLabelNum(int labelNum) {
                this.labelNum = labelNum;
            }

            public int getLabelflag() {
                return labelflag;
            }

            public void setLabelflag(int labelflag) {
                this.labelflag = labelflag;
            }

            public boolean isSelect() {
                return isSelect;
            }

            public void setSelect(boolean select) {
                isSelect = select;
            }
        }
    }
}
