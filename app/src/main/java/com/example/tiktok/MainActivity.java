package com.example.tiktok;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.tiktok.Bean.FeedItem;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    // 定义“翻页吸附”
    private androidx.recyclerview.widget.PagerSnapHelper snapHelper = new androidx.recyclerview.widget.PagerSnapHelper();

    List<FeedItem> itemList = new ArrayList<>();
    boolean isLoading = false;//标记是否正在加载数据,防止触发多次刷新
    boolean isRefreshing = false;//标记是否正在下拉刷新,防止触发多次刷新
    int newCount = 10;//每次刷新或者下拉加载条数
    FeedAdapter feedAdapter;
    // false = 双列瀑布流 (默认)
    // true  = 单列全屏
    private boolean isSingleColumn = false;

    //程序启动入口
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //最后做屏幕适配发现最初的设计不能够很好的在全面屏手机展示,就查资料加了这几行代码
        // --- 开启沉浸式体验 (让内容延伸到状态栏后面) ---
        // 1. 全屏显示
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE);

        // 2. 把状态栏设为透明
        getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);

        setContentView(R.layout.activity_main);
        setContentView(R.layout.activity_main);
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        //布局管理器
        // 设置布局管理器 (决定是瀑布流) ---

        //默认是双列,所以先加载双列
        // 1. 创建一个“交错网格”管理器
        // 参数 2：表示要 2 列
        // 参数 VERTICAL：表示垂直向下滚动
        StaggeredGridLayoutManager layoutManager =
                new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);

        // 2. 【关键优化】防止刷新时图片位置乱跳,瀑布流有两个队列,如果左边加载慢layoutmanager会自动把右边的图加载到左边,会出现抖动
        layoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_NONE);

        // 3. 命令 RecyclerView 听从这个管理器的指挥
        recyclerView.setLayoutManager(layoutManager);//布局的配置加载打牌recyclerView

        //数据发送,此时adapter空,但不要紧
        feedAdapter = new FeedAdapter(this, itemList);
        recyclerView.setAdapter(feedAdapter);

        //初始化数据.第一次加载
        loadMockData(itemList);

        //第二次以及以后的加载,滑动到底部之后自动加载
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                //只在往下滑时生效,否则上滑滑到阈值位置也会进行刷新
                if (dy > 0) {
                    //瀑布流由两列,获取最大的那个编号
                    int[] lastPositions = new int[layoutManager.getSpanCount()];
                    layoutManager.findLastVisibleItemPositions(lastPositions);
                    int lastVisible = Math.max(lastPositions[0], lastPositions[1]);
                    //得到总共有多少个
                    int totalItemCount = layoutManager.getItemCount();
                    if (!isLoading && totalItemCount <= lastVisible + 4) {
                        loadMockData(itemList);
                    }
                }
            }
        });

        //下拉刷新控件
        SwipeRefreshLayout swipeRefresh = findViewById(R.id.swipe_refresh);
        //设置刷新圈圈样式
        swipeRefresh.setColorSchemeResources(android.R.color.holo_red_light);
        //给这个刷新控件绑定一个监听器
        swipeRefresh.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            //监听器监听到了之后要执行的逻辑
            public void onRefresh() {
                //刷新逻辑开始

                //模拟网络延迟
                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        //先清空旧数据
                        itemList.clear();
                        isRefreshing = true;
                        //加载数据
                        loadMockData(itemList);
                        isRefreshing = false;
                        //通知adapter强制刷新整个列表
                        feedAdapter.notifyDataSetChanged();
                        //关闭刷新
                        swipeRefresh.setRefreshing(false);
                    }
                }, 1000);

            }
        });

        //获取首页按键
        View btnHome = findViewById(R.id.bt_home);
        ImageView ivSwitchIcon = findViewById(R.id.bt_home).findViewById(R.id.iv_switch_icon);

        //首页点击监听
        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //点击之后首先执行状态反转
                isSingleColumn=!isSingleColumn;
                if(isSingleColumn){
                    recyclerView.setLayoutManager(new LinearLayoutManager(MainActivity.this));
                    //安装吸附助手
                    snapHelper.attachToRecyclerView(recyclerView);
                }
                else {
                    StaggeredGridLayoutManager layoutManager =
                            new StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL);

                    // 2. 【关键优化】防止刷新时图片位置乱跳
                    layoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_NONE);

                    // 3. 命令 RecyclerView 听从这个管理器的指挥
                    recyclerView.setLayoutManager(layoutManager);
                    //卸载媳妇助手
                    snapHelper.attachToRecyclerView(null);
                }
                //告诉适配器更换家具重新渲染
                if (feedAdapter != null) {
                    feedAdapter.setSingleColumn(isSingleColumn);
                }
                //旋转图标
                if (ivSwitchIcon != null) {
                    float rotation = isSingleColumn ? 180f : 0f;
                    ivSwitchIcon.animate().rotation(rotation).setDuration(300).start();
                }
            }
        });
    }

    //初始化假数据 头像 用户名 标题 点赞数 封面
    public void loadMockData(List<FeedItem> itemList) {
        if(isRefreshing){
            isLoading = true;
            //随机生成
            generateData();
            //解锁
            isLoading = false;

        }
        else{
            if (isLoading) return;
            isLoading = true;
            //模拟网络延迟
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    int startPos = itemList.size();
                    //随机生成
                    generateData();
                    if (feedAdapter != null) {
                        feedAdapter.notifyItemRangeInserted(startPos, newCount);
                    }
                    //解锁
                    isLoading = false;
                }
            }, 1000);
        }



    }

    public void generateData() {
        int fixedWidth = 500;//封面固定宽度
        //记录插入数据之前有多少条数据
        int startPos = itemList.size();

        for (int i = 0; i < newCount; i++) {
            //防止图片重复
            int seed = startPos + i;
            //随机封面
            int imgHeight = 500 + (int) (Math.random() * 300);//生成500-800px高度的图片
            String imageUrl = "https://picsum.photos/" + fixedWidth + "/" + imgHeight + "?random=" + seed;

            //随机头像
            String avatarUrl = "https://api.dicebear.com/7.x/avataaars/png?seed=" + seed;

            //用户名
            String userName = "用户名" + seed;

            //随机点赞数
            int likeCount = (int) (Math.random() * 1000);

            //标题
            String baseText = "抖音测试文案";
            int repeatCount = 1 + (int) (Math.random() * 10);
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < repeatCount; j++) {
                sb.append(baseText);
            }
            String title = sb.toString();

            //随机收藏数
            int starCount = (int) (Math.random() * 1000);
            //随机评论数
            int commentCount = (int) (Math.random() * 1000);
            //默认未收藏
            boolean isStared = false;
            //默认未点赞
            boolean isLiked = false;
            //随机转发数
            int shareCount = (int) (Math.random() * 1000);
            FeedItem item = new FeedItem(imageUrl,title,imgHeight,avatarUrl,userName,likeCount,isStared,isLiked,starCount,commentCount, shareCount);
            itemList.add(item);
        }
    }
}