package com.example.tiktok.Bean;

public class FeedItem {

    public String imageUrl;   // 封面图 URL (网络地址)
    public String title;      // 标题文字
    public int imgHeight;     // 图片高度 (瀑布流核心)

    public String avatarUrl;  // 头像 URL
    public String userName;   // 用户名

    // 3. 交互数据
    public int likeCount;     // 点赞数字
    public boolean isStared;  //是否收藏
    public boolean isLiked;   // 我是否点过赞 (决定爱心是红的还是灰的)

    public int starCount;     //收藏数
    public int commentCount;  //评论数
    public int shareCount;    //分享数

    public FeedItem(String imageUrl, String title, int imgHeight, String avatarUrl, String userName, int likeCount, boolean isStared, boolean isLiked, int starCount, int commentCount, int shareCount) {
        this.imageUrl = imageUrl;
        this.title = title;
        this.imgHeight = imgHeight;
        this.avatarUrl = avatarUrl;
        this.userName = userName;
        this.likeCount = likeCount;
        this.isStared = isStared;
        this.isLiked = isLiked;
        this.starCount = starCount;
        this.commentCount = commentCount;
        this.shareCount = shareCount;
    }


}