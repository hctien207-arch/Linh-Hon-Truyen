package com.example.data

import com.example.R
import com.example.model.ArtworkStyle
import com.example.model.Episode
import com.example.model.Story
import com.example.model.StoryCategory

internal val urbanMysteryStories: List<Story> = listOf(
    Story(
        id = "story_phong_404",
        title = "Căn Phòng Trọ Số 404 Khu Tập Thể Cũ",
        subtitle = "Những điều kỳ lạ sau 12 giờ đêm",
        category = StoryCategory.URBAN_MYSTERY,
        narrator = "Charon",
        listenCount = 198400L,
        badgeText = "Full",
        synopsis = "Giá thuê rẻ bất ngờ ở khu tập thể xây từ thập niên tám mươi khiến Hoàng dọn vào ở ngay giữa tháng cô hồn. Từ đêm đầu tiên, chiếc đồng hồ treo tường luôn đứng kim lúc 00:14 và cánh tủ gỗ cũ mở ra hành trình mười tập giải mã bí ẩn cả dãy tầng bốn.",
        tags = listOf("Khu tập thể cũ", "Đô thị", "Tháng Bảy", "Kỳ bí"),
        artwork = ArtworkStyle.ROOM_404,
        coverDrawableRes = R.drawable.img_cover_phong_404_1796315596387,
        coverDrawableName = "img_cover_phong_404_1796315596387",
        episodes = listOf(
            Episode(
                id = "ep_p404_1",
                storyId = "story_phong_404",
                number = 1,
                title = "Tập 1: Chìa khóa rỉ sét",
                durationSeconds = 195,
                paragraphs = listOf(
                    "[calm] Người xưa có câu... Nhà vắng người ở thì âm khí tụ, phòng đóng cửa lâu thì bóng cũ còn vương. [pause=0.5] Khu tập thể C4 nằm sâu cuối con ngõ nhỏ Hà Nội, hành lang tầng bốn quanh năm ẩm mốc chỉ có một bóng đèn vàng vọt hắt xuống cầu thang.",
                    "[slow] Căn phòng 404 nằm tận cuối dãy, cánh cửa gỗ sơn xanh đã bong tróc để lộ những vết xước mảnh như vết móng tay ở mặt trong. Bà chủ nhà trao chìa khóa ngay ngoài hành lang mà nhất quyết không bước qua bậu cửa... chỉ dặn nhỏ đừng bao giờ mở ngăn tủ trên cùng.",
                    "[eerie] Đêm đầu tiên, khi phố xá đã chìm vào tĩnh mịch sau mười hai giờ, Hoàng bỗng nghe tiếng nước nhỏ từng giọt... tõm... tõm trong phòng tắm dù van khóa đã siết chặt từ chiều. [pause=0.8]",
                    "[serious] Bước ra kiểm tra, cậu chết lặng khi nhìn vào tấm gương bám hơi sương... Trên mặt kính lạnh hiện lên nét chữ viết vội bằng đầu ngón tay... [whispering] Đừng ngoái lại... nó đang đứng ngay sau vai cậu đấy..."
                )
            ),
            Episode(
                id = "ep_p404_2",
                storyId = "story_phong_404",
                number = 2,
                title = "Tập 2: Tiếng bước chân trên trần nhà",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[slow] Không thể chợp mắt, Hoàng ngồi tựa lưng vào đầu giường, mắt dán chặt lên mảng trần bê tông loang lổ. Đúng không giờ mười bốn phút... tiếng bước chân nặng nề bắt đầu dậm chậm rãi ngay trên đỉnh đầu, dù bên trên tầng bốn chỉ là sân thượng bỏ hoang khóa kín.",
                    "[eerie] Cùng lúc ấy, chiếc tủ gỗ lim ở góc phòng bỗng rung nhẹ, cánh cửa tự hé ra một khe tối đen. [pause=0.8] Từ trong khoảng tối nồng mùi gỗ mục... có tiếng gõ tay khẽ khàng ba nhịp... cốc... cốc... cốc... [whispering] Chìa khóa... trả lại chỗ cũ cho tôi...",
                    "[serious] Hoàng lấy hết bình tĩnh bật đèn bàn rọi thẳng về phía góc tường. Khoang tủ trống rỗng chỉ đầy bụi thời gian, nhưng dưới đáy ngăn trên cùng rơi ra một cuốn sổ tay bìa sờn mép.",
                    "[calm] Trang cuối cuốn sổ viết nét chữ run rẩy của người thuê trọ năm năm trước... Hãy mở ngăn ván hai lớp phía sau tủ gỗ trước đêm thứ bảy nếu không muốn mãi nghe tiếng gõ cửa lúc không giờ mười bốn."
                )
            ),
            Episode(
                id = "ep_p404_3",
                storyId = "story_phong_404",
                number = 3,
                title = "Tập 3: Cuốn sổ tay năm 1995",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[slow] Sáng hôm sau, Hoàng mang cuốn sổ tay xuống hỏi bác bảo vệ già ngồi uống trà ở chân cầu thang. Vừa thấy nét chữ trên bìa sổ, tay bác khựng lại làm chén nước chè sánh ra mặt bàn gỗ. [pause=0.5]",
                    "[serious] Bác kể đó là sổ ghi chép của anh Hòa, một sinh viên kiến trúc từng trọ ở phòng bốn trăm linh bốn hồi năm một chín chín lăm. Đêm mưa bão năm ấy, anh Hòa lên cơn đau tim đột ngột ngay trong phòng sau khi vừa giấu chiếc chìa khóa hòm kỷ vật của mẹ vào hốc tường phía sau tủ gỗ.",
                    "[eerie] Từ sau ngày gia đình đưa anh về quê, ai đến thuê căn phòng cuối hành lang cũng gặp cảnh kim đồng hồ dừng lại đúng không giờ mười bốn, và tiếng gõ khe khẽ nhắc tìm lại món đồ còn sót. [pause=0.8] Trở lên phòng lúc chiều tà, Hoàng đưa tay gõ nhẹ vào vách hậu chiếc tủ gỗ lim... Quả nhiên bên trong phát ra tiếng rỗng bộp bộp khác hẳn gỗ đặc. [whispering] Mở ra đi... ngay phía sau tấm ván mỏng ấy...",
                    "[calm] Tim đập thình thịch, Hoàng dùng mũi kéo khẽ nạy chiếc đinh rỉ sét ở góc tủ. Một tấm ván ép trượt sang bên, để lộ chiếc hộp sắt nhỏ bọc khăn mùi soa đã ngả màu vàng úa."
                )
            ),
            Episode(
                id = "ep_p404_4",
                storyId = "story_phong_404",
                number = 4,
                title = "Tập 4: Đêm thứ bảy & Chiếc nhẫn bạc",
                durationSeconds = 240,
                paragraphs = listOf(
                    "[calm] Bên trong chiếc hộp sắt là chiếc nhẫn bạc cũ cùng lá thư anh Hòa viết gửi mẹ nhưng chưa kịp đem ra bưu điện. Nhờ địa chỉ cũ còn lưu ở tổ dân phố, Hoàng và bác bảo vệ tìm được người em gái của anh Hòa để trao tận tay kỷ vật sau gần ba mươi năm thất lạc.",
                    "[slow] Tối thứ bảy hôm đó, Hoàng mua một bó hoa cúc vàng, đĩa quả ngọt và ba nén nhang trầm đặt trang trọng trên chiếc bàn gỗ sạch sẽ quay mặt ra cửa sổ tầng bốn. [pause=0.5] Khi đồng hồ trên tường chạm đúng không giờ mười bốn phút, cây kim giây khẽ khựng một nhịp rồi bất ngờ chạy tiếp tích tắc đều đặn.",
                    "[eerie] Căn phòng 404 bỗng nhẹ hẳn đi, nhưng kỳ lạ thay... tiếng bước chân dậm đều trên trần bê tông sân thượng vẫn chưa chấm dứt. [pause=0.8] Một tiếng gõ nhẹ vang lên từ bức tường ngăn sang căn phòng 403 bên cạnh... [whispering] Phòng bên cạnh... đồng hồ hành lang vẫn đứng kim rồi...",
                    "[calm] Hoàng nhìn qua khe cửa hé mở: phòng 403 đối diện đã khóa cửa cài then bằng hai ổ khóa rỉ sét suốt gần hai chục năm nay chưa từng có bóng người ra vào."
                )
            ),
            Episode(
                id = "ep_p404_5",
                storyId = "story_phong_404",
                number = 5,
                title = "Tập 5: Ổ khóa rỉ sét bên phòng 403",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[slow] Sáng hôm sau, Hoàng đem chuyện bức tường thông gió sang hỏi bác bảo vệ và mấy cụ hàng xóm lâu năm ở tầng ba. Ai cũng lắc đầu bảo phòng 403 thuộc quyền sở hữu của một ông giáo dạy nhạc đã chuyển đi biệt tích từ lâu.",
                    "[serious] Điều đáng sợ là ban đêm khi Hoàng áp tai vào bức tường chung giữa hai phòng, cậu luôn nghe thấy tiếng dây đàn dương cầm cũ rích vang lên một nốt trầm lẻ loi... tùng... tùng... vào đúng lúc nửa đêm. [pause=0.5]",
                    "[eerie] Chiều tối thứ ba, bà tổ trưởng dân phố tìm gặp Hoàng nhờ chứng kiến việc mở khóa niêm phong phòng 403 để kiểm tra đường ống nước bị rò rỉ thấm xuống trần tầng dưới. [pause=0.8] Khi thanh xà beng bẩy bung ổ khóa đồng xanh rỉ, cánh cửa vừa hé mở đã tỏa ra mùi gỗ thông ẩm trộn mùi giấy nhạc cũ... [whispering] Cuối cùng cũng có người bước vào...",
                    "[calm] Giữa căn phòng trống không chỉ có một chiếc giá nhạc bằng sắt han gỉ và bản nhạc viết tay dở dang đặt cạnh ô cửa sổ bám đầy mạng nhện."
                )
            ),
            Episode(
                id = "ep_p404_6",
                storyId = "story_phong_404",
                number = 6,
                title = "Tập 6: Bản nhạc viết dở trên khung cửa",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[slow] Hoàng nhặt bản nhạc viết tay bằng bút chì trên chiếc giá sắt, thấy góc phải ghi rõ tên bản nhạc Ru Đêm Mùa Hạ cùng chữ ký tắt của thầy giáo Hoàng Minh.",
                    "[serious] Bác bảo vệ đứng bên cạnh chợt nhớ ra: ông giáo dạy nhạc năm xưa có cô con gái nhỏ bị bệnh tim bẩm sinh, ông viết bản nhạc này định tặng sinh nhật con nhưng cô bé không qua khỏi mùa hè năm đó, nên ông lặng lẽ khóa cửa bỏ đi biệt xứ mang theo nỗi đau không thể nguôi. [pause=0.5]",
                    "[eerie] Đêm ấy trong phòng 404, chiếc radio cũ của Hoàng bỗng tự động rè lên rồi phát ra tiếng đàn mộc mạc đúng giai điệu viết trên tờ giấy nhạc lúc chiều. [pause=0.8] Tiếng thì thầm thoảng qua hơi lạnh ban công... [whispering] Còn thiếu bốn ô nhịp cuối... tìm chiếc hộp nhạc dưới sân thượng...",
                    "[calm] Hoàng nhìn lên mảng trần bê tông nơi tiếng bước chân từng vang vọng suốt bao đêm qua. Tất cả manh mối giờ đây đều dẫn thẳng lên cánh cửa sắt khóa chặt trên sân thượng tầng năm."
                )
            ),
            Episode(
                id = "ep_p404_7",
                storyId = "story_phong_404",
                number = 7,
                title = "Tập 7: Bể nước bỏ hoang trên sân thượng",
                durationSeconds = 235,
                paragraphs = listOf(
                    "[calm] Chiều hôm sau, Hoàng xin chìa khóa sân thượng từ ban quản lý khu tập thể, cùng anh thợ điện của ngõ trèo lên cầu thang sắt hẹp dẫn ra khoảng sân phơi đầy rêu xanh.",
                    "[slow] Gió chiều trên mái nhà lồng lộng, nhưng góc tường sát bể nước bê tông cũ vẫn ẩm lạnh khác thường. Ở phía dưới nắp bể dự phòng không còn sử dụng, anh thợ điện rọi đèn pin phát hiện một bọc vải bạt buộc dây dù cẩn thận. [pause=0.5]",
                    "[serious] Mở bọc vải ra là một chiếc hộp nhạc gỗ chạm hình chú chim sơn ca cùng bức ảnh một cô bé cười tươi ngồi bên phím đàn dương cầm. Vặn thử chiếc khóa cót bên hông, hộp nhạc chậm rãi vang lên bốn ô nhịp cuối cùng khớp hoàn toàn với bản nhạc dang dở ở phòng 403.",
                    "[eerie] Khoảnh khắc nốt nhạc cuối vừa dứt, bóng chiều đổ dài trên mặt sân bê tông bỗng thoáng qua dáng một người đàn ông gầy gò đứng cúi đầu gần mép lan can... [pause=0.8] [whispering] Nhạc đủ rồi... mang xuống đặt lại lên giá sắt phòng bên..."
                )
            ),
            Episode(
                id = "ep_p404_8",
                storyId = "story_phong_404",
                number = 8,
                title = "Tập 8: Tiếng đồng hồ hành lang điểm nhịp",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Tối thứ bảy hôm đó, trước sự chứng kiến của bà tổ trưởng và bác bảo vệ, Hoàng đặt bản nhạc Ru Đêm Mùa Hạ cùng chiếc hộp nhạc gỗ lên chiếc giá sắt trong phòng 403, thắp ba nén nhang thơm đặt trên bệ cửa sổ thoáng gió.",
                    "[slow] Hai người nhẹ nhàng khép cửa đứng đợi ngoài hành lang. Bên trong căn phòng tối om, chẳng ai động tay vào dây cót vậy mà chiếc hộp nhạc tự cất lên giai điệu trong trẻo dịu dàng suốt một lượt từ đầu đến cuối. [pause=0.5]",
                    "[eerie] Khi nốt nhạc cuối tan vào đêm tĩnh mịch, chiếc đồng hồ quả lắc lớn treo ở đầu hành lang tầng bốn vốn hỏng hàng chục năm bỗng đánh một tiếng boong trầm ấm, kim giây bắt đầu nhích từng nhịp đều đặn. [pause=0.8] [whispering] Con gái ngủ ngoan nhé... bố tìm đủ bản nhạc rồi...",
                    "[calm] Khói hương từ khe cửa phòng 403 tỏa ra thơm ngát rồi tan vào làn gió đêm mát rượi."
                )
            ),
            Episode(
                id = "ep_p404_9",
                storyId = "story_phong_404",
                number = 9,
                title = "Tập 9: Buổi sáng tràn nắng cuối dãy C4",
                durationSeconds = 215,
                paragraphs = listOf(
                    "[calm] Một tháng sau, người nhà của thầy giáo dạy nhạc từ miền Nam ra nhận lại kỷ vật và cho phép dọn dẹp phòng 403 sạch sẽ khang trang để cho một gia đình trẻ thuê ở.",
                    "[slow] Lần đầu tiên sau hơn hai mươi năm, cả hai căn phòng cuối hành lang khu tập thể C4 đều sáng đèn ấm áp mỗi buổi tối. Tiếng cười nói và mùi cơm canh buổi chiều xua tan hết vẻ u tịch lạnh lẽo bao lâu nay. [pause=0.5]",
                    "[eerie] Đêm chuyển mùa, Hoàng ngồi bên bàn học phòng 404 nghe tiếng gió thu thổi qua khung cửa sổ sơn xanh. Chẳng còn tiếng nước nhỏ giọt hay tiếng bước chân trên trần nhà, chỉ có cảm giác bình yên dịu nhẹ... [pause=0.8] [whispering] Cảm ơn cậu sinh viên... giữ gìn dãy nhà cũ nhé...",
                    "[calm] Hoàng mỉm cười, tắt đèn bàn đi ngủ một giấc thật sâu cho tới sáng."
                )
            ),
            Episode(
                id = "ep_p404_10",
                storyId = "story_phong_404",
                number = 10,
                title = "Tập 10: Lời dặn cho người thuê phòng mới",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Ba năm sau khi tốt nghiệp đại học và chuyển sang chỗ ở mới gần cơ quan, Hoàng bàn giao lại chìa khóa căn phòng 404 cho một cậu sinh viên khóa dưới vừa lên thành phố nhập học.",
                    "[slow] Trước khi xuống cầu thang khu tập thể C4 lần cuối, Hoàng không dọa cậu em những chuyện ma mị rùng rợn, mà chỉ dặn thật chân thành những quy tắc ứng xử giản dị khi sống trong những khu nhà nhiều thế hệ. [pause=0.5]",
                    "[eerie] Khi đi ngang chiếc đồng hồ quả lắc đầu hành lang tầng bốn vẫn đang chạy đều đặn từng giây, Hoàng thoáng thấy ánh nắng trưa rọi lên tấm biển số 404 sáng bóng... [pause=0.8] [whispering] Đi qua phố cũ nhớ giữ lòng ấm áp... nhà cũ cũng có ký ức của riêng nó...",
                    "[calm] Câu chuyện căn phòng 404 khép lại trọn vẹn, nhắc chúng ta rằng phía sau những bức tường tập thể cũ kỹ giữa lòng đô thị ồn ào vẫn ẩn chứa biết bao câu chuyện nhân sinh sâu sắc cần được lắng nghe."
                )
            )
        )
    ),
    Story(
        id = "story_tau_dien_dem",
        title = "Chuyến Tàu Điện Cuối Cùng Lúc 0 Giờ 15",
        subtitle = "Hồ sơ bí ẩn tuyến đường sắt đô thị bỏ hoang",
        category = StoryCategory.URBAN_MYSTERY,
        narrator = "Charon",
        listenCount = 136700L,
        badgeText = "Full",
        synopsis = "Nhân viên kỹ thuật trực ca đêm tại nhà ga cũ phát hiện một toa tàu không có trong lịch chạy luôn đỗ lại sân ga số bốn vào đúng 0 giờ 15 phút. Bước lên toa tàu sáng ánh đèn vàng cổ điển mở ra mười đêm tìm lại tên tuổi những hành khách bị lãng quên.",
        tags = listOf("Tàu đêm", "Nhà ga cũ", "Đô thị", "Kỳ bí"),
        artwork = ArtworkStyle.MIDNIGHT_TRAIN,
        coverDrawableRes = null,
        episodes = listOf(
            Episode(
                id = "ep_td_1",
                storyId = "story_tau_dien_dem",
                number = 1,
                title = "Tập 1: Sân ga số 4 tắt đèn bảo trì",
                durationSeconds = 210,
                paragraphs = listOf(
                    "[calm] Những người làm việc ca đêm ở các nhà ga cũ đều thuộc nằm lòng quy tắc... Sau mười hai giờ khuya, nếu nghe tiếng còi tàu rít ở đường ray đã khóa ghi thì tuyệt đối không bước qua vạch sơn vàng. [pause=0.5]",
                    "[slow] Nam là kỹ thuật viên mới nhận ca trực tuần tra hệ thống điện tại nhà ga trung tâm vừa cải tạo xong đường ray số một và số hai. Riêng sân ga số bốn nằm khuất sau kho hàng cũ đã rào tôn đóng cửa từ năm năm nay để chờ tháo dỡ.",
                    "[eerie] Đêm thứ ba trực một mình, đồng hồ điện tử trên tường vừa nhảy sang không giờ mười lăm phút thì mặt đất dưới chân Nam khẽ rung lên. [pause=0.8] Phía sau hàng rào tôn rỉ sét bỗng hắt ra luồng đèn pha vàng đục cùng tiếng bánh sắt nghiến trên đường ray ken két... [whispering] Tàu số mười ba... sắp rời ga rồi...",
                    "[serious] Nam run tay mở hé cánh cửa kỹ thuật ngó ra ngoài. Đứng lù lù ngay trước sân ga số bốn bỏ hoang là một toa tàu điện sơn xanh sẫm kiểu cũ, cửa lên xuống vừa trượt mở không một bóng nhân viên."
                )
            ),
            Episode(
                id = "ep_td_2",
                storyId = "story_tau_dien_dem",
                number = 2,
                title = "Tập 2: Toa tàu mang số hiệu 1991",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[slow] Tò mò lẫn trách nhiệm kiểm tra an toàn đường ray, Nam cầm chiếc đèn pin công suất lớn chậm rãi bước lại gần bậc lên xuống của toa tàu kỳ lạ. Trên thành sơn tróc lở vẫn còn đọc rõ dãy số hiệu mờ mờ: Một Chín Chín Một. [pause=0.5]",
                    "[serious] Bên trong toa tàu được thắp sáng bằng những bóng đèn dây tóc vàng vọt, hàng ghế gỗ dài sạch bóng như vừa được ai lau chùi kỹ lưỡng. Kỳ lạ là có năm sáu vị khách ăn mặc theo kiểu thập niên chín mươi ngồi lặng lẽ hướng mắt ra cửa kính tối đen, không một ai cất tiếng nói.",
                    "[eerie] Ngay khi Nam đặt một chân lên bậc sắt kiểm tra, cánh cửa tàu bất ngờ sập lại cái rầm sau lưng anh. [pause=0.8] Tiếng chuông ga cũ ngân lên ba hồi ngắn, toa tàu chầm chậm lăn bánh lao vào đường hầm ngập sương đêm... [whispering] Ngồi xuống đi cậu thanh niên... hết trạm kế mới mở cửa...",
                    "[calm] Tim đập như trống trận, Nam vội ngồi thụp xuống chiếc ghế trống ở đầu toa, giữ chặt chiếc bộ đàm chỉ còn tiếng nhiễu xì xì."
                )
            ),
            Episode(
                id = "ep_td_3",
                storyId = "story_tau_dien_dem",
                number = 3,
                title = "Tập 3: Tấm vé giấy màu tro bạc",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[slow] Con tàu lướt đi trên đường ray êm đến rợn người, hoàn toàn không có tiếng xóc nảy thường thấy. Qua khung cửa kính ố mờ, bên ngoài không phải phố xá rực đèn đêm mà là một dải sương xám mênh mông.",
                    "[serious] Từ cuối toa, một người soát vé mặc bộ đồng phục đã bạc màu chậm rãi tiến lại gần, tay cầm chiếc kìm bấm lỗ bằng đồng sáng loáng. [pause=0.5] Ông dừng trước mặt Nam, đưa mắt nhìn xuống tay áo bảo hộ kỹ thuật rồi đặt lên bàn gấp trước mặt anh một tấm vé giấy cứng màu tro bạc.",
                    "[eerie] Trên tấm vé không ghi điểm đến, chỉ in dòng chữ đỏ sẫm: Ga Nghĩa Trang Cũ — Nơi trả đồ thất lạc. [pause=0.8] Người soát vé hạ giọng khàn đặc như tiếng lá khô cọ vào nhau... [whispering] Cậu cầm hộ gói bưu kiện ở ghế cuối giao cho trưởng ga đêm mai nhé...",
                    "[calm] Tàu bỗng giảm tốc rồi dừng khựng lại giữa khoảng sân ga quen thuộc số bốn. Cửa trượt mở ra đúng một giờ sáng, Nam vội ôm lấy chiếc hộp giấy buộc dây gai ở ghế cuối nhảy xuống trước khi toa tàu tan biến vào bóng tối."
                )
            ),
            Episode(
                id = "ep_td_4",
                storyId = "story_tau_dien_dem",
                number = 4,
                title = "Tập 4: Hồ sơ sự cố đường hầm cũ",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[calm] Sáng hôm sau khi giao ca, Nam mang chiếc hộp giấy buộc dây gai xuống phòng bác Thọ, người trưởng ga kỳ cựu chuẩn bị nghỉ hưu sau hơn ba mươi năm gắn bó với nhà ga.",
                    "[slow] Nhìn thấy chữ viết mực tím trên nhãn gói bưu kiện, bác Thọ ngồi phịch xuống chiếc ghế xoay, khuôn mặt tái nhợt đi trông thấy. [pause=0.5] Đây là gói kỷ vật của chuyến tàu đêm năm một chín chín một từng bị kẹt trong vụ sập trần đường hầm cũ phía bắc ga.",
                    "[serious] Năm đó cứu hộ đưa được hầu hết hành khách ra ngoài an toàn, chỉ riêng một toa cuối số hiệu một chín chín một bị đất đá vùi lấp làm bốn người mắc kẹt không qua khỏi, trong đó có anh soát vé và một người đưa thư mang bưu kiện cuối năm.",
                    "[eerie] Đúng lúc bác Thọ run tay mở sợi dây gai, chiếc đồng hồ treo tường trong phòng trực bỗng điểm một nhịp khô khốc dù chưa đến giờ... [pause=0.8] [whispering] Những lá thư bên trong chưa bao giờ đến được tay người nhận..."
                )
            ),
            Episode(
                id = "ep_td_5",
                storyId = "story_tau_dien_dem",
                number = 5,
                title = "Tập 5: Bốn phong thư không địa chỉ mới",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[slow] Bên trong chiếc hộp giấy bọc kỹ là bốn phong thư đã ố vàng theo thời gian, địa chỉ người nhận đều thuộc các khu phố cổ cũ quanh quận nội thành nhưng số nhà cũ nay đã quy hoạch đổi tên nhiều lần.",
                    "[serious] Nam nhận lời bác Thọ, tự nguyện dùng hai ngày nghỉ phép đi tìm lại từng gia đình theo chỉ dẫn trên phong bì cũ. [pause=0.5] Nhờ tổ trưởng dân phố các phường hỗ trợ, Nam tìm được ba gia đình đầu tiên và trao tận tay họ những lá thư bình an viết trước tai nạn mấy giờ đồng hồ.",
                    "[eerie] Riêng phong thư thứ tư chỉ ghi ngắn gọn một dòng: Gửi mẹ nơi xóm Chùa sau ga Hàng Cỏ. Đêm thứ năm trực ca tại ga, toa tàu điện màu xanh sẫm lại lặng lẽ trờ tới sân ga số bốn vào đúng không giờ mười lăm phút. [pause=0.8] Người soát vé đứng trên bậc cửa, ánh mắt chờ đợi hướng về phía phòng kỹ thuật... [whispering] Vẫn còn một lá thư cuối chưa trao được phải không cậu...",
                    "[calm] Nam giơ cao phong thư thứ tư cho ông thấy, thầm hẹn trong lòng nhất định trước cuối tuần sẽ tìm ra xóm Chùa năm xưa."
                )
            ),
            Episode(
                id = "ep_td_6",
                storyId = "story_tau_dien_dem",
                number = 6,
                title = "Tập 6: Ngõ nhỏ xóm Chùa sau đường tàu",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Chiều thứ sáu, Nam men theo con đường dọc rào chắn đường sắt cũ tìm vào sâu trong khu xóm Chùa nằm nép sát lưng nhà ga.",
                    "[slow] Giữa những tòa nhà cao tầng mới mọc vẫn còn sót lại một dãy nhà cấp bốn mái ngói cũ kỹ. Cụ bà bán hàng tạp hóa ngoài đầu ngõ vừa nhìn thấy tên người gửi ghi sau phong thư liền nhận ra ngay cậu thanh niên từng đi làm thợ sửa đường ray hồi đầu thập niên chín mươi. [pause=0.5]",
                    "[serious] Mẹ cậu ta nay đã gần chín mươi tuổi, sống một mình lặng lẽ trong căn buồng nhỏ cuối ngõ, vẫn giữ nguyên chiếc bàn gỗ cũ cạnh cửa sổ nhìn ra phía đường tàu chạy qua.",
                    "[eerie] Khi Nam cung kính trao phong thư ố vàng cho cụ bà run rẩy bóc đọc, tiếng còi tàu điện xa xăm từ phía sân ga bỗng ngân lên một hồi thật dài và ấm áp... [pause=0.8] [whispering] Mẹ đọc thư của con rồi phải không... con nhẹ lòng rồi mẹ ơi..."
                )
            ),
            Episode(
                id = "ep_td_7",
                storyId = "story_tau_dien_dem",
                number = 7,
                title = "Tập 7: Đêm cầu an trong đường hầm cũ",
                durationSeconds = 235,
                paragraphs = listOf(
                    "[slow] Cuối tuần ấy, bác Thọ cùng Nam và ban quản lý nhà ga xin phép tổ chức một lễ cầu an giản dị ngay tại khoảng sân trống trước cửa đường hầm cũ phía bắc ga.",
                    "[serious] Dưới ánh đèn vàng dịu nhẹ, bốn gia đình nạn nhân năm một chín chín một cùng đứng chung hàng thắp những nén hương thơm, đặt lên bàn lễ mâm trái cây và bốn tấm vé tàu mới tinh chưa bấm lỗ. [pause=0.5]",
                    "[eerie] Đúng không giờ mười lăm phút đêm hôm đó, gió từ miệng đường hầm tối om bỗng thổi ra mang theo hơi mát dịu chứ không còn mùi khói dầu lạnh lẽo. [pause=0.8] Từ khoảng sương mờ trên đường ray số bốn, toa tàu xanh sẫm hiện lên lần cuối, cửa tàu mở rộng và tất cả hành khách đứng dậy cúi chào những người thân đang đứng trên sân ga... [whispering] Đến ga cuối rồi... chào mọi người ở lại bình an...",
                    "[calm] Tiếng kìm bấm vé vang lên một tiếng tách giòn tan, rồi con tàu lặng lẽ tan biến vào ánh sáng ấm áp cuối đường hầm."
                )
            ),
            Episode(
                id = "ep_td_8",
                storyId = "story_tau_dien_dem",
                number = 8,
                title = "Tập 8: Bông hoa trắng trên vạch sơn vàng",
                durationSeconds = 215,
                paragraphs = listOf(
                    "[calm] Sáng hôm sau khi Nam đi tuần tra kiểm tra lại hàng rào tôn sân ga số bốn, anh bất ngờ thấy ngay trên vạch sơn vàng trước bậc lên xuống có đặt một cành hoa huệ trắng còn đọng sương mai.",
                    "[slow] Đường ray rỉ sét bên dưới hoàn toàn khô ráo và yên tĩnh, không còn tiếng sắt nghiến ken két mỗi khi đồng hồ điểm quá nửa đêm nữa. [pause=0.5]",
                    "[eerie] Bác Thọ đứng cạnh vỗ nhẹ lên vai Nam, đôi mắt ánh lên niềm thanh thản sau bao năm nặng lòng với biến cố cũ ở sân ga... [pause=0.8] [whispering] Cảm ơn cậu kỹ thuật trẻ... đường sắt đêm nay ngủ yên rồi...",
                    "[calm] Nam cúi nhặt cành hoa huệ đặt ngay ngắn lên bệ cột đèn bảo vệ, thầm cảm ơn vì một trải nghiệm khó tin đã dạy anh biết trân trọng từng chuyến đi về trong cuộc sống."
                )
            ),
            Episode(
                id = "ep_td_9",
                storyId = "story_tau_dien_dem",
                number = 9,
                title = "Tập 9: Tuyến tàu sáng đèn trở lại",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Nửa năm sau, dự án nâng cấp nhà ga trung tâm hoàn thành giai đoạn hai, sân ga số bốn được tháo bỏ hàng rào tôn rỉ sét để đón những đoàn tàu điện hiện đại sáng rực ánh đèn LED.",
                    "[slow] Nam vẫn phụ trách ca trực đêm khu kỹ thuật, nhưng giờ đây mỗi lần đi qua đường ray số bốn lúc không giờ mười lăm phút, chỉ có tiếng gió thành phố hiền hòa và ánh đèn tín hiệu xanh an toàn nhấp nháy đều đặn. [pause=0.5]",
                    "[eerie] Thỉnh thoảng nhìn bóng mình phản chiếu qua cửa kính phòng trực khuya, anh vẫn mỉm cười nhớ về tấm vé giấy màu tro bạc cất kỹ trong ngăn kéo tủ làm việc... [pause=0.8] [whispering] Chúc những chuyến tàu đêm luôn về ga đúng giờ và bình an...",
                    "[calm] Mọi ngóc ngách từng u tịch của nhà ga cổ nay trở thành điểm kết nối nhộn nhịp suốt đêm ngày."
                )
            ),
            Episode(
                id = "ep_td_10",
                storyId = "story_tau_dien_dem",
                number = 10,
                title = "Tập 10: Ga cuối của sự bình yên",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Một đêm cuối năm mưa phùn nhẹ, Nam đưa gia đình bác Thọ vừa nghỉ hưu ra tiễn tại sân ga số bốn để về quê an dưỡng tuổi già.",
                    "[slow] Trước khi bước lên toa tàu sáng ấm, bác Thọ nắm chặt tay người kỹ thuật trẻ, dặn anh tiếp tục giữ ngọn lửa tận tụy với từng mét đường ray và những ca trực thâu đêm. [pause=0.5]",
                    "[eerie] Khi đoàn tàu lăn bánh khuất dần vào ánh đèn phố đêm, giữa tiếng còi tàu ngân vang quen thuộc dường như vẫn thoảng qua một lời chúc êm ả... [pause=0.8] [whispering] Mọi hành trình dù dài đến đâu... cuối cùng cũng tìm được ga bình yên để dừng lại...",
                    "[calm] Chuyến tàu điện cuối cùng lúc không giờ mười lăm khép lại trọn vẹn hành trình mười đêm, để lại trong lòng người nghe dư âm sâu lắng về chữ tín và tình người giữa đô thị hiện đại."
                )
            )
        )
    ),
    Story(
        id = "story_thang_may_b2",
        title = "Thang Máy Tầng B2 Chung Cư Cổ",
        subtitle = "Mười đêm mất tín hiệu dưới lòng đất",
        category = StoryCategory.URBAN_MYSTERY,
        narrator = "Charon",
        listenCount = 148200L,
        badgeText = "Full",
        synopsis = "Khu chung cư cũ giữa lòng thành phố có tầng hầm B2 luôn bị khóa nút bấm thang máy sau hai mươi ba giờ. Kỹ sư bảo trì Khang trong một đêm tăng ca muộn vô tình thấy thang máy tự động dừng ở tầng B2, mở ra bí mật mười đêm dưới lớp bê tông ngầm.",
        tags = listOf("Thang máy", "Tầng hầm B2", "Chung cư", "Đô thị"),
        artwork = ArtworkStyle.ELEVATOR_B2,
        coverDrawableRes = null,
        episodes = listOf(
            Episode(
                id = "ep_tm_1",
                storyId = "story_thang_may_b2",
                number = 1,
                title = "Tập 1: Nút bấm phát sáng lúc 23 giờ 59",
                durationSeconds = 205,
                paragraphs = listOf(
                    "[calm] Cư dân sống ở tòa tháp cũ block A đều nhớ nội quy treo trong sảnh thang máy... Sau hai mươi ba giờ đêm, nút tầng hầm B2 sẽ ngắt điện toàn bộ, tuyệt đối không bấm thử. [pause=0.5]",
                    "[slow] Khang là kỹ sư điện lạnh vừa chuyển tới nhận bảo trì hệ thống máy bơm tầng hầm cho ban quản lý. Đêm đầu tiên ở lại kiểm tra đồng hồ nước quá muộn, anh thu dọn đồ nghề bước vào buồng thang máy số hai khi kim đồng hồ chỉ hai mươi ba giờ năm mươi tám phút.",
                    "[eerie] Anh bấm nút tầng trệt G, nhưng đèn nút không sáng. Thay vào đó... nút tầng hầm B2 nằm dưới cùng bỗng bật sáng màu đỏ thẫm dù công tắc khóa từ đã cắt. [pause=0.8] Buồng thang giật khẽ một cái rồi trượt thẳng xuống sâu... [whispering] Xuống thêm một tầng nữa... dưới này nóng lắm...",
                    "[serious] Màn hình LED đỏ nhảy từ số một về không, rồi dừng hẳn ở ký tự B2 kèm tiếng chuông báo mở cửa vang lên khô khốc."
                )
            ),
            Episode(
                id = "ep_tm_2",
                storyId = "story_thang_may_b2",
                number = 2,
                title = "Tập 2: Hành lang ẩm lạnh dưới tầng B2",
                durationSeconds = 215,
                paragraphs = listOf(
                    "[slow] Hai cánh cửa thép trượt mở chậm rãi, để lộ một khoảng hành lang tầng hầm rộng lớn tối đen như mực, chỉ có một ngọn đèn thoát hiểm màu xanh lá nhấp nháy yếu ớt tận cuối dãy. [pause=0.5]",
                    "[serious] Điều khiến Khang sững sờ là bản vẽ kỹ thuật anh cầm trên tay ghi rõ khu vực B2 chỉ dùng làm bể chứa nước thô, vậy mà trước mắt anh lại là dãy phòng kỹ thuật cũ có biển số viết bằng sơn trắng đã bong tróc.",
                    "[eerie] Khang bấm giữ nút đóng cửa liên tục nhưng hai cánh thép vẫn mở toang bất động. Từ cuối hành lang ẩm mùi xi măng mục... bỗng vang lên tiếng dép lê lệt xệt kéo dài tiến về phía buồng thang. [pause=0.8] [whispering] Thợ điện tới sửa cầu dao rồi à... vào đây xem hộ tôi cái van góc kia...",
                    "[calm] Ngay giây phút chiếc bóng lờ mờ vừa chạm tới quầng đèn vàng trong buồng thang, điện lưới bỗng sáng bừng trở lại, cửa thang máy sập mạnh kéo Khang vọt thẳng lên tầng trệt."
                )
            ),
            Episode(
                id = "ep_tm_3",
                storyId = "story_thang_may_b2",
                number = 3,
                title = "Tập 3: Sơ đồ phòng kỹ thuật bị xóa bỏ",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Sáng hôm sau khi vừa bình tĩnh lại, Khang mang theo tập bản vẽ cũ xuống phòng lưu trữ tìm hiểu lịch sử xây dựng tòa chung cư block A.",
                    "[slow] Khi đối chiếu bản vẽ thi công ban đầu hai mươi năm trước với sơ đồ hiện trạng, anh phát hiện khu vực hành lang phía đông tầng B2 từng bị xây tường gạch bịt kín sau một sự cố rò khí ngầm trong quá trình hoàn thiện công trình. [pause=0.5]",
                    "[serious] Hỏi chuyện bác tổ trưởng bảo vệ đã làm từ ngày tòa nhà mới bàn giao, bác thở dài thừa nhận năm đó có một anh công nhân điện nước tên Tuấn bị kẹt lại sau bức tường kỹ thuật khi máy bơm gặp sự cố sập trần phụ, mãi một tuần sau khi tháo rào mới phát hiện.",
                    "[eerie] Ban quản lý lúc đó vì sợ cư dân hoang mang nên cho xây bít luôn lối phụ và ngắt nút tầng B2 mỗi đêm. [pause=0.8] Đêm thứ ba trực máy bơm, đồng hồ điểm không giờ mười phút, điện thoại Khang bất ngờ nhận một cuộc gọi không hiển thị số từ tầng hầm... [whispering] Bức tường gạch ẩm lắm... tôi vẫn để chiếc mũ bảo hộ ở đó..."
                )
            ),
            Episode(
                id = "ep_tm_4",
                storyId = "story_thang_may_b2",
                number = 4,
                title = "Tập 4: Bức tường gạch xây bít góc đông",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[slow] Trưa hôm sau, dưới ánh đèn pha công suất cao và có hai bảo vệ đi cùng, Khang xuống kiểm tra lại dãy tường phía đông tầng hầm B2.",
                    "[serious] Quả thật, đứng sát bức tường vữa trát vội vàng khác màu so với các mảng bê tông còn lại, cả ba người đều nghe tiếng nước rò rỉ thấm qua kẽ gạch nhỏ tong tỏng xuống rãnh thoát nước. [pause=0.5]",
                    "[eerie] Khi Khang gõ thử búa cao su vào chính giữa mảng tường cũ, âm thanh bộp bộp rỗng ruột vọng lại kèm một luồng hơi lạnh toát luồn qua lỗ thông gió trên cao. [pause=0.8] Ánh đèn pin rọi sát lỗ thông gió thoáng thấy một vệt phản quang màu vàng của chiếc mũ bảo hộ cũ... [whispering] Mở chỗ này ra đi... nước đang dâng ngập hộp đồng hồ rồi...",
                    "[calm] Khang hiểu ra sự việc nghiêm trọng gấp đôi: không chỉ là câu chuyện tâm linh của anh thợ điện năm xưa, mà đường ống chính phía sau bức tường ấy thật sự đang rò rỉ đe dọa móng tòa nhà."
                )
            ),
            Episode(
                id = "ep_tm_5",
                storyId = "story_thang_may_b2",
                number = 5,
                title = "Tập 5: Chiếc mũ bảo hộ khắc tên",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Được sự đồng ý của ban quản trị chung cư để sửa chữa đường ống ngầm, sáng thứ năm đội thợ của Khang bắt đầu khoan cắt mở rộng mảng tường gạch góc đông tầng B2.",
                    "[slow] Khi lớp gạch vừa đổ xuống, khoảng phòng kỹ thuật nhỏ nằm khuất suốt hai mươi năm hiện ra đúng như những gì Khang nhìn thấy trong đêm thang máy tự trôi xuống B2. [pause=0.5] Quả nhiên một khớp nối ống gang cũ đang rỉ nước xối xả xuống sàn bê tông.",
                    "[serious] Đặt ngay ngắn trên nắp hộp cầu dao khô ráo nhất góc phòng là chiếc mũ bảo hộ màu vàng đã ngả xám, bên trong vành mũ còn khắc rõ dòng chữ: Lê Văn Tuấn — Đội Điện Nước.",
                    "[eerie] Ngay lúc Khang nâng chiếc mũ lên bằng hai tay cẩn trọng, ngọn đèn thi công bỗng sáng dịu hẳn lại, hơi ẩm khó thở trong căn phòng kín bỗng tiêu tan nhanh chóng... [pause=0.8] [whispering] Van khóa bên trái ấy... vặn ngược chiều kim đồng hồ..."
                )
            ),
            Episode(
                id = "ep_tm_6",
                storyId = "story_thang_may_b2",
                number = 6,
                title = "Tập 6: Tin nhắn gửi về quê Thanh Hóa",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Sau khi khóa được van nước an toàn và thay mới toàn bộ đoạn ống bị rò, Khang giữ chiếc mũ bảo hộ cùng cuốn sổ công tác bọc ni-lông tìm được trong túi áo công nhân treo trên vách tường.",
                    "[slow] Trong cuốn sổ nhỏ ghi rõ địa chỉ quê nhà của anh Tuấn ở một huyện ven biển Thanh Hóa cùng lời nhắn nhủ định gửi tiền về đóng học phí cho cô con gái nhỏ khi ấy mới lên sáu tuổi. [pause=0.5]",
                    "[serious] Nhờ phòng nhân sự công ty xây dựng cũ đối chiếu hồ sơ lưu trữ, cuối cùng Khang cũng tìm được số điện thoại liên lạc của vợ và con gái anh Tuấn hiện nay.",
                    "[eerie] Tối hôm gọi điện hẹn gặp mặt gia đình anh Tuấn, Khang đi ngang qua sảnh thang máy tầng trệt lúc hai mươi ba giờ năm mươi. Đèn nút B2 không còn tự sáng đỏ rực nữa, chỉ nhấp nháy nhẹ màu vàng ấm một lần duy nhất... [pause=0.8] [whispering] Cảm ơn anh em đồng nghiệp... con gái tôi nay lớn rồi phải không..."
                )
            ),
            Episode(
                id = "ep_tm_7",
                storyId = "story_thang_may_b2",
                number = 7,
                title = "Tập 7: Cuộc gặp của cô con gái năm xưa",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Chiều thứ bảy, con gái anh Tuấn — giờ đã là một cô giáo tiểu học dịu dàng — lên thành phố đến tận sảnh chung cư block A gặp Khang để nhận lại chiếc mũ bảo hộ và cuốn sổ tay của cha.",
                    "[slow] Ôm chiếc mũ nhựa trầy xước vào lòng, cô gái lặng lẽ rơi nước mắt khi lật từng trang ghi chép mực bi vẫn còn nguyên vẹn nét chữ thân thương của người cha đã khuất hai mươi năm trước. [pause=0.5]",
                    "[serious] Cô kể rằng suốt thời thơ ấu, mỗi lần nhớ cha cô thường mơ thấy ông đang đứng trong một hành lang tối dưới ánh đèn xanh đợi đưa đồ cho mình, nhưng chưa lần nào với tay tới được.",
                    "[eerie] Đứng trong phòng ban quản lý tầng trệt, bỗng hai người cùng cảm thấy một làn gió mát dịu thoảng qua dù cửa kính phòng lạnh đang đóng kín... [pause=0.8] [whispering] Bố nhìn thấy con làm cô giáo rồi... tự hào lắm con gái ạ..."
                )
            ),
            Episode(
                id = "ep_tm_8",
                storyId = "story_thang_may_b2",
                number = 8,
                title = "Tập 8: Lễ cầu an nơi phòng bơm sáng đèn",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Đầu tuần sau, ban quản trị chung cư cùng cư dân tòa A tổ chức một buổi lễ cầu an ấm cúng ngay tại sảnh tầng hầm B2 sau khi hoàn tất việc cải tạo sáng sủa toàn bộ khu vực phòng kỹ thuật.",
                    "[slow] Những dãy đèn huỳnh quang công suất lớn được lắp dọc hành lang góc đông, sơn sửa tường chống thấm sạch đẹp thơm mùi sơn mới. Gia đình anh Tuấn thắp hương cảm tạ sự giúp đỡ tận tình của Khang và ban quản lý. [pause=0.5]",
                    "[eerie] Đến hai mươi ba giờ năm mươi chín phút tối hôm ấy, Khang đứng trong buồng thang máy số hai thử kiểm tra mạch điện tầng hầm. Màn hình điều khiển hoạt động chuẩn xác, nút B2 giữ trạng thái bình thường, không còn tiếng dép lê hay giọng nói khẩn thiết nào vọng lại từ góc hành lang... [pause=0.8] [whispering] Đường điện sáng rồi... tôi đi nhé...",
                    "[calm] Cửa thang máy khép lại êm ái, đưa Khang trở lên sảnh tầng trệt trong làn gió đêm thanh bình của thành phố."
                )
            ),
            Episode(
                id = "ep_tm_9",
                storyId = "story_thang_may_b2",
                number = 9,
                title = "Tập 9: Ca trực đêm bình yên dưới tầng hầm",
                durationSeconds = 215,
                paragraphs = listOf(
                    "[calm] Những tháng sau đó, cư dân block A hoàn toàn an tâm gửi xe và đi lại qua thang máy tầng B2 bất kể sớm tối mà không còn nghe tin đồn ma mị nào nữa.",
                    "[slow] Khang tiếp tục công việc kỹ sư bảo trì của tòa nhà, luôn cẩn thận kiểm tra từng cầu dao, từng đường ống nước theo đúng quy trình an toàn lao động nghiêm ngặt nhất để không bao giờ xảy ra tai nạn đáng tiếc nào lặp lại. [pause=0.5]",
                    "[eerie] Mỗi lần bấm thang máy xuống tầng B2 kiểm tra đồng hồ bơm lúc nửa đêm, nhìn hành lang sáng trưng sạch sẽ, anh vẫn thầm mỉm cười nhớ lại đêm đầu tiên định mệnh... [pause=0.8] [whispering] Làm nghề kỹ thuật nhớ kiểm tra kỹ từng mối nối nhé người anh em...",
                    "[calm] Không khí tầng hầm nay mát lành và thân thiện như bao khu chung cư văn minh khác giữa lòng đô thị."
                )
            ),
            Episode(
                id = "ep_tm_10",
                storyId = "story_thang_may_b2",
                number = 10,
                title = "Tập 10: Ánh đèn xanh trên bảng điều khiển mới",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Cuối năm ấy, chung cư block A thay mới hệ thống bảng điều khiển thang máy thông minh có đèn báo xanh dịu mắt và âm thanh thông báo tầng êm ái.",
                    "[slow] Trong buổi tất niên cuối năm của ban quản lý và cư dân, con gái anh Tuấn cũng gửi quà quê ra chúc mừng sức khỏe mọi người và cảm ơn Khang vì đã kết nối lại sợi dây kỷ niệm thiêng liêng của gia đình cô. [pause=0.5]",
                    "[eerie] Đêm giao thừa, Khang đứng ngoài ban công tầng thượng ngắm pháo hoa rực sáng trên bầu trời thành phố, cảm thấy một sự an yên kỳ lạ lan tỏa trong tim... [pause=0.8] [whispering] Đô thị ồn ào vẫn luôn giữ lại chỗ cho những tấm lòng chân thành...",
                    "[calm] Câu chuyện thang máy tầng B2 chung cư cổ khép lại trọn vẹn, như một lời nhắc nhở rằng phía sau những tin đồn đô thị lạnh lẽo thường là một nỗi niềm chưa được sẻ chia của con người."
                )
            )
        )
    )
)
