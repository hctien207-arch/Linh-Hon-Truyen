package com.example.data

import com.example.R
import com.example.model.ArtworkStyle
import com.example.model.Episode
import com.example.model.Story
import com.example.model.StoryCategory

internal val trueSpiritualStories: List<Story> = listOf(
    Story(
        id = "story_ban_muong",
        title = "Đêm Trắng Ở Bản Mường",
        subtitle = "Truyện tâm linh đặc sắc tuần này",
        category = StoryCategory.TRUE_SPIRITUAL,
        narrator = "Charon",
        listenCount = 184200L,
        badgeText = "Full",
        synopsis = "Chuyến khảo sát rừng đầu nguồn đưa Minh dừng chân tại một bản Mường hẻo lánh dưới chân núi đá vôi. Đêm rằm tháng Bảy sương phủ trắng xóa, cả bản đóng kín cửa từ chập tối, kéo Minh vào hành trình mười đêm giải mã bí ẩn bên gốc gạo đầu nguồn.",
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
                    "[serious] Không thể rời bản khi trời đã sập tối, già làng chuẩn bị một mâm lễ mộc mạc gồm xôi nếp nương, nước suối đầu nguồn và ba nén nhang trầm đặt ngay nơi đầu cầu thang gỗ. [pause=0.5] Cụ dặn Minh quỳ xuống vái ba lạy hướng về phía gốc gạo, thành tâm xin phép tá túc qua đêm.",
                    "[slow] Khói nhang vừa bốc lên đã cuộn tròn thành một cột mảnh đứng thẳng giữa gió đêm, không hề tạt sang hai bên. [pause=0.5] Trong gian nhà sàn tối om không ánh điện, hai ông cháu ngồi lặng bên bếp tro nghe tiếng côn trùng rả rích bỗng dưng im bặt vào đúng nửa đêm.",
                    "[eerie] Ngoài sân đất ẩm, tiếng bước chân trần lại vang lên một lượt... nhưng lần này không leo lên cầu thang. [pause=0.8] Bóng áo chàm dừng lại trước mâm lễ dưới hiên, khẽ cúi đầu rồi cất tiếng thở dài nhẹ như làn khói... [whispering] Phải đường rồi... nhưng thằng nhỏ vẫn đang đợi dưới khe cầu gãy...",
                    "[calm] Bình minh ló dạng sau dãy núi đá vôi, sương tan sạch để lộ một chiếc chuông đồng nhỏ xíu mắc trên mảnh vải chàm ở chắn bùn xe. Già làng nhìn thấy mà biến sắc: đó là chiếc chuông đeo cổ của đứa trẻ mất tích hai mươi năm trước."
                )
            ),
            Episode(
                id = "ep_bm_5",
                storyId = "story_ban_muong",
                number = 5,
                title = "Tập 5: Chiếc chuông đồng bên khe cầu gãy",
                durationSeconds = 235,
                paragraphs = listOf(
                    "[slow] Già làng run rẩy nâng chiếc chuông đồng xanh rỉ trên tay, nước mắt chợt nhòe đi sau hàng mi trắng. Năm trận lũ ống ấy, người ta chỉ tìm thấy thi thể người mẹ dưới gốc gạo chứ không tìm được cậu bé bảy tuổi mang chiếc chuông đồng đeo cổ.",
                    "[serious] Chính vì mẹ con chia lìa âm dương suốt hai mươi năm nên vong linh người mẹ mới mãi quanh quẩn nơi đầu bản không chịu siêu thoát. [pause=0.5] Chiếc chuông mắc vào bánh xe của Minh chính là tín vật dẫn đường.",
                    "[eerie] Chiều hôm ấy, Minh cùng già làng và hai trai tráng khỏe mạnh men theo khe suối ngược vào vùng rừng rậm tìm dấu tích cây cầu gỗ bị lũ cuốn xưa. [pause=0.8] Càng vào sâu, không khí càng lạnh buốt như bước vào hầm đá. Trong tiếng suối chảy rì rầm bỗng xen lẫn tiếng chuông leng keng khe khẽ... [whispering] Ở đây này... dưới gốc cây đổ...",
                    "[calm] Bốn người dừng bước trước một thân gỗ nghiến mục khổng lồ nằm vắt ngang tảng đá rêu, nơi khe nước tụ lại thành một vũng sâu xanh thẫm."
                )
            ),
            Episode(
                id = "ep_bm_6",
                storyId = "story_ban_muong",
                number = 6,
                title = "Tập 6: Tiếng khóc trẻ thơ dưới khe đá",
                durationSeconds = 240,
                paragraphs = listOf(
                    "[serious] Mây đen bất ngờ kéo kín bầu trời thung lũng dù đồng hồ mới chỉ bốn giờ chiều. Già làng thắp ba nén nhang cắm lên tảng đá phẳng bên vũng nước sâu, lầm rầm khấn xin sơn thần mở mắt chỉ đường. [pause=0.5]",
                    "[slow] Khi những thanh niên dùng sào tre thăm dò bên dưới phần rễ cây nghiến mục, đầu sào bỗng chạm phải một hốc đá hẹp bị sỏi cuội lấp gần kín miệng.",
                    "[eerie] Ngay lúc sỏi đá được gạt sang một bên, tiếng gió luồn qua khe núi bỗng hóa thành tiếng trẻ con thút thít gọi mẹ thật nhỏ, nghe đến thắt lòng. [pause=0.8] Cả bốn người đứng lặng chết trân khi thấy bên trong hốc đá còn sót lại mảnh áo chàm nhỏ xíu cùng chiếc vòng bạc giống hệt chiếc vòng của già làng... [whispering] Mẹ ơi... con ở dưới này lâu quá rồi...",
                    "[calm] Đêm ấy cả bản Mường thức trắng bên bếp lửa hồng, lặng lẽ chuẩn bị tấm vải trắng sạch và quan tài gỗ pơ-mu nhỏ để rước cậu bé về an táng bên cạnh phần mộ người mẹ trên đồi cao."
                )
            ),
            Episode(
                id = "ep_bm_7",
                storyId = "story_ban_muong",
                number = 7,
                title = "Tập 7: Đêm cầu siêu giữa sương mù Tây Bắc",
                durationSeconds = 235,
                paragraphs = listOf(
                    "[slow] Tối hôm sau, dân bản tập trung tại ngôi miếu đá dưới gốc gạo cổ thụ. Mấy chục ngọn đuốc nứa bập bùng soi sáng cả khoảng sân đất ẩm ướt giữa màn sương trắng dày đặc.",
                    "[serious] Thầy cúng người Mường gõ nhịp chiêng đồng trầm đục suốt ba canh, đọc bài tiễn linh dẫn đường cho mẹ con người xấu số tìm thấy nhau giữa cõi mịt mùng. [pause=0.5] Minh ngồi giữ chiếc chuông đồng nhỏ trên hai tay, lắng nghe từng nhịp chiêng vang vọng dội vào vách núi đá vôi.",
                    "[eerie] Đúng nửa đêm, màn sương quanh gốc gạo bỗng tách ra làm hai luồng lặng lẽ. [pause=0.8] Trong ánh đuốc chập chờn, mọi người đều thấy thấp thoáng dáng một người phụ nữ áo chàm dắt tay một cậu bé đi chậm rãi qua trước miếu đá... [whispering] Mẹ tìm thấy con rồi... đừng lạnh nữa con nhé...",
                    "[calm] Chiếc chuông đồng trên tay Minh bỗng rung nhẹ một tiếng thanh thoát rồi im hẳn, tỏa ra hơi ấm dịu nhẹ lạ thường."
                )
            ),
            Episode(
                id = "ep_bm_8",
                storyId = "story_ban_muong",
                number = 8,
                title = "Tập 8: Ngôi mộ đôi trên sườn đồi cỏ lau",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Sáng hôm sau trời tạnh ráo lạ thường, nắng vàng trải mượt trên những sườn đồi cỏ lau trắng muốt. Dân bản cùng Minh đưa chiếc hòm gỗ pơ-mu lên an táng trang trọng ngay bên cạnh phần mộ người mẹ hướng mặt ra thung lũng bình yên.",
                    "[slow] Khi nấm đất mới được đắp tròn trịa và bó hoa dại được đặt ngay ngắn trước bia đá, một đàn bướm trắng không biết từ đâu bay về đậu kín quanh cụm cỏ lau xanh mướt. [pause=0.5]",
                    "[eerie] Lúc hạ sơn trở về nhà sàn, Minh đi sau cùng bỗng cảm thấy có bàn tay mát lạnh khẽ chạm nhẹ vào vai mình như lời chào tạm biệt... [pause=0.8] [whispering] Cảm ơn chú bộ đội khảo sát... đường rừng từ nay quang rồi...",
                    "[calm] Quay lại chỉ thấy vạt cỏ lau đung đưa nhẹ dưới nắng mai, lòng Minh bỗng thấy nhẹ nhõm đến lạ sau bao ngày căng thẳng."
                )
            ),
            Episode(
                id = "ep_bm_9",
                storyId = "story_ban_muong",
                number = 9,
                title = "Tập 9: Lời tạm biệt bên bếp lửa nhà sàn",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Đêm cuối cùng ở lại bản Mường trước khi tiếp tục chuyến khảo sát rừng đầu nguồn, Minh ngồi quây quần bên bếp lửa nhà sàn cùng già làng và các bác trong bản.",
                    "[slow] Lần này không còn cánh cửa đóng kín hay nỗi lo âu rình rập ngoài hiên. Mọi người uống chén rượu ngô men lá thơm nồng, kể cho nhau nghe chuyện làm nương và mùa măng sắp tới. [pause=0.5]",
                    "[eerie] Quá nửa đêm, khi sương lại giăng nhẹ ngoài mái ngói âm dương, Minh bước ra đầu cầu thang hít thở khí trời. Không còn tiếng bước chân trần hay tiếng gọi tên quái dị lúc giờ Tý, chỉ có ánh trăng vằng vặc soi rõ con dốc đá yên tĩnh... [pause=0.8] [whispering] Bình an nhé... người khách phương xa...",
                    "[calm] Già làng đứng sau lưng khẽ mỉm cười, trao lại cho Minh chiếc vòng bạc chạm hoa văn cổ làm vật hộ thân suốt chặng đường rừng phía trước."
                )
            ),
            Episode(
                id = "ep_bm_10",
                storyId = "story_ban_muong",
                number = 10,
                title = "Tập 10: Ánh bình minh trên dốc đá sương tan",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[calm] Sáu giờ sáng, sương tan sạch để lộ con đường đất đỏ khô ráo dưới ánh bình minh rực rỡ. Chiếc xe máy của Minh chỉ ấn nhẹ một cái đã nổ máy giòn tan.",
                    "[slow] Trước khi lên yên xe, Minh dừng lại bên ngôi miếu đá dưới gốc gạo đầu bản, thắp ba nén nhang kính cẩn rồi cúi chào già làng và bà con đứng tiễn trên đầu dốc. [pause=0.5]",
                    "[eerie] Khi xe lăn bánh xuống con dốc quanh co, gương chiếu hậu thoáng phản chiếu bóng cây gạo sừng sững xanh tươi giữa trời mây Tây Bắc... [pause=0.8] [whispering] Đi qua bản vắng lúc sương giăng... nhớ giữ một nén nhang thơm và tấm lòng thiện lương...",
                    "[calm] Đêm trắng ở bản Mường khép lại như một ký ức linh thiêng không thể nào quên. Chuyến đi giúp Minh hiểu rằng phía sau mỗi nỗi sợ hãi nơi rừng thiêng nước độc, đôi khi chỉ là một cuộc chờ đợi kéo dài cần bàn tay con người nối lại bình yên."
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
        synopsis = "Mười một giờ đêm cuối đông, chuyến xe khách chạy tuyến miền núi rẽ vào khúc cua tay áo trên Đèo Đá Trắng. Khi ánh đèn pha vàng vọt quét qua cột mốc cây số bốn mươi tám, hành trình mười đêm giải mã lời báo nguy của ba vị khách áo mưa chính thức bắt đầu.",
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
                    "[eerie] Khi xe vừa qua cột mốc bốn mươi tám, anh Hùng thoáng thấy phía trước mũi xe có ba đốm lửa nhỏ màu hổ phách trôi là là sát mặt đường nhựa... dẫn đường từng mét qua ba khúc cua tay áo hiểm trở nhất. [pause=0.8] [whispering] Qua khúc cua này là tới chân đèo rồi... nhưng dưới khe đá vẫn còn một chiếc cặp lồng cũ...",
                    "[calm] Đưa hết hành khách về chân đèo đón giao thừa an toàn, anh Hùng cứ day dứt mãi về câu nói bỏ lửng bên tai. Anh tự nhủ sang đầu xuân sẽ quay lại sườn đèo cùng bác Tư tìm hiểu thân nhân của ba người thợ mỏ năm xưa."
                )
            ),
            Episode(
                id = "ep_dd_5",
                storyId = "story_deo_da",
                number = 5,
                title = "Tập 5: Chiếc cặp lồng nhôm dưới chân cột mốc",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Mùng bốn Tết, nắng xuân hửng ấm trên sườn núi Đá Trắng. Anh Hùng mua lễ bánh chưng xanh và hoa cúc vàng quay lại chòi bác Tư để cùng dọn dẹp bụi lau quanh ngôi miếu cổ.",
                    "[slow] Khi cắt bớt bụi cỏ lau rậm rạp ngay phía sau chân cột mốc bốn mươi tám, lưỡi dao của anh Hùng bỗng chạm vào một vật kim loại cứng vùi nửa phần dưới lớp đất mùn. [pause=0.5] Đó là một chiếc cặp lồng nhôm bộ đội đã móp méo, trên nắp khắc mờ ba cái tên viết tắt và một địa chỉ xóm nhỏ ở vùng đồng bằng Phú Thọ.",
                    "[serious] Bác Tư cầm chiếc cặp lồng mà tay run bần bật. Năm xưa đội cứu hộ tìm mãi không thấy tư trang của ba người thợ mỏ trẻ tuổi đi làm xa quê, hóa ra nó nằm lặng lẽ suốt hai mươi năm ngay phía sau nền miếu đá.",
                    "[eerie] Ngay lúc hai người lau sạch lớp đất bám trên nắp nhôm, tiếng gió qua hẻm núi bỗng thổi vi vút thành âm thanh rõ mồn một... [pause=0.8] [whispering] Mẹ em vẫn còn ở quê... mang về giúp em với bác tài..."
                )
            ),
            Episode(
                id = "ep_dd_6",
                storyId = "story_deo_da",
                number = 6,
                title = "Tập 6: Chuyến xe tìm về quê cũ Phú Thọ",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[calm] Cuối tuần xin nghỉ phiên chạy tuyến, anh Hùng ôm chiếc cặp lồng nhôm cùng ba tập ảnh chụp ngôi miếu Đèo Đá Trắng bắt xe về vùng trung du Phú Thọ.",
                    "[slow] Tìm đến căn nhà cấp bốn nằm nép dưới rặng xoan tím bên bờ sông Lô, anh Hùng gặp bà Quýt, năm nay đã ngoài bảy mươi, là mẹ của anh Minh — người thợ trẻ nhất trong nhóm ba anh em gặp nạn năm xưa. [pause=0.5]",
                    "[serious] Nghe anh Hùng kể chuyện, bà Quýt ôm chặt chiếc cặp lồng nhôm vào ngực mà khóc nấc. Hồi đó nhà nghèo, đường đèo sạt lở liên miên nên gia đình chỉ làm lễ vọng từ xa chứ chưa một lần có điều kiện lên tận cột mốc bốn mươi tám thắp cho con nén nhang.",
                    "[eerie] Đêm ấy nghỉ lại nhà người quen ở thị xã, anh Hùng nằm mơ thấy ba người thợ mỏ mặc quần áo bảo hộ sạch sẽ đứng cười hiền hậu bên bến xe... [pause=0.8] [whispering] Đường lên đèo xa lắm... hẹn ngày tạnh ráo đưa các cụ lên thăm anh em cháu một lần..."
                )
            ),
            Episode(
                id = "ep_dd_7",
                storyId = "story_deo_da",
                number = 7,
                title = "Tập 7: Đêm sương mù trước ngày khởi hành",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[slow] Một tháng sau, anh Hùng gom góp cùng hội anh em lái xe tuyến Tây Bắc thuê một chiếc xe mười sáu chỗ êm ái để đưa thân nhân của cả ba người thợ mỏ lên Đèo Đá Trắng làm lễ cầu siêu.",
                    "[serious] Tối trước ngày khởi hành, đài báo không khí lạnh tràn về gây mưa phùn dày đặc trên toàn tuyến đèo. Anh Hùng trằn trọc cả đêm trong phòng trực bến xe vì lo các cụ già say xe và đường đèo trơn trượt nguy hiểm. [pause=0.5]",
                    "[eerie] Gần hai giờ sáng, ngoài sân bến xe lất phất mưa bụi, kính cửa phòng trực bỗng có ba tiếng gõ rất khẽ... cốc... cốc... cốc. [pause=0.8] Khi anh Hùng kéo rèm nhìn ra, sân bến vắng ngắt chẳng có ai, chỉ thấy vệt sương mờ trên kính xe đọng lại dòng hơi lạnh... [whispering] Sáng mai trời sẽ hửng nắng... cứ yên tâm chạy đi bác tài...",
                    "[calm] Lạ thay, đúng sáu giờ sáng hôm sau mưa tạnh hẳn, tầng mây xám dạt sang hai bên để lộ dải nắng nhẹ trải dài suốt cung đường lên dốc."
                )
            ),
            Episode(
                id = "ep_dd_8",
                storyId = "story_deo_da",
                number = 8,
                title = "Tập 8: Bát hương mới bên cột mốc 48",
                durationSeconds = 235,
                paragraphs = listOf(
                    "[calm] Mười giờ sáng, chiếc xe dừng êm ru bên khoảng đất rộng cạnh cột mốc bốn mươi tám. Anh em lái xe đã cùng bác Tư coi đường xây lại bệ đá chắc chắn và lợp mái ngói đỏ mới cho ngôi miếu nhỏ.",
                    "[slow] Khi ba gia đình cùng quỳ trước ngôi miếu, thắp những nén hương trầm ấm áp và đặt chiếc cặp lồng nhôm lên án thờ, cả đoạn đèo lộng gió bỗng lặng đi một cách kỳ diệu. [pause=0.5]",
                    "[eerie] Khói nhang tỏa ra thơm ngát cả một khoảng sườn núi đá vôi, quyện quanh ba bức di ảnh mới đặt ngay ngắn. Giữa tiếng khấn thầm thì hòa tiếng gió thông reo... ai nấy đều cảm thấy một luồng khí ấm dịu chạy dọc sống lưng... [pause=0.8] [whispering] Gặp đủ người thân rồi... cảm ơn anh em lái xe nhiều lắm...",
                    "[calm] Một chú chim sơn ca nhỏ từ đâu sà xuống đậu trên nóc miếu đá, hót lên ba tiếng trong trẻo trước khi vút bay lên bầu trời xanh ngắt."
                )
            ),
            Episode(
                id = "ep_dd_9",
                storyId = "story_deo_da",
                number = 9,
                title = "Tập 9: Đèn đường sáng suốt khúc cua tay áo",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Từ sau lễ cầu siêu mùa xuân năm ấy, cả hội lái xe đường dài đều coi miếu Đèo Đá Trắng là điểm dừng chân linh thiêng không thể thiếu mỗi chuyến đi về.",
                    "[slow] Nhờ sự đóng góp của các nhà xe và chính quyền địa phương, dọc đoạn cua tay áo quanh cột mốc bốn mươi tám được lắp thêm hai cột đèn năng lượng mặt trời và gương cầu lồi cỡ lớn để tránh sương mù. [pause=0.5]",
                    "[eerie] Đêm cuối thu năm sau, anh Hùng vẫn chạy chuyến muộn qua đèo giữa cơn mưa rào bất chợt. Khi nhìn qua gương chiếu hậu, anh chẳng còn thấy bóng người ướt sũng ngồi hàng ghế cuối nữa... mà chỉ thấy ánh đèn trước miếu đá hắt sáng dịu dàng qua màn mưa... [pause=0.8] [whispering] Vững tay lái nhé người anh em... đường phía trước quang đãng rồi...",
                    "[calm] Anh Hùng khẽ mỉm cười gật đầu, bấm nhẹ một hồi còi dài chào ngôi miếu nhỏ rồi cho xe bon bon đổ dốc."
                )
            ),
            Episode(
                id = "ep_dd_10",
                storyId = "story_deo_da",
                number = 10,
                title = "Tập 10: Chuyến xe bình an qua Đèo Đá Trắng",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Nhiều năm trôi qua, anh Hùng nay đã trở thành tài xế kỳ cựu nhất bến xe tỉnh, luôn truyền dạy cho lớp lái mới từng quy tắc an toàn và lòng tôn kính mỗi khi chạy xe qua cung đèo Tây Bắc.",
                    "[slow] Những câu chuyện về ba vị khách mặc áo mưa ở cột mốc bốn mươi tám vẫn được anh kể chậm rãi trong những đêm trực bến mưa rơi, không phải để dọa nạt ai mà để nhắc nhau lái xe cẩn trọng và sống có trước có sau. [pause=0.5]",
                    "[eerie] Gió đêm trên Đèo Đá Trắng vẫn thổi rì rào qua những vách đá trắng xóa sương mù... [pause=0.8] [whispering] Qua đèo nhớ giảm ga... giữ lòng bình an trên vạn dặm đường xa...",
                    "[calm] Chuyến xe khách cuối cùng lại tiếp tục lăn bánh vào màn đêm êm ả, mang theo niềm tin ấm áp rằng giữa chốn núi non hiểm trở luôn có những ân tình thầm lặng dõi theo bình an cho mỗi người lữ khách."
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
        synopsis = "Trong đợt kiểm kê hồ sơ trước khi giải tỏa dãy nhà cổ của bệnh viện tỉnh, Lan nhặt được cuốn nhật ký bìa da nằm kẹt sau tủ sắt phòng trực. Mười đêm lần theo từng trang giấy ố vàng năm 1998 mở ra hàng loạt lời nhắn nhủ dang dở ở khu điều trị số ba.",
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
                    "[calm] Đêm ấy về nhà, Lan ngồi dưới ngọn đèn bàn ấm áp, lật giở từng trang giấy ố vàng còn lại. Người viết cuốn nhật ký là một bác sĩ trẻ trực đúng đêm giao thừa năm một chín chín tám tại phòng số bảy.",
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
                    "[calm] Cuối tuần ấy, Lan xin nghỉ phép một ngày, bắt xe buýt vượt qua đê sông Đuống tìm về ngôi làng cổ ghi trên tấm phiếu khám bệnh năm một chín chín tám.",
                    "[slow] Nhờ các cụ cao niên trong xóm chỉ đường, Lan tìm đến nếp nhà ngói năm gian rêu phong nằm nép dưới tán nhãn già. Người cháu đích tôn của cụ ông năm xưa sững sờ khi nhìn thấy nét bút và chữ ký quen thuộc trong cuốn nhật ký bìa da nâu. [pause=0.5]",
                    "[serious] Cả gia đình cùng nhau ra góc vườn sau nhà, đào xuống dưới gốc nhãn cổ thụ và quả nhiên chạm trúng một chiếc rương gỗ lim bọc đồng vẫn còn nguyên vẹn. Bên trong là tấm huân chương cũ cùng xấp thư thời chiến mà cụ ông cất giữ suốt nửa đời người.",
                    "[eerie] Khi nén nhang thơm vừa được thắp lên bàn thờ gia tiên trong gian nhà ngói, ngọn lửa nến trên bát hương khẽ lay động ba nhịp dịu dàng dù cửa bức bàn đang đóng kín. [pause=0.8] [whispering] Tâm nguyện đầu tiên xong rồi... nhưng trong cuốn sổ vẫn còn một trang kẹp..."
                )
            ),
            Episode(
                id = "ep_bv_4",
                storyId = "story_benh_vien",
                number = 4,
                title = "Tập 4: Bìa da hai lớp ở trang cuối",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[slow] Tối hôm trở về phòng trọ, Lan nhớ lại lời thì thầm kỳ lạ bên bàn thờ nên cầm cuốn nhật ký ra kiểm tra lại thật kỹ dưới ánh đèn sáng.",
                    "[serious] Khi miết tay dọc theo lớp bìa da nâu mặt sau, Lan phát hiện phần gáy sổ dày cộm khác thường. Khéo léo tách nhẹ đường chỉ khâu đã mục, cô rút ra được một phong thư gấp tư chưa từng bóc tem cùng tấm thẻ nhân viên của bác sĩ Minh Khoa. [pause=0.5]",
                    "[eerie] Ngay khoảnh khắc phong thư trượt khỏi gáy sổ, bóng đèn bàn khẽ chớp tắt một nhịp, mùi cồn sát trùng nhè nhẹ thoảng qua giữa căn phòng đóng kín cửa. [pause=0.8] [whispering] Nhờ cô tìm giúp cô điều dưỡng trực cùng ca đêm năm ấy... tôi vẫn nợ cô ấy một lời xin lỗi...",
                    "[calm] Lan run run mở lá thư gấp tư. Đó là bức thư bác sĩ Minh Khoa viết gửi cho điều dưỡng Thảo, người đồng nghiệp đã thức trắng cùng anh cứu bệnh nhân suốt những tháng ngày khó khăn nhất."
                )
            ),
            Episode(
                id = "ep_bv_5",
                storyId = "story_benh_vien",
                number = 5,
                title = "Tập 5: Ký ức phòng thuốc tầng hầm",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Sáng hôm sau, Lan đem tấm thẻ nhân viên năm một chín chín tám lên phòng lưu trữ hồ sơ nhân sự của bệnh viện tỉnh để hỏi thăm tin tức của bác sĩ Minh Khoa và điều dưỡng Thảo.",
                    "[slow] Cô nhân viên lưu trữ tra cứu cả buổi trong những thùng hồ sơ giấy đã ngả màu thời gian. Kết quả khiến Lan lặng người: bác sĩ Minh Khoa đã mất trong một tai nạn giao thông trên đường đi trực vùng dịch năm hai nghìn không trăm linh một, còn cô Thảo sau biến cố ấy đã xin nghỉ việc về mở tiệm thuốc nhỏ ở huyện ngoại thành. [pause=0.5]",
                    "[serious] Cuối buổi chiều, khi quay lại khu điều trị số ba để khóa cửa tủ sắt lần cuối, Lan thấy cánh cửa dẫn xuống cầu thang tầng hầm vốn khóa xích từ lâu nay lại khép hờ một khe tối.",
                    "[eerie] Đứng đầu bậc thang đá ẩm mốc, cô nghe rõ tiếng lạch cạch của ngăn kéo tủ thuốc dưới tầng hầm, hòa cùng tiếng bước chân đi guốc nhẹ nhàng... [pause=0.8] [whispering] Tủ số bốn... cuốn sổ giao ca còn ở đó..."
                )
            ),
            Episode(
                id = "ep_bv_6",
                storyId = "story_benh_vien",
                number = 6,
                title = "Tập 6: Ngăn tủ số 4 dưới dãy nhà ẩm",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[serious] Lấy hết can đảm, Lan rủ anh bảo vệ trực ca chiều cầm đèn pin cùng bước xuống mười hai bậc cầu thang dẫn vào kho vật tư tầng hầm cũ. [pause=0.5]",
                    "[slow] Không gian bên dưới lạnh ngắt và nồng mùi giấy mục. Dọc tường xếp ngay ngắn những dãy tủ sắt xám xịt đã rỉ sét phần chân đế. Anh bảo vệ rọi đèn vào tủ số bốn: ổ khóa nhỏ đã mục gãy tự bao giờ.",
                    "[eerie] Khi Lan kéo ngăn kéo trên cùng ra, nằm gọn trên lớp giấy báo cũ là một chiếc kẹp tóc ngọc trai bọc trong chiếc khăn tay trắng thêu hai chữ M và T. [pause=0.8] Đúng lúc ấy, ngọn đèn pin trên tay anh bảo vệ chớp sáng mạnh rồi tắt phụt vài giây, trong bóng tối có tiếng thở khẽ thật ấm áp... [whispering] Đưa đủ cả thư lẫn chiếc kẹp tóc này cho Thảo nhé...",
                    "[calm] Vừa lấy vật kỷ niệm ra khỏi ngăn tủ, hơi lạnh trong tầng hầm bỗng dịu hẳn xuống như cánh cửa thông gió vừa được mở toang."
                )
            ),
            Episode(
                id = "ep_bv_7",
                storyId = "story_benh_vien",
                number = 7,
                title = "Tập 7: Tiệm thuốc nhỏ cuối phố huyện",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Chiều thứ bảy, Lan tìm về con phố huyện yên tĩnh nằm sát bên dòng sông nhỏ, dừng xe trước một tiệm thuốc tây sạch sẽ mang tên Hạnh Thảo.",
                    "[slow] Người phụ nữ ngoài năm mươi tuổi mái tóc điểm bạc đang cặm cụi ghi sổ thuốc bên quầy kính. Khi Lan đặt lá thư gấp tư cùng chiếc khăn tay thêu kẹp tóc ngọc trai lên mặt quầy, cô Thảo bỗng đứng chết lặng, hai mắt đỏ hoe không nói thành lời. [pause=0.5]",
                    "[serious] Cô kể rằng suốt hơn hai mươi năm nay, cô vẫn giữ lòng chung thủy sống một mình nuôi con gái ăn học, luôn tự trách bản thân vì đêm trực cuối cùng hai người giận dỗi hiểu lầm nhau mà chưa kịp làm lành trước chuyến công tác định mệnh của bác sĩ Khoa.",
                    "[eerie] Khi cô Thảo mở phong thư đọc những dòng xin lỗi chân thành viết từ năm một chín chín tám, chiếc chuông gió thủy tinh treo trước hiên tiệm thuốc bỗng reo lên một hồi dịu dàng dù trời đang đứng gió... [pause=0.8] [whispering] Đừng tự trách nữa Thảo ơi... tôi vẫn luôn tự hào về em..."
                )
            ),
            Episode(
                id = "ep_bv_8",
                storyId = "story_benh_vien",
                number = 8,
                title = "Tập 8: Đêm trực cuối trước ngày tháo dỡ",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[calm] Hai ngày trước khi đội thi công tiến hành tháo dỡ khu điều trị số ba để xây tòa nhà mới, cô Thảo xin phép bệnh viện cho mình cùng Lan trở lại thăm hành lang B một lần cuối.",
                    "[slow] Tám giờ tối hôm ấy, cả dãy hành lang dài ngập trong ánh đèn vàng ấm của chiếc đèn pin đặt giữa bàn trực tầng hai. Cô Thảo nhẹ nhàng đặt một bó hoa bách hợp trắng bên cửa phòng số bảy và thắp nén hương thơm trong chiếc cốc gốm nhỏ. [pause=0.5]",
                    "[eerie] Đúng chín giờ tối, bóng đèn hành lang vốn hỏng công tắc từ nhiều năm bỗng sáng rực lên một lượt rồi dịu xuống ánh vàng ấm áp. [pause=0.8] Qua ô cửa kính phòng trực, Lan thấy hai bóng áo blouse trắng mờ ảo đứng cạnh nhau bên tủ thuốc cũ, cùng mỉm cười cúi chào rồi tan dần vào không khí... [whispering] Giao ca xong rồi... chúc những người ở lại luôn bình an...",
                    "[calm] Tiếng bánh xe đẩy lọc cọc năm nào hoàn toàn biến mất, chỉ còn tiếng gió đêm thu mát rượi lướt qua khung cửa sổ hành lang B."
                )
            ),
            Episode(
                id = "ep_bv_9",
                storyId = "story_benh_vien",
                number = 9,
                title = "Tập 9: Lời cảm ơn trong viện bảo tàng nhỏ",
                durationSeconds = 215,
                paragraphs = listOf(
                    "[calm] Sau khi khu điều trị số ba được giải tỏa, bệnh viện tỉnh giữ lại một gian phòng nhỏ ở tầng trệt tòa nhà truyền thống để trưng bày những kỷ vật gắn liền với các thế hệ thầy thuốc đi trước.",
                    "[slow] Cô Thảo và Lan đồng ý trao tặng cuốn nhật ký bìa da nâu đã được phục chế cẩn thận vào tủ kính trang trọng nhất, đặt cạnh tấm thẻ nhân viên của bác sĩ Minh Khoa. [pause=0.5]",
                    "[eerie] Buổi sáng khánh thành phòng truyền thống, khi ánh nắng sớm rọi thẳng qua ô cửa kính chiếu lên trang đầu cuốn nhật ký ố vàng, Lan thoáng nghe như có tiếng lật trang thật khẽ bên tai... [pause=0.8] [whispering] Ký ức sẽ còn mãi... cảm ơn cô văn thư tốt bụng...",
                    "[calm] Từ ngày đó, không còn bất cứ điều dưỡng trực đêm nào ở bệnh viện tỉnh gặp phải tiếng chuông gọi lúc hai giờ sáng từ dãy nhà cũ nữa."
                )
            ),
            Episode(
                id = "ep_bv_10",
                storyId = "story_benh_vien",
                number = 10,
                title = "Tập 10: Ánh nắng mới trên khu điều trị số 3",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Một năm sau, trên nền đất khu điều trị số ba cũ mọc lên tòa nhà sản nhi khang trang ngập tràn tiếng cười trẻ thơ và ánh sáng ban mai.",
                    "[slow] Mỗi lần đi qua hành lang mới sạch sẽ thơm mùi hoa cỏ ngoài sân vườn, Lan lại nhớ đến cuốn nhật ký bìa da nâu và hành trình kỳ lạ đã nối liền những ân tình bị bỏ quên suốt hai thập kỷ. [pause=0.5]",
                    "[eerie] Đêm trực muộn, khi đi qua phòng truyền thống yên tĩnh, cô vẫn khẽ gật đầu chào hàng kỷ vật lấp lánh dưới ánh đèn bảo vệ... [pause=0.8] [whispering] Ca trực đêm bình an nhé... người giữ ký ức...",
                    "[calm] Câu chuyện khép lại bằng một thông điệp dịu dàng giữa đời thường: có những linh hồn nấn ná lại trần gian chẳng phải để gieo rắc kinh hoàng, mà chỉ mong một người sống đủ bao dung lắng nghe nốt trang viết còn dang dở của họ."
                )
            )
        )
    )
)
