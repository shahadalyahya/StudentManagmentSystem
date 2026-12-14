package com.studentmanagementsystem.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import com.studentmanagementsystem.constants.ConfigKeys;
import com.studentmanagementsystem.constants.Messages.ErrorMessage;

/**
 * Loads the application settings from the config file on the classpath.
 */
public final class ConfigLoader {

	private static final Properties properties = new Properties();

	static {
		try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream(ConfigKeys.CONFIG_FILE)) {

			if (input == null) {
				throw new IllegalStateException(ErrorMessage.CONFIG_ERROR);
			}

			properties.load(input);

		} catch (IOException e) {
			throw new IllegalStateException(ErrorMessage.CONFIG_ERROR, e);
		}
	}

	private ConfigLoader() {
	}

	/**
	 * Returns the value of a setting, or null if the key is not found.
	 */
	public static String getProperty(String key) {
		return properties.getProperty(key);
	}
}
