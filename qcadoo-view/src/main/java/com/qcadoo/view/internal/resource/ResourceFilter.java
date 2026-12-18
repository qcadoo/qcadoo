/**
 * ***************************************************************************
 * Copyright (c) 2010 Qcadoo Limited
 * Project: Qcadoo Framework
 * Version: 1.4
 *
 * This file is part of Qcadoo.
 *
 * Qcadoo is free software; you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation; either version 3 of the License,
 * or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty
 * of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program; if not, write to the Free Software
 * Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA  02110-1301  USA
 * ***************************************************************************
 */
package com.qcadoo.view.internal.resource;

import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public final class ResourceFilter implements Filter {

    private boolean useJarStaticResources;

    private static final List<String> NOT_STATIC_EXTENSIONS = Arrays.asList("html", "pdf", "xls", "xlsx", "json", "");

    private static final String WELCOME_FILE = "index.jsp";

    @Autowired
    private ResourceService resourceService;

    @Override
    public void doFilter(final ServletRequest request, final ServletResponse response, final FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String uri = getContainerPath(httpRequest);
        if (!uri.isEmpty() && uri.charAt(0) == '/') {
            uri = uri.substring(1);
        }

        String[] uriParts = uri.split("/");
        // the container maps a request for the context root to the welcome file before filters run
        if ("files".equals(uriParts[0]) || "rest".equals(uriParts[0]) || WELCOME_FILE.equals(uri)
                || isContextRootRequest(httpRequest)) {
            chain.doFilter(request, response);
            return;
        }

        String[] arr = uri.split("\\.");
        String ext = arr[arr.length - 1];
        if (!NOT_STATIC_EXTENSIONS.contains(ext) && useJarStaticResources) {
            resourceService.serveResource(httpRequest, (HttpServletResponse) response);
        } else {
            chain.doFilter(request, response);
        }
    }

    /**
     * Returns the decoded, normalized path the container uses to map the request (without context path and path
     * parameters such as ";a.html"), so the decision is made on the same path that will actually be served.
     */
    private String getContainerPath(final HttpServletRequest httpRequest) {
        String servletPath = httpRequest.getServletPath();
        String pathInfo = httpRequest.getPathInfo();

        return (servletPath == null ? "" : servletPath) + (pathInfo == null ? "" : pathInfo);
    }

    private boolean isContextRootRequest(final HttpServletRequest httpRequest) {
        return (httpRequest.getContextPath() + "/").equals(httpRequest.getRequestURI());
    }

    @Override
    public void init(final FilterConfig filterConfig) throws ServletException {
        // empty
    }

    @Override
    public void destroy() {
        // empty
    }

    public void setUseJarStaticResources(final boolean useJarStaticResources) {
        this.useJarStaticResources = useJarStaticResources;
    }

}
