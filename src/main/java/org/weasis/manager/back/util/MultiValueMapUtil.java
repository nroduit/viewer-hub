package org.weasis.manager.back.util;

import org.springframework.util.MultiValueMap;

public class MultiValueMapUtil {

	/**
	 * If not present add value at the first position in the list of values of the key
	 * selected otherwise make a regular add..
	 * @param map Map to process
	 * @param key Key selected
	 * @param value Value to add
	 */
	public static void multiValueMapAddFirst(MultiValueMap<String, String> map, String key, String value) {
		if (map.get(key) == null) {
			map.add(key, value);
		}
		else {
			map.get(key).add(0, value);
		}
	}

}
