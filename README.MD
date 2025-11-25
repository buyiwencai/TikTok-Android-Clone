# TikTok (Douyin) 经验频道高仿版 - Android 客户端作业

## 📖 项目简介

本项目是 **TikTok研发-国际化生活服务业务-客户端作业** 的提交成果。
项目旨在高仿抖音“经验”频道的双列瀑布流布局，并在此基础上进行了功能扩展。实现了从数据 Mock、瀑布流展示、下拉刷新/上拉加载，到双列/单列布局无缝切换的完整链路。

应用采用 **Java** 语言开发，遵循 Android Material Design 规范，并对图片加载、列表滑动体验进行了深度优化。

## ✨ 功能特性 (Features)

### ✅ 核心作业要求完成度
- [x] **双列瀑布流布局**：使用 `StaggeredGridLayoutManager` 实现交错网格布局。
- [x] **动态高度适配**：根据图片原始比例动态计算 Item 高度，完美复刻“经验”频道视觉效果。
- [x] **UI 组件封装**：包含封面图、标题、头像、用户名、点赞/收藏/评论/分享数等核心元素。
- [x] **交互功能**：
    - 支持点赞（红心动画）、收藏交互。
    - 实时更新点赞数/收藏数状态。
- [x] **数据刷新机制**：
    - **下拉刷新**：集成 `SwipeRefreshLayout`，模拟网络请求延迟。
    - **上拉加载**：监听 `OnScrollListener` 实现无限滚动加载更多 Mock 数据。
- [x] **Mock 数据**：集成 `Picsum` (随机图片) 和 `DiceBear` (随机头像) API，确保数据丰富且动态更新。

### 🚀 加分项与优化 (Bonus)
- [x] **布局动态切换**：支持在“双列瀑布流”与“单列全屏沉浸式”模式间一键切换。
- [x] **单列滑动吸附**：在单列模式下，使用 `PagerSnapHelper` 实现类似抖音主页的“一次滑一页”的吸附效果。
- [x] **沉浸式体验**：实现了透明状态栏与全屏显示，内容延伸至状态栏后方，视觉体验更佳。
- [x] **图片加载优化**：使用 **Glide** 库处理图片缓存、圆形头像裁剪及加载错误占位。
- [x] **防抖动优化**：解决了瀑布流刷新时图片位置闪烁和乱跳的问题。
- [x] **多端屏幕适配**: 在平板、高分辨率手机、低分辨率模拟器上界面美观度均经过验证。

## 🛠 技术栈 (Tech Stack)

*   **语言**: Java
*   **核心组件**: RecyclerView, SwipeRefreshLayout, CardView, ConstraintLayout
*   **图片加载**: [Glide 4.x](https://github.com/bumptech/glide)
*   **架构模式**: MVC (Model-View-Controller)

## 📂 项目结构

```
com.example.tiktok
├── Bean
│   └── FeedItem.java        // 数据实体类 (包含封面、标题、高度、交互状态等)
├── View
│   └── ViewHolder.java      // RecyclerView.ViewHolder 基类
├── FeedAdapter.java         // 核心适配器 (处理多布局逻辑：单列/双列及动态高度)
└── MainActivity.java        // 主界面 (处理业务逻辑、刷新加载、布局切换、沉浸式状态栏)
```

## 💡 核心技术实现与难点解决

在开发过程中，针对作业要求及用户体验优化，重点解决了以下 5 个技术问题：

### 1. 瀑布流图片高度动态适配
**问题描述**：瀑布流如果高度固定，会导致图片变形；如果完全自适应，加载过程中可能会出现布局跳动。
**解决方案**：在 `FeedAdapter` 中，根据屏幕宽度动态计算 Item 宽高。
```java
// 算法逻辑
int itemWidth = (screenWidth / 2) - 20; // 计算单列宽度
float scaleRatio = (float) item.imgHeight / 500; // 获取原始比例
int finalHeight = (int) (itemWidth * scaleRatio); // 计算最终显示高度
```
这样保证了图片按照原始比例展示，且在渲染前确定了 View 高度，提升了渲染性能。

### 2. 双列/单列模式的无缝切换与回收
**问题描述**：需要在运行时动态改变布局结构，且单列模式需要类似 ViewPager 的翻页手感，而双列不需要。
**解决方案**：在 `MainActivity` 中通过标志位控制 `LayoutManager` 的切换，并动态绑定 `SnapHelper`。
```java
if (isSingleColumn) {
    // 切换为线性布局
    recyclerView.setLayoutManager(new LinearLayoutManager(this));
    // 开启“翻页吸附”效果
    snapHelper.attachToRecyclerView(recyclerView);
} else {
    // 切换为瀑布流
    recyclerView.setLayoutManager(staggeredManager);
    // 移除吸附效果
    snapHelper.attachToRecyclerView(null);
}
feedAdapter.setSingleColumn(isSingleColumn); // 通知 Adapter 切换 Item 布局文件
```

### 3. 瀑布流刷新时的“位置跳动”问题
**问题描述**：使用 `StaggeredGridLayoutManager` 进行下拉刷新或加载更多时，由于布局重排机制，顶部图片经常会左右互换位置，导致视觉闪烁。
**解决方案**：通过设置 Gap 策略来阻止非必要的重排，并配合 Adapter 的 notify 方法。
```java
layoutManager.setGapStrategy(StaggeredGridLayoutManager.GAP_HANDLING_NONE);
// 配合 feedAdapter.notifyDataSetChanged() 确保数据源变更时布局状态的稳定性。
```

### 4. 下拉刷新时的“黑屏闪烁”问题
**现象**: `SwipeRefreshLayout` 触发刷新时，如果先执行 `list.clear()`，适配器会检测到数据为空并刷新 UI，导致屏幕瞬间变成空白，体验极差。
**优化思路**: 优化异步时序逻辑。摒弃“先清空 -> 再请求”的传统做法，利用 Handler 回调特性，将数据清理 (`clear`) 与新数据装载 (`addAll`) 延后至同一时间点执行。
**结果**: 实现了**无感刷新**，利用 UI 线程的原子性让清空和填充在视觉上瞬间完成。

### 5. 图片预加载与缓存策略
**需求**: 瀑布流包含大量高清图片，若不优化，快速滑动时会出现明显的占位符。
**优化方案**:
*   **Glide 智能缓存**: 利用 Glide 的三级缓存机制，重复出现的图片（如头像）直接从内存读取。
*   **预加载阈值**: 在 `OnScrollListener` 中设置“水位线”。
```java
// 当剩余未显示的 Item 数量小于等于 4 时，提前触发加载
if (!isLoading && totalItemCount <= lastVisible + 4) {
     loadMockData(itemList);
}
```
**结果**: 用户在滑动浏览时，下一页的数据通常已经在后台加载完毕，滑动体验极其丝滑。

## 📸 运行截图 (Screenshots)

为了验证适配性，分别在 **高分辨率真机** 与 **低分辨率模拟器** 上进行了测试。

### 1. 双列瀑布流模式 (Default)
| 高分辨率真机 | 低分辨率模拟器 |
| :---: | :---: |
| <img src="展示图片/高分辨率真机瀑布流.png" width="300"/> | <img src="展示图片/低分辨率虚拟机瀑布流.png" width="300"/> |
| *完美适配 Grid 布局，图片无拉伸* | *低配机型也能保持间距美观* |

### 2. 单列沉浸式模式 (Switched)
| 高分辨率真机 | 低分辨率模拟器 |
| :---: | :---: |
| <img src="展示图片/高分辨率真机单列.png" width="300"/> | <img src="展示图片/低分辨率虚拟机单列.png" width="300"/> |
| *全屏沉浸体验，状态栏透明* | *支持翻页吸附，一次滑一张* |

## 🏃 如何运行

1.  克隆本项目到本地。
2.  使用 **Android Studio** 打开项目根目录。
3.  等待 Gradle Sync 完成。
4.  连接 Android 真机或模拟器（建议 API 23+）。
5.  点击 Run 运行。

---

**感谢您的审阅！**
```