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
package org.springaicommunity.agent.utils;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.parallel.Isolated;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import org.springaicommunity.agent.tools.AskUserQuestionTool.Question;
import org.springaicommunity.agent.tools.AskUserQuestionTool.Question.Option;

import static org.assertj.core.api.Assertions.assertThat;

@Isolated("Replaces System.in to exercise the CLI handler")
class CommandLineQuestionHandlerTest {

	@ParameterizedTest
	@CsvSource(delimiter = '|', textBlock = """
			false | 2       | Beta
			false | 1,2     | 1,2
			false | 1,      | 1,
			true  | 2, 1    | Beta, Alpha
			true  | 1,9     | 1,9
			true  | 1,      | 1,
			true  | 1,other | 1,other
			""")
	void interpretsSelectionsAccordingToQuestionMode(boolean multiSelect, String input, String expected) {
		Question question = new Question("Which option?", "Options",
				List.of(new Option("Alpha", "First option"), new Option("Beta", "Second option")), multiSelect);
		InputStream originalInput = System.in;
		try {
			System.setIn(new ByteArrayInputStream((input + "\n").getBytes(StandardCharsets.UTF_8)));
			assertThat(new CommandLineQuestionHandler().handle(List.of(question)))
				.containsEntry(question.question(), expected);
		}
		finally {
			System.setIn(originalInput);
		}
	}

}
