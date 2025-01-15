package cn.walmart.app.home.decoration;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.OrientationHelper;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.List;
import java.util.stream.Collectors;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentDecorationBinding;
import cn.walmart.app.home.decoration.engine.DecorationEngine;
import cn.walmart.app.home.decoration.service.DecorationService;
import cn.walmart.app.home.decoration.service.ServiceType;
import cn.walmart.app.home.decoration.viewmodel.DecorationViewModel;

public class DecorationFragment extends HyperBaseFragment {

    private FragmentDecorationBinding binding;
    private DecorationViewModel viewModel;

    private DecorationEngine engine;

    public static DecorationFragment newInstance(String type, String id) {
        Bundle args = new Bundle();
        args.putString("type", type);
        args.putString("id", id);
        DecorationFragment fragment = new DecorationFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDecorationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        initArguments();
        initViewModel();
        initView();
        initData();
    }

    private void initArguments() {
        if (getTypeParams() == null) pop();
    }

    private String getTypeParams() {
        if (getArguments() == null) return null;
        return getArguments().getString("type", null);
    }

    private String getIdParams() {
        if (getArguments() == null) return null;
        return getArguments().getString("id", null);
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(DecorationViewModel.class);
        viewModel.engineDecorationList.observe(this, decoration -> {
            List<DecorationService> collect = decoration.stream().filter(it -> it.getServiceType() == ServiceType.SERVICE_BANNER).map(it -> {
                DecorationService decorationService = new DecorationService(it.getServiceType());
                decorationService.initServiceData(List.of(it));
                return decorationService;
            }).collect(Collectors.toList());
            engine.registerDecorationService(collect);
        });
    }

    private void initView() {
        engine = new DecorationEngine(new DecorationService(ServiceType.SERVICE_TWO_COLUMN));
        binding.recyclerView.setLayoutManager(new StaggeredGridLayoutManager(2, OrientationHelper.VERTICAL));
        binding.recyclerView.setAdapter(engine.getDecorationEngine());
    }

    private void initData() {
        viewModel.initDecorationPage(getTypeParams(), getIdParams(), "440300", "440304", 22.544122, 114.011965, "2410160000000308-1-0.061834,2410180000000029-2-12.505128");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
