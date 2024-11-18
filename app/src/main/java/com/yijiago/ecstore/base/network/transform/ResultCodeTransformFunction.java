package com.yijiago.ecstore.base.network.transform;

import com.yijiago.ecstore.base.network.exception.GoodsStoreNotEnoughException;
import com.yijiago.ecstore.base.network.exception.InvalidTokenException;
import com.yijiago.ecstore.bean.ResultCode;

import io.reactivex.functions.Function;

public class ResultCodeTransformFunction<T> implements Function<ResultCode<T>, T> {

    enum Error {

        INVALID_ACCESS_TOKEN(20001, "TOKEN 已经失效，请重新登录"),
        GOODS_STORE_NOT_ENOUGH(10010, "购物车中存在库存不足或已下架商品，请返回购物车修改");

        int code;
        String description;

        Error(int code, String description) {
            this.code = code;
            this.description = description;
        }
    }

    @Override
    public T apply(ResultCode<T> vResult) throws Exception {
        if (vResult == null) {
            throw new RuntimeException("请求结果数据为空");
        }

        final int errorCode = vResult.getErrorcode();
        if (errorCode != 0) {
            if (Error.INVALID_ACCESS_TOKEN.code == errorCode) {

                throw new InvalidTokenException(Error.INVALID_ACCESS_TOKEN.description);
            } else if (Error.GOODS_STORE_NOT_ENOUGH.code == errorCode) {

                throw new GoodsStoreNotEnoughException(vResult.getMsg());
            } else {

                throw new RuntimeException(vResult.getMsg());
            }
        }

        return vResult.getData();
    }

}
