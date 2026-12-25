package abnf;

import com.intellij.ide.structureView.StructureViewBuilder;
import com.intellij.ide.structureView.StructureViewModel;
import com.intellij.ide.structureView.StructureViewModelBase;
import com.intellij.ide.structureView.StructureViewTreeElement;
import com.intellij.ide.structureView.TreeBasedStructureViewBuilder;
import com.intellij.ide.util.treeView.smartTree.SortableTreeElement;
import com.intellij.ide.util.treeView.smartTree.Sorter;
import com.intellij.ide.util.treeView.smartTree.TreeElement;
import com.intellij.lang.PsiStructureViewFactory;
import com.intellij.navigation.ItemPresentation;
import com.intellij.openapi.editor.Editor;
import com.intellij.psi.NavigatablePsiElement;
import com.intellij.psi.PsiFile;

/** Structure tool window and Ctrl+F12: the rules of the file. */
public final class AbnfStructureViewFactory implements PsiStructureViewFactory {
    @Override
    public StructureViewBuilder getStructureViewBuilder(PsiFile file) {
        return new TreeBasedStructureViewBuilder() {
            @Override
            public StructureViewModel createStructureViewModel(Editor editor) {
                return new StructureViewModelBase(file, editor, new Node(file))
                        .withSorters(Sorter.ALPHA_SORTER)
                        .withSuitableClasses(AbnfRule.class);
            }
        };
    }

    private static final class Node implements StructureViewTreeElement, SortableTreeElement {
        private final NavigatablePsiElement element;

        Node(NavigatablePsiElement element) {
            this.element = element;
        }

        @Override
        public Object getValue() {
            return element;
        }

        @Override
        public String getAlphaSortKey() {
            String name = element.getName();
            return name == null ? "" : name;
        }

        @Override
        public ItemPresentation getPresentation() {
            return element.getPresentation();
        }

        @Override
        public TreeElement[] getChildren() {
            if (!(element instanceof AbnfFile file)) return EMPTY_ARRAY;
            return file.getRules().stream().map(Node::new).toArray(TreeElement[]::new);
        }

        @Override
        public void navigate(boolean requestFocus) {
            element.navigate(requestFocus);
        }

        @Override
        public boolean canNavigate() {
            return element.canNavigate();
        }

        @Override
        public boolean canNavigateToSource() {
            return element.canNavigateToSource();
        }
    }
}
