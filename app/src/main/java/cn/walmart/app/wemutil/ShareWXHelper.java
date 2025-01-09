package cn.walmart.app.wemutil;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.tencent.mm.opensdk.modelmsg.SendMessageToWX;
import com.tencent.mm.opensdk.modelmsg.WXImageObject;
import com.tencent.mm.opensdk.modelmsg.WXMediaMessage;
import com.tencent.mm.opensdk.modelmsg.WXMiniProgramObject;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

import java.io.ByteArrayOutputStream;

import cn.walmart.app.BuildConfig;
import cn.walmart.app.R;
import cn.walmart.app.wemutil.constant.Constant;
import cn.walmart.app.wemwidget.popup.ShareNavPopup;

//微信分享工具
public class ShareWXHelper {

    private static ShareWXHelper sInstance;


    private static final int THUMB_SIZE = 300;

    public static ShareWXHelper getInstance() {
        if (sInstance == null) {
            synchronized (ShareWXHelper.class) {
                if (sInstance == null) {
                    sInstance = new ShareWXHelper();
                }
            }
        }

        return sInstance;
    }

    /**
     * 商品分享到微信联系人（需传入商品id）
     *
     * @param goodsId     商品id
     * @param resource    背景图Bitmap
     * @param title       小程序消息title
     * @param description 小程序消息内容
     * @param shareUrl    兼容低版本的网页链接
     */
    public void shareMimiProgramGood(Context mContext, String goodsId, Bitmap resource, String title, String description, String shareUrl, String shareCode, String urlType) {
        WXMiniProgramObject miniProgramObj = new WXMiniProgramObject();
        miniProgramObj.webpageUrl = shareUrl; // 兼容低版本的网页链接
        miniProgramObj.miniprogramType = BuildConfig.DEBUG ? WXMiniProgramObject.MINIPROGRAM_TYPE_PREVIEW : WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE;// 正式版:0，测试版:1，体验版:2
        miniProgramObj.userName = Constant.sdk.tencent.MINI_APP_ID; // 小程序原始id
        miniProgramObj.path = String.format("/pages/goods/pages/index?mpid=%s&shareCode=%s", goodsId,shareCode);
        // 小程序页面路径；对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"

        WXMediaMessage msg = new WXMediaMessage(miniProgramObj);
        msg.title = title;                           // 小程序消息title
        msg.description = description;                 // 小程序消息desc

        if (null != resource && !resource.isRecycled()) {
            //Bitmap scaledBitmap = Bitmap.createScaledBitmap(resource, 300, 300, true);
            msg.thumbData = bmpToByteArray(resource, true, false,urlType);                  // 小程序消息封面图片，小于128k
        }


        SendMessageToWX.Req req = new SendMessageToWX.Req();
        req.transaction = buildTransaction("miniProgram");
        req.message = msg;
        req.scene = SendMessageToWX.Req.WXSceneSession;

        WXAPIFactory.createWXAPI(mContext, Constant.sdk.tencent.WE_CHAT_APP_ID).sendReq(req);
    }





    /**
     * 分享小程序
     *
     * @param hermesId    团id
     * @param resource    背景图Bitmap
     * @param title       小程序消息title
     * @param description 小程序消息内容
     * @param shareUrl    兼容低版本的网页链接
     */
    public void shareMimiProgram(Context mContext, int shareType, String hermesId, String shareCode, Bitmap resource, String title, String description, String shareUrl, String urlType) {
        WXMiniProgramObject miniProgramObj = new WXMiniProgramObject();
        miniProgramObj.webpageUrl = shareUrl; // 兼容低版本的网页链接
        if (BuildConfig.DEBUG) {
            //体验版
            miniProgramObj.miniprogramType = WXMiniProgramObject.MINIPROGRAM_TYPE_PREVIEW;// 正式版:0，测试版:1，体验版:2
        } else {
            //正式版
            miniProgramObj.miniprogramType = WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE;// 正式版:0，测试版:1，体验版:2
        }
        miniProgramObj.userName = Constant.sdk.tencent.MINI_APP_ID; // 小程序原始id

        if (shareType == ShareNavPopup.TYPE_TUAN) {
            miniProgramObj.path = String.format(Constant.web.URL_GROUP_INDEX, hermesId, shareCode);
        } else if (shareType == ShareNavPopup.TYPE_TUAN_ACTIVE) {
            miniProgramObj.path = String.format(Constant.web.URL_GROUP_ACTIVE, hermesId, shareCode);
        } else if (shareType == ShareNavPopup.TYPE_ORDER) {
            miniProgramObj.path = String.format(Constant.web.URL_GROUP_INDEX, hermesId, shareCode);
        } else if (shareType == ShareNavPopup.TYPE_SECOND_KILL) {
            miniProgramObj.path = String.format(Constant.web.URL_SECOND_KILL + "?promotionId=%s", hermesId);
        } else {
            // 没有匹配类型
        }
        LogUtils.e("ShareWXHelper", "miniProgramObj.webpageUrl:" + miniProgramObj.webpageUrl);
        LogUtils.e("ShareWXHelper", "miniProgramObj.path:" + miniProgramObj.path);

        // 小程序页面路径；对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"

        WXMediaMessage msg = new WXMediaMessage(miniProgramObj);
        msg.title = title;                           // 小程序消息title
        msg.description = description;                 // 小程序消息desc

        if (resource != null && !resource.isRecycled()) {
            //Bitmap scaledBitmap = Bitmap.createScaledBitmap(resource, 300, 300, true);
            //if (scaledBitmap != null) {
                msg.thumbData = bmpToByteArray(resource, true, false, urlType);                  // 小程序消息封面图片，小于128k
            //}
        }
        SendMessageToWX.Req req = new SendMessageToWX.Req();
        req.transaction = buildTransaction("miniProgram");
        req.message = msg;
        req.scene = SendMessageToWX.Req.WXSceneSession;

        WXAPIFactory.createWXAPI(mContext, Constant.sdk.tencent.WE_CHAT_APP_ID).sendReq(req);
    }

    /**
     * 店铺以及活动分享到联系人
     *
     * @param resource    背景图Bitmap
     * @param title       小程序消息title
     * @param description 小程序消息内容
     * @param shareUrl    兼容低版本的网页链接
     *                    <p>
     *                    /pages/SubChannel/pages/zhitong/zhitong?link=%s  这个path后面需要修改，待处理
     */
    public void shareMimiProgramShopAndActive(Context mContext, Bitmap resource, String title, String description, String shareUrl) {
        WXMiniProgramObject miniProgramObj = new WXMiniProgramObject();
        miniProgramObj.webpageUrl = shareUrl; // 兼容低版本的网页链接
        miniProgramObj.miniprogramType = BuildConfig.DEBUG ? WXMiniProgramObject.MINIPROGRAM_TYPE_PREVIEW : WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE;// 正式版:0，测试版:1，体验版:2
        miniProgramObj.userName = Constant.sdk.tencent.MINI_APP_ID; // 小程序原始id
        miniProgramObj.path = shareUrl;
        // 小程序页面路径；对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"

        WXMediaMessage msg = new WXMediaMessage(miniProgramObj);
        msg.title = title;                           // 小程序消息title
        msg.description = description;                 // 小程序消息desc

        if (resource != null && !resource.isRecycled()) {
            //Bitmap scaledBitmap = Bitmap.createScaledBitmap(resource, 300, 300, true);
            msg.thumbData = bmpToByteArray(resource, true, false, "");                  // 小程序消息封面图片，小于128k
        }
        SendMessageToWX.Req req = new SendMessageToWX.Req();
        req.transaction = buildTransaction("miniProgram");
        req.message = msg;
        req.scene = SendMessageToWX.Req.WXSceneSession;

        WXAPIFactory.createWXAPI(mContext, Constant.sdk.tencent.WE_CHAT_APP_ID).sendReq(req);
    }
    public void shareMimiProgramShopAndRedBackageActive(Context mContext, Bitmap resource, String title, String description, String shareUrl,String orderCode) {
        WXMiniProgramObject miniProgramObj = new WXMiniProgramObject();
        if (BuildConfig.DEBUG) {
            //体验版
            miniProgramObj.miniprogramType = WXMiniProgramObject.MINIPROGRAM_TYPE_PREVIEW;// 正式版:0，测试版:1，体验版:2
        } else {
            //正式版
            miniProgramObj.miniprogramType = WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE;// 正式版:0，测试版:1，体验版:2
        }

        miniProgramObj.webpageUrl = shareUrl; // 兼容低版本的网页链接
        miniProgramObj.miniprogramType = BuildConfig.DEBUG ? WXMiniProgramObject.MINIPROGRAM_TYPE_PREVIEW : WXMiniProgramObject.MINIPTOGRAM_TYPE_RELEASE;// 正式版:0，测试版:1，体验版:2
        miniProgramObj.userName = Constant.sdk.tencent.MINI_APP_ID; // 小程序原始id
        miniProgramObj.path = String.format("/pages/redPacket/pages/index/index?orderCode=%s", orderCode);
        // 小程序页面路径；对于小游戏，可以只传入 query 部分，来实现传参效果，如：传入 "?foo=bar"

        WXMediaMessage msg = new WXMediaMessage(miniProgramObj);
        msg.title = title;                           // 小程序消息title
        msg.description = description;                 // 小程序消息desc

        if (resource != null && !resource.isRecycled()) {
            //Bitmap scaledBitmap = Bitmap.createScaledBitmap(resource, 300, 300, true);
            msg.thumbData = bmpToByteArray(resource, true, false, "");                  // 小程序消息封面图片，小于128k
        }
        SendMessageToWX.Req req = new SendMessageToWX.Req();
        req.transaction = buildTransaction("miniProgram");
        req.message = msg;
        req.scene = SendMessageToWX.Req.WXSceneSession;

        WXAPIFactory.createWXAPI(mContext, Constant.sdk.tencent.WE_CHAT_APP_ID).sendReq(req);
    }





    /**
     * 图片分享
     *
     * @param targetScene 分享到对话:
     *                    SendMessageToWX.Req.WXSceneSession
     *                    分享到朋友圈:
     *                    SendMessageToWX.Req.WXSceneTimeline
     * @param resource    图片Bitmap
     */
    public void shareImage(Context mContext, int targetScene, Bitmap resource) {
//        Bitmap bmp = BitmapFactory.decodeResource(mContext.getResources(), R.mipmap.add_black);
        // 初始化 WXImageObject 和 WXMediaMessage 对象
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // 第二个参数是压缩质量，100表示不压缩，值越小压缩率越高，但图像质量越低
        resource.compress(Bitmap.CompressFormat.JPEG, 50, baos);
        byte[] compressedBitmap = baos.toByteArray();
        WXImageObject imgObj = new WXImageObject(compressedBitmap);
        WXMediaMessage msg = new WXMediaMessage();
        msg.mediaObject = imgObj;

        // 设置缩略图
        if (null != resource && !resource.isRecycled()) {
            Bitmap thumbBmp = Bitmap.createScaledBitmap(resource, THUMB_SIZE, THUMB_SIZE, true);
            msg.thumbData = bmpToByteArray(thumbBmp, true, true,"");
        }

        // 构造一个Req
        SendMessageToWX.Req req = new SendMessageToWX.Req();
        req.transaction = buildTransaction("img");
        req.message = msg;
        req.scene = targetScene;
        // req.userOpenId = getOpenId();
        // 调用api接口，发送数据到微信
        WXAPIFactory.createWXAPI(mContext, Constant.sdk.tencent.WE_CHAT_APP_ID).sendReq(req);
    }

    public byte[] bmpToByteArray(final Bitmap bmp, final boolean needRecycle, boolean needCompress, String urlType) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if(needCompress){
            bmp.compress(Bitmap.CompressFormat.JPEG, 50, output);
        }else {
            //图片有点湖，不压缩了
            if(!StringUtil.isEmpty(urlType) && ".jpg".equals(urlType)){
                bmp.compress(Bitmap.CompressFormat.JPEG, 100, output);

                int options = 100;
                while (output.toByteArray().length > 131072 && options != 10) {
                    output.reset(); //清空output
                    bmp.compress(Bitmap.CompressFormat.JPEG, options, output);//这里压缩options%，把压缩后的数据存放到output中
                    options -= 10;
                }

            }else {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, output);

                int options = 100;
                while (output.toByteArray().length > 131072 && options != 10) {
                    output.reset(); //清空output
                    bmp.compress(Bitmap.CompressFormat.JPEG, options, output);//这里压缩options%，把压缩后的数据存放到output中
                    options -= 10;
                }

            }
        }
        if (needRecycle) {
            bmp.recycle();
        }

        byte[] result = output.toByteArray();
        try {
            output.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    private String buildTransaction(final String type) {
        return (type == null) ? String.valueOf(System.currentTimeMillis()) : type + System.currentTimeMillis();
    }
}
