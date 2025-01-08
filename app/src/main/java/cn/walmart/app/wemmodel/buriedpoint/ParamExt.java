package cn.walmart.app.wemmodel.buriedpoint;

import java.util.List;

public class ParamExt {
    private String component_id;
    private String component_name;
    private int component_index;
    private String component_title;
    private String element_name;
    private int element_index;
    private String target_path;
    private String target_page_id;
    private List<ActivityInfo> activity_info;

    public void setComponent_id(String component_id) {
        this.component_id = component_id;
    }

    public void setComponent_name(String component_name) {
        this.component_name = component_name;
    }

    public void setComponent_index(int component_index) {
        this.component_index = component_index;
    }

    public void setComponent_title(String component_title) {
        this.component_title = component_title;
    }

    public void setElement_name(String element_name) {
        this.element_name = element_name;
    }

    public void setElement_index(int element_index) {
        this.element_index = element_index;
    }

    public void setTarget_path(String target_path) {
        this.target_path = target_path;
    }

    public void setTarget_page_id(String target_page_id) {
        this.target_page_id = target_page_id;
    }

    public void setActivity_info(List<ActivityInfo> activity_info) {
        this.activity_info = activity_info;
    }
}
