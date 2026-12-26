package app.hushgram.extension.shared.diagnostics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import org.junit.Test;

public class InstagramPrivacyTest {
    @Test public void standaloneSessionFieldsAreHidden() {
        for (String key : new String[]{"mid", "RUR", "shbid", "shbts", "X-CSRF",
                "ig_direct_region_hint", "X-IG-Set-WWW-Claim"}) {
            assertEquals(key + "=[omitted] status=ok",
                    DiagnosticRedactor.redact(key + "=sample123 status=ok"));
            assertFalse(DiagnosticRedactor.redact("{\"name\":\"" + key
                    + "\",\"value\":\"sample123\"}").contains("sample123"));
        }
        assertEquals("midpoint=2 surround=on", DiagnosticRedactor.redact("midpoint=2 surround=on"));
    }

    @Test public void nestedPayloadIsRemovedAcrossLines() {
        assertEquals("dm_body=[omitted]\nnext=ok",
                DiagnosticRedactor.redact("dm_body={\n\"text\":\"private words\"\n}\nnext=ok"));
        assertEquals("dmText=[omitted] retry=1",
                DiagnosticRedactor.redact("dmText=\"private words\" retry=1"));
    }

    @Test public void explicitMessageFieldsKeepFollowingFrames() {
        for (String key : new String[]{"message_text", "dmText", "message-body", "direct_message_text"}) {
            assertEquals(key + "=[omitted]\n  at Foo.run(Foo.java:4)",
                    DiagnosticRedactor.redact(key + "=hello private world\n  at Foo.run(Foo.java:4)"));
            assertFalse(DiagnosticRedactor.redact("{\"" + key + "\":\"private words\"}").contains("private"));
        }
        assertEquals("message=retry textSize=16", DiagnosticRedactor.redact("message=retry textSize=16"));
    }
}
