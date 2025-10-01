# Ambulō v1.0 has been Released!  

## What it is:  

Ambulō is a community-focused tramping app that encourages exploration. See other Users Reviews on Tracks and Plan your Next adventure based on what you want to see – not just duration or difficulty.  

## Community Focused: 

Ambulō prides itself in being an inclusive and comfortable environment for all users. To this end, we have ensured our color palette passes [Adobe’s color-blind safe tool](https://color.adobe.com/create/color-accessibility), and that contrast levels between colors pass the WCAG 2.1 AA standards. Ambulō uses the [Atkinson Hyperlegible](https://www.brailleinstitute.org/freefont/) font, designed by the Braille Institute for people with low vision.  

## What’s Included:  

- Secure Account Creation: Allow users to connect 

- Signup and Login using email and password 

    - All your information is encrypted and stored in Ambulō’s Supabase Project Database – Your information is safe with us!  

- View Tracks: Highlight Aotearoa New Zealand’s Environment 

    - Track information is sourced from the Department of Conservation (DOC), So you can be sure that information is accurate and up to date.  

    - Tracks can be filtered by difficulty and sorted by duration to help you narrow down your search for your next tramp!  

- Review Tracks: Ambulō’s key feature – Share your experiences with the community. 

    - Give your track a rating from 1-5, And Share your thoughts!  

    - Optionally, Upload a photo 

    - Additionally, Tag what species you saw out of a list of available species!  

    -  Like reviews you identify with, and flag those who are inappropriate or inaccurate: with enough flags, the review will be hidden.  

## What’s Next:  

- Improving moderation by adding a moderation view and role 

- Ability to earn and equip badges  

- Adding more species to be tagged 

- Profile Pictures 

- Allow Users to delete their own reviews 

- UI improvements 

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

 