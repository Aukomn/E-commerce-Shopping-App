package com.yijiago.ecstore.event;

/**
 * 通用卡绑定成功事件
 */
public class DepositBindSuccessEvent extends BaseEvent {

    public DepositBindSuccessEvent(Object sender, int type) {
        super(sender, type);
    }

}
