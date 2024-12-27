package cn.walmart.app.wemother.shop.shopdetails.bean;

/**
 * 类目
 */
public class RootCategoryWithNologinBean {

    /**
     * code : 0
     * message : null
     * data : {"id":2107010000016861,"categoryCode":"01001","fullIdPath":"2107010000016861","fullNamePath":"店铺类目","isHighlight":null,"isLeaves":2,"isVisible":null,"level":1,"listSort":0,"name":"店铺类目","parentId":0,"pictureUrl":null,"thirdCode":null,"type":null,"firstCategoryId":2107010000016861}
     * trace : 6482be898017688c
     * errorMessage : null
     */

    private String code;
    private Object message;
    private DataBean data;
    private String trace;
    private Object errorMessage;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Object getMessage() {
        return message;
    }

    public void setMessage(Object message) {
        this.message = message;
    }

    public DataBean getData() {
        return data;
    }

    public void setData(DataBean data) {
        this.data = data;
    }

    public String getTrace() {
        return trace;
    }

    public void setTrace(String trace) {
        this.trace = trace;
    }

    public Object getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(Object errorMessage) {
        this.errorMessage = errorMessage;
    }

    public static class DataBean {
        /**
         * id : 2107010000016861
         * categoryCode : 01001
         * fullIdPath : 2107010000016861
         * fullNamePath : 店铺类目
         * isHighlight : null
         * isLeaves : 2
         * isVisible : null
         * level : 1
         * listSort : 0
         * name : 店铺类目
         * parentId : 0
         * pictureUrl : null
         * thirdCode : null
         * type : null
         * firstCategoryId : 2107010000016861
         */

        private long id;
        private String categoryCode;
        private String fullIdPath;
        private String fullNamePath;
        private Object isHighlight;
        private int isLeaves;
        private Object isVisible;
        private int level;
        private int listSort;
        private String name;
        private int parentId;
        private Object pictureUrl;
        private Object thirdCode;
        private Object type;
        private long firstCategoryId;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getCategoryCode() {
            return categoryCode;
        }

        public void setCategoryCode(String categoryCode) {
            this.categoryCode = categoryCode;
        }

        public String getFullIdPath() {
            return fullIdPath;
        }

        public void setFullIdPath(String fullIdPath) {
            this.fullIdPath = fullIdPath;
        }

        public String getFullNamePath() {
            return fullNamePath;
        }

        public void setFullNamePath(String fullNamePath) {
            this.fullNamePath = fullNamePath;
        }

        public Object getIsHighlight() {
            return isHighlight;
        }

        public void setIsHighlight(Object isHighlight) {
            this.isHighlight = isHighlight;
        }

        public int getIsLeaves() {
            return isLeaves;
        }

        public void setIsLeaves(int isLeaves) {
            this.isLeaves = isLeaves;
        }

        public Object getIsVisible() {
            return isVisible;
        }

        public void setIsVisible(Object isVisible) {
            this.isVisible = isVisible;
        }

        public int getLevel() {
            return level;
        }

        public void setLevel(int level) {
            this.level = level;
        }

        public int getListSort() {
            return listSort;
        }

        public void setListSort(int listSort) {
            this.listSort = listSort;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getParentId() {
            return parentId;
        }

        public void setParentId(int parentId) {
            this.parentId = parentId;
        }

        public Object getPictureUrl() {
            return pictureUrl;
        }

        public void setPictureUrl(Object pictureUrl) {
            this.pictureUrl = pictureUrl;
        }

        public Object getThirdCode() {
            return thirdCode;
        }

        public void setThirdCode(Object thirdCode) {
            this.thirdCode = thirdCode;
        }

        public Object getType() {
            return type;
        }

        public void setType(Object type) {
            this.type = type;
        }

        public long getFirstCategoryId() {
            return firstCategoryId;
        }

        public void setFirstCategoryId(long firstCategoryId) {
            this.firstCategoryId = firstCategoryId;
        }
    }
}
