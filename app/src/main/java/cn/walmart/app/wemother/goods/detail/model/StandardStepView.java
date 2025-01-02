package cn.walmart.app.wemother.goods.detail.model;

import com.chad.library.adapter.base.entity.MultiItemEntity;

public class StandardStepView implements MultiItemEntity {

    private String title;
    private int type;

    private int value = 1;
    private int stock;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getValue() {
        return value;
    }

    public void setStock(int stock) {
        this.stock = stock;
        if (value > stock) {
            value = stock;
        }
    }

    public int getStock() {
        return stock;
    }

    public void autoAdd() {
        if (canAdd()) {
            value++;
        }
    }

    public void setValue(int value) {
        this.value = value;
    }

    public void autoRemove() {
        if (canRemove()) {
            value--;
        }
    }

    public boolean canRemove() {
        return value > 1;
    }

    public boolean canAdd() {
        return value < stock;
    }

    @Override
    public int getItemType() {
        return getType();
    }

}
