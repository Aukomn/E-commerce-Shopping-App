package cn.walmart.app.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import cn.walmart.app.base.fragment.HyperBaseFragment;
import cn.walmart.app.databinding.FragmentHomeDcBinding;
import cn.walmart.app.home.decoration.DecorationFragment;
import cn.walmart.app.home.viewmodel.HomeDcViewModel;

public class HomeDcFragment extends HyperBaseFragment {

    private FragmentHomeDcBinding binding;
    private HomeDcViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeDcBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    protected void onLazyInitViewExt(@Nullable Bundle savedInstanceState) {
        initViewModel();
        initView();
        initContainer();
        initData();
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(this).get(HomeDcViewModel.class);
        initBaseViewModel(viewModel);
    }

    private void initView() {

    }

    private void initContainer() {
        loadRootFragment(binding.container.getId(), DecorationFragment.newInstance("1", null));
    }

    private void initData() {

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}
