package com.yijiago.ecstore.platform.search.fragment.widget;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;

import com.lxj.xpopup.core.DrawerPopupView;
import com.yijiago.ecstore.R;
import com.zyl.customrangeseekbar.CustomRangeSeekBar;

import java.util.ArrayList;
import java.util.List;

/**
 * Description: 自定义抽屉弹窗
 * Create by dance, at 2018/12/20
 */
public class SearchShopDrawerPopupView extends DrawerPopupView implements View.OnClickListener{

    TextView reset;
    TextView confirm;
    TextView tv_daojia;
    TextView tv_ziti;
    TextView tv_mianpeisong;
    TextView tv_tejia;
    TextView tv_manjian;
    TextView tv_xinke;
    TextView tv_jifen;
    TextView tv_lingquan;

    OnConfirmListener onConfirmListener;

    private boolean isDaoJia;
    private boolean isZiTi;
    private boolean isPeiSong;
    private boolean isTeJia;
    private boolean isXinKe;
    private boolean isManJian;
    private boolean isJiFen;
    private boolean isLingQuan;


    public SearchShopDrawerPopupView(@NonNull Context context) {
        super(context);
        reset = findViewById(R.id.reset);
        confirm = findViewById(R.id.confirm);
        tv_daojia = findViewById(R.id.tv_daojia);
        tv_ziti = findViewById(R.id.tv_ziti);
        tv_mianpeisong = findViewById(R.id.tv_mianpeisong);
        tv_tejia = findViewById(R.id.tv_tejia);
        tv_manjian = findViewById(R.id.tv_manjian);
        tv_xinke = findViewById(R.id.tv_xinke);
        tv_jifen = findViewById(R.id.tv_jifen);
        tv_lingquan = findViewById(R.id.tv_lingquan);
        reset.setOnClickListener(this);
        confirm.setOnClickListener(this);
        tv_daojia.setOnClickListener(this);
        tv_ziti.setOnClickListener(this);
        tv_mianpeisong.setOnClickListener(this);
        tv_tejia.setOnClickListener(this);
        tv_xinke.setOnClickListener(this);
        tv_jifen.setOnClickListener(this);
        tv_manjian.setOnClickListener(this);
        tv_lingquan.setOnClickListener(this);

    }

    public void setOnConfirmListener(OnConfirmListener onConfirmListener) {
        this.onConfirmListener = onConfirmListener;
    }

    @Override
    protected int getImplLayoutId() {
        return R.layout.search_shop_drawer_popup;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onClick(View view) {
        switch (view.getId()){
            case R.id.tv_daojia:
                isDaoJia = !isDaoJia;
                setSelect(tv_daojia,isDaoJia);
                break;
            case R.id.tv_ziti:
                isZiTi = !isZiTi;
                setSelect(tv_ziti,isZiTi);
                break;
            case R.id.tv_mianpeisong:
                isPeiSong = !isPeiSong;
                setSelect(tv_mianpeisong,isPeiSong);
                break;
            case R.id.tv_tejia:
                isTeJia = !isTeJia;
                setSelect(tv_tejia,isTeJia);
                break;
            case R.id.tv_manjian:
                isManJian = !isManJian;
                setSelect(tv_manjian,isManJian);
                break;
            case R.id.tv_xinke:
                isXinKe = !isXinKe;
                setSelect(tv_xinke,isXinKe);
                break;
            case R.id.tv_jifen:
                isJiFen = !isJiFen;
                setSelect(tv_jifen,isJiFen);
                break;
            case R.id.tv_lingquan:
                isLingQuan = !isLingQuan;
                setSelect(tv_lingquan,isLingQuan);
                break;
            case R.id.reset:
                resetData();
                break;
            case R.id.confirm:
                String filterList = "";
                List<String> filter = new ArrayList<>();
                if(isPeiSong) filter.add("9");
                if(isXinKe) filter.add("3300");
                if(isTeJia) filter.add("1");
                if(isManJian) filter.add("2");
                filterList = String.join(",", filter);
                if (onConfirmListener != null)onConfirmListener.confirm(isDaoJia,isZiTi,filterList);
                dismiss();
            break;
        }

    }

    private void setSelect(TextView view,boolean isDaoJia) {
        if (isDaoJia) {
            view.setTextColor(Color.parseColor("#FF4050"));
            view.setBackgroundResource(R.drawable.bg_fff0f1_fill_r100);
        }else {
            view.setTextColor(Color.parseColor("#333333"));
            view.setBackgroundResource(R.drawable.bg_f5f5f5_fill_r100);
        }
    }


    private void resetData() {
        isDaoJia = false;
        isZiTi = false;
        isPeiSong = false;
        isTeJia = false;
        isXinKe = false;
        isManJian = false;
        isJiFen = false;
        isLingQuan = false;
        setSelect(tv_daojia,isDaoJia);
        setSelect(tv_ziti,isZiTi);
        setSelect(tv_mianpeisong,isPeiSong);
        setSelect(tv_tejia,isTeJia);
        setSelect(tv_xinke,isXinKe);
        setSelect(tv_manjian,isManJian);
        setSelect(tv_jifen,isJiFen);
        setSelect(tv_lingquan,isLingQuan);
    }

    public interface OnConfirmListener{
        void confirm(boolean isDaoJia, boolean isZiTi, String filterList);
    }
}