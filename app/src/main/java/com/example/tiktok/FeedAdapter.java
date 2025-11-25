package com.example.tiktok;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tiktok.Bean.FeedItem;
import com.example.tiktok.View.ViewHolder;

import java.util.List;

public class FeedAdapter extends RecyclerView.Adapter<ViewHolder> {


    //接收MainActivity传输过来的数据
    private Context context;//java类需要调用系统授权才能得到View和Glide
    private List<FeedItem> itemList;//用来装传递来的数据
    public static final int TYPE_STAGGERED = 0;//双列瀑布流
    public static final int TYPE_SINGLE = 1;//单列;
    private boolean isSingleColumn = false;//默认是双列

    //构造函数获取mainActivity的资源
    public FeedAdapter(Context context,List<FeedItem> itemList){
        this.context = context;
        this.itemList = itemList;
    }

    public void setSingleColumn(boolean isSingleColumn) {
        this.isSingleColumn = isSingleColumn;
        notifyDataSetChanged();//强制发布全局更新绘制,无动画瞬间完成,notifyItemInserted是有动画的
    }

    //把xml文件解析成java对象,把解析出来的对象交给onBindViewHolder填充数据
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if(isSingleColumn)//如果是单列就解析item_single
            return new SingleHolder(LayoutInflater.from(context).inflate(R.layout.item_single, parent, false));
        else//否则就是解析item_feed
            return new WaterfallHolder(LayoutInflater.from(context).inflate(R.layout.item_feed, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder baseHolder, int position) {
        //最开始写的时候只写了双列,后来有了单列才提取的父类
        //判断ViewHolder类型执行相关逻辑
        //单列
        if(baseHolder instanceof SingleHolder){
            SingleHolder holder = (SingleHolder) baseHolder;
            //取出数据
            FeedItem item = itemList.get(position);//单列展示只展示1张卡片,所以返回对应滑动到的那个position的卡片

            //填数据
            //头像
            Glide.with(holder.ivAvatar.getContext())
                    .load(item.avatarUrl) // 这里传入的是 String 类型的 URL
                    .circleCrop()//头像变圆
                    .placeholder(android.R.color.darker_gray) // 加载中显示的占位图,这里采用系统自带的灰色
                    .error(android.R.drawable.stat_notify_error) // 加载失败显示的图片
                    .into(holder.ivAvatar); // 将加载好的图片设置到 ImageView 上
            //爱心图片
            if(item.isLiked){
                holder.ivLike.setImageResource(R.drawable.ic_heart_red);
            }else{
                holder.ivLike.setImageResource(R.drawable.ic_heart_solid_translucent);
            }
            //评论图片
            holder.ivCommentDots.setImageResource(R.drawable.ic_comment_dots);
            //收藏图片
            if(item.isStared){
                holder.ivStar.setImageResource(R.drawable.ic_stared_rounded);
            }else{
                holder.ivStar.setImageResource(R.drawable.ic_star_rounded);
            }
            //分享图片
            holder.ivShareCurved.setImageResource(R.drawable.ic_share_curved);
            //展示的图片
            Glide.with(holder.ivCover.getContext())
                    .load(item.imageUrl) // 这里传入的是 String 类型的 URL
                    .placeholder(android.R.color.black) //黑色占位
                    .error(android.R.drawable.stat_notify_error) // 加载失败显示的图片
                    .into(holder.ivCover); // 将加载好的图片设置到 ImageView 上


            //作者名
            holder.tvAuthor.setText(item.userName);
            //标题
            holder.tvTitle.setText(item.title);
            //点赞数
            holder.tvLikeCount.setText(String.valueOf(item.likeCount));
            //评论数
            holder.tvCommentCount.setText(String.valueOf(item.commentCount));
            //分享数
            holder.tvShareCount.setText(String.valueOf(item.shareCount));
            //收藏数
            holder.tvStarCount.setText(String.valueOf(item.starCount));

            //爱心点击事件
            holder.ivLike.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v){
                    item.isLiked = !item.isLiked;
                    if (item.isLiked) {
                        item.likeCount++;
                        //点亮爱心
                        holder.ivLike.setImageResource(R.drawable.ic_heart_red);
                        //点赞数更新
                        holder.tvLikeCount.setText(String.valueOf(item.likeCount));
                    }else{
                        item.likeCount--;
                        //熄灭爱心
                        holder.ivLike.setImageResource(R.drawable.ic_heart_solid_translucent);
                        //点赞数更新
                        holder.tvLikeCount.setText(String.valueOf(item.likeCount));
                    }
                }
            });

            //收藏点击事件
            holder.ivStar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v){
                    item.isStared = !item.isStared;
                    if (item.isStared) {
                        item.starCount++;
                        //点亮star
                        holder.ivStar.setImageResource(R.drawable.ic_stared_rounded);
                        //收藏数更新
                        holder.tvStarCount.setText(String.valueOf(item.starCount));
                    }else{
                        item.starCount--;
                        //熄灭star
                        holder.ivStar.setImageResource(R.drawable.ic_star_rounded);
                        //收藏数更新
                        holder.tvStarCount.setText(String.valueOf(item.starCount));
                    }
                }
            });
        }

        //瀑布流逻辑
        else{
            WaterfallHolder holder = (WaterfallHolder) baseHolder;
            //取出数据
            FeedItem item = itemList.get(position);

            //设置高度是因为瀑布流的
            //动态计算高度
            //获取手机屏幕宽度
            int screenWidth = context.getResources().getDisplayMetrics().widthPixels;
            // 估算每一列的宽度,屏幕一半,再减去一点点间距误差
            int itemWidth = (screenWidth / 2) - 20;
            //算出 Mock 数据的原始比例 (高度 / 宽度)
            float scaleRatio = (float) item.imgHeight / 500;
            //算出在当前手机上应该显示的高度
            int finalHeight = (int) (itemWidth * scaleRatio);
            ViewGroup.LayoutParams params = holder.ivCover.getLayoutParams();
            params.height = finalHeight;
            holder.ivCover.setLayoutParams(params);

            //填数据
            //封面
            Glide.with(holder.ivCover.getContext())
                    .load(item.imageUrl) // 这里传入的是 String 类型的 URL
                    .placeholder(android.R.color.darker_gray) // 加载中显示的占位图,这里采用系统自带的灰色
                    .error(android.R.drawable.stat_notify_error) // 加载失败显示的图片
                    .into(holder.ivCover); // 将加载好的图片设置到 ImageView 上
            //标题
            holder.tvTitle.setText(item.title);
            //头像
            Glide.with(holder.ivAvatar.getContext())
                    .load(item.avatarUrl) // 这里传入的是 String 类型的 URL
                    .circleCrop()//头像变圆
                    .placeholder(android.R.color.darker_gray) // 加载中显示的占位图,这里采用系统自带的灰色
                    .error(android.R.drawable.stat_notify_error) // 加载失败显示的图片
                    .into(holder.ivAvatar); // 将加载好的图片设置到 ImageView 上
            //作者名
            holder.tvAuthor.setText(item.userName);
            //爱心图片
            if(item.isLiked){
                holder.ivLike.setImageResource(R.drawable.ic_heart_red);
            }else{
                holder.ivLike.setImageResource(R.drawable.ic_heart_gray);
            }
            //点赞数
            holder.tvLikeCount.setText(String.valueOf(item.likeCount));

            //设置爱心点击事件
            holder.ivLike.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v){
                    item.isLiked = !item.isLiked;
                    if (item.isLiked) {
                        item.likeCount++;
                        //点亮爱心
                        holder.ivLike.setImageResource(R.drawable.ic_heart_red);
                        //点赞数更新
                        holder.tvLikeCount.setText(String.valueOf(item.likeCount));
                    }else{
                        item.likeCount--;
                        //熄灭爱心
                        holder.ivLike.setImageResource(R.drawable.ic_heart_gray);
                        //点赞数更新
                        holder.tvLikeCount.setText(String.valueOf(item.likeCount));
                    }
                }
            });

        }
        }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    @Override
    public int getItemViewType(int position) {
        if(isSingleColumn)
            return TYPE_SINGLE;
        else
            return TYPE_STAGGERED;
    }

    //下面就是用来获取在xml中定义的控件

    //瀑布流控件
    static class WaterfallHolder extends ViewHolder {
        //控件
        ImageView ivCover;
        TextView tvTitle;
        ImageView ivAvatar;
        TextView tvAuthor;
        ImageView ivLike;
        TextView tvLikeCount;
        public WaterfallHolder(@NonNull View itemView){
            super(itemView);
            ivCover = itemView.findViewById(R.id.iv_cover);
            tvTitle = itemView.findViewById(R.id.tv_title);
            ivAvatar = itemView.findViewById(R.id.iv_avatar);
            tvAuthor = itemView.findViewById(R.id.tv_author);
            ivLike = itemView.findViewById(R.id.iv_like);
            tvLikeCount = itemView.findViewById(R.id.tv_like_count);
        }

    }

    //单列控件
    static class SingleHolder extends ViewHolder {
        TextView tvAuthor, tvTitle, tvLikeCount, tvCommentCount, tvStarCount, tvShareCount;
        ImageView ivAvatar, ivLike, ivCommentDots, ivStar, ivShareCurved, ivCover;

        public SingleHolder(@NonNull View itemView) {
            super(itemView);
            tvAuthor = itemView.findViewById(R.id.tv_author);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvLikeCount = itemView.findViewById(R.id.tv_like_count);
            tvCommentCount = itemView.findViewById(R.id.tv_comment_count);
            tvStarCount = itemView.findViewById(R.id.tv_star_count);
            tvShareCount = itemView.findViewById(R.id.tv_share_count);

            ivAvatar = itemView.findViewById(R.id.iv_avatar);
            ivLike = itemView.findViewById(R.id.iv_like);
            ivCommentDots = itemView.findViewById(R.id.iv_comment_dots);
            ivStar = itemView.findViewById(R.id.iv_star_rounded);
            ivShareCurved = itemView.findViewById(R.id.iv_share_curved);
            ivCover = itemView.findViewById(R.id.iv_cover);
        }
    }
}
