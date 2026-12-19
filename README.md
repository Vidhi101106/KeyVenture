# KeyVenture

**CS2212A – Group Project | Western University | Fall 2026 | Team 5**

**Version:** 1.0.0

## Portfolio overview

This is the original five-person CS2212A team project, republished with permission. Vidhi contributed typing-performance analytics, achievement and badge logic, persistence fixes, character-shop/UI integration, and automated tests.

**Stack:** Java 23, Swing, Maven, Jackson (JSON), JUnit 5, Git/GitLab.

To build and run from a checkout with JDK 23+ and Maven:

```sh
mvn clean test
mvn package
java -jar target/keyventure-1.0.0.jar
```

This GitHub source distribution does not include the original precompiled submission JAR, generated Javadocs, editor settings, or player save data. The original team documentation follows.

## 1. Project Overview

KeyVenture is an educational desktop typing adventure game designed for children aged eight and older. Players improve their typing speed and accuracy by completing timed word challenges, defeating opponents, progressing through levels, earning rewards and unlocking characters.

The application includes player accounts, typing statistics, achievement badges, a character shop, customizable audio and accessibility settings, and password-protected parent and teacher controls.

KeyVenture is implemented in Java using Swing and stores application data locally using JSON. An internet connection is not required during gameplay.

## 2. Development Team

- Zainab – Audio management, settings, application startup and shutdown, testing and delivery documentation.
- Jiya – Core gameplay, levels, opponents, scoring and power-ups.
- Vidhi – Typing statistics, achievement badges and component integration.
- Yanet – Graphical user interface, navigation and accessibility.
- Vaishnarvee – Account management, data persistence, supervisor functionality and character shop.

All team members contributed to development, testing and project documentation.

## 3. System Requirements

- Windows 11 or a compatible desktop operating system.
- Java Development Kit (JDK) 23 or newer.
- Keyboard and mouse.
- Graphical desktop environment.
- Speakers or headphones for audio functionality.
- Write access to the application directory.
- Internet access during initial development tool installation and Maven dependency downloads.

An internet connection is not required to run the compiled application.

## 4. Required Tools and Libraries

| Tool or Library | Version | Purpose |
|---|---|---|
| Java Development Kit | 23 or newer | Compiling and running the application |
| Apache Maven | 3.10.2 used during development | Build automation and dependency management |
| Java Swing | Included with JDK | Graphical user interface |
| Java Sound API | Included with JDK | Music and sound effects |
| Jackson Databind | 2.18.2 | JSON data serialization and persistence |
| JUnit Jupiter | 5.11.4 | Automated unit testing |
| Maven Compiler Plugin | 3.14.1 | Java source compilation |
| Maven Surefire Plugin | 3.5.4 | Automated test execution |
| Maven Shade Plugin | 3.6.1 | Executable JAR packaging |
| Maven Javadoc Plugin | 3.12.0 used during documentation generation | HTML documentation |

Visual Studio Code with the Extension Pack for Java was used during development but is not required to build or run the application from the command line.

Maven automatically downloads the required third-party libraries and plugins specified in pom.xml. Manual installation of Jackson or JUnit is not required.

## 5. Installing Required Software on Windows

### 5.1 Install Java

1. Visit https://adoptium.net/temurin/releases/.
2. Download a Windows JDK distribution for Java 23 or newer that matches your computer's architecture.
3. Run the installer and follow the installation instructions.
4. Enable the option to configure JAVA_HOME and add Java to PATH if available.
5. Open Command Prompt and execute:

    java -version
    javac -version

Both commands should report Java 23 or newer.

If Java is not recognized, add the JDK installation's bin directory to the Windows PATH environment variable and set JAVA_HOME to the JDK installation directory.

Restart Command Prompt after modifying environment variables.

### 5.2 Install Apache Maven

Maven is required only when building from source, running automated tests or generating Javadocs.

1. Visit https://maven.apache.org/download.cgi.
2. Download the Apache Maven binary ZIP archive.
3. Extract the archive to a convenient location, such as C:\Tools.
4. Open Windows Settings and search for environment variables.
5. Open Edit the system environment variables.
6. Select Environment Variables.
7. Add the extracted Maven installation's bin directory to the PATH variable.
8. Open a new Command Prompt window.
9. Execute:

    mvn -version

Verify that Maven is available and reports Java 23 or newer.

### 5.3 Optional Development Environment

Visual Studio Code is available at:

https://code.visualstudio.com/

Install the Extension Pack for Java if using VS Code.

Machine-specific Java installation paths may need to be adjusted for your development environment. The command-line build instructions do not depend on VS Code configuration.

## 6. Running the Precompiled Application

The submitted executable JAR contains the required runtime dependencies and game resources.

1. Ensure Java 23 or newer is installed.
2. Extract the submitted project ZIP archive.
3. Locate the supplied keyventure-1.0.0.jar file.
4. Ensure any supplied example data directory is available in the application working directory.
5. Open Command Prompt in the directory containing the JAR.
6. Execute:

    java -jar keyventure-1.0.0.jar

The KeyVenture Main Menu should appear.

Maven is not required when running the precompiled executable.

## 7. Building from Source Code

### Windows

1. Extract the submitted repository ZIP archive.
2. Open the extracted project directory.
3. Locate pom.xml and README.md.
4. Open Command Prompt in that directory. One method is to type cmd into the File Explorer address bar and press Enter.
5. Verify the required tools:

    java -version
    mvn -version

6. Compile, test and package the application:

    mvn clean package

7. Wait for Maven to display BUILD SUCCESS.

The first build requires internet access to download Maven dependencies.

8. The executable JAR will be generated at:

    target/keyventure-1.0.0.jar

9. From the project root directory, launch the application:

    java -jar target/keyventure-1.0.0.jar

The Maven Shade Plugin packages the application and its required runtime libraries into a single executable JAR.

### macOS

The same Maven commands can be executed using Terminal.

Open Terminal, navigate to the extracted project directory and execute:

    java -version
    mvn -version
    mvn clean package
    java -jar target/keyventure-1.0.0.jar

## 8. User Guide

### 8.1 Main Menu

The Main Menu provides access to:

- Play / Log In
- High Scores
- How to Play
- Settings
- Parent / Teacher Controls
- Exit

Select the appropriate option to navigate through the application.

### 8.2 Creating and Accessing Player Accounts

1. Select PLAY / LOG IN.
2. Select CREATE ACCOUNT if you are a new player.
3. Enter a unique username.
4. Enter and confirm a password.
5. Select CREATE ACCOUNT.
6. Once the account is created, the player profile will be displayed.

Returning players can enter their existing username and password to log in.

Each account maintains its own progress, statistics, reward points, characters, badges and saved settings.

### 8.3 Player Profile

The player profile displays saved progress and provides access to:

- New Game
- Select Level
- Choose Character
- Settings
- Log Out

Players can view their unlocked levels, high score, reward points, typing statistics and achievement badges.

### 8.4 Gameplay

1. Log into a player account.
2. Start a new game or select an unlocked level.
3. Read the displayed target word.
4. Type the word using the keyboard.
5. Press Enter or select ATTACK to submit the word.
6. Complete words accurately before the countdown expires.
7. Defeat the opponents to complete the level.

Players begin a level with three hearts. Incorrect submissions and expired typing challenges may result in health loss.

The level ends when all opponents are defeated or the player runs out of health.

### 8.5 Levels and Progression

KeyVenture contains three levels:

| Level | Difficulty |
|---|---|
| Level 1 | Easy |
| Level 2 | Medium |
| Level 3 | Hard |

Complete Level 1 to unlock Level 2, and complete Level 2 to unlock Level 3.

Previously unlocked levels can be replayed.

### 8.6 Power-Ups

Two gameplay power-ups are available:

- Health: Assists the player by restoring health when applicable.
- Extra Time: Provides additional time during a typing challenge.

Power-ups have limited availability and should be used strategically.

### 8.7 Pausing Gameplay

Select PAUSE during gameplay to access the pause menu.

The pause menu provides options to resume gameplay, restart the level, access settings or end the game.

### 8.8 Results and Typing Statistics

After a gameplay session ends, the results screen displays gameplay and typing performance information.

Recorded statistics include:

- Score
- Words per minute (WPM)
- Peak typing speed
- Accuracy
- Typing errors
- Correctly typed words
- Active play time
- Player progression

Depending on the outcome of the session, players can continue, retry, advance to the next available level or return to the main menu.

Save confirmation and retry options provide feedback regarding progress persistence.

### 8.9 High Scores

Select HIGH SCORES from the Main Menu to view saved player scores and rankings.

### 8.10 Achievement Badges

Players can earn achievement badges by completing levels and satisfying performance requirements.

| Badge | Requirement |
|---|---|
| Steady Typist | At least 20 WPM and 90% accuracy |
| Speed and Precision | At least 40 WPM and 95% accuracy |

Badges can only be earned once and are saved to the player's account.

### 8.11 Character Shop

Select CHOOSE CHARACTER from the player profile.

Players can spend earned reward points to unlock cosmetic characters and equip previously unlocked characters.

| Character | Cost |
|---|---:|
| Default | Free |
| Knight | 100 points |
| Mage | 250 points |
| Ranger | 400 points |
| Dragon | 600 points |

The application prevents purchases when the player has insufficient points.

### 8.12 Settings and Accessibility

The Settings screen allows users to customize:

- Background music: On or Off.
- Sound effects volume: 0–100%.
- Readable text: Standard or Large.

Select Save to apply the changes.

The Large text option increases supported text sizes throughout the application window. Selecting Standard restores the original font sizes.

Settings can also be accessed from the gameplay pause menu.

Settings saved while logged into a player account are preserved between sessions. Guest settings are retained during the current application session.

### 8.13 Parent and Teacher Controls

Parent and teacher controls are integrated into KeyVenture and do not require a separate installation.

1. Launch KeyVenture.
2. Select PARENT/TEACHER from the Main Menu.
3. If no supervisor password has been configured, follow the prompts to create one.
4. Enter the configured supervisor password to authenticate.

Authorized supervisors can:

- View student progress and statistics.
- Create player accounts.
- Reset player passwords.
- Reset typing statistics.
- Reset global high scores.
- Return to the Main Menu.

Supervisor access is password-protected.

Use passwords of at least eight characters when configuring supervisor credentials or creating accounts through the supervisor interface.

## 9. Demonstration Accounts and Example Data

A demonstration player account is included with the submission
to assist the TA during acceptance testing.

### Player Credentials

- Username: `DemoPlayer`
- Password: `KeyVenture123`

### Parent / Teacher Credentials

- Supervisor password: `Teacher123`

To access parental controls, select PARENT/TEACHER from the
Main Menu and enter the supervisor password.

Example player statistics and saved progress are included
in the submitted `data/` directory.

Additional player accounts can also be created through
the application.


## 10. Data Storage

KeyVenture stores its data locally using JSON.

The runtime data directory is relative to the application's working directory:

    data/

Important data files include:

| File | Purpose |
|---|---|
| data/playerProfile.json | Player accounts, settings, statistics, progress, badges and character information |
| data/supervisor.json | Supervisor authentication credentials |

The application uses hashed password credentials rather than storing plaintext passwords.

Do not delete the data directory if you wish to preserve saved progress.

Always launch the application from the same working directory to ensure that the existing save files are located correctly.

## 11. Running Automated Tests

From the project root directory, execute:

    mvn clean test

JUnit 5 tests cover account management, gameplay logic, level progression, scoring, typing statistics, data persistence, audio settings, application management, achievement badges and character purchasing.

Test reports are generated in:

    target/surefire-reports/

Manual testing is additionally used for graphical interfaces, audible feedback, navigation and accessibility.

## 12. Generating Javadoc Documentation

From the project root directory, execute:

    mvn org.apache.maven.plugins:maven-javadoc-plugin:3.12.0:javadoc

Locate the generated index.html file inside the Javadoc output directory under target.

Open index.html using a web browser to navigate the generated class and method documentation.

A separate ZIP archive containing the generated Javadoc documentation is included with the final delivery.

## 13. Project Structure

    group05/
    ├── README.md
    ├── pom.xml
    ├── docs/
    ├── src/
    │   ├── main/
    │   │   ├── java/
    │   │   │   └── ca/western/cs2212/keyventure/
    │   │   │       ├── App.java
    │   │   │       ├── account/
    │   │   │       ├── audio/
    │   │   │       ├── data/
    │   │   │       ├── game/
    │   │   │       └── ui/
    │   │   └── resources/
    │   │       ├── assets/
    │   │       ├── levels.json
    │   │       └── words.json
    │   └── test/
    │       ├── java/
    │       └── resources/
    ├── data/
    └── target/

The data directory contains runtime save files when available.

The target directory is generated during Maven builds.

## 14. Troubleshooting

### Java is not recognized

Verify that Java is installed and that JAVA_HOME and PATH are configured correctly.

### Maven is not recognized

Verify that the Maven bin directory has been added to PATH. Restart the terminal after changing environment variables.

### Unsupported Java version

KeyVenture is compiled for Java 23. Install Java 23 or newer and verify that Maven uses the correct JDK.

### Maven cannot download dependencies

Ensure an internet connection is available during the initial build and that Maven Central is accessible.

### Unable to access the JAR file

Confirm that the build completed successfully and that the executable JAR exists in the target directory.

### Saved progress is missing

Launch the application from the same working directory used previously and confirm that the data directory is available.

### Audio is not playing

Check the application's Settings screen, system sound volume and selected audio output device.

### Unable to save progress

Ensure that the application has write access to its working directory. Extract the application to a writable directory rather than running it directly from a ZIP archive.

## 15. Audio Credits and Acknowledgements

The following audio assets were obtained from Pixabay:

| Asset | Title | Creator | Pixabay Asset ID |
|---|---|---|---|
| Background music | Game Music Loop 7 | XtremeFreddy | 145285 |
| Typing sound | Soft App Button Tap Sound #5 | Vadim_Makes_Sound | 547873 |
| Damage sound | 8-bit Hurt | chisper | 634753 |

Audio files were converted to WAV format for compatibility with Java Sound.

Pixabay license information:

https://pixabay.com/service/license-summary/

Additional audio attribution is available in:

    src/main/resources/assets/audio/CREDITS.txt

External libraries and AI-assisted code are attributed in the relevant source code documentation.

## 16. Project Repository

Original development repository: Western University course GitLab.

Developed by Team 5 for CS2212A at Western University, Fall 2026.
