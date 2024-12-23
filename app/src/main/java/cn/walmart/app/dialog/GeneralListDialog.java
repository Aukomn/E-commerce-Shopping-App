package cn.walmart.app.dialog;

import android.app.Dialog;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import cn.walmart.app.R;

import java.util.ArrayList;
import java.util.List;

import me.yokeyword.fragmentation.SupportFragment;

/**
 * ClassName: GeneralListDialog
 * Description:
 *
 * @author zhuming
 * @date 2021/5/6 6:03 PM
 */
public class GeneralListDialog extends Dialog {
    private final GeneralListDialogAdapter mAdapter;
    private final TextView mBtnCancel;
    private final View mLine;

    public GeneralListDialog(@NonNull SupportFragment context) {
        this(context, new ArrayList<>());
    }

    public GeneralListDialog(@NonNull SupportFragment context, @NonNull List<ListChannelBean> listChannels) {
        super(context.getContext(), R.style.bottomDialog);
        View layout = context.getLayoutInflater().inflate(R.layout.general_list_dialog_layout, null);

        RecyclerView recyclerView = layout.findViewById(R.id.recycler);
        LinearLayoutManager layoutManager = new LinearLayoutManager(context.getContext());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerView.setLayoutManager(layoutManager);

        mAdapter = new GeneralListDialogAdapter(listChannels);

        recyclerView.setAdapter(mAdapter);

        if (listChannels != null && listChannels.size() > 0) {
            mAdapter.setNewData(listChannels);
        }

        //取消按钮
        mBtnCancel = layout.findViewById(R.id.btn_cancel);
        mLine = layout.findViewById(R.id.v_line);
        mBtnCancel.setOnClickListener(view -> dismiss());

        // 设置SelectPicPopupWindow的View
        this.setContentView(layout);
        setWindowParam();
    }

    public GeneralListDialog setCancelVisible(int visibility) {
        try {
            if (mBtnCancel != null) {
                mBtnCancel.setVisibility(visibility);
            }

            if (mLine != null) {
                mLine.setVisibility(visibility);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return this;
    }

    private void setWindowParam() {
        setCanceledOnTouchOutside(true);
        WindowManager.LayoutParams attributes = getWindow().getAttributes();
        attributes.width = WindowManager.LayoutParams.MATCH_PARENT;
        attributes.height = WindowManager.LayoutParams.WRAP_CONTENT;
        attributes.gravity = Gravity.BOTTOM;
        getWindow().setAttributes(attributes);
        getWindow().setWindowAnimations(R.style.take_photo_anim);
    }

    public void setListChannel(List<ListChannelBean> channels) {
        if (mAdapter != null) {
            mAdapter.getData().clear();
            mAdapter.setNewData(channels);
        }
    }
}
