package klengstied;

import java.util.Arrays;

import kleinestaedte.preset.ArgumentParser;
import klengstied.config.Config;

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
		if ( settings.gameConfigurationFile != null ) {
			config = new Config(settings.gameConfigurationFile);
		}
	}
}