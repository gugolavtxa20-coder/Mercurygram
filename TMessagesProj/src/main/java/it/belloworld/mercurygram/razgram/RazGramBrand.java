package it.belloworld.mercurygram.razgram;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * UI-only brand rewriter for strings returned by LocaleController (including
 * server-synced langpack strings). Never touches URLs, emails, handles,
 * package names, or technical keys.
 */
public final class RazGramBrand {

    private static final Set<String> SKIP_KEYS = new HashSet<>(Arrays.asList(
            "LanguageName",
            "English",
            "LanguageNameInEnglish",
            "LanguageCode",
            "TelegramApi",
            "TelegramFAQ",
            "TelegramPrivacyPolicy",
            "TelegramToS",
            "AppName",
            "AppNameBeta"
    ));

    private static final Pattern PROTECT_PATTERN = Pattern.compile(
            "https?://[^\\s<>\"')]+|"
                    + "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}|"
                    + "@[a-zA-Z0-9_]+|"
                    + "\\b(?:[a-z0-9-]+\\.)*telegram\\.(?:org|me|dog|com)\\b[^\\s<>\"')]*|"
                    + "\\bt\\.me/[^\\s<>\"')]*|"
                    + "\\b(?:org\\.telegram|it\\.belloworld)\\.[a-zA-Z0-9_.]*|"
                    + "\\btelegramsupport\\b|"
                    + "\\bTelegramBots\\b|"
                    + "\\bTelegramDesktop\\b",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern STANDALONE_TELEGRAM = Pattern.compile(
            "(?<![A-Za-z0-9_/.])Telegram(?![A-Za-z0-9_/.])"
    );

    private RazGramBrand() {
    }

    public static String rewriteUiString(String key, String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }
        if (key != null && SKIP_KEYS.contains(key)) {
            return value;
        }
        if (!value.contains("Telegram") && !value.contains("Mercurygram")) {
            return value;
        }

        Matcher matcher = PROTECT_PATTERN.matcher(value);
        StringBuffer protectedBuf = new StringBuffer();
        java.util.ArrayList<String> saved = null;
        while (matcher.find()) {
            if (saved == null) {
                saved = new java.util.ArrayList<>(4);
            }
            String token = "\u0000RG" + saved.size() + "\u0000";
            saved.add(matcher.group());
            matcher.appendReplacement(protectedBuf, Matcher.quoteReplacement(token));
        }
        String text;
        if (saved == null) {
            text = value;
        } else {
            matcher.appendTail(protectedBuf);
            text = protectedBuf.toString();
        }

        text = text.replace("Функции, специфичные для Mercurygram", "Функции и настройки RazGram");
        text = text.replace("Features specific to Mercurygram", "RazGram features and customization");
        text = text.replace("Звёзды Telegram", "Звёзды RazGram");
        text = text.replace("Telegram для бизнеса", "RazGram для бизнеса");
        text = text.replace("Telegram Premium", "RazGram Premium");
        text = text.replace("Telegram Stars", "RazGram Stars");
        text = text.replace("Telegram Business", "RazGram Business");
        if (text.contains("Mercurygram")) {
            text = text.replace("Mercurygram", "RazGram");
        }
        if (text.contains("Telegram")) {
            text = STANDALONE_TELEGRAM.matcher(text).replaceAll("RazGram");
        }

        if (saved != null) {
            for (int i = 0; i < saved.size(); i++) {
                text = text.replace("\u0000RG" + i + "\u0000", saved.get(i));
            }
        }
        return text;
    }
}
