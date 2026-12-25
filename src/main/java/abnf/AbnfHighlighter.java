package abnf;

import com.intellij.lexer.Lexer;
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors;
import com.intellij.openapi.editor.HighlighterColors;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.SyntaxHighlighter;
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase;
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;

import static com.intellij.openapi.editor.colors.TextAttributesKey.createTextAttributesKey;

public final class AbnfHighlighter extends SyntaxHighlighterBase {
    static final TextAttributesKey DEFINITION =
            createTextAttributesKey("ABNF_DEFINITION", DefaultLanguageHighlighterColors.FUNCTION_DECLARATION);
    static final TextAttributesKey REFERENCE =
            createTextAttributesKey("ABNF_REFERENCE", DefaultLanguageHighlighterColors.IDENTIFIER);
    static final TextAttributesKey CORE_RULE =
            createTextAttributesKey("ABNF_CORE_RULE", DefaultLanguageHighlighterColors.KEYWORD);
    static final TextAttributesKey STRING =
            createTextAttributesKey("ABNF_STRING", DefaultLanguageHighlighterColors.STRING);
    static final TextAttributesKey NUMERIC_VALUE =
            createTextAttributesKey("ABNF_NUMERIC_VALUE", DefaultLanguageHighlighterColors.CONSTANT);
    static final TextAttributesKey REPEAT =
            createTextAttributesKey("ABNF_REPEAT", DefaultLanguageHighlighterColors.NUMBER);
    static final TextAttributesKey PROSE =
            createTextAttributesKey("ABNF_PROSE", DefaultLanguageHighlighterColors.METADATA);
    static final TextAttributesKey COMMENT =
            createTextAttributesKey("ABNF_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT);
    static final TextAttributesKey OPERATOR =
            createTextAttributesKey("ABNF_OPERATOR", DefaultLanguageHighlighterColors.OPERATION_SIGN);
    static final TextAttributesKey PARENTHESES =
            createTextAttributesKey("ABNF_PARENTHESES", DefaultLanguageHighlighterColors.PARENTHESES);
    static final TextAttributesKey BRACKETS =
            createTextAttributesKey("ABNF_BRACKETS", DefaultLanguageHighlighterColors.BRACKETS);

    @Override
    public Lexer getHighlightingLexer() {
        return new AbnfHighlightingLexer();
    }

    @Override
    public TextAttributesKey[] getTokenHighlights(IElementType type) {
        return pack(keyFor(type));
    }

    private static TextAttributesKey keyFor(IElementType type) {
        if (type == AbnfTypes.NAME) return REFERENCE;
        if (type == AbnfTypes.STRING) return STRING;
        if (type == AbnfTypes.NUM_VAL || type == AbnfHighlightingLexer.NUM_VAL_DIGITS) return NUMERIC_VALUE;
        if (type == AbnfHighlightingLexer.NUM_VAL_SEPARATOR) return OPERATOR;
        if (type == AbnfTypes.PROSE) return PROSE;
        if (type == AbnfTypes.COMMENT) return COMMENT;
        if (type == AbnfTypes.NUMBER) return REPEAT;
        if (type == AbnfTypes.STAR || type == AbnfTypes.HASH
                || AbnfTypes.ASSIGNS.contains(type) || AbnfTypes.BARS.contains(type)) return OPERATOR;
        if (type == AbnfTypes.LPAREN || type == AbnfTypes.RPAREN) return PARENTHESES;
        if (type == AbnfTypes.LBRACKET || type == AbnfTypes.RBRACKET) return BRACKETS;
        if (type == TokenType.BAD_CHARACTER) return HighlighterColors.BAD_CHARACTER;
        return null;
    }

    public static final class Factory extends SyntaxHighlighterFactory {
        @Override
        public SyntaxHighlighter getSyntaxHighlighter(Project project, VirtualFile file) {
            return new AbnfHighlighter();
        }
    }
}
