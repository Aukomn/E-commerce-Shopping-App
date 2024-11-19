package cn.walmart.app.platform.goods.bean;

public class SelectionInfo {

    private String selectionCode;

    public SelectionInfo(){

    }

    public SelectionInfo(String selectionCode){
        this.selectionCode = selectionCode;
    }

    public String getSelectionCode() {
        return selectionCode;
    }

    public void setSelectionCode(String selectionCode) {
        this.selectionCode = selectionCode;
    }


}
