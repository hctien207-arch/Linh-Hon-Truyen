package com.example.data

import com.example.R
import com.example.model.ArtworkStyle
import com.example.model.Episode
import com.example.model.Story
import com.example.model.StoryCategory

internal val folkloreStories: List<Story> = listOf(
    Story(
        id = "story_gieng_co",
        title = "Tiếng Vọng Từ Giếng Cổ Làng Hạ",
        subtitle = "Bí ẩn dưới đáy đá ong trăm năm",
        category = StoryCategory.FOLKLORE,
        narrator = "Charon",
        listenCount = 241500L,
        badgeText = "Full",
        synopsis = "Giếng đá ong bên gốc đa đầu xóm Bến từng bị niêm phong suốt nhiều thập kỷ sau biến cố năm Canh Tý. Khi đội thợ bẩy phiến đá xanh lên để khơi mạch nước ngầm, những tiếng khua gàu giữa canh ba bắt đầu vọng lại từ lòng đất qua suốt mười đêm rằm.",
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
                    "[eerie] Đứng bên thành đá ong ẩm ướt, anh chợt nghe tiếng nước khua nhè nhẹ dưới đáy sâu... như ai đó vừa khẽ khàng buông tay khỏi vành giếng. [pause=0.8] Làn gió lạnh lướt qua tai mang theo giọng nói thật dịu dàng nhưng xa xăm... [whispering] Cành cây đè gãy hàng rào rồi... dưới gốc đa vẫn còn một tấm bia chưa mở...",
                    "[calm] Minh giật mình rọi đèn pin xuống khe rễ đa bị bật gốc sau cơn giông. Dưới lớp đất sét ướt nhẹp, một góc bia đá khắc chữ Nho cổ lấp ló hiện ra như đang chờ người hậu thế đọc tiếp phần còn lại."
                )
            ),
            Episode(
                id = "ep_gc_5",
                storyId = "story_gieng_co",
                number = 5,
                title = "Tập 5: Tấm bia vỡ dưới rễ đa",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[slow] Sáng hôm sau, Minh mời thầy cả ở đình làng ra xem góc bia đá vừa lộ ra dưới đám rễ đa già. Khi lớp bùn đất được cạo sạch, cả hai lặng người nhìn hàng chữ khắc sâu nét mảnh: Giếng Thề năm Canh Tý, khóa mạch giữ lời hẹn của hai nhà Nguyễn Trần.",
                    "[serious] Thầy cả khẽ gõ tẩu thuốc xuống bậc đá, giọng trầm xuống... Hóa ra câu chuyện cô đào hát năm xưa mới chỉ là phần nổi. [pause=0.5] Trước cô nhiều thập kỷ, hai họ lớn trong làng từng lập lời thề dưới giếng để chia nguồn nước tưới tiêu, nhưng một người đã bội ước trong năm đại hạn.",
                    "[eerie] Tối đó Minh mang sổ ghi chép ngồi chép lại mấy chữ Nho ngoài hiên nhà. Nửa đêm đèn điện chập chờn tắt phụt... [pause=0.8] Trên mặt giấy trắng bỗng hằn lên vệt nước ẩm lạnh hình chiếc lá đa, kèm hơi gió thì thầm sát mang tai... [whispering] Khơi nước lên rồi... sao chưa giải lời thề cũ...",
                    "[calm] Minh đặt bút xuống, ngước nhìn ra đầu ngõ nơi bóng đa cổ thụ đen sẫm in lên nền trời không sao. Anh biết câu chuyện giếng cổ vẫn còn những mắt xích chưa thể khép lại."
                )
            ),
            Episode(
                id = "ep_gc_6",
                storyId = "story_gieng_co",
                number = 6,
                title = "Tập 6: Cuốn gia phả ố vàng nhà họ Trần",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Lần theo manh mối trên bia đá, Minh tìm sang xóm Đông gặp cụ Trần Khang, người cao tuổi nhất còn giữ được cuốn gia phả viết tay từ đời kỵ.",
                    "[slow] Cụ Khang run run mở chiếc hòm gỗ mít đặt cạnh bàn thờ, lấy ra tập giấy dó rách mép có dấu triện đỏ đã nhòe mực. [pause=0.5] Một trang chép rõ: Năm Canh Tý hạn lớn, tổ phụ họ Trần vì cứu ruộng nhà mà lén lấp mạch dẫn nước về xóm Bến, khiến con gái nuôi nhà họ Nguyễn gieo mình xuống giếng cầu mưa.",
                    "[serious] Nỗi day dứt ấy theo dòng họ suốt nhiều đời, người nào đến tuổi bốn mươi chín cũng thường mơ thấy tiếng gàu múc nước vang lên giữa đêm thanh vắng.",
                    "[eerie] Ngay khi cụ Khang đọc dứt dòng chữ cuối, ngọn đèn thờ trong gian giữa bỗng reo lên lách tách rồi tắt ngấm không một cơn gió. [pause=0.8] Ngoài sân gạch có tiếng bước chân nhẹ như lướt trên sương... [whispering] Con cháu họ Trần nhớ rồi sao... sắp đến ngày nước dâng đầy giếng cũ..."
                )
            ),
            Episode(
                id = "ep_gc_7",
                storyId = "story_gieng_co",
                number = 7,
                title = "Tập 7: Đêm nước giếng tự dâng tràn thành",
                durationSeconds = 235,
                paragraphs = listOf(
                    "[serious] Ba ngày sau cuộc gặp gỡ, trời làng Hạ không một giọt mưa vậy mà mực nước trong giếng đá ong cứ thế dâng lên từng gang tay mỗi đêm. [pause=0.5] Trẻ con đi qua ngõ nghe tiếng nước óc ách sát tận miệng rào tre.",
                    "[slow] Minh cùng vài thanh niên trong xóm trực bên gốc đa lúc hai giờ sáng. Ánh đèn pin soi xuống mặt nước phẳng lì... bỗng thấy dưới đáy giếng không chỉ phản chiếu bầu trời đêm, mà còn có ánh lửa lập lòe như đèn hoa đăng trôi ngược từ lòng đất.",
                    "[eerie] Tiếng hát chèo năm cũ lại ngân lên, lần này không buồn bã ai oán nữa mà vang vọng đều đều như lời thúc giục khẩn thiết. [pause=0.8] Nước bỗng trào qua khe đá ong, chảy thành một vệt mảnh lướt thẳng hướng về phía đình làng... [whispering] Mở cống đá cũ ra... mạch nước ngầm đang tắc nghẽn...",
                    "[calm] Minh sững người hiểu ra ngay. Trận lở đất từ đầu tháng đã làm sập vòm cống dẫn thủy nằm ngay dưới nền miếu cũ, khiến mạch nước giếng cổ không có lối thoát."
                )
            ),
            Episode(
                id = "ep_gc_8",
                storyId = "story_gieng_co",
                number = 8,
                title = "Tập 8: Đường hầm đá ong dưới nền miếu",
                durationSeconds = 240,
                paragraphs = listOf(
                    "[calm] Sáng hôm sau, cả hai họ Nguyễn và Trần cùng dân xóm Bến đồng lòng mời thầy cả làm lễ động thổ để nạo vét lại đoạn cống đá ong cổ thông từ giếng ra sông.",
                    "[slow] Khi lớp gạch cổ được dỡ lên, một lối vòm hẹp tối om hiện ra, bên trong nồng nặc mùi bùn sông trộn hương thảo mộc. [pause=0.5] Minh cùng hai người thợ khỏe mạnh cầm đèn bão men xuống kiểm tra khối đá chắn ngang dòng chảy.",
                    "[eerie] Dưới ánh sáng vàng yếu ớt, trên phiến đá chắn ngang có khắc một dấu bàn tay nhỏ và chiếc vòng đồng xanh rỉ kẹt trong khe đá. [pause=0.8] Gió từ đầu hầm thổi ngược ra mang theo tiếng khóc nhỏ rồi im bặt... [whispering] Lạnh quá... kéo tảng đá này ra đi...",
                    "[serious] Mọi người cùng hợp sức dùng dây thừng và đòn bẩy nhấc bổng khối đá sạt. Ngay lập tức, dòng nước trong vắt từ lòng giếng òa chảy xuôi ra sông cái, mang đi hết lớp bùn đen tích tụ cả trăm năm."
                )
            ),
            Episode(
                id = "ep_gc_9",
                storyId = "story_gieng_co",
                number = 9,
                title = "Tập 9: Hội giải kết hai dòng họ",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[calm] Đêm rằm tháng Tám năm ấy, trăng tròn vành vạnh rọi sáng khắp sân đình làng Hạ. Dưới tán đa đầu xóm, cụ Trần Khang và đại diện nhà họ Nguyễn cùng đặt mâm lễ chung gồm xôi gấc, chè sen và chiếc vòng đồng vừa tìm thấy.",
                    "[slow] Không ai còn nhắc chuyện oán thù năm Canh Tý. Hai bậc trưởng lão cùng nắm tay nhau khấn vái trước bát hương đá bên thành giếng, xin xóa bỏ lời nguyền chia cắt mạch nước xưa. [pause=0.5]",
                    "[eerie] Khi ba hồi trống đình vừa dứt, mặt giếng đá ong gợn lên ánh bạc lấp lánh dưới trăng. [pause=0.8] Một cơn gió thu mát rượi thổi qua làm tàn nhang bay lên cao tít... [whispering] Mạch nước thông rồi... hai nhà thuận hòa rồi...",
                    "[calm] Đêm ấy lần đầu tiên sau nhiều năm, chẳng còn tiếng gàu gỗ lạch cạch lúc canh ba, chỉ có tiếng dế kêu rả rích yên bình bên bờ giếng trong veo."
                )
            ),
            Episode(
                id = "ep_gc_10",
                storyId = "story_gieng_co",
                number = 10,
                title = "Tập 10: Mạch nước trong ngày hội làng",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Xuân năm sau, giếng cổ làng Hạ được tu bổ lại bằng vòng đá xanh sạch đẹp, nước giếng quanh năm trong mát ngọt lành không bao giờ cạn dù gặp mùa nắng hạn.",
                    "[slow] Dân làng dựng lại tấm bia đá mới cạnh gốc đa, ghi rõ câu chuyện hòa giải để con cháu muôn đời sau biết giữ chữ tín và lòng biết ơn với nguồn nước quê hương. [pause=0.5]",
                    "[eerie] Thỉnh thoảng vào những đêm trăng sáng nhất của năm, người đi muộn qua đầu ngõ vẫn nghe thoang thoảng đâu đây một câu hát chèo êm dịu như lời ru gió thoảng... [pause=0.8] [whispering] Nước giếng trong rồi... người làng ngủ yên nhé...",
                    "[calm] Minh đứng bên thành giếng nhìn bóng trăng tròn soi xuống mặt nước phẳng lặng. Câu chuyện tiếng vọng từ giếng cổ khép lại trọn vẹn, nhắc chúng ta rằng quá khứ dù u tối đến đâu cũng chỉ thật sự được xoa dịu khi người sống biết cúi đầu thấu hiểu và hóa giải bằng tấm lòng chân thành."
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
        synopsis = "Trong chuyến đi điền dã sưu tầm cổ tục, Lâm vô tình mở chiếc hộp gỗ sơn đen cất giấu trên gác bếp nhà họ Hà. Kể từ đêm đó, mỗi lần nhắm mắt ngủ, cậu lại bước vào hành trình mười đêm giải mã lời thề bốn đời giữa hai bản vùng cao.",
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
                    "[eerie] Ai tự ý tháo mở khi chưa đủ trăm năm sẽ đánh động phần hương linh chứng giám bên khe suối. [pause=0.8] Đêm thứ hai ở nhà thầy mo, tiếng trống đồng lại vang vọng từ ngoài sương dày... gần đến mức Lâm cảm nhận rõ mặt sàn gỗ rung nhẹ dưới lưng. [whispering] Chưa tìm đủ nửa hộp còn lại... tiếng chiêng chưa dừng...",
                    "[calm] Thầy mo lặng lẽ gõ ba tiếng chuông đồng nhỏ giữ vía cho Lâm, rồi bảo rằng chiếc hộp này vốn có một bản song sinh cất ở bản bên kia dãy núi đá."
                )
            ),
            Episode(
                id = "ep_bn_3",
                storyId = "story_bua_ngai",
                number = 3,
                title = "Tập 3: Nghi lễ xin đường đêm ba mươi",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[serious] Đêm ba mươi cuối tháng không một ánh trăng, thầy mo dẫn Lâm lặng lẽ men theo lối mòn lên gò đất cao trước giờ Tý để làm lễ xin phép qua núi tìm bản cổ họ Lò. [pause=0.5]",
                    "[slow] Thầy mo đọc bài khấn bằng tiếng cổ trầm đều, âm điệu vang vọng giữa núi rừng yên tĩnh như tiếng nước chảy dưới khe đá sâu. Lâm quỳ bên cạnh, giữ hơi thở chậm rãi theo nhịp mõ gỗ.",
                    "[eerie] Khi ngọn hương vừa bén lửa, gió rừng bỗng thổi tạt tàn lửa bay lả tả quanh vòng tròn tro bếp. Trong tiếng lá tre xào xạc... dường như có nhiều giọng nói trầm thấp đồng thanh cất lên quanh tán cây. [pause=0.8] [whispering] Đứng dậy đi về phía mặt trời lặn... đừng ngoái lại sau lưng...",
                    "[calm] Ánh lửa hương dịu lại, vòng đỏ trên cổ tay Lâm bớt nóng rát hơn chút ít, nhưng vẫn còn in hằn như sợi chỉ buộc người vào cuộc hẹn trăm năm."
                )
            ),
            Episode(
                id = "ep_bn_4",
                storyId = "story_bua_ngai",
                number = 4,
                title = "Tập 4: Con đường mòn xuyên rừng trúc",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Rạng sáng hôm sau, Lâm mang theo bọc lá ngải khô và chiếc hộp sơn then theo lời dặn của thầy mo, băng qua cánh rừng trúc mù sương sang thung lũng bên kia.",
                    "[slow] Rừng trúc về trưa vẫn tối sầm vì tán lá đan dày che kín mặt trời. Mỗi bước chân giẫm lên lớp lá khô đều phát ra tiếng sột soạt lẻ loi đến rợn người. [pause=0.5] Thỉnh thoảng phía trước mặt, sương trắng lại cuộn thành hình dáng lờ mờ như có người đang đi dẫn đường cách mấy chục bước.",
                    "[eerie] Khi Lâm dừng lại uống ngụm nước suối bên phiến đá phẳng, một giọng nói già nua bỗng cất lên ngay từ phía sau thân trúc lớn... [pause=0.8] [whispering] Người mang hộp của họ Hà đi đâu mà lạc vào rừng cấm thế này...",
                    "[serious] Lâm giật mình quay ngoắt lại. Đứng trước mặt cậu là một bà cụ gùi củi mặc áo chàm bạc màu, ánh mắt sắc lạnh nhìn thẳng vào cổ tay trái cậu đang giấu dưới ống tay áo."
                )
            ),
            Episode(
                id = "ep_bn_5",
                storyId = "story_bua_ngai",
                number = 5,
                title = "Tập 5: Bản cổ họ Lò dưới chân thác",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[slow] Nghe Lâm kể đầu đuôi câu chuyện và đưa tờ giấy dó nét chu sa ra, bà cụ gùi củi bỗng sụp xuống nền lá khô, đôi mắt ầng ậc nước. Bà chính là người em út cuối cùng của trưởng họ Lò bên bản dưới chân thác.",
                    "[serious] Bà dẫn Lâm đi xuyên qua cây cầu treo nhỏ bắc ngang suối bạc để vào nếp nhà trình tường cổ nằm sát vách đá. [pause=0.5] Trong gian giữa tối mờ mùi khói thuốc lào, trên bàn thờ tổ tiên đặt một chiếc hộp gỗ sơn đen giống hệt chiếc Lâm đang ôm trên tay.",
                    "[eerie] Vừa đặt hai chiếc hộp cạnh nhau trên chiếc chiếu cói, cả căn nhà trình tường bỗng rung lên nhẹ như có tiếng chiêng đồng gõ ngay dưới lòng đất. [pause=0.8] Bảy vòng chỉ đỏ trên chiếc hộp của họ Lò tự động đứt tung từng sợi một... [whispering] Đã hội đủ hai nửa rồi... sao con cháu vẫn chưa quên hận cũ...",
                    "[calm] Bà cụ run run mở nắp hộp thứ hai. Bên trong cũng là nửa tờ giấy dó còn lại, khi ghép khớp với mảnh của họ Hà liền hiện ra nguyên vẹn hình núi sông hai bản thuở sơ khai."
                )
            ),
            Episode(
                id = "ep_bn_6",
                storyId = "story_bua_ngai",
                number = 6,
                title = "Tập 6: Bí mật lời thề bốn đời",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Đêm ấy bên bếp lửa củi thông cháy tí tách, bà cụ họ Lò kể cho Lâm nghe sự thật bị chôn vùi suốt bốn thế hệ.",
                    "[slow] Ngày xưa hai dòng họ Hà và Lò từng giao tranh giành khu rừng quế đầu nguồn. Sau một trận lở núi lớn cướp đi nhiều mạng người, hai vị trưởng tộc quyết định cắt máu ăn thề kết làm anh em, chia đôi bản đồ rừng quế vào hai chiếc hộp gỗ hẹn tròn một trăm năm sau con cháu mới được mở ra hợp nhất làm một. [pause=0.5]",
                    "[serious] Thế nhưng đời con cháu về sau sợ mở hộp sẽ gợi lại máu đổ năm xưa nên giấu biến lên gác bếp, dặn nhau tuyệt đối không nhắc lại chuyện cũ nữa. Lời thề trăm năm vì thế bị bỏ lửng, khiến hương linh tổ tiên hai họ không yên lòng.",
                    "[eerie] Ngoài cửa sổ gỗ, mưa rừng bắt đầu trút xuống ào ạt hòa cùng tiếng sấm rền vang dội vách đá. [pause=0.8] Trên cổ tay Lâm, vòng đỏ bỗng chia làm hai nửa quấn lấy nhau như sợi tơ hồng lạnh buốt... [whispering] Bảy ngày nữa là đúng tròn trăm năm... đưa hai nhà về gò đất cũ..."
                )
            ),
            Episode(
                id = "ep_bn_7",
                storyId = "story_bua_ngai",
                number = 7,
                title = "Tập 7: Đêm bão trên sống núi",
                durationSeconds = 235,
                paragraphs = listOf(
                    "[serious] Đường quay về bản họ Hà hôm sau bị cơn bão đầu mùa cắt ngang. Sương mù hòa mưa xối xả khiến con đường mòn dọc sống núi trơn trượt như bôi mỡ. [pause=0.5] Lâm phải bọc hai chiếc hộp gỗ thật kỹ trong áo mưa, lần từng bước một theo ánh đèn pin yếu ớt cùng hai thanh niên bản họ Lò.",
                    "[slow] Gần nửa đêm, khi cả nhóm tạm trú trong một hang đá nhỏ bên sườn dốc, tiếng gió rít qua cửa hang nghe hệt như tiếng tù và gọi bầy từ ngàn xưa vọng lại.",
                    "[eerie] Bỗng ngọn đèn bão giữa hang phụt tắt, chỉ còn đốm lửa than hồng hắt lên vách đá những cái bóng dài ngoằng run rẩy. [pause=0.8] Một tiếng thở dài nặng nề vang sát vách đá ẩm ướt... [whispering] Đường trơn lắm... giữ lấy hộp gỗ, đừng để rơi xuống vực...",
                    "[calm] Lạ thay, ngay khi giọng thì thầm dứt lời, cơn gió giật ngoài cửa hang bỗng lặng đi thấy rõ, để lại bầu trời quang mây đủ cho ánh sao le lói soi đường tới rạng đông."
                )
            ),
            Episode(
                id = "ep_bn_8",
                storyId = "story_bua_ngai",
                number = 8,
                title = "Tập 8: Cuộc hội ngộ của hai bậc trưởng tộc",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Ba ngày trước lễ hợp thề, thầy mo già và trưởng họ Hà bước ra tận đầu bản đón đoàn người họ Lò sang thăm sau gần một thế kỷ xa cách.",
                    "[slow] Trong gian nhà sàn rộng nhất bản, hai vị cao niên tóc bạc phơ chậm rãi trải hai nửa tờ giấy dó lên chiếc bàn gỗ lim. [pause=0.5] Hai vết rách cũ khớp vào nhau liền lạc đến từng nét bút chu sa, vẽ thành một con suối chung nối liền hai sườn núi.",
                    "[serious] Cả hai dòng họ đứng lặng hồi lâu, không ai nói nên lời. Những hiểu lầm, kiêng kỵ truyền đời bỗng tan biến trước tấm bản đồ chung mà tổ tiên để lại từ một trăm năm trước.",
                    "[eerie] Đêm đó Lâm ngủ một giấc thật sâu giữa tiếng suối chảy êm đềm. Trong mơ cậu vẫn nghe tiếng chiêng đồng vang lên, nhưng lần này âm thanh rộn ràng ấm áp như ngày hội mùa gặt... [pause=0.8] [whispering] Hai nhà gặp nhau rồi... sắp được về nghỉ ngơi rồi..."
                )
            ),
            Episode(
                id = "ep_bn_9",
                storyId = "story_bua_ngai",
                number = 9,
                title = "Tập 9: Đốt giấy dó trả lời thề trăm năm",
                durationSeconds = 235,
                paragraphs = listOf(
                    "[serious] Đúng đêm tròn một trăm năm theo lịch cổ, cả hai bản họ Hà và họ Lò cùng thắp đuốc tiến lên đỉnh gò đất cao nơi đặt tảng đá thề năm xưa. [pause=0.5] Mâm lễ trang trọng chỉ có rượu cần nếp cẩm, gà trống hoa và hai chiếc hộp sơn then buộc chỉ đỏ.",
                    "[slow] Thầy mo đọc lớn lời kết ước năm cũ trước ánh lửa bập bùng, tuyên bố từ nay rừng quế đầu nguồn là của chung con cháu hai bản cùng gìn giữ và sẻ chia.",
                    "[eerie] Khi trưởng họ Hà và trưởng họ Lò cùng châm lửa hóa hai tờ giấy dó nét chu sa vào chậu đồng, ngọn lửa bỗng bùng lên ánh vàng rực mà không hề bốc khói đen. [pause=0.8] Một làn gió núi mát lạnh lướt qua giữa vòng người đang chắp tay... [whispering] Lời thề mãn hạn... chúc con cháu bình an muôn đời...",
                    "[calm] Ngay giây phút tàn tro bay lên hòa vào sương đêm, vòng đỏ trên cổ tay trái của Lâm cũng mờ dần đi rồi biến mất hoàn toàn không một dấu vết."
                )
            ),
            Episode(
                id = "ep_bn_10",
                storyId = "story_bua_ngai",
                number = 10,
                title = "Tập 10: Bảy vòng chỉ đỏ trên gác bếp yên bình",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[calm] Sáng hôm sau khi mây trắng vờn quanh đỉnh núi đá, hai dòng họ cùng nhau trồng một cây quế non ngay cạnh tảng đá thề làm dấu mốc cho thế hệ mai sau.",
                    "[slow] Chiếc hộp sơn then rỗng không được Lâm tự tay buộc lại bảy vòng chỉ đỏ mới tinh, đặt trang trọng trở về thanh xà cao nhất trên gác bếp nhà họ Hà như một kỷ vật bình an chứ không còn là lời nguyền nặng trĩu nữa. [pause=0.5]",
                    "[eerie] Khi bước chân xuống cầu thang gỗ rời bản để quay về xuôi, Lâm thoáng nghe tiếng gió thổi qua ống nứa đầu hồi ngân lên như một điệu khèn tiễn bạn... [pause=0.8] [whispering] Đi đường bình an... nhớ giữ lòng kính trọng với núi rừng...",
                    "[calm] Câu chuyện bùa ngải vùng cao khép lại trong nắng ấm ban mai, nhắc nhở mỗi người lữ khách phương xa rằng mọi cổ tục nơi biên viễn đều ẩn chứa một ân tình sâu nặng của người xưa cần được lắng nghe bằng sự tôn kính."
                )
            )
        )
    ),
    Story(
        id = "story_ben_do_gao",
        title = "Bến Đò Cây Gạo & Chiếc Đèn Lụa Đỏ",
        subtitle = "Truyền thuyết bến sông vắng vùng châu thổ",
        category = StoryCategory.FOLKLORE,
        narrator = "Charon",
        listenCount = 112400L,
        badgeText = "Full",
        synopsis = "Dưới gốc cây gạo trăm tuổi bên khúc sông vắng vùng châu thổ Bắc Bộ, cứ vào mỗi đêm cuối tháng sương dày lại lập lòe một chiếc đèn lụa đỏ gọi đò sang ngang. Thầy giáo trẻ Hoàng tìm về dạy học tại ngôi trường làng bên sông và vô tình bước lên chuyến đò gỗ lúc nửa đêm.",
        tags = listOf("Bến đò cổ", "Cây gạo", "Đèn lụa đỏ", "Dân gian"),
        artwork = ArtworkStyle.FERRY_LANTERN,
        coverDrawableRes = null,
        episodes = listOf(
            Episode(
                id = "ep_bdg_1",
                storyId = "story_ben_do_gao",
                number = 1,
                title = "Tập 1: Bóng hoa gạo rụng lúc nửa đêm",
                durationSeconds = 215,
                paragraphs = listOf(
                    "[calm] Người dân ven sông Đáy vẫn truyền tai nhau lời dặn từ thuở xa xưa... Thấy cây gạo nở hoa đỏ rực vào mùa sương muối, sau chín giờ tối chớ bước xuống bến đò cũ đầu làng. [pause=0.5]",
                    "[slow] Tháng Chạp năm ấy trời rét cắt da, thầy giáo trẻ Hoàng mới từ thành phố chuyển về dạy chữ cho lũ trẻ xóm bãi. Tan buổi họp muộn bên kia sông, anh dắt chiếc xe đạp men theo triền đê tối om để kịp về nhà trọ trước nửa đêm.",
                    "[eerie] Khi gần tới gốc gạo cổ thụ có thân cây sần sùi như bàn tay khổng lồ vươn ra mặt nước, Hoàng bỗng thấy một chiếc đèn lồng bọc lụa đỏ treo lơ lửng ngay mũi một con đò nan cũ. [pause=0.8] Trên mũi thuyền, một ông lái đò đội nón mê cất giọng khàn đục... [whispering] Sang sông không thầy giáo... chuyến cuối rồi đấy...",
                    "[serious] Sương phủ đặc quánh khiến Hoàng chẳng nhìn rõ mặt người chèo đò, chỉ thấy dưới ánh đèn đỏ nhợt nhạt, mặt sông không hề gợn lấy một làn sóng dù mái chèo đang khua xuống nước."
                )
            ),
            Episode(
                id = "ep_bdg_2",
                storyId = "story_ben_do_gao",
                number = 2,
                title = "Tập 2: Chuyến đò không tiếng mái chèo",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[slow] Vì quá mệt lại muốn về kịp trước gió bấc tràn xuống, Hoàng gật đầu dắt xe đạp bước lên ván thuyền. Lạ thay, con đò gỗ không hề chao nghiêng dù chỉ một chút khi nhận thêm sức nặng của hai người và chiếc xe sắt. [pause=0.5]",
                    "[serious] Ngồi thu mình ở khoang giữa, Hoàng nhận ra hơi lạnh từ ván thuyền ẩm mục bốc lên buốt tận xương sống. Mái chèo tre khua vào mặt nước đen thẫm mà hoàn toàn không phát ra tiếng tõm nước nào, chỉ có tiếng rì rầm như tiếng người nói chuyện ở rất xa.",
                    "[eerie] Chiếc đèn lụa đỏ treo trước mũi đò bất chợt đung đưa mạnh dù mặt sông lặng như tờ. [pause=0.8] Ánh đỏ quét ngang qua đôi bàn tay xương xẩu của người chèo đò... Hoàng chết lặng khi thấy cả năm ngón tay ông ta ướt nhẹp bùn sông trắng bệch... [whispering] Trời lạnh lắm... sao thầy không ở lại bên kia sông...",
                    "[calm] Khi mũi đò chạm vào bãi cát bên kia, Hoàng vội vã dắt xe nhảy vọt lên bờ, ngoái lại định trả tiền đò thì cả chiếc thuyền lẫn ánh đèn đỏ đã hòa tan vào màn sương xám mất dạng."
                )
            ),
            Episode(
                id = "ep_bdg_3",
                storyId = "story_ben_do_gao",
                number = 3,
                title = "Tập 3: Lời kể của bà hàng nước đầu đê",
                durationSeconds = 215,
                paragraphs = listOf(
                    "[calm] Sáng hôm sau khi sương vừa tan, Hoàng ghé vào quán nước chè xanh của bà Mão ngay chân dốc đê để hỏi thăm về ông lão lái đò đêm qua.",
                    "[slow] Vừa nghe nhắc đến chiếc đèn lụa đỏ và gốc gạo đầu bến, chiếc ấm tích trên tay bà Mão run lên lách tách. [pause=0.5] Bà vội kéo Hoàng ngồi xuống chiếc chõng tre góc quán, hạ giọng thật khẽ như sợ gió sông nghe thấy.",
                    "[serious] Bến đò gốc gạo ấy đã bỏ hoang hơn ba mươi năm rồi, từ sau cái đêm bão lớn làm lật chiếc đò chở khách cuối năm Ất Sửu. Ông lái đò năm xưa là cụ Cửu, cả đời tận tụy đưa người qua sông không quản mưa gió, nhưng đêm ấy vì cứu một đứa trẻ rơi xuống xoáy nước mà cụ chìm theo dòng lũ.",
                    "[eerie] Từ đó trở đi, cứ mùa gió bấc lại có người nhìn thấy ánh đèn lụa đỏ nơi gốc gạo... [pause=0.8] [whispering] Cụ không hại ai đâu thầy giáo ạ... cụ chỉ sợ còn người đứng đợi đò bên bến vắng..."
                )
            ),
            Episode(
                id = "ep_bdg_4",
                storyId = "story_ben_do_gao",
                number = 4,
                title = "Tập 4: Ngôi miếu nhỏ trong hốc cây gạo",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[slow] Chiều muộn hôm ấy, Hoàng men theo bờ bãi quay lại gốc cây gạo cổ thụ để thắp nén nhang cảm tạ người đã đưa mình qua sông đêm qua. Dưới ánh hoàng hôn tím sẫm, cây gạo rụng vài cánh hoa đỏ thẫm rơi lặng lẽ lên mặt cát ẩm.",
                    "[calm] Nấp sâu trong hốc rễ khổng lồ quay mặt ra sông là một khám thờ nhỏ bằng gạch vồ đã sứt mẻ, bên trong chỉ có bát hương đất nung nứt đôi và mảnh vải lụa đỏ bạc màu treo lủng lẳng. [pause=0.5]",
                    "[eerie] Khi Hoàng vừa châm xong ba nén hương cắm vào bát hương lạnh, một làn gió từ giữa dòng sông thổi tạt vào làm ngọn lửa bùng cao một nhịp rồi tỏa khói thơm dịu. [pause=0.8] Từ phía sau thân cây mục vang lên tiếng gỗ gõ lộc cộc như tiếng mái chèo chạm mạn thuyền... [whispering] Thầy giáo giữ giúp tôi chiếc hộp dưới nền gạch...",
                    "[serious] Hoàng cúi xuống nhìn kỹ chân khám thờ. Viên gạch lát nền ở góc trái hơi kênh lên, để lộ mép một chiếc hộp thiếc rỉ sét bị rễ cây gạo non ôm chặt."
                )
            ),
            Episode(
                id = "ep_bdg_5",
                storyId = "story_ben_do_gao",
                number = 5,
                title = "Tập 5: Kỷ vật trong hộp thiếc rỉ sét",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Khẽ khàng nhấc viên gạch vồ ra, Hoàng mang chiếc hộp thiếc về phòng trọ mở dưới ánh đèn bàn ấm áp. Bên trong lớp giấy dầu bọc kỹ là một chiếc đồng hồ quả quýt đã ngừng chạy và lá thư viết bằng bút máy mực tím nhòe nước.",
                    "[slow] Lá thư đề tên người nhận là bà Lành, vợ cụ Cửu năm xưa, kèm địa chỉ xóm Chùa cách bến đò bảy cây số đường đê. Cụ viết lá thư này ngay chiều hôm định mệnh trước khi chạy chuyến đò cuối năm để dặn vợ chuẩn bị sửa lại mái nhà tranh. [pause=0.5]",
                    "[serious] Nhưng cơn lũ đêm ấy đã cuốn trôi mọi dự định, để lại lá thư kẹt suốt ba mươi năm dưới rễ cây gạo bến vắng.",
                    "[eerie] Nửa đêm hôm đó, gió bấc thổi ù ù ngoài cửa sổ phòng trọ. Hoàng thoáng thấy trên mặt kính chiếc đồng hồ quả quýt bỗng đọng hơi nước tạo thành một mũi tên chỉ về hướng thượng nguồn... [pause=0.8] [whispering] Bà ấy còn sống... nhưng mắt đã mờ rồi... đưa giúp tôi trước ngày giỗ..."
                )
            ),
            Episode(
                id = "ep_bdg_6",
                storyId = "story_ben_do_gao",
                number = 6,
                title = "Tập 6: Người đàn bà bên hiên xóm Chùa",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[calm] Cuối tuần ấy, Hoàng đạp xe dọc triền đê gió lộng tìm về xóm Chùa. Sau một hồi hỏi thăm các cụ già ven đường, anh dừng chân trước ngôi nhà ngói nhỏ lợp mái rêu xanh nằm khuất sau giàn trầu không.",
                    "[slow] Bà Lành năm nay đã ngoài tám mươi, mái tóc bạc trắng như cước, đôi mắt đục mờ vẫn giữ thói quen ngồi bên ngưỡng cửa hướng về phía đê sông Đáy mỗi buổi chiều tà. [pause=0.5]",
                    "[serious] Khi Hoàng run run đặt chiếc đồng hồ quả quýt vào lòng bàn tay nhăn nheo của bà rồi đọc từng chữ trong lá thư mực tím năm xưa, hai hàng nước mắt lặng lẽ lăn dài trên gò má gầy gò của cụ bà.",
                    "[eerie] Đúng lúc ấy, ngoài sân nắng hanh không một cơn gió, chiếc đèn dầu trên bàn thờ cụ Cửu bỗng khẽ lay ngọn bấc ấm rực lên lạ thường... [pause=0.8] [whispering] Mình ơi... tôi về thăm mình đây... đừng ngồi đợi ngoài gió nữa..."
                )
            ),
            Episode(
                id = "ep_bdg_7",
                storyId = "story_ben_do_gao",
                number = 7,
                title = "Tập 7: Đứa trẻ được cứu năm Ất Sửu",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Trò chuyện cùng bà Lành, Hoàng mới hay thêm một mảnh ghép còn thiếu: đứa bé được cụ Cửu đẩy lên bờ trước khi chìm xuống xoáy nước năm Ất Sửu sau này đã theo cha mẹ chuyển vào miền Nam sinh sống, mất liên lạc suốt mấy chục năm.",
                    "[slow] Nhưng cứ đến gần ngày giỗ cụ Cửu vào hạ tuần tháng Chạp, bà Lành lại mơ thấy có người thanh niên về đứng ngoài cổng gọi vọng vào nhưng chẳng kịp nhìn mặt. [pause=0.5]",
                    "[serious] Trở về trường làng, Hoàng đem câu chuyện cảm động kể lại cho thầy hiệu trưởng và thử đăng tin nhắn tìm người trên trang tin địa phương của huyện.",
                    "[eerie] Đêm thứ bảy tuần đó, lúc Hoàng ngồi soạn giáo án bên ánh đèn bàn, chiếc điện thoại đặt cạnh cuốn vở bỗng sáng màn hình đúng mười hai giờ đêm cùng một tin nhắn gửi về từ số máy lạ... [pause=0.8] [whispering] Bến đò cây gạo... cháu năm xưa đây thầy ơi..."
                )
            ),
            Episode(
                id = "ep_bdg_8",
                storyId = "story_ben_do_gao",
                number = 8,
                title = "Tập 8: Cuộc trở về sau ba mươi mùa gió bấc",
                durationSeconds = 225,
                paragraphs = listOf(
                    "[calm] Ba ngày sau, một người đàn ông trung niên tên Thành từ phương Nam bay ra Bắc, tìm thẳng về bến đò cây gạo cùng Hoàng rồi sang xóm Chùa thăm bà Lành.",
                    "[slow] Khoảnh khắc anh Thành quỳ sụp trước hiên nhà, nắm đôi bàn tay gầy guộc của người vợ liệt sĩ lái đò năm xưa mà nghẹn ngào cảm tạ ân cứu mạng, cả xóm Chùa ai chứng kiến cũng rưng rưng xúc động. [pause=0.5]",
                    "[serious] Anh Thành kể rằng suốt ba mươi năm qua, anh chưa một đêm nào quên hình ảnh bàn tay chai sạn của ông lái đò đẩy mạnh mình lên mỏm đá an toàn giữa dòng nước xiết.",
                    "[eerie] Chiều hôm đó, khi ba người cùng ra đứng dưới gốc gạo cổ thụ thắp hương bên khám thờ nhỏ, ánh nắng cuối ngày chiếu rọi mặt sông Đáy đỏ rực như màu hoa gạo tháng Ba... [pause=0.8] [whispering] Thằng bé lớn khôn rồi... lòng tôi nhẹ rồi..."
                )
            ),
            Episode(
                id = "ep_bdg_9",
                storyId = "story_ben_do_gao",
                number = 9,
                title = "Tập 9: Đêm hạ đèn thả trôi dòng sông Đáy",
                durationSeconds = 230,
                paragraphs = listOf(
                    "[calm] Đúng tối ngày giỗ cụ Cửu cuối tháng Chạp, dân làng và hai gia đình cùng dựng lại chiếc khám thờ đá sạch sẽ dưới tán cây gạo, thay bát hương mới và treo một chiếc đèn lồng lụa đỏ ấm áp.",
                    "[slow] Gần nửa đêm, khi tiếng kinh cầu siêu vừa dứt bên bãi cát mịn, anh Thành và Hoàng cùng thả xuống mặt sông một chiếc hoa đăng lớn kết bằng nứa và giấy lụa đỏ, cầu cho hương hồn người lái đò năm xưa được siêu thoát nhẹ nhàng. [pause=0.5]",
                    "[eerie] Chiếc hoa đăng trôi ra đến giữa dòng xoáy bỗng dừng lại xoay tròn ba vòng, hệt như có bàn tay vô hình khẽ đón lấy. [pause=0.8] Từ mặt sương trắng trên sông, bóng con đò nan cũ hiện lên mơ hồ lần cuối, cụ Cửu đứng chắp tay vái chào về phía bờ cát... [whispering] Cảm ơn thầy giáo... bến này từ nay bình yên rồi...",
                    "[calm] Rồi cả con đò lẫn ngọn hoa đăng từ từ trôi xuôi về phía cửa biển, tan biến vào làn sương bạc hiền hòa."
                )
            ),
            Episode(
                id = "ep_bdg_10",
                storyId = "story_ben_do_gao",
                number = 10,
                title = "Tập 10: Mùa hoa gạo đỏ trên bến bình yên",
                durationSeconds = 220,
                paragraphs = listOf(
                    "[calm] Tháng Ba năm sau, cây gạo già đầu bến lại trổ bông đỏ thắm cả một góc trời châu thổ. Bên kia sông nay đã có cây cầu nhỏ vững chãi cho lũ trẻ xóm bãi đi học không còn phải lụy đò.",
                    "[slow] Mỗi chiều tan lớp đạp xe qua triền đê, thầy giáo Hoàng vẫn thường dừng lại vài phút dưới bóng cây gạo rợp hoa, nhìn khám thờ nhỏ luôn ấm khói hương của người dân qua lại. [pause=0.5]",
                    "[eerie] Gió sông Đáy thổi qua tán lá già xào xạc nghe như lời nhắc dịu dàng của miền quê Bắc Bộ xưa... [pause=0.8] [whispering] Sống ở đời nhớ giữ trọn chữ ân nghĩa... đêm sương sẽ có người soi đèn dẫn lối...",
                    "[calm] Hoàng mỉm cười dắt xe bước lên mặt đê đầy gió mát. Bến đò cây gạo từ nay chẳng còn nỗi sợ hãi lạnh lẽo mỗi canh ba nữa, mà trở thành nơi lưu giữ một câu chuyện đẹp đẽ về tình người bên dòng sông quê."
                )
            )
        )
    )
)
