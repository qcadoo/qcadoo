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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.qcadoo.view.api.ComponentState.MessageType;
import com.qcadoo.view.api.components.GridComponent;

@Service
public class ExportRowsLimitChecker {

    private static final String L_TOO_MANY_ROWS_MESSAGE = "qcadooView.ribbon.genericExport.tooManyRows";

    @Value("${exportMaxRows:100000}")
    private int exportMaxRows;

    /**
     * Checks if records of the grid can be exported. Export of selected records is always allowed. Export of all records is
     * allowed when their number does not exceed the limit; otherwise a failure message is added to the grid.
     *
     * @param grid
     *            grid to export
     * @return true if export can be performed
     */
    public boolean canExport(final GridComponent grid) {
        if (!grid.getSelectedEntitiesIds().isEmpty()) {
            return true;
        }

        int totalNumberOfEntities = grid.getTotalNumberOfEntities();

        if (totalNumberOfEntities > exportMaxRows) {
            grid.addMessage(L_TOO_MANY_ROWS_MESSAGE, MessageType.FAILURE, false, String.valueOf(totalNumberOfEntities),
                    String.valueOf(exportMaxRows));

            return false;
        }

        return true;
    }

}
