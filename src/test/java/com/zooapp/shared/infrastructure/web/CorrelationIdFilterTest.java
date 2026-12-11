package com.zooapp.shared.infrastructure.web;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class CorrelationIdFilterTest {

    final CorrelationIdFilter filter = new CorrelationIdFilter();

    MockHttpServletResponse run(String header, AtomicReference<String> seenInChain) throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        if (header != null) req.addHeader(CorrelationIdFilter.HEADER, header);
        MockHttpServletResponse res = new MockHttpServletResponse();
        filter.doFilter(req, res, new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest rq, jakarta.servlet.ServletResponse rs)
                    throws IOException, ServletException {
                if (seenInChain != null) seenInChain.set(MDC.get(CorrelationIdFilter.MDC_KEY));
                super.doFilter(rq, rs);
            }
        });
        return res;
    }

    @Test
    void generatesUuidWhenAbsent() throws Exception {
        String id = run(null, null).getHeader(CorrelationIdFilter.HEADER);
        assertDoesNotThrow(() -> UUID.fromString(id));
    }

    @Test
    void generatedIdsDiffer() throws Exception {
        assertNotEquals(run(null, null).getHeader(CorrelationIdFilter.HEADER),
                run(null, null).getHeader(CorrelationIdFilter.HEADER));
    }

    @Test
    void mdcSetDuringChainAndClearedAfter() throws Exception {
        AtomicReference<String> seen = new AtomicReference<>();
        String id = run(null, seen).getHeader(CorrelationIdFilter.HEADER);
        assertEquals(id, seen.get());
        assertNull(MDC.get(CorrelationIdFilter.MDC_KEY));
    }

    @Test
    void mdcClearedWhenChainThrows() {
        MockHttpServletResponse res = new MockHttpServletResponse();
        assertThrows(ServletException.class, () -> filter.doFilter(new MockHttpServletRequest(), res,
                (rq, rs) -> { throw new ServletException("boom"); }));
        assertNull(MDC.get(CorrelationIdFilter.MDC_KEY));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc-123", "A_b-9", "a"})
    void reusesValidSuppliedId(String id) throws Exception {
        assertEquals(id, run(id, null).getHeader(CorrelationIdFilter.HEADER));
    }

    @Test
    void reusesSixtyFourCharId() throws Exception {
        String id = "a".repeat(64);
        assertEquals(id, run(id, null).getHeader(CorrelationIdFilter.HEADER));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "bad id", "bad!", "a\r\nInjected", "é"})
    void replacesInvalidSuppliedId(String bad) throws Exception {
        String id = run(bad, null).getHeader(CorrelationIdFilter.HEADER);
        assertNotEquals(bad, id);
        assertDoesNotThrow(() -> UUID.fromString(id));
    }

    @Test
    void replacesTooLongId() throws Exception {
        String bad = "a".repeat(65);
        assertNotEquals(bad, run(bad, null).getHeader(CorrelationIdFilter.HEADER));
    }

    @Test
    void firstOfDuplicateHeadersIsUsed() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader(CorrelationIdFilter.HEADER, "first-1");
        req.addHeader(CorrelationIdFilter.HEADER, "second-2");
        MockHttpServletResponse res = new MockHttpServletResponse();
        filter.doFilter(req, res, new MockFilterChain());
        assertEquals("first-1", res.getHeader(CorrelationIdFilter.HEADER));
    }
}
