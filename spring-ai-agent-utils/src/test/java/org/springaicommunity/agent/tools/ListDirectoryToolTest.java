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

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link ListDirectoryTool}.
 *
 * @author Anuj Malhotra
 */
class ListDirectoryToolTest {

	@TempDir
	Path tempDir;

	@Test
	@DisplayName("Should list a directory that is itself inside an ignored-name directory")
	void shouldListDirectoryUnderIgnoredAncestor() throws IOException {
		Path project = Files.createDirectories(this.tempDir.resolve("build").resolve("myapp"));
		Files.writeString(project.resolve("App.java"), "class App {}");
		Files.createDirectories(project.resolve("src"));

		String result = ListDirectoryTool.builder().build().listDirectory(project.toString(), null, null);

		assertThat(result).contains("[file] App.java").contains("[dir]  src").doesNotContain("Directory is empty");
	}

	@Test
	@DisplayName("Should list a working directory under an ignored-name ancestor when no path is given")
	void shouldListWorkingDirectoryUnderIgnoredAncestor() throws IOException {
		Path project = Files.createDirectories(this.tempDir.resolve("target").resolve("workspace"));
		Files.writeString(project.resolve("notes.txt"), "hi");

		String result = ListDirectoryTool.builder().workingDirectory(project).build().listDirectory(null, null, null);

		assertThat(result).contains("[file] notes.txt");
	}

	@Test
	@DisplayName("Should still skip ignored directories below the listed directory")
	void shouldSkipIgnoredDirectoriesBelowTarget() throws IOException {
		Path project = Files.createDirectories(this.tempDir.resolve("dist").resolve("myapp"));
		Files.createDirectories(project.resolve("node_modules").resolve("lib"));
		Files.createDirectories(project.resolve(".git"));
		Files.writeString(project.resolve("pom.xml"), "<project/>");

		String result = ListDirectoryTool.builder().build().listDirectory(project.toString(), 3, null);

		assertThat(result).contains("[file] pom.xml").doesNotContain("node_modules").doesNotContain(".git");
	}

}
