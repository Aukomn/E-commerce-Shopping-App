package cn.walmart.app.wemcategory.model;

import java.io.Serializable;
import java.util.List;

public class FilterEntity implements Serializable {

    public String priceRange;
    public DeliveryDTO defaultDelivery;
    public List<DeliveryDTO> deliveryFilterCriteria;
    public List<FiltersDTO> saleNumFilters;
    public List<FiltersDTO> priceFilters;

    public static class DeliveryDTO {
        public Integer deliveryCode;
        public String deliveryName;
        public boolean isSelected;
    }

    public static class FiltersDTO {
        public String field;
        public Integer sortBy;
        public String desc;
    }


}
