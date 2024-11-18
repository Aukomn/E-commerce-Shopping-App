package com.yijiago.ecstore.platform.search.bean;

import java.util.List;

public class AttributeData {
        private long id;
        private String name;
        private List<AttributeBean> attributeValues;
        private String count;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public List<AttributeBean> getAttributeValues() {
            return attributeValues;
        }

        public void setAttributeValues(List<AttributeBean> attributeValues) {
            this.attributeValues = attributeValues;
        }

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getCount() {
            return count;
        }

        public void setCount(String count) {
            this.count = count;
        }
    }