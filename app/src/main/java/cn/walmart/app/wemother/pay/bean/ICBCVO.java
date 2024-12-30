package cn.walmart.app.wemother.pay.bean;

public class ICBCVO {

    /**
     * app_id : 10000000000000176015
     * msg_id : 32810b6d01e908988aeba398252b594f5801
     * format : json
     * charset : UTF-8
     * sign_type : RSA2
     * timestamp : 2020-06-28 20:35:35
     * biz_content : {"interfaceName":"ICBC_WAPB_B2C","interfaceVersion":"1.0.0.6","orderDate":"20200601203535","orderid":"20062820351547770111","amount":"5790","installmentTimes":"1","curType":"001","merID":"150704990127","mer_prtcl_no":"1507049901270201","merAcct":"1502206029622103205","icbcappid":"10000000000000176015","verifyJoinFlag":"0","Language":"zh_CN","goodsName":"20062820351547770111","remark1":"20200629083535","merURL":"https://pre.yijiago.com/index.php/openapi/ectools_payment/parse/ectools_payment_plugin_icbcpayApp/callback/","merVAR":"","notifyType":"HS","returnUrl":"","clientType":"1","mer_custom_ip":"172.16.0.70"}
     * sign : I6yoevtcO27Z+s4HvBcyDQZlqTYwFMpVz2v9i5+C5EieGqQLOjYcRy0yeAWalx9XjM6uNdN35723X/IFGl56oBPzOXdFHRtu1qDb1PVHEmWDIhgmQRPhqin7Lqu0bhyP4rSnlWI8avM9WFd4+La6E6jKrRY6/8e1Z86eNQn7Hh/LeWtJJJ+cDVSDXJlCRbccUVPJ29cVRIk3bp9R/Tw8gayBxVCh4mgItpiG3Yp3ytM1hxXrKPpFsCM5niLaY25DmySOSLq6Ha6mv4kxPzC9etRP/Itd5KdaQir+YY3pIKxzx4VDjjCmqFj0qxmCgk0tGjLndIn8DgoHqTlziRUeyQ==
     * h5domain : https://vip3b2c.dccnet.com.cn
     * h5domain2 : https://acq-3.dccnet.com.cn
     * appdomain : https://apipcs3.dccnet.com.cn
     */

    private String app_id;
    private String msg_id;
    private String format;
    private String charset;
    private String sign_type;
    private String timestamp;
    private String biz_content;
    private String sign;
    private String h5domain;
    private String h5domain2;
    private String appdomain;

    public String getApp_id() {
        return app_id;
    }

    public void setApp_id(String app_id) {
        this.app_id = app_id;
    }

    public String getMsg_id() {
        return msg_id;
    }

    public void setMsg_id(String msg_id) {
        this.msg_id = msg_id;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getCharset() {
        return charset;
    }

    public void setCharset(String charset) {
        this.charset = charset;
    }

    public String getSign_type() {
        return sign_type;
    }

    public void setSign_type(String sign_type) {
        this.sign_type = sign_type;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public String getBiz_content() {
        return biz_content;
    }

    public void setBiz_content(String biz_content) {
        this.biz_content = biz_content;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

    public String getH5domain() {
        return h5domain;
    }

    public void setH5domain(String h5domain) {
        this.h5domain = h5domain;
    }

    public String getH5domain2() {
        return h5domain2;
    }

    public void setH5domain2(String h5domain2) {
        this.h5domain2 = h5domain2;
    }

    public String getAppdomain() {
        return appdomain;
    }

    public void setAppdomain(String appdomain) {
        this.appdomain = appdomain;
    }

}
