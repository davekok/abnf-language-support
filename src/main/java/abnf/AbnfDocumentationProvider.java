package abnf;

import com.intellij.lang.documentation.DocumentationProvider;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.psi.PsiElement;

/** Shows a rule's definition on hover, Ctrl+hover and Quick Documentation. */
public final class AbnfDocumentationProvider implements DocumentationProvider {
    @Override
    public String getQuickNavigateInfo(PsiElement element, PsiElement originalElement) {
        return element instanceof AbnfRule rule ? definition(rule) : null;
    }

    @Override
    public String generateDoc(PsiElement element, PsiElement originalElement) {
        if (!(element instanceof AbnfRule rule)) return null;
        String origin = AbnfCoreRules.contains(rule) ? "<p>Core rule, RFC 5234 appendix B.1</p>" : "";
        return "<pre>" + definition(rule) + "</pre>" + origin;
    }

    private static String definition(AbnfRule rule) {
        return StringUtil.escapeXmlEntities(rule.getName() + " = " + rule.getElementsText());
    }
}
