package com.example.data

import com.example.data.model.ExamQuestion
import com.example.data.model.ExamSection
import com.example.data.model.ExamWritingSpeakingTask
import com.example.data.model.KeyPhrase

object InitialExamEnB1 {
    fun getQuestions(): List<ExamQuestion> = listOf(
        // ==================== READING (PET B1) ====================
        ExamQuestion(
            id = "en_b1_r1",
            language = "EN",
            section = ExamSection.READING,
            contextTitleUa = "Оголошення в бібліотеці",
            passage = "NOTICE: From next Monday, the main reading room closes at 7 p.m. instead of 9 p.m. for painting. Books can still be returned anytime using the drop-box outside the entrance.",
            prompt = "What does the notice tell visitors?",
            options = listOf(
                "The library will be completely closed next week.",
                "The reading room will close earlier than usual.",
                "You cannot return books after 7 p.m.",
                "All books must be returned inside the reading room."
            ),
            correctIndex = 1,
            explanationUa = "У тексті сказано: «closes at 7 p.m. instead of 9 p.m.» — тобто зал зачинятиметься раніше звичайного, а книги можна здати через ящик біля входу."
        ),
        ExamQuestion(
            id = "en_b1_r2",
            language = "EN",
            section = ExamSection.READING,
            contextTitleUa = "Повідомлення від колеги",
            passage = "Hi Sam, I missed the morning train, so I'll reach the office about 25 minutes late. Could you start the meeting with the client without me and share the notes afterwards? Thanks, Maya.",
            prompt = "Why did Maya send this message?",
            options = listOf(
                "To cancel the client meeting completely.",
                "To ask Sam to begin the meeting until she arrives.",
                "To invite Sam to take a later train together.",
                "To explain why she won't come to the office today."
            ),
            correctIndex = 1,
            explanationUa = "Майя просить Сема почати зустріч без неї («start the meeting ... without me»), бо запізнюється на 25 хвилин."
        ),
        ExamQuestion(
            id = "en_b1_r3",
            language = "EN",
            section = ExamSection.READING,
            contextTitleUa = "Реклама мовного клубу",
            passage = "SpeakUp Club meets every Thursday at 18:30 in City Café. Entry is free for students, and everyone else pays £5, which includes one hot drink. No booking is required — just bring your curiosity!",
            prompt = "Which statement about SpeakUp Club is TRUE?",
            options = listOf(
                "You must reserve a seat online before Thursday.",
                "Students pay £5 including a hot drink.",
                "Non-students get a drink included in the £5 fee.",
                "The club meets twice a week."
            ),
            correctIndex = 2,
            explanationUa = "«everyone else pays £5, which includes one hot drink» — усі, крім студентів, платять £5, і напій входить у вартість."
        ),
        ExamQuestion(
            id = "en_b1_r4",
            language = "EN",
            section = ExamSection.READING,
            contextTitleUa = "Коротка стаття про сон",
            passage = "Recent surveys show that people who leave their phones outside the bedroom fall asleep faster and wake up feeling more refreshed. Even turning off notifications an hour before bed can noticeably improve sleep quality.",
            prompt = "What is the main advice in the article?",
            options = listOf(
                "Buy a newer smartphone for better alarms.",
                "Avoid phone distractions before going to sleep.",
                "Always read news on your phone in bed.",
                "Sleep only six hours per night."
            ),
            correctIndex = 1,
            explanationUa = "Головна ідея тексту — обмежити відволікання від телефона перед сном, щоб краще висипатися."
        ),
        ExamQuestion(
            id = "en_b1_r5",
            language = "EN",
            section = ExamSection.READING,
            contextTitleUa = "Лист про курс",
            passage = "Dear Nina, thank you for registering for the Saturday photography workshop. Please remember that cameras are provided, so you don't need to bring one. However, do wear comfortable shoes because we will walk around the old town for two hours.",
            prompt = "What should Nina bring or wear?",
            options = listOf(
                "Her own professional camera.",
                "Comfortable walking shoes.",
                "A laptop for editing photos.",
                "A raincoat and umbrella."
            ),
            correctIndex = 1,
            explanationUa = "Камери надаються на місці («don't need to bring one»), а от зручне взуття («comfortable shoes») обов'язково потрібне для прогулянки."
        ),

        // ==================== LISTENING (TTS B1) ====================
        ExamQuestion(
            id = "en_b1_l1",
            language = "EN",
            section = ExamSection.LISTENING,
            contextTitleUa = "Голосове повідомлення",
            passage = "Hey, it's Ben. I'm outside the cinema now, but there's a huge queue for tickets. I bought two online for the seven thirty show instead, so don't worry about rushing. Meet me near the coffee stand inside.",
            prompt = "What time is the movie they are going to watch?",
            options = listOf("7:00", "7:15", "7:30", "8:00"),
            correctIndex = 2,
            explanationUa = "У повідомленні звучало: «for the seven thirty show» — сеанс о 7:30."
        ),
        ExamQuestion(
            id = "en_b1_l2",
            language = "EN",
            section = ExamSection.LISTENING,
            contextTitleUa = "Оголошення на вокзалі",
            passage = "Attention please. The 10:15 train to Brighton has been delayed by fifteen minutes due to signal problems. It will now depart from platform six instead of platform four.",
            prompt = "Which platform does the train to Brighton leave from now?",
            options = listOf("Platform 4", "Platform 5", "Platform 6", "Platform 15"),
            correctIndex = 2,
            explanationUa = "Поїзд перенесено на шосту платформу: «from platform six instead of platform four»."
        ),
        ExamQuestion(
            id = "en_b1_l3",
            language = "EN",
            section = ExamSection.LISTENING,
            contextTitleUa = "Прогноз погоди по радіо",
            passage = "Tomorrow morning will be bright and sunny across the coast, making it ideal for outdoor sports. However, expect heavy rain by late afternoon, so make sure to carry an umbrella if you're heading home after five.",
            prompt = "When will it probably rain tomorrow?",
            options = listOf(
                "Early in the morning.",
                "Around midday.",
                "Late in the afternoon.",
                "Only during the night."
            ),
            correctIndex = 2,
            explanationUa = "«heavy rain by late afternoon» — сильний дощ очікується пізно вдень (ближче до вечора)."
        ),
        ExamQuestion(
            id = "en_b1_l4",
            language = "EN",
            section = ExamSection.LISTENING,
            contextTitleUa = "Розмова про покупку",
            passage = "I wanted to buy the blue jacket because it was twenty percent off, but they didn't have my size left. In the end, I picked the green one at full price — it actually fits much better.",
            prompt = "Which jacket did the speaker buy?",
            options = listOf(
                "The blue jacket on sale.",
                "The green jacket at full price.",
                "Both jackets.",
                "Neither jacket."
            ),
            correctIndex = 1,
            explanationUa = "Мовець хотів синю зі знижкою, але не було розміру, тому взяв зелену за повну ціну («the green one at full price»)."
        ),

        // ==================== GRAMMAR / USE OF ENGLISH ====================
        ExamQuestion(
            id = "en_b1_g1",
            language = "EN",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Present Perfect vs Past Simple",
            passage = "Choose the best option to complete the sentence.",
            prompt = "I ___ in London for two years before I moved to Berlin in 2023.",
            options = listOf("have lived", "lived", "am living", "will live"),
            correctIndex = 1,
            explanationUa = "Дія повністю завершилася в минулому («before I moved ... in 2023»), тому потрібен Past Simple — «lived»."
        ),
        ExamQuestion(
            id = "en_b1_g2",
            language = "EN",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "First Conditional",
            passage = "Choose the best option to complete the sentence.",
            prompt = "If it ___ tomorrow, we will cancel the picnic and visit the museum instead.",
            options = listOf("rains", "will rain", "rained", "is rained"),
            correctIndex = 0,
            explanationUa = "У першому типі умовних речень (First Conditional) після «if» вживаємо Present Simple («rains»), а в головній частині — «will»."
        ),
        ExamQuestion(
            id = "en_b1_g3",
            language = "EN",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Passive Voice",
            passage = "Choose the best option to complete the sentence.",
            prompt = "This bridge ___ more than a hundred years ago.",
            options = listOf("builds", "was built", "has built", "is building"),
            correctIndex = 1,
            explanationUa = "Міст не будував сам себе, а «був збудований» у минулому → Past Simple Passive: «was built»."
        ),
        ExamQuestion(
            id = "en_b1_g4",
            language = "EN",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Second Conditional",
            passage = "Choose the best option to complete the sentence.",
            prompt = "If I ___ more free time, I would learn to play the guitar.",
            options = listOf("have", "had", "will have", "having"),
            correctIndex = 1,
            explanationUa = "У Second Conditional (уявна ситуація в теперішньому): If + Past Simple («had»), ... would + дієслово."
        ),
        ExamQuestion(
            id = "en_b1_g5",
            language = "EN",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Modal Verbs",
            passage = "Choose the best option to complete the sentence.",
            prompt = "You ___ wear a tie at our office — casual clothes are completely fine.",
            options = listOf("mustn't", "don't have to", "can't", "shouldn't"),
            correctIndex = 1,
            explanationUa = "«don't have to» = не обов'язково (немає потреби). «mustn't» означає сувору заборону!"
        ),
        ExamQuestion(
            id = "en_b1_g6",
            language = "EN",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Gerund vs Infinitive",
            passage = "Choose the best option to complete the sentence.",
            prompt = "She is really looking forward to ___ her cousins next weekend.",
            options = listOf("see", "to see", "seeing", "saw"),
            correctIndex = 2,
            explanationUa = "Після виразу «look forward to» завжди ставиться герундій (-ing) → «seeing»."
        ),
        ExamQuestion(
            id = "en_b1_g7",
            language = "EN",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Relative Pronouns",
            passage = "Choose the best option to complete the sentence.",
            prompt = "That's the café ___ we first met three years ago.",
            options = listOf("who", "which", "where", "whose"),
            correctIndex = 2,
            explanationUa = "Для місця (кав'ярня, «у якій» ми зустрілися) використовується відносний займенник «where»."
        ),
        ExamQuestion(
            id = "en_b1_g8",
            language = "EN",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Connectors",
            passage = "Choose the best option to complete the sentence.",
            prompt = "___ he studied very hard, he felt nervous before the exam.",
            options = listOf("Because", "Although", "During", "Despite"),
            correctIndex = 1,
            explanationUa = "«Although» (хоча) вводить підрядне речення з підметом і присудком («he studied»); «Despite» вимагає іменника або -ing."
        )
    )

    fun getWritingSpeakingTasks(): List<ExamWritingSpeakingTask> = listOf(
        ExamWritingSpeakingTask(
            id = "en_b1_w1",
            language = "EN",
            isSpeaking = false,
            titleUa = "Лист другу про переїзд",
            examLabel = "PET Writing • Email",
            scenarioUa = "Ваш друг Алекс написав, що ви скоро переїжджаєте в нову квартиру. Напишіть відповідь (~100 слів).",
            checklistUa = listOf(
                "Подякуйте за повідомлення та розкажіть, де розташована нова квартира.",
                "Опишіть, що вам найбільше подобається в новому житлі.",
                "Попросіть поради щодо меблів або району.",
                "Запросіть Алекса в гості на конкретні вихідні."
            ),
            usefulPhrases = listOf(
                KeyPhrase("Thanks for your message!", "Дякую за твоє повідомлення!"),
                KeyPhrase("What I love most is...", "Найбільше мені подобається..."),
                KeyPhrase("Why don't you come over next Saturday?", "Чому б тобі не завітати наступної суботи?"),
                KeyPhrase("Looking forward to hearing from you!", "З нетерпінням чекаю на відповідь!")
            ),
            modelAnswer = "Hi Alex,\n\nThanks so much for your message! Yes, I finally moved into my new flat near the city park last weekend. It's smaller than my old place, but what I love most is the bright living room and the big balcony.\n\nSince you know this area well, could you recommend a good local café or a cheap furniture shop nearby? I still need a desk for working from home.\n\nWhy don't you come over next Saturday afternoon? I'll make coffee and show you around!\n\nBest wishes,\nOlena",
            modelTranslationUa = "Привіт, Алексе! Дуже дякую за повідомлення! Так, минулих вихідних я нарешті переїхала до нової квартири біля міського парку. Вона менша за попередню, але найбільше мені подобаються світла вітальня та великий балкон. Оскільки ти добре знаєш цей район, чи міг би ти порадити хорошу місцеву кав'ярню або недорогий меблевий магазин? Мені ще потрібен стіл для роботи з дому. Чому б тобі не завітати наступної суботи вдень? Зроблю каву та все покажу! Усього найкращого, Олена."
        ),
        ExamWritingSpeakingTask(
            id = "en_b1_w2",
            language = "EN",
            isSpeaking = false,
            titleUa = "Коротке есе: робота онлайн чи в офісі",
            examLabel = "PET Writing • Article",
            scenarioUa = "Напишіть короткий допис (~100 слів) для студентського блогу про переваги та недоліки дистанційної роботи або навчання.",
            checklistUa = listOf(
                "Почніть із цікавого речення або питання до читача.",
                "Назвіть щонайменше 1 перевагу навчання/роботи з дому.",
                "Назвіть щонайменше 1 недолік.",
                "Зробіть короткий висновок про власний вибір."
            ),
            usefulPhrases = listOf(
                KeyPhrase("On the one hand...", "З одного боку..."),
                KeyPhrase("On the other hand...", "З іншого боку..."),
                KeyPhrase("In my opinion...", "На мою думку..."),
                KeyPhrase("All things considered...", "Зважаючи на все...")
            ),
            modelAnswer = "Do you prefer studying from home or in a classroom? Nowadays, online learning has become extremely popular.\n\nOn the one hand, working from home saves a lot of time and money because you don't need to commute. You can also organize your schedule more flexibly.\n\nOn the other hand, it can sometimes feel lonely, and it is easy to get distracted by household tasks.\n\nAll things considered, I believe a mix of both options works best: online days for focused reading and office days for teamwork and real communication.",
            modelTranslationUa = "Ви віддаєте перевагу навчанню вдома чи в класі? Сьогодні онлайн-навчання стало дуже популярним. З одного боку, робота з дому економить багато часу та грошей, бо не потрібно їздити на дорогу. Також можна гнучкіше планувати свій графік. З іншого боку, інколи може бути самотньо і легко відволіктися на домашні справи. Зважаючи на все, я вважаю, що поєднання обох варіантів працює найкраще."
        ),
        ExamWritingSpeakingTask(
            id = "en_b1_s1",
            language = "EN",
            isSpeaking = true,
            titleUa = "Монолог: здоровий спосіб життя",
            examLabel = "B1 Speaking • Long Turn",
            scenarioUa = "Розкажіть протягом 1–2 хвилин, що ви робите, щоб залишатися здоровим та бадьорим.",
            checklistUa = listOf(
                "Згадайте вашу фізичну активність або спорт.",
                "Розкажіть про харчування та режим сну.",
                "Поясніть, що найважче підтримувати регулярно.",
                "Використайте щонайменше два слова-зв'язки (however, besides, for example)."
            ),
            usefulPhrases = listOf(
                KeyPhrase("To stay healthy, I try to...", "Щоб залишатися здоровим, я намагаюся..."),
                KeyPhrase("For example, every morning...", "Наприклад, щоранку..."),
                KeyPhrase("However, it's sometimes hard to...", "Проте інколи важко..."),
                KeyPhrase("Overall, I feel much better when...", "Загалом я почуваюся значно краще, коли...")
            ),
            modelAnswer = "To stay healthy, I try to keep a balanced daily routine. For example, I walk for at least thirty minutes every morning and do stretching exercises three times a week. I also drink plenty of water and try to cook fresh meals at home instead of ordering fast food. However, it's sometimes hard to go to bed early when I have a lot of work or want to watch a series. Overall, I feel much more energetic when I get eight hours of sleep and spend time outdoors.",
            modelTranslationUa = "Щоб залишатися здоровим, я намагаюся дотримуватися збалансованого розпорядку дня. Наприклад, я гуляю щонайменше 30 хвилин щоранку і роблю розтяжку тричі на тиждень. Я також п'ю достатньо води й намагаюся готувати свіжі страви вдома. Проте інколи важко лягти рано, коли багато роботи. Загалом я почуваюся значно енергійніше, коли сплю 8 годин і буваю на свіжому повітрі."
        ),
        ExamWritingSpeakingTask(
            id = "en_b1_s2",
            language = "EN",
            isSpeaking = true,
            titleUa = "Спільне планування подарунка",
            examLabel = "PET Speaking • Discussion",
            scenarioUa = "Ваш спільний друг святкує день народження. Обговоріть 3 ідеї подарунка та оберіть найкращий.",
            checklistUa = listOf(
                "Запропонуйте ідею (наприклад, книжка, сертифікат або настільна гра).",
                "Ввічливо не погодьтеся з однією ідеєю та поясніть чому.",
                "Підтримайте іншу ідею аргументом.",
                "Прийдіть до спільного рішення."
            ),
            usefulPhrases = listOf(
                KeyPhrase("What do you think about buying...?", "Що ти думаєш про те, щоб купити...?"),
                KeyPhrase("That's a great idea, because...", "Це чудова ідея, тому що..."),
                KeyPhrase("I'm not sure about that, maybe...", "Я не впевнений щодо цього, можливо..."),
                KeyPhrase("So, shall we go with...?", "Отже, зупинимося на...?")
            ),
            modelAnswer = "What do you think about buying a board game for Mark's birthday? He loves inviting friends over on weekends, so we could all play it together. Buying a sweater might be risky because we're not sure about his exact size or favorite color. A gift card for a bookstore is nice too, though a board game feels more personal and fun. So, shall we go with the strategy game and add a nice birthday card from both of us?",
            modelTranslationUa = "Що ти думаєш про те, щоб купити настільну гру на день народження Марка? Він любить запрошувати друзів на вихідних, тож ми всі могли б грати разом. Купувати светр ризиковано, бо ми не знаємо точного розміру. Подарунковий сертифікат у книгарню теж непогано, але гра здається більш особистою та веселою. Тож зупинимося на стратегічній грі та додамо листівку від нас обох?"
        )
    )
}
