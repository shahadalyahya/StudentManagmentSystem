
package com.studentmanagmentsystem.util;

import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

import com.studentmanagmentsystem.constants.ErrorMessage;

public class ConfigLoader {

	private static final Properties properties = new Properties();

	static {
		try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("config.properties")) {

			if (input == null) {
				throw new IllegalStateException(ErrorMessage.CONFIG_ERROR);
			}

			properties.load(input);

		} catch (IOException e) {
			throw new IllegalStateException(ErrorMessage.CONFIG_ERROR, e);
		}
	}

	public static String getProperty(String key) {
		return properties.getProperty(key);
	}
}
