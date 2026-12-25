package abnf;

import com.intellij.openapi.fileTypes.LanguageFileType;
import com.intellij.openapi.util.IconLoader;

import javax.swing.Icon;

public final class AbnfFileType extends LanguageFileType {
    public static final AbnfFileType INSTANCE = new AbnfFileType();
    public static final Icon ICON = IconLoader.getIcon("/icons/abnf.svg", AbnfFileType.class);

    private AbnfFileType() {
        super(AbnfLanguage.INSTANCE);
    }

    @Override
    public String getName() {
        return "ABNF";
    }

    @Override
    public String getDescription() {
        return "ABNF grammar (RFC 5234)";
    }

    @Override
    public String getDefaultExtension() {
        return "abnf";
    }

    @Override
    public Icon getIcon() {
        return ICON;
    }
}
