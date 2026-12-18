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
package com.qcadoo.plugins.qcadooExport.internal.controllers;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.anyBoolean;
import static org.mockito.Matchers.anyString;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import java.util.Collections;

import org.junit.Before;
import org.junit.Test;

import com.google.common.collect.Sets;
import com.qcadoo.view.api.ComponentState.MessageType;
import com.qcadoo.view.api.components.GridComponent;

public class ExportRowsLimitCheckerTest {

    private static final int L_EXPORT_MAX_ROWS = 100000;

    private ExportRowsLimitChecker exportRowsLimitChecker;

    private GridComponent grid;

    @Before
    public void init() {
        exportRowsLimitChecker = new ExportRowsLimitChecker();

        setField(exportRowsLimitChecker, "exportMaxRows", L_EXPORT_MAX_ROWS);

        grid = mock(GridComponent.class);

        given(grid.getSelectedEntitiesIds()).willReturn(Collections.<Long> emptySet());
    }

    @Test
    public void shouldAllowExportUpToLimit() {
        // given
        given(grid.getTotalNumberOfEntities()).willReturn(L_EXPORT_MAX_ROWS);

        // when
        boolean canExport = exportRowsLimitChecker.canExport(grid);

        // then
        assertTrue(canExport);
        verify(grid, never()).addMessage(anyString(), any(MessageType.class), anyBoolean(), any(String[].class));
    }

    @Test
    public void shouldNotAllowExportAboveLimit() {
        // given
        given(grid.getTotalNumberOfEntities()).willReturn(3754701);

        // when
        boolean canExport = exportRowsLimitChecker.canExport(grid);

        // then
        assertFalse(canExport);
        verify(grid).addMessage("qcadooView.ribbon.genericExport.tooManyRows", MessageType.FAILURE, false, "3754701", "100000");
    }

    @Test
    public void shouldAllowExportOfSelectedRecords() {
        // given
        given(grid.getSelectedEntitiesIds()).willReturn(Sets.newHashSet(13L));

        // when
        boolean canExport = exportRowsLimitChecker.canExport(grid);

        // then
        assertTrue(canExport);
        verify(grid, never()).getTotalNumberOfEntities();
    }

}
