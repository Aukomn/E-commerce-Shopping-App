package cn.walmart.app.launcher;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.util.Objects;

import cn.walmart.app.R;
import cn.walmart.app.databinding.FragmentPrivacyPolicyBinding;

/**
 * 用户隐私协议
 *
 * @author j0d0pdy
 */
public class PrivacyDialog extends DialogFragment {
    private static final String KEY_CONTENT = "privacy_content";
    private FragmentPrivacyPolicyBinding mBinding;

    public static PrivacyDialog instance(String content) {
        Bundle arguments = new Bundle();
        arguments.putString(KEY_CONTENT, content);

        final PrivacyDialog dialog = new PrivacyDialog();
        dialog.setArguments(arguments);
        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = Objects.requireNonNull(getDialog()).getWindow();
        assert window != null;
        window.setLayout(getResources().getDimensionPixelSize(R.dimen.privacy_dialog_width),
                getResources().getDimensionPixelSize(R.dimen.privacy_dialog_height));
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        return super.onCreateDialog(savedInstanceState);


    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        mBinding = FragmentPrivacyPolicyBinding.inflate(inflater);
        mBinding.content.loadData(getArguments().getString(KEY_CONTENT), "text/html; charset=utf-8", "UTF-8"); // 加载本地HTML文件;
        return mBinding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mBinding = null;
    }
}
