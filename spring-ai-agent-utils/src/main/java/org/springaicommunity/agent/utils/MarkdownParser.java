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

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.representer.Representer;
import org.yaml.snakeyaml.resolver.Resolver;

/**
 * Parser for Markdown documents with optional YAML front matter.
 * <p>
 * This parser extracts YAML front matter (metadata) and content from Markdown documents.
 * Front matter is delimited by triple dashes (---) at the beginning of the document and
 * contains key-value pairs in YAML format.
 * <p>
 * Example Markdown with front matter:
 *
 * <pre>{@code
 * ---
 * title: My Document
 * author: John Doe
 * date: 2024-01-15
 * ---
 *
 * # Heading
 *
 * Document content here.
 * }</pre>
 * <p>
 * The parser supports:
 * <ul>
 * <li>Front matter as YAML, including block scalars ({@code >}, {@code |}), values that
 * span several lines, and nested maps and lists; every value is returned as a string</li>
 * <li>Front matter that is not valid YAML, read line by line as key-value pairs separated
 * by colons</li>
 * <li>Values with or without quotes (both single and double quotes are supported)</li>
 * <li>Documents without front matter (entire content is treated as body)</li>
 * <li>Empty or null markdown input</li>
 * </ul>
 *
 * @author Christian Tzolov
 */
public class MarkdownParser {

	private static final Pattern FRONT_MATTER_DELIMITER = Pattern.compile("(?m)^---[\\t ]*\\r?$");

	/**
	 * Map containing the parsed front matter key-value pairs.
	 */
	private Map<String, Object> frontMatter;

	/**
	 * The content of the markdown document (everything after the front matter).
	 */
	private String content;

	/**
	 * Constructs a new MarkdownParser and parses the provided markdown content. Parses
	 * the markdown content to extract front matter and body content.
	 * <p>
	 * Front matter must start with "---" at the beginning of the document and end with
	 * another "---". Everything between these delimiters is parsed as front matter.
	 * Everything after the closing delimiter is treated as content.
	 * @param markdown the markdown string to parse, may contain front matter delimited by
	 * triple dashes (---). Can be null or empty.
	 */
	public MarkdownParser(String markdown) {

		frontMatter = new HashMap<>();
		content = "";

		if (markdown == null || markdown.isEmpty()) {
			return;
		}

		// Front-matter delimiters must occupy an entire line.
		Matcher delimiterMatcher = FRONT_MATTER_DELIMITER.matcher(markdown);
		if (delimiterMatcher.lookingAt()) {
			int startIndex = delimiterMatcher.end();
			// Find the closing delimiter
			if (delimiterMatcher.find()) {
				// Extract front-matter section
				String frontMatterSection = markdown.substring(startIndex, delimiterMatcher.start());
				parseFrontMatter(frontMatterSection);

				// Extract remaining content (skip the closing --- and any following
				// newlines)
				content = markdown.substring(delimiterMatcher.end()).trim();
			}
			else {
				// No closing delimiter found, treat entire document as content
				content = markdown;
			}
		}
		else {
			// No front-matter, entire document is content
			content = markdown;
		}

	}

	private void parseFrontMatter(String frontMatterSection) {
		Map<?, ?> yaml = loadYaml(frontMatterSection);
		if (yaml != null) {
			yaml.forEach((key, value) -> frontMatter.put(String.valueOf(key), String.valueOf(value)));
			return;
		}
		parseLines(frontMatterSection);
	}

	/**
	 * Loads the front matter as a YAML map, with every scalar kept as a string.
	 * @return the map, or {@code null} when the front matter is not a valid YAML map
	 */
	private static Map<?, ?> loadYaml(String frontMatterSection) {
		LoaderOptions loaderOptions = new LoaderOptions();
		DumperOptions dumperOptions = new DumperOptions();
		Yaml yaml = new Yaml(new SafeConstructor(loaderOptions), new Representer(dumperOptions), dumperOptions,
				loaderOptions, new StringResolver());
		try {
			return (yaml.load(frontMatterSection) instanceof Map<?, ?> map) ? map : null;
		}
		catch (YAMLException ex) {
			return null;
		}
	}

	/**
	 * Reads each {@code key: value} line; used for front matter that is not valid YAML.
	 */
	private void parseLines(String frontMatterSection) {
		String[] lines = frontMatterSection.split("\n");

		for (String line : lines) {
			line = line.trim();

			if (line.isEmpty()) {
				continue;
			}

			// Split on first colon
			int colonIndex = line.indexOf(':');
			if (colonIndex > 0) {
				String key = line.substring(0, colonIndex).trim();
				String value = line.substring(colonIndex + 1).trim();

				// Removes surrounding quotes from a value string if present.
				value = removeQuotes(value);

				frontMatter.put(key, value);
			}
		}
	}

	private String removeQuotes(String value) {
		if (value.length() >= 2) {
			if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
				return value.substring(1, value.length() - 1);
			}
		}
		return value;
	}

	/**
	 * A resolver without implicit types, so that {@code 1.0}, {@code true} or a date stay
	 * strings, as the line parser returns them.
	 */
	private static final class StringResolver extends Resolver {

		@Override
		protected void addImplicitResolvers() {
		}

	}

	/**
	 * Returns a copy of the parsed front matter as a map.
	 * <p>
	 * The returned map contains all key-value pairs extracted from the front matter
	 * section. If no front matter was present or the input was null/empty, returns an
	 * empty map.
	 * @return a new map containing the front matter key-value pairs
	 */
	public Map<String, Object> getFrontMatter() {
		return new HashMap<>(frontMatter);
	}

	/**
	 * Returns the content portion of the markdown document.
	 * <p>
	 * This is everything after the closing front matter delimiter (---), with leading and
	 * trailing whitespace trimmed. If no front matter was present, returns the entire
	 * document. If the input was null or empty, returns an empty string.
	 * @return the markdown content as a string
	 */
	public String getContent() {
		return content;
	}

}
