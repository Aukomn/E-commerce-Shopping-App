
package cn.walmart.app.platform.home.bean;
import java.util.List;

/**
 * 首页橱窗样式集合
 */
public class MagicCubesBean {
    private String size;
    private List<MagicCubeDataBean> dataList;

    public String getSize() { return size; }
    public void setSize(String value) { this.size = value; }

    public List<MagicCubeDataBean> getDataList() { return dataList; }
    public void setDataList(List<MagicCubeDataBean> value) { this.dataList = value; }
}
