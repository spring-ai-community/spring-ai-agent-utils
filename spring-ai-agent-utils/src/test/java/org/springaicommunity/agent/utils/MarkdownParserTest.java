/*
 * Copyright 2025 - 2025 the original author or authors.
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

import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springaicommunity.agent.tools.SkillsTool;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link MarkdownParser}.
 *
 * @author Christian Tzolov
 */
@DisplayName("MarkdownParser Tests")
class MarkdownParserTest {

	@Nested
	@DisplayName("Front Matter Delimiter Tests")
	class FrontMatterDelimiterTests {

		@Test
		void shouldPreserveDashesInMetadataValues() {
			String markdown = "---\nname: diff-skill\ndescription: \"Compare before---after\"\n---\n# Instructions";
			MarkdownParser parser = new MarkdownParser(markdown);

			assertThat(parser.getFrontMatter()).containsEntry("name", "diff-skill")
				.containsEntry("description", "Compare before---after");
			assertThat(parser.getContent()).isEqualTo("# Instructions");
		}

		@Test
		void shouldNotTreatLongerDashLinesAsClosingDelimiters() {
			MarkdownParser parser = new MarkdownParser("---\n----\nname: diff-skill\n---\n# Instructions");

			assertThat(parser.getFrontMatter()).containsEntry("name", "diff-skill");
			assertThat(parser.getContent()).isEqualTo("# Instructions");
		}

		@Test
		void shouldNotTreatDelimiterPrefixesAsFrontMatter() {
			String markdown = "---heading\nname: diff-skill\n---\n# Instructions";
			MarkdownParser parser = new MarkdownParser(markdown);

			assertThat(parser.getFrontMatter()).isEmpty();
			assertThat(parser.getContent()).isEqualTo(markdown);
		}

		@Test
		void shouldPreserveDocumentWithoutStandaloneClosingDelimiter() {
			String markdown = "---\nname: diff-skill\ndescription: Compare before---after\n# Instructions";
			MarkdownParser parser = new MarkdownParser(markdown);

			assertThat(parser.getFrontMatter()).isEmpty();
			assertThat(parser.getContent()).isEqualTo(markdown);
		}

		@Test
		void shouldParseCrLfDelimitersWithTrailingWhitespace() {
			MarkdownParser parser = new MarkdownParser("--- \t\r\nname: diff-skill\r\n---\t \r\n# Instructions");

			assertThat(parser.getFrontMatter()).containsEntry("name", "diff-skill");
			assertThat(parser.getContent()).isEqualTo("# Instructions");
		}

		@Test
		void shouldParseClosingDelimiterAtEndOfInput() {
			MarkdownParser parser = new MarkdownParser("---\nname: diff-skill\n---");

			assertThat(parser.getFrontMatter()).containsEntry("name", "diff-skill");
			assertThat(parser.getContent()).isEmpty();
		}

	}

	@Nested
	@DisplayName("Front Matter Parsing Tests")
	class FrontMatterParsingTests {

		@Test
		@DisplayName("Should parse front matter with double quotes")
		void shouldParseFrontMatterWithDoubleQuotes() {
			String markdown = """
					---
					title: "My Blog Post"
					author: "John Doe"
					date: "2024-01-15"
					---

					# Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			assertThat(frontMatter).hasSize(3)
				.containsEntry("title", "My Blog Post")
				.containsEntry("author", "John Doe")
				.containsEntry("date", "2024-01-15");
		}

		@Test
		@DisplayName("Should parse front matter with single quotes")
		void shouldParseFrontMatterWithSingleQuotes() {
			String markdown = """
					---
					title: 'My Blog Post'
					author: 'John Doe'
					---

					Content here
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			assertThat(frontMatter).hasSize(2)
				.containsEntry("title", "My Blog Post")
				.containsEntry("author", "John Doe");
		}

		@Test
		@DisplayName("Should parse front matter without quotes")
		void shouldParseFrontMatterWithoutQuotes() {
			String markdown = """
					---
					title: My Blog Post
					author: John Doe
					year: 2024
					---

					Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			assertThat(frontMatter).hasSize(3)
				.containsEntry("title", "My Blog Post")
				.containsEntry("author", "John Doe")
				.containsEntry("year", "2024");
		}

		@Test
		@DisplayName("Should parse front matter with mixed quote styles")
		void shouldParseFrontMatterWithMixedQuotes() {
			String markdown = """
					---
					title: "My Blog Post"
					author: 'John Doe'
					category: Technology
					---

					# Heading
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			assertThat(frontMatter).hasSize(3)
				.containsEntry("title", "My Blog Post")
				.containsEntry("author", "John Doe")
				.containsEntry("category", "Technology");
		}

		@Test
		@DisplayName("Should handle front matter with empty lines")
		void shouldHandleFrontMatterWithEmptyLines() {
			String markdown = """
					---
					title: My Title

					author: John Doe

					date: 2024-01-15
					---

					Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			assertThat(frontMatter).hasSize(3)
				.containsEntry("title", "My Title")
				.containsEntry("author", "John Doe")
				.containsEntry("date", "2024-01-15");
		}

		@Test
		@DisplayName("Should handle front matter values with colons")
		void shouldHandleFrontMatterValuesWithColons() {
			String markdown = """
					---
					title: Introduction: A Deep Dive
					time: 10:30 AM
					url: https://example.com
					---

					Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			assertThat(frontMatter).hasSize(3)
				.containsEntry("title", "Introduction: A Deep Dive")
				.containsEntry("time", "10:30 AM")
				.containsEntry("url", "https://example.com");
		}

		@Test
		@DisplayName("Should skip lines without colons in front matter")
		void shouldSkipLinesWithoutColons() {
			String markdown = """
					---
					title: My Title
					This line has no colon
					author: John Doe
					---

					Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			assertThat(frontMatter).hasSize(2)
				.containsEntry("title", "My Title")
				.containsEntry("author", "John Doe")
				.doesNotContainKey("This line has no colon");
		}

		@Test
		@DisplayName("Should handle front matter with spaces around keys and values")
		void shouldHandleSpacesAroundKeysAndValues() {
			String markdown = """
					---
					  title  :  My Title
					  author  :  John Doe
					---

					Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			assertThat(frontMatter).hasSize(2).containsEntry("title", "My Title").containsEntry("author", "John Doe");
		}

	}

	@Nested
	@DisplayName("Content Extraction Tests")
	class ContentExtractionTests {

		@Test
		@DisplayName("Should extract content after front matter")
		void shouldExtractContentAfterFrontMatter() {
			String markdown = """
					---
					title: My Post
					---

					# Welcome

					This is the content.
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			String content = parser.getContent();

			assertThat(content).isEqualTo("# Welcome\n\nThis is the content.");
		}

		@Test
		@DisplayName("Should trim whitespace from content")
		void shouldTrimWhitespaceFromContent() {
			String markdown = """
					---
					title: My Post
					---


					Content here


					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			String content = parser.getContent();

			assertThat(content).isEqualTo("Content here");
		}

		@Test
		@DisplayName("Should handle content with markdown formatting")
		void shouldHandleContentWithMarkdownFormatting() {
			String markdown = """
					---
					title: My Post
					---

					# Heading 1

					This is **bold** and *italic* text.

					- Item 1
					- Item 2

					```java
					System.out.println("Hello");
					```
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			String content = parser.getContent();

			assertThat(content).contains("# Heading 1")
				.contains("**bold**")
				.contains("*italic*")
				.contains("- Item 1")
				.contains("```java");
		}

	}

	@Nested
	@DisplayName("Document Without Front Matter Tests")
	class DocumentWithoutFrontMatterTests {

		@Test
		@DisplayName("Should treat entire document as content when no front matter")
		void shouldTreatEntireDocumentAsContentWhenNoFrontMatter() {
			String markdown = """
					# My Document

					This is content without front matter.
					""";

			MarkdownParser parser = new MarkdownParser(markdown);

			assertThat(parser.getFrontMatter()).isEmpty();
			assertThat(parser.getContent()).isEqualTo(markdown);
		}

		@Test
		@DisplayName("Should handle document starting with --- but no closing delimiter")
		void shouldHandleDocumentWithOpeningDelimiterOnly() {
			String markdown = """
					---
					This looks like front matter
					But there's no closing delimiter

					# Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);

			// Should treat entire document as content when no closing delimiter
			assertThat(parser.getFrontMatter()).isEmpty();
			assertThat(parser.getContent()).isEqualTo(markdown);
		}

		@Test
		@DisplayName("Should handle --- appearing in content")
		void shouldHandleDashesInContent() {
			String markdown = """
					# My Document

					This is content.

					---

					This is a horizontal rule.
					""";

			MarkdownParser parser = new MarkdownParser(markdown);

			assertThat(parser.getFrontMatter()).isEmpty();
			assertThat(parser.getContent()).isEqualTo(markdown);
		}

	}

	@Nested
	@DisplayName("Edge Cases Tests")
	class EdgeCasesTests {

		@Test
		@DisplayName("Should handle null input")
		void shouldHandleNullInput() {
			MarkdownParser parser = new MarkdownParser(null);

			assertThat(parser.getFrontMatter()).isEmpty();
			assertThat(parser.getContent()).isEmpty();
		}

		@Test
		@DisplayName("Should handle empty string input")
		void shouldHandleEmptyStringInput() {
			MarkdownParser parser = new MarkdownParser("");

			assertThat(parser.getFrontMatter()).isEmpty();
			assertThat(parser.getContent()).isEmpty();
		}

		@Test
		@DisplayName("Should handle front matter only with no content")
		void shouldHandleFrontMatterOnlyWithNoContent() {
			String markdown = """
					---
					title: My Post
					author: John Doe
					---
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			assertThat(frontMatter).hasSize(2).containsEntry("title", "My Post").containsEntry("author", "John Doe");
			assertThat(parser.getContent()).isEmpty();
		}

		@Test
		@DisplayName("Should handle empty front matter section")
		void shouldHandleEmptyFrontMatterSection() {
			String markdown = """
					---
					---

					# Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);

			assertThat(parser.getFrontMatter()).isEmpty();
			assertThat(parser.getContent()).isEqualTo("# Content");
		}

		@Test
		@DisplayName("Should handle front matter with only whitespace")
		void shouldHandleFrontMatterWithOnlyWhitespace() {
			String markdown = """
					---


					---

					Content here
					""";

			MarkdownParser parser = new MarkdownParser(markdown);

			assertThat(parser.getFrontMatter()).isEmpty();
			assertThat(parser.getContent()).isEqualTo("Content here");
		}

		@Test
		@DisplayName("Should handle value with only one quote character")
		void shouldHandleValueWithOneQuoteCharacter() {
			String markdown = """
					---
					title: "
					author: '
					---

					Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			// Single quote characters should not be removed
			assertThat(frontMatter).containsEntry("title", "\"").containsEntry("author", "'");
		}

		@Test
		@DisplayName("Should handle mismatched quotes")
		void shouldHandleMismatchedQuotes() {
			String markdown = """
					---
					title: "My Title'
					author: 'John Doe"
					---

					Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			// Valid YAML: the double-quoted title runs to the next double quote, across
			// the line
			assertThat(frontMatter).hasSize(1).containsEntry("title", "My Title' author: 'John Doe");
		}

		@Test
		@DisplayName("Should handle empty key or value")
		void shouldHandleEmptyKeyOrValue() {
			String markdown = """
					---
					: value without key
					key without value:
					:
					---

					Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			// Empty keys should be skipped (colonIndex > 0 check)
			// Empty values should be stored as empty strings
			assertThat(frontMatter).containsEntry("key without value", "");
		}

	}

	@Nested
	@DisplayName("YAML Front Matter Tests")
	class YamlFrontMatterTests {

		@Test
		@DisplayName("Should fold a block scalar description")
		void shouldFoldBlockScalar() {
			String markdown = """
					---
					name: deal-desk
					description: >
					  Use this skill when reps hold too much pricing authority,
					  or approval bottlenecks stall deals. Rule: keep it short.
					---
					# Deal desk
					""";

			Map<String, Object> frontMatter = new MarkdownParser(markdown).getFrontMatter();

			assertThat(frontMatter).hasSize(2)
				.containsEntry("name", "deal-desk")
				.containsEntry("description", "Use this skill when reps hold too much pricing authority, "
						+ "or approval bottlenecks stall deals. Rule: keep it short.\n");
		}

		@Test
		@DisplayName("Should keep line breaks of a literal block scalar, with strip chomping")
		void shouldKeepLiteralBlockScalar() {
			String markdown = """
					---
					name: steps
					description: |-
					  First line
					  Second line
					---
					Content
					""";

			Map<String, Object> frontMatter = new MarkdownParser(markdown).getFrontMatter();

			assertThat(frontMatter).containsEntry("description", "First line\nSecond line");
		}

		@Test
		@DisplayName("Should join a plain value that wraps onto indented lines")
		void shouldJoinWrappedPlainValue() {
			String markdown = """
					---
					name: pdf-processor
					description: Extract text and tables from PDF files, fill forms, merge documents.
					  Use when working with PDF files or when the user mentions PDFs, forms,
					  or document extraction.
					---
					Content
					""";

			Map<String, Object> frontMatter = new MarkdownParser(markdown).getFrontMatter();

			assertThat(frontMatter).hasSize(2)
				.containsEntry("description", "Extract text and tables from PDF files, fill forms, merge documents. "
						+ "Use when working with PDF files or when the user mentions PDFs, forms, or document extraction.");
		}

		@Test
		@DisplayName("Should keep a nested map under its key, not as top-level keys")
		void shouldKeepNestedMapUnderItsKey() {
			String markdown = """
					---
					name: tracker
					description: Tracks goals
					metadata:
					  author: someone
					  tags: [ops, goals]
					---
					Content
					""";

			Map<String, Object> frontMatter = new MarkdownParser(markdown).getFrontMatter();

			assertThat(frontMatter).hasSize(3)
				.containsEntry("metadata", "{author=someone, tags=[ops, goals]}")
				.doesNotContainKeys("author", "tags");
		}

		@Test
		@DisplayName("Should return numbers, booleans, dates and empty values as written")
		void shouldReturnScalarsAsWritten() {
			String markdown = """
					---
					version: 1.10
					draft: true
					date: 2024-01-15
					empty:
					---
					Content
					""";

			Map<String, Object> frontMatter = new MarkdownParser(markdown).getFrontMatter();

			assertThat(frontMatter).containsEntry("version", "1.10")
				.containsEntry("draft", "true")
				.containsEntry("date", "2024-01-15")
				.containsEntry("empty", "");
		}


		// The cases below are adapted from #109.

		@ParameterizedTest
		@MethodSource("blockScalars")
		@DisplayName("Should parse every block scalar form without turning its lines into keys")
		void shouldParseBlockScalarForms(String indicator, String expected) {
			MarkdownParser parser = new MarkdownParser("---\nname: sample\ndescription: " + indicator
					+ "\n  Mandatory entry point: read first\n  before using the tool.\n\nlicense: MIT\n---\n# Body");

			assertThat(parser.getFrontMatter()).hasSize(3)
				.containsEntry("name", "sample")
				.containsEntry("description", expected)
				.containsEntry("license", "MIT");
			assertThat(parser.getContent()).isEqualTo("# Body");
		}

		static Stream<Arguments> blockScalars() {
			return Stream.of(Arguments.of(">", "Mandatory entry point: read first before using the tool.\n"),
					Arguments.of(">-", "Mandatory entry point: read first before using the tool."),
					Arguments.of(">+", "Mandatory entry point: read first before using the tool.\n\n"),
					Arguments.of("|", "Mandatory entry point: read first\nbefore using the tool.\n"),
					Arguments.of("|-", "Mandatory entry point: read first\nbefore using the tool."),
					Arguments.of("|+", "Mandatory entry point: read first\nbefore using the tool.\n\n"));
		}

		@Test
		@DisplayName("Should keep extra indentation in a literal block scalar and normalize CRLF")
		void shouldKeepIndentationAndNormalizeCrLf() {
			MarkdownParser parser = new MarkdownParser(
					"---\r\ndescription: |-\r\n  First line.\r\n    nested: detail\r\n  Last line.\r\n---");

			assertThat(parser.getFrontMatter()).hasSize(1)
				.containsEntry("description", "First line.\n  nested: detail\nLast line.");
		}

		@Test
		@DisplayName("Should not let an empty block scalar take the next field")
		void shouldNotLetEmptyBlockScalarTakeNextField() {
			MarkdownParser parser = new MarkdownParser("---\ndescription: >\nlicense: MIT\n---");

			assertThat(parser.getFrontMatter()).hasSize(2)
				.containsEntry("description", "")
				.containsEntry("license", "MIT");
		}

		@Test
		@DisplayName("Should keep quoted block indicators as plain strings")
		void shouldKeepQuotedIndicatorsAsStrings() {
			MarkdownParser parser = new MarkdownParser("---\nfolded: \">\"\nliteral: '|-'\n---");

			assertThat(parser.getFrontMatter()).containsEntry("folded", ">").containsEntry("literal", "|-");
		}

		@Test
		@DisplayName("Should advertise the whole description in the skill XML, with no stray elements")
		void shouldAdvertiseWholeDescriptionInSkillXml() {
			MarkdownParser parser = new MarkdownParser(
					"---\nname: sample\ndescription: >-\n  Mandatory entry point: read first\n  before using the tool.\n---\n# Body");
			SkillsTool.Skill skill = new SkillsTool.Skill("/skills/sample", parser.getFrontMatter(), parser.getContent());

			assertThat(skill.toXml())
				.contains("<description>Mandatory entry point: read first before using the tool.</description>")
				.doesNotContain("<Mandatory entry point>");
		}

	}

	@Nested
	@DisplayName("Immutability Tests")
	class ImmutabilityTests {

		@Test
		@DisplayName("Should return a copy of front matter map")
		void shouldReturnCopyOfFrontMatterMap() {
			String markdown = """
					---
					title: My Post
					---

					Content
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter1 = parser.getFrontMatter();
			Map<String, Object> frontMatter2 = parser.getFrontMatter();

			// Should be equal but not the same instance
			assertThat(frontMatter1).isEqualTo(frontMatter2).isNotSameAs(frontMatter2);

			// Modifying returned map should not affect subsequent calls
			frontMatter1.put("new-key", "new-value");
			Map<String, Object> frontMatter3 = parser.getFrontMatter();

			assertThat(frontMatter3).doesNotContainKey("new-key").hasSize(1);
		}

	}

	@Nested
	@DisplayName("Complex Real-World Examples")
	class RealWorldExamplesTests {

		@Test
		@DisplayName("Should parse blog post with comprehensive front matter")
		void shouldParseBlogPostWithComprehensiveFrontMatter() {
			String markdown = """
					---
					title: "Understanding Spring AI"
					author: John Doe
					date: 2024-01-15
					tags: "spring, ai, machine-learning"
					category: Tutorial
					published: true
					---

					# Introduction to Spring AI

					Spring AI provides a powerful abstraction layer for working with AI models.

					## Key Features

					- Easy integration
					- Multiple model support
					- Flexible configuration
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			assertThat(frontMatter).hasSize(6)
				.containsEntry("title", "Understanding Spring AI")
				.containsEntry("author", "John Doe")
				.containsEntry("date", "2024-01-15")
				.containsEntry("tags", "spring, ai, machine-learning")
				.containsEntry("category", "Tutorial")
				.containsEntry("published", "true");

			assertThat(parser.getContent()).startsWith("# Introduction to Spring AI")
				.contains("## Key Features")
				.contains("- Easy integration");
		}

		@Test
		@DisplayName("Should parse documentation with metadata")
		void shouldParseDocumentationWithMetadata() {
			String markdown = """
					---
					version: 1.0.0
					last-updated: 2024-01-15
					status: draft
					reviewers: "Alice, Bob, Charlie"
					---

					# API Documentation

					## Overview

					This document describes the API endpoints.
					""";

			MarkdownParser parser = new MarkdownParser(markdown);
			Map<String, Object> frontMatter = parser.getFrontMatter();

			assertThat(frontMatter).hasSize(4)
				.containsEntry("version", "1.0.0")
				.containsEntry("last-updated", "2024-01-15")
				.containsEntry("status", "draft")
				.containsEntry("reviewers", "Alice, Bob, Charlie");
		}

	}

}
