# KlengStied - Game Project

## Project Overview

**KlengStied** is a Java-based board game inspired by *Tiny Towns*. It features resource management, building placement, and pattern matching to simulate gameplay on a grid-based game board with graphical output.

---

## Build Instructions

To compile the project, ensure you have **Java** and **Apache Ant** installed.

1. Navigate to the project root directory.
2. Run the build command:

```bash
ant build
````

To create a runnable JAR file, use:

```bash
ant jar
```

---

## Running the Game

If using the JAR, run the game with a command like this:

```bash
java -jar export/klengstied-dev.jar -c <config-file> -d 100 -g -pt RANDOM_AI RANDOM_AI -pc RED BLUE -pn Rot Blau
```

* Replace `<config-file>` with the path to your game configuration file (e.g., `resources/gameconfigs/instant.xml`).
* The flags specify delay, GUI mode, player types, colors, and names respectively.

---

## Help and Available Options

Running the program with the `--help` flag provides the following usage information:

```
usage: java -jar export/klengstied-dev.jar [-c <FILE>] [-d <DELAY>] [-g]
       [-h] [-ll <LEVEL>] [-pc <COLOR ...>] [-pn <NAME ...>] [-pt <TYPE ...>]

=========================================================================
                           Kleng Stied <0.0.1>
  Authors: Melina Eckert, Julia Eisele, Alexander Vorwerk
=========================================================================

Options:
 -c,--config <FILE>               The file from which the game
                                  configuration should be read.
 -d,--delay <DELAY>               Delay in milliseconds after an AI has
                                  made their move.
 -g,--gui                         Show the GUI, even if no HUMAN player
                                  exists.
 -h,--help                        Print this help message and some extra
                                  information about this program.
 -ll,--loglevel <LEVEL>           The maximum log level. [ERRORS,
                                  WARNINGS, INFO, DEBUG]
 -pc,--playerColors <COLOR ...>   The color(s) of the player(s). [RED,
                                  BLUE, #RRGGBB, ...]
 -pn,--playerNames <NAME ...>     The name(s) of the player(s).
 -pt,--playerTypes <TYPE ...>     The type(s) of the player(s). [HUMAN,
                                  RANDOM_AI, CHEATING_AI]

Preset: v1.0.1 (Fri Jun 27 19:20:00 CEST 2025)
SAG: v2.6.0 (Mon Jul 14 19:23:52 CEST 2025)
  This project uses the Simple APP Graphics (SAG) library.
    Website: https://gitlab.gwdg.de/app/sag
    License: BSD 3-Clause
  SAG includes and uses the SVG Salamander library.
    Website: http://blackears.github.io/svgSalamander
    License: BSD 3-Clause
    Copyright: Mark McKay (2010)
  SAG includes and uses OpenMoji - the open-source emoji and icon project.
    Website: https://openmoji.org
    License: CC BY-SA 4.0
  SAG includes and uses Font Awesome free icons.
    Website: https://fontawesome.com
    License: CC BY-SA 4.0
```
