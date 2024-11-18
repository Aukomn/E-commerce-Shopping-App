package com.yijiago.ecstore.address.bean;

/**
 * ClassName: AddAddressFromBean
 * Description:
 *
 * @author zhuming
 * @package_name com.yijiago.ecstore.address.bean
 * @date 2021/7/30 10:36 PM
 */
public class AddAddressFromBean {
    public String code;
    public long data;
    public boolean success;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public long getData() {
        return data;
    }

    public void setData(long data) {
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
