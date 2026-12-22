package cat.narezany.margyt;

import android.app.Activity;

final class ProfileTrack {
    private ProfileTrack() {}

    static void prove(final Activity activity, final Runnable then) {
        if (!CommentProof.available()) {
            Screen.say(Local.of("Подтверди аккаунт в настройках CabbitTok, раздел «Профиль»"));
            return;
        }
        final android.app.Dialog wait = Popup.shown(activity, Local.of("Подтверждаю аккаунт, это займёт до минуты"));
        CommentProof.start((proved, said) -> {
            try {
                if (wait != null && wait.isShowing()) wait.dismiss();
            } catch (Throwable ignored) {
            }
            if (proved) {
                Mine.ask(null);
                then.run();
            } else {
                Screen.say(Local.of("Не получилось подтвердить аккаунт автоматически. Подтверди его в настройках CabbitTok, раздел «Профиль»"));
            }
        });
    }
}
