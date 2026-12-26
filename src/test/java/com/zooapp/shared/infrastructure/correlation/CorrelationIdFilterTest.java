package com.zooapp.shared.infrastructure.correlation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class CorrelationIdFilterTest {

    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    private String run(String incomingHeader, MockHttpServletResponse response, AtomicReference<String> mdcSeen)
            throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (incomingHeader != null) {
            request.addHeader(CorrelationIdFilter.HEADER_NAME, incomingHeader);
        }
        filter.doFilter(request, response, new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest req, jakarta.servlet.ServletResponse res) {
                mdcSeen.set(MDC.get(CorrelationIdFilter.MDC_KEY));
            }
        });
        return response.getHeader(CorrelationIdFilter.HEADER_NAME);
    }

    @Test
    void reusesValidIncomingId() throws Exception {
        AtomicReference<String> mdc = new AtomicReference<>();
        String echoed = run("abc-123_X.y", new MockHttpServletResponse(), mdc);
        assertEquals("abc-123_X.y", echoed);
        assertEquals("abc-123_X.y", mdc.get());
    }

    @Test
    void generatesIdWhenHeaderMissing() throws Exception {
        AtomicReference<String> mdc = new AtomicReference<>();
        String echoed = run(null, new MockHttpServletResponse(), mdc);
        assertEquals(echoed, UUID.fromString(echoed).toString());
        assertEquals(echoed, mdc.get());
    }

    @Test
    void replacesInvalidIncomingId() throws Exception {
        for (String bad : new String[] {"bad id with spaces", "x".repeat(65), "inj;<script>"}) {
            AtomicReference<String> mdc = new AtomicReference<>();
            String echoed = run(bad, new MockHttpServletResponse(), mdc);
            assertNotEquals(bad, echoed);
            assertEquals(echoed, UUID.fromString(echoed).toString());
            assertEquals(echoed, mdc.get());
        }
    }

    @Test
    void clearsMdcAfterRequest() throws Exception {
        run("abc", new MockHttpServletResponse(), new AtomicReference<>());
        assertNull(MDC.get(CorrelationIdFilter.MDC_KEY));
    }

    @Test
    void clearsMdcWhenChainThrows() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertThrows(
                IllegalStateException.class,
                () -> filter.doFilter(request, response, new MockFilterChain() {
                    @Override
                    public void doFilter(jakarta.servlet.ServletRequest req, jakarta.servlet.ServletResponse res) {
                        throw new IllegalStateException("boom");
                    }
                }));
        assertNull(MDC.get(CorrelationIdFilter.MDC_KEY));
    }
}
