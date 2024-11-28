package cn.walmart.app.detail.entity;

import android.os.Parcel;
import android.os.Parcelable;

public class ReviewsData implements Parcelable {

	private String mpName;
	private String userImg;
	private String followUpCommentList;
	private Integer canEdit;
	private String rateFlag;
	private String mainMpId;
	private String content;
	private String upNum;
	private String cityName;
	private String merchantId;
	private String rate;
	private String areaName;
	private Integer topflag;
	private CommentShine snsMerchantProductCommentShine;
	private String snsMpCommentReplyList;
	private Long id;
	private String shopId;
	private String up;
	private Integer isHideUserName;
	private String userUsername;
	private String orderCreateTime;
	private String mobile;
	private String userNickname;
	private String mainOrderCode;
	private Integer isAdd;
	private Long mpId;
	private Long userId;
	private Integer parentId;
	private String createTime;
	private String mpCode;
	private String countryName;
	private String provinceName;
	private String mpAttr;

	public String getMpName() {
		return mpName;
	}

	public void setMpName(String mpName) {
		this.mpName = mpName;
	}

	public String getUserImg() {
		return userImg;
	}

	public void setUserImg(String userImg) {
		this.userImg = userImg;
	}

	public String getFollowUpCommentList() {
		return followUpCommentList;
	}

	public void setFollowUpCommentList(String followUpCommentList) {
		this.followUpCommentList = followUpCommentList;
	}

	public Integer getCanEdit() {
		return canEdit;
	}

	public void setCanEdit(Integer canEdit) {
		this.canEdit = canEdit;
	}

	public String getRateFlag() {
		return rateFlag;
	}

	public void setRateFlag(String rateFlag) {
		this.rateFlag = rateFlag;
	}

	public String getMainMpId() {
		return mainMpId;
	}

	public void setMainMpId(String mainMpId) {
		this.mainMpId = mainMpId;
	}

	public String getContent() {
		return content;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getUpNum() {
		return upNum;
	}

	public void setUpNum(String upNum) {
		this.upNum = upNum;
	}

	public String getCityName() {
		return cityName;
	}

	public void setCityName(String cityName) {
		this.cityName = cityName;
	}

	public String getMerchantId() {
		return merchantId;
	}

	public void setMerchantId(String merchantId) {
		this.merchantId = merchantId;
	}

	public String getRate() {
		return rate;
	}

	public void setRate(String rate) {
		this.rate = rate;
	}

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public Integer getTopflag() {
		return topflag;
	}

	public void setTopflag(Integer topflag) {
		this.topflag = topflag;
	}

	public CommentShine getSnsMerchantProductCommentShine() {
		return snsMerchantProductCommentShine;
	}

	public void setSnsMerchantProductCommentShine(CommentShine snsMerchantProductCommentShine) {
		this.snsMerchantProductCommentShine = snsMerchantProductCommentShine;
	}

	public String getSnsMpCommentReplyList() {
		return snsMpCommentReplyList;
	}

	public void setSnsMpCommentReplyList(String snsMpCommentReplyList) {
		this.snsMpCommentReplyList = snsMpCommentReplyList;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getShopId() {
		return shopId;
	}

	public void setShopId(String shopId) {
		this.shopId = shopId;
	}

	public String getUp() {
		return up;
	}

	public void setUp(String up) {
		this.up = up;
	}

	public Integer getIsHideUserName() {
		return isHideUserName;
	}

	public void setIsHideUserName(Integer isHideUserName) {
		this.isHideUserName = isHideUserName;
	}

	public String getUserUsername() {
		return userUsername;
	}

	public void setUserUsername(String userUsername) {
		this.userUsername = userUsername;
	}

	public String getOrderCreateTime() {
		return orderCreateTime;
	}

	public void setOrderCreateTime(String orderCreateTime) {
		this.orderCreateTime = orderCreateTime;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getUserNickname() {
		return userNickname;
	}

	public void setUserNickname(String userNickname) {
		this.userNickname = userNickname;
	}

	public String getMainOrderCode() {
		return mainOrderCode;
	}

	public void setMainOrderCode(String mainOrderCode) {
		this.mainOrderCode = mainOrderCode;
	}

	public Integer getIsAdd() {
		return isAdd;
	}

	public void setIsAdd(Integer isAdd) {
		this.isAdd = isAdd;
	}

	public Long getMpId() {
		return mpId;
	}

	public void setMpId(Long mpId) {
		this.mpId = mpId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Integer getParentId() {
		return parentId;
	}

	public void setParentId(Integer parentId) {
		this.parentId = parentId;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getMpCode() {
		return mpCode;
	}

	public void setMpCode(String mpCode) {
		this.mpCode = mpCode;
	}

	public String getCountryName() {
		return countryName;
	}

	public void setCountryName(String countryName) {
		this.countryName = countryName;
	}

	public String getProvinceName() {
		return provinceName;
	}

	public void setProvinceName(String provinceName) {
		this.provinceName = provinceName;
	}

	public String getMpAttr() {
		return mpAttr;
	}

	public void setMpAttr(String mpAttr) {
		this.mpAttr = mpAttr;
	}


	@Override
	public int describeContents() {
		return 0;
	}

	@Override
	public void writeToParcel(Parcel dest, int flags) {
		dest.writeString(this.mpName);
		dest.writeString(this.userImg);
		dest.writeString(this.followUpCommentList);
		dest.writeValue(this.canEdit);
		dest.writeString(this.rateFlag);
		dest.writeString(this.mainMpId);
		dest.writeString(this.content);
		dest.writeString(this.upNum);
		dest.writeString(this.cityName);
		dest.writeString(this.merchantId);
		dest.writeString(this.rate);
		dest.writeString(this.areaName);
		dest.writeValue(this.topflag);
		dest.writeParcelable(this.snsMerchantProductCommentShine, flags);
		dest.writeString(this.snsMpCommentReplyList);
		dest.writeValue(this.id);
		dest.writeString(this.shopId);
		dest.writeString(this.up);
		dest.writeValue(this.isHideUserName);
		dest.writeString(this.userUsername);
		dest.writeString(this.orderCreateTime);
		dest.writeString(this.mobile);
		dest.writeString(this.userNickname);
		dest.writeString(this.mainOrderCode);
		dest.writeValue(this.isAdd);
		dest.writeValue(this.mpId);
		dest.writeValue(this.userId);
		dest.writeValue(this.parentId);
		dest.writeString(this.createTime);
		dest.writeString(this.mpCode);
		dest.writeString(this.countryName);
		dest.writeString(this.provinceName);
		dest.writeString(this.mpAttr);
	}

	public void readFromParcel(Parcel source) {
		this.mpName = source.readString();
		this.userImg = source.readString();
		this.followUpCommentList = source.readString();
		this.canEdit = (Integer) source.readValue(Integer.class.getClassLoader());
		this.rateFlag = source.readString();
		this.mainMpId = source.readString();
		this.content = source.readString();
		this.upNum = source.readString();
		this.cityName = source.readString();
		this.merchantId = source.readString();
		this.rate = source.readString();
		this.areaName = source.readString();
		this.topflag = (Integer) source.readValue(Integer.class.getClassLoader());
		this.snsMerchantProductCommentShine = source.readParcelable(CommentShine.class.getClassLoader());
		this.snsMpCommentReplyList = source.readString();
		this.id = (Long) source.readValue(Long.class.getClassLoader());
		this.shopId = source.readString();
		this.up = source.readString();
		this.isHideUserName = (Integer) source.readValue(Integer.class.getClassLoader());
		this.userUsername = source.readString();
		this.orderCreateTime = source.readString();
		this.mobile = source.readString();
		this.userNickname = source.readString();
		this.mainOrderCode = source.readString();
		this.isAdd = (Integer) source.readValue(Integer.class.getClassLoader());
		this.mpId = (Long) source.readValue(Long.class.getClassLoader());
		this.userId = (Long) source.readValue(Long.class.getClassLoader());
		this.parentId = (Integer) source.readValue(Integer.class.getClassLoader());
		this.createTime = source.readString();
		this.mpCode = source.readString();
		this.countryName = source.readString();
		this.provinceName = source.readString();
		this.mpAttr = source.readString();
	}

	public ReviewsData() {
	}

	protected ReviewsData(Parcel in) {
		this.mpName = in.readString();
		this.userImg = in.readString();
		this.followUpCommentList = in.readString();
		this.canEdit = (Integer) in.readValue(Integer.class.getClassLoader());
		this.rateFlag = in.readString();
		this.mainMpId = in.readString();
		this.content = in.readString();
		this.upNum = in.readString();
		this.cityName = in.readString();
		this.merchantId = in.readString();
		this.rate = in.readString();
		this.areaName = in.readString();
		this.topflag = (Integer) in.readValue(Integer.class.getClassLoader());
		this.snsMerchantProductCommentShine = in.readParcelable(CommentShine.class.getClassLoader());
		this.snsMpCommentReplyList = in.readString();
		this.id = (Long) in.readValue(Long.class.getClassLoader());
		this.shopId = in.readString();
		this.up = in.readString();
		this.isHideUserName = (Integer) in.readValue(Integer.class.getClassLoader());
		this.userUsername = in.readString();
		this.orderCreateTime = in.readString();
		this.mobile = in.readString();
		this.userNickname = in.readString();
		this.mainOrderCode = in.readString();
		this.isAdd = (Integer) in.readValue(Integer.class.getClassLoader());
		this.mpId = (Long) in.readValue(Long.class.getClassLoader());
		this.userId = (Long) in.readValue(Long.class.getClassLoader());
		this.parentId = (Integer) in.readValue(Integer.class.getClassLoader());
		this.createTime = in.readString();
		this.mpCode = in.readString();
		this.countryName = in.readString();
		this.provinceName = in.readString();
		this.mpAttr = in.readString();
	}

	public static final Parcelable.Creator<ReviewsData> CREATOR = new Parcelable.Creator<ReviewsData>() {
		@Override
		public ReviewsData createFromParcel(Parcel source) {
			return new ReviewsData(source);
		}

		@Override
		public ReviewsData[] newArray(int size) {
			return new ReviewsData[size];
		}
	};
}
