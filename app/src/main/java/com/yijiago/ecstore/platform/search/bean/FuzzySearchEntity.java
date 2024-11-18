package com.yijiago.ecstore.platform.search.bean;


import java.io.Serializable;

public class FuzzySearchEntity implements Serializable {
    public String keyword;
    public Integer count;
    public Object attachedInfo;
}
