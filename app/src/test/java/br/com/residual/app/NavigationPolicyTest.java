package br.com.residual.app;

import org.junit.Test;
import static org.junit.Assert.*;

public class NavigationPolicyTest {
    @Test public void allowsApplicationRoutesAndQueries() {
        assertTrue(NavigationPolicy.isInternal(NavigationPolicy.HOME));
        assertTrue(NavigationPolicy.isInternal(NavigationPolicy.HOME + "auth?next=%2Fdocumentos"));
        assertTrue(NavigationPolicy.isInternal(NavigationPolicy.HOME + "documentos#arquivo"));
        assertTrue(NavigationPolicy.isInternal("https://RESIDUAL.APP.BR:443/auth"));
    }
    @Test public void rejectsOldHostingOtherWorkersAndHostSpoofing() {
        assertFalse(NavigationPolicy.isInternal("https://residual.verticedg.workers.dev/"));
        assertFalse(NavigationPolicy.isInternal("https://residual.app.br.evil.test/"));
        assertFalse(NavigationPolicy.isInternal("https://evil.test@residual.app.br/"));
        assertFalse(NavigationPolicy.isInternal("https://residual.app.br:8443/"));
        assertFalse(NavigationPolicy.isInternal("https://ragcodebr.github.io/another-project/"));
        assertFalse(NavigationPolicy.isInternal("https://ragcodebr.github.io/sistema-residual/../another-project/"));
        assertFalse(NavigationPolicy.isInternal("https://ragcodebr.github.io.evil.test/sistema-residual/"));
        assertFalse(NavigationPolicy.isInternal("https://evil.test@ragcodebr.github.io/sistema-residual/"));
        assertFalse(NavigationPolicy.isInternal("https://ragcodebr.github.io:8443/sistema-residual/"));
        assertFalse(NavigationPolicy.isInternal("https://another.verticedg.workers.dev/"));
        assertFalse(NavigationPolicy.isInternal("https://residual.verticedg.workers.dev.evil.test/"));
        assertFalse(NavigationPolicy.isInternal("https://evil.test@residual.verticedg.workers.dev/"));
        assertFalse(NavigationPolicy.isInternal("https://residual.verticedg.workers.dev:8443/"));
    }
    @Test public void rejectsUnsafeProtocols() {
        for (String url : new String[] {"javascript:alert(1)", "file:///data/secret", "content://private", "http://residual.app.br/", null}) {
            assertFalse(NavigationPolicy.isInternal(url));
            assertFalse(NavigationPolicy.isExternalAllowed(url));
        }
    }
    @Test public void allowsNormalExternalLinksWithoutEmbeddingThem() {
        assertTrue(NavigationPolicy.isExternalAllowed("https://example.com/file.pdf"));
        assertTrue(NavigationPolicy.isExternalAllowed("mailto:contato@example.com"));
        assertTrue(NavigationPolicy.isExternalAllowed("tel:+5511999999999"));
        assertFalse(NavigationPolicy.isExternalAllowed("intent://app/#Intent;scheme=unsafe;end"));
    }
}
