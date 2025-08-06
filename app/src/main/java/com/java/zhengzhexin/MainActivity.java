package com.java.zhengzhexin;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.java.zhengzhexin.ui.history.FavoriteFragment;
import com.java.zhengzhexin.ui.history.HistoryFragment;
import com.java.zhengzhexin.ui.newslist.NewsListFragment;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private FragmentManager fragmentManager;
    private String currentFragmentTag = NEWS_FRAGMENT_TAG;

    // Fragment 标签常量
    private static final String NEWS_FRAGMENT_TAG = "news";
    private static final String HISTORY_FRAGMENT_TAG = "history";
    private static final String FAVORITE_FRAGMENT_TAG = "favorite"; // 新增收藏标签

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fragmentManager = getSupportFragmentManager();
        // 恢复保存的状态（如屏幕旋转后）
        if (savedInstanceState != null) {
            currentFragmentTag = savedInstanceState.getString("currentFragment", NEWS_FRAGMENT_TAG);
        }

        // 先初始化Fragment
        initializeFragments();

        // 确保显示当前Fragment
        Fragment currentFragment = fragmentManager.findFragmentByTag(currentFragmentTag);
        if (currentFragment != null) {
            fragmentManager.beginTransaction()
                    .show(currentFragment)
                    .commitNow();
        }

        // 初始化底部导航
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_news) {
                switchFragment(NEWS_FRAGMENT_TAG);
                return true;
            } else if (itemId == R.id.navigation_history) {
                switchFragment(HISTORY_FRAGMENT_TAG);
                return true;
            } else if (itemId == R.id.navigation_favorite) { // 新增收藏选项
                switchFragment(FAVORITE_FRAGMENT_TAG);
                return true;
            }
            return false;
        });



//        // 初始化 Fragment - 使用安全的方式添加和隐藏
//        initializeFragments();
//
//        // 显示当前 Fragment
//        switchFragment(currentFragmentTag);
    }

    private void initializeFragments() {
        // 1. 检查并添加新闻 Fragment（默认显示）
        if (fragmentManager.findFragmentByTag(NEWS_FRAGMENT_TAG) == null) {
            fragmentManager.beginTransaction()
                    .add(R.id.fragment_container, new NewsListFragment(), NEWS_FRAGMENT_TAG)
                    .commitNow();
        }

        // 2. 检查并添加历史 Fragment（默认隐藏）
        Fragment historyFragment = fragmentManager.findFragmentByTag(HISTORY_FRAGMENT_TAG);
        if (historyFragment == null) {
            historyFragment = new HistoryFragment(); // 使用 HistoryFragment 替代 HistoryCollectionFragment
            fragmentManager.beginTransaction()
                    .add(R.id.fragment_container, historyFragment, HISTORY_FRAGMENT_TAG)
                    .hide(historyFragment)
                    .commitNow();
        } else {
            fragmentManager.beginTransaction()
                    .hide(historyFragment)
                    .commitNow();
        }

        // 3. 检查并添加设置 Fragment（默认隐藏）
        Fragment favoriteFragment = fragmentManager.findFragmentByTag(FAVORITE_FRAGMENT_TAG);
        if (favoriteFragment == null) {
            favoriteFragment = new FavoriteFragment();
            fragmentManager.beginTransaction()
                    .add(R.id.fragment_container, favoriteFragment, FAVORITE_FRAGMENT_TAG)
                    .hide(favoriteFragment)
                    .commitNow();
        } else {
            fragmentManager.beginTransaction()
                    .hide(favoriteFragment)
                    .commitNow();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("currentFragment", currentFragmentTag);
    }

    private void switchFragment(String fragmentTag) {
        if (fragmentTag.equals(currentFragmentTag)) {
            return;
        }

        Fragment newFragment = fragmentManager.findFragmentByTag(fragmentTag);
        Fragment currentFragment = fragmentManager.findFragmentByTag(currentFragmentTag);

        if (newFragment == null) {
            // 创建新 Fragment（正常情况下不会执行）
            switch (fragmentTag) {
                case NEWS_FRAGMENT_TAG:
                    newFragment = new NewsListFragment();
                    break;
                case HISTORY_FRAGMENT_TAG:
                    newFragment = new HistoryFragment(); // 使用 HistoryFragment
                    break;
                case FAVORITE_FRAGMENT_TAG: // 新增收藏 Fragment
                    newFragment = new FavoriteFragment();
                    break;
            }
            fragmentManager.beginTransaction()
                    .add(R.id.fragment_container, newFragment, fragmentTag)
                    .commitNow();
        }

        if (newFragment != null && currentFragment != null) {
            fragmentManager.beginTransaction()
                    .show(newFragment)
                    .hide(currentFragment)
                    .commitNow();
        }

        currentFragmentTag = fragmentTag;
        bottomNavigationView.setSelectedItemId(getNavigationItemId(fragmentTag));
    }

    private int getNavigationItemId(String fragmentTag) {
        switch (fragmentTag) {
            case NEWS_FRAGMENT_TAG:
                return R.id.navigation_news;
            case HISTORY_FRAGMENT_TAG:
                return R.id.navigation_history;
            case FAVORITE_FRAGMENT_TAG: // 新增收藏项
                return R.id.navigation_favorite;
            default:
                return R.id.navigation_news;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        bottomNavigationView.setOnNavigationItemSelectedListener(null);
    }
}