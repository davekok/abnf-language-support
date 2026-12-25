package abnf;

import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.intellij.lang.ASTNode;
import com.intellij.lang.ParserDefinition;
import com.intellij.lang.PsiParser;
import com.intellij.lexer.Lexer;
import com.intellij.openapi.project.Project;
import com.intellij.psi.FileViewProvider;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.IFileElementType;
import com.intellij.psi.tree.TokenSet;

public final class AbnfParserDefinition implements ParserDefinition {
    @Override
    public Lexer createLexer(Project project) {
        return new AbnfLexer();
    }

    @Override
    public PsiParser createParser(Project project) {
        return new AbnfParser();
    }

    @Override
    public IFileElementType getFileNodeType() {
        return AbnfTypes.FILE;
    }

    @Override
    public TokenSet getWhitespaceTokens() {
        return AbnfTypes.WHITE_SPACES;
    }

    @Override
    public TokenSet getCommentTokens() {
        return AbnfTypes.COMMENTS;
    }

    @Override
    public TokenSet getStringLiteralElements() {
        return AbnfTypes.STRINGS;
    }

    @Override
    public PsiElement createElement(ASTNode node) {
        IElementType type = node.getElementType();
        if (type == AbnfTypes.RULE) return new AbnfRule(node);
        if (type == AbnfTypes.RULE_REF) return new AbnfRuleRef(node);
        return new ASTWrapperPsiElement(node);
    }

    @Override
    public PsiFile createFile(FileViewProvider viewProvider) {
        return new AbnfFile(viewProvider);
    }
}
