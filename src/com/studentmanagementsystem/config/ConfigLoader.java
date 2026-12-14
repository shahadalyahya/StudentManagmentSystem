
package com.studentmanagementsystem.config;

import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

import com.studentmanagementsystem.constants.Messages.ErrorMessage;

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
