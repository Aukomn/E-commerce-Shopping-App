package cn.walmart.app.wemmodel.buriedpoint;

public class Path {

    public String pageUrl; // 页面路径
    public String path; // 页面主路径
    public String pageName; // 页面名称
    public String pageId; // 页面ID
    public String referPageUrl; // 前向页面路径
    public String referPath; // 前向页面主路径
    public String referPageName; // 前向页面名称
    public String referPageId; // 前向页面ID

    public Path() {
    }

    public Path(String pageUrl, String path, String pageName, String pageId) {
        this.pageUrl = pageUrl;
        this.path = path;
        this.pageName = pageName;
        this.pageId = pageId;
    }

    public Path(String pageUrl, String path, String pageName, String pageId, String referPageUrl, String referPath, String referPageName, String referPageId) {
        this.pageUrl = pageUrl;
        this.path = path;
        this.pageName = pageName;
        this.pageId = pageId;
        this.referPageUrl = referPageUrl;
        this.referPath = referPath;
        this.referPageName = referPageName;
        this.referPageId = referPageId;
    }
}
