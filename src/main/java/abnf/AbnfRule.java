package abnf;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.navigation.ItemPresentation;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiNameIdentifierOwner;

import javax.swing.Icon;

/** A 'name = elements' definition. */
public final class AbnfRule extends ASTWrapperPsiElement implements PsiNameIdentifierOwner {
    private static final int MAX_PRESENTATION = 80;

    public AbnfRule(ASTNode node) {
        super(node);
    }

    @Override
    public PsiElement getNameIdentifier() {
        return findChildByType(AbnfTypes.NAME);
    }

    @Override
    public String getName() {
        return getNameIdentifier().getText();
    }

    @Override
    public PsiElement setName(String name) {
        AbnfPsi.replaceName(getNameIdentifier(), name);
        return this;
    }

    @Override
    public int getTextOffset() {
        return getNameIdentifier().getTextOffset();
    }

    /** The right-hand side on one line, without comments. */
    public String getElementsText() {
        PsiElement elements = findChildByType(AbnfTypes.ALTERNATION);
        return elements == null ? "" : AbnfPsi.flatText(elements);
    }

    @Override
    public ItemPresentation getPresentation() {
        return new ItemPresentation() {
            @Override
            public String getPresentableText() {
                return getName();
            }

            @Override
            public String getLocationString() {
                String text = getElementsText();
                return text.length() > MAX_PRESENTATION ? text.substring(0, MAX_PRESENTATION) + "…" : text;
            }

            @Override
            public Icon getIcon(boolean unused) {
                return AbnfFileType.ICON;
            }
        };
    }
}
