package abnf;

import com.intellij.lexer.LexerBase;
import com.intellij.psi.tree.IElementType;

/**
 * Highlighting-only lexer: splits a numeric value such as {@code %x41-5A} into its constants
 * ({@code %x41}, {@code 5A}) and separators ({@code -}, {@code .}), so the separators can be coloured
 * as operators. The base prefix stays part of the first constant. The parser keeps using {@link AbnfLexer}, which sees one NUM_VAL token.
 */
final class AbnfHighlightingLexer extends LexerBase {
    static final IElementType NUM_VAL_DIGITS = new AbnfTypes.Type("NUM_VAL_DIGITS");
    static final IElementType NUM_VAL_SEPARATOR = new AbnfTypes.Type("NUM_VAL_SEPARATOR");

    private final AbnfLexer delegate = new AbnfLexer();
    private int start;
    private int end;
    private IElementType type;

    @Override
    public void start(CharSequence buffer, int startOffset, int endOffset, int initialState) {
        delegate.start(buffer, startOffset, endOffset, 0);
        end = startOffset;
        next();
    }

    /** Non-zero inside a numeric value, so incremental re-highlighting only restarts at whole tokens. */
    @Override
    public int getState() {
        return start == delegate.getTokenStart() ? 0 : 1;
    }

    @Override
    public IElementType getTokenType() {
        return type;
    }

    @Override
    public int getTokenStart() {
        return start;
    }

    @Override
    public int getTokenEnd() {
        return end;
    }

    @Override
    public CharSequence getBufferSequence() {
        return delegate.getBufferSequence();
    }

    @Override
    public int getBufferEnd() {
        return delegate.getBufferEnd();
    }

    @Override
    public void advance() {
        if (end >= delegate.getTokenEnd()) delegate.advance();
        next();
    }

    private void next() {
        start = end;
        IElementType outer = delegate.getTokenType();
        if (outer != AbnfTypes.NUM_VAL) {
            type = outer;
            end = delegate.getTokenEnd();
            return;
        }
        CharSequence buffer = delegate.getBufferSequence();
        int limit = delegate.getTokenEnd();
        if (start != delegate.getTokenStart() && isSeparator(buffer.charAt(start))) {
            type = NUM_VAL_SEPARATOR;
            end = start + 1;
        } else {
            type = NUM_VAL_DIGITS;
            // The first constant includes the base prefix, e.g. "%x41".
            end = start == delegate.getTokenStart() ? Math.min(start + 2, limit) : start + 1;
            while (end < limit && !isSeparator(buffer.charAt(end))) end++;
        }
    }

    private static boolean isSeparator(char c) {
        return c == '-' || c == '.';
    }
}
