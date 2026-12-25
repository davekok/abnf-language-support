package abnf;

import com.intellij.lang.cacheBuilder.DefaultWordsScanner;
import com.intellij.lang.cacheBuilder.WordsScanner;
import com.intellij.lang.findUsages.FindUsagesProvider;
import com.intellij.psi.PsiElement;

public final class AbnfFindUsagesProvider implements FindUsagesProvider {
    @Override
    public WordsScanner getWordsScanner() {
        return new DefaultWordsScanner(new AbnfLexer(), AbnfTypes.NAMES, AbnfTypes.COMMENTS, AbnfTypes.STRINGS);
    }

    @Override
    public boolean canFindUsagesFor(PsiElement element) {
        return element instanceof AbnfRule;
    }

    @Override
    public String getHelpId(PsiElement element) {
        return null;
    }

    @Override
    public String getType(PsiElement element) {
        return "rule";
    }

    @Override
    public String getDescriptiveName(PsiElement element) {
        return element instanceof AbnfRule rule ? rule.getName() : element.getText();
    }

    @Override
    public String getNodeText(PsiElement element, boolean useFullName) {
        return getDescriptiveName(element);
    }
}
