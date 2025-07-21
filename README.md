<!--
  @author Melina Eckert
-->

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
ant prod
```

---

## Running the Game

If using the JAR, run the game with a command like this:

```bash
java -jar export/klengstied.jar -c <config-file> -d 100 -g -pt RANDOM_AI RANDOM_AI -pc RED BLUE -pn Rot Blau
```

* Replace `<config-file>` with the path to your game configuration file (e.g., `resources/gameconfigs/instant.xml`).
* The flags specify delay, GUI mode, player types, colors, and names respectively.

---

## How to Play

To start the game, use the following command in your terminal:

```bash
java -jar export/klengstied.jar -c resources/gameconfigs/example.xml -d 100 -g -pt HUMAN RANDOM_AI RANDOM_AI RANDOM_AI -pc RED BLUE GREEN YELLOW -pn Rot Blau Gruen Gelb
```

> **Note:** This example uses the `example.xml` configuration from the preset files.

---

### Placing a Resource (with the Hammer)

![Initial setup](resources/images/init.png)

If you see the **hammer icon** next to your board, you're the active player for this round and can choose the resource.

1. Click the **resource** card you want to use.
2. Click a **field** on your board to place it.
3. If done correctly, a **"next"** button will appear next to your board.
4. Click this button to proceed to the next turn.

![Next button](resources/images/next.png)

---

### Placing a Resource (without the Hammer)

![Resource shown through highlight](resources/images/resource.png)

If the hammer is displayed next to another player's board, that player chooses the resource for the round. In this case:

1. Simply select a **field** on your own board to place the already-selected resource. This resource should be highlighted as you can see in the picture above.
2. Then click the **"next"** button to proceed.

---

### Placing a Building

![Setup for a building](resources/images/ready.png)

After placing a resource, you may also place a **building**, once per round.

1. Select a **building** type from the options available.
2. Choose one of the resource tiles on your board that will serve as the **anchor** for the building.
3. The building will be placed **automatically** on the anchor tile.

![Finished building](resources/images/built.png)

---

### Victory Screen

As soon as all players (unless they have cheated) have completed their field, the game ends.
All **cheaters** receive **red exclamation marks** next to their field.
All **winners** receive a **golden crown** with their **score**.

![Victory screen](resources/images/final.png)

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
