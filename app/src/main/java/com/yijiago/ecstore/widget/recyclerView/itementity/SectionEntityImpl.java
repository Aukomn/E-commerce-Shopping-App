package com.yijiago.ecstore.widget.recyclerView.itementity;

import com.chad.library.adapter.base.entity.SectionEntity;

public class SectionEntityImpl<T> extends SectionEntity<T> {
    public SectionEntityImpl(boolean isHeader, String header) {
        super(isHeader, header);
    }

    public SectionEntityImpl(boolean isHeader, String header,T entity){
        super(isHeader,header);
        t = entity;
    }

    public SectionEntityImpl(T t) {
        super(t);
    }
}
