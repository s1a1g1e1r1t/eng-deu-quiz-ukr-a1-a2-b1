package com.example.data

import com.example.data.model.ExamQuestion
import com.example.data.model.ExamSection
import com.example.data.model.ExamWritingSpeakingTask
import com.example.data.model.KeyPhrase

object InitialExamDeB1 {
    fun getQuestions(): List<ExamQuestion> = listOf(
        // ==================== LESEN (Goethe / telc B1) ====================
        ExamQuestion(
            id = "de_b1_r1",
            language = "DE",
            section = ExamSection.READING,
            contextTitleUa = "Оголошення у спортзалі",
            passage = "HINWEIS: Wegen Renovierungsarbeiten bleibt das Schwimmbad von Montag bis Mittwoch geschlossen. Der Fitnessbereich und die Sauna sind weiterhin wie gewohnt von 7:00 bis 22:00 Uhr geöffnet.",
            prompt = "Was stimmt laut dem Hinweis?",
            options = listOf(
                "Das ganze Fitnessstudio ist drei Tage geschlossen.",
                "Man kann von Montag bis Mittwoch nicht schwimmen.",
                "Die Sauna öffnet erst ab Donnerstag.",
                "Der Fitnessbereich schließt diese Woche um 20 Uhr."
            ),
            correctIndex = 1,
            explanationUa = "Ремонт стосується лише басейну («das Schwimmbad bleibt ... geschlossen»), а тренажерний зал і сауна працюють у звичайному режимі."
        ),
        ExamQuestion(
            id = "de_b1_r2",
            language = "DE",
            section = ExamSection.READING,
            contextTitleUa = "E-Mail від колеги",
            passage = "Hallo Jonas, ich stecke leider im Stau und komme etwa 20 Minuten später ins Büro. Könntest du die Kundin bitte kurz empfangen und ihr einen Kaffee anbieten? Bis gleich! Lena.",
            prompt = "Warum schreibt Lena diese E-Mail?",
            options = listOf(
                "Sie sagt den Termin mit der Kundin ab.",
                "Sie bittet Jonas, die Kundin zuerst zu begrüßen.",
                "Sie möchte heute von zu Hause arbeiten.",
                "Sie hat ihren Kaffee im Büro vergessen."
            ),
            correctIndex = 1,
            explanationUa = "Олена застрягла в заторі («im Stau») і просить Йонаса зустріти клієнтку та запропонувати їй каву."
        ),
        ExamQuestion(
            id = "de_b1_r3",
            language = "DE",
            section = ExamSection.READING,
            contextTitleUa = "Курс німецької мови",
            passage = "Sprachcafé jeden Dienstag um 18 Uhr in der Stadtbibliothek. Die Teilnahme ist kostenlos, eine Anmeldung ist nicht erforderlich. Alle Niveaustufen von A2 bis B2 sind herzlich willkommen!",
            prompt = "Welche Aussage ist richtig?",
            options = listOf(
                "Man muss sich vorher schriftlich anmelden.",
                "Das Sprachcafé kostet 5 Euro.",
                "Teilnehmer auf B1-Niveau können ohne Anmeldung kommen.",
                "Nur Anfänger auf A1-Niveau dürfen mitmachen."
            ),
            correctIndex = 2,
            explanationUa = "Участь безкоштовна («kostenlos»), запис не потрібен («keine Anmeldung erforderlich»), а рівні від A2 до B2 вітаються."
        ),
        ExamQuestion(
            id = "de_b1_r4",
            language = "DE",
            section = ExamSection.READING,
            contextTitleUa = "Коротка стаття про транспорт",
            passage = "Immer mehr Menschen in deutschen Großstädten fahren mit dem Fahrrad zur Arbeit. Sie möchten nicht nur Geld sparen, sondern auch etwas für ihre Gesundheit und die Umwelt tun.",
            prompt = "Warum nehmen viele Berufstätige das Fahrrad?",
            options = listOf(
                "Weil es in Städten keine Busse gibt.",
                "Um Kosten zu sparen und gesünder sowie umweltfreundlicher zu leben.",
                "Weil Autofahren verboten ist.",
                "Um später bei der Arbeit anzukommen."
            ),
            correctIndex = 1,
            explanationUa = "Текст називає три причини: економія грошей («Geld sparen»), здоров'я («Gesundheit») і довкілля («Umwelt»)."
        ),
        ExamQuestion(
            id = "de_b1_r5",
            language = "DE",
            section = ExamSection.READING,
            contextTitleUa = "Запрошення на семінар",
            passage = "Liebe Teilnehmer, wir freuen uns auf den Kochkurs am Samstag. Schürzen und alle Zutaten werden gestellt. Bitte bringen Sie nur gute Laune und ein Behältnis mit, falls etwas übrig bleibt.",
            prompt = "Was sollen die Teilnehmer mitbringen?",
            options = listOf(
                "Gemüse und Gewürze.",
                "Eine eigene Kochschürze.",
                "Eine Dose oder Box für Reste.",
                "Einen Laptop."
            ),
            correctIndex = 2,
            explanationUa = "Фартухи та продукти надаються, а взяти з собою просять лише контейнер («ein Behältnis»), якщо залишаться страви."
        ),

        // ==================== HÖREN (TTS B1) ====================
        ExamQuestion(
            id = "de_b1_l1",
            language = "DE",
            section = ExamSection.LISTENING,
            contextTitleUa = "Повідомлення на автовідповідачі",
            passage = "Guten Tag, hier ist die Praxis Dr. Weber. Ihr Termin am Donnerstag um zehn Uhr muss leider um eine Stunde verschoben werden. Wir erwarten Sie nun um elf Uhr. Bitte rufen Sie zurück, falls das nicht passt.",
            prompt = "Wann findet der Arzttermin jetzt statt?",
            options = listOf("Um 9:00 Uhr", "Um 10:00 Uhr", "Um 11:00 Uhr", "Am Freitag"),
            correctIndex = 2,
            explanationUa = "Прийом перенесено на одну годину пізніше: «Wir erwarten Sie nun um elf Uhr» (о 11:00)."
        ),
        ExamQuestion(
            id = "de_b1_l2",
            language = "DE",
            section = ExamSection.LISTENING,
            contextTitleUa = "Оголошення на вокзалі",
            passage = "Achtung am Gleis drei! Der ICE nach Frankfurt hat heute ungefähr zwanzig Minuten Verspätung und fährt voraussichtlich von Gleis neun ab.",
            prompt = "Von welchem Gleis fährt der Zug nach Frankfurt ab?",
            options = listOf("Gleis 3", "Gleis 6", "Gleis 9", "Gleis 20"),
            correctIndex = 2,
            explanationUa = "В оголошенні зазначено, що поїзд відправиться з 9-ї колії («von Gleis neun»)."
        ),
        ExamQuestion(
            id = "de_b1_l3",
            language = "DE",
            section = ExamSection.LISTENING,
            contextTitleUa = "Прогноз погоди",
            passage = "Am Vormittag bleibt es trocken und freundlich bei achtzehn Grad. Am späten Nachmittag ziehen jedoch dunkle Wolken auf, und es kommt zu kräftigen Regenschauern.",
            prompt = "Wie wird das Wetter am Vormittag?",
            options = listOf(
                "Regnerisch und kalt.",
                "Trocken und freundlich.",
                "Stürmisch mit Schnee.",
                "Sehr heiß über 30 Grad."
            ),
            correctIndex = 1,
            explanationUa = "У першій половині дня («am Vormittag») буде сухо і приємно при 18°C («trocken und freundlich»)."
        ),
        ExamQuestion(
            id = "de_b1_l4",
            language = "DE",
            section = ExamSection.LISTENING,
            contextTitleUa = "Коротка розповідь про вихідні",
            passage = "Eigentlich wollte ich am Sonntag mit meinen Freunden wandern gehen, aber mein Fahrrad war kaputt. Deshalb bin ich in der Stadt geblieben und habe eine tolle Fotoausstellung besucht.",
            prompt = "Was hat die Person am Sonntag gemacht?",
            options = listOf(
                "Eine Wanderung in den Bergen.",
                "Eine Fahrradtour.",
                "Eine Fotoausstellung besucht.",
                "Den ganzen Tag geschlafen."
            ),
            correctIndex = 2,
            explanationUa = "Замість прогулянки людина залишилася в місті й відвідала фотовиставку («eine tolle Fotoausstellung besucht»)."
        ),

        // ==================== SPRACHBAUSTEINE (GRAMMAR B1) ====================
        ExamQuestion(
            id = "de_b1_g1",
            language = "DE",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Порядок слів у підрядному реченні (weil)",
            passage = "Wählen Sie die richtige Lösung.",
            prompt = "Ich bleibe heute zu Hause, weil ich sehr müde ___.",
            options = listOf("bin", "habe", "werde sein", "ich bin"),
            correctIndex = 0,
            explanationUa = "Після сполучника «weil» (тому що) дієслово завжди йде в самий кінець речення → «weil ich sehr müde bin»."
        ),
        ExamQuestion(
            id = "de_b1_g2",
            language = "DE",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Сполучник obwohl (незважаючи на)",
            passage = "Wählen Sie die richtige Lösung.",
            prompt = "___ es stark geregnet hat, sind wir im Park spazieren gegangen.",
            options = listOf("Weil", "Obwohl", "Deshalb", "Denn"),
            correctIndex = 1,
            explanationUa = "«Obwohl» (хоча / попри те, що) виражає контраст і ставить дієслово «hat» у кінець підрядного речення."
        ),
        ExamQuestion(
            id = "de_b1_g3",
            language = "DE",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Керування дієслів (Präpositionen)",
            passage = "Wählen Sie die richtige Lösung.",
            prompt = "Ich freue mich schon sehr ___ unseren Sommerurlaub!",
            options = listOf("auf", "über", "mit", "bei"),
            correctIndex = 0,
            explanationUa = "«sich freuen auf (+ Akk.)» — радіти майбутній події! («über» вживається для того, що вже є/відбулося)."
        ),
        ExamQuestion(
            id = "de_b1_g4",
            language = "DE",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Konjunktiv II (Ввічливість)",
            passage = "Wählen Sie die richtige Lösung.",
            prompt = "___ Sie mir bitte sagen, wo der nächste Bahnhof ist?",
            options = listOf("Können", "Könnten", "Konnten", "Kann"),
            correctIndex = 1,
            explanationUa = "Для особливо ввічливого прохання в німецькій вживається Konjunktiv II — «Könnten Sie...» (Чи не могли б ви...)."
        ),
        ExamQuestion(
            id = "de_b1_g5",
            language = "DE",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Wechselpräpositionen (Dativ vs Akkusativ)",
            passage = "Wählen Sie die richtige Lösung.",
            prompt = "Das Buch liegt auf ___ Tisch in der Küche.",
            options = listOf("der", "den", "dem", "des"),
            correctIndex = 2,
            explanationUa = "Питання «Де?» (wo? — стан спокою) вимагає Dativ. «der Tisch» у Dativ → «dem Tisch»."
        ),
        ExamQuestion(
            id = "de_b1_g6",
            language = "DE",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Relativsatz (Підрядне означальне)",
            passage = "Wählen Sie die richtige Lösung.",
            prompt = "Das ist die Kollegin, ___ ich gestern getroffen habe.",
            options = listOf("der", "die", "den", "dem"),
            correctIndex = 1,
            explanationUa = "«die Kollegin» — жіночий рід, дієслово «treffen» вимагає Akkusativ → відносний займенник «die»."
        ),
        ExamQuestion(
            id = "de_b1_g7",
            language = "DE",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Finalsatz (um ... zu)",
            passage = "Wählen Sie die richtige Lösung.",
            prompt = "Ich lerne jeden Tag Deutsch, ___ im Beruf bessere Chancen zu haben.",
            options = listOf("damit", "um", "weil", "dass"),
            correctIndex = 1,
            explanationUa = "Якщо підмет у головному й підрядному реченні однаковий («я»), вживаємо інфінітивну конструкцію «um ... zu + Infinitiv»."
        ),
        ExamQuestion(
            id = "de_b1_g8",
            language = "DE",
            section = ExamSection.GRAMMAR,
            contextTitleUa = "Perfekt (haben vs sein)",
            passage = "Wählen Sie die richtige Lösung.",
            prompt = "Gestern ___ wir endlich in die neue Wohnung umgezogen.",
            options = listOf("haben", "sind", "werden", "hatten"),
            correctIndex = 1,
            explanationUa = "Дієслово «umziehen» (переїжджати) позначає зміну місця/стану, тому в Perfekt утворюється з «sein» → «sind ... umgezogen»."
        )
    )

    fun getWritingSpeakingTasks(): List<ExamWritingSpeakingTask> = listOf(
        ExamWritingSpeakingTask(
            id = "de_b1_w1",
            language = "DE",
            isSpeaking = false,
            titleUa = "Напівформальний лист: перенесення зустрічі",
            examLabel = "Goethe B1 Schreiben • Teil 3",
            scenarioUa = "Ви записалися на консультацію до пані Мюллер, але не зможете прийти. Напишіть короткий лист (~60–80 слів).",
            checklistUa = listOf(
                "Ввічливо привітайтеся (Sehr geehrte Frau Müller).",
                "Поясніть, чому ви не можете прийти.",
                "Вибачтеся за незручності.",
                "Запропонуйте новий день та час."
            ),
            usefulPhrases = listOf(
                KeyPhrase("Sehr geehrte Frau Müller,", "Шановна пані Мюллер,"),
                KeyPhrase("Leider muss ich unseren Termin absagen.", "На жаль, я мушу скасувати нашу зустріч."),
                KeyPhrase("Bitte entschuldigen Sie die Umstände.", "Перепрошую за незручності."),
                KeyPhrase("Hätten Sie vielleicht am Freitag Zeit?", "Можливо, ви мали б час у п'ятницю?")
            ),
            modelAnswer = "Sehr geehrte Frau Müller,\n\nleider muss ich unseren Termin am Dienstag um 10:00 Uhr kurzfristig absagen, weil ich beruflich für zwei Tage nach München fahren muss. Bitte entschuldigen Sie die Umstände.\n\nHätten Sie vielleicht am Freitagvormittag Zeit für ein neues Gespräch? Geben Sie mir bitte kurz Bescheid, ob das bei Ihnen passt.\n\nMit freundlichen Grüßen\nOlena Kovalenko",
            modelTranslationUa = "Шановна пані Мюллер! На жаль, я змушена терміново скасувати нашу зустріч у вівторок о 10:00, тому що мушу поїхати у відрядження до Мюнхена на два дні. Перепрошую за незручності. Чи мали б ви, можливо, час у п'ятницю вранці для нової розмови? Повідомте, будь ласка, коротко, чи вам це підходить. З повагою, Олена Коваленко."
        ),
        ExamWritingSpeakingTask(
            id = "de_b1_w2",
            language = "DE",
            isSpeaking = false,
            titleUa = "Дружній лист: запрошення на вихідні",
            examLabel = "Goethe B1 Schreiben • Teil 1",
            scenarioUa = "Ваш друг відвідав вас на минулих вихідних. Напишіть другу листа про спільні враження та наступну зустріч (~80 слів).",
            checklistUa = listOf(
                "Подякуйте за чудові вихідні.",
                "Опишіть, що вам найбільше сподобалося.",
                "Запропонуйте план наступної зустрічі.",
                "Попросіть підтвердити дату."
            ),
            usefulPhrases = listOf(
                KeyPhrase("Lieber Tim,", "Дорогий Тіме,"),
                KeyPhrase("Es war so schön, dich wiederzusehen!", "Було так приємно знову тебе побачити!"),
                KeyPhrase("Besonders gut hat mir ... gefallen.", "Особливо мені сподобалося..."),
                KeyPhrase("Schreib mir bald!", "Напиши мені скоро!")
            ),
            modelAnswer = "Lieber Tim,\n\nvielen Dank für das tolle Wochenende! Es war wirklich schön, dich wiederzusehen. Besonders gut hat mir unser Ausflug an den See gefallen, und das Picknick war super lecker.\n\nIm nächsten Monat habe ich Urlaub und würde dich gern in Köln besuchen. Hast du vielleicht am ersten Wochenende Zeit? Dann könnten wir zusammen das neue Museum anschauen.\n\nSchreib mir bald, ob das klappt!\n\nLiebe Grüße\nAndrii",
            modelTranslationUa = "Дорогий Тіме! Дуже дякую за чудові вихідні! Було справді приємно знову тебе побачити. Особливо мені сподобалася наша поїздка на озеро, і пікнік був дуже смачним. Наступного місяця я маю відпустку і хотів би відвідати тебе в Кельні. Можливо, ти вільний на перших вихідних? Тоді ми могли б разом сходити в новий музей. Напиши скоро, чи вийде! З теплими вітаннями, Андрій."
        ),
        ExamWritingSpeakingTask(
            id = "de_b1_s1",
            language = "DE",
            isSpeaking = true,
            titleUa = "Презентація (Vortrag): життя в місті чи селі?",
            examLabel = "Goethe B1 Sprechen • Teil 2",
            scenarioUa = "Підготуйте короткий виступ на 2–3 хвилини про плюси та мінуси життя у великому місті.",
            checklistUa = listOf(
                "Представте тему виступу.",
                "Розкажіть про власний досвід.",
                "Назвіть щонайменше 1 плюс та 1 мінус.",
                "Висловіть власну думку й завершіть виступ."
            ),
            usefulPhrases = listOf(
                KeyPhrase("Mein Thema heute ist...", "Моя тема сьогодні — ..."),
                KeyPhrase("Einerseits ..., andererseits ...", "З одного боку ..., з іншого боку ..."),
                KeyPhrase("Meiner Meinung nach...", "На мою думку..."),
                KeyPhrase("Vielen Dank für Ihre Aufmerksamkeit!", "Дякую за увагу!")
            ),
            modelAnswer = "Mein Thema heute ist das Leben in der Großstadt. Persönlich wohne ich seit drei Jahren in einer größeren Stadt und finde das sehr praktisch. Einerseits gibt es viele Arbeitsplätze, gute öffentliche Verkehrsmittel und ein großes Kulturangebot. Andererseits sind die Mieten oft sehr hoch, und manchmal fehlt die Ruhe der Natur. Meiner Meinung nach ist die Stadt ideal für junge Menschen, solange es genug Parks gibt. Vielen Dank für Ihre Aufmerksamkeit!",
            modelTranslationUa = "Моя тема сьогодні — життя у великому місті. Особисто я живу у великому місті три роки й вважаю це дуже практичним. З одного боку, тут багато робочих місць, зручний транспорт і культурні події. З іншого боку, оренда часто дуже висока, і іноді бракує спокою природи. На мою думку, місто ідеальне для молоді, якщо там достатньо парків. Дякую за увагу!"
        ),
        ExamWritingSpeakingTask(
            id = "de_b1_s2",
            language = "DE",
            isSpeaking = true,
            titleUa = "Спільне планування (Gemeinsam planen)",
            examLabel = "Goethe B1 Sprechen • Teil 1",
            scenarioUa = "Ви з партнером по іспиту плануєте організувати спільну вечерю для одногрупників мовного курсу.",
            checklistUa = listOf(
                "Запропонуйте дату та місце.",
                "Обговоріть, що приготувати або замовити.",
                "Розподіліть завдання (хто що купує).",
                "Домовтеся про сповіщення інших учасників."
            ),
            usefulPhrases = listOf(
                KeyPhrase("Ich schlage vor, dass wir...", "Я пропоную, щоб ми..."),
                KeyPhrase("Was hältst du davon, wenn...?", "Що ти скажеш, якщо...?"),
                KeyPhrase("Das ist eine gute Idee, ich könnte...", "Це хороша ідея, я міг би..."),
                KeyPhrase("Dann machen wir es so!", "Тоді так і зробимо!")
            ),
            modelAnswer = "Ich schlage vor, dass wir das gemeinsame Abendessen nächsten Freitag um 19 Uhr bei mir organisieren. Was hältst du davon, wenn jeder eine kleine Spezialität aus seinem Land mitbringt? Ich könnte die Getränke einkaufen und den Tisch vorbereiten. Du könntest eine Nachricht in unsere Klassengruppe schreiben, damit alle Bescheid wissen. Dann machen wir es so!",
            modelTranslationUa = "Я пропоную організувати спільну вечерю наступної п'ятниці о 19:00 у мене. Що ти скажеш, якщо кожен принесе маленьку традиційну страву зі своєї країни? Я міг би купити напої та підготувати стіл. А ти міг би написати повідомлення у нашу групу, щоб усі знали. Тоді так і зробимо!"
        )
    )
}
