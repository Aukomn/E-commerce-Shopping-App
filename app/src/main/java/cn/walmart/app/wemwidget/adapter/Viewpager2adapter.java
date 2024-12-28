package cn.walmart.app.wemwidget.adapter;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.ArrayList;

import cn.walmart.app.wemutil.constant.Constant;

public class Viewpager2adapter extends FragmentStateAdapter {
    private final ArrayList<Fragment> fragmentArrayList;

    public Viewpager2adapter(@NonNull Fragment fragment,ArrayList<Fragment> fragmentArrayList) {
        super(fragment);
        this.fragmentArrayList=fragmentArrayList;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        Bundle bundle=new Bundle();
        bundle.putInt(Constant.POSITION, position);
        Fragment fragment= fragmentArrayList.get(position);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public int getItemCount() {
        return fragmentArrayList.size();
    }
}
