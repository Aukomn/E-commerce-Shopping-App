package cn.walmart.app.detail.entity;

public class EvaluateTag {

    private Long key;
    private Long evaluateTagId;
    private String evaluateTagName;
    private Integer count;

    public Long getKey() {
        return key;
    }

    public void setKey(Long key) {
        this.key = key;
    }

    public Long getEvaluateTagId() {
        return evaluateTagId;
    }

    public void setEvaluateTagId(Long evaluateTagId) {
        this.evaluateTagId = evaluateTagId;
    }

    public String getEvaluateTagName() {
        return evaluateTagName;
    }

    public void setEvaluateTagName(String evaluateTagName) {
        this.evaluateTagName = evaluateTagName;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
