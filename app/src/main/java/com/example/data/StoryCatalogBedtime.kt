package com.example.data

import com.example.model.ArtworkStyle
import com.example.model.Episode
import com.example.model.Story
import com.example.model.StoryCategory

internal val bedtimeStrangeStories: List<Story> = listOf(
    Story(
        id = "story_gac_den",
        title = "Người Gác Đền Bên Bờ Sông Cái",
        subtitle = "Truyện lạ êm dịu cho đêm khuya",
        category = StoryCategory.BEDTIME_STRANGE,
        narrator = "Charon",
        listenCount = 94600L,
        badgeText = "Full",
        synopsis = "Ông Tư giữ ngôi đền cổ bên bến đò sông Cái suốt bốn mươi năm. Mỗi độ nước nổi sương giăng, những ngọn đèn hoa đăng ấm áp tự trôi tấp vào bến đá, mở ra mười đêm kể chuyện ân tình hiền hòa giữa hai cõi giúp tâm hồn lắng dịu trước giờ ngủ.",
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
                title = "Tập 4: Ngọn đèn bão giao ca hai thế hệ",
                durationSeconds = 215,
                paragraphs = listOf(
                    "[calm] Đêm nay gió bấc về sớm, sương trắng lại bảng lảng trên những ngọn dừa nước ven bờ sông Cái. Bên hiên đền cổ, cậu cháu nhỏ tên An nay đã khôn lớn, tự tay châm dầu và vặn vừa ngọn bấc đèn bão thay ông Tư tuổi cao sức yếu.",
                    "[slow] Ánh sáng vàng ấm lan tỏa xuống những bậc đá rêu phong, soi rõ mặt nước êm đềm lấp lánh ánh sao đêm. [pause=0.5] Tiếng sóng vỗ bờ nhịp nhàng hòa cùng tiếng chuông gió đồng khe khẽ tạo thành bản nhạc ru ngủ hiền hòa của làng quê Bắc Bộ.",
                    "[calm] Từ xa ngoài bãi bồi, một đốm đèn hoa đăng nhỏ trôi chậm qua trước cửa đền rồi rẽ sóng trôi xuôi về hạ lưu... như lời chào bình an của những chuyến đò xưa.",
                    "[slow] Đêm ấy ông Tư mỉm cười nắm tay cháu trai, bảo rằng mỗi ngọn hoa đăng trôi vào bến đều mang theo một câu chuyện cũ đang chờ người lắng nghe trong yên bình."
                )
            ),
            Episode(
                id = "ep_gd_5",
                storyId = "story_gac_den",
                number = 5,
                title = "Tập 5: Chiếc áo tơi lá cọ bên hiên đền",
                durationSeconds = 200,
                paragraphs = listOf(
                    "[calm] Mùa mưa dầm tháng Bảy năm sau, nước sông Cái dâng lên ngập tận bậc đá thứ ba trước cửa tam quan. Đêm khuya mưa rơi tí tách trên mái ngói âm dương, nghe êm tai đến lạ.",
                    "[slow] Khi An cầm đèn pin ra kiểm tra cột đèn bão thì thấy một chiếc áo tơi lá cọ cũ kỹ treo ngay ngắn trên móc gỗ bên cột hiên, nước mưa nhỏ giọt tí tách xuống thềm gạch dù cửa đền đóng kín từ tối. [pause=0.5]",
                    "[eerie] Đứng dưới mái hiên nghe tiếng mưa rơi đều, An thoảng nghe giọng nói hiền từ của một ông lão vọng ra từ làn hơi nước mỏng... [pause=0.8] [whispering] Mưa lớn quá... cho tôi gửi nhờ chiếc áo tơi đến sáng tạnh ráo...",
                    "[calm] An không hề sợ hãi, lặng lẽ lấy thêm một ấm trà nóng rót ra hai chiếc chén sứ đặt trên bàn đá ngoài hiên rồi trở vào gian trong tiếp tục chép sách."
                )
            ),
            Episode(
                id = "ep_gd_6",
                storyId = "story_gac_den",
                number = 6,
                title = "Tập 6: Tiếng sáo trúc trên bãi bồi trăng sáng",
                durationSeconds = 205,
                paragraphs = listOf(
                    "[calm] Sang tuần trăng tháng Tám, nước sông rút xuống để lộ bãi bồi cát trắng mịn trải dài suốt khúc quanh đầu làng. Ban đêm sương mỏng giăng ngang mặt bãi như dải lụa mềm.",
                    "[slow] Đêm rằm trăng sáng vằng vặc, khi hai ông cháu ngồi hóng mát bên gốc đa bến nước, từ phía bãi bồi vắng lặng bỗng vọng lại tiếng sáo trúc thổi khúc dân ca Bắc Bộ thật êm và sâu lắng. [pause=0.5]",
                    "[eerie] Giai điệu dìu dặt trôi theo làn gió thu mát rượi, làm cả mặt sông lấp lánh ánh bạc cũng như chậm lại lắng nghe. [pause=0.8] Ông Tư khẽ nhắm mắt gật gù theo nhịp sáo... [whispering] Người thổi sáo bến cũ vẫn còn nhớ điệu hát năm nào...",
                    "[calm] Mãi đến khi tiếng sáo tan dần trong sương đêm, An vẫn thấy tâm trí mình thư thái nhẹ nhàng như vừa trút bỏ hết mọi âu lo thường nhật."
                )
            ),
            Episode(
                id = "ep_gd_7",
                storyId = "story_gac_den",
                number = 7,
                title = "Tập 7: Đêm sương mù dẫn lối thuyền cá",
                durationSeconds = 210,
                paragraphs = listOf(
                    "[calm] Cuối thu, một trận sương mù bất ngờ ập xuống sông Cái lúc ba giờ sáng khiến chiếc thuyền đánh cá nhỏ của vợ chồng bác Ba bị lạc mất phương hướng giữa dòng nước rộng.",
                    "[slow] Giữa lúc chiếc đèn pin trên thuyền sắp cạn pin, bác Ba bỗng thấy từ bờ nam hắt ra không chỉ một ngọn đèn bão trước tam quan, mà còn có hàng chục chấm sáng hoa đăng kết thành một hàng dài êm ả rẽ sương dẫn thẳng vào bến đá. [pause=0.5]",
                    "[eerie] Nhờ dải ánh sáng dịu dàng ấy, chiếc thuyền cá cập bến an toàn trước khi gió bấc tràn về. Bác Ba lên thềm đền cảm tạ An đang đứng canh lửa... [pause=0.8] [whispering] Đèn bến sông sáng quá... giúp bà con đi sớm về khuya đỡ vất vả...",
                    "[calm] An lặng lẽ châm thêm dầu vào lồng kính đèn bão, nhìn hàng chấm sáng trên mặt nước nhẹ nhàng tỏa mờ vào sương sớm."
                )
            ),
            Episode(
                id = "ep_gd_8",
                storyId = "story_gac_den",
                number = 8,
                title = "Tập 8: Nắm hạt sen khô gửi lại bậc đá",
                durationSeconds = 200,
                paragraphs = listOf(
                    "[calm] Mùa đông về, những cây bàng bên đền cổ trút lá đỏ rực, gió bấc thổi nhẹ mang theo cái lạnh se sắt ngọt ngào của miền đồng bằng Bắc Bộ.",
                    "[slow] Một sáng mùng một đầu tháng Chạp, khi An quét lá bàng trên những bậc đá dẫn xuống sông, cậu nhặt được một chiếc túi vải nâu nhỏ đặt gọn bên cạnh lồng đèn, bên trong đựng đầy hạt sen khô thơm dịu mùi nắng cũ. [pause=0.5]",
                    "[eerie] Khi cậu đem nấu chè sen dâng lên bàn thờ đền cổ rồi chia mời các cụ già trong xóm, ai ăn cũng thấy ấm bụng nhẹ lòng lạ thường... [pause=0.8] [whispering] Quà của khách qua đò... chúc hai ông cháu mùa đông ấm áp...",
                    "[calm] Ông Tư cười hiền hậu bên bếp than hồng, bảo rằng ở đời cứ trao đi sự tử tế lặng thầm thì dù từ cõi nào cũng sẽ nhận lại những món quà bình an như thế."
                )
            ),
            Episode(
                id = "ep_gd_9",
                storyId = "story_gac_den",
                number = 9,
                title = "Tập 9: Đêm giao thừa bên ấm trà sen nóng",
                durationSeconds = 210,
                paragraphs = listOf(
                    "[calm] Đêm ba mươi Tết, ngôi đền nhỏ ven sông Cái sạch sẽ tinh tươm, mùi hương trầm quyện cùng mùi bánh chưng luộc từ đầu xóm vọng ra ấm cả không gian đêm trừ tịch.",
                    "[slow] Dưới ánh lửa dầu ấm áp, ông Tư và An ngồi bên ấm trà sen nóng, lắng nghe tiếng chuông chùa làng bên điểm từng hồi khoan thai đón thời khắc chuyển giao năm mới. [pause=0.5]",
                    "[eerie] Mặt sông đêm giao thừa phẳng như gương, phản chiếu muôn ngàn ánh sao trời và chấm sáng hoa đăng lững lờ trôi qua bến đá... [pause=0.8] [whispering] Năm mới bình an nhé... người giữ ngọn đèn bến sông...",
                    "[calm] Cả hai ông cháu chắp tay cúi đầu chúc phúc cho dòng sông quê hương quanh năm hiền hòa, che chở cho những người dân lương thiện."
                )
            ),
            Episode(
                id = "ep_gd_10",
                storyId = "story_gac_den",
                number = 10,
                title = "Tập 10: Ánh đèn hiền hòa ru giấc ngủ đêm sâu",
                durationSeconds = 215,
                paragraphs = listOf(
                    "[calm] Nhiều mùa trăng lại qua đi trên bến sông Cái êm đềm. Ngôi đền cổ vẫn đứng đó lặng lẽ giữa bóng đa xanh mát, luôn sáng một ngọn đèn dầu ấm áp mỗi khi màn đêm buông xuống.",
                    "[slow] An tiếp tục giữ trọn lời hẹn với ông Tư, mỗi tối đều lau sạch lồng kính, pha ấm trà sen thơm rồi ngồi nghe tiếng sóng vỗ bờ nhịp nhàng như hơi thở của đất trời. [pause=0.5]",
                    "[eerie] Gió đêm thổi nhẹ qua chiếc chuông gió đồng trước hiên tam quan, ngân lên âm thanh trong veo đưa tâm trí người nghe dần chìm vào giấc ngủ sâu dịu nhẹ... [pause=0.8] [whispering] Khép mắt lại thật êm nhé... có ngọn đèn bên sông giữ bình yên cho đêm nay...",
                    "[calm] Câu chuyện người gác đền bên bờ sông Cái khép lại thật nhẹ nhàng. Chúc bạn một đêm ngon giấc, an lành và luôn giữ được ánh sáng ấm áp trong tâm hồn mình."
                )
            )
        )
    ),
    Story(
        id = "story_tiem_tra_dem",
        title = "Tiệm Trà Đêm Trong Con Hẻm Mưa",
        subtitle = "Mười ấm trà kể chuyện lạ lúc nửa đêm",
        category = StoryCategory.BEDTIME_STRANGE,
        narrator = "Charon",
        listenCount = 87300L,
        badgeText = "Full",
        synopsis = "Ẩn mình cuối con hẻm lát đá cũ chỉ mở cửa khi trời đổ mưa rả rích sau mười giờ đêm, tiệm trà nhỏ mang tên Tĩnh Hiên đón những vị khách đặc biệt ghé lại gửi gắm kỷ niệm qua mười tách trà thơm dịu, đưa người nghe vào giấc ngủ an yên.",
        tags = listOf("Tiệm trà đêm", "Tiếng mưa", "Kỷ niệm", "Ngủ ngon"),
        artwork = ArtworkStyle.RAINY_TEAHOUSE,
        coverDrawableRes = null,
        episodes = listOf(
            Episode(
                id = "ep_tt_1",
                storyId = "story_tiem_tra_dem",
                number = 1,
                title = "Tập 1: Tấm biển gỗ dưới mái hiên mưa",
                durationSeconds = 195,
                paragraphs = listOf(
                    "[calm] Ở góc phố cổ có một con hẻm nhỏ lát đá xanh, ban ngày vắng lặng chỉ thấy vài giàn hoa giấy rủ bóng, nhưng cứ đêm nào mưa rơi rả rích sau mười giờ thì cuối hẻm lại sáng lên ánh đèn lồng giấy gió dịu mắt. [pause=0.5]",
                    "[slow] Vy tình cờ trú mưa dưới mái hiên gỗ ấy trong một tối tan làm muộn, người ướt sũng và mệt rã rời. Mùi trà hoa cúc pha mật ong rừng ấm nồng tỏa ra từ khung cửa kéo bằng tre khiến cô bước vào lúc nào không hay.",
                    "[eerie] Trong tiệm nhỏ chỉ kê ba chiếc bàn gỗ thấp, chủ tiệm là một người đàn ông mặc áo vải thô màu chàm lặng lẽ rót trà vào ấm đất nung. [pause=0.8] Trên bức tường vôi vàng treo một tấm bảng gỗ khắc câu chữ nhỏ... [whispering] Trà ở đây không tính tiền... chỉ đổi lấy một ký ức bạn muốn đặt xuống để ngủ ngon...",
                    "[calm] Ngồi bên ô cửa sổ nhìn từng giọt mưa lăn chậm trên mặt kính, Vy khẽ nhấp ngụm trà ấm và bắt đầu câu chuyện về những đêm trú mưa kỳ lạ tại tiệm trà Tĩnh Hiên."
                )
            ),
            Episode(
                id = "ep_tt_2",
                storyId = "story_tiem_tra_dem",
                number = 2,
                title = "Tập 2: Vị khách mang chiếc ô giấy dầu",
                durationSeconds = 200,
                paragraphs = listOf(
                    "[calm] Đêm mưa thứ hai quay lại con hẻm nhỏ, Vy ngồi ở góc bàn quen thuộc bên chiếc đèn gốm nhỏ, nghe tiếng mưa rơi đều trên mái ngói cổ như bản nhạc ru êm ái.",
                    "[slow] Nửa đêm, chuông đồng treo nơi khung cửa tre khẽ rung lên. Một bà cụ mặc áo bà ba cũ bước vào, trên tay cầm chiếc ô giấy dầu đã sờn mép nhưng lạ thay mặt ô hoàn toàn khô ráo không dính một giọt nước mưa nào. [pause=0.5]",
                    "[eerie] Chủ tiệm lặng lẽ pha cho bà cụ một tách trà sen ủ lâu năm. Bà cụ mỉm cười hiền hậu, kể khẽ về người em trai năm xưa từng hẹn gặp nhau dưới mái hiên phố cũ trước ngày đi xa. [pause=0.8] [whispering] Uống xong chén trà này là tôi yên tâm đi tiếp rồi... cảm ơn cậu chủ tiệm...",
                    "[calm] Khi Vy quay mặt ra cửa sổ nhìn giọt mưa rơi thêm vài giây rồi ngoái lại, chiếc ghế đối diện đã trống trơn, chỉ còn chén trà đã uống cạn còn vương hơi ấm nhẹ."
                )
            ),
            Episode(
                id = "ep_tt_3",
                storyId = "story_tiem_tra_dem",
                number = 3,
                title = "Tập 3: Ấm trà hoa cúc của người thợ sửa đồng hồ",
                durationSeconds = 205,
                paragraphs = listOf(
                    "[calm] Những đêm mưa kế tiếp trong tháng Ngâu, tiệm trà Tĩnh Hiên trở thành chốn nghỉ chân thân quen nhất của Vy sau những ngày làm việc căng thẳng.",
                    "[slow] Tối thứ sáu mưa lâm thâm, một bác thợ sửa đồng hồ lớn tuổi ghé vào tiệm, đặt lên mặt bàn gỗ một chiếc đồng hồ quả quýt mạ đồng đã ngừng chạy ở ba giờ sáng. [pause=0.5] Bác bảo suốt mười năm nay bác luôn thức giấc đúng giờ đó vì nhớ tiếng máy tích tắc quen thuộc bên tai.",
                    "[eerie] Chủ tiệm chậm rãi rót tách trà hoa cúc vàng óng thơm dịu, đưa tay khẽ chạm lên mặt kính chiếc đồng hồ cũ. Lạ thay, kim giây bỗng nhích lên rồi chạy đều đặn với âm thanh thật nhỏ và êm... tích... tắc... tích... tắc... [pause=0.8] [whispering] Thời gian không bỏ quên ai đâu bác... đêm nay cứ ngủ một giấc thật tròn...",
                    "[calm] Bác thợ đồng hồ mỉm cười thanh thản, nhấp cạn chén trà ấm rồi bước ra con hẻm mưa đã ngớt hạt dần."
                )
            ),
            Episode(
                id = "ep_tt_4",
                storyId = "story_tiem_tra_dem",
                number = 4,
                title = "Tập 4: Chiếc bình gốm đựng mùi hương hoa bưởi",
                durationSeconds = 200,
                paragraphs = listOf(
                    "[calm] Một đêm mưa phùn se lạnh đầu thu, không gian trong tiệm trà Tĩnh Hiên nồng nàn mùi hoa bưởi tháng Ba dù ngoài trời đang giữa tiết sương giăng.",
                    "[slow] Chủ tiệm lấy từ ngăn tủ gỗ phía sau quầy ra một chiếc bình gốm men rạn nhỏ, mở nắp sành cho làn hương thanh khiết lan khắp ba chiếc bàn gỗ thấp. Anh bảo đây là thứ trà ướp từ bông hoa bưởi cuối cùng của khu vườn cũ nhà một vị khách phương xa gửi lại. [pause=0.5]",
                    "[eerie] Khi hơi trà nóng bốc lên lững lờ qua ngọn đèn vàng dịu, Vy thoáng thấy bóng dáng khu vườn xưa rợp bóng cây xanh hiện lên nhẹ nhàng trong tâm trí mình... [pause=0.8] [whispering] Quê hương luôn ở ngay trong mùi hương quen thuộc nhất... đừng quên đường về nhé...",
                    "[calm] Ngụm trà ngọt thanh tan nơi đầu lưỡi làm hai mi mắt Vy nặng dần trong cảm giác bình yên tuyệt đối."
                )
            ),
            Episode(
                id = "ep_tt_5",
                storyId = "story_tiem_tra_dem",
                number = 5,
                title = "Tập 5: Lá thư đặt dưới đáy khay gỗ",
                durationSeconds = 205,
                paragraphs = listOf(
                    "[calm] Đêm mưa thứ năm, khi chủ tiệm vào trong bếp đun thêm nước suối, Vy vô tình chạm tay vào một phong thư cũ đặt ngay ngắn dưới chiếc khay gỗ chạm hoa mai.",
                    "[slow] Trên bì thư chỉ viết vẻn vẹn mấy chữ: Gửi người giữ lửa tiệm trà Tĩnh Hiên. Thì ra vị khách lớn tuổi đêm đầu tiên Vy gặp chính là người từng cưu mang chủ tiệm thuở anh còn là cậu bé mồ côi lang thang ngoài đầu phố. [pause=0.5]",
                    "[eerie] Nhiều năm sau khi tìm được nơi ở ổn định, anh mở tiệm trà đêm này ngay tại con hẻm cũ để tiếp nối sự ấm áp ấy cho bất kỳ ai đang cô đơn hoặc lạc lối giữa màn mưa đêm. [pause=0.8] Tiếng mưa gõ nhẹ lên mái ngói như đồng tình với câu chuyện lặng lẽ... [whispering] Một chén trà ấm có thể sưởi ấm cả một mùa đông dài...",
                    "[calm] Vy cẩn thận đặt phong thư lại đúng vị trí cũ, lòng dâng lên niềm cảm mến sâu sắc trước sự dịu dàng của tiệm trà nhỏ."
                )
            ),
            Episode(
                id = "ep_tt_6",
                storyId = "story_tiem_tra_dem",
                number = 6,
                title = "Tập 6: Bản nhạc guitar dưới hiên vắng",
                durationSeconds = 200,
                paragraphs = listOf(
                    "[calm] Tối thứ bảy mưa rào nhẹ hạt rồi chuyển thành tiếng mưa rả rích êm đều suốt nửa đêm. Một chàng nhạc công trẻ mang theo cây đàn gỗ cũ ghé vào tiệm trà Tĩnh Hiên trú mưa.",
                    "[slow] Cậu kể mình vừa mất cảm hứng sáng tác suốt nửa năm nay vì áp lực cuộc sống bộn bề nơi thành thị. Sau khi uống một tách trà bạc hà ấm dịu, cậu xin phép gảy vài hợp âm mộc mạc hòa cùng tiếng mưa rơi ngoài hiên. [pause=0.5]",
                    "[eerie] Tiếng đàn gỗ vang lên trầm ấm và thư thái đến lạ, quyện với tiếng giọt nước rơi từ máng xối xuống phiến đá xanh tạo thành nhịp điệu hoàn hảo. [pause=0.8] Trong góc tối bên khung cửa tre, dường như có một làn gió nhẹ khẽ lật trang bản nhạc giúp cậu... [whispering] Đừng vội chạy theo ồn ào... hãy viết giai điệu của chính trái tim cậu...",
                    "[calm] Đêm ấy bản nhạc mới của cậu thanh niên được viết xong ngay trên chiếc bàn gỗ nhỏ trong tiệm trà đầy hơi ấm."
                )
            ),
            Episode(
                id = "ep_tt_7",
                storyId = "story_tiem_tra_dem",
                number = 7,
                title = "Tập 7: Đêm mất điện dưới ánh nến sáp ong",
                durationSeconds = 210,
                paragraphs = listOf(
                    "[calm] Sang đầu tuần, một cơn bão nhỏ quét qua thành phố làm cả khu phố cổ mất điện hoàn toàn lúc gần mười một giờ đêm. Trong bóng tối tĩnh mịch chỉ còn tiếng mưa gõ nhịp trên từng tán lá.",
                    "[slow] Vy lần theo ánh sáng vàng dịu duy nhất cuối con hẻm bước vào Tĩnh Hiên. Chủ tiệm đã thắp sẵn ba cây nến sáp ong thơm nhẹ đặt trong chén gốm, ánh sáng bập bùng hắt bóng ấm áp lên vách tường vôi cũ. [pause=0.5]",
                    "[eerie] Đêm không ánh đèn điện, mọi giác quan bỗng trở nên dịu lại. Tiếng nước sôi reo trong ấm đồng trên bếp than hoa nghe như tiếng thì thầm thân thuộc của tuổi thơ... [pause=0.8] [whispering] Tắt bớt ánh sáng ồn ào bên ngoài đi... để lắng nghe bên trong mình nghỉ ngơi...",
                    "[calm] Bốn vị khách xa lạ ngồi chung trong tiệm nến đêm ấy chẳng cần nói nhiều, chỉ cùng nhau thưởng trà trong sự im lặng bình yên đến kỳ lạ."
                )
            ),
            Episode(
                id = "ep_tt_8",
                storyId = "story_tiem_tra_dem",
                number = 8,
                title = "Tập 8: Ký ức được đặt xuống nhẹ tênh",
                durationSeconds = 205,
                paragraphs = listOf(
                    "[calm] Đêm mưa thứ tám, Vy nhận ra nỗi muộn phiền và chứng mất ngủ kéo dài nhiều tháng qua của mình dường như đã tan biến từ lúc nào.",
                    "[slow] Cô viết những dòng tâm sự cuối cùng vào một mẩu giấy nhỏ đặt vào chiếc hộp gỗ cạnh quầy pha trà, cảm thấy lòng mình nhẹ tênh như đám mây trắng sau cơn mưa rào mùa hạ. [pause=0.5]",
                    "[eerie] Chủ tiệm mỉm cười hiền hòa, rót cho cô một tách trà lài nóng hổi tỏa hương thoang thoảng. Ngoài khung cửa sổ, hạt mưa cuối đêm rơi chậm dần rồi đọng lại trên lá trúc xanh biếc... [pause=0.8] [whispering] Khi biết buông nhẹ những điều đã qua... giấc ngủ tự khắc sẽ tìm về bên gối...",
                    "[calm] Vy nhắm mắt hít sâu mùi hương trà thơm ngát, thấy từng nhịp thở trở nên đều đặn và khoan khoái."
                )
            ),
            Episode(
                id = "ep_tt_9",
                storyId = "story_tiem_tra_dem",
                number = 9,
                title = "Tập 9: Buổi sáng nắng ráo không tìm thấy tiệm",
                durationSeconds = 200,
                paragraphs = listOf(
                    "[calm] Chủ nhật hôm sau trời tạnh ráo hẳn, nắng mai vàng rực chiếu sáng từng kẽ đá xanh trong con hẻm nhỏ. Vy muốn mang một bó hoa cúc họa mi đến tặng chủ tiệm Tĩnh Hiên như lời cảm ơn chân thành.",
                    "[slow] Thế nhưng khi đi vào đến cuối con hẻm quen thuộc, cô ngỡ ngàng đứng lặng trước bức tường rêu xanh có giàn hoa giấy cổ thụ phủ kín, hoàn toàn không thấy tấm biển gỗ hay khung cửa tre đâu nữa. [pause=0.5]",
                    "[eerie] Chỉ có một chiếc ấm đất nung nhỏ sạch bóng đặt trên bệ đá rêu, bên cạnh kẹp một tờ giấy viết nét chữ thanh tú... [pause=0.8] [whispering] Tĩnh Hiên chỉ mở khi lòng người cần một mái hiên trú mưa... chúc cô luôn ngủ ngon mỗi đêm...",
                    "[calm] Vy ôm bó hoa vào lòng, khẽ mỉm cười đặt một bông cúc họa mi trắng lên bệ đá rồi nhẹ bước quay ra đường lớn đầy nắng ấm."
                )
            ),
            Episode(
                id = "ep_tt_10",
                storyId = "story_tiem_tra_dem",
                number = 10,
                title = "Tập 10: Hương trà ấm theo vào giấc ngủ sâu",
                durationSeconds = 210,
                paragraphs = listOf(
                    "[calm] Từ mùa mưa năm ấy trở đi, mỗi tối trước khi đi ngủ, Vy lại tự pha cho mình một ấm trà hoa cúc ấm nóng, mở khung cửa sổ nghe tiếng gió đêm hay tiếng mưa rơi nhẹ ngoài mái hiên.",
                    "[slow] Dù bận rộn đến đâu trong cuộc sống hiện đại, cô luôn giữ thói quen đặt mọi lo âu ở ngoài cánh cửa phòng ngủ, để tâm trí được thả lỏng hoàn toàn như những đêm từng ngồi trong tiệm trà Tĩnh Hiên. [pause=0.5]",
                    "[eerie] Đêm nay ngoài kia mưa cũng đang rơi nhè nhẹ từng giọt êm ả trên mái nhà... [pause=0.8] [whispering] Hãy nhắm mắt lại thật nhẹ... tưởng tượng hương trà hoa cúc đang lan tỏa ấm áp bên gối của bạn...",
                    "[calm] Câu chuyện tiệm trà đêm trong con hẻm mưa khép lại ở đây. Chúc bạn một giấc ngủ sâu, êm đềm và tràn đầy bình an."
                )
            )
        )
    ),
    Story(
        id = "story_dong_ho_cat",
        title = "Chiếc Đồng Hồ Cát Bên Cửa Sổ Mùa Đông",
        subtitle = "Chuyện lạ nhẹ nhàng đưa bạn vào giấc ngủ",
        category = StoryCategory.BEDTIME_STRANGE,
        narrator = "Charon",
        listenCount = 79500L,
        badgeText = "Full",
        synopsis = "Trong căn gác gỗ ấm cúng giữa thị trấn sương mù, Lâm mua được một chiếc đồng hồ cát cổ đựng thứ cát trắng lấp lánh như tuyết mịn. Mỗi đêm lật ngược chiếc đồng hồ lại mở ra một giấc mơ dịu kỳ xuyên qua mười đêm mùa đông thanh tĩnh.",
        tags = listOf("Mùa đông", "Đồng hồ cát", "Thị trấn sương", "Ngủ ngon"),
        artwork = ArtworkStyle.HOURGLASS_WINTER,
        coverDrawableRes = null,
        episodes = listOf(
            Episode(
                id = "ep_dh_1",
                storyId = "story_dong_ho_cat",
                number = 1,
                title = "Tập 1: Cửa hàng đồ cổ phố sương",
                durationSeconds = 195,
                paragraphs = listOf(
                    "[calm] Có những món đồ cũ chọn chủ nhân của mình bằng một sự tình cờ thật êm ái. [pause=0.5] Chiều cuối thu giữa thị trấn sương mù, Lâm ghé vào một tiệm đồ cổ nhỏ nép bên dốc thông để trú cơn gió lạnh đầu mùa.",
                    "[slow] Nằm lặng lẽ nơi góc tủ kính là chiếc đồng hồ cát bằng gỗ óc chó chạm hoa văn mảnh, bên trong chứa thứ cát trắng mịn lấp lánh như bụi sao đêm. Bà chủ tiệm mỉm cười bảo chiếc đồng hồ này chỉ chạy đúng mười lăm phút mỗi lần lật, vừa đủ để người ta kịp chìm vào giấc ngủ sâu.",
                    "[eerie] Đêm đầu tiên đặt chiếc đồng hồ cát lên bệ cửa sổ phòng ngủ nhìn ra đồi thông mờ sương, Lâm khẽ xoay ngược bình thủy tinh lại. [pause=0.8] Từng hạt cát trắng rơi xuống khe hẹp không phát ra tiếng động, vậy mà căn phòng gỗ bỗng thoảng mùi thông non dịu mát... [whispering] Nhắm mắt lại đi... giấc mơ đầu tiên đang bắt đầu...",
                    "[calm] Chỉ vài phút sau khi những hạt cát đầu tiên chạm đáy, Lâm thiếp đi trong sự ấm áp êm đềm chưa từng có."
                )
            ),
            Episode(
                id = "ep_dh_2",
                storyId = "story_dong_ho_cat",
                number = 2,
                title = "Tập 2: Ngôi nhà gỗ trên đồi thông lặng gió",
                durationSeconds = 200,
                paragraphs = listOf(
                    "[calm] Trong giấc mơ đêm thứ hai khi hạt cát trắng chảy đều bên cửa sổ, Lâm thấy mình đang đi dạo trên một lối mòn phủ đầy lá thông khô mềm mại như thảm nhung.",
                    "[slow] Sương trắng bồng bềnh vây quanh những thân thông cao vút, nhưng không hề lạnh buốt mà mang theo hơi ấm dễ chịu như tấm chăn bông mùa đông. Trước mặt anh hiện ra một ngôi nhà gỗ nhỏ có ống khói đang nhả làn khói trắng mỏng tang lên nền trời tím biếc. [pause=0.5]",
                    "[eerie] Đứng bên hàng rào gỗ là một bác thợ mộc hiền từ đang ngồi gọt lại chiếc đồng hồ cát giống hệt vật anh đặt trên bậu cửa. [pause=0.8] Bác ngẩng đầu mỉm cười ra hiệu cho anh ngồi xuống chiếc ghế bập bênh trước hiên... [whispering] Ngồi nghỉ một lát đi... đừng vội nghĩ về ngày mai...",
                    "[calm] Tỉnh dậy vào sáng hôm sau, ánh nắng đông nhẹ nhàng rọi qua kính cửa sổ, để lại trong Lâm nguồn năng lượng trong trẻo lạ thường."
                )
            ),
            Episode(
                id = "ep_dh_3",
                storyId = "story_dong_ho_cat",
                number = 3,
                title = "Tập 3: Dòng suối ấm dưới thung lũng tuyết",
                durationSeconds = 205,
                paragraphs = listOf(
                    "[calm] Đêm thứ ba gió mùa thổi rít qua mái tôn phố núi, nhưng bên trong căn gác gỗ vẫn ấm áp mùi quế hồi dịu nhẹ. Lâm lật ngược chiếc đồng hồ cát đúng mười giờ tối.",
                    "[slow] Cát trắng chảy chậm rãi từng dòng mảnh. Trong giấc ngủ dịu sâu, anh nghe tiếng suối chảy róc rách qua những viên cuội tròn lẵn dưới thung lũng vắng, làn hơi nước ấm bốc lên từ mặt suối tan vào bầu không khí trong lành. [pause=0.5]",
                    "[eerie] Ngồi bên tảng đá phẳng ven bờ, anh thấy những phiến lá phong đỏ nhẹ nhàng đáp xuống mặt nước trôi êm đềm không gợn sóng. [pause=0.8] Một giọng nói trầm ấm như gió thoảng qua thung lũng khẽ nhắc... [whispering] Thả trôi hết những mỏi mệt theo dòng nước này nhé...",
                    "[calm] Nhịp thở của Lâm chầm chậm hòa cùng tiếng suối dịu dàng cho đến tận sáng tinh mơ."
                )
            ),
            Episode(
                id = "ep_dh_4",
                storyId = "story_dong_ho_cat",
                number = 4,
                title = "Tập 4: Chiếc hộp nhạc bằng đồng sau khung kính",
                durationSeconds = 200,
                paragraphs = listOf(
                    "[calm] Đêm thứ tư, trước khi lật chiếc đồng hồ cát, Lâm tò mò quan sát kỹ phần đế gỗ óc chó dưới ánh đèn ngủ vàng ấm. Anh nhận ra phía đáy gỗ có khắc dòng chữ nhỏ li ti: Tặng người hay thao thức năm một chín tám tám.",
                    "[slow] Khi hạt cát bắt đầu rơi xuống đều đặn, giấc mơ đêm nay đưa anh quay về một căn phòng thư viện cổ kính có lò sưởi đang tí tách củi thông thơm. Trên bàn đọc sách đặt một chiếc hộp nhạc đồng đang phát giai điệu đồng dao êm ả. [pause=0.5]",
                    "[eerie] Một bóng người trẻ tuổi ngồi bên cửa sổ ngắm tuyết rơi lặng lẽ ngoái lại khẽ gật đầu chào anh... [pause=0.8] [whispering] Chiếc đồng hồ này từng giữ cho tôi những đêm đông thật yên... giờ đến lượt cậu gìn giữ nó...",
                    "[calm] Cơn buồn ngủ ngọt ngào phủ xuống đôi mắt, đưa Lâm vào một đêm ngon giấc không mộng mị."
                )
            ),
            Episode(
                id = "ep_dh_5",
                storyId = "story_dong_ho_cat",
                number = 5,
                title = "Tập 5: Bầu trời đầy sao bên hồ sương",
                durationSeconds = 205,
                paragraphs = listOf(
                    "[calm] Cuối tuần trời quang mây, thị trấn sương mù chìm trong không khí tĩnh lặng tuyệt đối của đêm đông phương bắc. Lâm đặt chiếc đồng hồ cát cạnh ly sữa ấm rồi nằm xuống nệm êm.",
                    "[slow] Đêm thứ năm, cát trắng chảy qua cổ thắt thủy tinh lấp lánh dưới ánh trăng non hắt qua khung cửa sổ. Trong mơ, anh đang ngồi trên mũi một chiếc thuyền gỗ nhỏ lững lờ trôi giữa mặt hồ phẳng như tấm gương đen phản chiếu ngàn vạn ngôi sao sáng. [pause=0.5]",
                    "[eerie] Không gian rộng lớn mà vô cùng ấm áp và chở che. Từng vệt sao băng lặng lẽ lướt ngang chân trời như lời chúc ngủ ngon từ vũ trụ... [pause=0.8] [whispering] Đừng lo lắng điều gì nữa... mọi thứ đều đang ở đúng vị trí của nó...",
                    "[calm] Chiếc thuyền nhẹ nhàng cập vào bến cỏ mềm ngay khi hạt cát cuối cùng chạm đáy bình thủy tinh."
                )
            ),
            Episode(
                id = "ep_dh_6",
                storyId = "story_dong_ho_cat",
                number = 6,
                title = "Tập 6: Ngọn hải đăng trên triền cỏ vắng",
                durationSeconds = 200,
                paragraphs = listOf(
                    "[calm] Đêm thứ sáu mưa phùn lất phất gõ nhẹ lên khung kính cửa sổ căn gác nhỏ. Lâm lại xoay ngược chiếc đồng hồ cát quen thuộc như một nghi thức bình yên mỗi tối.",
                    "[slow] Trong giấc ngủ dịu dàng, anh bước lên bậc thang xoắn ốc của một ngọn hải đăng đá trắng đứng sừng sững giữa triền cỏ xanh hướng ra biển đêm êm đềm. [pause=0.5] Ánh đèn lớn trên đỉnh tháp xoay tròn chậm rãi, quét những dải sáng vàng ấm dịu xuống mặt biển lặng.",
                    "[eerie] Tiếng sóng biển vỗ bờ nhịp nhàng vọng lên tận phòng kính trên cao, hòa cùng hơi gió biển mặn mà thanh mát... [pause=0.8] [whispering] Ánh sáng này luôn thức canh giấc ngủ của cậu... cứ yên lòng nghỉ ngơi...",
                    "[calm] Ngồi tựa vào chiếc ghế gỗ nhìn ra chân trời xa thẳm, Lâm ngủ một mạch suốt tám tiếng đồng hồ không hề mộng mị giật mình."
                )
            ),
            Episode(
                id = "ep_dh_7",
                storyId = "story_dong_ho_cat",
                number = 7,
                title = "Tập 7: Khu vườn hoa oải hương cuối thu",
                durationSeconds = 200,
                paragraphs = listOf(
                    "[calm] Đêm thứ bảy, hạt cát trắng trong bình thủy tinh dường như chảy êm và chậm hơn thường lệ một chút, kéo dài cảm giác thư thái lan khắp cơ thể.",
                    "[slow] Giấc mơ đêm nay mở ra một cánh đồng hoa oải hương tím biếc trải dài đến tận chân đồi thoai thoải. Gió nhẹ thổi qua làm từng đợt sóng hoa rì rào đưa hương thơm dịu nhẹ xua tan hết mọi mệt mỏi. [pause=0.5]",
                    "[eerie] Giữa cánh đồng có một chiếc xích đu gỗ treo dưới tán sồi già đang khẽ đung đưa chờ sẵn... [pause=0.8] [whispering] Hít một hơi thật sâu hương cỏ hoa và buông lỏng đôi vai ra nhé...",
                    "[calm] Lâm ngồi xuống chiếc xích đu, lắng nghe tiếng lá sồi xào xạc ru êm giấc ngủ đêm đông."
                )
            ),
            Episode(
                id = "ep_dh_8",
                storyId = "story_dong_ho_cat",
                number = 8,
                title = "Tập 8: Cuộc gặp lại ở tiệm đồ cổ",
                durationSeconds = 205,
                paragraphs = listOf(
                    "[calm] Chiều chủ nhật, Lâm quay lại tiệm đồ cổ dưới dốc thông để hỏi thăm thêm về nguồn gốc chiếc đồng hồ cát kỳ diệu và mua tặng bà chủ tiệm một giỏ cam chín mọng.",
                    "[slow] Bà chủ tiệm mỉm cười kể rằng chiếc đồng hồ ấy là kỷ vật của cha bà — một người thợ làm kính tài hoa — tự tay thổi tặng mẹ bà khi mẹ mắc chứng mất ngủ triền miên năm xưa. Thứ cát trắng bên trong được sàng lọc từ bãi cát thạch anh mịn nhất vùng biển cổ. [pause=0.5]",
                    "[eerie] Đêm thứ tám trở về phòng, khi lật ngược bình cát trắng, Lâm cảm nhận rõ tình cảm gia đình ấm áp lắng đọng trong từng hạt cát óng ánh... [pause=0.8] [whispering] Giữ lấy món quà nhỏ này để chia sẻ bình yên cho những người cần nó...",
                    "[calm] Ánh đèn ngủ vàng dịu nhẹ dần rồi tắt, để lại căn gác nhỏ chìm trong giấc ngủ hiền hòa."
                )
            ),
            Episode(
                id = "ep_dh_9",
                storyId = "story_dong_ho_cat",
                number = 9,
                title = "Tập 9: Đêm tuyết rơi nhẹ trên thị trấn sương",
                durationSeconds = 200,
                paragraphs = listOf(
                    "[calm] Đêm thứ chín giữa tháng Chạp là đêm lạnh nhất mùa đông, những hạt sương giá li ti bám thành hoa văn trắng muốt trên bốn góc kính cửa sổ.",
                    "[slow] Trong căn phòng ấm áp hương gỗ thông, Lâm cuộn mình trong tấm chăn dày và lật ngược chiếc đồng hồ cát lần thứ chín. Cát trắng rơi xuống tạo thành một ngọn đồi nhỏ hoàn mỹ hệt như ngọn đồi tuyết ngoài khung cửa sổ. [pause=0.5]",
                    "[eerie] Giữa khoảng không gian yên tĩnh tuyệt đối của đêm đông, tiếng thở chậm rãi và nhịp tim đều đặn hòa thành bản nhạc êm ái nhất thế gian... [pause=0.8] [whispering] Ngoài kia trời lạnh lắm... nhưng trong giấc mơ này luôn có bếp lửa ấm...",
                    "[calm] Lâm mỉm cười trong giấc ngủ sâu, cảm nhận sự bình yên trọn vẹn lan tỏa đến từng đầu ngón tay."
                )
            ),
            Episode(
                id = "ep_dh_10",
                storyId = "story_dong_ho_cat",
                number = 10,
                title = "Tập 10: Hạt cát cuối cùng chạm đáy bình yên",
                durationSeconds = 210,
                paragraphs = listOf(
                    "[calm] Đêm thứ mười khép lại mùa đông dài bằng bầu trời trong vắt ngàn sao bên ngoài cửa sổ căn gác gỗ.",
                    "[slow] Lâm ngồi ngắm những hạt cát trắng cuối cùng lặng lẽ rơi qua eo thắt thủy tinh, nhận ra rằng phép màu lớn nhất không nằm ở chiếc đồng hồ cổ, mà ở khoảnh khắc ta cho phép bản thân dừng lại mười lăm phút mỗi tối để thả lỏng tâm trí. [pause=0.5]",
                    "[eerie] Khi hạt cát cuối cùng nhẹ nhàng đáp xuống ngọn đồi trắng mịn bên dưới, một âm thanh thật khẽ như tiếng chuông pha lê vang lên trong màn đêm êm ả... [pause=0.8] [whispering] Hết giờ thao thức rồi... chúc bạn ngủ thật ngon và mơ những giấc mơ dịu dàng nhất...",
                    "[calm] Câu chuyện chiếc đồng hồ cát bên cửa sổ mùa đông xin khép lại tại đây. Chúc bạn buông bỏ hết mọi bộn bề ngày dài và chìm vào giấc ngủ thật sâu, thật bình yên."
                )
            )
        )
    )
)
