# Câu 3: Xử lý Newsfeed phức tạp

## Tóm tắt giải pháp

Em sẽ tổ chức newsfeed như sau:

1. Dùng sealed class để phân loại từng loại nội dung, mỗi loại map sang một viewType riêng trong
   RecyclerView.Adapter.
   onCreateViewHolder sẽ inflate đúng layout theo viewType, còn onBindViewHolder bind dữ liệu tương
   ứng.
   sealed class FeedItem {
   data class TextPost(...)   : FeedItem()
   data class ImagePost(...)  : FeedItem()
   data class AlbumPost(...)  : FeedItem()
   data class VideoPost(...)  : FeedItem()
   data class CarouselSlide(...) : FeedItem()  // item ngang mỗi 10-20 bài
   }
   Việc inject CarouselSlide vào list được xử lý ở tầng ViewModel/Repository
   (không phải ở Adapter), giữ Adapter "dumb" và dễ test.
   Nếu mỗi post có ID duy nhất, set setHasStableIds(true) và override getItemId() trong Adapter để
   DiffUtil và item animator hoạt động chính xác hơn.

2. Rich Text Parser:
   Dùng Regex để parse từng loại token trong chuỗi text:

Hashtag: pattern #\w+
Mention: pattern @\w+
Link: URL pattern https?://...

Sau khi parse xong, apply vào SpannableStringBuilder với span tương ứng cho từng loại:
ForegroundColorSpan để đổi màu, ClickableSpan để xử lý click (cho hashtag và mention), URLSpan cho
link. Cuối cùng set movementMethod = LinkMovementMethod.getInstance() trên TextView để click hoạt
động.
Nên cache kết quả SpannableString đã parse theo postId để tránh parse lại mỗi lần ViewHolder được
bind khi scroll.

3. Album ảnh
   Xử lý theo số lượng ảnh, dùng ConstraintLayout hoặc custom ViewGroup để layout linh hoạt:

1 ảnh → full width, giữ aspect ratio gốc (tránh layout shift)
2 ảnh → 2 cột ngang bằng nhau
3 ảnh → 1 ảnh lớn trái + 2 ảnh nhỏ phải xếp dọc
4 ảnh → grid 2×2
5+ ảnh → grid 2×2 + ô cuối overlay +N (click mở full gallery)

Quan trọng: cố định aspect ratio container từ trước (ví dụ 4:3) để RecyclerView không bị nhảy layout
khi ảnh load xong. Dùng Glide với placeholder cùng kích thước.

4. Auto-play video
   Dùng ExoPlayer (không dùng MediaPlayer — quá cũ và nặng).
   Điểm mấu chốt: chỉ tạo 1 instance ExoPlayer duy nhất cho toàn bộ feed, attach/detach vào
   ViewHolder khi scroll.
   Tạo nhiều instance sẽ ngốn RAM và crash trên thiết bị yếu.
   Flow xử lý:
   RecyclerView.addOnScrollListener
   → tính toán ViewHolder nào visible nhiều nhất (dựa vào % diện tích trên màn hình)
   → detach ExoPlayer khỏi ViewHolder cũ
   → attach ExoPlayer vào ViewHolder mới, gọi play()
   → pause tất cả video khác
   Mặc định muted (volume = 0f), user tap để bật tiếng. Khi ViewHolder bị recycle → detach
   ExoPlayer, release surface.
5. Carousel item
   CarouselSlide là một viewType đặc biệt trong Adapter, bên trong là một ViewPager2 (hoặc
   horizontal RecyclerView) hiển thị các slide.
   Cần chú ý:

Dùng RecycledViewPool chia sẻ giữa outer RecyclerView và inner RecyclerView để tái sử dụng
ViewHolder hiệu quả
Lưu lại scroll state của carousel theo position để tránh reset về slide 1 khi scroll ra ngoài rồi
quay lại

6. Performance:
   DiffUtil (hoặc AsyncListDiffer) để update list tối ưu, không notifyDataSetChanged()
   RecycledViewPool chia sẻ giữa nested RecyclerView
   ViewStub cho các layout phức tạp (album, carousel) — chỉ inflate khi thực sự cần
   Glide với preload() + diskCacheStrategy(ALL) để prefetch ảnh sắp xuất hiện