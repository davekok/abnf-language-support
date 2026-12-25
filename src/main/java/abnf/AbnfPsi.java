package abnf;

import com.intellij.openapi.project.Project;
import com.intellij.psi.PsiComment;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFileFactory;
import com.intellij.psi.PsiWhiteSpace;
import com.intellij.psi.util.PsiTreeUtil;

final class AbnfPsi {
    private AbnfPsi() {
    }

    static AbnfFile createFile(Project project, String name, String text) {
        return (AbnfFile) PsiFileFactory.getInstance(project).createFileFromText(name, AbnfFileType.INSTANCE, text);
    }

    static void replaceName(PsiElement leaf, String newName) {
        AbnfRule dummy = createFile(leaf.getProject(), "dummy.abnf", newName + " = \"\"\n").getRules().get(0);
        leaf.getParent().getNode().replaceChild(leaf.getNode(), dummy.getNameIdentifier().getNode());
    }

    static String flatText(PsiElement element) {
        StringBuilder sb = new StringBuilder();
        PsiElement last = PsiTreeUtil.getDeepestLast(element);
        boolean space = false;
        for (PsiElement leaf = PsiTreeUtil.getDeepestFirst(element); leaf != null; leaf = PsiTreeUtil.nextLeaf(leaf)) {
            if (leaf instanceof PsiWhiteSpace || leaf instanceof PsiComment) {
                space = true;
            } else {
                if (space && sb.length() > 0) sb.append(' ');
                space = false;
                sb.append(leaf.getText());
            }
            if (leaf == last) break;
        }
        return sb.toString();
    }
}
