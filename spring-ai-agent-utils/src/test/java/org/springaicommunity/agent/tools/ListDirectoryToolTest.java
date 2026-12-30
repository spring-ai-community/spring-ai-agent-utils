/*
 * Copyright 2026 - 2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springaicommunity.agent.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.AclEntry;
import java.nio.file.attribute.AclEntryPermission;
import java.nio.file.attribute.AclEntryType;
import java.nio.file.attribute.AclFileAttributeView;
import java.util.ArrayList;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Tests for {@link ListDirectoryTool}.
 */
class ListDirectoryToolTest {

    @TempDir
    Path tempDir;

    private final ListDirectoryTool tool = ListDirectoryTool.builder().build();

    @Test
    void shouldNotListTargetDirectoryItself() throws IOException {
        Files.writeString(tempDir.resolve("App.java"), "code");

        String result = tool.listDirectory(tempDir.toString(), 1, 1);

        assertThat(result).contains("[file] App.java");
    }

    @Test
    void shouldListNestedEntriesAndSkipIgnored() throws IOException {
        Path sub = Files.createDirectory(tempDir.resolve("sub"));
        Files.writeString(sub.resolve("Inner.java"), "code");
        Files.createDirectory(tempDir.resolve("node_modules"));

        String result = tool.listDirectory(tempDir.toString(), 2, null);

        assertThat(result).contains("[dir]  sub", Path.of("sub", "Inner.java").toString())
                .doesNotContain("node_modules");
    }

    @Test
    void shouldSkipUnreadableDirectory() throws IOException {
        Files.writeString(tempDir.resolve("App.java"), "code");
        Path locked = Files.createDirectory(tempDir.resolve("locked"));

        var view = Files.getFileAttributeView(locked, AclFileAttributeView.class);
        assumeTrue(view != null); // Windows only
        var original = view.getAcl();
        var me = tempDir.getFileSystem()
                .getUserPrincipalLookupService()
                .lookupPrincipalByName(System.getProperty("user.name"));
        var rules = new ArrayList<>(original);
        rules.add(0, AclEntry.newBuilder()
                .setType(AclEntryType.DENY)
                .setPrincipal(me)
                .setPermissions(AclEntryPermission.LIST_DIRECTORY)
                .build());

        try {
            view.setAcl(rules);

            String result = tool.listDirectory(tempDir.toString(), 2, null);

            assertThat(result).contains("[file] App.java", "[dir]  locked");
        }
        finally {
            view.setAcl(original);
        }
    }

}