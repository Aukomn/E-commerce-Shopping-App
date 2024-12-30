package cn.walmart.app.wemother.shop.shopdetails.bean;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.List;

/**
 * 作者：张海清
 * 商家信息
 */
public class ServiceShopInfoBean implements Parcelable {

    /**
     * code : 0
     * data : {"listObj":[],"total":0}
     * fullStackTrace : null
     * message : null
     * new : null
     * success : true
     * total : null
     * trace : null
     * ut : null
     */

    private String code;
    private DataBean data;
    private String fullStackTrace;
    private String message;
    private boolean success;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public Object getFullStackTrace() {
        return fullStackTrace;
    }

    public void setFullStackTrace(String fullStackTrace) {
        this.fullStackTrace = fullStackTrace;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }


    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public static class DataBean implements Parcelable {
        /**
         * listObj : []
         * total : 0
         */

        private int total;
        private List<Item> listObj;

        public int getTotal() {
            return total;
        }

        public void setTotal(int total) {
            this.total = total;
        }

        public List<Item> getListObj() {
            return listObj;
        }

        public void setListObj(List<Item> listObj) {
            this.listObj = listObj;
        }

        public static class Item implements Parcelable {
            private String certificateName;
            private String createTime;
            private String createUserName;
            private String description;
            private String fileUrl;

            public String getCertificateName() {
                return certificateName;
            }

            public void setCertificateName(String certificateName) {
                this.certificateName = certificateName;
            }

            public String getCreateTime() {
                return createTime;
            }

            public void setCreateTime(String createTime) {
                this.createTime = createTime;
            }

            public String getCreateUserName() {
                return createUserName;
            }

            public void setCreateUserName(String createUserName) {
                this.createUserName = createUserName;
            }

            public String getDescription() {
                return description;
            }

            public void setDescription(String description) {
                this.description = description;
            }

            public String getFileUrl() {
                return fileUrl;
            }

            public void setFileUrl(String fileUrl) {
                this.fileUrl = fileUrl;
            }

            @Override
            public int describeContents() {
                return 0;
            }

            @Override
            public void writeToParcel(Parcel dest, int flags) {
                dest.writeString(this.certificateName);
                dest.writeString(this.createTime);
                dest.writeString(this.createUserName);
                dest.writeString(this.description);
                dest.writeString(this.fileUrl);
            }

            public Item() {
            }

            protected Item(Parcel in) {
                this.certificateName = in.readString();
                this.createTime = in.readString();
                this.createUserName = in.readString();
                this.description = in.readString();
                this.fileUrl = in.readString();
            }

            public static final Creator<Item> CREATOR = new Creator<Item>() {
                @Override
                public Item createFromParcel(Parcel source) {
                    return new Item(source);
                }

                @Override
                public Item[] newArray(int size) {
                    return new Item[size];
                }
            };
        }

        @Override
        public int describeContents() {
            return 0;
        }

        @Override
        public void writeToParcel(Parcel dest, int flags) {
            dest.writeInt(this.total);
            dest.writeList(this.listObj);
        }

        public DataBean() {
        }

        protected DataBean(Parcel in) {
            this.total = in.readInt();
            this.listObj = new ArrayList<Item>();
            in.readList(this.listObj, Item.class.getClassLoader());
        }

        public static final Creator<DataBean> CREATOR = new Creator<DataBean>() {
            @Override
            public DataBean createFromParcel(Parcel source) {
                return new DataBean(source);
            }

            @Override
            public DataBean[] newArray(int size) {
                return new DataBean[size];
            }
        };
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.code);
        dest.writeParcelable(this.data, flags);
        dest.writeString(this.fullStackTrace);
        dest.writeString(this.message);
        dest.writeByte(this.success ? (byte) 1 : (byte) 0);
    }

    public ServiceShopInfoBean() {
    }

    protected ServiceShopInfoBean(Parcel in) {
        this.code = in.readString();
        this.data = in.readParcelable(DataBean.class.getClassLoader());
        this.fullStackTrace = in.readString();
        this.message = in.readString();
        this.success = in.readByte() != 0;
    }

    public static final Parcelable.Creator<ServiceShopInfoBean> CREATOR = new Parcelable.Creator<ServiceShopInfoBean>() {
        @Override
        public ServiceShopInfoBean createFromParcel(Parcel source) {
            return new ServiceShopInfoBean(source);
        }

        @Override
        public ServiceShopInfoBean[] newArray(int size) {
            return new ServiceShopInfoBean[size];
        }
    };
}
