package com.yijiago.ecstore.popup;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.azhon.appupdate.utils.DensityUtil;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.trello.rxlifecycle3.android.FragmentEvent;
import com.yijiago.ecstore.R;
import com.yijiago.ecstore.base.fragment.BaseFragment;
import com.yijiago.ecstore.base.network.RetrofitClient;
import com.yijiago.ecstore.base.network.transform.ResultCodeTransformFunction;
import com.yijiago.ecstore.group.bean.CommunityGrouponCategoryBean;
import com.yijiago.ecstore.platform.home.bean.ShopStateBean;
import com.yijiago.ecstore.platform.search.bean.BusinessTime;
import com.yijiago.ecstore.platform.search.bean.GoodsSearchBean;
import com.yijiago.ecstore.platform.search.bean.ShopBean;
import com.yijiago.ecstore.widget.recyclerView.viewholder.BaseViewHolderExt;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.schedulers.Schedulers;
import razerdp.basepopup.BasePopupWindow;
import timber.log.Timber;

public class GroupClassificationPopup extends BasePopupWindow {
    BaseFragment mFragment;
    Context mContext;
    private RecyclerView recyclerView;
    private View bg_view;
    private List<CommunityGrouponCategoryBean.DataDTO> cateList = new ArrayList<>();
    ///回调
    public CallBack mCallBack;
    private int getSelectPstion;

    public GroupClassificationPopup(Context context, BaseFragment mFragment, List<CommunityGrouponCategoryBean.DataDTO> data,int getSelectPstion) {
        super(context);
        mContext = context;
        this.mFragment = mFragment;
        this.cateList = data;
        this.getSelectPstion=getSelectPstion;
        setOutSideDismiss(true);
        setBackgroundColor(0);
        setPopupGravity(Gravity.BOTTOM);
        initViews();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.rc_all_kind);
        bg_view = findViewById(R.id.bg_view);
        CateAdapter adapter = new CateAdapter(cateList);
        adapter.setKeyWorkPos(getSelectPstion);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        recyclerView.setAdapter(adapter);


        bg_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        adapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
                adapter.setKeyWorkPos(i);
                CommunityGrouponCategoryBean.DataDTO children = cateList.get(i);
                mCallBack.callBack(children,i);
                dismiss();
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }
            }
        });

    }

    @Override
    public View onCreateContentView() {
        return createPopupById(R.layout.popup_group_classify);
    }


    class CateAdapter extends BaseQuickAdapter<CommunityGrouponCategoryBean.DataDTO, BaseViewHolderExt> {
        //三级类目id选中位置，默认为-1
        private int mKeyWorkPos = -1;

        public int getKeyWorkPos() {
            return mKeyWorkPos;
        }

        public void setKeyWorkPos(int mKeyWorkPos) {
            this.mKeyWorkPos = mKeyWorkPos;
        }

        public CateAdapter(List<CommunityGrouponCategoryBean.DataDTO> data) {
            super(R.layout.item_all_hot_work_recommend, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolderExt helper, CommunityGrouponCategoryBean.DataDTO item) {
            TextView tvName = helper.getView(R.id.tv_name);
            tvName.setText(item.getName());
            if (mKeyWorkPos == helper.getAdapterPosition()) {
                tvName.setTextColor(Color.parseColor("#FF4050"));
                tvName.setBackgroundResource(R.drawable.bg_all_hot_red_recommend);
                tvName.getPaint().setFakeBoldText(true);
            } else {
                tvName.setTextColor(Color.parseColor("#666666"));
                tvName.setBackgroundResource(R.drawable.bg_all_hot_recommend);
                tvName.getPaint().setFakeBoldText(false);
            }
        }

        public void resetData(List<CommunityGrouponCategoryBean.DataDTO> data) {
            setNewData(data);
        }
    }

    public interface CallBack {
        void callBack(CommunityGrouponCategoryBean.DataDTO children,int pstion);
    }
}