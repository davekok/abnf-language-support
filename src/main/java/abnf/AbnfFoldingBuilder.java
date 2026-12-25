package abnf;

import com.intellij.lang.ASTNode;
import com.intellij.lang.folding.FoldingBuilderEx;
import com.intellij.lang.folding.FoldingDescriptor;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.project.DumbAware;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;

import java.util.ArrayList;
import java.util.List;

/** Folds the right-hand side of multi-line rules. */
public final class AbnfFoldingBuilder extends FoldingBuilderEx implements DumbAware {
    @Override
    public FoldingDescriptor[] buildFoldRegions(PsiElement root, Document document, boolean quick) {
        List<FoldingDescriptor> regions = new ArrayList<>();
        for (PsiElement rule = root.getFirstChild(); rule != null; rule = rule.getNextSibling()) {
            ASTNode elements = rule.getNode().findChildByType(AbnfTypes.ALTERNATION);
            if (elements != null && elements.textContains('\n')) {
                TextRange range = elements.getTextRange();
                regions.add(new FoldingDescriptor(elements, range));
            }
        }
        return regions.toArray(new FoldingDescriptor[0]);
    }

    @Override
    public String getPlaceholderText(ASTNode node) {
        return "...";
    }

    @Override
    public boolean isCollapsedByDefault(ASTNode node) {
        return false;
    }
}
