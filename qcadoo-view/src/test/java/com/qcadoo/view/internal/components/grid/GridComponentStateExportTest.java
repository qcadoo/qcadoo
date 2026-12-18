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
package com.qcadoo.view.internal.components.grid;

import static org.junit.Assert.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.ReflectionTestUtils.setField;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.springframework.context.ApplicationContext;

import com.google.common.collect.Lists;
import com.qcadoo.localization.api.TranslationService;
import com.qcadoo.model.api.DataDefinition;
import com.qcadoo.model.api.Entity;
import com.qcadoo.model.api.search.SearchCriteriaBuilder;
import com.qcadoo.model.api.search.SearchCriterion;
import com.qcadoo.model.api.search.SearchResult;
import com.qcadoo.security.api.SecurityRolesService;
import com.qcadoo.view.internal.states.AbstractComponentState;

public class GridComponentStateExportTest {

    private static final int L_TOTAL_NUMBER_OF_ENTITIES = 3754701;

    private GridComponentState grid;

    private DataDefinition dataDefinition;

    private SearchCriteriaBuilder criteria;

    private List<Entity> pageEntities;

    private List<Entity> allEntities;

    @Before
    public void init() throws Exception {
        dataDefinition = mock(DataDefinition.class);
        criteria = mock(SearchCriteriaBuilder.class);

        given(dataDefinition.find()).willReturn(criteria);
        given(dataDefinition.getPluginIdentifier()).willReturn("plugin");
        given(dataDefinition.getName()).willReturn("product");

        Map<String, GridComponentColumn> columns = new LinkedHashMap<String, GridComponentColumn>();

        GridComponentPattern pattern = mock(GridComponentPattern.class);
        given(pattern.getColumns()).willReturn(columns);
        given(pattern.getBelongsToFieldDefinition()).willReturn(null);
        given(pattern.isActivable()).willReturn(false);
        given(pattern.isWeakRelation()).willReturn(false);
        given(pattern.filterColumnsWithAccess(any(Collection.class))).willReturn(Collections.<GridComponentColumn> emptyList());

        ApplicationContext applicationContext = mock(ApplicationContext.class);
        setField(pattern, "applicationContext", applicationContext);
        given(applicationContext.getBean(SecurityRolesService.class)).willReturn(mock(SecurityRolesService.class));

        grid = new GridComponentState(dataDefinition, pattern);
        grid.setDataDefinition(dataDefinition);
        grid.setTranslationService(mock(TranslationService.class));

        pageEntities = Lists.newArrayList(mock(Entity.class));
        allEntities = Lists.newArrayList(mock(Entity.class), mock(Entity.class), mock(Entity.class));

        SearchResult pageResult = mock(SearchResult.class);
        given(pageResult.getEntities()).willReturn(pageEntities);
        given(pageResult.getTotalNumberOfEntities()).willReturn(L_TOTAL_NUMBER_OF_ENTITIES);

        SearchResult allResult = mock(SearchResult.class);
        given(allResult.getEntities()).willReturn(allEntities);
        given(allResult.getTotalNumberOfEntities()).willReturn(allEntities.size());

        given(criteria.list()).willReturn(pageResult, allResult);
    }

    private void initializeGrid(final JSONObject selectedEntities) throws Exception {
        JSONObject jsonContent = new JSONObject();
        jsonContent.put(GridComponentState.JSON_FIRST_ENTITY, 60);
        jsonContent.put(GridComponentState.JSON_MAX_ENTITIES, 30);
        jsonContent.put(GridComponentState.JSON_FILTERS_ENABLED, false);

        if (selectedEntities != null) {
            jsonContent.put(GridComponentState.JSON_SELECTED_ENTITIES, selectedEntities);
        }

        grid.initialize(new JSONObject(Collections.singletonMap(AbstractComponentState.JSON_CONTENT, jsonContent)),
                Locale.ENGLISH);
    }

    @Test
    public void shouldReturnTotalNumberOfEntitiesLoadingOnlyCurrentPage() throws Exception {
        // given
        initializeGrid(null);

        // when
        int totalNumberOfEntities = grid.getTotalNumberOfEntities();

        // then
        assertEquals(L_TOTAL_NUMBER_OF_ENTITIES, totalNumberOfEntities);
        assertEquals(pageEntities, grid.getEntities());
        verify(criteria).setFirstResult(60);
        verify(criteria).setMaxResults(30);
        verify(criteria, times(1)).list();
    }

    @Test
    public void shouldExportAllRecordsWithoutChangingCurrentPage() throws Exception {
        // given
        initializeGrid(null);

        // when
        List<Map<String, String>> values = grid.getColumnValuesOfAllRecords();

        // then
        assertEquals(allEntities.size(), values.size());
        assertEquals(pageEntities, grid.getEntities());
        verify(criteria, times(1)).setFirstResult(anyInt());
        verify(criteria, times(1)).setMaxResults(anyInt());
        verify(criteria, times(2)).list();
        verify(criteria, never()).add(any(SearchCriterion.class));
    }

    @Test
    public void shouldExportOnlySelectedRecords() throws Exception {
        // given
        initializeGrid(new JSONObject(Collections.singletonMap("13", true)));

        // when
        List<Map<String, String>> values = grid.getColumnValuesOfSelectedRecords();

        // then
        assertEquals(allEntities.size(), values.size());
        verify(criteria, times(1)).add(any(SearchCriterion.class));
        verify(criteria, times(1)).setMaxResults(anyInt());
        verify(criteria, times(2)).list();
    }

    @Test
    public void shouldNotQueryDatabaseWhenNoRecordsAreSelected() throws Exception {
        // given
        initializeGrid(null);

        // when
        List<Map<String, String>> values = grid.getColumnValuesOfSelectedRecords();

        // then
        assertEquals(0, values.size());
        verify(criteria, times(1)).list();
    }

    @Test
    public void shouldExportEntitiesSetDirectly() throws Exception {
        // given
        initializeGrid(null);

        List<Entity> entities = Lists.newArrayList(mock(Entity.class), mock(Entity.class));

        grid.setEntities(entities);

        // when
        List<Map<String, String>> values = grid.getColumnValuesOfAllRecords();

        // then
        assertEquals(entities.size(), values.size());
        assertEquals(entities.size(), grid.getTotalNumberOfEntities());
        verify(criteria, never()).list();
    }

}
