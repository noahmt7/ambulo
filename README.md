# A New Version of Ambulō is Available!

## What it is:  
Ambulō is a community-focused tramping app that encourages exploration. See other Users Reviews on Tracks and Plan your Next adventure based on what you want to see – not just duration or difficulty.  

### Main Features 

- View Tracks: Explore Aotearoa New Zealands Enviroment
    -  Track information is sourced from the Department of Conservation (DOC), So you can be sure that information is accurate and up to date

- Review Tracks: Share Your Experiences
    - Give tracks a rating, Share your thoughts, and Optionally Upload a Photo! 
    - You can also tag what Species you’ve Spotted. If a Species isn’t available, it can be added by using it’s scientific name 
    - Species information is sourced from the Global Biodiversity Information Facility (GBIF) to ensure accuracy. 

- Badges: Earn Rewards for Being an Avid Ambulōer  
    - Can you Collect them all? 

### Community: 

Ambulō prides itself in being an inclusive and comfortable environment for all users. To this end, we have ensured our color palette passes [Adobe’s color-blind safe tool](https://color.adobe.com/create/color-accessibility), and that contrast levels between colors pass the WCAG 2.1 AA standards. Ambulō uses the [Atkinson Hyperlegible](https://www.brailleinstitute.org/freefont/) font, designed by the Braille Institute for people with low vision.  
We ask that users respect one another, the environment and the tikanga within Aotearoa New Zealand.

## What’s New:  

-  Badges are Implemented! 
    - Earnt Badges can be seen on your profile page 
    - Can you collect them all? 

- Ability to Add New Species to Tag 
    - New Species are validated using the GBIF API 

- Species Search
    - Tracks can be searched by species sighted on that track

- Track Statistics 
    - Average rating and duration (submitted by users) as well as all sightings on a track (ordered by number of sightings) are displayed in the track page

- Improved Moderation System 

- UI Improvements 

- Bug Fixes 

## System Requirements:  

- Compatible with Windows, MacOS and Linux 
- JDK >= 21 [Install](https://jdk.java.net/21/) 
- Gradle [Install](https://gradle.org/install/) 

## How to Import:

### With IntelliJ

IntelliJ has built in support for Gradle, so this is simplest method to import Ambulō:

1. Open IntelliJ and press the `Open` button at the top right
2. Select this project and confirm to open
3. In the bottom right, select `load` when asked to "load gradle scripts"

If any issues with dependencies arise, select the Gradle icon in the sidebar, then the Refresh icon at the top. 

### With Visual Studio Code

Visual Studio Code has support for non-Android gradle projects through the official [Gradle for Java Extension](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-gradle)
Refer to the documentation [found here](https://code.visualstudio.com/docs/java/java-build#_gradle) for more information. 

## How to Run:  

### From the Command Line:  

1. Open a command line interface inside the project directory (seng202-25-team4/app)
2. Enter the command `./gradlew run` or `gradle run` to run the application  
3. If the app window is not visible, it may need to be opened from the taskbar 

### Build and Run a JAR:  

1. Open a command line interface inside the project directory (seng202-25-team4/app)   
2. Enter the command `./gradlew jar` or `gradle jar` to build the JAR file  
3. Enter the command `cd build/libs` or navigate to the seng202-25-team4/app/build/libs directory 
4. Enter the command `java -jar app.jar` to run the application  
 