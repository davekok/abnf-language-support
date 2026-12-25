package abnf;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.ModificationTracker;
import com.intellij.psi.PsiElement;
import com.intellij.psi.util.CachedValueProvider;
import com.intellij.psi.util.CachedValuesManager;
import com.intellij.testFramework.LightVirtualFile;

/** RFC 5234 appendix B.1, held as an in-memory read-only file so references can resolve to it. */
final class AbnfCoreRules {
    private static final String TEXT = String.join("\n",
            "; Core rules from RFC 5234, appendix B.1. Always available, read-only.",
            "",
            "ALPHA  = %x41-5A / %x61-7A ; A-Z / a-z",
            "BIT    = \"0\" / \"1\"",
            "CHAR   = %x01-7F           ; any 7-bit US-ASCII character, excluding NUL",
            "CR     = %x0D              ; carriage return",
            "CRLF   = CR LF             ; Internet standard newline",
            "CTL    = %x00-1F / %x7F    ; controls",
            "DIGIT  = %x30-39           ; 0-9",
            "DQUOTE = %x22              ; double quote",
            "HEXDIG = DIGIT / \"A\" / \"B\" / \"C\" / \"D\" / \"E\" / \"F\"",
            "HTAB   = %x09              ; horizontal tab",
            "LF     = %x0A              ; linefeed",
            "LWSP   = *(WSP / CRLF WSP) ; linear white space, use with caution",
            "OCTET  = %x00-FF           ; 8 bits of data",
            "SP     = %x20              ; space",
            "VCHAR  = %x21-7E           ; visible (printing) characters",
            "WSP    = SP / HTAB         ; white space",
            "");

    private AbnfCoreRules() {
    }

    static AbnfRule find(Project project, String name) {
        return file(project).findRule(name);
    }

    static boolean contains(PsiElement element) {
        return element.getContainingFile() == file(element.getProject());
    }

    static AbnfFile file(Project project) {
        return CachedValuesManager.getManager(project).getCachedValue(project, () -> {
            AbnfFile file = AbnfPsi.createFile(project, "rfc5234-core-rules.abnf", TEXT);
            if (file.getViewProvider().getVirtualFile() instanceof LightVirtualFile light) light.setWritable(false);
            return CachedValueProvider.Result.create(file, ModificationTracker.NEVER_CHANGED);
        });
    }
}
