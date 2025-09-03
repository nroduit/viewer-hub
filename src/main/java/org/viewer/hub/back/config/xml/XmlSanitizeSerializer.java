package org.viewer.hub.back.config.xml;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * This class allow to sanitize the values when serializing an object in xml
 */
public class XmlSanitizeSerializer extends StdSerializer<String> {

	public XmlSanitizeSerializer() {
		super(String.class);
	}

	@Override
	public void serialize(String value, JsonGenerator gen, SerializerProvider provider) throws IOException {
		gen.writeString(Objects.isNull(value) ? null : sanitizeForXml(value));
	}

	static String sanitizeForXml(String input) {
		return input == null ? null
				: input.codePoints()
					.filter(XmlSanitizeSerializer::isValidXmlCodePoint)
					.mapToObj(Character::toString)
					.collect(Collectors.joining());
	}

	private static boolean isValidXmlCodePoint(int cp) {
		return cp == 0x9 || cp == 0xA || cp == 0xD || (cp >= 0x20 && cp <= 0xD7FF) || (cp >= 0xE000 && cp <= 0xFFFD)
				|| (cp >= 0x10000 && cp <= 0x10FFFF);
	}

}
