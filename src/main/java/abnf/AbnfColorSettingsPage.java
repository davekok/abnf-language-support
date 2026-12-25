package abnf;

import com.intellij.openapi.editor.colors.TextAttributesKey;
import com.intellij.openapi.fileTypes.SyntaxHighlighter;
import com.intellij.openapi.options.colors.AttributesDescriptor;
import com.intellij.openapi.options.colors.ColorDescriptor;
import com.intellij.openapi.options.colors.ColorSettingsPage;

import javax.swing.Icon;
import java.util.Map;

/** Settings | Editor | Color Scheme | ABNF. */
public final class AbnfColorSettingsPage implements ColorSettingsPage {
    private static final AttributesDescriptor[] ATTRIBUTES = {
            new AttributesDescriptor("Rule definition", AbnfHighlighter.DEFINITION),
            new AttributesDescriptor("Rule reference", AbnfHighlighter.REFERENCE),
            new AttributesDescriptor("Core rule", AbnfHighlighter.CORE_RULE),
            new AttributesDescriptor("String", AbnfHighlighter.STRING),
            new AttributesDescriptor("Numeric value", AbnfHighlighter.NUMERIC_VALUE),
            new AttributesDescriptor("Repeat count", AbnfHighlighter.REPEAT),
            new AttributesDescriptor("Prose value", AbnfHighlighter.PROSE),
            new AttributesDescriptor("Comment", AbnfHighlighter.COMMENT),
            new AttributesDescriptor("Operator", AbnfHighlighter.OPERATOR),
            new AttributesDescriptor("Parentheses", AbnfHighlighter.PARENTHESES),
            new AttributesDescriptor("Brackets", AbnfHighlighter.BRACKETS),
    };

    @Override
    public Icon getIcon() {
        return AbnfFileType.ICON;
    }

    @Override
    public SyntaxHighlighter getHighlighter() {
        return new AbnfHighlighter();
    }

    @Override
    public String getDemoText() {
        return "; Request line\n"
                + "<def>request</def>  = method <core>SP</core> target [ \"?\" query ] <core>CRLF</core>\n"
                + "<def>method</def>   = %s\"GET\" / %s\"POST\"\n"
                + "<def>target</def>   = 1*( \"/\" *<core>VCHAR</core> )\n"
                + "<def>query</def>    = 1*64(<core>ALPHA</core> / %x30-39)\n"
                + "<def>legacy</def>   = <described elsewhere>\n";
    }

    @Override
    public Map<String, TextAttributesKey> getAdditionalHighlightingTagToDescriptorMap() {
        return Map.of("def", AbnfHighlighter.DEFINITION, "core", AbnfHighlighter.CORE_RULE);
    }

    @Override
    public AttributesDescriptor[] getAttributeDescriptors() {
        return ATTRIBUTES;
    }

    @Override
    public ColorDescriptor[] getColorDescriptors() {
        return ColorDescriptor.EMPTY_ARRAY;
    }

    @Override
    public String getDisplayName() {
        return "ABNF";
    }
}
