package com.qcadoo.view.internal.resource.module;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.junit.Before;
import org.junit.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.Resource;

import com.qcadoo.view.internal.resource.ResourceService;

public class UniversalResourceModuleTest {

    private ApplicationContext applicationContext;

    private UniversalResourceModule module;

    @Before
    public void init() {
        applicationContext = mock(ApplicationContext.class);
        Resource missing = mock(Resource.class);
        given(missing.exists()).willReturn(false);
        given(applicationContext.getResource(anyString())).willReturn(missing);
        module = new UniversalResourceModule(mock(ResourceService.class), applicationContext, "qcadooView", "public/**/*");
    }

    @Test
    public void shouldLookUpRegularPublicResource() {
        serve("/qcadooView/public/css/core/login-min.css");

        verify(applicationContext).getResource("classpath:/qcadooView/public/css/core/login-min.css");
    }

    @Test
    public void shouldRejectTraversalOutOfPublicDirectory() {
        assertRejected("/qcadooView/public/../../build.properties");
        assertRejected("/qcadooView/public/../../com/qcadoo/security/internal/SecurityServiceImpl.class");
        assertRejected("/qcadooView/public/css/../../../schema/mes_db_en.sql");
    }

    @Test
    public void shouldRejectEncodedAndObfuscatedTraversal() {
        assertRejected("/qcadooView/public/%2e%2e/%2e%2e/build.properties");
        assertRejected("/qcadooView/public/..%2f..%2fbuild.properties");
        assertRejected("/qcadooView/public/..\\..\\build.properties");
        assertRejected("/qcadooView/public/..;/..;/build.properties");
        assertRejected("/qcadooView/public/./css/core/login-min.css");
        assertRejected("/qcadooView/public//css/core/login-min.css");
        assertRejected("/qcadooView/public/css/core/login-min.css\0.css");
    }

    @Test
    public void shouldAcceptSafePaths() {
        assertTrue(UniversalResourceModule.isSafePath("/qcadooView/public/js/core/qcd.js"));
        assertTrue(UniversalResourceModule.isSafePath("/qcadooView/public/css/core/menu/images/a..b.png"));
    }

    @Test
    public void shouldRejectUnsafePaths() {
        assertFalse(UniversalResourceModule.isSafePath(null));
        assertFalse(UniversalResourceModule.isSafePath(""));
        assertFalse(UniversalResourceModule.isSafePath("qcadooView/public/a.css"));
        assertFalse(UniversalResourceModule.isSafePath("/qcadooView/public/"));
        assertFalse(UniversalResourceModule.isSafePath("/qcadooView/public/.."));
    }

    private void assertRejected(final String uri) {
        assertFalse(serve(uri));
        verify(applicationContext, never()).getResource(anyString());
    }

    private boolean serve(final String uri) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        given(request.getRequestURI()).willReturn(uri);
        return module.serveResource(request, mock(HttpServletResponse.class));
    }

}
