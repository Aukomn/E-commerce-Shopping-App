package cn.walmart.app.platform.usercenter.fragment;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.gyf.immersionbar.ImmersionBar;

import butterknife.BindView;
import butterknife.OnClick;
import cn.walmart.app.R;
import cn.walmart.app.base.fragment.BaseFragment;
import cn.walmart.app.baseadapter.BaseRVAdapter;
import cn.walmart.app.baseadapter.BaseViewHolder;
import cn.walmart.app.order.comment.widget.GoodsCommentAddScoreView;
import cn.walmart.app.order.myorder.NoScrollLayoutManager;
import cn.walmart.app.platform.usercenter.layoutmanage.FlowLayoutManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ToEvaluateShopFragment#newInstance} factory method to
 * create an instance of this fragment.
 */

/**
 * 评价
 */
public class ToEvaluateShopFragment extends BaseFragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;
    @BindView(R.id.recyclerEvaluate)
    RecyclerView recyclerEvaluate;
    @BindView(R.id.shop_QSscore)
    GoodsCommentAddScoreView shop_QSscore;
    @BindView(R.id.logistics_SJscore)
    GoodsCommentAddScoreView logistics_SJscore;
    @BindView(R.id.tv_QSMYD)
    TextView tv_QSMYD;
    @BindView(R.id.tv_SJMYD)
    TextView tv_SJMYD;
    @BindView(R.id.tv_NMPingJ)
    TextView tv_NMPingJ;
    @BindView(R.id.reccy_QSMYDView)
    RecyclerView reccy_QSMYDView;
    @BindView(R.id.reccy_SJMYDView)
    RecyclerView reccy_SJMYDView;
    private BaseRVAdapter baseRVAdapter;
    public static ToEvaluateShopFragment newInstance(String param1, String param2) {
        ToEvaluateShopFragment fragment = new ToEvaluateShopFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public void onSupportVisible() {
        super.onSupportVisible();
        ImmersionBar.with(this)
                .titleBarMarginTop(R.id.ly_title_bar)
                .autoDarkModeEnable(true)
                .statusBarColor(R.color.color_f5f5f5)
                .init();
    }
    @Override
    protected int getLayoutId() {
        return R.layout.fragment_to_evaluate_shop;
    }
    public void onLazyInitView(@Nullable Bundle savedInstanceState){
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        initView();
    }

    private void initView() {
        shop_QSscore.setScoreHandler(new GoodsCommentAddScoreView.GoodsCommentAddScoreHandler() {
            @Override
            public void onScoreChange(int score) {
                if(score==5){
                    tv_QSMYD.setVisibility(View.VISIBLE);
                }else {
                    tv_QSMYD.setVisibility(View.GONE);
                }
            }
        });
        logistics_SJscore.setScoreHandler(new GoodsCommentAddScoreView.GoodsCommentAddScoreHandler() {
            @Override
            public void onScoreChange(int score) {
                if(score==5){
                    tv_SJMYD.setVisibility(View.VISIBLE);
                }else {
                    tv_SJMYD.setVisibility(View.GONE);
                }
            }
        });
        NoScrollLayoutManager layoutManager = new NoScrollLayoutManager(getActivity());
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerEvaluate.setLayoutManager(layoutManager);
        List<String> list=new ArrayList<>();
        list.add("");list.add("");list.add("");
        baseRVAdapter= new BaseRVAdapter(getActivity(),list) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_shoppinglist_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                ImageView iv_pingjiaCP=holder.getImageView(R.id.iv_pingjiaCP);
                ImageView iv_pingjiaHP=holder.getImageView(R.id.iv_pingjiaHP);
                RecyclerView recy_PJBQView=holder.getView(R.id.recy_PJBQView);
                LinearLayout ll_pingjiaView=holder.getView(R.id.ll_pingjiaView);

                if(position==0){
                    ll_pingjiaView.setVisibility(View.VISIBLE);
                }
                recy_PJBQView.setLayoutManager(new FlowLayoutManager());
                List<String> list1=new ArrayList<>();
                list1.add("分量足");list1.add("口味佳");list1.add("日期新鲜");list1.add("品质放心");list1.add("口感酥脆");list1.add("包装完整");
                recy_PJBQView.setAdapter(new BaseRVAdapter(getActivity(),list1) {
                    @Override
                    public int getLayoutId(int viewType) {
                        return R.layout.recy_shoppingjia_item_layout;
                    }
                    @Override
                    public void onBind(BaseViewHolder holder2, int position2) {
                        TextView tv_shuxing=holder2.getTextView(R.id.tv_shuxing);
                        tv_shuxing.setText(list1.get(position2));
                        tv_shuxing.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_xuanzhong_item_layout));
                                tv_shuxing.setTextColor(Color.parseColor("#0787F3"));
                            }
                        });
                    }

                });
                holder.getView(R.id.ll_itemViewbtn).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        ll_pingjiaView.setVisibility(View.VISIBLE);
                    }
                });
                RecyclerView recy_imageView=holder.getView(R.id.recy_imageView);
                recy_imageView.setLayoutManager(new GridLayoutManager(getActivity(),4,LinearLayoutManager.VERTICAL,false));
                recy_imageView.setAdapter(new BaseRVAdapter(getActivity(),list) {
                    @Override
                    public int getLayoutId(int viewType) {
                        return R.layout.recy_image_updata_layout;
                    }

                    @Override
                    public void onBind(BaseViewHolder holder, int position) {


                    }

                });
                iv_pingjiaCP.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        iv_pingjiaCP.setImageResource(R.mipmap.pingjia_chaping_icons);
                        iv_pingjiaHP.setImageResource(R.mipmap.haoping_icons);

                    }
                });
                iv_pingjiaHP.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        iv_pingjiaCP.setImageResource(R.mipmap.chaping_icons);
                        iv_pingjiaHP.setImageResource(R.mipmap.pingjia_haoping_icons);

                    }
                });

            }

        };
        recyclerEvaluate.setAdapter(baseRVAdapter);
        List<String> list1=new ArrayList<>();
        list1.add("敲门不礼貌");list1.add("未签收已送达");list1.add("未提醒核对商品");
        list1.add("服务态度差");list1.add("不愿意送货上门");list1.add("包装完整");
        list1.add("仪表不整");
        reccy_QSMYDView.setLayoutManager(new FlowLayoutManager());
        reccy_QSMYDView.setAdapter(new BaseRVAdapter(getActivity(),list1) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_shoppingjia_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                TextView tv_shuxing=holder.getTextView(R.id.tv_shuxing);
                tv_shuxing.setText(list1.get(position));
                tv_shuxing.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_xuanzhong_item_layout));
                        tv_shuxing.setTextColor(Color.parseColor("#0787F3"));
                    }
                });
            }


        });
        reccy_SJMYDView.setLayoutManager(new FlowLayoutManager());
        reccy_SJMYDView.setAdapter(new BaseRVAdapter(getActivity(),list1) {
            @Override
            public int getLayoutId(int viewType) {
                return R.layout.recy_shoppingjia_item_layout;
            }

            @Override
            public void onBind(BaseViewHolder holder, int position) {
                TextView tv_shuxing=holder.getTextView(R.id.tv_shuxing);
                tv_shuxing.setText(list1.get(position));
                tv_shuxing.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        tv_shuxing.setBackground(getActivity().getDrawable(R.drawable.shop_xuanzhong_item_layout));
                        tv_shuxing.setTextColor(Color.parseColor("#0787F3"));
                    }
                });
            }


        });
    }



    @OnClick({R.id.iv_goback,R.id.tv_NMPingJ,R.id.commit_btn})
    public void OnEvenView(View view) {
        switch (view.getId()) {
            case R.id.iv_goback:
                pop();
                break;
            case R.id.tv_NMPingJ:
                if(tv_NMPingJ.isSelected()){
                    tv_NMPingJ.setSelected(false);
                }else {
                    tv_NMPingJ.setSelected(true);
                }
                break;
            case R.id.commit_btn:
                break;
        }
    }

}