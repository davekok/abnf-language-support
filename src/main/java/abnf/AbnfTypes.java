package abnf;

import com.intellij.psi.TokenType;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.IFileElementType;
import com.intellij.psi.tree.TokenSet;

/** Token types (from the lexer) and node types (from the parser). */
public interface AbnfTypes {
    final class Type extends IElementType {
        Type(String debugName) {
            super(debugName, AbnfLanguage.INSTANCE);
        }
    }

    IFileElementType FILE = new IFileElementType(AbnfLanguage.INSTANCE);

    // Tokens
    IElementType NAME = new Type("NAME");
    IElementType NUMBER = new Type("NUMBER");
    IElementType STRING = new Type("STRING");
    IElementType NUM_VAL = new Type("NUM_VAL");
    IElementType PROSE = new Type("PROSE");
    IElementType COMMENT = new Type("COMMENT");
    IElementType ASSIGN = new Type("=");
    IElementType ASSIGN_ADD = new Type("=/");
    IElementType SLASH = new Type("/");
    IElementType PIPE = new Type("|");
    IElementType STAR = new Type("*");
    IElementType HASH = new Type("#");
    IElementType LPAREN = new Type("(");
    IElementType RPAREN = new Type(")");
    IElementType LBRACKET = new Type("[");
    IElementType RBRACKET = new Type("]");

    // Nodes
    IElementType RULE = new Type("RULE");
    IElementType EXTENSION = new Type("EXTENSION");
    IElementType RULE_REF = new Type("RULE_REF");
    IElementType ALTERNATION = new Type("ALTERNATION");
    IElementType CONCATENATION = new Type("CONCATENATION");
    IElementType REPETITION = new Type("REPETITION");
    IElementType REPEAT = new Type("REPEAT");
    IElementType GROUP = new Type("GROUP");
    IElementType OPTION = new Type("OPTION");

    TokenSet WHITE_SPACES = TokenSet.create(TokenType.WHITE_SPACE);
    TokenSet COMMENTS = TokenSet.create(COMMENT);
    TokenSet STRINGS = TokenSet.create(STRING);
    TokenSet NAMES = TokenSet.create(NAME);
    TokenSet LITERALS = TokenSet.create(STRING, NUM_VAL, PROSE);
    TokenSet ASSIGNS = TokenSet.create(ASSIGN, ASSIGN_ADD);
    TokenSet BARS = TokenSet.create(SLASH, PIPE);
    TokenSet REPEAT_START = TokenSet.create(NUMBER, STAR, HASH);
}
