package cn.walmart.app.wemhome.bean;

import java.util.List;

import cn.walmart.app.platform.home.bean.BackgroundBean;
import cn.walmart.app.platform.home.bean.BtnShowBean;
import cn.walmart.app.platform.home.bean.CubeBean;
import cn.walmart.app.platform.home.bean.DefaultColorBean;
import cn.walmart.app.platform.home.bean.GrouponDeliveryLabelBgColor;
import cn.walmart.app.platform.home.bean.GrouponFoolJumpBean;
import cn.walmart.app.platform.home.bean.GrouponSelfPickLabelBgColor;
import cn.walmart.app.platform.home.bean.GrouponServiceLabelBgColor;
import cn.walmart.app.platform.home.bean.ImagesBean;
import cn.walmart.app.platform.home.bean.ImmediatelyColorBean;
import cn.walmart.app.platform.home.bean.LeftIcon;
import cn.walmart.app.platform.home.bean.MagicCubesBean;
import cn.walmart.app.platform.home.bean.NavigationBean;
import cn.walmart.app.platform.home.bean.PictureListBean;
import cn.walmart.app.platform.home.bean.SeckillDownTimeColorBean;
import cn.walmart.app.platform.home.bean.SeckillFoolJumpBean;
import cn.walmart.app.platform.home.bean.SlideShowBean;
import cn.walmart.app.platform.home.bean.SubActiveColorBean;
import cn.walmart.app.platform.home.bean.SubDefaultColorBean;
import cn.walmart.app.platform.home.bean.TabsBean;
import cn.walmart.app.platform.home.bean.VideoInfoBean;
import cn.walmart.app.wemwidget.LinkBean;

/**
 * templateVariable 为模板数据(不同模板结构不相同)
 */
public class TemplateVariableBean {

    private String scanIcon;
    private String downIcon;
    private String newsIcon;

    private String shareImgUrl;
    private String kfImgUrl;
    private BtnShowBean btnShow;
    private String searchIcon;
    private String searchTxt;
    private int textStyle;
    private int goodsBorderRadius;
    private int imgBorderRadius;
    private int textSize;
    private String buyButtonColor;
    private List<String> use;
    private List<PictureListBean> pictureList;
    private List<NavigationBean> navigation;
    private CubeBean cdata;
    private List<HeatMapDataBean> data;
    private List<ImagesBean> images;
    private List<SlideShowBean> items;
    private List<TabsBean> tabs;
    private BackgroundBean background;
    private VideoInfoBean videoInfo;
    private GrouponDeliveryLabelBgColor grouponDeliveryLabelBgColor;
    private GrouponSelfPickLabelBgColor grouponSelfPickLabelBgColor;
    private GrouponServiceLabelBgColor grouponServiceLabelBgColor;
    private int style;
    private int radiusStyle;
    private float radius;
    private String customName;
    private int manner;
    private String positionIcon;
    private String backgroundImg;
    private String bgColor;
    private String imgUrl;
    private String content;
    private String color;
    private String titleBgColor;
    private String titleName;
    private int layout;
    private String src;

    private String shopFloorTitle;
    private String shopFloorIcon;
    private String shopFloorTitleColor;
    private String shopFloorBgColor;
    private String fontColor;
    private String titlePosition;
    private int titleType;
    private String leftUrl;
    private String rightUrl;
    private int fontSize;
    private int imgWidth;
    private String subtitle;
    private int dataChange;
    private String title;
    //private CouponTitleColorBean titleColor;
    private ImmediatelyColorBean immediatelyColor;
    //private CouponColorBean couponColor;
    private String couponColor;
    private String linkTitle;
    private LinkBean link;
    private String icon;
    private int displayType;
    private String grouponFoolIconUrl;
    private String desc;
    private List<Long> countDownUse;
    private String componentBgColor;
    private int displayNum;
    private int shopDisplayNum;
    private String tabStyle;
    private String seckillFoolIconUrl;
    private String seckillFoolTitleName;
    private String seckillFoolTitleColor;
    private String seckillPlayColor;
    private String seckillFoolBgUrl;
    private SeckillFoolJumpBean seckillFoolJump;
    private SeckillDownTimeColorBean seckillDownTimeColor;
    private boolean displayNav;
    private boolean displayBuyBtn;
    private boolean displayEvaluate;
    private int height;
    private int selected;
    private int selectedStyle;
    private int margin;
    private int goodsNumber;
    private SubActiveColorBean subActiveColor;
    private SubDefaultColorBean subDefaultColor;
    //private ActiveColorBean activeColor;
    private DefaultColorBean defaultColor;
    private String sizeColor;
    private int tabMode;
    private int tabInteractive;
    private String descColor;
    private String symboColor;
    private String stylebgColor;
    private String tipColor;
    private String styleColor;
    private boolean shopPicture;
    private String grouponFoolTitleName;
    private GrouponFoolJumpBean grouponFoolJump;
    private String grouponFoolBgUrl;
    private String grouponFoolTitleColor;
    private boolean showTitle;
    private int defaultTab;
    private boolean shopScore;
    private String channelTitleImgUrl;
    private List<String> list;
    private String rightIcon;
    private List<LeftIcon> leftIcon;
    private String backgroundColor;
    private int row;
    private int rowNum;
    private int rowDisplayNum;
    private int column;
    private boolean showAtom;
    private boolean showPageHeader;
    private String bgImg;
    private String pageMargin;
    private String marginBottom;
    private String marginTop;
    private int bgStyle;// 背景样式 1是背景色 2是背景图

    private int rowCouponNum;  // 每行券个数

    public String getBuyButtonColor() {
        return buyButtonColor;
    }

    public void setBuyButtonColor(String buyButtonColor) {
        this.buyButtonColor = buyButtonColor;
    }

    public int getTextStyle() {
        return textStyle;
    }

    public void setTextStyle(int textStyle) {
        this.textStyle = textStyle;
    }

    public int getGoodsBorderRadius() {
        return goodsBorderRadius;
    }

    public void setGoodsBorderRadius(int goodsBorderRadius) {
        this.goodsBorderRadius = goodsBorderRadius;
    }

    public int getImgBorderRadius() {
        return imgBorderRadius;
    }

    public void setImgBorderRadius(int imgBorderRadius) {
        this.imgBorderRadius = imgBorderRadius;
    }

    public int getTextSize() {
        return textSize;
    }

    public void setTextSize(int textSize) {
        this.textSize = textSize;
    }

    public int getRowNum() {
        return rowNum;
    }

    public void setRowNum(int rowNum) {
        this.rowNum = rowNum;
    }

    public int getRowDisplayNum() {
        return rowDisplayNum;
    }

    public void setRowDisplayNum(int rowDisplayNum) {
        this.rowDisplayNum = rowDisplayNum;
    }

    /**
     * 展示/隐藏商品角标;
     * (仅控制: 右上角、左上角
     * 位置标签)
     * 商品角标
     * 否
     * 开关
     * #默认隐藏
     * #后台演示页面显示固定参考效果，前台根据已添
     * 加商品的商品角标展示准确数值
     */
    private boolean showCorner;
    /**
     * 展示/隐藏营销标签(控制:满促、优惠券标签)
     * 新人价标签当用户是新人时默认展示，不通过本选
     * 项控制;
     * 营销标签
     * 否
     * 开关
     * #默认隐藏
     * #后台演示页面显示固定参考效果，前台根据已添
     * 加商品的商品标签展示准确数值
     */
    private boolean showHermesLabel;
    private boolean showLinePrice;
    private boolean showLink;//是否显示跳转链接
    private String linkColor;//链接颜色

    public String getLinkColor() {
        return linkColor;
    }

    public void setLinkColor(String linkColor) {
        this.linkColor = linkColor;
    }

    public boolean isShowLink() {
        return showLink;
    }

    public void setShowLink(boolean showLink) {
        this.showLink = showLink;
    }

    private List<MagicCubesBean> magicCubes;

    public String getTitleText() {
        return titleText;
    }

    public void setTitleText(String titleText) {
        this.titleText = titleText;
    }

    private String titleText;
    private String titleColor;

    public String getTitleColor() {
        return titleColor;
    }

    public void setTitleColor(String titleColor) {
        this.titleColor = titleColor;
    }

    private String titleImg;

    public String getTitleImg() {
        return titleImg;
    }

    public void setTitleImg(String titleImg) {
        this.titleImg = titleImg;
    }

    private int titleStyle;

    public int getTitleStyle() {
        return titleStyle;
    }

    public void setTitleStyle(int titleStyle) {
        this.titleStyle = titleStyle;
    }

    public List<MagicCubesBean> getMagicCubes() {
        return magicCubes;
    }

    public void setMagicCubes(List<MagicCubesBean> magicCubes) {
        this.magicCubes = magicCubes;
    }

    public int getBgStyle() {
        return bgStyle;
    }

    public void setBgStyle(int bgStyle) {
        this.bgStyle = bgStyle;
    }

    public boolean isShowPageHeader() {
        return showPageHeader;
    }

    public void setShowPageHeader(boolean showPageHeader) {
        this.showPageHeader = showPageHeader;
    }

    public String getBgImg() {
        return bgImg;
    }

    public void setBgImg(String bgImg) {
        this.bgImg = bgImg;
    }

    public String getPageMargin() {
        return pageMargin;
    }

    public void setPageMargin(String pageMargin) {
        this.pageMargin = pageMargin;
    }

    public String getMarginBottom() {
        return marginBottom;
    }

    public void setMarginBottom(String marginBottom) {
        this.marginBottom = marginBottom;
    }

    public String getMarginTop() {
        return marginTop;
    }

    public void setMarginTop(String marginTop) {
        this.marginTop = marginTop;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getColumn() {
        return column;
    }

    public void setColumn(int column) {
        this.column = column;
    }

    public boolean isShowAtom() {
        return showAtom;
    }

    public void setShowAtom(boolean showAtom) {
        this.showAtom = showAtom;
    }

    public void setRightIcon(String  rightIcon) {
        this.rightIcon = rightIcon;
    }
    public String  getRightIcon() {
        return rightIcon;
    }

    public void setBackgroundColor(String backgroundColor) {
        this.backgroundColor = backgroundColor;
    }
    public String getBackgroundColor() {
        return backgroundColor;
    }

    /*public void setRightIcon(List<RightIcon> rightIcon) {
        this.rightIcon = rightIcon;
    }
    public List<RightIcon> getRightIcon() {
        return rightIcon;
    }

    public void setLeftIcon(List<LeftIcon> leftIcon) {
        this.leftIcon = leftIcon;
    }
    public List<LeftIcon> getLeftIcon() {
        return leftIcon;
    }*/

    public void setList(List<String> list) {
        this.list = list;
    }
    public List<String> getList() {
        return list;
    }

    public void setChannelTitleImgUrl(String channelTitleImgUrl) {
        this.channelTitleImgUrl = channelTitleImgUrl;
    }
    public String getChannelTitleImgUrl() {
        return channelTitleImgUrl;
    }

    public void setShopScore(boolean shopScore) {
        this.shopScore = shopScore;
    }
    public boolean getShopScore() {
        return shopScore;
    }

    public void setDefaultTab(int defaultTab) {
        this.defaultTab = defaultTab;
    }
    public int getDefaultTab() {
        return defaultTab;
    }

    public void setShowTitle(boolean showTitle) {
        this.showTitle = showTitle;
    }
    public boolean getShowTitle() {
        return showTitle;
    }

    public void setGrouponFoolTitleColor(String grouponFoolTitleColor) {
        this.grouponFoolTitleColor = grouponFoolTitleColor;
    }
    public String getGrouponFoolTitleColor() {
        return grouponFoolTitleColor;
    }

    public void setGrouponFoolBgUrl(String grouponFoolBgUrl) {
        this.grouponFoolBgUrl = grouponFoolBgUrl;
    }
    public String getGrouponFoolBgUrl() {
        return grouponFoolBgUrl;
    }

    public void setGrouponFoolJump(GrouponFoolJumpBean grouponFoolJump) {
        this.grouponFoolJump = grouponFoolJump;
    }
    public GrouponFoolJumpBean getGrouponFoolJump() {
        return grouponFoolJump;
    }

    public void setGrouponFoolTitleName(String grouponFoolTitleName) {
        this.grouponFoolTitleName = grouponFoolTitleName;
    }
    public String getGrouponFoolTitleName() {
        return grouponFoolTitleName;
    }

    public void setShopPicture(boolean shopPicture) {
        this.shopPicture = shopPicture;
    }
    public boolean getShopPicture() {
        return shopPicture;
    }

    public void setStyleColor(String styleColor) {
        this.styleColor = styleColor;
    }
    public String getStyleColor() {
        return styleColor;
    }

    public void setTipColor(String tipColor) {
        this.tipColor = tipColor;
    }
    public String getTipColor() {
        return tipColor;
    }

    public void setStylebgColor(String stylebgColor) {
        this.stylebgColor = stylebgColor;
    }
    public String getStylebgColor() {
        return stylebgColor;
    }

    public void setSymboColor(String symboColor) {
        this.symboColor = symboColor;
    }
    public String getSymboColor() {
        return symboColor;
    }

    public void setDescColor(String descColor) {
        this.descColor = descColor;
    }
    public String getDescColor() {
        return descColor;
    }

    public void setTabMode(int tabMode) {
        this.tabMode = tabMode;
    }
    public int getTabMode() {
        return tabMode;
    }

    public void setTabInteractive(int tabInteractive) {
        this.tabInteractive = tabInteractive;
    }
    public int getTabInteractive() {
        return tabInteractive;
    }

    public void setSizeColor(String sizeColor) {
        this.sizeColor = sizeColor;
    }
    public String getSizeColor() {
        return sizeColor;
    }

    public void setSubActiveColor(SubActiveColorBean subActiveColor) {
        this.subActiveColor = subActiveColor;
    }
    public SubActiveColorBean getSubActiveColor() {
        return subActiveColor;
    }

    public void setSubDefaultColor(SubDefaultColorBean subDefaultColor) {
        this.subDefaultColor = subDefaultColor;
    }
    public SubDefaultColorBean getSubDefaultColor() {
        return subDefaultColor;
    }

    /*public void setActiveColor(ActiveColorBean activeColor) {
        this.activeColor = activeColor;
    }
    public ActiveColorBean getActiveColor() {
        return activeColor;
    }*/

    public void setDefaultColor(DefaultColorBean defaultColor) {
        this.defaultColor = defaultColor;
    }
    public DefaultColorBean getDefaultColor() {
        return defaultColor;
    }

    public void setGoodsNumber(int goodsNumber) {
        this.goodsNumber = goodsNumber;
    }
    public int getGoodsNumber() {
        return goodsNumber;
    }

    public void setMargin(int margin) {
        this.margin = margin;
    }
    public int getMargin() {
        return margin;
    }

    public void setSelectedStyle(int selectedStyle) {
        this.selectedStyle = selectedStyle;
    }
    public int getSelectedStyle() {
        return selectedStyle;
    }

    public void setSelected(int selected) {
        this.selected = selected;
    }
    public int getSelected() {
        return selected;
    }

    public void setHeight(int height) {
        this.height = height;
    }
    public int getHeight() {
        return height;
    }

    public void setDisplayNav(boolean displayNav) {
        this.displayNav = displayNav;
    }
    public boolean getDisplayNav() {
        return displayNav;
    }

    public void setDisplayBuyBtn(boolean displayBuyBtn) {
        this.displayBuyBtn = displayBuyBtn;
    }
    public boolean getDisplayBuyBtn() {
        return displayBuyBtn;
    }

    public void setDisplayEvaluate(boolean displayEvaluate) {
        this.displayEvaluate = displayEvaluate;
    }
    public boolean getDisplayEvaluate() {
        return displayEvaluate;
    }

    public void setSeckillFoolBgUrl(String seckillFoolBgUrl) {
        this.seckillFoolBgUrl = seckillFoolBgUrl;
    }
    public String getSeckillFoolBgUrl() {
        return seckillFoolBgUrl;
    }

    public void setSeckillFoolJump(SeckillFoolJumpBean seckillFoolJump) {
        this.seckillFoolJump = seckillFoolJump;
    }
    public SeckillFoolJumpBean getSeckillFoolJump() {
        return seckillFoolJump;
    }

    public void setSeckillDownTimeColor(SeckillDownTimeColorBean seckillDownTimeColor) {
        this.seckillDownTimeColor = seckillDownTimeColor;
    }
    public SeckillDownTimeColorBean getSeckillDownTimeColor() {
        return seckillDownTimeColor;
    }

    public void setSeckillFoolTitleName(String seckillFoolTitleName) {
        this.seckillFoolTitleName = seckillFoolTitleName;
    }
    public String getSeckillFoolTitleName() {
        return seckillFoolTitleName;
    }

    public void setSeckillFoolTitleColor(String seckillFoolTitleColor) {
        this.seckillFoolTitleColor = seckillFoolTitleColor;
    }
    public String getSeckillFoolTitleColor() {
        return seckillFoolTitleColor;
    }

    public void setSeckillPlayColor(String seckillPlayColor) {
        this.seckillPlayColor = seckillPlayColor;
    }
    public String getSeckillPlayColor() {
        return seckillPlayColor;
    }

    public void setSeckillFoolIconUrl(String seckillFoolIconUrl) {
        this.seckillFoolIconUrl = seckillFoolIconUrl;
    }
    public String getSeckillFoolIconUrl() {
        return seckillFoolIconUrl;
    }

    public void setTabStyle(String tabStyle) {
        this.tabStyle = tabStyle;
    }
    public String getTabStyle() {
        return tabStyle;
    }

    public void setDisplayNum(int displayNum) {
        this.displayNum = displayNum;
    }
    public int getDisplayNum() {
        return displayNum;
    }

    public void setShopDisplayNum(int shopDisplayNum) {
        this.shopDisplayNum = shopDisplayNum;
    }
    public int getShopDisplayNum() {
        return shopDisplayNum;
    }

    public void setComponentBgColor(String componentBgColor) {
        this.componentBgColor = componentBgColor;
    }
    public String getComponentBgColor() {
        return componentBgColor;
    }

    public void setCountDownUse(List<Long> countDownUse) {
        this.countDownUse = countDownUse;
    }
    public List<Long> getCountDownUse() {
        return countDownUse;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
    public String getDesc() {
        return desc;
    }

    public void setGrouponFoolIconUrl(String grouponFoolIconUrl) {
        this.grouponFoolIconUrl = grouponFoolIconUrl;
    }
    public String getGrouponFoolIconUrl() {
        return grouponFoolIconUrl;
    }

    public void setDisplayType(int displayType) {
        this.displayType = displayType;
    }
    public int getDisplayType() {
        return displayType;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
    public String getIcon() {
        return icon;
    }

    /*public void setTitleColor(CouponTitleColorBean titleColor) {
        this.titleColor = titleColor;
    }
    public CouponTitleColorBean getTitleColor() {
        return titleColor;
    }*/

    public void setImmediatelyColor(ImmediatelyColorBean immediatelyColor) {
        this.immediatelyColor = immediatelyColor;
    }
    public ImmediatelyColorBean getImmediatelyColor() {
        return immediatelyColor;
    }

    public String getCouponColor() {
        return couponColor;
    }

    public void setCouponColor(String couponColor) {
        this.couponColor = couponColor;
    }

    public void setLinkTitle(String linkTitle) {
        this.linkTitle = linkTitle;
    }
    public String getLinkTitle() {
        return linkTitle;
    }

    public void setLink(LinkBean link) {
        this.link = link;
    }
    public LinkBean getLink() {
        return link;
    }

    public void setTitle(String title) {
        this.title = title;
    }
    public String getTitle() {
        return title;
    }

    public void setShopFloorIcon(String shopFloorIcon) {
        this.shopFloorIcon = shopFloorIcon;
    }
    public String getShopFloorIcon() {
        return shopFloorIcon;
    }

    public void setDataChange(int dataChange) {
        this.dataChange = dataChange;
    }
    public int getDataChange() {
        return dataChange;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }
    public String getSubtitle() {
        return subtitle;
    }

    public void setImgWidth(int imgWidth) {
        this.imgWidth = imgWidth;
    }
    public int getImgWidth() {
        return imgWidth;
    }

    public void setFontSize(int fontSize) {
        this.fontSize = fontSize;
    }
    public int getFontSize() {
        return fontSize;
    }

    public void setRightUrl(String rightUrl) {
        this.rightUrl = rightUrl;
    }
    public String getRightUrl() {
        return rightUrl;
    }

    public void setLeftUrl(String leftUrl) {
        this.leftUrl = leftUrl;
    }
    public String getLeftUrl() {
        return leftUrl;
    }

    public void setTitlePosition(String titlePosition) {
        this.titlePosition = titlePosition;
    }
    public String getTitlePosition() {
        return titlePosition;
    }

    public void setTitleType(int titleType) {
        this.titleType = titleType;
    }
    public int getTitleType() {
        return titleType;
    }

    public void setFontColor(String fontColor) {
        this.fontColor = fontColor;
    }
    public String getFontColor() {
        return fontColor;
    }

    public void setShopFloorTitle(String shopFloorTitle) {
        this.shopFloorTitle = shopFloorTitle;
    }
    public String getShopFloorTitle() {
        return shopFloorTitle;
    }

    public void setShopFloorTitleColor(String shopFloorTitleColor) {
        this.shopFloorTitleColor = shopFloorTitleColor;
    }
    public String getShopFloorTitleColor() {
        return shopFloorTitleColor;
    }

    public void setShopFloorBgColor(String shopFloorBgColor) {
        this.shopFloorBgColor = shopFloorBgColor;
    }
    public String getShopFloorBgColor() {
        return shopFloorBgColor;
    }

    public void setSrc(String src) {
        this.src = src;
    }
    public String getSrc() {
        return src;
    }

    public void setLayout(int layout) {
        this.layout = layout;
    }
    public int getLayout() {
        return layout;
    }

    public void setTitleName(String titleName) {
        this.titleName = titleName;
    }
    public String getTitleName() {
        return titleName;
    }

    public void setTitleBgColor(String titleBgColor) {
        this.titleBgColor = titleBgColor;
    }
    public String getTitleBgColor() {
        return titleBgColor;
    }

    public void setColor(String color) {
        this.color = color;
    }
    public String getColor() {
        return color;
    }

    public void setContent(String content) {
        this.content = content;
    }
    public String getContent() {
        return content;
    }

    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }
    public String getImgUrl() {
        return imgUrl;
    }

    public void setBgColor(String bgColor) {
        this.bgColor = bgColor;
    }
    public String getBgColor() {
        return bgColor;
    }

    public void setBackgroundImg(String backgroundImg) {
        this.backgroundImg = backgroundImg;
    }
    public String getBackgroundImg() {
        return backgroundImg;
    }


    public void setScanIcon(String scanIcon) {
        this.scanIcon = scanIcon;
    }
    public String getScanIcon() {
        return scanIcon;
    }

    public void setDownIcon(String downIcon) {
        this.downIcon = downIcon;
    }
    public String getDownIcon() {
        return downIcon;
    }

    public void setNewsIcon(String newsIcon) {
        this.newsIcon = newsIcon;
    }
    public String getNewsIcon() {
        return newsIcon;
    }

    public void setShareImgUrl(String shareImgUrl) {
        this.shareImgUrl = shareImgUrl;
    }
    public String getShareImgUrl() {
        return shareImgUrl;
    }

    public void setKfImgUrl(String kfImgUrl) {
        this.kfImgUrl = kfImgUrl;
    }
    public String getKfImgUrl() {
        return kfImgUrl;
    }

    public void setBtnShow(BtnShowBean btnShow) {
        this.btnShow = btnShow;
    }
    public BtnShowBean getBtnShow() {
        return btnShow;
    }

    public void setSearchIcon(String searchIcon) {
        this.searchIcon = searchIcon;
    }
    public String getSearchIcon() {
        return searchIcon;
    }

    public void setSearchTxt(String searchTxt) {
        this.searchTxt = searchTxt;
    }
    public String getSearchTxt() {
        return searchTxt;
    }

    public void setUse(List<String> use) {
        this.use = use;
    }
    public List<String> getUse() {
        return use;
    }

    public void setPictureList(List<PictureListBean> pictureList) {
        this.pictureList = pictureList;
    }
    public List<PictureListBean> getPictureList() {
        return pictureList;
    }

    public void setNavigation(List<NavigationBean> navigation) {
        this.navigation = navigation;
    }
    public List<NavigationBean> getNavigation() {
        return navigation;
    }

    public void setCdata(CubeBean cdata) {
        this.cdata = cdata;
    }
    public CubeBean getCdata() {
        return cdata;
    }

    public void setData(List<HeatMapDataBean> data) {
        this.data = data;
    }
    public List<HeatMapDataBean> getData() {
        return data;
    }

    public void setImages(List<ImagesBean> images) {
        this.images = images;
    }
    public List<ImagesBean> getImages() {
        return images;
    }

    public void setItems(List<SlideShowBean> items) {
        this.items = items;
    }
    public List<SlideShowBean> getItems() {
        return items;
    }

    public void setTabs(List<TabsBean> tabs) {
        this.tabs = tabs;
    }
    public List<TabsBean> getTabs() {
        return tabs;
    }

    public void setBackground(BackgroundBean background) {
        this.background = background;
    }
    public BackgroundBean getBackground() {
        return background;
    }

    public void setGrouponDeliveryLabelBgColor(GrouponDeliveryLabelBgColor grouponDeliveryLabelBgColor) {
        this.grouponDeliveryLabelBgColor = grouponDeliveryLabelBgColor;
    }
    public GrouponDeliveryLabelBgColor getGrouponDeliveryLabelBgColor() {
        return grouponDeliveryLabelBgColor;
    }

    public void setGrouponSelfPickLabelBgColor(GrouponSelfPickLabelBgColor grouponSelfPickLabelBgColor) {
        this.grouponSelfPickLabelBgColor = grouponSelfPickLabelBgColor;
    }
    public GrouponSelfPickLabelBgColor getGrouponSelfPickLabelBgColor() {
        return grouponSelfPickLabelBgColor;
    }

    public void setGrouponServiceLabelBgColor(GrouponServiceLabelBgColor grouponServiceLabelBgColor) {
        this.grouponServiceLabelBgColor = grouponServiceLabelBgColor;
    }
    public GrouponServiceLabelBgColor getGrouponServiceLabelBgColor() {
        return grouponServiceLabelBgColor;
    }

    public void setVideoInfo(VideoInfoBean videoInfo) {
        this.videoInfo = videoInfo;
    }
    public VideoInfoBean getVideoInfo() {
        return videoInfo;
    }

    public void setStyle(int style) {
        this.style = style;
    }
    public int getStyle() {
        return style;
    }

    public int getRadiusStyle() {
        return radiusStyle;
    }

    public void setRadiusStyle(int radiusStyle) {
        this.radiusStyle = radiusStyle;
    }

    public float getRadius() {
        return radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }

    public void setCustomName(String customName) {
        this.customName = customName;
    }
    public String getCustomName() {
        return customName;
    }

    public void setManner(int manner) {
        this.manner = manner;
    }
    public int getManner() {
        return manner;
    }

    public void setPositionIcon(String positionIcon) {
        this.positionIcon = positionIcon;
    }
    public String getPositionIcon() {
        return positionIcon;
    }

    public int getRowCouponNum() {
        return rowCouponNum;
    }

    public void setRowCouponNum(int rowCouponNum) {
        this.rowCouponNum = rowCouponNum;
    }

    public boolean isShowCorner() {
        return showCorner;
    }

    public void setShowCorner(boolean showCorner) {
        this.showCorner = showCorner;
    }

    public boolean isShowHermesLabel() {
        return showHermesLabel;
    }

    public void setShowHermesLabel(boolean showHermesLabel) {
        this.showHermesLabel = showHermesLabel;
    }

    public boolean isShowLinePrice() {
        return showLinePrice;
    }

    public void setShowLinePrice(boolean showLinePrice) {
        this.showLinePrice = showLinePrice;
    }
}
