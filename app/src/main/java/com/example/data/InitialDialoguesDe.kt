package com.example.data

import com.example.data.model.DialogueChallenge
import com.example.data.model.DialogueChoice
import com.example.data.model.DialogueLine
import com.example.data.model.KeyPhrase
import com.example.data.model.MiniDialogue

object InitialDialoguesDe {
    fun getDialogues(): List<MiniDialogue> = listOf(
        // ==================== DE A1 ====================
        MiniDialogue(
            id = "de_a1_bakery",
            language = "DE",
            level = "A1",
            titleUa = "У пекарні",
            categoryUa = "Їжа та напої",
            emoji = "🥨",
            situationUa = "Вранці ви зайшли до німецької пекарні, щоб купити булочки та каву.",
            goalUa = "Ввічливо замовити випічку та розрахуватися.",
            keyPhrases = listOf(
                KeyPhrase("Ich hätte gern...", "Я хотів би / хотіла б..."),
                KeyPhrase("Sonst noch etwas?", "Ще щось?"),
                KeyPhrase("Zum Mitnehmen, bitte.", "З собою, будь ласка."),
                KeyPhrase("Das macht ... Euro.", "З вас ... євро.")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Verkäuferin",
                    speakerRoleUa = "Продавчиня",
                    isUserTurn = false,
                    text = "Guten Morgen! Was darf es sein?",
                    translationUa = "Доброго ранку! Що вам подати?",
                    noteUa = "Класична ввічлива фраза у німецьких магазинах та пекарнях."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Guten Morgen! Ich hätte gern zwei Brötchen und einen Kaffee, bitte.",
                    translationUa = "Доброго ранку! Я хотів би дві булочки та каву, будь ласка.",
                    noteUa = "Артиклі: das Brötchen (мн. die Brötchen), der Kaffee → у Akkusativ: einen Kaffee."
                ),
                DialogueLine(
                    speaker = "Verkäuferin",
                    speakerRoleUa = "Продавчиня",
                    isUserTurn = false,
                    text = "Gerne! Möchten Sie den Kaffee hier trinken oder zum Mitnehmen?",
                    translationUa = "З радістю! Ви хочете випити каву тут чи взяти з собою?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Zum Mitnehmen, bitte. Kann ich mit Karte zahlen?",
                    translationUa = "З собою, будь ласка. Чи можу я оплатити карткою?",
                    noteUa = "die Karte — картка. У деяких пекарнях просять готівку (bar zahlen)."
                ),
                DialogueLine(
                    speaker = "Verkäuferin",
                    speakerRoleUa = "Продавчиня",
                    isUserTurn = false,
                    text = "Ja, kein Problem. Das macht vier Euro zwanzig.",
                    translationUa = "Так, без проблем. Це чотири євро двадцять."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Danke schön! Einen schönen Tag noch!",
                    translationUa = "Дуже дякую! Гарного вам дня!"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "У пекарні запитують: \"Sonst noch etwas?\". Ви більше нічого не хочете. Як відповісти?",
                choices = listOf(
                    DialogueChoice(
                        text = "Nein, danke, das ist alles.",
                        translationUa = "Ні, дякую, це все.",
                        isBest = true,
                        feedbackUa = "Ідеально! Природна і ввічлива відповідь."
                    ),
                    DialogueChoice(
                        text = "Ich heiße Anna.",
                        translationUa = "Мене звати Анна.",
                        isBest = false,
                        feedbackUa = "Це відповідь на запитання про ім'я."
                    ),
                    DialogueChoice(
                        text = "Ja, bitte nicht.",
                        translationUa = "Так, будь ласка, ні.",
                        isBest = false,
                        feedbackUa = "Суперечлива і неприродна фраза."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "de_a1_meeting",
            language = "DE",
            level = "A1",
            titleUa = "Знайомство на курсах",
            categoryUa = "Спілкування",
            emoji = "👋",
            situationUa = "На першому занятті з німецької ви знайомитеся з новим одногрупником.",
            goalUa = "Познайомитися на \"du\", сказати звідки ви та які мови знаєте.",
            keyPhrases = listOf(
                KeyPhrase("Wie heißt du?", "Як тебе звати?"),
                KeyPhrase("Woher kommst du?", "Звідки ти?"),
                KeyPhrase("Ich wohne in...", "Я живу в..."),
                KeyPhrase("Freut mich!", "Приємно познайомитися!")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Lukas",
                    speakerRoleUa = "Лукас",
                    isUserTurn = false,
                    text = "Hallo! Ich bin Lukas. Wie heißt du?",
                    translationUa = "Привіт! Я Лукас. Як тебе звати?",
                    noteUa = "З одногрупниками та ровесниками зазвичай звертаються на \"du\"."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Hallo, Lukas! Ich heiße Andrii. Freut mich!",
                    translationUa = "Привіт, Лукасе! Мене звати Андрій. Приємно познайомитися!"
                ),
                DialogueLine(
                    speaker = "Lukas",
                    speakerRoleUa = "Лукас",
                    isUserTurn = false,
                    text = "Freut mich auch! Woher kommst du?",
                    translationUa = "Мені теж приємно! Звідки ти?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Ich komme aus der Ukraine, aber jetzt wohne ich in Berlin.",
                    translationUa = "Я з України, але зараз живу в Берліні.",
                    noteUa = "Важливо! Країна die Ukraine жіночого роду, тому \"aus der Ukraine\"."
                ),
                DialogueLine(
                    speaker = "Lukas",
                    speakerRoleUa = "Лукас",
                    isUserTurn = false,
                    text = "Toll! Sprichst du auch Englisch?",
                    translationUa = "Клас! Ти також говориш англійською?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Ja, ich spreche Ukrainisch, Englisch und ein bisschen Deutsch.",
                    translationUa = "Так, я говорю українською, англійською та трохи німецькою."
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Як правильно сказати німецькою \"Я з України\"?",
                choices = listOf(
                    DialogueChoice(
                        text = "Ich komme aus Ukraine.",
                        translationUa = "без артикля",
                        isBest = false,
                        feedbackUa = "die Ukraine вживається з артиклем — після aus потрібен Dativ (der)."
                    ),
                    DialogueChoice(
                        text = "Ich komme aus der Ukraine.",
                        translationUa = "з артиклем der у Dativ",
                        isBest = true,
                        feedbackUa = "Молодець! Країни жіночого роду (die Ukraine, die Schweiz) завжди беруть артикль: aus der..."
                    ),
                    DialogueChoice(
                        text = "Ich wohne aus Ukraine.",
                        translationUa = "неправильне дієслово",
                        isBest = false,
                        feedbackUa = "Для походження вживаємо \"kommen aus\", а для проживання — \"wohnen in\"."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "de_a1_supermarket",
            language = "DE",
            level = "A1",
            titleUa = "У супермаркеті",
            categoryUa = "Покупки",
            emoji = "🛒",
            situationUa = "Ви шукаєте молоко та хліб у супермаркеті, а потім підходите до каси.",
            goalUa = "Запитати, де знаходиться товар, і попросити пакет.",
            keyPhrases = listOf(
                KeyPhrase("Entschuldigung, wo finde ich...?", "Вибачте, де я знайду...?"),
                KeyPhrase("Brauchen Sie eine Tüte?", "Вам потрібен пакет?"),
                KeyPhrase("Den Kassenbon, bitte.", "Чек, будь ласка."),
                KeyPhrase("Dort links / rechts.", "Там ліворуч / праворуч.")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Entschuldigung, wo finde ich die Milch?",
                    translationUa = "Вибачте, де я можу знайти молоко?",
                    noteUa = "die Milch (ж.р.) — молоко; завжди без множини."
                ),
                DialogueLine(
                    speaker = "Staff",
                    speakerRoleUa = "Працівник",
                    isUserTurn = false,
                    text = "Die Milch ist hinten rechts, neben dem Käse.",
                    translationUa = "Молоко позаду праворуч, поруч із сиром.",
                    noteUa = "der Käse → після neben (Dativ) стає \"dem Käse\"."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Super, vielen Dank!",
                    translationUa = "Супер, дуже дякую!"
                ),
                DialogueLine(
                    speaker = "Cashier",
                    speakerRoleUa = "Касир",
                    isUserTurn = false,
                    text = "Brauchen Sie eine Tüte?",
                    translationUa = "Вам потрібен пакет?",
                    noteUa = "die Tüte — пакет (у Австрії часто кажуть \"das Sackerl\")."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Nein, danke, ich habe eine Tasche. Den Kassenbon, bitte.",
                    translationUa = "Ні, дякую, у мене є сумка. Чек, будь ласка."
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Касир запитує: \"Brauchen Sie den Kassenbon?\". Що він має на увазі?",
                choices = listOf(
                    DialogueChoice(
                        text = "Чи потрібен вам пакет?",
                        translationUa = "die Tüte",
                        isBest = false,
                        feedbackUa = "Пакет німецькою — die Tüte."
                    ),
                    DialogueChoice(
                        text = "Чи потрібен вам чек?",
                        translationUa = "der Kassenbon",
                        isBest = true,
                        feedbackUa = "Точно! der Kassenbon — це касовий чек."
                    ),
                    DialogueChoice(
                        text = "Чи є у вас картка знижок?",
                        translationUa = "die Kundenkarte",
                        isBest = false,
                        feedbackUa = "Картка лояльності називається die Kundenkarte."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "de_a1_station",
            language = "DE",
            level = "A1",
            titleUa = "На вокзалі",
            categoryUa = "Подорожі",
            emoji = "🚆",
            situationUa = "Вам потрібно купити квиток до Мюнхена та дізнатися номер колії.",
            goalUa = "Запитати про квиток, час відправлення та платформу (Gleis).",
            keyPhrases = listOf(
                KeyPhrase("Eine Fahrkarte nach..., bitte.", "Один квиток до..., будь ласка."),
                KeyPhrase("Wann fährt der Zug ab?", "Коли відправляється поїзд?"),
                KeyPhrase("Auf welchem Gleis?", "На якій колії?"),
                KeyPhrase("Einfach oder hin und zurück?", "В один бік чи туди й назад?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Guten Tag! Eine Fahrkarte nach München, bitte.",
                    translationUa = "Доброго дня! Один квиток до Мюнхена, будь ласка.",
                    noteUa = "die Fahrkarte — квиток на транспорт; напрямок до міста — прийменник \"nach\"."
                ),
                DialogueLine(
                    speaker = "Clerk",
                    speakerRoleUa = "Касир",
                    isUserTurn = false,
                    text = "Einfach oder hin und zurück?",
                    translationUa = "В один бік чи туди й назад?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Einfach, bitte. Wann fährt der nächste Zug ab?",
                    translationUa = "В один бік, будь ласка. Коли відправляється наступний поїзд?",
                    noteUa = "abfahren — відокремлюваний префікс \"ab\" стоїть у кінці речення!"
                ),
                DialogueLine(
                    speaker = "Clerk",
                    speakerRoleUa = "Касир",
                    isUserTurn = false,
                    text = "Der Zug fährt um vierzehn Uhr zwanzig auf Gleis sieben ab.",
                    translationUa = "Поїзд відправляється о 14:20 з сьомої колії.",
                    noteUa = "das Gleis — колія / платформа."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Vielen Dank! Auf Wiedersehen!",
                    translationUa = "Дуже дякую! До побачення!"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Складіть правильний порядок слів: \"Поїзд відправляється о 15:00\".",
                choices = listOf(
                    DialogueChoice(
                        text = "Der Zug fährt um 15 Uhr ab.",
                        translationUa = "відокремлений префікс ab у кінці",
                        isBest = true,
                        feedbackUa = "Правильно! У дієслові \"abfahren\" префікс \"ab\" переходить на самий кінець."
                    ),
                    DialogueChoice(
                        text = "Der Zug abfährt um 15 Uhr.",
                        translationUa = "префікс не відокремлено",
                        isBest = false,
                        feedbackUa = "У головному реченні в Präsens префікс \"ab-\" обов'язково відокремлюється."
                    ),
                    DialogueChoice(
                        text = "Um 15 Uhr ab der Zug fährt.",
                        translationUa = "неправильний порядок слів",
                        isBest = false,
                        feedbackUa = "Дієслово завжди має стояти на другому місці."
                    )
                )
            )
        ),

        // ==================== DE A2 ====================
        MiniDialogue(
            id = "de_a2_hotel",
            language = "DE",
            level = "A2",
            titleUa = "Заселення в готель",
            categoryUa = "Подорожі",
            emoji = "🏨",
            situationUa = "Ви прибули до готелю в Гамбурзі та звертаєтеся до рецепції на \"Sie\".",
            goalUa = "Назвати бронювання, дізнатися час сніданку та отримати ключ.",
            keyPhrases = listOf(
                KeyPhrase("Ich habe ein Zimmer reserviert.", "Я забронював номер."),
                KeyPhrase("Ist das Frühstück inklusive?", "Сніданок включений?"),
                KeyPhrase("Wann muss ich auschecken?", "Коли мені потрібно виселятися?"),
                KeyPhrase("Wie ist das WLAN-Passwort?", "Який пароль від Wi-Fi?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Rezeptionist",
                    speakerRoleUa = "Адміністратор",
                    isUserTurn = false,
                    text = "Guten Abend! Willkommen im Hotel Nord. Wie kann ich Ihnen helfen?",
                    translationUa = "Доброго вечора! Ласкаво просимо до готелю Nord. Чим можу вам допомогти?",
                    noteUa = "Ввічливе звертання \"Sie\" (Dativ: Ihnen) пишеться з великої літери."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Guten Abend! Ich habe ein Einzelzimmer auf den Namen Shevchenko reserviert.",
                    translationUa = "Доброго вечора! Я забронював одномісний номер на прізвище Шевченко.",
                    noteUa = "das Einzelzimmer — одномісний номер, das Doppelzimmer — двомісний."
                ),
                DialogueLine(
                    speaker = "Rezeptionist",
                    speakerRoleUa = "Адміністратор",
                    isUserTurn = false,
                    text = "Moment, ich schaue nach. Ja, für drei Nächte mit Frühstück. Darf ich kurz Ihren Ausweis sehen?",
                    translationUa = "Хвилинку, перевірю. Так, на три ночі зі сніданком. Можна глянути ваш документ?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Bitte schön. Wann gibt es Frühstück und wie ist das WLAN-Passwort?",
                    translationUa = "Будь ласка. Коли сніданок і який пароль від Wi-Fi?",
                    noteUa = "\"Es gibt\" — дуже часта конструкція зі значенням \"є / подають\"."
                ),
                DialogueLine(
                    speaker = "Rezeptionist",
                    speakerRoleUa = "Адміністратор",
                    isUserTurn = false,
                    text = "Frühstück gibt es von sieben bis zehn Uhr. Hier ist Ihre Zimmerkarte für Zimmer 204. Das Passwort steht darauf.",
                    translationUa = "Сніданок з 7:00 до 10:00. Ось ваша карта від номера 204. Пароль указано на ній."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Perfekt, vielen Dank! Gute Nacht!",
                    translationUa = "Ідеально, дуже дякую! На добраніч!"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Як запитати на рецепції пароль від Wi-Fi?",
                choices = listOf(
                    DialogueChoice(
                        text = "Wie ist das WLAN-Passwort?",
                        translationUa = "das WLAN — Wi-Fi",
                        isBest = true,
                        feedbackUa = "Точно! У Німеччині Wi-Fi називають WLAN (Wireless Local Area Network)."
                    ),
                    DialogueChoice(
                        text = "Wo ist der Bahnhof?",
                        translationUa = "Де вокзал?",
                        isBest = false,
                        feedbackUa = "Це запитання про дорогу до вокзалу."
                    ),
                    DialogueChoice(
                        text = "Ich schlafe jetzt.",
                        translationUa = "Я сплю зараз.",
                        isBest = false,
                        feedbackUa = "Це не запитання про інтернет."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "de_a2_doctor",
            language = "DE",
            level = "A2",
            titleUa = "У лікаря",
            categoryUa = "Здоров'я",
            emoji = "🩺",
            situationUa = "Ви прийшли до сімейного лікаря (Hausarzt), тому що у вас болить горло і є жар.",
            goalUa = "Описати самопочуття та зрозуміти дозування ліків.",
            keyPhrases = listOf(
                KeyPhrase("Ich habe Halsschmerzen.", "У мене болить горло."),
                KeyPhrase("Seit zwei Tagen.", "Уже два дні."),
                KeyPhrase("Nehmen Sie die Tabletten...", "Приймайте таблетки..."),
                KeyPhrase("Gute Besserung!", "Швидкого одужання!")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Arzt",
                    speakerRoleUa = "Лікар",
                    isUserTurn = false,
                    text = "Guten Tag! Was fehlt Ihnen denn?",
                    translationUa = "Доброго дня! Що вас турбує?",
                    noteUa = "Буквально: \"Чого вам бракує?\" — стандартне питання лікаря."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Guten Tag! Ich habe starke Halsschmerzen, Kopfschmerzen und leichtes Fieber.",
                    translationUa = "Доброго дня! У мене сильний біль у горлі, головний біль і невелика температура.",
                    noteUa = "die Halsschmerzen (мн.), die Kopfschmerzen (мн.), das Fieber (с.р.)."
                ),
                DialogueLine(
                    speaker = "Arzt",
                    speakerRoleUa = "Лікар",
                    isUserTurn = false,
                    text = "Seit wann haben Sie diese Beschwerden?",
                    translationUa = "Відколи у вас ці скарги?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Seit zwei Tagen. Ich kann kaum schlafen.",
                    translationUa = "Уже два дні. Я ледь можу спати.",
                    noteUa = "\"Seit\" завжди вимагає Dativ: два дні → zwei Tagen (додається -n)."
                ),
                DialogueLine(
                    speaker = "Arzt",
                    speakerRoleUa = "Лікар",
                    isUserTurn = false,
                    text = "Das ist eine leichte Erkältung. Trinken Sie viel Tee und nehmen Sie diese Tabletten zweimal täglich nach dem Essen.",
                    translationUa = "Це легка застуда. Пийте багато чаю і приймайте ці таблетки двічі на день після їжі."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Vielen Dank, Herr Doktor! Auf Wiedersehen.",
                    translationUa = "Дуже дякую, пане лікарю! До побачення."
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Лікар бажає вам на прощання одужання. Яку фразу він скаже?",
                choices = listOf(
                    DialogueChoice(
                        text = "Guten Appetit!",
                        translationUa = "Смачного!",
                        isBest = false,
                        feedbackUa = "Цю фразу кажуть перед їжею."
                    ),
                    DialogueChoice(
                        text = "Gute Besserung!",
                        translationUa = "Одужуйте швидше!",
                        isBest = true,
                        feedbackUa = "Саме так! die Besserung — покращення, одужання."
                    ),
                    DialogueChoice(
                        text = "Herzlichen Glückwunsch!",
                        translationUa = "Щиро вітаю!",
                        isBest = false,
                        feedbackUa = "Цим вітають зі святами або успіхом."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "de_a2_restaurant",
            language = "DE",
            level = "A2",
            titleUa = "У ресторані",
            categoryUa = "Їжа та напої",
            emoji = "🍽️",
            situationUa = "Ви вечеряєте з другом у німецькому ресторані та хочете розрахуватися.",
            goalUa = "Зробити замовлення та уточнити оплату \"разом чи окремо\".",
            keyPhrases = listOf(
                KeyPhrase("Die Speisekarte, bitte.", "Меню, будь ласка."),
                KeyPhrase("Was können Sie empfehlen?", "Що ви можете порадити?"),
                KeyPhrase("Wir möchten zahlen.", "Ми хотіли б розрахуватися."),
                KeyPhrase("Zusammen oder getrennt?", "Разом чи окремо?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Kellner",
                    speakerRoleUa = "Офіціант",
                    isUserTurn = false,
                    text = "Guten Abend! Haben Sie schon gewählt?",
                    translationUa = "Доброго вечора! Ви вже обрали?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Noch nicht ganz. Was können Sie heute besonders empfehlen?",
                    translationUa = "Ще не зовсім. Що ви можете сьогодні особливо порекомендувати?"
                ),
                DialogueLine(
                    speaker = "Kellner",
                    speakerRoleUa = "Офіціант",
                    isUserTurn = false,
                    text = "Unser Schnitzel mit Kartoffelsalat ist sehr beliebt.",
                    translationUa = "Наш шніцель із картопляним салатом дуже популярний.",
                    noteUa = "das Schnitzel (с.р.), der Kartoffelsalat (ч.р.)."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Das klingt lecker! Ich nehme einmal das Schnitzel und ein Mineralwasser.",
                    translationUa = "Звучить смачно! Я візьму один шніцель і мінеральну воду."
                ),
                DialogueLine(
                    speaker = "Kellner",
                    speakerRoleUa = "Офіціант",
                    isUserTurn = false,
                    text = "Zahlen Sie später zusammen oder getrennt?",
                    translationUa = "Ви платитимете пізніше разом чи окремо?",
                    noteUa = "У Німеччині \"getrennt zahlen\" (кожен за себе) — абсолютно нормальна практика."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Getrennt, bitte. Das stimmt so!",
                    translationUa = "Окремо, будь ласка. Решти не треба!",
                    noteUa = "\"Stimmt so!\" кажуть, залишаючи чайові."
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Офіціант запитує: \"Zusammen oder getrennt?\". Ви хочете, щоб кожен заплатив сам за себе.",
                choices = listOf(
                    DialogueChoice(
                        text = "Getrennt, bitte.",
                        translationUa = "Окремо, будь ласка.",
                        isBest = true,
                        feedbackUa = "Чудово! \"Getrennt\" = окремо, \"zusammen\" = разом."
                    ),
                    DialogueChoice(
                        text = "Sofort, bitte.",
                        translationUa = "Негайно, будь ласка.",
                        isBest = false,
                        feedbackUa = "Це про час оплати, а не про розділення рахунку."
                    ),
                    DialogueChoice(
                        text = "Ohne alles.",
                        translationUa = "Без усього.",
                        isBest = false,
                        feedbackUa = "Не відповідає запитанню."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "de_a2_transport",
            language = "DE",
            level = "A2",
            titleUa = "Пересадка в метро",
            categoryUa = "Подорожі",
            emoji = "🚇",
            situationUa = "Вам потрібно дістатися музею в іншому районі та зробити пересадку на U-Bahn.",
            goalUa = "Зрозуміти, куди їхати, де пересідати та скільки зупинок залишилося.",
            keyPhrases = listOf(
                KeyPhrase("Wie komme ich zum...?", "Як мені дістатися до...?"),
                KeyPhrase("Sie müssen umsteigen.", "Вам потрібно зробити пересадку."),
                KeyPhrase("In Richtung...", "У напрямку..."),
                KeyPhrase("Drei Stationen weiter.", "Через три зупинки.")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Entschuldigung, wie komme ich am schnellsten zum Stadtmuseum?",
                    translationUa = "Вибачте, як мені найшвидше дістатися до міського музею?",
                    noteUa = "zu + dem = zum (для іменників чоловічого та середнього роду: das Museum)."
                ),
                DialogueLine(
                    speaker = "Local",
                    speakerRoleUa = "Місцевий",
                    isUserTurn = false,
                    text = "Nehmen Sie die U-Bahn Linie U2 in Richtung Zentrum.",
                    translationUa = "Сідайте на лінію метро U2 у напрямку центру."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Muss ich irgendwo umsteigen?",
                    translationUa = "Мені потрібно десь пересідати?"
                ),
                DialogueLine(
                    speaker = "Local",
                    speakerRoleUa = "Місцевий",
                    isUserTurn = false,
                    text = "Ja, am Hauptbahnhof steigen Sie in den Bus 14 um. Danach sind es nur drei Stationen.",
                    translationUa = "Так, на головному вокзалі пересядьте на автобус 14. Після цього залишиться лише три зупинки.",
                    noteUa = "umsteigen in (+ Akkusativ) — пересідати на транспорт."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Super, das habe ich verstanden. Herzlichen Dank!",
                    translationUa = "Супер, я зрозумів. Щиро дякую!"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Що означає дієслово \"umsteigen\" у транспорті?",
                choices = listOf(
                    DialogueChoice(
                        text = "Купувати квиток",
                        translationUa = "eine Fahrkarte kaufen",
                        isBest = false,
                        feedbackUa = "Квиток купують дієсловом kaufen."
                    ),
                    DialogueChoice(
                        text = "Робити пересадку",
                        translationUa = "umsteigen",
                        isBest = true,
                        feedbackUa = "Вірно! einsteigen = сідати, aussteigen = виходити, umsteigen = пересідати."
                    ),
                    DialogueChoice(
                        text = "Спізнюватися",
                        translationUa = "zu spät kommen",
                        isBest = false,
                        feedbackUa = "Спізнюватися — zu spät kommen / sich verspäten."
                    )
                )
            )
        ),

        // ==================== DE B1 ====================
        MiniDialogue(
            id = "de_b1_interview",
            language = "DE",
            level = "B1",
            titleUa = "Співбесіда (Vorstellungsgespräch)",
            categoryUa = "Робота",
            emoji = "💼",
            situationUa = "Ви проходите співбесіду в німецькій компанії та описуєте свій професійний досвід.",
            goalUa = "Впевнено розповісти про свої компетенції та уточнити графік роботи.",
            keyPhrases = listOf(
                KeyPhrase("Ich habe Erfahrung im Bereich...", "Я маю досвід у сфері..."),
                KeyPhrase("Zu meinen Stärken gehört...", "До моїх сильних сторін належить..."),
                KeyPhrase("Ich arbeite gern im Team.", "Я люблю працювати в команді."),
                KeyPhrase("Gibt es die Möglichkeit zum Homeoffice?", "Чи є можливість працювати з дому?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Personalerin",
                    speakerRoleUa = "HR-менеджер",
                    isUserTurn = false,
                    text = "Erzählen Sie bitte kurz von Ihrer bisherigen Berufserfahrung.",
                    translationUa = "Розкажіть, будь ласка, коротко про ваш попередній досвід роботи."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Sehr gern. In den letzten drei Jahren habe ich als Projektassistent im internationalen Bereich gearbeitet.",
                    translationUa = "З радістю. Останні три роки я працював асистентом проєктів у міжнародній сфері.",
                    noteUa = "die Erfahrung (ж.р.) — досвід; \"im Bereich\" = у сфері."
                ),
                DialogueLine(
                    speaker = "Personalerin",
                    speakerRoleUa = "HR-менеджер",
                    isUserTurn = false,
                    text = "Warum interessieren Sie sich gerade für unser Unternehmen?",
                    translationUa = "Чому вас цікавить саме наша компанія?",
                    noteUa = "\"sich interessieren für (+ Akkusativ)\" — цікавитися чимось."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Mich beeindruckt Ihre offene Unternehmenskultur, und ich möchte meine Sprachkenntnisse aktiv einsetzen.",
                    translationUa = "Мене вражає ваша відкрита корпоративна культура, і я хочу активно застосовувати свої мовні знання."
                ),
                DialogueLine(
                    speaker = "Personalerin",
                    speakerRoleUa = "HR-менеджер",
                    isUserTurn = false,
                    text = "Das passt sehr gut zu uns. Haben Sie noch Fragen an uns?",
                    translationUa = "Це нам дуже підходить. Чи є у вас ще запитання до нас?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Ja, gibt es die Möglichkeit, ein bis zwei Tage pro Woche im Homeoffice zu arbeiten?",
                    translationUa = "Так, чи є можливість один-два дні на тиждень працювати з дому?"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Оберіть правильний прийменник: \"Ich interessiere mich ___ diese Stelle.\"",
                choices = listOf(
                    DialogueChoice(
                        text = "für",
                        translationUa = "sich interessieren für + Akk.",
                        isBest = true,
                        feedbackUa = "Точно! Запам'ятайте керування: sich interessieren für (+ Akkusativ)."
                    ),
                    DialogueChoice(
                        text = "mit",
                        translationUa = "неправильний прийменник",
                        isBest = false,
                        feedbackUa = "З дієсловом interessieren вживається \"für\"."
                    ),
                    DialogueChoice(
                        text = "von",
                        translationUa = "неправильний прийменник",
                        isBest = false,
                        feedbackUa = "Правильний варіант — \"für diese Stelle\"."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "de_b1_apartment",
            language = "DE",
            level = "B1",
            titleUa = "Огляд квартири (Wohnungssuche)",
            categoryUa = "Дім та побут",
            emoji = "🔑",
            situationUa = "Ви оглядаєте квартиру в Німеччині та обговорюєте оренду з власником.",
            goalUa = "Розібратися у Kaltmiete, Nebenkosten та розмірі Kaution.",
            keyPhrases = listOf(
                KeyPhrase("Wie hoch ist die Warmmiete?", "Яка повна оренда з комуналкою?"),
                KeyPhrase("Was ist in den Nebenkosten enthalten?", "Що входить у комунальні витрати?"),
                KeyPhrase("Wie hoch ist die Kaution?", "Який розмір депозиту?"),
                KeyPhrase("Ab wann ist die Wohnung frei?", "Відколи квартира вільна?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Vermieter",
                    speakerRoleUa = "Орендодавець",
                    isUserTurn = false,
                    text = "Die Wohnung hat 48 Quadratmeter, eine Einbauküche und einen kleinen Balkon.",
                    translationUa = "Квартира має 48 квадратних метрів, вбудовану кухню та невеликий балкон.",
                    noteUa = "die Einbauküche (EBK) — вбудована кухня, у Німеччині це важлива деталь!"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Die Wohnung gefällt mir sehr! Wie hoch sind die Nebenkosten und die gesamte Warmmiete?",
                    translationUa = "Квартира мені дуже подобається! Які комунальні витрати та повна оренда (Warmmiete)?",
                    noteUa = "Kaltmiete = лише оренда; Warmmiete = Kaltmiete + Nebenkosten (опалення, вода)."
                ),
                DialogueLine(
                    speaker = "Vermieter",
                    speakerRoleUa = "Орендодавець",
                    isUserTurn = false,
                    text = "Die Kaltmiete liegt bei 750 Euro, plus 180 Euro Nebenkosten. Strom und Internet kommen extra.",
                    translationUa = "Чиста оренда становить 750 євро, плюс 180 євро комунальних. Світло та інтернет окремо."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Verstehe. Und wie hoch ist die Kaution, und ab wann könnte ich einziehen?",
                    translationUa = "Зрозуміло. А який депозит і коли я міг би заїхати?"
                ),
                DialogueLine(
                    speaker = "Vermieter",
                    speakerRoleUa = "Орендодавець",
                    isUserTurn = false,
                    text = "Die Kaution beträgt zwei Kaltmieten. Einziehen können Sie ab dem ersten nächsten Monats.",
                    translationUa = "Депозит становить дві чисті оренди. Заїхати можете з першого числа наступного місяця."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Das passt mir gut. Ich schicke Ihnen heute Abend alle nötigen Unterlagen.",
                    translationUa = "Мені це добре підходить. Сьогодні ввечері надішлю вам усі необхідні документи."
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "У чому різниця між \"Kaltmiete\" та \"Warmmiete\" у Німеччині?",
                choices = listOf(
                    DialogueChoice(
                        text = "Warmmiete включає оренду та базові комунальні послуги",
                        translationUa = "Kaltmiete + Nebenkosten",
                        isBest = true,
                        feedbackUa = "Точно! Світло (Strom) та інтернет зазвичай сплачуються окремо."
                    ),
                    DialogueChoice(
                        text = "Warmmiete — це ціна лише влітку",
                        translationUa = "неправильне розуміння",
                        isBest = false,
                        feedbackUa = "Це не сезонний тариф, а загальна сума з опаленням і водою."
                    ),
                    DialogueChoice(
                        text = "Це синоніми",
                        translationUa = "однакові поняття",
                        isBest = false,
                        feedbackUa = "Між ними суттєва різниця — часто 150–300 євро на місяць."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "de_b1_refund",
            language = "DE",
            level = "B1",
            titleUa = "Рекламація товару",
            categoryUa = "Покупки",
            emoji = "📦",
            situationUa = "Чайник, який ви купили в магазині техніки, перестав вмикатися за тиждень.",
            goalUa = "Ввічливо пояснити дефект, надати чек і домовитися про обмін або повернення.",
            keyPhrases = listOf(
                KeyPhrase("Ich möchte dieses Gerät reklamieren.", "Я хочу оформити рекламацію на цей прилад."),
                KeyPhrase("Es funktioniert leider nicht mehr.", "Він, на жаль, більше не працює."),
                KeyPhrase("Hier ist der Kassenzettel.", "Ось касовий чек."),
                KeyPhrase("Kann ich es umtauschen?", "Чи можу я його обміняти?")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Guten Tag! Ich habe diesen Wasserkocher letzte Woche gekauft, aber er geht leider nicht mehr an.",
                    translationUa = "Доброго дня! Я купив цей чайник минулого тижня, але він, на жаль, більше не вмикається.",
                    noteUa = "der Wasserkocher — електрочайник; \"angehen\" — вмикатися."
                ),
                DialogueLine(
                    speaker = "Kundenservice",
                    speakerRoleUa = "Сервіс-центр",
                    isUserTurn = false,
                    text = "Das tut mir leid. Haben Sie den Kassenzettel und die Originalverpackung dabei?",
                    translationUa = "Мені шкода. Чи маєте ви при собі чек та оригінальну упаковку?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Ja, beides ist hier. Kann ich das Gerät umtauschen oder das Geld zurückbekommen?",
                    translationUa = "Так, обидва тут. Чи можу я обміняти прилад або отримати гроші назад?",
                    noteUa = "umtauschen — обміняти; zurückbekommen — отримати назад."
                ),
                DialogueLine(
                    speaker = "Kundenservice",
                    speakerRoleUa = "Сервіс-центр",
                    isUserTurn = false,
                    text = "Da er noch unter Garantie steht, können wir Ihnen sofort ein neues Gerät mitgeben.",
                    translationUa = "Оскільки він ще на гарантії, ми можемо одразу видати вам новий прилад."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Super, vielen Dank für die schnelle Hilfe!",
                    translationUa = "Чудово, дуже дякую за швидку допомогу!"
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Як сказати німецькою, що ви хочете \"обміняти\" товар на інший?",
                choices = listOf(
                    DialogueChoice(
                        text = "Ich möchte den Artikel umtauschen.",
                        translationUa = "umtauschen = обміняти",
                        isBest = true,
                        feedbackUa = "Правильно! der Umtausch — обмін."
                    ),
                    DialogueChoice(
                        text = "Ich möchte den Artikel verkaufen.",
                        translationUa = "verkaufen = продати",
                        isBest = false,
                        feedbackUa = "\"verkaufen\" означає продати."
                    ),
                    DialogueChoice(
                        text = "Ich möchte den Artikel bestellen.",
                        translationUa = "bestellen = замовити",
                        isBest = false,
                        feedbackUa = "\"bestellen\" означає замовити."
                    )
                )
            )
        ),
        MiniDialogue(
            id = "de_b1_meeting",
            language = "DE",
            level = "B1",
            titleUa = "Зміна дедлайну на роботі",
            categoryUa = "Робота",
            emoji = "📅",
            situationUa = "На нараді потрібно тактовно попросити перенести строк здачі звіту.",
            goalUa = "Пояснити причину затримки та запропонувати рішення.",
            keyPhrases = listOf(
                KeyPhrase("Wir liegen etwas hinter dem Zeitplan.", "Ми трохи відстаємо від графіка."),
                KeyPhrase("Könnten wir die Frist verschieben?", "Чи могли б ми перенести дедлайн?"),
                KeyPhrase("Ich schlage vor, dass...", "Я пропоную, щоб..."),
                KeyPhrase("Ich halte Sie auf dem Laufenden.", "Я триматиму вас у курсі.")
            ),
            lines = listOf(
                DialogueLine(
                    speaker = "Teamleiter",
                    speakerRoleUa = "Тімлід",
                    isUserTurn = false,
                    text = "Schaffen wir den Bericht noch bis Mittwochmittag?",
                    translationUa = "Чи встигаємо ми зробити звіт до середи опівдні?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Ehrlich gesagt liegen wir etwas hinter dem Zeitplan, weil uns noch aktuelle Daten fehlen.",
                    translationUa = "Чесно кажучи, ми трохи відстаємо від графіка, бо нам ще бракує актуальних даних.",
                    noteUa = "Після \"weil\" (тому що) дієслово \"fehlen\" іде в самий кінець речення!"
                ),
                DialogueLine(
                    speaker = "Teamleiter",
                    speakerRoleUa = "Тімлід",
                    isUserTurn = false,
                    text = "Okay, danke für die offene Rückmeldung. Was schlagen Sie vor?",
                    translationUa = "Гаразд, дякую за відвертий фідбек. Що ви пропонуєте?"
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Ich schlage vor, dass wir die Frist auf Donnerstag verschieben. Dann kann ich die Zahlen sauber prüfen.",
                    translationUa = "Я пропоную, щоб ми перенесли дедлайн на четвер. Тоді я зможу ретельно перевірити цифри.",
                    noteUa = "die Frist — строк/дедлайн; nach \"dass\" дієслово також у кінці."
                ),
                DialogueLine(
                    speaker = "Teamleiter",
                    speakerRoleUa = "Тімлід",
                    isUserTurn = false,
                    text = "Einverstanden. Schicken Sie mir bitte morgen einen kurzen Zwischenstand.",
                    translationUa = "Згоден. Надішліть мені, будь ласка, завтра короткий проміжний звіт."
                ),
                DialogueLine(
                    speaker = "You",
                    speakerRoleUa = "Ви",
                    isUserTurn = true,
                    text = "Natürlich! Ich halte Sie auf dem Laufenden.",
                    translationUa = "Звісно! Я триматиму вас у курсі."
                )
            ),
            challenge = DialogueChallenge(
                promptUa = "Що означає вираз \"die Frist verschieben\"?",
                choices = listOf(
                    DialogueChoice(
                        text = "Перенести дедлайн",
                        translationUa = "verschieben = пересунути/відкласти",
                        isBest = true,
                        feedbackUa = "Бінго! Це дуже популярна фраза в діловій німецькій."
                    ),
                    DialogueChoice(
                        text = "Закінчити раніше строку",
                        translationUa = "неправильно",
                        isBest = false,
                        feedbackUa = "Раніше строку — \"vor der Frist fertig sein\"."
                    ),
                    DialogueChoice(
                        text = "Скасувати зустріч",
                        translationUa = "einen Termin absagen",
                        isBest = false,
                        feedbackUa = "Скасувати зустріч — \"den Termin absagen\"."
                    )
                )
            )
        )
    )
}
