package cat.narezany.margyt;

import java.util.HashMap;
import java.util.Map;

/**
 * The words of the interface that were written in Russian where they are used.
 *
 * Most of what the mod says is in {@link Text}, in three languages. A good
 * deal of what arrived with 2.0 was not: it was Russian, typed straight into
 * the screen that shows it, so a phone set to English or Ukrainian got a
 * settings screen in two languages at once. Those words are looked up here by
 * the Russian they were written in, which is what the code still holds --
 * `Local.of("Назад")` -- and which is what comes back when the phone is
 * Russian, or when nobody has translated a line yet.
 */
final class Local {

    private Local() {}

    /** Russian -> Ukrainian, English. */
    private static final Map<String, String[]> BOOK = new HashMap<String, String[]>();

    static String of(String russian) {
        int language = Text.language3();
        if (language == 0 || russian == null) return russian;
        String[] said = BOOK.get(russian);
        return said == null ? russian : said[language - 1];
    }

    private static void add(String russian, String ukrainian, String english) {
        BOOK.put(russian, new String[] {ukrainian, english});
    }

    static {
add("Подписчики", "Підписники", "Followers");
add("Активность", "Активність", "Activity");
add("Система", "Система", "System");
add("Монетизация", "Монетизація", "Monetization");
add("Новый чат", "Новий чат", "New chat");
add("Чаты", "Чати", "Chats");
add("Откройте входящие ещё раз", "Відкрийте вхідні ще раз", "Reopen your inbox");
add("Настройки комментариев", "Налаштування коментарів", "Comment settings");
add("Формат чисел", "Формат чисел", "Number format");
add("Как в TikTok (1,2 тыс.)", "Як у TikTok (1,2 тис.)", "TikTok default (1.2K)");
add("Полностью (1 234)", "Повністю (1 234)", "Full (1,234)");
add("Полностью до миллиона", "Повністю до мільйона", "Full under one million");
add("Пункт «Прочитать всё» во входящих", "Пункт «Прочитати все» у вхідних", "Show Mark all as read in Inbox");
add("Прочитать всё", "Прочитати все", "Mark all as read");
add("Прочитать все сообщения и активность", "Позначити всі повідомлення й активність як прочитані", "Mark all messages and activity as read");
add("Сначала войдите в аккаунт TikTok", "Спочатку увійдіть в акаунт TikTok", "Sign in to TikTok first");
add("Отмечаю сообщения и активность прочитанными…", "Позначаю повідомлення й активність як прочитані…", "Marking messages and activity as read…");
add("Сообщения и активность отмечены прочитанными", "Повідомлення й активність позначено як прочитані", "Messages and activity marked as read");
add("Сообщения прочитаны. Активность прочитать не удалось — повторите.", "Повідомлення прочитано. Не вдалося прочитати активність. Спробуйте ще раз.", "Messages marked as read. Couldn't mark activity as read. Try again.");
add("Активность прочитана. Часть сообщений пока остаётся непрочитанной.", "Активність прочитано. Деякі повідомлення залишилися непрочитаними.", "Activity marked as read. Some messages are still unread.");
add("Не удалось прочитать сообщения и активность. Повторите; подробности в журнале мода.", "Не вдалося прочитати повідомлення й активність. Спробуйте ще раз. Подробиці в журналі мода.", "Couldn't mark messages and activity as read. Try again. See the mod log for details.");
add("Защита входа", "Захист входу", "App lock");
add("Защита входа в TikTok", "Захист входу в TikTok", "Lock TikTok");
add("Защита переписок", "Захист листування", "Lock chats");
add("Способ разблокировки", "Спосіб розблокування", "Unlock method");
add("Отпечаток или блокировка телефона", "Відбиток або блокування телефона", "Fingerprint or phone lock");
add("Код из 4 цифр", "Код із 4 цифр", "4-digit PIN");
add("Сменить код", "Змінити код", "Change PIN");
add("Нужен Android 9 или новее", "Потрібен Android 9 або новіший", "Requires Android 9 or later");
add("Поставь блокировку экрана в телефоне или выбери вход по коду", "Увімкни блокування екрана або вибери вхід за кодом", "Set up a phone screen lock or choose PIN unlock");
add("Для этого способа нужна блокировка экрана на Android 9 или новее", "Для цього способу потрібне блокування екрана на Android 9 або новішому", "This method requires a screen lock on Android 9 or later");
add("Придумай код из 4 цифр", "Придумай код із 4 цифр", "Choose a 4-digit PIN");
add("Повтори код", "Повтори код", "Re-enter the PIN");
add("Код сохранён", "Код збережено", "PIN saved");
add("Коды не совпали, ещё раз", "Коди не збігаються. Спробуй ще раз", "PINs didn't match. Try again");
add("Код сброшен: вход снова по блокировке телефона", "Код скинуто. Вхід знову через блокування телефона", "PIN reset. Use your phone lock to unlock.");
add("На телефоне нет блокировки: код можно сбросить только очисткой данных TikTok", "На телефоні немає блокування. Код можна скинути лише очищенням даних TikTok", "Your phone has no screen lock. Resetting the PIN requires clearing TikTok data.");
add("TikTok заблокирован", "TikTok заблоковано", "TikTok is locked");
add("Переписки", "Листування", "Chats");
add("Переписки скрыты", "Листування приховано", "Chats are locked");
add("Переписки открыты", "Листування відкрито", "Chats unlocked");
add("Введи код", "Введи код", "Enter your PIN");
add("Неверный код", "Неправильний код", "Incorrect PIN");
add("Слишком много попыток. Подожди", "Забагато спроб. Зачекай", "Too many attempts. Wait");
add("Забыл код", "Забув код", "Forgot PIN");
add("Разблокировать", "Розблокувати", "Unlock");
add("Стереть", "Стерти", "Delete");
add("Выйти", "Вийти", "Exit");
add("С возвращением", "З поверненням", "Welcome back");
add("Изменить", "Редагувати", "Edit");
add("Поделиться", "Поділитися", "Share");
add("Нечем открыть ссылку", "Немає чим відкрити посилання", "Nothing can open this link");
add("Точки на экране, чтобы не тошнило в дороге", "Крапки на екрані, щоб не нудило в дорозі", "Dots on the screen so you don't get sick on the road");
add("Защита от укачивания", "Захист від заколисування", "Motion sickness protection");
add("Реклама", "Реклама", "Advert");
add("Реклама пропущена", "Рекламу пропущено", "Advert skipped");
add("Вернуть", "Повернути", "Back");
add("Отправить", "Надіслати", "Send");
add("с", "с", "s");
add("в сети", "в мережі", "online");
add("был(а) давно", "був(-ла) давно", "seen a while ago");
add("ты тут?", "ти тут?", "you there?");
add("Прочитано", "Прочитано", "Seen");
add("Отправлено", "Надіслано", "Sent");
add("Основные", "Основні", "Primary");
add("Друзья", "Друзі", "Friends");
add("Учёба", "Навчання", "School");
add("привет, это я", "привіт, це я", "hi, it’s me");
add("Репосты", "Репости", "Reposts");
add("Понятно",
                "Зрозуміло",
                "Got it");
add("Прячь, двигай и перекрашивай что угодно", "Ховай, рухай і перефарбовуй що завгодно", "Hide, move and recolour anything");
add("Буквы пружинят, пока печатаешь", "Літери пружинять, поки друкуєш", "Letters bounce as you type");
add("Удалить все репосты разом", "Видалити всі репости разом", "Remove all reposts at once");
add("Нажми на что угодно в TikTok, чтобы спрятать, сдвинуть или перекрасить", "Натисни на що завгодно в TikTok, щоб сховати, зсунути чи перефарбувати", "Tap anything in TikTok to hide, move or recolour it");
add("Все репосты пропадут из профиля", "Усі репости зникнуть із профілю", "Every repost leaves your profile");
add("Никто не увидит, что ты в сети, читаешь или печатаешь, смотрел историю или профиль. «В сети» спрячется после перезапуска TikTok.", "Ніхто не побачить, що ти в мережі, читаєш чи друкуєш, дивився історію чи профіль. «В мережі» сховається після перезапуску TikTok.", "Nobody will see that you are online, reading or typing, or that you looked at their story or profile. Being online hides after TikTok restarts.");
add("Все", "Усі", "All");
add("ПОЗИЦИЯ", "ПОЗИЦІЯ", "POSITION");
add("центр", "центр", "centre");
add("сдвиг", "зсув", "offset");
add("Призрак", "Привид", "Ghost");
add("Режим призрака", "Режим привида", "Ghost mode");
add("Не показывать «в сети»", "Не показувати «в мережі»", "Do not show as online");
add("Не отправлять «прочитано»", "Не надсилати «прочитано»", "Do not send read receipts");
add("Не отправлять «печатает»", "Не надсилати «друкує»", "Do not send typing");
add("Не отмечать просмотр историй", "Не позначати перегляд історій", "Do not mark stories as seen");
add("Не отмечать посещение профилей", "Не позначати відвідування профілів", "Do not mark profile visits");
add("Изменённые", "Змінені", "Changed");
add("Изменённых элементов нет", "Змінених елементів немає", "Nothing has been changed");
add("Вернуть как было", "Повернути як було", "Put back as it was");
add("скрыт", "приховано", "hidden");
add("сдвинут", "зсунуто", "moved");
add("размер", "розмір", "size");
add("цвет", "колір", "colour");
add("вложенный / родитель", "вкладений / батьківський", "inner / parent");
add("Анимация набора текста", "Анімація набору тексту", "Typing animation");
add("Цвет акцента", "Колір акценту", "Accent colour");
add("Страна невыученных уроков", "Країна невивчених уроків", "Land of Unlearned Lessons");
add("Атлантида", "Атлантида", "Atlantis");
add("Чистые ссылки", "Чисті посилання", "Clean links");
add("Ссылки на видео без меток", "Посилання на відео без міток", "Video links without tags");
add("Ссылки без слежки", "Посилання без стеження", "Links without tracking");
add("назад", "тому", "ago");
add("Моушен блюр", "Моушн блюр", "Motion blur");
add("Размытие всего, что движется", "Розмиття всього, що рухається", "Blur on everything that moves");
add("Сила", "Сила", "Strength");
add("подписчиков", "підписників", "followers");
add("Лайки", "Вподобання", "Likes");
add("Комментарии", "Коментарі", "Comments");
add("Регион", "Регіон", "Region");
add("Пиратская республика", "Піратська республіка", "Pirate Republic");
add("Страна", "Країна", "Country");
add("Поиск страны", "Пошук країни", "Find a country");
add("Ничего не нашлось", "Нічого не знайшлося", "Nothing found");
add("Размытие при появлении", "Розмиття при появі", "Blur on appearing");
add("мягкая", "м'яка", "soft");
add("пружина", "пружина", "spring");
add("резкая", "різка", "sharp");
add("выскок", "виска", "pop-out");
add("быстро", "швидко", "fast");
add("плавно", "плавно", "smooth");
add("медленно", "повільно", "slow");
add("СЕТКА", "СІТКА", "GRID");
add("Выкл", "Вимк", "Off");
add("Центр и линии от углов", "Центр і лінії від кутів", "Centre and lines from corners");
add("Сдвиг идёт по линиям сетки", "Зсув іде по лініях сітки", "Moves go along the grid lines");
add("Мои репосты", "Мої репости", "My reposts");
add("Удалить все мои репосты", "Видалити всі мої репости", "Remove all my reposts");
add("Личные сообщения", "Особисті повідомлення", "Direct messages");
add("Папки чатов и полоса историй", "Папки чатів і смуга історій", "Chat folders and the stories strip");
add("Что скрыть во «Входящих»", "Що приховати у «Вхідних»", "What to hide in the inbox");
add("Без «в сети», «прочитано» и «печатает»", "Без «в мережі», «прочитано» і «друкує»", "No online, read or typing");
add("Чаты, серии, уведомления", "Чати, серії, сповіщення", "Chats, streaks, notifications");
add("Редактор интерфейса", "Редактор інтерфейсу", "Interface editor");
add("Открыть редактор", "Відкрити редактор", "Open the editor");
add("Откройте нужный экран TikTok", "Відкрийте потрібний екран TikTok", "Open the TikTok screen you want");
add("Сбросить все правки", "Скинути всі правки", "Reset every change");
add("Задачи  ·  Свернуть",
                "Завдання  ·  Згорнути",
                "Tasks  ·  Collapse");
add("Нет сетевых задач",
                "Немає мережевих завдань",
                "No network tasks");
add("Загрузка",
                "Завантаження",
                "Downloading");
add("Отменить",
                "Скасувати",
                "Cancel");
add("Повторить",
                "Повторити",
                "Retry");
add("Загрузка завершена",
                "Завантаження завершено",
                "Download finished");
add("Лучшее",
                "Найкраще",
                "Best");
add(" кбит/с",
                " кбіт/с",
                " kbit/s");
add("Фото ",
                "Фото ",
                "Photo ");
add("Отмена…",
                "Скасування…",
                "Cancelling…");
add("Готово",
                "Готово",
                "Done");
add("Без аккаунта",
                "Без акаунта",
                "No account");
add("Аккаунт ",
                "Акаунт ",
                "Account ");
add("Мод",
                "Мод",
                "Mod");
add("Этот аккаунт",
                "Цей акаунт",
                "This account");
add("Завершено",
                "Завершено",
                "Finished");
add("Отменено",
                "Скасовано",
                "Cancelled");
add("Ошибка",
                "Помилка",
                "Failed");
add("Сохранять комментарии",
                "Зберігати коментарі",
                "Save comments");
add("Сохранённые комментарии",
                "Збережені коментарі",
                "Saved comments");
add("Своё значение",
                "Власне значення",
                "Custom value");
add(" видео",
                " відео",
                " videos");
add("Количество видео",
                "Кількість відео",
                "Number of videos");
add("Отмена",
                "Скасувати",
                "Cancel");
add("Выбрать",
                "Вибрати",
                "Choose");
add("Введите число от 1 до 10000",
                "Введіть число від 1 до 10000",
                "Enter a number from 1 to 10000");
add("Не удалось выбрать количество",
                "Не вдалося вибрати кількість",
                "Could not set the number");
add("500 видео",
                "500 відео",
                "500 videos");
add("1000 видео",
                "1000 відео",
                "1000 videos");
add("Количество видео: 1–10000",
                "Кількість відео: 1–10000",
                "Number of videos: 1–10000");
add("Не удалось сохранить комментарии. Повторите загрузку при подключении к интернету.",
                "Не вдалося зберегти коментарі. Повторіть завантаження, коли буде інтернет.",
                "Could not save the comments. Download again when you are online.");
add("Количество комментариев: 1–1000",
                "Кількість коментарів: 1–1000",
                "Number of comments: 1–1000");
add("Больше комментариев — дольше загрузка и больше места. Популярные в приоритете. Лайки сохраняются на момент загрузки. Применяется к следующим офлайн-загрузкам.",
                "Більше коментарів — довше завантаження і більше місця. Популярні мають пріоритет. Вподобання зберігаються на момент завантаження. Діє для наступних офлайн-завантажень.",
                "More comments take longer to download and more space. Popular ones come first. Likes are saved as they were when downloaded. Applies to the next offline downloads.");
add("Комментарии офлайн",
                "Коментарі офлайн",
                "Offline comments");
add("Сохранить",
                "Зберегти",
                "Save");
add("Введите число от 1 до 1000",
                "Введіть число від 1 до 1000",
                "Enter a number from 1 to 1000");
add("ОК",
                "ОК",
                "OK");
add("Видео ",
                "Відео ",
                "Video ");
add("Сохранённых комментариев пока нет. Включите сохранение перед загрузкой офлайн-видео.",
                "Збережених коментарів поки немає. Увімкніть збереження перед завантаженням офлайн-відео.",
                "No saved comments yet. Turn saving on before downloading videos for offline.");
add("Закрыть",
                "Закрити",
                "Close");
add("Очередь занята. Повторите чуть позже.",
                "Черга зайнята. Повторіть трохи пізніше.",
                "The queue is busy. Try again a little later.");
add("Комментарии ещё загружаются.",
                "Коментарі ще завантажуються.",
                "The comments are still downloading.");
add("Для этого видео комментарии не сохранены. Включите сохранение перед его офлайн-загрузкой.",
                "Для цього відео коментарі не збережено. Увімкніть збереження перед його офлайн-завантаженням.",
                "No comments were saved for this video. Turn saving on before downloading it for offline.");
add("Сохранено: ",
                "Збережено: ",
                "Saved: ");
add(" · лайки на момент загрузки",
                " · вподобання на момент завантаження",
                " · likes as of the download");
add("У видео нет доступных комментариев.",
                "У відео немає доступних коментарів.",
                "This video has no comments available.");
add("Поделиться ZIP",
                "Поділитися ZIP",
                "Share as ZIP");
add("Не удалось прочитать архив комментариев.",
                "Не вдалося прочитати архів коментарів.",
                "Could not read the comment archive.");
add("Архив комментариев",
                "Архів коментарів",
                "Comment archive");
add("Не удалось открыть приложение для передачи ZIP.",
                "Не вдалося відкрити застосунок для передачі ZIP.",
                "Could not open an app to share the ZIP.");
add("Название",
                "Назва",
                "Name");
add("Автор",
                "Автор",
                "Author");
add("Применить",
                "Застосувати",
                "Apply");
add("Иконка",
                "Іконка",
                "Icon");
add("Копировать",
                "Копіювати",
                "Copy");
add("Текст",
                "Текст",
                "Text");
add("Сохранено",
                "Збережено",
                "Saved");
add("Предпросмотр",
                "Попередній перегляд",
                "Preview");
add("Выключить",
                "Вимкнути",
                "Switch off");
add("Включить",
                "Увімкнути",
                "Switch on");
add("Ещё",
                "Ще",
                "More");
add("Скопировано",
                "Скопійовано",
                "Copied");
add("Задачи",
                "Завдання",
                "Tasks");
add("Сохранено в ",
                "Збережено в ",
                "Saved to ");
add("Подсказки",
                "Підказки",
                "Hints");
add("Обучение",
                "Навчання",
                "Tutorial");
add("Выключен",
                "Вимкнено",
                "Off");
add("Время отправки",
                "Час надсилання",
                "Time to send");
add("Выше",
                "Вище",
                "Up");
add("Ниже",
                "Нижче",
                "Down");
add("Укажите цвет в формате #RRGGBB",
                "Вкажіть колір у форматі #RRGGBB",
                "Give the colour as #RRGGBB");
add("Назад",
                "Назад",
                "Back");
add("Настройки",
                "Налаштування",
                "Settings");
add("Включена",
                "Увімкнена",
                "On");
add("Выключена",
                "Вимкнена",
                "Off");
add("Реклама скрыта",
                "Рекламу приховано",
                "Ads hidden");
add("Реклама разрешена",
                "Рекламу дозволено",
                "Ads allowed");
add("Без водяного знака",
                "Без водяного знака",
                "No watermark");
add("Обычное сохранение",
                "Звичайне збереження",
                "Ordinary saving");
add("Откройте свой профиль",
                "Відкрийте свій профіль",
                "Open your profile");
add("Открыть настройки",
                "Відкрити налаштування",
                "Open settings");
add("Оформление",
                "Оформлення",
                "Appearance");
add("Разделы",
                "Розділи",
                "Sections");
add("Скачиваю", "Завантажую", "Downloading");
add("Фон", "Фон", "Backdrop");
add("Без шторки сверху", "Без шторки зверху", "No status bar");
add("Обычный", "Звичайний", "Regular");
add("Скрыть", "Сховати", "Hide");
add("промокод", "промокод", "promo code");
add("Продолжать с места остановки",
                "Продовжувати з місця зупинки",
                "Resume where you left off");
add("Профиль",
                "Профіль",
                "Profile");
add("Лента и видео",
                "Стрічка та відео",
                "Feed and video");
add("Инструменты",
                "Інструменти",
                "Tools");
add("О проекте",
                "Про проєкт",
                "About");
add("Серии и уведомления",
                "Серії та сповіщення",
                "Streaks and notifications");
add("Акцент меняет цвет кнопок и вкладок. Тема и шрифты отдельно.",
                "Акцент змінює колір кнопок і вкладок. Тема й шрифти окремо.",
                "The accent recolours buttons and tabs. Theme and fonts are separate.");
add("Удержание «Отправить» открывает скачивание и перемотку, удержание края видео ускоряет его.",
                "Утримання «Надіслати» відкриває завантаження й перемотування, утримання краю відео пришвидшує його.",
                "Hold Share for downloading and seeking; hold the edge of a video to speed it up.");
add("Скачивание, копии настроек, диагностика и журнал.",
                "Завантаження, копії налаштувань, діагностика й журнал.",
                "Downloads, settings backups, diagnostics and the diary.");
add("Автопродление серий и уведомления мода.",
                "Автопродовження серій і сповіщення мода.",
                "Streaks kept going on their own, and the mod's notifications.");
add("Акцент, тема и шрифты",
                "Акцент, тема та шрифти",
                "Accent, theme and fonts");
add("Просмотр, кнопки, защита экрана и регион",
                "Перегляд, кнопки, захист екрана та регіон",
                "Viewing, buttons, screen protection and region");
add("Скачивание, копии и диагностика",
                "Завантаження, копії та діагностика",
                "Downloads, backups and diagnostics");
add("Защита экрана",
                "Захист екрана",
                "Screen protection");
add("Потяните вниз, чтобы закрыть",
                "Потягніть униз, щоб закрити",
                "Pull down to close");
add("Серии",
                "Серії",
                "Streaks");
add("Серия ждёт продления",
                "Серія чекає на продовження",
                "A streak is waiting");
add("Откройте TikTok: автопродление сработает сразу",
                "Відкрийте TikTok: автопродовження спрацює одразу",
                "Open TikTok: it will be kept alive straight away");
add("Автопродление выключено",
                "Автопродовження вимкнено",
                "Keeping streaks alive is off");
add("точный будильник не разрешён (Android 12+: «Будильники и напоминания»)",
                "точний будильник не дозволено (Android 12+: «Будильники та нагадування»)",
                "exact alarms are not allowed (Android 12+: Alarms & reminders)");
add("экономия батареи не отключена для приложения",
                "економію батареї не вимкнено для застосунку",
                "battery saving is still on for the app");
add("уведомления приложения выключены",
                "сповіщення застосунку вимкнено",
                "the app's notifications are off");
add("время не выбрано",
                "час не вибрано",
                "no time chosen");
add("Готово: отправка в ",
                "Готово: надсилання о ",
                "Ready: sending at ");
add("Проверьте: ",
                "Перевірте: ",
                "Check: ");
add("Состояние неизвестно",
                "Стан невідомий",
                "State unknown");
add("Когда серия ждёт продления",
                "Коли серія чекає на продовження",
                "When a streak is waiting");
add("В %02d:%02d",
                "О %02d:%02d",
                "At %02d:%02d");
add("Время автопродления",
                "Час автопродовження",
                "Time to keep streaks alive");
add("В выбранное время устройства — одна отправка в день друзьям с действующим огоньком. Для точного запуска в фоне разрешите будильники и работу без ограничений батареи.",
                "У вибраний час пристрою — одне надсилання на день друзям із чинним вогником. Для точного запуску у фоні дозвольте будильники й роботу без обмежень батареї.",
                "At the chosen time on this device, one send a day to friends with a live flame. For it to run on time in the background, allow alarms and unrestricted battery use.");
add("Без расписания",
                "Без розкладу",
                "No schedule");
add("Обновление CabbitTok",
                "Оновлення CabbitTok",
                "CabbitTok update");
add(" с",
                " с",
                " s");
add("Графити",
                "Графіті",
                "Graffiti");
add("Блестящий",
                "Блискучий",
                "Shiny");
add("Косплей на ТикТок",
                "Косплей на ТікТок",
                "TikTok cosplay");
add("Глитч",
                "Глітч",
                "Glitch");
add("Точечная",
                "Крапкова",
                "Dotted");
add("Терминал",
                "Термінал",
                "Terminal");
add("Гламурная",
                "Гламурна",
                "Glamour");
add("Толстый котозаяц",
                "Товстий котозаєць",
                "Fat cabbit");
add("В папке пока пусто. Удерживайте диалог и выберите «Добавить в папку»",
                "У папці поки порожньо. Утримуйте діалог і виберіть «Додати в папку»",
                "The folder is empty for now. Hold a chat and choose \"Add to folder\"");
add("Добавить в папку",
                "Додати в папку",
                "Add to folder");
add("Новая папка",
                "Нова папка",
                "New folder");
add("Название папки",
                "Назва папки",
                "Folder name");
add("Создать",
                "Створити",
                "Create");
add("Введите название",
                "Введіть назву",
                "Enter a name");
add("Папок может быть не больше 12",
                "Папок може бути не більше 12",
                "There can be no more than 12 folders");
add("Добавлено в папку «",
                "Додано в папку «",
                "Added to folder \"");
add("Папка создана: ",
                "Папку створено: ",
                "Folder created: ");
add("Убрано из папки «",
                "Прибрано з папки «",
                "Removed from folder \"");
add("Чатов в папке: ",
                "Чатів у папці: ",
                "Chats in folder: ");
add("Переименовать",
                "Перейменувати",
                "Rename");
add("Состав папки",
                "Склад папки",
                "Folder contents");
add("Удалить папку",
                "Видалити папку",
                "Delete folder");
add("Чаты останутся на месте",
                "Чати залишаться на місці",
                "The chats stay where they are");
add("В папке нет чатов. Удерживайте диалог в списке и выберите «Добавить в папку».",
                "У папці немає чатів. Утримуйте діалог у списку й виберіть «Додати в папку».",
                "No chats in the folder. Hold a chat in the list and choose \"Add to folder\".");
add("Звонок",
                "Дзвінок",
                "Call");
add("В избранное",
                "До обраного",
                "To favourites");
add("Поздоровайтесь с ",
                "Привітайтеся з ",
                "Say hi to ");
add("Слова рекламы",
                "Слова реклами",
                "Advert words");
add("Видео, в описании которого есть такое слово, скрывается, а где его произносят в субтитрах — пропускается. По одному слову или фразе в строке.",
                "Відео, в описі якого є таке слово, приховується, а де його вимовляють у субтитрах — пропускається. По одному слову чи фразі в рядку.",
                "A video with such a word in its description is hidden, and where it is said in the subtitles that part is skipped. One word or phrase per line.");
add("Например: ggdrop, промокод",
                "Наприклад: ggdrop, промокод",
                "For example: ggdrop, promo code");
add("Встроенный список",
                "Вбудований список",
                "Built-in list");
add("Встроенные",
                "Вбудовані",
                "Built-in");
add("Сохранено. Сработает с новыми видео.",
                "Збережено. Спрацює з новими відео.",
                "Saved. It works from the next videos.");
add("Android спросит про микрофон: так мод слышит музыку TikTok. Сам микрофон не включается",
                "Android запитає про мікрофон: так мод чує музику TikTok. Сам мікрофон не вмикається",
                "Android will ask about the microphone: that is how the mod hears TikTok's music. The microphone itself is not turned on");
add("Без этого разрешения вибрация в ритм не работает",
                "Без цього дозволу вібрація в ритм не працює",
                "Beat vibration does not work without this permission");
add("Свои слова и встроенный список",
                "Свої слова і вбудований список",
                "Your own words and the built-in list");
add("Эффект прокрутки",
                "Ефект прокручування",
                "Scroll effect");
add("Сила эффекта",
                "Сила ефекту",
                "Effect strength");
add("Сбросить", "Скинути", "Reset");
add("Быстрые настройки", "Швидкі налаштування", "Quick settings");
add("Режим производительности", "Режим продуктивності", "Performance mode");
        add("Убирает живое размытие, вращение аватарок и тяжёлую анимацию. Помогает, когда телефон греется или TikTok тормозит.",
                "Прибирає живе розмиття, обертання аватарок і важку анімацію. Допомагає, коли телефон гріється або TikTok гальмує.",
                "Turns off live blur, avatar spin and heavy animation. Helps when the phone heats up or TikTok stutters.");
add("Все настройки CabbitTok", "Усі налаштування CabbitTok", "All CabbitTok settings");
add("Глубина при прокрутке",
                "Глибина під час прокручування",
                "Depth while scrolling");
add("Вибрация в ритм музыки",
                "Вібрація в ритм музики",
                "Vibrate to the music");
add("Вибрировать на",
                "Вібрувати на",
                "Vibrate on");
add("Сила вибрации",
                "Сила вібрації",
                "Vibration strength");
add("Режим Ambient",
                "Режим Ambient",
                "Ambient mode");
add("Пружинящие кнопки",
                "Пружні кнопки",
                "Springy buttons");
add("«Подписаться» подпрыгивает",
                "«Підписатися» підстрибує",
                "\"Follow\" bounces");
add("Плавное появление комментариев и чатов",
                "Плавна поява коментарів і чатів",
                "Comments and chats ease in");
add("Не отправлять просмотры видео",
                "Не надсилати перегляди відео",
                "Do not send video views");
add("Приватность",
                "Приватність",
                "Privacy");
add("Что TikTok узнаёт о вас: призрак, замок на вход и ссылки без меток слежки.",
                "Що TikTok дізнається про вас: привид, замок на вхід і посилання без міток стеження.",
                "What TikTok learns about you: ghost mode, the entry lock and links without tracking.");
add("Призрак, замок и чистые ссылки",
                "Привид, замок і чисті посилання",
                "Ghost, lock and clean links");
add("Ambient",
                "Ambient",
                "Ambient");
add("Без рекомендаций",
                "Без рекомендацій",
                "No recommendations");
add("Ни ленты «Для вас», ни кнопки «Главная»",
                "Ні стрічки «Для вас», ні кнопки «Головна»",
                "No For You feed and no Home button");
add("Анимации интерфейса",
                "Анімації інтерфейсу",
                "Interface animations");
add("Кнопки пружинят, списки плавно появляются",
                "Кнопки пружинять, списки плавно з'являються",
                "Buttons spring, lists ease in");
add("Чат в стиле TikTok",
                "Чат у стилі TikTok",
                "Chat in TikTok style");
add("Переписка в стиле TikTok",
                "Листування у стилі TikTok",
                "Chats in TikTok style");
add("Файл обновления пуст.",
                "Файл оновлення порожній.",
                "The update file is empty.");
add("Сервер вернул файл, который не является APK.",
                "Сервер повернув файл, який не є APK.",
                "The server returned a file that is not an APK.");
add("В APK нет версии для процессора этого телефона.",
                "У APK немає версії для процесора цього телефону.",
                "The APK has no build for this phone's processor.");
add("Файл обновления повреждён. Повторите загрузку.",
                "Файл оновлення пошкоджено. Повторіть завантаження.",
                "The update file is damaged. Download it again.");
add("Этот файл не является обновлением установленного приложения.",
                "Цей файл не є оновленням встановленого застосунку.",
                "This file is not an update of the installed app.");
add("Обновление требует более новой версии Android.",
                "Оновлення потребує новішої версії Android.",
                "The update needs a newer version of Android.");
add("Сервер предложил более старую сборку приложения.",
                "Сервер запропонував старішу збірку застосунку.",
                "The server offered an older build of the app.");
add("Подпись обновления отличается от установленной сборки. Нужен APK с той же подписью.",
                "Підпис оновлення відрізняється від встановленої збірки. Потрібен APK з тим самим підписом.",
                "The update's signature differs from the installed build. An APK with the same signature is needed.");
add("Басы",
                "Баси",
                "Bass");
add("Весь ритм",
                "Весь ритм",
                "The whole beat");
add("Слабо",
                "Слабко",
                "Weak");
add("Средне",
                "Середньо",
                "Medium");
add("Сильно",
                "Сильно",
                "Strong");
add("Мягко",
                "М'яко",
                "Soft");
add("Обычно",
                "Звичайно",
                "Normal");
add("Без эффекта",
                "Без ефекту",
                "No effect");
add("Куб",
                "Куб",
                "Cube");
add("Глубина",
                "Глибина",
                "Depth");
add("Стопка",
                "Стос",
                "Stack");
add("Отдаление",
                "Віддалення",
                "Zoom out");
add("Наклон",
                "Нахил",
                "Tilt");
add("Затухание",
                "Згасання",
                "Fade");
add("Нарезанный",
                "Нарезаний",
                "Narezany");
add("H.264 для слабых телефонов", "H.264 для слабких телефонів", "H.264 for weak phones");
add("Антивыгорание", "Антивигорання", "Anti burn-in");
add("Быстрые параметры", "Швидкі параметри", "Quick settings");
add("Быстрый режим", "Швидкий режим", "Fast mode");
add("Внешний вид", "Зовнішній вигляд", "Appearance");
add("Значок", "Значок", "Icon");
add("Значок приложения", "Значок застосунку", "App icon");
add("Импорт", "Імпорт", "Import");
add("Импорт настроек", "Імпорт налаштувань", "Import settings");
add("Качество видео", "Якість відео", "Video quality");
add("Кнопка «Не интересно»", "Кнопка «Не цікаво»", "\"Not interested\" button");
add("Наверх", "Вгору", "To the top");
add("Настроить", "Налаштувати", "Set up");
add("Не получилось открыть картинку", "Не вдалося відкрити картинку", "Couldn't open the picture");
add("О версии", "Про версію", "About this version");
add("Общение", "Спілкування", "Messaging");
add("Поиск", "Пошук", "Search");
add("Проверить", "Перевірити", "Check");
add("Проверить обновления", "Перевірити оновлення", "Check for updates");
add("Точки по краям экрана двигаются вместе с машиной, как на iPhone. Глазам становится понятно, что ты едешь, и меньше укачивает.",
                "Точки по краях екрана рухаються разом з машиною, як на iPhone. Очам стає зрозуміло, що ти їдеш, і менше заколисує.",
                "Dots along the screen edges move with the car, like on iPhone. Your eyes can tell you're moving, so you get less carsick.");
add("Укачивание", "Заколисування", "Motion sickness");
add("Функции", "Функції", "Features");
add("Экспорт настроек", "Експорт налаштувань", "Export settings");
add("включено", "увімкнено", "on");
add("выключено", "вимкнено", "off");
add("О моде", "Про мод", "About the mod");
add("Показать обучение снова", "Показати навчання знову", "Show the tour again");
add("Котокролик — потяни, чтобы повернуть", "Котокролик — потягни, щоб повернути", "Kotokrolyk — drag to rotate");
add("Точки по краям экрана против укачивания", "Точки по краях екрана проти заколисування", "Edge dots against motion sickness");
add("Меньше анимации для слабых телефонов", "Менше анімації для слабких телефонів", "Less animation on weak phones");
add("Скрыть «в сети», прочтения и набор", "Сховати «в мережі», прочитання й набір", "Hide “online”, read receipts and typing");
add("Все разделы", "Усі розділи", "All sections");
add("Лента на весь экран", "Стрічка на весь екран", "Full-screen feed");
add("Объёмное движение ленты", "Об’ємний рух стрічки", "Depth motion in the feed");
add("Не показывать эфиры", "Не показувати ефіри", "Don’t show live rooms");
add("Не показывать фото", "Не показувати фото", "Don’t show photo posts");
add("Не показывать истории", "Не показувати історії", "Don’t show stories");
add("В меню видео", "У меню відео", "In the video menu");
add("Возвращаться к тому же моменту", "Повертатися до того самого моменту", "Return to the same moment");
add("Мягче для процессора", "М’якше для процесора", "Easier on the processor");
add("Не сбрасывать скорость", "Не скидати швидкість", "Keep the playback speed");
add("Полосы вокруг видео светятся его цветами", "Смуги навколо відео світяться його кольорами", "Bars around the video glow with its colours");
add("Вибрация в ритм звука", "Вібрація в ритм звуку", "Vibration in time with the sound");
add("Частота кадров", "Частота кадрів", "Frame rate");
add("Глаз в ленте включает приглушение", "Око в стрічці вмикає приглушення", "The eye in the feed turns dimming on");
add("Скачивать без логотипа TikTok", "Завантажувати без логотипа TikTok", "Download without the TikTok logo");
add("Всегда предлагать скачивание", "Завжди пропонувати завантаження", "Always offer to download");
add("Сохранять аватарки в галерею", "Зберігати аватарки в галерею", "Save avatars to the gallery");
add("Сохранять стикеры в галерею", "Зберігати стікери в галерею", "Save stickers to the gallery");
add("Автоматически отправлять серию", "Автоматично надсилати серію", "Send the streak automatically");
add("Сообщения в TikTok", "Повідомлення в TikTok", "Messages in TikTok");
add("Акции и предложения", "Акції та пропозиції", "Deals and offers");
add("Остальные уведомления", "Інші сповіщення", "Other notifications");
add("Не спрашивать о включении", "Не питати про ввімкнення", "Don’t ask to turn them on");
add("Системные настройки", "Системні налаштування", "System settings");
add("Отметить всё прочитанным", "Позначити все прочитаним", "Mark everything as read");
add("Появление букв, курсор и искры", "Поява літер, курсор і іскри", "Letters appearing, the cursor and sparks");
add("Без метки и «ответь другу»", "Без мітки та «відповідай другу»", "No tracking tag or “reply to a friend”");
add("Размытие ленты, профиля и чатов", "Розмиття стрічки, профілю й чатів", "Blur of the feed, profile and chats");
add("Нужен Android 12 или новее", "Потрібен Android 12 або новіший", "Needs Android 12 or later");
add("Отклик на нажатие", "Відгук на натискання", "Response to taps");
add("Анимация подписки", "Анімація підписки", "Follow animation");
add("Мягкое появление списков", "М’яка поява списків", "Gentle list appearance");
add("Сменить регион и ленту TikTok", "Змінити регіон і стрічку TikTok", "Change the region and TikTok feed");
add("Цвета фона, карточек и текста", "Кольори фону, карток і тексту", "Background, card and text colours");
add("Свой файл шрифта", "Свій файл шрифту", "Your own font file");
add("Системные", "Системні", "System");
add("Свой файл эмодзи", "Свій файл емодзі", "Your own emoji file");
add("Вращение вокруг оси", "Обертання навколо осі", "Spin around the axis");
add("Флаги TikTok", "Прапорці TikTok", "TikTok flags");
add("Меняйте осторожно: они влияют на работу TikTok", "Змінюйте обережно: вони впливають на роботу TikTok", "Change with care: they affect how TikTok works");
add("Часть флагов отложена", "Частину прапорців відкладено", "Some flags are postponed");
add("Нажми, чтобы применить их снова", "Натисни, щоб застосувати їх знову", "Tap to apply them again");
add("Загружаю список флагов", "Завантажую список прапорців", "Loading the flag list");
add("Как пользоваться CabbitTok", "Як користуватися CabbitTok", "How to use CabbitTok");
add("Показать знакомство с котозаяцем", "Показати знайомство з котозаєм", "Show the Kotozayats introduction");
add("Котозаяц", "Котозаєць", "Kotozayats");
        add("Значки и оформление профиля.",
                "Значки й оформлення профілю.",
                "Badges and profile appearance.");
        add("Здесь находятся версия мода и обновления.",
                "Тут версія мода й оновлення.",
                "Here are the mod version and updates.");
        add("Значки и аккаунт",
                "Значки й акаунт",
                "Badges and account");
        add("Версия и обновления",
                "Версія й оновлення",
                "Version and updates");

    }
}
