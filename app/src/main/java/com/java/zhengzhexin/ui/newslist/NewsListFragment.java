package com.java.zhengzhexin.ui.newslist;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.java.zhengzhexin.R;
import com.java.zhengzhexin.data.local.NewsEntity;
import com.java.zhengzhexin.ui.detail.NewsDetailActivity;

import org.ocpsoft.prettytime.PrettyTime;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class NewsListFragment extends Fragment implements SwipeRefreshLayout.OnRefreshListener, OnNewsClickListener {

    private NewsViewModel viewModel;
    private NewsAdapter adapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private TabLayout tabLayout;
    private boolean isRefreshing = false;
    private int currentPage = 1;
    private String currentCategory = "全部";
    private FloatingActionButton fabScrollTop;
    private FloatingActionButton fabManageCategories;
    private SearchView searchView;
    private String currentSearchQuery = "";
    private static final int MAX_LOCAL_STORAGE = 1000;
    private static final int PAGE_SIZE = 20;
    private String selectedStartDate = "";
    private String selectedEndDate = "";



    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true); // 启用选项菜单
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.menu_news_list, menu);

        // 获取 SearchView
        MenuItem searchItem = menu.findItem(R.id.action_search);
        searchView = (SearchView) searchItem.getActionView();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_news_list, container, false);

        // 初始化视图
        swipeRefreshLayout = root.findViewById(R.id.swipe_refresh_layout);
        recyclerView = root.findViewById(R.id.recycler_view);
        tabLayout = root.findViewById(R.id.tab_layout);
        fabScrollTop = root.findViewById(R.id.fab_scroll_top);
        fabManageCategories = root.findViewById(R.id.fab_manage_categories); // 新增
        searchView = root.findViewById(R.id.search_view);
        ImageView btnDateFilter = root.findViewById(R.id.btn_date_filter);

        btnDateFilter.setOnClickListener(v -> showDatePickerDialog());

        // 设置搜索监听（替换菜单中的监听逻辑）
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                currentSearchQuery = query;
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });

        // 关闭搜索时重置
        searchView.setOnCloseListener(() -> {
            currentSearchQuery = "";
            refreshNews();
            return false;
        });

        fabScrollTop.setOnClickListener(v -> {
            if (recyclerView.getLayoutManager() instanceof LinearLayoutManager) {
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                layoutManager.scrollToPositionWithOffset(0, 0);
            }
        });

        // 设置下拉刷新
        swipeRefreshLayout.setOnRefreshListener(this);
        swipeRefreshLayout.setColorSchemeResources(
                R.color.primary, R.color.accent, R.color.primary_dark);

        // 设置RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new NewsAdapter(this);
        recyclerView.setAdapter(adapter);

        // 设置上拉加载监听
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager == null) return; // 添加空检查
                int visibleItemCount = layoutManager.getChildCount();
                int totalItemCount = layoutManager.getItemCount();
                int firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition();
                if (firstVisibleItemPosition == 0) {
                    fabScrollTop.hide();
                } else {
                    fabScrollTop.show();
                }
                if (!isRefreshing && (visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                        && firstVisibleItemPosition >= 0) {
                    loadMoreNews();
                }
            }
        });

        // 添加分类管理按钮
        fabManageCategories = root.findViewById(R.id.fab_manage_categories);
        fabManageCategories.setOnClickListener(v -> showCategoryManageDialog());
        return root;
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(NewsViewModel.class);

        // 从SharedPreferences加载分类
        SharedPreferences prefs = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        Set<String> savedCategories = prefs.getStringSet("user_categories", null);
        if (savedCategories != null) {
            viewModel.getCategories().clear();
            viewModel.getCategories().addAll(savedCategories);
        }

        setupCategoryTabs();

        // 修改观察数据的方式
        viewModel.getPagedNews(currentPage, PAGE_SIZE).observe(getViewLifecycleOwner(), newsList -> {
            if (currentPage == 1) {
                adapter.submitList(newsList);
            } else {
                List<NewsEntity> currentList = new ArrayList<>(adapter.getCurrentList());
                currentList.addAll(newsList);
                adapter.submitList(currentList);
            }
            swipeRefreshLayout.setRefreshing(false);
            isRefreshing = false;
        });

        // 观察分类变化
        viewModel.getCurrentCategory().observe(getViewLifecycleOwner(), category -> {
            if (!category.equals(currentCategory)) {
                currentCategory = category;
                refreshNews();
            }
        });

        // 添加总数观察
        viewModel.getTotalCount().observe(getViewLifecycleOwner(), count -> {
            if (count > MAX_LOCAL_STORAGE) {
                viewModel.deleteOldNews();
            }
        });

        // 初始加载数据
        if (adapter.getItemCount() == 0) {
            refreshNews();
        }

        if (adapter.getItemCount() == 0) {
            fabScrollTop.hide();
        }
    }

    // 实现点击事件接口
    @Override
    public void onNewsClick(String newsId) {
        // 标记为已读
        viewModel.markAsRead(newsId);
        // 打开详情页
        openNewsDetail(newsId);
    }

    private void setupCategoryTabs() {
        // 从ViewModel获取分类列表
        List<String> categories = viewModel.getCategories();

        // 添加分类标签
        for (String category : categories) {
            TabLayout.Tab tab = tabLayout.newTab();
            tab.setText(category);
            tabLayout.addTab(tab);
        }

        // 设置标签选择监听
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                viewModel.setCurrentCategory(tab.getText().toString());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void performSearch(String query) {
        isRefreshing = true;
        currentPage = 1;
        viewModel.searchNews(query, currentCategory, currentPage, selectedStartDate, selectedEndDate);
    }

    @Override
    public void onRefresh() {
        refreshNews();
    }

    private void refreshNews() {
        isRefreshing = true;
        currentPage = 1;
        if (!currentSearchQuery.isEmpty()) {
            viewModel.searchNews(currentSearchQuery, currentCategory, currentPage, selectedStartDate, selectedEndDate);
        } else {
            viewModel.refreshNews(currentCategory, selectedStartDate, selectedEndDate);
        }
    }

    private void loadMoreNews() {
        isRefreshing = true;
        currentPage++;
        if (!currentSearchQuery.isEmpty()) {
            viewModel.searchNews(currentSearchQuery, currentCategory, currentPage, selectedStartDate, selectedEndDate);
        } else {
            viewModel.loadMoreNews(currentCategory, currentPage, selectedStartDate, selectedEndDate);
        }
    }

    public void addCategory(String category) {
        viewModel.addCategory(category);
    }

    public void removeCategory(String category) {
        viewModel.removeCategory(category);
    }

    // 新增：显示分类管理对话框
    private void showCategoryManageDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("管理分类");

        // 获取当前分类列表
        List<String> categories = new ArrayList<>(viewModel.getCategories());
        boolean[] checkedItems = new boolean[categories.size()];
        for (int i = 0; i < categories.size(); i++) {
            checkedItems[i] = true; // 默认全选
        }

        // 设置多选列表
        builder.setMultiChoiceItems(categories.toArray(new String[0]), checkedItems,
                (dialog, which, isChecked) -> checkedItems[which] = isChecked);

        // 添加新分类输入框
        EditText input = new EditText(requireContext());
        input.setHint("输入新分类名称");
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.addView(input);
        builder.setView(container);

        builder.setPositiveButton("保存", (dialog, which) -> {
            // 处理分类删除
            for (int i = categories.size() - 1; i >= 0; i--) {
                if (!checkedItems[i]) {
                    String category = categories.get(i);
                    removeCategory(category);
                    categories.remove(i);
                }
            }

            // 处理新分类添加
            String newCategory = input.getText().toString().trim();
            if (!newCategory.isEmpty() && !categories.contains(newCategory)) {
                addCategory(newCategory);
            }

            // 更新标签布局
            updateTabLayout();
            saveCategories();
        });

        builder.setNegativeButton("取消", null);
        builder.show();
    }

    // 新增：更新标签布局
    private void updateTabLayout() {
        tabLayout.removeAllTabs();
        for (String category : viewModel.getCategories()) {
            TabLayout.Tab tab = tabLayout.newTab();
            tab.setText(category);
            tabLayout.addTab(tab);
        }
    }

    // 修改：保存分类到SharedPreferences
    private void saveCategories() {
        SharedPreferences prefs = requireContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        Set<String> categorySet = new HashSet<>(viewModel.getCategories());
        prefs.edit().putStringSet("user_categories", categorySet).apply();
    }

    private void openNewsDetail(String newsId) {
        // 标记为已读
        viewModel.markAsRead(newsId);

        // 打开详情页
        Intent intent = new Intent(getActivity(), NewsDetailActivity.class);
        intent.putExtra("news_id", newsId);
        startActivity(intent);
    }

    // 添加日期选择对话框方法
    private void showDatePickerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_date_picker, null);

        EditText etStartDate = view.findViewById(R.id.et_start_date);
        EditText etEndDate = view.findViewById(R.id.et_end_date);

        etStartDate.setHint("开始日期时间 (yyyy-MM-dd HH:mm:ss)");
        etEndDate.setHint("结束日期时间 (yyyy-MM-dd HH:mm:ss)");

        etStartDate.setText(selectedStartDate);
        etEndDate.setText(selectedEndDate);

        etStartDate.setOnClickListener(v -> showDatePicker(etStartDate));
        etEndDate.setOnClickListener(v -> showDatePicker(etEndDate));

        builder.setView(view)
                .setTitle("选择日期时间范围")
                .setPositiveButton("确定", (dialog, which) -> {
                    selectedStartDate = etStartDate.getText().toString();
                    selectedEndDate = etEndDate.getText().toString();

                    // 新增：立即执行搜索
                    isRefreshing = true;
                    currentPage = 1;
                    if (!currentSearchQuery.isEmpty()) {
                        viewModel.searchNews(currentSearchQuery, currentCategory, currentPage, selectedStartDate, selectedEndDate);
                    } else {
                        viewModel.refreshNews(currentCategory, selectedStartDate, selectedEndDate);
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // 添加日期选择器方法
    private void showDatePicker(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(requireContext(),
                (dateView, year, month, dayOfMonth) -> {
                    // 日期选择完成后弹出时间选择器
                    TimePickerDialog timePicker = new TimePickerDialog(requireContext(),
                            (timeView, hourOfDay, minute) -> {
                                // 时间选择完成后弹出秒选择器
                                AlertDialog.Builder secondPickerBuilder = new AlertDialog.Builder(requireContext());
                                View secondView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_second_picker, null);
                                NumberPicker secondPicker = secondView.findViewById(R.id.second_picker);

                                // 设置秒数范围 (0-59)
                                secondPicker.setMinValue(0);
                                secondPicker.setMaxValue(59);
                                secondPicker.setValue(calendar.get(Calendar.SECOND)); // 默认当前秒数

                                secondPickerBuilder.setView(secondView)
                                        .setTitle("选择秒数")
                                        .setPositiveButton("确定", (dialog, which) -> {
                                            int second = secondPicker.getValue();
                                            // 组合完整日期时间字符串
                                            String date = String.format(Locale.CHINA,
                                                    "%d-%02d-%02d %02d:%02d:%02d",
                                                    year, month + 1, dayOfMonth, hourOfDay, minute, second);
                                            editText.setText(date);
                                        })
                                        .setNegativeButton("取消", null)
                                        .show();
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true); // 24小时制
                    timePicker.show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }
}