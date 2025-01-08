package cn.walmart.app.wemmodel.buriedpoint;

import java.util.List;

public class ParamExt {
    private String componentId;
    private String componentName;
    private int componentIndex;
    private String componentTitle;
    private String elementName;
    private int elementIndex;
    private String targetPath;
    private String targetPageId;
    private List<ActivityInfo> activityInfo;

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

    public void setElementName(String elementName) {
        this.elementName = elementName;
    }

    public void setElementIndex(int elementIndex) {
        this.elementIndex = elementIndex;
    }

    public void setTargetPath(String targetPath) {
        this.targetPath = targetPath;
    }

    public void setTargetPageId(String targetPageId) {
        this.targetPageId = targetPageId;
    }

    public void setActivityInfo(List<ActivityInfo> activityInfo) {
        this.activityInfo = activityInfo;
    }
}
