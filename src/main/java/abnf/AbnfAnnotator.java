package abnf;

import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.Annotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.editor.colors.CodeInsightColors;
import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.psi.PsiComment;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiWhiteSpace;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.util.PsiTreeUtil;

import java.math.BigInteger;
import java.util.regex.Pattern;

/** Semantic colouring, plus the parts of RFC 5234 that the parser deliberately lets through. */
public final class AbnfAnnotator implements Annotator {
    private static final Pattern NUM_VAL = Pattern.compile(
            "%(?:[bB]" + series("[01]+") + "|[dD]" + series("[0-9]+") + "|[xX]" + series("[0-9A-Fa-f]+") + ")");

    private static String series(String digits) {
        return digits + "(?:-" + digits + "|(?:\\." + digits + ")+)?";
    }

    @Override
    public void annotate(PsiElement element, AnnotationHolder holder) {
        IElementType type = element.getNode().getElementType();
        if (element instanceof AbnfRule rule) {
            definition(rule, holder);
            layout(element, holder);
        } else if (type == AbnfTypes.EXTENSION) {
            layout(element, holder);
        } else if (element instanceof AbnfRuleRef ref) {
            reference(ref, holder);
        } else if (type == AbnfTypes.CONCATENATION) {
            separators(element, holder);
        } else if (type == AbnfTypes.REPEAT) {
            repeat(element, holder);
        } else if (type == AbnfTypes.NAME) {
            if (element.getText().indexOf('_') >= 0) {
                error(holder, element, "Rule names may only contain letters, digits and '-'");
            }
        } else if (type == AbnfTypes.STRING) {
            string(element, holder);
        } else if (type == AbnfTypes.PROSE) {
            if (!element.getText().endsWith(">")) error(holder, element, "Missing closing '>'");
        } else if (type == AbnfTypes.NUM_VAL) {
            numericValue(element, holder);
        }
    }

    private static void definition(AbnfRule rule, AnnotationHolder holder) {
        PsiElement name = rule.getNameIdentifier();
        color(holder, name, AbnfHighlighter.DEFINITION);
        if (((AbnfFile) rule.getContainingFile()).findRule(rule.getName()) != rule) {
            warning(holder, name, "Rule '" + rule.getName() + "' is already defined; use '=/' to add alternatives");
        }
    }

    private static void reference(AbnfRuleRef ref, AnnotationHolder holder) {
        AbnfRule target = ref.resolveRule();
        if (target == null) {
            holder.newAnnotation(HighlightSeverity.WARNING, "Rule '" + ref.getText() + "' is not defined in this file")
                    .range(ref).textAttributes(CodeInsightColors.WRONG_REFERENCES_ATTRIBUTES).create();
        } else if (AbnfCoreRules.contains(target)) {
            color(holder, ref, AbnfHighlighter.CORE_RULE);
        }
    }

    /** All rules start in the same column, and continuation lines are indented further than that. */
    private static void layout(PsiElement rule, AnnotationHolder holder) {
        int column = column(rule);
        PsiElement first = rule.getContainingFile().getFirstChild();
        while (first instanceof PsiWhiteSpace || first instanceof PsiComment) first = first.getNextSibling();
        if (first != null && column != column(first)) {
            error(holder, PsiTreeUtil.getDeepestFirst(rule), "Rules must all start in the same column");
        }
        int end = rule.getTextRange().getEndOffset();
        for (PsiElement leaf = PsiTreeUtil.getDeepestFirst(rule);
             leaf != null && leaf.getTextRange().getStartOffset() < end;
             leaf = PsiTreeUtil.nextLeaf(leaf)) {
            if (!(leaf instanceof PsiWhiteSpace) || !leaf.textContains('\n')) continue;
            PsiElement next = PsiTreeUtil.nextLeaf(leaf);
            while (next != null && next.getTextLength() == 0) next = PsiTreeUtil.nextLeaf(next);
            if (next == null || next.getTextRange().getStartOffset() >= end) break;
            if (!(next instanceof PsiComment) && column(next) <= column) {
                error(holder, next, "Continuation lines must be indented further than the rule name");
            }
        }
    }

    private static int column(PsiElement element) {
        CharSequence text = element.getContainingFile().getViewProvider().getContents();
        int offset = element.getTextRange().getStartOffset();
        int start = offset;
        while (start > 0 && text.charAt(start - 1) != '\n') start--;
        return offset - start;
    }

    private static void separators(PsiElement concatenation, AnnotationHolder holder) {
        for (PsiElement e = concatenation.getFirstChild(); e != null; e = e.getNextSibling()) {
            PsiElement previous = e.getPrevSibling();
            if (previous != null && e.getNode().getElementType() == AbnfTypes.REPETITION
                    && previous.getNode().getElementType() == AbnfTypes.REPETITION) {
                error(holder, PsiTreeUtil.getDeepestFirst(e), "Whitespace is required between elements");
            }
        }
    }

    private static void repeat(PsiElement repeat, AnnotationHolder holder) {
        PsiElement next = repeat.getNextSibling();
        String text = repeat.getText();
        if (next instanceof PsiWhiteSpace || next instanceof PsiComment || !text.matches("[0-9*#]+")) {
            error(holder, repeat, "Whitespace is not allowed between a repeat and its element");
            return;
        }
        String[] bounds = text.split("[*#]", -1);
        if (bounds.length == 2 && !bounds[0].isEmpty() && !bounds[1].isEmpty()
                && new BigInteger(bounds[0]).compareTo(new BigInteger(bounds[1])) > 0) {
            error(holder, repeat, "Minimum is greater than maximum");
        }
    }

    private static void string(PsiElement string, AnnotationHolder holder) {
        String text = string.getText();
        int open = text.indexOf('"');
        if (text.length() < open + 2 || !text.endsWith("\"")) {
            error(holder, string, "Missing closing quote");
        } else if (!text.chars().allMatch(c -> c >= 0x20 && c <= 0x7E)) {
            error(holder, string, "Strings may only contain printable ASCII; use %x for other characters");
        }
    }

    private static void numericValue(PsiElement value, AnnotationHolder holder) {
        String text = value.getText();
        if (!NUM_VAL.matcher(text).matches()) {
            error(holder, value, "Malformed numeric value; expected for example %x41, %x41-5A or %d13.10");
            return;
        }
        int dash = text.indexOf('-');
        if (dash > 0) {
            char base = Character.toLowerCase(text.charAt(1));
            int radix = base == 'x' ? 16 : base == 'd' ? 10 : 2;
            BigInteger from = new BigInteger(text.substring(2, dash), radix);
            BigInteger to = new BigInteger(text.substring(dash + 1), radix);
            if (from.compareTo(to) > 0) error(holder, value, "Range start is greater than range end");
        }
    }

    private static void color(AnnotationHolder holder, PsiElement element, TextAttributesKey key) {
        holder.newSilentAnnotation(HighlightSeverity.INFORMATION).range(element).textAttributes(key).create();
    }

    private static void error(AnnotationHolder holder, PsiElement element, String message) {
        holder.newAnnotation(HighlightSeverity.ERROR, message).range(element).create();
    }

    private static void warning(AnnotationHolder holder, PsiElement element, String message) {
        holder.newAnnotation(HighlightSeverity.WARNING, message).range(element).create();
    }
}
