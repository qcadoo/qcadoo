/*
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
var QCD = QCD || {};

// Wspólna logika filtrowania tekstowego w SlickGrid.
// '*' = dowolny ciąg znaków, '.' = dowolny pojedynczy znak, pozostałe znaki dosłownie.
// Dopasowanie "zawiera", bez rozróżniania wielkości liter.
// Plik ma sufiks -min.js, aby profil compressResources nie włączył go do qcadoo-min.js.
QCD.slickGridFilter = (function () {
    let cache = {};

    function getRegExp(text) {
        if (!cache[text]) {
            let pattern = text.split('').map(function (ch) {
                if (ch === '*') {
                    return '.*';
                } else if (ch === '.') {
                    return '.';
                }
                return ch.replace(/[\\^$+?()[\]{}|\/-]/g, '\\$&');
            }).join('');
            cache[text] = new RegExp(pattern, 'i');
        }
        return cache[text];
    }

    function matches(filterText, value) {
        return getRegExp(filterText).test(value);
    }

    return {
        matches: matches
    };
})();
