package abnf;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiReference;
import com.intellij.psi.PsiReferenceBase;

import java.util.LinkedHashMap;
import java.util.Map;

/** Use of a rule name, either inside elements or on the left of '=/'. */
public final class AbnfRuleRef extends ASTWrapperPsiElement {
    public AbnfRuleRef(ASTNode node) {
        super(node);
    }

    /** The definition in this file, else the RFC 5234 core rule, else null. */
    public AbnfRule resolveRule() {
        String name = getText();
        AbnfRule rule = ((AbnfFile) getContainingFile()).findRule(name);
        return rule != null ? rule : AbnfCoreRules.find(getProject(), name);
    }

    @Override
    public PsiReference getReference() {
        return new Reference(this);
    }

    private static final class Reference extends PsiReferenceBase<AbnfRuleRef> {
        Reference(AbnfRuleRef element) {
            super(element, new TextRange(0, element.getTextLength()));
        }

        @Override
        public PsiElement resolve() {
            return myElement.resolveRule();
        }

        @Override
        public PsiElement handleElementRename(String newName) {
            AbnfPsi.replaceName(myElement.getFirstChild(), newName);
            return myElement;
        }

        @Override
        public Object[] getVariants() {
            Map<String, AbnfRule> variants = new LinkedHashMap<>();
            for (AbnfRule rule : ((AbnfFile) myElement.getContainingFile()).getRules()) {
                variants.putIfAbsent(AbnfFile.key(rule.getName()), rule);
            }
            for (AbnfRule rule : AbnfCoreRules.file(myElement.getProject()).getRules()) {
                variants.putIfAbsent(AbnfFile.key(rule.getName()), rule);
            }
            return variants.values().toArray();
        }
    }
}
