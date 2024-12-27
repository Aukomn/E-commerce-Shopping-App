package cn.walmart.app.category;


import android.content.Context;
import android.content.Intent;
import android.view.View;


import cn.walmart.app.R;
import cn.walmart.app.base.activity.BaseActivity;

import cn.walmart.app.wemcategory.CategoryFragment;
import me.yokeyword.fragmentation.ISupportActivity;

public class CategoryActivity extends BaseActivity implements ISupportActivity {

    public static void start(Context context) {
        Intent intent = new Intent(context, CategoryActivity.class);
        context.startActivity(intent);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_category;
    }

    @Override
    protected void init(View view) {
        setTheme(R.style.splashTheme_content);
        getSupportFragmentManager()
                .beginTransaction()
                .add(R.id.fragment_layout, CategoryFragment.newInstance(true, ""))
                .commit();
    }

}