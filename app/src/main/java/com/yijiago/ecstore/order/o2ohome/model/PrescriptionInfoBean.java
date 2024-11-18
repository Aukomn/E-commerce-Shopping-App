package com.yijiago.ecstore.order.o2ohome.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * ClassName: PrescriptionInfoBean
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.order.o2ohome.model
 * @date 2021/8/9 10:08 PM
 */
public class PrescriptionInfoBean implements Parcelable {
    /**
     * 0 未选择 1 是 2 否
     */
    public int select1;
    public int select2;
    public int select3;
    public String presUrls;

    public PrescriptionInfoBean() {

    }

    protected PrescriptionInfoBean(Parcel in) {
        select1 = in.readInt();
        select2 = in.readInt();
        select3 = in.readInt();
        presUrls = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(select1);
        dest.writeInt(select2);
        dest.writeInt(select3);
        dest.writeString(presUrls);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<PrescriptionInfoBean> CREATOR = new Creator<PrescriptionInfoBean>() {
        @Override
        public PrescriptionInfoBean createFromParcel(Parcel in) {
            return new PrescriptionInfoBean(in);
        }

        @Override
        public PrescriptionInfoBean[] newArray(int size) {
            return new PrescriptionInfoBean[size];
        }
    };
}
