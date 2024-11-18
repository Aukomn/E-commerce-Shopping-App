package com.yijiago.ecstore.launcher.bean;

import com.yijiago.ecstore.platform.home.bean.Link;

import java.util.List;

public class ADInfoPhp {
    private String bgColor;
    private Integer companyId;
    private Long createTime;
    private String createUsername;
    private Long endDate;
    private Long id;
    private Integer isDeleted;
    private String lang;
    private List<ModuleListBean> moduleList;
    private String name;
    private Integer platform;
    private Long startDate;
    private Integer type;


    public String getBgColor() {
        return bgColor;
    }

    public void setBgColor(String bgColor) {
        this.bgColor = bgColor;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }


    public String getCreateUsername() {
        return createUsername;
    }

    public void setCreateUsername(String createUsername) {
        this.createUsername = createUsername;
    }


    public Long getEndDate() {
        return endDate;
    }

    public void setEndDate(Long endDate) {
        this.endDate = endDate;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }


    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }


    public List<ModuleListBean> getModuleList() {
        return moduleList;
    }

    public void setModuleList(List<ModuleListBean> moduleList) {
        this.moduleList = moduleList;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public Integer getPlatform() {
        return platform;
    }

    public void setPlatform(Integer platform) {
        this.platform = platform;
    }


    public Long getStartDate() {
        return startDate;
    }

    public void setStartDate(Long startDate) {
        this.startDate = startDate;
    }



    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public static class ModuleListBean {
        private Integer companyId;
        private Long createTime;
        private Object createUserid;
        private String createUsername;
        private Long endDate;
        private Long id;
        private Integer isDeleted;
        private String name;
        private Object remark;
        private Long startDate;
        private Integer status;
        private TemplateVariableBean templateVariable;
        private Object updateTime;
        private Object updateUserid;
        private Object updateUsername;

        public Integer getCompanyId() {
            return companyId;
        }

        public void setCompanyId(Integer companyId) {
            this.companyId = companyId;
        }

        public Long getCreateTime() {
            return createTime;
        }

        public void setCreateTime(Long createTime) {
            this.createTime = createTime;
        }

        public Object getCreateUserid() {
            return createUserid;
        }

        public void setCreateUserid(Object createUserid) {
            this.createUserid = createUserid;
        }

        public String getCreateUsername() {
            return createUsername;
        }

        public void setCreateUsername(String createUsername) {
            this.createUsername = createUsername;
        }


        public Long getEndDate() {
            return endDate;
        }

        public void setEndDate(Long endDate) {
            this.endDate = endDate;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public Integer getIsDeleted() {
            return isDeleted;
        }

        public void setIsDeleted(Integer isDeleted) {
            this.isDeleted = isDeleted;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }


        public Object getRemark() {
            return remark;
        }

        public void setRemark(Object remark) {
            this.remark = remark;
        }


        public Long getStartDate() {
            return startDate;
        }

        public void setStartDate(Long startDate) {
            this.startDate = startDate;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }


        public TemplateVariableBean getTemplateVariable() {
            return templateVariable;
        }

        public void setTemplateVariable(TemplateVariableBean templateVariable) {
            this.templateVariable = templateVariable;
        }

        public Object getUpdateTime() {
            return updateTime;
        }

        public void setUpdateTime(Object updateTime) {
            this.updateTime = updateTime;
        }

        public Object getUpdateUserid() {
            return updateUserid;
        }

        public void setUpdateUserid(Object updateUserid) {
            this.updateUserid = updateUserid;
        }

        public Object getUpdateUsername() {
            return updateUsername;
        }

        public void setUpdateUsername(Object updateUsername) {
            this.updateUsername = updateUsername;
        }

        public static class TemplateVariableBean {
            private List<String> channel;
            private String picUrl;
            private Link link;
            private AdDowntime adDowntime;
            private List<PictureListBean> pictureList;
            private Integer height;

            public AdDowntime getAdDowntime() {
                return adDowntime;
            }

            public void setAdDowntime(AdDowntime adDowntime) {
                this.adDowntime = adDowntime;
            }

            public Link getLink() {
                return link;
            }

            public void setLink(Link link) {
                this.link = link;
            }

            public String getPicUrl() {
                return picUrl;
            }

            public void setPicUrl(String picUrl) {
                this.picUrl = picUrl;
            }



            public List<String> getChannel() {
                return channel;
            }

            public void setChannel(List<String> channel) {
                this.channel = channel;
            }


            public List<PictureListBean> getPictureList() {
                return pictureList;
            }

            public void setPictureList(List<PictureListBean> pictureList) {
                this.pictureList = pictureList;
            }

            public Integer getHeight() {
                return height;
            }

            public void setHeight(Integer height) {
                this.height = height;
            }

            public static class PictureListBean {
                private String color;
                private String src;
                private LinkBean link;
                private Integer height;

                public String getColor() {
                    return color;
                }

                public void setColor(String color) {
                    this.color = color;
                }

                public String getSrc() {
                    return src;
                }

                public void setSrc(String src) {
                    this.src = src;
                }


                public LinkBean getLink() {
                    return link;
                }

                public void setLink(LinkBean link) {
                    this.link = link;
                }


                public Integer getHeight() {
                    return height;
                }

                public void setHeight(Integer height) {
                    this.height = height;
                }

                public static class LinkBean {
                }
            }
            public class AdDowntime{
                private Integer downTime;
                private Integer skipTime;

                public Integer getDownTime() {
                    return downTime;
                }

                public void setDownTime(Integer downTime) {
                    this.downTime = downTime;
                }

                public Integer getSkipTime() {
                    return skipTime;
                }

                public void setSkipTime(Integer skipTime) {
                    this.skipTime = skipTime;
                }
            }
        }
    }
}
