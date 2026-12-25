package abnf;

import com.intellij.lang.ASTNode;
import com.intellij.lang.PsiBuilder;
import com.intellij.lang.PsiParser;
import com.intellij.psi.tree.IElementType;

/**
 * Recursive descent parser. A rule starts at a name followed by '=' or '=/', which is unambiguous
 * without looking at line breaks; the indentation rules are checked by {@link AbnfAnnotator}.
 */
public final class AbnfParser implements PsiParser {
    @Override
    public ASTNode parse(IElementType root, PsiBuilder b) {
        PsiBuilder.Marker file = b.mark();
        while (!b.eof()) {
            if (atRule(b)) {
                rule(b);
            } else {
                skipToRule(b, "Rule definition expected: name = elements");
            }
        }
        file.done(root);
        return b.getTreeBuilt();
    }

    private static boolean atRule(PsiBuilder b) {
        return b.getTokenType() == AbnfTypes.NAME && AbnfTypes.ASSIGNS.contains(b.lookAhead(1));
    }

    private static void skipToRule(PsiBuilder b, String message) {
        PsiBuilder.Marker error = b.mark();
        while (!b.eof() && !atRule(b)) b.advanceLexer();
        error.error(message);
    }

    private static void rule(PsiBuilder b) {
        PsiBuilder.Marker rule = b.mark();
        boolean extension = b.lookAhead(1) == AbnfTypes.ASSIGN_ADD;
        if (extension) {
            // In 'name =/ ...' the name refers to the rule being extended.
            PsiBuilder.Marker ref = b.mark();
            b.advanceLexer();
            ref.done(AbnfTypes.RULE_REF);
        } else {
            b.advanceLexer();
        }
        b.advanceLexer();
        alternation(b);
        if (!b.eof() && !atRule(b)) skipToRule(b, "Unexpected token");
        rule.done(extension ? AbnfTypes.EXTENSION : AbnfTypes.RULE);
    }

    private static void alternation(PsiBuilder b) {
        PsiBuilder.Marker alternation = b.mark();
        concatenation(b);
        while (AbnfTypes.BARS.contains(b.getTokenType())) {
            if (b.getTokenType() == AbnfTypes.PIPE) {
                PsiBuilder.Marker pipe = b.mark();
                b.advanceLexer();
                pipe.error("ABNF separates alternatives with '/', not '|'");
            } else {
                b.advanceLexer();
            }
            concatenation(b);
        }
        alternation.done(AbnfTypes.ALTERNATION);
    }

    private static void concatenation(PsiBuilder b) {
        if (!atElement(b)) {
            b.error("Element expected");
            return;
        }
        PsiBuilder.Marker concatenation = b.mark();
        while (atElement(b)) repetition(b);
        concatenation.done(AbnfTypes.CONCATENATION);
    }

    private static boolean atElement(PsiBuilder b) {
        return AbnfTypes.REPEAT_START.contains(b.getTokenType()) || atPlainElement(b);
    }

    private static boolean atPlainElement(PsiBuilder b) {
        IElementType t = b.getTokenType();
        return AbnfTypes.LITERALS.contains(t) || t == AbnfTypes.LPAREN || t == AbnfTypes.LBRACKET
                || t == AbnfTypes.NAME && !atRule(b);
    }

    private static void repetition(PsiBuilder b) {
        PsiBuilder.Marker repetition = b.mark();
        if (AbnfTypes.REPEAT_START.contains(b.getTokenType())) {
            PsiBuilder.Marker repeat = b.mark();
            if (b.getTokenType() == AbnfTypes.NUMBER) b.advanceLexer();
            if (b.getTokenType() == AbnfTypes.STAR || b.getTokenType() == AbnfTypes.HASH) {
                b.advanceLexer();
                if (b.getTokenType() == AbnfTypes.NUMBER) b.advanceLexer();
            }
            repeat.done(AbnfTypes.REPEAT);
        }
        if (atPlainElement(b)) {
            element(b);
        } else {
            b.error("Element to repeat expected");
        }
        repetition.done(AbnfTypes.REPETITION);
    }

    private static void element(PsiBuilder b) {
        IElementType t = b.getTokenType();
        if (t == AbnfTypes.LPAREN) {
            bracketed(b, AbnfTypes.RPAREN, "')' expected", AbnfTypes.GROUP);
        } else if (t == AbnfTypes.LBRACKET) {
            bracketed(b, AbnfTypes.RBRACKET, "']' expected", AbnfTypes.OPTION);
        } else if (t == AbnfTypes.NAME) {
            PsiBuilder.Marker ref = b.mark();
            b.advanceLexer();
            ref.done(AbnfTypes.RULE_REF);
        } else {
            b.advanceLexer();
        }
    }

    private static void bracketed(PsiBuilder b, IElementType close, String message, IElementType node) {
        PsiBuilder.Marker marker = b.mark();
        b.advanceLexer();
        alternation(b);
        if (b.getTokenType() == close) {
            b.advanceLexer();
        } else {
            b.error(message);
        }
        marker.done(node);
    }
}
