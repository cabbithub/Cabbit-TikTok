package cat.narezany.margyt;

import java.util.Locale;

/**
 * The words the mod puts on screen, in the phone's language where it has them.
 *
 * Three languages and a handful of lines: enough that the mod does not look
 * bolted onto a Russian phone in English, and small enough to keep in one file
 * rather than in string resources -- which this build cannot add.
 */
final class Text {

    private Text() {}

    private static final boolean RU = "ru".equals(language()) || "be".equals(language());
    private static final boolean UK = "uk".equals(language());
    static final String NOTHING_FOUND=pick("Ничего не найдено","Нічого не знайдено","No matches");
    static final String NOTIFICATIONS=pick("Уведомления","Сповіщення","Notifications");
    static final String NOTIFY_MESSAGES=pick("Сообщения","Повідомлення","Messages");
    static final String NOTIFY_PROMOS=pick("Промоуведомления","Промосповіщення","Promotional notifications");
    static final String NOTIFY_OTHER=pick("Другие уведомления","Інші сповіщення","Other notifications");
    static final String NOTIFY_NO_PROMPTS=pick("Без напоминаний о разрешении","Без нагадувань про дозвіл","No permission reminders");
    static final String NOTIFY_SETTINGS=pick("Разрешение Android","Дозвіл Android","Android permission");
    static final String REPOST=pick("Репост","Репост","Repost");
    static final String REPOST_NOT_READY=pick("Штатный репост недоступен","Штатний репост недоступний","Native repost is unavailable");
    static final String BLOCK_SUGGESTION=pick("Скрыть такие предложения","Приховати такі пропозиції","Hide this suggestion type");
    static final String VIDEO_ACTIONS=pick("Действия видео","Дії відео","Video actions");
    static final String VIDEO_NOT_READY=pick("Откройте видео в ленте","Відкрийте відео у стрічці","Open a feed video first");
    static final String SAVE_VIDEO=pick("Скачать видео","Завантажити відео","Download video");
    static final String SAVE_AUDIO=pick("Скачать аудио","Завантажити аудіо","Download audio");
    static final String SAVE_IMAGE=pick("Скачать фото","Завантажити фото","Download photo");
    static final String SAVE_FRAME=pick("Сохранить кадр","Зберегти кадр","Save current frame");
    static final String FRAME_NOT_AVAILABLE=pick("Не удалось получить кадр: поверхность недоступна","Не вдалося отримати кадр: поверхня недоступна","Cannot capture this player surface");
    static final String AUDIO_NOT_AVAILABLE=pick("В этом видео нет отдельной аудиодорожки","У цьому відео немає окремої аудіодоріжки","No separate audio track is available");
    static final String PHOTO_NOT_AVAILABLE=pick("Фото недоступно для скачивания","Фото недоступне для завантаження","Photo is unavailable");
    static final String MEDIA_FAILED=pick("Не удалось сохранить файл. Подробности в диагностике","Не вдалося зберегти файл. Подробиці в діагностиці","Could not save the file. See diagnostics");
    static final String DOWNLOADING=pick("Загрузка","Завантаження","Downloading");
    static final String PLAYER_SPEED=pick("Скорость удержания","Швидкість утримання","Hold speed");
    static final String CUSTOM_SPEED=pick("Своё значение","Власне значення","Custom value");
    static final String SPEED_RANGE=pick("Допустимая скорость: 0.5–3×","Допустима швидкість: 0.5–3×","Speed must be between 0.5 and 3×");
    static final String PLAYER_NOT_READY=pick("Плеер ещё не готов","Плеєр ще не готовий","The player is not ready yet");
    static final String SEEK_BACK=pick("Назад на выбранный шаг","Назад на вибраний крок","Seek back one step");
    static final String SEEK_FORWARD=pick("Вперёд на выбранный шаг","Уперед на вибраний крок","Seek forward one step");
    static final String SEEK_SMOOTH=pick("Плавно назад","Плавно назад","Smooth rewind");
    static final String SEEK_STEP=pick("Шаг перемотки, секунды","Крок перемотування, секунди","Seek step, seconds");
    static final String BLOCK_AUTHOR=pick("Не предлагать этого автора","Не пропонувати цього автора","Hide this author");
    static final String BLOCK_LIMIT=pick("В списке уже 50 авторов","У списку вже 50 авторів","The list already contains 50 authors");
    static final String HIDE_STORIES=pick("Скрывать истории","Приховувати історії","Hide stories");
    static final String HIDE_SUGGESTIONS=pick("Скрывать карточки рекомендаций","Приховувати картки рекомендацій","Hide recommendation cards");
    static final String DL_NATIVE=pick("Штатное","Стандартна","Original");
    static final String DL_AUDIO=pick("Только звук","Лише звук","Audio only");
    static final String FRAME_QUALITY=pick("Размер кадра","Розмір кадру","Frame size");
    static final String APPLY=pick("Применить","Застосувати","Apply");
    static final String RAIL_LIKE=pick("Лайк","Вподобайка","Like");
    static final String RAIL_COMMENT=pick("Комментарии","Коментарі","Comments");
    static final String RAIL_FAV=pick("Избранное","Обране","Favourites");
    static final String RAIL_SHARE=pick("Отправить","Надіслати","Share");
    static final String COMMENT_COPY_SELECTED=pick("Копировать выделенное","Копіювати виділене","Copy selection");
    static final String COMMENT_SELECT_HINT=pick("Выделите нужный фрагмент текста","Виділіть потрібний фрагмент тексту","Select a text fragment first");
    static final String HIDDEN_ITEMS=pick("Что скрыто","Що приховано","Hidden items");
    static final String HIDDEN_EMPTY=pick("Ничего не скрыто","Нічого не приховано","Nothing is hidden");
    static final String HIDDEN_RESTORE=pick("Вернуть","Повернути","Restore");
    static final String HIDDEN_RESTORE_ALL=pick("Вернуть всё","Повернути все","Restore all");
    static final String HIDDEN_NEXT_PAGE=pick("Изменения применятся при следующей загрузке ленты.","Зміни застосуються під час наступного завантаження стрічки.","Changes apply when the feed next loads.");

    static final String ROW = pick("Настройки CabbitTok", "Налаштування CabbitTok", "CabbitTok settings");
    static final String UPDATE_UNAVAILABLE = pick(
            "Источник обновлений CabbitTok ещё не настроен",
            "Джерело оновлень CabbitTok ще не налаштовано",
            "The CabbitTok update source is not configured yet");
    static final String DIAGNOSTICS = pick("Диагностика", "Діагностика", "Diagnostics");
    static final String PROFILE_STYLE = pick("Оформление профиля",
            "Оформлення профілю", "Profile style");
    static final String LITE_GOOGLE = pick(
            "Вход через Google в CabbitTok Lite не работает. Войди по почте или номеру телефона.",
            "Вхід через Google у CabbitTok Lite не працює. Увійди за поштою або номером телефону.",
            "Signing in with Google does not work in CabbitTok Lite. Use your e-mail or phone number.");
    static final String APPEARANCE = pick("Внешний вид", "Зовнішній вигляд", "Appearance");
    static final String THEME_PRESET_DARK = pick("Классический пресет",
            "Класичний пресет", "Classic preset");
    static final String THEME_PRESET_BLUE = pick("Синий пресет",
            "Синій пресет", "Blue preset");
    static final String NEW = pick("НОВОЕ", "НОВЕ", "NEW");
    static final String THEME_RESET = pick("Сбросить к теме TikTok",
            "Скинути до теми TikTok", "Reset to TikTok theme");
    static final String THEME_PRESETS = pick("Готовые темы", "Готові теми", "Theme presets");
    static final String THEME_PRESETS_NOTE = pick("Классическая, синяя или исходная тема TikTok",
            "Класична, синя або початкова тема TikTok",
            "Classic, blue or original TikTok theme");
    static final String THEME_COLOURS = pick("Цвета интерфейса",
            "Кольори інтерфейсу", "Interface colours");

    static final String REGION = pick("Регион", "Регіон", "Region");

    static final String CHANGE_REGION = pick(
            "Менять регион", "Змінювати регіон", "Change the region");

    static final String COUNTRY = pick("Страна", "Країна", "Country");

    static final String ACCENT = pick("Акцент", "Акцент", "Accent");

    static final String ACCENT_COLOUR = pick("Акцент", "Акцент", "Accent");
    static final String ACCENT_PICKER = pick("Выберите цвет акцента",
            "Виберіть колір акценту", "Choose accent colour");


    /** The bar at the foot of the screen: one line, not a paragraph. */
    static final String RESTART_PENDING = pick(
            "Нужен перезапуск",
            "Потрібен перезапуск",
            "Restart needed");

    static final String RESTART = pick("Перезапустить", "Перезапустити", "Restart");

    // ------------------------------------------------ what TikTok ships off



    static final String CLOSE = pick("Понятно", "Зрозуміло", "Got it");

    static final String SAVE_STICKER = pick(
            "Скачать стикер", "Завантажити стікер", "Download the sticker");

    static final String STICKER_FAILED = pick(
            "Не получилось сохранить стикер", "Не вдалося зберегти стікер",
            "Could not save the sticker");

    static final String SAVE_AVATARS_ON = pick(
            "Кнопка на аватарках", "Кнопка на аватарках", "The button on avatars");

    static final String SAVE_STICKERS_ON = pick(
            "Кнопка на стикерах", "Кнопка на стікерах", "The button on stickers");

    static final String COMMENT_SELECT = pick("Выбрать фрагмент", "Вибрати фрагмент", "Select part");
    static final String COMMENT_SELECT_COPY = pick("Выделить и копировать", "Виділити й копіювати", "Select and copy");
    static final String COMMENT_COPIED = pick("Комментарий скопирован", "Коментар скопійовано", "Comment copied");

    static final String BADGES_ON = pick("Значки", "Значки", "Badges");

    static final String SAVE_AVATAR = pick(
            "Сохранить аватарку", "Зберегти аватарку", "Save the avatar");

    static final String SAVED = pick("Сохранено", "Збережено", "Saved");

    static final String AVATAR_NOTHING = pick(
            "Нечего сохранять — откройте аватарку сначала",
            "Нема чого зберігати — відкрийте аватарку спершу",
            "Nothing to save yet -- open an avatar first");

    static final String AVATAR_FAILED = pick(
            "Не получилось сохранить", "Не вдалося зберегти", "Could not save it");


    static final String VIDEO = pick("Видео", "Відео", "Video");

    static final String THEME = pick("Тема", "Тема", "Theme");









    static final String ACCENT_WALLPAPER = pick(
            "Цвет своего телефона", "Колір свого телефона", "Your phone's own colour");

    // --------------------------------------------------------------- fonts

    static final String FONT = pick("Шрифт", "Шрифт", "Typeface");
















    static final String MADE_BY = pick(
            "Автор мода — cabbitstiktok (Козявка) · на базе MargyT от @narezany · GPL-3.0 с доп. условиями",
            "Автор мода — cabbitstiktok (Козявка) · на базі MargyT від @narezany · GPL-3.0 з дод. умовами",
            "Mod author — cabbitstiktok (Козявка) · based on MargyT by @narezany · GPL-3.0 with additional terms");




    static final String FPS = pick("Частота кадров", "Частота кадрів", "Frame rate");


    static final String FPS_AUTO = pick(
            "Пусть решает TikTok", "Хай вирішує TikTok", "Let TikTok decide");

    static final String FPS_LOCKED = pick("Всегда %s", "Завжди %s", "Always %s");

    static final String FPS_UNSUPPORTED = pick(
            "Экран столько не умеет — будет ближайшая",
            "Екран стільки не вміє — буде найближча",
            "The screen cannot do that, so the nearest one instead");

    static final String FONT_SYSTEM = pick("Системный", "Системний", "The system one");
    static final String FONT_SANS = pick("Обычный", "Звичайний", "Sans");
    static final String FONT_SANS_LIGHT = pick("Тонкий", "Тонкий", "Light");
    static final String FONT_SANS_CONDENSED = pick("Узкий", "Вузький", "Condensed");
    static final String FONT_ROUNDED = pick("Nunito Sans Bold", "Nunito Sans Bold", "Nunito Sans Bold");
    static final String FONT_SERIF = pick("С засечками", "Із засічками", "Serif");
    static final String FONT_MONOSPACE = pick("Моноширинный", "Моноширинний", "Monospace");
    static final String FONT_CURSIVE = pick("Рукописный", "Рукописний", "Cursive");
    static final String FONT_FILE = pick("Свой файл", "Свій файл", "A file of your own");

    static final String FONT_PICK = pick(
            "Выбрать .ttf или .otf", "Обрати .ttf або .otf", "Pick a .ttf or .otf");


    static final String EMOJI = pick("Шрифт эмодзи", "Шрифт емодзі", "Emoji");

    static final String EMOJI_SYSTEM = pick("Системные", "Системні", "The system ones");
    static final String EMOJI_FILE = pick("Свой файл", "Свій файл", "A file of your own");
    static final String EMOJI_PREVIEW = "😀  🐱  🫶  👩🏽‍💻  🇷🇺  1️⃣";

    static final String EMOJI_NOTE = pick("Все паки уже в моде. Нужен Android 10 и выше.", "Усі паки вже в моді. Потрібен Android 10 і вище.", "All packs are built in. Needs Android 10 or later.");


    // ---------------------------------------------------------- the icon

    static final String ICON = pick("Иконка", "Іконка", "The icon");



    static final String ICON_DEFAULT = pick("Обычный CabbitTok", "Звичайний CabbitTok", "Classic CabbitTok");












    static final String KEEP_BAR = pick("Не прятать нижнюю панель", "Не ховати нижню панель",
            "Keep the bottom bar in sight");
    static final String NEW_PROFILE = pick("Новый вид профиля TikTok", "Новий вигляд профілю TikTok",
            "TikTok's new profile look");

    static final String TAB_READ_ALL = pick("Прочитать все?", "Прочитати все?", "Mark all as read?");
    static final String TAB_READ_ALL_NOTE = pick(
            "Число на кнопке пропадёт и вернётся, когда придёт что-то новое.",
            "Число на кнопці зникне й повернеться, коли надійде щось нове.",
            "The number on the tab goes away and comes back when something new arrives.");
    static final String TAB_READ_INBOX_NOTE = pick(
            "Все чаты и активность отметятся прочитанными, как из меню ⋯ во входящих.",
            "Усі чати й активність позначаться прочитаними, як із меню ⋯ у вхідних.",
            "All chats and activity are marked as read, as from the ⋯ menu in the inbox.");
    static final String TAB_READ_ALL_YES = pick("Прочитать", "Прочитати", "Mark as read");
    static final String TAB_UNREAD_BACK = pick("Вернуть число?", "Повернути число?", "Bring the number back?");
    static final String TAB_UNREAD_BACK_NOTE = pick(
            "Сейчас число на этой кнопке скрыто.", "Зараз число на цій кнопці приховано.",
            "The number on this tab is hidden at the moment.");
    static final String TAB_UNREAD_BACK_YES = pick("Вернуть", "Повернути", "Bring it back");

    static final String AVATAR_SHAPE = pick("Форма аватарок", "Форма аватарок", "Avatar shape");
    static final String AVATAR_SPIN = pick("Вращать форму", "Обертати форму", "Spin the shape");
    static final String SHAPE_CIRCLE = pick("Круг", "Коло", "Circle");
    static final String SHAPE_ROUNDED = pick("Скруглённый", "Заокруглений", "Rounded");
    static final String SHAPE_SQUARE = pick("Квадрат", "Квадрат", "Square");
    static final String SHAPE_COOKIE = pick("Печенье", "Печиво", "Cookie");
    static final String SHAPE_CLOVER = pick("Клевер", "Конюшина", "Clover");
    static final String SHAPE_BURST = pick("Вспышка", "Спалах", "Burst");
    static final String SHAPE_SUN = pick("Солнце", "Сонце", "Sun");
    static final String SHAPE_PENTAGON = pick("Пятиугольник", "П'ятикутник", "Pentagon");
    static final String SHAPE_HEXAGON = pick("Шестиугольник", "Шестикутник", "Hexagon");
    static final String SHAPE_HEART = pick("Сердце", "Серце", "Heart");


    static final String FUN = pick("Смешнявки", "Смішнявки", "Silly things");
    static final String FUN_LAG = pick("Лаги", "Лаги", "Lag");
    static final String LAG_TITLE = pick("Приложение CabbitTok не отвечает", "Додаток CabbitTok не відповідає", "CabbitTok isn't responding");
    static final String LAG_QUESTION = pick("Закрыть приложение?", "Закрити додаток?", "Close app?");
    static final String LAG_CLOSE = pick("Закрыть", "Закрити", "Close");
    static final String LAG_WAIT = pick("Подождать", "Зачекати", "Wait");
    static final String LAG_FIX = pick("Починить", "Полагодити", "Fix");
    static final String FUN_TILCAYO_RUN = pick("Бегающие котозайцы", "Бігаючі котозайці", "Running cabbits");
    static final String TILCAYO_RUN_NOTE = pick("Внизу экрана бегают толстые котозайцы. Нажми на кота, чтобы погладить, зажми, чтобы почесать, нажми два раза, чтобы покормить, много раз, чтобы пощекотать, или схвати и подкинь.", "Унизу екрана бігають товсті котозайці. Натисни на кота, щоб погладити, затисни, щоб почухати, натисни двічі, щоб погодувати, багато разів, щоб полоскотати, або схопи й підкинь.", "Fat cabbits run along the bottom of the screen. Tap one to pet it, hold to scratch, tap twice to feed, tap a lot to tickle, or grab and toss it.");
    static final String TILCAYO_SKINS = pick("Скин котозайца", "Скін котозайця", "Cabbit skin");
    static final String[] TILCAYO_SKIN_NAMES = {pick("Обычный", "Звичайний", "Classic"), pick("Инопланетянин", "Іншопланетянин", "Alien"),
            pick("Золотой", "Золотий", "Gold"), pick("Королевский", "Королівський", "Royal"), pick("Флоулесс", "Флоулес", "Flawless"),
            pick("Тако", "Тако", "Taco"), pick("Арбуз", "Кавун", "Watermelon"), pick("Колбаса", "Ковбаса", "Sausage"),
            pick("Санта", "Санта", "Santa"), pick("Рэпер", "Репер", "Rapper"), pick("Снежный", "Сніжний", "Snowy")};
    static final String TILCAYO_SKIN_AUTHOR = pick("автор: %s", "автор: %s", "by %s");
    static final String TILCAYO_PURR = pick("мур", "мур", "purr");
    static final String TILCAYO_NOM = pick("ням!", "ням!", "nom!");
    static final String TILCAYO_HEHE = pick("хи-хи", "хі-хі", "hehe");
    static final String TILCAYO_WHEE = pick("уиии!", "уііі!", "wheee!");
    static final String FUN_NOTE = pick("Скримеры, котозайцы и прочее",
            "Скримери, котозайці та інше", "Screamers, cabbit and the rest");
    static final String FUN_HELP = pick("Ни для чего не нужное. Само ничего не включится.", "Ні для чого не потрібне. Само нічого не ввімкнеться.", "Good for nothing. Nothing here turns on by itself.");
    static final String FUN_SCREAMERS = pick("Скримеры", "Скримери", "Screamers");
    static final String FUN_CAT = pick("Жирный котозаяц", "Жирний котозаєць", "Fat cabbit");


    static final String DEV_FLAGS = pick("Флаги TikTok", "Прапорці TikTok", "TikTok flags");
    static final String DEV_FLAGS_NOTE = pick("Все флаги и их значения", "Усі прапорці та їхні значення",
            "Every flag and its value");
    static final String FLAGS_AGAIN = pick("Включить снова", "Увімкнути знову", "Switch them back on");
    static final String FLAGS_SEARCH = pick("Часть названия флага", "Частина назви прапорця",
            "Part of a flag's name");
    static final String FLAGS_NO_LIST = pick("В этой версии TikTok список флагов не нашёлся.",
            "У цій версії TikTok список прапорців не знайшовся.",
            "The list of flags was not found in this version of TikTok.");
    static final String FLAGS_CHANGED = pick("Изменённые", "Змінені", "Changed");
    static final String FLAGS_NONE_CHANGED = pick(
            "Пока ничего не изменено. Всего флагов: %d. Найдите нужный по названию.",
            "Поки нічого не змінено. Усього прапорців: %d. Знайдіть потрібний за назвою.",
            "Nothing changed yet. %d flags in all. Find the one you want by name.");
    static final String FLAGS_FOUND = pick("Найдено: %d", "Знайдено: %d", "Found: %d");
    static final String FLAGS_MORE = pick("Показаны первые %d. Уточните название.",
            "Показано перші %d. Уточніть назву.", "The first %d are shown. Narrow the name down.");
    static final String FLAGS_HERE = pick("здесь", "тут", "here");
    static final String FLAGS_AS_TIKTOK = pick("Как у TikTok", "Як у TikTok", "As TikTok has it");
    static final String FLAGS_ON = pick("Включить", "Увімкнути", "On");
    static final String FLAGS_OFF = pick("Выключить", "Вимкнути", "Off");
    static final String FLAGS_RESET = pick("Сбросить", "Скинути", "Reset");
    static final String FLAGS_RESET_ALL = pick("Сбросить все изменения", "Скинути всі зміни",
            "Reset every change");
    static final String FLAGS_BAD = pick("Это не значение такого типа", "Це не значення такого типу",
            "That is not a value of this type");
    static final String FLAGS_FIXED = pick("Флаги такого типа менять нельзя",
            "Прапорці такого типу змінювати не можна", "Flags of this type cannot be changed");

    static final String SPEED_LOCK = pick("Закрепление скорости", "Закріплення швидкості", "Speed lock");





    static final String STREAK_ALL = pick(
            "Отправить огонёк всем", "Надіслати вогник усім", "Send the flame to everyone");

    static final String STREAK_ALL_NOTE = pick(
            "Выбранный стикер уйдёт всем, с кем у тебя есть серия, прямо сейчас",
            "Вибраний стікер піде всім, з ким у тебе є серія, просто зараз",
            "The chosen sticker goes to everyone you have a streak with, right now");

    static final String STREAK_ALL_ASK = pick(
            "Выбранный стикер будет отправлен всем, с кем у тебя есть серия, — и тем, у кого огонёк уже горит. Это настоящие сообщения.",
            "Вибраний стікер буде надіслано всім, з ким у тебе є серія, — і тим, у кого вогник уже горить. Це справжні повідомлення.",
            "The chosen sticker will be sent to everyone you have a streak with, including lit ones. These are real messages.");

    static final String STREAK_ALL_SEND = pick("Отправить", "Надіслати", "Send");

    static final String STREAK_ALL_NO_STICKER = pick(
            "Сначала выбери стикер для серий (текст пока недоступен)",
            "Спочатку обери стікер для серій (текст поки недоступний)",
            "Choose a streak sticker first (text is not available yet)");

    static final String STREAK_ALL_NO_CHATS = pick(
            "Сначала открой список чатов TikTok, чтобы мод увидел серии",
            "Спочатку відкрий список чатів TikTok, щоб мод побачив серії",
            "Open the TikTok chat list first so the mod can see your streaks");

    static final String STREAK_ALL_NONE = pick(
            "Серий не найдено", "Серій не знайдено", "No streaks found");

    static final String STREAK_ALL_BUSY = pick(
            "Уже отправляю…", "Уже надсилаю…", "Already sending…");

    static final String STREAK_ALL_DONE = pick(
            "Отправлено: %1$d из %2$d", "Надіслано: %1$d з %2$d", "Sent: %1$d of %2$d");

    static final String CAT_FROM = pick("Принёс", "Приніс", "Brought by");


    static final String CAT_WAIT = pick(
            "Коты ещё едут, попробуй ещё раз", "Коти ще їдуть, спробуй ще раз",
            "The cats are still on their way; try again");

    static final String HIDE_LIVE = pick(
            "Скрыть трансляции", "Сховати трансляції", "Hide live rooms");

    static final String HIDE_PHOTOS = pick(
            "Скрыть фото-посты", "Сховати фото-пости", "Hide slideshows");

    static final String DIM = pick(
            "Анти-выгорание", "Анти-вигоряння", "Stop the screen burning in");

    static final String DIM_HOW = pick(
            "Насколько приглушить", "Наскільки приглушити", "How far down");

    static final String DIM_EYE_ON = pick(
            "Прозрачность включена. Нажмите, чтобы выключить",
            "Прозорість увімкнена. Натисніть, щоб вимкнути",
            "Dimming on. Tap to turn off");

    static final String DIM_EYE_OFF = pick(
            "Прозрачность выключена. Нажмите, чтобы включить",
            "Прозорість вимкнена. Натисніть, щоб увімкнути",
            "Dimming off. Tap to turn on");




    // ------------------------------------------------------------ own badges






















    // -------------------------------------------------------- the downloads

    static final String DOWNLOADS = pick("Скачивание", "Завантаження", "Downloads");

    static final String SEARCH = pick("Найти", "Знайти", "Search");
    static final String SEARCH_CLEAR = pick("Очистить", "Очистити", "Clear");
    static final String SEARCH_HINT = pick("Поиск по настройкам", "Пошук у налаштуваннях", "Search settings");
    static final String SEARCH_RESULTS = pick("Результаты поиска", "Результати пошуку", "Search results");
    static final String SEARCH_NONE = pick("Ничего не найдено", "Нічого не знайдено", "Nothing found");
    static final String SEARCH_REGION = pick("Страна и регион", "Країна та регіон", "Country and region");
    static final String SEARCH_ACCENT = pick("Цвет, палитра, сердечко", "Колір, палітра, сердечко", "Colour, palette, heart");
    static final String SEARCH_THEME = pick("Светлая, тёмная тема и свои цвета", "Світла, темна тема та свої кольори", "Light, dark and custom colours");
    static final String SEARCH_FEED = pick("Реклама, трансляции и фото-посты", "Реклама, трансляції та фото-пости", "Ads, live rooms and slideshows");
    static final String SEARCH_FONT = pick("Шрифт и эмодзи", "Шрифт та емодзі", "Font and emoji");

    static final String BACKUP = pick("Резервная копия", "Резервна копія", "Backup");
    static final String BACKUP_EXPORT = pick("Экспортировать настройки", "Експортувати налаштування", "Export settings");
    static final String BACKUP_EXPORT_NOTE = pick("Файл с настройками, без данных аккаунта", "Файл із налаштуваннями, без даних акаунта", "A file of the settings, with nothing of your account");
    static final String BACKUP_IMPORT = pick("Импортировать настройки", "Імпортувати налаштування", "Import settings");
    static final String BACKUP_IMPORT_NOTE = pick("Сначала покажем, сколько параметров будет изменено", "Спочатку покажемо, скільки параметрів буде змінено", "Shows how many settings will change first");
    static final String BACKUP_APPLY = pick("Применить", "Застосувати", "Apply");
    static final String BACKUP_READING = pick("Читаю резервную копию…", "Читаю резервну копію…", "Reading backup…");
    static final String BACKUP_DONE = pick("Готово", "Готово", "Done");
    static final String BACKUP_FAILED = pick("Не удалось обработать резервную копию", "Не вдалося обробити резервну копію", "Could not process backup");
    static final String BACKUP_RESET = pick("Сбросить категорию", "Скинути категорію", "Reset a category");
    static final String BACKUP_RESET_NOTE = pick("Внешний вид, плеер, лента или все настройки мода", "Вигляд, плеєр, стрічка або всі налаштування мода", "Appearance, player, feed or every mod setting");
    static final String BACKUP_RESET_ASK = pick("Аккаунт, токены, история и кэш не затрагиваются.", "Акаунт, токени, історія та кеш не зачіпаються.", "Account, tokens, history and cache are untouched.");
    static final String RESET_APPEARANCE = pick("Внешний вид", "Вигляд", "Appearance");
    static final String RESET_PLAYER = pick("Плеер и скачивание", "Плеєр і завантаження", "Player and downloads");
    static final String RESET_FEED = pick("Лента и регион", "Стрічка та регіон", "Feed and region");
    static final String RESET_ALL = pick("Все настройки мода", "Усі налаштування мода", "Every mod setting");

    static String backupPreview(int count) {
        return pick("Будут изменены " + count + " настроек. Аккаунт, токены, история и кэш не затрагиваются.",
                "Буде змінено " + count + " налаштувань. Акаунт, токени, історія та кеш не зачіпаються.",
                count + " settings will change. Account, tokens, history and cache are untouched.");
    }

    static final String NO_WATERMARK = pick(
            "Без водяного знака", "Без водяного знака", "Without the watermark");

    static final String DOWNLOAD_ALWAYS = pick(
            "Сохранять можно всё", "Зберігати можна все", "Save anything");

    static final String FEED = pick("Лента", "Стрічка", "Feed");

    static final String HIDE_ADS = pick(
            "Убирать рекламу", "Прибирати рекламу", "Drop the advertisements");

















    static final String CANCEL = pick("Отмена", "Скасувати", "Cancel");


    // ----------------------------------------------------------- the links



    // ----------------------------------------------------------- the streaks

    static final String STREAKS = pick("Серии", "Серії", "Streaks");

    static final String STREAK_AUTO = pick(
            "Продлевать серии сами", "Продовжувати серії самі", "Keep streaks alive");

    static final String STREAK_HEALTH = pick(
            "Готовность автопродления", "Готовність автопродовження", "Autoprodlenie readiness");


    static final String BETA = pick("бета", "бета", "beta");


    static final String STREAK_STICKER = pick(
            "Чем продлевать", "Чим продовжувати", "What to send");

    static final String STREAK_NOTHING = pick(
            "Избранные стикеры загружаются из TikTok",
            "Обрані стікери завантажуються з TikTok",
            "Favourite stickers load from TikTok");

    // ------------------------------------------------------- the updates

    static final String UPDATE = pick("Обновление", "Оновлення", "An update");


    static final String UPDATE_IN_STORE = pick("Обновления выходят на GitHub, данные остаются.", "Оновлення виходять на GitHub, дані лишаються.", "Updates come out on GitHub, and your data stays.");



    static final String UPDATE_GETTING = pick("Скачиваю", "Завантажую", "Getting it");

    static final String UPDATE_FAILED = pick(
            "Не получилось скачать", "Не вдалося завантажити", "Could not get it");

    static final String UPDATE_NONE = pick(
            "Уже последняя версия", "Вже остання версія", "This is the latest");

    static final String UPDATE_NO_ANSWER = pick(
            "Сервер не ответил", "Сервер не відповів", "The server did not answer");

    static final String UPDATE_ALLOW = pick(
            "Разрешите установку из этого источника, и я поставлю",
            "Дозвольте встановлення з цього джерела, і я поставлю",
            "Allow installing from this source and it will go on");














    /** A plain text credits screen: the author, the upstream author and the people whose code is here. */


    static final String BADGES = pick("Значки", "Значки", "Badges");




















    static final String DOWNLOAD_WINDOW = pick("Своё окно скачивания", "Власне вікно завантаження", "The mod's download window");
    static final String DOWNLOAD_WINDOW_NOTE = pick("С выбором качества. Если выключить, TikTok скачивает сам.",
            "З вибором якості. Якщо вимкнути, TikTok завантажує сам.",
            "With a choice of quality. Off, TikTok downloads by itself.");

    // a picture of one's own on the home screen
    static final String CUSTOM_ICON = pick("Своя иконка", "Своя іконка", "Your own icon");
    static final String CUSTOM_ICON_NOTE = pick("Ярлык с твоей картинкой на рабочем столе. Значок в списке приложений Android менять не даёт.",
            "Ярлик із твоєю картинкою на робочому столі. Значок у списку застосунків Android змінювати не дає.",
            "A shortcut with your picture on the home screen. Android does not let the app list icon change.");
    static final String CUSTOM_ICON_FILL = pick("Заполнить", "Заповнити", "Fill");
    static final String CUSTOM_ICON_WHOLE = pick("Целиком", "Повністю", "Whole");
    static final String CUSTOM_ICON_NAME = pick("Название", "Назва", "Name");
    static final String CUSTOM_ICON_PIN = pick("На рабочий стол", "На робочий стіл", "Add to home screen");
    static final String CUSTOM_ICON_FAILED = pick("Не получилось открыть картинку", "Не вдалося відкрити картинку", "Could not open the picture");
    static final String CUSTOM_ICON_UNSUPPORTED = pick("Этот рабочий стол не умеет добавлять ярлыки", "Цей робочий стіл не вміє додавати ярлики", "This home screen cannot add shortcuts");

    static final String NO_BROWSER = pick(
            "Нечем открыть ссылку", "Нема чим відкрити посилання", "Nothing here opens links");

    static final String DIARY_TITLE = pick("Журнал мода", "Журнал мода", "The mod's diary");

    static final String COPY = pick("Скопировать", "Скопіювати", "Copy");

    static final String COPIED = pick("Скопировано", "Скопійовано", "Copied");

    static final String CLEAR = pick("Очистить", "Очистити", "Clear");

    static final String DIARY = pick(
            "Что мод видел", "Що мод бачив", "What the mod saw");

    static final String CLEARED = pick("Журнал очищен", "Журнал очищено", "The diary is empty");

    static final String ACCOUNT = pick("Аккаунт", "Акаунт", "Account");

    static final String ACCOUNT_ID = pick("ID", "ID", "ID");

    static final String ACCOUNT_SEC_ID = pick(
            "ID для ссылки", "ID для посилання", "The id a link is built from");

    static final String ACCOUNT_UNKNOWN = pick(
            "Пока неизвестен", "Поки невідомий", "Not seen yet");

    private static String language() {
        try {
            return Locale.getDefault().getLanguage();
        } catch (Throwable ignored) {
            return "en";
        }
    }

    static final String DEV_ON = pick("Режим разработчика включён",
            "Режим розробника увімкнено", "Developer mode is on");
    static final String DEV_ALREADY = pick("Режим разработчика уже включён",
            "Режим розробника вже увімкнено", "Developer mode is already on");
    static final String DEV_SWITCH = pick("Режим разработчика",
            "Режим розробника", "Developer mode");
    static final String DEV_FULL_REPORT = pick("Скопировать полный отчёт",
            "Скопіювати повний звіт", "Copy the full report");
    static final String DEV_FULL_NOTE = pick(
            "Устройство, сборка, хуки и весь журнал. Без id аккаунта и токенов.",
            "Пристрій, збірка, хуки та весь журнал. Без id акаунта й токенів.",
            "Device, build, hooks and the whole diary. No account id or tokens.");

    // Profile appearance: shorter cards.

    // Redesigned sheets: second lines under the menu rows.
    static final String ACT_DOWNLOAD_HINT = pick("Видео, фото или только звук", "Відео, фото або лише звук", "Video, photo or audio only");
    static final String ACT_PLAYBACK_HINT = pick("Скорость и перемотка", "Швидкість і перемотування", "Speed and seeking");
    static final String ACT_FRAME_HINT = pick("Текущий момент как фото", "Поточний момент як фото", "The current moment as a photo");
    static final String ACT_HIDE = pick("Скрыть из ленты", "Приховати зі стрічки", "Hide from feed");
    static final String ACT_HIDE_HINT = pick("Автор или подборка", "Автор або добірка", "Author or suggestion");
    static final String ACT_PLAYBACK = pick("Воспроизведение", "Відтворення", "Playback");
    static final String ACT_DOWNLOAD = pick("Скачать", "Завантажити", "Download");
    static final String SHEET_PICK_QUALITY = pick("Выберите качество", "Оберіть якість", "Choose quality");
    static final String SHEET_BEST = pick("Лучшее качество", "Найкраща якість", "Best quality");
    static final String SHEET_WORST = pick("Худшее качество", "Найгірша якість", "Lowest quality");
    static final String SHEET_POST_TITLE = pick("Скачать публикацию", "Завантажити публікацію", "Download post");
    static String allPhotos(int count) {
        return pick("Скачать все фото (" + count + ")", "Завантажити всі фото (" + count + ")", "Download all photos (" + count + ")");
    }
    /** 1 минута, 2 минуты, 5 минут: the Russian and Ukrainian forms of a count. */
    private static String counted(int n, String one, String few, String many) {
        int tens = n % 100, last = n % 10;
        String word = tens >= 11 && tens <= 14 ? many : last == 1 ? one : last >= 2 && last <= 4 ? few : many;
        return n + " " + word;
    }
    static String minutesAgo(int n) {
        return pick(counted(n, "минута", "минуты", "минут"), counted(n, "хвилина", "хвилини", "хвилин"),
                n + (n == 1 ? " minute" : " minutes"));
    }
    static String hoursAgo(int n) {
        return pick(counted(n, "час", "часа", "часов"), counted(n, "годину", "години", "годин"),
                n + (n == 1 ? " hour" : " hours"));
    }
    static String daysAgo(int n) {
        return pick(counted(n, "день", "дня", "дней"), counted(n, "день", "дні", "днів"),
                n + (n == 1 ? " day" : " days"));
    }
    // The pages of the settings, and what each is for.
    static final String PAGE_THEME_NOTE = pick("Цвета фона и текста и AMOLED", "Кольори фону й тексту та AMOLED", "Background and text colours and AMOLED");
    static final String PAGE_FONT_NOTE = pick("Шрифт для всего TikTok", "Шрифт для всього TikTok", "A typeface for all of TikTok");
    static final String PAGE_BADGES_NOTE = pick("Твои значки, их порядок и подтверждение аккаунта", "Твої значки, їх порядок і підтвердження акаунта", "Your badges, their order and proving the account");
    static final String PROFILE_VIEW = pick("Вид профиля", "Вигляд профілю", "Profile layout");
    static final String PAGE_LOOK_NOTE = pick("Новый или старый профиль TikTok", "Новий або старий профіль TikTok", "TikTok's new or old profile");
    static final String NEW_PROFILE_NOTE = pick("Новый профиль TikTok с именем слева.", "Новий профіль TikTok з ім'ям ліворуч.", "TikTok's new profile with the name on the left.");
    static final String PAGE_ACCOUNT_NOTE = pick("Айди твоего аккаунта", "Айді твого акаунта", "Your account’s ids");
    static final String PAGE_FEED_NOTE = pick("Эфиры, фото, истории, упрощённая лента и фильтр по дате", "Ефіри, фото, історії, спрощена стрічка і фільтр за датою", "Lives, photos, stories, the simplified feed and the date filter");
    static final String PAGE_VIDEO_NOTE = pick("Скорость, яркость и частота кадров", "Швидкість, яскравість і частота кадрів", "Speed, brightness and frame rate");
    static final String PAGE_BURN_NOTE = pick("Приглушает кнопки поверх видео", "Приглушує кнопки поверх відео", "Dims what sits over the video");
    static final String PAGE_REGION_NOTE = pick("Страна, для которой TikTok подбирает ленту", "Країна, для якої TikTok підбирає стрічку", "The country TikTok picks the feed for");
    static final String PAGE_DOWNLOADS_NOTE = pick("Без водяного знака, качество, кадры", "Без водяного знака, якість, кадри", "No watermark, quality, frames");
    static final String PAGE_BACKUP_NOTE = pick("Сохранить и вернуть настройки мода", "Зберегти й повернути налаштування мода", "Save and restore the mod's settings");
    static final String PAGE_DIAGNOSTICS_NOTE = pick("Отчёты о сбоях и подвисаниях", "Звіти про збої та підвисання", "Crash and lag reports");
    static final String PAGE_DIARY_NOTE = pick("Журнал мода, если что-то сломалось", "Журнал мода, якщо щось зламалося", "The mod’s log, for when something breaks");
    static final String PAGE_UPDATE_NOTE = pick("Версия и обновления", "Версія й оновлення", "Version and updates");
    static final String PAGE_STREAKS_NOTE = pick("Чтобы серии не сгорали", "Щоб серії не згоряли", "So streaks do not run out");
    static final String PAGE_NOTIFICATIONS_NOTE = pick("Какие уведомления TikTok показывать", "Які сповіщення TikTok показувати", "Which TikTok notifications to show");
    static final String PAGE_TILCAYO_NOTE = pick("Котозайцы бегают и прыгают внизу экрана", "Котозайці бігають і стрибають унизу екрана", "Cabbits run and jump along the bottom");
    static final String AMOLED = pick("AMOLED", "AMOLED", "AMOLED");
    static final String AMOLED_NOTE = pick("Чистый чёрный вместо тёмно-серого.", "Чистий чорний замість темно-сірого.", "Pure black instead of dark grey.");
    static final String AMOLED_LIGHT = pick("Работает только с тёмной темой TikTok.", "Працює лише з темною темою TikTok.", "Works with TikTok's dark theme only.");

    static final String SIMPLE_FEED = pick("Упрощённая лента", "Спрощена стрічка", "Simplified feed");
    static final String SIMPLE_FEED_NOTE = pick("Меньше всего поверх видео: без вкладок сверху, аватара и пластинки. Идея из мода TikTok You.", "Менше всього поверх відео: без вкладок зверху, аватара й платівки. Ідея з моду TikTok You.", "Less over the video: no top tabs, avatar or spinning record. The idea comes from the TikTok You mod.");
    static final String DATE_FILTER = pick("Фильтр по дате", "Фільтр за датою", "Filter by date");
    static final String DATE_FILTER_OFF = pick("Выключен", "Вимкнено", "Off");
    static String dateUnit(int unit, int n) {
        switch (unit) {
            case 0: return pick(word(n, "час", "часа", "часов"), word(n, "година", "години", "годин"), n == 1 ? "hour" : "hours");
            case 2: return pick(word(n, "неделя", "недели", "недель"), word(n, "тиждень", "тижні", "тижнів"), n == 1 ? "week" : "weeks");
            case 3: return pick(word(n, "месяц", "месяца", "месяцев"), word(n, "місяць", "місяці", "місяців"), n == 1 ? "month" : "months");
            case 4: return pick(word(n, "год", "года", "лет"), word(n, "рік", "роки", "років"), n == 1 ? "year" : "years");
            default: return pick(word(n, "день", "дня", "дней"), word(n, "день", "дні", "днів"), n == 1 ? "day" : "days");
        }
    }
    private static String word(int n, String one, String few, String many) {
        int tens = n % 100, last = n % 10;
        return tens >= 11 && tens <= 14 ? many : last == 1 ? one : last >= 2 && last <= 4 ? few : many;
    }
    static String dateFilterRecent(int n, int unit) {
        return pick("Не старше: ", "Не старші за: ", "No older than ") + n + " " + dateUnit(unit, n);
    }
    static String pickedPhotos(int count) {
        return pick("Скачать выбранные (" + count + ")", "Завантажити вибрані (" + count + ")", "Download selected (" + count + ")");
    }
    static String photosCount(int count) {
        return pick("Фото: " + count, "Фото: " + count, "Photos: " + count);
    }
    static String photosSaved(int saved, int total) {
        return pick("Сохранено " + saved + " из " + total + " фото", "Збережено " + saved + " із " + total + " фото", "Saved " + saved + " of " + total + " photos");
    }


    // Video rest (0.5).
    static final String REST = pick("Видео-перерыв", "Відео-перерва", "Video break");
    static final String REST_NOTE = pick("Спокойная пауза с котозаем после просмотра", "Спокійна пауза з котозаєм після перегляду", "A calm break with the cabbit after watching");
    static final String REST_MODE = pick("Когда делать перерыв", "Коли робити перерву", "When to take a break");
    static final String REST_BY_VIDEOS = pick("После 100–300 видео", "Після 100–300 відео", "After 100–300 videos");
    static final String REST_BY_TIME = pick("Через 1–2 часа", "Через 1–2 години", "After 1–2 hours");
    static final String REST_VIDEOS = pick("Видео до перерыва", "Відео до перерви", "Videos before a break");
    static final String REST_MINUTES = pick("Минут до перерыва", "Хвилин до перерви", "Minutes before a break");
    static final String REST_MIN_UNIT = pick(" мин", " хв", " min");
    static final String REST_HD = pick("Скачать HD-версию", "Завантажити HD-версію", "Download the HD version");
    static final String REST_HD_NOTE = pick("Оригинал rest.mp4 на GitHub", "Оригінал rest.mp4 на GitHub", "The original rest.mp4 on GitHub");
    static final String REST_CONTINUE = pick("Продолжить", "Продовжити", "Continue");

    // TikTok-style profile, old-first sort and local decorations (0.5).
    static final String PROFILE_TIKTOK = pick("Профиль в стиле TikTok", "Профіль у стилі TikTok", "TikTok-style profile");
    static final String PROFILE_TIKTOK_NOTE = pick("Баннер сверху, аватарка, имя и био по центру.", "Банер зверху, аватарка, ім'я та біо по центру.", "Banner on top, avatar, name and bio centred.");
    static final String PROFILE_SORT = pick("Порядок видео и репостов", "Порядок відео та репостів", "Videos and reposts order");
    static final String PROFILE_SORT_NEW = pick("Новые", "Нові", "Newest");
    static final String PROFILE_SORT_OLD = pick("Старые", "Старі", "Oldest");
    static final String PROFILE_SORT_NOTE = pick("«Старые» — сначала давние видео и репосты.", "«Старі» — спочатку давні відео та репости.", "Oldest puts older videos and reposts first.");
    static final String PROFILE_CHECK = pick("Галочка у имени", "Галочка біля імені", "Checkmark by the name");
    static final String PROFILE_CHECK_NOTE = pick("Локальная отметка в своём профиле. Видна только на этом телефоне.", "Локальна позначка у своєму профілі. Видна лише на цьому телефоні.", "A local mark on your own profile. Shown only on this phone.");
    static final String PROFILE_BOOST = pick("Увеличить подписчиков и лайки", "Збільшити підписників і лайки", "Boost followers and likes");
    static final String PROFILE_BOOST_NOTE = pick("Меняет только числа на экране. Аккаунт и данные в TikTok не меняются.", "Змінює лише числа на екрані. Акаунт і дані в TikTok не змінюються.", "Changes only the numbers on screen. Your TikTok account and data stay untouched.");

    static String restBreak(int seconds) {
        int left = Math.max(0, seconds);
        String clock = String.format(Locale.ROOT, "%d:%02d", left / 60, left % 60);
        return pick("Перерыв " + clock, "Перерва " + clock, "Break " + clock);
    }

    // The walkthrough.
    static final String TUTORIAL_NEXT = pick("Далее", "Далі", "Next");
    static final String TUTORIAL_BACK = pick("Назад", "Назад", "Back");
    static final String TUTORIAL_DONE = pick("Готово", "Готово", "Done");
    static final String TUTORIAL_SKIP = pick("Пропустить", "Пропустити", "Skip");
    static final String[] TUTORIAL_TITLES = {
            pick("Добро пожаловать в CabbitTok", "Ласкаво просимо в CabbitTok", "Welcome to CabbitTok"),
            pick("Свой стиль", "Свій стиль", "Your own style"),
            pick("Зажми «Поделиться»", "Затисни «Поділитися»", "Hold Share"),
            pick("Приватность", "Приватність", "Privacy"),
            pick("Серии и чаты", "Серії та чати", "Streaks and chats"),
            pick("Твой профиль", "Твій профіль", "Your profile"),
            pick("Всё под рукой", "Все під рукою", "Everything at hand")};
    static final String[] TUTORIAL_WORDS = {
            pick("Все функции мода собраны в одном месте: профиль → меню → настройки TikTok → CabbitTok. Разделы открываются с главной страницы, а поиск сверху находит любую настройку.",
                    "Усі функції мода зібрано в одному місці: профіль → меню → налаштування TikTok → CabbitTok. Розділи відкриваються з головної сторінки, а пошук угорі знаходить будь-яке налаштування.",
                    "Every feature of the mod lives in one place: profile → menu → TikTok settings → CabbitTok. Sections open from the main page, and the search at the top finds any setting."),
            pick("В «Оформлении» выбираются акцент, тема, шрифт и значок приложения. Экраны TikTok остаются в своём родном стиле.",
                    "В «Оформленні» обираються акцент, тема, шрифт і значок застосунку. Екрани TikTok лишаються у своєму рідному стилі.",
                    "Appearance is where you pick the accent, theme, font and app icon. TikTok's own screens keep their native look."),
            pick("Долгое нажатие на «Поделиться» под видео открывает доп. опции: скачать видео без водяного знака, звук или кадр, скорость и скрыть автора. Скачать можно любое видео, даже если автор запретил.",
                    "Довге натискання на «Поділитися» під відео відкриває дод. опції: завантажити відео без водяного знака, звук або кадр, швидкість і приховати автора. Завантажити можна будь-яке відео, навіть якщо автор заборонив.",
                    "A long press on Share under a video opens more options: download the video without a watermark, the sound or a frame, the speed and hiding the author. Any video can be saved, even when its author turned that off."),
            pick("Режим призрака прячет, что ты в сети, читаешь, печатаешь и смотришь истории. Там же ссылки без слежки, а TikTok и переписки можно закрыть паролем.",
                    "Режим привида ховає, що ти в мережі, читаєш, друкуєш і дивишся історії. Там само посилання без стеження, а TikTok і листування можна закрити паролем.",
                    "Ghost mode hides that you're online, reading, typing and watching stories. Next to it are links without tracking, and TikTok and chats can be locked."),
            pick("Серии можно продлевать сами: мод отправит стикер, пока огонёк не погас. Во входящих чаты раскладываются по папкам, а лишнее убирается.",
                    "Серії можна продовжувати самостійно: мод надішле стікер, поки вогник не згас. У вхідних чати розкладаються по папках, а зайве прибирається.",
                    "Streaks can extend themselves: the mod sends a sticker before the flame goes out. The inbox sorts chats into folders and hides the clutter."),
            pick("В разделе «Профиль» лежат значки и оформление профиля. Их видят все, у кого CabbitTok.",
                    "У розділі «Профіль» лежать значки й оформлення профілю. Їх бачать усі, у кого CabbitTok.",
                    "Badges and profile appearance live under Profile. Everyone with CabbitTok sees them."),
            pick("Зажми «Главную» внизу, и откроются быстрые настройки: укачивание, производительность и призрак. Если телефон тормозит, включи режим производительности. Если настройке нужен перезапуск, снизу появится кнопка. Обучение открывается снова на главной CabbitTok.",
                    "Затисни «Головну» внизу, і відкриються швидкі налаштування: заколисування, продуктивність і привид. Якщо телефон гальмує, увімкни режим продуктивності. Якщо налаштуванню потрібен перезапуск, знизу з’явиться кнопка. Навчання відкривається знову на головній CabbitTok.",
                    "Hold Home at the bottom for quick settings: motion sickness, performance and ghost. If the phone stutters, turn on performance mode. When a setting needs a restart, a button appears at the bottom. The tour reopens from the CabbitTok main page.")};
    static final String[] TUTORIAL_PAGES = {null, "#1", null, "#9", "streaks", "#2", null};

    // First-run onboarding with the 3D mascot. Five short steps, in the same
    // three languages as the rest of the mod; the mascot's name stays the same
    // in Russian and Ukrainian and is transliterated in English.
    static final String MASCOT_TOUR_NAME = pick("Котокролик", "Котокролик", "Kotokrolyk");
    static final String MASCOT_TOUR_DRAG_HINT = pick("Потяни, чтобы повернуть", "Потягни, щоб повернути", "Drag to rotate");
    static final String MASCOT_TOUR_AGAIN = pick("Показать обучение снова", "Показати навчання знову", "Show the tour again");
    static final String[] MASCOT_TOUR_TITLES = {
            pick("Привет! Я Котокролик", "Привіт! Я Котокролик", "Hi! I'm Kotokrolyk"),
            pick("Разделы и поиск", "Розділи й пошук", "Sections and search"),
            pick("Оформление", "Оформлення", "Appearance"),
            pick("Приватность и защита", "Приватність і захист", "Privacy and security"),
            pick("Значки и обновления", "Значки й оновлення", "Badges and updates")};
    static final String[] MASCOT_TOUR_WORDS = {
            pick("Я котокролик — котозаяц CabbitTok. Помогу быстро разобраться, где что лежит: листай шаги или пропусти обучение, если уже всё знаешь.",
                    "Я котокролик — котозаєць CabbitTok. Допоможу швидко розібратися, де що лежить: гортай кроки або пропусти навчання, якщо вже все знаєш.",
                    "I'm a cabbit — the CabbitTok mascot. I'll show you around quickly: flip through the steps or skip the tour if you already know your way."),
            pick("Все разделы CabbitTok собраны на одной странице и идут сверху вниз. Строка поиска вверху находит нужную настройку по названию или описанию.",
                    "Усі розділи CabbitTok зібрано на одній сторінці, і вони йдуть згори вниз. Рядок пошуку вгорі знаходить потрібне налаштування за назвою чи описом.",
                    "All CabbitTok sections live on one page, stacked top to bottom. The search bar at the top finds a setting by its name or description."),
            pick("В разделе «Оформление» меняются акцент, тема, шрифт и значок приложения. Экраны TikTok при этом сохраняют свой родной вид.",
                    "У розділі «Оформлення» змінюються акцент, тема, шрифт і значок застосунку. Екрани TikTok при цьому зберігають свій рідний вигляд.",
                    "Appearance is where you change the accent, theme, font and app icon. TikTok's own screens keep their native look."),
            pick("Режим призрака скрывает, что ты в сети, читаешь или печатаешь. Замок закрывает вход в TikTok и переписки, а очистка ссылок убирает метки слежки.",
                    "Режим привида ховає, що ти в мережі, читаєш або друкуєш. Замок закриває вхід у TikTok і листування, а очищення посилань прибирає мітки стеження.",
                    "Ghost mode hides whether you're online, reading or typing. The lock protects TikTok and chats, and clean links strip tracking tags."),
            pick("В «Профиле» выбираются значки и оформление профиля, в «О проекте» — версия и обновления на GitHub. Обучение всегда можно запустить снова в «О моде».",
                    "У «Профілі» обираються значки й оформлення профілю, у «Про проєкт» — версія й оновлення на GitHub. Навчання завжди можна запустити знову в «Про мод».",
                    "Profile holds badges and profile appearance; About has the version and GitHub updates. You can replay this tour any time from About the mod.")};

    /** 0 for Russian, 1 for Ukrainian, 2 for everything else: for {@link Local}. */
    static int language3() {
        return RU ? 0 : UK ? 1 : 2;
    }

    static String pick(String russian, String ukrainian, String english) {
        if (RU) return russian;
        if (UK) return ukrainian;
        return english;
    }
}
