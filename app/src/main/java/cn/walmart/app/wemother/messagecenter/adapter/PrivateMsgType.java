package cn.walmart.app.wemother.messagecenter.adapter;

/**
 * @author j0d0pdy
 */

public enum PrivateMsgType {
    ORDER(1),
    ACCOUNT(2),
    MARKETING(3);

    public final int value;

    PrivateMsgType(int value) {
        this.value = value;
    }
}
