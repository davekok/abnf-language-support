package abnf;

import com.intellij.extapi.psi.PsiFileBase;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.psi.FileViewProvider;
import com.intellij.psi.util.CachedValueProvider;
import com.intellij.psi.util.CachedValuesManager;
import com.intellij.psi.util.PsiTreeUtil;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class AbnfFile extends PsiFileBase {
    public AbnfFile(FileViewProvider viewProvider) {
        super(viewProvider, AbnfLanguage.INSTANCE);
    }

    @Override
    public FileType getFileType() {
        return AbnfFileType.INSTANCE;
    }

    /** All 'name = ...' rules in file order, duplicates included. */
    public List<AbnfRule> getRules() {
        return PsiTreeUtil.getChildrenOfTypeAsList(this, AbnfRule.class);
    }

    /** First definition of the rule, ignoring case, or null. */
    public AbnfRule findRule(String name) {
        return ruleMap().get(key(name));
    }

    private Map<String, AbnfRule> ruleMap() {
        return CachedValuesManager.getCachedValue(this, () -> {
            Map<String, AbnfRule> map = new LinkedHashMap<>();
            for (AbnfRule rule : getRules()) map.putIfAbsent(key(rule.getName()), rule);
            return CachedValueProvider.Result.create(map, this);
        });
    }

    static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return "ABNF File";
    }
}
