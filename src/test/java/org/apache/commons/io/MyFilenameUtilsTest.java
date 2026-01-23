/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.commons.io;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MyFilenameUtilsTest {

    @Test
    void testGetExtension() {
        // Testujemy różne scenariusze dla metody getExtension
        assertEquals("txt", FilenameUtils.getExtension("test.txt"));
        assertEquals("", FilenameUtils.getExtension("README"));
        assertEquals(null, FilenameUtils.getExtension(null));
        assertEquals("gz", FilenameUtils.getExtension("archive.tar.gz"));
    }

    @Test
    void testConcat(){
        assertEquals("first\\second", FilenameUtils.concat("first", "second"));
        assertEquals(null, FilenameUtils.concat(null, null));
    }

    @Test
    void testNormalize() {
        // Normalizacja usuwa podwójne separatory i obsługuje kropki
        assertEquals("a/b/c", FilenameUtils.normalize("a//b/c", true));
        assertEquals("a/c", FilenameUtils.normalize("a/b/../c", true));
        assertEquals("c", FilenameUtils.normalize("a/b/../../c", true));

        // Ważne: normalize zwraca null, jeśli wyjdziesz powyżej korzenia (root)
        assertNull(FilenameUtils.normalize("a/../../c"));
    }

    @Test
    void testGetPrefix() {
        // Testowanie rozpoznawania różnych typów systemów
        assertEquals("C:\\", FilenameUtils.getPrefix("C:\\test.txt"));
        assertEquals("/", FilenameUtils.getPrefix("/home/user/test.txt"));
        assertEquals("~user/", FilenameUtils.getPrefix("~user/test.txt"));

        // UNC (ścieżki sieciowe Windows)
        assertEquals("\\\\server\\", FilenameUtils.getPrefix("\\\\server\\share\\file.txt"));
    }

    @Test
    void testGetBaseName() {
        // Bazowa nazwa to nazwa pliku bez ścieżki i bez rozszerzenia
        assertEquals("file", FilenameUtils.getBaseName("C:/dev/project/file.txt"));
        assertEquals("archive.tar", FilenameUtils.getBaseName("archive.tar.gz"));
        assertEquals("", FilenameUtils.getBaseName("a/b/c/"));
    }

    @Test
    void testDirectoryContains() {
        // Sprawdza, czy jeden folder jest podrzędny wobec drugiego (bez dostępu do dysku!)
        // Uwaga: Metoda wymaga znormalizowanych ścieżek
        assertTrue(FilenameUtils.directoryContains("/a/b", "/a/b/c/d.txt"));
        assertFalse(FilenameUtils.directoryContains("/a/b", "/a/c/d.txt"));

        // Folder nie zawiera samego siebie
        assertFalse(FilenameUtils.directoryContains("/a/b", "/a/b"));
    }

    @Test
    void testGetName() {
        // getName zwraca nazwę pliku z rozszerzeniem, ale bez ścieżki
        assertEquals("file.txt", FilenameUtils.getName("C:/dev/project/file.txt"));
        assertEquals("image.jpg", FilenameUtils.getName("/home/user/pictures/image.jpg"));
        assertEquals("", FilenameUtils.getName("a/b/c/")); // Jeśli kończy się separatorem, nazwa jest pusta
    }

    @Test
    void testGetFullPath() {
        // getFullPath zwraca prefix + ścieżkę (włącznie z ostatnim separatorem)
        assertEquals("C:\\dev\\project\\", FilenameUtils.getFullPath("C:\\dev\\project\\file.txt"));
        assertEquals("/home/user/", FilenameUtils.getFullPath("/home/user/test.txt"));
        assertEquals("", FilenameUtils.getFullPath("test.txt")); // Brak ścieżki zwraca pusty ciąg
    }

    @Test
    void testEqualsNormalized() {
        // Porównuje dwie ścieżki po ich uprzednim znormalizowaniu
        // Ważne: domyślnie jest to Case-Sensitive (rozróżnia wielkość liter)
        assertTrue(FilenameUtils.equalsNormalized("/a/b/../c", "/a/c"));
        assertFalse(FilenameUtils.equalsNormalized("test.txt", "TEST.TXT"));

        // Mieszanie separatorów nie wpływa na wynik po normalizacji
        assertTrue(FilenameUtils.equalsNormalized("dir\\file.txt", "dir/file.txt"));
    }

    @Test
    void testIsExtension() {
        // Sprawdza, czy plik ma jedno z podanych rozszerzeń
        assertTrue(FilenameUtils.isExtension("document.pdf", "pdf"));
        assertTrue(FilenameUtils.isExtension("image.png", new String[]{"jpg", "png", "gif"}));

        // Wielkość liter ma znaczenie (domyślnie)
        assertFalse(FilenameUtils.isExtension("FILE.PDF", "pdf"));
    }

    @Test
    void testRemoveExtension() {
        // Usuwa rozszerzenie pliku, jeśli ono istnieje
        assertEquals("my_photo", FilenameUtils.removeExtension("my_photo.jpg"));
        assertEquals("archive.tar", FilenameUtils.removeExtension("archive.tar.gz"));
        assertEquals("README", FilenameUtils.removeExtension("README"));
    }

    @Test
    void testGetPath() {
        // getPath zwraca ścieżkę BEZ prefixu i BEZ nazwy pliku
        // Dla "C:\a\b\c.txt" -> "a\b\"
        assertEquals("dev/project/", FilenameUtils.getPath("C:/dev/project/file.txt"));
        assertEquals("user/documents/", FilenameUtils.getPath("/user/documents/resume.pdf"));
        assertEquals("", FilenameUtils.getPath("file.txt"));
    }


}

