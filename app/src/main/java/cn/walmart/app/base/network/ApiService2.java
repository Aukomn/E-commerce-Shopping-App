package cn.walmart.app.base.network;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import cn.walmart.app.activities.bean.FloorSelectorBean;
import cn.walmart.app.activities.bean.FloorStoreListBean;
import cn.walmart.app.activities.bean.FloorStyleBean;
import cn.walmart.app.activities.bean.LotteryListBean;
import cn.walmart.app.activities.bean.LuckDrawBean;
import cn.walmart.app.address.bean.AddAddressFromBean;
import cn.walmart.app.address.bean.AddressListBean;
import cn.walmart.app.address.bean.AddressListItem;
import cn.walmart.app.arrivalshop.bean.MsgCountBean;
import cn.walmart.app.base.BaseReq;
import cn.walmart.app.bean.MainCouponResultBean;
import cn.walmart.app.bean.Result;
import cn.walmart.app.bean.Result2;
import cn.walmart.app.bean.ResultCode;
import cn.walmart.app.bean.ResultCode2;
import cn.walmart.app.bean.ShareInfoBean;
import cn.walmart.app.bean.UpgradeBean;
import cn.walmart.app.wemcategory.model.CategoryEntity;
import cn.walmart.app.wemcategory.model.CategoryProductsPriceEntity;
import cn.walmart.app.wemcategory.model.FilterEntity;
import cn.walmart.app.coupon.bean.CouponDetailBean;
import cn.walmart.app.coupon.bean.CouponUseRecordBean;
import cn.walmart.app.coupon.bean.GetCouponListBean;
import cn.walmart.app.coupon.bean.GetCouponNumBean;
import cn.walmart.app.coupon.bean.MyCouponDetail2Bean;
import cn.walmart.app.coupon.bean.MyCouponDetailBean;
import cn.walmart.app.wemhome.bean.MyCouponItemBean;
import cn.walmart.app.coupon.bean.MyCouponListBean;
import cn.walmart.app.depositcard.bean.DepositCardBillItemBean;
import cn.walmart.app.depositcard.bean.DepositCardCodeBean;
import cn.walmart.app.depositcard.bean.DepositCardItemBean;
import cn.walmart.app.wemother.goods.detail.model.EvaluateTag;
import cn.walmart.app.wemother.goods.detail.model.GoodsDelivery;
import cn.walmart.app.wemother.goods.detail.model.ReceiveCoupon;
import cn.walmart.app.wemother.goods.detail.model.RespCouponTag;
import cn.walmart.app.wemother.goods.detail.model.ReviewsData;
import cn.walmart.app.group.bean.ApplyRefundBean;
import cn.walmart.app.group.bean.ChiefPromotionBean;
import cn.walmart.app.group.bean.CommunityCouponsBean;
import cn.walmart.app.group.bean.CommunityGrouponCategoryBean;
import cn.walmart.app.group.bean.DistirbutionDetailChildBean;
import cn.walmart.app.group.bean.GoodsPosterBean;
import cn.walmart.app.group.bean.GroupAchievementBean;
import cn.walmart.app.group.bean.GroupBannerBean;
import cn.walmart.app.group.bean.GroupGoodsListBean;
import cn.walmart.app.group.bean.GroupGoodsMessageBean;
import cn.walmart.app.group.bean.GroupHomeSearchBean;
import cn.walmart.app.group.bean.GroupPeriodList;
import cn.walmart.app.group.bean.LastMonthThisMonthBean;
import cn.walmart.app.group.bean.PartnerShareListBean;
import cn.walmart.app.group.bean.PeriodCouponData;
import cn.walmart.app.group.bean.SelectionGoodsBean;
import cn.walmart.app.group.bean.SelfStationAmountBean;
import cn.walmart.app.group.bean.WithdrawalAmountBean;
import cn.walmart.app.group.bean.WithdrawalDetailListBean;
import cn.walmart.app.group.bean.WithdrawalResultBean;
import cn.walmart.app.group.bean.ZiTiScanResult;
import cn.walmart.app.launcher.bean.ADInfoPhp;
import cn.walmart.app.launcher.bean.EntryTerm;
import cn.walmart.app.launcher.bean.LauncherMessageBean;
import cn.walmart.app.launcher.bean.SignEntry;
import cn.walmart.app.launcher.bean.SignEntryResponse;
import cn.walmart.app.login.bean.DXVerificationResultsBean;
import cn.walmart.app.login.bean.EncryptionBean;
import cn.walmart.app.login.bean.LoginResult;
import cn.walmart.app.login.bean.LoginUTBean;
import cn.walmart.app.login.bean.MemberCashCouponBean;
import cn.walmart.app.login.bean.MemberInfoBean;
import cn.walmart.app.login.bean.SetPasswordCodeVerificationBean;
import cn.walmart.app.login.bean.SetPasswordResultBean;
import cn.walmart.app.login.bean.UserInfoBean;
import cn.walmart.app.login.bean.WXAccessTokenBean;
import cn.walmart.app.login.bean.WXLoginResultBean;
import cn.walmart.app.mall.MallVO;
import cn.walmart.app.messagecenter.bean.MessageListBean;
import cn.walmart.app.messagecenter.bean.MessageNotifyBean;
import cn.walmart.app.messagecenter.model.entity.MsgPage;
import cn.walmart.app.messagecenter.model.entity.UnreadMsg;
import cn.walmart.app.o2ohome.goods.bean.DetailPriceBean;
import cn.walmart.app.o2ohome.goods.bean.DetailPriceNewBean;
import cn.walmart.app.o2ohome.goods.bean.MerchantProductBean;
import cn.walmart.app.o2ohome.goods.bean.PromotionInfoBean;
import cn.walmart.app.o2ohome.shopdetails.bean.ChildCategoryBean;
import cn.walmart.app.o2ohome.shopdetails.bean.HomeShopCouponsTagsBean;
import cn.walmart.app.o2ohome.shopdetails.bean.NewServiceShopGoodBean;
import cn.walmart.app.o2ohome.shopdetails.bean.PosterListBean;
import cn.walmart.app.o2ohome.shopdetails.bean.RootCategoryWithNologinBean;
import cn.walmart.app.o2ohome.shopdetails.bean.StoreSoCountBean;
import cn.walmart.app.order.aftersales.bean.AfterSalesBean;
import cn.walmart.app.order.aftersales.bean.AfterSalesLogisticsBean;
import cn.walmart.app.order.aftersales.bean.AfterSalesReasonsBean;
import cn.walmart.app.order.aftersales.bean.AfterSalesResultBean;
import cn.walmart.app.order.aftersales.bean.AfterSalesResultBean1;
import cn.walmart.app.order.aftersales.bean.FillLogisticsBean;
import cn.walmart.app.order.aftersales.bean.LogisticsInfoBean;
import cn.walmart.app.order.aftersales.bean.RefundCauseBean;
import cn.walmart.app.order.comment.bean.AddCommentGoodsBean;
import cn.walmart.app.order.comment.bean.CommentGoodsBean;
import cn.walmart.app.order.comment.bean.QSInfoBean;
import cn.walmart.app.order.groupbuy.bean.MerchantSelfBean;
import cn.walmart.app.order.groupbuy.bean.SearchSelfStationBean;
import cn.walmart.app.wemorder.orderbean.DeliveryPSListtBean;
import cn.walmart.app.order.map.DeliverySelectBean;
import cn.walmart.app.order.map.DeliverySelectListtBean;
import cn.walmart.app.order.map.LogisticInfoDataBean;
import cn.walmart.app.wemorder.orderbean.TransportDataBean;
import cn.walmart.app.order.map.TransportTypeBean;
import cn.walmart.app.wemorder.allorder.bean.JdReturnTypeBean;
import cn.walmart.app.wemorder.allorder.bean.MyreverseordercenterRequest;
import cn.walmart.app.wemorder.allorder.bean.OrderListBean;
import cn.walmart.app.wemorder.allorder.bean.OrderListEntity;
import cn.walmart.app.wemorder.allorder.bean.TipsColorBean;
import cn.walmart.app.wemorder.allorder.bean.VerificationRecordOrderBean;
import cn.walmart.app.order.o2ohome.model.DeliveryTimeBean;
import cn.walmart.app.order.o2ohome.model.JiJiBaoBean;
import cn.walmart.app.order.o2ohome.model.SubmitOrderBean;
import cn.walmart.app.order.platform.bean.AllCouponPagingBean;
import cn.walmart.app.order.platform.bean.CancelReasonResp;
import cn.walmart.app.order.platform.bean.CancellationBean;
import cn.walmart.app.order.platform.bean.CouponInfo;
import cn.walmart.app.order.platform.bean.DeliveryAddressBean;
import cn.walmart.app.order.platform.bean.ExpressBean;
import cn.walmart.app.order.platform.bean.ExpressDeliveryInfoBean;
import cn.walmart.app.order.platform.bean.ExpressPriceBean;
import cn.walmart.app.order.platform.bean.InvoiceVO;
import cn.walmart.app.order.platform.bean.OnSiteInfoBean;
import cn.walmart.app.order.platform.bean.OnSiteSubmissionBean;
import cn.walmart.app.order.platform.bean.PickUpTimeBean;
import cn.walmart.app.order.platform.bean.ReceiveAddressBean;
import cn.walmart.app.order.platform.bean.ReturnAgainCartDataBean;
import cn.walmart.app.order.platform.bean.ShopMessageDataBean;
import cn.walmart.app.wemother.checkout.bean.CheckoutBean;
import cn.walmart.app.order.platform.bean2.OrderCodeBean;
import cn.walmart.app.order.platform.bean2.PayGatewayListBean;
import cn.walmart.app.wemother.checkout.bean.WalmartCheckoutBean;
import cn.walmart.app.order.service.bean.ShopInfoBean;
import cn.walmart.app.pay.bean.ArrivalTimeBean;
import cn.walmart.app.pay.bean.InternalAmountInfo;
import cn.walmart.app.pay.bean.PayFailResult;
import cn.walmart.app.pay.bean.PayResultBean;
import cn.walmart.app.pay.bean.PayStatusBean;
import cn.walmart.app.pay.bean.PaymentResultPopBean;
import cn.walmart.app.pay.bean.PromotionMsgBean;
import cn.walmart.app.pay.bean.RechargeAmountBean;
import cn.walmart.app.wemmodel.CartAdSourceBean;
import cn.walmart.app.wemcart.bean.NewCartBean;
import cn.walmart.app.wemcart.bean.PlusVipBean;
import cn.walmart.app.wemother.search.model.CartListBean;
import cn.walmart.app.platform.cate.bena.CategoryIdBean;
import cn.walmart.app.platform.cate.bena.CategoryLeftBean;
import cn.walmart.app.platform.cate.bena.CategoryTypeSecBean;
import cn.walmart.app.platform.goods.bean.AddCartReq;
import cn.walmart.app.platform.goods.bean.AttrData;
import cn.walmart.app.platform.goods.bean.AttrDataNew;
import cn.walmart.app.platform.goods.bean.AttributeBean;
import cn.walmart.app.platform.goods.bean.DescBean;
import cn.walmart.app.platform.goods.bean.GoodModuleDataBean;
import cn.walmart.app.platform.goods.bean.LimitNumBean;
import cn.walmart.app.platform.goods.bean.PicBean;
import cn.walmart.app.platform.goods.bean.ProductStatusBean;
import cn.walmart.app.platform.goods.bean.PromotionData;
import cn.walmart.app.platform.goods.bean.SaleStatus;
import cn.walmart.app.platform.goods.bean.ServiceBean;
import cn.walmart.app.platform.goods.bean.ServicePlanBean;
import cn.walmart.app.platform.goods.bean.ShareMoneyBean;
import cn.walmart.app.platform.goods.bean.ShuiFeiContent;
import cn.walmart.app.platform.goods.bean.StockStateBean;
import cn.walmart.app.platform.home.bean.ActivityCodeBean;
import cn.walmart.app.platform.home.bean.BirthdayBenefitsBean;
import cn.walmart.app.platform.home.bean.CmsCouponBean;
import cn.walmart.app.platform.home.bean.CmsGroupBean;
import cn.walmart.app.platform.home.bean.GoodsDistanceBean;
import cn.walmart.app.wemhome.bean.HomePopupADListBean;
import cn.walmart.app.platform.home.bean.HomePromotionBean;
import cn.walmart.app.platform.home.bean.HomepageStoreBean;
import cn.walmart.app.platform.home.bean.HoverWindowBean;
import cn.walmart.app.platform.home.bean.KillInfoBean;
import cn.walmart.app.platform.home.bean.MinPurchaseQtyBean;
import cn.walmart.app.platform.home.bean.PriceNewBean;
import cn.walmart.app.wemhome.bean.ReleasePageBean;
import cn.walmart.app.platform.home.bean.ShopStateBean;
import cn.walmart.app.platform.home.bean.StoreModuleDataBean;
import cn.walmart.app.platform.membercode.bean.MemberBannerBean;
import cn.walmart.app.platform.membercode.bean.NeedRealNameBean;
import cn.walmart.app.platform.membercode.bean.QrCodeBean;
import cn.walmart.app.platform.membercode.bean.RealNameBean;
import cn.walmart.app.wemother.search.bean.CartExtBean;
import cn.walmart.app.wemother.search.bean.FuzzySearchEntity;
import cn.walmart.app.wemother.search.bean.GoodsSearchBean;
import cn.walmart.app.wemother.search.bean.GroupCustomShareBean;
import cn.walmart.app.wemother.search.bean.HotwordSearchBean;
import cn.walmart.app.wemother.search.bean.PromotionDetailData;
import cn.walmart.app.wemother.search.bean.SearchEntity;
import cn.walmart.app.wemother.search.bean.SearchHistoryEntity;
import cn.walmart.app.wemother.search.bean.SearchTypeBean;
import cn.walmart.app.wemother.search.bean.ShopSearchBean;
import cn.walmart.app.wemother.search.bean.ValuWordSearchBean;
import cn.walmart.app.platform.usercenter.bean.ApplyPartnersBean;
import cn.walmart.app.platform.usercenter.bean.ArticleByCategoryBean;
import cn.walmart.app.platform.usercenter.bean.BankSignBean;
import cn.walmart.app.platform.usercenter.bean.BankYeBean;
import cn.walmart.app.platform.usercenter.bean.BuyCouponBean;
import cn.walmart.app.platform.usercenter.bean.BuyCouponRecordBean;
import cn.walmart.app.platform.usercenter.bean.CertificationBean;
import cn.walmart.app.platform.usercenter.bean.CheckCaptainBean;
import cn.walmart.app.platform.usercenter.bean.CheckOrderBean;
import cn.walmart.app.platform.usercenter.bean.CheckPwdBean;
import cn.walmart.app.platform.usercenter.bean.CmsCategoryListBean;
import cn.walmart.app.platform.usercenter.bean.CollectShopInfoBean;
import cn.walmart.app.platform.usercenter.bean.CollectionGoodBean;
import cn.walmart.app.platform.usercenter.bean.CollectionNumBean;
import cn.walmart.app.platform.usercenter.bean.CollectionShopBean;
import cn.walmart.app.platform.usercenter.bean.CommentNewAddBean;
import cn.walmart.app.platform.usercenter.bean.CommissionNewBean;
import cn.walmart.app.platform.usercenter.bean.CommissionSecBean;
import cn.walmart.app.platform.usercenter.bean.CompanyListBean;
import cn.walmart.app.platform.usercenter.bean.ConsumptionDetailsBean;
import cn.walmart.app.platform.usercenter.bean.CouponNumBean;
import cn.walmart.app.platform.usercenter.bean.EquityUsageRecordsBean;
import cn.walmart.app.platform.usercenter.bean.GetDeliveryTimeBean;
import cn.walmart.app.platform.usercenter.bean.GetMyCustomerBean;
import cn.walmart.app.platform.usercenter.bean.GetUrlPicBean;
import cn.walmart.app.platform.usercenter.bean.GroupOrderBean;
import cn.walmart.app.platform.usercenter.bean.GroupReciverBean;
import cn.walmart.app.platform.usercenter.bean.GroupReciverDetailBean;
import cn.walmart.app.platform.usercenter.bean.HasPayPassWordBean;
import cn.walmart.app.platform.usercenter.bean.IntegralListBean;
import cn.walmart.app.platform.usercenter.bean.InvoicingBalanceBean;
import cn.walmart.app.platform.usercenter.bean.InvoicingListBean;
import cn.walmart.app.platform.usercenter.bean.JiuLongDetailsListBean;
import cn.walmart.app.platform.usercenter.bean.JiuLongInterestsBean;
import cn.walmart.app.platform.usercenter.bean.JiuLongSalonBean;
import cn.walmart.app.platform.usercenter.bean.LookInvoiceData;
import cn.walmart.app.platform.usercenter.bean.MoneySaveCardBean;
import cn.walmart.app.platform.usercenter.bean.OrderStatusNumBean;
import cn.walmart.app.platform.usercenter.bean.PartnerDataBean;
import cn.walmart.app.platform.usercenter.bean.PartnerHeadListBean;
import cn.walmart.app.platform.usercenter.bean.PartnerUserDataBean;
import cn.walmart.app.platform.usercenter.bean.PartnersStatusBean;
import cn.walmart.app.platform.usercenter.bean.PrizeListBean;
import cn.walmart.app.platform.usercenter.bean.RechargeListBean;
import cn.walmart.app.platform.usercenter.bean.ReleaseUserBeanPageBean;
import cn.walmart.app.platform.usercenter.bean.SetPayPasswordBean;
import cn.walmart.app.platform.usercenter.bean.ShopBiaoQianBean;
import cn.walmart.app.platform.usercenter.bean.UserCenterHomePageAdPager;
import cn.walmart.app.platform.usercenter.bean.UserCenterTuiJianBean;
import cn.walmart.app.platform.usercenter.bean.VIPCouponBean;
import cn.walmart.app.platform.usercenter.bean.VipInterestsBean;
import cn.walmart.app.platform.usercenter.bean.ZiTiOrderListBean;
import cn.walmart.app.platform.usercenter.personinfo.PersonInfoBean;
import cn.walmart.app.seckill.bean.SecondKillGoodsList;
import cn.walmart.app.seckill.bean.SecondKillTimeList;
import cn.walmart.app.service.shopdetails.bean.CheckCollectedBean;
import cn.walmart.app.service.shopdetails.bean.OfflineInitOrderBean;
import cn.walmart.app.service.shopdetails.bean.OldOfflineInitOrderBean;
import cn.walmart.app.service.shopdetails.bean.PaymentBillDiscountBean;
import cn.walmart.app.service.shopdetails.bean.ServiceShopInfoBean;
import cn.walmart.app.service.shopdetails.bean.ShopCommentBean;
import cn.walmart.app.service.shopdetails.bean.ShopDetailBean;
import cn.walmart.app.service.shopdetails.bean.StorePayCouponBean;
import cn.walmart.app.widget.tabBar.TabEntityBean;
import io.reactivex.Observable;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FieldMap;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.PartMap;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;
import retrofit2.http.Url;

/**
 * 服务端对 POST 请求支持（key-value、json）不太友好，使用 GET 方式请求 请求公共参数，用户登录 token 已交由拦截器处理
 * {@link cn.walmart.app.base.network.interceptor.AppendParamsInterceptor}
 */
public interface ApiService2 {


    //平台首页
    @GET
    Observable<ResultCode<ReleasePageBean>> getReleasePage(
            @Url String url
    );

    //平台首页
    @GET("cms-web/api/cmsPage/getReleasePage")
    Observable<ResultCode<ADInfoPhp>> getReleasePageByType(
            @Query("type") String type
    );

    //平台首页
    @GET("cms-web/api/cmsPage/getReleasePage")
    Observable<ResultCode<ReleasePageBean>> getReleasePage(
            @Query("platform") String platform,
            @Query("lang") String lang,
            @Query("preview") String preview,
            @Query("type") String type,
            @Query("platformId") String platformId
    );

    //各业态平台首页
    @GET("cms-web/api/cmsPage/getReleasePage")
    Observable<ResultCode<ReleasePageBean>> getTypeReleasePage(
            @Query("platform") String platform,
            @Query("lang") String lang,
            @Query("preview") String preview,
            @Query("type") String type,
            @Query("id") String id,
            @Query("platformId") String platformId
    );

    //各业态平台首页（沃尔玛新）
    @GET("/cms-web/frontapi/common/page/get")
    Observable<ResultCode<ReleasePageBean>> getPage(
            @Query("terminal") String terminal,
            @Query("type") String type,
            @Query("cityCode") String cityCode,
            @Query("positioner") String positioner
    );

    /**
     * 各业态平台首页（沃尔玛最新）
     *
     * @param lang         语言 暂定 zh_CN
     * @param type         页面类型1：平台首页，2：平台营销页，3：平台积分商城首页，8：资讯详情页，11：店铺首页，12：店铺营销页，21：平台固定启动页，22：平台固定平台首页，
     *                     23：平台固定平台分类，24：平台固定商品详情页，25：平台固定购物车，26：平台固定个人中心，27：平台固定悬浮窗，28：平台固定店铺头部，41：店铺固定首页，
     *                     42：店铺固定分类页，43：店铺固定悬浮窗
     * @param positioner   (storeId-deliveryType-distance,..,)  NEW-定位结果，(店铺-配送方式-距离，逗号隔开，支持传多个)
     * @param areaCode     区域编码
     *                     不必须的
     * @param id           页面ID
     * @param channelCode  渠道编码
     * @param domainInfoId 域名ID
     */
    @GET("/cms-web/frontapi/common/page/get")
    Observable<ResultCode<ReleasePageBean>> getPageWidget(
            @Query("lang") String lang,
            @Query("type") String type,
            @Query("cityCode") String cityCode,
            @Query("areaCode") String areaCode,
            @Query("longitude") double longitude,
            @Query("latitude") double latitude,
            @Query("positioner") String positioner,
            @Query("id") String id,
            @Query("channelCode") String channelCode,
            @Query("domainInfoId") String domainInfoId
    );

    @GET("/cms-web/frontapi/common/page/get")
    Observable<ResultCode<ReleaseUserBeanPageBean>> getPageUserCenterAd(
            @Query("lang") String lang,
            @Query("type") String type,
            @Query("cityCode") String cityCode,
            @Query("areaCode") String areaCode,
            @Query("longitude") String longitude,
            @Query("latitude") String latitude,
            @Query("positioner") String positioner
    );


    //店铺首页
    @GET("cms-web/api/cmsPage/getReleasePage")
    Observable<ResultCode<ReleasePageBean>> getHomeDetailsReleasePage(
            @Query("lang") String lang,
            @Query("modeType") String modeType,
            @Query("preview") String preview,
            @Query("type") String type,
            @Query("shopId") String shopId,
            @Query("platformId") String platformId
    );

    //平台首页tab
    @GET("cms-web/api/cmsPage/getReleasePageFooter")
    Observable<ResultCode<List<TabEntityBean>>> getReleasePageFooter(
            @Query("platform") String platform,
            @Query("lang") String lang,
            @Query("preview") String preview,
            @Query("type") String type,
            @Query("platformId") String platformId
    );

    //各业态平台首页tab
    @GET("cms-web/api/cmsPage/getReleasePageFooter")
    Observable<ResultCode<List<TabEntityBean>>> getReleasePageFooter(
            @Query("id") String id
    );

    //注册/登录发送验证码
    @POST("ouser-web/mobileRegister/sendCaptchas.do")
    Observable<Result2> sendCaptchas(
            @Body Map<String, Object> options);

    //注册/登录发送验证码
    @POST("ouser-web/frontapi/captchas/mobile/add")
    Observable<LoginResult> sendCaptchasNew(
            @Body Map<String, Object> options
    );

    //注册/登录发送验证码  sendCaptchas 接口调用比较多，不知道其他地方逻辑，就复制一个出来
    @POST("ouser-web/frontapi/captchas/mobile/add")
    Observable<LoginResult> sendCaptchas2(
            @Body Map<String, Object> options);

    //设置支付密码验证验证码
    @POST("ouser-web/mobileRegister/checkCaptchas.do")
    Observable<SetPasswordCodeVerificationBean> checkCaptchas(
            @Body Map<String, Object> options);

    // 设置支付密码
    @POST("ouser-web/mobileRegister/modifyPayPassword.do")
    Observable<SetPayPasswordBean> modifyPayPassword(
            @Body Map<String, Object> options);

    //验证码登录
    @FormUrlEncoded
    @POST("ouser-web/api/user/login.do")
    Observable<LoginResult> codeLogin(@Field("mobile") String mobile,
                                      @Field("captchas") String password,
                                      @Field("source") int confirmPassword);

    //验证码登录
    @POST("ouser-web/frontapi/login/captchas/update")
    Observable<LoginUTBean> updateLogin(@Body Map<String, Object> options);

    //注册填验证码
    @FormUrlEncoded
    @POST("api/user/checkMobileCaptcha.do")
    Observable<Result2> checkMobileCaptcha(@Field("mobile") String mobile,
                                           @Field("companyId") String companyId,
                                           @Field("captchas") String captchas,
                                           @Field("type") int type,
                                           @Field("platformId") int platformId);

    // 验证验证码 - 修改密码
    @FormUrlEncoded
    @POST("ouser-web/mobileRegister/checkCaptchasForm.do")
    Observable<SetPasswordCodeVerificationBean> checkCaptchasForm(@Field("mobile") String mobile,
                                                                  @Field("captchas") String captchas,
                                                                  @Field("type") int type,
                                                                  @Field("platformId") int platformId);

    // 已登录 - 修改密码
    @FormUrlEncoded
    @POST("ouser-web/mobileRegister/modifyPasswordForm.do")
    Observable<SetPasswordResultBean> modifyPasswordForm(@Field("password1") String password1,
                                                         @Field("password2") String password2,
                                                         @Field("mobile") String mobile,
                                                         @Field("platformId") String platformId,
                                                         @Field("verificationSign") String verificationSign);

    // 未登录 - 修改密码 ( 忘记密码 )
    @FormUrlEncoded
    @POST("ouser-web/mobileRegister/modifyPasswordForm.do")
    Observable<SetPasswordResultBean> forgotPasswordForm(@Field("password1") String password1,
                                                         @Field("password2") String password2,
                                                         @Field("mobile") String mobile,
                                                         @Field("platformId") String platformId,
                                                         @Field("verificationSign") String verificationSign);

    //(手机号注册的时候，设置密码)修改密码（待删除）
    @FormUrlEncoded
    @POST("ouser-web/api/user/register.do")
    Observable<String> register(@Field("mobile") String mobile,
                                @Field("password") String password,
                                @Field("captchas") String captchas,
                                @Field("identityTypeCode") int identityTypeCode,
                                @Field("platformId") int platformId);

    //密码登录
    @FormUrlEncoded
    @POST("ouser-web/api/user/login.do")
    Observable<LoginResult> loginForPassword(@Field("mobile") String mobile,
                                             @Field("password") String password);

    //微信登录获取token
    @GET
    Observable<WXAccessTokenBean> getWXToken(
            @Url String url
    );

    //微信登录
    @FormUrlEncoded
    @POST("ouser-web/api/union/appLogin.do")
    Observable<WXLoginResultBean> appLoginWX(@Field("unionId") String unionId,
                                             @Field("openid") String openid,
                                             @Field("appid") String appid,
                                             @Field("token") String token,
                                             @Field("platformId") String platformId
    );


    //微信登录
    @POST("ouser-web/frontapi/login/wechat/app/update")
    Observable<ResultCode<WXLoginResultBean>> appLoginWXNew(
            @Body Map<String, Object> options
    );

    //微信和手机号绑定
    @POST("ouser-web/api/union/bindUnionMobile.do")
    Observable<LoginResult> bindUnionMobile(@Query("unionLoginId") String unionLoginId,
                                            @Query("mobile") String mobile,
                                            @Query("captchas") String captchas,
                                            @Query("platformId") String platformId
    );

    //微信和手机号绑定
    @POST("ouser-web/frontapi/bind/mobile/captchas/update")
    Observable<LoginUTBean> bindUnionMobileNew(
            @Body Map<String, Object> options
    );

    //顶像验证
    @POST("ouser-web/api/user/checkToken")
    Observable<DXVerificationResultsBean> dxCheckToken(@Body Map<String, Object> options);

    //绑定实体卡
    @POST("ouser-web/api/user/memberCardBinding")
    Observable<LoginResult> memberCardBinding(@Body Map<String, Object> options);

    //会员码信息
    @POST("ouser-web/third/fj/queryMemberInfo")
    Observable<MemberInfoBean> queryMemberInfo(@QueryMap Map<String, String> options);

    //会员现金券
    @POST("ouser-web/third/fj/getNewCoupon")
    Observable<MemberCashCouponBean> queryMemberCashCoupon(@QueryMap Map<String, String> options);

    //查看权益列表
    @POST("ouser-web/api/memberBenefits/list.do")
    Observable<VipInterestsBean> memberBenefits();

    //权益使用
    @POST("ouser-web/api/memberBenefits/use.do")
    Observable<LoginResult> memberBenefits(@Body Map<String, Object> options);


    //会员二维码展示接口
    @GET("ouser-web/third/fj/getFjUserQrcode")
    Observable<QrCodeBean> getFjUserQrcode(
            @Query("cid") String cid
    );

    //会员信息
    @POST("ouser-web/api/user/info/detail.do")
    Observable<UserInfoBean> getUserInfo(@Body Map<String, Object> options);

    // 分类 - 类目查询 - 获取 父级ID
    // 0:到家商家，1：实物类商家，2跨境购商家，3：服务类商家，4：全平台
    // 到家商家：01超市，02餐饮，03药店，04水果店
    @GET("back-product-web2/extra/category/listOperateTypeSec")
    Observable<CategoryTypeSecBean> getListOperateTypeSec(
            @Query("type") String type
    );

    /**
     * 分类 - 子类目查询 - 根据 父级ID 查询
     * <p>
     * istChildrenCategoryWithNologin.do 改为 listChildrenCategoryWithNologinV2，请求方式改为get，出入参保持不变
     */
    @GET("back-product-web2/extra/category/listChildrenCategoryWithNologinV2")
    Observable<CategoryLeftBean> listChildrenCategoryWithNologin(
            @QueryMap Map<String, Object> options);

    // 帮助中心 - 一级数据
    @GET("cms-web/api/cmsCategory/list")
    Observable<ResultCode<List<CmsCategoryListBean>>> getCmsCategoryList(
            @Query("categoryCode") String categoryCode,
            @Query("platform") int platform,
            @Query("companyId") String companyId
    );

    // 帮助中心 - 二级数据
    @POST("cms-web/api/cmsPage/listArticleByCategory")
    Observable<ResultCode<List<List<ArticleByCategoryBean>>>> getCmsPageListArticleByCategory(
            @Body Map<String, Object> options
    );

    //通用卡绑定
    @FormUrlEncoded
    @POST("ouser-web/treck/mzkComm/mzkBind")
    Observable<Result2> mzkBind(@Field("cid") String cid,
                                @Field("track") String track,
                                @Field("pwd") String pwd);

    //通用卡列表
    @FormUrlEncoded
    @POST("ouser-web/treck/mzkComm/mzkList")
    Observable<ResultCode<DepositCardItemBean>> mzkList(@Field("cid") String cid,
                                                        @Field("status") String status,
                                                        @Field("pageNo") String pageNo,
                                                        @Field("pageSize") String pageSize);

    //通用卡使用记录
    @FormUrlEncoded
    @POST("ouser-web/treck/mzkComm/mzkLogs")
    Observable<ResultCode<List<DepositCardBillItemBean>>> mzkLogs(@Field("track") String track);

    //通用卡二维码
    @FormUrlEncoded
    @POST("ouser-web/treck/mzkComm/mzkQrcode")
    Observable<ResultCode<DepositCardCodeBean>> mzkQrcode(@Field("cid") String cid,
                                                          @Field("track") String track);

    //获取搜索热词
    @GET("ad-whale-web/dolphin/getAdSource")
    Observable<ResultCode<HotwordSearchBean>> getAdSource(
            @Query("platform") String platform,
            @Query("areaCode") String areaCode,
            @Query("companyId") String companyId,
            @Query("adCode") String adCode,
            @Query("platformId") String platformId,
            @Query("sessionId") String sessionId,
            @Query("pageCode") String pageCode
    );

    //获取历史搜索
    @GET("search/frontapi/history/list")
    Observable<BaseReq<List<SearchHistoryEntity>>> getSearchHistoryList(
            @Query("count") int count,
            @Query("historyType") int historyType,//历史搜索词类型，0：普通搜索(首页,平台) 2：积分商城搜索 3:店铺内搜索 4:社区搜索历史记录 5:社区团购
            @Query("guid") String guid
    );

    //删除历史搜索
    @GET("search/frontapi/history/delete")
    Observable<String> deleteSearchHistoryList(
            @Query("count") int count,
            @Query("historyType") int historyType,//历史搜索词类型，0：普通搜索(首页,平台) 2：积分商城搜索 3:店铺内搜索 4:社区搜索历史记录 5:社区团购
            @Query("guid") String guid
    );

    //获取搜索结果
    @GET("search/rest/searchList")
    Observable<ResultCode<GoodsSearchBean>> getSearchList(
            @Query("companyId") String companyId,
            @Query("sortType") String sortType,
            @Query("pageNo") String pageNo,
            @Query("pageSize") String pageSize,
            @Query("platformId") String platformId,
            @Query("areaCode") String areaCode,
            @Query("navCategoryIds") String navCategoryIds,
            @Query("keyword") String keyword
    );

    //获取搜索结果
    @GET("search/rest/searchList")
    Observable<ResultCode<GoodsSearchBean>> getSearchList(
            @QueryMap Map<String, Object> map
    );

    //获取活动详情
    @GET("api/product/promotionDetail")
    Observable<ResultCode<PromotionDetailData>> getPromotionDetail(
            @QueryMap Map<String, Object> map
    );


    //获取活动详情
    @POST("api/cart/ext")
    Observable<ResultCode<CartExtBean>> getCartExt(
            @Body Map<String, Object> map
    );

    //获取搜索结果
    @GET("search/rest/searchShopList")
    Observable<ResultCode<ShopSearchBean>> getSearchShopList(
            @QueryMap Map<String, Object> map
    );

    //获取搜索结果
    @GET("search/rest/searchList.do")
    Observable<NewServiceShopGoodBean> searchList(
            @QueryMap Map<String, Object> map
    );


    //获取是否在配送范围
    @GET("api/geoSearch/checkIsIntersection")
    Observable<String> getDistance(
            @QueryMap Map<String, Object> map
    );


    //获取模糊结果   不加请求头，中文乱码获取不到数据
    @FormUrlEncoded
    @POST("search/rest/auto")
    @Headers("Content-Type:application/x-www-form-urlencoded; charset=utf-8")
    Observable<ResultCode<List<ValuWordSearchBean>>> getSearchValuList(
            @Field("companyId") String companyId,
            @Field("platformId") String platformId,
            @Field("keyword") String keyword
    );


    /**
     * 商品详情title
     * <p>
     * getMerchantProductBaseInfoById 改为 getMerchantProductBaseInfoByIdV2，请求方式改为get，出入参保持不变
     */
    @GET("/back-product-web2/extra/merchantProduct/getMerchantProductBaseInfoByIdV2")
    Observable<ResultCode<MerchantProductBean>> getMerchant(@QueryMap Map<String, Object> options);

    //获取分享赚钱
    @POST("/hermes-web/api/communityGroupon/getProductCommission")
    Observable<ResultCode<List<ShareMoneyBean>>> getShareMoney(@Body Map<String, Object> options);


    //促销活动
    @GET("/api/promotion/promotionInfo")
    Observable<ResultCode<PromotionData>> getAction(@QueryMap Map<String, Object> options);


    //促销活动列表
    @GET("/api/promotion/promotionInfo")
    Observable<ResultCode<PromotionInfoBean>> getPromotionInfo(
            @QueryMap Map<String, Object> options);

    //税费说明
    // 所有协议的获取接口
    @POST("/ouser-web/entryTerms/getEntryTerms")
    Observable<ResultCode<ShuiFeiContent>> getEntryTerm(@Body Map<String, Object> options);

    //分享图片
    @POST("/api/sharePosters/getGroupSharing")
    Observable<ChiefPromotionBean> getShareImg(@Body Map<String, Object> options);


    //分享图片
    @POST("/api/sharePosters/findYjgShareCode")
    Observable<ChiefPromotionBean> getNormalShareImg(@Body Map<String, Object> options);

    //联盛团分享图片
    @POST("/api/sharePosters/getGroupListShare")
    Observable<ChiefPromotionBean> getGroupListShareImg(@Body Map<String, Object> options);

    //联盛团团期分享图片
    @POST("/api/sharePosters/getGroupServiceShare")
    Observable<ChiefPromotionBean> getGroupServiceShareImg(@Body Map<String, Object> options);


    //是否下架
    @GET("/search/rest/queryMpCanSale")
    Observable<ResultCode<SaleStatus>> canSale(@QueryMap Map<String, Object> options);

    //是否下架
    @GET("/api/realTime/getTimestamp")
    Observable<String> getRealTime(@Query("nocache") String nocache,
                                   @Query("platformId") String platformId);

    //该地区是否可售
    @GET("search/rest/checkMpSaleArea.do")
    Observable<ResultCode<Map<String, Boolean>>> areaCanSale(@QueryMap Map<String, Object> options);

    //商品详情销量
//    @FormUrlEncoded
    @GET("search/rest/getMpSaleNum")
    Observable<ResultCode<SaleStatus>> getMpSaleNum(@Query("mpIds") String mpId,
                                                    @Query("platformId") String platformId);

    //获取距离
//    @FormUrlEncoded
    @POST("ouser-web/api/store/getStoreProductDistance")
    Observable<String> getDistanceList(@Body Map<String, Object> options);

    //cms获取商品距离
    @POST("ouser-web/api/store/getStoreProductDistance")
    Observable<ResultCode<List<GoodsDistanceBean>>> getCmsGoodsDistanceList(
            @Body Map<String, Object> options);

    //商品详情价格
    @GET("api/realTime/getPriceStockList")
    Observable<ResultCode<DetailPriceBean>> getPriceStockList(@Query("mpIds") String mpIds,
                                                              @Query("platformId") String platformId,
                                                              @Query("areaCode") String areaCode);

    //商品详情价格
    @GET("api/realTime/getPriceStockList")
    Observable<ResultCode<DetailPriceNewBean>> getPriceStockList2(
            @Query("mpIds") String mpIds, @Query("platformId") String platformId,
            @Query("areaCode") String areaCode
    );

    //商品详情价格
    @GET("api/realTime/getPriceStockListDetail")
    Observable<ResultCode<DetailPriceNewBean>> getPriceStockListDetail(
            @Query("mpIds") String mpIds, @Query("platformId") String platformId,
            @Query("areaCode") String areaCode
    );

    //获取分享文案

    @GET("hermes-web/communityGroupon/getById")
    Observable<ResultCode<String>> getCommunityGroupon(@Query("id") String areaCode);

    //服务商品套餐
    @GET("back-product-web2/extra/merchantProduct/getMerchantProductPackageByMpId.do")
    Observable<ServicePlanBean> getMerchantProductPackageByMpId(@Query("mpId") String mpId);

    @POST("back-product-web2/extra/merchantProduct/getMerchantProductDescriptionByMpId.do")
    Observable<ResultCode<DescBean>> getMerchantProduct(
            @Body Map<String, Object> options
    );

    //商品保障信息
    @POST("back-product-web2/extra/merchantProduct/listMerchantProductSecuritiesByMpIds.do")
    Observable<ResultCode<List<ServiceBean>>> getGoodService(
            @Body Map<String, Object> options
    );

    //商品详情banner
    @Headers({"Content-Type:application/json;charset=UTF-8", "Accept:application/json"})
    @POST("back-product-web2/extra/merchantProduct/getMerchantProductMediaByParam.do")
    Observable<ResultCode<List<PicBean>>> getGoodsBanner(
            @Body RequestBody options
    );

    //商品详情规格参数
    @POST("back-product-web2/extra/merchantProduct/listMerchantProductAttributeByMpId.do")
    Observable<ResultCode<List<AttributeBean>>> getListMerchantProduct(
            @Body Map<String, Object> options
    );

    //商品详情规格参数
    @POST("back-product-web2/extra/merchantProduct/getSerialProductByParam.do")
    Observable<ResultCode<List<AttrData>>> getGuiGeMapId(
            @Body Map<String, Object> options
    );

    //商品详情规格参数
    @POST("/back-product-web2/extra/merchantProduct/getSerialAttributeProductByParam.do")
    Observable<ResultCode<AttrDataNew>> getSerialAttributeProductByParam(
            @Body Map<String, Object> options
    );


    //商品详情店铺基本信息
    @POST("ouser-web/api/store/getStoreOrgDetailById.do")
    Observable<String> getStoreOrgDetail(
            @Body Map<String, Object> options
    );

    //店铺是否收藏
    @FormUrlEncoded
    @POST("ouser-web/api/favorite/queryIsFavorite.do")
    Observable<CheckCollectedBean> queryShopFavorite(
            @Field("entityId") String entityId,
            @Field("entityType") String entityType,
            @Field("platformId") String platformId,
            @Field("companyId") String companyId,
            @Field("guid") String guid
    );

    //收藏店铺
    @FormUrlEncoded
    @POST("ouser-web/api/favorite/add.do")
    Observable<String> addShopFavorite(
            @Field("entityId") String entityId,
            @Field("entityType") String entityType,
            @Field("platformId") String platformId,
            @Field("companyId") String companyId
    );

    //店铺取消收藏
    @FormUrlEncoded
    @POST("ouser-web/api/favorite/delete.do")
    Observable<String> deleteShopFavorite(
            @Field("entityIds") String entityId,
            @Field("entityType") String entityType,
            @Field("platformId") String platformId,
            @Field("companyId") String companyId
    );

    //商品详情添加收藏
    @FormUrlEncoded
    @POST("ouser-web/api/favorite/add.do")
    Observable<String> addFavorite(
            @Field("areaCode") String areaCode,
            @Field("source") String source,
            @Field("lang") String lang,
            @Field("platformId") String platformId,
            @Field("entityType") String entityType,
            @Field("entityId") String entityId
    );

    //商品详情取消收藏
    @FormUrlEncoded
    @POST("ouser-web/api/favorite/delete.do")
    Observable<String> deleteFavorite(
            @Field("areaCode") String areaCode,
            @Field("source") String source,
            @Field("lang") String lang,
            @Field("platformId") String platformId,
            @Field("entityType") String entityType,
            @Field("entityId") String entityId
    );

    //商品详情评价
    @GET("api/social/mpComment/get")
    Observable<String> getComment(
            @Query("areaCode") String areaCode,
            @Query("hasPic") String hasPic,
            @Query("lang") String lang,
            @Query("mpId") String mpId,
            @Query("pageNo") String pageNo,
            @Query("pageSize") String pageSize,
            @Query("platformId") String platformId,
            @Query("rateFlag") String rateFlag,
            @Query("source") String source
    );

    //商品详情和店铺评价
    @GET("api/social/mpComment/get")
    Observable<ResultCode<ShopCommentBean.DataBean>> getComment(
            @Query("areaCode") String areaCode,
            @Query("hasPic") String hasPic,
            @Query("lang") String lang,
            @Query("mpId") String mpId,
            @Query("storeId") String storeId,
            @Query("orderCode") String orderCode,
            @Query("commentSource") int commentSource,
            @Query("pageNo") int pageNo,
            @Query("pageSize") String pageSize,
            @Query("platformId") String platformId,
            @Query("rateFlag") String rateFlag,
            @Query("labelFlag") int labelFlag
    );

    //获取服务类店铺评价
    @GET("api/social/mpComment/get")
    Observable<ShopCommentBean> getServiceShopComment(
            @Query("companyId") String companyId,
            @Query("pageNo") String pageNo,
            @Query("pageSize") String pageSize,
            @Query("hasPic") String hasPic,
            @Query("labelflag") String labelflag,
            @Query("userId") String userId,
            @Query("platformId") String platformId,
            @Query("commentSource") String commentSource,
            @Query("storeId") String storeId
    );


    //获取店铺页面优惠券列表
    @GET("promotion-service/promotion/coupon/couponThemeList")
    Observable<StorePayCouponBean> getCouponThemeList(
            @Query("storeId") String storeId,
            @Query("companyId") String companyId,
            @Query("guid") String guid
    );


    //获取商品评价
    @GET("api/social/mpComment/get")
    Observable<ShopCommentBean> getGoodsComment(
            @Query("areaCode") String areaCode,
            @Query("companyId") String companyId,
            @Query("pageNo") String pageNo,
            @Query("pageSize") String pageSize,
            @Query("rateFlag") String rateFlag,
            @Query("lang") String lang,
            @Query("hasPic") String hasPic,
            @Query("labelflag") String labelflag,
            @Query("userId") String userId,
            @Query("platformId") String platformId,
            @Query("mpId") String mpId,
            @Query("source") String source
    );

    //前端查询模板商品列表（不带分类的商品）
    @GET("cms-web/api/cmsModule/getModuleData")
    Observable<ResultCode<GoodModuleDataBean>> getModuleData(
            @Query("moduleId") long moduleId,
            @Query("pageSize") long pageSize,
            @Query("latitude") double latitude,
            @Query("longitude") double longitude
    );

    //前端查询模板商品列表（带分类的商品）
    @GET("cms-web/api/cmsModule/getModuleData")
    Observable<ResultCode<GoodModuleDataBean>> getModuleCategoryIdData(
            @Query("moduleId") long moduleId,
            @Query("categoryId") String categoryId,
            @Query("pageSize") long pageSize,
            @Query("latitude") double latitude,
            @Query("longitude") double longitude
    );

    //前端查询模板商品列表（带分类的商品）（分页加载）
    @GET("cms-web/api/cmsModule/getModuleData")
    Observable<ResultCode<GoodModuleDataBean>> getModuleCategoryIdDataPaging(
            @Query("moduleId") long moduleId,
            @Query("categoryId") String categoryId,
            @Query("pageNo") long pageNo,
            @Query("pageSize") long pageSize,
            @Query("latitude") double latitude,
            @Query("longitude") double longitude
    );

    //前端查询模板商品列表（商店里的商品）
    @GET("cms-web/api/cmsModule/getModuleData")
    Observable<ResultCode<GoodModuleDataBean>> getModuleCategoryIdDataForStore(
            @Query("moduleId") long moduleId,
            @Query("storeId") long storeId,
            @Query("pageSize") long pageSize,
            @Query("latitude") double latitude,
            @Query("longitude") double longitude,
            @Query("pageType") String pageType,
            @Query("channelCode") String channelCode
    );

    //前端查询秒杀信息
    @GET("cms-web/api/cmsModule/getSeckillInfo")
    Observable<ResultCode<KillInfoBean>> getSeckillInfo(
    );

    //前端查询模板商店列表
    @GET("cms-web/api/cmsModuleStore/listPage")
    Observable<StoreModuleDataBean> cmsModuleStore(
            @Query("moduleId") long moduleId,
            @Query("page") int page,
            @Query("limit") int limit,
            @Query("latitude") double latitude,
            @Query("longitude") double longitude
    );

    //前端查询模板商店列表（联盛团）
    @GET("cms-web/api/cmsModuleRef/listCommunityGrouponPage")
    Observable<ResultCode<CmsGroupBean>> listCommunityGrouponPage(
            @Query("moduleId") long moduleId,
            @Query("pageNum") int pageNum,
            @Query("pageSize") int pageSize,
            @Query("queryPartProduct") boolean queryPartProduct,
            @Query("pageType") int pageType,
            @Query("preview") int preview,
            @Query("areaCode") String areaCode
    );

    @GET("cms-web/api/cmsModuleRef/listCommunityGrouponPageUpgrade")
    Observable<ResultCode<CmsGroupBean>> listCommunityGrouponPageUpgrade(
            @Query("moduleId") long moduleId,
            @Query("pageNum") int pageNum,
            @Query("pageSize") int pageSize,
            @Query("queryPartProduct") boolean queryPartProduct,
            @Query("pageType") int pageType,
            @Query("preview") int preview,
            @Query("areaCode") String areaCode
    );

    //前端查询优惠劵
    @GET("cms-web/api/cmsModuleRef/listPage")
    Observable<ResultCode<CmsCouponBean>> cmsModuleRef(
            @Query("moduleId") long moduleId,
            @Query("page") int page,
            @Query("limit") int limit
    );

    // 购物车_购物车数量
    @POST("api/cart/count")
    Observable<ResultCode<Integer>> getCartCount(
            @Body Map<String, Object> options
    );

    // 购物车_添加
    @POST("api/cart/addItem")
    Observable<Result2> addCart(
            @Body Map<String, Object> options
    );

    // 购物车_添加
    @POST("api/cart/addItem")
    Observable<HttpResponse<Result2>> addCartNew(
            @Body Map<String, Object> options
    );

    // 购物车_列表查询
    @POST("api/cart/list")
    Observable<ResultCode<CartListBean>> cartList(
            @Body Map<String, Object> options
    );

    // 购物车_列表查询
    @POST("api/cart/listV2")
    Observable<ResultCode<CartListBean>> cartListV2(
            @Body Map<String, Object> options
    );


    @GET("/frontier-trade-web/frontapi/cart/info/list")
    Observable<ResultCode<NewCartBean>> cartWalmart(
            @Query("businessType") String businessType,
            @Query("activityPlatform") String activityPlatform,
            @Query("sessionId") String sessionId,
            @Query("provinceCode") String provinceCode,
            @Query("cityCode") String cityCode,
            @Query("regionCode") String regionCode,
            @Query("positioner") String positioner,
            @Query("longitude") String longitude,
            @Query("latitude") String latitude,
            @Query("userAddressId") String userAddressId
    );

    // 购物车_删除商品
    @POST("api/cart/removeItemBatch")
    Observable<Result2> removeItemBatch(
            @Body Map<String, Object> options
    );

    // 购物车_清除失效商品
    @POST("api/cart/clearFailure")
    Observable<Result2> cartClearFailure(
            @Body Map<String, Object> options
    );

    // 购物车_点击勾选框 (记录购物车状态)
    @POST("api/cart/editItemCheck")
    Observable<Result2> editItemCheck(
            @Body Map<String, Object> options
    );

    // 购物车_点击勾选框 (新记录购物车状态Q)
    @Headers({"Content-Type:application/json;charset=UTF-8", "Accept:application/json"})

    @POST("/frontier-trade-web/frontapi/cart/change/checked/update")
    Observable<Result2> editItemCheckUpdate(
            @Body Map<String, Object> options
    );    // 切换配送方式Q

    @Headers({"Content-Type:application/json;charset=UTF-8", "Accept:application/json"})
    @POST("/frontier-trade-web/frontapi/cart/change/deliveryType/update")
    Observable<Result2> changeDeliveryTypeUpdate(
            @Body Map<String, Object> options
    );

    // 购物车_删除商品
    @Headers({"Content-Type:application/json;charset=UTF-8", "Accept:application/json"})

    @POST("/frontier-trade-web/frontapi/cart/delete/update")
    Observable<Result2> deleteItemUpdate(
            @Body Map<String, Object> options
    );

    // 购物车_修改商品数量
    @POST("api/cart/editItemNum")
    Observable<Result2> editItemNum(
            @Body Map<String, Object> options
    );    // 购物车_修改商品数量Q

    @POST("/frontier-trade-web/frontapi/cart/edit/update")
    Observable<Result2> editItemNumQ(
            @Body Map<String, Object> options
    );

    // 购物车_修改商品数量
    @POST("api/cart/editItemNum")
    Observable<HttpResponse<Result2>> editItemNumNew(
            @Body Map<String, Object> options
    );

    // 线下结算接口
    @POST("oms-api/offline/initOrder")
    Observable<OldOfflineInitOrderBean> offlineInitOrderNew(
            @Body Map<String, Object> options
    );

    // 线下结算接口
    @POST("oms-api/offline/couponList")
    Observable<OfflineInitOrderBean> offlineCouponList(
            @Body Map<String, Object> options
    );

    // 结算页优惠券分页接口
    @POST("api/checkout/couponList")
    Observable<ResultCode<AllCouponPagingBean>> checkoutCouponList(
            @Body Map<String, Object> options
    );

    // 购物车_结算
    @POST("api/checkout/initOrder")
    Observable<HttpResponse<CheckoutBean>> initOrderNew(
            @Body Map<String, Object> options
    );

    // 购物车_结算
    @POST("api/checkout/initOrder")
    Observable<HttpResponse<Result2>> initOrderNew2(
            @Body Map<String, Object> options
    );

    //提交订单
    @POST("api/checkout/submitOrder")
    Observable<HttpResponse<OrderCodeBean>> submitOrder(
            @Body Map<String, Object> options
    );

    // 确认下单 (服务商品买单)
    @POST("oms-api/offline/createOrder")
    Observable<ResultCode2<OrderCodeBean>> offlineCreateOrder(
            @Body Map<String, Object> options
    );

    //优惠券
    @FormUrlEncoded
    @POST("api/promotion/coupon/couponThemeList4DirectReceive")
    Observable<ResultCode<List<CouponData>>> getCoupon(
            @FieldMap Map<String, Object> options
    );

    //外部支付方式
    @POST("api/checkout/getPayGateway")
    Observable<ResultCode<PayGatewayListBean>> getPayGateway(
            @Body Map<String, Object> options
    );

    //外部支付方式(新)
    @POST("/api/checkout/getPayGatewayNew")
    Observable<ResultCode<PayGatewayListBean>> getPayGatewayNew(
            @Body Map<String, Object> options
    );

    //外部支付方式(新充值)
    @POST("/api/checkout/getPayGatewayRechargeNew")
    Observable<ResultCode<PayGatewayListBean>> getPayGatewayRechargeNew(
            @Body Map<String, Object> options
    );

    //外部支付方式文描
    @GET("/api/checkout/getPayGatewayPromotion")
    Observable<PromotionMsgBean> getPayGatewayPromotion(
            @Query("activityCode") String activityCode
    );

    //充值金额
    @GET("ouser-web/api/userCommissionAccount/rechargeConfig")
    Observable<ResultCode<List<RechargeAmountBean>>> userCommissionAccount(
    );

    //电子购物卡充值流水
    @POST("ouser-web/api/userCommissionAccount/getGwkPayRechargeDetail")
    Observable<ResultCode<List<RechargeListBean>>> getGwkPayRechargeDetail(
            @Body Map<String, Object> options
    );

    //电子购物卡消费明细
    @FormUrlEncoded
    @POST("ouser-web/third/fj/getAccountDetail")
    @Headers("Content-Type:application/x-www-form-urlencoded; charset=utf-8")
    Observable<ResultCode<List<ConsumptionDetailsBean>>> getAccountDetail(
            @Field("cid") String cid,
            @Field("pageNo") int pageNo,
            @Field("pageSize") int pageSize,
            @Field("groupId") String groupId,
            @Field("companyId") String companyId
    );

    //添加收货地址
    @FormUrlEncoded
    @POST("ouser-web/address/addAddressFormSecond.do")
    @Headers("Content-Type:application/x-www-form-urlencoded; charset=utf-8")
    Observable<AddAddressFromBean> addAddressForm(
            @Field("userName") String userName,
            @Field("mobile") String mobile,
            @Field("detailAddress") String detailAddress,
            @Field("provinceCode") String provinceCode,
            @Field("cityCode") String cityCode,
            @Field("regionCode") String regionCode,
            @Field("provinceName") String provinceName,
            @Field("cityName") String cityName,
            @Field("regionName") String regionName,
            @Field("defaultIs") int isDefault,
            @Field("addressLabel") String addressLabel,
            @Field("latitude") double latitude,
            @Field("longitude") double longitude,
            @Field("platformId") String platformId,
            @Field("sex") int sex

    );

    //添加收货地址
    @POST("crm-web/frontapi/myaddressset/address/add")
    Observable<AddAddressFromBean> addAddressJson(
            @Body Map<String, Object> options
    );

    //修改收货地址
    @POST("crm-web/frontapi/myaddressset/address/update")
    Observable<AddAddressFromBean> updateAddressJson(
            @Body Map<String, Object> options
    );

    //修改收货地址
    @FormUrlEncoded
    @POST("ouser-web/address/updateAddressFormSecond.do")
    @Headers("Content-Type:application/x-www-form-urlencoded; charset=utf-8")
    Observable<String> updateAddressForm(
            @Field("id") String id,
            @Field("userName") String userName,
            @Field("mobile") String mobile,
            @Field("provinceName") String provinceId,
            @Field("cityName") String cityId,
            @Field("regionName") String regionId,
            @Field("provinceCode") String provinceCode,
            @Field("cityCode") String cityCode,
            @Field("regionCode") String regionCode,
            @Field("detailAddress") String detailAddress,
            @Field("latitude") double latitude,
            @Field("longitude") double longitude,
            @Field("defaultIs") int isDefault,
            @Field("platformId") String platformId,
            @Field("sex") int sex
    );

    //修改收货地址
    @FormUrlEncoded
    @POST("ouser-web/address/setDefaultUserAddressForm.do")
    @Headers("Content-Type:application/x-www-form-urlencoded; charset=utf-8")
    Observable<String> setDefaultdress(
            @Field("id") String id
    );

    //获取收货地址列表
    @FormUrlEncoded
    @POST("ouser-web/address/getAllAddressForm.do")
    Observable<AddressListBean> getAllAddressForm(
            @Field("platformId") String platformId
    );

    //获取收货地址列表
    @GET("/crm-web/frontapi/myaddress/address/list")
    Observable<AddressListBean> getAddressList();

    //获取收货地址列表2
    @FormUrlEncoded
    @POST("ouser-web/address/getAllAddressFormSecond.do")
    Observable<AddressListBean> getAllAddressForm(
            @Field("storeId") String storeId,
            @Field("o2oFlag") String o2oFlag,
            @Field("companyId") String companyId
    );

    @FormUrlEncoded
    //获取收货地址列表3
    @POST("ouser-web/address/getAllAddressFormSecond.do")
    Observable<AddressListBean> getAllAddressForm3(
            @Field("companyId") String companyId
    );

    //删除收货地址
    @FormUrlEncoded
    @POST("ouser-web/address/deleteAddressForm.do")
    Observable<String> deleteAddressForm(
            @Field("id") String id,
            @Field("platformId") String platformId
    );


    //申请团长
    @POST("hermes-web/api/communityGrouponCaptain/add")
    Observable<Result2> communityGrouponCaptain(
            @Body Map<String, Object> options
    );

    //查询当前用户是否是团长
    @GET("hermes-web/api/communityGrouponCaptain/checkCaptain")
    Observable<CheckCaptainBean> checkCaptain(

    );

    //佣金管理列表
    @Headers({"Content-Type:application/json;charset=UTF-8", "Accept:application/json"})
    @POST("hermes-web/api/communityGrouponOrder/listPage")
    Observable<GroupOrderBean> getZiTiList(
            @Body Map<String, Object> options
    );

    //收货管理列表数据
    @POST("oms-api/order/so/listSelfReceivePage")
    Observable<GroupReciverBean> getGroupReciverList(
            @Body Map<String, Object> options
    );

    //收货管理列表数据
    @POST("oms-api/order/so/getOrderByVerificationCode")
    Observable<ZiTiScanResult> getZiTiOrder(
            @Body List<String> options
    );

    //收货管理待收货订单详情
    @POST("oms-api/order/so/getSelfReceiveDetail")
    Observable<GroupReciverDetailBean> getSelfReceiveDetail(
            @Body Map<String, Object> options
    );

    //收货管理确认收货
    @POST("oms-api/order/so/selfStationReceive")
    Observable<String> selfStationReceive(
            @Body Map<String, Object> options
    );


    //查询当前用户是否是团长
    @POST("back-finance-web/captainDischargeDetails/listDetails")
    Observable<DistirbutionDetailChildBean> captainDischargeDetailsList(
            @Body Map<String, Object> options
    );

    //提现明细
    @POST("back-finance-web/cashOut/getCashOutList")
    Observable<ResultCode<WithdrawalDetailListBean>> getCashOutList(
            @Body Map<String, Object> options
    );

    //团长业绩
    @GET("hermes-web/api/communityGrouponOrder/getCaptainResult")
    Observable<ResultCode<GroupAchievementBean>> getCaptainResult(
            @Query("type") int type,
            @Query("companyId") String companyId
    );

    //团长业绩
    @GET("hermes-web/api/communityGrouponOrder/getCaptainResultSec")
    Observable<ResultCode<GroupAchievementBean>> getCaptainResultSec(
            @Query("type") int type,
            @Query("partnerId") String partnerId,
            @Query("startTime") String startTime,
            @Query("endTime") String endTime
    );

    @GET("hermes-web/api/communityGrouponOrder/getPartnerResultSec")
    Observable<PartnerDataBean> getPartnerResultSec(
            @Query("type") int type
    );

    @POST("hermes-web/api/cityPartner/sharePosterRecode")
    Observable<PartnerUserDataBean> sharePosterRecode(
            @Body Map<String, Object> options
    );

    //团长可提现金额
    @POST("ouser-web/api/userCommissionAccount/getCommissionAccount")
    Observable<WithdrawalAmountBean> getCommissionAccount(
            @Body Map<String, Object> options
    );

    //团长上月/本月预估佣金信息
    @GET("hermes-web/api/communityGrouponOrder/getEstimateCommission")
    Observable<ResultCode<LastMonthThisMonthBean>> getEstimateCommission(
    );

    //团长中心预估佣金接口(新接口)
    @GET("hermes-web/api/communityGrouponOrder/getEstimateCommissionSec")
    Observable<CommissionSecBean> getEstimateCommissionSec(
            @Query("partnerId") String partnerId
    );

    //团长中心待结算佣金接口(新接口)
    @GET("hermes-web/api/communityGrouponOrder/getWaitSettlementCommission")
    Observable<CommissionSecBean> getWaitSettlementCommission(
            @Query("partnerId") String partnerId
    );

    //团长中心预估佣金接口(合伙人)
    @GET("hermes-web/api/communityGrouponOrder/getEstimateCommissionNew")
    Observable<CommissionNewBean> getEstimateCommissionNew(
            @Query("partnerId") String partnerId
    );

    //团长中心待结算佣金接口(合伙人)
    @GET("hermes-web/api/communityGrouponOrder/getWaitSettlementCommissionNew")
    Observable<CommissionNewBean> getWaitSettlementCommissionNew(
            @Query("partnerId") String partnerId
    );

    //提现
    @POST("back-finance-web/cashOut/withdraw")
    Observable<WithdrawalResultBean> cashOut(
            @Body Map<String, Object> options
    );

    //团长推广二维码
    @POST("api/sharePosters/findChiefShareCode")
    Observable<ChiefPromotionBean> findChiefShareCode(
            @Body Map<String, Object> options
    );

    //查询客户列表
    @POST("hermes-web/api/communityGrouponMember/listPage")
    Observable<GetMyCustomerBean> searchCustomerListl(
//            @Query("pageNum") int pageNum,
//            @Query("pageSize") int pageSize
            @Body Map<String, Object> options
    );


    //服务类店铺首页接口
    @POST("ouser-web/api/store/queryStoreInfo.do")
    Observable<ShopDetailBean> getStoreHome(
            @Body Map<String, Object> options
    );


    //服务类店铺获取店铺信息
    @Headers({"Content-Type:application/json;charset=UTF-8", "Accept:application/json"})
    @POST("ouser-web/merchantOrgContact/queryMerchantOrgCertificateByOrgId.do")
    Observable<ServiceShopInfoBean> getShopInfo(
            @Body RequestBody body
    );


    //获取base64照片地址(有问题，后续再改)
    @FormUrlEncoded
    @POST("api/fileUpload/putStringWithForm.do")
    Observable<ResultCode<GetUrlPicBean>> putStringWithForm(@Field("file") String file);

    //获取base64照片地址(有问题，后续再改)
    @Multipart
    @POST("api/fileUpload/putStringWithForm.do")
    Observable<ResultCode<GetUrlPicBean>> putStringWithForm(
            @PartMap Map<String, String> map
    );

    @POST("ouser-web/api/user/realNameAuth")
    Observable<HttpResponse<Result2>> realNameAuth2(
            @Body Map<String, Object> options
    );

    //订单列表
    @GET("oms-api/frontapi/myorder/query/list")
    Observable<BaseReq<List<OrderListEntity>>> getOrderList(@QueryMap Map<String, Object> options);

    //订单详情
    @GET("oms-api/frontapi/myorderdetail/order/info/get")
    Observable<ResultCode<OrderListBean.Data>> getOrderDetails(
            @QueryMap Map<String, Object> options);

    //评价
    @GET("social-web/frontapi/mycommentpublish/comment/add")
    Observable<ResultCode> getOrderComment(
            @QueryMap Map<String, Object> options);


    //多笔自提核销订单查询
    @POST("oms-api/order/so/queryUserPickupOrder")
    Observable<ZiTiOrderListBean> queryUserPickupOrder(
            @Body Map<String, Object> options
    );

    //自提订单确认收货
    @POST("oms-api/order/so/verifyOrder")
    Observable<PayFailResult> verifyOrder(
            @Body Map<String, Object> options
    );

    //多笔自提订单确认收货
    @POST("oms-api/order/so/batchVerifyOrder")
    Observable<PayFailResult> batchVerifyOrder(
            @Body Map<String, Object> options
    );

    //自提订单核销数据
    @GET("oms-api/order/queryVerificationRecordBySelf")
    Observable<ResultCode<VerificationRecordOrderBean.Data>> getQueryVerificationRecordBySelf(
            @Query("orderCode") String orderCode
    );


    //删除订单
    @FormUrlEncoded
    @POST("oms-api/order/so/delete")
    Observable<Result2> OrderDelete(
            @Field("orderCode") String orderCode,
            @Field("platformId") String platformId
    );

    @Multipart
    @POST("/oms-api/frontapi/myorder/order/delete")
    Observable<Result2> orderDelete(@Part("orderCode") String orderCode);

    //申请售后/申请退款(商品信息)
    @GET("oms-api/order/so/getOrderDetailByCode")
    Observable<ResultCode<OrderListBean.Data>> getOrderDetailByCode(
            @Query("orderCode") String orderCode
    );

    //申请售后/申请退款(商品信息)
    @GET("oms-api/order/so/getOrderDetailByCodeForReturn")
    Observable<ResultCode<OrderListBean.Data>> getOrderDetailByCodeForReturn(
            @Query("orderCode") String orderCode
    );

    //申请售后(退款原因)
//    @GET("oms-api/public/order/code/listByCategory/RETURN_REASON_1")
    @GET
    Observable<ResultCode<List<RefundCauseBean>>> ReasonForRefund(@Url String url,
                                                                  @Query("modeType") String modeType
    );

    //申请售后（改变商品数量）
    @POST("oms-api/order/query/getReturnAmount")
    Observable<AfterSalesResultBean1> getReturnAmount(
            @Body Map<String, Object> options
    );

    //申请售后
    @POST("oms-api/order/soReturn/addReturn")
    Observable<AfterSalesResultBean> addReturn(
            @Body Map<String, Object> options
    );

    //取消原因
    @POST("/oms-api/public/config/listMulti")
    Observable<BaseReq<CancelReasonResp>> getCancelReason(@Body Map<String, Object> params);

    @POST("/oms-api/public/config/listMulti")
    Observable<ResponseBody> getCancelReason1(@Body Map<String, Object> params);

    //取消订单
    @POST("/oms-api/frontapi/myorder/order/cancel/update")
    Observable<AfterSalesResultBean> cancelOrder(@Body Map<String, Object> options);

    //售后列表
    @POST("oms-api/order/soReturn/list")
    Observable<AfterSalesBean> soReturnList(
            @Body Map<String, Object> options
    );

    //售后列表(退款详情)
    @POST("oms-api/order/soReturn/detail")
    Observable<ResultCode<AfterSalesBean.Data>> returnDetail(
            @Body Map<String, Object> options
    );

    //物流信息
    @FormUrlEncoded
    @POST("/oms-api/order/so/queryRealTimeOrderInfo")
    Observable<ResultCode<LogisticsInfoBean>> getLogistics(
            @Field("orderCode") String orderCode,
            @Field("packageCode") String packageCode,
            @Field("platformId") String platformId
    );

    //物流信息（售后快递100）
    @GET("oms-api/order/soReturn/queryReturnExpressPackage")
    Observable<ResultCode<List<AfterSalesLogisticsBean>>> queryReturnExpressPackage(
            @Query("logisticsCompany") String logisticsCompany,
            @Query("courierNumber") String courierNumber,
            @Query("goodReceiverMobile") String goodReceiverMobile
    );

    //售后列表(获取快递信息)
    @POST("oms-web/merchantExpressConfig/list")
    Observable<ResultCode<List<FillLogisticsBean>>> getMerchantExpressConfig(
            @Body Map<String, Object> options
    );

    //售后列表(提交物流信息)
    @POST("oms-api/order/soReturn/editLogistics")
    Observable<Result2> submitEditLogistics(
            @Body Map<String, Object> options
    );

    //售后列表（取消申请）
    @GET("oms-api/soReturn/cancel")
    Observable<Result2> cancelReturn(
            @Query("id") long id,
            @Query("cancelSource") String cancelSource
    );

    //获取评价页面信息
    @GET("api/social/my/comment/init")
    Observable<ResultCode<List<CommentGoodsBean>>> commentInit(
            @Query("platformId") String platformId,
            @Query("id") String id,
            @Query("soItemId") String soItemId,
            @Query("orderCode") String orderCode
    );

    //获取追评页面信息
    @GET("api/social/my/comment/addInit")
    Observable<ResultCode<List<AddCommentGoodsBean>>> addCommentInit(
            @Query("platformId") String platformId,
            @Query("id") String id,
            @Query("soItemId") String soItemId,
            @Query("orderCode") String orderCode
    );

    //订单评价接口
    @POST("api/social/my/commentTwo/saveTwo")
    Observable<Result2> commentOrder(
            @Body Map<String, Object> options
    );

    //追加评价接口
    @FormUrlEncoded
    @Headers("Content-Type:application/x-www-form-urlencoded; charset=utf-8")
    @POST("api/social/my/comment/addSave")
    Observable<Result2> addComment(
            @Field("inputJson") String inputJson,
            @Field("companyId") String companyId,
            @Field("platformId") String platformId
    );

    //确认收货
    @FormUrlEncoded
    @POST("oms-api/order/so/confirmReceived")
    Observable<Result2> confirmReceived(
            @Field("orderCode") String orderCode,
            @Field("platformId") String platformId
    );

    //通用卡多卡使用
    @POST("ouser-web/treck/mzkComm/mzkBathUse")
    Observable<String> mzkBathUse(
            @Body Map<String, Object> options
    );

    //请求外部支付（各支付平台接口数据不规范无法使用对象映射）
    @POST("api/cashier/createPay")
    Observable<String> createPay(
            @Body Map<String, Object> options
    );

    //电子购物卡充值
    @POST("/api/cashier/createPayWithCard")
    Observable<String> createPayWithCard(
            @Body Map<String, Object> options
    );

    @POST("api/my/coupon/recharge")
    Observable<String> couponRecharge(
            @Body Map<String, Object> options
    );

    //一键登录服务器验证
    @POST("ouser-web/api/user/oneKeyLogin")
    Observable<LoginResult> oneKeyLogin(
            @Body Map<String, Object> options
    );

    //我的优惠劵
    @POST("api/my/couponNew")
    Observable<ResultCode<MyCouponListBean>> couponNew(
            @Body Map<String, Object> options
    );

    //我的优惠劵
    @POST("api/promotion/coupon/myCouponDetail")
    Observable<MyCouponDetailBean> myCouponDetail(
            @Body Map<String, Object> options
    );

    //领取优惠劵数量查询
    @POST("api/promotion/coupon/myCouponCount")
    Observable<ResultCode<GetCouponNumBean>> myCouponCount(
            @Body Map<String, Object> options
    );

    //领取优惠劵列表
    @POST("api/promotion/coupon/couponThemeList")
    Observable<GetCouponListBean> couponThemeList(
            @Body Map<String, Object> options
    );

    //领券中心
    @FormUrlEncoded
    @POST("api/promotion/coupon/couponThemeList")
    Observable<GetCouponListBean> couponThemeList(@Field("pageNo") int pageNo,
                                                  @Field("pageSize") int pageSize,
                                                  @Field("companyId") String companyId,
                                                  @Field("platformId") String platformId,
                                                  @Field("couponQueryType") String couponQueryType,
                                                  @Field("limitFlag") String limitFlag,
                                                  @Field("couponType") String couponType,
                                                  @Field("themeType") String themeType);

    //领取优惠劵
    @POST("api/promotion/coupon/receiveCoupon")
    Observable<Result2> receiveCoupon(
            @Body Map<String, Object> options
    );

    //领取随机优惠劵
    @POST("api/promotion/receiveStoreRandomCoupon")
    Observable<ResultCode<String>> receiveRandomCoupon(
            @Body Map<String, Object> options
    );

    //领取优惠劵数量查询
    @POST("api/promotion/coupon/couponThemeCount")
    Observable<ResultCode<GetCouponNumBean>> couponThemeCount(
            @Body Map<String, Object> options
    );

    //优惠券详情接口
    @POST("api/promotion/coupon/couponThemeInfo")
    Observable<CouponDetailBean> couponThemeInfo(
            @Body Map<String, Object> options
    );

    //我的收藏（商品）
    @FormUrlEncoded
    @POST("ouser-web/api/favorite/queryFavoriteDetailPage.do")
    Observable<CollectionGoodBean> queryFavoriteDetailPage(
            @Field("entityType") String entityType,
            @Field("currentPage") int currentPage,
            @Field("itemsPerPage") int itemsPerPage
    );

    //我的收藏（商品）
    @FormUrlEncoded
    @POST("ouser-web/api/favorite/queryFavoriteDetailPage.do")
    Observable<CollectionGoodBean> queryFollowData(
            @Field("currentPage") int currentPage,
            @Field("itemsPerPage") int itemsPerPage,
            @Field("entityType") String entityType
    );

    //我的收藏（店铺）
    @FormUrlEncoded
    @POST("ouser-web/api/favorite/storeListPage")
    Observable<CollectionShopBean> favoriteStoreListPage(
            @Field("entityType") String entityType,
            @Field("currentPage") int currentPage,
            @Field("itemsPerPage") int itemsPerPage
    );

    //我的收藏（删除）
    @FormUrlEncoded
    @POST("ouser-web/api/favorite/delete.do")
    Observable<Result2> favoriteDelete(
            @Field("entityType") String entityType,
            @Field("entityIds") long entityIds,
            @Field("storeId") long storeId
    );

    //我的关注（数量）
    @FormUrlEncoded
    @POST("ouser-web/api/favorite/countFavorite.do")
    Observable<CollectionNumBean> countFavorite(
            @Field("type") String type,
            @Field("userId") String userId
    );

    //优惠劵数量
    @POST("api/my/accountSummary")
    Observable<ResultCode<CouponNumBean>> countCoupon(

    );

    //我的订单(订单状态数量)
    @POST("oms-api/order/so/my/summary")
    Observable<ResultCode<OrderStatusNumBean>> getOrderStatusNum(@Body Map<String, Object> options);

    // 消息中心 - 客服消息列表
    @POST("odts-web/customerSupport/listCsRespMsgSec")
    Observable<MessageListBean> listCsRespMsg(@Body Map<String, Object> options);

    //设置（更新用户信息）
    @POST("ouser-web/api/user/info/update.do")
    Observable<ResultCode<OrderStatusNumBean>> updateUserInfo(@Body Map<String, Object> options);

    //收银台获取内部支付信息
    @POST("ouser-web/third/internalPayment/getPaymentDetail")
    Observable<ResultCode<InternalAmountInfo>> getInternalPayment(
            @Body Map<String, Object> options);

    //收银台获取内部支付信息（新）
    @POST("ouser-web/third/internalPayment/getPaymentDetailSec")
    Observable<ResultCode<InternalAmountInfo>> getPaymentDetailSec(
            @Body Map<String, Object> options);

    //获取秒杀时间
    @GET("api/promotion/secondkill/timeList")
    Observable<ResultCode<SecondKillTimeList>> getSecondKillTimeList(
            @Query("nocache") String nocache, @Query("platformId") String platformId,
            @Query("companyId") String type);

    //获取优惠券使用记录
    @GET("oms-api/order/so/getOrderByCouponCode")
    Observable<CouponUseRecordBean> getOrderByCouponCode(@Query("couponCode") String couponCode,
                                                         @Query("companyId") String companyId);

    //获取秒杀商品列表
    @FormUrlEncoded
    @POST("api/promotion/secondkill/killList")
    Observable<ResultCode<SecondKillGoodsList>> getSecondKillList(
            @Field("promotionId") long promotionId, @Field("pageSize") int pageSize,
            @Field("pageNo") int pageNo);


    //获取秒杀分享
    @POST("api/sharePosters/getSeckillPosterShare")
    Observable<ChiefPromotionBean> getSeckillPosterShare(@Body Map<String, Object> options);
//
//    Observable<ResultCode<ChiefPromotionBean>> getSeckillPosterShare(
//            @Body Map<String, Object> options
//    );

    //获取秒杀商品列表
    @POST("hermes-web/api/communityGroupon/listPage")
    Observable<GroupPeriodList> getGroupList(@Body Map<String, Object> options);

    @POST("hermes-web/api/communityGroupon/listPageUpgrade")
    Observable<GroupPeriodList> getListPageUpgrade(@Body Map<String, Object> options);


    //获取秒杀商品列表
    @POST("hermes-web/api/communityGroupon/listPage")
    Observable<GroupGoodsMessageBean> getGroupListCount(@Body Map<String, Object> options);


    //联盛团分类
    @POST("hermes-web/api/communityGrouponCategory/listPage")
    Observable<ResultCode<List<CommunityGrouponCategoryBean.DataDTO>>> getCommunityGrouponCategory(
            @Body Map<String, Object> options);


    //联盛团头部banner
    @GET("ad-whale-web/dolphin/getAdSource")
    Observable<HttpResponse<GroupBannerBean>> getGroupBannerList(@Query("pageCode") String pageCode,
                                                                 @Query("adCode") String adCode,
                                                                 @Query("platform") String platform);


    //联盛团头部banner
    @GET("ad-whale-web/dolphin/getAdSource")
    Observable<UserCenterHomePageAdPager> homeGetGroupBannerList(@Query("pageCode") String pageCode,
                                                                 @Query("adCode") String adCode,
                                                                 @Query("platform") String platform);

    //联盛团搜索页头部信息
    @GET("hermes-web/api/communityGroupon/getById")
    Observable<HttpResponse<GroupGoodsListBean>> getGroupSearchHeaderInfo(
            @Query("hermesId") String pageCode);


    //联盛团搜索接口
    @GET("search/hermes/searchYh")
    Observable<HttpResponse<GroupHomeSearchBean>> getGroupHomeSearch(
            @Query("keyword") String keyword, @Query("areaCode") String areaCode,
            @Query("pageNo") int pageNo, @Query("pageSize") int pageSize,
            @Query("companyId") String companyId);


    //获取满减信息
    @POST("oms-api/order/random/discountMoney")
    Observable<PaymentBillDiscountBean> getPaymentBillDiscountInfo(
            @Body Map<String, Object> options);


    //店铺营销标签
    @POST("api/promotion/queryStorePromotionTags.do")
    Observable<HomeShopCouponsTagsBean> queryStorePromotionTags(@Body Map<String, Object> options);

    //店铺营销标签
    @POST("api/promotion/queryStorePromotionGroup.do")
    Observable<HomeShopCouponsTagsBean> queryStorePromotionGroup(@Body Map<String, Object> options);

    //查询类目
    @POST("back-product-web2/extra/category/getRootCategoryWithNologin.do")
    Observable<RootCategoryWithNologinBean> getRootCategoryWithNologin(
            @Body Map<String, Object> options);

    //查询子类目
    @POST("back-product-web2/extra/category/listChildrenCategoryWithNologin")
    Observable<ChildCategoryBean> get2CategoryWithNologin(@Body Map<String, Object> options);

    //发票搜索类表信息
    @POST("ouser-web/third/company/GetCreditCodeNew")
    Observable<ResultCode<List<InvoiceVO>>> getInvoiceListInfo(@Body Map<String, Object> options);

    //获取海报信息
    @POST("ouser-web/api/poster/getPosterList.do")
    Observable<PosterListBean> getPosterList(@Body Map<String, Object> options);

    //报存发票信息 {"areaCode":"310115","invoiceMode":2,"invoiceTitleContent":"联盛易佳电子商务有限公司","invoiceTitleType":2,"invoiceType":1,"isNeedDetails":1,"platformId":3,"taxpayerIdentificationCode":"91360403314613600C","companyId":3000}
    @POST("api/checkout/saveOrderInvoice")
    Observable<ResultCode<Result2>> saveInvoiceInfo(@Body Map<String, Object> options);

    //自提点列表
    @POST("ouser-web/api/store/getMerchantSelfPosition")
    Observable<ResultCode<List<MerchantSelfBean>>> getMerchantSelfPosition(
            @Body Map<String, Object> options);

    //搜索自提点列表
    //latitude longitude pageNo pageSie promotionId
    @POST("search/selfStation/search.do")
    Observable<ResultCode<SearchSelfStationBean>> getSearchSelfPosition(
            @Body Map<String, Object> options);

    /**
     * 保存自提点
     */
    @POST("api/checkout/savePickUpInfo")
    Observable<Result2> savePickUpInfo(@Body Map<String, Object> options);

    //保存选择时间
    @POST("api/checkout/saveDeliveryTime")
    Observable<DeliveryTimeBean> saveDeliveryTime(@Body Map<String, Object> options);

    //保存收货地址
    @POST("api/checkout/saveReceiver")
    Observable<Result2> saveReceiveAddressTime(@Body Map<String, Object> options);

    //刷新订单确认页信息
    @POST("api/checkout/showOrder")
    Observable<HttpResponse<CheckoutBean>> refreshOrderSureInfo(@Body Map<String, Object> options);

    //保存送货模式
    @POST("api/checkout/saveDeliveryMode")
    Observable<Result2> saveDeliveryMode(@Body Map<String, Object> options);

    //保存备注信息
    @POST("api/checkout/saveRemark")
    Observable<Result2> saveRemarkInfo(@Body Map<String, Object> options);

    //获取收货地址列表
    @POST("ouser-web/address/getAllAddressFormSecond.do")
    Observable<ResultCode<List<AddressListItem>>> getAllAddressFormSecond(
            @Body Map<String, Object> options);

    //保存处方凭证信息http://mb2c.lsyj.branch.oudianyun.com/api/checkout/savePresUrl
    @POST("api/checkout/savePresUrl")
    Observable<Result2> savePrescriptionInfo(@Body Map<String, Object> options);

    //保存优惠券信息
    @POST("api/checkout/saveCoupon")
    Observable<HttpResponse<Result2>> saveCouponInfo(@Body Map<String, Object> options);

    //发送自提通知
    @POST("oms-api/order/noticeDelivery")
    Observable<ResultCode> noticeDelivery(@Body Map<String, Object> options);

    //消息中心-->账户通知
    @GET("api/social/vl/message/getMsgList.do")
    Observable<HttpResponse<MessageNotifyBean>> getAccountNotifyMsgList(
            @QueryMap Map<String, Object> options);

    //未读消息总数
    @GET("api/social/vl/message/getMsgSummary")
    Observable<ResultCode<MsgCountBean>> getMsgSummary(@QueryMap Map<String, Object> options);

    //外卖快递类型
    @POST("oms-dataex/transport/api/order/type")
    Observable<TransportTypeBean> transportType(@Body Map<String, Object> options);

    //地图信息
    @POST("oms-dataex/transport/api/order/status/query")
    Observable<ResultCode<DeliverySelectBean>> deliverySelect(@Body Map<String, Object> options);

    //配送查询
    @POST("oms-dataex/transport/api/deliveryList")
    Observable<ResultCode<List<DeliverySelectListtBean>>> deliverySelectList(
            @Body Map<String, Object> options);

    //获取骑手位置
    @GET("oms-api/frontapi/myorderlogistics/order/logistics/getLogisticInfo")
    Observable<TransportDataBean> transportGetType(@QueryMap Map<String, Object> options);

    //极速达、准时达物流轨迹详情
    @GET("oms-api/frontapi/myorderlogistics/order/logistics/get")
    Observable<LogisticInfoDataBean> ordergetLogisticInfo(@QueryMap Map<String, Object> options);

    //物流查询
    @GET("oms-api/frontapi/myorderlogistics/order/logistics/getLogisticInfo")
    Observable<DeliveryPSListtBean> deliveryNewSelectList(@QueryMap Map<String, Object> options);


    //查询支付密码有没有设置
    @POST("ouser-web/mobileRegister/payInfo.do")
    Observable<ResultCode<HasPayPassWordBean>> payInfo();

    //查询支付密码是否正确
    @POST("/ouser-web/mobileRegister/checkPayPassword.do")
    Observable<CheckPwdBean> checkPayPassword(@Body Map<String, Object> options);

    /**
     * 获取购物中心商城列表信息
     *
     * @param lat
     * @param lng
     * @return
     */
    @GET("ouser-web/businessDistrictSec/listByLngLat")
    Observable<Result<List<MallVO>>> getMallListByPosition(@Query("lat") double lat,
                                                           @Query("lng") double lng);

    /**
     * 获取会员码页面底部banner数据
     *
     * @param pageCode   MEMBER_CHANNEL
     * @param platformId member_channel
     * @param platform   5
     * @return
     */
    @GET("ad-whale-web/dolphin/getAdSource")
    Observable<ResultCode<MemberBannerBean>> getMemberCodeBannerList(
            @Query("pageCode") String pageCode, @Query("adCode") String platformId,
            @Query("platform") String platform);

    /**
     * 店铺收藏获取店铺评分
     *
     * @param options
     * @return
     */
    @POST("ouser-web/api/store/getStoresDsr")
    Observable<ResultCode<List<CollectShopInfoBean>>> getStoresDsr(
            @Body Map<String, Object> options);

    /**
     * 获取服务类商家经纬度
     *
     * @param options
     * @return
     */
    @POST("ouser-web/api/store/getStoreOrgDetailById.do")
    Observable<ShopInfoBean> getShopInfo(@Body Map<String, Object> options);

    //注销账户
    @POST("ouser-web/api/user/logout")
    Observable<Result2> userLogout();

    //查询未完成订单
    @POST("oms-web/so/logoutQueryOrder")
    Observable<CheckOrderBean> logoutQueryOrder();

    /**
     * 获取骑手信息
     *
     * @return
     */
    @GET("api/social/my/commentTwo/listRateHomeFlag")
    Observable<ResultCode<QSInfoBean>> getQSInfo(@Query("storeId") long storeId,
                                                 @Query("orderCode") String orderCode);

    /**
     * 编辑提货人
     */
    @POST("api/checkout/changeTakeDelivery")
    Observable<Result2> saveChangeTakeDelivery(@Body Map<String, Object> options);

    /**
     * 获取跨境信息提货人 http://mb2c.lsyj.branch.oudianyun.com/ouser-web/api/user/realNameAuthList
     */
    @POST("ouser-web/api/user/realNameAuthList")
    Observable<ResultCode<List<CertificationBean>>> getRealNameAuthList(
            @Body Map<String, Object> options);

    /**
     * 获取跨境信息提货人 http://mb2c.lsyj.branch.oudianyun.com/ouser-web/api/user/realNameAuthList
     */
    @POST("ouser-web/api/user/deleteRealName")
    Observable<Result2> deleteRealName(@Body Map<String, Object> options);

    // 首页悬浮活动按钮弹窗查询数据
    @POST("api/promotion/queryPromotionPackageInfo")
    Observable<ResultCode<HomePromotionBean>> promotionQueryPromotionPackageInfo(
            @Body Map<String, Object> options);

    // 首页悬浮活动按钮弹窗 - 点击领券
    @POST("api/promotion/receiveCoupon/package/{id}")
    Observable<Result2> promotionReceiveCouponPackage(@Path("id") long id);

    // 首页商店促销标签
    @POST("api/promotion/queryStorePromotionTagsMap")
    Observable<String> queryStorePromotionTagsMap(@Body Map<String, Object> options);

    // 首页商店券标签
    @POST("api/promotion/coupon/couponThemeListMap")
    Observable<String> couponThemeListMap(@Body Map<String, Object> options);

    /**
     * 获取分享信息
     *
     * @return
     */
    @GET("api/share/shareInfo")
    Observable<HttpResponse<ShareInfoBean>> getShareData(@Query("type") String type,
                                                         @Query("bizValue") String bizValue,
                                                         @Query("platformId") String platformId,
                                                         @Query("paramId") String paramId);

    /**
     * 获取分享信息
     *
     * @return
     */
    @GET("api/share/shareInfo")
    Observable<HttpResponse<ShareInfoBean>> getShareDataNew(@QueryMap Map<String, Object> options);

    // 店铺状态接口
    @POST("ouser-web/api/store/checkStoreTime")
    Observable<ResultCode<List<ShopStateBean>>> checkStoreTime(@Body Map<String, Object> options);

    // 获取标签颜色
    @POST("ouser-web/storeAction/getIconByMerchantIdOrStoreId")
    Observable<ResultCode<List<TipsColorBean>>> getIconByMerchantIdOrStoreId(
            @Body Map<String, Object> options);

    // 升级
    @GET("api/app/upgrade")
    Observable<ResultCode<UpgradeBean>> getUpgrade(@Query("platformId") int platformId,
                                                   @Query("uniqueCode") String uniqueCode);

    // 升级
    @GET("social-web/app/upgrade/get")
    Observable<ResultCode<UpgradeBean>> getUpgrade2(@Query("platformId") int platformId,
                                                    @Query("uniqueCode") String uniqueCode);

    //收银台查询支付状态
    @FormUrlEncoded
    @POST("opay-web/queryPayOrder")
    Observable<ResultCode<List<PayResultBean>>> queryPayOrder(@Field("orderCode") String orderCode);

    //收银台查询支付状态
    @POST("/opay-web/recharge/queryPayStatus")
    Observable<PayStatusBean> queryPayStatus(@Body Map<String, Object> options);


    // 绑定设备
    @GET("api/social/vl/device/bundleAlias")
    Observable<ResultCode<String>> bundleAlias(@Query("deviceNo") String deviceNo,
                                               @Query("appType") int appType);

    // 解绑设备
    @FormUrlEncoded
    @POST("api/social/vl/device/unbundleAlias")
    Observable<ResultCode<String>> unbundleAlias(@Field("deviceNo") String deviceNo,
                                                 @Field("appType") int appType);

    // 获取店铺销量
    @POST("oms-api/order/so/getStoreSoCount")
    Observable<ResultCode<List<StoreSoCountBean>>> getStoreSoCount(@Body List<String> options);

    // 获取最近收货地址
    @POST("ouser-web/address/getDistributionAddress")
    Observable<AddressListBean> getDistributionAddress(@Body Map<String, Object> options);

    // 搜索结果页分类
    @POST("cms-web/config/list")
    Observable<SearchTypeBean> getSearchTypeList(@Body Map<String, Object> options);

    //获取分类信息
    @GET("cms-web/api/cmsPage/getPageFooterConfig")
    Observable<ResultCode<List<CategoryIdBean>>> getPageFooterConfig();

    // 同步cid
    @POST("ouser-web/user/syncCid")
    Observable<String> syncCid(@Body Map<String, Object> options);

    // 新人登录活动查询
    @FormUrlEncoded
    @POST("api/sharePosters/getQrCodeConfig")
    Observable<ResultCode<ActivityCodeBean>> getQrCodeConfig(@Field("id") String id);


    /**
     * 团购分享查询列表
     */


    @GET("search/rest/searchList")
    Observable<ResultCode<GroupCustomShareBean>> getGroupCustomShareList(
            @Query("promotionIds") String promotionIds, @Query("pageNo") int pageNo,
            @Query("pageSize") int pageSize, @Query("platformId") int platformId,
            @Query("areaCode") int areaCode, @Query("isAllChannel") int isAllChannel,
            @Query("returnCustomFields") String returnCustomFields,
            @Query("companyId") String companyId, @Query("latitude") double latitude,
            @Query("longitude") double longitude);

    //联盛团商品详情页分享图片
    @POST("/api/sharePosters/getOrderPosterShare")
    Observable<ChiefPromotionBean> getOrderPosterShare(@Body Map<String, Object> options);

    //联盛团商品详情页分享卡片
    @POST("/api/sharePosters/getOrderCardShare")
    Observable<ChiefPromotionBean> getOrderCardShare(@Body Map<String, Object> options);


    //联盛团团期分享图片(新)
    @POST("/api/sharePosters/getGroupPosterShare")
    Observable<ChiefPromotionBean> getGroupPosterShare(@Body Map<String, Object> options);

    //联盛团团期分享卡片(新)
    @POST("/api/sharePosters/getGroupCardShare")
    Observable<ChiefPromotionBean> getGroupCardShare(@Body Map<String, Object> options);

    //预设海报加太阳码
    @POST("/api/sharePosters/putQrCodeIntoPoster")
    Observable<ChiefPromotionBean> putQrCodeIntoPoster(@Body Map<String, Object> options);

    //详情页获取预设海报
    @GET("/hermes-web/api/communityGroupon/getSelection")
    Observable<HttpResponse<GoodsPosterBean>> getSelection(@Query("hermesId") String pageCode,
                                                           @Query("code") String code);

    //联盛团限购数量
    @POST("/hermes-web/communityGrouponSelection/getLimitNum")
    Observable<LimitNumBean> getLimitNum(@Body Map<String, Object> options);

    //联盛团时间状态
    @POST("/hermes-web/api/communityGroupon/getProductTime")
    Observable<ProductStatusBean> getProductTime(@Body Map<String, Object> options);

    //店铺分享
    @POST("/api/sharePosters/getStorePosterShare")
    Observable<ChiefPromotionBean> getStorePosterShare(@Body Map<String, Object> options);

    //营销页加太阳码
    @POST("/api/sharePosters/getPromotionPosterShare")
    Observable<ChiefPromotionBean> getPromotionPosterShare(@Body Map<String, Object> options);

    //查询账号是否冻结
    @GET("/ouser-web/user/queryOnlineState")
    Observable<Result2> queryOnlineState();


    //支付成功弹框
    @POST("/oms-web/soShareCoupon/showPopup")
    Observable<PaymentResultPopBean> getShowPopup(@Body Map<String, Object> options);

    //团期商品优惠券
    @GET("/promotion-service/promotion/coupon/couponThemeListByHermesId")
    Observable<ResultCode<PeriodCouponData>> couponThemeListByHermesId(
            @Query("hermesId") String hermesId);

    // 团期商品优惠券（新）
    @GET("promotion-service/promotion/coupon/communityCouponsByHermesId/{id}")
    Observable<CommunityCouponsBean> getCommunityCoupons(@Path("id") String id);

    //获取店铺页面优惠券列表（普通，服务）
    @GET("promotion-service/promotion/coupon/couponThemeList")
    Observable<ResultCode<PeriodCouponData>> getStoreCouponThemeList(
            @Query("storeId") String storeId, @Query("companyId") String companyId);

    //温馨提示
    @POST("ouser-web/entryTerms/getEntryTerms")
    Observable<LauncherMessageBean> getEntryTermsList(@Body Map<String, Object> options);

    //买现金券
    @POST("api/my/coupon/createPayWithCoupon")
    Observable<String> createPayWithCoupon(@Body Map<String, Object> options);

    //积分明细
    @FormUrlEncoded
    @POST("/ouser-web/third/fj/getAccountDetail")
    Observable<IntegralListBean> getAccountDetail(@Field("pageNo") int pageNo,
                                                  @Field("pageSize") int pageSize,
                                                  @Field("cid") String cid,
                                                  @Field("groupId") String groupId);

    //积分明细
    @FormUrlEncoded
    @POST("/ouser-web/third/fj/getAccountDetail")
    Observable<IntegralListBean> getAccountDetail(@Field("pageNo") int pageNo,
                                                  @Field("pageSize") int pageSize,
                                                  @Field("cid") String cid,
                                                  @Field("groupId") String groupId,
                                                  @Field("typeId") String typeId);

    //会员码信息
    @POST("/ouser-web/third/fj/getVIPCoupon")
    Observable<VIPCouponBean> getVIPCoupon(@QueryMap Map<String, String> options);

    //九龙实体卡激活
    @POST("/ouser-web/member/activateGoldCard")
    Observable<Result2> activateGoldCard(@Body Map<String, String> options);

    //查询某一个楼层下的品牌信息
    @POST("/cms-web/api/cmsFloor/get")
    Observable<FloorStoreListBean> cmsFloorGet(@Body Map<String, Object> options);

    //查询楼层列表
    @POST("/cms-web/api/cmsFloor/list")
    Observable<FloorSelectorBean> cmsFloorList(@Body Map<String, Object> options);

    //查询楼层类型
    @GET("/cms-web/api/cmsFloor/getStyle")
    Observable<FloorStyleBean> getFloorStyle(@Query("id") long id);

    //九龙明细
    @FormUrlEncoded
    @POST("/ouser-web/third/fj/getUserAccountDetail")
    Observable<JiuLongDetailsListBean> getUserAccountDetail(@Field("pageNo") int pageNo,
                                                            @Field("pageSize") int pageSize,
                                                            @Field("cid") String cid,
                                                            @Field("groupId") String groupId,
                                                            @Field("couponType") String typeId);

    //抽奖转盘
    @POST("/back-promotion-web/lotteryThemeWrite/lotteryPop.action")
    Observable<LotteryListBean> lotteryThemeWrite(@Body Map<String, Object> options);

    //抽奖
    @POST("/back-promotion-web/lotteryThemeWrite/luckDraw.action")
    Observable<LuckDrawBean> luckDraw(@Body Map<String, Object> options);

    //兑奖中心
    @POST("/api/promotion/lottery/prizeCenter")
    Observable<PrizeListBean> prizeCenter(@Body Map<String, Object> options);

    //兑奖
    @POST("/api/promotion/lottery/exchange")
    Observable<LoginResult> exchange(@Body Map<String, Object> options);

    //享受特权列表
    @GET("back-promotion-web/salon/telReservationInfo.action")
    Observable<JiuLongInterestsBean> telReservationInfo();

    //预约沙龙列表
    @POST("back-promotion-web/salonTheme/queryInfo.action")
    Observable<JiuLongSalonBean> salonTheme(@Body Map<String, Object> options);

    //修改密码重置ut
    @GET("ouser-web/user/cleanUt/{userId}")
    Observable<ShopCommentBean> cleanUt(@Path("userId") String userId);

    //起送量接口
    @POST("back-product-web2/extra/merchantProduct/listMpPurchaseByMpIds")
    Observable<ResultCode<List<MinPurchaseQtyBean>>> listMpPurchaseByMpIds(
            @Body Map<String, Object> options);

    @FormUrlEncoded
    @POST("ouser-web/third/fj/updatebase")
    @Headers("Content-Type:application/x-www-form-urlencoded; charset=utf-8")
    Observable<Result2> updateNikeName(@Field("nikeName") String nikeName);

    @FormUrlEncoded
    @POST("ouser-web/third/fj/updatebase")
    Observable<Result2> updateCmlunar(@Field("cmlunar") String cmlunar);

    @FormUrlEncoded
    @POST("ouser-web/third/fj/updatebase")
    Observable<Result2> updateCmsex(@Field("cmsex") int cmsex);

    @FormUrlEncoded
    @POST("ouser-web/third/fj/updatebase")
    Observable<Result2> updateProfile(@Field("profile") String profile);

    @FormUrlEncoded
    @POST("ouser-web/third/fj/updatebase")
    @Headers("Content-Type:application/x-www-form-urlencoded; charset=utf-8")
    Observable<Result2> updateInfoBase(@Field("cmsex") int cmsex, @Field("cmname") String cmname,
                                       @Field("cmlunar") String cmlunar,
                                       @Field("area") String area);

    //联盛团分享记录
    @POST("hermes-web/log/share/groupon/record")
    Observable<Result2> grouponRecord(@Body Map<String, Object> options);

    //可开票金额
    @POST("ouser-web/nuoNuo/invoiceBalance")
    Observable<ResultCode<InvoicingBalanceBean>> invoiceBalance();

    //可开票列表
    @POST("ouser-web/nuoNuo/listInvoiceLog")
    Observable<ResultCode<InvoicingListBean>> listInvoiceLog(@Body Map<String, Object> options);

    //开票申请
    @POST("ouser-web/nuoNuo/requestBillingNew")
    Observable<LoginResult> requestBillingNew(@Body Map<String, Object> options);

    //开票申请
    @POST("oms-api/order/invoice/apply")
    Observable<LoginResult> requestBillingApplyNew(@Body Map<String, Object> options);

    //再次开票
    @POST("oms-api/order/invoice/reopen")
    Observable<LoginResult> requestInvoiceReopenNew(@Body Map<String, Object> options);


    //查看发票
    @POST("oms-api/order/invoice/query")
    Observable<LookInvoiceData> requestLookInvoiceNew(@Body Map<String, Object> options);

    //开票重发
    @POST("ouser-web/nuoNuo/deliveryInvoice")
    Observable<LoginResult> deliveryInvoice(@Body Map<String, Object> options);

    //公司查询
    @POST("ouser-web/third/company/nameSearchList")
    Observable<CompanyListBean> nameSearchList(@Body Map<String, Object> options);

    //平台力荐商品
    @POST("hermes-web/communityGrouponSelection/searchSelectionGoods")
    Observable<SelectionGoodsBean> searchSelectionGoods(@Body Map<String, Object> options);

    @POST("ouser-web/userIdentity/collectAreaInfo")
    Observable<Result2> collectAreaInfo(@Body Map<String, Object> options);

    //是否开启一码付签约入口
    @GET("ouser-web/obp/isOpen")
    Observable<ResultCode<Boolean>> isOpen();

    //是否开启一码付签约入口
    @POST("ouser-web/obp/querySignInfo")
    Observable<BankSignBean> querySignInfo();

    //平安银行余额
    @POST("ouser-web/obp/queryThirdAcctBalanceInfo")
    Observable<BankYeBean> queryThirdAcctBalanceInfo(@Body Map<String, Object> options);

    //合伙人状态查询
    @POST("hermes-web/api/cityPartner/applyCityPartnerStatus")
    Observable<PartnersStatusBean> applyCityPartnerStatus(@Body Map<String, Object> options);

    //下属团长数据
    @POST("hermes-web/api/cityPartnerItem/listPage")
    Observable<PartnerHeadListBean> cityPartnerItem(@Body Map<String, Object> options);

    //申请合伙人
    @POST("hermes-web/api/cityPartner/applyCityPartner")
    Observable<ApplyPartnersBean> applyCityPartner(@Body Map<String, Object> options);

    //合伙人分享轮播图
    @POST("api/sharePosters/inviteCaptain")
    Observable<PartnerShareListBean> inviteCaptain(@Body Map<String, Object> options);

    //合伙人退款
    @POST("hermes-web/api/cityPartner/applyRefund")
    Observable<ApplyRefundBean> partnerApplyRefund(@Body Map<String, Object> options);

    @GET("back-finance-web/cashOut/getCashedOutAmount")
    Observable<CommissionSecBean> getCashedOutAmount();

    //记录分享
    @POST("hermes-web/api/cityPartner/addSharePosterRecode")
    Observable<ApplyRefundBean> addSharePosterRecode(@Body Map<String, Object> options);

    @GET("cms-web/api/regressActivity/hoverWindow")
    Observable<HoverWindowBean> hoverWindow();

    @GET("cms-web/api/regressActivity/closeHoverWindow")
    Observable<Result2> closeHoverWindow(@Query("id") long id);

    //提货明细
    @GET("hermes-web/api/communityGrouponOrder/getSelfStationAmount")
    Observable<SelfStationAmountBean> getSelfStationAmount(@Query("type") int type);

    //物流到达情况
    @GET("oms-api/order/so/queryLastOrderInfo")
    Observable<ExpressDeliveryInfoBean> queryLastOrderInfo(@Query("orderCode") String orderCode,
                                                           @Query("packageCode") String packageCode);

    //是否实名
    @GET("ouser-web/obp/needThirdRealNameAuth")
    Observable<RealNameBean> needThirdRealNameAuth();

    //是否开启实名
    @GET("ouser-web/obp/needRealNameAuth")
    Observable<NeedRealNameBean> needRealNameAuth();

    //实名
    @GET("ouser-web/obp/thirdRealNameAuth")
    Observable<RealNameBean> thirdRealNameAuth(@Query("trueName") String trueName,
                                               @Query("idNo") String idNo);

    //获取开通链接
    @POST("ouser-web/obp/buildClientDataAndSign")
    Observable<RealNameBean> buildClientDataAndSign(@Body Map<String, String> options);

    //判断京东订单是取消订单/申请售后接口
    @GET("oms-api/jd/order/getReturnDetailByOrderCode")
    Observable<JdReturnTypeBean> getReturnDetailByOrderCode(@Query("orderCode") String orderCode);

    @POST("frontier-trade-web/frontapi/cart/again/update")
    Observable<ReturnAgainCartDataBean> getReturnAgainUpdate(@Body Map<String, Object> options);

    //门店信息
    @GET("ouser-web/frontapi/store/home/info/get")
    Observable<ShopMessageDataBean> getShopMessageData(@Query("storeId") String storeId);

    //商品标签
    @POST("social-web/frontapi/mycommentpublish/comment/evaluateTags")
    Observable<ShopBiaoQianBean> getShopevaluateTags(@Body Map<String, Object> options);

    //商品标签
    @POST("social-web/frontapi/mycommentpublish/comment/add")
    Observable<ResultCode> getcommentadd(@Body CommentNewAddBean options);

    //获取物流和店铺标签-字典
    @POST("social-web/public/config/listMultiCode")
    Observable<ResultCode> getShoplistMultiCode(@Body Map<String, Object> options);

    //京东取消ouser-web/frontapi/store/home/info/get订单/申请售后原因列表
    @POST("oms-api/jd/order/getApplyReason")
    Observable<AfterSalesReasonsBean> getApplyReason(@Body Map<String, Object> options);

    @GET("ouser-web/api/store/getTimeoutFlag")
    Observable<JiJiBaoBean> getTimeoutFlag(@Query("storeId") String storeId);

    @POST("oms-api/orderArrivalTime/getOrderDetail")
    Observable<ArrivalTimeBean> orderArrivalTime(@Body Map<String, Object> options);

    @POST("oms-api/orderArrivalTime/addOrderArrivalWithTx")
    Observable<String> addOrderArrivalWithTx(@Body Map<String, Object> options);

    @GET("oms-api/kd100/listHomePickupTime")
    Observable<PickUpTimeBean> listHomePickupTime();

    @GET("/oms-api/kd100/listExpressCompanyCode")
    Observable<ExpressBean> listExpressCompanyCode();

    @GET("/oms-api/kd100/order/getReceiveAddress")
    Observable<ReceiveAddressBean> getReceiveAddress(@Query("orderCode") String orderCode);

    @GET("/oms-api/kd100/soReturn/getReceivingInfo")
    Observable<DeliveryAddressBean> getReceivingInfo(@Query("returnCode") String returnCode);

    @POST("/oms-api/kd100/order/price/get")
    Observable<ExpressPriceBean> priceGet(@Body Map<String, Object> options);

    @POST("/oms-api/kd100/order/create")
    Observable<OnSiteSubmissionBean> kd100OrderCreate(@Body Map<String, Object> options);

    @GET("/oms-api/kd100/order/get")
    Observable<OnSiteInfoBean> kd100OrderGet(@Query("returnId") String returnId);

    @POST("/oms-api/kd100/order/cancel")
    Observable<CancellationBean> kd100OrderCancel(@Body Map<String, Object> options);

    @POST("/back-product-web2/product/mp/queryAreaStockState")
    Observable<StockStateBean> queryAreaStockState(@Body Map<String, Object> options);

    @POST("/ouser-web/api/memberBenefits/listPage")
    Observable<EquityUsageRecordsBean> memberBenefitsListPage(@Body Map<String, Object> options);

    @GET("/api/promotion/mktCustom/listJoinTheme")
    Observable<BirthdayBenefitsBean> listJoinTheme();

    @POST("/api/promotion/mktCustom/recevie")
    Observable<LoginResult> mktCustomRecevie(@Body Map<String, Object> options);

    @POST("/api/promotion/coupon/listWalletCoupon")
    Observable<BuyCouponBean> listWalletCoupon(@Body Map<String, Object> options);

    @POST("/opay-web/recharge/listWalletCouponPayRecord")
    Observable<BuyCouponRecordBean> listWalletCouponPayRecord(@Body Map<String, Object> options);

    @POST("/ouser-web/api/union/wdLogin")
    Observable<WXLoginResultBean> wdLogin(@Body Map<String, Object> options);

    @POST("/api/checkout/activateWalletSavings")
    Observable<ChiefPromotionBean> activateWalletSavings(@Body Map<String, Object> options);

    @POST("/api/sharePosters/getWxSuncodeUnlimit")
    Observable<ChiefPromotionBean> getWxSuncodeUnlimit(@Body Map<String, Object> options);

    @GET("ad-whale-web/dolphin/getAdSource")
    Observable<CartAdSourceBean> getCartAdSourceCart(@Query("pageCode") String pageCode,
                                                     @Query("adCode") String adCode,
                                                     @Query("platform") String platform);

    @POST("/ouser-web/member/getMemberInfo")
    Observable<PlusVipBean> getMemberInfo(@Body Map<String, Object> options);

    /**
     * 获取分类列表
     */
    @GET("/back-product-web2/frontapi/category/root/get")
    Observable<BaseReq<CategoryEntity>> getCategoryList(@QueryMap Map<String, Object> params);

    /**
     * 获取下一级类目
     */
    @GET("/search/frontapi/searchCategory/list")
    Observable<BaseReq<Map<String, String>>> getNextLevelCategoryList(
            @QueryMap Map<String, Object> params);

    /**
     * 获取分类商品数据
     */
    @POST("/search/frontapi/search/listByCategoryIds")
    Observable<BaseReq<Map<String, String>>> getProducts(@Body Map<String, Object> body);

    /**
     * 获取商品价格、庫存
     */
    @GET("/social-web/frontapi/searchresult/mp/pricestock/list?activityPlatform=1&priceType=7&stockType=3&queryHermesTag=1")
    Observable<BaseReq<List<CategoryProductsPriceEntity>>> getProductPrice(
            @Query("ids") String ids, @Query("areaCode") String areaCode, @Query("positioner") String positioner
    );

    /**
     * 获取商品详情
     */
    @GET("/back-product-web2/frontapi/product/get")
    Observable<BaseReq<MerchantProductBean>> getProductDetails(
            @QueryMap Map<String, Object> params);

    /**
     * 获取促销列表
     */
    @GET("/hermes-web/frontapi/common/mp/tag/list")
    Observable<BaseReq<List<RespCouponTag>>> getProductTagList(
            @QueryMap Map<String, Object> params
    );

    /**
     * 获取评论
     */
    @GET("/social-web/frontapi/productcommentlist/product/comment/list")
    Observable<BaseReq<ArrayList<ReviewsData>>> getCommonList(
            @QueryMap Map<String, Object> params);

    /**
     * 获取标签
     */
    @GET("/social-web/frontapi/productcommentlist/product/comment/evaluateTag/statistics")
    Observable<BaseReq<ArrayList<EvaluateTag>>> getStatistics(
            @QueryMap Map<String, Object> params
    );


    /**
     * 模糊搜索
     */
    @GET("/search/frontapi/suggest/list")
    Observable<BaseReq<List<FuzzySearchEntity>>> fuzzySearch(@QueryMap Map<String, Object> params);

    /**
     * 加入购物车
     */
    @POST("frontier-trade-web/frontapi/cart/add/update")
    Observable<BaseReq<String>> addCart2(@Body AddCartReq body);

    /**
     * 获取购物车已加购数量
     */
    @GET("/frontier-trade-web/frontapi/cart/count/get")
    Observable<BaseReq<Integer>> getCartCount2(@QueryMap Map<String, Object> body);

    /**
     * 获取购物车商品
     */
    @GET("/frontier-trade-web/frontapi/cart/product/count/get")
    Observable<BaseReq<Map<String, Integer>>> getCartDetail(
            @Query("businessType") int businessType,
            @Query("activityPlatform") int activityPlatform,
            @Query("positioner") String positioner,
            @Query("ids") String ids
    );

    /**
     * 筛选列表
     */
    @GET("search/frontapi/search/filterCriteria")
    Observable<BaseReq<FilterEntity>> getFilterList(
            @Query("positioner") String positioner);

    /**
     * 查询促销凑单信息
     */
    @GET("/frontier-trade-web/frontapi/landing/hermes/subtotal/get")
    Observable<BaseReq<String>> getImprovePromotionInfo(@QueryMap Map<String, Object> params);

    /**
     * 查询运费凑单信息
     */
    @GET("/frontier-trade-web/frontapi/landing/freight/subtotal/get")
    Observable<BaseReq<String>> getImproveDeliverInfo(@QueryMap Map<String, Object> params);

    /**
     * 搜索商品
     */
    @GET("/search/frontapi/search/list")
    Observable<BaseReq<SearchEntity>> search(@QueryMap Map<String, Object> params);

    @GET("/search/frontapi/search/list")
    Observable<ResultCode<UserCenterTuiJianBean>> reviewSearch(
            @Query("pageNum") int pageNum,
            @Query("pageSize") int pageSize,
            @Query("sequenceId") String sequenceId,
            @Query("longitude") double longitude,
            @Query("latitude") double latitude,
            @Query("areaCode") String areaCode,
            @Query("historyType") int historyType,
            @Query("preview") int preview,
            @Query("searchRequestType") int searchRequestType,
            @Query("positioner") String positioner);

    @GET("ouser-web/admin/getEncryption")
    Observable<EncryptionBean> getEncryption();

    @GET("ouser-web/frontapi/coverage/location")
    Observable<HomepageStoreBean> getlocation(
            @Query("longitude") double longitude,
            @Query("latitude") double latitude,
            @Query("areaCode") String areaCode
    );

    @GET("cms-web/frontapi/common/module/product/get")
    Observable<HomepageStoreBean> getProduct(
            @Query("moduleId") double moduleId,
            @Query("storeIdList") String storeIdList,
            @Query("deliveryTypeList") String deliveryTypeList,
            @Query("pageType") int pageType,
            @Query("areaCode") String areaCode,
            @Query("longitude") double longitude,
            @Query("latitude") double latitude,
            @Query("currentPage") int currentPage,
            @Query("itemsPerPage") int itemsPerPage
    );

    /**
     * 获取首页橱窗商品数据
     */
    @GET("cms-web/frontapi/common/module/product/get")
    Observable<ResultCode<GoodModuleDataBean>> getProductDisplayWindow(
            @Query("moduleId") long moduleId,
            @Query("positioner") String positioner,
            @Query("groupKeys") String groupKeys,
            @Query("currentPage") int currentPage,
            @Query("itemsPerPage") int itemsPerPage
    );

    @GET("cms-web/frontapi/common/module/product/get")
    Observable<ResultCode<GoodModuleDataBean>> getProductHome(
            @Query("moduleId") String moduleId,
            @Query("positioner") String positioner,
            @Query("pageType") int pageType,
            @Query("areaCode") String areaCode,
            @Query("longitude") double longitude,
            @Query("latitude") double latitude,
            @Query("currentPage") int currentPage,
            @Query("itemsPerPage") int itemsPerPage,
            @Query("sequenceId") int sequenceId
    );

    @GET("cms-web/frontapi/common/module/product/get")
    Observable<ResultCode<GoodModuleDataBean>> getProductHome(@QueryMap Map<String, Object> params);

    @GET("cms-web/frontapi/common/module/product/get")
    Observable<ResultCode<GoodModuleDataBean>> getProductNewCustomer(
            @Query("moduleId") long moduleId,
            @Query("positioner") String positioner,
            @Query("currentPage") int currentPage,
            @Query("itemsPerPage") int itemsPerPage
    );

    @POST("frontier-trade-web/frontapi/checkout/initorder/post")
    Observable<HttpResponse<String>> initordernew(
            @Body Map<String, String> options
    );

    /**
     * 省钱卡
     *
     * @param options
     * @return
     */
    @POST("frontier-trade-web/frontapi/checkout/initorder/post")
    Observable<HttpResponse<String>> initorderMoneyCard(
            @Body Map<String, Object> options
    );

    @POST("frontier-trade-web/frontapi/checkout/initorder/post")
    Observable<HttpResponse<WalmartCheckoutBean>> initorder(
            @Body Map<String, Object> options
    );

    @GET("social-web/frontapi/searchresult/mp/pricestock/list")
    Observable<PriceNewBean> pricestock(
            @Query("ids") String ids,
            @Query("areaCode") String areaCode,
            @Query("activityPlatform") String activityPlatform,
            @Query("priceType") String priceType,
            @Query("stockType") String stockType,
            @Query("pricingMethod") String pricingMethod
    );

    @GET("social-web/frontapi/searchresult/mp/pricestock/list")
    Observable<PriceNewBean> pricestockNew(
            @Query("ids") String ids,
            @Query("areaCode") String areaCode,
            @Query("activityPlatform") String activityPlatform,
            @Query("priceType") String priceType,
            @Query("stockType") String stockType,
            @Query("pricingMethod") String pricingMethod,
            @Query("queryHermesTag") String queryHermesTag,
            @Query("positioner") String positioner

    );

    @GET("/frontier-trade-web/frontapi/cashier/pay/gateway/get")
    Observable<ResultCode<PayGatewayListBean>> getPayGatewayWalmart(
            @Query("isOverseas") String isOverseas,
            @Query("orderCode") String orderCode,
            @Query("activityPlatform") String activityPlatform
    );

    //    获取隐私协议
    @GET("/ouser-web/frontapi/common/entryTerms/list")
    Observable<ResultCode<List<EntryTerm>>> getEntryTermsList(
            @Query("platform") int platform,
            @Query("terminal") int terminal,
            @Query("entryTypes") int... entryTypes
    );

    @POST("ouser-web/frontapi/common/entryTerms/sign")
    Observable<SignEntryResponse> signEntryTerms(@Body List<SignEntry> signEntries);

    @POST("frontier-trade-web/frontapi/cashier/pay/add")
    Observable<String> payAdd(
            @Body Map<String, Object> options
    );

    @POST("frontier-trade-web/frontapi/checkout/submitorder/post")
    Observable<SubmitOrderBean> submitorderPost(
            @Body Map<String, Object> options
    );

    /**
     * 获取个人信息
     *
     * @return
     */

//    @Headers({"Content-Type:application/json;charset=UTF-8", "Accept:application/json"})
    @GET("/crm-web/frontapi/member/info/get")
    Observable<ResultCode<PersonInfoBean>> getPersonInfo(
//        @Query("isOverseas") String isOverseas,
//        @Query("orderCode") String orderCode,
//        @Query("activityPlatform") String activityPlatform
    );

    @Headers({"Content-Type:application/json;charset=UTF-8", "Accept:application/json"})
    @POST("crm-web/frontapi/member/info/update")
    Observable<ResultCode<String>> updatePersonInfo(@Body Map<String, Object> options);
//    @Headers({"Content-Type:application/x-www-form-urlencoded"})
//    @POST("/api/fileUpload/putStringWithForm.do")
//    Observable<ResultCode<PersonInfoBean>> updatePersonInfo(@Body Map<String, Object> options);

    /**
     * 上传base64图片
     *
     * @return
     */
    @POST("/api/fileUpload/putStringWithForm.do")
    Observable<ResultCode<GetUrlPicBean>> updatePersonAvatar(@Body Map<String, Object> map);


    @Multipart
    @POST("api/fileUpload/putStringWithForm.do")
    Observable<ResultCode<GetUrlPicBean>> updatePersonAvatar1(@PartMap Map<String, String> map);

    /**
     * 获取预计送达时间
     *
     * @param positioner
     * @param storeId    店铺id 首页传空
     * @return
     */
    @GET("/ouser-web/frontapi/coverage/getDeliveryTime")
    Observable<ResultCode<GetDeliveryTimeBean>> getDeliveryTime(@Query("positioner") String positioner,
                                                                @Query("storeId") String storeId);

    @GET("/ouser-web/frontapi/coverage/getDeliveryTime")
    Observable<BaseReq<GoodsDelivery>> getDeliveryTimeNew(@Query("positioner") String positioner, @Query("storeId") String storeId);

    //选择配送时间
    @POST("/frontier-trade-web/frontapi/checkout/user/delivery/update")
    Observable<HttpResponse<WalmartCheckoutBean>> deliveryUpdate(@Body Map<String, Object> options);

    //选择指定时间
    @POST("/frontier-trade-web/frontapi/checkout/user/specifylocation/update")
    Observable<HttpResponse<WalmartCheckoutBean>> specifylocationUpdate(@Body Map<String, Object> options);

    //修改备注
    @POST("/frontier-trade-web/frontapi/checkout/user/remark/update")
    Observable<HttpResponse<WalmartCheckoutBean>> remarkUpdate(@Body Map<String, Object> options);

    //删除收货地址
    @POST("/crm-web/frontapi/myaddress/address/delete")
    Observable<AddAddressFromBean> addressDelete(@Body Map<String, Object> options);    //删除收货地址

    /**
     * 根据当前登录用户校验验证码-注销时可用
     *
     * @param options scene
     * @return
     */
    @POST("/ouser-web/frontapi/captchas/mobile/login/add")
    Observable<ResultCode> unnulCode(@Body Map<String, Object> options);

    /**
     * 根据当前登录用户校验验证码-注销时可用
     *
     * @param options scene captchas
     * @return
     */
    @Headers({"Content-Type:application/json;charset=UTF-8", "Accept:application/json"})

    @POST("/ouser-web/frontapi/verifi/mobile/login/get")
    Observable<BaseReq> unnulVerifiCode(@Body Map<String, Object> options);

    /**
     * 注销申请接口
     */
    @GET("/ouser-web/frontapi/logoff/add")
    Observable<BaseReq> logOffAdd();

    /**
     * 会员注销接口
     */
    @GET("/ouser-web/frontapi/logoff/update")
    Observable<BaseReq> logOffUpdate(@Query("logoffReason") String logoffReason);

    /**
     * 获取首页广告弹窗列表
     */
    @GET("/search/ad/search")
    Observable<ResultCode<HomePopupADListBean>> getHomePopupADList(
            @Query("pageNo") int pageNo,
            @Query("pageSize") int pageSize,
            @Query("space") int space,
            @Query("positioner") String positioner,
            @Query("companyId") String companyId

    );

    //购物须知
    @GET("ouser-web/frontapi/common/entryTerms/get")
    Observable<ResultCode<ShuiFeiContent>> getEntryTermNew(@Query("entryType") String entryType);

    //省钱卡 detail 是否是详情页，1 是，0 否
    @GET("/crm-web/frontapi/myequitycardcenter/card/list")
    Observable<ResultCode<MoneySaveCardBean>> getMoneySaveCardList(
            @Query("positioner") String positioner,
            @Query("detail") int detail);

    //缺货提醒
    @POST("frontier-trade-web/frontapi/checkout/user/leakGood/update")
    Observable<HttpResponse<WalmartCheckoutBean>> leakGoodUpdate(@Body Map<String, Object> options);

    @GET("hermes-web/frontapi/mycoupon/list")
    Observable<MyCouponItemBean> getMycouponList(@Query("page") int page, @Query("limit") int limit, @Query("couponScope") String couponScope, @Query("positioner") String positioner);

    @GET("hermes-web/frontapi/mycoupon/get")
    Observable<MyCouponDetail2Bean> getMyCouponDetail(@Query("hermesId") String hermesId, @Query("couponId") String couponId, @Query("positioner") String positioner);

    /**
     * 获取消息未读接口
     */
    @GET("/social-web/frontapi/mynewscenter/msg/summary/get")
    Observable<BaseReq<List<UnreadMsg>>> getUnreadMsgList(@Query("status") int status, @Query("reType") int reType);

    /**
     * 获取消息未读总数量
     */
    @GET("/social-web/frontapi/mynewscenter/msg/summary/get?status=0&reType=0")
    Observable<BaseReq<UnreadMsg>> getUnreadMsg();

    /**
     * 获取消息列表
     */
    @GET("/social-web/frontapi/mynewscenter/msg/info/list")
    Observable<BaseReq<MsgPage>> getMsgPage(@Query("pageNo") int pageNo, @Query("pageSize") int pageSize,
                                            @Query("messageType") int messageType, @Query("isUpdate") boolean isUpdate);

    /**
     * 全部消息已读-清除未读消息
     */
    @POST("/social-web/frontapi/mynewscenter/msg/status/update")
    Observable<BaseReq<Object>> clearAllMsg();

    //申请售后
    @POST("/oms-api/frontapi/myreverseordercenter/order/return/add")
    Observable<ResponseBody> postMyreverseordercenter(@Body MyreverseordercenterRequest request);

    //订单详情
    @GET("/oms-api/frontapi/myorderdetail/order/info/get")
    Observable<ResponseBody> getmyorderdetailOrderCode(@Query("orderCode") String orderCode, @Query("flag") String flag);

    //售后详情
    @GET("/oms-api/frontapi/myreverseorderdetail/order/return/get")
    Observable<ResponseBody> getMyorderdetailreturnid(@Query("id") String id);

    //选择优惠券
    @POST("/frontier-trade-web/frontapi/checkout/user/coupon/update")
    Observable<HttpResponse<WalmartCheckoutBean>> couponUpdate(@Body Map<String, Object> options);

    //取消售后申请
    @GET("/oms-api/frontapi/myreverseorderdetail/return/cancel/update")
    Observable<ResponseBody> getMyorderdetailreturncancel(@Query("id") String id);

    @GET("/social-web/frontapi/social/vl/device/bundleAlias?appType=1")
    Observable<BaseReq<String>> bindPushId(@Query("deviceNo") String cid);

    //获取首页优惠券列表
    @GET("/cms-web/frontapi/common/module/coupon/get")
    Observable<ResultCode<CouponInfo>> getHomePageCoupons(@Query("moduleId") String moduleId,
                                                          @Query("positioner") String positioner,
                                                          @Query("currentPage") int currentPage,
                                                          @Query("itemsPerPage") int itemsPerPage,
                                                          @Query("preview") int preview);

    //领取优惠券--首页组件
    @POST("/hermes-web/frontapi/common/user/coupon/receive")
    Observable<ResultCode<MainCouponResultBean>> receiveCouponById(@Body Map<String, Object> options);

    @POST("/hermes-web/frontapi/common/user/coupon/receive")
    Observable<BaseReq<ReceiveCoupon>> receiveCouponByIdNew(@Body Map<String, Object> options);

    //门店详情
    @GET("/ouser-web/frontapi/store/home/info/get")
    Observable<ResponseBody> storeInfo(@Query("storeId") String storeId);

    //售后单列表
    @GET("/oms-api/frontapi/myreverseordercenter/query/list")
    Observable<ResponseBody> myreverseordercenterquerylist(@Query("page") String page, @Query("limit") String limit, @Query("ids") String ids);


    //售后上门取件时间
    @GET("/oms-api/frontapi/myreverseordercenter/query/arriveStoreTime/list")
    Observable<ResponseBody> queryarriveStoreTimelist();


    //售后上门取件时间
    @POST("/oms-api/frontapi/myreverseordercenter/edit/arriveStoreTime/update")
    Observable<ResponseBody> arriveStoreTimeupdate(@Body Map<String, Object> options);


    //全城配查询物流轨迹
    @GET("/oms-api/frontapi/myorderlogistics/order/logistics/getLogisticInfo")
    Observable<ResponseBody> getLogisticInfo(@QueryMap Map<String, Object> options);

    //极速达、半日达物流轨迹详情
    @GET("/oms-api/frontapi/myorderlogistics/order/logistics/get")
    Observable<ResponseBody> orderlogistics(@QueryMap Map<String, Object> options);
}