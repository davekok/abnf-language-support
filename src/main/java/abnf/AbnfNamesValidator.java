package abnf;

import com.intellij.lang.refactoring.NamesValidator;
import com.intellij.openapi.project.Project;

/** Lets Rename accept names such as 'absolute-URI'. */
public final class AbnfNamesValidator implements NamesValidator {
    @Override
    public boolean isKeyword(String name, Project project) {
        return false;
    }

    @Override
    public boolean isIdentifier(String name, Project project) {
        return name.matches("[A-Za-z][A-Za-z0-9-]*");
    }
}
