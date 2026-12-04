package com.example.data

import com.example.R
import com.example.model.ArtworkStyle
import com.example.model.Episode
import com.example.model.Story
import com.example.model.StoryCategory
import com.example.model.StoryComment

object StoryCatalog {

    val stories: List<Story> = listOf(
        Story(
            id = "story_ban_muong",
            title = "Đêm Trắng Ở Bản Mường",
            subtitle = "Truyện tâm linh đặc sắc tuần này",
            category = StoryCategory.TRUE_SPIRITUAL,
            narrator = "Charon",
            listenCount = 184200L,
            badgeText = "Full",
            synopsis = "Chuyến khảo sát rừng đầu nguồn đưa Minh dừng chân tại một bản Mường hẻo lánh dưới chân núi đá vôi. Đêm rằm tháng Bảy sương phủ trắng xóa, cả bản đóng kín cửa từ chập tối, chỉ còn ánh đèn dầu hắt ra từ nếp nhà sàn cuối dốc và tiếng gọi tên khe khẽ ngoài cầu thang gỗ.",
            tags = listOf("Bắc Bộ", "Nhà sàn", "Sương núi", "Kể lại có thật"),
            artwork = ArtworkStyle.HERO_BAN_MUONG,
            coverDrawableRes = R.drawable.img_hero_ban_muong_1796315578030,
            coverDrawableName = "img_hero_ban_muong_1796315578030",
            isFeatured = true,
            episodes = listOf(
                Episode(
                    id = "ep_bm_1",
                    storyId = "story_ban_muong",
                    number = 1,
                    title = "Tập 1: Ánh đèn dầu bên dốc đá",
                    durationSeconds = 225,
                    paragraphs = listOf(
                        "[calm] Người vùng cao vẫn dặn nhau... Đi đêm chớ ngoái đầu, nghe gọi tên chớ vội thưa. [pause=0.5] Câu dặn ấy, Minh chỉ thật sự thấm thía vào đêm sương trắng phủ kín con dốc dẫn vào bản Mường.",
                        "[slow] Chập tối hôm ấy, sương từ khe núi tràn xuống nhanh như một tấm màn lạnh... Nuốt chửng lấy gốc gạo cổ thụ đầu bản, nơi ba nén hương tàn vừa rụng xuống tảng đá rêu phong. [pause=0.5] Chiếc xe máy bỗng khựng lại, tắt lịm giữa tiếng gió rít qua kẽ lá.",
                        "[serious] Già làng hé cánh cửa gỗ lim, vội vã kéo Minh vào gian nhà sàn nồng mùi khói bếp. Ngọn đèn dầu lạc leo lét hắt bóng người dài ngoằng lên vách nứa. [pause=0.5] Cụ đặt lên bậu cửa một nắm lá ngải khô, giọng hạ xuống thật khẽ... Đêm nay rằm tháng Bảy, có nghe tiếng ai gọi ngoài cầu thang cũng tuyệt đối không được mở liếp.",
                        "[eerie] Quá giờ Tý, than hồng trong bếp đã phủ lớp tro xám. [pause=0.8] Ngoài hiên bỗng vang lên tiếng bước chân trần... lộp bộp từng bậc một lên cầu thang gỗ. [pause=0.8] Một giọng nói quen thuộc đến nghẹt thở cất lên sát khe cửa... [whispering] Minh ơi... mở cửa cho mẹ vào trú sương với con..."
                    )
                ),
                Episode(
                    id = "ep_bm_2",
                    storyId = "story_ban_muong",
                    number = 2,
                    title = "Tập 2: Bóng người trên mái ngói âm dương",
                    durationSeconds = 240,
                    paragraphs = listOf(
                        "[slow] Minh nín thở, hai bàn tay nắm chặt mép chiếu cói lạnh toát. Tiếng gọi ngoài hiên không dừng lại... mà chuyển thành ba tiếng gõ đều đặn lên tấm ván gỗ. [pause=0.5] Qua khe hở nhỏ, mùi hoa đại trắng nồng nặc len vào tận góc bếp.",
                        "[serious] Già làng lặng lẽ rút chiếc vòng bạc chạm trổ hoa văn cổ đặt vào lòng bàn tay Minh, ra hiệu giữ im lặng tuyệt đối. [pause=0.5] Bên trên mái lá cọ, chợt có tiếng sột soạt... như có ai đang trườn chậm rãi qua từng lớp ngói ẩm sương.",
                        "[eerie] Ánh trăng đục xuyên qua ô cửa sổ nhỏ, hắt xuống sàn nứa một vệt sáng mờ. [pause=0.8] Giữa vệt sáng ấy... hiện rõ cái bóng tóc xõa dài chấm gót đang cúi gập đầu nhìn ngược vào trong gian nhà. [whispering] Sao con không thưa... mẹ đứng ngoài này lạnh lắm...",
                        "[calm] Mãi đến khi tiếng chuông đồng từ ngôi miếu đầu bản ngân vang ba hồi lúc gà gáy canh năm, cái bóng mới tan vào màn sương trắng. [pause=0.5] Sáng ra, trên bậc thang gỗ chỉ còn những dấu chân bùn non ướt lạnh hướng thẳng ra gốc gạo già đầu bản."
                    )
                ),
                Episode(
                    id = "ep_bm_3",
                    storyId = "story_ban_muong",
                    number = 3,
                    title = "Tập 3: Ngôi miếu cổ dưới gốc gạo",
                    durationSeconds = 250,
                    paragraphs = listOf(
                        "[calm] Ban ngày bản Mường yên ả đến lạ, nhưng không một người dân nào dám đặt chân lại gần gốc gạo cổ thụ cuối con dốc đá. [pause=0.5] Dưới gốc cây sần sùi nấp một ngôi miếu đá rêu phong nhỏ bằng bàn thờ gia tiên, bát hương đầy tro trắng lạnh.",
                        "[slow] Già làng dẫn Minh ra tận bậc đá ngoài ngõ, chỉ tay về phía khe suối mù sương mà kể lại chuyện hai mươi năm trước... Khi trận lũ ống cuốn trôi cây cầu gỗ, có người phụ nữ băng rừng đi tìm con trai lạc lối rồi mất tích ngay dưới tán cây gạo ấy.",
                        "[serious] Từ độ đó, cứ đến đêm rằm tháng Bảy sương xuống dày đặc, vong linh lạc đường lại men theo lối mòn vào bản... mượn chính giọng nói của người thân để gọi kẻ yếu bóng vía mở cửa. [pause=0.5] Già làng chắp tay khấn khẽ... Lệ bản giữ yên được hai chục năm, nhưng đêm qua xe của Minh chết máy ngay miếu đá, chứng tỏ người lạ đã vô tình đánh động lối đi.",
                        "[eerie] Chiều muộn, mây xám lại sà xuống thấp ngang mái nhà sàn. Khi Minh cúi xuống dắt xe kiểm tra bugi, cậu sững người nhìn thấy trên chắn bùn sau dính chặt một mảnh vải chàm ướt sũng... [pause=0.8] Ngay lúc đó, gió từ khe núi thổi quẩn lên mang theo tiếng ru khe khẽ... [whispering] Đêm nay... đường về còn xa lắm..."
                    )
                ),
                Episode(
                    id = "ep_bm_4",
                    storyId = "story_ban_muong",
                    number = 4,
                    title = "Tập 4: Lễ tạ sơn thần & Dấu chân bùn non",
                    durationSeconds = 265,
                    paragraphs = listOf(
                        "[serious] Không thể rời bản khi trời đã sập tối, già làng chuẩn bị một mâm lễ mộc mạc gồm xôi nếp nương, nước suối đầu nguồn và ba nén nhang trầm đặt ngay nơi đầu cầu thang gỗ. [pause=0.5] Cụ dặn Minh quỳ xuống vái ba lạy hướng về phía gốc gạo, thành tâm xin phép tá túc qua đêm cuối.",
                        "[slow] Khói nhang vừa bốc lên đã cuộn tròn thành một cột mảnh đứng thẳng giữa gió đêm, không hề tạt sang hai bên. [pause=0.5] Trong gian nhà sàn tối om không ánh điện, hai ông cháu ngồi lặng bên bếp tro nghe tiếng côn trùng rả rích bỗng dưng im bặt vào đúng nửa đêm.",
                        "[eerie] Ngoài sân đất ẩm, tiếng bước chân trần lại vang lên một lượt... nhưng lần này không leo lên cầu thang. [pause=0.8] Bóng áo chàm dừng lại trước mâm lễ dưới hiên, khẽ cúi đầu rồi cất tiếng thở dài nhẹ như làn khói... [whispering] Phải đường rồi... cảm ơn người giữ lửa...",
                        "[calm] Bình minh ló dạng sau dãy núi đá vôi, sương tan sạch để lộ con đường đất đỏ khô ráo, chiếc xe máy của Minh chỉ ấn nhẹ một cái đã nổ máy giòn tan. Trước khi lên yên xe, già làng vẫn dặn với theo lời kiêng kỵ ngàn đời: đi qua bản vắng lúc sương giăng, đừng bao giờ thưa lại tiếng gọi tên từ sau lưng, và chớ quên một nén nhang kính cẩn trước miếu đá ven đường."
                    )
                )
            )
        ),
        Story(
            id = "story_gieng_co",
            title = "Tiếng Vọng Từ Giếng Cổ Làng Hạ",
            subtitle = "Bí ẩn dưới đáy đá ong trăm năm",
            category = StoryCategory.FOLKLORE,
            narrator = "Charon",
            listenCount = 241500L,
            badgeText = "Full",
            synopsis = "Giếng đá ong bên gốc đa đầu xóm Bến từng bị niêm phong suốt nhiều thập kỷ sau biến cố năm Canh Tý. Khi đội thợ bẩy phiến đá xanh lên để khơi mạch nước ngầm, những tiếng khua gàu giữa canh ba bắt đầu vọng lại từ lòng đất.",
            tags = listOf("Làng quê Bắc Bộ", "Giếng đá ong", "Gốc đa", "Dân gian"),
            artwork = ArtworkStyle.WELL,
            coverDrawableRes = R.drawable.img_cover_gieng_co_1796315594778,
            coverDrawableName = "img_cover_gieng_co_1796315594778",
            episodes = listOf(
                Episode(
                    id = "ep_gc_1",
                    storyId = "story_gieng_co",
                    number = 1,
                    title = "Tập 1: Phiến đá niêm phong",
                    durationSeconds = 210,
                    paragraphs = listOf(
                        "[calm] Các cụ làng Hạ xưa vẫn có câu... Cây đa đầu xóm có thần, giếng sâu cuối ngõ giữ phần người xưa. [pause=0.5] Vậy mà chẳng ai còn nhớ rõ vì sao miệng giếng đá ong dưới tán đa già lại bị bịt kín bằng một phiến đá xanh phủ đầy rêu mốc.",
                        "[slow] Mùa hạ năm ấy nắng gắt cháy đồng, ông Tám thuê thợ mang xà beng ra bẩy phiến đá để khơi lại mạch nước cũ. Ngay khoảnh khắc tảng đá nặng nề trượt khỏi thành giếng... một luồng hơi lạnh ngắt mang theo mùi bùn mục và hương nhang cũ bốc thẳng lên mặt đất. [pause=0.5] Mấy người thợ đồng loạt lùi lại, lưng áo ướt đẫm mồ hôi lạnh.",
                        "[eerie] Đêm đầu tiên sau khi mở giếng, cả xóm Bến nằm im nghe tiếng gàu gỗ chạm vào thành đá... lạch cạch... lạch cạch đều đặn suốt từ canh ba. [pause=0.8] Thế nhưng chiếc gàu thật của nhà ông Tám vẫn treo khô cong trên chạc cây khế sau hè.",
                        "[serious] Sáng sớm ra xem, mặt nước dưới đáy sâu phẳng lặng như một tấm gương đen. [pause=0.5] Chỉ có trên vành đá ong rêu phong... hiện rõ những vết tay nhỏ nhắn còn ướt nước, xếp vòng quanh hai chân nhang cháy dở tự bao giờ."
                    )
                ),
                Episode(
                    id = "ep_gc_2",
                    storyId = "story_gieng_co",
                    number = 2,
                    title = "Tập 2: Chiếc trâm bạc dưới bùn đen",
                    durationSeconds = 225,
                    paragraphs = listOf(
                        "[slow] Buổi chiều hôm sau, chiếc gàu múc bùn kéo lên một vật ánh sáng nhờ nhờ quấn chặt trong mớ tóc dài đen nhánh... Đó là một chiếc trâm bạc xỉn màu chạm hình hoa cúc cổ. [pause=0.5] Vừa trông thấy, cụ Đồ trong làng liền quỳ sụp xuống sân gạch, đôi tay run run chắp lại.",
                        "[serious] Cụ kể nhỏ về đêm hội rằm hơn sáu mươi năm trước... Cô đào hát chèo trẻ tuổi từng thề nguyền bên miệng giếng này, rồi lặng lẽ mất tích ngay trước khi đoàn gánh hát rời bến đò sương.",
                        "[eerie] Đêm ấy, người thợ nhặt chiếc trâm bỗng lên cơn sốt rét run cầm cập. Trong căn buồng tối om, anh ta cứ cất giọng ngân nga từng câu hát buồn não ruột... hệt như vọng từ dưới đáy nước sâu lên. [pause=0.8] Ngọn đèn dầu trên bàn thờ gia tiên bỗng xanh lè rồi tắt phụt. [whispering] Trả lại cho em... dưới này tối và lạnh lắm...",
                        "[calm] Dân làng vội mời cụ Đồ ra gốc đa lập lễ xin khất, đặt chiếc trâm bạc lên đĩa sứ trắng trước thành giếng mà khấn suốt ba canh. Cơn sốt của người thợ mới chịu dịu xuống khi sương muối đầu ngày phủ trắng ngọn tre."
                    )
                ),
                Episode(
                    id = "ep_gc_3",
                    storyId = "story_gieng_co",
                    number = 3,
                    title = "Tập 3: Đêm rằm trả lễ",
                    durationSeconds = 210,
                    paragraphs = listOf(
                        "[calm] Đúng đêm rằm sau ngày mở giếng, cả xóm Bến đóng cửa cài then từ chập tối để dân làng tiến hành lễ cầu siêu bên gốc đa. [pause=0.5] Dưới ánh nến sáp ong leo lét, mùi trầm hương hòa cùng hơi nước lạnh từ lòng giếng bốc lên nghi ngút.",
                        "[slow] Khi chiếc trâm bạc được thả nhẹ trở lại mặt nước đen thẫm, mặt giếng bỗng gợn lên một vòng sóng tròn đều dù trời hoàn toàn lặng gió. [pause=0.5] Từ dưới sâu thăm thẳm... một tiếng thở phào nhẹ nhõm vọng lên cùng dư âm điệu hát chèo xưa cũ.",
                        "[eerie] Mấy đứa trẻ nấp sau bờ rào tre nghe thấy tiếng guốc mộc bước xa dần ra phía bến đò. [pause=0.8] Cụ Đồ nghiêm giọng nhắc cả xóm... [whispering] Đừng ai ngó mặt xuống giếng đêm nay, để người ta thanh thản đi hết đường cũ...",
                        "[calm] Sau tuần lễ ấy, miệng giếng đá ong được rào lại cẩn thận bằng hàng tre xanh mướt, bên cạnh đặt một bát hương đá quanh năm ấm khói nhang mỗi tuần rằm mùng một."
                    )
                ),
                Episode(
                    id = "ep_gc_4",
                    storyId = "story_gieng_co",
                    number = 4,
                    title = "Tập 4: Lời khấn bên miếu đá sau mùa gặt",
                    durationSeconds = 230,
                    paragraphs = listOf(
                        "[calm] Nhiều năm trôi qua, lớp người cũ như cụ Đồ và ông Tám lần lượt quy tiên, nhưng lời răn bên giếng cổ làng Hạ vẫn được truyền lại nguyên vẹn qua từng mùa gặt mới.",
                        "[slow] Một đêm cuối thu gió bấc thổi mạnh, trận giông bất ngờ làm gãy một cành đa già đè sập hàng rào tre quanh thành giếng. Anh Minh, cháu nội ông Tám, một mình cầm đèn pin ra dọn cành gãy khi đồng hồ vừa điểm quá nửa đêm. [pause=0.5]",
                        "[eerie] Đứng bên thành đá ong ẩm ướt, anh chợt nghe tiếng nước khua nhè nhẹ dưới đáy sâu... như ai đó vừa khẽ khàng buông tay khỏi vành giếng. [pause=0.8] Làn gió lạnh lướt qua tai mang theo giọng nói thật dịu dàng nhưng xa xăm... [whispering] Cành cây đè gãy hàng rào rồi... sáng mai sửa lại giúp tôi nhé...",
                        "[calm] Không hề hoảng loạn, anh Minh chắp tay vái nhẹ trước bát hương đá, sáng sớm hôm sau gọi thanh niên trong xóm dựng lại hàng rào tre vững chãi hơn xưa. Chuyện giếng cổ làng Hạ khép lại như một lời nhắc nhở âm thầm của đất Bắc Bộ xưa: đất có Thổ Công, sông có Hà Bá, chớ bao giờ soi bóng mình xuống giếng cổ sau giờ Tuất kẻo thấy hai khuôn mặt nhìn lên cùng một lúc."
                    )
                )
            )
        ),
        Story(
            id = "story_deo_da",
            title = "Chuyến Xe Khách Cuối Cùng Qua Đèo Đá Trắng",
            subtitle = "Ghi chép từ tài xế đường dài Tây Bắc",
            category = StoryCategory.TRUE_SPIRITUAL,
            narrator = "Charon",
            listenCount = 163800L,
            badgeText = "Full",
            synopsis = "Mười một giờ đêm cuối đông, chuyến xe khách chạy tuyến miền núi rẽ vào khúc cua tay áo trên Đèo Đá Trắng. Khi ánh đèn pha vàng vọt quét qua cột mốc cây số bốn mươi tám, ba bóng người mặc áo mưa mỏng đứng lặng bên mép vực.",
            tags = listOf("Đèo núi", "Xe đêm", "Chuyện thật", "Miếu ven đường"),
            artwork = ArtworkStyle.MOUNTAIN_PASS,
            coverDrawableRes = R.drawable.img_cover_deo_da_1796315595112,
            coverDrawableName = "img_cover_deo_da_1796315595112",
            episodes = listOf(
                Episode(
                    id = "ep_dd_1",
                    storyId = "story_deo_da",
                    number = 1,
                    title = "Tập 1: Ba vị khách ở cột mốc 48",
                    durationSeconds = 205,
                    paragraphs = listOf(
                        "[calm] Dân chạy xe đường dài vẫn truyền tai nhau... Qua đèo lúc nửa đêm thấy miếu đá thì bóp một hồi còi nhẹ, thấy người vẫy ở khúc cua vắng thì nhìn kỹ bóng dưới chân. [pause=0.5] Đêm ấy sương trên Đèo Đá Trắng đặc quánh như sữa, tầm nhìn trước mũi xe chỉ còn vài bước.",
                        "[slow] Anh Hùng đã có mười lăm năm cầm lái, thuộc từng con dốc đá vôi. Khi xe vừa vượt qua ngôi miếu nhỏ lợp ngói rêu bên vách núi, ánh đèn pha bỗng quét trúng ba bóng người đứng sát mép đường... Cả ba đội nón lá sụp xuống che kín mặt, áo tơi ướt sũng dù trời hoàn toàn tạnh ráo. [pause=0.5]",
                        "[serious] Phụ xe kéo cửa gọi với ra, họ chẳng nói một lời nào mà lặng lẽ bước lên ngồi kín hàng ghế cuối cùng. Không ai đưa tiền vé, chỉ có một luồng khí lạnh ngắt như sương hầm lan dọc lối đi lên tận buồng lái.",
                        "[eerie] Anh Hùng liếc mắt lên gương chiếu hậu trong xe... [pause=0.8] Tim anh bỗng thắt lại. Mặt kính phản chiếu hàng ghế cuối trống trơn không một bóng người, chỉ có ba vũng nước đọng trên sàn gỗ đang nhỏ giọt tí tách... [whispering] Chạy chậm lại thôi bác tài... phía trước tối lắm..."
                    )
                ),
                Episode(
                    id = "ep_dd_2",
                    storyId = "story_deo_da",
                    number = 2,
                    title = "Tập 2: Khúc cua vực thẳm",
                    durationSeconds = 215,
                    paragraphs = listOf(
                        "[serious] Cố nén nhịp tim đập dồn, anh Hùng giảm số thấp, cho xe bò chậm rãi chưa đầy hai mươi cây số một giờ và thầm niệm bài chú bình an sư thầy ở chùa quê từng dặn.",
                        "[eerie] Bất chợt, hơi lạnh phả ngay sau gáy anh cùng giọng nói khàn đặc như vọng từ vách đá... [pause=0.8] [whispering] Dừng lại ngay... phía trước sạt núi rồi... [pause=0.5] Anh Hùng giật mình đạp phanh gấp. Bánh xe rít dài trên mặt đường ẩm sương rồi khựng lại ngay sát mép vực.",
                        "[slow] Chỉ vài nhịp thở sau, một khối đá trắng khổng lồ từ trên đỉnh vách ầm ầm đổ sập xuống chắn ngang lòng đường, ngay trước đầu xe chưa đầy ba sải tay. Cả khoang xe lặng phắc trong mùi đất đá mới vỡ.",
                        "[calm] Khi anh Hùng quay đầu lại định cất lời cảm tạ, hàng ghế cuối đã khô ráo tự lúc nào, cửa xe vẫn đóng chặt, chỉ còn ba nén hương chưa châm đặt ngay ngắn trên ghế gỗ."
                    )
                ),
                Episode(
                    id = "ep_dd_3",
                    storyId = "story_deo_da",
                    number = 3,
                    title = "Tập 3: Ngôi miếu đá bên sườn sương",
                    durationSeconds = 220,
                    paragraphs = listOf(
                        "[calm] Sáng hôm sau khi máy xúc thông được đoạn đường sạt lở, anh Hùng giữ lại ba nén hương kỳ lạ ấy và quay ngược trở lại cột mốc bốn mươi tám giữa trưa nắng hanh.",
                        "[slow] Ngôi miếu đá nằm khuất sau bụi lau trắng, bên cạnh là căn chòi nhỏ của bác Tư coi đường đã ngoài bảy mươi tuổi. Nhìn thấy ba nén hương trên tay anh Hùng, bác Tư bỗng lặng đi một lúc lâu trước khi mời anh chén nước chè xanh đặc quánh. [pause=0.5]",
                        "[serious] Bác kể rằng hơn hai chục năm trước, ngay tại khúc cua này từng có một chuyến xe chở ba người thợ mỏ gặp nạn lở đá trong đêm mưa gió. Người ta dựng miếu đá thờ chung, nhưng lâu rồi ít khách qua lại thắp nhang, chỉ những tài xế chạy tuyến muộn mới hay thấy họ đứng ven đường vẫy tay báo nguy.",
                        "[eerie] Đứng trước bát hương lạnh, anh Hùng châm lửa thắp ba nén nhang vừa nhận từ đêm qua. [pause=0.8] Giữa trưa vắng không một gợn gió, làn khói trắng bỗng uốn lượn quanh cột mốc bốn mươi tám như có người đang đứng nhận lễ... [whispering] Đường đèo còn dốc... bác tài đi giữ tay lái cho vững..."
                    )
                ),
                Episode(
                    id = "ep_dd_4",
                    storyId = "story_deo_da",
                    number = 4,
                    title = "Tập 4: Ba nén nhang lúc giao thừa",
                    durationSeconds = 235,
                    paragraphs = listOf(
                        "[calm] Từ đêm thoát nạn ấy, hễ chạy tuyến Đèo Đá Trắng, dù vội đến đâu anh Hùng cũng dừng lại bên miếu đá vài phút để đặt thẻ hương và chai nước suối sạch.",
                        "[slow] Đêm giao thừa năm đó, chuyến xe cuối năm chở toàn công nhân về quê ăn Tết gặp trận sương mù dày đặc nhất suốt mười năm qua. Đèn pha vàng vọt chỉ chiếu sáng được vài thước, cả xe ai nấy đều nín thở nhìn ra khoảng trắng xóa bên ngoài mép vực. [pause=0.5]",
                        "[eerie] Khi xe vừa qua cột mốc bốn mươi tám, anh Hùng thoáng thấy phía trước mũi xe có ba đốm lửa nhỏ màu hổ phách trôi là là sát mặt đường nhựa... dẫn đường từng mét qua ba khúc cua tay áo hiểm trở nhất. [pause=0.8] [whispering] Qua khúc cua này là tới chân đèo rồi... về nhà bình an nhé...",
                        "[calm] Đến chân đèo trời bỗng quang đãng, tiếng pháo hoa xa xa báo hiệu thời khắc năm mới vừa sang. Anh Hùng mỉm cười bấm một hồi còi dài hướng về đỉnh núi tối đen. Và bạn nhớ nhé, nếu có dịp đi qua những cung đèo sương mù đêm khuya, đừng quên thắp một nén nhang nhỏ ở miếu đá ven đường để cầu bình an trước khi lên dốc."
                    )
                )
            )
        ),
        Story(
            id = "story_phong_404",
            title = "Căn Phòng Trọ Số 404 Khu Tập Thể Cũ",
            subtitle = "Những điều kỳ lạ sau 12 giờ đêm",
            category = StoryCategory.URBAN_MYSTERY,
            narrator = "Charon",
            listenCount = 198400L,
            badgeText = "Full",
            synopsis = "Giá thuê rẻ bất ngờ ở khu tập thể xây từ thập niên tám mươi khiến Hoàng dọn vào ở ngay giữa tháng cô hồn. Từ đêm đầu tiên, chiếc đồng hồ treo tường luôn đứng kim lúc 00:14 và cánh tủ gỗ cũ phát ra tiếng gõ khe khẽ từ bên trong.",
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
                        "[slow] Không thể chợp mắt, Hoàng ngồi tựa lưng vào đầu giường, mắt dán chặt lên mảng trần bê tông loang lổ. Đúng 00 giờ 14 phút... tiếng bước chân nặng nề bắt đầu dậm chậm rãi ngay trên đỉnh đầu, dù bên trên tầng bốn chỉ là sân thượng bỏ hoang khóa kín.",
                        "[eerie] Cùng lúc ấy, chiếc tủ gỗ lim ở góc phòng bỗng rung nhẹ, cánh cửa tự hé ra một khe tối đen. [pause=0.8] Từ trong khoảng tối nồng mùi gỗ mục... có tiếng gõ tay khẽ khàng ba nhịp... cốc... cốc... cốc... [whispering] Chìa khóa... trả lại chỗ cũ cho tôi...",
                        "[serious] Hoàng lấy hết bình tĩnh bật đèn bàn rọi thẳng về phía góc tường. Khoang tủ trống rỗng chỉ đầy bụi thời gian, nhưng dưới đáy ngăn trên cùng rơi ra một cuốn sổ tay bìa sờn mép.",
                        "[calm] Trang cuối cuốn sổ viết nét chữ run rẩy của người thuê trọ năm năm trước... Hãy mở ngăn ván hai lớp phía sau tủ gỗ trước đêm thứ bảy nếu không muốn mãi nghe tiếng gõ cửa lúc 00 giờ 14."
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
                        "[serious] Bác kể đó là sổ ghi chép của anh Hòa, một sinh viên kiến trúc từng trọ ở phòng 404 hồi năm một chín chín lăm. Đêm mưa bão năm ấy, anh Hòa lên cơn đau tim đột ngột ngay trong phòng sau khi vừa giấu chiếc chìa khóa hòm kỷ vật của mẹ vào hốc tường phía sau tủ gỗ.",
                        "[eerie] Từ sau ngày gia đình đưa anh về quê, ai đến thuê căn phòng cuối hành lang cũng gặp cảnh kim đồng hồ dừng lại đúng 00 giờ 14, và tiếng gõ khe khẽ nhắc tìm lại món đồ còn sót. [pause=0.8] Trở lên phòng lúc chiều tà, Hoàng đưa tay gõ nhẹ vào vách hậu chiếc tủ gỗ lim... Quả nhiên bên trong phát ra tiếng rỗng bộp bộp khác hẳn gỗ đặc. [whispering] Mở ra đi... ngay phía sau tấm ván mỏng ấy...",
                        "[calm] Tim đập thình thịch, Hoàng dùng mũi kéo khẽ nạy chiếc đinh rỉ sét ở góc tủ. Một tấm ván ép trượt sang bên, để lộ chiếc hộp sắt nhỏ bọc khăn mùi soa đã ngả màu vàng úa."
                    )
                ),
                Episode(
                    id = "ep_p404_4",
                    storyId = "story_phong_404",
                    number = 4,
                    title = "Tập 4: Đêm thứ bảy & Bàn thờ gia thần",
                    durationSeconds = 240,
                    paragraphs = listOf(
                        "[calm] Bên trong chiếc hộp sắt là chiếc nhẫn bạc cũ cùng lá thư anh Hòa viết gửi mẹ nhưng chưa kịp đem ra bưu điện. Nhờ địa chỉ cũ còn lưu ở tổ dân phố, Hoàng và bác bảo vệ tìm được người em gái của anh Hòa để trao tận tay kỷ vật sau gần ba mươi năm thất lạc.",
                        "[slow] Tối thứ bảy hôm đó, Hoàng mua một bó hoa cúc vàng, đĩa quả ngọt và ba nén nhang trầm đặt trang trọng trên chiếc bàn gỗ sạch sẽ quay mặt ra cửa sổ tầng bốn. [pause=0.5] Khi đồng hồ trên tường chạm đúng 00 giờ 14 phút, cây kim giây khẽ khựng một nhịp rồi bất ngờ chạy tiếp tích tắc đều đặn.",
                        "[eerie] Không còn tiếng nước nhỏ giọt, cũng chẳng còn tiếng bước chân trên trần bê tông. [pause=0.8] Chỉ có ngọn khói nhang khẽ nghiêng về phía cửa sổ đang khép hờ cùng lời chào thật khẽ... [whispering] Cảm ơn cậu... tôi đi đây...",
                        "[calm] Sáng chủ nhật, nắng mai tràn ngập hành lang tầng bốn khu tập thể cũ lần đầu tiên sau nhiều năm lạnh lẽo. Và bạn ơi, khi chuyển đến một căn phòng trọ lạ, nhớ thắp ba nén nhang xin phép gia thần trước khi ngủ đêm đầu tiên, chớ vội động vào những món đồ chủ cũ để lại nếu chưa rõ ngọn ngành."
                    )
                )
            )
        ),
        Story(
            id = "story_bua_ngai",
            title = "Bùa Ngải Vùng Cao & Lời Nguyền Dòng Họ",
            subtitle = "Hồ sơ bí mật từ thầy mo già",
            category = StoryCategory.FOLKLORE,
            narrator = "Charon",
            listenCount = 129000L,
            badgeText = "Full",
            synopsis = "Trong chuyến đi điền dã sưu tầm cổ tục, Lâm vô tình mở chiếc hộp gỗ sơn đen cất giấu trên gác bếp nhà họ Hà. Kể từ đêm đó, mỗi lần nhắm mắt ngủ, cậu lại nghe tiếng trống chiêng trầm đục vang lên từ phía khe suối.",
            tags = listOf("Cổ tục", "Gác bếp", "Chữ dó", "Truyền kỳ"),
            artwork = ArtworkStyle.AMULET_CURSE,
            coverDrawableRes = null,
            episodes = listOf(
                Episode(
                    id = "ep_bn_1",
                    storyId = "story_bua_ngai",
                    number = 1,
                    title = "Tập 1: Chiếc hộp gỗ gác bếp",
                    durationSeconds = 215,
                    paragraphs = listOf(
                        "[calm] Tục xưa vùng núi vẫn răn rằng... Vật trên gác bếp là vật giữ hồn nhà, người ngoài chớ có tò mò tháo buộc. [pause=0.5] Nhưng niềm say mê cổ vật khiến Lâm quên bẵng lời dặn ấy.",
                        "[slow] Trên thanh xà gỗ ám khói đen kịt, chiếc hộp sơn then được buộc kín bằng bảy vòng chỉ đỏ đã bạc màu theo mưa nắng. Khi Lâm nhẹ tay gỡ mối chỉ cuối cùng... nắp hộp bật mở với tiếng kêu khô khốc. [pause=0.5] Bên trong chỉ có một tờ giấy dó vẽ nét chu sa sẫm màu và một lọn tóc tết ba.",
                        "[eerie] Ngay đêm hôm ấy, thung lũng lặng gió bỗng nổi cơn lốc lạnh buốt. Lâm nằm mơ màng giữa tiếng chiêng trống dồn dập vọng về từ khe suối sâu... thấy bóng những người mặc áo chàm đứng lặng quanh đống lửa cháy ngọn xanh rì. [pause=0.8] [whispering] Ai đã mở hộp... ai đã đánh thức lời thề bốn đời...",
                        "[serious] Sáng tỉnh dậy, ánh nắng sớm vẫn chưa xua tan màn sương dày. Trên cổ tay trái của Lâm hiện rõ một vòng tròn đỏ thẫm, nóng râm ran như vừa chạm phải tàn hương."
                    )
                ),
                Episode(
                    id = "ep_bn_2",
                    storyId = "story_bua_ngai",
                    number = 2,
                    title = "Tập 2: Tờ giấy dó nét chu sa",
                    durationSeconds = 225,
                    paragraphs = listOf(
                        "[serious] Hoảng hốt mang chiếc hộp đến gặp thầy mo già sống bên sườn đồi, Lâm vừa xắn tay áo lên thì cụ già liền rút vội chiếc khăn chàm che lấy cổ tay cậu. [pause=0.5] Cụ khẽ thở dài... Đó không phải bùa hại người, mà là ấn giữ lời thề hòa giải của hai dòng họ đã ngủ yên qua bốn đời.",
                        "[slow] Cụ trải tờ giấy dó cổ ra dưới ánh đèn dầu, chỉ vào những nét chu sa ngoằn ngoèo như rễ cây cổ thụ. Xưa kia khi tổ tiên hai họ lập lời thề chấm dứt mối thù truyền kiếp, họ cắt tóc kết nghĩa rồi niêm phong bằng bảy vòng chỉ đỏ trên gác bếp cao nhất bản.",
                        "[eerie] Ai tự ý tháo mở khi chưa đủ trăm năm sẽ đánh động phần hương linh chứng giám bên khe suối. [pause=0.8] Đêm thứ hai ở nhà thầy mo, tiếng trống đồng lại vang vọng từ ngoài sương dày... gần đến mức Lâm cảm nhận rõ mặt sàn gỗ rung nhẹ dưới lưng. [whispering] Chưa trả vật về gác cũ... tiếng chiêng chưa dừng...",
                        "[calm] Thầy mo lặng lẽ gõ ba tiếng chuông đồng nhỏ giữ vía cho Lâm, hẹn đúng đêm ba mươi tối trời sẽ dẫn cậu lên gò đất cao làm lễ khấn trả ấn."
                    )
                ),
                Episode(
                    id = "ep_bn_3",
                    storyId = "story_bua_ngai",
                    number = 3,
                    title = "Tập 3: Nghi lễ giải hạn đêm ba mươi",
                    durationSeconds = 230,
                    paragraphs = listOf(
                        "[serious] Đêm ba mươi cuối tháng không một ánh trăng, hai người lặng lẽ men theo lối mòn lên gò đất cao trước giờ Tý. Trên chiếc mâm đồng đặt bát nước suối đầu nguồn, ba nén trầm hương và tấm vải đỏ mới chưa từng qua kéo cắt. [pause=0.5]",
                        "[slow] Thầy mo đọc bài khấn bằng tiếng cổ trầm đều, âm điệu vang vọng giữa núi rừng yên tĩnh như tiếng nước chảy dưới khe đá sâu. Lâm quỳ bên cạnh, giữ hơi thở chậm rãi theo nhịp mõ gỗ.",
                        "[eerie] Khi ngọn hương vừa bén lửa, gió rừng bỗng thổi tạt tàn lửa bay lả tả quanh vòng tròn tro bếp. Trong tiếng lá tre xào xạc... dường như có nhiều giọng nói trầm thấp đồng thanh cất lên quanh tán cây. [pause=0.8] [whispering] Đã nhận lễ... trả lại bình yên...",
                        "[calm] Bất chợt ánh lửa hương dịu lại, vòng đỏ trên cổ tay Lâm cũng nguội hẳn đi, không còn cảm giác bỏng rát như suốt những ngày vừa qua."
                    )
                ),
                Episode(
                    id = "ep_bn_4",
                    storyId = "story_bua_ngai",
                    number = 4,
                    title = "Tập 4: Bảy vòng chỉ đỏ trả về gác bếp",
                    durationSeconds = 240,
                    paragraphs = listOf(
                        "[calm] Gần sáng, hai người quay về nếp nhà gỗ cũ của dòng họ Hà. Con cháu trong nhà đã đốt sẵn bếp củi pơ-mu thơm nồng, khói bếp bay lên làm ấm cả gian nhà sàn.",
                        "[slow] Trước sự chứng kiến của trưởng họ và thầy mo, Lâm tự tay gói lại tờ giấy dó và lọn tóc tết ba vào hộp gỗ sơn then, buộc đủ bảy vòng chỉ đỏ mới tinh rồi trịnh trọng đặt lại đúng thanh xà cao nhất trên gác bếp. [pause=0.5]",
                        "[eerie] Khoảnh khắc chiếc hộp chạm vào thanh gỗ ám khói, một làn gió nhẹ lướt qua cửa sổ bếp mang theo tiếng chiêng ngân một hồi dài thanh thoát rồi tắt hẳn. [pause=0.8] [whispering] Ngủ yên... giữ nếp nhà...",
                        "[calm] Trên cổ tay Lâm giờ chỉ còn làn da lành lặn như chưa từng có chuyện gì xảy ra. Sau này đi đến bất cứ miền đất lạ nào, xin bạn hãy giữ lòng tôn kính với nếp nhà của người bản địa, chớ bao giờ tự ý mở vật cất giữ nơi bàn thờ hay gác bếp."
                    )
                )
            )
        ),
        Story(
            id = "story_gac_den",
            title = "Người Gác Đền Bên Bờ Sông Cái",
            subtitle = "Truyện lạ êm dịu cho đêm khuya",
            category = StoryCategory.BEDTIME_STRANGE,
            narrator = "Charon",
            listenCount = 94600L,
            badgeText = "Full",
            synopsis = "Ông Tư giữ ngôi đền cổ bên bến đò sông Cái suốt bốn mươi năm. Mỗi độ nước nổi sương giăng, những ngọn đèn hoa đăng ấm áp tự trôi tấp vào bến đá, mang theo câu chuyện ân tình lặng lẽ giữa hai cõi.",
            tags = listOf("Bến đò sương", "Sông Cái", "Đèn dầu", "Ngủ ngon"),
            artwork = ArtworkStyle.RIVER_SHRINE,
            coverDrawableRes = null,
            episodes = listOf(
                Episode(
                    id = "ep_gd_1",
                    storyId = "story_gac_den",
                    number = 1,
                    title = "Tập 1: Đèn hoa đăng mùa nước nổi",
                    durationSeconds = 190,
                    paragraphs = listOf(
                        "[calm] Người sống ven sông Cái vẫn truyền nhau câu ca... Thắp một ngọn đèn bên bến vắng, dẫn đường cho khách lỡ đò đêm sương. [pause=0.5] Bốn mươi năm trông nom ngôi đền cổ mái ngói rêu phong, ông Tư đã quen với tiếng sóng vỗ nhè nhẹ dưới chân cầu gỗ.",
                        "[slow] Đêm ấy sương thu trải mỏng trên mặt nước phẳng lặng. Ông Tư châm ấm trà sen, ngồi dưới hiên tam quan nghe tiếng chuông gió bằng đồng khẽ ngân theo làn gió bấc đầu mùa. Không gian trầm mặc, yên ả đến nỗi nghe rõ từng giọt sương rơi trên lá bàng khô.",
                        "[eerie] Đến khoảng canh ba, từ khúc sông mờ mịt phía thượng nguồn... bỗng trôi về hàng chục ngọn đèn hoa đăng tỏa quầng sáng vàng ấm. [pause=0.8] Chúng không trôi theo dòng xiết mà chậm rãi rẽ nước, tấp hết vào bậc đá trước cửa đền.",
                        "[calm] Trong làn khói hương quyện sương đêm, ông Tư thoáng thấy dáng một người lái đò mặc áo tơi đứng chắp tay vái nhẹ từ xa... [whispering] Đa tạ ông cụ vẫn giữ ngọn đèn bến cũ... [pause=0.5] Rồi bóng người nhẹ nhàng tan vào mặt sông êm đềm."
                    )
                ),
                Episode(
                    id = "ep_gd_2",
                    storyId = "story_gac_den",
                    number = 2,
                    title = "Tập 2: Bức thư trong ống tre",
                    durationSeconds = 195,
                    paragraphs = listOf(
                        "[calm] Sáng hôm sau khi sương tan, vướng bên rễ đa bến nước là một ống tre nhỏ đậy nút sáp ong còn mới. Bên trong cuộn tròn mảnh giấy pơ-luya viết bằng nét mực tàu ngay ngắn, thoảng mùi trầm nhẹ.",
                        "[slow] Bức thư gửi lời cảm ơn đến người giữ đền đã cần mẫn lau lồng kính, châm dầu hỏa thắp sáng ngọn đèn bão trên cột đá suốt mấy chục năm trời... giúp những chuyến đò lạc lối trong đêm sương tìm được bến bình yên.",
                        "[calm] Ông Tư cẩn thận cất mảnh giấy vào chiếc hộp gỗ đặt trên án hương, rồi lấy khăn vải lau sạch từng giọt sương còn đọng trên lồng kính đèn bão. [pause=0.5] Ngoài kia, mặt sông Cái lặng trôi mang theo tiếng sóng dịu dàng như lời ru.",
                        "[slow] Đêm tiếp theo, trong ánh lửa dầu ấm áp bên bến nước, ông Tư bắt đầu kể cho cậu cháu nhỏ ngồi cạnh nghe về khởi nguồn của ngọn đèn không bao giờ tắt ấy."
                    )
                ),
                Episode(
                    id = "ep_gd_3",
                    storyId = "story_gac_den",
                    number = 3,
                    title = "Tập 3: Chuyến đò cuối thu năm Kỷ Mão",
                    durationSeconds = 205,
                    paragraphs = listOf(
                        "[calm] Hơn bốn chục năm về trước, vào một đêm cuối thu năm Kỷ Mão, ông Tư khi ấy mới đôi mươi cũng từng suýt bỏ mạng giữa dòng nước lũ khi chèo đò ngang chở thuốc cứu người qua sông.",
                        "[slow] Giữa lúc sương mù phủ kín hai bờ không phân biệt nổi phương hướng, bỗng có một chấm sáng nhỏ từ mái ngói đền cổ ven sông rọi ra như ngọn hải đăng hiền hậu. [pause=0.5] Nhờ ánh đèn dầu le lói ấy, con thuyền nan nhỏ đã cập bến đá bình an.",
                        "[eerie] Khi ông Tư lên bờ cảm tạ, ngôi đền hoàn toàn vắng bóng người, chỉ có ngọn đèn bão vừa được châm đầy dầu treo ngay ngắn trên cột đá trước tam quan. [pause=0.8] Trong tiếng gió thổi qua hàng tre bến nước như có tiếng nhắc nhở dịu dàng... [whispering] Mai sau giữ lấy ngọn đèn này... cho người lỡ bước đêm khuya...",
                        "[calm] Từ đêm ấy, ông Tư xin dân làng ở lại trông coi hương khói cho ngôi đền nhỏ và giữ lời thề suốt đời không để đèn bến sông tắt sáng một đêm nào."
                    )
                ),
                Episode(
                    id = "ep_gd_4",
                    storyId = "story_gac_den",
                    number = 4,
                    title = "Tập 4: Ngọn đèn bão không bao giờ tắt",
                    durationSeconds = 215,
                    paragraphs = listOf(
                        "[calm] Đêm nay gió bấc về sớm, sương trắng lại bảng lảng trên những ngọn dừa nước ven bờ sông Cái. Bên hiên đền cổ, cậu cháu nhỏ nay đã khôn lớn, tự tay châm dầu và vặn vừa ngọn bấc đèn bão thay ông Tư tuổi cao sức yếu.",
                        "[slow] Ánh sáng vàng ấm lan tỏa xuống những bậc đá rêu phong, soi rõ mặt nước êm đềm lấp lánh ánh sao đêm. [pause=0.5] Tiếng sóng vỗ bờ nhịp nhàng hòa cùng tiếng chuông gió đồng khe khẽ tạo thành bản nhạc ru ngủ hiền hòa của làng quê Bắc Bộ.",
                        "[calm] Từ xa ngoài bãi bồi, một đốm đèn hoa đăng nhỏ trôi chậm qua trước cửa đền rồi rẽ sóng trôi xuôi về hạ lưu... như lời chào bình an của những chuyến đò xưa.",
                        "[slow] Trước khi khép mắt ngủ đêm nay, bạn hãy nhớ giữ tâm thế bình an, bởi đôi khi điều linh thiêng quanh ta không phải để dọa nạt... mà là để nhắc ta giữ trọn một tấm lòng thiện lương với người đã khuất."
                    )
                )
            )
        ),
        Story(
            id = "story_benh_vien",
            title = "Cuốn Nhật Ký Bỏ Quên Trong Bệnh Viện Cũ",
            subtitle = "Ký ức tầng hầm khu điều trị số 3",
            category = StoryCategory.TRUE_SPIRITUAL,
            narrator = "Charon",
            listenCount = 151300L,
            badgeText = "Full",
            synopsis = "Trong đợt kiểm kê hồ sơ trước khi giải tỏa dãy nhà cổ của bệnh viện tỉnh, Lan nhặt được cuốn nhật ký bìa da nằm kẹt sau tủ sắt phòng trực. Những dòng chữ ố vàng ghi lại ca trực đêm cuối năm 1998 đầy ám ảnh.",
            tags = listOf("Bệnh viện cũ", "Ca trực đêm", "Nhật ký", "Tâm linh"),
            artwork = ArtworkStyle.HOSPITAL_DIARY,
            coverDrawableRes = null,
            episodes = listOf(
                Episode(
                    id = "ep_bv_1",
                    storyId = "story_benh_vien",
                    number = 1,
                    title = "Tập 1: Ca trực cuối dãy hành lang B",
                    durationSeconds = 205,
                    paragraphs = listOf(
                        "[calm] Người làm ca đêm nơi nhà thương cũ vẫn có lệ kiêng... Nghe tiếng chuông gọi từ phòng bỏ trống, đừng vội chạy vào khi chưa gọi đủ tên người trực cùng. [pause=0.5]",
                        "[slow] Khu điều trị số ba đã đóng cửa gần chục năm, mùi thuốc cũ quyện với mùi vôi vữa ẩm vẫn phảng phất dọc hành lang dài tối om. Khi dọn chiếc tủ sắt han gỉ ở phòng trực tầng hai, Lan thấy cuốn sổ bìa da nâu kẹt sâu phía sau góc tường.",
                        "[serious] Trang đầu tiên chỉ ghi vẻn vẹn một dòng mực tím đã phai... Không trả lời chuông gọi giường số bảy sau hai giờ sáng. [pause=0.5] Đúng lúc Lan lật sang trang thứ hai, bóng đèn hành lang ngoài cửa bỗng nhấp nháy ba lần rồi tối sầm.",
                        "[eerie] Từ cuối dãy cầu thang bộ... vang lên tiếng bánh xe đẩy lọc cọc... lọc cọc tiến lại mỗi lúc một gần. [pause=0.8] Qua ô cửa kính mờ bụi, Lan thoáng thấy bóng một nữ điều dưỡng mặc áo blouse trắng cũ đứng lặng yên bên tủ thuốc... [whispering] Cô ơi... đọc nốt trang cuối giúp tôi..."
                    )
                ),
                Episode(
                    id = "ep_bv_2",
                    storyId = "story_benh_vien",
                    number = 2,
                    title = "Tập 2: Trang viết còn dang dở",
                    durationSeconds = 215,
                    paragraphs = listOf(
                        "[calm] Đêm ấy về nhà, Lan ngồi dưới ngọn đèn bàn ấm áp, lật giở từng trang giấy ố vàng còn lại. Người viết cuốn nhật ký là một bác sĩ trẻ trực đúng đêm giao thừa năm 1998 tại phòng số bảy.",
                        "[slow] Ông ghi lại chuyện một cụ ông bệnh nặng vừa qua đời buổi chiều, nhưng nửa đêm bảng điện lại sáng đèn ở giường số bảy. Trong tĩnh lặng của phòng bệnh, tiếng thở nhẹ bên tai nhờ ông ghi lại địa chỉ chiếc rương kỷ vật cất dưới gốc nhãn sau nhà để trao cho con cháu ở quê.",
                        "[serious] Thế nhưng ở trang cuối cùng, nét chữ chợt dừng lại ngang câu dặn dò chưa viết xong địa chỉ thôn xóm vì bác sĩ phải chạy đi cấp cứu ca khác ngay lúc rạng sáng. [pause=0.5] Kẹp giữa trang cuối ấy là một tấm phiếu khám bệnh mờ mực vẫn còn giữ nguyên tên làng cổ bên kia đê sông Đuống.",
                        "[eerie] Lan khép cuốn sổ lại, chợt thấy hơi lạnh thoảng qua sau gáy cùng tiếng lật giấy khe khẽ trên bàn làm việc... [pause=0.8] [whispering] Vẫn còn kịp... gửi nốt về làng cho tôi nhé..."
                    )
                ),
                Episode(
                    id = "ep_bv_3",
                    storyId = "story_benh_vien",
                    number = 3,
                    title = "Tập 3: Chiếc rương gỗ nơi quê cũ",
                    durationSeconds = 225,
                    paragraphs = listOf(
                        "[calm] Cuối tuần ấy, Lan xin nghỉ phép một ngày, bắt xe buýt vượt qua đê sông Đuống tìm về ngôi làng cổ ghi trên tấm phiếu khám bệnh năm 1998.",
                        "[slow] Nhờ các cụ cao niên trong xóm chỉ đường, Lan tìm đến nếp nhà ngói năm gian rêu phong nằm nép dưới tán nhãn già. Người cháu đích tôn của cụ ông năm xưa sững sờ khi nhìn thấy nét bút và chữ ký quen thuộc trong cuốn nhật ký bìa da nâu. [pause=0.5]",
                        "[serious] Cả gia đình cùng nhau ra góc vườn sau nhà, đào xuống dưới gốc nhãn cổ thụ và quả nhiên chạm trúng một chiếc rương gỗ lim bọc đồng vẫn còn nguyên vẹn. Bên trong là tấm huân chương cũ cùng xấp thư thời chiến mà cụ ông cất giữ suốt nửa đời người.",
                        "[eerie] Khi nén nhang thơm vừa được thắp lên bàn thờ gia tiên trong gian nhà ngói, ngọn lửa nến trên bát hương khẽ lay động ba nhịp dịu dàng dù cửa bức bàn đang đóng kín. [pause=0.8] [whispering] Tâm nguyện xong rồi... cảm ơn cô gái trẻ..."
                    )
                ),
                Episode(
                    id = "ep_bv_4",
                    storyId = "story_benh_vien",
                    number = 4,
                    title = "Tập 4: Bóng áo trắng bên tủ thuốc",
                    durationSeconds = 220,
                    paragraphs = listOf(
                        "[calm] Trở lại bệnh viện tỉnh vào buổi chiều cuối cùng trước khi đội thi công tiến hành tháo dỡ khu điều trị số ba, Lan mang theo một bó cúc trắng đặt nhẹ trên chiếc bàn gỗ cũ ở phòng trực tầng hai.",
                        "[slow] Hành lang B hôm nay ngập ánh nắng chiều xiên qua những khung cửa sổ bụi mờ, không còn vẻ ẩm lạnh u tịch như những ngày trước. Lan bước qua cửa phòng số bảy, lặng lẽ cúi đầu tiễn biệt một ký ức cũ sắp khép lại theo thời gian. [pause=0.5]",
                        "[eerie] Trước khi bước xuống cầu thang bộ, Lan thoáng ngoái nhìn lại phía tủ thuốc đầu hành lang... Bóng áo blouse trắng mờ ảo khẽ cúi đầu mỉm cười rồi tan biến vào tia nắng cuối ngày. [pause=0.8] [whispering] Bình an nhé... đừng quên lời dặn nơi hành lang cũ...",
                        "[calm] Dãy nhà cổ rồi sẽ nhường chỗ cho những khu điều trị khang trang mới, nhưng câu chuyện về cuốn nhật ký bỏ quên vẫn nhắc ta một điều giản dị: có những linh hồn còn nấn ná lại trần gian chẳng phải để hù dọa ai, mà chỉ vì còn một lời dặn dò chưa kịp gửi. Và bạn nhớ nhé, nếu đi qua nơi từng gắn với nhiều sinh ly tử biệt vào đêm muộn, hãy giữ lòng kính trọng và bước đi thật khẽ."
                    )
                )
            )
        )
    )

    val initialComments: Map<String, List<StoryComment>> = mapOf(
        "story_ban_muong" to listOf(
            StoryComment(
                id = "c1",
                storyId = "story_ban_muong",
                author = "Trần Quốc Bảo",
                content = "Đeo tai nghe lúc 12 giờ đêm nghe đủ 4 tập liền mạch, đoạn tiếng gọi ngoài cầu thang với tiếng mưa rơi mà lạnh hết sống lưng.",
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
                content = "Quê nội mình ngoài Bắc cũng có giếng đá ong cổ dưới gốc đa, các cụ cấm tuyệt đối không cho trẻ con soi xuống buổi tối.",
                createdAtText = "3 ngày trước"
            )
        ),
        "story_phong_404" to listOf(
            StoryComment(
                id = "c4",
                storyId = "story_phong_404",
                author = "Lê Minh Anh",
                content = "Cả 4 tập cuốn từ đầu đến cuối, nghe đoạn gõ tủ gỗ rồi tiếng thì thầm mà phải bật hẹn giờ tắt 15 phút luôn.",
                createdAtText = "5 giờ trước"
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
