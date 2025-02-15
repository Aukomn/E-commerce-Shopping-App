package cn.walmart.app.wemother.goods.detail.model;

import android.text.TextUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import cn.walmart.app.wemother.goods.detail.adapter.StandardAdapter;
import cn.walmart.app.wemother.shop.bean.MerchantProductBean;

public class StandardUI {

    private List<MerchantProductBean.GoodsSerial> database;

    public String mpId;

    public Double price;
    public Double marketPrice;
    public Double hermesPrice;

    public StandardView main = new StandardView();
    public StandardView secondary = new StandardView();
    public StandardStepView step = new StandardStepView();

    public void init(List<MerchantProductBean.GoodsSerial> database) {
        this.database = database;
        MerchantProductBean.GoodsSerial goodsSerial = this.database.get(0);

        main.setTitle(goodsSerial.mainSaleAttrName);
        main.setType(StandardAdapter.TYPE_STANDARD_LIST);

        secondary.setTitle(goodsSerial.secondarySaleAttrName);
        secondary.setType(StandardAdapter.TYPE_STANDARD_LIST);

        step.setTitle("数量");
        step.setType(StandardAdapter.TYPE_STANDARD_STEPPING);

        price = goodsSerial.price;
        marketPrice = goodsSerial.marketPrice;
        hermesPrice = goodsSerial.hermesPrice;

        Map<String, String> groupedMPid = this.database.stream()
                .collect(Collectors.groupingBy(
                        MerchantProductBean.GoodsSerial::getMainAttrValueId,
                        Collectors.mapping(MerchantProductBean.GoodsSerial::getMpid, Collectors.joining(","))
                ));

        main.setList(
                this.database.stream()
                        .filter(distinctByKey(MerchantProductBean.GoodsSerial::getMainAttrValueId))
                        .map(it -> {
                            Standard standard = new Standard(it.mainAttrValueId, it.mainAttrValueName, groupedMPid.get(it.mainAttrValueId));
                            if (it.merchantProdMedia != null && !TextUtils.isEmpty(it.merchantProdMedia.pictureUrl)) {
                                standard.setImage(it.merchantProdMedia.pictureUrl);
                            }
                            return standard;
                        })
                        .collect(Collectors.toList())
        );
        secondary.setList(
                this.database.stream()
                        .filter(it -> !TextUtils.isEmpty(it.getSecondaryAttrValueId()))
                        .filter(distinctByKey(MerchantProductBean.GoodsSerial::getSecondaryAttrValueIdMark))
                        .map(it -> new Standard(it.mainAttrValueId, it.secondaryAttrValueId, it.secondaryAttrValueName, it.mpid))
                        .collect(Collectors.toList())
        );
        if (secondary.getList().isEmpty()) {
            secondary = null;
        }
        firstInitView();
        updateStock();
    }

    public void firstInitView() {
        main.getList().forEach(it -> {
            it.setStockZero(
                    database.stream()
                            .filter(obj -> obj.getMainAttrValueId().equals(it.getAttrValueId()))
                            .filter(obj -> obj.stockNum > 0)
                            .count() == 0
            );
        });
        main.getList().stream()
                .filter(it -> it.getMpId().contains(mpId))
                .findFirst()
                .get()
                .setCheck(true);
        if (secondary == null) return;
        revertSecondaryData(getCheckItem4List(main));
        secondary.getList().stream()
                .filter(it -> it.getMpId().equals(mpId))
                .findFirst()
                .get()
                .setCheck(true);
    }

    public void updateSecondaryView(Standard standard) {
        if (secondary == null) return;
        revertSecondaryData(standard);
        secondary.getList().stream()
//                .filter(it -> !it.isStockZero())
                .filter(Standard::isEnable)
                .findFirst()
                .get()
                .setCheck(true);
    }

    private void revertSecondaryData(Standard standard) {
        secondary.getList().stream()
                .map(it -> {
                    it.setEnable(false);
                    it.setCheck(false);
                    return it;
                })
                .filter(it -> it.getMainAttrValueId().equals(standard.getAttrValueId()))
                .map(it -> {
                    it.setEnable(true);
                    return it;
                })
                .forEach(it -> {
                    List<MerchantProductBean.GoodsSerial> collect = database.stream()
                            .filter(obj -> obj.getMainAttrValueId().equals(it.getMainAttrValueId()))
                            .filter(obj -> obj.getSecondaryAttrValueId().equals(it.getAttrValueId()))
                            .collect(Collectors.toList());
                    if (collect.isEmpty()) it.setStockZero(true);
                    else it.setStockZero(collect.get(0).stockNum == 0);
                });
    }

    public void updateStock() {
        step.setStock(getCheckItemStock());
    }

    public void setCheck(Standard standard) {
        (standard.getMainAttrValueId() == null ? main : secondary).getList().stream()
                .forEach(it -> {
                    it.setCheck(false);
                });
        (standard.getMainAttrValueId() == null ? main : secondary)
                .getList().stream()
                .filter(it -> it.getAttrValueId().equals(standard.getAttrValueId()) && it.isEnable())
                .findFirst()
                .get()
                .setCheck(true);
        if (standard.getMainAttrValueId() == null) {
            updateSecondaryView(standard);
        }
        updateViewPrice();
    }

    public String showErrorToast(Standard standard) {
        if (standard.getMainAttrValueId() == null) {
            if (standard.isStockZero()) {
                return String.format(Locale.getDefault(), "%s%s正在补货中", main.getTitle(), standard.getAttrValueName());
            }
        } else {
            if (standard.isStockZero()) {
                return String.format(Locale.getDefault(), "%s%s的%s正在补货中", main.getTitle(), getCheckItem4List(main).getAttrValueName(), standard.getAttrValueName());
            }
        }
        return null;
    }

    public void updateViewPrice() {
        MerchantProductBean.GoodsSerial dataBaseCheckItem = null;
        if (secondary == null) {
            dataBaseCheckItem = getDataBaseMainCheckItem(getCheckItem4List(main).getAttrValueId());
        } else {
            dataBaseCheckItem = getDataBaseCheckItem(
                    getCheckItem4List(main).getAttrValueId(),
                    getCheckItem4List(secondary).getAttrValueId()
            );
        }
        price = dataBaseCheckItem.price;
        marketPrice = dataBaseCheckItem.marketPrice;
        hermesPrice = dataBaseCheckItem.hermesPrice;
    }

    public String getBindingImage() {
        if (secondary == null) {
            return getCheckItem4List(main).getImage();
        }
        return getBindingImage(
                getCheckItem4List(main).getAttrValueId(),
                getCheckItem4List(secondary).getAttrValueId()
        );
    }

    private String getBindingImage(String mainAttrValueId, String secondaryAttrValueId) {
        return getDataBaseCheckItem(mainAttrValueId, secondaryAttrValueId).merchantProdMedia.pictureUrl;
    }

    public String getCheckItemMpId() {
        if (secondary == null) {
            return getDataBaseMainCheckItem(getCheckItem4List(main).getAttrValueId()).mpid;
        }
        return getDataBaseCheckItem(
                getCheckItem4List(main).getAttrValueId(),
                getCheckItem4List(secondary).getAttrValueId()
        ).mpid;
    }

    public Integer getCheckItemStock() {
        if (secondary == null) {
            return getDataBaseMainCheckItem(getCheckItem4List(main).getAttrValueId()).stockNum;
        }
        return getDataBaseCheckItem(
                getCheckItem4List(main).getAttrValueId(),
                getCheckItem4List(secondary).getAttrValueId()
        ).stockNum;
    }

    public String getStandardBuild() {
        if (secondary == null) {
            return String.format(Locale.getDefault(), "%s", getCheckItem4List(main).getAttrValueName());
        }
        return getCheckItem4List(main).getAttrValueName() + "/" + getCheckItem4List(secondary).getAttrValueName();

//        return getCheckItem4List(main).getAttrValueName() + "/" + getCheckItem4List(secondary).getAttrValueName() + "/" + step.getValue() + "件";
    }

    private Standard getCheckItem4List(StandardView view) {
        return view.getList().stream()
                .filter(Standard::isCheck)
                .findFirst()
                .get();
    }

    private MerchantProductBean.GoodsSerial getDataBaseCheckItem(String mainAttrValueId, String secondaryAttrValueId) {
        return database.stream()
                .filter(it -> it.getMainAttrValueId().equals(mainAttrValueId))
                .filter(it -> it.getSecondaryAttrValueId().equals(secondaryAttrValueId))
                .findFirst().get();
    }

    private MerchantProductBean.GoodsSerial getDataBaseMainCheckItem(String mainAttrValueId) {
        return database.stream()
                .filter(it -> it.getMainAttrValueId().equals(mainAttrValueId))
                .findFirst().get();
    }

    public static <T> java.util.function.Predicate<T> distinctByKey(java.util.function.Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = new HashMap<>();
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }


    public MerchantProductBean.GoodsSerial getCheckItem() {
        if (secondary == null) {
            return getDataBaseMainCheckItem(getCheckItem4List(main).getAttrValueId());
        }
        return getDataBaseCheckItem(
                getCheckItem4List(main).getAttrValueId(),
                getCheckItem4List(secondary).getAttrValueId()
        );
    }

}
