package com.java.zhengzhexin.ui.history;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.java.zhengzhexin.R;
import com.java.zhengzhexin.ui.detail.NewsDetailActivity;
import com.java.zhengzhexin.ui.newslist.NewsAdapter;
import com.java.zhengzhexin.ui.newslist.NewsViewModel;
import com.java.zhengzhexin.ui.newslist.OnNewsClickListener;

// 与 FavoriteFragment 类似，但观察历史数据
public class HistoryFragment extends Fragment implements OnNewsClickListener {

    private NewsViewModel viewModel;
    private RecyclerView recyclerView;
    private NewsAdapter adapter;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvEmpty = view.findViewById(R.id.tv_empty);
        viewModel = new ViewModelProvider(requireActivity()).get(NewsViewModel.class);
        recyclerView = view.findViewById(R.id.recycler_view);

        // 初始化适配器，传递this作为点击监听器
        adapter = new NewsAdapter(this);
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // 观察历史数据
        viewModel.getReadNews().observe(getViewLifecycleOwner(), newsList -> {
            adapter.submitList(newsList);
            // 检查空状态
            tvEmpty.setVisibility(newsList == null || newsList.isEmpty()
                    ? View.VISIBLE : View.GONE);
            recyclerView.setVisibility(newsList != null && !newsList.isEmpty()
                    ? View.VISIBLE : View.GONE);
        });
    }

    // 实现点击事件接口
    @Override
    public void onNewsClick(String newsId) {
        // 标记为已读
        viewModel.markAsRead(newsId);
        // 打开详情页
        openNewsDetail(newsId);
    }

    private void openNewsDetail(String newsId) {
        Intent intent = new Intent(getActivity(), NewsDetailActivity.class);
        intent.putExtra("news_id", newsId);
        startActivity(intent);
    }
}