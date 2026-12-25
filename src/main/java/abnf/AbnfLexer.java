package abnf;

import com.intellij.lexer.LexerBase;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;

/** Stateless hand-written lexer, so incremental re-highlighting can restart at any token. */
public final class AbnfLexer extends LexerBase {
    private CharSequence buffer = "";
    private int start;
    private int end;
    private int limit;
    private IElementType type;

    @Override
    public void start(CharSequence buffer, int startOffset, int endOffset, int initialState) {
        this.buffer = buffer;
        this.limit = endOffset;
        this.end = startOffset;
        advance();
    }

    @Override
    public int getState() {
        return 0;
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
        return buffer;
    }

    @Override
    public int getBufferEnd() {
        return limit;
    }

    @Override
    public void advance() {
        start = end;
        type = start < limit ? next() : null;
    }

    private IElementType next() {
        char c = buffer.charAt(end++);
        switch (c) {
            case ';':
                while (end < limit && !isNewline(buffer.charAt(end))) end++;
                return AbnfTypes.COMMENT;
            case '=':
                if (peek(0) == '/') {
                    end++;
                    return AbnfTypes.ASSIGN_ADD;
                }
                return AbnfTypes.ASSIGN;
            case '/': return AbnfTypes.SLASH;
            case '|': return AbnfTypes.PIPE;
            case '*': return AbnfTypes.STAR;
            case '#': return AbnfTypes.HASH;
            case '(': return AbnfTypes.LPAREN;
            case ')': return AbnfTypes.RPAREN;
            case '[': return AbnfTypes.LBRACKET;
            case ']': return AbnfTypes.RBRACKET;
            case '"':
                quoted('"');
                return AbnfTypes.STRING;
            case '<':
                quoted('>');
                return AbnfTypes.PROSE;
            case '%':
                return percent();
            default:
        }
        if (isSpace(c)) {
            while (end < limit && isSpace(buffer.charAt(end))) end++;
            return TokenType.WHITE_SPACE;
        }
        if (isDigit(c)) {
            while (end < limit && isDigit(buffer.charAt(end))) end++;
            return AbnfTypes.NUMBER;
        }
        if (isAlpha(c)) {
            // '_' is not legal in a rule name; accepted here so the annotator can say so clearly.
            while (end < limit && isNamePart(buffer.charAt(end))) end++;
            return AbnfTypes.NAME;
        }
        return TokenType.BAD_CHARACTER;
    }

    private IElementType percent() {
        switch (peek(0)) {
            case 's': case 'S': case 'i': case 'I': // RFC 7405
                if (peek(1) == '"') {
                    end += 2;
                    quoted('"');
                    return AbnfTypes.STRING;
                }
                return TokenType.BAD_CHARACTER;
            case 'b': case 'B': case 'd': case 'D': case 'x': case 'X':
                end++;
                // Greedy: malformed values stay one token and are reported by the annotator.
                while (end < limit && isNumValPart(buffer.charAt(end))) end++;
                return AbnfTypes.NUM_VAL;
            default:
                return TokenType.BAD_CHARACTER;
        }
    }

    /** Consumes up to and including the closing character, but never past the end of the line. */
    private void quoted(char close) {
        while (end < limit && !isNewline(buffer.charAt(end))) {
            if (buffer.charAt(end++) == close) return;
        }
    }

    private char peek(int offset) {
        return end + offset < limit ? buffer.charAt(end + offset) : 0;
    }

    private static boolean isNewline(char c) {
        return c == '\n' || c == '\r';
    }

    private static boolean isSpace(char c) {
        return c == ' ' || c == '\t' || c == '\f' || isNewline(c);
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isAlpha(char c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z';
    }

    private static boolean isNamePart(char c) {
        return isAlpha(c) || isDigit(c) || c == '-' || c == '_';
    }

    private static boolean isNumValPart(char c) {
        return isAlpha(c) || isDigit(c) || c == '-' || c == '.';
    }
}
