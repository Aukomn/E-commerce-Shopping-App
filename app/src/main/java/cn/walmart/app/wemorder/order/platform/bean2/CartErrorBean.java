package cn.walmart.app.wemorder.order.platform.bean2;

import java.io.Serializable;
import java.util.List;

public class CartErrorBean implements Serializable {

    /**
     * canSubmit : 0
     * group : 极速达
     * summaryItem : 1
     * groupList : [{"availableGrossWeight":0,"availableOrderAmount":0,"group":"极速达","itemIdSet":[],"itemList":[{"num":0,"mpCode":null,"mpName":null,"picUrl":null,"productGrossWeight":0,"salePrice":0,"finalPrice":0,"finalAmount":0,"totalAmount":0,"storeMpId":null,"itemId":null}],"overAmount":0,"overGrossWeight":0,"overOrderAmount":0,"overWeight":0,"passed":0,"storeMpIdSet":[],"subGrossWeight":0,"subNum":0,"subOrderAmount":0,"subOriginalAmount":0,"warehouseId":0,"warehouseName":null,"weight":1}]
     * itemIdSet : []
     * overAmount : 0
     * overWeight : 0
     * passed : 0
     * storeMpIdSet : []
     * subFreight : 0
     * subOrderAmount : 0
     * subOriginalAmount : 0
     * subPackageFee : 0
     * weight : 1
     */

    private int canSubmit;
    private String group;
    private int summaryItem;
    private int multiGroup;
    private int overAmount;
    private int overWeight;
    private int passed;
    private int subFreight;
    private int subOrderAmount;
    private int subOriginalAmount;
    private int subPackageFee;
    private int weight;
    private List<GroupListBean> groupList;
    private List<?> itemIdSet;
    private List<?> storeMpIdSet;

    public void setMultiGroup(int multiGroup) {
        this.multiGroup = multiGroup;
    }

    public int getMultiGroup() {
        return multiGroup;
    }

    public int getCanSubmit() {
        return canSubmit;
    }

    public void setCanSubmit(int canSubmit) {
        this.canSubmit = canSubmit;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public int getSummaryItem() {
        return summaryItem;
    }

    public void setSummaryItem(int summaryItem) {
        this.summaryItem = summaryItem;
    }

    public int getOverAmount() {
        return overAmount;
    }

    public void setOverAmount(int overAmount) {
        this.overAmount = overAmount;
    }

    public int getOverWeight() {
        return overWeight;
    }

    public void setOverWeight(int overWeight) {
        this.overWeight = overWeight;
    }

    public int getPassed() {
        return passed;
    }

    public void setPassed(int passed) {
        this.passed = passed;
    }

    public int getSubFreight() {
        return subFreight;
    }

    public void setSubFreight(int subFreight) {
        this.subFreight = subFreight;
    }

    public int getSubOrderAmount() {
        return subOrderAmount;
    }

    public void setSubOrderAmount(int subOrderAmount) {
        this.subOrderAmount = subOrderAmount;
    }

    public int getSubOriginalAmount() {
        return subOriginalAmount;
    }

    public void setSubOriginalAmount(int subOriginalAmount) {
        this.subOriginalAmount = subOriginalAmount;
    }

    public int getSubPackageFee() {
        return subPackageFee;
    }

    public void setSubPackageFee(int subPackageFee) {
        this.subPackageFee = subPackageFee;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public List<GroupListBean> getGroupList() {
        return groupList;
    }

    public void setGroupList(List<GroupListBean> groupList) {
        this.groupList = groupList;
    }

    public List<?> getItemIdSet() {
        return itemIdSet;
    }

    public void setItemIdSet(List<?> itemIdSet) {
        this.itemIdSet = itemIdSet;
    }

    public List<?> getStoreMpIdSet() {
        return storeMpIdSet;
    }

    public void setStoreMpIdSet(List<?> storeMpIdSet) {
        this.storeMpIdSet = storeMpIdSet;
    }

    public static class GroupListBean implements Serializable {
        /**
         * availableGrossWeight : 0
         * availableOrderAmount : 0
         * group : 极速达
         * itemIdSet : []
         * itemList : [{"num":0,"mpCode":null,"mpName":null,"picUrl":null,"productGrossWeight":0,"salePrice":0,"finalPrice":0,"finalAmount":0,"totalAmount":0,"storeMpId":null,"itemId":null}]
         * overAmount : 0
         * overGrossWeight : 0
         * overOrderAmount : 0
         * overWeight : 0
         * passed : 0
         * storeMpIdSet : []
         * subGrossWeight : 0
         * subNum : 0
         * subOrderAmount : 0
         * subOriginalAmount : 0
         * warehouseId : 0
         * warehouseName : null
         * weight : 1
         */

        private double availableGrossWeight;
        private double availableOrderAmount;
        private String group;
        private int overAmount;
        private double overGrossWeight;
        private int overOrderAmount;
        private int overWeight;
        private int passed;
        private double subGrossWeight;
        private int subNum;
        private int subOrderAmount;
        private int subOriginalAmount;
        private int warehouseId;
        private Object warehouseName;
        private int weight;
        private List<?> itemIdSet;
        private List<ItemListBean> itemList;
        private List<?> storeMpIdSet;

        public double getAvailableGrossWeight() {
            return availableGrossWeight;
        }

        public void setAvailableGrossWeight(double availableGrossWeight) {
            this.availableGrossWeight = availableGrossWeight;
        }

        public double getAvailableOrderAmount() {
            return availableOrderAmount;
        }

        public void setAvailableOrderAmount(double availableOrderAmount) {
            this.availableOrderAmount = availableOrderAmount;
        }

        public String getGroup() {
            return group;
        }

        public void setGroup(String group) {
            this.group = group;
        }

        public int getOverAmount() {
            return overAmount;
        }

        public void setOverAmount(int overAmount) {
            this.overAmount = overAmount;
        }

        public double getOverGrossWeight() {
            return overGrossWeight;
        }

        public void setOverGrossWeight(double overGrossWeight) {
            this.overGrossWeight = overGrossWeight;
        }

        public int getOverOrderAmount() {
            return overOrderAmount;
        }

        public void setOverOrderAmount(int overOrderAmount) {
            this.overOrderAmount = overOrderAmount;
        }

        public int getOverWeight() {
            return overWeight;
        }

        public void setOverWeight(int overWeight) {
            this.overWeight = overWeight;
        }

        public int getPassed() {
            return passed;
        }

        public void setPassed(int passed) {
            this.passed = passed;
        }

        public double getSubGrossWeight() {
            return subGrossWeight;
        }

        public void setSubGrossWeight(double subGrossWeight) {
            this.subGrossWeight = subGrossWeight;
        }

        public int getSubNum() {
            return subNum;
        }

        public void setSubNum(int subNum) {
            this.subNum = subNum;
        }

        public int getSubOrderAmount() {
            return subOrderAmount;
        }

        public void setSubOrderAmount(int subOrderAmount) {
            this.subOrderAmount = subOrderAmount;
        }

        public int getSubOriginalAmount() {
            return subOriginalAmount;
        }

        public void setSubOriginalAmount(int subOriginalAmount) {
            this.subOriginalAmount = subOriginalAmount;
        }

        public int getWarehouseId() {
            return warehouseId;
        }

        public void setWarehouseId(int warehouseId) {
            this.warehouseId = warehouseId;
        }

        public Object getWarehouseName() {
            return warehouseName;
        }

        public void setWarehouseName(Object warehouseName) {
            this.warehouseName = warehouseName;
        }

        public int getWeight() {
            return weight;
        }

        public void setWeight(int weight) {
            this.weight = weight;
        }

        public List<?> getItemIdSet() {
            return itemIdSet;
        }

        public void setItemIdSet(List<?> itemIdSet) {
            this.itemIdSet = itemIdSet;
        }

        public List<ItemListBean> getItemList() {
            return itemList;
        }

        public void setItemList(List<ItemListBean> itemList) {
            this.itemList = itemList;
        }

        public List<?> getStoreMpIdSet() {
            return storeMpIdSet;
        }

        public void setStoreMpIdSet(List<?> storeMpIdSet) {
            this.storeMpIdSet = storeMpIdSet;
        }

        private static class ItemListBean implements Serializable {
            /**
             * num : 0
             * mpCode : null
             * mpName : null
             * picUrl : null
             * productGrossWeight : 0
             * salePrice : 0
             * finalPrice : 0
             * finalAmount : 0
             * totalAmount : 0
             * storeMpId : null
             * itemId : null
             */

            private int num;
            private Object mpCode;
            private Object mpName;
            private Object picUrl;
            private int productGrossWeight;
            private int salePrice;
            private int finalPrice;
            private int finalAmount;
            private int totalAmount;
            private Object storeMpId;
            private Object itemId;

            public int getNum() {
                return num;
            }

            public void setNum(int num) {
                this.num = num;
            }

            public Object getMpCode() {
                return mpCode;
            }

            public void setMpCode(Object mpCode) {
                this.mpCode = mpCode;
            }

            public Object getMpName() {
                return mpName;
            }

            public void setMpName(Object mpName) {
                this.mpName = mpName;
            }

            public Object getPicUrl() {
                return picUrl;
            }

            public void setPicUrl(Object picUrl) {
                this.picUrl = picUrl;
            }

            public int getProductGrossWeight() {
                return productGrossWeight;
            }

            public void setProductGrossWeight(int productGrossWeight) {
                this.productGrossWeight = productGrossWeight;
            }

            public int getSalePrice() {
                return salePrice;
            }

            public void setSalePrice(int salePrice) {
                this.salePrice = salePrice;
            }

            public int getFinalPrice() {
                return finalPrice;
            }

            public void setFinalPrice(int finalPrice) {
                this.finalPrice = finalPrice;
            }

            public int getFinalAmount() {
                return finalAmount;
            }

            public void setFinalAmount(int finalAmount) {
                this.finalAmount = finalAmount;
            }

            public int getTotalAmount() {
                return totalAmount;
            }

            public void setTotalAmount(int totalAmount) {
                this.totalAmount = totalAmount;
            }

            public Object getStoreMpId() {
                return storeMpId;
            }

            public void setStoreMpId(Object storeMpId) {
                this.storeMpId = storeMpId;
            }

            public Object getItemId() {
                return itemId;
            }

            public void setItemId(Object itemId) {
                this.itemId = itemId;
            }
        }
    }
}
