package com.example.data

import com.example.model.Episode
import com.example.model.Story
import com.example.model.StoryComment

object StoryCatalog {

    val stories: List<Story> = (
        trueSpiritualStories +
            folkloreStories +
            urbanMysteryStories +
            bedtimeStrangeStories
        )

    val initialComments: Map<String, List<StoryComment>> = mapOf(
        "story_ban_muong" to listOf(
            StoryComment(
                id = "c1",
                storyId = "story_ban_muong",
                author = "Trần Quốc Bảo",
                content = "Đeo tai nghe lúc 12 giờ đêm nghe đủ 10 tập liền mạch, từ đêm đầu sương trắng đến đoạn tìm thấy chiếc chuông đồng mà nổi hết da gà.",
                createdAtText = "2 giờ trước"
            ),
            StoryComment(
                id = "c2",
                storyId = "story_ban_muong",
                author = "Hoàng Thu Hà",
                content = "Giọng đọc Charon trầm ấm mà nhấn nhá chỗ thì thầm nghe thật sự ám ảnh như người già trong làng kể chuyện.",
                createdAtText = "Hôm qua"
            )
        ),
        "story_gieng_co" to listOf(
            StoryComment(
                id = "c3",
                storyId = "story_gieng_co",
                author = "Nguyễn Văn Tùng",
                content = "Quê nội mình ngoài Bắc cũng có giếng đá ong cổ dưới gốc đa, mạch truyện 10 tập mở dần đến tấm bia cổ cuốn hút quá.",
                createdAtText = "3 ngày trước"
            )
        ),
        "story_phong_404" to listOf(
            StoryComment(
                id = "c4",
                storyId = "story_phong_404",
                author = "Lê Minh Anh",
                content = "Nghe liền 10 tập từ phòng 404 sang tận bí mật phòng 403 và hộp nhạc sân thượng, phải bật hẹn giờ tắt 30 phút luôn.",
                createdAtText = "5 giờ trước"
            )
        ),
        "story_ben_do_gao" to listOf(
            StoryComment(
                id = "c5",
                storyId = "story_ben_do_gao",
                author = "Phạm Duy Khương",
                content = "Truyện dân gian vùng châu thổ nghe rất có hồn, đoạn chiếc đèn lụa đỏ dẫn qua sương đêm cảm động thật sự.",
                createdAtText = "1 ngày trước"
            )
        ),
        "story_tau_dien_dem" to listOf(
            StoryComment(
                id = "c6",
                storyId = "story_tau_dien_dem",
                author = "Đỗ Hải Đăng",
                content = "Bối cảnh sân ga số 4 tắt đèn bảo trì đọc rất chân thật, từng tập nối tiếp nhau rất mượt.",
                createdAtText = "6 giờ trước"
            )
        ),
        "story_tiem_tra_dem" to listOf(
            StoryComment(
                id = "c7",
                storyId = "story_tiem_tra_dem",
                author = "Vũ Ngọc Diệp",
                content = "Mục Ngủ ngon cùng truyện lạ nghe êm dịu cực kỳ, tiếng mưa đêm trộn giọng kể giúp mình dễ ngủ hẳn.",
                createdAtText = "Hôm qua"
            )
        )
    )

    fun findStory(storyId: String): Story? = stories.find { it.id == storyId }

    fun findEpisode(episodeId: String): Pair<Story, Episode>? {
        for (story in stories) {
            val ep = story.episodes.find { it.id == episodeId }
            if (ep != null) return story to ep
        }
        return null
    }
}
