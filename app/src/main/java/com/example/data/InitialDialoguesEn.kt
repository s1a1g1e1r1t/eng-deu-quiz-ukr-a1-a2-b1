package com.example.data

import com.example.data.model.DialogueChallenge
import com.example.data.model.DialogueChoice
import com.example.data.model.DialogueLine
import com.example.data.model.KeyPhrase
import com.example.data.model.MiniDialogue

object InitialDialoguesEn {
    fun getDialogues(): List<MiniDialogue> = listOf(
        // ==================== EN A1 ====================
        MiniDialogue(
            id = "en_a1_cafe",
            language = "EN",
            level = "A1",
            titleUa = "У кав'ярні",
            categoryUa = "Їжа та напої",
            emoji = "☕",
            situationUa = "Ви зайшли до затишної кав'ярні вранці та хочете замовити каву й круасан.",
            goalUa = "Ввічливо зробити замовлення та оплатити карткою.",
            keyPhrases = listOf(
                KeyPhrase("I'd like a..., please.", "Я хотів би / хотіла б..., будь ласка."),
                KeyPhrase("To stay or to go?", "Тут чи з собою?"),
                KeyPhrase("Can I pay by card?", "Чи можна оплатити карткою?"),
                KeyPhrase("How much is it?", "Скільки це коштує?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Barista",
                    speakerRoleUa = "Бариста",
                    isUserTurn = false,
                    text = "Good morning! What can I get for you?",
                    translationUa = "Доброго ранку! Що я можу для вас приготувати?",
                    noteUa = "Розмовна фраза замість формального \"What do you want?\"."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Hi! I'd like a cappuccino and a croissant, please.",
                    translationUa = "Привіт! Я хотів би капучино та круасан, будь ласка.",
                    noteUa = "I'd like = I would like — найввічливіший спосіб замовляти."
                ),
                DialogueLine(
                    speaker = "Barista",
                    speakerRoleUa = "Бариста",
                    isUserTurn = false,
                    text = "Sure! Is that for here or to go?",
                    translationUa = "Звісно! Це тут чи з собою?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "To go, please. Can I pay by card?",
                    translationUa = "З собою, будь ласка. Чи можна оплатити карткою?"
                ),
                DialogueLine(
                    speaker = "Barista",
                    speakerRoleUa = "Бариста",
                    isUserTurn = false,
                    text = "Yes, of course. That's six fifty. Tap here, please.",
                    translationUa = "Так, звичайно. Це шість п'ятдесят. Прикладіть тут, будь ласка.",
                    noteUa = "Ціну часто називають коротко: \"six fifty\" замість \"six dollars and fifty cents\"."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Thank you! Have a nice day!",
                    translationUa = "Дякую! Гарного дня!"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Бариста запитує: \"For here or to go?\". Ви хочете випити каву в кав'ярні. Що відповісти?",
                choices = listOf(
                    DialogueChoice(
                        text = "For here, please.",
                        translationUa = "Тут, будь ласка.",
                        isBest = true,
                        feedbackUa = "Чудово! \"For here\" означає, що ви залишаєтеся в закладі."
                    ),
                    DialogueChoice(
                        text = "I want coffee now.",
                        translationUa = "Я хочу каву зараз.",
                        isBest = false,
                        feedbackUa = "Звучить занадто різко і не відповідає на запитання про місце."
                    ),
                    DialogueChoice(
                        text = "No, thank you.",
                        translationUa = "Ні, дякую.",
                        isBest = false,
                        feedbackUa = "Така відповідь не підходить для вибору з двох варіантів."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "en_a1_meeting",
            language = "EN",
            level = "A1",
            titleUa = "Нове знайомство",
            categoryUa = "Спілкування",
            emoji = "👋",
            situationUa = "На мовних курсах до вас підходить новий одногрупник, щоб познайомитися.",
            goalUa = "Назвати своє ім'я, країну та коротко розповісти про себе.",
            keyPhrases = listOf(
                KeyPhrase("Nice to meet you!", "Приємно познайомитися!"),
                KeyPhrase("Where are you from?", "Звідки ти?"),
                KeyPhrase("I live in...", "Я живу в..."),
                KeyPhrase("What do you do?", "Чим ти займаєшся? (про професію)")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Tom",
                    speakerRoleUa = "Том",
                    isUserTurn = false,
                    text = "Hello! I'm Tom. What's your name?",
                    translationUa = "Привіт! Я Том. Як тебе звати?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Hi, Tom! My name is Olena. Nice to meet you!",
                    translationUa = "Привіт, Томе! Мене звати Олена. Приємно познайомитися!"
                ),
                DialogueLine(
                    speaker = "Tom",
                    speakerRoleUa = "Том",
                    isUserTurn = false,
                    text = "Nice to meet you too! Where are you from?",
                    translationUa = "Мені теж приємно! Звідки ти?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "I'm from Ukraine, from Lviv. And you?",
                    translationUa = "Я з України, зі Львова. А ти?",
                    noteUa = "Після \"from\" для країн і міст не ставимо артикль (крім the USA, the UK)."
                ),
                DialogueLine(
                    speaker = "Tom",
                    speakerRoleUa = "Том",
                    isUserTurn = false,
                    text = "I'm from Canada. I'm a designer. What do you do?",
                    translationUa = "Я з Канади. Я дизайнер. А ким ти працюєш?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "I'm a student. I'm happy to be in this class!",
                    translationUa = "Я студентка. Я рада бути в цій групі!"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Новий знайомий каже: \"Nice to meet you!\". Як природно відповісти?",
                choices = listOf(
                    DialogueChoice(
                        text = "I'm fine, thanks.",
                        translationUa = "У мене все добре, дякую.",
                        isBest = false,
                        feedbackUa = "Цю фразу кажуть у відповідь на \"How are you?\"."
                    ),
                    DialogueChoice(
                        text = "Nice to meet you too!",
                        translationUa = "Мені теж приємно познайомитися!",
                        isBest = true,
                        feedbackUa = "Точно! Слово \"too\" у кінці додає значення \"теж\"."
                    ),
                    DialogueChoice(
                        text = "See you tomorrow.",
                        translationUa = "Побачимося завтра.",
                        isBest = false,
                        feedbackUa = "Це фраза для прощання, а не для знайомства."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "en_a1_shop",
            language = "EN",
            level = "A1",
            titleUa = "У магазині одягу",
            categoryUa = "Покупки",
            emoji = "🛍️",
            situationUa = "Вам сподобалася куртка в магазині, але ви хочете дізнатися ціну та інший розмір.",
            goalUa = "Запитати про розмір, примірочну та вартість.",
            keyPhrases = listOf(
                KeyPhrase("Can I help you?", "Можу я вам допомогти?"),
                KeyPhrase("Do you have this in medium?", "Чи є це в розмірі M?"),
                KeyPhrase("Where is the fitting room?", "Де примірочна?"),
                KeyPhrase("I'll take it.", "Я беру це.")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Assistant",
                    speakerRoleUa = "Продавець",
                    isUserTurn = false,
                    text = "Hello! Can I help you find something?",
                    translationUa = "Вітаю! Чи можу я допомогти вам щось знайти?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Yes, please. Do you have this jacket in medium?",
                    translationUa = "Так, будь ласка. Чи є ця куртка в розмірі M?",
                    noteUa = "Розміри одягу: small (S), medium (M), large (L)."
                ),
                DialogueLine(
                    speaker = "Assistant",
                    speakerRoleUa = "Продавець",
                    isUserTurn = false,
                    text = "Let me check. Yes, here you are! Would you like to try it on?",
                    translationUa = "Дайте перевірю. Так, ось тримайте! Хочете приміряти?",
                    noteUa = "\"Try on\" — фразове дієслово \"приміряти одяг\"."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Yes! Where is the fitting room? And how much is it?",
                    translationUa = "Так! Де примірочна? І скільки вона коштує?"
                ),
                DialogueLine(
                    speaker = "Assistant",
                    speakerRoleUa = "Продавець",
                    isUserTurn = false,
                    text = "It's over there on the left. The jacket is forty-five pounds.",
                    translationUa = "Вона там ліворуч. Куртка коштує сорок п'ять фунтів."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Great, thank you very much!",
                    translationUa = "Чудово, дуже дякую!"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Ви приміряли футболку і вона ідеально підійшла. Як сказати, що купуєте її?",
                choices = listOf(
                    DialogueChoice(
                        text = "I'll take it.",
                        translationUa = "Я беру її.",
                        isBest = true,
                        feedbackUa = "Саме так! Найприродніша фраза для покупки."
                    ),
                    DialogueChoice(
                        text = "It's too big.",
                        translationUa = "Вона завелика.",
                        isBest = false,
                        feedbackUa = "Це означає, що розмір не підійшов."
                    ),
                    DialogueChoice(
                        text = "Where is the exit?",
                        translationUa = "Де вихід?",
                        isBest = false,
                        feedbackUa = "Ви просто запитаєте про вихід з магазину."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "en_a1_directions",
            language = "EN",
            level = "A1",
            titleUa = "Як пройти до вокзалу?",
            categoryUa = "Подорожі",
            emoji = "🗺️",
            situationUa = "Ви загубилися в незнайомому місті та питаєте дорогу до залізничного вокзалу.",
            goalUa = "Ввічливо зупинити перехожого та зрозуміти базовий маршрут.",
            keyPhrases = listOf(
                KeyPhrase("Excuse me, where is...?", "Вибачте, де знаходиться...?"),
                KeyPhrase("Go straight on.", "Ідіть прямо."),
                KeyPhrase("Turn left / right.", "Поверніть ліворуч / праворуч."),
                KeyPhrase("Is it far from here?", "Це далеко звідси?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Excuse me, where is the train station?",
                    translationUa = "Вибачте, де знаходиться залізничний вокзал?",
                    noteUa = "Використовуйте \"Excuse me\", щоб привернути увагу незнайомця."
                ),
                DialogueLine(
                    speaker = "Local",
                    speakerRoleUa = "Перехожий",
                    isUserTurn = false,
                    text = "Go straight on for two minutes, then turn right at the bank.",
                    translationUa = "Ідіть прямо дві хвилини, потім поверніть праворуч біля банку."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Is it far from here?",
                    translationUa = "Це далеко звідси?"
                ),
                DialogueLine(
                    speaker = "Local",
                    speakerRoleUa = "Перехожий",
                    isUserTurn = false,
                    text = "No, it's only five minutes on foot. It's next to the park.",
                    translationUa = "Ні, лише п'ять хвилин пішки. Він поруч із парком.",
                    noteUa = "\"On foot\" — пішки, \"by bus / by train\" — автобусом / поїздом."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Oh, that's easy! Thank you so much for your help.",
                    translationUa = "О, це просто! Велике дякую за допомогу."
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Вам потрібно ввічливо звернутися до незнайомця на вулиці. З чого почати?",
                choices = listOf(
                    DialogueChoice(
                        text = "I'm sorry, listen to me.",
                        translationUa = "Вибачте, послухайте мене.",
                        isBest = false,
                        feedbackUa = "\"I'm sorry\" кажуть, коли вже зробили помилку або завдали незручностей."
                    ),
                    DialogueChoice(
                        text = "Excuse me, can you help me?",
                        translationUa = "Перепрошую, ви можете мені допомогти?",
                        isBest = true,
                        feedbackUa = "Ідеально! \"Excuse me\" — стандартне ввічливе звертання."
                    ),
                    DialogueChoice(
                        text = "Tell me the station.",
                        translationUa = "Скажи мені вокзал.",
                        isBest = false,
                        feedbackUa = "Звучить занадто наказово та граматично некоректно."
                    )
                )
            )
        ),

        // ==================== EN A2 ====================
        MiniDialogue(
            id = "en_a2_hotel",
            language = "EN",
            level = "A2",
            titleUa = "Заселення в готель",
            categoryUa = "Подорожі",
            emoji = "🏨",
            situationUa = "Ви приїхали до готелю ввечері та реєструєтеся на стійці рецепції.",
            goalUa = "Підтвердити бронювання, дізнатися час сніданку та пароль до Wi-Fi.",
            keyPhrases = listOf(
                KeyPhrase("I have a reservation under...", "У мене бронювання на ім'я..."),
                KeyPhrase("Is breakfast included?", "Чи включений сніданок?"),
                KeyPhrase("What time is check-out?", "О котрій виселення?"),
                KeyPhrase("Could I have the Wi-Fi password?", "Чи можна пароль від Wi-Fi?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Receptionist",
                    speakerRoleUa = "Адміністратор",
                    isUserTurn = false,
                    text = "Good evening! Welcome to Park Hotel. How can I help you?",
                    translationUa = "Доброго вечора! Ласкаво просимо до готелю Park. Чим можу допомогти?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Hello! I have a reservation for two nights under the name Kovalenko.",
                    translationUa = "Вітаю! У мене бронювання на дві ночі на прізвище Коваленко.",
                    noteUa = "З прізвищами та бронюванням вживається прийменник \"under\"."
                ),
                DialogueLine(
                    speaker = "Receptionist",
                    speakerRoleUa = "Адміністратор",
                    isUserTurn = false,
                    text = "Let me check. Yes, a double room with breakfast included. May I see your passport?",
                    translationUa = "Перевірю. Так, двомісний номер зі сніданком. Можна ваш паспорт?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Here you go. What time is breakfast served, and what's the Wi-Fi password?",
                    translationUa = "Ось, будь ласка. О котрій подають сніданок і який пароль від Wi-Fi?"
                ),
                DialogueLine(
                    speaker = "Receptionist",
                    speakerRoleUa = "Адміністратор",
                    isUserTurn = false,
                    text = "Breakfast is from seven to ten. Here is your key card for room 308. The Wi-Fi code is written inside.",
                    translationUa = "Сніданок з сьомої до десятої. Ось ваша ключ-карта від номера 308. Пароль написаний усередині."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "That's great, and check-out is at eleven, right? Thank you!",
                    translationUa = "Чудово, а виселення об одинадцятій, так? Дякую!"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Як ввічливо запитати, чи входить сніданок у вартість номера?",
                choices = listOf(
                    DialogueChoice(
                        text = "Is breakfast included?",
                        translationUa = "Сніданок включений?",
                        isBest = true,
                        feedbackUa = "Точна і лаконічна готельна фраза!"
                    ),
                    DialogueChoice(
                        text = "Where do I buy food?",
                        translationUa = "Де я можу купити їжу?",
                        isBest = false,
                        feedbackUa = "Це питання про магазин або кафе, а не про тариф номера."
                    ),
                    DialogueChoice(
                        text = "I eat morning now.",
                        translationUa = "Я їм ранок зараз.",
                        isBest = false,
                        feedbackUa = "Граматично неправильна фраза."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "en_a2_doctor",
            language = "EN",
            level = "A2",
            titleUa = "На прийомі у лікаря",
            categoryUa = "Здоров'я",
            emoji = "🩺",
            situationUa = "У вас другий день болить горло і піднялася невелика температура.",
            goalUa = "Описати симптоми та зрозуміти рекомендації щодо ліків.",
            keyPhrases = listOf(
                KeyPhrase("I have a sore throat.", "У мене болить горло."),
                KeyPhrase("How long have you felt like this?", "Як довго ви так почуваєтеся?"),
                KeyPhrase("Take these tablets twice a day.", "Приймайте ці таблетки двічі на день."),
                KeyPhrase("Get plenty of rest.", "Більше відпочивайте.")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Doctor",
                    speakerRoleUa = "Лікар",
                    isUserTurn = false,
                    text = "Hello! What seems to be the problem today?",
                    translationUa = "Вітаю! На що ви сьогодні скаржитеся?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "I have a sore throat, a headache, and a slight fever.",
                    translationUa = "У мене болить горло, головний біль і невелика температура.",
                    noteUa = "Зверніть увагу на артикль \"a\" з симптомами: a headache, a fever, a cold."
                ),
                DialogueLine(
                    speaker = "Doctor",
                    speakerRoleUa = "Лікар",
                    isUserTurn = false,
                    text = "How long have you had these symptoms?",
                    translationUa = "Як довго у вас ці симптоми?",
                    noteUa = "Present Perfect (have had) показує дію, що почалася в минулому і триває зараз."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Since yesterday evening. I didn't sleep very well.",
                    translationUa = "З учорашнього вечора. Я не дуже добре спав."
                ),
                DialogueLine(
                    speaker = "Doctor",
                    speakerRoleUa = "Лікар",
                    isUserTurn = false,
                    text = "It looks like a mild cold. Drink warm tea, get plenty of rest, and take these tablets twice a day after meals.",
                    translationUa = "Схоже на легку застуду. Пийте теплий чай, відпочивайте та приймайте ці таблетки двічі на день після їжі."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Thank you, doctor. Should I come back if it gets worse?",
                    translationUa = "Дякую, лікарю. Чи варто мені повернутися, якщо стане гірше?"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Лікар питає: \"How long have you had this cough?\". Яка відповідь граматично найкраща?",
                choices = listOf(
                    DialogueChoice(
                        text = "For three days.",
                        translationUa = "Уже три дні.",
                        isBest = true,
                        feedbackUa = "Відмінно! \"For\" використовується з тривалістю часу (three days, two weeks)."
                    ),
                    DialogueChoice(
                        text = "Yesterday ago.",
                        translationUa = "Вчора тому.",
                        isBest = false,
                        feedbackUa = "Так не кажуть — потрібно або \"since yesterday\", або \"for two days\"."
                    ),
                    DialogueChoice(
                        text = "Tomorrow morning.",
                        translationUa = "Завтра вранці.",
                        isBest = false,
                        feedbackUa = "Це майбутній час, а не тривалість симптому."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "en_a2_restaurant",
            language = "EN",
            level = "A2",
            titleUa = "Вечеря в ресторані",
            categoryUa = "Їжа та напої",
            emoji = "🍽️",
            situationUa = "Ви з другом прийшли повечеряти у популярний ресторан у центрі міста.",
            goalUa = "Попросити столик, уточнити склад страви та попросити рахунок.",
            keyPhrases = listOf(
                KeyPhrase("A table for two, please.", "Столик на двох, будь ласка."),
                KeyPhrase("What do you recommend?", "Що ви порекомендуєте?"),
                KeyPhrase("Does this dish contain nuts?", "Чи містить ця страва горіхи?"),
                KeyPhrase("Could we have the bill, please?", "Чи можна нам рахунок, будь ласка?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Waiter",
                    speakerRoleUa = "Офіціант",
                    isUserTurn = false,
                    text = "Good evening! Have you booked a table?",
                    translationUa = "Доброго вечора! Ви бронювали столик?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "No, sorry. Do you have a table for two near the window?",
                    translationUa = "Ні, вибачте. Чи є у вас столик на двох біля вікна?"
                ),
                DialogueLine(
                    speaker = "Waiter",
                    speakerRoleUa = "Офіціант",
                    isUserTurn = false,
                    text = "Yes, follow me, please. Are you ready to order drinks?",
                    translationUa = "Так, пройдіть за мною, будь ласка. Готові замовити напої?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Still water for both of us. Also, what do you recommend as a main course?",
                    translationUa = "Негазовану воду для нас обох. І що ви порадите на основну страву?",
                    noteUa = "\"Still water\" — негазована вода, \"sparkling water\" — газована."
                ),
                DialogueLine(
                    speaker = "Waiter",
                    speakerRoleUa = "Офіціант",
                    isUserTurn = false,
                    text = "Our grilled salmon is very popular tonight. It comes with roasted vegetables.",
                    translationUa = "Наш лосось на грилі сьогодні дуже популярний. Він подається з печеними овочами."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Sounds delicious! We'll take two portions, please.",
                    translationUa = "Звучить смачно! Візьмемо дві порції, будь ласка."
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Після вечері ви хочете розрахуватися. Як ввічливо попросити рахунок?",
                choices = listOf(
                    DialogueChoice(
                        text = "Give me the price paper.",
                        translationUa = "Дай мені папір із ціною.",
                        isBest = false,
                        feedbackUa = "Неприродний буквальний переклад."
                    ),
                    DialogueChoice(
                        text = "Could we have the bill, please?",
                        translationUa = "Чи могли б ми отримати рахунок, будь ласка?",
                        isBest = true,
                        feedbackUa = "Чудово! У США також часто кажуть \"the check\" замість \"the bill\"."
                    ),
                    DialogueChoice(
                        text = "Are you open?",
                        translationUa = "Ви відкриті?",
                        isBest = false,
                        feedbackUa = "Цим питають про графік роботи."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "en_a2_weekend",
            language = "EN",
            level = "A2",
            titleUa = "Плани на вихідні",
            categoryUa = "Спілкування",
            emoji = "🎬",
            situationUa = "Ви переписуєтеся з другом, щоб домовитися про зустріч у суботу.",
            goalUa = "Запропонувати активність, погодити час та місце зустрічі.",
            keyPhrases = listOf(
                KeyPhrase("Are you free this Saturday?", "Ти вільний у цю суботу?"),
                KeyPhrase("How about going to...?", "Як щодо того, щоб піти в...?"),
                KeyPhrase("Sounds good to me!", "Мені підходить!"),
                KeyPhrase("Let's meet at...", "Давай зустрінемося о...")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Alex",
                    speakerRoleUa = "Алекс",
                    isUserTurn = false,
                    text = "Hey! Are you doing anything special this weekend?",
                    translationUa = "Привіт! Ти плануєш щось особливе на ці вихідні?",
                    noteUa = "Present Continuous (are you doing) використовується для запланованого майбутнього."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Not really. I'm free on Saturday afternoon. Why?",
                    translationUa = "Та нічого особливого. Я вільний у суботу вдень. А що?"
                ),
                DialogueLine(
                    speaker = "Alex",
                    speakerRoleUa = "Алекс",
                    isUserTurn = false,
                    text = "How about going to the new photography exhibition downtown?",
                    translationUa = "Як щодо того, щоб піти на нову фотовиставку в центрі?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Sounds great! Maybe we can grab a coffee afterwards.",
                    translationUa = "Звучить чудово! Можливо, потім вип'ємо кави.",
                    noteUa = "\"Grab a coffee\" — дуже живий розмовний вираз \"перекусити / випити кави\"."
                ),
                DialogueLine(
                    speaker = "Alex",
                    speakerRoleUa = "Алекс",
                    isUserTurn = false,
                    text = "Perfect! Let's meet at the metro exit at two o'clock.",
                    translationUa = "Ідеально! Давай зустрінемося біля виходу з метро о другій годині."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Deal! See you on Saturday!",
                    translationUa = "Домовились! До зустрічі в суботу!"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Завершіть фразу: \"How about ___ to the cinema tonight?\"",
                choices = listOf(
                    DialogueChoice(
                        text = "going",
                        translationUa = "піти (герундій)",
                        isBest = true,
                        feedbackUa = "Правильно! Після \"How about\" завжди йде дієслово з закінченням -ing."
                    ),
                    DialogueChoice(
                        text = "to go",
                        translationUa = "піти (інфінітив)",
                        isBest = false,
                        feedbackUa = "Після прийменника \"about\" інфінітив з \"to\" не ставиться."
                    ),
                    DialogueChoice(
                        text = "went",
                        translationUa = "ходив (минулий час)",
                        isBest = false,
                        feedbackUa = "Ми пропонуємо план на майбутнє, а не розповідаємо про минуле."
                    )
                )
            )
        ),

        // ==================== EN B1 ====================
        MiniDialogue(
            id = "en_b1_interview",
            language = "EN",
            level = "B1",
            titleUa = "Співбесіда на роботу",
            categoryUa = "Робота",
            emoji = "💼",
            situationUa = "Ви проходите онлайн-співбесіду на позицію проєктного координатора.",
            goalUa = "Впевнено описати свій досвід, сильні сторони та поставити запитання рекрутеру.",
            keyPhrases = listOf(
                KeyPhrase("I have three years of experience in...", "Я маю три роки досвіду в..."),
                KeyPhrase("My biggest strength is...", "Моя головна сильна сторона — це..."),
                KeyPhrase("I'm used to working under pressure.", "Я звик працювати в умовах стресу."),
                KeyPhrase("Could you tell me more about the team?", "Чи могли б ви розповісти більше про команду?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Recruiter",
                    speakerRoleUa = "Рекрутер",
                    isUserTurn = false,
                    text = "Thanks for joining us today. Could you tell me a bit about your background?",
                    translationUa = "Дякуємо, що приєдналися сьогодні. Чи могли б ви розповісти трохи про свій досвід?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Of course. For the past three years, I've been managing small marketing projects and coordinating remote teams.",
                    translationUa = "Звісно. Останні три роки я керував невеликими маркетинговими проєктами та координував віддалені команди.",
                    noteUa = "Present Perfect Continuous підкреслює тривалий досвід до теперішнього моменту."
                ),
                DialogueLine(
                    speaker = "Recruiter",
                    speakerRoleUa = "Рекрутер",
                    isUserTurn = false,
                    text = "That's impressive. What would you say is your biggest strength?",
                    translationUa = "Це вражає. Що ви назвали б своєю головною сильною стороною?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "I'm very organized and stay calm when deadlines suddenly change.",
                    translationUa = "Я дуже організований і зберігаю спокій, коли дедлайни раптово змінюються."
                ),
                DialogueLine(
                    speaker = "Recruiter",
                    speakerRoleUa = "Рекрутер",
                    isUserTurn = false,
                    text = "Great to hear! Do you have any questions for us?",
                    translationUa = "Приємно чути! Чи є у вас запитання до нас?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Yes, what do you expect from the new coordinator in the first three months?",
                    translationUa = "Так, чого ви очікуєте від нового координатора протягом перших трьох місяців?"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Рекрутер питає, які у вас запитання наприкінці співбесіди. Яке запитання найкраще?",
                choices = listOf(
                    DialogueChoice(
                        text = "How many vacation days do I get right away?",
                        translationUa = "Скільки днів відпустки я отримаю одразу?",
                        isBest = false,
                        feedbackUa = "Краще спочатку показати інтерес до завдань і команди, а не лише до бонусів."
                    ),
                    DialogueChoice(
                        text = "Could you tell me more about the team and daily workflow?",
                        translationUa = "Чи могли б ви розповісти більше про команду та щоденні процеси?",
                        isBest = true,
                        feedbackUa = "Сильний професійний вибір! Показує зацікавленість у ролі."
                    ),
                    DialogueChoice(
                        text = "No, nothing at all.",
                        translationUa = "Ні, зовсім нічого.",
                        isBest = false,
                        feedbackUa = "Повна відсутність запитань часто виглядає як слабка мотивація."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "en_b1_apartment",
            language = "EN",
            level = "B1",
            titleUa = "Оренда квартири",
            categoryUa = "Дім та побут",
            emoji = "🔑",
            situationUa = "Ви оглядаєте однокімнатну квартиру та уточнюєте умови оренди у власника.",
            goalUa = "Узгодити комунальні послуги, депозит та дату заселення.",
            keyPhrases = listOf(
                KeyPhrase("Are utilities included in the rent?", "Чи включені комунальні послуги в оренду?"),
                KeyPhrase("How much is the security deposit?", "Який розмір страхового депозиту?"),
                KeyPhrase("When is the apartment available?", "Коли квартира буде вільна?"),
                KeyPhrase("Is it a long-term lease?", "Це довгостроковий договір?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Landlord",
                    speakerRoleUa = "Власник",
                    isUserTurn = false,
                    text = "As you can see, the flat was renovated last year and gets plenty of natural light.",
                    translationUa = "Як бачите, квартиру відремонтували торік, і тут багато природного світла."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "It looks really cozy! Just to clarify, are utilities included in the monthly rent?",
                    translationUa = "Виглядає дуже затишно! Щоб уточнити: комунальні послуги включені в щомісячну оренду?",
                    noteUa = "\"Utilities\" — вода, газ, електроенергія та опалення."
                ),
                DialogueLine(
                    speaker = "Landlord",
                    speakerRoleUa = "Власник",
                    isUserTurn = false,
                    text = "Water is included, but electricity and internet are paid separately based on usage.",
                    translationUa = "Вода включена, а електрика та інтернет оплачуються окремо за лічильником."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "That makes sense. How much is the security deposit, and what's the minimum lease term?",
                    translationUa = "Зрозуміло. Який страховий депозит і який мінімальний термін оренди?"
                ),
                DialogueLine(
                    speaker = "Landlord",
                    speakerRoleUa = "Власник",
                    isUserTurn = false,
                    text = "The deposit is one month's rent, and we usually sign a twelve-month contract.",
                    translationUa = "Депозит дорівнює одній місячній оренді, і зазвичай ми підписуємо договір на 12 місяців."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Sounds fair. Could you send me a draft of the contract so I can read it tonight?",
                    translationUa = "Звучить чесно. Чи могли б ви надіслати чернетку договору, щоб я прочитав її ввечері?"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Як запитати, чи повернуть вам гроші, внесені як гарантія на випадок пошкоджень?",
                choices = listOf(
                    DialogueChoice(
                        text = "Is the security deposit refundable?",
                        translationUa = "Чи повертається страховий депозит?",
                        isBest = true,
                        feedbackUa = "Точне слово рівня B1! \"Refundable\" — той, що підлягає поверненню."
                    ),
                    DialogueChoice(
                        text = "Do I buy the wall?",
                        translationUa = "Я купую стіну?",
                        isBest = false,
                        feedbackUa = "Немає стосунку до умов оренди."
                    ),
                    DialogueChoice(
                        text = "Can I leave without notice?",
                        translationUa = "Чи можу я виїхати без попередження?",
                        isBest = false,
                        feedbackUa = "Це питання про розірвання договору, а не про повернення депозиту."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "en_b1_refund",
            language = "EN",
            level = "B1",
            titleUa = "Повернення несправного товару",
            categoryUa = "Покупки",
            emoji = "📦",
            situationUa = "Нові навушники, які ви купили минулого тижня, перестали заряджатися.",
            goalUa = "Ввічливо пояснити проблему, показати чек і попросити обмін або повернення коштів.",
            keyPhrases = listOf(
                KeyPhrase("I'd like to return this item.", "Я хотів би повернути цей товар."),
                KeyPhrase("It stopped working properly.", "Він перестав нормально працювати."),
                KeyPhrase("I still have the receipt.", "У мене ще є чек."),
                KeyPhrase("Would you prefer a refund or an exchange?", "Ви віддаєте перевагу поверненню коштів чи обміну?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Hi, I bought these headphones here last Friday, but the left one stopped charging.",
                    translationUa = "Вітаю, я купив ці навушники тут минулої п'ятниці, але лівий перестав заряджатися."
                ),
                DialogueLine(
                    speaker = "Manager",
                    speakerRoleUa = "Менеджер",
                    isUserTurn = false,
                    text = "I'm sorry to hear that. Do you have the receipt and the original box with you?",
                    translationUa = "Шкода це чути. У вас є з собою чек та оригінальна коробка?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Yes, I kept everything in the bag. Here is the receipt.",
                    translationUa = "Так, я все зберіг у пакеті. Ось чек."
                ),
                DialogueLine(
                    speaker = "Manager",
                    speakerRoleUa = "Менеджер",
                    isUserTurn = false,
                    text = "Thank you. Since it's covered by warranty, would you prefer a full refund or an exchange?",
                    translationUa = "Дякую. Оскільки це гарантійний випадок, ви хочете повне повернення коштів чи обмін?",
                    noteUa = "\"Covered by warranty\" — покривається гарантією."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "I'd prefer a refund to my card, please, if that's possible.",
                    translationUa = "Я віддав би перевагу поверненню на картку, якщо це можливо."
                ),
                DialogueLine(
                    speaker = "Manager",
                    speakerRoleUa = "Менеджер",
                    isUserTurn = false,
                    text = "No problem at all. It should arrive in your account within three business days.",
                    translationUa = "Жодних проблем. Кошти мають надійти на ваш рахунок протягом трьох робочих днів."
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Товар виявився з браком. Як найкоректніше пояснити це в магазині?",
                choices = listOf(
                    DialogueChoice(
                        text = "Your shop is bad.",
                        translationUa = "Ваш магазин поганий.",
                        isBest = false,
                        feedbackUa = "Занадто грубо і не пояснює конкретну несправність."
                    ),
                    DialogueChoice(
                        text = "This item seems to be defective.",
                        translationUa = "Схоже, цей товар має дефект.",
                        isBest = true,
                        feedbackUa = "Ідеальний тон і лексика рівня B1!"
                    ),
                    DialogueChoice(
                        text = "I forgot to buy it.",
                        translationUa = "Я забув його купити.",
                        isBest = false,
                        feedbackUa = "Не відповідає ситуації повернення."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "en_b1_meeting",
            language = "EN",
            level = "B1",
            titleUa = "Обговорення дедлайну",
            categoryUa = "Робота",
            emoji = "📅",
            situationUa = "На командній зустрічі ви розумієте, що презентацію не встигаєте доробити до середи.",
            goalUa = "Тактовно попередити про затримку та запропонувати реалістичний компроміс.",
            keyPhrases = listOf(
                KeyPhrase("To be honest, we're slightly behind schedule.", "Щиро кажучи, ми трохи відстаємо від графіка."),
                KeyPhrase("Could we push the deadline back?", "Чи могли б ми посунути дедлайн?"),
                KeyPhrase("What if we prioritize...?", "А що як ми поставимо в пріоритет...?"),
                KeyPhrase("I'll keep you updated.", "Я триматиму вас у курсі.")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Lead",
                    speakerRoleUa = "Керівник",
                    isUserTurn = false,
                    text = "Quick check: are we still on track to deliver the client deck by Wednesday?",
                    translationUa = "Швидка перевірка: ми все ще встигаємо здати презентацію для клієнта до середи?",
                    noteUa = "\"On track\" — іти за планом / за графіком."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "To be honest, we're slightly behind schedule because the design team still needs the final numbers.",
                    translationUa = "Щиро кажучи, ми трохи відстаємо від графіка, бо команді дизайну ще потрібні фінальні цифри."
                ),
                DialogueLine(
                    speaker = "Lead",
                    speakerRoleUa = "Керівник",
                    isUserTurn = false,
                    text = "I see. How much extra time do you think you need?",
                    translationUa = "Зрозумів. Скільки додаткового часу, на твою думку, вам потрібно?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "If we push the deadline to Thursday afternoon, we can deliver a much stronger version without rushing.",
                    translationUa = "Якщо ми перенесемо дедлайн на четвер після обіду, ми зможемо здати значно сильнішу версію без поспіху."
                ),
                DialogueLine(
                    speaker = "Lead",
                    speakerRoleUa = "Керівник",
                    isUserTurn = false,
                    text = "That works for me, as long as you send me a draft tomorrow morning.",
                    translationUa = "Мені це підходить, за умови що ти надішлеш мені чернетку завтра вранці."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Absolutely, I'll share it by ten and keep you updated.",
                    translationUa = "Безперечно, я надішлю її до десятої і триматиму тебе в курсі."
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Як дипломатично сказати керівнику, що команда не встигає за планом?",
                choices = listOf(
                    DialogueChoice(
                        text = "We are slightly behind schedule.",
                        translationUa = "Ми трохи відстаємо від графіка.",
                        isBest = true,
                        feedbackUa = "Дуже професійне формулювання, яке використовується в реальних командах."
                    ),
                    DialogueChoice(
                        text = "We can't do this ever.",
                        translationUa = "Ми ніколи не зможемо цього зробити.",
                        isBest = false,
                        feedbackUa = "Занадто категорично й неконструктивно."
                    ),
                    DialogueChoice(
                        text = "Maybe next year.",
                        translationUa = "Можливо, наступного року.",
                        isBest = false,
                        feedbackUa = "Недоречно для ділової розмови."
                    )
                )
            )
        )
    )
}
