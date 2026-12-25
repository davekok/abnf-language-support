package abnf;

import com.intellij.lang.Language;

public final class AbnfLanguage extends Language {
    public static final AbnfLanguage INSTANCE = new AbnfLanguage();

    private AbnfLanguage() {
        super("ABNF");
    }

    /** RFC 5234 section 2.1: rule names are case-insensitive. Also makes Find Usages search that way. */
    @Override
    public boolean isCaseSensitive() {
        return false;
    }
}
