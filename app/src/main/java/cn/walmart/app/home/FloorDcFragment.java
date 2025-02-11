package cn.walmart.app.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentFloorDcBinding;
import cn.walmart.app.home.decoration.DecorationWidget;

public class FloorDcFragment extends HyperBaseFragment {

    private FragmentFloorDcBinding binding;

    private DecorationWidget decorationWidget;

    public static FloorDcFragment newInstance(String id) {
        Bundle args = new Bundle();
        args.putString("type", "2");
        args.putString("id", id);
        FloorDcFragment fragment = new FloorDcFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFloorDcBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        initView();
        initContainer();
    }

    private void initView() {
        decorationWidget = new DecorationWidget(this, binding.decorationWidget);
    }

    private void initContainer() {
        decorationWidget.onCreatedView();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        decorationWidget.onDestroyView();
        binding = null;
    }
}
