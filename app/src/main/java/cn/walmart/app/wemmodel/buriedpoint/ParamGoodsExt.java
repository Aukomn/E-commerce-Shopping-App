package cn.walmart.app.wemmodel.buriedpoint;



public class ParamGoodsExt {
    private String componentId;
    private String componentName;
    private int componentIndex;
    private String componentTitle;
    private String tab1;
    private int tab1Index;
    private String upc;
    private String upcName;
    private String upcIndex;
    private int upcType;
    private String upcBiztype;
    private String spuId;
    private String spuName;
    private RecommendService recommendService;
    private double originalPrice;
    private double currentPrice;

    public void setComponentId(String componentId) {
        this.componentId = componentId;
    }

    public void setComponentName(String componentName) {
        this.componentName = componentName;
    }

    public void setComponentIndex(int componentIndex) {
        this.componentIndex = componentIndex;
    }

    public void setComponentTitle(String componentTitle) {
        this.componentTitle = componentTitle;
    }

    public void setTab1(String tab1) {
        this.tab1 = tab1;
    }

    public void setTab1Index(int tab1Index) {
        this.tab1Index = tab1Index;
    }

    public void setUpc(String upc) {
        this.upc = upc;
    }

    public void setUpcName(String upcName) {
        this.upcName = upcName;
    }

    public void setUpcIndex(String upcIndex) {
        this.upcIndex = upcIndex;
    }

    public void setUpcType(int upcType) {
        this.upcType = upcType;
    }

    public void setUpcBiztype(String upcBiztype) {
        this.upcBiztype = upcBiztype;
    }

    public void setSpuId(String spuId) {
        this.spuId = spuId;
    }

    public void setSpuName(String spuName) {
        this.spuName = spuName;
    }

    public void setRecommendService(RecommendService recommendService) {
        this.recommendService = recommendService;
    }

    public void setOriginalPrice(double originalPrice) {
        this.originalPrice = originalPrice;
    }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }
}
