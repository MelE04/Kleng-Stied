package klengstied;

import java.util.Arrays;
import java.io.IOException;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;

import kleinestaedte.preset.ArgumentParser;
import klengstied.config.Config;
import klengstied.config.InvalidConfigException;
import kleinestaedte.preset.Logger;

public class Main {

	public static void main(String[] args) {
		ArgumentParser settings = new ArgumentParser(
			args,
			"Kleng Stied",
			"0.0.1",
			Arrays.asList("Melina Eckert", "Julia Eisele", "Alexander Vorwerk"),
			Arrays.asList()
		);

		Config config = null;
		try {
			config = new Config(settings.gameConfigurationFile);
		} catch (InvalidConfigException | ParserConfigurationException | SAXException | IOException e) {
			Logger.error(e);
			System.exit(1);
		}
	}
}